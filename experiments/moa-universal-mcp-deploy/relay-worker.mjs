function connectionPolicyStatus(provider){return {accountPlan:'unknown',accountPlanVerified:false,freePlanCompatibleDesign:true,executionPermission:'unverified',automaticExecution:false,additionalBillingAllowed:false,enginePolicyVersion:'3',providerCredential:provider};}
// Independent fixed-header auth transport for MOA. No device or inference is wired here.
// Compatible with stateless MCP Streamable HTTP (2025 protocol revisions).
import {RelayCore,argsOK} from "./relay-core.mjs";
import {encodeModelReply} from "./relay-media.mjs";
import {contract,cardSchema,cardIssues,deviceAccepts} from "./r791-contract.mjs";
import {autorunConfig,decideLearning,decideProbe,reserve,fireRoutine,settle,begin,claimGate,recordClaim,recordCommit,end,applyConsent,userReset,publicStatus,firePayload,consentOK,validRunId,validEpoch,END_OUTCOMES,
  autoOwnsJob,autoBusy,semiOpen,semiClose,semiApplyConsent,semiGate,semiRecord,semiPublic,noteReject} from "./relay-autorun.mjs";
const enc = new TextEncoder();
const enabled = env => env.MOA_RELAY_ENABLED === "true" && !!env.MOA_RELAY;
const stub = env => env.MOA_RELAY.get(env.MOA_RELAY.idFromName("owner-device-v1"));
const uuidSchema={type:"string",pattern:"^[0-9a-fA-F-]{36}$"};
const revisionSchema={type:"string",pattern:"^[0-9a-fA-F]{64}$"};
const jobProps={id:uuidSchema,revision:revisionSchema,lease:uuidSchema};
const schemaTool={name:"getLearningCardSchema",description:"Read the exact R791 generation contract before composing a card. No device data or writes.",inputSchema:{type:"object",properties:{},additionalProperties:false},annotations:{readOnlyHint:true,destructiveHint:false}};
const relayTools=[
 {name:"claimLearningJob",description:"Ask the connected MOA device to claim a currently registered, consented, uncompleted learning job. Do not fabricate a job. The result includes the required R791 card schema and generation guidance.",inputSchema:{type:"object",properties:{},additionalProperties:false},annotations:{readOnlyHint:false,destructiveHint:false}},
 {name:"submitLearningCard",description:"Stage a full seven-subject card for the exact device-issued job and lease. Use the supplied R791 card schema; English is top-level, plus exactly math, science, social, history, geography, korean. Staging is NOT a saved card.",inputSchema:{type:"object",properties:{...jobProps,card:cardSchema},required:["id","revision","lease","card"],additionalProperties:false},annotations:{readOnlyHint:false,destructiveHint:false}},
 {name:"commitLearningCard",description:"Ask the device to recheck scope and consent and commit the staged card locally without overwriting an existing card. Return success only on its verified durable receipt.",inputSchema:{type:"object",properties:jobProps,required:["id","revision","lease"],additionalProperties:false},annotations:{readOnlyHint:false,destructiveHint:false}}
];
const runIdSchema={type:"string",pattern:"^[0-9a-fA-F-]{36}$"};
const autorunTools=[
 {name:"beginAutorunRun",description:"Unattended MOA run only: report that this scheduled-task session started, using the runId from the routine-fire-payload. Returns the card budget. Call before any claim.",inputSchema:{type:"object",properties:{runId:runIdSchema},required:["runId"],additionalProperties:false},annotations:{readOnlyHint:false,destructiveHint:false}},
 {name:"endAutorunRun",description:"Unattended MOA run only: report the terminal outcome of this run so the device can start the next batch.",inputSchema:{type:"object",properties:{runId:runIdSchema,outcome:{type:"string",enum:END_OUTCOMES}},required:["runId","outcome"],additionalProperties:false},annotations:{readOnlyHint:false,destructiveHint:false}},
 {name:"getAutorunStatus",description:"Read the unattended run state (no device data, no secrets).",inputSchema:{type:"object",properties:{},additionalProperties:false},annotations:{readOnlyHint:true,destructiveHint:false}},
 {name:"requestAutorunProbe",description:"Probe mode only: fire the configured scheduled task once with a read-only probe payload to verify the official trigger path end to end.",inputSchema:{type:"object",properties:{},additionalProperties:false},annotations:{readOnlyHint:false,destructiveHint:false}}
];
function listedTools(env){
 if(!enabled(env))return [tool];
 if(autorunConfig(env).mode==="off")return [tool,...relayTools,schemaTool];
 const claim={...relayTools[0],inputSchema:{type:"object",properties:{runId:{...runIdSchema,description:"Only inside an unattended run: the runId given to beginAutorunRun. Omit in a normal chat."}},additionalProperties:false}};
 return [tool,claim,relayTools[1],relayTools[2],schemaTool,...autorunTools];
}
async function autorunCall(env,op,body){try{const r=await stub(env).fetch("https://moa.internal/autorun/"+op,{method:"POST",headers:{"content-type":"application/json"},body:JSON.stringify(body)});if(!r.ok)return {status:"error",code:"RELAY_UNAVAILABLE"};return await r.json()}catch{return {status:"error",code:"RELAY_UNAVAILABLE"}}}
async function getRelayStatus(env){if(!enabled(env))return {connected:false,ready:false};try{const r=await stub(env).fetch("https://moa.internal/status");if(!r.ok)return {connected:false,ready:false};return await r.json()}catch{return {connected:false,ready:false}}}
async function relayCall(env,provider,method,args,runId){if(!enabled(env))return {status:"error",code:"RELAY_DISABLED"};if(!argsOK(method,args))return {status:"error",code:"INVALID_REQUEST"};try{const r=await stub(env).fetch("https://moa.internal/rpc",{method:"POST",headers:{"content-type":"application/json"},body:JSON.stringify({provider,method,args,...(runId?{runId}:{})})});if(!r.ok)return {status:"error",code:"RELAY_UNAVAILABLE"};return await r.json()}catch{return {status:"error",code:"RELAY_UNAVAILABLE"}}}
async function keyFingerprint(key){return Array.from(new Uint8Array(await crypto.subtle.digest("SHA-256",enc.encode(key)))).map(x=>x.toString(16).padStart(2,"0")).join("")}
// Device key verifier is a SHA-256 digest of a freshly generated 256-bit random key.
// An explicitly configured device Secret takes precedence; malformed configured keys fail closed.
async function deviceFingerprint(env){
  if(env.MOA_DEVICE_KEY!==undefined){
    return typeof env.MOA_DEVICE_KEY==="string"&&env.MOA_DEVICE_KEY.length>=43&&env.MOA_DEVICE_KEY.length<=256?await keyFingerprint(env.MOA_DEVICE_KEY):null;
  }
  return typeof env.MOA_DEVICE_KEY_SHA256==="string"&&/^[a-f0-9]{64}$/.test(env.MOA_DEVICE_KEY_SHA256)?env.MOA_DEVICE_KEY_SHA256:null;
}
const versions = new Set(['2025-11-25','2025-06-18','2025-03-26']);
const tool = {name:'getConnectionCapabilities',description:'Read the authenticated transport status. No device data or inference is accessed.',inputSchema:{type:'object',properties:{},additionalProperties:false},annotations:{readOnlyHint:true,destructiveHint:false,openWorldHint:false}};
const headers = {'cache-control':'no-store','x-content-type-options':'nosniff'};
function response(body,status=200,extra={}) { return new Response(body==null?null:JSON.stringify(body),{status,headers:{...headers,...(body==null?{}:{'content-type':'application/json'}),...extra}}); }
async function same(a,b){
  const [x,y]=await Promise.all([a,b].map(s=>crypto.subtle.digest('SHA-256',enc.encode(s))));
  const u=new Uint8Array(x),v=new Uint8Array(y);let d=0;for(let i=0;i<u.length;i++)d|=u[i]^v[i];return d===0;
}
async function identity(req,env){
  const key=req.headers.get('x-api-key')||'';
  if(key.length<43||key.length>256)return null;
  const entries=[['claude',env.MOA_CLAUDE_KEY],['chatgpt',env.MOA_CHATGPT_KEY]].filter(([,v])=>typeof v==='string'&&v.length>=43&&v.length<=256);
  const matches=[];for(const [name,secret] of entries)if(await same(key,secret))matches.push(name);
  const fp=await deviceFingerprint(env);
  if(fp&&await same(await keyFingerprint(key),fp))matches.push("device");
  return matches.length===1?matches[0]:null; // duplicated credentials fail closed
}
export default {async fetch(req,env){
  const url=new URL(req.url);
  if(url.pathname==='/health'&&req.method==='GET')return response({status:'running',serverVersion:'0.4.8',relayConfigured:enabled(env),modelExecutionVerified:false});
  if(url.pathname==="/device"){
    if(!enabled(env))return response({error:"RELAY_DISABLED"},503);
    if(req.headers.get("origin")||req.method!=="GET"||req.headers.get("upgrade")?.toLowerCase()!=="websocket")return response({error:"DEVICE_WEBSOCKET_REQUIRED"},400);
    if(await identity(req,env)!=="device")return response({error:"AUTH_REQUIRED"},403);
    return stub(env).fetch(new Request("https://moa.internal/attach",{headers:{"Upgrade":"websocket","x-device-fingerprint":await deviceFingerprint(env)}}));
  }
  if(url.pathname!=='/mcp')return response({error:'NOT_FOUND'},404);
  const origin=req.headers.get('origin');
  if(origin&&!['https://claude.ai','https://chatgpt.com'].includes(origin))return response({error:'ORIGIN_DENIED'},403);
  const provider=await identity(req,env);
  if(!provider||provider==='device')return response({error:'AUTH_REQUIRED'},403); // fixed credentials, no OAuth redirect
  if(req.method!=='POST')return response({error:'METHOD_NOT_ALLOWED'},405,{allow:'POST'});
  if(!req.headers.get('content-type')?.toLowerCase().startsWith('application/json'))return response({error:'UNSUPPORTED_MEDIA_TYPE'},415);
  const revision=req.headers.get('mcp-protocol-version');
  if(revision&&!versions.has(revision))return response({error:'UNSUPPORTED_MCP_VERSION'},400);
  let msg;try{
    const reader=req.body?.getReader();if(!reader)return response({error:'EMPTY_BODY'},400);
    const chunks=[];let size=0;for(;;){const {done,value}=await reader.read();if(done)break;size+=value.byteLength;if(size>(enabled(env)?300000:16384)){await reader.cancel();return response({error:'BODY_TOO_LARGE'},413);}chunks.push(value);}
    const bytes=new Uint8Array(size);let pos=0;for(const c of chunks){bytes.set(c,pos);pos+=c.length;}
    msg=JSON.parse(new TextDecoder('utf-8',{fatal:true}).decode(bytes));
  }catch{return response({jsonrpc:'2.0',id:null,error:{code:-32700,message:'Parse error'}},400);}
  const validId=msg&&['string','number'].includes(typeof msg.id);
  const id=validId?msg.id:null;
  const err=(code,message)=>response({jsonrpc:'2.0',id,error:{code,message}});
  const ok=result=>response({jsonrpc:'2.0',id,result});
  if(!msg||Array.isArray(msg)||msg.jsonrpc!=='2.0'||typeof msg.method!=='string')return err(-32600,'Invalid Request');
  if(!Object.hasOwn(msg,'id'))return response(null,202);
  if(!validId)return err(-32600,'Invalid Request');
  switch(msg.method){
    case 'initialize':return ok({protocolVersion:versions.has(msg.params?.protocolVersion)?msg.params.protocolVersion:'2025-11-25',capabilities:{tools:{}},serverInfo:{name:'moa-universal-mcp-auth',version:'0.4.8'}});
    case 'ping':return ok({});
    case 'tools/list':return ok({tools:listedTools(env)}); // stable discovery; actual RPC still requires the authorized ready device
    case 'tools/call':{
      if(msg.params?.name===schemaTool.name){
        const a=msg.params.arguments??{};
        if(!a||typeof a!=="object"||Array.isArray(a)||Object.keys(a).length)return err(-32602,"Invalid arguments");
        return ok({content:[{type:"text",text:JSON.stringify(contract)}],structuredContent:contract});
      }
      if(enabled(env)&&autorunConfig(env).mode!=="off"&&autorunTools.some(t=>t.name===msg.params?.name)){
        const a=msg.params.arguments??{},name=msg.params.name;
        if(!a||typeof a!=="object"||Array.isArray(a))return err(-32602,"Invalid arguments");
        const keys=Object.keys(a).sort().join(","),want={beginAutorunRun:"runId",endAutorunRun:"outcome,runId",getAutorunStatus:"",requestAutorunProbe:""}[name];
        if(keys!==want||(a.runId!==undefined&&!validRunId(a.runId))||(name==="endAutorunRun"&&!END_OUTCOMES.includes(a.outcome)))return err(-32602,"Invalid arguments");
        if(name!=="getAutorunStatus"&&provider!=="claude")return err(-32602,"Unknown or not enabled tool");
        const op={beginAutorunRun:"begin",endAutorunRun:"end",getAutorunStatus:"status",requestAutorunProbe:"probe"}[name];
        const out=await autorunCall(env,op,{provider,runId:a.runId,outcome:a.outcome});
        return ok({...(out?.status==="error"?{isError:true}:{}),content:[{type:"text",text:JSON.stringify(out)}],structuredContent:out});
      }
      if(msg.params?.name!==tool.name){
        if(!relayTools.some(t=>t.name===msg.params?.name))return err(-32602,'Unknown or not enabled tool');
        if(msg.params.name==="submitLearningCard"&&!deviceAccepts(msg.params.arguments?.card)){
          const detail={status:"error",code:"R791_SCHEMA_REJECTED",issues:cardIssues(msg.params.arguments?.card),...contract};
          return ok({isError:true,content:[{type:"text",text:JSON.stringify(detail)}],structuredContent:detail});
        }
        let callArgs=msg.params.arguments??{},runId;
        if(msg.params.name==="claimLearningJob"&&callArgs&&typeof callArgs==="object"&&!Array.isArray(callArgs)&&Object.hasOwn(callArgs,"runId")&&autorunConfig(env).mode!=="off"){
          if(Object.keys(callArgs).length!==1||!validRunId(callArgs.runId))return err(-32602,"Invalid arguments");
          runId=callArgs.runId;callArgs={}; // the device adapter still receives exactly {}
        }
        const result=await relayCall(env,provider,msg.params.name,callArgs,runId);
        // A result from the device is not proof of automatic model invocation.
        const reply=encodeModelReply(msg.params.name,result);
        if(msg.params.name==="claimLearningJob"&&reply.structuredContent?.status==="leased"){
          reply.structuredContent.learningCardContract=contract;
          reply.content[0].text=JSON.stringify(reply.structuredContent);
        }
        if(reply.structuredContent?.code==="R791_SCHEMA_REJECTED"){
          Object.assign(reply.structuredContent,contract);
          reply.content[0].text=JSON.stringify(reply.structuredContent);
        }
        return ok(reply);
      }
      const a=msg.params.arguments??{};
      if(!a||typeof a!=='object'||Array.isArray(a)||Object.keys(a).length)return err(-32602,'Invalid arguments');
      const s=await getRelayStatus(env);
      // semiWindow reflects only an explicit user-opened window on the device; it says nothing about the account plan.
      const status={requestId:crypto.randomUUID(),checkedVia:'mcp',providerCredential:provider,authentication:'fixed-header',authenticated:true,deviceConnected:s.connected===true,deviceAdapterReady:s.ready===true,claimLearningJob:s.ready===true,submitLearningCard:s.ready===true,commitLearningCard:s.ready===true,claudeAutorunMode:autorunConfig(env).mode,modelExecutionVerified:false,...connectionPolicyStatus(provider),
        ...(s.strictModes===true?{executionModes:'separated',semiWindow:s.semiWindow&&s.semiWindow.provider===provider?s.semiWindow:null}:{})};
      return ok({content:[{type:'text',text:JSON.stringify(status)}],structuredContent:status});
    }
    default:return err(-32601,'Method not found');
  }
}};

