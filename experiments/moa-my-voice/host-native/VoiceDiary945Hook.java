package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.graphics.*;import android.net.Uri;import android.os.*;import android.view.*;import android.widget.*;import android.webkit.WebView;import java.lang.reflect.*;import java.util.*;
import com.juhyeon.familyjourney.MyVoiceRecorderService;
/** Uses actual R391 fullscreen capsule and R507 inline provider, never changes existing actions. */
final class VoiceDiary945Hook {
 private static final String NATIVE="com.juhyeon.familyjourney.MoaNativeGallery",TAG="moa.voice.context947.mic";
 private static final WeakHashMap<Activity,Handler> monitors=new WeakHashMap<>();
 private static final WeakHashMap<Activity,Slot949> slots=new WeakHashMap<>();
 private static Field field(Class<?> c,String n)throws Exception{return VoiceGallery947.field(c,n);}
 private static Object entry(Activity a){try{Class<?> p=Class.forName("com.juhyeon.familyjourney.MoaR391SessionPersistProvider");Object map=field(p,"GALLERY_BARS").get(null);return map instanceof Map?((Map<?,?>)map).get(a):null;}catch(Exception e){return null;}}
 private static Object provider(Activity a){try(ContentProviderClient c=a.getContentResolver().acquireContentProviderClient("com.juhyeon.familyjournea.r507card")){return c==null?null:c.getLocalContentProvider();}catch(Exception e){return null;}}
 private static boolean valid(Activity a,Object g){try{return g!=null&&NATIVE.equals(g.getClass().getName())&&field(g.getClass(),"open").getBoolean(g)&&field(g.getClass(),"activity").get(g)==a&&String.valueOf(field(g.getClass(),"currentDay").get(g)).matches("[0-9]{4}-[0-9]{2}-[0-9]{2}");}catch(Exception e){return false;}}
 static Object gallery(Activity a){try{Object e=entry(a);if(e!=null){Object g=field(e.getClass(),"gallery").get(e);if(valid(a,g))return g;}Object p=provider(a);if(p!=null){Object g=field(p.getClass(),"galleryRef").get(p);if(valid(a,g))return g;}for(Class<?> c=a.getClass();c!=null;c=c.getSuperclass())for(Field f:c.getDeclaredFields())if(NATIVE.equals(f.getType().getName())){f.setAccessible(true);Object g=f.get(a);if(valid(a,g))return g;}}catch(Exception ignored){}return null;}
 static Uri selected(Activity a){try{Object g=gallery(a);if(g==null)return null;Object ids=field(g.getClass(),"ids").get(g);int i=field(g.getClass(),"index").getInt(g);if(!(ids instanceof List)||i<0||i>=((List<?>)ids).size())return null;String id=String.valueOf(((List<?>)ids).get(i));return VoiceContext943.mediaUri945(id,id.startsWith("v"));}catch(Exception e){return null;}}
 private static LinearLayout capsule(Activity a,Object g){try{Object e=entry(a);if(e!=null&&field(e.getClass(),"gallery").get(e)==g){Object v=field(e.getClass(),"r691Capsule").get(e);if(v instanceof LinearLayout&&((View)v).isShown())return (LinearLayout)v;}}catch(Exception ignored){}try{Object p=provider(a);if(p!=null&&field(p.getClass(),"galleryRef").get(p)==g){Object v=field(p.getClass(),"actionCapsule").get(p);if(v instanceof LinearLayout&&((View)v).isShown())return (LinearLayout)v;}}catch(Exception ignored){}return null;}
 static void attach(Activity a,WebView w){resume(a);}
 static void install(Application app){app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){public void onActivityCreated(Activity a,Bundle b){}public void onActivityStarted(Activity a){}public void onActivityResumed(Activity a){resume(a);}public void onActivityPaused(Activity a){pause(a);}public void onActivityStopped(Activity a){}public void onActivitySaveInstanceState(Activity a,Bundle b){}public void onActivityDestroyed(Activity a){pause(a);}});}
 private static void pause(Activity a){Handler h=monitors.remove(a);if(h!=null)h.removeCallbacksAndMessages(null);release949(a);}
 private static void release949(Activity a){Slot949 old=slots.remove(a);if(old!=null)old.close();}
 private static void resume(Activity a){boolean owner=false;for(Class<?> c=a.getClass();c!=null;c=c.getSuperclass())if(c.getName().equals("com.juhyeon.familyjourney.MoaMomentAudioHostActivity"))owner=true;if(!owner||monitors.containsKey(a))return;Handler h=new Handler(Looper.getMainLooper());monitors.put(a,h);h.post(new Runnable(){public void run(){if(a.isFinishing()||a.isDestroyed()||monitors.get(a)!=h){release949(a);return;}try{Object g=gallery(a);LinearLayout row=g==null?null:capsule(a,g);if(row==null||!row.isAttachedToWindow()||!row.isShown()||!(row.getParent() instanceof FrameLayout)||row.getWidth()<=0){release949(a);}else{Slot949 slot=slots.get(a);if(slot==null||slot.row!=row||slot.parent!=row.getParent()){release949(a);slot=new Slot949(a,row,()->toggle(a,selected(a)));slots.put(a,slot);}slot.sync();}}catch(Exception|LinkageError ignored){release949(a);}h.postDelayed(this,350);}});}
 /** Do not add a direct child to the owner capsule. Its original AI book hook has an exact 8-child guard.
     Reserve only right padding, and mount the mic as a sibling in the existing FrameLayout.
     Native child count/order/handlers remain exactly as they were. */
 static final class Slot949{
  final LinearLayout row;final FrameLayout parent;final GalleryGlyph949 mic;private int baseRight,appliedRight=-1;private boolean closed;
  Slot949(Activity a,LinearLayout row,Runnable action){this.row=row;parent=(FrameLayout)row.getParent();baseRight=row.getPaddingRight();mic=new GalleryGlyph949(a,"mic","현재 사진으로 생활 녹음 시작",action);mic.setTag(TAG);parent.addView(mic,new FrameLayout.LayoutParams(1,1,Gravity.TOP|Gravity.LEFT));sync();}
  void sync(){if(closed||row.getParent()!=parent)return;int current=row.getPaddingRight();if(appliedRight<0||current!=appliedRight)baseRight=current;int visible=0;for(int i=0;i<row.getChildCount();i++)if(row.getChildAt(i).getVisibility()!=View.GONE)visible++;
   int width=row.getWidth(),height=row.getHeight(),slot=Math.max(VoiceReaderSkin.dp(row.getContext(),28),Math.min(VoiceReaderSkin.dp(row.getContext(),38),width/Math.max(1,visible+1)));if(width<=0||height<=0||width<=slot*2)return;
   int want=baseRight+slot;if(row.getPaddingRight()!=want)row.setPadding(row.getPaddingLeft(),row.getPaddingTop(),want,row.getPaddingBottom());appliedRight=want;
   FrameLayout.LayoutParams lp=(FrameLayout.LayoutParams)mic.getLayoutParams();int x=Math.round(row.getX())+width-slot-baseRight-parent.getPaddingLeft(),y=Math.round(row.getY())-parent.getPaddingTop();
   if(lp.width!=slot||lp.height!=height||lp.leftMargin!=x||lp.topMargin!=y){lp.width=slot;lp.height=height;lp.leftMargin=x;lp.topMargin=y;mic.setLayoutParams(lp);}
   boolean live=MyVoiceRecorderService.isRecording();mic.state(live?"stop":"mic",false,0,live?"생활 녹음 종료 · 저장":"현재 사진으로 생활 녹음 시작");mic.setEnabled(live||!MyVoiceRecorderService.isSessionBusy941());
  }
  void close(){if(closed)return;closed=true;if(mic.getParent()==parent)parent.removeView(mic);if(appliedRight>=0&&row.getPaddingRight()==appliedRight)row.setPadding(row.getPaddingLeft(),row.getPaddingTop(),baseRight,row.getPaddingBottom());}
 }
 static void toggle(Activity a,Uri uri){try{if(MyVoiceRecorderService.isRecording()){a.startService(new Intent(a,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.STOP));Toast.makeText(a,"녹음 종료 · 저장 및 자동 학습",0).show();return;}if(MyVoiceRecorderService.isSessionBusy941()){Toast.makeText(a,"녹음 처리 중",0).show();return;}if(uri==null||!VoiceContext943.readable(a,uri)){Toast.makeText(a,"현재 사진·영상 접근 불가",0).show();return;}
  boolean ready=a.getSharedPreferences("myvoice_recording_ui891",0).getBoolean("ack",false)&&a.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)==android.content.pm.PackageManager.PERMISSION_GRANTED&&(Build.VERSION.SDK_INT<33||a.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED);
  if(!ready){a.startActivity(QuickRecord941Access.intent(a,"start").putExtra("context943",uri.toString()));return;}
  a.startForegroundService(new Intent(a,MyVoiceRecorderService.class).setAction(MyVoiceRecorderService.START).putExtra("consent",true).putExtra("gpt_solo_epoch",0L).putExtra("context943",uri.toString()));Toast.makeText(a,"생활 녹음 시작 요청 · 다시 누르면 저장",0).show();
 }catch(Exception e){Toast.makeText(a,"녹음 요청 실패",0).show();}}
}
