import {test} from 'node:test';import assert from 'node:assert/strict';import {Queue} from './queue.mjs';import {MockCardStore,ScopeAdapter} from './adapter.mjs';
const f={title:'t',explanation:'e',question:'q',answer:'a',activity:'x'},d={topic:'science',confidence:'general_knowledge',title:'t',question:'q',answer:'a',link:'l',en:{title:'t',question:'q',answer:'a',link:'l'}};
const card={summary:'s',en:'English',ko:'한국어',story:'Story',words:[{en:'word',ko:'뜻',example:'Example'}],quiz:[{question:'q',choices:['a','b','c'],answer:0}],subjects:['math','science','social','history','geography','korean'].map(id=>({id,...f,en:f,confidence:'general_knowledge',discovery:[d,d,d]}))};
const key='2026-11-28|123',fixture=()=>({day:'2026-11-28',photoIds:['123','456'],removedMediaIds:['456'],body:'synthetic',updatedAt:10});
function setup(t){let rows=[fixture()],allowed=true;const queue=new Queue(),cards=new MockCardStore();t.after(()=>{queue.close();cards.close()});const a=new ScopeAdapter({queue,cards,namespace:'fixture-namespace-not-real-user-data',readScope:()=>rows,consent:()=>allowed});return {queue,cards,a,rows:x=>rows=x,consent:x=>allowed=x};}
function ready(s){const id=s.a.register(key);const j=s.queue.claim();s.queue.submit({...j,card});return id;}
test('exact R791 scope rejects removed/automatic/consent false',t=>{const s=setup(t);assert.throws(()=>s.a.register('2026-11-28|456'));s.rows([{...fixture(),selectionMode:'automatic'}]);assert.throws(()=>s.a.register(key));s.rows([fixture()]);s.consent(false);assert.throws(()=>s.a.register(key));});
test('registered key maps to one opaque job; full card stores and acks',t=>{const s=setup(t);const id=ready(s);assert.equal(s.queue.pendingResults()[0].id,id);assert.deepEqual(s.a.consume(),['STORED_AND_ACKED']);assert.deepEqual(s.cards.read(key).card,card);assert.equal(s.queue.pendingResults().length,0);});
test('removed/edited registration after generation cannot save',t=>{for(const change of [[],[{...fixture(),body:'edited'}]]){const s=setup(t);ready(s);s.rows(change);assert.deepEqual(s.a.consume(),['REVOKED_SCOPE']);assert.equal(s.cards.read(key),null);}});
test('an existing partial or completed card wins and supersedes the waiting result', t => {
 for (const existingCard of [{summary:'partial'}, card]) {
   const s = setup(t);
   const id = ready(s);
   const [{ hash }] = s.queue.pendingResults();
   s.cards.putIfAbsent(key, existingCard, 'sol', 'sol');

   assert.deepEqual(s.a.consume(), ['EXISTING_CARD_PROTECTED']);
   assert.deepEqual(s.cards.read(key).card, existingCard);
   assert.deepEqual(s.queue.pendingResults(), []);
   assert.deepEqual(s.a.consume(), []);
   assert.equal(s.queue.claim(), null);
   assert.throws(() => s.queue.ack(id, hash), /invalid acknowledgment/);
 }
});
test('Sol winning the insert race drops the waiting result and preserves the Sol card', t => {
 const s = setup(t);
 const id = ready(s);
 const [{ hash }] = s.queue.pendingResults();
 const insert = s.cards.putIfAbsent.bind(s.cards);
 const solCard = { summary: 'Sol finished concurrently' };
 s.cards.putIfAbsent = (...args) => {
   insert(key, solCard, 'sol', 'sol');
   return insert(...args);
 };

 assert.deepEqual(s.a.consume(), ['EXISTING_CARD_PROTECTED']);
 assert.deepEqual(s.cards.read(key).card, solCard);
 assert.deepEqual(s.queue.pendingResults(), []);
 const storedJob = s.queue.db.prepare('SELECT state, payload, result, lease FROM jobs WHERE id=?').get(id);
 assert.deepEqual({ ...storedJob }, { state: 'superseded', payload: '{}', result: null, lease: null });
 assert.deepEqual(s.queue.discardSuperseded(id, hash), { id, status: 'superseded' });
 assert.throws(() => s.queue.discardSuperseded(id, 'different'), /invalid superseded result/);
});
test('crash after store before ACK: recover exact receipt, no overwrite',t=>{const s=setup(t);ready(s);assert.throws(()=>s.a.consume({afterWrite(){throw Error('simulated crash')}}));assert.equal(s.queue.pendingResults().length,1);assert.deepEqual(s.a.consume(),['ACK_RECOVERED']);assert.equal(s.queue.pendingResults().length,0);});
test('revoked consent stops result storage',t=>{const s=setup(t);ready(s);s.consent(false);assert.throws(()=>s.a.consume());assert.equal(s.cards.read(key),null);});
