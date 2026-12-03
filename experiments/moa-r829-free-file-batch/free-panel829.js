// Ordinary ChatGPT Free manual share/return. No server or model API.
// Original R791 contract is injected at build.
const freeContract827=__FREE_CONTRACT_827__;
const freeKey827='moa.study.free827.pending.v1';
const freeFormat827='MOA_FREE_BATCH_R791_V1';
const freeQueueKey829='moa.study.free829.queue.v1';
const freeMax829=10,freeFrameBudget829=30,freeReturnMax829=2700000;
const freeKeyPattern829=/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/;
function freeQueue829(){
 try{const q=JSON.parse(localStorage.getItem(freeQueueKey829)||'null');return q&&q.version===1&&freeUUID827.test(q.id)&&Array.isArray(q.keys)&&q.keys.every(k=>freeKeyPattern829.test(k))&&new Set(q.keys).size===q.keys.length&&q.total===q.keys.length&&q.total>0?q:null}catch{return null}
}
function freeQueueSave829(q){if(!write777(freeQueueKey829,q))throw Error('전체 학습 대기열 저장 실패')}
function freeGroup829(keys,limit=freeMax829){
 const out=[];let frames=0;
 for(const key of keys){const cost=key.split('|')[1].startsWith('v')?6:1;if(out.length>=limit||frames+cost>freeFrameBudget829)break;out.push(key);frames+=cost}
 return out;
}
async function freeQueuePending829(q,scope){
 const keys=[];let saved=0,removed=0;
 for(const k of q.keys){if(freeLegacy827(k)||(await freeExisting827(k)).exists){saved++;continue}if(!scope.has(k)){removed++;continue}keys.push(k)}
 return {keys,saved,removed,total:q.total};
}
let freeQueueInfo829='';
const freeWait827=new Map();
let freeBusy827=false,freePanel827=null,freeStatus827='미생성 자료를 선택하고 시작하세요.';
const freeHash827=async v=>Array.from(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode(JSON.stringify(v))))).map(x=>x.toString(16).padStart(2,'0')).join('');
const freeHex827=/^[0-9a-f]{64}$/;
const freeUUID827=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/;
const freeExact827=(o,keys)=>!!o&&typeof o==='object'&&!Array.isArray(o)&&Object.keys(o).length===keys.length&&keys.every(k=>Object.hasOwn(o,k));
function freeValidate827(s,v){
 if(s.type==='object')return freeExact827(v,s.required)&&Object.keys(s.properties).every(k=>freeValidate827(s.properties[k],v[k]));
 if(s.type==='array')return Array.isArray(v)&&v.length>=s.minItems&&v.length<=s.maxItems&&v.every(x=>freeValidate827(s.items,x));
 if(s.type==='string')return typeof v==='string'&&!!v.trim()&&(!s.maxLength||v.length<=s.maxLength)&&(!s.enum||s.enum.includes(v));
 if(s.type==='integer')return Number.isInteger(v)&&v>=s.minimum&&v<=s.maximum;
 return false;
}
function freeValidCard827(c){return freeValidate827(freeContract827.cardSchema,c)&&new Set(c.subjects.map(s=>s.id)).size===6&&new TextEncoder().encode(JSON.stringify(c)).length<=262144&&completeGenerated811(c)}
function freeLoad827(){
 try{const x=JSON.parse(localStorage.getItem(freeKey827)||'null');return x&&freeUUID827.test(x.packetId)&&freeUUID827.test(x.token)&&Array.isArray(x.rows)&&x.rows.length>=1&&x.rows.length<=freeMax829&&x.rows.every((v,i)=>v.item===i+1&&/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(v.key)&&freeHex827.test(v.sha)&&freeHex827.test(v.scopeHash))&&x.expires>Date.now()?x:null}catch{return null}
}
function freePersist827(x){if(!write777(freeKey827,x))throw Error('학습 작업 저장 실패');}
function freeAllowed827(){
 return !BG785&&!RELAY805&&readEngine7(localStorage).valid&&readEngine7(localStorage).engine==='chatgpt'&&readMode825()==='semi'&&storageReady771&&!!studyDB771&&!relay8Busy&&!relayLegacyBusy8()&&!externalActionBusy815&&!!externalNative817&&Date.now()-externalSeen817<=10000&&externalNative817.externalRunning815!==true&&externalNative817.externalSemi825!==true&&externalNative817.dialog817!==true;
}
function freeRequire827(){if(!freeAllowed827())throw Error('ChatGPT 반자동 선택 및 기존 AI 작업 종료 후 다시 시도하세요.');}
function freeLegacy827(k){const m=JSON.parse(localStorage.getItem(K)||'{}');if(!m||typeof m!=='object'||Array.isArray(m))throw Error('기존 카드 확인 실패');return Object.hasOwn(m,k)}
function freeExisting827(k){return new Promise((yes,no)=>{const tx=studyDB771.transaction('cards','readonly'),s=tx.objectStore('cards'),c=s.count(k),v=s.get(k),m=s.get(marker6(k));tx.oncomplete=()=>yes({exists:c.result>0,value:v.result,marker:m.result});tx.onerror=tx.onabort=()=>no(Error('학습 저장소 읽기 실패'))})}
async function freeScope827(){return normalize783(await window.MoaStudyCurated783())}
function freeResult827(id,data){
 const w=freeWait827.get(id);if(!w)return;
 const finish=(err,value)=>{freeWait827.delete(id);clearTimeout(w.timer);err?w.no(Error(err)):w.yes(value)};
 if(data?.status==='fileChunk'){
  if(!w.file||!Number.isInteger(data.total)||data.total<1||data.total>120||!Number.isInteger(data.index)||data.index!==w.parts.length||data.index>=data.total||typeof data.text!=='string'||data.text.length>24000||(w.total&&w.total!==data.total)){finish('FILE_CHUNK_INVALID');return}
  w.total=data.total;w.parts.push(data.text);w.size+=new TextEncoder().encode(data.text).length;if(w.size>freeReturnMax829)finish('FILE_TOO_LARGE');return
 }
 if(data?.status==='fileComplete'){
  if(!w.file||!w.total||w.total!==data.total||w.parts.length!==w.total){finish('FILE_CHUNK_INCOMPLETE');return}
  finish(null,{status:'fileReady',text:w.parts.join('')});return
 }
 if(w.file&&data?.status!=='error'){finish('FILE_RESPONSE_INVALID');return}
 finish(data&&data.status!=='error'?null:data?.code||'NATIVE_ERROR',data);
}
function freeCall827(op,body){
 const id=uid(),file=op==='free827Pick'||op==='free827Clipboard';return new Promise((yes,no)=>{const timer=setTimeout(()=>{freeWait827.delete(id);no(Error('기기 작업 시간 초과 · 다시 시도'))},file?300000:270000);
 freeWait827.set(id,{yes,no,timer,file,parts:[],total:0,size:0});command(op,body,id).catch(e=>{const x=freeWait827.get(id);if(!x)return;freeWait827.delete(id);clearTimeout(timer);no(e)})})
}
function freePrompt827(batch){
 const samples=batch.rows.map(r=>({item:r.item,kind:r.kind,frames:r.frames}));
 return [
 'MOA family learning. Analyze the attached contact sheet only. Each numbered ITEM listed in Media list is a separate learning job. A VIDEO FRAME is a sampled still, not full video or audio. Never infer speech or identities. If the image is missing, ask me to attach it; do not invent a card.',
 freeContract827.coreInstruction,freeContract827.discoveryInstruction,
 'Generate full seven-subject bilingual cards. Use exact schema bounds below; never send a core-only card. Return a single JSON object, not Markdown. A downloadable .json file is preferred if supported; otherwise return copyable JSON. If output is limited, return complete cards for a subset of item numbers, never incomplete cards.',
 'The exact response envelope is '+JSON.stringify({format:freeFormat827,packetId:batch.packetId,cards:[{item:1,card:'REPLACE_WITH_FULL_CARD_OBJECT'}]})+' . Use the item numbers in the supplied image and list.',
 'Media list: '+JSON.stringify(samples),
 'Full card schema: '+JSON.stringify(freeContract827.cardSchema)
 ].join('\n\n');
}
async function freeStart827(count){
 if(freeBusy827)return;
 if(freeLoad827()){freeStatus827='이미 준비된 학습 작업이 있습니다. 기존 결과를 가져오거나 작업 취소 후 시작하세요.';freePaint827();return}
 freeBusy827=true;freePaint827();
 try{
  freeRequire827();
  const scope=await freeScope827(),selected=[];
  let queue=freeQueue829();
  if(!queue){
   if(count!=='all'&&![1,2,3,5,10].includes(Number(count)))throw Error('잘못된 처리 건수');
   const keys=[];
   for(const [k,row] of scope){if(!freeKeyPattern829.test(k)||freeLegacy827(k)||(await freeExisting827(k)).exists)continue;keys.push(k);if(count!=='all'&&keys.length>=Number(count))break}
   if(!keys.length)throw Error('미생성 등록 자료가 없습니다.');
   queue={version:1,id:crypto.randomUUID(),keys,total:keys.length};freeQueueSave829(queue);
  }
  const pending=await freeQueuePending829(queue,scope);
  freeQueueInfo829='대기열 '+pending.saved+'/'+pending.total+'건 저장 · 남은 '+pending.keys.length+'건'+(pending.removed?' · 등록 해제 '+pending.removed+'건':'');
  if(!pending.keys.length){freeQueueSave829(null);freeStatus827='대기열 완료 · '+freeQueueInfo829;freeQueueInfo829='';return}
  for(const k of freeGroup829(pending.keys))selected.push({key:k,scopeHash:await freeHash827(scope.get(k)),item:selected.length+1});
  if(!selected.length)throw Error('미생성 등록 자료가 없습니다.');
  freeRequire827();freeStatus827='사진·영상 프레임 준비 · Android 승인창 확인';freePaint827();
  const res=await freeCall827('free827Prepare',{keys:selected.map(r=>r.key)});
  if(res.status!=='prepared'||!freeUUID827.test(res.token)||!Array.isArray(res.rows)||res.rows.length!==selected.length)throw Error('미디어 준비 응답 오류');
  freeRequire827();const current=await freeScope827();
  const rows=[];
  for(let i=0;i<selected.length;i++){const x=selected[i],m=res.rows[i];if(m?.key!==x.key||!freeHex827.test(m.sha)||m.kind!==(x.key.split('|')[1].startsWith('v')?'video':'photo')||!Number.isInteger(m.frames)||(m.kind==='photo'?m.frames!==1:m.frames<2||m.frames>6)||!current.has(x.key)||await freeHash827(current.get(x.key))!==x.scopeHash||freeLegacy827(x.key)||(await freeExisting827(x.key)).exists)throw Error('등록 자료가 변경되었습니다.');rows.push({...x,sha:m.sha,kind:m.kind,frames:m.frames})}
  const batch={packetId:crypto.randomUUID(),token:res.token,rows,queueId:queue.id,expires:Date.now()+24*60*60000};
  freePersist827(batch);
  freeRequire827();const opened=await freeCall827('free827Share',{token:batch.token,prompt:freePrompt827(batch)});
  if(opened.status!=='opened')throw Error('ChatGPT 열기 실패');
  freeStatus827='이미지와 학습 문구 준비 완료 · ChatGPT에서 첨부 확인 후 붙여넣기/전송 · 결과 JSON을 가져오세요.';
 }catch(e){freeStatus827=String(e.message||e)}finally{freeBusy827=false;freePaint827()}
}
async function freeReopen827(){
 if(freeBusy827)return;const batch=freeLoad827();if(!batch)return;
 freeBusy827=true;freePaint827();
 try{freeRequire827();const r=await freeCall827('free827Share',{token:batch.token,prompt:freePrompt827(batch)});if(r.status!=='opened')throw Error('ChatGPT 열기 실패');freeStatus827='ChatGPT에서 이미지 첨부 확인 후 전송하세요.'}catch(e){freeStatus827=String(e.message||e)}finally{freeBusy827=false;freePaint827()}
}
function freeParse827(raw,batch){
 if(typeof raw!=='string'||new TextEncoder().encode(raw).length>freeReturnMax829)throw Error('결과 파일 크기 또는 형식 오류');
 const t=raw.replace(/^\uFEFF/,'').trim().replace(/^```(?:json)?\s*/i,'').replace(/\s*```$/,'');
 let x;try{x=JSON.parse(t)}catch{throw Error('JSON 전체를 복사하거나 파일로 가져오세요.')}
 if(!freeExact827(x,['format','packetId','cards'])||x.format!==freeFormat827||x.packetId!==batch.packetId||!Array.isArray(x.cards)||x.cards.length<1||x.cards.length>batch.rows.length)throw Error('현재 학습 작업과 결과가 일치하지 않습니다.');
 const seen=new Set();
 for(const q of x.cards){if(!freeExact827(q,['item','card'])||!Number.isInteger(q.item)||!batch.rows.some(r=>r.item===q.item)||seen.has(q.item)||!freeValidCard827(q.card))throw Error('7과목 카드 형식 검증 실패 · 저장하지 않음');seen.add(q.item)}
 return x.cards;
}
async function freeImport827(raw){
 if(freeBusy827)return;const batch=freeLoad827();if(!batch){freeStatus827='유효한 학습 요청이 없습니다.';freePaint827();return}
 freeBusy827=true;freePaint827();let done=0;
 try{
  freeRequire827();const entries=freeParse827(raw,batch);
  const rows=entries.map(x=>batch.rows.find(r=>r.item===x.item));const scope=await freeScope827();
  for(const r of rows)if(!scope.has(r.key)||await freeHash827(scope.get(r.key))!==r.scopeHash)throw Error('등록 내용 변경 · 기존 기록 보호');
  const proof=await freeCall827('free827Verify',{keys:rows.map(r=>r.key)});
  if(proof.status!=='verified'||!Array.isArray(proof.rows)||proof.rows.length!==rows.length||rows.some((r,i)=>proof.rows[i]?.key!==r.key||proof.rows[i]?.sha!==r.sha))throw Error('원본 사진·영상 변경 · 저장 중단');
  for(const x of entries){
   freeRequire827();const r=batch.rows.find(v=>v.item===x.item),hash=await freeHash827(x.card),job=batch.packetId+':'+r.item;
   const old=await freeExisting827(r.key);
   if(old.exists){if(old.marker?.kind==='relay-r6'&&old.marker.job===job&&old.marker.hash===hash&&await freeHash827(old.value)===hash){done++;continue}throw Error('기존 카드 보호 · 덮어쓰지 않음')}
   const guardSync=()=>{try{return freeAllowed827()&&freeLoad827()?.packetId===batch.packetId&&!freeLegacy827(r.key)}catch{return false}};
   const guard=async()=>{if(!guardSync())throw Error('CONSENT_REQUIRED');const m=await freeScope827();if(!m.has(r.key)||await freeHash827(m.get(r.key))!==r.scopeHash||!guardSync())throw Error('SCOPE_CHANGED')};
   await guard();await save(r.key,x.card,{mode:'external',job,hash,guard,guardSync});
   const saved=await freeExisting827(r.key);if(!saved.exists||saved.marker?.job!==job||saved.marker.hash!==hash||await freeHash827(saved.value)!==hash)throw Error('LOCAL_READBACK_FAILED');
   publishStudy811(r.key,saved.value,{external:true});done++;
  }
  // Keep full mapping for partial results and safe retry; clear only after all items saved with matching markers.
  let all=true;for(const r of batch.rows){const s=await freeExisting827(r.key);if(!s.exists||s.marker?.job!==batch.packetId+':'+r.item){all=false;break}}
  if(all){freePersist827(null);void freeCall827('free827Discard',{token:batch.token}).catch(()=>{})}
  freeStatus827='저장 및 읽기 검증 '+done+'건 완료'+(all?' · 이번 묶음 완료':' · 남은 결과를 같은 작업으로 가져오세요.');
  const queue=freeQueue829();
  if(queue&&queue.id===batch.queueId){
   const pending=await freeQueuePending829(queue,await freeScope827());
   freeQueueInfo829='대기열 '+pending.saved+'/'+pending.total+'건 저장 · 남은 '+pending.keys.length+'건'+(pending.removed?' · 등록 해제 '+pending.removed+'건':'');
   if(all&&!pending.keys.length){freeQueueSave829(null);freeStatus827+=' · 전체 대기열 종료 · '+freeQueueInfo829;freeQueueInfo829=''}
   else if(all)freeStatus827+=' · 다음 묶음 시작을 누르세요.';
  }
  freePanel827?.input&&(freePanel827.input.value='');
  try{bgReloadAt785=0;await reloadForeground785();void refresh787(true)}catch{}
 }catch(e){freeStatus827=(done?'이미 검증 저장 '+done+'건 · ':'')+String(e.message||e)}finally{freeBusy827=false;freePaint827()}
}
async function freeRead829(op){
 if(freeBusy827||!freeLoad827())return;const packetId=freeLoad827().packetId;freeBusy827=true;freePaint827();
 try{freeRequire827();const result=await freeCall827(op,{});if(result.status!=='fileReady')throw Error('파일 응답 오류');const batch=freeLoad827();if(!batch||batch.packetId!==packetId)throw Error('학습 요청 변경');freeParse827(result.text,batch);if(freePanel827)freePanel827.input.value=result.text;freeStatus827='결과 읽기 완료 · 결과 검증 및 저장 버튼을 누르세요.'}
 catch(e){freeStatus827=String(e.message||e)}finally{freeBusy827=false;freePaint827()}
}
function freePaint827(){
 const q=freePanel827;if(!q)return;const batch=freeLoad827(),enabled=freeAllowed827()&&!freeBusy827;
 q.panel.hidden=readEngine7(localStorage).engine!=='chatgpt'||readMode825()!=='semi';q.panel.style.display=q.panel.hidden?'none':'grid';
 const queue=freeQueue829();
 q.info.textContent=freeStatus827+(batch?' · 준비된 작업 '+batch.rows.length+'건':'')+(queue?' · '+(freeQueueInfo829||'전체 대기열 '+queue.total+'건 보존'):'');
 q.start.textContent=queue?'다음 묶음 시작 · 이미지 준비 및 ChatGPT 열기':'무료 반자동 시작 · 이미지 준비 및 ChatGPT 열기';
 q.start.disabled=!enabled||!!batch;q.count.disabled=freeBusy827||!!batch||!!queue;q.reopen.disabled=!enabled||!batch;q.importBtn.disabled=!enabled||!batch;q.cancel.disabled=freeBusy827||(!batch&&!queue);q.file.disabled=!enabled||!batch;q.clip.disabled=!enabled||!batch;q.input.disabled=freeBusy827||!batch;
}
function makeFreePanel827(){
 const panel=el('div');panel.style.cssText='display:grid;gap:8px;min-width:0;border:1px solid currentColor;border-radius:10px;padding:10px';panel.id='moa-free827';
 const info=el('small',freeStatus827),count=select785('학습할 자료 수',[['1','1건'],['2','2건'],['3','3건'],['5','5건'],['10','10건'],['all','미처리 전체']],()=>{});count.value='3';
 const start=button('무료 반자동 시작 · 이미지 준비 및 ChatGPT 열기',()=>void freeStart827(count.value==='all'?'all':Number(count.value)));
 const reopen=button('준비한 요청 다시 열기',()=>void freeReopen827());
 const input=el('textarea');input.rows=4;input.placeholder='ChatGPT 응답의 전체 JSON을 여기에 붙여넣으세요.';input.style.cssText='width:100%;box-sizing:border-box;min-width:0;';
 const file=button('JSON 파일 불러오기',()=>void freeRead829('free827Pick'));
 const clip=button('복사한 JSON 바로 가져오기',()=>void freeRead829('free827Clipboard'));
 const importBtn=button('결과 검증 · 모아에 저장',()=>void freeImport827(input.value));
 const cancel=button('이 학습 요청 취소',()=>{if(freeBusy827)return;if(!confirm('현재 미저장 요청과 남은 대기열을 취소합니다. 저장된 학습카드는 보존됩니다.'))return;try{const batch=freeLoad827();freePersist827(null);freeQueueSave829(null);freeQueueInfo829='';if(batch)void freeCall827('free827Discard',{token:batch.token}).catch(()=>{});input.value='';freeStatus827='요청 취소 · 기존 카드 유지'}catch(e){freeStatus827=e.message}freePaint827()});
 panel.append(el('strong','ChatGPT 무료 · 직접 공유/가져오기'),el('small','미처리 전체는 시작 시점의 미학습 자료를 대기열로 보존합니다. 1~10건씩 최대 30프레임으로 분할하며, 저장 완료 후 다음 묶음을 직접 시작합니다. ChatGPT에 문구가 이미 입력됐으면 다시 붙여넣지 말고 전송하세요. 결과 다운로드/복사는 직접 진행하세요.'),count,start,reopen,info,input,file,clip,importBtn,cancel);
 freePanel827={panel,info,count,start,reopen,input,file,clip,importBtn,cancel};return freePanel827;
}
