// Exact R825 Java session plus actual Worker HTTP/WebSocket runtime. No live provider or user media.
import {Miniflare} from "miniflare";
import WebSocket from "ws";
import assert from "node:assert/strict";
import {randomBytes,randomUUID,createHash} from "node:crypto";
import {spawn} from "node:child_process";
import {createInterface} from "node:readline";
import {deviceAccepts} from "./r791-contract.mjs";
const wait=ms=>new Promise(r=>setTimeout(r,ms));
async function until(pred,desc,ms=12000){for(let i=0;i<ms/20;i++){const x=pred();if(x)return x;await wait(20)}throw Error("timeout "+desc)}
const ids=["math","science","social","history","geography","korean"];
const fields={title:"fixture",explanation:"fixture",question:"fixture",answer:"fixture",activity:"fixture"};
const d={title:"fixture",question:"fixture",answer:"fixture",link:"fixture"};
const card={summary:"fixture",en:"fixture",ko:"fixture",story:"fixture",storyKo:"fixture",
words:Array.from({length:3},()=>({en:"word",ko:"단어",example:"fixture",exampleKo:"예제"})),
quiz:Array.from({length:2},()=>({question:"fixture",questionKo:"예제",choices:["a","b","c"],choicesKo:["가","나","다"],answer:0})),
dialogue:Array.from({length:4},()=>({question:"fixture",questionKo:"예제",answer:"fixture",answerKo:"예제",pattern:"fixture",alternatives:[{en:"fixture",ko:"예제"}]})),
subjects:ids.map(id=>({id,...fields,confidence:"needs_verification",en:fields,discovery:Array.from({length:3},()=>({topic:id,...d,confidence:"needs_verification",en:d}))}))};
assert.ok(deviceAccepts(card),"synthetic fixture passes exact schema only");
const fakeToken="sk-ant-oat01-"+"f".repeat(40);
const results=[];
async function scenario(mode,provider,count){
 const keys={claude:randomBytes(32).toString("hex"),chatgpt:randomBytes(32).toString("hex"),device:randomBytes(32).toString("hex")};
 let fired=null,fireCount=0,releaseFire;const fireGate=new Promise(r=>releaseFire=r);
 const mf=new Miniflare({modules:true,scriptPath:"relay-worker.mjs",compatibilityDate:"2025-11-25",host:"127.0.0.1",port:0,
 bindings:{MOA_RELAY_ENABLED:"true",MOA_CLAUDE_KEY:keys.claude,MOA_CHATGPT_KEY:keys.chatgpt,MOA_DEVICE_KEY_SHA256:createHash("sha256").update(keys.device).digest("hex"),
 MOA_CLAUDE_AUTORUN_MODE:"pilot",MOA_CLAUDE_ROUTINE_ID:"trig_01CROSSWIRETESTONLY",MOA_CLAUDE_ROUTINE_TOKEN:fakeToken,MOA_CLAUDE_AUTORUN_CARDS_PER_RUN:String(count),MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY:"1"},
 durableObjects:{MOA_RELAY:{className:"MoaDeviceRelay",useSQLite:true}},
 outboundService:async req=>{
   assert.equal(new URL(req.url).hostname,"api.anthropic.com");
   fireCount++;fired=JSON.parse(JSON.parse(await req.text()).text);
   await fireGate;
   return new Response(JSON.stringify({type:"routine_fire",claude_code_session_id:"session_CROSSWIRE"}),{status:200});
 }});
 let child,ws;
 const wire=[],statuses=[],fromNative=[];
 try{
  const base=await mf.ready;
  const tool=async(name,args={},p=provider)=>{
   const r=await fetch(new URL("/mcp",base),{method:"POST",headers:{"content-type":"application/json","x-api-key":keys[p]},body:JSON.stringify({jsonrpc:"2.0",id:randomUUID(),method:"tools/call",params:{name,arguments:args}}),signal:AbortSignal.timeout(25000)});
   const json=await r.json();assert.ok(json.result?.structuredContent,JSON.stringify(json).slice(0,500));return json.result.structuredContent;
  };
  child=spawn("java",["-cp",process.env.MOA_JAVA_CP,"com.juhyeon.familyjournea.ai.NativeWireFixture",mode,provider,String(count)],{stdio:["pipe","pipe","pipe"]});
  child.stdin.on("error",()=>{});
  const exited=new Promise(resolve=>child.once("exit",(code)=>resolve(code)));
  createInterface({input:child.stderr}).on("line",x=>{statuses.push(x);console.log(mode,provider,x)});
  ws=new WebSocket(new URL("/device",base).href.replace(/^http/,"ws"),{headers:{"x-api-key":keys.device}});
  ws.on("message",b=>{let s=b.toString();wire.push(JSON.parse(s));if(!child.stdin.destroyed)child.stdin.write(s+"\n")});
  createInterface({input:child.stdout}).on("line",s=>{fromNative.push(JSON.parse(s));if(ws.readyState===WebSocket.OPEN)ws.send(s)});
  await new Promise((res,rej)=>{ws.once("open",res);ws.once("error",rej)});
  let first,runId;
  if(mode==="auto"){
   const f=await until(()=>fired,"fire reservation");
   runId=f.runId;assert.equal(f.cardsPerRun,count);
   await until(()=>wire.find(m=>m.code==="AUTORUN_FIRING"&&m.runId===runId),"pre-fire runId delivered");
   assert.equal((await tool("beginAutorunRun",{runId})).status,"ok");
   // Exercise fast claim while the provider fire HTTP response is still pending.
   first=await tool("claimLearningJob",{runId});assert.equal(first.status,"leased",JSON.stringify(first));
   releaseFire();
   await until(()=>wire.find(m=>m.code==="AUTORUN_FIRED"),"fire ACK");
  }else{
   await until(()=>wire.find(m=>m.code==="SEMI_WINDOW_OPEN"),"explicit native window ACK");
   assert.equal(fireCount,0);
   const bad=await tool("claimLearningJob",{},provider==="claude"?"chatgpt":"claude");
   assert.equal(bad.status,"error");
  }
  const jobIds=new Set();
  for(let i=0;i<count;i++){
   const c=i===0&&first?first:await tool("claimLearningJob",mode==="auto"?{runId}:{});
   assert.equal(c.status,"leased",JSON.stringify(c).slice(0,500));assert.ok(!jobIds.has(c.id));jobIds.add(c.id);
   const job={id:c.id,revision:c.revision,lease:c.lease};
   if(i===0){const wrong=await tool("submitLearningCard",{...job,lease:randomUUID(),card});assert.equal(wrong.status,"error")}
   assert.equal((await tool("submitLearningCard",{...job,card})).status,"ready");
   const k=await tool("commitLearningCard",job);assert.deepEqual([k.status,k.localWriteVerified,k.resultHash],["committed",true,"c".repeat(64)]);
   if(i===0){const dupe=await tool("commitLearningCard",job);assert.equal(dupe.status,"error")}
  }
  if(mode==="auto"){
   assert.equal((await tool("claimLearningJob",{runId})).code,"AUTORUN_RUN_CARD_LIMIT");
   assert.equal((await tool("endAutorunRun",{runId,outcome:"batch_done"})).status,"ok");
   const st=(await tool("getAutorunStatus")).autorun;assert.equal(st.run.cardsCommitted,count);assert.equal(st.attemptsToday,1);
   assert.equal(fireCount,1);
  }else{
   if(count<5)assert.equal((await tool("claimLearningJob",{})).status,"empty");
   await until(()=>wire.find(m=>m.code==="SEMI_WINDOW_CLOSED"),"window closure");
   const st=(await tool("getAutorunStatus",{},"claude")).semiWindow;assert.equal(st.committed,count);assert.equal(st.open,false);assert.equal(fireCount,0);
  }
  await until(()=>statuses.includes("NATIVE_FIXTURE_COMMITS "+count),"native committed count");
  assert.equal(await exited,0);
  results.push({mode,provider,count,pass:true,actualNativeSession:true,actualWorkerd:true,simulatedProviderAndStorage:true});
  console.log("CROSS_WIRE_PASS",mode,provider,count);
 }finally{releaseFire();if(ws?.readyState===WebSocket.OPEN)ws.close();if(child?.exitCode===null)child.kill();await mf.dispose()}
}
await scenario("auto","claude",3);
await scenario("auto","claude",5);
await scenario("semi","claude",3);
await scenario("semi","chatgpt",5);
console.log("R825_NATIVE_WORKERD_CROSS_INTEGRATION_PASS",JSON.stringify(results));
