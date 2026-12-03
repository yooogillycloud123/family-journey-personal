// Isolated relay core; actual local adapter must enforce provider-bound leases, canonical scope and exact durable commit.
function argsOK(method,a){
  if(!a||typeof a!=="object"||Array.isArray(a))return false;
  if(method==="claimLearningJob")return Object.keys(a).length===0;
  if(!["submitLearningCard","commitLearningCard"].includes(method))return false;
  const keys=method==="submitLearningCard"?["id","revision","lease","card"]:["id","revision","lease"];
  if(Object.keys(a).length!==keys.length||keys.some(k=>!Object.hasOwn(a,k)))return false;
  if(![a.id,a.lease].every(s=>typeof s==="string"&&/^[0-9a-f-]{36}$/i.test(s))||typeof a.revision!=="string"||!/^[0-9a-f]{64}$/i.test(a.revision))return false;
  if(method==="submitLearningCard"&&(!a.card||typeof a.card!=="object"||Array.isArray(a.card)||new TextEncoder().encode(JSON.stringify(a.card)).length>262144))return false;
  return true;
}
function safeReply(method,args,result){
  if(!result||typeof result!=="object"||Array.isArray(result))return false;
  if(result.status==="error")return typeof result.code==="string"&&/^[A-Z0-9_]{1,64}$/.test(result.code);
  if(method==="claimLearningJob"){
    if(result.status==="empty")return Object.keys(result).length===1;
    return result.status==="leased"&&argsOK("commitLearningCard",{id:result.id,revision:result.revision,lease:result.lease})&&result.media&&typeof result.media==="object"&&["photo","video"].includes(result.media.kind)&&result.media.consent===true;
  }
  if(result.id!==args.id||result.revision!==args.revision)return false;
  if(method==="submitLearningCard")return result.status==="ready"&&result.localWriteVerified===false;
  return result.status==="committed"&&result.localWriteVerified===true&&/^[0-9a-f]{64}$/i.test(result.resultHash||"");
}
class RelayCore{
  constructor(){this.device=null;this.ready=false;this.pending=null}
  attach(socket){if(this.device&&this.device!==socket)return false;this.device=socket;this.ready=false;return true}
  hello(socket,msg){if(this.device!==socket||msg?.type!=="hello"||msg.protocol!==1||msg.localAdapterReady!==true||msg.consent!==true)return false;this.ready=true;return true}
  begin({id,provider,method,args,settle,ctx}){
    if(!["claude","chatgpt"].includes(provider)||!argsOK(method,args))return "INVALID_REQUEST";
    if(!this.device||!this.ready)return "DEVICE_NOT_READY";
    if(this.pending)return "DEVICE_BUSY";
    this.pending={id,provider,method,args,settle,socket:this.device};
    // ctx ({mode:"auto",runId} | {mode:"semi",windowId}) is sent only to devices that advertised semi1,
    // so the device can enforce the same binding locally. Older devices receive the unchanged message.
    const m={type:"rpc",id,provider,method,args};if(ctx)m.ctx=ctx;
    try{this.device.send(JSON.stringify(m));return "SENT"}catch{this.expire(id,"DEVICE_SEND_FAILED");return "DEVICE_SEND_FAILED"}
  }
  receive(socket,msg){
    const p=this.pending;
    if(!p||p.socket!==socket||msg?.type!=="reply"||msg.id!==p.id||msg.provider!==p.provider)return false;
    if(!safeReply(p.method,p.args,msg.result)){this.expire(p.id,"INVALID_DEVICE_REPLY");return false}
    this.pending=null;p.settle(msg.result);return true
  }
  expire(id,code="DEVICE_TIMEOUT"){const p=this.pending;if(!p||p.id!==id)return false;this.pending=null;p.settle({status:"error",code});return true}
  detach(socket){if(this.device!==socket)return false;this.device=null;this.ready=false;if(this.pending)this.expire(this.pending.id,"DEVICE_DISCONNECTED");return true}
}
export {argsOK,safeReply,RelayCore};
