(function(){'use strict';if(window.MoaInline755)return;
const K='moa.inline.lessons.v1',state={connected:false,verified:false,models:[],model:'',job:null,view:null,lessons:{},voiceJob:null,modelRevision:0,voice:null};
try{const p=JSON.parse(localStorage.getItem(K)||'{}');if(p&&typeof p==='object'&&!Array.isArray(p))state.lessons=p}catch{}
let settings785=null;
const RELAY805=window.MoaRelayWorker805===true;
const BG785=window.MoaBackground785===true, CFG785=['auto','background785','wifi785','charge785','autoPlace','model','autoModelMode781','accent','rate','repeat'];
const BGREV785='moa.study.bg.revision.v785', BGSTATUS785='moa.study.bg.status.v785', BGRETRY785='moa.study.bg.retry.v785', BGMODELS785='moa.study.bg.models.v785';
let bgNative785=null,bgCfgAt785=0,bgCfgKey785='',bgCfgBusy785=false,bgProcessed785=false,bgRecoverAt785=0,bgRetrySeen785='',bgReloadAt785=0,bgRevision785='',bgModelsSeen785='',bgScopeReady785=false;

const PREF771='moa.study.preferences.v771',QUEUE771='moa.study.queue.v771';let prefs={model:'',accent:'en-US',rate:'0.85',repeat:'1',auto:false,autoPlace:false,background785:true,wifi785:false,charge785:false},pending={};try{Object.assign(prefs,JSON.parse(localStorage.getItem(PREF771)||'{}'));pending=JSON.parse(localStorage.getItem(QUEUE771)||'{}')||{}}catch{};state.model=typeof prefs.model==='string'?prefs.model:'';for(const q of Object.values(pending))if(q.state==='running')q.state='pending';
const LEGACYACTIVE785='moa.study.active.v777',ACTIVE777=BG785?'moa.study.active.bg785':LEGACYACTIVE785,RETRY777='moa.study.retry.v777';let lastStatus777='',retry777=null;try{retry777=JSON.parse(localStorage.getItem(RETRY777)||'null')}catch{};
function write777(k,x){try{if(x==null)localStorage.removeItem(k);else localStorage.setItem(k,JSON.stringify(x));return true}catch{return false}}
function snapshot777(j){if(j?.op!=='generate')return true;return write777(ACTIVE777,{id:j.id,op:j.op,key:j.key,auto:j.auto,subject:j.subject,place:j.place,body:j.body,start:j.start,mediaSource:j.mediaSource||''})}
function seed777(k,subject){const x=state.lessons[k];if(!validLesson(x))return null;const rows=subjectCards(x);if(subject==='all'&&new Set(rows.map(a=>a.id)).size!==6||subject!=='all'&&!rows.some(a=>a.id===subject))return null;const seed={...x,subjects:rows.map(({discovery,...a})=>a)};return new TextEncoder().encode(JSON.stringify(seed)).length<=33000?seed:null}
function retryBody777(j){if(!j?.body)return null;const b={...j.body};delete b.seed777;if(j.coreSaved&&j.subject!=='english'){const seed=seed777(j.key,j.subject);if(seed)b.seed777=seed}return b}
function rememberFailure777(j){if(j?.op!=='generate'||j.auto)return;const b=retryBody777(j);if(b){retry777={key:j.key,body:b};write777(RETRY777,retry777)}}
function paintStatus777(){const v=state.view;if(!v?.ready||!v.panel.isConnected)return;const j=state.job;let text=lastStatus777;if(j?.op==='generate'){const sec=Math.max(0,Math.floor((Date.now()-j.start)/1000));text=(j.coreSaved?'핵심 카드 저장됨 · ':'')+(text||'카드 생성 진행 중')+' · '+Math.floor(sec/60)+':'+String(sec%60).padStart(2,'0')}v.status.textContent=text;if(v.retry){v.retry.hidden=!retry777;v.retry.disabled=!!state.job}}
function armTimer777(j){clearTimeout(j.timer);const timeout=j.op==='login'?330000:j.op==='generate'?660000:75000;j.timer=setTimeout(()=>{if(state.job===j){rememberFailure777(j);if(finishJob(j)){status('응답 시간 초과 · 저장된 핵심 카드는 유지됩니다.');finishAuto771(j,false,'시간 초과');if(j.op==='session'){state.autoChecking=false;sessionRetries779++;holdAuth789('transient','계정 조회 시간 초과 또는 연결 실패');schedule771(60000)}sync();command('cancel',{},j.id).catch(()=>{})}}},Math.max(j.restored?15000:1000,timeout-(Date.now()-j.start)))}
function recover777(){const j=state.job;if(j?.op==='generate'&&!j.saving)command('studyRecover777',{},j.id).catch(()=>{})}
function restore777(){if(!legacyAllowed7(localStorage))return false;if(state.job||!storageReady771||!window.MoaPeerControl?.request)return false;let x;try{x=JSON.parse(localStorage.getItem(ACTIVE777)||'null')}catch{}if(!x||x.op!=='generate'||!/^\w{1,80}$/.test(x.id)||!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(x.key)||!x.body){write777(ACTIVE777,null);return false}const j={...x,text:'',timer:0,start:Number(x.start)||Date.now(),restored:true,staged:true};state.job=j;if(j.auto&&pending[j.key]){pending[j.key].state='running';persist771()}status('이전 생성 작업 확인 중…');armTimer777(j);recover777();sync();return true}
function persist771(){if(RELAY805)return false;try{let disk={};try{disk=JSON.parse(localStorage.getItem(PREF771)||'{}')||{}}catch{}if(BG785){for(const k of CFG785)if(Object.prototype.hasOwnProperty.call(disk,k))prefs[k]=disk[k];localStorage.setItem(PREF771,JSON.stringify({...disk,...prefs}));}else if(prefs.background785){const next={...disk};for(const k of CFG785)if(Object.prototype.hasOwnProperty.call(prefs,k))next[k]=prefs[k];localStorage.setItem(PREF771,JSON.stringify(next));}else localStorage.setItem(PREF771,JSON.stringify(prefs));if(BG785||!prefs.background785)localStorage.setItem(QUEUE771,JSON.stringify(pending));return true}catch(e){status('자동 학습 저장 공간 확인 · '+e.message);return false}}
// Separate engine preference; never store account credentials or inferred quota here.
const ENGINE7_KEY='moa.study.engine.v7';
const ENGINE7_NAMES=Object.freeze({sol:'기존 Sol 엔진',chatgpt:'ChatGPT',claude:'Claude'});
function readEngine7(storage){
 try{const raw=storage.getItem(ENGINE7_KEY);if(raw===null)return {engine:'sol',valid:true};
 const p=JSON.parse(raw);return p?.version===1&&Object.prototype.hasOwnProperty.call(ENGINE7_NAMES,p.engine)?{engine:p.engine,valid:true}:{engine:null,valid:false};}catch{return {engine:null,valid:false}}
}
function setEngine7(storage,engine,{busy=false}={}){
 if(busy||!Object.prototype.hasOwnProperty.call(ENGINE7_NAMES,engine))return false;
 try{storage.setItem(ENGINE7_KEY,JSON.stringify({version:1,engine}));const result=readEngine7(storage);return result.valid&&result.engine===engine}catch{return false}
}
function legacyAllowed7(storage){const p=readEngine7(storage);return p.valid&&p.engine==='sol'}
function externalAllowed7(storage,provider,verified){const p=readEngine7(storage);return p.valid&&p.engine===provider&&['claude','chatgpt'].includes(provider)&&verified===true}
function engineLabel7(storage){const p=readEngine7(storage);return p.valid?ENGINE7_NAMES[p.engine]:'학습 엔진 설정 오류'}
function engineStatus7(storage){const p=readEngine7(storage);return !p.valid?'학습 엔진 설정 오류 · 생성 중지':p.engine==='sol'?'기존 AI 계정과 모델 사용':ENGINE7_NAMES[p.engine]+' 선택됨 · 기기 연결 및 실행 권한 검증 대기 (자동 전환 안 함)'}
// Candidate: external native host is NOT wired. Do not send or silently fall back.
function engineBusy7(){
 if(relay8Busy||state.job)return true;
 try{for(const key of [LEGACYACTIVE785,'moa.study.active.bg785']){const raw=localStorage.getItem(key);if(raw!==null){const j=JSON.parse(raw);if(j?.op==='generate')return true;}}
 }catch{return true}return false;
}
function chooseEngine7(value){
 if(engineBusy7()||pumping783){status('현재 생성 작업이 끝난 뒤 엔진을 변경해 주세요.');return false;}
 if(!setEngine7(localStorage,value)){status('학습 엔진 설정 저장 실패');return false;}
 status(engineStatus7(localStorage));configure785(true);wake783();sync();return true;
}

// R8: explicit one-photo pilot; same canonical store and UI, no model initiation.
let relay8Busy=false,relay8Status='연결 대기 · 사진 1장 직접 승인 시험',relay8Key='';
let relayAttempt801=0;
function relayLegacyBusy8(){
 if(state.job?.op==='generate'||pumping783)return true;
 try{for(const k of [LEGACYACTIVE785,'moa.study.active.bg785']){const raw=localStorage.getItem(k);if(raw!==null&&JSON.parse(raw)?.op==='generate')return true;}}catch{return true}
 return false;
}
const DEADLINE8=Symbol('relay-js-deadline'),RELAY_JS_DEADLINE_MS8=9000;
function relayDiag8(x){try{const k='moa.relay.diag.v8',a=JSON.parse(localStorage.getItem(k)||'[]');a.push({at:Date.now(),...x});localStorage.setItem(k,JSON.stringify(a.slice(-20)))}catch{}}
const relayHost8=(()=>{
// R5 candidate: local device-side RPC. No network, no automatic invocation, no native binding.
// The host must supply a trusted native media reader + explicit per-provider consent + exclusive
// local writer coordination. No default implementation or ready handshake is supplied.
const fail=code=>Object.assign(new Error(code),{code});
const hex=/^[0-9a-f]{64}$/;const providers=new Set(['claude','chatgpt']);
const sha=async value=>Array.from(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode(JSON.stringify(value))))).map(x=>x.toString(16).padStart(2,'0')).join('');
const req=r=>new Promise((yes,no)=>{r.onsuccess=()=>yes(r.result);r.onerror=()=>no(r.error)});
const done=t=>new Promise((yes,no)=>{t.oncomplete=yes;t.onabort=()=>no(t.error||fail('TX_ABORTED'));t.onerror=()=>no(t.error||fail('TX_FAILED'))});
async function openRelayJournal(){return new Promise((yes,no)=>{const r=indexedDB.open('moa.relay.r5.journal',1);r.onupgradeneeded=()=>r.result.createObjectStore('jobs');r.onsuccess=()=>yes(r.result);r.onerror=()=>no(r.error);r.onblocked=()=>no(fail('JOURNAL_BLOCKED'))})}
function createDeviceAdapter({cards,journal,readScope,readLegacy,readMedia,consent,exclusive,validate,saveCard,canWrite=()=>false,clock=Date.now}){
  if(!cards||!journal||[readScope,readLegacy,readMedia,consent,exclusive,validate,saveCard].some(x=>typeof x!=='function'))throw fail('ADAPTER_NOT_READY');
  let chain=Promise.resolve();
  const store=async(j)=>{const t=journal.transaction('jobs','readwrite'),end=done(t);t.objectStore('jobs').put(j,'current');await end};
  const load=async()=>req(journal.transaction('jobs','readonly').objectStore('jobs').get('current'));
  const read=async k=>{const t=cards.transaction('cards','readonly'),s=t.objectStore('cards');const [count,value]=await Promise.all([req(s.count(k)),req(s.get(k))]);return {exists:count>0,value}};
  function legacyHas(k){const m=readLegacy();if(m===null)return false;if(!m||typeof m!=='object'||Array.isArray(m))throw fail('LEGACY_INVALID');return Object.hasOwn(m,k)}
  const allowed=async p=>{if(!providers.has(p)||await consent(p)!==true)throw fail('CONSENT_REQUIRED');if(await exclusive(p)!==true)throw fail('SOL_WRITER_NOT_QUIESCENT')};
  const rowFor=async k=>{const m=await readScope();if(!(m instanceof Map))throw fail('SCOPE_NOT_READY');const row=m.get(k);if(!row)throw fail('SCOPE_CHANGED');return row};
  const revision=(row,h)=>sha([row.day,row.id,row.updated,row.note,h]);
  async function current(j,p){await allowed(p);const r=await rowFor(j.key),m=await readMedia(r,{hashOnly:true});if(!m||!hex.test(m.originalSha256||'')||await revision(r,m.originalSha256)!==j.revision)throw fail('REVISION_CHANGED');await allowed(p);return r}
  async function match(p,a){const j=await load();if(!j||j.provider!==p||a.id!==j.id||a.revision!==j.revision||a.lease!==j.lease)throw fail('LEASE_MISMATCH');await allowed(p);return j}
  async function claim(p){await allowed(p);const old=await load();if(old&&['leased','ready','committing'].includes(old.status)){if(old.status!=='leased'||old.expires>clock())throw fail('JOB_PENDING');await store({...old,status:'expired',card:null})}
    const rows=await readScope();if(!(rows instanceof Map))throw fail('SCOPE_NOT_READY');for(const [key,row] of rows){if((await read(key)).exists||legacyHas(key))continue;const m=await readMedia(row,{hashOnly:false});if(!m||!hex.test(m.originalSha256||'')||!Array.isArray(m.images)||!m.images.length||!['photo','video'].includes(m.kind))continue;
      const rev=await revision(row,m.originalSha256),j={key,provider:p,id:crypto.randomUUID(),lease:crypto.randomUUID(),revision:rev,status:'leased',expires:clock()+900000};await current(j,p);if((await read(key)).exists||legacyHas(key))continue;await store(j);await allowed(p);return {status:'leased',id:j.id,lease:j.lease,revision:rev,media:{kind:m.kind,originalSha256:m.originalSha256,images:m.images,consent:true}};
    }return {status:'empty'};
  }
  async function submit(p,a){let j=await match(p,a);await current(j,p);if(!validate(a.card)||new TextEncoder().encode(JSON.stringify(a.card)).length>262144)throw fail('R791_SCHEMA_REJECTED');const h=await sha(a.card);if(j.status==='ready'&&j.hash===h)return {status:'ready',id:j.id,revision:j.revision,localWriteVerified:false};if(j.status!=='leased'||j.expires<=clock())throw fail('LEASE_EXPIRED_OR_USED');if((await read(j.key)).exists||legacyHas(j.key))throw fail('EXISTING_CARD_PROTECTED');await store({...j,status:'ready',hash:h,card:structuredClone(a.card)});return {status:'ready',id:j.id,revision:j.revision,localWriteVerified:false}}
  async function commit(p,a){let j=await match(p,a);await current(j,p);if(!['ready','committing','committed'].includes(j.status))throw fail('RESULT_NOT_READY');
    const receipt=()=>({status:'committed',id:j.id,revision:j.revision,localWriteVerified:true,resultHash:j.hash});
    const old=await read(j.key);if(j.status==='committed'){if(!old.exists||await sha(old.value)!==j.hash)throw fail('RECEIPT_CHANGED');return receipt()}
    if(old.exists){if(j.status==='committing'&&await sha(old.value)===j.hash){await current(j,p);await store({...j,status:'committed',card:null});return receipt()}throw fail('EXISTING_CARD_PROTECTED')}
    if(legacyHas(j.key))throw fail('EXISTING_CARD_PROTECTED');if(!validate(j.card)||await sha(j.card)!==j.hash)throw fail('R791_SCHEMA_REJECTED');
    await store({...j,status:'committing'});await current(j,p);if(legacyHas(j.key))throw fail('EXISTING_CARD_PROTECTED');
    // IDB add never overwrites existing primary data, including null or partial records.
    try{await saveCard(j.key,j.card,{mode:'external',job:j.id,hash:j.hash,guard:()=>allowed(p),guardSync:canWrite})}catch(e){throw fail(e?.code==='EXISTING_CARD_PROTECTED'?'EXISTING_CARD_PROTECTED':'CARD_INSERT_CONFLICT')}
    const saved=await read(j.key);if(!saved.exists||await sha(saved.value)!==j.hash)throw fail('LOCAL_READBACK_FAILED');
    // Cross-DB scope cannot be atomic; a changed scope returns no success. Never delete a saved card automatically.
    await current(j,p);await store({...j,status:'committed',card:null});return receipt();
  }
  async function dispatch(p,method,args){try{if(method==='claimLearningJob'&&args&&Object.keys(args).length===0)return await claim(p);if(method==='submitLearningCard')return await submit(p,args);if(method==='commitLearningCard')return await commit(p,args);throw fail('INVALID_REQUEST')}catch(e){return {status:'error',code:/^[A-Z0-9_]{1,64}$/.test(e.code||'')?e.code:'LOCAL_ADAPTER_ERROR'}}}
  // Trusted native host only: cancel staged work on consent withdrawal; never delete local cards.
  return {call(p,m,a){const job=chain.then(()=>dispatch(p,m,a));chain=job.catch(()=>{});return job},
    revoke(){const job=chain.then(async()=>{const j=await load();if(j&&j.status!=='committed')await store({...j,status:'revoked',card:null,lease:null});return {status:'revoked'}});chain=job.catch(()=>{});return job}};
}

// Only an app-owned trusted native host may supply the verified provider state and consent.
// The UI preference is an additional gate, not an authorization or credential.
function createSelectedDeviceAdapter({storage,providerVerified,...deps}){
 if(!storage||typeof providerVerified!=='function'||typeof deps.consent!=='function')throw Error('HOST_NOT_READY');
 const original=deps.consent;
 return createDeviceAdapter({...deps,consent:async provider=>{
   if(!externalAllowed7(storage,provider,await providerVerified(provider)))return false;
   return await original(provider)===true&&externalAllowed7(storage,provider,await providerVerified(provider));
 }});
}

// R8 interactive, single explicit photo, owner-selected provider. Not an inference trigger.
function createRelayHost8({storage,cards,readScope,readLegacy,legacyBusy,validate,saveCard,openJournal=openRelayJournal}) {
 let active=null, epoch=0, serial=Promise.resolve();
 const fail=code=>({status:'error',code});
 const keyPattern=/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/;
 const noncePattern=/^[0-9a-f-]{36}$/i, hashPattern=/^[0-9a-f]{64}$/i;
 const selected=p=>{const x=readEngine7(storage);return x.valid&&x.engine===p&&['claude','chatgpt'].includes(p)};
 const enabled=s=>active===s&&s.epoch===epoch&&selected(s.provider)&&!legacyBusy()&&(!s.autoEpoch||window.MoaRelayNative805?.scopePermitted815?.(s.autoEpoch)===true);
 const sequence=fn=>{const p=serial.then(fn);serial=p.catch(()=>{});return p};
 function revoke(nonce){const s=active;if(!s||s.nonce!==nonce)return Promise.resolve(fail('SESSION_MISMATCH'));active=null;++epoch;return sequence(async()=>{try{if(s.adapter)await s.adapter.revoke();s.journal?.close();return {status:'revoked'}}catch{return fail('REVOKE_FAILED')}})}
 async function init(nonce,provider,key,autoEpoch=""){return sequence(async()=>{
  if(active)return fail('LOCAL_SESSION_ACTIVE');
  if(!noncePattern.test(nonce)||!keyPattern.test(key)||(!autoEpoch&&key.split("|")[1].startsWith("v")))return fail('INVALID_REQUEST');
  if(!selected(provider))return fail('ENGINE_SELECTION_CHANGED');
  if(autoEpoch&&(!RELAY805||provider!=='claude'||!/^[0-9]{1,19}$/.test(autoEpoch)||window.MoaRelayNative805?.scopePermitted815?.(autoEpoch)!==true))return fail('CONSENT_REQUIRED');
  if(legacyBusy())return fail('SOL_WRITER_BUSY');
  const s={nonce,provider,key,epoch:++epoch,snapshot:null,autoEpoch};active=s;let stage='LOCAL_CRYPTO_NOT_READY';
  try{if(await sha('moa-relay-selfcheck')!=='36a27df9b8313e812ec146eb2e2d6635710e2c4a43bc1beae50a849e1c4a8368'||!noncePattern.test(crypto.randomUUID()))throw Error('LOCAL_CRYPTO_NOT_READY');stage='LOCAL_SCOPE_CHECK_FAILED';const scope=await readScope();if(!enabled(s)||!(scope instanceof Map)||!scope.has(key))throw Error('SCOPE_CHANGED');
   stage='CARD_DB_NOT_READY';const db=cards();if(!db)throw Error('CARD_DB_NOT_READY');stage='LOCAL_JOURNAL_OPEN_FAILED';const journal=await openJournal();s.journal=journal;if(!enabled(s))throw Error('CONSENT_REQUIRED');
   stage='LOCAL_ADAPTER_CREATE_FAILED';const adapter=createSelectedDeviceAdapter({storage,cards:db,journal,readScope:async()=>{s.stage="SCOPE";const all=await readScope();s.stage="ADAPTER";if(!(all instanceof Map))throw Error('SCOPE_NOT_READY');return new Map(all.has(key)?[[key,all.get(key)]]:[])},readLegacy,
    providerVerified:p=>enabled(s)&&p===provider,consent:p=>enabled(s)&&p===provider,exclusive:p=>enabled(s)&&p===provider,canWrite:()=>enabled(s),
    readMedia:async(row,opts)=>{if(!enabled(s)||row.day+'|'+row.id!==key||!s.snapshot)throw Error('MEDIA_NOT_READY');return opts.hashOnly?{originalSha256:s.snapshot.originalSha256}: {kind:s.snapshot.kind,originalSha256:s.snapshot.originalSha256,images:[{nativeAttachmentPending:true}]}},validate,saveCard});
   s.adapter=adapter;stage='LOCAL_JOURNAL_RESET_FAILED';await adapter.revoke(); // discard previous uncommitted grant, preserve saved cards
   if(!enabled(s)){active=null;journal.close();return fail('CONSENT_REQUIRED')}
   return {status:'ready'};
  }catch(e){if(active===s)active=null;try{s.journal?.close()}catch{}return fail(['SCOPE_CHANGED','CONSENT_REQUIRED','CARD_DB_NOT_READY'].includes(e?.message)?e.message:stage)}
 })}
 async function call(nonce,provider,method,args,snapshot){return sequence(async()=>{
  const s=active;if(!s||s.nonce!==nonce||s.provider!==provider||!enabled(s))return fail('CONSENT_REQUIRED');
  if(!snapshot||snapshot.kind!==(s.key.split('|')[1].startsWith('v')?'video':'photo')||!hashPattern.test(snapshot.originalSha256)||!['claimLearningJob','submitLearningCard','commitLearningCard'].includes(method))return fail('INVALID_REQUEST');
  s.snapshot={kind:snapshot.kind,originalSha256:snapshot.originalSha256};s.stage='ADAPTER';const t0=Date.now();let timer;
  try{const deadline=new Promise(res=>{timer=setTimeout(()=>res(DEADLINE8),RELAY_JS_DEADLINE_MS8)});const result=await Promise.race([s.adapter.call(provider,method,args),deadline]);
   if(result===DEADLINE8){const code='LOCAL_JS_DEADLINE_'+(s.stage==='SCOPE'?'SCOPE':'ADAPTER');relayDiag8({method,code,ms:Date.now()-t0});if(active===s){active=null;++epoch;try{s.journal?.close()}catch{}}return fail(code)}
   relayDiag8({method,code:String(result?.code||result?.status||''),ms:Date.now()-t0});return enabled(s)?result:fail('CONSENT_REQUIRED');
  }finally{clearTimeout(timer);s.snapshot=null}
 })}
 return Object.freeze({init,call,revoke,isActive:()=>!!active});
}

 return createRelayHost8({storage:localStorage,cards:()=>storageReady771?studyDB771:null,
 readScope:async()=>{if(!storageReady771||!studyDB771||typeof window.MoaStudyCurated783!=='function')throw Error('STORAGE_NOT_READY');return normalize783(await window.MoaStudyCurated783())},
 readLegacy:()=>{const raw=localStorage.getItem(K);return raw===null?null:JSON.parse(raw)},legacyBusy:relayLegacyBusy8,validate:completeGenerated811,saveCard:save});
})();
// R815: inventory for the native isolated relay worker; never an authorization.
// Every claim/write continues to use the original canonical scope and readback.
async function autorunInventory815({readScope,readKeys,readLegacy,stillAllowed,limit=100000}){
 const permitted=()=>{if(stillAllowed()!==true)throw Object.assign(Error('CONSENT_REQUIRED'),{code:'CONSENT_REQUIRED'})};
 const mirror=()=>{const x=readLegacy();if(x===null)return Object.create(null);if(!x||typeof x!=='object'||Array.isArray(x))throw Object.assign(Error('LEGACY_INVALID'),{code:'LEGACY_INVALID'});return x};
 const snapshot=m=>JSON.stringify([...m.entries()].map(([k,v])=>[k,v.day,v.id,v.updated,v.note]).sort((a,b)=>a[0].localeCompare(b[0])));
 permitted();const first=await readScope();if(!(first instanceof Map))throw Error('SCOPE_NOT_READY');
 const legacyA=mirror(),legacySig=JSON.stringify(legacyA),keys=await readKeys();if(!(keys instanceof Set))throw Error('CARD_DB_NOT_READY');
 const latest=await readScope(),legacyB=mirror();permitted();
 if(!(latest instanceof Map)||snapshot(first)!==snapshot(latest)||legacySig!==JSON.stringify(legacyB))throw Object.assign(Error('SCOPE_CHANGED'),{code:'SCOPE_CHANGED'});
 let pending=0,videoPending=0,selected=null;
 for(const [key,row] of latest){
  if(key!==row.day+'|'+row.id||!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(key)||keys.has(key)||Object.hasOwn(legacyB,key))continue;
  if(row.id.startsWith('v'))videoPending++; // Existing native reader sends three ordered JPEG frames, not original video.
  pending++;if(!selected||key.localeCompare(selected)<0)selected=key;
 }
 permitted();
 if(!Number.isInteger(limit)||limit<1||limit>100000)throw Error('INVALID_LIMIT');
 return {status:'inventory',pending:Math.min(pending,limit),videoPending,selected};
}
async function relayInventory815(data){
 const allowed=()=>RELAY805&&storageReady771&&!!studyDB771&&typeof window.MoaStudyCurated783==='function'&&readEngine7(localStorage).engine==='claude'&&readEngine7(localStorage).valid&&!relayLegacyBusy8()&&window.MoaRelayNative805?.scopePermitted815?.(String(data.epoch||''))===true;
 return autorunInventory815({stillAllowed:allowed,readScope:async()=>normalize783(await window.MoaStudyCurated783()),readLegacy:()=>{const raw=localStorage.getItem(K);return raw===null?null:JSON.parse(raw)},readKeys:()=>new Promise((yes,no)=>{const t=studyDB771.transaction('cards','readonly'),q=t.objectStore('cards').getAllKeys();q.onsuccess=()=>yes(new Set(q.result));q.onerror=()=>no(q.error);t.onabort=()=>no(t.error||Error('CARD_READ_ABORTED'))})});
}

