package com.juhyeon.familyjournea.myvoice;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.*;
import android.webkit.WebView;
import java.io.IOException;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.*;

/** Same APK, already-authorized gallery engine and AI785 ownership lock.
 *  No second OAuth, token export, copied credential store, new endpoint or API-key fallback.
 *  Exact class contract is checked against the preserved APK in CI. */
final class GalleryPlanBridge {
 private static final String OWNER="com.juhyeon.familyjournea.ai.MoaInline755";
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static Class<?> type()throws Exception{return Class.forName(OWNER);}
 private static Field field(String name)throws Exception{Field f=type().getDeclaredField(name);f.setAccessible(true);return f;}
 private static Method method(String name,Class<?>... params)throws Exception{Method m=type().getDeclaredMethod(name,params);m.setAccessible(true);return m;}
 private static Object invoke(Object o,String name,Class<?>[] types,Object... args)throws Exception{
  try{return method(name,types).invoke(o,args);}
  catch(InvocationTargetException e){Throwable t=e.getCause();if(t instanceof Exception)throw(Exception)t;throw new IOException("PLAN_SHARED_ENGINE_UNAVAILABLE",t); }
 }
 private static Object invoke(Object o,String name)throws Exception{return invoke(o,name,new Class<?>[0]);}
 private static AtomicBoolean lock()throws Exception{return(AtomicBoolean)field("AI785").get(null);}
 private static final class Lease implements AutoCloseable{
  final WebView view;final Object engine;
  Lease(Context c)throws Exception{
   java.util.concurrent.atomic.AtomicReference<WebView> created=new java.util.concurrent.atomic.AtomicReference<>();FutureTask<WebView> task=new FutureTask<>(()->{WebView w=new WebView(c.getApplicationContext());created.set(w);return w;});if(Looper.myLooper()==Looper.getMainLooper())task.run();else if(!MAIN.post(task))throw new IOException("PLAN_SHARED_ENGINE_UNAVAILABLE");try{view=task.get(20,TimeUnit.SECONDS);}catch(Exception e){MAIN.post(()->{WebView w=created.getAndSet(null);if(w!=null)try{w.destroy();}catch(Exception ignored){}});if(e instanceof InterruptedException)Thread.currentThread().interrupt();throw new IOException("PLAN_SHARED_ENGINE_UNAVAILABLE",e);}
   try{Constructor<?> ct=type().getDeclaredConstructor(WebView.class);ct.setAccessible(true);engine=ct.newInstance(view);}
   catch(Exception e){MAIN.post(view::destroy);throw new IOException("PLAN_SHARED_ENGINE_UNAVAILABLE",e); }
  }
  String identity()throws Exception{
   JSONObject saved=(JSONObject)invoke(engine,"load");
   if(saved==null||!HostPlan.allowed(saved))throw new IOException("PLAN_AUTH_REQUIRED");
   field("session").set(engine,saved);
   if(!Boolean.TRUE.equals(invoke(engine,"authorized")))throw new IOException("PLAN_AUTH_REQUIRED");
   return HostStudy.hash(GalleryPlanContract.accountBinding(saved.optString("client_id"),saved.optString("sub")));
  }
  Set<String> catalog()throws Exception{
   invoke(engine,"catalog");Object raw=field("models").get(engine);
   if(!(raw instanceof Set))throw new IOException("PLAN_SHARED_ENGINE_UNAVAILABLE");
   Set<String> models=new TreeSet<>();for(Object x:(Set<?>)raw)if(x instanceof String&&!((String)x).isEmpty())models.add((String)x);
   return models;
  }
  public void close(){
   try{field("closed").setBoolean(engine,true);field("session").set(engine,null);Object worker=field("worker").get(engine);if(worker instanceof ExecutorService)((ExecutorService)worker).shutdown();}catch(Exception ignored){}
   MAIN.post(()->{try{view.destroy();}catch(Exception ignored){}});
  }
 }
 static String account(Context c)throws Exception{
  try(Lease l=new Lease(c)){return l.identity();}
  catch(Exception e){throw new IOException(GalleryPlanContract.safeError(e.getMessage(),true),e);}
 }
 static JSONArray models(Context c)throws Exception{
  AtomicBoolean a=lock();if(!a.compareAndSet(false,true))throw new IOException("PLAN_ENGINE_BUSY");
  try(Lease l=new Lease(c)){l.identity();JSONArray list=new JSONArray();for(String s:l.catalog())list.put(new JSONObject().put("slug",s).put("display_name",s));return list;}
  catch(Exception e){throw new IOException(GalleryPlanContract.safeError(e.getMessage(),true),e);}
  finally{a.set(false);}
 }
 static String generate(Context c,String account,String model,String text,HostPlan.SendGate gate)throws Exception{
  AtomicBoolean a=lock();if(!a.compareAndSet(false,true))throw new IOException("PLAN_ENGINE_BUSY");boolean called=false;
  try(Lease l=new Lease(c)){
   HostPlan.require(account.equals(l.identity()),"PLAN_ACCOUNT_CHANGED");
   HostPlan.require(l.catalog().contains(model),"MODEL_NOT_AVAILABLE");
   HostPlan.require(account.equals(l.identity()),"PLAN_ACCOUNT_CHANGED");
   JSONObject body=new JSONObject().put("model",model).put("store",false).put("stream",true)
    .put("instructions",VoiceExpressionPrompt.CLOUD+KnowledgeAuto989.promptHints(c,text))
    .put("input",new JSONArray().put(new JSONObject().put("role","user").put("content",new JSONArray().put(new JSONObject().put("type","input_text").put("text",text)))));
   if(Thread.currentThread().isInterrupted())throw new IOException("PLAN_PAUSED");
   gate.check();called=true;
   return(String)invoke(l.engine,"infer",new Class<?>[]{JSONObject.class},body);
  }catch(Exception e){VoiceAi943Diag.save(c,called?"AFTER_SEND_GATE":"PREFLIGHT",e);throw new IOException(GalleryPlanContract.safeError(e.getMessage(),!called),e);}
  finally{a.set(false);}
 }
 static String generate(Context c,String account,String model,String text,String custom,HostPlan.SendGate gate)throws Exception{
  AtomicBoolean a=lock();if(!a.compareAndSet(false,true))throw new IOException("PLAN_ENGINE_BUSY");boolean called=false;
  try(Lease l=new Lease(c)){
   HostPlan.require(account.equals(l.identity()),"PLAN_ACCOUNT_CHANGED");
   HostPlan.require(l.catalog().contains(model),"MODEL_NOT_AVAILABLE");
   HostPlan.require(account.equals(l.identity()),"PLAN_ACCOUNT_CHANGED");
   JSONObject body=new JSONObject().put("model",model).put("store",false).put("stream",VoiceTransport1009.stream())
    .put("instructions",custom==null?VoiceExpressionPrompt.CLOUD+KnowledgeAuto989.promptHints(c,text):custom)
    .put("input",new JSONArray().put(new JSONObject().put("role","user").put("content",new JSONArray().put(new JSONObject().put("type","input_text").put("text",text)))));
   if(Thread.currentThread().isInterrupted())throw new IOException("PLAN_PAUSED");
   gate.check();called=true;
   return(String)invoke(l.engine,"infer",new Class<?>[]{JSONObject.class},body);
  }catch(Exception e){VoiceAi943Diag.save(c,called?"AFTER_SEND_GATE":"PREFLIGHT",e);throw new IOException(VoiceTransport1009.safeCode(e,!called),e);}
  finally{a.set(false);}
 }
 static SharedPreferences background(Context c){return c.getSharedPreferences("moa.study.scheduler.v785",Context.MODE_PRIVATE);}
 static boolean charge(Context c){return background(c).getBoolean("charge",false);}
 static boolean wifi(Context c){return background(c).getBoolean("wifi",false);}
}
