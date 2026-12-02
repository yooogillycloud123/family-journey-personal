// node --test experiments/moa-universal-mcp-deploy/test/*.test.mjs
// Offline tests: Anthropic /fire is a local fake; no token, no network, no device data.
import test from 'node:test'; import assert from 'node:assert/strict';
import {autorunConfig,decide,reserve,fireRoutine,settle,observeClaim,AUTORUN} from '../relay-autorun.mjs';
import worker,{MoaDeviceRelay} from '../relay-worker.mjs';

const TOKEN='sk-ant-oat01-'+'x'.repeat(40), RID='trig_01TESTTESTTESTTEST';
const cfgEnv={MOA_CLAUDE_AUTORUN_ENABLED:'true',MOA_CLAUDE_ROUTINE_ID:RID,MOA_CLAUDE_ROUTINE_TOKEN:TOKEN};

test('opt-in: nothing is configured without explicit enable + id + token',()=>{
  assert.equal(autorunConfig({}).ok,false);
  assert.equal(autorunConfig({...cfgEnv,MOA_CLAUDE_AUTORUN_ENABLED:'false'}).ok,false);
  assert.equal(autorunConfig({...cfgEnv,MOA_CLAUDE_ROUTINE_TOKEN:'sk-other'}).ok,false);
  assert.equal(autorunConfig(cfgEnv).ok,true);
  assert.equal(autorunConfig({...cfgEnv,MOA_CLAUDE_AUTORUN_MAX_PER_DAY:'5'}).maxPerDay,5);
});
test('decide: provider, pending, in-flight, gap, cap, backoff',()=>{
  const c=autorunConfig(cfgEnv),t=Date.UTC(2026,11,2,7,0);
  assert.equal(decide(null,autorunConfig({}),t,{provider:'claude',pending:1}).code,'AUTORUN_NOT_CONFIGURED');
  assert.equal(decide(null,c,t,{provider:'chatgpt',pending:1}).code,'AUTORUN_PROVIDER_UNSUPPORTED');
  assert.equal(decide(null,c,t,{provider:'claude',pending:0}).code,'AUTORUN_NOTHING_PENDING');
  const d=decide(null,c,t,{provider:'claude',pending:3});assert.equal(d.fire,true);
  const r=reserve(d.state,t);
  assert.equal(decide(r,c,t+60_000,{provider:'claude',pending:3}).code,'AUTORUN_INFLIGHT');
  const drained=observeClaim(r,'claude','claimLearningJob',{status:'empty'},t+60_000);
  assert.equal(decide(drained,c,t+61_000,{provider:'claude',pending:1}).code,'AUTORUN_MIN_GAP');
  assert.equal(decide(drained,c,t+AUTORUN.minGapMs+1,{provider:'claude',pending:1}).fire,true);
  assert.equal(decide({...drained,dayCount:24},c,t+AUTORUN.minGapMs+1,{provider:'claude',pending:1}).code,'AUTORUN_DAILY_CAP');
  assert.equal(decide({...drained,dayCount:24,day:'2026-12-01'},c,t+AUTORUN.minGapMs+1,{provider:'claude',pending:1}).fire,true,'cap resets on a new KST day');
  assert.equal(decide({backoffUntil:t+5},c,t,{provider:'claude',pending:1}).code,'AUTORUN_BACKOFF');
});
test('fire request matches the documented endpoint, headers and body',async()=>{
  const calls=[];const f=async(u,i)=>{calls.push([u,i]);return new Response(JSON.stringify({type:'routine_fire',claude_code_session_id:'session_01ABC',claude_code_session_url:'https://claude.ai/code/session_01ABC'}),{status:200})};
  const r=await fireRoutine(f,autorunConfig(cfgEnv),'{"kind":"moa-learning-pending","pending":2}');
  assert.deepEqual(r,{outcome:'fired',code:'AUTORUN_FIRED',sessionId:'session_01ABC'});
  const [u,i]=calls[0];
  assert.equal(u,`https://api.anthropic.com/v1/claude_code/routines/${RID}/fire`);
  assert.equal(i.method,'POST');assert.equal(i.headers.authorization,'Bearer '+TOKEN);
  assert.ok(i.headers['anthropic-version']);assert.equal(JSON.parse(i.body).text,'{"kind":"moa-learning-pending","pending":2}');
});
test('fire outcomes: 429 Retry-After, auth rejection, 5xx, network ambiguity',async()=>{
  const c=autorunConfig(cfgEnv),t=1e12,res=(s,h)=>async()=>new Response('{}',{status:s,headers:h||{}});
  const rl=await fireRoutine(res(429,{'retry-after':'120'}),c,'x');assert.equal(rl.retryAfterMs,120000);
  assert.equal(settle(reserve({dayCount:0},t),rl,t).backoffUntil,t+120000);
  const rej=await fireRoutine(res(401),c,'x');assert.equal(rej.code,'AUTORUN_REJECTED_401');
  const s=settle(reserve({dayCount:0},t),rej,t);assert.equal(s.inflightUntil,0);assert.equal(s.dayCount,0);assert.equal(s.backoffUntil,t+AUTORUN.configBackoffMs);
  assert.equal((await fireRoutine(res(503),c,'x')).outcome,'retryable');
  const amb=await fireRoutine(async()=>{throw new Error('reset')},c,'x');assert.equal(amb.outcome,'ambiguous');
  const a=settle(reserve({dayCount:0},t),amb,t);assert.equal(a.inflightUntil,t+AUTORUN.inflightMs,'ambiguous keeps the reservation (no idempotency key)');
});

