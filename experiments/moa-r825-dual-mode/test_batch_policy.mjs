import assert from 'node:assert/strict';
import {decideMode,openWindow,authorize,leased,committed,closeWindow,MAX_WINDOW_MS} from './batch-policy.mjs';
import * as A from './relay-autorun-candidate.mjs';
const id=n=>String(n).padStart(8,'0')+'-0000-4000-8000-000000000001';
const now=1780000000000,cap={chatWriteVerified:true,unattendedVerified:true,additionalBillingAllowed:false};
assert.equal(decideMode({provider:'chatgpt',requested:'semi'}).code,'CHAT_WRITE_CAPABILITY_UNVERIFIED');
assert.equal(decideMode({provider:'chatgpt',requested:'auto'}).mode,'blocked');
assert.equal(decideMode({provider:'claude',requested:'auto',capabilities:cap,serverCode:'AUTORUN_DAILY_CAP'}).mode,'wait');
assert.equal(decideMode({provider:'claude',requested:'auto',capabilities:cap,serverCode:'AUTORUN_REJECTED_401',consecutiveFailures:2}).offerSemi,true);
for(const provider of ['claude','chatgpt'])for(const mode of ['auto','semi']){
 const runId=mode==='auto'?id(9):null;
 const base={provider,epoch:'42',windowId:id(1),runId,mode,now,explicitUserAction:true,liveConsent:true,capabilities:cap,limit:3};
 assert.throws(()=>openWindow({...base,liveConsent:false}));
 assert.throws(()=>openWindow({...base,capabilities:{}}));
 if(mode==='semi')assert.throws(()=>openWindow({...base,explicitUserAction:false}));
 if(mode==='auto')assert.throws(()=>openWindow({...base,runId:null}));
 let w=openWindow(base);const ctx={provider,epoch:'42',windowId:id(1),runId,now:now+1,liveConsent:true};
 for(let i=2;i<5;i++){
  assert.equal(authorize(w,{...ctx,method:'claim'}),'');
  w=leased(w,id(i));assert.equal(authorize(w,{...ctx,method:'claim'}),'LEASE_INFLIGHT');
  assert.equal(authorize(w,{...ctx,provider:'sol',method:'submit',jobId:id(i)}),'WINDOW_MISMATCH');
  assert.equal(authorize(w,{...ctx,method:'commit',jobId:id(i+5)}),'LEASE_MISMATCH');
  assert.throws(()=>committed(w,{id:id(i),status:'committed',localWriteVerified:false,resultHash:'a'.repeat(64)}));
  w=committed(w,{id:id(i),status:'committed',localWriteVerified:true,resultHash:'a'.repeat(64)});
 }
 assert.equal(w.committed.length,3);
 assert.equal(authorize(w,{...ctx,method:'claim'}),'BATCH_CARD_LIMIT');
 assert.equal(authorize(w,{...ctx,epoch:'43',method:'claim'}),'WINDOW_MISMATCH');
 assert.equal(authorize(w,{...ctx,now:now+MAX_WINDOW_MS,method:'claim'}),'WINDOW_CLOSED');
 assert.equal(authorize(closeWindow(w),{...ctx,method:'claim'}),'WINDOW_CLOSED');
 assert.equal(authorize(w,{...ctx,liveConsent:false,method:'claim'}),'WINDOW_CLOSED');
}
let c={provider:'claude',epoch:'42',enabled:true};let st=A.reserve(A.normalize(null,now),now,'learning',id(9),'42');
st=A.begin(st,id(9),now+1,c).state;
for(let i=2;i<5;i++){
 st=A.recordClaim(st,id(9),{status:'leased',id:id(i)},now+2);
 st=A.recordClaim(st,id(9),{status:'leased',id:id(i)},now+3);
 const receipt={id:id(i),status:'committed',localWriteVerified:true};
 st=A.recordCommit(st,receipt,now+4);st=A.recordCommit(st,receipt,now+5);
}
assert.equal(st.run.cardsLeased,3);assert.equal(st.run.cardsCommitted,3);
st=A.recordCommit(st,{id:id(8),status:'committed',localWriteVerified:true},now+5);assert.equal(st.run.cardsCommitted,3);
console.log('R825_POLICY_AND_IDEMPOTENT_COUNTERS_PASS');
