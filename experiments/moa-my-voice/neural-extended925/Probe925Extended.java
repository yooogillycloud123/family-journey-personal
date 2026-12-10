package com.moa.neuraltest;
import android.app.*;import android.content.*;import android.os.*;import android.view.accessibility.*;import java.lang.reflect.*;import java.util.*;import java.util.function.Consumer;import org.json.*;
public final class Probe925Extended extends Instrumentation {
 public static final class Screen extends Activity {}
 final ArrayList<String> report=new ArrayList<>();Bundle args;
 public void onCreate(Bundle b){super.onCreate(b);args=b;start();}
 static Method m(Class<?> c,String n,Class<?>... p)throws Exception{Method v=c.getDeclaredMethod(n,p);v.setAccessible(true);return v;}
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 void log(String s){report.add(s);android.util.Log.i("R925_EXT",s);}
 boolean scroll(AccessibilityNodeInfo n,boolean forward){if(n==null)return false;if(n.isScrollable()&&n.performAction(forward?AccessibilityNodeInfo.ACTION_SCROLL_FORWARD:AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD))return true;for(int i=0;i<n.getChildCount();i++)if(scroll(n.getChild(i),forward))return true;return false;}
 boolean click(String label){for(int i=0;i<32;i++){AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();if(root!=null){for(AccessibilityNodeInfo n:root.findAccessibilityNodeInfosByText(label)){if(n.getText()!=null&&n.getText().toString().contains(label)&&n.isVisibleToUser()&&n.isClickable()&&n.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;}scroll(root,i<16);}SystemClock.sleep(250);}return false;}
 public void onStart(){Bundle result=new Bundle();Object voice=null;Class<?> c=null;Screen a=null;try{
  a=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));final Screen screen=a;
  String mode=args.getString("mode","ui");
  if(mode.equals("ui")){
   Class<?> g=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceGalleryStudy");
   Method grammar=m(g,"grammar",Activity.class,String.class,String.class,String.class,Consumer.class,Runnable.class);
   final Throwable[] err={null};runOnMainSync(()->{try{grammar.invoke(null,screen,"I mean, you know, it takes time.","","example = reference only",(Consumer<String>)(x->{}),(Runnable)(()->{}));}catch(Throwable t){err[0]=t;}});
   if(err[0]!=null)throw new AssertionError("grammar open",err[0]);
   ok(click("＋ I mean 저장"),"I mean actual per-card save");SystemClock.sleep(300);
   ok(click("＋ you know 저장"),"you know actual per-card save");SystemClock.sleep(300);
   Class<?> sh=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceSaved925");Constructor<?> ctor=sh.getDeclaredConstructor(Context.class);ctor.setAccessible(true);Object shelf=ctor.newInstance(a);
   List<?> saved=(List<?>)m(sh,"list",String.class).invoke(shelf,"문법");ok(saved.size()==2,"two independently saved lessons");
   for(Object raw:saved){JSONObject item=(JSONObject)raw;ok(item.optBoolean("lesson929")&&item.optString("usage").length()>10&&!item.optString("answer").isEmpty(),"full lesson payload");ok(!item.optString("en").equals("I mean, you know, it takes time."),"no transcript-only entry");}
   log("R929_ACTUAL_I_MEAN_YOU_KNOW_INDIVIDUAL_SAVE_PASS");
   ok(click("저장됨 · you know"),"repeat same lesson");SystemClock.sleep(300);ok(((List<?>)m(sh,"list",String.class).invoke(shelf,"문법")).size()==2,"duplicate click");log("R929_ACTUAL_UI_DEDUP_PASS");
   ok(click("닫기"),"close grammar");
   runOnMainSync(()->{try{m(sh,"showList",Activity.class,String.class,Consumer.class,Runnable.class).invoke(shelf,screen,"문법",(Consumer<String>)(x->{}),(Runnable)(()->{}));}catch(Throwable t){err[0]=t;}});
   if(err[0]!=null)throw new AssertionError("saved list open",err[0]);
   ok(click("문법 · I mean"),"reopen saved I mean");ok(click("정답 예시 보기"),"saved practice answer reveal");log("R929_SAVED_LESSON_REOPEN_AND_RECALL_PASS");
  }else{
   c=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceNeural911");Class<?> listener=Class.forName(c.getName()+"$Listener");Object cb=Proxy.newProxyInstance(listener.getClassLoader(),new Class[]{listener},(o,method,x)->method.getReturnType()==boolean.class?false:null);
   Constructor<?> ctor=c.getDeclaredConstructor(Activity.class,listener);ctor.setAccessible(true);voice=ctor.newInstance(a,cb);
   SharedPreferences p=a.getSharedPreferences("moa_neural911",0);boolean gpu=mode.equals("gpu");p.edit().putBoolean("enabled",true).putBoolean("gpu919",gpu).commit();
   Field f=c.getDeclaredField("VOICES");f.setAccessible(true);String[] voices=(String[])f.get(null);ok(voices.length==20,"voice catalog");
   int start=gpu?0:Integer.parseInt(args.getString("start","0")),end=gpu?1:Math.min(start+5,voices.length);int count=0;
   for(int i=start;i<end;i++){String name=voices[i];p.edit().putString("voice",name).commit();long begin=SystemClock.elapsedRealtime();try{
    Object clip=m(c,"clip",String.class,String.class).invoke(voice,"How's it going?",name);Field pcm=clip.getClass().getDeclaredField("pcm");pcm.setAccessible(true);short[] samples=(short[])pcm.get(clip);ok(samples.length>2400,"short PCM");long energy=0;for(short s:samples)energy+=Math.abs((int)s);ok(energy>100000,"silent PCM");
    log("VOICE_SYNTH_PASS "+mode+" "+name+" ms="+(SystemClock.elapsedRealtime()-begin)+" audio_ms="+samples.length/24);count++;
   }catch(Throwable t){Throwable e=t instanceof InvocationTargetException&&t.getCause()!=null?t.getCause():t;log("VOICE_SYNTH_FAIL "+mode+" "+name+" "+m(c,"detail925",Throwable.class).invoke(null,e));}}
   if(gpu){log("GPU_EMULATOR_ONLY "+(count==1?"SYNTH_SUCCESS_HARDWARE_NOT_PROVEN":"SYNTH_FAILED_HARDWARE_NOT_TESTED"));}else ok(count==end-start,"voice synthesis subset failed");
  }
  result.putString("stream","\n"+String.join("\n",report)+"\nR925_EXT_COMPLETE\n");finish(-1,result);
 }catch(Throwable t){result.putString("stream","\n"+String.join("\n",report)+"\nR925_EXT_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}
 finally{try{if(voice!=null)m(c,"close").invoke(voice);}catch(Exception ignored){}if(a!=null)a.finish();}
 }
}
