from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
def rep(a,b):
 global s
 assert s.count(a)==1,('anchor',a[:100],s.count(a))
 s=s.replace(a,b,1)
rep("!['approve','off'].includes(action)","!['approve','off','retry'].includes(action)")
rep("if(action==='approve'&&readEngine7(localStorage).engine!=='claude')return;","if((action==='approve'||action==='retry')&&readEngine7(localStorage).engine!=='claude')return;\n if(action==='retry'&&externalNative817?.externalAuto815!==true){externalError817='최초 범위 승인을 먼저 해 주세요';syncSettings785();return;}")
rep("button('지금 학습 시작 · 보류 작업 재확인',()=>{if(!prefs.auto){if(!setAuto783(true))return}retryAll783();void refresh787(true)})","button('지금 학습 시작 · 보류 작업 재확인',()=>{if(readEngine7(localStorage).engine==='claude'){requestExternal815('retry');return}if(!prefs.auto){if(!setAuto783(true))return}retryAll783();void refresh787(true)})")
rep("return '범위 승인 ON · '+(labels[r]||r||(x.externalRunning815?'기기 연결 실행 중':x.externalScheduled815?'Android 작업 예약됨':'실행 상태 확인 중'));","const at=x.externalAt819?new Date(x.externalAt819).toLocaleTimeString('ko-KR'):'';const ctl=['AUTORUN_OTHER_WORKER_BUSY','AUTORUN_CONSTRAINT_WAIT','AUTORUN_LOCAL_PREPARE_FAILED','AUTORUN_ALREADY_ACTIVE','LOCAL_WORKER_START_FAILED'].includes(c)?' · 제어 '+c:'';\n return '범위 승인 ON · '+(labels[r]||r||(x.externalRunning815?'기기 연결 실행 중':x.externalScheduled815?'Android 작업 예약됨':'실행 상태 확인 중'))+' · '+(x.externalRunning815?'실행 중':x.externalScheduled815?'재예약':'연결 대기')+(at?' · '+at:'')+(Number.isInteger(x.externalPending819)?' · 전송 대상 '+x.externalPending819:'')+(x.externalServer819?' · 최근 신호 '+x.externalServer819:'')+(x.externalError819?' · 최근 오류 '+x.externalError819:'')+ctl;")
rep("기존 Sol은 안드로이드 예약 작업을 사용합니다. 외부 AI는 현재 선택 사진 직접 승인 시험 단계입니다.","Sol은 기존 예약 작업을 사용합니다. Claude는 범위 승인 후 별도 예약 작업을 사용하며, 지금 학습 시작은 Claude 기기 연결을 즉시 요청합니다.")
p.write_text(s)
