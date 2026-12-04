package com.juhyeon.familyjournea.ai;

import android.app.*;
import android.content.*;
import android.net.*;
import android.provider.Settings;
import android.speech.tts.Voice;
import android.widget.Toast;
import java.lang.reflect.Field;

/** Optional quality-ranked Android TTS. Network voices default OFF and are
 * enabled only by explicit visible user consent; Korean remains offline. */
public final class MoaVoice845 {
 private static final String PREF="moa.voice845", KEY="networkEnglish";
 private static volatile Context ctx;
 public static void init(Object speech){
  try{Field f=speech.getClass().getDeclaredField("app");f.setAccessible(true);Object app=f.get(speech);if(app instanceof Context)ctx=((Context)app).getApplicationContext();}catch(Exception|LinkageError ignored){}
 }
 private static boolean enabled(Context c){return c!=null&&c.getSharedPreferences(PREF,Context.MODE_PRIVATE).getBoolean(KEY,false);}
 private static boolean online(){
  try{Context c=ctx;if(!enabled(c))return false;ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
   NetworkCapabilities n=cm==null?null:cm.getNetworkCapabilities(cm.getActiveNetwork());
   return n!=null&&n.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)&&n.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
  }catch(Exception|LinkageError e){return false;}
 }
 public static boolean rejectNetwork(Voice v){if(v==null)return true;if(!v.isNetworkConnectionRequired())return false;return !"en".equals(v.getLocale().getLanguage())||!online();}
 public static int quality(Voice v){return v.getQuality()*2+(v.isNetworkConnectionRequired()&&!rejectNetwork(v)?1:0);}
 public static void configure(Activity a){
  if(a==null||a.isFinishing()||a.isDestroyed())return;ctx=a.getApplicationContext();
  final boolean on=enabled(ctx);
  new AlertDialog.Builder(a).setTitle("영어 음성 품질")
   .setMessage("현재 "+(on?"네트워크 음성 허용":"오프라인 음성 전용")+"\n\n설치된 기기 TTS 중 선택 언어의 고품질 음성을 사용합니다. 자연스러운 온라인 음성을 허용하면 영어 학습 문장이 기기 TTS 제공자에게 전송될 수 있습니다. 연결이 없으면 설치된 오프라인 음성을 선택합니다. ChatGPT 음성이나 별도 AI 음성 구독은 아닙니다. 한국어 음성은 오프라인을 유지합니다.")
   .setPositiveButton(on?"오프라인만 사용":"온라인 영어 음성 허용",(d,w)->{ctx.getSharedPreferences(PREF,0).edit().putBoolean(KEY,!on).apply();Toast.makeText(a,!on?"다음 재생부터 고품질 온라인 음성 허용":"다음 재생부터 오프라인 전용",Toast.LENGTH_SHORT).show();})
   .setNeutralButton("기기 음성 설정",(d,w)->{try{a.startActivity(new Intent("com.android.settings.TTS_SETTINGS"));}catch(Exception e){try{a.startActivity(new Intent(Settings.ACTION_SETTINGS));}catch(Exception ignored){}}})
   .setNegativeButton("닫기",null).show();
 }
}
