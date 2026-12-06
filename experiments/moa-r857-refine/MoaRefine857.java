package com.juhyeon.familyjournea.ai;
import android.app.Activity;
import android.content.*;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.util.Size;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

/** R855-based UI refinement, preserving original gallery/player and lesson data. */
public final class MoaRefine857 {
 private static final Handler UI=new Handler(Looper.getMainLooper());
 private static final ExecutorService THUMBS=new ThreadPoolExecutor(2,2,20,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(128),new ThreadPoolExecutor.AbortPolicy());
 private static final android.util.LruCache<String,Bitmap> CACHE=new android.util.LruCache<String,Bitmap>(8*1024*1024){protected int sizeOf(String k,Bitmap b){return b.getAllocationByteCount();}};
 private static final WeakHashMap<Object,Long> LAST_TRY=new WeakHashMap<>();
 private static final String PREF="moa.gallery.fast.v857";
 private static final class Jump{final String day,id;final long until;Jump(String d,String i){day=d;id=i;until=SystemClock.uptimeMillis()+10000;}}
 private static final WeakHashMap<Object,Jump> JUMPS=new WeakHashMap<>();
 private static Object get(Object o,String n)throws Exception{for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(n);}
 private static void set(Object o,String n,Object value)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);f.set(o,value);}
 private static Object call(Object o,String n,Class<?>[] types,Object...args)throws Exception{Method m=o.getClass().getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(o,args);}
 private static int dp(Context a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private static boolean alive(Activity a){return a!=null&&!a.isDestroyed()&&!a.isFinishing();}
 private static boolean valid(String day,String id){return day!=null&&id!=null&&day.matches("\\d{4}-\\d{2}-\\d{2}")&&id.matches("v?[0-9]{1,18}");}
 /** Move, rather than duplicate, the proven actions and callbacks into the original header. */
 public static void placeHeader(LinearLayout sheet,LinearLayout row,Activity a,TextView count,Button prev,Button next,Button star){
  if(sheet.getChildCount()==0||!(sheet.getChildAt(0) instanceof LinearLayout)){sheet.addView(row,0);return;}
  LinearLayout h=(LinearLayout)sheet.getChildAt(0);
  if(h.getChildCount()!=4||!(h.getChildAt(0) instanceof TextView)||!(h.getChildAt(1) instanceof TextView)){sheet.addView(row,Math.min(1,sheet.getChildCount()));return;}
  TextView title=(TextView)h.getChildAt(0);if(!"AI 배움".contentEquals(title.getText())){sheet.addView(row,1);return;}
  View shelf=row.getChildAt(row.getChildCount()-1);if(!(shelf instanceof Button)){sheet.addView(row,1);return;}
  // At narrow widths the title and language controls remain accessible; compact
  // symbols have meaningful descriptions and retain the original listeners.
  title.setTextSize(15);title.setSingleLine(true);title.setEllipsize(android.text.TextUtils.TruncateAt.END);
  TextView language=(TextView)h.getChildAt(1);language.setTextSize(11);language.setPadding(dp(a,3),0,dp(a,3),0);
  for(int i=2;i<4;i++){View v=h.getChildAt(i);v.setPadding(dp(a,3),0,dp(a,3),0);if(v instanceof TextView)((TextView)v).setTextSize(12);}
  row.removeAllViews();row.setGravity(Gravity.CENTER_VERTICAL);row.setBaselineAligned(false);
  compact(a,prev,"‹","이전 사진·영상");compact(a,next,"›","다음 사진·영상");compact(a,star,"☆","학습 즐겨찾기");compact(a,(Button)shelf,"▤","나의 학습 모음");
  count.setTextSize(9);count.setSingleLine(true);count.setPadding(0,0,0,0);
  int width=sheet.getWidth()>0?sheet.getWidth():a.getResources().getDisplayMetrics().widthPixels;
  boolean narrow=width<dp(a,360);int cell=dp(a,narrow?28:32);
  row.addView(prev,new LinearLayout.LayoutParams(cell,dp(a,40)));
  if(!narrow)row.addView(count,new LinearLayout.LayoutParams(dp(a,27),-2));
  row.addView(next,new LinearLayout.LayoutParams(cell,dp(a,40)));row.addView(star,new LinearLayout.LayoutParams(cell,dp(a,40)));row.addView(shelf,new LinearLayout.LayoutParams(cell,dp(a,40)));
  row.setContentDescription("미디어 이동, 즐겨찾기, 학습 모음");
  h.addView(row,1,new LinearLayout.LayoutParams(-2,-2));
 }
 private static void compact(Activity a,Button b,String label,String description){
  b.setText(label);b.setContentDescription(description);b.setTextSize(18);b.setAllCaps(false);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,0);b.setElevation(0);b.setStateListAnimator(null);b.setGravity(Gravity.CENTER);b.setTextColor(0xff245b46);
  GradientDrawable d=new GradientDrawable();d.setColor(0xffeef4ef);d.setCornerRadius(dp(a,7));b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x22000000),d,null));
 }
 /** Explicit user click owns the durable preference, not the temporary attachment. */
 public static void saveFast(Activity a,Object actions,boolean before){
  try{
   if(!alive(a)||actions==null)return;
   boolean desired=!before;
   a.getSharedPreferences(PREF,0).edit().putBoolean("enabled",desired).apply();
   LAST_TRY.remove(actions);
   if(desired)restoreFast(a,actions);
  }catch(Exception e){android.util.Log.w("MOA859","save fast preference",e);}
 }
 /** r439UpdateGalleryBar can disable a detached StageScrub during a layout swap.
  * Reattach on later ticks, not only once per deck. Never simulate an ON glyph. */
 public static void restoreFast(Activity a,Object actions){
  try{
   if(!alive(a)||actions==null||!a.getSharedPreferences(PREF,0).getBoolean("enabled",false))return;
   Object g=get(actions,"gallery");View host=(View)get(actions,"host"),root=(View)get(actions,"root");
   if(!Boolean.TRUE.equals(get(g,"open"))||host==null||root==null||host.getParent()==null||root.getParent()!=host||!host.isAttachedToWindow())return;
   Object scrub=get(actions,"stageScrub");
   if(scrub!=null&&Boolean.TRUE.equals(call(scrub,"attached",new Class<?>[0]))&&Boolean.TRUE.equals(get(actions,"fastSwipeEnabled")))return;
   long now=SystemClock.uptimeMillis();Long last=LAST_TRY.get(actions);
   if(last!=null&&now-last<350)return;LAST_TRY.put(actions,now);
   Class<?> owner=Class.forName("com.juhyeon.familyjourney.MoaR675PickerGalleryDeck",false,a.getClassLoader());
   Method disable=owner.getDeclaredMethod("r463DisableFastSwipe",actions.getClass());disable.setAccessible(true);
   Method enable=owner.getDeclaredMethod("r463EnableFastSwipe",Activity.class,actions.getClass());enable.setAccessible(true);
   if(scrub!=null)disable.invoke(null,actions);
   if(!Boolean.TRUE.equals(enable.invoke(null,a,actions)))return;
   scrub=get(actions,"stageScrub");
   if(scrub==null||!Boolean.TRUE.equals(call(scrub,"attached",new Class<?>[0])))return;
   set(actions,"fastSwipeEnabled",true);View b=(View)get(actions,"fastAction");b.setSelected(true);b.setContentDescription("상단 빠른 연속 넘기기 켜짐. 눌러서 끄기");
   Object glyph=get(actions,"fastGlyph");call(glyph,"setActive",new Class<?>[]{boolean.class},true);
   android.util.Log.i("MOA859","FAST_STAGE_REATTACHED");
  }catch(Exception|LinkageError e){android.util.Log.i("MOA859","fast preference pending reattach "+e.getClass().getSimpleName());}
 }
 public static View thumbnail(Activity a,String id,int size){
  FrameLayout box=new FrameLayout(a);box.setBackgroundColor(0xffe7ece8);
  ImageView im=new ImageView(a);im.setScaleType(ImageView.ScaleType.CENTER_CROP);box.addView(im,new FrameLayout.LayoutParams(-1,-1));
  TextView label=new TextView(a);label.setText(id.startsWith("v")?"▶ 영상":"사진");label.setTextColor(Color.WHITE);label.setTextSize(11);label.setBackgroundColor(0xaa20352b);FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.RIGHT);box.addView(label,lp);
  if(!id.matches("v?[0-9]{1,18}"))return box;
  final int px=Math.max(96,Math.min(360,dp(a,size)));String key=id+"|"+px;Bitmap hit=CACHE.get(key);if(hit!=null){im.setImageBitmap(hit);return box;}
  try{THUMBS.execute(()->{try{long n=Long.parseLong(id.startsWith("v")?id.substring(1):id);if(n<=0)return;Uri uri=ContentUris.withAppendedId(id.startsWith("v")?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,n);Bitmap b=a.getContentResolver().loadThumbnail(uri,new Size(px,px),null);if(b!=null){CACHE.put(key,b);UI.post(()->{if(alive(a)&&im.isAttachedToWindow())im.setImageBitmap(b);});}}catch(Exception|OutOfMemoryError ignored){}});}catch(RejectedExecutionException ignored){}
  return box;
 }
 /** Original native gallery (not text replica). Scope is a selected saved card from registered data. */
 public static boolean openSaved(Object study,WebView w,String day,String id,java.util.function.BooleanSupplier active,Runnable onOpened){
  try{
   if(study==null||w==null||!valid(day,id)||w.getUrl()==null||!w.getUrl().startsWith("https://familyjourney.local/"))return false;
   Activity a=(Activity)get(study,"a");if(!alive(a))return false;
   verifySaved(study,a,w,day,id,UUID.randomUUID().toString(),active,onOpened,0);return true;
  }catch(Exception e){return false;}
 }
 private static void verifySaved(Object study,Activity a,WebView w,String day,String id,String token,java.util.function.BooleanSupplier active,Runnable onOpened,int attempt){
  if(!alive(a)||!active.getAsBoolean())return;
  if(attempt>=30){Toast.makeText(a,"원본 학습 확인 시간 초과",Toast.LENGTH_SHORT).show();return;}
  String url=w.getUrl();if(url==null||!url.startsWith("https://familyjourney.local/"))return;
  w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.gallerySavedTarget857("+JSONObject.quote(day)+","+JSONObject.quote(id)+","+JSONObject.quote(token)+")",v->{
   if(!alive(a)||!active.getAsBoolean())return;
   if("null".equals(v)){UI.postDelayed(()->verifySaved(study,a,w,day,id,token,active,onOpened,attempt+1),300);return;}
   try{
    if(!"true".equals(v)){Toast.makeText(a,"등록된 원본을 찾을 수 없습니다.",Toast.LENGTH_SHORT).show();return;}
    Object g=get(a,"unifiedGallery");if(g==null||!g.getClass().getName().equals("com.juhyeon.familyjourney.MoaNativeGallery"))throw new IllegalStateException();
    if(Boolean.TRUE.equals(get(study,"opened"))&&day.equals(get(study,"day"))&&Boolean.TRUE.equals(get(g,"open"))&&get(study,"host")==get(g,"host")){
     java.util.List<?> ids=(java.util.List<?>)get(g,"ids");int at=ids.indexOf(id);if(at>=0){call(study,"stopSpeech",new Class<?>[0]);call(g,"navigate",new Class<?>[]{int.class},at);onOpened.run();return;}
    }
    long n=Long.parseLong(id.startsWith("v")?id.substring(1):id);
    Uri uri=ContentUris.withAppendedId(id.startsWith("v")?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,n);
    try(android.os.ParcelFileDescriptor fd=a.getContentResolver().openFileDescriptor(uri,"r")){if(fd==null)throw new java.io.IOException();}
    if(Boolean.TRUE.equals(get(study,"opened")))call(study,"closeSheet",new Class<?>[0]);
    boolean ok=Boolean.TRUE.equals(call(g,"open",new Class<?>[]{String.class,int.class,String.class},new JSONArray().put(id).toString(),0,day));
    if(!ok){Toast.makeText(a,"원본 갤러리를 열지 못했습니다.",Toast.LENGTH_SHORT).show();return;}
    w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.gallerySavedActive857("+JSONObject.quote(day)+","+JSONObject.quote(id)+");window.__moaR857SavedViewer?.("+JSONObject.quote(day)+")",null);
    call(study,"arm",new Class<?>[]{String.class},day);JUMPS.put(study,new Jump(day,id));onOpened.run();
   }catch(Exception|LinkageError e){Toast.makeText(a,"원본 학습 열기 실패",Toast.LENGTH_SHORT).show();}
  });
 }
 /** Only after a user-selected shelf jump; never automatic from photo calendar. */
 public static void afterAttach(Object study){
  Jump j=JUMPS.get(study);if(j==null)return;
  if(SystemClock.uptimeMillis()>j.until){JUMPS.remove(study);return;}
  try{
   if(Boolean.TRUE.equals(get(study,"opened"))){JUMPS.remove(study);return;}
   View entry=(View)get(study,"entry");if(entry==null||entry.getParent()==null||!entry.isShown())return;
   if(!j.day.equals(get(study,"day"))||!j.id.equals(get(study,"media")))return;
   Activity a=(Activity)get(study,"a");Object g=get(a,"unifiedGallery");if(!Boolean.TRUE.equals(get(g,"open"))||get(study,"host")!=get(g,"host"))return;
   List<?> ids=(List<?>)get(g,"ids");int index=((Number)get(g,"index")).intValue();if(index<0||index>=ids.size()||!j.id.equals(ids.get(index)))return;
   JUMPS.remove(study);call(study,"openSheet",new Class<?>[0]);
  }catch(Exception ignored){}
 }
}