const relayResults803=new Map();
function relayTake803(rid){const x=relayResults803.get(rid);if(!x||Date.now()-x.at>20000){relayResults803.delete(rid);return null}relayResults803.delete(rid);return JSON.stringify(x.result)}
function relayClear803(rid){relayResults803.delete(rid)}
async function relayNative8(op,rid,data){
 if(typeof rid!=='string'||!/^[0-9a-f-]{36}$/i.test(rid))return;
 if((BG785&&!RELAY805)||(!RELAY805&&!relay8Busy)){const lost={status:'error',code:'LOCAL_SESSION_LOST'};relayDiag8({op,code:lost.code,ms:0});if(RELAY805){try{window.MoaRelayNative805.reply(rid,JSON.stringify(lost))}catch{}}else if(relayResults803.size<8)relayResults803.set(rid,{at:Date.now(),result:lost});return;}
 let result={status:'error',code:'LOCAL_ADAPTER_ERROR'};
 try{
  if(op==='inventory815')result=await relayInventory815(data);
  else if(op==='init'){if(RELAY805){relay8Key=data.key;relay8Busy=true;}result=data.key===relay8Key?await relayHost8.init(data.nonce,data.provider,data.key,String(data.autoEpoch||"")):{status:'error',code:'PHOTO_SELECTION_CHANGED'}}
  else if(op==='call')result=await relayHost8.call(data.nonce,data.provider,data.method,data.args,data.snapshot);
  if(result.status==='committed'){
   // Share original Sol publication only after adapter readback. No second write.
   try{localStorage.setItem(BGREV785,String(Date.now())+'|'+relay8Key)}catch{};const savedKey=relay8Key;void (async()=>{try{const lesson=await readCard785(savedKey);if(completeGenerated811(lesson))publishStudy811(savedKey,lesson,{external:true});if(!RELAY805){bgReloadAt785=0;await reloadForeground785();void refresh787(true)}}catch{}})();
  }
 }catch(e){result={status:'error',code:typeof e?.code==='string'&&/^[A-Z0-9_]{1,64}$/.test(e.code)?e.code:'LOCAL_JS_RPC_FAILED'}}
 if(RELAY805){
  // Return actual durable adapter receipt before any UI refresh work.
  try{window.MoaRelayNative805.reply(rid,JSON.stringify(result));}catch{}return;
 }
 for(const [k,x] of relayResults803)if(Date.now()-x.at>20000)relayResults803.delete(k);
 if(relayResults803.size<8)relayResults803.set(rid,{at:Date.now(),result});
}
function relayWorkerReady805(){return RELAY805&&storageReady771&&!!studyDB771&&typeof window.MoaStudyCurated783==='function'&&!!window.MoaRelayNative805;}
function relayRevoke8(nonce){return relayHost8.revoke(nonce)}
function safeRelayCode801(e){return typeof e?.code==='string'&&/^[A-Z0-9_]{1,64}$/.test(e.code)?e.code:'RELAY_BRIDGE_ERROR'}
const relayStatusLabels8={
 LOCAL_WORKER_ACTIVITY_GONE:'승인 화면이 종료됨',LOCAL_WORKER_FOCUS_TIMEOUT:'승인 후 모아 화면 복귀 대기 시간 초과',LOCAL_WORKER_COMPONENT_MISSING:'학습 서비스 등록 확인 실패',LOCAL_WORKER_START_SECURITY:'학습 서비스 시작 권한 거부',LOCAL_WORKER_START_OS_RESTRICTED:'Android가 학습 서비스 시작을 제한함',LOCAL_WORKER_START_EXCEPTION:'학습 서비스 시작 중 오류',LOCAL_WORKER_FOREGROUND_SECURITY:'학습 서비스 알림 실행 권한 거부',LOCAL_WORKER_INIT_FAILED:'학습 서비스 초기화 실패',LOCAL_WORKER_PAGE_ERROR:'학습 작업 화면 로드 실패',LOCAL_WORKER_RENDER_GONE:'학습 작업 화면 프로세스 종료',LOCAL_WORKER_READY_TIMEOUT:'학습 작업 화면 준비 시간 초과',
 LOCAL_WORKER_START_FAILED:'백그라운드 학습 서비스 시작 실패',LOCAL_WORKER_STOPPED:'백그라운드 학습 서비스 종료',LOCAL_CRYPTO_NOT_READY:'학습 데이터 해시 기능 준비 실패',
 MEDIA_PERMISSION_DENIED:'선택 사진 접근 권한 없음',MEDIA_FILE_UNAVAILABLE:'선택 사진 파일을 읽을 수 없음',IMAGE_DECODE_FAILED:'선택 사진 디코딩 실패',MEDIA_IO_FAILED:'사진 읽기 실패',LOCAL_WEBVIEW_RPC_TIMEOUT:'모아 내부 학습 응답 시간 초과',LOCAL_SESSION_LOST:'기기 연결 상태 초기화됨 · 다시 연결 필요',LOCAL_JS_DEADLINE_SCOPE:'등록 사진 목록 확인 지연',LOCAL_JS_DEADLINE_ADAPTER:'학습 저장소 처리 지연 · 저장 결과 확인 필요',LOCAL_NATIVE_ADAPTER_FAILED:'기기 학습 처리 실패',

 RELAY_BRIDGE_QUEUE_TIMEOUT:'기존 연결 작업 종료 대기 시간 초과',
 RELAY_BRIDGE_ACK_TIMEOUT:'안드로이드 연결 요청 응답 시간 초과',
 RELAY_BRIDGE_NATIVE_REJECTED:'안드로이드가 연결 요청을 거부함',
 RELAY_BRIDGE_INVALID:'연결 명령 형식 오류',
 RELAY_BRIDGE_QUEUE_FULL:'외부 AI 연결 요청이 이미 대기 중',
 RELAY_BRIDGE_MISSING:'안드로이드 연결 모듈 준비 실패',
 RELAY_BRIDGE_ERROR:'기기 연결 명령 처리 실패',
 RELAY_OPEN_EXPIRED:'기기 연결 요청 시간 만료',
 RELAY_ACTIVITY_NOT_READY:'모아 화면이 활성 상태가 아님',
 RELAY_ORIGIN_DENIED:'모아 내부 화면 인증 실패',
 RELAY_NATIVE_EXCEPTION:'안드로이드 내부 연결 준비 실패',
 RELAY_ALREADY_OPEN:'이미 연결 승인창이 열려 있음',
 RELAY_CONSENT_PENDING:'사진 전송 승인 대기',
 RELAY_CREDENTIAL_SAVED:'기기 인증키 자동 재사용 · 로컬 학습 저장소 준비 중',
 RELAY_CREDENTIAL_UNAVAILABLE:'저장된 기기 인증키 확인 필요',

 LOCAL_ADAPTER_READY:'학습 저장소 준비 완료 · 서버 접속 중',
 LOCAL_SESSION_ACTIVE:'기존 외부 AI 세션이 남아 있음 · 연결 종료 후 다시 시도',
 ENGINE_SELECTION_CHANGED:'학습 AI 선택이 변경됨',
 LOCAL_SCOPE_CHECK_FAILED:'등록 사진 목록 확인 실패',
 SCOPE_CHANGED:'선택한 등록 사진을 찾을 수 없음',
 CARD_DB_NOT_READY:'학습 저장소가 아직 준비되지 않음',
 LOCAL_JOURNAL_OPEN_FAILED:'외부 AI 작업 기록 저장소 열기 실패',
 LOCAL_JOURNAL_RESET_FAILED:'외부 AI 작업 기록 초기화 실패',
 LOCAL_ADAPTER_CREATE_FAILED:'외부 AI 로컬 어댑터 생성 실패',
 PHOTO_SELECTION_CHANGED:'선택한 사진이 변경됨',
 LOCAL_ADAPTER_TIMEOUT:'모아 내부 응답 시간 초과',
 CONSENT_REQUIRED:'전송 승인 상태가 변경됨',
 FAIL_DEVICE_AUTH:'기기 전용 인증키 서버 거부',
 FAIL_DEVICE_ALREADY_CONNECTED:'기존 기기 세션 연결 중 · 종료 후 재시도',
 FAIL_RELAY_UNAVAILABLE:'서버 기기 연결 기능 사용 불가',
 FAIL_DNS:'서버 주소 DNS 연결 실패',
 FAIL_TLS:'보안 TLS 연결 실패',
 FAIL_NETWORK_TIMEOUT:'서버 응답 시간 초과',
 FAIL_REMOTE_CLOSED:'서버가 연결을 종료함',
 FAIL_LOCAL_ADAPTER:'기기 어댑터 준비 실패',
 FAIL_WEBSOCKET_HANDSHAKE:'서버 WebSocket 연결 승인 실패',
 FAIL_NETWORK:'서버 네트워크 연결 실패',
LOCAL_ADAPTER_PREPARING:'로컬 학습 저장소 확인 중',TRANSPORT_CONNECTED:'기기 서버 연결 · 권한 확인 중',LOCAL_ADAPTER_CONNECTED:'기기 연결됨 · AI에서 학습 요청 필요 (자동 실행 아님)',SESSION_DISCONNECTED:'기기 연결 끊김',SESSION_STOPPED:'연결 종료 · 기존 카드는 유지',LOCAL_ADAPTER_NOT_READY:'기기 연결 준비 실패',SOL_WRITER_BUSY:'기존 학습 작업 종료 후 다시 시도',INVALID_REQUEST:'사진 선택 또는 연결 설정 오류',CANCELLED:'사진 전송 승인 취소'};
function handleRelayStatus8(e){relay8Status=(relayStatusLabels8[e.code]||'연결 상태 확인 필요')+' ['+e.code+']';if(!['RELAY_CONSENT_PENDING','RELAY_CREDENTIAL_SAVED','LOCAL_ADAPTER_PREPARING','LOCAL_ADAPTER_READY','TRANSPORT_CONNECTED','LOCAL_ADAPTER_CONNECTED'].includes(e.code)){relay8Busy=false;relay8Key=''}syncSettings785();}
async function listRelay8(control){
 if(relay8Busy)return;control.replaceChildren();const none=el('option','사진 선택');none.value='';control.append(none);
 try{if(!storageReady771||!studyDB771)throw Error();const scope=normalize783(await window.MoaStudyCurated783()),legacy=JSON.parse(localStorage.getItem(K)||'{}');if(!legacy||typeof legacy!=='object'||Array.isArray(legacy))throw Error();
  const keys=await new Promise((yes,no)=>{const t=studyDB771.transaction('cards','readonly'),q=t.objectStore('cards').getAllKeys();q.onsuccess=()=>yes(new Set(q.result));q.onerror=()=>no(q.error)});
  let n=0;for(const [key,row] of scope){if(n>=250)break;if(row.id.startsWith('v')||keys.has(key)||Object.hasOwn(legacy,key))continue;const o=el('option',row.day+' / 사진 '+row.id);o.value=key;control.append(o);n++}
  relay8Status=n?'미생성 사진 '+n+'개 (최대 250개) · 한 장만 승인':'전송할 미생성 사진 없음';
 }catch{relay8Status='실제 등록 및 저장소 확인 실패'}syncSettings785();
}
async function openRelay8(control){
 const p=readEngine7(localStorage).engine,key=control.value;
 if(relay8Busy)return;
 if(relayLegacyBusy8()){relay8Status='기존 학습 작업 종료 대기 [SOL_WRITER_BUSY]';syncSettings785();return}
 if(!['claude','chatgpt'].includes(p)||!/^\d{4}-\d{2}-\d{2}\|\d{1,18}$/.test(key)){relay8Status='외부 AI와 사진 한 장을 선택해 주세요 [INVALID_REQUEST]';syncSettings785();return}
 const attempt=++relayAttempt801;relay8Busy=true;relay8Key=key;relay8Status='등록 사진 확인 · 연결 준비 중';syncSettings785();
 try{
  let scope;try{scope=normalize783(await window.MoaStudyCurated783())}catch{throw Object.assign(Error('scope'),{code:'LOCAL_SCOPE_CHECK_FAILED'})}
  if(!scope.has(key))throw Object.assign(Error('scope'),{code:'SCOPE_CHANGED'});
  if(legacyAllowed7(localStorage)||readEngine7(localStorage).engine!==p)throw Object.assign(Error('engine'),{code:'ENGINE_SELECTION_CHANGED'});
  if(attempt!==relayAttempt801)return;
  relay8Status='기기 연결 요청 대기 · 기존 동기화 명령 이후 자동 연결';syncSettings785();const [day,media]=key.split('|');await command('relayOpen8',{provider:p,day,media});
 }catch(e){if(attempt!==relayAttempt801)return;relay8Busy=false;relay8Key='';const code=safeRelayCode801(e);relay8Status=(relayStatusLabels8[code]||'기기 연결 요청 실패')+' ['+code+']';syncSettings785()}
}
let externalActionBusy815=false;
async function requestExternal815(action){
 if(externalActionBusy815||!['approve','off'].includes(action))return;
 if(action==='approve'&&readEngine7(localStorage).engine!=='claude')return;
 externalActionBusy815=true;syncSettings785();
 try{
  await command('bgConfig785',{engine815:readEngine7(localStorage).engine||'',enabled:!!(prefs.auto&&prefs.background785&&legacyAllowed7(localStorage)),wifi:!!prefs.wifi785,charge:!!prefs.charge785,interactive:!document.hidden&&!state.job,wantWork:true,externalAction815:action});
 }catch(e){relay8Status='자동 학습 설정 요청 실패 · '+safeRelayCode801(e);}
 finally{externalActionBusy815=false;bgCfgKey785='';configure785();syncSettings785();}
}
function makeRelayPanel8(){const panel=el('div');panel.id='moa-r8-relay';panel.style.cssText='display:grid;gap:8px;min-width:0';const info=el('small'),pick=el('select');pick.setAttribute('aria-label','연결 시험 대상 사진');const opt=el('option','사진 목록 조회 후 선택');opt.value='';pick.append(opt);const list=button('미생성 사진 조회',()=>void listRelay8(pick)),start=button('선택 사진 1장 · 외부 AI 연결',()=>void openRelay8(pick)),stop=button('외부 AI 연결 종료',()=>{void command('relayStop8').catch(()=>{relay8Status='종료 요청 실패';syncSettings785()})});panel.append(el('strong','외부 AI 연결 시험'),info,list,pick,start,stop,el('small','저장된 기기 인증키는 자동 재사용합니다. 승인한 사진 한 장만 전송하며 AI에서 직접 학습 요청이 필요합니다. 자동 실행·영상·무료 계정은 미검증 상태입니다.'));const pilot=el('div'),pilotStatus=el('small'),pilotOn=button('Claude 최초 범위 승인 · 자동 학습 ON',()=>void requestExternal815('approve')),pilotOff=button('자동 학습 OFF · 승인 철회',()=>void requestExternal815('off'));pilot.style.cssText='display:grid;gap:8px;min-width:0';pilot.append(el('strong','Claude 자동 학습 · 시범'),pilotStatus,pilotOn,pilotOff,el('small','등록 미생성 사진·영상만 · 하루 1회, 1건. 영상은 순서 있는 축소 프레임만 전송합니다. 기존 구독 사용량 사용. 서버 실증 및 pilot 설정 필요.'));panel.prepend(pilot);return {panel,info,pick,list,start,stop,pilot,pilotStatus,pilotOn,pilotOff};}

