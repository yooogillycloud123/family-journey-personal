from pathlib import Path
p=Path(__file__).parent
s=(p/'original.js').read_text(); adapter=(p/'adapter.mjs').read_text().replace('export function makeReadOnlyAdapter','function makeReadOnlyAdapter795',1).replace('await readRecords();','await readRecords(scopeA);',1)
bridge=r'''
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
'''
marker='function panel787(){';assert s.count(marker)==1;s=s.replace(marker,adapter+'\n'+bridge+'\n'+marker,1)
a="button('실제 학습 현황 다시 확인',()=>{void refresh787(true)}));return p;";assert s.count(a)==1;s=s.replace(a,"button('실제 학습 현황 다시 확인',()=>{void refresh787(true)}));attachAudit795(p);return p;",1)
(p/'moa-r755-inline-ai.js').write_text(s)
