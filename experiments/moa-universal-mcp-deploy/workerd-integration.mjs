// Real workerd local integration: no model, phone, personal data or remote deployment.
import { Miniflare } from "miniflare";
import WebSocket from "ws";
import assert from "node:assert/strict";
import { randomUUID, randomBytes, createHash } from "node:crypto";
const key=()=>randomBytes(32).toString("hex");
const claude=key(),chatgpt=key(),device=key(),bad=key();
const mf=new Miniflare({
 modules:true,scriptPath:"relay-worker.mjs",compatibilityDate:"2025-11-25",
 host:"127.0.0.1",port:0,
 bindings:{MOA_RELAY_ENABLED:"true",MOA_CLAUDE_KEY:claude,MOA_CHATGPT_KEY:chatgpt,MOA_DEVICE_KEY_SHA256:createHash("sha256").update(device).digest("hex")},
 durableObjects:{MOA_RELAY:{className:"MoaDeviceRelay",useSQLite:true}},
});
const tests=[];let ws=null;let base;
const verify=async(name,fn)=>{try{await fn();tests.push({name,pass:true});console.log("PASS",name)}catch(e){tests.push({name,pass:false,error:String(e)});console.error("FAIL",name,String(e));throw e}};
const wait=(ms)=>new Promise(r=>setTimeout(r,ms));
const req=async(path,init={})=>fetch(new URL(path,base),{...init,signal:AbortSignal.timeout(25000)});
const rpc=async(method,params={},secret=claude,extra={})=>{const r=await req("/mcp",{method:"POST",headers:{"content-type":"application/json","accept":"application/json, text/event-stream","x-api-key":secret,...extra},body:JSON.stringify({jsonrpc:"2.0",id:randomUUID(),method,params})});return {status:r.status,body:await r.json()}};
const tool=(name,args={},secret=claude)=>rpc("tools/call",{name,arguments:args},secret);
const status=async()=> (await tool("getConnectionCapabilities")).body.result.structuredContent;
const names=async()=>(await rpc("tools/list")).body.result.tools.map(x=>x.name);
const connect=(secret)=>new Promise((resolve,reject)=>{
 const sock=new WebSocket(new URL("/device",base).href.replace(/^http/,"ws"),{headers:{"x-api-key":secret},handshakeTimeout:4000});
 const q=[];sock.on("message",buf=>{q.push(JSON.parse(buf.toString()))});
 sock.once("open",()=>resolve({sock,q}));sock.once("error",reject);
});
async function message(q,type){for(let i=0;i<100;i++){const j=q.findIndex(x=>x.type===type);if(j>=0)return q.splice(j,1)[0];await wait(25)}throw Error("missing "+type)}
const id=randomUUID(),lease=randomUUID(),revision="b".repeat(64);
const pixels="iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jhB8AAAAASUVORK5CYII=";
const imageHash=createHash("sha256").update(Buffer.from(pixels,"base64")).digest("hex");
const fields={title:"Fixture",explanation:"Transport fixture",question:"Question?",answer:"Answer",activity:"Activity"};
const discovery={topic:"science",title:"Fixture",question:"Question?",answer:"Answer",link:"Connection",confidence:"observation",en:{title:"Fixture",question:"Question?",answer:"Answer",link:"Connection"}};
const card={summary:"Test only",en:"Fixture",ko:"시험",story:"Test only",storyKo:"시험 이야기",words:[{en:"test",ko:"시험",example:"A test."}],quiz:[{question:"What?",choices:["A","B","C"],answer:0}],subjects:["math","science","social","history","geography","korean"].map(id=>({id,...fields,en:fields,confidence:"observation",discovery:[discovery,discovery,discovery]}))};
const reply=(req,result)=>ws.send(JSON.stringify({type:"reply",id:req.id,provider:req.provider,result}));
const checkErr=(r,code)=>{assert.equal(r.body.result.isError,true);assert.equal(r.body.result.structuredContent.code,code)};
try{
 base=await mf.ready;
 await verify("real workerd HTTP health and exact server version",async()=>{const h=await (await req("/health")).json();assert.equal(h.status,"running");assert.equal(h.serverVersion,"0.4.6");assert.equal(h.relayConfigured,true)});
 await verify("MCP credential separation",async()=>{
  assert.equal((await rpc("tools/list",{},bad)).status,403);
  assert.equal((await rpc("tools/list",{},device)).status,403);
  assert.equal((await rpc("tools/list",{},claude,{origin:"https://invalid.example"})).status,403);
  assert.equal((await tool("getConnectionCapabilities",{},chatgpt)).body.result.structuredContent.providerCredential,"chatgpt");
 });
 await verify("existing Claude initialize/status preserved",async()=>{
  assert.equal((await rpc("initialize",{protocolVersion:"2025-06-18"})).body.result.protocolVersion,"2025-06-18");
  const s=await status();assert.equal(s.authenticated,true);assert.equal(s.providerCredential,"claude");assert.equal(s.deviceConnected,false);
  assert.deepEqual(await names(),["getConnectionCapabilities","claimLearningJob","submitLearningCard","commitLearningCard","getLearningCardSchema"]);
 });
 await verify("stable learning tool discovery before device connects; offline RPC fails closed",async()=>{assert.deepEqual(await names(),["getConnectionCapabilities","claimLearningJob","submitLearningCard","commitLearningCard","getLearningCardSchema"]);checkErr(await tool("claimLearningJob"),"DEVICE_NOT_READY");});
 await verify("wrong device header and public verifier cannot upgrade",async()=>{await assert.rejects(connect(claude),/403/);await assert.rejects(connect(createHash("sha256").update(device).digest("hex")),/403/);await assert.rejects(connect(bad),/403/)});
 let q;
 await verify("real WebSocket upgrade and consent handshake",async()=>{
  ({sock:ws,q}=await connect(device));await message(q,"helloRequired");
  assert.equal((await status()).deviceConnected,true);
  assert.deepEqual(await names(),["getConnectionCapabilities","claimLearningJob","submitLearningCard","commitLearningCard","getLearningCardSchema"]);
  const wakingStatus=status();await wait(300);
  ws.send(JSON.stringify({type:"hello",protocol:1,localAdapterReady:true,consent:true}));
  await message(q,"helloAccepted");
  assert.equal((await wakingStatus).deviceAdapterReady,true);
  assert.equal((await status()).deviceAdapterReady,true);
  assert.deepEqual(await names(),["getConnectionCapabilities","claimLearningJob","submitLearningCard","commitLearningCard","getLearningCardSchema"]);
 });
 await verify("second device cannot replace authorized connection",async()=>await assert.rejects(connect(device),/409/));
 await verify("claim RPC actual WebSocket and image block",async()=>{
  const p=tool("claimLearningJob");const r=await message(q,"rpc");assert.equal(r.provider,"claude");assert.equal(r.method,"claimLearningJob");
  reply(r,{status:"leased",id,revision,lease,media:{kind:"photo",consent:true,originalSha256:imageHash,images:[{mimeType:"image/png",data:pixels}]}});
  const x=(await p).body.result;
  assert.equal(x.structuredContent.id,id);assert.equal(x.content[1].data,pixels);assert.equal(x.content[1].type,"image");
  assert.equal(JSON.stringify(x.structuredContent).includes(pixels),false);
  assert.equal(x.structuredContent.learningCardContract.schemaVersion,"R791");assert.equal(x.structuredContent.learningCardContract.cardSchema.properties.subjects.minItems,6);assert.equal(JSON.parse(x.content[0].text).learningCardContract.schemaVersion,"R791");
 });
 await verify("authenticated exact R791 generation contract discoverable without phone data",async()=>{
  const c=(await tool("getLearningCardSchema")).body.result.structuredContent;
  assert.equal(c.schemaVersion,"R791");assert.equal(c.cardSchema.properties.quiz.items.properties.answer.maximum,2);
  assert.deepEqual(c.cardSchema.properties.subjects.items.properties.id.enum,["math","science","social","history","geography","korean"]);
  const t=(await rpc("tools/list")).body.result.tools.find(t=>t.name==="submitLearningCard");
  assert.deepEqual(t.inputSchema.properties.card,c.cardSchema);
  assert.equal((await tool("getLearningCardSchema",{},bad)).status,403);
 });
 await verify("wrong subject and quiz schema receives actionable paths without card contents",async()=>{
  const wrong=structuredClone(card);wrong.subjects[0].id="art";wrong.quiz[0].answer="secret-fixture-value";delete wrong.subjects[1].en;
  const response=await tool("submitLearningCard",{id,revision,lease,card:wrong});checkErr(response,"R791_SCHEMA_REJECTED");
  const d=response.body.result.structuredContent;
  assert(d.issues.some(e=>e.path==="card.subjects[0].id"));assert(d.issues.some(e=>e.path==="card.quiz[0].answer"));assert(d.issues.some(e=>e.path==="card.subjects[1].en"));
  assert(!JSON.stringify(d).includes("secret-fixture-value"));assert.equal(d.schemaVersion,"R791");assert.equal(q.some(x=>x.type==="rpc"),false);
 });
 await verify("invalid card rejected before device call",async()=>{
  checkErr(await tool("submitLearningCard",{id,revision,lease,card:{}}),"R791_SCHEMA_REJECTED");assert.equal(q.some(x=>x.type==="rpc"),false);
 });
 await verify("device parity rejects missing storyKo and UTF-8 oversized cards",async()=>{
  const missing=structuredClone(card);delete missing.storyKo;
  const x=await tool("submitLearningCard",{id,revision,lease,card:missing});checkErr(x,"R791_SCHEMA_REJECTED");assert(x.body.result.structuredContent.issues.some(e=>e.path==="card.storyKo"));
  const huge=structuredClone(card);huge.extra="한".repeat(90000);
  const y=await tool("submitLearningCard",{id,revision,lease,card:huge});checkErr(y,"R791_SCHEMA_REJECTED");assert(y.body.result.structuredContent.issues.some(e=>e.rule.includes("UTF-8")));
  assert.equal(q.some(x=>x.type==="rpc"),false);
 });
 await verify("submit staged only; exact payload delivered",async()=>{
  const p=tool("submitLearningCard",{id,revision,lease,card});const r=await message(q,"rpc");assert.deepEqual(r.args.card,card);
  reply(r,{status:"ready",id,revision,localWriteVerified:false});
  assert.equal((await p).body.result.structuredContent.localWriteVerified,false);
 });
 await verify("unverified commit receipt rejected",async()=>{
  const p=tool("commitLearningCard",{id,revision,lease});const r=await message(q,"rpc");
  reply(r,{status:"committed",id,revision,localWriteVerified:false,resultHash:revision});
  checkErr(await p,"INVALID_DEVICE_REPLY");
 });
 await verify("valid correlated commit receipt transported only",async()=>{
  const p=tool("commitLearningCard",{id,revision,lease});const r=await message(q,"rpc");
  reply(r,{status:"committed",id,revision,localWriteVerified:true,resultHash:revision});
  assert.equal((await p).body.result.structuredContent.status,"committed");
 });
 await verify("concurrent model requests cannot collide",async()=>{
  const p=tool("claimLearningJob");const r=await message(q,"rpc");
  checkErr(await tool("claimLearningJob",{},chatgpt),"DEVICE_BUSY");
  reply(r,{status:"empty"});assert.equal((await p).body.result.structuredContent.status,"empty");
 });
 await verify("wrong provider reply ignored",async()=>{
  const p=tool("claimLearningJob");const r=await message(q,"rpc");
  ws.send(JSON.stringify({type:"reply",id:r.id,provider:"chatgpt",result:{status:"empty"}}));await wait(50);
  reply(r,{status:"empty"});assert.equal((await p).body.result.structuredContent.status,"empty");
 });
 await verify("disconnect during RPC fails closed",async()=>{
  const p=tool("claimLearningJob");await message(q,"rpc");ws.close();checkErr(await p,"DEVICE_DISCONNECTED");
  ws=null;assert.deepEqual(await names(),["getConnectionCapabilities","claimLearningJob","submitLearningCard","commitLearningCard","getLearningCardSchema"]);checkErr(await tool("claimLearningJob"),"DEVICE_NOT_READY");
 });
 await verify("disabled relay exposes only status and blocks learning RPC",async()=>{
  const m=new Miniflare({modules:true,scriptPath:"relay-worker.mjs",compatibilityDate:"2025-11-25",host:"127.0.0.1",port:0,bindings:{MOA_RELAY_ENABLED:"false",MOA_CLAUDE_KEY:claude,MOA_CHATGPT_KEY:chatgpt,MOA_DEVICE_KEY:device},durableObjects:{MOA_RELAY:{className:"MoaDeviceRelay",useSQLite:true}}});
  try{
    const u=await m.ready;
    const f=async(method,params)=>{const q=await fetch(new URL("/mcp",u),{method:"POST",headers:{"content-type":"application/json","x-api-key":claude},body:JSON.stringify({jsonrpc:"2.0",id:1,method,params})});return q.json()};
    assert.deepEqual((await f("tools/list",{})).result.tools.map(t=>t.name),["getConnectionCapabilities"]);
    assert.equal((await f("tools/call",{name:"claimLearningJob",arguments:{}})).result.structuredContent.code,"RELAY_DISABLED");
    assert.equal((await fetch(new URL("/device",u),{headers:{"x-api-key":device}})).status,503);
  }finally{await m.dispose()}
 });
 console.log(JSON.stringify({scope:"real local workerd HTTP and WebSocket; emulated device only, no Android, actual AI, storage write, or production deployment",pass:tests.length,total:tests.length,tests}));
}catch(e){console.error(e);process.exitCode=1}finally{if(ws)ws.terminate();await mf.dispose()}
