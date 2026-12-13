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
  private boolean handled,waitingPermission,starting,locked947,autoPending963;
  private TextView status,lockClock;private Button lockButton;private boolean saving949,lockObserved949,finished949;
  private static long lastAction;
  static boolean autoEnabled963(Context c){return c.getSharedPreferences("myvoice_quick943",0).getBoolean("auto_start963",true);}
  static void setAuto963(Context c,boolean enabled){c.getSharedPreferences("myvoice_quick943",0).edit().putBoolean("auto_start963",enabled).apply();}
  static boolean eligible963(boolean locked,boolean fresh,boolean trusted,boolean enabled,boolean live,boolean busy){return locked&&fresh&&trusted&&enabled&&!live&&!busy;}
  private boolean trustedShortcut963(){return "toggle".equals(getIntent().getStringExtra("mode941"))&&!getIntent().getBooleanExtra("manual963",false);}
  private boolean visible(){return !isFinishing()&&hasWindowFocus();}
  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    setTitle("모아 빠른 녹음");
    KeyguardManager kg=getSystemService(KeyguardManager.class);locked947=kg!=null&&kg.isDeviceLocked()&&getSharedPreferences("myvoice_quick943",0).getBoolean("lock947",false);if(locked947){setShowWhenLocked(true);setTurnScreenOn(true);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);}
    LinearLayout layout=new LinearLayout(this);layout.setOrientation(1);
    int p=(int)(24*getResources().getDisplayMetrics().density);layout.setPadding(p,p,p,p);
    status=new TextView(this);status.setTextSize(19);status.setText("모아 녹음 상태 확인 중");layout.addView(status);
    if(locked947){
      handled=true;getWindow().setStatusBarColor(android.graphics.Color.BLACK);getWindow().setNavigationBarColor(android.graphics.Color.BLACK);
      FrameLayout screen=new FrameLayout(this);screen.setBackgroundColor(android.graphics.Color.BLACK);
      layout.setPadding(dp949(16),dp949(13),dp949(16),dp949(10));layout.setBackground(VoiceReaderSkin.panel(this,0xff25272b,24,false));
      status.setTextSize(13);status.setGravity(Gravity.CENTER);status.setTextColor(0xffd9dcdf);status.setText("잠금 유지 · 동의받은 생활 녹음만");
      Switch auto=new Switch(this);auto.setText("자동 시작");auto.setTextColor(android.graphics.Color.WHITE);auto.setTextSize(14);auto.setShowText(true);auto.setTextOn("ON");auto.setTextOff("OFF");auto.setChecked(autoEnabled963(this));auto.setContentDescription("다음 잠금화면 바로가기 실행 시 자동 녹음 시작");
      layout.addView(auto,new LinearLayout.LayoutParams(-1,dp949(42)));
      TextView autoHint=new TextView(this);autoHint.setTextSize(11);autoHint.setTextColor(0xffd9dcdf);autoHint.setText(trustedShortcut963()?"다음 실행부터 적용 · OFF면 직접 시작":"등록된 MOA 녹음 바로가기에서 자동 시작 적용");layout.addView(autoHint);
      auto.setOnCheckedChangeListener((v,on)->{setAuto963(this,on);if(!on)autoPending963=false;});
      autoPending963=eligible963(true,b==null,trustedShortcut963(),autoEnabled963(this),MyVoiceRecorderService.isRecording(),MyVoiceRecorderService.isSessionBusy941());
      lockClock=new TextView(this);lockClock.setTextSize(24);lockClock.setGravity(Gravity.CENTER);lockClock.setTextColor(android.graphics.Color.WHITE);layout.addView(lockClock,new LinearLayout.LayoutParams(-1,dp949(36)));
      LinearLayout actions=new LinearLayout(this);actions.setGravity(Gravity.CENTER_VERTICAL);layout.addView(actions,new LinearLayout.LayoutParams(-1,dp949(48)));
      lockButton=new Button(this);lockButton.setAllCaps(false);lockButton.setTextColor(android.graphics.Color.WHITE);lockButton.setTextSize(15);lockButton.setMinWidth(0);lockButton.setMinimumWidth(0);lockButton.setBackground(VoiceReaderSkin.panel(this,0xff3b4146,22,false));actions.addView(lockButton,new LinearLayout.LayoutParams(0,dp949(44),1));lockButton.setOnClickListener(v->{if(starting||saving949||finished949)return;dispatch();render949();});
      GalleryGlyph949 close=new GalleryGlyph949(this,"close","닫기 · 녹음 중이면 계속 녹음",()->finish());actions.addView(close,new LinearLayout.LayoutParams(dp949(48),dp949(44)));
      FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(Math.min(dp949(320),getResources().getDisplayMetrics().widthPixels-dp949(32)),-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);lp.bottomMargin=dp949(40);screen.addView(layout,lp);setContentView(screen);render949();
    }else{
      Button close=new Button(this);close.setText("닫기");close.setOnClickListener(v->finish());layout.addView(close);setContentView(layout);
    }
    if(b!=null){handled=true;status.setText("다시 실행하지 않았습니다. 녹음 상태를 알림창에서 확인하세요.");}
  }
  @Override public void onWindowFocusChanged(boolean focus){
    super.onWindowFocusChanged(focus);
    if(focus&&autoPending963&&!isFinishing()){
      autoPending963=false;
      if(eligible963(locked947,true,trustedShortcut963(),autoEnabled963(this),MyVoiceRecorderService.isRecording(),MyVoiceRecorderService.isSessionBusy941()))dispatch(true);
      render949();return;
    }
    if(focus&&!handled&&!waitingPermission&&!isFinishing()){handled=true;dispatch();}
  }
  private int dp949(int n){return VoiceReaderSkin.dp(this,n);}
  private void render949(){if(lockButton==null||isFinishing()||finished949)return;boolean live=MyVoiceRecorderService.isRecording(),busy=MyVoiceRecorderService.isSessionBusy941();if(live&&!saving949){lockObserved949=true;starting=false;long start=getSharedPreferences("myvoice_state",0).getLong("started_elapsed",0);long elapsed=start>0?Math.max(0,SystemClock.elapsedRealtime()-start)/1000:0;lockClock.setText(String.format(java.util.Locale.US,"%02d:%02d:%02d",elapsed/3600,(elapsed/60)%60,elapsed%60));lockButton.setText("■  종료 · 저장");lockButton.setEnabled(true);status.setText("잠금 유지 · 녹음 중");}
    else if(saving949||starting||busy){lockButton.setText(saving949?"저장 중":"녹음 준비 중");lockButton.setEnabled(false);}else{lockClock.setText("00:00:00");lockButton.setText("●  녹음 시작");lockButton.setEnabled(true);if(lockObserved949){status.setText("녹음 종료 · 저장 상태는 모아에서 확인");lockObserved949=false;}}}
  private final Runnable tick949=new Runnable(){public void run(){if(isFinishing()||!locked947)return;render949();main.postDelayed(this,350);}};
  @Override protected void onResume(){super.onResume();if(locked947){main.removeCallbacks(tick949);main.post(tick949);}}
  @Override protected void onPause(){main.removeCallbacks(tick949);super.onPause();}
  private void say(String s){status.setText(s);if(!locked947)Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
  private void closeSoon(){main.postDelayed(()->{if(!isFinishing())finish();},350);}
  private void dispatch(){dispatch(false);}
  private void dispatch(boolean automatic){
    KeyguardManager kg=getSystemService(KeyguardManager.class);
    if(kg!=null&&kg.isDeviceLocked()&&!locked947){say("잠금 해제 후 다시 실행하세요.");return;}
    if(automatic&&(!locked947||!visible()||!trustedShortcut963()||!autoEnabled963(this)||MyVoiceRecorderService.isSessionBusy941()||MyVoiceRecorderService.isRecording()))return;
    long now=SystemClock.elapsedRealtime();
    if(lastAction>0&&now-lastAction<1000){say("연속 입력 무시 · 기존 녹음 상태 유지");if(!automatic)closeSoon();return;}
    lastAction=now;
    String mode=getIntent().getStringExtra("mode941");
    boolean live=MyVoiceRecorderService.isRecording();
    if(locked947)mode=automatic?"start":"toggle";
    if("stop".equals(mode)||(!"start".equals(mode)&&live)){
      if(!live){say("현재 녹음 중이 아닙니다.");closeSoon();return;}
      try{if(locked947)saving949=true;startService(new Intent(this,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.STOP));say("녹음 종료 요청 · 저장 및 기존 자동 처리");if(locked947){render949();observeSave949(SystemClock.elapsedRealtime()+15000);}else closeSoon();}
      catch(Exception e){saving949=false;say("종료 요청 실패 · "+e.getClass().getSimpleName());render949();}
      return;
    }
    if(live){say("이미 녹음 중입니다.");if(!automatic)closeSoon();return;}
    if(MyVoiceRecorderService.isSessionBusy941()){say("녹음 시작 또는 저장 중입니다. 잠시 후 다시 실행하세요.");if(!automatic)closeSoon();return;}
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
    }catch(Exception e){starting=false;say("녹음 시작 실패 · "+e.getClass().getSimpleName());render949();}
  }
  private void observe(long until){
    if(isFinishing())return;
    if(MyVoiceRecorderService.isRecording()){starting=false;say("모아 녹음 시작 · 알림에서 종료 · 저장");if(locked947)render949();else closeSoon();return;}
    if(SystemClock.elapsedRealtime()<until){main.postDelayed(()->observe(until),120);return;}
    starting=false;say("녹음 시작 미확인 · "+getSharedPreferences("myvoice_state",0).getString("status","상태 없음"));render949();
  }
  private void observeSave949(long until){if(isFinishing())return;if(MyVoiceRecorderService.isSessionBusy941()&&SystemClock.elapsedRealtime()<until){main.postDelayed(()->observeSave949(until),150);return;}saving949=false;lockObserved949=false;if(MyVoiceRecorderService.isSessionBusy941()){say("저장 확인 중 · 알림에서 상태 확인");return;}finished949=true;int n=getSharedPreferences("myvoice_state",0).getInt("last_saved_segments",0);say(n>0?"녹음 저장 완료 · 자동 학습 대기":"저장된 녹음 없음 · 모아에서 확인");lockButton.setEnabled(false);main.postDelayed(()->{if(!isFinishing())finish();},900);}
  @Override public void onRequestPermissionsResult(int code,String[] p,int[] g){
    super.onRequestPermissionsResult(code,p,g);if(code!=PERMISSIONS)return;
    waitingPermission=false;
    if(g.length==0){say("녹음 권한 확인 필요");return;}
    for(int v:g)if(v!=PackageManager.PERMISSION_GRANTED){say("녹음 또는 알림 권한이 필요합니다.");return;}
    main.post(()->ensurePermissions());
  }
  @Override protected void onDestroy(){main.removeCallbacksAndMessages(null);super.onDestroy();}
}
