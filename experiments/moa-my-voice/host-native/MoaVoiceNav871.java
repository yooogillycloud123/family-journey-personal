package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.webkit.*;
import android.os.*;
import android.net.Uri;
import android.view.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
import org.json.JSONObject;
import java.io.File;
public final class MoaVoiceNav871 {
 private final Activity a; private final WebView w;
 private static final java.util.concurrent.ExecutorService METRICS=java.util.concurrent.Executors.newSingleThreadExecutor();
 private static final java.util.concurrent.atomic.AtomicBoolean refreshing=new java.util.concurrent.atomic.AtomicBoolean();
 private static volatile String cachedMetrics="{}";private static volatile long checkedAt,reconciledAt931;
 private void refreshMetrics(){if(SystemClock.elapsedRealtime()-checkedAt<2500||!refreshing.compareAndSet(false,true))return;Context c=a.getApplicationContext();METRICS.execute(()->{try{JSONObject metrics=HostLocalJob.metrics(c);JSONObject recent=HostLocalJob.latestSavedDraft(c);metrics.put("pipelineCounts957",HostGptInbox.pipelineCounts957(c));metrics.put("latestPipeline931",HostGptInbox.pipelineState931(c,recent.optString("id"))).put("fullAuto931",HostGptInbox.full(c)).put("aiReady931",HostAiJob.automaticAllowed(c));cachedMetrics=metrics.toString();if(SystemClock.elapsedRealtime()-reconciledAt931>30000){reconciledAt931=SystemClock.elapsedRealtime();try{HostLocalJob.kickAfterSave(c);if(HostGptInbox.full(c)){HostGptInbox.collectFull(c);if(HostAiJob.automaticAllowed(c))HostAiJob.schedule(c);}}catch(Exception e){HostAiJob.status(c,"SCHEDULE_FAILED");}}}catch(Exception|LinkageError e){cachedMetrics="{}";}finally{checkedAt=SystemClock.elapsedRealtime();refreshing.set(false);}});}
 @JavascriptInterface public void toggleAuto(){a.runOnUiThread(()->{if(!local(w)||a.isDestroyed()||a.isFinishing())return;boolean on=HostLocalJob.enabled(a);new AlertDialog.Builder(a).setTitle(on?"자동 분석 끄기":"충전 중 자동 분석").setMessage(on?"새 자동 분석을 중지합니다. 녹음과 기존 자료는 보존됩니다.":"동의받은 생활 녹음을 충전 중 기기 안에서 자동 분석합니다. 외부 AI에는 전송하지 않습니다.").setNegativeButton("취소",null).setPositiveButton(on?"끄기":"동의 · 켜기",(d,x)->{try{HostLocalJob.configure(a,!on);if(!on)HostLocalJob.kick(a);checkedAt=0;}catch(Exception e){android.widget.Toast.makeText(a,"자동 분석 설정 실패 · "+e.getMessage(),1).show();}}).show();});}