/* Device relay is opt-in and disabled by default. Payloads are only transient, no cloud storage or logging.
 * The Android integration must still verify media bytes, canonical registration, consent,
 * provider-bound leases, exact R791 schema, and the durable IndexedDB receipt. */
export class MoaDeviceRelay {
  constructor(state,env){
    this.state=state;this.env=env;this.core=new RelayCore();
    this.now=()=>Date.now();this.fetchImpl=(u,i)=>fetch(u,i);this.autorunChain=Promise.resolve();this.features=new Set();this.semiOwnerWindow="";
    const sockets=state.getWebSockets();
    if(sockets.length===1){
      const ws=sockets[0];this.core.attach(ws);
      try{const w=ws.deserializeAttachment()?.semiWindowId;if(validRunId(w))this.semiOwnerWindow=w;}catch{}
      // After hibernation, require a fresh device readiness message before new RPC.
      // Pending requests are never reconstructed or assumed to have succeeded.
      try{ws.send(JSON.stringify({type:"helloRequired",protocol:1}));}catch{this.core.detach(ws);}
    }else for(const ws of sockets){try{ws.close(1012,"reconnect");}catch{}}
  }
  async validSocket(){
    const ws=this.core.device;
    if(!ws)return false;
    const current=await deviceFingerprint(this.env);
    let attachment=null;try{attachment=ws.deserializeAttachment()}catch{}
    // Rotated/revoked key invalidates the previous socket. Never persist the raw secret.
    if(!current||attachment?.fingerprint!==current){await this.detachDevice(ws,"consent_changed");try{ws.close(1008,"reauth required")}catch{}return false}
    return true;
  }
  async waitReady(){
    const socket=this.core.device;
    if(!socket||!await this.validSocket())return false;
    // The constructor requests a fresh hello after waking. Wait for its actual ACK;
    // never infer ready merely from a restored socket attachment.
    for(let i=0;i<24&&!this.core.ready;i++){
      if(this.core.device!==socket)return false;
      await new Promise(resolve=>setTimeout(resolve,100));
    }
    return this.core.device===socket&&this.core.ready===true&&await this.validSocket();
  }
  async fetch(req){
    const path=new URL(req.url).pathname;
    if(path==="/attach"){
      if(req.headers.get("upgrade")?.toLowerCase()!=="websocket")return response({error:"UPGRADE_REQUIRED"},400);
      if(await this.validSocket())return response({error:"DEVICE_ALREADY_CONNECTED"},409);
      const fingerprint=req.headers.get("x-device-fingerprint");
      if(!fingerprint||fingerprint!==await deviceFingerprint(this.env))return response({error:"AUTH_REQUIRED"},403);
      const [client,server]=Object.values(new WebSocketPair());
      if(!this.core.attach(server))return response({error:"DEVICE_ALREADY_CONNECTED"},409);
      try{this.state.acceptWebSocket(server);server.serializeAttachment({fingerprint});server.send(JSON.stringify({type:"helloRequired",protocol:1}));}
      catch{this.core.detach(server);try{server.close(1011,"attach failed")}catch{}return response({error:"DEVICE_ATTACH_FAILED"},503)}
      return new Response(null,{status:101,webSocket:client});
    }
    if(path.startsWith("/autorun/")&&req.method==="POST")return response(await this.autorunOp(path.slice(9),await req.json().catch(()=>({}))));
    if(path==="/status"){const ready=await this.waitReady();const connected=await this.validSocket();const w=semiPublic(await this.state.storage.get("semi"),this.now());
      return response({connected,ready:connected&&ready,strictModes:connected&&this.features.has("semi1"),semiWindow:w?{open:w.open,provider:w.provider,until:w.until,limit:w.limit,committed:w.committed}:null});}
    if(path!=="/rpc"||req.method!=="POST")return response({error:"NOT_FOUND"},404);
    if(!await this.waitReady())return response({status:"error",code:"DEVICE_NOT_READY"});
    let body;try{body=await req.json()}catch{return response({status:"error",code:"INVALID_REQUEST"})}
    const strict=this.features.has("semi1"); // R823 and earlier: unchanged legacy path
    let ctx=null,semi=false,autoRun="";
    if(body?.runId!==undefined){
      if(body.provider!=="claude"||body.method!=="claimLearningJob")return response({status:"error",code:"INVALID_REQUEST"});
      const consent=await this.state.storage.get("autorunConsent");let gateErr="";
      await this.autorunUpdate(cur=>{const g=claimGate(cur,body.runId,this.now(),consent,autorunConfig(this.env));gateErr=g.error||"";return g.state});
      if(gateErr){this.notifyRunEnd();return response({status:"error",code:gateErr})}
      if(strict)ctx={mode:"auto",runId:body.runId};
    }else if(strict){
      // Unattended submit/commit carry no runId: they are accepted only for a job leased by the active run.
      if(body?.provider==="claude"&&body?.method!=="claimLearningJob")autoRun=autoOwnsJob(await this.state.storage.get("autorun"),body?.args?.id,this.now());
      if(autoRun)ctx={mode:"auto",runId:autoRun};
      else{
        const consent=await this.state.storage.get("autorunConsent");let gateErr="";
        await this.semiUpdate(w=>{const g=semiGate(w,{provider:body?.provider,method:body?.method,args:body?.args},consent,this.now());gateErr=g.error||"";return g.state});
        if(gateErr){this.notifySemi();return response({status:"error",code:gateErr==="SEMI_WINDOW_CLOSED"&&autoBusy(await this.state.storage.get("autorun"),this.now())&&body?.method==="claimLearningJob"?"AUTORUN_RUNID_REQUIRED":gateErr})}
        semi=true;ctx={mode:"semi",windowId:(await this.state.storage.get("semi")).windowId};
      }
    }
    const id=crypto.randomUUID();
    const result=await new Promise(resolve=>{
      const timer=setTimeout(()=>this.core.expire(id),18000);
      const settle=v=>{clearTimeout(timer);resolve(v)};
      const status=this.core.begin({id,provider:body?.provider,method:body?.method,args:body?.args,settle,ctx});
      if(status!=="SENT")settle({status:"error",code:status});
    });
    if(body?.runId!==undefined){await this.autorunUpdate(cur=>recordClaim(cur,body.runId,result,this.now()));this.notifyRunEnd()}
    else if(semi){await this.semiUpdate(w=>semiRecord(w,body.method,body.args,result,this.now()));this.notifySemi()}
    else if(body?.provider==="claude"&&body?.method==="commitLearningCard")await this.autorunUpdate(cur=>recordCommit(cur,result,this.now()));
    return response(result);
  }
  semiUpdate(fn){
    const job=this.autorunChain.then(async()=>{const cur=await this.state.storage.get("semi");const next=await fn(cur);if(next&&next!==cur)await this.state.storage.put("semi",next);return next});
    this.autorunChain=job.catch(()=>{});return job;
  }
  notifySemi(){
    // Progress/close notifications for the explicit window (semi1 devices only).
    this.autorunChain=this.autorunChain.then(async()=>{const w=await this.state.storage.get("semi");const ws=this.core.device;
      if(!w||!ws||!this.features.has("semi1"))return;const key=`${w.windowId}:${w.committed.length}:${w.closed?w.closeReason:""}`;if(w.notified===key)return;
      const p=semiPublic(w,this.now());
      try{ws.send(JSON.stringify({type:"semiStatus",protocol:1,code:p.open?"SEMI_PROGRESS":"SEMI_WINDOW_CLOSED",windowId:w.windowId,committed:p.committed,limit:w.limit,reason:p.closeReason,receipts:p.receipts}));await this.state.storage.put("semi",{...w,notified:key})}catch{}
    }).catch(()=>{});
  }
  async webSocketMessage(ws,data){
    if(ws!==this.core.device||!await this.validSocket())return;
    if(typeof data!=="string"||data.length>6000000){await this.detachDevice(ws,"socket_closed");try{ws.close(1009,"message too large")}catch{}return}
    let msg;try{msg=JSON.parse(data)}catch{return}
    if(msg?.type==="hello"){
      if(!this.core.hello(ws,msg)){await this.detachDevice(ws,"consent_changed");try{ws.close(1008,"readiness rejected")}catch{}return}
      // Optional capability list; devices that do not advertise autorun1 (R813 and earlier) never receive new message types.
      this.features=new Set(Array.isArray(msg.features)?msg.features.filter(x=>typeof x==="string"&&x.length<=32).slice(0,8):[]);
      try{ws.send(JSON.stringify({type:"helloAccepted",protocol:1,...(this.features.has("semi1")?{features:["semi1"]}:{})}))}catch{await this.detachDevice(ws,"socket_closed")}
      return;
    }
    if(msg?.type==="revoke"){await this.detachDevice(ws,"consent_changed");try{ws.close(1000,"revoked")}catch{}return}
    if(["autorunConsent","learningPending","autorunReset"].includes(msg?.type)){
      if(!this.core.ready||!this.features.has("autorun1")||msg.protocol!==1)return; // unknown to old devices; never reply
      const out=await this.deviceAutorun(ws,msg);
      try{ws.send(JSON.stringify({type:"autorunStatus",protocol:1,...out}))}catch{}
      return;
    }
    if(["semiWindowOpen","semiWindowClose"].includes(msg?.type)){
      if(!this.core.ready||!this.features.has("semi1")||msg.protocol!==1)return; // never reply to devices without semi1
      const now=this.now();let code="";
      if(msg.type==="semiWindowOpen"){
        await this.semiUpdate(async w=>{const consent=await this.state.storage.get("autorunConsent"),busy=autoBusy(await this.state.storage.get("autorun"),this.now());
          if(this.core.device!==ws||!this.core.ready||!this.features.has("semi1")){code="SEMI_WINDOW_CLOSED";return w;}
          const r=semiOpen(w,msg,consent,this.now(),busy);code=r.code;return r.state});
        if(code==="SEMI_WINDOW_OPEN"){
          if(this.core.device!==ws){await this.semiUpdate(w=>semiClose(w,"socket_closed",this.now(),msg.windowId));return;}
          this.semiOwnerWindow=msg.windowId;
          try{ws.serializeAttachment({...ws.deserializeAttachment(),semiWindowId:msg.windowId})}catch{}
        }
      }else{
        if(!validRunId(msg.windowId))code="SEMI_INVALID_REQUEST";
        else{await this.semiUpdate(w=>semiClose(w,"user_closed",now,msg.windowId));code="SEMI_WINDOW_CLOSED"}
      }
      const w=await this.state.storage.get("semi"),p=w&&w.windowId===msg.windowId?semiPublic(w,now):null;
      try{ws.send(JSON.stringify({type:"semiStatus",protocol:1,code,windowId:msg.windowId,...(p?{until:p.until,limit:p.limit,committed:p.committed}:{})}))}catch{}
      return;
    }
    this.core.receive(ws,msg);
  }
  autorunUpdate(fn){
    const job=this.autorunChain.then(async()=>{const cur=await this.state.storage.get("autorun");const next=await fn(cur);if(next&&next!==cur)await this.state.storage.put("autorun",next);return next});
    this.autorunChain=job.catch(()=>{});return job;
  }
  notifyRunEnd(){
    // Tell an autorun-capable device that the run reached a terminal state so it can re-evaluate pending media.
    this.autorunChain=this.autorunChain.then(async()=>{const s=await this.state.storage.get("autorun");const r=s?.run;const ws=this.core.device;
      if(!r||!["ended","revoked"].includes(r.phase)||r.notified||!ws||!this.features.has("autorun1"))return;
      try{ws.send(JSON.stringify({type:"autorunStatus",protocol:1,code:"AUTORUN_RUN_ENDED",runId:r.id,outcome:r.outcome}));await this.state.storage.put("autorun",{...s,run:{...r,notified:true}})}catch{}
    }).catch(()=>{});
  }
  async fireReserved(cfg,kind,runId,text,stillValid,beforeFire){
    if(!await stillValid()||(beforeFire&&!beforeFire())){await this.autorunUpdate(cur=>settle(cur,runId,{outcome:"not_started",code:"AUTORUN_ABORTED_BEFORE_FIRE",backoffMs:0},this.now()));return {code:"AUTORUN_ABORTED_BEFORE_FIRE"}}
    const res=await fireRoutine(this.fetchImpl,cfg,text,this.now());
    await this.autorunUpdate(cur=>settle(cur,runId,res,this.now()));
    return {code:res.code,runId};
  }
  async deviceAutorun(ws,msg){
    const cfg=autorunConfig(this.env);
    if(msg.type==="autorunConsent"){
      if(!validEpoch(msg.epoch)||!["claude","chatgpt","sol"].includes(msg.provider)||typeof msg.enabled!=="boolean")return {code:"AUTORUN_INVALID_CONSENT"};
      const consent={epoch:msg.epoch,provider:msg.provider,enabled:msg.enabled,at:this.now()};
      await this.state.storage.put("autorunConsent",consent);
      await this.autorunUpdate(cur=>applyConsent(cur,consent,this.now()));this.notifyRunEnd();
      await this.semiUpdate(w=>semiApplyConsent(w,consent,this.now()));this.notifySemi();
      return {code:consentOK(consent)||(this.features.has("semi1")&&consent.provider==="chatgpt"&&consent.enabled)?"AUTORUN_CONSENT_SAVED":"AUTORUN_CONSENT_OFF"};
    }
    const consent=await this.state.storage.get("autorunConsent");
    if(msg.type==="autorunReset"){let e="";await this.autorunUpdate(cur=>{const r=userReset(cur,this.now(),consent,msg.epoch);e=r.error||"";return r.state});return {code:e||"AUTORUN_RESET"}}
    let runId=null,code="";
    // An explicit semi window and an unattended run never overlap (no double use of the same leases/usage).
    await this.autorunUpdate(async cur=>{const now=this.now();const semiOpenNow=semiPublic(await this.state.storage.get("semi"),now)?.open===true;if(semiOpenNow){code="AUTORUN_SEMI_WINDOW_OPEN";return noteReject(cur,code,now)}
      const liveConsent=await this.state.storage.get("autorunConsent");
      if(this.core.device!==ws||!this.core.ready){code="AUTORUN_ABORTED_BEFORE_FIRE";return cur;}
      const d=decideLearning(cur,cfg,now,{provider:msg.provider,epoch:msg.epoch,pending:msg.pending},liveConsent);code=d.code||"";if(!d.fire)return noteReject(d.state??cur,code,now);runId=crypto.randomUUID();return reserve(d.state,now,"learning",runId,msg.epoch)});
    if(!runId)return {code};
    // Re-check the exact socket, readiness, capability and consent epoch immediately before the paid-subscription launch.
    return this.fireReserved(cfg,"learning",runId,firePayload("learning",runId,cfg.cardsPerRun,msg.pending),async()=>this.core.device===ws&&this.core.ready&&this.features.has("autorun1")&&consentOK(await this.state.storage.get("autorunConsent"),msg.epoch),()=>{
      if(this.core.device!==ws||!this.core.ready)return false;
      if(!this.features.has("semi1"))return true; // preserve R823 wire order
      try{ws.send(JSON.stringify({type:"autorunStatus",protocol:1,code:"AUTORUN_FIRING",runId}));return true}catch{return false}
    });
  }
  async autorunOp(op,b){
    const cfg=autorunConfig(this.env),now=this.now();
    if(cfg.mode==="off")return {status:"error",code:"AUTORUN_NOT_CONFIGURED"};
    if(op==="status")return {status:"ok",autorun:publicStatus(await this.state.storage.get("autorun"),cfg,now),semiWindow:semiPublic(await this.state.storage.get("semi"),now)};
    if(b?.provider!=="claude")return {status:"error",code:"INVALID_REQUEST"};
    if(op==="probe"){
      let runId=null,code="";
      await this.autorunUpdate(cur=>{const d=decideProbe(cur,cfg,now);code=d.code||"";if(!d.fire)return d.state??cur;runId=crypto.randomUUID();return reserve(d.state,now,"probe",runId)});
      if(!runId)return {status:"error",code};
      const out=await this.fireReserved(cfg,"probe",runId,firePayload("probe",runId,0),async()=>autorunConfig(this.env).mode==="probe");
      return {status:out.code==="AUTORUN_FIRED"?"ok":"error",...out,autorun:publicStatus(await this.state.storage.get("autorun"),cfg,this.now())};
    }
    const consent=await this.state.storage.get("autorunConsent");let r={};
    if(op==="begin")await this.autorunUpdate(cur=>{r=begin(cur,b.runId,this.now(),consent);return r.state});
    else if(op==="end")await this.autorunUpdate(cur=>{r=end(cur,b.runId,b.outcome,this.now());return r.state});
    else return {status:"error",code:"INVALID_REQUEST"};
    this.notifyRunEnd();
    if(r.error)return {status:"error",code:r.error};
    const s=publicStatus(await this.state.storage.get("autorun"),cfg,this.now());
    return {status:"ok",runId:b.runId,kind:s.run?.kind,phase:s.run?.phase,cardsPerRun:s.run?.kind==="learning"?cfg.cardsPerRun:0};
  }
  async detachDevice(ws,reason){
    const current=ws===this.core.device;let id="";
    if(current){id=this.semiOwnerWindow;this.semiOwnerWindow="";this.features.clear();}
    this.core.detach(ws);
    // Close only the explicit window bound to this socket, never a replacement socket or legacy run.
    if(current&&validRunId(id))await this.semiUpdate(w=>semiClose(w,reason,this.now(),id));
  }
  async webSocketClose(ws){await this.detachDevice(ws,"socket_closed");}
  async webSocketError(ws){await this.detachDevice(ws,"socket_closed");try{ws.close(1011,"device error")}catch{}}
}
