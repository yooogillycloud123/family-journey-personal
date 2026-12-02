// Behavioral test of the real createRelayHost8 / relayNative8 source text taken from the
// original R805 file and from the patched file. Usage: node test_patch_behavior.mjs ORIG PATCHED
import {readFileSync} from 'node:fs'; import vm from 'node:vm'; import {webcrypto} from 'node:crypto';
const [orig,patched]=process.argv.slice(2).map(f=>readFileSync(f,'utf8'));
const slice=(s,a,b)=>{const i=s.indexOf(a),j=s.indexOf(b,i);if(i<0||j<0)throw Error('anchor '+a);return s.slice(i,j+b.length)};
const hostSrc=s=>slice(s,'function createRelayHost8(','return Object.freeze({init,call,revoke,isActive:()=>!!active});\n}');
const nativeSrc=s=>slice(s,'async function relayNative8(','if(relayResults803.size<8)relayResults803.set(rid,{at:Date.now(),result});\n}');
const KEY='2026-12-02|123', NONCE='11111111-1111-4111-8111-111111111111', RID='22222222-2222-4222-8222-222222222222';
const snap={kind:'photo',originalSha256:'a'.repeat(64)};
function ctx(extra){const store=new Map();const c={console,Map,Promise,Symbol,JSON,Date,Error,Object,Array,String,setTimeout,clearTimeout,TextEncoder,
  crypto:webcrypto,localStorage:{getItem:k=>store.has(k)?store.get(k):null,setItem:(k,v)=>store.set(k,String(v))},_store:store,
  DEADLINE8:Symbol('d'),RELAY_JS_DEADLINE_MS8:80,relayDiag8(x){const a=JSON.parse(store.get('moa.relay.diag.v8')||'[]');a.push(x);store.set('moa.relay.diag.v8',JSON.stringify(a))},
  sha:async v=>Array.from(new Uint8Array(await webcrypto.subtle.digest('SHA-256',new TextEncoder().encode(JSON.stringify(v))))).map(x=>x.toString(16).padStart(2,'0')).join(''),
  readEngine7:()=>({valid:true,engine:'claude'}),KEY,...extra};return vm.createContext(c)}
function makeHost(src,adapterCall){const c=ctx({createSelectedDeviceAdapter:deps=>({call:(p,m,a)=>adapterCall(deps,p,m,a),revoke:async()=>{}})});
  vm.runInContext(hostSrc(src)+';globalThis.host=createRelayHost8({storage:localStorage,cards:()=>({}),readScope:async()=>new Map([[KEY,{day:"2026-12-02",id:"123"}]]),readLegacy:()=>null,legacyBusy:()=>false,validate:()=>true,openJournal:async()=>({close(){}})});',c);return c.host}
const within=(p,ms)=>Promise.race([p,new Promise(r=>setTimeout(()=>r('NO_REPLY_WITHIN_'+ms+'MS'),ms))]);
const never=()=>new Promise(()=>{});
let pass=0,fail=0;const check=(name,got,want)=>{const ok=JSON.stringify(got)===JSON.stringify(want);ok?pass++:fail++;console.log((ok?'PASS ':'FAIL ')+name+' -> '+JSON.stringify(got))};
for(const [label,src] of [['ORIGINAL_R805',orig],['PATCHED',patched]]){
  // 1 adapter stalls (IndexedDB / hashing never settles)
  let h=makeHost(src,()=>never());check(label+' init',await h.init(NONCE,'claude',KEY),{status:'ready'});
  const r1=await within(h.call(NONCE,'claude','submitLearningCard',{},snap),400);
  check(label+' stalled adapter',r1,label==='PATCHED'?{status:'error',code:'LOCAL_JS_DEADLINE_ADAPTER'}:'NO_REPLY_WITHIN_400MS');
  const r2=await within(h.call(NONCE,'claude','submitLearningCard',{},snap),400);
  check(label+' next call after stall',r2,label==='PATCHED'?{status:'error',code:'CONSENT_REQUIRED'}:'NO_REPLY_WITHIN_400MS');
  // 3 normal path still returns the adapter result unchanged
  h=makeHost(src,async()=>({status:'ready',id:'x',revision:'y',localWriteVerified:false}));await h.init(NONCE,'claude',KEY);
  check(label+' normal submit',await within(h.call(NONCE,'claude','submitLearningCard',{},snap),400),{status:'ready',id:'x',revision:'y',localWriteVerified:false});
}
// scope-stage stall (patched only): run with a context whose readScope never settles after init
{const c=ctx({createSelectedDeviceAdapter:deps=>({call:async()=>{await deps.readScope();return {status:'ready'}},revoke:async()=>{}})});let stall=false;c.scope=async()=>{if(stall)return never();return new Map([[KEY,{}]])};
 vm.runInContext(hostSrc(patched)+';globalThis.host=createRelayHost8({storage:localStorage,cards:()=>({}),readScope:()=>scope(),readLegacy:()=>null,legacyBusy:()=>false,validate:()=>true,openJournal:async()=>({close(){}})});',c);
 await c.host.init(NONCE,'claude',KEY);stall=true;check('PATCHED stalled scope scan',await within(c.host.call(NONCE,'claude','claimLearningJob',{},snap),400),{status:'error',code:'LOCAL_JS_DEADLINE_SCOPE'});
 check('PATCHED diag ring has no card data',JSON.parse(c._store.get('moa.relay.diag.v8')).map(x=>Object.keys(x).sort().join(',')),['code,method,ms']);}
// relayNative8 with lost in-memory session (relay8Busy=false after reload), R803 Activity path
for(const [label,src] of [['ORIGINAL_R805',orig],['PATCHED',patched]]){
  const c=ctx({RELAY805:false,BG785:false,relay8Busy:false,relay8Key:'',relayResults803:new Map(),relayHost8:{call:never,init:never}});
  vm.runInContext(nativeSrc(src)+';globalThis.rn=relayNative8;',c);await c.rn('call',RID,{});
  const got=c.relayResults803.get(RID)?.result??'NO_RESULT_STORED (native polls until 12 s -> LOCAL_WEBVIEW_RPC_TIMEOUT)';
  check(label+' lost session R803 path',got,label==='PATCHED'?{status:'error',code:'LOCAL_SESSION_LOST'}:'NO_RESULT_STORED (native polls until 12 s -> LOCAL_WEBVIEW_RPC_TIMEOUT)');
  const replies=[];const c2=ctx({RELAY805:true,BG785:false,relay8Busy:false,relay8Key:'',relayResults803:new Map(),relayHost8:{call:async()=>({status:'error',code:'CONSENT_REQUIRED'})},window:{MoaRelayNative805:{reply:(r,j)=>replies.push(JSON.parse(j))}}});
  vm.runInContext(nativeSrc(src)+';globalThis.rn=relayNative8;',c2);await c2.rn('call',RID,{});
  check(label+' R805 worker path still replies',replies,[{status:'error',code:'CONSENT_REQUIRED'}]);
}
console.log(`\n${pass} passed, ${fail} failed`);process.exit(fail?1:0);
