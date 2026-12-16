package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.widget.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
/** User-enabled notification and widget entry. No background listener or microphone. */
public final class QuickRecord943Controls{
 private static final int ID=9431;
 static PendingIntent action(Context c,int code,String mode){return PendingIntent.getActivity(c,code,QuickRecord941Access.intent(c,mode).putExtra("manual963",true),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);}
 public static void refresh(Context c){try{AppWidgetManager m=AppWidgetManager.getInstance(c);ComponentName n=new ComponentName(c,QuickRecord943Widget.class);QuickRecord943Widget.update(c,m,m.getAppWidgetIds(n));NotificationManager nm=c.getSystemService(NotificationManager.class);if(!c.getSharedPreferences("myvoice_quick943",0).getBoolean("idle",false)||MyVoiceRecorderService.isSessionBusy941()){nm.cancel(ID);return;}if(Build.VERSION.SDK_INT>=33&&c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)return;nm.createNotificationChannel(new NotificationChannel("myvoice_quick943","모아 빠른 녹음 바로가기",NotificationManager.IMPORTANCE_LOW));Notification nfy=new Notification.Builder(c,"myvoice_quick943").setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentTitle("모아 생활 녹음 준비").setContentText("눌러서 녹음 시작 · 대기 중 마이크 사용 안 함").setContentIntent(action(c,9431,"start")).addAction(new Notification.Action.Builder(null,"녹음 시작",action(c,9432,"start")).build()).setDeleteIntent(PendingIntent.getBroadcast(c,9451,new Intent(c,QuickRecord945Restore.class).setAction("com.juhyeon.familyjournea.MOA_QUICK_DISMISSED"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).setOnlyAlertOnce(true).setOngoing(true).build();nm.notify(ID,nfy);}catch(Exception ignored){}}
 static void settings(Activity a){
  android.content.SharedPreferences prefs1005=a.getSharedPreferences("myvoice_quick943",0);
  String idle=prefs1005.getBoolean("idle",false)?"ON":"OFF",restore=prefs1005.getBoolean("restore945",false)?"ON":"OFF",lock=prefs1005.getBoolean("lock947",false)?"ON":"OFF";
  LearningUi1005.menu(a,"녹음 시작 방법",new String[]{"홈·빠른 설정","알림창","삼성 버튼·잠금화면"},new String[][]{
   {"6|빠른 설정 타일|상단 빠른 설정에서 녹음 시작·종료","7|홈 바로가기|앱 밖에서 즉시 일반 녹음","0|녹음 위젯|홈 화면에서 녹음 상태와 시작·종료"},
   {"1|녹음 시작 알림 "+idle+"|대기 중에는 마이크를 사용하지 않음","3|알림 고정 복구 "+restore+"|지운 시작 알림을 다시 표시","4|알림 즉시 다시 표시|현재 알림 상태를 새로 반영"},
   {"2|삼성 측면 버튼·제스처|기존 빠른 녹음 실행 아이콘과 바로가기 등록","5|잠금화면 전용 화면 "+lock+"|기기 잠금을 유지하면서 녹음"}
  },i->{if(i==6){QuickRecord941Access.addTile(a);return;}if(i==7){QuickRecord941Access.pin(a);return;} if(i==0){try{AppWidgetManager m=AppWidgetManager.getInstance(a);if(m.isRequestPinAppWidgetSupported()&&m.requestPinAppWidget(new ComponentName(a,QuickRecord943Widget.class),null,null))Toast.makeText(a,"홈 화면에서 추가를 승인하세요.",1).show();else Toast.makeText(a,"홈 화면 길게 누르기 → 위젯 → 모아 녹음",1).show();}catch(Exception e){Toast.makeText(a,"위젯 추가 요청 실패",1).show();}}else if(i==1){if(Build.VERSION.SDK_INT>=33&&a.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){a.requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},9435);return;}android.content.SharedPreferences p=a.getSharedPreferences("myvoice_quick943",0);p.edit().putBoolean("idle",!p.getBoolean("idle",false)).apply();refresh(a);}else if(i==2)gesture(a);else if(i==3){android.content.SharedPreferences p=a.getSharedPreferences("myvoice_quick943",0);boolean on=!p.getBoolean("restore945",false);p.edit().putBoolean("restore945",on).apply();if(on)p.edit().putBoolean("idle",true).apply();refresh(a);Toast.makeText(a,on?"고정 복구 켜짐 · 설정에서 언제든 끌 수 있습니다.":"고정 복구 꺼짐",1).show();}else if(i==4)refresh(a);else{android.content.SharedPreferences p=a.getSharedPreferences("myvoice_quick943",0);boolean on=!p.getBoolean("lock947",false);p.edit().putBoolean("lock947",on).apply();Toast.makeText(a,on?"잠금화면 전용 녹음 화면을 사용합니다. 등록된 MOA 녹음 바로가기의 자동 시작은 팝업에서 ON/OFF 설정할 수 있습니다. 기기 잠금은 유지됩니다.":"잠금화면 녹음 끔",1).show();}});}
 static void voiceSettings977(Activity a){
  boolean enabled=MyVoiceRecorderService.isAssistantActive983();
  String state=a.getSharedPreferences("myvoice_state",0).getString("status","stopped");
  new AlertDialog.Builder(a).setTitle("MOA 음성 비서 · 시험 기능")
   .setMessage("현재 상태: "+(enabled?("voice_preparing".equals(state)?"준비 중":MyVoiceRecorderService.isRecording()?"녹음 중 · 비서 활성":"비서 대기"):"꺼짐")+"\n최근 상태: "+a.getSharedPreferences("myvoice_command981",0).getString("last","아직 검사하지 않음")+"\n\n① 모아야\n② 확인음이 들리면 녹음 시작 / 녹음 저장 / 녹음 중지 / 잠시 멈춰 / 다시 녹음해 / 새로 녹음해 / 녹음 상태 / 음성 대기 종료 중 하나를 말하세요.\n\n비서가 켜져 있어도 일반 수동 녹음은 사용할 수 있습니다. 저장 후 비서 대기로 복귀합니다. 내장 한국어 호출어 모델이 기기 안에서만 실행됩니다. 대기 음성은 저장하거나 전송하지 않습니다. 마이크 표시, 배터리 소모 및 오인식 가능성이 있습니다. 동의받은 대화만 녹음하세요.")
   .setNegativeButton("닫기",null)
   .setPositiveButton(enabled?"음성 비서 끄기":"음성 비서 켜기",(d,w)->{
    if(enabled){
      try{a.startService(new Intent(a,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.VOICE_EXIT));}catch(Exception e){Toast.makeText(a,"비서 종료 실패 · 알림에서 종료",1).show();}return;
    }
    if(MyVoiceRecorderService.isSessionBusy941()){Toast.makeText(a,"현재 녹음을 저장한 뒤 비서를 켜 주세요.",1).show();return;}
    KeyguardManager kg=a.getSystemService(KeyguardManager.class);
    if(a.isFinishing()||a.isDestroyed()||(kg!=null&&kg.isDeviceLocked())||!a.getSharedPreferences("myvoice_recording_ui891",0).getBoolean("ack",false)||a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED||(Build.VERSION.SDK_INT>=33&&a.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)){
     Toast.makeText(a,"먼저 잠금 해제 상태에서 기존 생활 녹음 동의·마이크·알림 권한을 설정하세요.",1).show();return;}
    if(!(d instanceof Dialog)||!((Dialog)d).isShowing()){Toast.makeText(a,"음성 비서 설정을 다시 열어 주세요.",1).show();return;}
    try{
      a.startForegroundService(new Intent(a,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.START).putExtra("consent",true).putExtra("voice_standby977",true));
      Toast.makeText(a,"음성 비서 준비 중",1).show();
      observeStandby979(a,SystemClock.elapsedRealtime()+30000);
    }catch(Exception e){Toast.makeText(a,"음성 비서 시작 실패: "+e.getClass().getSimpleName(),1).show();}
   }).show();
 }
 private static void observeStandby979(Activity a,long deadline){
  final Handler handler=new Handler(Looper.getMainLooper());
  final long launched=SystemClock.elapsedRealtime();
  handler.postDelayed(new Runnable(){public void run(){
   if(a.isFinishing()||a.isDestroyed())return;
   String state=a.getSharedPreferences("myvoice_state",0).getString("status","");
   boolean busy=MyVoiceRecorderService.isSessionBusy941();
   if(busy&&("voice_standby".equals(state)||"recording".equals(state))){
    Toast.makeText(a,"voice_standby".equals(state)?"음성 비서 대기 완료 · 모아야":"녹음 중 · 모아야 → 확인음 → 녹음 저장",1).show();return;
   }
   if(!busy&&SystemClock.elapsedRealtime()-launched>1500&&(state.startsWith("start_failed:")||state.startsWith("interrupted:")||state.equals("permission_or_consent_required")||state.equals("voice_recognition_failed")||state.equals("battery_or_storage"))){
    Toast.makeText(a,"음성 대기 실패: "+state,1).show();return;
   }
   if(SystemClock.elapsedRealtime()>=deadline){Toast.makeText(a,"음성 대기 시작 미확인 · 상태: "+state+" · 녹음 알림 확인",1).show();return;}
   handler.postDelayed(this,300);
  }},300);
 }
 private static void gesture(Activity a){ComponentName n=new ComponentName(a,"com.juhyeon.familyjournea.myvoice.QuickRecord943GestureActivity");new AlertDialog.Builder(a).setTitle("삼성 측면 버튼 · 제스처").setMessage("이 아이콘은 별도 앱이 아니라 현재 MOA의 실행 화면입니다. 녹음 및 학습자료는 동일합니다. 숨겨도 MOA, 홈 바로가기, 위젯 및 타일은 유지됩니다. 단, 아이콘에 직접 연결한 삼성 측면 버튼/Good Lock 설정은 재지정이 필요할 수 있습니다. 실행 아이콘을 활성화하면 삼성 설정의 측면 버튼 두 번 누르기 또는 지원하는 Good Lock 동작에서 ‘모아 빠른 녹음’ 선택을 시도할 수 있습니다. 기기 설정에서 선택이 가능해야 하며, 등록한 MOA 녹음 바로가기는 잠금화면 자동 시작 설정을 따릅니다. 일반 외부 실행 아이콘은 시작 확인을 유지합니다. 음량 버튼 가로채기나 보안 우회는 하지 않습니다.").setNeutralButton("실행 아이콘 숨기기",(d,w)->{new AlertDialog.Builder(a).setTitle("빠른 녹음 아이콘 숨기기").setMessage("별도 앱을 삭제하는 것이 아닙니다. 삼성 측면 버튼이 이 아이콘을 직접 실행하는 경우 연결이 중단될 수 있습니다. 기존 MOA 녹음 바로가기, 타일, 위젯은 유지합니다.").setNegativeButton("취소",null).setPositiveButton("숨기기",(x,y)->{a.getPackageManager().setComponentEnabledSetting(n,PackageManager.COMPONENT_ENABLED_STATE_DISABLED,PackageManager.DONT_KILL_APP);QuickRecord941Access.publish945(a);Toast.makeText(a,"모아 앱 하나로 유지 · 빠른 녹음 아이콘 숨김",1).show();}).show();}).setPositiveButton("실행 아이콘·바로가기 등록",(d,w)->{a.getPackageManager().setComponentEnabledSetting(n,PackageManager.COMPONENT_ENABLED_STATE_ENABLED,PackageManager.DONT_KILL_APP);boolean ok=QuickRecord941Access.publish945(a);Toast.makeText(a,ok?"MOA 녹음 바로가기 등록 · Good Lock에서 MOA를 누른 뒤 바로가기 확인":"바로가기 등록 실패 · 홈 아이콘 길게 눌러 확인",1).show();}).setNegativeButton("닫기",null).show();}
}
