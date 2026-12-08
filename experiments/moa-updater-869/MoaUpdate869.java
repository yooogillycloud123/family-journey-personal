package com.juhyeon.familyjournea;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.JSONObject;

/** Explicit user-approved update, bounded streaming and visible status; no silent return. */
public final class MoaUpdate869 {
 private static final String PKG="com.juhyeon.familyjournea", CERT="5a86862beacac780a83729f3c01584d6d0ea5be88cf51827cb0b257d9caa0f15";
 private static final String ROOT="https://raw.githubusercontent.com/yooogillycloud123/family-journey-personal/moa-update-channel/android/releases/moa-r";
 private static final AtomicBoolean RUNNING=new AtomicBoolean();
 private static final long LIMIT=200L*1024*1024;
 private static void require(boolean ok,String code)throws IOException{if(!ok)throw new IOException(code);}
 private static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return s.toString();}
 private static String cert(Signature sig)throws Exception{return hex(MessageDigest.getInstance("SHA-256").digest(sig.toByteArray()));}
 private static void show(Activity a,String title,String text){if(!a.isFinishing()&&!a.isDestroyed())new AlertDialog.Builder(a).setTitle(title).setMessage(text).setPositiveButton("확인",null).show();}
 public static void begin(Activity a,JSONObject manifest){
  if(a==null||a.isFinishing()||a.isDestroyed())return;
  if(RUNNING.get()){show(a,"모아 업데이트","이미 다운로드 또는 설치 승인 작업이 진행 중입니다.");return;}
  if(!a.getPackageManager().canRequestPackageInstalls()){
   new AlertDialog.Builder(a).setTitle("업데이트 설치 권한").setMessage("모아의 출처를 알 수 없는 앱 설치 권한을 허용한 뒤 업데이트 확인을 다시 누르세요. 기존 자료는 유지됩니다.").setNegativeButton("취소",null).setPositiveButton("설정 열기",(d,w)->{try{a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+PKG)));}catch(Exception e){show(a,"설정 열기 실패",e.toString());}}).show();return;
  }
  if(!RUNNING.compareAndSet(false,true)){show(a,"모아 업데이트","이미 작업 중입니다.");return;}
  try{new Task(a,new JSONObject(manifest.toString())).start();}catch(Exception|LinkageError e){RUNNING.set(false);show(a,"업데이트 시작 실패",e.toString());}
 }
 private static final class Task {
  final Activity a; final Context app; final JSONObject m; final Handler h=new Handler(Looper.getMainLooper());
  final AtomicBoolean cancelled=new AtomicBoolean(), finished=new AtomicBoolean();
  AlertDialog dialog; ProgressBar bar; TextView label; volatile Intent confirmation; volatile boolean committed; volatile int sid=-1; volatile HttpURLConnection conn; BroadcastReceiver receiver;
  File temp; long bytes,version; String phase="준비"; PendingIntent callback;
  Task(Activity a,JSONObject m){this.a=a;app=a.getApplicationContext();this.m=m;}
  void start(){
   LinearLayout pane=new LinearLayout(a);pane.setOrientation(LinearLayout.VERTICAL);int pad=(int)(20*a.getResources().getDisplayMetrics().density);pane.setPadding(pad,pad,pad,pad);
   label=new TextView(a);label.setText("업데이트 다운로드 준비 중");pane.addView(label);
   bar=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setIndeterminate(true);pane.addView(bar);
   dialog=new AlertDialog.Builder(a).setTitle("모아 업데이트").setView(pane).setNegativeButton("취소",null).setPositiveButton("설치 승인 열기",null).create();
   dialog.setCancelable(false);dialog.show();if(dialog.getWindow()!=null)dialog.getWindow().setGravity(Gravity.BOTTOM);
   dialog.getButton(-1).setEnabled(false);
   dialog.getButton(-1).setOnClickListener(v->openApproval());
   dialog.getButton(-2).setOnClickListener(v->{if(committed){finish("설치 승인 작업이 종료되었습니다.",true);return;}cancelled.set(true);label.setText("취소 중");dialog.getButton(-2).setEnabled(false);});
   Thread t=new Thread(this::run,"MOA-Update-869");t.start();
  }
  void progress(String s,int percent){h.post(()->{if(finished.get()||a.isDestroyed())return;label.setText(s);bar.setIndeterminate(percent<0);if(percent>=0)bar.setProgress(percent);});}
  void check(long deadline)throws IOException{require(!cancelled.get(),"사용자가 취소했습니다.");require(SystemClock.elapsedRealtime()<deadline,"다운로드 또는 설치 준비 시간 초과");}
  void run(){PackageInstaller installer=app.getPackageManager().getPackageInstaller();long deadline=SystemClock.elapsedRealtime()+600000;try{
    phase="배포 정보";version=m.getLong("versionCode");bytes=m.getLong("bytes");String expected=m.getString("sha256"),url=m.getString("apkUrl");
    require(PKG.equals(m.getString("packageName"))&&CERT.equals(m.getString("signerSha256"))&&m.getBoolean("published"),"배포 정보 불일치");
    require(version>app.getPackageManager().getPackageInfo(PKG,0).getLongVersionCode()&&version<=Integer.MAX_VALUE,"버전 불일치");
    require(bytes>0&&bytes<=LIMIT&&expected.matches("[0-9a-f]{64}")&&url.equals(ROOT+version+".apk"),"다운로드 정보 불일치");
    require(app.getCacheDir().getUsableSpace()>2*bytes+32L*1024*1024,"저장 공간 부족");
    temp=File.createTempFile("moa-update-"+version+"-",".apk",app.getCacheDir());
    phase="다운로드";progress("R"+version+" 다운로드 연결 중",-1);
    conn=(HttpURLConnection)new URL(url+"?moa="+System.currentTimeMillis()).openConnection();conn.setConnectTimeout(15000);conn.setReadTimeout(30000);conn.setUseCaches(false);conn.setInstanceFollowRedirects(false);conn.setRequestProperty("Cache-Control","no-cache");conn.setRequestProperty("Accept-Encoding","identity");
    require(conn.getResponseCode()==200,"HTTP "+conn.getResponseCode());
    long declared=conn.getContentLengthLong();require(declared<0||declared==bytes,"서버 파일 크기 불일치");
    MessageDigest digest=MessageDigest.getInstance("SHA-256");long done=0,last=0;byte[] buffer=new byte[65536];
    try(InputStream in=conn.getInputStream();FileOutputStream out=new FileOutputStream(temp)){for(int n;(n=in.read(buffer))!=-1;){check(deadline);if(n==0)continue;require(n<=bytes-done,"파일 크기 초과");out.write(buffer,0,n);digest.update(buffer,0,n);done+=n;if(SystemClock.elapsedRealtime()-last>200){last=SystemClock.elapsedRealtime();progress(String.format(java.util.Locale.ROOT,"다운로드 %.1f / %.1f MB",done/1000000.0,bytes/1000000.0),(int)(100*done/bytes));}}out.getFD().sync();}
    conn.disconnect();conn=null;require(done==bytes&&expected.equals(hex(digest.digest())),"파일 크기 또는 SHA-256 불일치");check(deadline);
    phase="서명 검증";progress("다운로드 완료 · 원본 서명 확인 중",100);
    PackageInfo p=app.getPackageManager().getPackageArchiveInfo(temp.getAbsolutePath(),PackageManager.GET_SIGNING_CERTIFICATES);
    require(p!=null&&PKG.equals(p.packageName)&&p.getLongVersionCode()==version&&p.signingInfo!=null,"APK 패키지/버전 불일치");
    Signature[] sig=p.signingInfo.getApkContentsSigners();require(sig!=null&&sig.length==1&&CERT.equals(cert(sig[0])),"원본 서명 불일치");check(deadline);
    phase="설치 준비";PackageInstaller.SessionParams sp=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);sp.setAppPackageName(PKG);sp.setSize(bytes);if(Build.VERSION.SDK_INT>=31)sp.setRequireUserAction(PackageInstaller.SessionParams.USER_ACTION_REQUIRED);
    sid=installer.createSession(sp);progress("검증 성공 · Android 설치 파일 전달 중",0);
    try(PackageInstaller.Session session=installer.openSession(sid);InputStream in=new FileInputStream(temp)){
     long copied=0;last=0;try(OutputStream out=session.openWrite("base.apk",0,bytes)){for(int n;(n=in.read(buffer))!=-1;){check(deadline);if(n==0)continue;out.write(buffer,0,n);copied+=n;if(SystemClock.elapsedRealtime()-last>200){last=SystemClock.elapsedRealtime();progress("Android 설치 파일 전달 중",(int)(100*copied/bytes));}}session.fsync(out);}
     require(copied==bytes,"설치 파일 전달 불일치");check(deadline);
     String action=PKG+".UPDATE869."+java.util.UUID.randomUUID();
     receiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){int status=i.getIntExtra(PackageInstaller.EXTRA_STATUS,PackageInstaller.STATUS_FAILURE);if(status==PackageInstaller.STATUS_PENDING_USER_ACTION){confirmation=Build.VERSION.SDK_INT>=33?i.getParcelableExtra(Intent.EXTRA_INTENT,Intent.class):(Intent)i.getParcelableExtra(Intent.EXTRA_INTENT);if(confirmation==null){finish("Android 설치 승인 화면 정보 없음",true);return;}h.post(()->{if(finished.get()||a.isDestroyed())return;label.setText("검증 완료 · Android 설치 승인을 눌러주세요");bar.setProgress(100);bar.setIndeterminate(false);dialog.getButton(-1).setEnabled(true);if(a.hasWindowFocus())openApproval();});}else if(status==PackageInstaller.STATUS_SUCCESS){finish("설치 완료",false);}else{finish("Android 설치 실패 ("+status+") · "+i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),true);}}};
     IntentFilter filter=new IntentFilter(action);if(Build.VERSION.SDK_INT>=33)app.registerReceiver(receiver,filter,Context.RECEIVER_NOT_EXPORTED);else app.registerReceiver(receiver,filter);
     Intent intent=new Intent(action).setPackage(PKG);callback=PendingIntent.getBroadcast(app,sid,intent,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);
     phase="설치 승인";check(deadline);progress("Android 설치 승인 응답 대기 중",100);committed=true;session.commit(callback.getIntentSender());
     h.postDelayed(()->{if(!finished.get()&&confirmation==null)finish("설치 승인 응답이 도착하지 않았습니다. 다시 시도하세요.",true);},60000);
     h.postDelayed(()->{if(!finished.get())finish("설치 승인 시간이 초과되었습니다. 다시 시도하세요.",true);},300000);
    }
   }catch(Exception|LinkageError e){finish(phase+" 실패 · "+(e.getMessage()==null?e.getClass().getSimpleName():e.getMessage()),true);}finally{if(conn!=null)conn.disconnect();if(temp!=null)temp.delete();}
  }
  void openApproval(){Intent i=confirmation;if(i==null)return;try{a.startActivity(i);label.setText("Android 설치 화면에서 업데이트를 승인하세요.");}catch(Exception e){label.setText("설치 승인 화면을 열 수 없음 · "+e.getClass().getSimpleName());}}
  void finish(String text,boolean failure){if(!finished.compareAndSet(false,true))return;try{if(receiver!=null)app.unregisterReceiver(receiver);}catch(Exception ignored){}if(callback!=null)callback.cancel();if(failure&&sid>=0){try{app.getPackageManager().getPackageInstaller().abandonSession(sid);}catch(Exception ignored){}}RUNNING.set(false);h.post(()->{if(a.isDestroyed()||a.isFinishing())return;if(dialog!=null)dialog.dismiss();show(a,failure?"모아 업데이트 상태":"모아 업데이트",text);});}
 }
 private MoaUpdate869(){}
}