// ---- Durable Object integration with a fake hibernatable socket and storage ----
function makeRelay(env){
  const store=new Map();const state={getWebSockets:()=>[],storage:{get:async k=>store.get(k),put:async(k,v)=>{store.set(k,structuredClone(v))}}};
  const relay=new MoaDeviceRelay(state,{MOA_DEVICE_KEY_SHA256:'0'.repeat(64),...env});
  const sent=[];const ws={send:m=>sent.push(JSON.parse(m)),close(){},deserializeAttachment:()=>({fingerprint:'0'.repeat(64)})};
  relay.core.attach(ws);
  return {relay,ws,sent,store};
}
const hello=async({relay,ws})=>relay.webSocketMessage(ws,JSON.stringify({type:'hello',protocol:1,localAdapterReady:true,consent:true}));
const pending=async({relay,ws},n)=>relay.webSocketMessage(ws,JSON.stringify({type:'learningPending',protocol:1,provider:'claude',pending:n}));

test('DO: pending signal fires once, duplicates are suppressed, empty claim ends the window',async()=>{
  const fires=[];const realFetch=globalThis.fetch;
  globalThis.fetch=async(u,i)=>{fires.push(u);return new Response(JSON.stringify({type:'routine_fire',claude_code_session_id:'session_01X',claude_code_session_url:'u'}),{status:200})};
  try{
    const h=makeRelay(cfgEnv);let t=Date.UTC(2026,11,2,7,0);h.relay.now=()=>t;
    await pending(h,2);assert.equal(h.sent.at(-1).code,'AUTORUN_DEVICE_NOT_READY','no fire before a fresh hello');
    await hello(h);assert.equal(h.sent.at(-1).type,'helloAccepted');
    await pending(h,2);assert.equal(h.sent.at(-1).code,'AUTORUN_FIRED');assert.equal(fires.length,1);
    await Promise.all([pending(h,2),pending(h,3)]);assert.equal(fires.length,1);assert.equal(h.sent.at(-1).code,'AUTORUN_INFLIGHT');
    // the fired Claude session drains the queue: claim -> device replies empty
    t+=3*60_000;
    const rpc=h.relay.fetch(new Request('https://moa.internal/rpc',{method:'POST',body:JSON.stringify({provider:'claude',method:'claimLearningJob',args:{}})}));
    await new Promise(r=>setTimeout(r,10));const sentRpc=h.sent.find(m=>m.type==='rpc');assert.ok(sentRpc);
    await h.relay.webSocketMessage(h.ws,JSON.stringify({type:'reply',id:sentRpc.id,provider:'claude',result:{status:'empty'}}));
    assert.deepEqual(await (await rpc).json(),{status:'empty'});
    assert.equal(h.store.get('autorun').inflightUntil,0);assert.equal(h.store.get('autorun').lastCode,'AUTORUN_QUEUE_DRAINED');
    await pending(h,1);assert.equal(h.sent.at(-1).code,'AUTORUN_FIRED');assert.equal(fires.length,2);
    assert.ok(!JSON.stringify(h.sent).includes('sk-ant-oat01'),'token never reaches the device');
    assert.ok(!JSON.stringify([...h.store.values()]).includes('sk-ant-oat01'),'token never persisted');
  }finally{globalThis.fetch=realFetch}
});
test('DO: unconfigured relay never calls the network',async()=>{
  const realFetch=globalThis.fetch;let n=0;globalThis.fetch=async()=>{n++;throw new Error('no')};
  try{const h=makeRelay({});await hello(h);await pending(h,5);assert.equal(h.sent.at(-1).code,'AUTORUN_NOT_CONFIGURED');assert.equal(n,0);}
  finally{globalThis.fetch=realFetch}
});
test('capabilities report configuration as a boolean only',async()=>{
  const KEY='k'.repeat(48);const env={MOA_RELAY_ENABLED:'true',MOA_CLAUDE_KEY:KEY,...cfgEnv,
    MOA_RELAY:{idFromName:()=>'id',get:()=>({fetch:async()=>new Response(JSON.stringify({connected:true,ready:true}))})}};
  const r=await worker.fetch(new Request('https://x/mcp',{method:'POST',headers:{'content-type':'application/json','x-api-key':KEY},body:JSON.stringify({jsonrpc:'2.0',id:1,method:'tools/call',params:{name:'getConnectionCapabilities',arguments:{}}})}),env);
  const s=(await r.json()).result.structuredContent;assert.equal(s.claudeAutorunConfigured,true);assert.ok(!JSON.stringify(s).includes('sk-ant'));
  assert.equal(s.automaticExecution,false,'policy field unchanged until physically verified');
});