const INBOX779='moa.study.commit-inbox.v779';const MAX_AUTO779=5;let sessionRetries779=0,sessionBlocked781=false;
function autoModel781(){const mode=prefs.autoModelMode781||'sol';if(mode==='selected')return state.models.find(m=>m.slug===prefs.model)?.slug||'';const exact=x=>String(x||'').toLowerCase().replace(/[^a-z0-9]/g,'')==='gpt62sol';return state.models.find(m=>exact(m.slug)||exact(m.label))?.slug||''}
function missing781(x){return subjectCards(x).filter(a=>!subjectEn773(a)||discovery773(a).length<3).map(a=>a.id)}

// R783 registered-only reconciliation. The authoritative source is family-diary curated,
// not the current screen, gallery index, automatic entries, or remote timeline.
let registered783=null,scanAt783=0,scanDirty783=true,pumping783=false,scopeError783='',stats783=null;
const SCAN783=60000, BATCH783=24;
function normalize783(rows){
 if(!Array.isArray(rows))throw Error('등록 달력 목록 확인 실패');
 const found=new Map();
 for(const row of rows){
  if(!row||row.selectionMode==='automatic'||!/^\d{4}-\d{2}-\d{2}$/.test(String(row.day||'')))continue;
  const hidden=new Set((Array.isArray(row.removedMediaIds)?row.removedMediaIds:[]).map(String)),notes=new Map();
  const ids=new Set((Array.isArray(row.photoIds)?row.photoIds:[]).map(String));
  for(const m of Array.isArray(row.moments)?row.moments:[]){
   if(!m||!Array.isArray(m.photoIds))continue;
   const t=new Date(Number(m.at));
   if(!Number.isFinite(t.getTime()))continue;
   const day=t.getFullYear()+'-'+String(t.getMonth()+1).padStart(2,'0')+'-'+String(t.getDate()).padStart(2,'0');
   if(day!==row.day)continue;
   for(const raw of m.photoIds){const id=String(raw);ids.add(id);if(typeof m.note==='string'&&m.note.trim())notes.set(id,(notes.get(id)||'')+'\n'+m.note.trim())}
  }
  for(const id of ids){
   if(!/^v?[0-9]{1,18}$/.test(id)||hidden.has(id))continue;
   const key=row.day+'|'+id,note=[typeof row.body==='string'?row.body:'',notes.get(id)||''].filter(Boolean).join('\n').slice(0,12000);
   found.set(key,{day:row.day,id,note,updated:Number(row.updatedAt)||Date.parse(row.day+'T12:00:00')||0});
  }
 }
 return found;
}
function classify783(m){
 m=String(m||'');
 if(/사용자 중지|사용자 취소|^취소$/.test(m))return 'paused';
 if(/사용량|요청 제한|quota|rate.limit|HTTP 429\b/i.test(m))return 'quota';
 if(/권한|인증|계정 연결|계정을 연결|HTTP (?:401|403)\b/i.test(m))return 'auth';
 if(/모델을 선택|모델을 다시|모델을 사용할 수 없|모델 설정/.test(m))return 'model';
 if(/저장 공간|저장 실패|저장소/i.test(m))return 'storage';
 if(/미디어 ID 오류|원본 사진·영상만 지원|원본.*(?:없|찾을 수 없)|파일.*(?:없|찾을 수 없)/i.test(m))return 'source';
 return retryable779(m)?'transient':'other';
}
function delay783(q,kind,now){
 if(kind==='paused'){q.state='paused';q.nextAt=0;return}
 if(kind==='auth'||kind==='model'){q.state='blocked';q.nextAt=0;return}
 q.state='pending';
 if(kind==='quota'){prefs.quotaUntil783=Math.max(Number(prefs.quotaUntil783)||0,now+3600000);q.nextAt=prefs.quotaUntil783;return}
 if(kind==='storage'||kind==='source'||kind==='other'){q.nextAt=now+(kind==='source'?21600000:3600000);return}
 const a=Math.max(1,Number(q.attempt)||1);
 if(a>=MAX_AUTO779){q.attempt=0;q.nextAt=now+1800000;return}
 q.nextAt=now+[15000,60000,180000,600000][Math.min(3,a-1)];
}
function migrateQueue783(now){
 let changed=false;
 for(const [k,q] of Object.entries(pending)){
  if(!registered783?.has(k)||!q||typeof q!=='object')continue;
  if(q.state==='failed'&&!q.policy783){q.policy783=true;q.kind783=classify783(q.error);delay783(q,q.kind783,now);changed=true}
 }
 return changed;
}
function tally783(){
 if(!registered783)return null;
 let done=0,partial=0,missing=0,running=0,waiting=0,blocked=0,delayed=0;
 for(const [k] of registered783){
  if(complete779(state.lessons[k])){done++;continue}
  if(validLesson(state.lessons[k]))partial++;else missing++;
  const q=pending[k];
  if(q?.state==='running')running++;
  else if(q?.state==='blocked'||q?.state==='paused'||q?.state==='failed')blocked++;
  else if(q?.nextAt>Date.now())delayed++;
  else waiting++;
 }
 return {total:registered783.size,done,partial,missing,running,waiting,blocked,delayed};
}
function wake783(){scanDirty783=true;if(!BG785)configure785();schedule771(100)}
function reconcile783(now){
 let changed=migrateQueue783(now);
 // Only after a successful authoritative snapshot. Never erase any learning card.
 for(const [k,q] of Object.entries(pending)){
  if(!q||typeof q!=='object'||q.state!=='running'&&(!registered783.has(k)||complete779(state.lessons[k]))){delete pending[k];changed=true}
 }
 let slots=Math.max(0,BATCH783-Object.entries(pending).filter(([k,q])=>registered783.has(k)&&(q.state==='running'||q.state==='pending'&&!(q.nextAt>now))).length);
 // Newly committed days first. No photo decoding, gallery scan or AI request here.
 for(const [k,r] of [...registered783].sort((a,b)=>b[1].updated-a[1].updated||b[0].localeCompare(a[0]))){
  if(slots<=0)break;
  if(pending[k]||complete779(state.lessons[k]))continue;
  pending[k]={day:r.day,id:r.id,note:'',state:'pending',attempt:0,policy783:true,nextAt:0,needsDiscovery:!!seed777(k,'all')};slots--;changed=true;
 }
 if(changed&&!persist771())throw Error('자동 학습 작업 저장 실패');
 stats783=tally783();
}
async function scan783(){
 if(!storageReady771||!studyDB771)throw Error('학습 카드 저장소 확인 필요');
 if(typeof window.MoaStudyCurated783!=='function')throw Error('직접 추가 달력 연결 대기');
 const now=Date.now();
 if(!registered783||scanDirty783||now-scanAt783>=SCAN783){
  const begin=Date.now();scanDirty783=false;
  try{registered783=normalize783(await window.MoaStudyCurated783());scanAt783=Date.now();prefs.lastScanMs783=scanAt783-begin;scopeError783=''}catch(e){scanDirty783=true;registered783=null;throw e}
 }
 reconcile783(now);
}

function readQueue785(){try{const x=JSON.parse(localStorage.getItem(QUEUE771)||'{}');if(x&&typeof x==='object'&&!Array.isArray(x)){pending=x;if(!BG785&&!prefs.background785)for(const q of Object.values(pending))if(q?.state==='running')q.state='pending'}}catch{}}
function readConfig785(){
 try{const disk=JSON.parse(localStorage.getItem(PREF771)||'{}');for(const k of CFG785)if(Object.prototype.hasOwnProperty.call(disk,k))prefs[k]=disk[k];return true}catch{return false}
}
function legacyKey785(){try{return JSON.parse(localStorage.getItem(LEGACYACTIVE785)||'null')?.key||''}catch{return ''}}
function configure785(retry=false){
 if(BG785||!window.MoaPeerControl?.request)return;if(bgCfgBusy785){if(retry)bgKick789=true;return;}
 const body={engine815:readEngine7(localStorage).engine||'',enabled:!!(prefs.auto&&prefs.background785&&legacyAllowed7(localStorage)),wifi:!!prefs.wifi785,charge:!!prefs.charge785,retry:!!retry,interactive:!document.hidden&&!state.job,wantWork:!!retry||!observed787||observed787.done<observed787.total};
 const k=[body.engine815,body.enabled,body.wifi,body.charge,body.interactive,body.wantWork].join('|'),now=Date.now();
 if(!retry&&k===bgCfgKey785&&now-bgCfgAt785<5000)return;
 bgCfgBusy785=true;bgCfgAt785=now;bgCfgKey785=k;
 command('bgConfig785',body).catch(()=>{bgCfgKey785='';bgNative785={error:'백그라운드 예약 연결 대기'}}).finally(()=>{bgCfgBusy785=false;autoStatus771();if(bgKick789){bgKick789=false;configure785(true)}});
}
function invalidateBackground785(day){if(BG785)return;scanDirty783=true;if((prefs.auto&&prefs.background785)||readEngine7(localStorage).engine==='claude')command('bgInvalidate785',{day:String(day||'')}).catch(()=>{});wake783()}
async function readCard785(k){if(!studyDB771)return null;return await new Promise((resolve,reject)=>{const tx=studyDB771.transaction('cards','readonly'),r=tx.objectStore('cards').get(k);r.onsuccess=()=>resolve(r.result||null);r.onerror=()=>reject(r.error);tx.onabort=()=>reject(tx.error||Error('학습 읽기 중단'))})}
async function reloadForeground785(){
 if(BG785||!studyDB771)return;
 const rev=localStorage.getItem(BGREV785)||'',now=Date.now();
 if(rev!==bgRevision785||now-bgReloadAt785>60000){
  const rows=await new Promise((resolve,reject)=>{const tx=studyDB771.transaction('cards','readonly'),r=tx.objectStore('cards').openCursor(),a={};r.onsuccess=()=>{const c=r.result;if(c){if(typeof c.key==='string'&&validLesson(c.value))a[c.key]=c.value;c.continue()}};tx.oncomplete=()=>resolve(a);tx.onerror=()=>reject(tx.error);tx.onabort=()=>reject(tx.error||Error('학습 다시 읽기 중단'))});
  const k=state.view?key(state.view):'',before=state.lessons[k],after=rows[k];state.lessons={...state.lessons,...rows};bgRevision785=rev;bgReloadAt785=now;
  if(k&&after&&JSON.stringify(before)!==JSON.stringify(after)&&!state.voice)render();
 }
 readQueue785();
 try{const raw=localStorage.getItem(BGMODELS785)||'',m=JSON.parse(raw||'null');if(raw!==bgModelsSeen785&&m&&Date.now()-m.at<1800000&&Array.isArray(m.models)&&!state.job){bgModelsSeen785=raw;state.models=m.models;state.modelRevision++;state.model=state.models.some(a=>a.slug===prefs.model)?prefs.model:(state.models[0]?.slug||'');state.connected=!!m.connected;sync()}}catch{}
}
async function allowedRegistration785(k){const [day,id]=String(k).split('|');return normalize783(await window.MoaStudyCurated783(day)).has(day+'|'+id)}
const AUTH789='moa.study.auth.failure.v789';
let bgKick789=false;
function authHold789(){try{const x=JSON.parse(localStorage.getItem(AUTH789)||'null');return x&&['auth','quota','transient'].includes(x.kind)&&Number(x.until)>Date.now()?x:null}catch{return null}}
function authUntil789(){return authHold789()?.until||0}
function clearAuth789(){try{localStorage.removeItem(AUTH789)}catch{}prefs.authCheckAfter783=0;sessionBlocked781=false;sessionRetries779=0}
function holdAuth789(kind,message){kind=kind==='quota'?'quota':kind==='auth'?'auth':'transient';const old=authHold789(),until=Date.now()+(kind==='quota'?3600000:kind==='auth'?1800000:60000);if(old?.kind==='quota'&&old.until>until)return;try{localStorage.setItem(AUTH789,JSON.stringify({kind,until,message:String(message||'').slice(0,120)}))}catch{}}
function stopReason789(){const now=Date.now(),hold=authHold789(),t=tally783();if(!prefs.auto||!prefs.background785)return '자동 생성 OFF';if(scopeError783)return '등록 확인 오류 · '+scopeError783;if(Number(prefs.quotaUntil783)>now||hold?.kind==='quota')return 'AI 사용량 제한 해제 대기';if(!state.connected&&hold)return (hold.kind==='auth'?'계정 인증 확인 대기':'계정 연결 재시도 대기')+' · '+hold.message;if(state.connected&&!autoModel781())return '선택한 AI 모델 확인 필요';if(t&&t.done===t.total)return '직접 등록 학습 모두 완료';return '다음 생성 대상 / 재시도 대기'}
function bgDelay785(){
 const now=Date.now();
 if(!prefs.auto||!prefs.background785)return -1;
 if(Number(prefs.quotaUntil783)>now)return Math.max(1000,prefs.quotaUntil783-now);
 if(!state.connected&&authUntil789()>now)return Math.max(1000,authUntil789()-now);
 if(scopeError783)return 900000;
 if(!registered783)return 30000;
 const legacy=legacyKey785(),rows=Object.entries(pending).filter(([k,q])=>k!==legacy&&registered783.has(k)&&!complete779(state.lessons[k])&&q.state==='pending');
 if(rows.some(([,q])=>!(q.nextAt>now)))return 2000;
 if(rows.length)return Math.max(1000,Math.min(...rows.map(([,q])=>Math.max(1000,(q.nextAt||0)-now))));
 const t=tally783();
 return t&&t.done<t.total?1800000:900000; // bounded no-AI reconciliation catches later committed media
}
function backgroundNotice789(){const t=tally783(),j=state.job;return (j?.op==='generate'?(j.nativeSeen789?'학습 생성 · ':'학습 요청 준비 · ')+lastStatus777:j?.op==='session'?'AI 계정과 모델 확인 중':stage787)+(t?' · 완료 '+t.done+'/'+t.total:'')}
function invalidateScope789(){scanDirty783=true;bgScopeReady785=false}
function backgroundTick785(){
 if(!BG785||RELAY805)return 'stop';worker787();
 if(!readConfig785()||!prefs.auto||!prefs.background785)return 'stop';
 if(!legacyAllowed7(localStorage)&&!state.job){worker787(engineStatus7(localStorage));return 'stop';}
 if(!storageReady771){worker787('학습 저장소 준비 중');return 'loading';}
 if(state.job){
  if(state.job.restored&&Date.now()-bgRecoverAt785>10000){bgRecoverAt785=Date.now();recover777()}
  return 'running';
 }
 if(pumping783)return 'working';
 // Continue the next registered job in the same bounded OS worker/session.
 try{const retry=localStorage.getItem(BGRETRY785)||'';if(retry&&retry!==bgRetrySeen785){bgRetrySeen785=retry;retryAll783();localStorage.removeItem(BGRETRY785)}}catch{}
 if(bgScopeReady785){
  const now=Date.now(),t=tally783();
  if(!scanDirty783&&(scopeError783||Number(prefs.quotaUntil783)>now||(!state.connected&&authUntil789()>now)||state.connected&&!autoModel781()||t&&t.done===t.total)){const reason=stopReason789();worker787(reason);return 'done:'+Math.max(1000,bgDelay785())+':'+reason}
  const legacy=legacyKey785();
  const ready=Object.entries(pending).some(([k,q])=>k!==legacy&&registered783?.has(k)&&q.state==='pending'&&!(q.nextAt>now)&&!complete779(state.lessons[k]));
  const old=localStorage.getItem(ACTIVE777),authBlocked=!state.connected&&Object.entries(pending).some(([k,q])=>registered783?.has(k)&&q.state==='blocked'&&q.kind783==='auth');
  if(!ready&&!old&&!authBlocked&&!scanDirty783){const reason=stopReason789();worker787(reason);return 'done:'+Math.max(1000,bgDelay785())+':'+reason}
 }
 pump771();return 'working';
}


