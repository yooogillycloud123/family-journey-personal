package com.juhyeon.familyjourney

import android.app.*
import android.os.*
import android.content.*
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.tts.TextToSpeech
import android.widget.*
import android.util.AtomicFile
import android.view.View
import kotlinx.coroutines.*
import org.json.*
import java.io.File
import java.util.Locale

/** Internal QA surface for the future native MOA entry point, not a production release. */
class MyVoiceActivity: Activity() {
 private val scope=CoroutineScope(SupervisorJob()+Dispatchers.Main)
 private lateinit var status:TextView
 private lateinit var editor:EditText
 private lateinit var result:TextView
 private lateinit var model:Spinner
 private lateinit var self:CheckBox
 private lateinit var download:CheckBox
 private lateinit var plan:MyVoicePlan
 private lateinit var layout:LinearLayout
 private var models=emptyList<Pair<String,String>>()
 private var busy=false
 private var selected:Uri?=null
 private var tts:TextToSpeech?=null
 private var ttsReady=false
 private var cards=JSONArray()
 private var shown=0
 private var revealed=false
 private var lastCardSignature=""
 private val h=Handler(Looper.getMainLooper())
 private val tick=object:Runnable { override fun run(){
   if(!busy){val state=getSharedPreferences("myvoice_state",0).getString("status","stopped");val err=getSharedPreferences("myvoice_batch_errors",0).getString("last","");status.text="녹음: "+state+" · 전사 초안 "+MyVoiceBatchService.drafts(this@MyVoiceActivity).size+"개 · "+runCatching{MyVoiceStudy.summary(this@MyVoiceActivity)}.getOrDefault("저장소 오류")+(if(err.isNullOrBlank())"" else " · 최근 오류: "+err);reloadCards()}
   h.postDelayed(this,2000)
 }}
 override fun onCreate(s:Bundle?){
   super.onCreate(s);plan=MyVoicePlan(this)
   val scroll=ScrollView(this);layout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(24,24,24,24)};scroll.addView(layout);setContentView(scroll)
   title="MOA My Voice 내부 검증";status=TextView(this);layout.addView(status)
   val note=TextView(this);note.text="동의받은 생활 대화만 녹음. 민원·업무·통화 제외. 음성은 기기 내부 처리. 별도 API 키나 구매 없음. ChatGPT 설정에서 크레딧 사용 제한을 확인해야 함.";layout.addView(note)
   button("녹음 시작"){AlertDialog.Builder(this).setTitle("생활 녹음 동의").setMessage("녹음 대상 모두의 동의를 확인했나요?").setPositiveButton("동의 확인 · 시작"){_,_->startRecord()}.setNegativeButton("취소",null).show()}
   button("녹음 중지"){startService(Intent(this,MyVoiceRecorderService::class.java).setAction(MyVoiceRecorderService.STOP));status.text="중지 요청"}
   button("삼성 녹음 파일 가져오기"){startActivityForResult(MoaVoiceImport.picker(),42)}
   button("삼성 생활 녹음 폴더 자동 수집 연결"){AlertDialog.Builder(this).setMessage("동의받은 생활 녹음만 저장하는 하위 폴더를 선택하세요. 연결 이후 파일만 충전 중 가져옵니다. 통화·업무 파일 제외.").setPositiveButton("폴더 선택"){_,_->startActivityForResult(MyVoiceFolder.picker(),44)}.setNegativeButton("취소",null).show()}
   button("삼성 자동 수집 연결 해제"){MyVoiceFolder.clear(this);inform("폴더 연결 해제 완료")}
   button("자동 수집·전사 오류 재시도"){getSharedPreferences("myvoice_batch_errors",0).edit().clear().commit();inform("재시도 제한 초기화 · 충전 중 예약 실행")}

