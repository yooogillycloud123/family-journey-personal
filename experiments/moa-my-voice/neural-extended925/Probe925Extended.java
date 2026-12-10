package com.moa.neuraltest;
import android.app.*;import android.content.*;import android.os.*;import android.view.accessibility.*;import java.lang.reflect.*;import java.util.*;import java.util.function.Consumer;import org.json.*;
public final class Probe925Extended extends Instrumentation {
 public static final class Screen extends Activity {}
 final ArrayList<String> report=new ArrayList<>();Bundle args;
 public void onCreate(Bundle b){super.onCreate(b);args=b;start();}
 static Method m(Class<?> c,String n,Class<?>... p)throws Exception{Method v=c.getDeclaredMethod(n,p);v.setAccessible(true);return v;}
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 void log(String s){report.add(s);android.util.Log.i("R925_EXT",s);}
 boolean click(String label){for(int i=0;i<20;i++){AccessibilityNodeInfo root=getUiAutomation().getRootInActiveWindow();if(root!=null){for(AccessibilityNodeInfo n:root.findAccessibilityNodeInfosByText(label)){if(n.getText()!=null&&n.getText().toString().contains(label)&&n.isClickable()&&n.performAction(AccessibilityNodeInfo.ACTION_CLICK))return true;}}SystemClock.sleep(250);}return false;}
 public void onStart(){Bundle result=new Bundle();Object voice=null;Class<?> c=null;Screen a=null;try{
  a=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));final Screen screen=a;
  String mode=args.getString("mode","ui");
  if(mode.equals("ui")){
   Class<?> g=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceGalleryStudy");
   Method grammar=m(g,"grammar",Activity.class,String.class,String.class,String.class,Consumer.class,Runnable.class);
   final Throwable[] err={null};runOnMainSync(()->{try{grammar.invoke(null,screen,"I mean, I want to learn more.","","I mean = clarify",(Consumer<String>)(x->{}),(Runnable)(()->{}));}catch(Throwable t){err[0]=t;}});
   if(err[0]!=null)throw new AssertionError("grammar open",err[0]);
   ok(click("전체 표현·문법 저장"),"actual save-all button not clickable");SystemClock.sleep(400);
   Class<?> sh=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceSaved925");Constructor<?> ctor=sh.getDeclaredConstructor(Context.class);ctor.setAccessible(true);Object shelf=ctor.newInstance(a);
   List<?> saved=(List<?>)m(sh,"list",String.class).invoke(shelf,"문법");ok(saved.size()==1,"UI persisted one grammar");JSONObject item=(JSONObject)saved.get(0);ok(item.optString("en").contains("I mean")&&item.optString("detail").contains("clarify"),"UI saved content");log("GRAMMAR_ACTUAL_UI_CLICK_SAVE_PASS");
   ok(click("저장됨 · 내 학습 보관함"),"saved button repeat");SystemClock.sleep(300);ok(((List<?>)m(sh,"list",String.class).invoke(shelf,"문법")).size()==1,"duplicate click");log("GRAMMAR_ACTUAL_UI_DEDUP_PASS");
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
