package com.moa.pipelineqa;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.view.accessibility.*;import android.webkit.WebView;import android.widget.*;import java.lang.reflect.*;import java.util.*;import java.util.concurrent.atomic.AtomicReference;import java.util.function.*;import org.json.*;
public final class Probe971 extends Instrumentation {
 public static final class Screen extends Activity {}
 static Class<?> cl(String n)throws Exception{return Class.forName("com.juhyeon.familyjournea."+n);}
 static Method m(Class<?> c,String n,Class<?>...p)throws Exception{Method x=c.getDeclaredMethod(n,p);x.setAccessible(true);return x;}
 static Field f(Class<?> c,String n)throws Exception{Field x=c.getDeclaredField(n);x.setAccessible(true);return x;}
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 static void texts(View v,List<String> out){if(v instanceof TextView)out.add(((TextView)v).getText().toString());if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)texts(g.getChildAt(i),out);}}
 static void labels(AccessibilityNodeInfo n,List<String> out){if(n==null)return;if(n.getText()!=null)out.add(n.getText().toString());for(int i=0;i<n.getChildCount();i++)labels(n.getChild(i),out);}
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 @Override public void onStart(){Bundle result=new Bundle();Screen screen=null;try{
 screen=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 final Screen a=screen;AtomicReference<Throwable> error=new AtomicReference<>();final Object[] speech={null};final ArrayList<String> events=new ArrayList<>();
 Class<?> bridge=cl("myvoice.VoiceUnified969"), sp=cl("ai.MoaSpeech761"), gallery=cl("ai.MoaGalleryStudy769");
 final String en="Could you help me?";
 runOnMainSync(()->{try{
  a.setContentView(new LinearLayout(a));a.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED);
  a.getSharedPreferences("moa_neural911",0).edit().putBoolean("enabled",true).putBoolean("gpu919",true).putString("voice","af_bella").commit();
  JSONObject card=new JSONObject().put("spoken",en).put("written",en).put("korean","도와줄래?").put("question","Could you wait?").put("questionKo","기다려 줄래?").put("answer","Sure.").put("answerKo","그래.").put("pairs",new JSONArray().put(new JSONObject().put("en","Could you").put("ko","~해 줄래?")).put(new JSONObject().put("en","help me?").put("ko","나를 도와")));
  JSONArray guide=(JSONArray)m(bridge,"recordingGuides",JSONObject.class).invoke(null,card);
  ok(guide.length()==2&&guide.getJSONObject(0).getString("explanation").contains("Could you")&&guide.getJSONObject(1).getString("answer").equals("Sure."),"recording projection");
  Constructor<?> sc=sp.getDeclaredConstructor(Activity.class,Consumer.class);sc.setAccessible(true);speech[0]=sc.newInstance(a,(Consumer<String>)events::add);
  f(sp,"queue").set(speech[0],new JSONArray().put(new JSONObject().put("lang","en-US").put("text",en)));
  f(sp,"index").setInt(speech[0],0);f(sp,"active").setBoolean(speech[0],true);f(sp,"visible").setBoolean(speech[0],true);f(sp,"paused").setBoolean(speech[0],false);
  int epoch=f(sp,"epoch").getInt(speech[0]);ok((Boolean)m(bridge,"nativePlay",Object.class).invoke(null,speech[0]),"English queue selected neural; missing model explicit error");
  ok(f(sp,"epoch").getInt(speech[0])>epoch,"native speech epoch updated");
  f(sp,"queue").set(speech[0],new JSONArray().put(new JSONObject().put("lang","ko-KR").put("text","안녕하세요")));
  ok(!(Boolean)m(bridge,"nativePlay",Object.class).invoke(null,speech[0]),"Korean stays legacy");
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setTag("moa.unified969.reference");
  m(cl("ai.MoaGalleryLife835"),"grammar",LinearLayout.class,Activity.class,String.class).invoke(null,root,a,en);
  List<String> labels=new ArrayList<>();texts(root,labels);ok(labels.stream().anyMatch(s->s.contains("예문 듣기"))&&labels.stream().anyMatch(s->s.contains("정답 듣기")),"actual old dictionary has controls");
  Constructor<?> gc=gallery.getDeclaredConstructor(Activity.class,WebView.class);gc.setAccessible(true);Object g=gc.newInstance(a,new WebView(a));
  JSONObject diary=new JSONObject().put("en",en).put("story","Could you help me?").put("dialogue",new JSONArray().put(new JSONObject().put("pattern","[R865:READ]\n"+en+"\nCould you (부탁) → help me (도와줘).").put("question","Could you wait?").put("answer","Sure.").put("answerKo","그래.")));
  JSONObject detail=new JSONObject().put("title","Fixture dynamic help").put("source","help me").put("meaning","나를 도와주다").put("usage","주절 동사 help 뒤에 목적어 me가 이어져요.").put("example","Could you help me with this?").put("translation","이것 좀 도와줄래요?").put("question","잠깐 도와줄래요?").put("answer","Could you help me for a second?").put("answerKo","잠깐 도와줄래요?");
  diary.put("lessons",new JSONArray().put(detail));
  Object session=m(bridge,"session",Activity.class).invoke(null,a);Class<?> sc971=session.getClass();int[] positions={-1,-1};
  f(sc971,"nativeId").set(session,"fixture-offset");f(sc971,"nativeBase").setInt(session,4);f(sc971,"nativeStarted").setBoolean(session,true);
  f(sc971,"nativeCb").set(session,new android.speech.tts.UtteranceProgressListener(){public void onStart(String id){} public void onDone(String id){} public void onError(String id){} public void onRangeStart(String id,int start,int end,int frame){positions[0]=start;positions[1]=end;}});
  m(sc971,"range",String.class,int.class,int.class).invoke(session,"fixture-offset",8,12);
  ok(positions[0]==4&&positions[1]==8,"absolute neural range converted to relative native offset exactly once");m(sc971,"stop").invoke(session);
  f(gallery,"card").set(g,diary);f(gallery,"opened").setBoolean(g,true);f(gallery,"tab").set(g,"독해");
  m(cl("ai.MoaToolbar855"),"guidePopup",Object.class,Activity.class,String.class,View.class,ScrollView.class).invoke(null,g,a,"독해",null,new ScrollView(a));
 }catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());
 waitForIdleSync();ArrayList<String> visible=new ArrayList<>();for(int attempt=0;attempt<20;attempt++){SystemClock.sleep(250);runOnMainSync(()->{visible.clear();for(View v:android.view.inspector.WindowInspector.getGlobalWindowViews())if(v.isAttachedToWindow()&&v.getWindowVisibility()==View.VISIBLE)texts(v,visible);});if(visible.stream().anyMatch(s->s.contains("표현·문법 학습")))break;} android.util.Log.i("MOA969_FIXTURE","Actual visible window text "+visible);
 ok(visible.stream().anyMatch(s->s.contains("표현·문법 학습")),"actual common popup title: "+visible);
 ok(visible.stream().anyMatch(s->s.contains("순차 의미 누적")),"diary guide visible: "+visible);
 ok(visible.stream().anyMatch(s->s.contains("Fixture dynamic help")),"dynamic anchored lesson is visible in same dialog: "+visible);
 result.putString("stream","\nR969_DIARY_QUEUE_EXPLICIT_NEURAL_AND_KOREAN_GUARD_PASS\nR969_RECORDING_GUIDE_AND_DIARY_DICTIONARY_AUDIO_CONTROLS_PASS\nR969_COMMON_DIARY_POPUP_PASS (synthetic card; no GPU inference)\nR971_DYNAMIC_DIARY_LESSON_AND_NATIVE_RESUME_OFFSET_PASS\n");finish(-1,result);
 }catch(Throwable t){result.putString("stream","\nR969_DIARY_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}finally{if(screen!=null)screen.finish();}}
}