import {test} from 'node:test';
import assert from 'node:assert/strict';
import {Queue} from './queue.mjs';
import {MockCardStore,ScopeAdapter} from './adapter.mjs';
const day='2026-11-29', a=day+'|1', b=day+'|v2';
function setup(t){let rows=[{day,photoIds:['1','v2'],updatedAt:1}],allowed=true,now=0;
 const queue=new Queue(':memory:',()=>now),cards=new MockCardStore();t.after(()=>{queue.close();cards.close()});
 const adapter=new ScopeAdapter({queue,cards,namespace:'nonpersonal-fixture-namespace-1234',readScope:()=>rows,consent:()=>allowed});
 const state=id=>queue.db.prepare('SELECT scope,state,payload,lease,result FROM jobs WHERE id=?').get(id);
 return {queue,cards,adapter,state,rows:x=>rows=x,allow:x=>allowed=x,time:x=>now=x};}
test('Sol completed while MAX waited: no payload or lease issued, next video selected',t=>{
 const s=setup(t),id=s.adapter.register(a),next=s.adapter.register(b);
 s.cards.putIfAbsent(a,{summary:'existing Sol card'},'sol','sol');
 assert.equal(s.adapter.claim().id,next);
 assert.deepEqual({...s.state(id)},{scope:1,state:'superseded',payload:'{}',lease:null,result:null});
 assert.deepEqual(s.cards.read(a).card,{summary:'existing Sol card'});
});
test('removed and edited registrations never release old payload',t=>{
 const s=setup(t),id=s.adapter.register(a),id2=s.adapter.register(b);
 s.rows([{day,photoIds:['v2'],updatedAt:2}]);
 assert.equal(s.adapter.claim(),null);
 for(const x of [id,id2])assert.deepEqual({...s.state(x)},{scope:0,state:'revoked',payload:'{}',lease:null,result:null});
});
test('MAX consent OFF does not issue a lease or discard an eligible job',t=>{
 const s=setup(t),id=s.adapter.register(a);s.allow(false);
 assert.throws(()=>s.adapter.claim(),/consent disabled/);
 assert.equal(s.state(id).state,'queued');s.allow(true);assert.equal(s.adapter.claim().id,id);
});
test('expired lease is not reissued after Sol saves a partial card',t=>{
 const s=setup(t),id=s.adapter.register(a);const old=s.adapter.claim();assert.equal(old.id,id);
 s.cards.putIfAbsent(a,{summary:'partial'},'sol','sol');s.time(900001);
 assert.equal(s.adapter.claim(),null);assert.equal(s.state(id).lease,null);assert.equal(s.state(id).state,'superseded');
});
test('storage read failure rolls back claim transaction; no skipped jobs lost',t=>{
 const s=setup(t),id=s.adapter.register(a),id2=s.adapter.register(b);
 s.cards.putIfAbsent(a,{summary:'existing'},'sol','sol');const read=s.cards.read.bind(s.cards);
 s.cards.read=key=>{if(key===b)throw Error('read failure');return read(key)};
 assert.throws(()=>s.adapter.claim(),/read failure/);
 assert.equal(s.state(id).state,'queued');assert.equal(s.state(id2).state,'queued');
});