const LIVE787='moa.study.status.v787',SAVE787='moa.study.lastsave.v787';
let observed787=null,reading787=false,monitorError787='',nativeAt787=0,pulse787=0,stage787='작업 초기화';
function localRead787(k){try{return JSON.parse(localStorage.getItem(k)||'null')}catch{return null}}
function worker787(stage){if(!BG785||RELAY805)return;const now=Date.now();if(stage!==undefined)stage787=String(stage).slice(0,160);else if(now-pulse787<2500)return;pulse787=now;const j=state.job;try{localStorage.setItem(LIVE787,JSON.stringify({at:now,stage:stage787,op:j?.op||'',start:j?.start||0,core:!!j?.coreSaved,accepted:!!j?.nativeSeen789,chars:j?.op==='generate'?String(j.text||'').length:0}))}catch{}}
function saved787(lesson,source){try{localStorage.setItem(SAVE787,JSON.stringify({at:Date.now(),complete:complete779(lesson),source:source||(BG785?'백그라운드':'앱 내')}))}catch{}}
function clock787(t){return Number.isFinite(t)&&t>0?new Date(t).toLocaleString('ko-KR',{month:'numeric',day:'numeric',hour:'2-digit',minute:'2-digit',second:'2-digit',hour12:false}):'기록 없음'}
function elapsed787(t){const n=Math.max(0,Math.floor((Date.now()-t)/1000));return Math.floor(n/60)+'분 '+n%60+'초'}
function phase787(){const now=Date.now(),w=localRead787(LIVE787),j=state.job,n=now-nativeAt787<35000?bgNative785:null;
 if(j?.op==='generate')return (j.auto?'앱 내 자동 생성':'앱 내 수동 생성')+' · '+lastStatus777+' · '+elapsed787(j.start);
 if(!prefs.auto)return '자동 생성 꺼짐';
 if(!legacyAllowed7(localStorage))return engineStatus7(localStorage);
 if(!monitorError787&&observed787&&observed787.done===observed787.total&&(!w||now-w.at>15000||!w.op))return observed787.total?'등록 학습 모두 완료':'직접 등록된 학습 대상 없음';
 if(!prefs.background785)return '앱 내 자동 생성 대기';
 if(n?.error)return '예약 오류 · '+n.error;
 if(n?.running&&w&&now-w.at<15000)return (w.op==='generate'?(w.accepted||w.chars?'실제 학습 생성 · ':'AI 요청 준비 · '):'백그라운드 · ')+w.stage+(w.op==='generate'?' · '+elapsed787(w.start)+(w.chars?' · '+w.chars+'자 수신':''):'');
 if(n?.running)return (n.foreground?'즉시 실행 서비스 · ':'Android 작업 시작 · ')+(n.phase||'AI 실행 신호 확인 중');
 if(n?.reason)return n.reason;if(n?.starting)return '즉시 실행 서비스 시작 중';
 const hold=authHold789();if(hold)return (hold.kind==='quota'?'AI 사용량 제한':'계정 재확인 대기')+' · '+clock787(hold.until)+' 이후 · '+hold.message;
 if(n?.scheduled)return (n.lastStop||'Android 예약 대기 · 아직 AI 실행 확인 안 됨')+(n.nextAt>Date.now()?' · 다음 확인 '+clock787(n.nextAt):'')+(n.startError?' · '+n.startError:'');
 if(n)return '예약 없음 · 작업 재확인 필요';
 if(w&&now-w.at<15000)return '최근 작업 신호 · '+w.stage+' (OS 상태 조회 중)';
 return 'Android 예약 상태 확인 중';
}
function paint787(){if(BG785)return;const t=observed787,w=localRead787(LIVE787),last=localRead787(SAVE787),phase=phase787()+(monitorError787?' · '+monitorError787:'');
 const msg=phase+(t?' · 완료 '+t.done+'/'+t.total+' · 미생성 '+t.missing+' · 일부 '+t.partial+' · '+clock787(t.at)+' 조회':' · 등록/저장 목록 확인 전');
 if(state.view?.autoInfo)state.view.autoInfo.textContent=msg;const info=document.getElementById('moa-r783-auto-info');if(info)info.textContent=msg;
 const p=document.getElementById('moa-r787-status');if(!p)return;
 const put=(k,x)=>{const a=p.querySelector('[data-stat="'+k+'"]');if(a&&a.textContent!==String(x))a.textContent=String(x)};
 put('phase',phase);put('done',t?t.done+' / '+t.total:'—');put('missing',t?t.missing:'—');put('partial',t?t.partial:'—');put('retry',t?t.delayed:'—');put('held',t?t.blocked:'—');put('checked',t?'저장소 조회 '+clock787(t.at):'저장소 조회 대기');
 put('saved',last?'최근 실제 저장 '+clock787(last.at)+' · '+last.source+' · '+(last.complete?'전체 완료':'핵심/일부 저장'):'이 버전 이후 실제 저장 기록 없음');put('pulse',w?'최근 백그라운드 신호 '+clock787(w.at)+' · '+w.stage:'백그라운드 실행 신호 없음');
 const bar=p.querySelector('progress');if(bar){bar.max=Math.max(1,t?.total||1);bar.value=t?.done||0}
}
async function refresh787(force=false){if(BG785||reading787)return;const s=document.querySelector('section.page[data-page="settings"]'),v=state.view;
 if(!force&&(document.hidden||(!s||s.hidden||s.getAttribute('aria-hidden')==='true')&&!(v?.panel.isConnected&&v.details.open)))return;
 if((prefs.background785&&prefs.auto)||readEngine7(localStorage).engine==='claude')configure785();
 reading787=true;try{
  if(typeof window.MoaStudyCurated783!=='function'||!storageReady771||!studyDB771)throw Error('학습 저장소 준비 대기');
  const bound=p=>new Promise((yes,no)=>{const t=setTimeout(()=>no(Error('조회 시간 초과')),8000);Promise.resolve(p).then(x=>{clearTimeout(t);yes(x)},e=>{clearTimeout(t);no(e)})});
  const reg=normalize783(await bound(window.MoaStudyCurated783())),stored=await bound(new Promise((yes,no)=>{const tx=studyDB771.transaction('cards','readonly'),r=tx.objectStore('cards').openCursor(),a={};r.onsuccess=()=>{const c=r.result;if(c){if(typeof c.key==='string'&&validLesson(c.value))a[c.key]=c.value;c.continue()}};tx.oncomplete=()=>yes(a);tx.onerror=()=>no(tx.error);tx.onabort=()=>no(tx.error||Error('읽기 중단'))}));
  const legacy=localRead787(K)||{},q=localRead787(QUEUE771)||{},t={total:reg.size,done:0,missing:0,partial:0,blocked:0,delayed:0,at:Date.now()};
  for(const k of reg.keys()){const x=stored[k]||legacy[k];if(complete779(x))t.done++;else{if(validLesson(x))t.partial++;else t.missing++;if(['blocked','paused','failed'].includes(q[k]?.state))t.blocked++;else if(Number(q[k]?.nextAt)>Date.now())t.delayed++}}
  observed787=t;monitorError787='';
 }catch(e){monitorError787='저장소 확인 오류 · '+String(e?.message||e).slice(0,100)}finally{reading787=false;paint787()}
}
// R791 production data preflight. Never write cards or call an AI here.
function makeReadOnlyAdapter795({readScope,readRecords,readLegacy,validate,isComplete}) {
 const own=(o,k)=>Object.prototype.hasOwnProperty.call(o,k);
 const normalize=map=>[...map.entries()].map(([k,v])=>[k,v.day,v.id,v.note,v.updated]).sort((a,b)=>a[0].localeCompare(b[0]));
 function mirror(){const x=readLegacy();if(x===null)return Object.create(null);if(!x||typeof x!=='object'||Array.isArray(x))throw Error('LEGACY_STORAGE_INVALID');return x;}
 const sig=x=>JSON.stringify(x);
 const classify=(scope,records,legacy)=>{
  const counts={registered:scope.size,photos:0,videos:0,complete:0,partial:0,unrecognized:0,missing:0,legacyOnly:0,conflict:0};
  for(const [key,v] of scope){
   if(v.id.startsWith('v'))counts.videos++;else counts.photos++;
   const hasPrimary=records.has(key),hasLegacy=own(legacy,key);
   const primary=records.get(key),old=legacy[key];
   if(!hasPrimary&&hasLegacy)counts.legacyOnly++;
   if(hasPrimary&&hasLegacy&&sig(primary)!==sig(old))counts.conflict++;
   const values=[...(hasPrimary?[primary]:[]),...(hasLegacy?[old]:[])];
   if(values.length===0)counts.missing++;
   else if(values.some(isComplete))counts.complete++;
   else if(values.some(validate))counts.partial++;
   else counts.unrecognized++;
  }
  return counts;
 };
 return async function audit(){
  const scopeA=await readScope();if(!(scopeA instanceof Map))throw Error('SCOPE_NOT_READY');
  const initialMirror=mirror(),records=await readRecords(scopeA);
  if(!(records instanceof Map))throw Error('CARD_DB_NOT_READY');
  const scopeB=await readScope(),finalMirror=mirror();
  if(sig(normalize(scopeA))!==sig(normalize(scopeB))||sig(initialMirror)!==sig(finalMirror))throw Error('DATA_CHANGED_RETRY');
  const counts=classify(scopeB,records,finalMirror);
  if(counts.complete+counts.partial+counts.unrecognized+counts.missing!==counts.registered)throw Error('COUNT_MISMATCH');
  // Missing is merely read-only inventory, not an authorized job or a write permission.
  return Object.freeze({...counts,readOnly:true,providerAuthorized:false,aiExecuted:false});
 };
}


// R795: local-only production read-only preflight. No external caller, AI, network or write path.
async function auditProduction795(){
 if(BG785||!storageReady771||!studyDB771||typeof window.MoaStudyCurated783!=='function')throw Error('STORAGE_NOT_READY');
 const readScope=async()=>normalize783(await window.MoaStudyCurated783());
 const readRecords=scope=>new Promise((resolve,reject)=>{
  const found=new Map(),tx=studyDB771.transaction('cards','readonly'),r=tx.objectStore('cards').openCursor();
  r.onsuccess=()=>{const c=r.result;if(c){if(typeof c.key==='string'&&scope.has(c.key))found.set(c.key,c.value);c.continue()}};
  tx.oncomplete=()=>resolve(found);tx.onabort=()=>reject(Error('CARD_READ_ABORTED'));tx.onerror=()=>reject(Error('CARD_READ_FAILED'));
 });
 const readLegacy=()=>{const text=localStorage.getItem(K);return text===null?null:JSON.parse(text)};
 const report=await makeReadOnlyAdapter795({readScope,readRecords,readLegacy,validate:validLesson,isComplete:complete779})();
 return ['PRODUCTION_DATA_READONLY=true','REGISTERED='+report.registered,'PHOTO='+report.photos,'VIDEO='+report.videos,'COMPLETE='+report.complete,'PARTIAL='+report.partial,'UNRECOGNIZED_PROTECTED='+report.unrecognized,'MISSING='+report.missing,'LEGACY_ONLY='+report.legacyOnly,'MIRROR_CONFLICT='+report.conflict,'PROVIDER_AUTHORIZED=false','CHATGPT_EXECUTION_NOT_TESTED','PRODUCTION_READONLY_AUDIT_PASS'].join('\n');
}
function attachAudit795(panel){
 const output=el('pre');output.style.cssText='white-space:pre-wrap;overflow-wrap:anywhere;font-size:12px;margin:0';output.hidden=true;
 const run=button('실제 등록 데이터 연동 준비 확인',async()=>{if(run.disabled)return;run.disabled=true;output.hidden=false;output.textContent='실제 등록 및 저장 데이터 읽는 중…';try{output.textContent=await auditProduction795()}catch(e){output.textContent='PRODUCTION_AUDIT_FAIL '+String(e?.message||e).slice(0,120)}finally{run.disabled=false}});
 panel.append(run,output);
}

function panel787(){const p=el('section');p.id='moa-r787-status';p.style.cssText='display:grid;gap:9px;padding:12px;border:1px solid var(--m787-border,#d4d8dd);border-radius:13px;background:var(--m787-card,#fff);margin:8px 0 10px;min-width:0';
 const stat=(tag,k,t)=>{const n=el(tag,t);n.dataset.stat=k;return n};const phase=stat('div','phase','실제 실행 상태 확인 중');phase.style.cssText='font-size:13px;font-weight:650;line-height:1.5;overflow-wrap:anywhere';
 const grid=el('div');grid.style.cssText='display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:8px';
 for(const [k,label] of [['done','완료 / 등록'],['missing','미생성'],['partial','일부 누락'],['retry','재시도 대기'],['held','보류']]){const x=el('div');x.style.cssText='min-width:0;padding:8px;background:var(--m787-inner,#f6f7f9);border-radius:9px;text-align:center';const a=el('small',label),b=stat('strong',k,'—');a.style.cssText='display:block;font-size:11px;opacity:.75';b.style.cssText='display:block;font-size:17px;font-variant-numeric:tabular-nums';x.append(a,b);grid.append(x)}
 const bar=el('progress');bar.max=1;bar.value=0;bar.style.cssText='width:100%;height:10px;accent-color:#507e68';bar.setAttribute('aria-label','학습카드 전체 완료율');
 const d=el('div');d.style.cssText='display:grid;gap:4px;font-size:11px;line-height:1.5;opacity:.85';d.append(stat('span','checked',''),stat('span','saved',''),stat('span','pulse',''));p.append(el('strong','학습 생성 현황'),phase,grid,bar,d,button('실제 학습 현황 다시 확인',()=>{void refresh787(true)}));attachAudit795(p);return p;
}

function progress783(){
 stats783=tally783();const t=stats783;
 if(!prefs.auto)return '자동 생성 꺼짐 · 직접 추가한 달력만 대상';
 if(!legacyAllowed7(localStorage))return engineStatus7(localStorage);
 if(scopeError783)return '자동 생성 대기 · '+scopeError783;
 if(!t)return '자동 생성 켜짐 · 직접 추가한 달력 확인 중';
 const pct=t.total?Math.floor(t.done*100/t.total):0;
 return '직접 추가 '+t.total+'개 · 완료 '+t.done+' ('+pct+'%) · 미생성 '+t.missing+' · 일부 누락 '+t.partial+' · 처리 중 '+t.running+' · 대기 '+t.waiting+' · 재시도 '+t.delayed+' · 보류 '+t.blocked+
  (prefs.quotaUntil783>Date.now()?' · 사용량 제한 해제 대기':'')+
  (!state.connected?' · 계정 확인 대기':!autoModel781()?' · 자동 모델 확인 필요':'')+
  (Number.isFinite(prefs.lastScanMs783)?' · 목록 확인 '+prefs.lastScanMs783+'ms':'')+
  (prefs.lastJobMs783?' · 최근 AI 처리 '+Math.round(prefs.lastJobMs783/1000)+'초':'');
}
function retryAll783(){
 if(!legacyAllowed7(localStorage)){status(engineStatus7(localStorage));return;}
 if(!BG785&&prefs.background785){try{localStorage.setItem(BGRETRY785,String(Date.now()))}catch{}configure785(true);return;}
 for(const [k,q] of Object.entries(pending))if(q.state!=='running'&&(q.state==='blocked'||q.state==='paused'||q.state==='failed'||q.nextAt>Date.now())){
  if(q.kind783==='quota'&&prefs.quotaUntil783>Date.now())continue;
  q.state='pending';q.attempt=0;q.nextAt=0;q.kind783='';q.error='';
 }
 sessionBlocked781=false;sessionRetries779=0;state.autoChecking=false;persist771();wake783();
}
function setAuto783(on){
 if(on&&!legacyAllowed7(localStorage)){status(engineStatus7(localStorage));return false;}
 if(on&&!prefs.auto&&!confirm('직접 추가한 달력의 기존 및 신규 원본 사진·영상 프레임(음성 제외)과 일기 글을 연결된 ChatGPT에 자동 전송해 누락 학습 카드를 채웁니다. 전체 갤러리 및 원격 미디어는 제외하며 언제든 끌 수 있습니다. 켤까요?'))return false;
 prefs.auto=!!on;state.autoChecking=false;sessionBlocked781=false;sessionRetries779=0;
 if(!on&&state.job?.auto&&!state.job.saving){const j=state.job;finishJob(j);if(pending[j.key])pending[j.key].state='pending';command('cancel',{},j.id).catch(()=>{})}
 if(on){if(!BG785&&prefs.background785){try{localStorage.setItem(BGRETRY785,String(Date.now()))}catch{}}else for(const q of Object.values(pending))if(q.state==='paused'){q.state='pending';q.nextAt=0;q.attempt=0}}
 persist771();if(!BG785)configure785(true);wake783();autoStatus771();sync();return true;
}
// R785: both surfaces share the existing preferences and account session.
const voiceOptions785={accent:[['en-US','미국식'],['en-GB','영국식']],rate:[['0.65','0.65× 느리게'],['0.85','0.85× 천천히'],['1','1× 보통'],['1.2','1.2× 빠르게']],repeat:[['1','1회'],['2','2회'],['3','3회']]};
function preference785(k,value){
 if(k==='model'){
  if(state.job||!state.models.some(m=>m.slug===value))return false;
  state.model=value;prefs.model=value;state.autoChecking=false;sessionBlocked781=false;sessionRetries779=0;state.verified=false;
 }else if(k==='autoModelMode781'){
  if(!['sol','selected'].includes(value))return false;
  prefs[k]=value;state.autoChecking=false;sessionBlocked781=false;sessionRetries779=0;
 }else if(k==='autoPlace'){
  if(value&&!prefs.autoPlace&&!confirm('원본 미디어의 GPS를 OS 위치 검색에 사용하고, 도시·지역 후보만 ChatGPT에 전달합니다. 허용할까요?'))return false;
  prefs[k]=!!value;
 }else if(['background785','wifi785','charge785'].includes(k)){
  prefs[k]=!!value;
  if(k==='background785'&&!value)readQueue785();
 }else if(voiceOptions785[k]?.some(([v])=>v===value)){prefs[k]=value}else{return false}
 const ok=persist771();sync();autoStatus771();if(!Object.keys(voiceOptions785).includes(k))wake783();return ok;
}
function select785(label,values,callback){const s=el('select');s.setAttribute('aria-label',label);for(const [k,t] of values){const o=el('option',t);o.value=k;s.append(o)}s.onchange=()=>{callback(s.value);syncSettings785()};return s}
function syncSettings785(){
 const v=state.view;if(v?.ready&&v.panel.isConnected){for(const k of Object.keys(voiceOptions785))if(v[k]&&v[k].value!==prefs[k])v[k].value=prefs[k];if(v.autoMode785)v.autoMode785.value=prefs.autoModelMode781||'sol';if(v.autoPlace785)v.autoPlace785.checked=!!prefs.autoPlace}
 const z=settings785;if(!z?.li.isConnected)return;
 z.account.textContent=state.connected?(state.verified?'ChatGPT 실제 응답 확인됨':'계정·모델 조회 성공'):'ChatGPT 계정 확인 필요';
 z.login.hidden=state.connected;z.login.disabled=!!state.job;z.refresh.disabled=!!state.job;z.probe.disabled=!!state.job||!state.connected||!state.models.some(m=>m.slug===state.model);
 if(z.revision!==state.modelRevision){const options=state.models.map(m=>{const o=el('option',m.label);o.value=m.slug;return o});if(!options.length){const o=el('option','계정 확인 후 모델 선택');o.value='';options.push(o)}z.model.replaceChildren(...options);z.revision=state.modelRevision}
 z.model.value=state.model;z.model.disabled=!!state.job||!state.models.length;z.mode.value=prefs.autoModelMode781||'sol';z.place.checked=!!prefs.autoPlace;
 for(const k of Object.keys(voiceOptions785))z[k].value=prefs[k];
 for(const k of ['background785','wifi785','charge785'])z[k].checked=!!prefs[k];
 const p7=readEngine7(localStorage),legacy7=legacyAllowed7(localStorage);const at8=document.getElementById('moa-r783-auto-toggle');if(at8){at8.disabled=!legacy7;at8.checked=legacy7&&!!prefs.auto;}for(const k of ['background785','wifi785','charge785'])z[k].disabled=!legacy7;if(z.relay8){const q=z.relay8;q.panel.style.display=legacy7?'none':'grid';q.info.textContent=relay8Status;q.list.disabled=relay8Busy;q.pick.disabled=relay8Busy;q.start.disabled=relay8Busy;q.stop.disabled=!relay8Busy;q.pilot.style.display=p7.engine==='claude'?'grid':'none';const on=bgNative785?.externalAuto815===true;q.pilotOn.disabled=externalActionBusy815||on||relay8Busy;q.pilotOff.disabled=externalActionBusy815;q.pilotStatus.textContent=bgNative785?.externalCode815?String(bgNative785.externalCode815)+(on?' · 승인 등록됨':' · 승인 OFF'):on?'승인 등록됨 · 실행 확인 대기':'최초 승인 필요 · 실행 미확인';}z.engine.value=p7.engine||'';z.engine.disabled=engineBusy7();z.engineStatus.textContent=engineStatus7(localStorage);z.legacyPanel.hidden=!legacy7;z.legacyPanel.style.display=legacy7?'grid':'none';
 const resolved=autoModel781();z.effective.textContent='실제 자동 생성 모델: '+(state.models.find(m=>m.slug===resolved)?.label||'계정·모델 확인 필요 (자동 전환하지 않음)');
}
function mountAutoSettings783(){
 if(BG785)return;
 const settings=document.querySelector('section.page[data-page="settings"]');
 const list=Array.from(settings?.querySelectorAll('.section')||[]).find(s=>s.querySelector('.section-title')?.textContent.trim()==='앱')?.querySelector('.rows');
 if(!list||document.getElementById('moa-r783-auto-study'))return;
 const li=el('li');li.id='moa-r783-auto-study';li.className='moa-r98-settings';
 const d=el('details','','moa-r99-disclosure'),h=el('summary','자동 학습 설정','moa-r99-summary'),body=el('div','','moa-r98-controls');d.open=false;
 const label=el('label','직접 추가한 달력 자동 학습','moa-r98-control'),toggle=el('input'),info=el('p','','moa-r98-hint');
 toggle.type='checkbox';toggle.id='moa-r783-auto-toggle';toggle.checked=!!prefs.auto;label.append(toggle);info.id='moa-r783-auto-info';toggle.onchange=()=>{if(!setAuto783(toggle.checked))toggle.checked=!!prefs.auto};
 const account=el('p'),login=button('ChatGPT 계정 연결',()=>request('login')),refresh=button('계정 다시 확인',()=>request('session')),probe=button('실제 AI 연결 테스트',()=>request('probe',{model:state.model}));
 const model=select785('AI 모델',[],v=>preference785('model',v));
 const mode=select785('자동 생성 모델',[['sol','GPT-6.2 Sol 우선'],['selected','직접 선택한 AI 모델']],v=>preference785('autoModelMode781',v));
 const engine=select785('학습자료 생성 AI',[['','엔진 선택 필요'],['sol','기존 Sol 엔진'],['chatgpt','ChatGPT'],['claude','Claude']],chooseEngine7),engineStatus=el('small'),legacyPanel=el('div');engine.id='moa-r7-engine';engine.options[0].disabled=true;engineStatus.id='moa-r7-engine-status';engineStatus.setAttribute('role','status');legacyPanel.style.cssText='display:grid;gap:8px;min-width:0';legacyPanel.id='moa-r7-legacy-options';
 const effective=el('small'),place=el('input'),placeLabel=el('label','촬영 도시·지역 후보 사용 (관련 있을 때만)','moa-r98-control');place.type='checkbox';placeLabel.append(place);place.onchange=()=>{preference785('autoPlace',place.checked);syncSettings785()};
 const voices={};for(const [k,title] of Object.entries({accent:'발음 지역',rate:'발음 속도',repeat:'반복 재생'}))voices[k]=select785(title,voiceOptions785[k],v=>preference785(k,v));
 const bg={};function check(k,title){const l=el('label',title,'moa-r98-control'),c=el('input');c.type='checkbox';c.checked=!!prefs[k];c.onchange=()=>{preference785(k,c.checked);syncSettings785()};bg[k]=c;l.append(c);return l}
 function field(title,control){const l=el('label',title,'moa-r98-control');l.append(control);return l}
 const relay8=makeRelayPanel8();legacyPanel.append(account,login,refresh,probe,field('AI 모델',model),field('자동 생성 모델',mode),effective);
 body.append(label,field('학습자료 생성 AI',engine),engineStatus,check('background785','백그라운드 자동 생성 (앱 닫기·화면 잠금 포함)'),check('wifi785','Wi-Fi 연결 시에만 자동 생성'),check('charge785','충전 중에만 자동 생성'),el('small','기존 Sol은 안드로이드 예약 작업을 사용합니다. 외부 AI는 현재 선택 사진 직접 승인 시험 단계입니다.'),info,button('지금 학습 시작 · 보류 작업 재확인',()=>{if(!prefs.auto){if(!setAuto783(true))return}retryAll783();void refresh787(true)}),el('strong','AI 연결 및 생성'),legacyPanel,relay8.panel,el('p','자동 생성 과목: 영어 기본 · 전체 7과목'),placeLabel,el('strong','음성 재생 기본값'),field('발음 지역',voices.accent),field('발음 속도',voices.rate),field('반복 재생',voices.repeat),el('small','다음 재생부터 적용됩니다. 자동 학습 카드 내용은 AI 모델과 학습 과목 설정을 따릅니다.'));
 body.prepend(panel787());d.append(h,body);li.append(d);list.append(li);settings785={li,account,login,refresh,probe,model,mode,place,effective,engine,engineStatus,legacyPanel,relay8,revision:-1,...voices,...bg};
 for(const type of ['click','change','input'])li.addEventListener(type,e=>e.stopPropagation());
 d.addEventListener('toggle',()=>{if(d.open){syncSettings785();wake783();autoStatus771();void refresh787(true);if(legacyAllowed7(localStorage)&&!(prefs.auto&&prefs.background785)&&!state.connected&&!state.job&&!d.checked785){d.checked785=true;request('session')}}});syncSettings785();
}
function recoverBlocked783(){
 let changed=false;
 for(const q of Object.values(pending))if(q.state==='blocked'&&(q.kind783==='auth'||q.kind783==='model'&&autoModel781()&&autoModel781()!==q.model783)){q.state='pending';q.nextAt=0;q.attempt=0;q.kind783='';changed=true}
 if(changed)persist771();
}
async function pumpScoped783(){
 mountAutoSettings783();autoStatus771();
 if(state.job||!storageReady771)return;
 if(!BG785&&prefs.background785){
  configure785();
  if(restore777())return;
  try{await reloadForeground785();if(prefs.auto&&typeof window.MoaStudyCurated783==='function')registered783=normalize783(await window.MoaStudyCurated783());scopeError783=''}catch(e){scopeError783=String(e.message||e)}
  autoStatus771();return;
 }
 if(BG785&&!readConfig785())return;
 // Manual receipts keep their exact pre-existing recovery path.
 let active;try{active=JSON.parse(localStorage.getItem(ACTIVE777)||'null')}catch{}
 if(active&&!active.auto&&restore777())return;
 if(!prefs.auto||(!BG785&&document.hidden))return;
 if(!legacyAllowed7(localStorage)){if(BG785)worker787(engineStatus7(localStorage));return;}
 try{if(BG785)worker787('직접 등록 목록 확인 중');await scan783();scopeError783='';if(BG785){bgScopeReady785=true;worker787('등록 목록 확인 완료')}}catch(e){scopeError783=String(e.message||e);if(BG785){bgScopeReady785=true;worker787('등록 목록 읽기 오류 · '+scopeError783)}autoStatus771();return}
 if(!prefs.auto||(!BG785&&document.hidden)||state.job||!legacyAllowed7(localStorage))return;
 drain779();
 if(active?.auto&&registered783.has(active.key)&&legacyAllowed7(localStorage)&&restore777())return;
 if(active?.auto&&!registered783.has(active.key)){write777(ACTIVE777,null);command('cancel',{},active.id).catch(()=>{})}
 const now=Date.now();
 if(Number(prefs.quotaUntil783)>now){autoStatus771();return}
 if(!Object.entries(pending).some(([k,q])=>registered783.has(k)&&q.state!=='paused'&&q.state!=='running'))return;
 if(!state.connected){
  if(authUntil789()>now){if(BG785)worker787(stopReason789());return;}
  if(sessionBlocked781||sessionRetries779>=3){sessionBlocked781=false;sessionRetries779=0}
  if(!state.autoChecking&&!sessionBlocked781&&sessionRetries779<3){state.autoChecking=true;request('session')}
  return;
 }
 const model=autoModel781();if(!model){autoStatus771();return}
 recoverBlocked783();
 const ready=Object.entries(pending).filter(([k,q])=>(!BG785||legacyKey785()!==k)&&registered783.has(k)&&q.state==='pending'&&!(q.nextAt>now)).sort((a,b)=>registered783.get(b[0]).updated-registered783.get(a[0]).updated||b[0].localeCompare(a[0]));
 if(!ready.length){autoStatus771();return}
 const [k,q]=ready[0];
 // Recheck the one day in the committed store immediately before any upload.
 let fresh;try{fresh=normalize783(await window.MoaStudyCurated783(q.day)).get(k)}catch(e){scopeError783='등록 확인 실패 · '+String(e.message||e);autoStatus771();return}
 if(!fresh){registered783.delete(k);delete pending[k];persist771();wake783();return}
 if(BG785){try{const stored=await readCard785(k);if(validLesson(stored))state.lessons[k]=stored}catch(e){scopeError783='학습 저장소 다시 확인 필요';return}if(!readConfig785()||!prefs.background785||legacyKey785()===k)return}
 if(!prefs.auto||(!BG785&&document.hidden)||state.job||complete779(state.lessons[k]))return;
 if(!legacyAllowed7(localStorage)||!state.connected||autoModel781()!==model||Number(prefs.quotaUntil783)>Date.now())return;
 q.state='running';q.attempt=Number(q.attempt||0)+1;q.nextAt=0;
 if(!persist771()){q.state='pending';q.nextAt=Date.now()+3600000;scopeError783='자동 학습 작업 저장 실패';autoStatus771();return}
 const existing=state.lessons[k],body={media:q.id,day:q.day,note:String(q.note||fresh.note||'').slice(0,12000),model,subject:'all',remote:false,place:'',auto:true,autoPlace:!!prefs.autoPlace};
 const seed=seed777(k,'all');if(seed){body.seed777=seed;body.missing781=missing781(existing)}
 request('generate',body);autoStatus771();
}

