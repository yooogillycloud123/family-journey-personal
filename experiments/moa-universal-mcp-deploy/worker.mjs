function connectionPolicyStatus(provider){return {accountPlan:'unknown',accountPlanVerified:false,freePlanCompatibleDesign:true,executionPermission:'unverified',automaticExecution:false,additionalBillingAllowed:false,enginePolicyVersion:'3',providerCredential:provider};}
// Independent fixed-header auth transport for MOA. No device or inference is wired here.
// Compatible with stateless MCP Streamable HTTP (2025 protocol revisions).
const enc = new TextEncoder();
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
  return matches.length===1?matches[0]:null; // duplicated secrets fail closed
}
export default {async fetch(req,env){
  const url=new URL(req.url);
  if(url.pathname==='/health'&&req.method==='GET')return response({status:'running',deviceConnected:false,modelExecutionVerified:false});
  if(url.pathname!=='/mcp')return response({error:'NOT_FOUND'},404);
  const origin=req.headers.get('origin');
  if(origin&&!['https://claude.ai','https://chatgpt.com'].includes(origin))return response({error:'ORIGIN_DENIED'},403);
  const provider=await identity(req,env);
  if(!provider)return response({error:'AUTH_REQUIRED'},403); // fixed credentials, no OAuth redirect
  if(req.method!=='POST')return response({error:'METHOD_NOT_ALLOWED'},405,{allow:'POST'});
  if(!req.headers.get('content-type')?.toLowerCase().startsWith('application/json'))return response({error:'UNSUPPORTED_MEDIA_TYPE'},415);
  const revision=req.headers.get('mcp-protocol-version');
  if(revision&&!versions.has(revision))return response({error:'UNSUPPORTED_MCP_VERSION'},400);
  let msg;try{
    const reader=req.body?.getReader();if(!reader)return response({error:'EMPTY_BODY'},400);
    const chunks=[];let size=0;for(;;){const {done,value}=await reader.read();if(done)break;size+=value.byteLength;if(size>16384){await reader.cancel();return response({error:'BODY_TOO_LARGE'},413);}chunks.push(value);}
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
    case 'initialize':return ok({protocolVersion:versions.has(msg.params?.protocolVersion)?msg.params.protocolVersion:'2025-11-25',capabilities:{tools:{}},serverInfo:{name:'moa-universal-mcp-auth',version:'0.3.0'}});
    case 'ping':return ok({});
    case 'tools/list':return ok({tools:[tool]});
    case 'tools/call':{
      if(msg.params?.name!==tool.name)return err(-32602,'Unknown or not enabled tool');
      const a=msg.params.arguments??{};
      if(!a||typeof a!=='object'||Array.isArray(a)||Object.keys(a).length)return err(-32602,'Invalid arguments');
      const status={requestId:crypto.randomUUID(),checkedVia:'mcp',providerCredential:provider,authentication:'fixed-header',authenticated:true,deviceConnected:false,claimLearningJob:false,submitLearningCard:false,commitLearningCard:false,modelExecutionVerified:false,...connectionPolicyStatus(provider)};
      return ok({content:[{type:'text',text:JSON.stringify(status)}],structuredContent:status});
    }
    default:return err(-32601,'Method not found');
  }
}};
