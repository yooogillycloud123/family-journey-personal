function connectionPolicyStatus(provider){return {accountPlan:'unknown',accountPlanVerified:false,freePlanCompatibleDesign:true,executionPermission:'unverified',automaticExecution:false,additionalBillingAllowed:false,enginePolicyVersion:'3',providerCredential:provider};}
// Independent fixed-header auth transport for MOA. No device or inference is wired here.
// Compatible with stateless MCP Streamable HTTP (2025 protocol revisions).
import {RelayCore,argsOK} from "./relay-core.mjs";
import {encodeModelReply} from "./relay-media.mjs";
import {contract,cardSchema,cardIssues,deviceAccepts} from "./r791-contract.mjs";
import {autorunConfig,decide,reserve,fireRoutine,settle,observeClaim,firePayload,normalizeState} from "./relay-autorun.mjs";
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
async function getRelayStatus(env){if(!enabled(env))return {connected:false,ready:false};try{const r=await stub(env).fetch("https://moa.internal/status");if(!r.ok)return {connected:false,ready:false};return await r.json()}catch{return {connected:false,ready:false}}}
async function relayCall(env,provider,method,args){if(!enabled(env))return {status:"error",code:"RELAY_DISABLED"};if(!argsOK(method,args))return {status:"error",code:"INVALID_REQUEST"};try{const r=await stub(env).fetch("https://moa.internal/rpc",{method:"POST",headers:{"content-type":"application/json"},body:JSON.stringify({provider,method,args})});if(!r.ok)return {status:"error",code:"RELAY_UNAVAILABLE"};return await r.json()}catch{return {status:"error",code:"RELAY_UNAVAILABLE"}}}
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
  if(url.pathname==='/health'&&req.method==='GET')return response({status:'running',serverVersion:'0.4.7',relayConfigured:enabled(env),modelExecutionVerified:false});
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
    case 'initialize':return ok({protocolVersion:versions.has(msg.params?.protocolVersion)?msg.params.protocolVersion:'2025-11-25',capabilities:{tools:{}},serverInfo:{name:'moa-universal-mcp-auth',version:'0.4.7'}});
    case 'ping':return ok({});
    case 'tools/list':return ok({tools:enabled(env)?[tool,...relayTools,schemaTool]:[tool]}); // stable discovery; actual RPC still requires the authorized ready device
    case 'tools/call':{
      if(msg.params?.name===schemaTool.name){
        const a=msg.params.arguments??{};
        if(!a||typeof a!=="object"||Array.isArray(a)||Object.keys(a).length)return err(-32602,"Invalid arguments");
        return ok({content:[{type:"text",text:JSON.stringify(contract)}],structuredContent:contract});
      }
      if(msg.params?.name!==tool.name){
        if(!relayTools.some(t=>t.name===msg.params?.name))return err(-32602,'Unknown or not enabled tool');
        if(msg.params.name==="submitLearningCard"&&!deviceAccepts(msg.params.arguments?.card)){
          const detail={status:"error",code:"R791_SCHEMA_REJECTED",issues:cardIssues(msg.params.arguments?.card),...contract};
          return ok({isError:true,content:[{type:"text",text:JSON.stringify(detail)}],structuredContent:detail});
        }
        const result=await relayCall(env,provider,msg.params.name,msg.params.arguments??{});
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
      const status={requestId:crypto.randomUUID(),checkedVia:'mcp',providerCredential:provider,authentication:'fixed-header',authenticated:true,deviceConnected:s.connected===true,deviceAdapterReady:s.ready===true,claimLearningJob:s.ready===true,submitLearningCard:s.ready===true,commitLearningCard:s.ready===true,claudeAutorunConfigured:autorunConfig(env).ok,modelExecutionVerified:false,...connectionPolicyStatus(provider)};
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
    this.state=state;this.env=env;this.core=new RelayCore();this.now=()=>Date.now();this.autorunChain=Promise.resolve();
    const sockets=state.getWebSockets();
    if(sockets.length===1){
      const ws=sockets[0];this.core.attach(ws);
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
    if(!current||attachment?.fingerprint!==current){this.core.detach(ws);try{ws.close(1008,"reauth required")}catch{}return false}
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
    if(path==="/status"){const ready=await this.waitReady();const connected=await this.validSocket();return response({connected,ready:connected&&ready});}
    if(path!=="/rpc"||req.method!=="POST")return response({error:"NOT_FOUND"},404);
    if(!await this.waitReady())return response({status:"error",code:"DEVICE_NOT_READY"});
    let body;try{body=await req.json()}catch{return response({status:"error",code:"INVALID_REQUEST"})}
    const id=crypto.randomUUID();
    const result=await new Promise(resolve=>{
      const timer=setTimeout(()=>this.core.expire(id),18000);
      const settle=v=>{clearTimeout(timer);resolve(v)};
      const status=this.core.begin({id,provider:body?.provider,method:body?.method,args:body?.args,settle});
      if(status!=="SENT")settle({status:"error",code:status});
    });
    if(body?.provider==="claude"&&body?.method==="claimLearningJob")await this.autorunUpdate(st=>observeClaim(st,"claude","claimLearningJob",result,this.now()));
    return response(result);
  }
  async webSocketMessage(ws,data){
    if(ws!==this.core.device||!await this.validSocket())return;
    if(typeof data!=="string"||data.length>6000000){this.core.detach(ws);try{ws.close(1009,"message too large")}catch{}return}
    let msg;try{msg=JSON.parse(data)}catch{return}
    if(msg?.type==="hello"){
      if(!this.core.hello(ws,msg)){this.core.detach(ws);try{ws.close(1008,"readiness rejected")}catch{}return}
      try{ws.send(JSON.stringify({type:"helloAccepted",protocol:1}))}catch{this.core.detach(ws)}
      return;
    }
    if(msg?.type==="revoke"){this.core.detach(ws);try{ws.close(1000,"revoked")}catch{}return}
    if(msg?.type==="learningPending"){
      // Device says registered, scope-approved media still lack cards. Only after a fresh accepted hello.
      const code=this.core.ready&&msg.protocol===1?await this.autorunSignal({provider:msg.provider,pending:msg.pending}):"AUTORUN_DEVICE_NOT_READY";
      try{ws.send(JSON.stringify({type:"autorunStatus",protocol:1,code}))}catch{}
      return;
    }
    this.core.receive(ws,msg);
  }
  // Serialized read-modify-write of the persisted autorun state (survives hibernation).
  autorunUpdate(fn){
    const job=this.autorunChain.then(async()=>{const cur=await this.state.storage.get("autorun");const next=fn(cur);if(next&&next!==cur)await this.state.storage.put("autorun",next);return next});
    this.autorunChain=job.catch(()=>{});return job;
  }
  async autorunSignal(signal){
    const cfg=autorunConfig(this.env);let fireNow=null,code="";
    await this.autorunUpdate(cur=>{const now=this.now(),d=decide(cur,cfg,now,signal);code=d.code||"";if(!d.fire)return cur;fireNow=now;return reserve(d.state,now)});
    if(fireNow===null)return code;
    const res=await fireRoutine((u,i)=>fetch(u,i),cfg,firePayload(signal.pending,fireNow));
    await this.autorunUpdate(cur=>settle(normalizeState(cur,fireNow),res,this.now()));
    return res.code;
  }
  webSocketClose(ws){this.core.detach(ws);}
  webSocketError(ws){this.core.detach(ws);try{ws.close(1011,"device error")}catch{}}
}
