package com.juhyeon.familyjournea.myvoice;
import android.content.*;
import android.os.*;
import android.webkit.*;
import org.json.*;
import java.io.*;
import java.lang.reflect.*;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
/** Own-app adapter to the existing authorized native AI engine. No credential copying or new endpoints. */
final class HostGalleryEngine889 implements AutoCloseable {
 private static final String PAGE="https://familyjourney.local/__moa_voice889/index.html";
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static volatile HostGalleryEngine889 active;
 private final Context ctx;private final Thread owner;
 private AtomicBoolean lock;private boolean locked;
 private volatile WebView view;private Object engine;private Method infer;private Field cancelled,connection;
 String account="",model="";
 private HostGalleryEngine889(Context c){ctx=c.getApplicationContext();owner=Thread.currentThread();}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("myvoice_gallery_engine_v889",0);}
 static boolean selected(Context c){return "gallery".equals(prefs(c).getString("mode","gallery"));}
 static boolean legacy(Context c){return "legacy".equals(prefs(c).getString("mode","gallery"));}
 static boolean offline(Context c){return "offline".equals(prefs(c).getString("mode","gallery"));}
 static String account(Context c){return prefs(c).getString("confirmedAccount","");}
 static boolean confirmed(Context c){return selected(c)&&account(c).matches("[a-f0-9]{64}");}
 static boolean charge(Context c){return c.getSharedPreferences("moa.study.scheduler.v785",0).getBoolean("charge",false);}
 static boolean wifi(Context c){return c.getSharedPreferences("moa.study.scheduler.v785",0).getBoolean("wifi",false);}
 static void mode(Context c,String mode)throws IOException{
  HostPlan.require(Arrays.asList("gallery","legacy","offline").contains(mode),"ENGINE_MODE");
  HostPlan.require(prefs(c).edit().putString("mode",mode).commit(),"ENGINE_SETTINGS");
  if(!"gallery".equals(mode))cancelActive();
 }
 static void status(Context c,String code){prefs(c).edit().putString("last",code).apply();}
 static String status(Context c){return prefs(c).getString("last",confirmed(c)?"GALLERY_READY":"GALLERY_ONE_TIME_CONFIRMATION");}
 static String message(String code){
  switch(code){
   case "GALLERY_READY":return "기존 모아 AI 연결 확인 · 자동 생성 대기";
   case "GALLERY_ONE_TIME_CONFIRMATION":return "기존 사진·영상 AI 사용 확인 필요 (별도 로그인 없음)";
   case "GALLERY_BUSY":return "사진·영상 AI 처리 중 · 녹음은 순서 대기";
   case "GALLERY_CONNECTION_REQUIRED":return "기존 사진·영상 AI 연결/권한 확인 필요";
   case "GALLERY_ACCOUNT_CHANGED":return "기존 AI 계정 변경됨 · 재확인 필요";
   case "GALLERY_MODEL_UNAVAILABLE":return "기존 선택 모델 사용 불가 · 임의 모델 전환 없음";
   case "GALLERY_CONTRACT_MISMATCH":return "기존 AI 엔진 연결 규격 불일치 · 전송 보류";
   case "GALLERY_VIEW_TIMEOUT":return "기존 AI 설정 읽기 실패 · 전송 보류";
   case "GALLERY_PROBE_INVALID":return "기존 AI 응답 형식 검증 실패 · 전송 보류";
   case "GALLERY_PAUSED":return "기존 AI 사용 중지 · 전송 보류";
   case "GALLERY_REQUEST_UNKNOWN":return "AI 응답 미확인 · 중복 방지를 위해 자동 재전송하지 않음";
   case "PLAN_OWNER_REVIEW_REQUIRED":return "발화 동의 또는 본인 확인 필요";
   case "INVALID_CARD":return "영어 학습자료 형식 검증 실패 · 저장하지 않음";
   case "COMMITTED":return "영어 학습자료 자동 저장 완료";
   case "NO_DUE_JOB":return "생성 대기 자료 없음";
   default:return code;
  }
 }
 private static Method method(Class<?> c,String n,Class<?>...args)throws Exception{Method m=c.getDeclaredMethod(n,args);m.setAccessible(true);return m;}
 private static Field field(Class<?> c,String n)throws Exception{Field f=c.getDeclaredField(n);f.setAccessible(true);return f;}
 private static Object call(Method m,Object o,Object...a)throws Exception{try{return m.invoke(o,a);}catch(InvocationTargetException e){Throwable t=e.getCause();if(t instanceof Exception)throw (Exception)t;if(t instanceof Error)throw (Error)t;throw new IOException("GALLERY_CONTRACT_MISMATCH");}}
 private static <T> T main(Callable<T> work)throws Exception{
  if(Looper.myLooper()==Looper.getMainLooper())throw new IOException("GALLERY_WORKER_REQUIRED");
  FutureTask<T> t=new FutureTask<>(work);MAIN.post(t);
  try{return t.get(15,TimeUnit.SECONDS);}catch(Exception e){t.cancel(false);throw new IOException("GALLERY_VIEW_TIMEOUT");}
 }
 private static WebResourceResponse denied(){return new WebResourceResponse("text/plain","UTF-8",403,"Forbidden",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
 private void page()throws Exception{
  CountDownLatch ready=new CountDownLatch(1);
  main(()->{
   WebView w=new WebView(ctx);view=w;WebSettings s=w.getSettings();
   s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setCacheMode(WebSettings.LOAD_NO_CACHE);
   w.setWebViewClient(new WebViewClient(){
    @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
     if(PAGE.equals(r.getUrl().toString())&&r.isForMainFrame()){
      String html="<!doctype html><meta charset=utf-8><meta http-equiv=\"Content-Security-Policy\" content=\"default-src 'none'; script-src 'unsafe-inline'; connect-src 'none'\"><script>window.__voice889Catalog=null;window.MoaInline755={event:function(e){if(e&&e.type==='models'&&Array.isArray(e.models))window.__voice889Catalog=e.models}};</script>";
      return new WebResourceResponse("text/html","UTF-8",new ByteArrayInputStream(html.getBytes(StandardCharsets.UTF_8)));
     }return denied();
    }
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !PAGE.equals(r.getUrl().toString());}
    @Override public void onPageFinished(WebView v,String u){if(PAGE.equals(u))ready.countDown();}
   });w.loadUrl(PAGE);return null;
  });
  if(!ready.await(15,TimeUnit.SECONDS))throw new IOException("GALLERY_VIEW_TIMEOUT");
 }
 private JSONObject snapshot()throws Exception{
  CompletableFuture<JSONObject> answer=new CompletableFuture<>();
  MAIN.post(()->{WebView w=view;if(w==null||!PAGE.equals(w.getUrl())){answer.completeExceptionally(new IOException("GALLERY_VIEW_TIMEOUT"));return;}
   w.evaluateJavascript("(function(){try{return JSON.stringify({models:window.__voice889Catalog,prefs:JSON.parse(localStorage.getItem('moa.study.preferences.v771')||'{}')})}catch(e){return null}})()",v->{try{Object q=new JSONTokener(v).nextValue();if(!(q instanceof String))throw new IOException("GALLERY_VIEW_TIMEOUT");answer.complete(new JSONObject((String)q));}catch(Exception e){answer.completeExceptionally(e);}});
  });
  try{return answer.get(5,TimeUnit.SECONDS);}catch(Exception e){throw new IOException("GALLERY_VIEW_TIMEOUT");}
 }
 static HostGalleryEngine889 open(Context c)throws Exception{
  HostGalleryEngine889 a=new HostGalleryEngine889(c);
  try{a.connect();return a;}catch(Exception|LinkageError e){a.close();String code=e.getMessage();if(code==null||!code.matches("GALLERY_[A-Z_]+"))code="GALLERY_CONTRACT_MISMATCH";throw new IOException(code);}
 }
 private void connect()throws Exception{
  Class<?> cl=Class.forName("com.juhyeon.familyjournea.ai.MoaInline755");
  Class<?> scheduler=Class.forName("com.juhyeon.familyjournea.ai.MoaStudyJob785");
  if(Boolean.TRUE.equals(call(method(scheduler,"ownsWorker"),null)))throw new IOException("GALLERY_BUSY");
  lock=(AtomicBoolean)field(cl,"AI785").get(null);if(!lock.compareAndSet(false,true))throw new IOException("GALLERY_BUSY");locked=true;
  page();Constructor<?> ctor=cl.getDeclaredConstructor(WebView.class);ctor.setAccessible(true);engine=main(()->ctor.newInstance(view));
  field(cl,"background785").setBoolean(engine,true);cancelled=field(cl,"cancelled");connection=field(cl,"activeConnection");infer=method(cl,"infer",JSONObject.class);active=this;
  try{call(method(cl,"catalog"),engine);}catch(Exception e){throw new IOException("GALLERY_CONNECTION_REQUIRED");}
  // Only opaque subject hash is used for account continuity. No access or refresh token extraction.
  JSONObject session=(JSONObject)field(cl,"session").get(engine);String subject=session==null?"":session.optString("sub");
  if(subject.isEmpty())throw new IOException("GALLERY_CONNECTION_REQUIRED");account=HostStudy.hash("gallery889\n"+subject);
  JSONObject snap=null;JSONArray models=null;
  for(int i=0;i<10;i++){snap=snapshot();models=snap.optJSONArray("models");if(models!=null)break;Thread.sleep(200);}
  if(models==null||snap==null)throw new IOException("GALLERY_VIEW_TIMEOUT");
  JSONObject pref=snap.optJSONObject("prefs");if(pref==null)throw new IOException("GALLERY_VIEW_TIMEOUT");
  String[] slugs=new String[models.length()],labels=new String[models.length()];
  for(int i=0;i<models.length();i++){JSONObject m=models.getJSONObject(i);slugs[i]=m.optString("slug");labels[i]=m.optString("label");}
  model=GalleryModelChoice889.choose(pref.optString("autoModelMode781","sol"),pref.optString("model"),slugs,labels);
  if(model.isEmpty())throw new IOException("GALLERY_MODEL_UNAVAILABLE");
 }
 private String request(String text)throws Exception{
  HostPlan.require(!Thread.currentThread().isInterrupted(),"GALLERY_PAUSED");
  HostPlan.require(!text.trim().isEmpty()&&text.length()<=12000,"TEXT_LIMIT");
  JSONArray input=new JSONArray().put(new JSONObject().put("role","user").put("content",new JSONArray().put(new JSONObject().put("type","input_text").put("text",text))));
  JSONObject body=new JSONObject().put("model",model).put("instructions",VoiceExpressionPrompt.CLOUD).put("input",input).put("store",false).put("stream",true);
  try{Object o=call(infer,engine,body);if(!(o instanceof String))throw new IOException("GALLERY_REQUEST_UNKNOWN");return (String)o;}catch(Exception e){throw new IOException("GALLERY_REQUEST_UNKNOWN");}
 }
 static String confirm(Context c)throws Exception{
  // Explicit one-time confirmation; synthetic input, never family data.
  mode(c,"gallery");prefs(c).edit().remove("confirmedAccount").commit();
  try(HostGalleryEngine889 a=open(c)){
   String sample="잠깐만 기다려 줘.";String raw=a.request(sample);
   try{HostStudy.validateCloud(raw,sample);}catch(Exception e){throw new IOException("GALLERY_PROBE_INVALID");}
   HostPlan.require(prefs(c).edit().putString("confirmedAccount",a.account).putString("last","GALLERY_READY").commit(),"ENGINE_SETTINGS");
   return "기존 사진·영상 AI 실제 응답 확인 · "+a.model+" · 별도 로그인 없음";
  }catch(Exception e){status(c,e.getMessage()==null?"GALLERY_CONNECTION_REQUIRED":e.getMessage());throw e;}
 }
 String generate(JSONObject job)throws Exception{
  HostPlan.require(confirmed(ctx)&&account.equals(account(ctx))&&account.equals(job.optString("account")),"GALLERY_ACCOUNT_CHANGED");
  HostPlan.require(HostGptInbox.authorized(ctx,job),"PLAN_OWNER_REVIEW_REQUIRED");
  String raw=request(job.getString("text"));
  HostPlan.require(confirmed(ctx)&&account.equals(account(ctx))&&HostGptInbox.authorized(ctx,job)&&!Thread.currentThread().isInterrupted(),"GALLERY_PAUSED");return raw;
 }
 private void cancel(){try{if(engine!=null&&cancelled!=null)cancelled.setBoolean(engine,true);if(engine!=null&&connection!=null){Object c=connection.get(engine);if(c instanceof HttpURLConnection)((HttpURLConnection)c).disconnect();}}catch(Exception ignored){}}
 static void cancelActive(){HostGalleryEngine889 a=active;if(a!=null)a.cancel();}
 static void cancelFor(Thread t){HostGalleryEngine889 a=active;if(a!=null&&a.owner==t)a.cancel();}
 static void pause(Context c){prefs(c).edit().remove("confirmedAccount").putString("last","GALLERY_PAUSED").commit();cancelActive();}
 @Override public void close(){if(active==this)active=null;cancel();WebView w=view;view=null;if(w!=null)MAIN.post(()->{try{w.stopLoading();w.destroy();}catch(Exception ignored){}});if(locked){locked=false;lock.set(false);}}
}