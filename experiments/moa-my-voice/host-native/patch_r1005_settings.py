"""Deterministic R1003 host UI refactor. All existing engines/callbacks remain."""
from pathlib import Path
import sys
root=Path(sys.argv[1])
p=root/'MoaVoiceHostActivity.java'
c=p.read_text()
def rep(a,b):
 global c
 assert c.count(a)==1,(a[:140],c.count(a))
 c=c.replace(a,b)
start=c.index('  group("settings","녹음 설정");')
end=c.index('  group("localAdvanced","고급 설정 · 무료 기기 AI");',start)
c=c[:start]+'''  group("settings","녹음 설정");
  setupHint=new TextView(this);setupHint.setText("자동 전사·학습 상태 확인");section.addView(setupHint);
  settingRow("녹음 및 빠른 실행","앱 밖, 잠금화면, 위젯, 알림, 삼성 측면 버튼",()->goGroup("captureSettings1005"));
  settingRow("음성 인식 및 자동 수집","Whisper, 삼성 녹음 폴더, 충전 중 전사, 화자 등록",()->goGroup("recognitionSettings1005"));
  settingRow("AI 학습자료 생성","ChatGPT 자동 학습 동의, 연결·사용량, 기기 내 AI",()->goGroup("generationSettings1005"));
  settingRow("학습 화면 및 음성","글자 크기, 한글 표시, 페이지 이동, 영어 합성 음성",()->goGroup("learningSettings1005"));
  settingRow("문제 해결 및 관리","대기열, 실패 재시도, 자동 복구 및 개인정보",()->goGroup("troubleSettings1005"));
  group("captureSettings1005","녹음 및 빠른 실행");
  settingRow("앱 밖에서 빠른 녹음","빠른 설정 타일 및 홈 바로가기 등록",()->QuickRecord941Access.settings(this));
  settingRow("위젯·알림·잠금화면·삼성 제스처","빠른 녹음 위치와 알림 동작을 설정",()->QuickRecord943Controls.settings(this));
  QuickRecord943Controls.refresh(this);
  group("recognitionSettings1005","음성 인식 및 자동 수집");
  settingRow("음성 인식 모델","Whisper와 음성구간 감지 모델 설치·가져오기",()->goGroup("setupDetail"));
  settingRow("자동 수집 및 전사","삼성 생활 녹음 폴더 지정 및 충전 중 자동 전사",()->goGroup("auto"));
  settingRow("화자별 대화 분석","가족 녹음의 화자 후보를 기기 내에서 분리",()->VoiceDialogue937.settings(this));
  settingRow("본인 목소리 관리","화자 모델 및 본인 음성 등록·확인",()->goGroup("ownerSettings1005"));
  group("generationSettings1005","AI 학습자료 생성");
  settingRow("ChatGPT 자동 학습","자동 등록·새 요청의 ON/OFF. 기존 자료 유지",this::toggleGpt);
  settingRow("전체 발화 학습 범위","동의받은 전체 녹음 텍스트 자동 학습·기존 자료 검토",this::enableFullVoice);
  settingRow("ChatGPT 연결 및 모델","기존 연결 재사용·모델·사용량·연결 시험",()->goGroup("ai"));
  settingRow("기기 내 영어 AI","오프라인 모델 설치 및 자동 생성 상태",()->goGroup("localAdvanced"));
  group("learningSettings1005","학습 화면 및 음성");
  settingRow("읽기 화면","글자 크기, 한글 기본 표시, 이동 방식",()->voiceReading.readerOptions());
  settingRow("영어 재생 음성","기존 합성 음성 엔진과 화자·비교 듣기",()->neural().settings());
  group("troubleSettings1005","문제 해결 및 관리");
  settingRow("생성 대기열","현재 ChatGPT 처리 상태와 대기·실패 항목",this::gptStatus);
  settingRow("실패·미완료 자료 재시도","성공 자료 유지, 실패 요청만 재승인",this::retryVisible);
  settingRow("최근 녹음만 재처리","최근 녹음의 미완료 구간 확인",this::retryLatest935);
  settingRow("최근 응답 진단","실제 응답 오류와 전송 전 자동 복구 조건",()->new AlertDialog.Builder(this).setTitle("최근 응답 진단").setMessage(VoiceAi943Diag.describe(this)+"\\n전송 전 일시 오류는 자동 복구합니다.").setPositiveButton("확인",null).show());
  settingRow("자동 복구 설정","응답 미확인 요청의 별도 1회 허용·중복 사용량 안내",this::recoverySettings953);
  settingRow("개인정보 및 사용량","녹음 동의·기기 처리·기존 구독 범위",()->new AlertDialog.Builder(this).setTitle("개인정보 및 사용량 안내").setMessage(studyReadNotice).setPositiveButton("확인",null).show());
  settingRow("기존 고급 수동 기능","기존 분석·가져오기 등 호환 기능",()->goGroup("advanced"));
'''+c[end:]
rep('  button("화자별 대화 자동 분석 설정",()->VoiceDialogue937.settings(this));\n   button("본인 목소리 무료 모델 설치"', '  group("ownerSettings1005","본인 목소리 관리");\n   button("본인 목소리 무료 모델 설치"')
# Duplicated settings in the recording page now have their single canonical category.
start=c.index('button("ChatGPT 응답 오류 상세"')
end=c.index('\n  button("삼성 음성 녹음 가져오기"',start)
assert 'button("자동 복구 설정",this::recoverySettings953)' in c[start:end]
c=c[:start]+c[end:]
rep('  button("전체 발화 자동 학습 ON/OFF",this::toggleGpt);\n  button("ChatGPT 대기열 · 처리 상태",this::gptStatus);\n  plan=new HostPlan(this);','  plan=new HostPlan(this);')
rep('  section=null;button("녹음 · 학습 홈",()->goGroup("home"));button("기타 기능 · 고급 설정",()->goGroup("advanced"));button("기존 모아로 돌아가기",this::finish);','  section=null;button("녹음 · 학습 홈",()->goGroup("home"));button("기존 모아로 돌아가기",this::finish);')
rep(' private void group(String id,String title){',''' private void settingRow(String title,String desc,Runnable r){StudyUi1005.action(this,section,title,desc,r);}
 private static boolean settingsPage1005(String id){return Arrays.asList("settings","captureSettings1005","recognitionSettings1005","generationSettings1005","learningSettings1005","troubleSettings1005","ownerSettings1005","setupDetail","localAdvanced","auto","ai","aiAdvanced").contains(id);}
 static String settingsParent1005(String id){
  if("setupDetail".equals(id)||"ownerSettings1005".equals(id)||"auto".equals(id))return "recognitionSettings1005";
  if("aiAdvanced".equals(id))return "ai";
  if("ai".equals(id)||"localAdvanced".equals(id))return "generationSettings1005";
  return "settings";
 }
 private void group(String id,String title){''')
