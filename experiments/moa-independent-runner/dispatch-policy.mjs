// MOA independent runner policy lab. No network, storage writer, Android integration, credentials or model calls.
// All capability/receipt inputs in selfTest are hypothetical fixtures; they are not evidence of live provider support.
// Pure transition: host must atomically persist state before executing an action and authenticate every event.
export function transition(state,event) {
  const s=JSON.parse(JSON.stringify(state));
  const fail=(code)=>({state:s,action:null,code});
  const ok=(action=null)=>({state:s,action,code:"OK"});
  const providers=["chatgpt","claude"];
  const terminal=["completed","cancelled"];
  if(event.type==="configure"){
    if(!providers.includes(event.provider)) return fail("PROVIDER_UNSUPPORTED");
    if(event.enabled===true&&event.scopeApproved!==true) return fail("SCOPE_APPROVAL_REQUIRED");
    s.epoch++;s.provider=event.provider;s.enabled=event.enabled===true;s.scopeApproved=s.enabled&&event.scopeApproved===true;
    for(const j of Object.values(s.jobs))if(!terminal.includes(j.status))j.status="cancelled";
    return ok({type:"REVOKE_PREVIOUS_EPOCH",epoch:s.epoch-1});
  }
  if(event.type==="enqueue"){
    if(!s.enabled||!s.scopeApproved)return fail("AUTO_OFF");
    if(event.registered!==true||event.missing!==true||!["photo","video"].includes(event.kind))return fail("OUT_OF_SCOPE");
    if(typeof event.id!=="string"||!/^[A-Za-z0-9_-]{1,100}$/.test(event.id)||typeof event.revision!=="string"||!/^[a-f0-9]{64}$/.test(event.revision))return fail("INVALID_JOB");
    const key=JSON.stringify([s.provider,s.epoch,event.id,event.revision]);
    if(s.jobs[key])return fail("DUPLICATE");
    s.jobs[key]={key,id:event.id,revision:event.revision,provider:s.provider,epoch:s.epoch,kind:event.kind,status:"queued",attempt:0};
    return ok();
  }
  const j=s.jobs[event.key];
  if(!j)return fail("UNKNOWN_JOB");
  if(!s.enabled||!s.scopeApproved||j.epoch!==s.epoch||j.provider!==s.provider)return fail("REVOKED");
  if(event.type==="dispatch"){
    if(j.status!=="queued")return fail("NOT_QUEUED");
    const c=event.capability||{};
    if(c.provider!==j.provider||c.officialTriggerVerified!==true||c.unattendedVerified!==true||c.accountVerified!==true||c.mediaKinds?.includes(j.kind)!==true||c.noExtraChargeVerified!==true||c.noDevelopmentAllowanceVerified!==true||(j.provider==="chatgpt"&&(c.exactProjectVerified!==true||c.maxEffortVerified!==true)))return fail("EXECUTION_GATE_CLOSED");
    if(event.constraintsSatisfied!==true||event.stillRegistered!==true||event.stillMissing!==true)return fail("CONSTRAINT_OR_SCOPE_CHANGED");
    if(Object.values(s.jobs).some(x=>x.status==="dispatching"||x.status==="running"||x.status==="uncertain"))return fail("ACTIVE_OR_UNCERTAIN_JOB");
    j.attempt++;j.status="dispatching";j.dispatchId=JSON.stringify([j.key,j.attempt]);
    return ok({type:"REQUEST_PROVIDER_START",provider:j.provider,key:j.key,dispatchId:j.dispatchId,epoch:j.epoch,revision:j.revision});
  }
  if(event.dispatchId!==j.dispatchId)return fail("STALE_DISPATCH");
  if(event.type==="startAccepted"&&j.status==="dispatching"){
    if(typeof event.providerRunId!=="string"||!event.providerRunId)return fail("MISSING_RUN_ID");
    j.status="running";j.providerRunId=event.providerRunId;return ok();
  }
  if(event.type==="startUnknown"&&j.status==="dispatching"){j.status="uncertain";return ok();}
  if(event.type==="providerRejected"&&["dispatching","uncertain"].includes(j.status)&&event.verifiedNotStarted===true){j.status="queued";return ok();}
  if(event.type==="committed"&&["running","uncertain"].includes(j.status)){
    if(event.provider!==j.provider||event.revision!==j.revision||event.localWriteVerified!==true||event.existingValidatorPassed!==true||event.stillRegistered!==true||typeof event.resultHash!=="string"||!/^[a-f0-9]{64}$/.test(event.resultHash))return fail("INVALID_RECEIPT");
    j.status="completed";j.resultHash=event.resultHash;return ok();
  }
  return fail("INVALID_TRANSITION");
}
export const initial=()=>({epoch:0,provider:null,enabled:false,scopeApproved:false,jobs:{}});
export function selfTest(){
  const checks=[];const assert=(name,b)=>{if(!b)throw Error(name);checks.push(name)};
  const rev="a".repeat(64), hash="b".repeat(64);
  const cap={provider:"chatgpt",officialTriggerVerified:true,unattendedVerified:true,accountVerified:true,mediaKinds:["photo","video"],noExtraChargeVerified:true,noDevelopmentAllowanceVerified:true,exactProjectVerified:true,maxEffortVerified:true};
  const e={type:"enqueue",registered:true,missing:true,kind:"photo",id:"lab-1",revision:rev};
  let s=initial();
  assert("default off",transition(s,e).code==="AUTO_OFF");
  assert("approval required",transition(s,{type:"configure",provider:"chatgpt",enabled:true}).code==="SCOPE_APPROVAL_REQUIRED");
  s=transition(s,{type:"configure",provider:"chatgpt",enabled:true,scopeApproved:true}).state;
  assert("unregistered rejected",transition(s,{...e,registered:false}).code==="OUT_OF_SCOPE");
  s=transition(s,e).state;const key=Object.keys(s.jobs)[0];
  assert("dedup",transition(s,e).code==="DUPLICATE");
  const d={type:"dispatch",key,capability:cap,constraintsSatisfied:true,stillRegistered:true,stillMissing:true};
  assert("no capability no execution",transition(s,{...d,capability:{}}).code==="EXECUTION_GATE_CLOSED");
  assert("no silent allowance change",transition(s,{...d,capability:{...cap,noDevelopmentAllowanceVerified:false}}).code==="EXECUTION_GATE_CLOSED");
  assert("no provider fallback",transition(s,{...d,capability:{...cap,provider:"claude"}}).code==="EXECUTION_GATE_CLOSED");
  assert("constraint checked",transition(s,{...d,constraintsSatisfied:false}).code==="CONSTRAINT_OR_SCOPE_CHANGED");
  const started=transition(s,d);s=started.state;const id=started.action?.dispatchId;
  assert("explicit start action",started.action?.type==="REQUEST_PROVIDER_START");
  s=transition(s,{type:"startUnknown",key,dispatchId:id}).state;
  s=transition(s,{...e,id:"lab-2"}).state;const key2=Object.keys(s.jobs)[1];
  assert("unknown start blocks duplicate launch",transition(s,{...d,key:key2}).code==="ACTIVE_OR_UNCERTAIN_JOB");
  s=transition(JSON.parse(JSON.stringify(s)),{type:"providerRejected",key,dispatchId:id,verifiedNotStarted:true}).state;
  assert("recover only confirmed rejection",s.jobs[key].status==="queued");
  const retry=transition(s,d);s=retry.state;const id2=retry.action.dispatchId;
  assert("new dispatch identity",id!==id2);
  assert("stale accepted rejected",transition(s,{type:"startAccepted",key,dispatchId:id,providerRunId:"stale"}).code==="STALE_DISPATCH");
  s=transition(s,{type:"startAccepted",key,dispatchId:id2,providerRunId:"lab-only"}).state;
  const commit={type:"committed",key,dispatchId:id2,provider:"chatgpt",revision:rev,resultHash:hash,existingValidatorPassed:true,localWriteVerified:true,stillRegistered:true};
  assert("no fake storage receipt",transition(s,{...commit,localWriteVerified:false}).code==="INVALID_RECEIPT");
  assert("provider mismatch rejected",transition(s,{...commit,provider:"claude"}).code==="INVALID_RECEIPT");
  const off=transition(s,{type:"configure",provider:"chatgpt",enabled:false}).state;
  assert("OFF invalidates late completion",transition(off,commit).code==="REVOKED");
  s=transition(s,commit).state;
  assert("valid receipt terminal",s.jobs[key].status==="completed");
  assert("duplicate commit ignored",transition(s,commit).code==="INVALID_TRANSITION");
  return checks;
}
