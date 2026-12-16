package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.net.Uri;
import android.view.View;
import android.widget.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
import com.juhyeon.familyjourney.MoaVoiceImport;
import com.juhyeon.familyjourney.MyVoiceModel;
import com.juhyeon.familyjourney.MyVoicePcmDecoder;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
/** Dependency-free host candidate, local audio and editable drafts only. */
public final class MoaVoiceHostActivity extends Activity{
 private LinearLayout root,body,section,appShell,topNav,studyShell,studyModes,studyActions;private FrameLayout studyContent;private ScrollView studyDetail;private String activeGroup="record";private boolean studyBuilt,studyLoading;private long observedStudyStamp=-1;private String studyReadNotice="";private final Map<String,Button> oldStudy=new LinkedHashMap<>();private ScrollView scroll;private boolean quickAction;private String resultAll="",resultOwn="",displayedResult="";private boolean hasResult,showingOwn;private TextView reviewHint,setupHint;private final Map<String,LinearLayout> sections=new LinkedHashMap<>();private final Map<String,Button> sectionHeaders=new LinkedHashMap<>();private TextView state,notice;private EditText draft;private CheckBox approve;private volatile Uri selected;private HostPlan plan;private String selectedModel;private TextView cardView;private LinearLayout voiceReadingRoot;private VoiceReadingPanel voiceReading;private JSONArray cards=new JSONArray();private int cardIndex;private boolean reveal,showKorean,inlineReading=true,showVoiceDetails;private long gptSoloEpoch;private String gptDraftId="";private android.speech.tts.TextToSpeech tts;private boolean ttsReady;private android.speech.tts.Voice selectedEnglishVoice;private VoiceNeural911 neural;private TextView latestTranscript;private String lastPreviewKey="";private String previousSaved931="";private boolean awaitingSaved931;private long stopRequested931;private volatile boolean previewBusy;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();private volatile boolean busy;private final Handler h=new Handler(Looper.getMainLooper());
 private final Runnable tick=new Runnable(){public void run(){if(isDestroyed())return;SharedPreferences p=getSharedPreferences("myvoice_state",0);String st=p.getString("status","stopped");String label="recording".equals(st)?"녹음 중":"saving".equals(st)?"녹음 저장 중":"stopped".equals(st)?p.getString("last_result","녹음 대기"):"녹음 상태: "+st;state.setText(label+" · ChatGPT 자동 학습 "+(HostGptInbox.full(MoaVoiceHostActivity.this)?"ON":"OFF")+" · "+(HostAiJob.automaticAllowed(MoaVoiceHostActivity.this)?"연결 시험 완료":"연결 확인 필요")+"\n기본 녹음: "+(HostGptInbox.full(MoaVoiceHostActivity.this)?"전체 발화 자동 학습":"전체 자동 학습 동의 필요"));if(approve!=null){approve.setVisibility(HostGptInbox.full(MoaVoiceHostActivity.this)?View.GONE:View.VISIBLE);draft.setEnabled(!HostGptInbox.full(MoaVoiceHostActivity.this));}refreshLatestTranscript();if(studyBuilt&&"learn".equals(activeGroup)&&inlineReading&&!showVoiceDetails&&!busy&&!studyLoading&&!voiceReading.playbackActive()&&observedStudyStamp!=studyStamp())loadCards();h.postDelayed(this,2000);}};
 private interface Task{String run()throws Exception;}
 private void run(String label,Task job,boolean text){
  if(busy){msg("처리 중");return;}busy=true;notice.setText(label);
  worker.execute(()->{try{String s=job.run();h.post(()->{if(!isDestroyed()){if(text){gptDraftId="";goGroup("review");draft.setText(s);approve.setChecked(false);notice.setText(s.trim().isEmpty()?"검토 가능한 발화 없음 · 무음 또는 현재 등록과 일치하는 후보 없음 · 원본은 보존됩니다":"화자 미확인 · 본인 발화만 검토하세요");}else notice.setText(s);}});}catch(Exception|LinkageError e){h.post(()->{if(!isDestroyed()&&!isFinishing()){String message="실패: "+e.getClass().getSimpleName()+" · "+String.valueOf(e.getMessage());notice.setText(message);new AlertDialog.Builder(this).setTitle("처리 결과").setMessage(message).setPositiveButton("확인",null).show();}});}finally{busy=false;}});
 }
 private void msg(String s){notice.setText(s);Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 private int dp(float x){return Math.round(x*getResources().getDisplayMetrics().density);}
 private void settingRow1005(String title,String description,Runnable r){LearningUi1005.row(this,section==null?root:section,title,description,r);}
 private void button(String s,Runnable r){Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setMinHeight(dp(48));b.setTextSize(15);b.setPadding(dp(14),dp(10),dp(14),dp(10));
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff245645);bg.setCornerRadius(dp(12));b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x33ffffff),bg,null));b.setTextColor(0xffffffff);b.setOnClickListener(v->r.run());
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(4));(section==null?root:section).addView(b,lp);}
 private void group(String id,String title){
  Button head=new Button(this);head.setAllCaps(false);head.setText(title+"  ▸");head.setGravity(android.view.Gravity.CENTER_VERTICAL|android.view.Gravity.START);head.setMinHeight(dp(50));body.addView(head);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(8),0,dp(8),dp(8));body.addView(panel);panel.setVisibility(View.GONE);
  sections.put(id,panel);sectionHeaders.put(id,head);head.setTag(title);
  head.setOnClickListener(v->{if(studyBuilt&&"learn".equals(id)){openStudy(0);return;}boolean open=panel.getVisibility()!=View.VISIBLE;setGroup(id,open);if(open&&"learn".equals(id))loadCards();});section=panel;
 }
 private void setGroup(String id,boolean open){LinearLayout p=sections.get(id);Button b=sectionHeaders.get(id);if(p==null||b==null)return;p.setVisibility(open?View.VISIBLE:View.GONE);b.setText(b.getTag()+(open?"  ▾":"  ▸"));}
 private void goGroup(String id){activeGroup=id;if(studyBuilt){boolean learn="learn".equals(id);studyShell.setVisibility(learn?View.VISIBLE:View.GONE);scroll.setVisibility(learn?View.GONE:View.VISIBLE);updateNav();}
  boolean home="home".equals(id);
  if(!"learn".equals(id)&&voiceReading!=null){voiceReading.savePosition();voiceReading.resetPlayback();}
  for(String k:sections.keySet()){sectionHeaders.get(k).setVisibility(k.equals(id)||(home&&Arrays.asList("record","review","learn","settings").contains(k))?View.VISIBLE:View.GONE);setGroup(k,k.equals(id));}
  if("settings".equals(id)&&setupHint!=null)setupHint.setText("음성 인식: "+(MyVoiceModel.available(this)?"설치됨":"미설치")+" · 자동 전사: "+(HostLocalJob.enabled(this)?"ON":"OFF")+"\nChatGPT 자동 학습: "+(HostGptInbox.automatic(this)?"ON":"OFF"));
  scroll.post(()->scroll.smoothScrollTo(0,0));
 }
 private void refreshLatestTranscript(){
  if(latestTranscript==null||previewBusy||busy||quickAction||!"record".equals(activeGroup))return;
  String name=getSharedPreferences("myvoice_state",0).getString("last_saved_file","");if(awaitingSaved931){if(name.equals(previousSaved931)||name.isEmpty()){String label=SystemClock.elapsedRealtime()-stopRequested931>15000?"아직 새 파일 저장 확인 안 됨 · "+getSharedPreferences("myvoice_state",0).getString("last_result","상태 확인 중"):"새 녹음 파일 저장 중 · 저장 후 한국어 전사가 자동 표시됩니다.";latestTranscript.setText(label);return;}awaitingSaved931=false;lastPreviewKey="";}if(name.isEmpty())return;
  String state=HostLocalJob.prefs(this).getString("save_transcript_status","전사 대기");
  String key=name+":"+state+":"+studyStamp()+":"+HostGptInbox.full(this)+":"+HostAiJob.automaticAllowed(this);if(key.equals(lastPreviewKey))return;
  previewBusy=true;worker.execute(()->{try{JSONObject v=HostLocalJob.latestSavedDraft(this);String all=v.optString("all"),own=v.optString("own"),stage=HostGptInbox.pipelineState931(this,v.optString("id"));String display=v.has("all")?"최근 녹음 · "+stage+"\n\n"+all:"최근 녹음 · "+state+" · "+stage;h.post(()->{if(!isDestroyed()&&name.equals(getSharedPreferences("myvoice_state",0).getString("last_saved_file",""))&&!awaitingSaved931){if(!display.contentEquals(latestTranscript.getText()))latestTranscript.setText(display);if(v.has("all"))lastPreviewKey=key;}});}catch(Exception e){h.post(()->{if(!isDestroyed())latestTranscript.setText("최근 녹음 · 전사 결과 조회 실패");});}finally{previewBusy=false;}});
 }
 private void pickAnalyze(){
  run("녹음 목록 및 저장 상태 확인",()->{File[] f=HostLocalJob.recordings(this);String[] names=new String[f.length];for(int i=0;i<f.length;i++){File v=f[i];names[i]=new java.text.SimpleDateFormat("MM-dd HH:mm:ss",Locale.KOREA).format(new Date(v.lastModified()))+" · "+HostGptInbox.recordingState(this,HostLocalJob.recordingId(v));}
  h.post(()->{if(isDestroyed()||f.length==0)return;new AlertDialog.Builder(this).setTitle("학습할 녹음 개별 선택").setItems(names,(d,i)->analyzeFile(f[i])).setNegativeButton("닫기",null).show();});return f.length==0?"완료된 녹음 없음":HostGptInbox.recordingProgress(this);},false);
 }
 private void analyzeFile(File f){Uri chosen=Uri.fromFile(f);selected=chosen;gptDraftId="";
  run("기기 내 발화 확인 · 기존 전사 우선 재사용",()->{JSONObject v=HostLocalJob.result(this,chosen);String id=HostLocalJob.recordingId(f);h.post(()->{if(!isDestroyed()){gptDraftId=id;showAnalysis(v.optString("all"),v.optString("own"),v.optString("profileError"));}});if(HostGptInbox.full(this)){HostGptInbox.collectFull(this);if(HostAiJob.automaticAllowed(this))HostAiJob.schedule(this);return "전사 완료 · 전체 발화 자동 생성 등록";}return "전사 완료 · 영어 학습자료 생성 가능";},false);
 }
 private void openLatest(){String name=getSharedPreferences("myvoice_state",0).getString("last_saved_file","");if(!name.matches("[0-9]+_[a-f0-9-]+\\.wav")){msg("최근 녹음 없음");return;}File f=new File(getNoBackupFilesDir(),"myvoice_capture/"+name);if(f.isFile())analyzeFile(f);else msg("녹음 원본 없음");}
 private void showAnalysis(String all,String own,String error){
  showKorean=false;
  resultAll=all;resultOwn=own;hasResult=true;goGroup("review");
  setResultView(false);
 }
 private void setResultView(boolean own){
  showingOwn=own;displayedResult=own?resultOwn:resultAll;draft.setText(displayedResult);approve.setChecked(false);
  reviewHint.setText("전체 한국어 발화 · 학습용 텍스트");
 }
 private void switchResult(boolean own){
  if(!hasResult){msg("분석 결과를 먼저 선택하세요");return;}if(own==showingOwn)return;
  if(!draft.getText().toString().equals(displayedResult)){new AlertDialog.Builder(this).setMessage("편집한 초안이 있습니다. 저장 후 화면을 전환하거나 편집을 취소할 수 있습니다.").setNegativeButton("계속 편집",null).setPositiveButton("편집 취소 · 전환",(d,w)->setResultView(own)).show();}else setResultView(own);
 }
 private void openReviewed(){run("분석 완료 녹음 조회",()->{File[] fs=HostLocalJob.drafts(this);String[] labels=new String[fs.length];for(int i=0;i<fs.length;i++)labels[i]=new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(fs[i].lastModified()))+" · "+fs[i].getName().substring(0,8);h.post(()->{if(!isDestroyed()&&fs.length>0)new AlertDialog.Builder(this).setTitle("분석 완료 녹음").setItems(labels,(d,i)->run("분석 결과 읽는 중",()->{String all=HostLocalJob.draft(fs[i]),own=HostLocalJob.candidateDraft(this,fs[i]);h.post(()->{if(!isDestroyed()){gptDraftId=fs[i].getName().replace(".json","");showAnalysis(all,own,"");}});return "저장된 분석 결과";},false)).show();});return fs.length==0?"분석 완료 녹음 없음":"분석 완료 "+fs.length+"개";},false);}
 private void importStudy(){
  String korean=draft.getText().toString().trim();if(!approve.isChecked()||korean.isEmpty()){msg("먼저 본인 발화 및 개인정보 제거 확인을 체크하세요.");return;}
  EditText input=new EditText(this);input.setHint("ChatGPT에서 받은 JSON 배열 붙여넣기");input.setMinLines(5);
  new AlertDialog.Builder(this).setTitle("영어 학습자료 가져오기").setMessage("검토한 한국어 발화와 정확히 일치하는 자료만 저장합니다. 가져오기는 오프라인입니다.").setView(input).setNegativeButton("취소",null).setPositiveButton("검증 후 저장",(d,w)->{String raw=input.getText().toString();run("학습자료 검증 중",()->{int n=HostStudy.importReviewed(this,korean,raw);h.post(()->{if(!isDestroyed()){goGroup("learn");h.postDelayed(()->loadCards(),250);}});return n+"개 신규 저장 · 기존 중복 유지";},false);}).show();
 }
 private long studyStamp(){File f=HostStudy.file(this).getBaseFile(),g=HostGptInbox.file(this);return f.lastModified()^Long.rotateLeft(g.lastModified(),17)^f.length()^Long.rotateLeft(g.length(),31);}
 private void loadCards(){if(studyLoading||busy)return;studyLoading=true;run("학습자료 조회",()->{long stamp=studyStamp();JSONArray a=HostStudy.cards(this);ArrayList<VoicePassageSource.Passage> passages;try{passages=VoicePassageSource.load(this,a);}catch(Exception e){passages=new ArrayList<>();}final ArrayList<VoicePassageSource.Passage> ready=passages;h.post(()->{if(!isDestroyed()){String previous=cards.optJSONObject(cardIndex)==null?"":cards.optJSONObject(cardIndex).optString("korean");cards=a;observedStudyStamp=stamp;voiceReading.setSources(ready);cardIndex=0;for(int i=0;i<a.length();i++)if(!previous.isEmpty()&&previous.equals(a.optJSONObject(i).optString("korean"))){cardIndex=i;break;}reveal=false;showCard();studyLoading=false;}});return "저장된 학습자료 "+a.length()+"개";},false);h.postDelayed(()->studyLoading=false,15000);}

 private SharedPreferences recordingPrefs(){return getSharedPreferences("myvoice_recording_ui891",0);}
 private boolean soloMode(){return recordingPrefs().getBoolean("solo",false)&&HostGptInbox.automatic(this);}
 private void recordingMode(){new AlertDialog.Builder(this).setTitle("기본 녹음 방식 · 최초 설정")
  .setMessage("동의받은 생활 녹음만 시작하세요. 업무·통화 제외. 일반 녹음은 기기 안에 저장하고 검토 후 전송합니다. 본인 단독 자동 학습은 본인만 말하는 녹음에만 사용하며 한국어 텍스트를 ChatGPT로 보냅니다. 다른 화자나 불확실한 발화는 검토 대기로 남깁니다.")
  .setNegativeButton("닫기",null).setNeutralButton("일반 녹음",(d,w)->{recordingPrefs().edit().putBoolean("ack",true).putBoolean("solo",false).apply();msg("일반 녹음 설정 저장");})
  .setPositiveButton("본인 단독 자동 학습",(d,w)->{if(!HostGptInbox.automatic(this)){msg("먼저 ChatGPT 자동 학습을 켜세요.");return;}recordingPrefs().edit().putBoolean("ack",true).putBoolean("solo",true).apply();msg("본인 단독 자동 학습 설정 저장 · 혼합 녹음 전 일반 모드로 변경");}).show();}
 private void captureConsent(){
  if(MyVoiceRecorderService.isRecording()){msg("이미 녹음 중입니다");return;}
  if(recordingPrefs().getBoolean("ack",false)){startConfigured(false);return;}
  new AlertDialog.Builder(this).setTitle("최초 녹음 설정").setMessage("동의받은 생활 녹음만 시작하세요. 업무·통화는 제외합니다. 전체 자동 학습 동의 시 전사된 전체 텍스트를 자동 전송하며, 미동의 상태에서는 기기에만 저장합니다. 이 설정은 저장되어 다음부터 반복하지 않습니다.")
   .setNegativeButton("닫기",(d,w)->{if(quickAction)finish();}).setPositiveButton("동의 · 일반 녹음 시작",(d,w)->{recordingPrefs().edit().putBoolean("ack",true).putBoolean("solo",false).apply();startConfigured(false);}).show();
 }
 private void startConfigured(boolean solo){gptSoloEpoch=solo&&HostGptInbox.automatic(this)?HostGptInbox.prefs(this).getLong("since",0):0;startCapture();}
 private void stopConsent(){
  if(!MyVoiceRecorderService.isRecording()){msg("현재 녹음 중이 아닙니다");if(quickAction)finish();return;}
  previousSaved931=getSharedPreferences("myvoice_state",0).getString("last_saved_file","");awaitingSaved931=true;stopRequested931=SystemClock.elapsedRealtime();lastPreviewKey="";startService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.STOP));msg("녹음 종료 · 저장 중 (취소 아님)");finish();
 }
 private String selectedLabel(File f){return new java.text.SimpleDateFormat("MM-dd HH:mm:ss",Locale.KOREA).format(new Date(f.lastModified()))+" · "+String.format(Locale.KOREA,"%.1f초",Math.max(0,f.length()-44)/32000.0);}
 private void pickRecording(){File[] f=new File(getNoBackupFilesDir(),"myvoice_capture").listFiles((d,n)->n.endsWith(".wav"));if(f==null||f.length==0){msg("완료 녹음 없음");return;}Arrays.sort(f,(a,c)->Long.compare(c.lastModified(),a.lastModified()));String[] names=new String[f.length];for(int i=0;i<f.length;i++)names[i]=selectedLabel(f[i]);new AlertDialog.Builder(this).setTitle("모아 녹음 선택").setItems(names,(d,i)->{selected=Uri.fromFile(f[i]);msg("선택: "+names[i]);}).show();}
 private void selectedAnalysis(boolean ownerOnly){Uri u=selected;if(u==null){msg("먼저 모아 녹음 또는 삼성 음성 파일을 선택하세요");return;}run(ownerOnly?"내 목소리 후보 분석 중":"선택 녹음 즉시 분석 중",()->HostLocalJob.analyzeSelected(this,u,ownerOnly),true);}

 private String enrollmentReason(Throwable e){
  String code=String.valueOf(e.getMessage());
  switch(code){
   case "OWNER_DUPLICATE_SAMPLE":return "이미 등록한 녹음 · 다른 파일 선택";
   case "OWNER_INCONSISTENT_SAMPLE":return "기존 목소리와 유사도 기준 미달 · 조용한 곳에서 본인 단독 음성으로 재시도";
   case "OWNER_SAMPLE_2_TO_20_SECONDS":case "OWNER_SHORT_SAMPLE_REQUIRED":return "녹음 길이 2~20초 필요";
   case "OWNER_NO_SPEECH":return "음성이 감지되지 않음";
   case "OWNER_PROFILE_FULL":return "등록 3/3 완료";
   default:return "등록 실패: "+e.getClass().getSimpleName()+" · "+code;
  }
 }
 private void ownerReport(String report){
  getSharedPreferences("myvoice_owner_ui",0).edit().putString("last_report",report).apply();
  h.post(()->{if(!isDestroyed()&&!isFinishing())new AlertDialog.Builder(this).setTitle("본인 목소리 등록 결과").setMessage(report).setPositiveButton("확인",null).show();});
 }
 private String enrollFiles(Uri[] files)throws Exception{
  int count=HostOwnerVoice.count(this);StringBuilder out=new StringBuilder("기존 등록 "+count+"/3 유지\n");
  for(int i=0;i<files.length&&count<3;i++){
   if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("CANCELLED");
   final String stage="선택 "+(i+1)+"/"+files.length+" 분석 중 · 등록 "+count+"/3";
   h.post(()->{if(!isDestroyed())notice.setText(stage);});
   try{count=HostOwnerVoice.enroll(this,files[i]);out.append(i+1).append("번: 등록 성공 (").append(count).append("/3)\n");}
   catch(Exception|LinkageError e){out.append(i+1).append("번: ").append(enrollmentReason(e)).append('\n');}
  }
  String result="등록 "+count+"/3 · "+(count==3?"완료":"아래 결과에서 실패 원인 확인");
  out.append(result);ownerReport(out.toString());return result;
 }
 private void chooseOwnerSamples(){
  if(busy){msg("처리 중 · 현재 등록 결과를 확인하세요");return;}
  File[] f=new File(getNoBackupFilesDir(),"myvoice_capture").listFiles((d,n)->n.endsWith(".wav"));
  if(f==null){msg("완료 녹음 없음");return;}
  ArrayList<File> eligible=new ArrayList<>();
  for(File item:f){long size=item.length()-44;if(size>=64000&&size<=640000)eligible.add(item);}
  eligible.sort((a,b)->Long.compare(b.lastModified(),a.lastModified()));
  if(eligible.isEmpty()){msg("등록 가능한 2~20초 완료 녹음 없음");return;}
  String[] names=new String[eligible.size()];boolean[] chosen=new boolean[names.length];
  for(int i=0;i<names.length;i++){File item=eligible.get(i);names[i]=(i+1)+". "+new java.text.SimpleDateFormat("MM-dd HH:mm:ss",Locale.KOREA).format(new Date(item.lastModified()))+" · "+String.format(Locale.KOREA,"%.1f초",(item.length()-44)/32000.0);}
  AlertDialog d=new AlertDialog.Builder(this).setTitle("본인 단독 녹음 최대 3개 선택").setMultiChoiceItems(names,chosen,(dialog,i,v)->chosen[i]=v).setNegativeButton("취소",null).setPositiveButton("선택 등록",null).create();
  d.show();d.getButton(-1).setOnClickListener(v->{ArrayList<Uri> list=new ArrayList<>();for(int i=0;i<chosen.length;i++)if(chosen[i])list.add(Uri.fromFile(eligible.get(i)));if(list.isEmpty()||list.size()>3){Toast.makeText(this,"1~3개를 선택하세요",Toast.LENGTH_SHORT).show();return;}d.dismiss();new AlertDialog.Builder(this).setMessage("선택한 파일은 모두 본인만 말한 녹음인가요? 기존 등록은 유지하고 중복은 건너뜁니다.").setNegativeButton("취소",null).setPositiveButton("등록",(x,w)->run("선택 녹음 등록 중",()->enrollFiles(list.toArray(new Uri[0])),false)).show();});
 }
 @Override public void onCreate(Bundle b){super.onCreate(b);setTitle("My Voice · 생활 녹음 영어");
  appShell=new LinearLayout(this);appShell.setOrientation(1);appShell.setBackgroundColor(VoiceReaderSkin.PAPER);
  // Explicitly own the system-bar safe area, including enforced Android 15+ edge-to-edge.
  getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  if(android.os.Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
  getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
  appShell.setOnApplyWindowInsetsListener((v,insets)->{if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets safe=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());android.graphics.Insets ime=insets.getInsets(android.view.WindowInsets.Type.ime());v.setPadding(safe.left,safe.top,safe.right,Math.max(safe.bottom,ime.bottom));return android.view.WindowInsets.CONSUMED;}v.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());return insets.consumeSystemWindowInsets();});
  setContentView(appShell);appShell.requestApplyInsets();
  topNav=new LinearLayout(this);topNav.setGravity(android.view.Gravity.CENTER_VERTICAL);topNav.setPadding(dp(10),0,dp(10),0);topNav.setBackgroundColor(VoiceReaderSkin.WHITE);appShell.addView(topNav);
  scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(16),dp(12),dp(16),dp(20));scroll.addView(root);appShell.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  TextView title=new TextView(this);title.setText("My Voice · 생활 녹음");title.setTextSize(22);root.addView(title);
  TextView info=new TextView(this);info.setText("동의받은 생활 녹음만 수집. 업무·통화 제외. 음성은 기기 내부에서 처리. 전체 자동 학습 동의 시 전체 전사 텍스트만 ChatGPT로 전송. 별도 API 키 없음. 유료 크레딧 설정 확인 필수.");root.addView(info);
  state=new TextView(this);root.addView(state);notice=new TextView(this);root.addView(notice);
  body=root;group("record","녹음 및 파일 선택");button("녹음 시작",this::captureConsent);
  button("녹음 종료 · 저장",this::stopConsent);latestTranscript=new TextView(this);latestTranscript.setText("최근 녹음의 한국어 발화가 여기에 표시됩니다.");latestTranscript.setMaxLines(18);latestTranscript.setTextIsSelectable(true);section.addView(latestTranscript);button("최근 녹음 전체 발화 확인 · 학습자료 만들기",this::openLatest);
  button("최근 녹음 미완료 구간 다시 처리",this::retryLatest935);button("최근 녹음에 사진·영상 연결",()->VoiceContext943.recent(this));button("사진·영상으로 말하기",()->VoiceContext943.fromPhoto(this,null));settingRow1005("처리 상태·문제 해결","응답 오류, 실패 재처리와 자동 복구",()->goGroup("diagnostics1005"));
  button("삼성 음성 녹음 가져오기",()->startActivityForResult(MoaVoiceImport.picker(),41));
  button("모아 녹음 선택",this::pickRecording);
  group("settings","녹음 설정");
  QuickRecord943Controls.refresh(this);
  setupHint=new TextView(this);setupHint.setText("설정 상태 확인 중");section.addView(setupHint);
  settingRow1005("녹음 시작 방법","잠금화면 · 위젯 · 알림창 · 삼성 측면 버튼 · 빠른 설정 타일",()->QuickRecord943Controls.settings(this));
  settingRow1005("자동 학습 및 수집","자동 생성 ON/OFF, 전체 발화 동의, 외부 녹음 폴더와 전사",()->goGroup("automation1005"));
  settingRow1005("음성 인식 및 화자","Whisper 모델, 화자 분리와 본인 목소리 등록",()->goGroup("setupDetail"));
  settingRow1005("AI 모델 및 연결","기존 ChatGPT 구독 연결, 모델 선택, 무료 기기 AI",()->goGroup("ai"));
  settingRow1005("학습 화면 및 음성","글자 크기·표시 방식 및 영어 합성 음성",()->goGroup("studySettings1005"));
  settingRow1005("처리 상태 및 문제 해결","대기열, 실패 재처리, 자동 복구와 진단",()->goGroup("diagnostics1005"));
  settingRow1005("고급·기존 기능","기존 수동 분석·호환 기능. 평소에는 변경할 필요 없음",()->goGroup("advanced"));
  group("automation1005","자동 학습 및 수집");
  settingRow1005("자동 학습 켜기 / 끄기","새 녹음의 영어 학습자료 자동 생성 여부. 기존 저장자료는 유지",this::toggleGpt);
  settingRow1005("전체 발화 자동 학습 동의·범위","가족 등 동의받은 전체 발화의 전사 및 공유 범위를 확인",this::enableFullVoice);
  settingRow1005("삼성 녹음 폴더·충전 중 전사","외부 녹음 수집 폴더와 기기 내부 전사를 관리",()->goGroup("auto"));
  group("studySettings1005","학습 화면 및 음성");
  settingRow1005("읽기 화면 설정","한영 표시, 글자 크기와 읽기 화면 옵션",()->voiceReading.readerOptions());
  settingRow1005("영어 음성 선택","기존 음성 모델과 발화자를 비교하고 선택",()->neural().settings());
  group("diagnostics1005","처리 상태 및 문제 해결");
  settingRow1005("ChatGPT 처리 상태","대기열과 기존 연결 확인",this::gptStatus);
  settingRow1005("실패 요청 확인·재시도","이미 저장된 결과는 유지. 중복 사용량 가능성을 확인",this::retryVisible);
  settingRow1005("최근 녹음만 재처리","최근 녹음에서 실패한 구간만 다시 등록",this::retryLatest935);
  settingRow1005("자동 복구 설정","전송 전 자동 복구와 응답 미확인 요청의 선택적 재시도",this::recoverySettings953);
  settingRow1005("최근 응답 진단","마지막 ChatGPT 응답 오류의 상세 내용",()->new AlertDialog.Builder(this).setTitle("최근 응답 진단").setMessage(VoiceAi943Diag.describe(this)).setPositiveButton("확인",null).show());
  group("localAdvanced","고급 설정 · 무료 기기 AI");
  button("무료 영어 자동 생성 · 모델 설정",()->new AlertDialog.Builder(this).setTitle("기기 내부 영어 자동 생성").setMessage("최초 1회 무료 AI 모델 약 2.5GB를 다운로드합니다. 동의받은 녹음의 본인 목소리 후보로 충전 중 학습 카드를 자동 생성합니다. 외부 전송/유료 API 없이 처리하며 후보와 영어 내용은 검토가 필요합니다.").setNegativeButton("취소",null).setNeutralButton("자동 생성 끄기",(d,w)->{HostOfflineEnglish.prefs(this).edit().putBoolean("enabled",false).apply();HostOfflineEnglish.cancel();msg("영어 자동 생성 OFF · 기존 카드 유지");}).setPositiveButton("설치 · 자동 생성 ON",(d,w)->run("영어 모델 설치 · 검증 중",()->{HostOfflineEnglish.install(this);HostOfflineEnglish.load();if(!HostLocalJob.enabled(this))HostLocalJob.configure(this,true);HostOfflineEnglish.prefs(this).edit().putBoolean("enabled",true).commit();HostLocalJob.kick(this);return "영어 자동 생성 ON · 충전 중 순차 처리";},false)).show());
  button("영어 자동 생성 상태",()->msg((HostOfflineEnglish.enabled(this)?"ON":"OFF")+" · 모델 "+(HostOfflineEnglish.installed(this)?"설치됨":"미설치")+" · "+HostOfflineEnglish.prefs(this).getString("status","대기")));
  group("setupDetail","음성 인식 및 화자");
  settingRow1005("Whisper·Silero 인식 모델","음성에서 텍스트를 만드는 무료 기기 내 모델. 최초 설치 후 반복 설치 불필요",()->goGroup("speechModel1005"));
  settingRow1005("화자 분리·내 목소리 등록","여러 사람의 발화를 구분하고 본인 음성 후보를 찾는 설정",()->goGroup("speaker1005"));
  group("speechModel1005","음성 인식 모델");
  button("무료 Whisper 모델 자동 설치 / 이어받기",()->new AlertDialog.Builder(this).setMessage("공개 무료 Whisper 모델 약 190MB와 Silero 음성구간 감지 모델 약 0.9MB를 기기 내부에 다운로드합니다. 음성 전송이나 유료 API 호출은 없습니다. Wi-Fi 사용을 권장합니다.").setPositiveButton("다운로드 승인",(d,w)->run("모델 다운로드 및 SHA-256 검증 중",()->{MyVoiceModel.downloadVad(this);MyVoiceModel.download(this);return "Whisper + Silero 모델 설치 · SHA-256 검증 완료";},false)).setNegativeButton("취소",null).show());
  button("다운로드한 모델 설치",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),42));
  group("speaker1005","화자 분리 및 본인 목소리");
  button("화자별 대화 자동 분석 설정",()->VoiceDialogue937.settings(this));
   button("본인 목소리 무료 모델 설치",()->new AlertDialog.Builder(this).setMessage("공개 화자 임베딩 모델 약 28MB를 설치합니다. 목소리와 특징값은 기기 밖으로 보내지 않습니다.").setPositiveButton("설치",(d,w)->run("화자 모델 다운로드 · SHA-256 검증",()->{HostOwnerVoice.download(this);return "화자 모델 검증 완료";},false)).setNegativeButton("취소",null).show());
  button("선택한 내 목소리 등록 (3개 필요)",()->{Uri u=selected;if(u==null){msg("먼저 2~20초 본인 단독 녹음 선택");return;}new AlertDialog.Builder(this).setMessage("다른 사람이 말하지 않은 본인 단독 녹음 2~20초인지 확인하세요. 특징값은 기기 안에서 암호화합니다. 서로 다른 샘플 3개가 필요합니다.").setPositiveButton("본인 음성 등록",(d,w)->run("기기 내 화자 특징 추출",()->enrollFiles(new Uri[]{u}),false)).setNegativeButton("취소",null).show();});
  button("녹음 1~3개 선택해서 한 번에 등록",this::chooseOwnerSamples);
  button("마지막 목소리 등록 결과",()->new AlertDialog.Builder(this).setTitle("마지막 목소리 등록 결과").setMessage(getSharedPreferences("myvoice_owner_ui",0).getString("last_report","아직 기록된 등록 결과 없음")).setPositiveButton("확인",null).show());
  button("본인 목소리 등록 상태",()->run("등록 상태 확인",()->"등록 "+HostOwnerVoice.count(this)+"/3 · 후보 점수는 신원 확정이 아닙니다",false));
  button("내 목소리 등록 정보 삭제",()->new AlertDialog.Builder(this).setMessage("암호화된 본인 목소리 특징값만 삭제합니다. 기존 녹음과 학습자료는 유지됩니다.").setPositiveButton("삭제",(d,w)->run("본인 목소리 등록 삭제",()->{HostOwnerVoice.clear(this);h.post(()->{if(!isDestroyed()){hasResult=false;resultOwn="";resultAll="";displayedResult="";draft.setText("");approve.setChecked(false);}});return "등록 특징값 삭제 · 이전 본인 후보 표시 무효화 완료";},false)).setNegativeButton("취소",null).show());
  group("review","내 발화 기록");
  button("전체 발화 자동 학습 시작 · 기존 녹음 포함",this::enableFullVoice);button("미생성 기존 녹음 전체 생성",this::historicalReview);
  button("실패 요청 확인 · 다시 처리",this::retryVisible);
  button("녹음 개별 선택 · 영어 학습자료 만들기",this::pickAnalyze);
  button("한국어 전사 완료 기록 보기",this::openReviewed);
  
  button("ChatGPT 대기열 · 처리 상태",this::gptStatus);
  reviewHint=new TextView(this);reviewHint.setText("녹음 전체 발화 · 기존 전사 결과 재사용");section.addView(reviewHint);
  draft=new EditText(this);draft.setHint("내 한국어 발화 · 검토 초안");draft.setMinLines(5);
  approve=new CheckBox(this);approve.setText("동의받은 생활 발화 · 텍스트 공유 동의");section.addView(approve);
  draft.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int c){approve.setChecked(false);}public void afterTextChanged(android.text.Editable e){}});
  button("확인한 발화로 영어 학습자료 생성",this::approveGptText);section.addView(draft);
  button("기타 수동 기능",()->goGroup("manualReview"));
  group("manualReview","고급 수동 학습 기능");
  button("검토 초안 로컬 저장",()->{String t=draft.getText().toString();if(t.trim().isEmpty()){msg("초안 없음");return;}run("저장 중",()->{File dir=new File(getNoBackupFilesDir(),"myvoice_host_v1");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("DIR");android.util.AtomicFile a=new android.util.AtomicFile(new File(dir,"draft.txt"));FileOutputStream out=a.startWrite();try{out.write(t.getBytes(java.nio.charset.StandardCharsets.UTF_8));a.finishWrite(out);}catch(Exception e){a.failWrite(out);throw e;}return "로컬 저장 완료";},false);});
  button("학습자료 가져오기 (ChatGPT 응답 붙여넣기)",this::importStudy);
  button("검토한 텍스트 ChatGPT에 공유",()->{if(!approve.isChecked()){msg("본인 발화 및 개인정보 확인 필요");return;}String t=draft.getText().toString().trim();if(t.isEmpty()){msg("초안 없음");return;}if(t.length()>12000){msg("12,000자 이하로 나누세요");return;}startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,VoiceExpressionPrompt.SHARE+"\n"+t),"ChatGPT 선택"));});
  button("고급 분석 / 기존 수동 전사",()->goGroup("advancedReview"));
  button("발화 검토로 돌아가기",()->goGroup("review"));
  group("advancedReview","고급 분석 · 기존 기능");
  button("모아 녹음 선택",this::pickRecording);
  button("삼성 음성 녹음 가져오기",()->startActivityForResult(MoaVoiceImport.picker(),41));
  button("선택 녹음 지금 분석 (전체 발화)",()->selectedAnalysis(false));
  button("선택 녹음 내 목소리 후보만",()->selectedAnalysis(true));
  button("선택 녹음 한국어로 전사",()->{Uri u=selected;if(u==null){msg("먼저 녹음 선택");return;}run("기기 내부 음성 분석",()->transcribe(u),true);});
  button("발화 검토로 돌아가기",()->goGroup("review"));
  group("ai","ChatGPT 연동 · 공식 구독 사용량");
  plan=new HostPlan(this);
  TextView aiInfo=new TextView(this);aiInfo.setText("사진·영상 자동 학습에 연결한 기존 ChatGPT 엔진을 재사용합니다. 녹음 전송 동의와 기존 구독 한도 설정 확인 및 가상 발화 시험 후 자동 저장합니다. 추가 로그인이나 복사·붙여넣기는 필요하지 않습니다.");section.addView(aiInfo);
  settingRow1005("ChatGPT 계정 연결·모델 선택","기존 연결, 구독 사용량, 최초 가상 문장 시험",()->goGroup("aiAdvanced"));
  settingRow1005("무료 기기 AI","오프라인 영어 생성 모델 설치·활성화",()->goGroup("localAdvanced"));
  group("aiAdvanced","계정 연동 관리");
  button("기존 사진·영상 ChatGPT 연결 사용",()->run("기존 연결 확인",()->{plan.reuseGallery();selectedModel=plan.chosenModel();return "기존 계정 연결 확인 · "+(selectedModel.isEmpty()?"사용 가능 모델 선택 필요":selectedModel)+" · 사용량 확인 및 가상 문장 시험 필요";},false));
  button("별도 계정 연결 (기존 고급 방식)",()->new AlertDialog.Builder(this).setMessage("기존 사진·영상과 다른 별도 계정 경로입니다. 일반적으로 필요하지 않습니다.").setNegativeButton("취소",null).setPositiveButton("별도 연결",(d,w)->run("별도 공식 인증",()->plan.legacySignIn()?"구독 권한 확인":"구독 권한 미확인",false)).show());
  button("추가 과금 차단 설정 확인",()->new AlertDialog.Builder(this).setTitle("ChatGPT 사용량 보호").setMessage("ChatGPT 설정 → 사용량 → 앱 한도에서 현재 연결한 MOA 앱의 한도를 저장하고, 앱 크레딧 사용과 자동 충전을 끄세요. 계정 화면에서 실제 저장 상태를 확인해야 합니다. 이 앱은 설정값을 직접 조회할 수 없습니다. 이 연동은 기존 Work/Codex 포함 사용량을 공유합니다.").setPositiveButton("실제 설정 확인 완료",(d,w)->run("사용자 설정 확인 저장",()->{plan.confirm();return "설정 확인 저장 · 모델 선택 후 테스트 필요";},false)).setNegativeButton("취소",null).show());
  button("ChatGPT 사용량 설정 열기",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://chatgpt.com/"))));
  button("사용 가능 모델 선택",()->run("모델 확인",()->{JSONArray a=plan.models();String[] names=new String[a.length()],ids=new String[a.length()];for(int i=0;i<a.length();i++){names[i]=a.getJSONObject(i).getString("display_name");ids[i]=a.getJSONObject(i).getString("slug");}h.post(()->{if(!isDestroyed())new AlertDialog.Builder(this).setItems(names,(d,i)->{selectedModel=ids[i];plan.chooseModel(ids[i]);msg("선택: "+names[i]+" · 연결 시험 필요");}).show();});return "모델 "+a.length()+"개";},false));
  button("ChatGPT 연결 시험 (가상 문장)",()->new AlertDialog.Builder(this).setMessage("실제 가족 발화가 아닌 가상 문장 한 건만 사용합니다. 기존 구독 사용량을 소비합니다. 추가 과금 차단 설정을 실제 확인했을 때만 실행하세요.").setNegativeButton("취소",null).setPositiveButton("시험",(d,w)->run("공식 ChatGPT 응답 검증",()->{plan.probe();HostAiJob.schedule(this);return "ChatGPT 실제 응답 형식 통과 · 계정 한도는 사용자 확인 상태";},false)).show());
  button("승인 발화 영어 학습자료 생성",()->{if(!approve.isChecked()||selectedModel==null){msg("본인 발화 확인 및 모델 선택 필요");return;}String t=draft.getText().toString(),m=selectedModel;run("승인 작업 등록",()->{HostPlan.require(HostAiJob.automaticAllowed(this),"PLUS_COST_VERIFICATION_REQUIRED");String a=plan.account();HostPlan.require(plan.confirmed(a),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");HostStudy.enqueue(this,a,m,t);HostAiJob.schedule(this);String result=HostAiJob.runOne(this);return result+" · "+HostStudy.summary(this);},false);});
  button("AI 대기열 상태",()->run("대기열 확인",()->HostStudy.summary(this),false));
  button("실패 작업 다시 승인",()->new AlertDialog.Builder(this).setMessage("응답 미확인 작업은 이전 요청이 처리됐을 수 있습니다. 중복 사용량 가능성을 확인하고 재시도할까요?").setPositiveButton("재시도 승인",(d,w)->run("재등록",()->{HostPlan.require(HostAiJob.automaticAllowed(this),"PLUS_COST_VERIFICATION_REQUIRED");String a=plan.account();HostPlan.require(plan.confirmed(a),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");HostStudy.retry(this,a);HostAiJob.schedule(this);return HostStudy.summary(this);},false)).setNegativeButton("취소",null).show());
  button("AI 자동 처리 일시 중지",()->{plan.pause();HostAiJob.cancel(this);msg("새 AI 요청 중지 · 이미 전송된 요청은 취소 보장 안 됨");});
  group("learn","내가 쓰는 생활영어 · 복습");
  cardView=new TextView(this);cardView.setTextSize(17);section.addView(cardView);voiceReadingRoot=new LinearLayout(this);voiceReadingRoot.setOrientation(LinearLayout.VERTICAL);section.addView(voiceReadingRoot);voiceReading=new VoiceReadingPanel(this,voiceReadingRoot,new VoiceReadingPanel.Speak(){public boolean play(String text,String id){return playFrom(text,0,id);}public boolean playFrom(String text,int offset,String id){return neural().play(text,offset,id);}public void stop(){if(neural!=null)neural.stop();if(tts!=null)tts.stop();}public void choose(){neural().settings();}public void prepare(String text){neural().prepare(text);}public void prepareNearby(String text,java.util.List<String> nearby){neural().prepareNearby(text,nearby);}public void clearPrepared(){if(neural!=null)neural.clearPrepared();}public String status(){return neural==null?"":neural.status();}public String route959(){return neural().route959();}public void prepareAll(java.util.List<String> texts){neural().prepareAll(texts);}public void preparePractice(java.util.List<String> texts){neural().preparePractice(texts);}public boolean practiceReady(String text){return neural().practiceReady(text);}public boolean practicePlay(String text,String id,float speed){return neural().practicePlay(text,id,speed);}},i->cardIndex=i);voiceReading.setReloadAction(this::loadCards);
  button("학습자료 새로고침",this::loadCards);
  button("내 발화에서 학습자료 만들기",()->goGroup("review"));
  button("한영 함께 읽기 / 기존 회상 학습",()->{inlineReading=!inlineReading;showKorean=false;showCard();});
  button("한글 전체 보기 / 숨기기",()->{if(!inlineReading||showVoiceDetails){inlineReading=true;showVoiceDetails=false;showCard();}voiceReading.toggleAll();});
  button("내 단어장 · 모르는 단어 암기",()->voiceReading.wordbook());
  button("이전 녹음 / 표현",()->{if(inlineReading&&!showVoiceDetails)voiceReading.move(-1);else{cardIndex=Math.max(0,cardIndex-1);showCard();}});
  button("다음 녹음 / 표현",()->{if(inlineReading&&!showVoiceDetails)voiceReading.move(1);else{if(cardIndex+1<cards.length())cardIndex++;showCard();}});
  button("단어·표현 / 추가 학습 펼치기·숨기기",()->{inlineReading=true;showVoiceDetails=!showVoiceDetails;showCard();});
  button("영어 정답 보기 / 숨기기",()->{inlineReading=false;reveal=!reveal;showCard();});
  button("다음 복습 카드",()->{if(cards.length()>0){cardIndex=(cardIndex+1)%cards.length();inlineReading=false;reveal=false;showKorean=false;showVoiceDetails=false;showCard();}});
  button("미국식 영어 듣기",()->{voiceReading.resetPlayback();try{if(cards.length()>0)voiceReading.preview959(cards.getJSONObject(cardIndex).getString("spoken"));else msg("영어 학습 카드 없음");}catch(Exception e){msg("음성 재생 실패");}});
  button("기억함",()->review(true));button("어려움",()->review(false));
  tts=new android.speech.tts.TextToSpeech(this,code->{if(code==android.speech.tts.TextToSpeech.SUCCESS&&tts!=null){try{android.speech.tts.Voice best=null;java.util.Set<android.speech.tts.Voice> voices=tts.getVoices();if(voices!=null)for(android.speech.tts.Voice v:voices)if(Locale.US.equals(v.getLocale())&&!v.isNetworkConnectionRequired()&&(v.getFeatures()==null||!v.getFeatures().contains(android.speech.tts.TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED))&&(best==null||v.getQuality()>best.getQuality()))best=v;if(best!=null&&tts.setVoice(best)==android.speech.tts.TextToSpeech.SUCCESS){selectedEnglishVoice=best;String saved=getSharedPreferences("myvoice_voice909",0).getString("voice","");if(voices!=null)for(android.speech.tts.Voice v:voices)if(v.getName().equals(saved)&&offlineEnglish(v)&&tts.setVoice(v)==android.speech.tts.TextToSpeech.SUCCESS){selectedEnglishVoice=v;break;}ttsReady=true;tts.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener(){public void onStart(String id){}public void onDone(String id){voiceReading.done(id);}public void onError(String id){voiceReading.error(id);}public void onRangeStart(String id,int start,int end,int frame){voiceReading.range(id,start,end);}});}}catch(Exception ignored){}}});
  group("auto","자동 수집 · 충전 중 분석");
  button("삼성 생활 녹음 폴더 지정",()->new AlertDialog.Builder(this).setMessage("동의받은 생활 녹음 전용 폴더만 지정하세요. 업무·통화·다운로드 전체 폴더 제외. 신규 녹음은 충전 중 기기 내부에서만 인식합니다.").setPositiveButton("폴더 선택",(d,w)->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION),44)).setNegativeButton("취소",null).show());
  button("충전 중 자동 수집·전사 ON/OFF",()->{if(HostLocalJob.enabled(this)){try{HostLocalJob.configure(this,false);msg("자동 전사 OFF");}catch(Exception e){msg("종료 실패");}}else new AlertDialog.Builder(this).setMessage("동의받은 녹음만 기기 내부에서 자동 전사합니다. 화자 검토 전에는 AI에 전송하지 않습니다.").setPositiveButton("동의 · 켜기",(d,w)->run("자동 전사 설정",()->{HostLocalJob.configure(this,true);HostLocalJob.kick(this);return "자동 전사 ON";},false)).setNegativeButton("취소",null).show();});
  button("자동 전사된 발화 검토",()->run("검토 대기 조회",()->{File[] f=HostLocalJob.drafts(this);String[] names=new String[f.length];for(int i=0;i<f.length;i++)names[i]=new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(f[i].lastModified()))+" · "+f[i].getName().substring(0,10);h.post(()->{if(!isDestroyed()&&f.length>0)new AlertDialog.Builder(this).setItems(names,(d,i)->run("초안 로드",()->HostLocalJob.draft(f[i]),true)).show();});return "검토 대기 "+f.length+"개 · "+HostLocalJob.prefs(this).getString("last_error","");},false));
  button("자동 전사 · 내 목소리 후보만 검토",()->run("본인 발화 후보 조회",()->{File[] f=HostLocalJob.candidateDrafts(this);String[] names=new String[f.length];for(int i=0;i<f.length;i++)names[i]=new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(f[i].lastModified()))+" · "+f[i].getName().substring(0,10);h.post(()->{if(!isDestroyed()&&f.length>0)new AlertDialog.Builder(this).setItems(names,(d,i)->run("본인 발화 후보 로드",()->HostLocalJob.candidateDraft(this,f[i]),true)).show();});return "후보 검토 · "+f.length+"개 · 자동 신원 확정 아님";},false));
  group("advanced","고급·기존 기능");
  settingRow1005("수동 발화 분석","선택 녹음 분석, 내 목소리 후보 및 기존 전사",()->goGroup("advancedReview"));
  settingRow1005("수동 AI 자료 가져오기","초안 저장, 공유 및 기존 JSON 응답 가져오기",()->goGroup("manualReview"));
  settingRow1005("기존 녹음 방식","본인 단독 자동 학습 또는 일반 녹음",this::recordingMode);
  settingRow1005("기존 학습 기능","호환 학습 메뉴",this::legacyStudyMenu);
  settingRow1005("처리 상태 및 진단","문제 해결과 기존 재시도 설정",()->goGroup("diagnostics1005"));
  section=null;button("녹음 · 학습 홈",()->goGroup("home"));button("기존 모아로 돌아가기",this::finish);
  studyReadNotice=info.getText().toString();buildStudyShell();info.setVisibility(View.GONE);title.setVisibility(View.GONE);
  File saved=new File(getNoBackupFilesDir(),"myvoice_host_v1/draft.txt");if(saved.isFile())try(BufferedReader r=new BufferedReader(new FileReader(saved))){StringBuilder s=new StringBuilder();String line;while((line=r.readLine())!=null&&s.length()<500000)s.append(line).append('\n');draft.setText(s.toString());}catch(IOException ignored){}
  String mode=getIntent().getStringExtra("voice_section");if(mode==null)mode="record";quickAction="start".equals(mode)||"stop".equals(mode);topNav.setVisibility(quickAction?View.GONE:View.VISIBLE);goGroup("advanced".equals(mode)||sections.containsKey(mode)?mode:"record");if("learn".equals(mode))h.post(()->loadCards());if(VoiceDashboard959.valid(mode)){final String metric959=mode;h.post(()->VoiceDashboard959.open(this,metric959,voiceReading::preview959,voiceReading::stop959,()->neural().route959()));}worker.execute(()->{try{if(HostGptInbox.full(this)){if(!HostLocalJob.enabled(this))HostLocalJob.configure(this,true);HostGptInbox.collectFull(this);HostLocalJob.kick(this);}HostLocalJob.refreshConstraints(this);HostLocalJob.kickAfterSave(this);if(HostAiJob.automaticAllowed(this))HostAiJob.schedule(this);}catch(Exception e){HostAiJob.status(this,"SCHEDULE_FAILED");}});if("settings".equals(mode))h.post(()->run("초기 설정 상태 조회",()->{String status="Whisper: "+(MyVoiceModel.available(this)?"설치됨":"미설치")+"\n본인 목소리: "+HostOwnerVoice.count(this)+"/3\n자동 분석: "+(HostLocalJob.enabled(this)?"ON":"OFF")+"\n설치 및 등록이 완료되었다면 다시 설정할 필요 없습니다.";h.post(()->{if(!isDestroyed())setupHint.setText(status);});return "설정 상태 확인 완료";},false));if(!quickAction&&HostGptInbox.automatic(this)&&!HostGptInbox.fullConsent(this)&&!recordingPrefs().getBoolean("full_scope_prompted895",false)){recordingPrefs().edit().putBoolean("full_scope_prompted895",true).apply();h.post(()->enableFullVoice());}if("start".equals(mode))h.post(()->captureConsent());if("stop".equals(mode))h.post(()->stopConsent());
  h.post(tick);if(!HostAiJob.automaticAllowed(this))HostAiJob.cancel(this);else worker.execute(()->{try{HostAiJob.schedule(this);}catch(Exception ignored){}});
 }
 private Button compact(String label,Runnable r,boolean chosen){
  Button b=new Button(this);b.setAllCaps(false);b.setText(label);b.setTextSize(14);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setPadding(dp(5),dp(4),dp(5),dp(4));b.setTextColor(chosen?0xffffffff:0xff225442);
  android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(chosen?0xff225442:0xffe8eee8);bg.setCornerRadius(dp(10));b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22447755),bg,null));b.setOnClickListener(v->r.run());return b;
 }
 private void navButton(LinearLayout row,String label,Runnable r,boolean selected){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);row.addView(compact(label,r,selected),lp);}
 private void originalStudy(String key){Button b=oldStudy.get(key);if(b!=null)b.performClick();else msg("기존 기능 연결 확인 필요");}
 private void openStudy(int mode){inlineReading=mode!=2;showVoiceDetails=mode==1;showKorean=false;reveal=false;goGroup("learn");showCard();loadCards();}
 private void updateNav(){if(topNav==null)return;topNav.removeAllViews();
  VoiceReaderSkin.Symbol back=new VoiceReaderSkin.Symbol(this,"back","녹음 홈으로 돌아가기",this::onBackPressed);topNav.addView(back,new LinearLayout.LayoutParams(dp(48),dp(48)));
  TextView name=new TextView(this);name.setText("learn".equals(activeGroup)?"Life English":"My Voice");name.setTextColor(VoiceReaderSkin.INK);name.setTextSize(15);name.setTypeface(null,android.graphics.Typeface.BOLD);name.setGravity(android.view.Gravity.CENTER);topNav.addView(name,new LinearLayout.LayoutParams(0,dp(48),1));
  VoiceReaderSkin.Symbol menu=new VoiceReaderSkin.Symbol(this,"more","메뉴 및 설정",this::mainMenu);topNav.addView(menu,new LinearLayout.LayoutParams(dp(48),dp(48)));
 }
 private void mainMenu(){LearningUi1005.menu(this,"My Voice",new String[]{"녹음·학습","자료 생성·관리","설정·도움말"},new String[][]{
 {"0|녹음·학습 홈|녹음과 학습자료 요약","11|녹음 시작 화면|일반 녹음 시작·저장","8|생활영어 학습|기존 녹음 학습자료 읽기","12|내 학습 보관함|일기·녹음·저장한 표현","10|학습 도구|학습 방식과 단어·복습"},
 {"1|내 발화 기록|녹음 전사 확인·학습자료 생성","2|처리 상태|ChatGPT 대기열","3|실패 요청|실패 구간 확인 및 재시도"},
 {"4|녹음 설정|녹음 방법·자동 학습·모델·화자·음성","9|읽기 화면 설정|본문 표시 방식","5|고급·기존 기능|이전 수동 분석과 설정","7|개인정보 및 사용량|동의와 구독 사용량 안내","6|기존 모아로 돌아가기|일기·사진·영상 메인 화면"}
 },i->{switch(i){case 0:goGroup("home");break;case 1:goGroup("review");break;case 2:goGroup("review");gptStatus();break;case 3:goGroup("review");retryVisible();break;case 4:goGroup("settings");break;case 5:goGroup("advanced");break;case 6:finish();break;case 7:new AlertDialog.Builder(this).setTitle("개인정보 및 사용량 안내").setMessage(studyReadNotice).setPositiveButton("확인",null).show();break;case 8:openStudy(0);break;case 9:voiceReading.readerOptions();break;case 10:studyMenu();break;case 11:goGroup("record");break;case 12:if(voiceReading!=null)voiceReading.resetPlayback();StudyCenter973.open(this);break;}});}
 private void studyMenu(){String[] labels={"학습자료 새로고침","녹음별 학습자료 목록","저장 표현 개별 복습","내 단어장 · 모르는 단어 암기","내 발화에서 학습자료 만들기","기존 학습 버튼 전체 (호환 보기)"};new AlertDialog.Builder(this).setTitle("학습 도구").setItems(labels,(d,i)->{switch(i){case 0:loadCards();break;case 1:inlineReading=true;showVoiceDetails=false;showCard();voiceReading.openSourcePicker();break;case 2:inlineReading=true;showVoiceDetails=false;showCard();voiceReading.library();break;case 3:voiceReading.openWordbook();break;case 4:goGroup("review");break;case 5:legacyStudyMenu();break;}}).show();}
 private void legacyStudyMenu(){String[] labels=oldStudy.keySet().toArray(new String[0]);new AlertDialog.Builder(this).setTitle("기존 학습 기능").setItems(labels,(d,i)->originalStudy(labels[i])).setNegativeButton("닫기",null).show();}
 private void buildStudyShell(){
  LinearLayout old=sections.get("learn");for(int i=0;i<old.getChildCount();i++){View v=old.getChildAt(i);if(v instanceof Button)oldStudy.put(((Button)v).getText().toString(),(Button)v);}
  old.removeView(cardView);old.removeView(voiceReadingRoot);
  studyShell=new LinearLayout(this);studyShell.setOrientation(1);studyShell.setPadding(dp(12),dp(8),dp(12),dp(6));studyShell.setVisibility(View.GONE);
  appShell.addView(studyShell,new LinearLayout.LayoutParams(-1,0,1));studyModes=new LinearLayout(this);studyShell.addView(studyModes);studyModes.setVisibility(View.GONE);
  studyContent=new FrameLayout(this);studyShell.addView(studyContent,new LinearLayout.LayoutParams(-1,0,1));
  studyContent.addView(voiceReadingRoot,new FrameLayout.LayoutParams(-1,-1));
  studyDetail=new ScrollView(this);studyDetail.setFillViewport(true);studyDetail.addView(cardView,new ScrollView.LayoutParams(-1,-2));cardView.setPadding(dp(10),dp(12),dp(10),dp(12));cardView.setTextColor(0xff202a24);cardView.setTextSize(21);cardView.setLineSpacing(dp(4),1.15f);studyContent.addView(studyDetail,new FrameLayout.LayoutParams(-1,-1));
  studyActions=new LinearLayout(this);studyActions.setOrientation(1);studyShell.addView(studyActions);
  studyBuilt=true;updateNav();updateStudyActions();
 }
 private void updateStudyActions(){
  if(!studyBuilt)return;studyModes.removeAllViews();studyActions.removeAllViews();
  if(inlineReading&&!showVoiceDetails){voiceReading.setModeAction(this::modePicker);return;}
  LinearLayout modeBar=new LinearLayout(this);modeBar.setBackground(VoiceReaderSkin.panel(this,VoiceReaderSkin.WHITE,18,true));studyActions.addView(modeBar);
  VoiceReaderSkin.symbol(this,modeBar,"book","읽기",()->switchStudyMode(0));
  VoiceReaderSkin.symbol(this,modeBar,"mode","학습 방식 선택",this::modePicker);
  VoiceReaderSkin.symbol(this,modeBar,"more","학습 도구",this::studyMenu);
  LinearLayout controls=new LinearLayout(this);studyActions.addView(controls);
  if(inlineReading){
   navButton(controls,"‹ 이전 표현",()->moveDetail(-1),false);
   navButton(controls,"듣기",()->originalStudy("미국식 영어 듣기"),true);
   navButton(controls,showKorean?"한글 숨김":"한글 뜻",()->{showKorean=!showKorean;showCard();},false);
   navButton(controls,"다음 표현 ›",()->moveDetail(1),false);
  }else if(!reveal){navButton(controls,"영어 정답 보기",()->originalStudy("영어 정답 보기 / 숨기기"),true);navButton(controls,"다음 카드",()->originalStudy("다음 복습 카드"),false);}
  else{navButton(controls,"어려움",()->originalStudy("어려움"),false);navButton(controls,"듣기",()->originalStudy("미국식 영어 듣기"),false);navButton(controls,"기억함",()->originalStudy("기억함"),true);navButton(controls,"다음",()->originalStudy("다음 복습 카드"),false);}
 }
 private void switchStudyMode(int n){voiceReading.savePosition();inlineReading=n!=2;showVoiceDetails=n==1;reveal=false;showCard();}
 private void modePicker(){new AlertDialog.Builder(this).setTitle("학습 방식").setItems(new String[]{"읽기 · 본문","표현 · 문어체 및 질문","회상 · 영어 떠올리기","단어장","학습 도구","읽기 화면 설정"},(d,i)->{if(i<3)switchStudyMode(i);else if(i==3)voiceReading.openWordbook();else if(i==4)studyMenu();else voiceReading.readerOptions();}).show();}
 private void moveDetail(int delta){int next=voiceReading.adjacentCard(cardIndex,delta);if(next>=0){cardIndex=next;showCard();}else msg("이 녹음의 표현 끝");}
 private void showCard(){try{if(studyBuilt){updateStudyActions();if(!inlineReading||showVoiceDetails)studyDetail.post(()->studyDetail.scrollTo(0,0));}
  if(cards.length()==0){if(studyBuilt&&inlineReading&&!showVoiceDetails){studyDetail.setVisibility(View.GONE);voiceReadingRoot.setVisibility(View.VISIBLE);voiceReading.render(cards,0,false);}else{voiceReadingRoot.setVisibility(View.GONE);cardView.setVisibility(View.VISIBLE);if(studyBuilt)studyDetail.setVisibility(View.VISIBLE);cardView.setText("학습자료 없음");}return;}
  boolean list=inlineReading&&!showVoiceDetails;voiceReadingRoot.setVisibility(list?View.VISIBLE:View.GONE);cardView.setVisibility(list?View.GONE:View.VISIBLE);if(studyBuilt)studyDetail.setVisibility(list?View.GONE:View.VISIBLE);if(list){voiceReading.render(cards,cardIndex,showKorean);return;}voiceReading.resetPlayback();
  JSONObject c=cards.getJSONObject(cardIndex);
  String source=c.optBoolean("localCandidate")?"기기 AI · 본인 발화 후보 검토 필요":c.optString("provider","기존 학습자료");
  String ko=c.getString("korean");
  if(inlineReading){
   android.text.SpannableStringBuilder text=new android.text.SpannableStringBuilder();
   text.append(source+"\n\n");
   for(String key:showVoiceDetails?new String[]{"spoken","written"}:new String[]{"spoken"}){
    text.append("spoken".equals(key)?"미국식 생활영어\n":"읽기·문어체\n");
    text.append(c.getString(key)).append("\n");
    if(showKorean){int start=text.length();text.append(ko).append("\n");text.setSpan(new android.text.style.RelativeSizeSpan(.85f),start,text.length(),33);text.setSpan(new android.text.style.ForegroundColorSpan(0xff607b6c),start,text.length(),33);}
    text.append("\n");
   }
   if(showVoiceDetails||showKorean)text.append("내가 쓴 말의 단어·표현\n").append(c.getString("pattern")).append("\n\n");
   if(showVoiceDetails)for(String key:new String[]{"question","answer"}){text.append("question".equals(key)?"질문 연습\n":"예시 답변\n").append(c.getString(key)).append("\n");if(showKorean&&c.has(key+"Ko")){int start=text.length();text.append(c.getString(key+"Ko")).append("\n");text.setSpan(new android.text.style.RelativeSizeSpan(.85f),start,text.length(),33);text.setSpan(new android.text.style.ForegroundColorSpan(0xff607b6c),start,text.length(),33);}text.append("\n");}
   cardView.setText(text);return;
  }
  String text="회상 학습 · "+(cardIndex+1)+"/"+cards.length()+"\n["+source+"]\n\n"+ko;if(reveal)for(String k:new String[]{"spoken","written","pattern","question","answer"})text+="\n\n"+c.getString(k);else text+="\n\n먼저 영어로 말해 보세요.";cardView.setText(text);
 }catch(Exception e){cardView.setText("카드 읽기 실패");}}
 private void recoverySettings953(){String account=new HostPlan(this).readyAccount();boolean on=VoiceRecovery953.opted(this,account);new AlertDialog.Builder(this).setTitle("ChatGPT 자동 복구 · "+(on?"응답 미확인 1회 허용 ON":"응답 미확인 1회 허용 OFF")).setMessage("전송 전 일시 오류는 기본 자동 복구합니다. 서버 응답 미확인 건은 이미 처리됐을 수 있어 재요청하면 구독 사용량이 중복될 수 있습니다.\n\n별도 허용 시 현재 계정에서 자동 학습 동의가 유효한 기존·신규 미확인 구간만 2분 후 최대 1회 자동 재요청합니다. 성공 구간은 다시 요청하지 않습니다. 사용량 한도와 계정·동의 변경은 기존대로 보류합니다.").setNeutralButton("미확인 자동 재요청 끄기",(d,w)->{VoiceRecovery953.setOpted(this,account,false);msg("응답 미확인 자동 재요청 OFF · 안전 복구 유지");}).setNegativeButton("닫기",null).setPositiveButton("중복 사용량 가능성 동의 · 1회 허용",(d,w)->run("자동 복구 설정",()->{HostPlan.require(VoiceRecovery953.setOpted(this,account,true),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");HostAiJob.schedule(this);return "응답 미확인 구간 1회 자동 재요청 허용";},false)).show();}
 private void enableFullVoice(){if(HostGptInbox.full(this)){historicalReview();return;}new AlertDialog.Builder(this).setTitle("전체 발화 자동 학습 · 최초 1회").setMessage("기존과 앞으로의 동의받은 생활 녹음 전체를 기기에서 한국어로 전사하고, 전체 텍스트를 기존 ChatGPT 학습 연결로 자동 전송합니다. 다른 사람의 발화도 포함될 수 있으므로 녹음·전송 동의를 받은 생활 자료만 사용하세요. 업무·통화·민감정보는 제외하세요. 음성 원본은 기기에 보관합니다.").setNegativeButton("취소",null).setPositiveButton("동의 · 기존 및 신규 전체 자동 학습",(d,w)->run("전체 자동 학습 설정",()->{HostGptInbox.enableFull(this);if(!HostLocalJob.enabled(this))HostLocalJob.configure(this,true);HostLocalJob.refreshConstraints(this);int n=HostGptInbox.collectFull(this);HostLocalJob.kick(this);HostLocalJob.kickAfterSave(this);if(HostAiJob.automaticAllowed(this))HostAiJob.schedule(this);return "전체 자동 학습 ON · 기존 "+n+"건 등록 · "+HostGptInbox.recordingProgress(this);},false)).show();}
 private void toggleGpt(){if(!HostGptInbox.full(this)){enableFullVoice();return;}
  boolean on=HostGptInbox.automatic(this);
  new AlertDialog.Builder(this).setTitle(on?"ChatGPT 자동 등록 끄기":"ChatGPT 자동 등록 켜기").setMessage(on?"앞으로 자동 등록과 자동 요청을 중지합니다. 이미 저장한 자료 및 직접 선택한 요청은 유지됩니다. 전송 중 요청은 취소를 보장하지 않습니다.":"새 생활 녹음의 본인 발화 후보를 대기열에 자동 등록합니다. 본인 단독으로 전송 동의한 녹음은 조건 충족 시 자동 생성, 혼합 또는 미확인 발화는 검토 후 요청합니다. ChatGPT 공식 계정·사용량 확인과 실제 연결 시험 전에는 전송하지 않습니다.").setNegativeButton("취소",null).setPositiveButton(on?"끄기":"동의 · 켜기",(d,w)->run("자동 학습 설정",()->{HostGptInbox.configure(this,!on);if(on)recordingPrefs().edit().putBoolean("solo",false).apply();if(!on&&!HostLocalJob.enabled(this))HostLocalJob.configure(this,true);HostLocalJob.refreshConstraints(this);if(!on){HostLocalJob.kick(this);if(HostAiJob.automaticAllowed(this))HostAiJob.schedule(this);}return HostGptInbox.summary(this);},false)).show();
 }
 private void historicalReview(){if(HostGptInbox.full(this)){run("전체 녹음 자동 학습 등록",()->{int n=HostGptInbox.collectFull(this);if(!HostLocalJob.enabled(this))HostLocalJob.configure(this,true);HostLocalJob.kick(this);HostLocalJob.kickAfterSave(this);if(HostAiJob.automaticAllowed(this))HostAiJob.schedule(this);return "신규 전체 녹음 "+n+"건 등록 · "+HostGptInbox.recordingProgress(this);},false);return;}enableFullVoice();}
 private void legacyHistoricalReview(){
 run("기존 녹음 목록 확인 중",()->{HostGptInbox.enableHistory(this);int n=HostGptInbox.registerHistorical(this);if(!HostLocalJob.enabled(this))HostLocalJob.configure(this,true);HostLocalJob.refreshConstraints(this);HostLocalJob.kick(this);
 String[] ids=HostGptInbox.pending(this);ArrayList<String> keys=new ArrayList<>(),texts=new ArrayList<>();int oversized=0;
 for(String id:ids){String t=HostLocalJob.candidateDraft(this,HostGptInbox.draft(this,id)).trim();if(t.isEmpty())continue;if(t.length()>500000){oversized++;continue;}if(keys.size()>=30)break;keys.add(id);texts.add(t);}
 final int longCount=oversized;final String progress=HostGptInbox.recordingProgress(this);
 h.post(()->{if(isDestroyed())return;if(keys.isEmpty()){new AlertDialog.Builder(this).setTitle("기존 녹음 상태").setMessage(progress+"\n새 전사는 백그라운드에서 처리됩니다. 최대 입력 제한 초과 "+longCount+"건은 개별 검토가 필요합니다.").setPositiveButton("확인",null).show();return;}
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);ScrollView sc=new ScrollView(this);sc.addView(panel);TextView info=new TextView(this);info.setText(progress+"\n본인 발화 및 개인정보 제거를 확인한 녹음만 체크하세요. 한 번에 최대 30개. 긴 녹음은 자동 분할. 최대 입력 제한 초과 "+longCount+"건은 별도 검토.");panel.addView(info);
 ArrayList<CheckBox> checks=new ArrayList<>();for(int i=0;i<keys.size();i++){CheckBox cb=new CheckBox(this);cb.setText("녹음 "+(i+1)+" · 본인 발화 확인 · 공유 동의");panel.addView(cb);checks.add(cb);EditText tv=new EditText(this);tv.setText(texts.get(i));tv.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int b,int c){cb.setChecked(false);}public void afterTextChanged(android.text.Editable e){}});panel.addView(tv);}
 ArrayList<EditText> edits=new ArrayList<>();for(int i=0;i<panel.getChildCount();i++)if(panel.getChildAt(i) instanceof EditText)edits.add((EditText)panel.getChildAt(i));
 new AlertDialog.Builder(this).setTitle("기존 녹음 일괄 검토").setView(sc).setNegativeButton("취소",null).setPositiveButton("선택한 발화 생성",(d,w)->{ArrayList<Integer> selected=new ArrayList<>();ArrayList<String> approvedTexts=new ArrayList<>();for(int i=0;i<checks.size();i++)if(checks.get(i).isChecked()){selected.add(i);approvedTexts.add(edits.get(i).getText().toString());}if(selected.isEmpty()){msg("승인한 녹음 없음");return;}run("선택한 녹음 등록 중",()->{for(int k=0;k<selected.size();k++)HostGptInbox.approveText(this,keys.get(selected.get(k)),approvedTexts.get(k));if(HostAiJob.automaticAllowed(this)){HostAiJob.schedule(this);return "백그라운드 요청 등록 · "+HostGptInbox.summary(this);}return "승인 저장 · 계정 확인 필요";},false);}).show();});return "기존 "+n+"건 신규 검토 등록 · "+progress;},false);
 }
 private void retryLatest935(){
  run("최근 녹음 미완료 구간 조회",()->{String id=HostLocalJob.latestSavedDraft(this).optString("id");java.util.Set<String> jobs=HostGptInbox.failedRecordingJobs935(this,id);if(jobs.isEmpty())return "최근 녹음에 재시도할 실패 구간 없음";h.post(()->{if(isDestroyed())return;new AlertDialog.Builder(this).setTitle("최근 녹음 실패 구간 "+jobs.size()+"개").setMessage("이미 저장한 구간은 유지합니다. 응답 미확인 구간은 서버에서 이미 처리됐을 수 있어 다시 요청하면 구독 사용량이 중복될 수 있습니다. 이 녹음의 실패 구간만 재시도할까요?").setNegativeButton("취소",null).setPositiveButton("이 녹음만 재시도",(d,w)->run("미완료 구간 재등록",()->{HostPlan p=new HostPlan(this);HostPlan.require(HostAiJob.automaticAllowed(this),"PLUS_COST_VERIFICATION_REQUIRED");String account=p.account();HostPlan.require(p.verified(account),"PLAN_ACCOUNT_CHANGED");int n=HostStudy.retryRecording935(this,account,jobs);HostAiJob.schedule(this);return "재등록 "+n+"개 · 기존 전사 및 저장 자료 유지";},false)).show();});return "최근 녹음 미완료 "+jobs.size()+"개";},false);
 }
 private void retryVisible(){
 run("미완료 요청 조회",()->{String a=new HostPlan(this).readyAccount();String details=HostStudy.details(this,a);h.post(()->{if(isDestroyed())return;new AlertDialog.Builder(this).setTitle("실패·미완료 요청").setMessage(details+"\n응답 미확인 요청은 이미 처리됐을 수 있습니다. 재요청하면 구독 사용량이 중복될 수 있습니다.").setNegativeButton("닫기",null).setPositiveButton("현재 계정 재시도 승인",(d,w)->run("실패 작업 재등록",()->{HostPlan p=new HostPlan(this);HostPlan.require(HostAiJob.automaticAllowed(this),"PLUS_COST_VERIFICATION_REQUIRED");String account=p.account();HostPlan.require(p.verified(account),"PLAN_ACCOUNT_CHANGED");HostStudy.retry(this,account);HostAiJob.schedule(this);return "백그라운드 요청 등록 · "+HostGptInbox.summary(this);},false)).show();});return HostGptInbox.summary(this);},false);
 }
 private void gptStatus(){run("ChatGPT 대기열 확인",()->HostGptInbox.summary(this)+HostStudy.details(this,new HostPlan(this).readyAccount())+"\n최근 처리: "+HostGptInbox.prefs(this).getString("last_run889","대기")+(HostAiJob.automaticAllowed(this)?"\n연결 시험 기록 있음 · 실제 요청 시 현재 계정 재검증":"\n기존 ChatGPT 연결·사용량 설정·가상 문장 시험 확인 필요 · 전송 보류"),false);}
 private void approveGptText(){
  if(!HostGptInbox.full(this)&&!approve.isChecked()){msg("전체 자동 학습 동의 또는 텍스트 공유 동의가 필요합니다.");return;}
  String text=draft.getText().toString().trim(),id=gptDraftId;
  if(text.isEmpty()){msg("선택한 발화 없음");return;}
  run("승인 발화 영어 생성 요청",()->{if(HostGptInbox.full(this)&&id.matches("[a-f0-9]{64}"))HostGptInbox.collectFull(this);else HostGptInbox.approveSelectedFull(this,id,text);if(HostAiJob.automaticAllowed(this)){HostAiJob.schedule(this);return "승인 저장 · 백그라운드 생성 요청 등록 (학습자료 저장 전) · "+HostGptInbox.summary(this);}h.post(()->{if(!isDestroyed())goGroup("aiAdvanced");});return "아직 영어 생성 안 됨 · 기존 사진·영상 ChatGPT 연결 확인 및 최초 1회 사용량 설정 필요 · 승인 발화 대기열 보존";},false);
 }
 private void openGptInbox(){run("자동 등록 발화 조회",()->{String[] ids=HostGptInbox.pending(this);String[] labels=new String[ids.length];for(int i=0;i<ids.length;i++){File f=HostGptInbox.draft(this,ids[i]);String t=HostLocalJob.candidateDraft(this,f).replace('\n',' ');labels[i]=t.substring(0,Math.min(60,t.length()));}h.post(()->{if(!isDestroyed()&&ids.length>0)new AlertDialog.Builder(this).setTitle("ChatGPT 검토 대기").setItems(labels,(d,i)->run("발화 불러오기",()->{File f=HostGptInbox.draft(this,ids[i]);String all=HostLocalJob.draft(f),own=HostLocalJob.candidateDraft(this,f);h.post(()->{if(!isDestroyed()){gptDraftId=ids[i];showAnalysis(all,own,"");}});return "본인 발화 확인 후 학습자료 생성";},false)).show();});return "검토 대기 "+ids.length+"건";},false);}

 private void review(boolean ok){if(cards.length()==0)return;try{String ko=cards.getJSONObject(cardIndex).getString("korean");run("복습 저장",()->{HostStudy.review(this,ko,ok);JSONArray a=HostStudy.cards(this);h.post(()->{if(!isDestroyed()){cards=a;reveal=false;showVoiceDetails=false;for(int i=0;i<a.length();i++)if(a.optJSONObject(i).optLong("due")<=System.currentTimeMillis()){cardIndex=i;break;}showCard();}});return "복습 결과 저장";},false);}catch(Exception e){msg("복습 실패");}}
 private String transcribe(Uri u)throws Exception{return HostLocalJob.transcribe(this,u);}
 private void startCapture(){ArrayList<String> p=new ArrayList<>();if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)p.add(android.Manifest.permission.RECORD_AUDIO);if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)p.add(android.Manifest.permission.POST_NOTIFICATIONS);if(!p.isEmpty()){requestPermissions(p.toArray(new String[0]),43);return;}try{startForegroundService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.START).putExtra("consent",true).putExtra("gpt_solo_epoch",gptSoloEpoch));gptSoloEpoch=0;if(quickAction)finish();}catch(Exception e){msg("녹음 시작 실패 · "+e.getClass().getSimpleName());}}
 @Override public void onRequestPermissionsResult(int c,String[] p,int[] g){super.onRequestPermissionsResult(c,p,g);if(c==43){if(g.length==0)return;for(int v:g)if(v!=PackageManager.PERMISSION_GRANTED){msg("녹음 권한 거부");return;}startCapture();}}
 @Override protected void onActivityResult(int c,int r,Intent data){super.onActivityResult(c,r,data);if(r!=RESULT_OK||data==null||data.getData()==null)return;Uri u=data.getData();if(c==44){int flags=data.getFlags();run("생활 녹음 폴더 등록",()->{HostLocalJob.folder(this,u,flags);return "폴더 승인 저장";},false);return;}if(c==42)run("모델 SHA-256 검증 및 설치",()->{MyVoiceModel.install(this,u);return "모델 설치 완료";},false);if(c==41)new AlertDialog.Builder(this).setMessage("동의받은 생활 녹음만 가져올까요?").setPositiveButton("가져오기",(d,w)->run("음성파일 가져오기",()->{MoaVoiceImport.Result a=MoaVoiceImport.importAudio(this,u,true,1024L*1024*1024);selected=Uri.fromFile(a.file);HostLocalJob.kick(this);return a.duplicate?"동일 녹음 선택":"가져오기 완료";},false)).setNegativeButton("취소",null).show();}
 @Override public void onBackPressed(){
  String parent=null;
  switch(activeGroup==null?"":activeGroup){
   case "automation1005":case "studySettings1005":case "diagnostics1005":case "setupDetail":case "ai":case "advanced":parent="settings";break;
   case "speechModel1005":case "speaker1005":parent="setupDetail";break;
   case "auto":parent="automation1005";break;
   case "localAdvanced":case "aiAdvanced":parent="ai";break;
   case "manualReview":case "advancedReview":parent="review";break;
   case "settings":parent="home";break;
  }
  if(parent!=null&&!quickAction){goGroup(parent);return;}
  if(voiceReading!=null){voiceReading.savePosition();voiceReading.resetPlayback();}finish();
 }
 private boolean legacySpeak911(String text,String id){return ttsReady&&tts!=null&&selectedEnglishVoice!=null&&tts.setVoice(selectedEnglishVoice)==android.speech.tts.TextToSpeech.SUCCESS&&tts.speak(text,android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,id)==android.speech.tts.TextToSpeech.SUCCESS;}
 private VoiceNeural911 neural(){if(neural==null)neural=new VoiceNeural911(this,new VoiceNeural911.Listener(){public boolean fallback(String text,String id){return legacySpeak911(text,id);}public void range(String id,int start,int end){if(voiceReading!=null)voiceReading.range(id,start,end);}public void done(String id){if(voiceReading!=null)voiceReading.done(id);}public void error(String id){if(voiceReading!=null)voiceReading.error(id);}public void stopLegacy(){if(tts!=null)tts.stop();}public void chooseLegacy(){if(voiceReading!=null)voiceReading.resetPlayback();chooseEnglishVoice();}public void reset(){if(voiceReading!=null)voiceReading.resetPlayback();}});return neural;}
 private boolean offlineEnglish(android.speech.tts.Voice v){return v!=null&&Locale.US.equals(v.getLocale())&&!v.isNetworkConnectionRequired()&&(v.getFeatures()==null||!v.getFeatures().contains(android.speech.tts.TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED));}
 private void chooseEnglishVoice(){if(!ttsReady||tts==null){msg("영어 음성 준비 중");return;}java.util.ArrayList<android.speech.tts.Voice> list=new java.util.ArrayList<>();java.util.Set<android.speech.tts.Voice> voices=tts.getVoices();if(voices!=null)for(android.speech.tts.Voice v:voices)if(offlineEnglish(v))list.add(v);list.sort(java.util.Comparator.comparingInt(android.speech.tts.Voice::getQuality).reversed().thenComparing(android.speech.tts.Voice::getName));if(list.isEmpty()){msg("설치된 오프라인 미국 영어 음성이 없습니다.");return;}String[] names=new String[list.size()];int at=0;for(int i=0;i<list.size();i++){android.speech.tts.Voice v=list.get(i);names[i]=v.getName()+" · 품질 "+v.getQuality();if(v.equals(selectedEnglishVoice))at=i;}final int[] selected={at};android.speech.tts.Voice previous=selectedEnglishVoice;voiceReading.resetPlayback();AlertDialog dialog=new AlertDialog.Builder(this).setTitle("영어 음성 · 비교 듣기").setSingleChoiceItems(names,at,(d,i)->{selected[0]=i;tts.stop();tts.setVoice(list.get(i));tts.speak("Hey, how's it going? I've been thinking about what you said. I'll give you a call in a bit.",android.speech.tts.TextToSpeech.QUEUE_FLUSH,null,"voice909-sample");}).setPositiveButton("선택 저장",(d,i)->{tts.stop();selectedEnglishVoice=list.get(selected[0]);tts.setVoice(selectedEnglishVoice);getSharedPreferences("myvoice_voice909",0).edit().putString("voice",selectedEnglishVoice.getName()).apply();}).setNegativeButton("취소",(d,i)->{tts.stop();tts.setVoice(previous);}).create();dialog.setOnCancelListener(d->{tts.stop();tts.setVoice(previous);});dialog.show();}
 @Override protected void onDestroy(){if(voiceReading!=null)voiceReading.savePosition();h.removeCallbacks(tick);worker.shutdownNow();if(neural!=null)neural.close();if(tts!=null)tts.shutdown();super.onDestroy();}
}
