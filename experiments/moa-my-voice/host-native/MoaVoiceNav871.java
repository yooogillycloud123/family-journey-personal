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
 private MoaVoiceNav871(WebView w,Activity a){this.w=w;this.a=a;}
 public static void attach(WebView w){try{Context c=w.getContext();while(c instanceof ContextWrapper&&!(c instanceof Activity)){Context next=((ContextWrapper)c).getBaseContext();if(next==c)return;c=next;}if(c instanceof Activity)w.addJavascriptInterface(new MoaVoiceNav871(w,(Activity)c),"MoaVoiceNav871");}catch(Exception|LinkageError e){android.util.Log.w("MOA871","Voice tab bridge unavailable",e);}}
 private static boolean local(WebView w){String u=w.getUrl();if(u==null)return false;Uri x=Uri.parse(u);return "https".equals(x.getScheme())&&"familyjourney.local".equals(x.getHost())&&(x.getPort()==-1||x.getPort()==443)&&x.getUserInfo()==null&&"/web/index.html".equals(x.getPath());}
 @JavascriptInterface public void open(String mode){a.runOnUiThread(()->{if(a.isFinishing()||a.isDestroyed()||!local(w))return;String dest="record";if("settings".equals(mode)||"review".equals(mode)||"learn".equals(mode)||"start".equals(mode)||"stop".equals(mode)||"auto".equals(mode))dest=mode;try{a.startActivity(new Intent(a,MoaVoiceHostActivity.class).putExtra("voice_section",dest));}catch(Exception e){android.widget.Toast.makeText(a,"녹음 화면 진입 실패",0).show();}});}
 @JavascriptInterface public String status(){try{if(Looper.myLooper()==Looper.getMainLooper())return statusOnUi();java.util.concurrent.FutureTask<String> task=new java.util.concurrent.FutureTask<>(this::statusOnUi);a.runOnUiThread(task);return task.get(750,java.util.concurrent.TimeUnit.MILLISECONDS);}catch(Exception e){return "{}";}}
 private String statusOnUi(){try{if(!local(w))return "{}";android.content.SharedPreferences p=a.getSharedPreferences("myvoice_state",0);String status=p.getString("status","stopped");if("recording".equals(status)&&!MyVoiceRecorderService.isRecording())status="stopped";long start=p.getLong("started_elapsed",0);long ms="recording".equals(status)&&start>0?Math.max(0,SystemClock.elapsedRealtime()-start):0;File[] files=new File(a.getNoBackupFilesDir(),"myvoice_capture").listFiles((d,n)->n.endsWith(".wav"));return new JSONObject().put("status",status).put("elapsed",ms).put("elapsedKnown",start>0).put("recordings",files==null?0:files.length).put("auto",HostLocalJob.enabled(a)).toString();}catch(Exception e){return "{}";}}
 public static boolean handle(Activity a,String op){if(!"moaVoiceOpen871".equals(op))return false;a.runOnUiThread(()->{try{WebView w=find(a.getWindow().getDecorView());if(w!=null&&local(w)&&!a.isFinishing()&&!a.isDestroyed())a.startActivity(new Intent(a,MoaVoiceHostActivity.class));}catch(Exception e){android.widget.Toast.makeText(a,"녹음 화면 열기 실패",0).show();}});return true;}
 private static WebView find(View v){if(v instanceof WebView)return(WebView)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){WebView w=find(g.getChildAt(i));if(w!=null)return w;}}return null;}
}
