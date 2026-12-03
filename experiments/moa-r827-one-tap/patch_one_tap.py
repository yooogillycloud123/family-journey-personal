from pathlib import Path
import sys, hashlib
p=Path(sys.argv[1]); source=p.read_text()
helper=Path(__file__).with_name("semi-launch827.js").read_text()
def rep(a,b):
 global source
 assert source.count(a)==1,("anchor",a[:180],source.count(a))
 source=source.replace(a,b,1)
rep("function chooseEngine7(value){\n", "function chooseEngine7(value){\n semiLaunch827?.cancel();\n")
rep("function setMode825(v){if", "function setMode825(v){semiLaunch827?.cancel();if")
rep("let externalActionBusy815=false,externalRequest817=null,externalNative817=null,externalSeen817=0,externalError817='';",
"let externalActionBusy815=false,externalRequest817=null,externalNative817=null,externalSeen817=0,externalError817='';\n"+helper+"""
const semiLaunch827=createSemiLaunch827({
 read:()=>({provider:readEngine7(localStorage).engine,mode:readMode825(),visible:!document.hidden,busy:externalActionBusy815,
 fresh:!!externalNative817&&Date.now()-externalSeen817<=6000,active:externalNative817?.externalSemi825===true,
 ready:externalNative817?.externalSemiReady825===true,dialog:externalNative817?.dialog817===true,ack:externalNative817?.ack}),
 send:action=>{requestExternal815(action);return externalRequest817?.action===action?externalRequest817.id:null}
});
""")
rep("externalError817='';}\n syncSettings785();\n}\nfunction requestExternal815(action){","externalError817='';}\n semiLaunch827.update();\n syncSettings785();\n}\nfunction requestExternal815(action){\n if(action==='off')semiLaunch827.cancel();")
rep("semiOpen=button('반자동 연결 승인',()=>requestExternal815('semi'))","semiOpen=button('반자동 연결 승인',()=>{if(readEngine7(localStorage).engine==='chatgpt'){if(!semiLaunch827.start()){externalError817='기존 연결 상태 확인 · 준비되면 학습 문구 복사 버튼을 눌러 주세요';syncSettings785()}}else requestExternal815('semi')})")
rep("q.semiOpen.hidden=readMode825()!=='semi';","q.semiOpen.hidden=readMode825()!=='semi';q.semiOpen.textContent=p7.engine==='chatgpt'?'반자동 학습 시작 · 문구 복사 및 ChatGPT 열기':'반자동 연결 승인';")
rep("q.semiOpen.disabled=externalActionBusy815||externalNative817?.externalSemi825===true;","q.semiOpen.disabled=externalActionBusy815||(externalNative817?.externalSemi825===true&&(p7.engine!=='chatgpt'||externalNative817?.externalSemiReady825!==true));")
rep("readMode825()==='semi'?'반자동 · 연결 승인 후 AI 채팅에서 일괄 요청'","readMode825()==='semi'?(p7.engine==='chatgpt'?'반자동 · 승인 후 문구 복사 및 채팅 열기 · 붙여넣고 전송 (MCP 쓰기 지원 계정만 자동 저장, 무료 계정 미검증)':'반자동 · 연결 승인 후 AI 채팅에서 일괄 요청')")
p.write_text(source)
print("R827_ONE_TAP_PATCH_APPLIED",hashlib.sha256(p.read_bytes()).hexdigest())
