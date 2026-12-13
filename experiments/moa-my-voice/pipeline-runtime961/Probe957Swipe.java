package com.moa.pipelineqa;
import android.app.*;import android.content.*;import android.os.*;import android.view.*;import android.widget.*;import java.lang.reflect.*;import java.util.*;import java.util.concurrent.atomic.AtomicReference;import org.json.*;
public final class Probe957Swipe extends Instrumentation {
 public static final class Screen extends Activity{}
 static Class<?> cl(String n)throws Exception{return Class.forName("com.juhyeon.familyjournea.myvoice."+n);}
 static Method m(Class<?> c,String n,Class<?>...p)throws Exception{Method x=c.getDeclaredMethod(n,p);x.setAccessible(true);return x;}
 static Field f(Class<?> c,String n)throws Exception{Field x=c.getDeclaredField(n);x.setAccessible(true);return x;}
 static void ok(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 static LinearLayout pane(View v){return (LinearLayout)v;}
 static void parity(LinearLayout p,int top){ok(p.getChildCount()==3,"page structure");ok(p.getChildAt(2).getTop()==top,"body vertical jump");LinearLayout buttons=(LinearLayout)p.getChildAt(1);ok(buttons.getChildCount()==2,"shortcuts missing");}
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 @Override public void onStart(){Bundle result=new Bundle();Screen screen=null;try{
  screen=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  final Screen a=screen;AtomicReference<Throwable> error=new AtomicReference<>();Object[] reader={null};int[] top={-1};ArrayList<String> played959=new ArrayList<>();int[] routeCalls961={0};
  Class<?> panel=cl("VoiceReadingPanel"),passage=cl("VoicePassageSource$Passage"),part=cl("VoicePassageSource$Part"),sp=cl("VoiceReadingPanel$Speak"),sel=cl("VoiceReadingPanel$Select");
  Field sf=f(panel,"swipeFrame"),cp=f(panel,"currentPage"),idx=f(panel,"sourceIndex"),pf=f(panel,"position957");int[] dockY={-1};
  runOnMainSync(()->{try{
   a.getSharedPreferences("myvoice_reader_ui901",0).edit().putInt("swipe",1).putBoolean("inertia",true).putBoolean("show_ko",true).commit();
   LinearLayout root=new LinearLayout(a);root.setOrientation(1);a.setContentView(root);
   Constructor<?> ctor=panel.getDeclaredConstructor(Activity.class,LinearLayout.class,sp,sel);ctor.setAccessible(true);
   Object speak=Proxy.newProxyInstance(sp.getClassLoader(),new Class[]{sp},(o,method,args)->{if(method.getName().equals("route959")){routeCalls961[0]++;return "fixture route";}if(method.getName().equals("playFrom")){played959.add((String)args[0]);return true;}return method.getReturnType()==boolean.class?false:method.getReturnType()==String.class?"":null;});
   Object select=Proxy.newProxyInstance(sel.getClassLoader(),new Class[]{sel},(o,method,args)->null);reader[0]=ctor.newInstance(a,root,speak,select);
   Constructor<?> sc=passage.getDeclaredConstructor(String.class,String.class,String.class,String.class,String.class,ArrayList.class,int.class);sc.setAccessible(true);
   Constructor<?> partc=part.getDeclaredConstructor(int.class,boolean.class);partc.setAccessible(true);
   ArrayList<Object> list=new ArrayList<>();JSONArray cards=new JSONArray();
   for(int i=0;i<3;i++){ArrayList<Object> parts=new ArrayList<>();parts.add(partc.newInstance(i,true));list.add(sc.newInstance("source"+i,i==1?"길고 긴 제목을 여러 줄로 보여 주는 합성 시험 제목":"짧은 제목",i==1?"An intentionally long title that wraps over several lines on narrow displays":"Short title "+i,"label","detail",parts,1));cards.put(new JSONObject().put("spoken","This is a practice sentence number "+i+".").put("korean","합성 시험 문장 "+i).put("pattern",""));}
   m(panel,"setSources",ArrayList.class).invoke(reader[0],list);m(panel,"render",JSONArray.class,int.class,boolean.class).invoke(reader[0],cards,0,true);
  }catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());waitForIdleSync();
  runOnMainSync(()->{try{
   FrameLayout frame=(FrameLayout)sf.get(reader[0]);LinearLayout active=pane((View)cp.get(reader[0]));ok(frame.getWidth()>0&&frame.getHeight()>0,"reader attached");
   top[0]=active.getChildAt(2).getTop();parity(active,top[0]);TextView label=(TextView)pf.get(reader[0]);int[] xy=new int[2];label.getLocationOnScreen(xy);dockY[0]=xy[1];ok("1 / 3".contentEquals(label.getText()),"initial label");Class<?> kin=frame.getClass();ok((Boolean)m(kin,"prepare").invoke(frame),"prepare kinetic positions");
   for(float pos:new float[]{.25f,.5f,.75f,1f}){
    m(kin,"present",float.class).invoke(frame,pos);ok(((Math.round(pos)+1)+" / 3").contentEquals(((TextView)pf.get(reader[0])).getText()),"live position during motion");boolean found=false;
    for(int i=0;i<frame.getChildCount();i++){View v=frame.getChildAt(i);if(v.getVisibility()==View.VISIBLE&&Math.abs(v.getTranslationX())<frame.getWidth()){parity(pane(v),top[0]);if(v!=active)found=true;}}
    ok(found,"actual adjacent pane visible");
   }
   m(kin,"finishAt",float.class).invoke(frame,1f);ok(idx.getInt(reader[0])==1,"actual settled destination");
  }catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());waitForIdleSync();
  runOnMainSync(()->{try{
   FrameLayout frame=(FrameLayout)sf.get(reader[0]);LinearLayout active=pane((View)cp.get(reader[0]));parity(active,top[0]);int[] xy=new int[2];((TextView)pf.get(reader[0])).getLocationOnScreen(xy);ok(xy[1]==dockY[0],"dock y after forward settle");a.getSharedPreferences("myvoice_reader_ui901",0).edit().putBoolean("inertia",false).commit();Class<?> kin=frame.getClass();ok((Boolean)m(kin,"prepare").invoke(frame),"reverse normal swipe prepare");
   m(kin,"present",float.class).invoke(frame,.25f);ok("1 / 3".contentEquals(((TextView)pf.get(reader[0])).getText()),"normal swipe live label");for(int i=0;i<frame.getChildCount();i++){View v=frame.getChildAt(i);if(v.getVisibility()==View.VISIBLE&&Math.abs(v.getTranslationX())<frame.getWidth())parity(pane(v),top[0]);}
   m(kin,"finishAt",float.class).invoke(frame,0f);ok(idx.getInt(reader[0])==0,"reverse settle");
  }catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());waitForIdleSync();
  runOnMainSync(()->{try{parity(pane((View)cp.get(reader[0])),top[0]);}catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());
  runOnMainSync(()->{try{
   Class<?> neural=cl("VoiceNeural911");a.getSharedPreferences("moa_neural911",0).edit().putBoolean("enabled",true).putBoolean("gpu919",true).putString("voice","af_bella").commit();
   ok(((String)m(neural,"routeLabel959",Context.class).invoke(null,a)).equals("Kokoro GPU 모델 · af_bella"),"selected GPU speaker");
   m(panel,"togglePlayback").invoke(reader[0]);ok(!played959.isEmpty()&&played959.get(0).contains("practice sentence"),"body uses shared playFrom");
   java.util.function.Consumer<String> audio=t->{try{m(panel,"preview959",String.class).invoke(reader[0],t);}catch(Exception e){throw new RuntimeException(e);}};
   LinearLayout card=new LinearLayout(a);m(cl("VoiceSaved925"),"lessonContent",Activity.class,LinearLayout.class,String.class,String.class,String.class,String.class,String.class,String.class,String.class,String.class,java.util.function.Consumer.class).invoke(null,a,card,"Fixture","뜻","설명","Could you wait?","기다려 줄래?","말해 보세요","Can you wait?","기다려 줄래?",audio);
   for(int i=0;i<card.getChildCount();i++){View v=card.getChildAt(i);if(v instanceof Button&&(((Button)v).getText().toString().contains("예문 듣기")||((Button)v).getText().toString().contains("정답 듣기")))v.performClick();}
   ok(played959.contains("Could you wait?")&&played959.contains("Can you wait?"),"actual example and answer clicks same playFrom");
   ok(((String)m(neural,"routeLabel959",Context.class).invoke(null,a)).endsWith("af_bella"),"same selected speaker remains");
   ok(!(Boolean)m(neural,"routeToast961",Context.class).invoke(null,a)&&routeCalls961[0]==0,"no default replay route toast");
   m(neural,"setRouteToast961",Context.class,boolean.class).invoke(null,a,true);audio.accept("Test enabled route.");
   ok(routeCalls961[0]==1,"explicit ON route notice");m(neural,"setRouteToast961",Context.class,boolean.class).invoke(null,a,false);audio.accept("Test quiet route.");ok(routeCalls961[0]==1,"OFF stops route notice");
   Class<?> dash=cl("VoiceDashboard959");JSONArray items=new JSONArray().put(new JSONObject().put("spoken","First sentence.").put("korean","첫 문장")).put(new JSONObject().put("spoken","Second sentence.").put("korean","둘째 문장"));
   ListView lv=(ListView)m(dash,"listView961",Activity.class,JSONArray.class,String[].class,String.class).invoke(null,a,items,new String[]{"first","second"},"today");
   ok(lv.getAdapter().getCount()==2,"list member count");for(int i=0;i<2;i++){LinearLayout wrap=(LinearLayout)lv.getAdapter().getView(i,null,lv);ok(wrap.getChildCount()==1&&wrap.getChildAt(0).getBackground() instanceof android.graphics.drawable.GradientDrawable&&((LinearLayout.LayoutParams)wrap.getChildAt(0).getLayoutParams()).bottomMargin>0,"separate bordered row");}
   LinearLayout root=new LinearLayout(a);JSONObject sample=items.getJSONObject(0).put("written","First formal sentence.").put("questionKo","말해 보세요").put("answer","First sentence.").put("answerKo","첫 문장");
   m(dash,"studyBody961",Activity.class,LinearLayout.class,JSONObject.class,java.util.function.Consumer.class,Runnable.class,boolean.class).invoke(null,a,root,sample,audio,(Runnable)()->{},true);
   ok(root.getChildCount()==4,"spoken/written/grammar/practice sections");LinearLayout first=(LinearLayout)root.getChildAt(0);Button save=(Button)first.getChildAt(first.getChildCount()-1);save.performClick();ok(save.getText().toString().startsWith("저장됨"),"actual save button click");
   m(panel,"stop959").invoke(reader[0]);
  }catch(Throwable t){error.set(t);}});if(error.get()!=null)throw new Exception(error.get());
  result.putString("stream","\nR957_ACTUAL_READER_LIVE_INDEX_AND_FIXED_DOCK_PASS\nR959_BODY_EXAMPLE_ANSWER_SHARED_PLAYBACK_ROUTE_PASS (mock PCM; no GPU inference)\nR961_QUIET_DEFAULT_TOGGLE_AND_BORDERED_CARD_SAVE_PASS\n");finish(-1,result);
 }catch(Throwable t){result.putString("stream","\nR955_SWIPE_RUNTIME_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}finally{if(screen!=null)screen.finish();}}
}
