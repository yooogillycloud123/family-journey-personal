// Isolated shared policy. Not a production authorization boundary until wired to authenticated server AND device.
const providers=new Set(['claude','chatgpt']);
const idPattern=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const hashPattern=/^[0-9a-f]{64}$/i;
export const MAX_WINDOW_MS=25*60*1000;
export function decideMode({provider,requested,capabilities={},serverCode='',consecutiveFailures=0}={}){
 if(provider==='sol')return {mode:'sol',code:'EXISTING_SOL',fallback:false};
 if(!providers.has(provider))return {mode:'blocked',code:'INVALID_PROVIDER',fallback:false};
 if(requested==='auto'){
  if(['AUTORUN_DAILY_CAP','AUTORUN_RATE_LIMITED'].includes(serverCode))return {mode:'wait',code:serverCode,offerSemi:capabilities.chatWriteVerified===true,fallback:false};
  if(consecutiveFailures>=2&&/^(AUTORUN_REJECTED_(401|403|404|4xx)|AUTORUN_NOT_CONFIGURED|AUTORUN_BLOCKED_UNCONFIRMED)$/.test(serverCode))return {mode:'blocked',code:serverCode,offerSemi:capabilities.chatWriteVerified===true,fallback:false};
  if(capabilities.unattendedVerified!==true||capabilities.additionalBillingAllowed!==false)return {mode:'blocked',code:'AUTO_CAPABILITY_UNVERIFIED',fallback:false};
  return {mode:'auto',code:'AUTO_AVAILABLE',fallback:false};
 }
 if(requested==='semi')return capabilities.chatWriteVerified===true?{mode:'semi',code:'SEMI_AVAILABLE',fallback:false}:{mode:'blocked',code:'CHAT_WRITE_CAPABILITY_UNVERIFIED',fallback:false};
 return {mode:'blocked',code:'INVALID_MODE',fallback:false};
}
export function openWindow({provider,epoch,windowId,runId=null,mode,now,limit=5,explicitUserAction=false,liveConsent=false,capabilities}){
 const m=decideMode({provider,requested:mode,capabilities});
 if(m.mode!==mode||!providers.has(provider)||liveConsent!==true||!idPattern.test(windowId||'')||!Number.isSafeInteger(now)||now<0||typeof epoch!=='string'||!/^[0-9]{1,19}$/.test(epoch)||!Number.isInteger(limit)||limit<1||limit>5)throw Error('WINDOW_NOT_AUTHORIZED');
 if(mode==='semi'&&(explicitUserAction!==true||runId!==null))throw Error('EXPLICIT_SEMI_ACTION_REQUIRED');
 if(mode==='auto'&&!idPattern.test(runId||''))throw Error('RUN_ID_REQUIRED');
 return {provider,epoch,windowId,runId,mode,until:now+MAX_WINDOW_MS,limit,committed:[],lease:null,closed:false};
}
export function authorize(w,{provider,epoch,windowId,runId=null,now,liveConsent,method,jobId}){
 if(!w||w.closed||liveConsent!==true||!Number.isSafeInteger(now)||now>=w.until)return 'WINDOW_CLOSED';
 if(provider!==w.provider||epoch!==w.epoch||windowId!==w.windowId||runId!==w.runId)return 'WINDOW_MISMATCH';
 if(method==='claim')return w.lease?'LEASE_INFLIGHT':w.committed.length>=w.limit?'BATCH_CARD_LIMIT':'';
 if(method==='submit'||method==='commit')return w.lease?.id===jobId?'':'LEASE_MISMATCH';
 return 'INVALID_METHOD';
}
export function leased(w,id){
 if(w.closed||w.lease||w.committed.length>=w.limit||!idPattern.test(id||'')||w.committed.some(x=>x.id===id))throw Error('INVALID_LEASE');
 return {...w,lease:{id}};
}
export function committed(w,r){
 if(w.closed||!w.lease||w.lease.id!==r?.id||r.status!=='committed'||r.localWriteVerified!==true||!hashPattern.test(r.resultHash||''))throw Error('UNVERIFIED_RECEIPT');
 return {...w,lease:null,committed:[...w.committed,{id:r.id,resultHash:r.resultHash}]};
}
export const closeWindow=w=>({...w,closed:true,lease:null});