rep('  scroll.post(()->scroll.smoothScrollTo(0,0));','''  if("settings".equals(id)&&setupHint!=null)setupHint.setText("기기 내 자동 전사 "+(HostLocalJob.enabled(this)?"ON":"OFF")+" · ChatGPT 전체 자동 학습 "+(HostGptInbox.full(this)?"ON":"OFF")+"\\n필요한 설정 영역만 열어 변경하세요.");
  scroll.post(()->scroll.smoothScrollTo(0,0));''')
rep(' @Override public void onBackPressed(){if(voiceReading!=null){voiceReading.savePosition();voiceReading.resetPlayback();}finish();}',' @Override public void onBackPressed(){if(!quickAction&&settingsPage1005(activeGroup)&&!"settings".equals(activeGroup)){goGroup(settingsParent1005(activeGroup));return;}if(!quickAction&&"advanced".equals(activeGroup)){goGroup("troubleSettings1005");return;}if(voiceReading!=null){voiceReading.savePosition();voiceReading.resetPlayback();}finish();}')
start=c.index(' private void mainMenu(){')
end=c.index(' private void studyMenu(){',start)
c=c[:start]+''' private void mainMenu(){
  StudyUi1005.menu(this,"My Voice 메뉴","원하는 작업을 선택하세요.",new String[]{"녹음 홈","학습센터","녹음·생성 관리","설정","기존 모아로 돌아가기"},
   new String[]{"생활 녹음 시작 및 현재 녹음","전체 영어 학습자료, 실전 회화, 보관함","전사·발화 기록·미완료 요청","녹음 방식, AI, 읽기·음성, 복구","일기·사진·지도 등 기존 모아"},
   new Runnable[]{()->goGroup("record"),this::learningMenu1005,this::recordMenu1005,()->goGroup("settings"),this::finish});
 }
 private void learningMenu1005(){
  StudyUi1005.menu(this,"학습센터","기존 학습자료와 독립 학습을 연결합니다.",new String[]{"생활영어 학습","통합 내 학습 보관함","영어 개념·실전 훈련","학습 도구"},new String[]{"녹음별 본문 읽기 및 표현·문법","일기·녹음·저장 표현 및 교재","이미지·어휘·시제·문법 및 실전 회화","복습, 단어장, 기존 학습 기능"},new Runnable[]{()->openStudy(0),()->{if(voiceReading!=null)voiceReading.resetPlayback();StudyCenter973.open(this);},()->LivingEnglish977.open(this),this::studyMenu});
 }
 private void recordMenu1005(){
  StudyUi1005.menu(this,"녹음·생성 관리","저장 및 실패 자료는 보존합니다.",new String[]{"내 발화 기록","생성 대기열","실패 요청 확인","녹음·학습 홈"},new String[]{"전사 검토 및 학습자료 생성","현재 처리 상태","미완료 요청만 확인·재승인","기존 홈의 주요 기능"},new Runnable[]{()->goGroup("review"),this::gptStatus,this::retryVisible,()->goGroup("home")});
 }
'''+c[end:]
# Keep all deep original actions, render descriptions instead of unexplained green buttons.
deep={
"무료 영어 자동 생성 · 모델 설정":"약 2.5GB 기기 AI 모델 설치 및 자동 생성",
"영어 자동 생성 상태":"설치 여부와 마지막 처리 상태",
"무료 Whisper 모델 자동 설치 / 이어받기":"Whisper·Silero 다운로드, 중단 시 이어받기",
"다운로드한 모델 설치":"기존에 받은 모델 파일 선택",
"본인 목소리 무료 모델 설치":"약 28MB 화자 특징 추출 모델",
"선택한 내 목소리 등록 (3개 필요)":"선택한 본인 단독 녹음 한 건 등록",
"녹음 1~3개 선택해서 한 번에 등록":"여러 본인 단독 샘플을 함께 등록",
"마지막 목소리 등록 결과":"최근 실제 등록·분석 결과 조회",
"본인 목소리 등록 상태":"등록된 샘플 개수 확인",
"내 목소리 등록 정보 삭제":"음성 특징값만 삭제. 원본 녹음·학습자료 유지",
"최초 1회 계정 연결 및 설정":"연결·모델 선택·사용량 확인·시험",
"기존 사진·영상 ChatGPT 연결 사용":"기존 승인 연결 재사용",
"별도 계정 연결 (기존 고급 방식)":"기존 연결을 쓰지 않을 때만 사용",
"추가 과금 차단 설정 확인":"실제 계정에서 사용량·크레딧 상태 확인 후 저장",
"ChatGPT 사용량 설정 열기":"ChatGPT 계정 설정을 직접 확인",
"사용 가능 모델 선택":"현재 연결에서 사용 가능한 모델 조회",
"ChatGPT 연결 시험 (가상 문장)":"가상 문장으로 실제 응답 확인",
"승인 발화 영어 학습자료 생성":"검토·동의된 발화만 기존 엔진에 등록",
"AI 대기열 상태":"현재 작업 처리 상태 확인",
"실패 작업 다시 승인":"중복 사용량 가능성을 확인한 뒤 재요청",
"AI 자동 처리 일시 중지":"새 요청 중지. 전송 중 요청은 취소 보장 안 됨",
"삼성 생활 녹음 폴더 지정":"동의받은 생활 녹음 폴더만 지정",
"충전 중 자동 수집·전사 ON/OFF":"기기 내 자동 전사 사용 여부",
"자동 전사된 발화 검토":"기존 전사 결과 확인",
"자동 전사 · 내 목소리 후보만 검토":"본인 음성 후보만 확인. 화자 확정 아님"}
for name,desc in deep.items():
 needle='button("'+name+'",'
 rep(needle,'settingRow("'+name+'","'+desc+'",')
p.write_text(c)
print('R1005_SETTINGS_HIERARCHY_PATCH_PASS')
