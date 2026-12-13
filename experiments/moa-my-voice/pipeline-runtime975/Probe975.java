package com.moa.pipelineqa;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import android.webkit.*;import java.util.*;import java.lang.reflect.*;import java.util.concurrent.atomic.AtomicReference;import org.json.*;
public final class Probe975 extends Instrumentation{
 public static final class Screen extends Activity{}
 static Class<?> cl(String n)throws Exception{return Class.forName("com.juhyeon.familyjournea.myvoice."+n);}
 static Method m(Class<?> c,String n,Class<?>...p)throws Exception{Method x=c.getDeclaredMethod(n,p);x.setAccessible(true);return x;}
 static Field f(Class<?> c,String n)throws Exception{Field x=c.getDeclaredField(n);x.setAccessible(true);return x;}
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle out=new Bundle();Screen a=null;try{a=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));final Screen screen=a;AtomicReference<Throwable> error=new AtomicReference<>();Class<?> center=cl("StudyCenter973");runOnMainSync(()->{try{
 screen.setContentView(new LinearLayout(screen));screen.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
 JSONObject diary=(JSONObject)m(center,"entry",String.class,String.class,String.class,String.class,String.class,String.class,JSONArray.class,JSONArray.class).invoke(null,"diary:2026-12-13|1","일기","공원 fixture","2026-12-13","Hello <world>","안녕",new JSONArray(),new JSONArray());
 JSONObject recording=(JSONObject)m(center,"entry",String.class,String.class,String.class,String.class,String.class,String.class,JSONArray.class,JSONArray.class).invoke(null,"recording:"+"a".repeat(64),"녹음","녹음 fixture","2026-12-12","Could you wait?","기다려",new JSONArray(),new JSONArray());
 JSONObject saved=(JSONObject)m(center,"entry",String.class,String.class,String.class,String.class,String.class,String.class,JSONArray.class,JSONArray.class).invoke(null,"saved:fixture","저장 표현","저장 fixture","2026-12-11","right away","즉시",new JSONArray(),new JSONArray());
 m(center,"open",Activity.class).invoke(null,screen);Object s=f(center,"active").get(null);ok(s!=null,"actual common center opens");Map<String,JSONObject> rows=(Map<String,JSONObject>)f(center,"rows").get(s);for(JSONObject v:Arrays.asList(diary,recording,saved))rows.put(v.getString("key"),v);
 m(center,"draw").invoke(s);ListView list=(ListView)f(center,"list").get(s);ok(list.getAdapter().getCount()==1,"default curated shelf excludes unsaved sources");
 diary.put("favorite",true);ok((Boolean)m(center,"setRecordingKept",Context.class,String.class,boolean.class).invoke(null,screen,"a".repeat(64),true),"recording save committed");m(center,"draw").invoke(s);ok(list.getAdapter().getCount()==3,"diary favorite, recording keep and saved expression together");
 ok((Boolean)m(center,"recordingKept",Context.class,String.class).invoke(null,screen,"a".repeat(64)),"persisted recording favorite");
 m(center,"setRecordingKept",Context.class,String.class,boolean.class).invoke(null,screen,"a".repeat(64),false);m(center,"draw").invoke(s);ok(list.getAdapter().getCount()==2,"unkeep hides only curated row");ok(rows.size()==3,"source preserved");
 f(center,"keptOnly").setBoolean(s,false);m(center,"draw").invoke(s);ok(list.getAdapter().getCount()==3,"all source tab remains complete");
 EditText q=(EditText)f(center,"query").get(s);q.setText("Could you");ok(list.getAdapter().getCount()==1,"cross-source search");q.setText("");Spinner filter=(Spinner)f(center,"filter").get(s);filter.setSelection(1);m(center,"draw").invoke(s);ok(list.getAdapter().getCount()==1,"diary filter");
 String html=(String)m(center,"html",JSONObject.class).invoke(null,new JSONObject().put("id","fixture").put("items",new JSONArray().put(diary).put(recording)));ok(html.contains("Hello &lt;world&gt;")&&html.contains("Could you wait?")&&html.contains("교재 번호 fixture"),"print escaped exact snapshot includes both sources");
 AlertDialog d=(AlertDialog)f(center,"dialog").get(s);ok(d.isShowing(),"actual dialog showing");m(center,"close").invoke(s);
 }catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());out.putString("stream","\nR975_CURATED_DEFAULT_SAVE_UNSAVE_ALL_SEARCH_PRINT_PASS (synthetic rows)\n");finish(-1,out);}catch(Throwable e){out.putString("stream","\nR975_FAIL "+android.util.Log.getStackTraceString(e));finish(0,out);}finally{if(a!=null)a.finish();}}
}