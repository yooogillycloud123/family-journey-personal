// node --test experiments/moa-universal-mcp-deploy/test/*.test.mjs
// Synthetic, non-personal fixtures only. The R791 validator file itself must stay byte-identical.
import test from 'node:test'; import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs'; import {createHash} from 'node:crypto';
import {complete779} from '../r791-validator.mjs';
import {cardIssues,deviceAccepts,cardUtf8Bytes,DEVICE_CARD_MAX_UTF8_BYTES} from '../r791-contract.mjs';
import {argsOK} from '../relay-core.mjs';
import worker from '../relay-worker.mjs';

const ids=['math','science','social','history','geography','korean'];
const five=t=>({title:t+' title',explanation:t+' explanation',question:t+' question?',answer:t+' answer',activity:t+' activity'});
const disc=(topic,i)=>({topic,title:'d'+i,question:'q'+i+'?',answer:'a'+i,link:'l'+i,confidence:'general_knowledge',en:{title:'d'+i,question:'q'+i+'?',answer:'a'+i,link:'l'+i}});
function card(over={}){return {summary:'합성 요약',en:'A synthetic English lesson.',ko:'합성 한국어 설명',story:'A synthetic story.',storyKo:'합성 이야기',
  words:[{en:'shelf',ko:'선반',example:'The cup is on the shelf.'}],
  quiz:[{question:'Where is the cup?',choices:['on the shelf','in the box','under the bed'],answer:0}],
  subjects:ids.map(id=>({id,...five(id),confidence:'observation',en:five(id),discovery:[0,1,2].map(i=>disc(id,i))})),...over}}

test('R791 validator file is untouched',()=>{
  assert.equal(createHash('sha256').update(readFileSync(new URL('../r791-validator.mjs',import.meta.url))).digest('hex'),'8d325b35a20809b4e453b6465d72ea1a3d47932b56af53913150b8af105ee770');
});
test('valid synthetic card passes relay and device gates',()=>{
  const c=card();assert.equal(complete779(c),true);assert.equal(deviceAccepts(c),true);assert.deepEqual(cardIssues(c),[]);
});
test('missing storyKo: original R791 passes, device rejects -> relay now reports the path',()=>{
  const c=card();delete c.storyKo;
  assert.equal(complete779(c),true,'this is the gap that let a card through the relay');
  assert.equal(deviceAccepts(c),false);
  assert.ok(cardIssues(c).some(e=>e.path==='card.storyKo'&&e.rule==='required'));
});
test('UTF-8 size parity: UTF-16 length under 262144 but device UTF-8 bytes over limit',()=>{
  const big='가'.repeat(5900);const c=card({en:big,ko:big,story:big,storyKo:big});
  c.subjects.forEach(s=>{s.explanation='나'.repeat(2990);s.en.explanation='다'.repeat(2990);s.title='라'.repeat(1490);s.question='마'.repeat(1490);s.answer='바'.repeat(1490);});
  const u16=JSON.stringify(c).length,u8=cardUtf8Bytes(c);
  assert.ok(u16<=262144&&u8>DEVICE_CARD_MAX_UTF8_BYTES&&u8<300000,`u16=${u16} u8=${u8}`);
  assert.equal(complete779(c),true);
  const id='11111111-1111-4111-8111-111111111111',rev='a'.repeat(64);
  assert.equal(argsOK('submitLearningCard',{id,revision:rev,lease:id,card:c}),false,'relay-core now measures UTF-8 bytes like the device');
  assert.equal(deviceAccepts(c),false);
  assert.ok(cardIssues(c).some(e=>e.path==='card'&&e.rule.startsWith('utf8 JSON bytes')));
});
const KEY='k'.repeat(48);
function env(rpc){return {MOA_RELAY_ENABLED:'true',MOA_CLAUDE_KEY:KEY,MOA_DEVICE_KEY_SHA256:'0'.repeat(64),
  MOA_RELAY:{idFromName:()=>'id',get:()=>({fetch:async(u,init)=>{if(new URL(u).pathname==='/status')return new Response(JSON.stringify({connected:true,ready:true}));rpc.push(JSON.parse(init.body));
    const b=JSON.parse(init.body);return new Response(JSON.stringify({status:'ready',id:b.args.id,revision:b.args.revision,localWriteVerified:false}))}})}}}
const call=(e,args)=>worker.fetch(new Request('https://x/mcp',{method:'POST',headers:{'content-type':'application/json','x-api-key':KEY},
  body:JSON.stringify({jsonrpc:'2.0',id:1,method:'tools/call',params:{name:'submitLearningCard',arguments:args}})}),e).then(r=>r.json());
test('worker: card without storyKo is rejected before reaching the device, with path diagnostics',async()=>{
  const rpc=[];const c=card();delete c.storyKo;const id='11111111-1111-4111-8111-111111111111';
  const r=await call(env(rpc),{id,revision:'b'.repeat(64),lease:id,card:c});
  assert.equal(r.result.structuredContent.code,'R791_SCHEMA_REJECTED');
  assert.ok(r.result.structuredContent.issues.some(e=>e.path==='card.storyKo'));
  assert.equal(rpc.length,0);
});
test('worker: valid card is forwarded unchanged and the staging receipt is returned',async()=>{
  const rpc=[];const c=card();const id='11111111-1111-4111-8111-111111111111';
  const r=await call(env(rpc),{id,revision:'b'.repeat(64),lease:id,card:c});
  assert.equal(rpc.length,1);assert.deepEqual(rpc[0].args.card,c);
  assert.deepEqual(r.result.structuredContent,{status:'ready',id,revision:'b'.repeat(64),localWriteVerified:false});
});
test('health reports the new source version',async()=>{
  const r=await worker.fetch(new Request('https://x/health'),env([]));assert.equal((await r.json()).serverVersion,'0.4.5');
});
