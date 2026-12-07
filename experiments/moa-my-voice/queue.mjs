function initial(){return {schema:1,jobs:{},cards:{},seen:{}}}

function enqueue(state,hash,consent){
 if(!/^[a-f0-9]{64}$/.test(hash)||consent!==true)throw Error("CONSENT_REQUIRED");
 if(state.jobs[hash])return state;
 return {...state,jobs:{...state.jobs,[hash]:{id:hash,stage:"queued",tries:0,due:0}}};
}

function recover(state){return {...state,jobs:Object.fromEntries(Object.entries(state.jobs).map(([id,j])=>[id,j.stage==="processing"?{...j,stage:"queued",lease:null}:j]))}}

function claim(state,now,lease){
 if(!lease)throw Error("LEASE_REQUIRED");
 if(Object.values(state.jobs).some(j=>j.stage==="processing"))return {state,job:null};
 const j=Object.values(state.jobs).find(j=>j.stage==="queued"&&j.due<=now);
 if(!j)return {state,job:null};
 const next={...j,stage:"processing",lease,tries:j.tries+1};
 return {state:{...state,jobs:{...state.jobs,[j.id]:next}},job:next};
}

function defer(state,id,lease,reason,now,retryAfter=0){
 const j=state.jobs[id];if(!j||j.stage!=="processing"||j.lease!==lease)throw Error("STALE_LEASE");
 if(!["quota","network","auth","local_model","invalid_response"].includes(reason))throw Error("BAD_REASON");
 const blocked=["auth","local_model","invalid_response"].includes(reason)||j.tries>=6;
 const due=now+Math.max(retryAfter,Math.min(21600000,30000*2**Math.min(j.tries,10)));
 return {...state,jobs:{...state.jobs,[id]:{...j,stage:blocked?"blocked":"queued",lease:null,reason,due}}};
}

function commit(state,id,lease,validated,now){
 const j=state.jobs[id];if(!j||j.stage!=="processing"||j.lease!==lease||validated.id!==id||validated.stage!=="validated_not_committed"||!Array.isArray(validated.cards)||!validated.cards.length)throw Error("INVALID_COMMIT");
 const cards={...state.cards},seen={...state.seen};
 for(const c of validated.cards){
   const src=validated.safe.find(x=>x.id===c.id);if(!src)throw Error("SOURCE_MISSING");
   const key=src.text.normalize("NFC").trim().replace(/\s+/g," ");
   const occurrence=id+":"+c.id;
   if(seen[occurrence])continue;
   seen[occurrence]=true;
   if(cards[key])cards[key]={...cards[key],frequency:cards[key].frequency+1};
   else cards[key]={...c,korean:key,frequency:1,due:now,level:0};
 }
 return {...state,cards,seen,jobs:{...state.jobs,[id]:{...j,stage:"committed",lease:null}}};
}

function review(state,key,success,now){
 if(!Object.hasOwn(state.cards,key))throw Error("UNKNOWN_CARD");
 const c=state.cards[key],level=success?Math.min(5,c.level+1):0,days=[0,1,3,7,14,30][level];
 return {...state,cards:{...state.cards,[key]:{...c,level,due:now+(success?days*86400000:600000)}}};
}

function tests(){
 const a=(v)=>{if(!v)throw Error("FAIL")},reject=(f)=>{let e=false;try{f()}catch(_){e=true}a(e)};
 const h="a".repeat(64),h2="b".repeat(64);let s=initial();reject(()=>enqueue(s,h,false));
 s=enqueue(s,h,true);a(enqueue(s,h,true)===s);
 let q=claim(s,0,"one");a(q.job.id===h);a(claim(q.state,0,"two").job===null);
 s=recover(q.state);a(s.jobs[h].stage==="queued");q=claim(s,0,"two");reject(()=>defer(q.state,h,"one","network",0));
 s=defer(q.state,h,"two","quota",0,600000);a(claim(s,599999,"three").job===null);
 q=claim(s,s.jobs[h].due,"three");const v={id:h,stage:"validated_not_committed",safe:[{id:"0",text:"이따 하자"}],cards:[{id:"0",spoken:"Let's do it later."}]};
 s=commit(q.state,h,"three",v,0);reject(()=>commit(s,h,"three",v,0));a(s.cards["이따 하자"].frequency===1);
 s=enqueue(s,h2,true);q=claim(s,0,"four");s=commit(q.state,h2,"four",{...v,id:h2},0);a(s.cards["이따 하자"].frequency===2);
 s=review(s,"이따 하자",true,0);a(s.cards["이따 하자"].due===86400000);
 a(JSON.parse(JSON.stringify(s)).jobs[h].stage==="committed");
 return "PASS: duplicate, lease, restart recovery, stale worker, quota wait, commit-once, frequency, review, serialization";
}
export { initial, enqueue, recover, claim, defer, commit, review, tests };