   button("모아에서 녹음한 파일 선택"){val files=File(noBackupFilesDir,"myvoice_capture").listFiles()?.filter{it.extension=="wav"}?.sortedByDescending{it.lastModified()}?:emptyList()
     if(files.isEmpty())status.text="완료된 녹음 없음" else AlertDialog.Builder(this).setItems(files.map{it.name}.toTypedArray()){_,i->selected=Uri.fromFile(files[i]);status.text="녹음 선택 완료"}.show()}
   button("무료 음성 인식 엔진 선택"){
     val p=getSharedPreferences("myvoice_batch",0)
     AlertDialog.Builder(this).setItems(arrayOf("갤럭시 기기 내 AI","Whisper Small (모델 설치 필요)")){_,i->
       p.edit().putString("engine",if(i==0)"mlkit" else "whisper").commit();inform(if(i==0)"기기 내 AI 선택" else "Whisper 선택")
     }.show()
   }
   button("Whisper 무료 모델 다운로드 (약 190MB)"){startActivity(Intent(Intent.ACTION_VIEW,Uri.parse(MyVoiceModel.URL)))}
   button("다운로드한 Whisper 모델 설치"){startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),45)}
   download=CheckBox(this).apply{text="기기 내 무료 모델 다운로드 허용";isChecked=false};layout.addView(download)
   button("선택한 녹음 한국어로 인식"){val u=selected?:return@button inform("먼저 녹음파일을 선택하세요")
     val dl=download.isChecked;work("기기 내 한국어 전사",{MyVoiceLocalStt.transcribe(this,u,dl)}){draft->editor.setText(draft.parts.joinToString("\n"));self.isChecked=false;inform("전사 초안: 본인 발화만 남기고 잘못된 부분과 개인정보를 수정하세요")}}
   button("충전 중 자동 한국어 인식 ON/OFF"){
     val p=getSharedPreferences("myvoice_batch",0);val next=!p.getBoolean("enabled",false)
     if(next)AlertDialog.Builder(this).setMessage("저장된 동의받은 녹음만 기기 내부에서 자동 전사합니다. AI에는 자동 전송하지 않습니다.").setPositiveButton("켜기"){_,_->try{p.edit().putBoolean("download",download.isChecked).commit();MyVoiceBatchService.configure(this,true);inform("충전 중 자동 전사 ON")}catch(e:Exception){inform("예약 등록 실패")}}.setNegativeButton("취소",null).show()
     else {MyVoiceBatchService.configure(this,false);inform("충전 중 자동 전사 OFF")}
   }
   button("자동 전사 초안 불러오기"){val files=MyVoiceBatchService.drafts(this)
     if(files.isEmpty())inform("검토 대기 초안 없음") else AlertDialog.Builder(this).setItems(files.map{it.name.take(12)}.toTypedArray()){_,i->
       try{val a=JSONObject(files[i].readText()).getJSONArray("parts");editor.setText((0 until a.length()).joinToString("\n"){a.getString(it)});self.isChecked=false;inform("화자 미확인 초안 · 본인 발화만 남겨 주세요")}catch(e:Exception){inform("초안 읽기 실패")}
     }.show()}
   editor=EditText(this).apply{hint="내 한국어 발화 (한 줄에 한 문장)";minLines=5;maxLines=12};layout.addView(editor)
   self=CheckBox(this).apply{text="본인 발화 및 개인정보 제거 확인 · AI 텍스트 전송 동의"};layout.addView(self)
   editor.addTextChangedListener(object:android.text.TextWatcher{
     override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
     override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){self.isChecked=false}
     override fun afterTextChanged(s:android.text.Editable?){} })
   button("Continue with ChatGPT"){work("공식 Plus 인증",{plan.signIn()}){ok->inform(if(ok)"구독 사용 권한 승인됨" else "로그인됨: 구독 사용 권한 없음");if(ok)h.post{refreshModels()}}}
   button("ChatGPT 사용량 및 크레딧 설정"){startActivity(Intent(Intent.ACTION_VIEW,Uri.parse("https://chatgpt.com/")))}
   button("Plus 구독 한도만 사용하도록 확인"){AlertDialog.Builder(this).setTitle("추가 비용 방지").setMessage("ChatGPT 설정 → 사용량에서 My Voice의 유료 크레딧 사용을 비활성화하거나 0으로 제한했는지 확인하세요. 앱은 외부 설정을 직접 조회할 수 없습니다. 확인하지 않으면 자동 AI 분석을 시작하지 않습니다.").setPositiveButton("설정 확인 · 승인"){_,_->work("구독 설정 확인 저장",{plan.confirmPlanOnly();MyVoiceGenerateService.schedule(this)}){inform("구독 한도 사용 승인 저장")}}.setNegativeButton("취소",null).show()}
   button("AI 자동 분석 일시 중지"){plan.pausePlan();MyVoiceGenerateService.cancel(this);inform("자동 전송 중지")}
   button("모델 목록 새로고침"){refreshModels()}
   button("계정 연결 해제"){if(!busy){MyVoiceGenerateService.cancel(this);plan.signOut();models=emptyList();model.adapter=null;inform("로컬 연결 해제 완료")}}
   model=Spinner(this);layout.addView(model)
   button("영어 학습자료 생성"){if(!self.isChecked)return@button inform("본인 발화와 전송 동의 확인 필요")
     val text=editor.text.toString().lines().map{it.trim()}.filter{it.isNotEmpty()}.distinct().joinToString("\n");val m=models.getOrNull(model.selectedItemPosition)?.first?:return@button inform("모델 목록에서 선택하세요")
     if(text.isBlank()||text.length>12000||text.lines().filter{it.isNotBlank()}.size>100)return@button inform("1~100줄, 12,000자 이하로 선택하세요")
     work("승인한 발화 대기열 저장",{val account=plan.authorizedAccountKey();check(plan.planOnlyConfirmed(account)){"PLAN_SETTINGS_CONFIRMATION_REQUIRED"};MyVoiceStudy.enqueue(this,account,m,text);MyVoiceGenerateService.schedule(this);MyVoiceGenerateService.runOne(this)}){code->reloadCards();inform("처리: "+code+" · "+MyVoiceStudy.summary(this))}}
   button("확인 필요 작업 다시 처리"){AlertDialog.Builder(this).setMessage("응답이 끊긴 이전 요청은 이미 구독 사용량을 소비했을 수 있습니다. 동일 계정의 확인 필요 작업만 다시 보낼까요?").setPositiveButton("재처리"){_,_->work("승인 작업 재처리",{val account=plan.authorizedAccountKey();check(plan.planOnlyConfirmed(account)){"PLAN_SETTINGS_CONFIRMATION_REQUIRED"};MyVoiceStudy.retryConfirmed(this,account);MyVoiceGenerateService.schedule(this);MyVoiceGenerateService.runOne(this)}){code->reloadCards();inform("처리: "+code)}}.setNegativeButton("취소",null).show()}
   button("무료 수동 경로 · ChatGPT에 텍스트 공유"){if(!self.isChecked)return@button inform("본인 발화와 전송 동의 확인 필요")
     val t=editor.text.toString().trim();if(t.isBlank())return@button inform("텍스트 없음")
     startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,"다음 본인 발화를 자연스러운 미국식 회화와 문장 구조로 학습하도록 변환해 줘.\n"+t),"ChatGPT 선택"))}
   result=TextView(this).apply{textSize=18f;setPadding(0,24,0,24)};layout.addView(result)
   button("영어 정답 보기 / 숨기기"){revealed=!revealed;showCard()}
   button("미국식 영어 듣기"){if(ttsReady&&cards.length()>0)tts?.speak(cards.getJSONObject(shown).getString("spoken"),TextToSpeech.QUEUE_FLUSH,null,"voice") else inform("오프라인 TTS 또는 카드 없음")}
   button("다음 카드"){if(cards.length()>0){shown=(shown+1)%cards.length();revealed=false;showCard()}}
   button("기억함 · 복습 간격 늘리기"){review(true)}
   button("어려움 · 다시 복습"){review(false)}
   button("저장된 학습자료 삭제"){AlertDialog.Builder(this).setMessage("My Voice 검증용 학습자료만 삭제할까요?").setPositiveButton("삭제"){_,_->MyVoiceGenerateService.cancel(this);MyVoiceStudy.clear(this);cards=JSONArray();lastCardSignature="";shown=0;showCard()}.setNegativeButton("취소",null).show()}
   reloadCards()
   tts=TextToSpeech(this){code->if(code==TextToSpeech.SUCCESS){
     val engine=tts;val voice=engine?.voices?.filter{it.locale.language=="en"&&it.locale.country=="US"&&!it.isNetworkConnectionRequired}?.maxByOrNull{it.quality}
     if(voice!=null && engine!=null){engine.voice=voice;ttsReady=true}
   }}
   showCard();h.post(tick)
 }
 private fun button(label:String,action:()->Unit){layout.addView(Button(this).apply{text=label;setOnClickListener{if(!busy)action() else inform("작업 중 · 종료는 알림에서 가능")}})}
 private fun inform(s:String){status.text=s;Toast.makeText(this,s,Toast.LENGTH_SHORT).show()}
 private fun <T> work(label:String,job:suspend()->T,done:(T)->Unit){
   if(busy)return;busy=true;status.text=label
   scope.launch {try{val x=withContext(Dispatchers.IO){job()};done(x)}
     catch(e:CancellationException){throw e}
     catch(e:Exception){inform("처리 실패: "+(e.message?.takeIf{it.matches(Regex("[A-Z_0-9]+"))}?:e.javaClass.simpleName)+" · 유료 전환 없음")}
     finally{busy=false}}
 }
 private fun refreshModels(){work("구독 모델 확인",{plan.models()}){items->models=items;model.adapter=ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,items.map{it.second});inform("모델 "+items.size+"개 확인")}}
 private fun startRecord(){
   val p=mutableListOf(android.Manifest.permission.RECORD_AUDIO)
   if(Build.VERSION.SDK_INT>=33)p.add(android.Manifest.permission.POST_NOTIFICATIONS)
   val missing=p.filter{checkSelfPermission(it)!=PackageManager.PERMISSION_GRANTED}
   if(missing.isNotEmpty()){requestPermissions(missing.toTypedArray(),43);return}
   try{startForegroundService(Intent(this,MyVoiceRecorderService::class.java).setAction(MyVoiceRecorderService.START).putExtra("consent",true))}catch(e:Exception){inform("녹음 시작 실패")}
 }
 override fun onRequestPermissionsResult(code:Int,p:Array<out String>,g:IntArray){super.onRequestPermissionsResult(code,p,g);if(code==43&&g.isNotEmpty()&&g.all{it==PackageManager.PERMISSION_GRANTED})startRecord() else if(code==43)inform("녹음 권한 거부")}
 override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==45&&resultCode==RESULT_OK){
   val u=data?.data?:return
   work("공개 모델 SHA-256 검증 및 설치",{MyVoiceModel.install(this,u)}){inform("Whisper 모델 설치 완료")};return
 }else if(requestCode==44&&resultCode==RESULT_OK){
   val u=data?.data?:return
   work("생활 녹음 폴더 연결",{MyVoiceFolder.set(this,u)}){inform("폴더 연결 완료 · 충전 중 자동 인식을 켜세요")};return
 }else if(requestCode==42&&resultCode==RESULT_OK){
   val u=data?.data?:return
   AlertDialog.Builder(this).setMessage("동의받은 음성 파일만 가져옵니다. 기기 내부에 복사할까요?").setPositiveButton("가져오기"){_,_->
    work("음성 파일 복사 및 중복 확인",{MoaVoiceImport.importAudio(this,u,true,1024L*1024*1024)}){r->selected=Uri.fromFile(r.file);inform(if(r.duplicate)"기존 동일 파일 선택" else "가져오기 완료")}
   }.setNegativeButton("취소",null).show()
 }}
 private fun reloadCards(){
   try{val fresh=MyVoiceStudy.cards(this);val sig=fresh.toString();if(sig==lastCardSignature)return
     val prior=if(cards.length()>0&&shown<cards.length())cards.getJSONObject(shown).getString("korean") else null
     cards=fresh;lastCardSignature=sig;shown=if(prior==null)0 else (0 until cards.length()).firstOrNull{cards.getJSONObject(it).getString("korean")==prior}?:0;showCard()
   }catch(_:Exception){status.text="학습자료 읽기 실패 · 기존 자료 보존"}
 }
 private fun showCard(){if(cards.length()==0){result.text="학습자료 없음";return}
   val c=cards.getJSONObject(shown);result.text=if(!revealed)c.getString("korean")+"\n\n먼저 영어로 말해 보세요." else listOf(c.getString("korean"),c.getString("spoken"),c.getString("written"),c.getString("pattern"),c.getString("question"),c.getString("answer")).joinToString("\n\n")
 }
 private fun review(ok:Boolean){if(cards.length()==0)return
   try{MyVoiceStudy.review(this,cards.getJSONObject(shown).getString("korean"),ok,System.currentTimeMillis());reloadCards()
     val due=(0 until cards.length()).firstOrNull{cards.getJSONObject(it).optLong("due")<=System.currentTimeMillis()}
     if(due!=null)shown=due else shown=(shown+1)%cards.length();revealed=false;showCard();inform(if(due!=null)"복습 결과 저장" else "오늘 예정 복습 완료 · 다른 카드 자유 학습")
   }catch(e:Exception){inform("복습 저장 실패")}
 }
 override fun onDestroy(){h.removeCallbacks(tick);scope.cancel();tts?.shutdown();super.onDestroy()}
}
