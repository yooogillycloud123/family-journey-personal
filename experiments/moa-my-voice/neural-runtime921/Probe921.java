package com.moa.neuraltest;
import android.app.*;
import android.content.*;
import android.os.*;
import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;
public final class Probe921 extends Instrumentation {
 public static final class Screen extends Activity {}
 final ArrayList<String> evidence=new ArrayList<>();
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 static Method method(Class<?> c,String n,Class<?>... types)throws Exception{Method m=c.getDeclaredMethod(n,types);m.setAccessible(true);return m;}
 static void check(boolean b,String s){if(!b)throw new AssertionError(s);}
 void report(String s){evidence.add(s);android.util.Log.i("MOA_R921",s);}
 @Override public void onStart(){Bundle result=new Bundle();Screen screen=null;Object voice=null,second=null;Class<?> cls=null;try{
  Intent intent=new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);screen=(Screen)startActivitySync(intent);final Screen a=screen;
  Class<?> study=Class.forName("com.juhyeon.familyjournea.myvoice.HostStudy");
  JSONObject state=new JSONObject().put("jobs",new JSONObject()).put("cards",new JSONArray().put(new JSONObject().put("korean","sample-one")).put(new JSONObject().put("korean","sample-two")));
  method(study,"save",Context.class,JSONObject.class).invoke(null,a,state);
  String key="card:"+method(study,"hash",String.class).invoke(null,"sample-one");
  method(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,key,"sample");
  JSONArray visible=(JSONArray)method(study,"cards",Context.class).invoke(null,a);check(visible.length()==1&&visible.getJSONObject(0).getString("korean").equals("sample-two"),"trash filtering");
  JSONObject saved=(JSONObject)method(study,"load",Context.class).invoke(null,a);check(saved.getJSONArray("cards").length()==2,"original card preserved");
  method(study,"restoreStudy",Context.class,String.class).invoke(null,a,key);check(((JSONArray)method(study,"cards",Context.class).invoke(null,a)).length()==2,"restore");
  String rec="recording:"+String.join("",Collections.nCopies(64,"a"));method(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,rec,"recording");
  check(((JSONObject)method(study,"trashed",Context.class).invoke(null,a)).has(rec),"recording tombstone");check(((JSONArray)method(study,"cards",Context.class).invoke(null,a)).length()==2,"recording trash preserves shared cards");method(study,"restoreStudy",Context.class,String.class).invoke(null,a,rec);report("TRASH_ATOMIC_RESTORE_PASS");
  Class<?> saved925=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceSaved925");Constructor<?> shelfCtor=saved925.getDeclaredConstructor(Context.class);shelfCtor.setAccessible(true);Object shelf=shelfCtor.newInstance(a);Method save925=method(saved925,"save",String.class,String.class,String.class,String.class),list925=method(saved925,"list",String.class);
  String g=(String)save925.invoke(shelf,"문법","I mean","I mean, it takes time.","A phrase to clarify.");
  check(g.equals(save925.invoke(shelf,"문법","I mean","I mean, it takes time.","A phrase to clarify.")),"idempotent save");
  save925.invoke(shelf,"회화 표현","I mean","I mean","Clarify.");
  save925.invoke(shelf,"발음 학습","What are you going to do?","What are you going to do?","What are you gonna do?");
  Object reopenedShelf=shelfCtor.newInstance(a);check(((List<?>)list925.invoke(reopenedShelf,"")).size()==3&&((List<?>)list925.invoke(reopenedShelf,"문법")).size()==1,"saved category persistence");
  check((Boolean)method(saved925,"remove",String.class).invoke(reopenedShelf,g)&&((List<?>)list925.invoke(shelf,"문법")).isEmpty(),"explicit saved item removal");
  check(((JSONArray)method(study,"cards",Context.class).invoke(null,a)).length()==2,"shelf separate from source");report("R925_SAVED_STUDY_DEDUP_PERSISTENCE_AND_CATEGORY_PASS");
  cls=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceNeural911");Class<?> listener=Class.forName(cls.getName()+"$Listener");
  a.getSharedPreferences("moa_neural911",0).edit().putBoolean("enabled",true).putString("voice","af_heart").commit();
  Constructor<?> ctor=cls.getDeclaredConstructor(Activity.class,listener);ctor.setAccessible(true);
  final long[] first={0};final int[] ranges={0},last={-1};final boolean[] failed={false};final CountDownLatch[] latch={new CountDownLatch(1)};
  Object cb=Proxy.newProxyInstance(listener.getClassLoader(),new Class[]{listener},(o,m,x)->{switch(m.getName()){case "fallback":failed[0]=true;return false;case "range":if(first[0]==0)first[0]=SystemClock.elapsedRealtime();int lo=(Integer)x[1],hi=(Integer)x[2];if(lo<last[0]||hi<=lo)failed[0]=true;last[0]=lo;ranges[0]++;return null;case "done":latch[0].countDown();return null;case "error":failed[0]=true;latch[0].countDown();return null;default:return null;}});
  voice=ctor.newInstance(a,cb);String text="What are you going to do?";String spoken="What are you gonna do?";
  long begin=SystemClock.elapsedRealtime();method(cls,"prepare",String.class).invoke(voice,text);Method status=method(cls,"status");String value="";
  while(SystemClock.elapsedRealtime()-begin<420000){value=(String)status.invoke(voice);if(value.contains("준비 완료")||value.contains("실패"))break;SystemClock.sleep(250);}
  check(value.contains("준비 완료"),"preparation: "+value+" / "+a.getSharedPreferences("moa_neural911",0).getString("last_diag917",""));
  check((Boolean)method(cls,"practiceReady",String.class).invoke(voice,text),"original cached");
  check((Boolean)method(cls,"practiceReady",String.class).invoke(voice,spoken),"variant cached");
  File dir=new File(a.getNoBackupFilesDir(),"neural_pcm917");File[] files=dir.listFiles((d,n)->n.endsWith(".pcm"));check(files!=null&&files.length==2,"separate persistent segments");
  report("ORIGINAL_VARIANT_PREFETCH_PASS ms="+(SystemClock.elapsedRealtime()-begin));
  long start=SystemClock.elapsedRealtime();
  check((Boolean)method(cls,"practicePlay",String.class,String.class,float.class).invoke(voice,text,"qa-normal",1f),"original play accepted");
  check(latch[0].await(90,TimeUnit.SECONDS)&&!failed[0]&&ranges[0]>1,"original neural stream");long normal=SystemClock.elapsedRealtime()-start;
  check(first[0]>0&&first[0]-start<5000,"original cache warm start");report("ORIGINAL_NEURAL_PLAY_PASS first_ms="+(first[0]-start)+" total_ms="+normal);
  first[0]=0;ranges[0]=0;last[0]=-1;failed[0]=false;latch[0]=new CountDownLatch(1);start=SystemClock.elapsedRealtime();
  check((Boolean)method(cls,"practicePlay",String.class,String.class,float.class).invoke(voice,text,"qa-slow",.8f),"slow play accepted");
  check(latch[0].await(90,TimeUnit.SECONDS)&&!failed[0]&&ranges[0]>1,"slow neural stream");long slow=SystemClock.elapsedRealtime()-start;
  check(slow>normal*1.05,"slow speed not applied: "+slow+" vs "+normal);report("SLOW_NEURAL_PLAY_PASS total_ms="+slow);
  method(cls,"close").invoke(voice);voice=null;
  second=ctor.newInstance(a,cb);first[0]=0;ranges[0]=0;last[0]=-1;failed[0]=false;latch[0]=new CountDownLatch(1);start=SystemClock.elapsedRealtime();
  check((Boolean)method(cls,"practicePlay",String.class,String.class,float.class).invoke(second,spoken,"qa-spoken",1f),"variant play accepted");
  check(latch[0].await(90,TimeUnit.SECONDS)&&!failed[0]&&ranges[0]>1,"variant neural stream");
  check(first[0]>0&&first[0]-start<5000,"variant cache reopen start");report("VARIANT_NEURAL_REOPEN_PASS first_ms="+(first[0]-start));
  first[0]=0;ranges[0]=0;last[0]=-1;failed[0]=false;latch[0]=new CountDownLatch(1);
  check((Boolean)method(cls,"practicePlay",String.class,String.class,float.class).invoke(second,spoken,"qa-fast",1.1f),"fast play accepted");
  check(latch[0].await(90,TimeUnit.SECONDS)&&!failed[0]&&ranges[0]>1,"fast neural stream / "+a.getSharedPreferences("moa_neural911",0).getString("last_diag917","")+" / ranges="+ranges[0]);report("FAST_NEURAL_PLAY_PASS");
  // Exact production cached clips: combine two previously prepared sentences into one output track.
  String multi=text+" "+spoken;first[0]=0;ranges[0]=0;last[0]=-1;failed[0]=false;latch[0]=new CountDownLatch(1);start=SystemClock.elapsedRealtime();
  check((Boolean)method(cls,"practicePlay",String.class,String.class,float.class).invoke(second,multi,"qa-continuous",1f),"continuous multi-sentence accepted");
  check(latch[0].await(90,TimeUnit.SECONDS)&&!failed[0]&&ranges[0]>3&&last[0]>text.length(),"multi sentence continuous audio and offsets");
  SharedPreferences diag925=a.getSharedPreferences("moa_neural911",0);check(diag925.getInt("segments925",0)==2&&diag925.getString("last_diag917","").startsWith("CONTINUOUS_PLAYBACK_OK"),"one continuous stream");
  report("R925_MULTI_SENTENCE_CONTINUOUS_PASS first_ms="+(first[0]-start)+" underrun="+diag925.getInt("underrun925",-1));
  first[0]=0;ranges[0]=0;last[0]=-1;failed[0]=false;latch[0]=new CountDownLatch(1);
  final Object coldVoice=second;final Method coldPlay=method(cls,"play",String.class,int.class,String.class);final boolean[] coldAccepted={false};final Throwable[] coldFailure={null};
  String cold="Please close the window before you leave.";check(!(Boolean)method(cls,"practiceReady",String.class).invoke(second,cold),"must be uncached");
  runOnMainSync(()->{try{coldAccepted[0]=(Boolean)coldPlay.invoke(coldVoice,cold,0,"qa-cold-auto");}catch(Throwable t){coldFailure[0]=t;}});
  if(coldFailure[0]!=null)throw new AssertionError("cold UI invocation",coldFailure[0]);check(coldAccepted[0]&&!failed[0],"cold selected neural accepted");
  check(latch[0].await(180,TimeUnit.SECONDS)&&!failed[0]&&ranges[0]>1,"cold automatic completion without legacy or second tap");
  report("R929_COLD_SINGLE_TAP_NEURAL_NO_LEGACY_PASS");
  Class<?> lessons=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceLesson929");List<?> cards929=(List<?>)method(lessons,"find",String.class).invoke(null,"I mean, you know, it takes time.");
  check(cards929.size()==2,"source matched cards only");
  Method saveLesson=method(saved925,"saveLesson",cards929.get(0).getClass());Object one=cards929.get(0),two=cards929.get(1);
  check(saveLesson.invoke(shelf,one).equals(saveLesson.invoke(shelf,one)),"same expression duplicate");
  saveLesson.invoke(shelf,two);List<?> saved929=(List<?>)list925.invoke(shelfCtor.newInstance(a),"문법");check(saved929.size()==2,"individual cards distinct");
  for(Object card:saved929){JSONObject o=(JSONObject)card;check(o.optBoolean("lesson929")&&!o.optString("answer").isEmpty()&&!o.optString("question").isEmpty()&&!o.optString("usage").isEmpty(),"full interactive lesson payload");}
  report("R929_PRACTICAL_LESSON_SEPARATE_PERSISTENCE_PASS");
  result.putString("stream","\n"+String.join("\n",evidence)+"\nR929_RUNTIME_PASS\n");finish(-1,result);
 }catch(Throwable t){result.putString("stream","\n"+String.join("\n",evidence)+"\nR929_RUNTIME_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}
 finally{try{if(voice!=null)method(cls,"close").invoke(voice);if(second!=null)method(cls,"close").invoke(second);}catch(Exception ignored){}if(screen!=null)screen.finish();}
 }
}