function complete779(x){const rows=subjectCards(x);return validLesson(x)&&new Set(rows.map(a=>a.id)).size===6&&rows.every(a=>subjectEn773(a)&&discovery773(a).length>=3)}
function retryable779(m){m=String(m||'');if(/HTTP 408\b/.test(m))return true;if(/취소|사용자 중지|권한|인증|계정 연결|계정을 연결|모델을 선택|모델을 다시|사용량|요청 제한|quota|rate.limit|HTTP (?:4\d\d)|저장 공간|저장 실패|미디어 ID 오류|원본 사진·영상만 지원/i.test(m))return false;return /시간 초과|timed out|timeout|읽기|응답|누락|형식|처리 실패|다른 AI 작업|앱 프로세스|요청 실패|AI 요청 거부|중단|network|connection|ECONNRESET|EPIPE|socket|HTTP 5\d\d/i.test(m)}
function migrate779(){/* Deferred until canonical scope is available. */}
let timer771=0;function schedule771(delay=900){if(BG785)return;clearTimeout(timer771);timer771=setTimeout(pump771,Math.max(100,delay))}
function queue771(day,id,note=''){if(prefs.auto)wake783();return false}
function drain779(){if(!registered783||!storageReady771||!prefs.auto)return;let rows;try{rows=JSON.parse(localStorage.getItem(INBOX779)||'{}')}catch{return}if(!rows||typeof rows!=='object'||Array.isArray(rows))return;let changed=false,queueChanged=false;for(const [k,r] of Object.entries(rows)){if(!r||!registered783.has(k)||complete779(state.lessons[k])){delete rows[k];changed=true;continue}const q=pending[k];if(q){if(!q.note&&typeof r.note==='string'&&r.note&&q.state!=='running'){q.note=r.note.slice(0,12000);queueChanged=true}delete rows[k];changed=true}}if(queueChanged&&!persist771())return;if(changed)write777(INBOX779,Object.keys(rows).length?rows:null)}
function autoStatus771(){if(RELAY805)return;syncSettings785();let msg=progress783();if(BG785){try{localStorage.setItem(BGSTATUS785,JSON.stringify({at:Date.now(),message:msg}))}catch{}}else if(prefs.auto&&prefs.background785){try{const x=JSON.parse(localStorage.getItem(BGSTATUS785)||'null');if(x&&Date.now()-x.at<600000&&x.message)msg=x.message}catch{}msg+=' · '+(bgNative785?.error|| (bgNative785?.running?'백그라운드 작업 실행 중':bgNative785?.scheduled?'Android 예약됨':'백그라운드 예약 확인 중'))}const v=state.view;if(v?.autoInfo)v.autoInfo.textContent=msg;if(v?.autoToggle783)v.autoToggle783.checked=!!prefs.auto;const info=document.getElementById('moa-r783-auto-info'),toggle=document.getElementById('moa-r783-auto-toggle');if(info)info.textContent=msg;if(toggle){toggle.disabled=!legacyAllowed7(localStorage);toggle.checked=legacyAllowed7(localStorage)&&!!prefs.auto;}if(!BG785)paint787()}
function pump771(){if(pumping783)return;pumping783=true;void pumpScoped783().catch(e=>{scopeError783=String(e.message||e);autoStatus771()}).finally(()=>{pumping783=false})}
function finishAuto771(j,ok,message=''){if(BG785&&j?.auto&&j.op==='generate')scanDirty783=true;if(j?.op==='generate'&&pending[j.key]){const q=pending[j.key];if(complete779(state.lessons[j.key])){delete pending[j.key];if(j.auto)prefs.lastJobMs783=Math.max(1,Date.now()-j.start);persist771()}else if(j.auto){q.error=String(message||'일부 과목 누락').slice(0,200);q.policy783=true;q.kind783=classify783(q.error);q.model783=j.body?.model||'';delay783(q,q.kind783,Date.now());if(q.kind783==='auth'){state.connected=false;sessionBlocked781=true;holdAuth789('auth',q.error)}persist771()}}autoStatus771();schedule771(1200)}
const el=(t,text='',cls='')=>{const n=document.createElement(t);if(text)n.textContent=text;if(cls)n.className=cls;return n};const button=(t,fn)=>{const n=el('button',t);n.type='button';n.onclick=fn;return n};const uid=()=>Array.from(crypto.getRandomValues(new Uint8Array(16)),b=>b.toString(16).padStart(2,'0')).join('');const key=(v)=>v.day+'|'+v.id;const status=(s)=>{lastStatus777=String(s||'');paintStatus777();if(BG785)worker787(lastStatus777);else paint787()};
function validLesson(x){const str=(s,max=2000)=>typeof s==='string'&&s.trim().length>0&&s.length<=max;if(!x||!str(x.summary)||!str(x.en,6000)||!str(x.ko,6000)||!str(x.story,6000)||(x.storyKo!==undefined&&!str(x.storyKo,6000))||!Array.isArray(x.words)||x.words.length<1||x.words.length>12||!Array.isArray(x.quiz)||!x.quiz.length||x.quiz.length>10)return false;return x.words.every(w=>w&&str(w.en,150)&&str(w.ko,200)&&str(w.example))&&x.quiz.every(q=>q&&str(q.question)&&Array.isArray(q.choices)&&q.choices.length===3&&q.choices.every(c=>str(c,300))&&Number.isInteger(q.answer)&&q.answer>=0&&q.answer<3)}
async function command(op,body={},id=uid()){const peer=window.MoaPeerControl,relay=['relayOpen8','relayReply8','relayStop8'].includes(op),study=!BG785&&['session','login','probe','generate','bgConfig785','bgInvalidate785','cancel','studyRecover777','studyAck777'].includes(op)&&typeof peer?.requestStudy809==='function';if(!peer?.request)throw Object.assign(Error('AI 네이티브 연결 없음'),{code:'RELAY_BRIDGE_MISSING'});const deadline801=relay?Date.now()+(op==='relayReply8'?8500:20000):0;const deadline809=study?Date.now()+20000:0;const bytes=new TextEncoder().encode(JSON.stringify({op,id,...body,...(relay?{deadline801}:{}),...(study?{deadline809}:{})}));let text='';for(let i=0;i<bytes.length;i++)text+=String.fromCharCode(bytes[i]);const cmd='timeline731:ai753:inline755:'+btoa(text).replace(/\+/g,'-').replace(/\//g,'_');if(relay){if(!peer.requestRelay801)throw Object.assign(Error('외부 AI 연결 모듈 없음'),{code:'RELAY_BRIDGE_MISSING'});await peer.requestRelay801(cmd,deadline801)}else if(study)await peer.requestStudy809(cmd,deadline809);else await peer.request(cmd);return id}

function finishJob(j){if(state.job!==j)return false;clearTimeout(j.timer);state.job=null;if(j.op==='generate')write777(ACTIVE777,null);if(j.restored&&!state.connected)setTimeout(()=>{if(!state.job&&!state.connected&&state.view?.details.open)request('session')},1200);paintStatus777();return true}
function request(op,body={}){if(state.job)return;if(op==='generate'&&!legacyAllowed7(localStorage)){status(engineStatus7(localStorage));if(body.auto&&pending[body.day+'|'+body.media]){pending[body.day+'|'+body.media].state='pending';persist771()}sync();return;}const id=uid(),j={id,op,key:op==='generate'&&body.day&&body.media?body.day+'|'+body.media:state.view?key(state.view):'',auto:!!body.auto,text:'',mediaSource:'',timer:0,subject:body.subject||'english',place:body.place||'',body:op==='generate'?body:null,start:Date.now()};state.job=j;if(!snapshot777(j)){state.job=null;status('생성 작업 저장 공간을 확인해 주세요.');finishAuto771(j,false,'작업 저장 실패');sync();return}status(op==='login'?'브라우저 인증 준비 중…':op==='generate'?'선택한 원본 미디어 분석 중…':'모아에 연결된 계정 확인 중…');sync();armTimer777(j);command(op,body,id).then(()=>{if(state.job===j&&op==='login')status('계정 연결 요청 접수 · 브라우저 승인 대기 중')}).catch(e=>{if(state.job===j){rememberFailure777(j);if(finishJob(j)){status('요청 실패 · '+e.message);finishAuto771(j,false,e.message);if(j.op==='session'){state.autoChecking=false;sessionRetries779++;holdAuth789('transient',/BRIDGE_|다른 연결 작업/.test(String(e.code||e.message))?'기기 내부 학습 명령 전달 대기 (계정 인증 실패 아님)':'계정 조회 시간 초과 또는 연결 실패');schedule771(60000)}sync()}}})}
function sync(){syncSettings785();const v=state.view;if(!v?.panel.isConnected||!v.details.open||!v.ready)return;v.account.textContent=state.connected?(state.verified?'ChatGPT 실제 응답 확인됨':'계정·모델 조회 성공 / AI 응답 미확인'):'모아의 ChatGPT 계정 연결 필요';v.login.hidden=state.connected;v.login.disabled=!!state.job;v.refresh.hidden=!state.connected;v.refresh.disabled=!!state.job;v.probe.hidden=!state.connected;v.probe.disabled=!!state.job||!state.model;v.gen.disabled=!legacyAllowed7(localStorage)||!!state.job||!state.connected||!state.model||!v.id||v.remote;v.gen.title=legacyAllowed7(localStorage)?'':engineStatus7(localStorage);v.cancel.hidden=!state.job;v.sel.hidden=!state.connected||!state.models.length;v.sel.disabled=!!state.job||!state.models.length;if(v.modelRevision!==state.modelRevision){v.sel.replaceChildren(...state.models.map(m=>{const o=el('option',m.label);o.value=m.slug;return o}));v.modelRevision=state.modelRevision}if(v.sel.value!==state.model)v.sel.value=state.model;}
// Per-card durable storage for bulk generation. Keep the original legacy store intact;
// mirror only when possible, so an older recovery APK can still read legacy cards.
let storageReady771=false,studyDB771=null;
function openStudyDB771(){return new Promise((resolve,reject)=>{try{if(!window.indexedDB)throw Error('IndexedDB unavailable');const req=indexedDB.open('moa.study.cards.v771',1);req.onupgradeneeded=()=>{if(!req.result.objectStoreNames.contains('cards'))req.result.createObjectStore('cards')};req.onsuccess=()=>resolve(req.result);req.onerror=()=>reject(req.error);req.onblocked=()=>reject(Error('학습 저장소 잠김'));}catch(e){reject(e)}})}
(async()=>{try{studyDB771=await openStudyDB771();const loaded=await new Promise((resolve,reject)=>{const tx=studyDB771.transaction('cards','readonly'),cursor=tx.objectStore('cards').openCursor(),rows={};cursor.onsuccess=()=>{const c=cursor.result;if(c){if(typeof c.key==='string'&&validLesson(c.value))rows[c.key]=c.value;c.continue()}};tx.oncomplete=()=>resolve(rows);tx.onerror=()=>reject(tx.error);tx.onabort=()=>reject(tx.error||Error('read aborted'))});const old=state.view?state.lessons[key(state.view)]:null;state.lessons={...state.lessons,...loaded};if(state.view?.ready&&state.lessons[key(state.view)]!==old)render()}catch(e){studyDB771=null}finally{storageReady771=true;schedule771()}})();
// Same-store marker and card are written atomically. Reserved marker key never matches a curated day|id.
const marker6=k=>'__moa_relay_r6__:'+k;
const markerValid6=v=>v?.kind==='relay-r6'&&typeof v.job==='string'&&/^[0-9a-f]{64}$/.test(v.hash||'');
// One persistence implementation for original Sol and external providers. Only policy differs.
function writeStudy811(cards,k,lesson,policy){return new Promise((resolve,reject)=>{
 const tx=cards.transaction('cards','readwrite'),s=tx.objectStore('cards');let refusal=null;
 tx.oncomplete=()=>refusal?reject(Object.assign(Error(refusal),{code:refusal})):resolve();
 tx.onabort=()=>reject(tx.error||Error('CARD_WRITE_ABORTED'));tx.onerror=()=>reject(tx.error||Error('CARD_WRITE_FAILED'));
 if(policy.mode==='external'){
  const old=s.count(k);old.onsuccess=()=>{if(old.result>0){refusal='EXISTING_CARD_PROTECTED';return}if(policy.guardSync?.()!==true){refusal='CONSENT_REQUIRED';return}try{s.add(lesson,k);s.put({kind:'relay-r6',job:policy.job,hash:policy.hash},marker6(k))}catch(e){try{tx.abort()}catch{}reject(e)}};return;
 }
 // Existing Sol behavior: automatic updates cannot overwrite a committed external card.
 const mark=s.get(marker6(k));mark.onsuccess=()=>{if(!markerValid6(mark.result)){s.put(lesson,k);return}const card=s.count(k);card.onsuccess=()=>{if(policy.automatic&&card.result>0){refusal='RELAY_CARD_PROTECTED';return}if(!policy.automatic||card.result===0)s.delete(marker6(k));s.put(lesson,k)}};
})}
function completeGenerated811(x){try{check777(x);return complete779(x)}catch{return false}}
function publishStudy811(k,lesson,{external=false}={}){
 state.lessons[k]=lesson;saved787(lesson,external?'외부 AI':undefined);
 if(BG785||external){try{localStorage.setItem(BGREV785,String(Date.now())+'|'+k)}catch{}}
 // Do not overwrite the legacy mirror from a separate worker snapshot.
 if(!external&&Object.keys(state.lessons).length<=120){try{const mirror=JSON.stringify(state.lessons);if(mirror.length<1500000)localStorage.setItem(K,mirror)}catch{}}
}
async function save(k,lesson,options={}){
 const external=options.mode==='external';
 if((BG785||external)&&!(await allowedRegistration785(k)))throw Error('직접 등록에서 제외된 학습 대상');
 if(external){
  if(!studyDB771||!completeGenerated811(lesson)||!options.job||!/^[0-9a-f]{64}$/.test(options.hash||''))throw Error('R791_SCHEMA_REJECTED');
  // Strict path: no fallback and no completion notice until the caller verifies durable readback.
  if(typeof options.guard!=='function')throw Error('CONSENT_REQUIRED');await options.guard();await writeStudy811(studyDB771,k,lesson,options);return true;
 }
 let primary=false;if(studyDB771){try{await writeStudy811(studyDB771,k,lesson,{mode:'sol',automatic:BG785||state.job?.auto===true});primary=true}catch(e){if(e?.code==='RELAY_CARD_PROTECTED')throw e;if(!primary)status('학습 저장소 대체 경로 사용')}}
 if(BG785&&!primary)throw Error('백그라운드 학습 저장 실패');if(primary){publishStudy811(k,lesson);return true}
 const next={...state.lessons,[k]:lesson};localStorage.setItem(K,JSON.stringify(next));state.lessons=next;saved787(lesson);return true;
}
function clearMark(v){if(!v?.result)return;for(const n of v.result.querySelectorAll('.ma763-reading'))n.classList.remove('ma763-reading')}
const glyphs={play:'M8 5v14l11-7z',pause:'M9 5H6v14h3z M18 5h-3v14h3z',replay:'M3 12a9 9 0 1 1 2.7 6.4 M3 5v7h7',stop:'M6 6h12v12H6z'};
function iconNode(name){const svg=document.createElementNS('http://www.w3.org/2000/svg','svg'),p=document.createElementNS(svg.namespaceURI,'path');svg.setAttribute('viewBox','0 0 24 24');svg.setAttribute('aria-hidden','true');p.setAttribute('d',glyphs[name]);p.setAttribute('fill',name==='replay'?'none':'currentColor');p.setAttribute('stroke','currentColor');p.setAttribute('stroke-width','1.8');p.setAttribute('stroke-linecap','round');p.setAttribute('stroke-linejoin','round');svg.append(p);return svg}
function iconButton(name,label,fn){const b=button('',fn);b.className='ma763-mini';b.setAttribute('aria-label',label);b.title=label;b.append(iconNode(name));return b}
let speechChain=Promise.resolve();function voiceCommand(op,body={},id=uid()){const task=speechChain.catch(()=>{}).then(()=>command(op,body,id));speechChain=task.catch(()=>{});return task}
function fraction(p){return p.phase==='done'?1:Math.min(1,Math.max(0,(p.index+(p.fraction||0))/Math.max(1,p.targets.length)))}
function voiceUI(){const v=state.view,p=state.voice;if(!v?.ready)return;for(const g of v.groups||[]){const active=p&&p.key===key(v)&&p.group===g,playing=active&&['playing','preparing'].includes(p.phase),paused=active&&p.phase==='paused';const glyph=playing?'pause':'play',label=playing?'일시정지':paused?'이어서 듣기':g.label;g.wrap.dataset.active=active?'1':'0';g.wrap.dataset.phase=active?p.phase:'idle';if(g.main.dataset.glyph!==glyph){g.main.dataset.glyph=glyph;g.icon.replaceChildren(iconNode(glyph))}g.main.setAttribute('aria-label',label===g.label?g.label:g.label+' · '+label);g.main.title=label;g.tools.hidden=!active;g.range.hidden=!active;g.info.hidden=!active;g.main.style.setProperty('--ma763-progress',active?`${fraction(p)*100}%`:'0%');if(active){if(!g.dragging)g.range.value=String(Math.round(fraction(p)*1000));g.info.textContent=p.message||'';g.range.disabled=p.phase==='stopped';g.restart.disabled=p.phase==='preparing';g.stop.disabled=p.phase==='stopped';}}}
function stopVoice(){cancelLocalAnswer();const p=state.voice;state.voice=null;state.voiceJob=null;if(p){clearTimeout(p.timer);voiceCommand('stopSpeech',{voiceId:p.id}).catch(()=>{})}clearMark(state.view);voiceUI()}
function failVoice(p,msg){if(state.voice!==p)return;clearTimeout(p.timer);p.phase='stopped';p.message=msg;clearMark(state.view);voiceUI();voiceCommand('stopSpeech',{voiceId:p.id}).catch(()=>{})}
function watchdog(p){clearTimeout(p.timer);p.timer=setTimeout(()=>failVoice(p,'음성 응답이 없습니다. 다시 듣기 또는 기기 음성 설정을 확인하세요.'),18000)}
function control(op,extra={}){const p=state.voice;if(!p)return;if(op==='pauseSpeech'){p.phase='paused';p.message='일시정지';clearTimeout(p.timer)}else {p.phase='preparing';p.message='음성 준비 중';watchdog(p)}voiceUI();voiceCommand(op,{voiceId:p.id,...extra}).catch(e=>failVoice(p,'음성 요청 실패 · '+e.message))}
function part(node,text,lang){const x={node,text,lang,tokens:[]};let prev=0;for(const m of text.matchAll(/\S+/gu)){if(m.index>prev)node.append(document.createTextNode(text.slice(prev,m.index)));const word=el('span',m[0],'ma763-token');word.dataset.offset=String(m.index);node.append(word);x.tokens.push({node:word,start:m.index,end:m.index+m[0].length});prev=m.index+m[0].length}if(prev<text.length)node.append(document.createTextNode(text.slice(prev)));node.addEventListener('click',e=>{const word=e.target.closest('.ma763-token');if(word&&node.contains(word)&&!window.getSelection()?.toString())seekWord(x,Number(word.dataset.offset))});return x}
function buildQueue(parts,v){const items=[],targets=[];for(const x of parts){if(!x||!x.text.trim())continue;let start=0;while(start<x.text.length){let end=Math.min(x.text.length,start+1800);const m=/[.!?。！？](?:\s|$)|\n/.exec(x.text.slice(start,end));if(m&&m.index>0)end=start+m.index+m[0].length;if(end<x.text.length&&end-start>=1799){const split=x.text.lastIndexOf(' ',end);if(split>start+100)end=split+1;if(end<x.text.length&&/[\uDC00-\uDFFF]/.test(x.text[end]))end--}items.push({text:x.text.slice(start,end),lang:x.lang==='ko-KR'?'ko-KR':v.accent.value});targets.push({part:x,node:x.node,base:start,text:x.text,length:end-start});start=end}}return {items,targets}}
function begin(group,parts,word=null){const v=state.view;if(!v?.ready||document.hidden||!v.details.open)return;const {items,targets}=buildQueue(parts,v);if(!items.length)return;let index=0,offset=0;if(word){index=targets.findIndex(t=>t.part===word.part&&word.offset>=t.base&&word.offset<t.base+t.length);if(index<0)return;offset=word.offset-targets[index].base}stopVoice();const id=uid(),p={id,key:key(v),group,targets,index,fraction:offset/targets[index].length,phase:'preparing',message:'음성 준비 중',round:1};state.voiceJob=id;state.voice=p;if(v.previewVideo&&!v.previewVideo.muted)v.previewVideo.pause();voiceUI();watchdog(p);voiceCommand('speak',{items,rate:Number(v.rate.value),repeats:Number(v.repeat.value),startIndex:index,startOffset:offset},id).catch(e=>failVoice(p,'음성 요청 실패 · '+e.message))}
function speak(group){const p=state.voice;if(p&&p.group===group){if(['playing','preparing'].includes(p.phase)){control('pauseSpeech');return}if(p.phase==='paused'){control('resumeSpeech');return}if(p.phase==='done'){control('restartSpeech');return}}begin(group,group.parts())}
function seekWord(x,offset){const v=state.view,p=state.voice;if(!v?.ready||document.hidden)return;const index=p?.targets.findIndex(t=>t.part===x&&offset>=t.base&&offset<t.base+t.length)??-1;if(index>=0&&p.phase!=='stopped'){const t=p.targets[index];p.index=index;p.fraction=(offset-t.base)/t.length;control('seekSpeech',{index,offset:offset-t.base});return}const group=(v.groups||[]).find(g=>{const a=g.parts();return a.length===1&&a[0]===x});if(group)begin(group,[x],{part:x,offset})}
function listen(v,parent,label,parts){const wrap=el('div','','ma763-listen'),main=button('',()=>speak(g)),icon=el('span','','ma763-listen-icon');main.className='ma763-main';icon.append(iconNode('play'));main.dataset.glyph='play';main.append(icon,el('span',label));main.setAttribute('aria-label',label);const tools=el('span','','ma763-tools'),restart=iconButton('replay',label+' 처음부터',()=>{const p=state.voice;if(p?.group===g&&p.phase!=='stopped')control('restartSpeech');else begin(g,g.parts())}),stop=iconButton('stop',label+' 정지',stopVoice);tools.append(restart,stop);tools.hidden=true;const range=el('input');range.type='range';range.min='0';range.max='1000';range.value='0';range.hidden=true;range.setAttribute('aria-label',label+' 읽기 위치');range.oninput=()=>{g.dragging=true};range.onchange=()=>{g.dragging=false;const p=state.voice;if(p?.group!==g)return;const pos=Math.min(.9999,Number(range.value)/1000)*p.targets.length,index=Math.floor(pos),t=p.targets[index];let absolute=t.base+Math.floor((pos-index)*t.length);const token=t.part.tokens.find(w=>w.start<=absolute&&w.end>absolute)||t.part.tokens.find(w=>w.start>=absolute&&w.start<t.base+t.length);if(token)absolute=Math.max(t.base,token.start);p.index=index;p.fraction=(absolute-t.base)/t.length;control('seekSpeech',{index,offset:Math.max(0,absolute-t.base)})};const info=el('small','','ma763-info');info.hidden=true;info.setAttribute('aria-live','polite');wrap.append(main,tools,range,info);parent.append(wrap);const g={wrap,main,icon,tools,restart,stop,range,info,label,parts:typeof parts==='function'?parts:()=>parts};v.groups.push(g);return g}
function section(v,title,opened){const d=el('details','','ma755-section');d.open=opened;d.append(el('summary',title));v.result.append(d);d.addEventListener('toggle',()=>{if(!d.open&&state.voice?.targets.some(t=>d.contains(t.node)))stopVoice()});return d}
function speechText(parent,tag,text,lang){const n=el(tag,'','ma763-speech-text');parent.append(n);return part(n,text,lang)}

const VAULT='moa.inline.vocab.v1';let vault={};try{const p=JSON.parse(localStorage.getItem(VAULT)||'{}');if(p&&typeof p==='object'&&!Array.isArray(p))vault=p}catch{}
const safeText=(s,n=2000)=>typeof s==='string'&&s.trim()&&s.length<=n;
function dialogueOK(q){return q&&['question','questionKo','answer','answerKo','pattern'].every(k=>safeText(q[k],500))&&Array.isArray(q.alternatives)&&q.alternatives.length<=3&&q.alternatives.every(a=>a&&safeText(a.en,500)&&safeText(a.ko,500))}
function conversations(x){return Array.isArray(x.dialogue)&&x.dialogue.length<=8&&x.dialogue.every(dialogueOK)?x.dialogue:[]}
function termKey(w){return JSON.stringify([w.en.trim().toLocaleLowerCase('en-US'),w.ko.trim()])}
function saveVault(next){try{localStorage.setItem(VAULT,JSON.stringify(next));vault=next;return true}catch(e){status('단어장 저장 실패 · '+e.message);return false}}
function addWord(w,v){const k=termKey(w),prev=vault[k],source={day:v.day,id:v.id,remote:v.remote,example:w.example};const sources=(prev?.sources||[]).filter(a=>!(a.day===source.day&&a.id===source.id));sources.push(source);const row={...prev,en:w.en,ko:w.ko,example:w.example,exampleKo:w.exampleKo||prev?.exampleKo||'',sources,level:prev?.level||0,due:prev?.due||Date.now()};return saveVault({...vault,[k]:row})}
function reviewWord(k,known){const old=vault[k];if(!old)return false;const level=known?Math.min(5,(old.level||0)+1):0;return saveVault({...vault,[k]:{...old,level,due:Date.now()+(known?[1,3,7,14,30][level-1]:0)*86400000}})}
function realLink(text){return button('원어민 영상',()=>{stopVoice();previewStop(state.view);if(!confirm('선택한 영어 표현만 모아 내부 YouGlish 웹 화면에서 검색합니다. 가족 사진·영상은 전송하지 않습니다. 계속할까요?'))return;command('openStudyExample',{phrase:text.trim()}).catch(e=>status('원어민 영상 열기 실패 · '+e.message))})}
function previewStop(v){const p=v?.previewVideo;if(p){const parent=p.parentElement;try{p.pause();p.removeAttribute('src');p.load()}catch{}p.remove();const img=parent?.querySelector('img');if(img)img.hidden=false;v.previewVideo=null}}
function quizRender(v,parent,q){const box=el('div','','ma755-quiz ma765-quiz'),host=el('div');let korean=false,selected=-1;const toggle=button('한글',()=>{korean=!korean;draw()});box.append(toggle,host);parent.append(box);function draw(){stopVoice();v.groups=v.groups.filter(g=>!host.contains(g.wrap));host.replaceChildren();toggle.textContent=korean?'EN':'한글';const hasKo=safeText(q.questionKo)&&Array.isArray(q.choicesKo)&&q.choicesKo.length===3&&q.choicesKo.every(c=>safeText(c,300)),actual=korean&&hasKo?'ko-KR':'en-US',data=actual==='ko-KR'?q.choicesKo:q.choices;if(korean&&!hasKo)host.append(el('small','이전 카드의 한글 번역 없음 · 다시 만들기 가능'));const question=speechText(host,'p',actual==='ko-KR'?q.questionKo:q.question,actual);const g=listen(v,host,'질문 듣기',[question]);toggleQuestion(question,g);const msg=el('p','','ma765-feedback');msg.setAttribute('aria-live','polite');const choices=data.map((c,i)=>{const b=button(c,()=>{selected=i;choices.forEach(n=>{n.dataset.result='';n.setAttribute('aria-pressed','false')});b.dataset.result=i===q.answer?'correct':'wrong';b.setAttribute('aria-pressed','true');msg.textContent=i===q.answer?'정답! '+data[q.answer]:'다시 생각해 보세요. 선택: '+c});b.setAttribute('aria-pressed','false');return b});host.append(...choices,msg);if(selected>=0&&selected<choices.length){choices[selected].dataset.result=selected===q.answer?'correct':'wrong';choices[selected].setAttribute('aria-pressed','true');msg.textContent=selected===q.answer?'정답! '+data[q.answer]:'다시 생각해 보세요. 선택: '+data[selected]}}draw()}

let localAnswer=null,locationJob=null;
function cancelLocalAnswer(){const a=localAnswer;localAnswer=null;if(a){clearTimeout(a.timer);a.button.textContent='영어로 말하기';a.message.textContent='음성 인식 중지';command('cancelLocalAnswer',{answerId:a.id}).catch(()=>{})}}
function localAnswerControls(v,host,input){const msg=el('small','','ma767-answerstatus');msg.setAttribute('aria-live','polite');const b=button('영어로 말하기',()=>{if(localAnswer){cancelLocalAnswer();return}stopVoice();previewStop(v);const id=uid();const a={id,key:key(v),button:b,input,message:msg,timer:0};localAnswer=a;b.textContent='음성 인식 중지';msg.textContent='기기 내 음성 인식 준비 중';msg.hidden=false;a.timer=setTimeout(()=>{if(localAnswer===a){cancelLocalAnswer();msg.textContent='인식 응답 시간 초과 · 직접 입력 가능'}},120000);command('startLocalAnswer',{lang:v.accent.value},id).catch(e=>{if(localAnswer===a){cancelLocalAnswer();msg.textContent='음성 인식 요청 실패 · 직접 입력 가능'}})});msg.hidden=true;return {b,msg}}
const SUBJECTS={english:'영어',math:'수학',science:'과학',social:'사회',history:'역사',geography:'지리',korean:'국어'};
function subjectOK(x){return x&&x.id!=='english'&&Object.prototype.hasOwnProperty.call(SUBJECTS,x.id)&&['title','explanation','question','answer','activity'].every(k=>safeText(x[k],k==='explanation'?3000:1500))&&['observation','general_knowledge','needs_verification'].includes(x.confidence)}
function subjectEn773(x){return x?.en&&['title','explanation','question','answer','activity'].every(k=>safeText(x.en[k],k==='explanation'?3000:1500))?x.en:null}
function discovery773(x){const keys=['title','question','answer','link'],limits={title:160,question:360,answer:1000,link:360};return Array.isArray(x?.discovery)?x.discovery.slice(0,5).filter(d=>d&&Object.prototype.hasOwnProperty.call(SUBJECTS,d.topic)&&['observation','general_knowledge','needs_verification'].includes(d.confidence)&&keys.every(k=>safeText(d[k],limits[k]))&&d.en&&keys.every(k=>safeText(d.en[k],limits[k]))):[]}
function renderDiscovery773(v,host,row,lang,memory){const steps=discovery773(row);if(!steps.length)return;const box=el('div','','ma775-discovery');box.append(el('strong','연결 탐구'));host.append(box);const step=el('div');box.append(step);function draw(){if(state.voice?.targets.some(t=>step.contains(t.node)))stopVoice();v.groups=v.groups.filter(g=>!step.contains(g.wrap));step.replaceChildren();const n=Math.min(memory.n||0,steps.length-1),d=steps[n],x=lang==='en-US'?d.en:d;const progress=el('div','','ma775-progress');for(let i=0;i<steps.length;i++)progress.append(el('span','',i<=n?'active':''));step.append(progress,el('small',(n+1)+' / '+steps.length+' · '+SUBJECTS[d.topic]),el('strong',x.title),el('small',d.confidence==='needs_verification'?'추가 사실 확인 필요':d.confidence==='observation'?'사진 관찰':'AI 일반 지식 · 별도 출처 검증 전'));languagePair773(v,step,d.en.link,d.link,lang);languagePair773(v,step,d.en.question,d.question,lang);const ans=el('div');ans.hidden=!memory.revealed;languagePair773(v,ans,d.en.answer,d.answer,lang);const reveal=button(memory.revealed?'답·원리 접기':'답·원리 확인',()=>{if(memory.revealed&&state.voice?.targets.some(t=>ans.contains(t.node)))stopVoice();memory.revealed=!memory.revealed;ans.hidden=!memory.revealed;reveal.textContent=memory.revealed?'답·원리 접기':'답·원리 확인'});step.append(reveal,ans);const nav=el('div','','ma775-nav'),prev=button('‹ 이전',()=>{if(n>0){memory.n=n-1;memory.revealed=false;draw()}}),next=button('다음 지식 ›',()=>{if(n+1<steps.length){memory.n=n+1;memory.revealed=false;draw()}});prev.disabled=n===0;next.disabled=n===steps.length-1;nav.append(prev,next);step.append(nav)}draw()}
function subjectCards(x){return Array.isArray(x?.subjects)?x.subjects.filter(subjectOK).slice(0,6):[]}
function languagePair773(v,parent,english,korean,initial='en-US'){
  const host=el('div','','ma775-pair'),primary=initial==='ko-KR'?korean:english,secondary=initial==='ko-KR'?english:korean,other=initial==='ko-KR'?'en-US':'ko-KR';parent.append(host);
  if(safeText(primary,6000)){const p=speechText(host,'p',primary,initial);listen(v,host,'듣기',[p])}else {host.append(el('small','이전 카드 번역 없음 · 다시 만들기 가능'));if(safeText(secondary,6000)){const p=speechText(host,'p',secondary,other);listen(v,host,'듣기',[p])}return}
  if(!safeText(secondary,6000)){host.append(el('small','이전 카드 번역 없음 · 다시 만들기 가능'));return}
  const alt=el('div','','ma775-alt');alt.hidden=true;const toggle=button(initial==='ko-KR'?'EN 보기':'뜻 보기',()=>{if(!alt.hidden&&state.voice?.targets.some(t=>alt.contains(t.node)))stopVoice();alt.hidden=!alt.hidden;toggle.textContent=alt.hidden?(initial==='ko-KR'?'EN 보기':'뜻 보기'):'번역 접기';toggle.setAttribute('aria-expanded',String(!alt.hidden))});toggle.className='ma775-translate';toggle.setAttribute('aria-expanded','false');host.append(toggle,alt);const q=speechText(alt,'p',secondary,other);listen(v,alt,'번역 듣기',[q]);
}
function renderSubjects(v,x){const sec=section(v,'다른 과목 · 수학·과학·사회·역사·지리·국어',false),rows=subjectCards(x);if(!rows.length){sec.append(el('small','위 학습 과목에서 원하는 과목을 선택해 이 사진으로 교재를 만들 수 있습니다.'));return}for(const row of rows){const b=el('div','','ma755-word ma775-subject'),host=el('div');let lang='ko-KR',answerOpen=false,discoveryMode=false;const memory={n:0,revealed:false};const toggle=button('한글 · EN',()=>{if(state.voice?.targets.some(t=>host.contains(t.node)))stopVoice();lang=lang==='ko-KR'?'en-US':'ko-KR';draw()});const top=el('div','','ma775-head');top.append(el('strong',SUBJECTS[row.id]),toggle);b.append(top,host);sec.append(b);function draw(){v.groups=v.groups.filter(g=>!host.contains(g.wrap));host.replaceChildren();toggle.textContent=lang==='ko-KR'?'한글 · EN':'EN · 한글';const en=subjectEn773(row),actual=lang==='en-US'&&en?'en-US':'ko-KR',data=actual==='en-US'?en:row;const steps=discovery773(row);if(steps.length){const mode=el('div','','ma775-nav ma775-mode');const core=button('핵심 학습',()=>{if(discoveryMode){if(state.voice?.targets.some(t=>host.contains(t.node)))stopVoice();discoveryMode=false;draw()}}),explore=button('연결 탐구 · '+steps.length+'단계',()=>{if(!discoveryMode){if(state.voice?.targets.some(t=>host.contains(t.node)))stopVoice();discoveryMode=true;draw()}});core.setAttribute('aria-pressed',String(!discoveryMode));explore.setAttribute('aria-pressed',String(discoveryMode));mode.append(core,explore);host.append(mode);if(discoveryMode){renderDiscovery773(v,host,row,actual,memory);return}}if(lang==='en-US'&&!en)host.append(el('small','이전 카드 영어 번역 없음 · 다시 만들기 가능'));host.append(el('strong',data.title),el('small',({observation:'사진에서 확인한 내용',general_knowledge:'AI 일반 지식 · 별도 출처 검증 안 됨',needs_verification:'추가 사실 확인 필요'})[row.confidence]));languagePair773(v,host,en?.explanation,row.explanation,actual);host.append(el('small','생각해 보기'));languagePair773(v,host,en?.question,row.question,actual);const ans=el('div');ans.hidden=!answerOpen;languagePair773(v,ans,en?.answer,row.answer,actual);languagePair773(v,ans,en?.activity,row.activity,actual);const reveal=button(answerOpen?'답·이유 접기':'답·이유 확인',()=>{if(answerOpen&&state.voice?.targets.some(t=>ans.contains(t.node)))stopVoice();answerOpen=!answerOpen;ans.hidden=!answerOpen;reveal.textContent=answerOpen?'답·이유 접기':'답·이유 확인'});host.append(reveal,ans)}draw()}}
function toggleQuestion(question,g){question.node.classList.add('ma767-question');question.node.tabIndex=0;question.node.setAttribute('role','button');question.node.setAttribute('aria-label',question.text+' · 재생/일시정지');question.node.addEventListener('click',e=>{if(window.getSelection()?.toString())return;const word=e.target.closest('.ma763-token');if(word&&question.node.contains(word)){e.preventDefault();e.stopImmediatePropagation();seekWord(question,Number(word.dataset.offset));return}e.preventDefault();e.stopImmediatePropagation();speak(g)},true);question.node.addEventListener('keydown',e=>{if(e.key==='Enter'||e.key===' '){e.preventDefault();speak(g)}})}

function dialogueRender(v,x){const sec=section(v,'실전 회화 · 질문하고 답하기',true),qs=conversations(x);if(!qs.length){sec.append(el('small','이전 학습 카드입니다. 다시 만들면 회화가 추가됩니다.'));return}let i=0;const host=el('div','','ma769-card');sec.append(host);sec.addEventListener('toggle',()=>{if(!sec.open)cancelLocalAnswer()});function show(){stopVoice();v.groups=v.groups.filter(g=>!host.contains(g.wrap));host.replaceChildren();const q=qs[i],head=el('div','','ma769-head');const prev=button('‹',()=>{if(i>0){i--;show()}}),next=button('›',()=>{if(i+1<qs.length){i++;show()}});prev.disabled=i===0;next.disabled=i===qs.length-1;head.append(prev,el('small',`${i+1} / ${qs.length} · ${q.pattern}`),next);host.append(head);const spoken=q.question.replace(/^For practice, (?:imagine|pretend)[^.!?]*[.!]\s+(?=\S.*\?$)/i,'');const questionHost=el('div');host.append(questionHost);const question=speechText(questionHost,'h3',spoken,'en-US');const qGroup=listen(v,questionHost,'질문 듣기',[question]);qGroup.wrap.classList.add('ma769-question-transport');toggleQuestion(question,qGroup);const translation=el('div','','ma775-alt');translation.hidden=true;const qKo=speechText(translation,'p',q.questionKo,'ko-KR');listen(v,translation,'번역 듣기',[qKo]);questionHost.append(translation);const meaning=button('뜻 보기',()=>{if(!translation.hidden&&state.voice?.targets.some(t=>translation.contains(t.node)))stopVoice();translation.hidden=!translation.hidden;meaning.textContent=translation.hidden?'뜻 보기':'번역 접기'});const tools=el('div','','ma769-tools');tools.append(meaning,realLink(spoken));const input=el('textarea');input.placeholder='영어로 답해 보세요';input.setAttribute('aria-label','내 영어 답변');input.hidden=true;const {b,msg}=localAnswerControls(v,host,input);const orig=b.onclick;b.onclick=()=>{input.hidden=false;orig()};const answer=el('div','','ma765-answer');answer.hidden=true;languagePair773(v,answer,q.answer,q.answerKo);const other=el('details');other.append(el('summary','다른 답변'));for(const a of q.alternatives){languagePair773(v,other,a.en,a.ko)}if(q.alternatives.length)answer.append(other);const actions=el('div','','ma769-actions');const reveal=button('예시 답변 확인',()=>{answer.hidden=!answer.hidden;reveal.textContent=answer.hidden?'예시 답변 확인':'예시 답변 접기'});actions.append(b,reveal);host.append(actions,msg,input,answer,tools);const typed=button('직접 입력',()=>{input.hidden=!input.hidden;if(!input.hidden)input.focus()});host.append(typed);voiceUI()}show()}
function archive(v){const sec=section(v,'나의 단어장 · 모든 날짜',false),search=el('input');search.type='search';search.placeholder='영어·한글 검색';const due=button('복습할 단어',()=>{onlyDue=!onlyDue;due.setAttribute('aria-pressed',String(onlyDue));draw()});due.setAttribute('aria-pressed','false');let onlyDue=false;const body=el('div');sec.append(search,due,body);search.oninput=draw;function draw(){stopVoice();v.groups=v.groups.filter(g=>!body.contains(g.wrap));body.replaceChildren();const query=search.value.toLowerCase(),rows=Object.entries(vault).filter(([k,w])=>w&&safeText(w.en,150)&&safeText(w.ko,200)&&safeText(w.example)&&Array.isArray(w.sources)&&(!query||(w.en+' '+w.ko).toLowerCase().includes(query))&&(!onlyDue||w.due<=Date.now()));body.append(el('small',`${rows.length}개 · 이 기기의 학습 단어장`));if(!rows.length){body.append(el('p','저장된 단어가 없습니다. 오늘의 단어에서 저장하세요.'));return}for(const [k,w]of rows.slice(0,100)){const card=el('div','','ma755-word');const en=speechText(card,'strong',w.en,'en-US');const ko=el('p',w.ko);const ex=speechText(card,'p',w.example,'en-US');card.append(ko);listen(v,card,'발음',[en]);listen(v,card,'예문 듣기',[ex]);card.append(realLink(w.en));for(const src of w.sources.slice(-5).reverse()){if(!src||!/^\d{4}-\d{2}-\d{2}$/.test(src.day)||!/^(?:v?[0-9]{1,18})$/.test(src.id)||src.remote)continue;card.append(button(src.day+' 원본 보기',()=>{stopVoice();previewStop(v);const current=v.source();if(current.day===src.day&&String(current.id)===src.id){current.openOriginal?.();return}const ok=current.openSaved?.(src.day,src.id);if(!ok)status('원본을 찾지 못했습니다. 해당 날짜의 일기에서 확인하세요.')}))}card.append(button('다시 학습',()=>{if(reviewWord(k,false))draw()}),button('기억했어요',()=>{if(reviewWord(k,true))draw()}),button('삭제',()=>{if(confirm('이 단어만 단어장에서 삭제할까요? 일기와 학습카드는 유지됩니다.')){const next={...vault};delete next[k];if(saveVault(next))draw()}}));body.append(card)}if(rows.length>100)body.append(el('small','100개까지 표시 · 검색으로 나머지 단어를 확인하세요.'));voiceUI()}sec.addEventListener('toggle',()=>{if(sec.open)draw()});return draw}

function render(){const v=state.view;if(!v?.panel.isConnected||!v.details.open||!v.ready)return;stopVoice();previewStop(v);v.result.replaceChildren();v.groups=[];const x=state.lessons[key(v)];if(!validLesson(x)){archive(v);return}const story=section(v,'오늘의 이야기',true);languagePair773(v,story,x.story,x.storyKo);dialogueRender(v,x);
const h=section(v,'사진·영상 분석 · 읽기·독해',false);h.append(el('small',typeof x.mediaSource==='string'?x.mediaSource+' · 음성 제외':'AI 사진·영상 분석'));languagePair773(v,h,x.en,x.ko);if(x.summary.trim()!==x.ko.trim()){const legacy=el('details');legacy.append(el('summary','기존 분석 원문 (보존)'),el('p',x.summary));h.append(legacy)}
const wordSec=section(v,'오늘의 단어·표현',false),words=el('div','','ma755-words');wordSec.append(words);let refreshArchive=()=>{};for(const w of x.words){const item=el('div','','ma755-word ma775-word');languagePair773(v,item,w.en,w.ko);const save=button(vault[termKey(w)]?'저장됨 · 출처 추가':'＋ 단어장',()=>{if(addWord(w,v)){save.textContent='저장됨 · 출처 추가';status('단어장에 저장했습니다.');refreshArchive()}});const tools=el('div','','ma775-nav');tools.append(save,realLink(w.en));item.append(tools,el('small','예문'));languagePair773(v,item,w.example,w.exampleKo);words.append(item)}refreshArchive=archive(v);const quiz=section(v,'사진·영상 퀴즈',false);for(const q of x.quiz)quizRender(v,quiz,q);renderSubjects(v,x);voiceUI();}
function parse777(t){return JSON.parse(String(t||'').trim().replace(/^```(?:json)?\s*/i,'').replace(/\s*```$/,''))}
function check777(x){if(!validLesson(x)||!x.storyKo||(x.dialogue!==undefined&&(conversations(x).length<4||conversations(x).length>8)))throw Error('교재 형식 검증 실패 · 이야기 한글 번역 누락');return x}
function merge777(j,x,coreOnly=false){if(j.mediaSource)x.mediaSource=j.mediaSource;const prior=state.lessons[j.key],incoming=subjectCards(x);if(j.subject!=='english'&&j.subject!=='all'&&!incoming.some(a=>a.id===j.subject))throw Error('선택 과목 응답 누락 · 이전 카드 보존');const merged=Object.fromEntries(subjectCards(prior).map(a=>[a.id,a]));for(const a of incoming){if(j.subject!=='all'&&a.id!==j.subject)continue;const prev=merged[a.id];if((!j.auto&&!coreOnly)||!prev){merged[a.id]=a;continue}const same=['title','explanation','question','answer','activity'].every(k=>a[k]===prev[k]);if(same){let next=prev;if(!subjectEn773(prev)&&subjectEn773(a))next={...next,en:a.en};if(!coreOnly&&discovery773(a).length>=3)next={...next,discovery:a.discovery};merged[a.id]=next}}return (coreOnly||j.auto||j.subject!=='english'&&j.subject!=='all')&&validLesson(prior)?{...prior,subjects:Object.values(merged)}:{...x,subjects:Object.values(merged)}}
async function saveCore777(j,t){try{const x=check777(parse777(t));const finalCard=merge777(j,x,true);if(typeof x.studyPlace781==='string'&&x.studyPlace781.length<=100)finalCard.studyPlace781=x.studyPlace781;await save(j.key,finalCard);j.coreSaved=true;if(j.auto&&pending[j.key]){pending[j.key].needsDiscovery=true;persist771()}if(state.view&&key(state.view)===j.key)render();const [day,media]=j.key.split('|');command('galleryStudyRefresh',{day,media}).catch(()=>{});status('연결 탐구 생성 중 · 화면 이동 가능');return true}catch(e){status('핵심 저장 검증 실패 · '+e.message);return false}}
async function event(e){if(e.type==='relayStatus8'){handleRelayStatus8(e);return}if(e.type==='bgStatus785'){bgNative785=e;nativeAt787=Date.now();autoStatus771();paint787();return}if(e.type==='studyLocalAnswer'){const a=localAnswer;if(!a||a.id!==e.id||!state.view||a.key!==key(state.view)||!a.input.isConnected)return;a.message.textContent=e.message||'';if(e.kind==='result'&&e.text)a.input.value=e.text;if(['result','error','cancelled'].includes(e.kind)){clearTimeout(a.timer);a.button.textContent='영어로 말하기';localAnswer=null}return}if(e.type==='studyLocation'){const a=locationJob;const v=state.view;if(!a||a.id!==e.id||!v||a.key!==key(v))return;clearTimeout(a.timer);locationJob=null;a.button.disabled=false;a.message.textContent=e.message||'';if(typeof e.place==='string'&&e.place.length<=100)v.place.value=e.place;return}if(e.type==='studySpeech'){const p=state.voice,v=state.view;if(!p||e.voiceId!==p.id||!v?.panel.isConnected||p.key!==key(v))return;const t=p.targets[e.index];p.message=e.message||'';if(Number.isInteger(e.index)&&e.index>=0&&e.index<p.targets.length){p.index=e.index;if(e.kind==='start'||e.kind==='range')p.fraction=Math.min(1,Math.max(0,e.start/Math.max(1,t?.length||1)))}if(e.round)p.round=e.round;if(e.kind==='start'||e.kind==='range'){clearTimeout(p.timer);p.phase='playing';if(e.kind==='start'){clearMark(v);const section=t?.node.closest('.ma755-section');if(section&&!section.open)section.open=true}if(t?.node.isConnected&&Number.isInteger(e.start)&&Number.isInteger(e.end)&&e.end>e.start&&e.start>=0&&t.base+e.end<=t.text.length){clearMark(v);const start=t.base+e.start,end=t.base+e.end;for(const w of t.part.tokens)if(w.start<end&&w.end>start)w.node.classList.add('ma763-reading')}}else if(e.kind==='paused'){clearTimeout(p.timer);p.phase='paused'}else if(e.kind==='preparing'){p.phase='preparing';watchdog(p)}else if(e.kind==='done'){clearTimeout(p.timer);p.phase='done';clearMark(v)}else if(e.kind==='stopped'||e.kind==='error'){clearTimeout(p.timer);p.phase='stopped';clearMark(v)}voiceUI();return}const j=state.job;if(!j||e.id!==j.id)return;if(e.type==='studyCore777'){j.staged=true;if(!j.coreSaving)j.coreSaving=saveCore777(j,e.text);return}if(e.type==='studyActive777'){if(!j.coreSaved)status(e.message||'생성 작업 계속 진행 중');return}if(e.type==='studyResult777'){if(j.saving)return;j.staged=true;j.text=String(e.text||'');e={...e,type:'done'}}if(e.type==='models'){state.modelRevision++;state.models=Array.isArray(e.models)?e.models.filter(m=>typeof m.slug==='string'&&typeof m.label==='string'):[];if(!state.models.some(m=>m.slug===state.model))state.model=state.models[0]?.slug||'';if(!BG785&&!prefs.model&&state.model){prefs.model=state.model;persist771()}sync();return}if(e.type==='progress'){if(j.op==='generate')j.nativeSeen789=true;if(j.op==='generate'&&/^영상 이미지 [0-9]+장 확보/.test(e.message||'')){j.mediaSource=e.message.split(' · ')[0];snapshot777(j)}status(e.message||'처리 중…');return}if(e.type==='probe'){state.verified=true;clearAuth789();persist771();finishJob(j);status(e.message);sync();configure785(true);schedule771();return}if(e.type==='session'){state.verified=false;state.connected=!!e.connected;if(BG785){try{localStorage.setItem(BGMODELS785,JSON.stringify({at:Date.now(),connected:state.connected,models:state.models}))}catch{}}finishJob(j);if(state.connected){state.autoChecking=false;clearAuth789();persist771();recoverBlocked783();wake783()}else{state.autoChecking=false;sessionBlocked781=true;sessionRetries779=3;holdAuth789('auth','ChatGPT 계정 연결 필요');persist771();autoStatus771()}status(state.connected?(state.model?'계정 연결 완료 · 사진/영상 분석 가능':'이미지 분석 가능 모델 없음'):'ChatGPT 계정을 먼저 연결해 주세요.');sync();return}if(e.type==='delta'){j.nativeSeen789=true;j.text+=String(e.text||'');if(j.text.length>64000){command('cancel',{},j.id).catch(()=>{});finishJob(j);status('응답 길이 초과');finishAuto771(j,false,'응답 길이 초과');sync()}return}if(e.type==='error'){if(j.coreSaving)await j.coreSaving;if(state.job!==j)return;rememberFailure777(j);finishJob(j);if(e.reconnect||((j.op==='login'||j.op==='session')&&!/다른 AI 작업|백그라운드 자동 학습 진행 중/.test(e.message||''))){state.connected=false;state.verified=false;state.models=[];state.model='';state.modelRevision++}status(e.message||'AI 응답 실패');finishAuto771(j,false,e.message);if(j.op==='session'){state.autoChecking=false;sessionRetries779++;const kind=classify783(e.message);holdAuth789(kind,e.message);if(!retryable779(e.message))sessionBlocked781=true;persist771();schedule771(60000)}sync();return}if(e.type==='done'){if(j.saving)return;j.saving=true;clearTimeout(j.timer);try{if(j.coreSaving)await j.coreSaving;const x=check777(parse777(j.text));state.verified=true;const finalCard=merge777(j,x,false);if(typeof x.studyPlace781==='string'&&x.studyPlace781.length<=100)finalCard.studyPlace781=x.studyPlace781;await save(j.key,finalCard);const count=1+new Set(subjectCards(finalCard).map(a=>a.id)).size;const required=subjectCards(finalCard).filter(a=>j.subject==='all'||a.id===j.subject);const discoveryOK=!j.staged||j.subject==='english'||required.length===(j.subject==='all'?6:1)&&required.every(a=>subjectEn773(a)&&discovery773(a).length>=3);const ok=(j.subject!=='all'||count===7)&&discoveryOK;if(!ok){j.coreSaved=true;if(j.auto&&pending[j.key])pending[j.key].needsDiscovery=true;rememberFailure777(j)}else if(retry777?.key===j.key){retry777=null;write777(RETRY777,null)}finishAuto771(j,ok,discoveryOK?'일부 과목 누락 · 기존 생성분 보존':'연결 탐구 일부 누락 · 핵심 카드 보존');const [day,media]=j.key.split('|');command('galleryStudyRefresh',{day,media}).catch(()=>{});if(state.view&&key(state.view)===j.key)render();status(ok?(j.subject==='all'?`학습 카드 ${count}/7 저장 완료`:'학습 카드 저장 완료'):`핵심 카드 ${count}/7 저장 · 일부 탐구/과목 재시도 필요`);command('studyAck777',{},j.id).catch(()=>{})}catch(err){rememberFailure777(j);status('카드 생성 실패 · '+err.message);finishAuto771(j,false,err.message)}finally{finishJob(j);sync();schedule771()}}}

function mount(host,source){if(!host||!source)return;const prior=state.view;if(prior?.panel.isConnected&&prior.panel.parentElement===host)return;stopVoice();previewStop(prior);prior?.detachObserver?.disconnect();const panel=el('section','','ma755-panel');const title=el('div','','ma755-title');title.append(el('strong','AI 배움'),el('small','현재 사진·영상에서 바로 만들기'));const details=el('details');const summary=el('summary','AI 학습 카드');details.append(summary);panel.append(title,details);host.append(panel);const v={panel,details,source,ready:false,day:'',id:'',remote:false,modelRevision:-1};state.view=v;v.detachObserver=new MutationObserver(()=>{if(!panel.isConnected&&state.view===v){stopVoice();previewStop(v);v.detachObserver.disconnect()}});for(let n=host;n&&n!==document;n=n.parentNode)v.detachObserver.observe(n,{childList:true});function init(){if(v.ready)return;const row=el('div','','ma755-row'),account=el('small','계정 확인 전'),login=button('ChatGPT 계정 연결',()=>request('login')),refresh=button('계정 다시 확인',()=>request('session')),probe=button('실제 AI 연결 테스트',()=>request('probe',{model:state.model})),sel=el('select');sel.setAttribute('aria-label','AI 모델');sel.onchange=()=>{preference785('model',sel.value);sync()};row.append(account,login,refresh,probe,sel);row.append(el('small','최초 1회 브라우저에서 기존 ChatGPT 계정 승인 · 별도 API 결제 없음'));const chosen=el('p','','ma755-selected');const subject=el('select');subject.setAttribute('aria-label','학습 과목');for(const [id,label] of Object.entries({all:'전체 과목 · 7개',...SUBJECTS})){const o=el('option',label);o.value=id;subject.append(o)}subject.value='all';const place=el('input');place.placeholder='장소 (선택 · 시/지역만)';place.maxLength=100;place.setAttribute('aria-label','확인한 장소');const locMessage=el('small','장소는 선택 사항이며 AI에 전송하기 전 확인합니다.');const locate=button('촬영 위치 확인',()=>{const v=state.view,now=source();if(!v||!now||!now.id||now.remote||locationJob)return;if(!confirm('원본 사진·영상의 GPS를 읽고 OS 위치 검색으로 도시/지역을 확인할까요? OS 위치 검색에 좌표가 사용될 수 있습니다. AI에는 확인한 지역명만 전달합니다.'))return;const id=uid();locate.disabled=true;locMessage.textContent='촬영 위치 확인 중';const a={id,key:key(v),button:locate,message:locMessage,timer:0};locationJob=a;a.timer=setTimeout(()=>{if(locationJob===a){locationJob=null;locate.disabled=false;locMessage.textContent='위치 응답 시간 초과 · 직접 입력 가능'}},18000);command('studyLocation',{media:now.id},id).catch(()=>{if(locationJob===a){clearTimeout(a.timer);locationJob=null;locate.disabled=false;locMessage.textContent='위치 확인 실패 · 직접 입력 가능'}})});const subjectRow=el('div','','ma755-row ma769-subject');const placeSettings=el('details');placeSettings.append(el('summary','촬영 장소 · 부가 학습'),place,locate,locMessage);subjectRow.append(el('small','학습 과목 · 영어 기본'),subject,placeSettings);const gen=button('현재 미디어로 카드 만들기',()=>{const v=state.view,now=source();if(!v||!now||!now.id||now.remote)return;if(!confirm('선택 과목: '+(subject.value==='all'?'전체 7과목':SUBJECTS[subject.value])+(place.value.trim()?' · 장소: '+place.value.trim():'')+'\n'+(now.id.startsWith('v')?'선택 영상의 시간순 프레임(음성 제외)':'선택 사진')+'과 현재 일기 글을 ChatGPT에 전송하여 학습 카드를 만들까요?'))return;request('generate',{media:now.id,day:now.day,note:String(now.note||'').slice(0,12000),model:state.model,remote:false,subject:subject.value,place:place.value.trim().slice(0,100)})});gen.className='ma755-primary';const cancel=button('요청 중지',()=>{const j=state.job;if(j&&!j.saving){rememberFailure777(j);finishJob(j);status('요청 중지 · 다시 시도할 수 있습니다.');finishAuto771(j,false,'사용자 중지');sync();command('cancel',{},j.id).catch(e=>status('중지 요청: '+e.message))}});const voice=el('div','','ma755-row');function choose(label,vals){const s=el('select');s.setAttribute('aria-label',label);for(const [k,t]of vals){const o=el('option',t);o.value=k;s.append(o)}return s}const accent=choose('발음 지역',[['en-US','미국식'],['en-GB','영국식']]),rate=choose('발음 속도',[['0.65','0.65× 느리게'],['0.85','0.85× 천천히'],['1','1× 보통'],['1.2','1.2× 빠르게']]),repeat=choose('반복',[['1','1회'],['2','2회'],['3','3회']]);for(const [k,c] of Object.entries({accent,rate,repeat})){if([...c.options].some(o=>o.value===prefs[k]))c.value=prefs[k];c.onchange=()=>{preference785(k,c.value);syncSettings785()}}voice.className='ma761-settings';voice.append(accent,rate,repeat);const speedHint=el('small','발음 속도 · 다음 재생부터 적용','ma763-hint');const st=el('p','','ma755-status');st.setAttribute('aria-live','polite');const retry=button('중단된 수동 생성 다시 시도',()=>{if(!retry777||state.job||!state.connected)return;const b={...retry777.body};if(!state.models.some(m=>m.slug===b.model)){status('이전에 사용한 모델을 다시 선택할 수 없습니다. 모델을 확인해 주세요.');return}request('generate',b)});retry.hidden=!retry777;const result=el('div','','ma755-result');const autoRow=el('div','','ma755-row'),auto=el('input'),autoLabel=el('label','직접 추가한 달력의 누락 학습 자동 생성'),autoInfo=el('small');auto.type='checkbox';auto.checked=!!prefs.auto;autoLabel.prepend(auto);auto.onchange=()=>{if(!setAuto783(auto.checked))auto.checked=!!prefs.auto};const autoMode=el('select');autoMode.setAttribute('aria-label','자동 생성 AI 모델');for(const [value,label] of [['sol','자동 생성: GPT-6.2 Sol'],['selected','자동 생성: 직접 선택한 모델']]){const o=el('option',label);o.value=value;autoMode.append(o)}autoMode.value=prefs.autoModelMode781||'sol';autoMode.onchange=()=>{preference785('autoModelMode781',autoMode.value);syncSettings785()};v.autoMode785=autoMode;autoRow.append(autoMode);const autoPlace=el('input'),placeLabel=el('label','자동 학습에 촬영 도시·지역 후보 사용');autoPlace.type='checkbox';autoPlace.checked=!!prefs.autoPlace;placeLabel.prepend(autoPlace);autoPlace.onchange=()=>{preference785('autoPlace',autoPlace.checked);syncSettings785()};v.autoPlace785=autoPlace;autoRow.append(autoLabel,placeLabel,autoInfo,button('실패 작업 다시 시도',()=>retryAll783()));details.append(row,autoRow,chosen,subjectRow,gen,cancel,st,retry,voice,speedHint,result);v.autoInfo=autoInfo;v.autoToggle783=auto;autoStatus771();Object.assign(v,{account,login,refresh,probe,sel,chosen,subject,place,locate,locMessage,gen,cancel,status:st,retry,result,accent,rate,repeat,groups:[],ready:true});paintStatus777();}
details.ontoggle=()=>{if(state.view!==v)return;if(details.open){init();update(true);let recovering=false;try{recovering=!!localStorage.getItem(ACTIVE777)}catch{}if(recovering&&!state.job)restore777();if(!recovering&&!state.connected&&!state.job&&!v.checked){v.checked=true;request('session')}}else {stopVoice();previewStop(v)}};}
function update(force=false){const v=state.view;if(!v?.panel.isConnected||!v.details.open||!v.ready)return;const s=v.source();if(!s)return;const changed=v.day!==s.day||v.id!==s.id||v.remote!==!!s.remote||v.index!==s.index||v.total!==s.total;if(!changed&&!force)return;if(changed){if(locationJob){clearTimeout(locationJob.timer);locationJob.button.disabled=false;locationJob=null}v.place.value='';v.locMessage.textContent='장소는 선택 사항이며 AI에 전송하기 전 확인합니다.'}v.day=s.day;v.id=s.id||'';v.remote=!!s.remote;v.index=s.index;v.total=s.total;v.chosen.textContent=!v.id?'이 날짜에 사진·영상이 없습니다.':v.remote?'원격 미디어: 현재 버전은 원본 기기에서 생성해 주세요.':`${s.index+1} / ${s.total} · 현재 ${v.id.startsWith('v')?'영상 (시간순 프레임 분석 · 음성 제외)':'사진'} 선택됨`;if(changed||!v.rendered){v.rendered=true;render()}sync()}
function galleryCard(day,id){if(!/^\d{4}-\d{2}-\d{2}$/.test(day)||!/^(?:v?[0-9]{1,18})$/.test(id))return null;const x=state.lessons[day+'|'+id];return validLesson(x)?{...x,words:x.words.map(w=>({...w,savedInVault:!!vault[termKey(w)]})),dialogue:conversations(x),subjects:subjectCards(x).map(a=>({...a,en:subjectEn773(a),discovery:discovery773(a)})),voicePrefs:{accent:prefs.accent,rate:Number(prefs.rate),repeat:Number(prefs.repeat)}}:null}
function gallerySaveWord(day,id,i){const x=galleryCard(day,id);if(!x||!Number.isInteger(i)||i<0||i>=x.words.length)return false;return addWord(x.words[i],{day,id,remote:false})}
function galleryArm(day){stopVoice();return command('galleryStudyArm',{day}).catch(()=>{})}function galleryDisarm(){return command('galleryStudyDisarm').catch(()=>{})}
window.MoaInline755={mount,update,event,relayNative8,relayRevoke8,relayWorkerReady805,relayTake803,relayClear803,validLesson,galleryCard,gallerySaveWord,galleryArm,galleryDisarm,queueNewMedia:queue771,mountAutoSettings:mountAutoSettings783,backgroundTick785,backgroundNotice789,invalidateScope789,invalidateBackground:invalidateBackground785};if(RELAY805)return;window.addEventListener('moa:study-media-committed',wake783);window.addEventListener('moa:native-diary-committed',wake783);document.addEventListener('visibilitychange',()=>{if(!document.hidden){state.autoChecking=false;if(!sessionBlocked781)sessionRetries779=0;wake783()}});window.addEventListener('online',()=>{if(!sessionBlocked781){state.autoChecking=false;sessionRetries779=0}wake783()});setInterval(()=>{mountAutoSettings783();if(!BG785&&prefs.auto&&!document.hidden&&!state.job)pump771()},15000);migrate779();if(!BG785){configure785();setInterval(()=>{void refresh787()},5000);document.addEventListener('visibilitychange',()=>{if(!document.hidden)void refresh787(true)});window.addEventListener('storage',e=>{if(e.key===ENGINE7_KEY){if(relay8Busy)void command('relayStop8').catch(()=>{});configure785(true);sync();wake783();}if(e.key===LIVE787||e.key===SAVE787){paint787();if(e.key===SAVE787)void refresh787(true)}if(e.key===BGREV785||e.key===BGSTATUS785||e.key===BGMODELS785){void reloadForeground785().then(autoStatus771).catch(()=>{})}})}schedule771();document.addEventListener('visibilitychange',()=>{if(document.hidden){stopVoice();previewStop(state.view)}});window.addEventListener('pagehide',()=>{stopVoice();previewStop(state.view)});window.addEventListener('blur',()=>{if(document.hidden)stopVoice()});
const style=el('style');style.textContent=`.ma767-question{cursor:pointer;border-radius:8px;padding:8px;background:#e4eee7;color:#244d36;touch-action:manipulation}.ma767-question:focus-visible{outline:2px solid #44826b}.ma767-answerstatus{display:block;margin:4px 0}.ma755-panel input:not([type=range]){max-width:100%;box-sizing:border-box;font:inherit;padding:8px;border:1px solid #bdc9c1;border-radius:8px}.ma755-panel{margin:12px 0;padding:14px;border:1px solid #b7c6bc;border-radius:16px;background:var(--surface,#fff);color:var(--ink,#20372b)}.ma755-title{display:flex;flex-wrap:wrap;gap:6px 12px;align-items:center}.ma755-title small,.ma755-panel small{opacity:.78}.ma755-panel summary{cursor:pointer;font-weight:650;margin-top:9px}.ma755-row{display:flex;align-items:center;gap:6px;flex-wrap:wrap;margin:8px 0}.ma755-panel button,.ma755-panel select{font:inherit;color:inherit;border:1px solid #bdc9c1;border-radius:10px;background:transparent;padding:8px 10px;min-height:40px}.ma755-panel button:disabled{opacity:.45}.ma755-panel .ma755-primary{background:#284f3b;color:white;width:100%;font-weight:700}.ma755-panel p{white-space:pre-wrap;overflow-wrap:anywhere;margin:7px 0}.ma755-panel h3,.ma755-panel h4{margin:10px 0}.ma755-summary,.ma755-word,.ma755-quiz{border:1px solid #d0dcd4;border-radius:12px;padding:10px;margin:6px 0}.ma755-words{display:grid;grid-template-columns:repeat(auto-fit,minmax(120px,1fr));gap:6px}.ma755-word small,.ma755-quiz small{display:block}.ma755-result button{margin:3px}.ma755-section{border:1px solid #d0dcd4;border-radius:12px;padding:10px;margin:8px 0}.ma755-section summary{margin:0;padding:5px 0}.ma761-settings{display:flex;gap:6px;flex-wrap:wrap;margin:8px 0}.ma761-settings select{flex:1;min-width:0;font-size:13px;border-radius:999px}.ma763-actions{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:6px}.ma763-listen{display:flex;align-items:center;flex-wrap:wrap;gap:3px;margin:4px 0;min-width:0}.ma763-listen[data-active="1"]{grid-column:1/-1}.ma755-panel .ma763-main{display:flex;align-items:center;justify-content:center;gap:5px;flex:1;min-width:0;min-height:40px;margin:0;font-size:13px;font-weight:600;border-radius:999px;border:1px solid #c5d3c9;background:transparent;white-space:normal;position:relative;isolation:isolate;overflow:hidden}.ma763-listen[data-active="1"] .ma763-main{background:#e4efe7;border-color:#2b6745;color:#214f36}.ma763-listen[data-active="1"] .ma763-main:before{content:"";position:absolute;inset:0 auto 0 0;width:var(--ma763-progress);background:#badac4;z-index:-1;pointer-events:none}.ma763-listen-icon{width:18px;height:18px;flex:none;display:grid;place-items:center}.ma763-listen-icon svg,.ma763-mini svg{width:18px;height:18px}.ma763-tools{display:flex;gap:2px}.ma755-panel .ma763-mini{width:40px;height:40px;min-height:40px;padding:0;margin:0;border:0;border-radius:50%;display:grid;place-items:center;background:transparent}.ma763-mini:active,.ma763-main:active{opacity:.8}.ma763-listen input[type=range]{width:100%;height:18px;accent-color:#2b6745;margin:0;touch-action:pan-y}.ma763-listen .ma763-info{flex-basis:100%;font-size:11px;line-height:1.35;overflow-wrap:anywhere}.ma763-token{cursor:pointer;white-space:normal;border-radius:3px}.ma763-reading{background:#c9e7d2;color:#153b27;box-decoration-break:clone;-webkit-box-decoration-break:clone}.ma763-hint{font-size:11px}.ma755-section[open]>summary{margin-bottom:8px}.ma755-panel [hidden]{display:none!important}.ma765-preview{position:sticky;top:0;z-index:2;background:var(--surface,#fff);border:1px solid #bdc9c1;border-radius:12px;padding:6px;margin:8px 0}.ma765-previewbar{display:flex;align-items:center;gap:4px;flex-wrap:wrap}.ma765-previewbar small{flex:1}.ma765-stage img,.ma765-stage video{display:block;max-height:min(26vh,220px);width:100%;object-fit:contain;background:#151515;border-radius:8px}.ma765-stage small{display:block}.ma765-external{display:inline-flex;align-items:center;padding:8px;color:inherit;min-height:38px}.ma765-quiz button[data-result=correct]{background:#d4efdf;border-color:#39774f}.ma765-quiz button[data-result=wrong]{background:#f9e4dc;border-color:#a34f39}.ma765-feedback{min-height:1.4em;font-weight:600}.ma755-panel textarea,.ma755-panel input[type=search]{display:block;width:100%;box-sizing:border-box;padding:10px;border:1px solid #bdc9c1;border-radius:10px;font:inherit;background:transparent;color:inherit}.ma765-answer{border-top:1px solid #bdc9c1;padding:8px 0}.ma755-panel [hidden]{display:none!important}`;document.head.append(style);
const r769style=el('style');r769style.textContent=`.ma769-card{padding:9px;background:#f8faf8;border:1px solid #d2dfd6;border-radius:13px}.ma769-head{display:grid;grid-template-columns:44px minmax(0,1fr) 44px;align-items:center;gap:5px;text-align:center}.ma769-card .ma769-head button{min-height:42px;padding:2px;font-size:23px}.ma769-card .ma767-question{margin:7px 0 3px;font-size:19px;line-height:1.4;padding:13px;min-height:44px}.ma769-question-transport:not([data-active="1"]){display:none!important}.ma769-question-transport .ma763-main{max-width:140px}.ma769-tools,.ma769-actions{display:grid;grid-template-columns:1fr 1fr;gap:6px;margin:6px 0}.ma769-card .ma769-actions button,.ma769-card .ma769-tools button{width:100%;min-height:44px;padding:6px 4px;white-space:normal;font-size:14px}.ma769-actions button:first-child{background:#28513d;color:white}.ma769-card [hidden]{display:none!important}.ma769-card textarea{width:100%;min-height:64px;box-sizing:border-box}.ma769-card .ma765-answer{padding:9px;margin-top:6px}.ma769-card .ma765-answer p{margin:4px 0}.ma769-subject details{flex-basis:100%}.ma769-subject details summary{font-size:12px;color:#5b685f}`;document.head.append(r769style);
const r775style=el('style');r775style.textContent=`.ma755-panel .ma775-pair{padding:6px 0;display:flow-root}.ma755-panel .ma775-pair p{font-size:15px;line-height:1.55}.ma755-panel .ma775-translate{display:block;margin-left:auto;min-height:36px;padding:4px 10px;font-size:12px;color:#245b46;background:#edf4ef;border:0}.ma755-panel .ma775-alt{padding:6px 9px;border-left:2px solid #8fbaa3;background:#f3f7f4;border-radius:6px;margin:4px 0}.ma755-panel .ma775-alt[hidden]{display:none!important}.ma775-word,.ma775-subject,.ma775-discovery{border:1px solid #dce6df;border-radius:12px;padding:10px;margin:8px 0;background:#fff}.ma775-nav,.ma775-head{display:flex;align-items:center;gap:6px;justify-content:space-between;margin:5px 0}.ma775-nav button{flex:1;min-width:0;font-size:13px}.ma775-discovery>.ma775-nav button:last-child,.ma775-discovery .ma775-nav button:last-child{background:#245b46;color:white}.ma775-progress{display:flex;gap:4px;margin:8px 0}.ma775-progress span{flex:1;height:4px;background:#dce6df;border-radius:3px}.ma775-progress span.active{background:#245b46}.ma775-discovery strong,.ma775-discovery small{display:block;margin:5px 0}.ma775-subject [hidden]{display:none!important}.ma775-word .ma763-main{font-size:12px;min-height:36px}.ma775-mode button[aria-pressed="true"]{background:#245b46;color:#fff}`;document.head.append(r775style);

let resumeTicks777=0;setInterval(()=>{paintStatus777();if(!BG785&&!state.job&&!document.hidden&&resumeTicks777<8){resumeTicks777++;restore777()}else if(!BG785&&state.job?.restored&&!document.hidden&&++resumeTicks777%5===0)recover777()},1000);document.addEventListener('visibilitychange',()=>{if(!document.hidden){restore777();recover777();paintStatus777()}});
})();
