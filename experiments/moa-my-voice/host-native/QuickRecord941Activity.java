package com.juhyeon.familyjournea.myvoice;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;

/** Private foreground entry; same recording consent and existing service/queue. */
public final class QuickRecord941Activity extends Activity {
  private static final int PERMISSIONS=941;
  private final Handler main=new Handler(Looper.getMainLooper());
  private boolean handled,waitingPermission,starting,locked947;
  private TextView status;
  private static long lastAction;
  private boolean visible(){return !isFinishing()&&hasWindowFocus();}
  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    setTitle("모아 빠른 녹음");
    KeyguardManager kg=getSystemService(KeyguardManager.class);locked947=kg!=null&&kg.isDeviceLocked()&&getSharedPreferences("myvoice_quick943",0).getBoolean("lock947",false);if(locked947){setShowWhenLocked(true);setTurnScreenOn(true);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);}
    LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);
    int p=(int)(24*getResources().getDisplayMetrics().density);layout.setPadding(p,p,p,p);
    status=new TextView(this);status.setTextSize(19);status.setText("모아 녹음 상태 확인 중");layout.addView(status);
    if(locked947){handled=true;status.setText("잠금 유지 · 동의받은 생활 녹음만");Button confirm=new Button(this);confirm.setText(MyVoiceRecorderService.isRecording()?"녹음 종료 · 저장":"녹음 시작");layout.addView(confirm);confirm.setOnClickListener(v->{confirm.setEnabled(false);dispatch();});}
    Button close=new Button(this);close.setText("닫기");close.setOnClickListener(v->finish());layout.addView(close);
    setContentView(layout);
    if(b!=null){handled=true;status.setText("다시 실행하지 않았습니다. 녹음 상태를 알림창에서 확인하세요.");}
  }
  @Override public void onWindowFocusChanged(boolean focus){
    super.onWindowFocusChanged(focus);
    if(focus&&!handled&&!waitingPermission&&!isFinishing()){handled=true;dispatch();}
  }
  private void say(String s){status.setText(s);Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
  private void closeSoon(){main.postDelayed(()->{if(!isFinishing())finish();},350);}
  private void dispatch(){
    KeyguardManager kg=getSystemService(KeyguardManager.class);
    if(kg!=null&&kg.isDeviceLocked()&&!locked947){say("잠금 해제 후 다시 실행하세요.");return;}
    long now=SystemClock.elapsedRealtime();
    if(lastAction>0&&now-lastAction<1000){say("연속 입력 무시 · 기존 녹음 상태 유지");closeSoon();return;}
    lastAction=now;
    String mode=getIntent().getStringExtra("mode941");
    boolean live=MyVoiceRecorderService.isRecording();
    if(locked947)mode="toggle";
    if("stop".equals(mode)||(!"start".equals(mode)&&live)){
      if(!live){say("현재 녹음 중이 아닙니다.");closeSoon();return;}
      try{startService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.STOP));say("녹음 종료 요청 · 저장 및 기존 자동 처리");closeSoon();}
      catch(Exception e){say("종료 요청 실패 · "+e.getClass().getSimpleName());}
      return;
    }
    if(live){say("이미 녹음 중입니다.");closeSoon();return;}
    if(MyVoiceRecorderService.isSessionBusy941()){say("녹음 시작 또는 저장 중입니다. 잠시 후 다시 실행하세요.");closeSoon();return;}
    SharedPreferences prefs=getSharedPreferences("myvoice_recording_ui891",0);
    if(locked947&&(!prefs.getBoolean("ack",false)||checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED||(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED))){say("최초 동의와 권한은 잠금 해제 후 설정하세요.");return;}
    if(!prefs.getBoolean("ack",false)){
      new AlertDialog.Builder(this).setTitle("최초 생활 녹음 동의").setMessage("동의받은 생활 녹음만 시작하세요. 업무·통화는 제외합니다. 기존 자동 학습 동의와 연결 설정이 유효할 때만 전사 텍스트가 전송됩니다. 음성은 기기에 보관됩니다.")
      .setNegativeButton("취소",(a,b)->finish()).setOnCancelListener(a->finish())
      .setPositiveButton("동의 · 녹음 시작",(a,b)->{prefs.edit().putBoolean("ack",true).putBoolean("solo",false).apply();main.post(()->ensurePermissions());}).show();
    }else ensurePermissions();
  }
  private void ensurePermissions(){
    if(isFinishing()||starting)return;
    java.util.ArrayList<String> missing=new java.util.ArrayList<>();
    if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)missing.add(Manifest.permission.RECORD_AUDIO);
    if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)missing.add(Manifest.permission.POST_NOTIFICATIONS);
    if(!missing.isEmpty()){waitingPermission=true;requestPermissions(missing.toArray(new String[0]),PERMISSIONS);return;}
    if(!visible()){main.postDelayed(()->{if(visible())ensurePermissions();else if(!isFinishing())say("녹음 시작 전에 화면을 다시 열어 주세요.");},200);return;}
    if(MyVoiceRecorderService.isSessionBusy941()||MyVoiceRecorderService.isRecording()){say("이미 처리 중입니다.");closeSoon();return;}
    starting=true;
    try{
      startForegroundService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.START).putExtra("consent",true).putExtra("gpt_solo_epoch",0L).putExtra("context943",getIntent().getStringExtra("context943")));
      status.setText("마이크 시작 확인 중");observe(SystemClock.elapsedRealtime()+5000);
    }catch(Exception e){say("녹음 시작 실패 · "+e.getClass().getSimpleName());}
  }
  private void observe(long until){
    if(isFinishing())return;
    if(MyVoiceRecorderService.isRecording()){say("모아 녹음 시작 · 알림에서 종료 · 저장");closeSoon();return;}
    if(SystemClock.elapsedRealtime()<until){main.postDelayed(()->observe(until),120);return;}
    say("녹음 시작 미확인 · "+getSharedPreferences("myvoice_state",0).getString("status","상태 없음"));
  }
  @Override public void onRequestPermissionsResult(int code,String[] p,int[] g){
    super.onRequestPermissionsResult(code,p,g);if(code!=PERMISSIONS)return;
    waitingPermission=false;
    if(g.length==0){say("녹음 권한 확인 필요");return;}
    for(int v:g)if(v!=PackageManager.PERMISSION_GRANTED){say("녹음 또는 알림 권한이 필요합니다.");return;}
    main.post(()->ensurePermissions());
  }
  @Override protected void onDestroy(){main.removeCallbacksAndMessages(null);super.onDestroy();}
}
