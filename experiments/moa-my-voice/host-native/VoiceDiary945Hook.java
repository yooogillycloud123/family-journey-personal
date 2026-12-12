package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import android.webkit.WebView;
import java.lang.reflect.*;
import java.util.*;
/** Read-only adapter to the original native gallery. Adds one separate overlay, never rewrites its controls. */
final class VoiceDiary945Hook {
 private static final String NATIVE="com.juhyeon.familyjourney.MoaNativeGallery";
 private static final String TAG="moa.voice.context945.record";
 private static final WeakHashMap<Activity,Boolean> attached=new WeakHashMap<>();
 private static Field field(Class<?> c,String n)throws Exception{for(Class<?> t=c;t!=null;t=t.getSuperclass())try{Field f=t.getDeclaredField(n);f.setAccessible(true);return f;}catch(NoSuchFieldException ignored){}throw new NoSuchFieldException(n);}
 static Object gallery(Activity a){try{for(Class<?> c=a.getClass();c!=null;c=c.getSuperclass())for(Field f:c.getDeclaredFields())if(NATIVE.equals(f.getType().getName())){f.setAccessible(true);Object g=f.get(a);if(g!=null&&field(g.getClass(),"open").getBoolean(g))return g;}}catch(Exception ignored){}return null;}
 static Uri selected(Activity a){try{Object g=gallery(a);if(g==null)return null;Object ids=field(g.getClass(),"ids").get(g);int i=field(g.getClass(),"index").getInt(g);if(!(ids instanceof List)||i<0||i>=((List<?>)ids).size())return null;String id=String.valueOf(((List<?>)ids).get(i));if(!id.matches("v?[0-9]{1,18}"))return null;return VoiceContext943.mediaUri945(id,id.startsWith("v"));}catch(Exception e){return null;}}
 static void attach(Activity a,WebView w){if(attached.containsKey(a))return;attached.put(a,true);View root=a.getWindow().getDecorView();root.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener(){long last;
 public void onGlobalLayout(){if(a.isFinishing()||a.isDestroyed())return;long now=android.os.SystemClock.elapsedRealtime();if(now-last<180)return;last=now;try{if(!"https://familyjourney.local/web/index.html".equals(w.getUrl()))return;Object g=gallery(a);if(g==null)return;String day=String.valueOf(field(g.getClass(),"currentDay").get(g));if(!day.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}"))return;Object h=field(g.getClass(),"host").get(g);if(!(h instanceof FrameLayout))return;FrameLayout host=(FrameLayout)h;if(!host.isAttachedToWindow()||!host.isShown()||host.findViewWithTag(TAG)!=null)return;
 TextView mic=new TextView(a);mic.setTag(TAG);mic.setText("말하기 · 녹음");mic.setTextSize(12);mic.setTextColor(Color.WHITE);mic.setGravity(Gravity.CENTER);mic.setPadding(VoiceReaderSkin.dp(a,12),0,VoiceReaderSkin.dp(a,12),0);mic.setBackground(VoiceReaderSkin.panel(a,0xdd225442,20,false));mic.setContentDescription("현재 사진·영상으로 생활영어 녹음");mic.setOnClickListener(v->{Uri u=selected(a);if(u!=null&&VoiceContext943.readable(a,u))VoiceContext943.fromPhoto(a,u);else Toast.makeText(a,"현재 사진·영상을 확인할 수 없습니다.",0).show();});FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,VoiceReaderSkin.dp(a,40),Gravity.TOP|Gravity.END);lp.topMargin=VoiceReaderSkin.dp(a,16);lp.rightMargin=VoiceReaderSkin.dp(a,12);host.addView(mic,lp);
 }catch(Exception|LinkageError ignored){}}});}
}