 @JavascriptInterface public void toggleGpt(){a.runOnUiThread(()->{
  if(!local(w)||a.isDestroyed()||a.isFinishing())return;boolean on=HostGptInbox.full(a);
  boolean consent=HostGptInbox.fullConsent(a);Runnable change=()->METRICS.execute(()->{try{
   if(on){HostGptInbox.configure(a,false);}else{HostGptInbox.enableFull(a);if(!HostLocalJob.enabled(a))HostLocalJob.configure(a,true);HostGptInbox.collectFull(a);}
   HostLocalJob.refreshConstraints(a);if(!on){HostLocalJob.kick(a);HostLocalJob.kickAfterSave(a);if(HostAiJob.automaticAllowed(a))HostAiJob.schedule(a);}
  }catch(Exception e){a.runOnUiThread(()->android.widget.Toast.makeText(a,"자동 학습 설정/예약 실패",1).show());}finally{checkedAt=0;}});
  if(!on&&!consent){new AlertDialog.Builder(a).setTitle("전체 발화 자동 학습 · 최초 1회").setMessage("동의받은 기존 및 신규 생활 녹음의 한국어 전사 전체를 기존 ChatGPT 학습 연결에 전송합니다. 업무·통화·미동의 대화는 제외하고 음성은 기기에 보관합니다. 기존 계정 및 사용량 확인은 유지됩니다.").setNegativeButton("취소",null).setPositiveButton("동의 · 켜기",(d,x)->change.run()).show();}
  else if(on){new AlertDialog.Builder(a).setTitle("ChatGPT 자동 학습 끄기").setMessage("신규 자동 요청을 중지합니다. 기존 학습자료는 유지되고 이미 전송된 요청은 취소를 보장하지 않습니다.").setNegativeButton("취소",null).setPositiveButton("끄기",(d,x)->change.run()).show();}else change.run();
 });}
 private MoaVoiceNav871(WebView w,Activity a){this.w=w;this.a=a;}
 public static void attach(WebView w){try{Context c=w.getContext();while(c instanceof ContextWrapper&&!(c instanceof Activity)){Context next=((ContextWrapper)c).getBaseContext();if(next==c)return;c=next;}if(c instanceof Activity){Activity owner=(Activity)c;w.addJavascriptInterface(new MoaVoiceNav871(w,owner),"MoaVoiceNav871");VoiceDiary945Hook.attach(owner,w);QuickRecord943Controls.refresh(owner);}}catch(Exception|LinkageError e){android.util.Log.w("MOA871","Voice tab bridge unavailable",e);}}
 private static boolean local(WebView w){String u=w.getUrl();if(u==null)return false;Uri x=Uri.parse(u);return "https".equals(x.getScheme())&&"familyjourney.local".equals(x.getHost())&&(x.getPort()==-1||x.getPort()==443)&&x.getUserInfo()==null&&"/web/index.html".equals(x.getPath());}
 @JavascriptInterface public void open(String mode){a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed()||!local(w))return;String dest="record";if(VoiceDashboard959.valid(mode))dest=mode;else if("settings".equals(mode)||"review".equals(mode)||"learn".equals(mode)||"start".equals(mode)||"stop".equals(mode)||"auto".equals(mode)||"advanced".equals(mode))dest=mode;try{a.startActivity(new Intent(a,MoaVoiceHostActivity.class).putExtra("voice_section",dest));}catch(Exception e){android.widget.Toast.makeText(a,"녹음 화면 진입 실패",0).show();}});}
 @JavascriptInterface public void contextCurrent945(String id,boolean video){a.runOnUiThread(()->{if(!local(w)||a.isDestroyed()||a.isFinishing())return;Uri u=VoiceDiary945Hook.selected(a);if(u==null)u=VoiceContext943.mediaUri945(id,video);if(u!=null&&VoiceContext943.readable(a,u))VoiceContext943.fromPhoto(a,u);else android.widget.Toast.makeText(a,"현재 사진·영상 접근 불가",0).show();});}
 @JavascriptInterface public void context943(String id,boolean video){a.runOnUiThread(()->{if(!local(w)||a.isDestroyed()||a.isFinishing()||id==null||!id.matches("[0-9]{1,19}"))return;try{Uri u=ContentUris.withAppendedId(video?android.provider.MediaStore.Video.Media.EXTERNAL_CONTENT_URI:android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,Long.parseLong(id));if(VoiceContext943.readable(a,u))VoiceContext943.fromPhoto(a,u);else android.widget.Toast.makeText(a,"사진·영상 접근 불가",0).show();}catch(Exception e){android.widget.Toast.makeText(a,"생활 경험 연결 실패",0).show();}});}
 @JavascriptInterface public String status(){try{if(Looper.myLooper()==Looper.getMainLooper())return statusOnUi();java.util.concurrent.FutureTask<String> task=new java.util.concurrent.FutureTask<>(this::statusOnUi);a.runOnUiThread(task);return task.get(750,java.util.concurrent.TimeUnit.MILLISECONDS);}catch(Exception e){return "{}";}}
 private String statusOnUi(){try{if(!local(w))return "{}";android.content.SharedPreferences p=a.getSharedPreferences("myvoice_state",0);String status=p.getString("status","stopped");if("recording".equals(status)&&!MyVoiceRecorderService.isRecording())status="stopped";long start=p.getLong("started_elapsed",0);long ms="recording".equals(status)&&start>0?Math.max(0,SystemClock.elapsedRealtime()-start):0;File[] files=new File(a.getNoBackupFilesDir(),"myvoice_capture").listFiles((d,n)->n.endsWith(".wav"));refreshMetrics();return new JSONObject(cachedMetrics).put("status",status).put("elapsed",ms).put("elapsedKnown",start>0).put("recordings",files==null?0:files.length).put("auto",HostLocalJob.enabled(a)).toString();}catch(Exception e){return "{}";}}
 public static boolean handle(Activity a,String op){if(!"moaVoiceOpen871".equals(op))return false;a.runOnUiThread(()->{try{WebView w=find(a.getWindow().getDecorView());if(w!=null&&local(w)&&!a.isFinishing()&&!a.isDestroyed())a.startActivity(new Intent(a,MoaVoiceHostActivity.class));}catch(Exception e){android.widget.Toast.makeText(a,"녹음 화면 열기 실패",0).show();}});return true;}
 private static WebView find(View v){if(v instanceof WebView)return(WebView)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){WebView w=find(g.getChildAt(i));if(w!=null)return w;}}return null;}
}
