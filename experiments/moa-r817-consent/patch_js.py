from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
def replace(a,b):
 global s
 assert s.count(a)==1,('anchor',a[:90],s.count(a))
 s=s.replace(a,b,1)
a=s.index('let externalActionBusy815=false;'); b=s.index('function makeRelayPanel8()',a)
s=s[:a]+'''let externalActionBusy815=false,externalRequest817=null,externalNative817=null,externalSeen817=0,externalError817='';
function takeExternal817(){
 if(BG785||RELAY805||document.hidden)return null;
 const now=Date.now();
 if(externalRequest817&&externalRequest817.until<now){externalRequest817=null;externalActionBusy815=false;externalError817='승인 제어 연결 시간 초과 · 다시 시도';syncSettings785();}
 return {engine:readEngine7(localStorage).engine||'',request:externalRequest817};
}
function receiveExternal817(x){
 if(BG785||RELAY805||!x||typeof x.externalAuto815!=='boolean')return;
 externalNative817=x;externalSeen817=Date.now();
 if(externalRequest817&&x.ack===externalRequest817.id){externalRequest817=null;externalActionBusy815=false;externalError817='';}
 syncSettings785();
}
function requestExternal815(action){
 if(externalActionBusy815||!['approve','off'].includes(action))return;
 if(action==='approve'&&readEngine7(localStorage).engine!=='claude')return;
 externalActionBusy815=true;externalError817='';
 const id=uid();externalRequest817={id,action,until:Date.now()+15000};syncSettings785();
 setTimeout(()=>{if(externalRequest817?.id!==id)return;externalRequest817=null;externalActionBusy815=false;externalError817='승인 제어 연결 시간 초과 · 다시 시도';syncSettings785()},15100);
}
function externalStatusText817(){
 if(externalError817)return externalError817;
 if(externalActionBusy815)return '기기 승인 제어 요청 중';
 if(!externalNative817||Date.now()-externalSeen817>6000)return '기기 승인 제어 연결 확인 중';
 const x=externalNative817,c=x.controlCode817||'',r=x.externalCode815||'';
 if(x.dialog817)return '최초 범위 승인창 확인';
 if(!x.externalAuto815)return ({AUTORUN_CONSENT_CANCELLED:'승인 취소됨',AUTORUN_SCOPE_WRITE_FAILED:'승인 저장 실패',AUTORUN_DIALOG_FAILED:'승인창 실행 실패',AUTORUN_CONSENT_STALE:'승인 조건 변경 · 다시 시도',AUTORUN_CONTROL_FAILED:'기기 승인 제어 실패'})[c]||'최초 범위 승인 필요 · 자동학습 OFF';
 const labels={AUTORUN_MODE_PROBE_ONLY:'서버 연결 검증 모드 · 실제 학습용 pilot 미활성',AUTORUN_NOT_CONFIGURED:'서버 학습용 실행 설정 필요',AUTORUN_DAILY_CAP:'오늘 시범 사용량 한도 도달',AUTORUN_NOTHING_PENDING:'미생성 학습 대상 없음',AUTORUN_RUN_ENDED:'실행 종료 · 학습자료 저장 여부 별도 확인'};
 return '범위 승인 ON · '+(labels[r]||r||(x.externalRunning815?'기기 연결 실행 중':x.externalScheduled815?'Android 작업 예약됨':'실행 상태 확인 중'));
}
''' +s[b:]
replace("const body={engine815:readEngine7(localStorage).engine||'',enabled:", "const body={enabled:")
replace("const k=[body.engine815,body.enabled", "const k=[readEngine7(localStorage).engine,body.enabled")
replace("const on=bgNative785?.externalAuto815===true;q.pilotOn.disabled=externalActionBusy815||on||relay8Busy;q.pilotOff.disabled=externalActionBusy815;q.pilotStatus.textContent=bgNative785?.externalCode815?String(bgNative785.externalCode815)+(on?' · 승인 등록됨':' · 승인 OFF'):on?'승인 등록됨 · 실행 확인 대기':'최초 승인 필요 · 실행 미확인';", "const on=externalNative817?.externalAuto815===true;q.pilotOn.disabled=externalActionBusy815||on||relay8Busy||externalNative817?.dialog817===true;q.pilotOff.disabled=externalActionBusy815;q.pilotStatus.textContent=externalStatusText817();")
replace("window.MoaInline755={mount,update,event,", "window.MoaInline755={takeExternal817,receiveExternal817,mount,update,event,")
replace("panel.append(el('strong','외부 AI 연결 시험'),info,list,pick,start,stop,el('small','저장된 기기 인증키는 자동 재사용합니다. 승인한 사진 한 장만 전송하며 AI에서 직접 학습 요청이 필요합니다. 자동 실행·영상·무료 계정은 미검증 상태입니다.'));", "const manual=el('details');manual.append(el('summary','고급 · 수동 연결 시험 (자동학습과 별개)'),info,list,pick,start,stop,el('small','수동 시험 전용. 사진 한 장 승인 및 AI에서 직접 학습 요청이 필요합니다.'));panel.append(manual);")
p.write_text(s)
