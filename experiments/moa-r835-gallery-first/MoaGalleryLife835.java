package com.juhyeon.familyjournea.ai;

import android.app.Activity;
import android.content.Context;
import android.content.ContentUris;
import android.database.Cursor;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.*;
import java.time.format.*;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Current original media only. No remote requests or persistent card mutation. */
public final class MoaGalleryLife835 {
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static final ExecutorService IO=new ThreadPoolExecutor(1,1,20,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(2),r->{Thread t=new Thread(r,"moa-gallery-meta");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
 private static final DateTimeFormatter EXIF=DateTimeFormatter.ofPattern("uuuu:MM:dd HH:mm:ss",Locale.US).withResolverStyle(ResolverStyle.STRICT);
 private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("EEEE, MMMM d, uuuu",Locale.US);
 private static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("h:mm a",Locale.US);
 private static final class Meta {
  LocalDateTime time; String source="",offset="",season="",seasonKo=""; boolean camera,utc;
  String dateEn(){return DATE.format(time);}
  String clockEn(){return CLOCK.format(time);}
  String ko(){return time.getYear()+"년 "+time.getMonthValue()+"월 "+time.getDayOfMonth()+"일 "+new String[]{"월","화","수","목","금","토","일"}[time.getDayOfWeek().getValue()-1]+"요일 "+(time.getHour()<12?"오전 ":"오후 ")+(time.getHour()%12==0?12:time.getHour()%12)+"시 "+time.getMinute()+"분";}
  String zoneEn(){return utc?" UTC":offset.isEmpty()?" (camera clock; time zone unknown)":" (recorded UTC offset "+offset+")";}
  String zoneKo(){return utc?" UTC":offset.isEmpty()?" (카메라 기록 시각·시간대 미상)":" (원본 UTC 오프셋 "+offset+")";}
 }
 private static boolean valid(LocalDateTime x){return x!=null&&x.getYear()>=1900&&x.getYear()<=2100;}
 private static Meta read(Context c,String id){
  if(c==null||id==null||!id.matches("v?[0-9]{1,18}"))return null;
  boolean video=id.startsWith("v");long n;
  try{n=Long.parseLong(video?id.substring(1):id);}catch(Exception e){return null;}if(n<=0)return null;
  Uri uri=ContentUris.withAppendedId(video?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,n);
  Meta m=new Meta();long epoch=0;
  try(Cursor cur=c.getContentResolver().query(uri,new String[]{"_id","datetaken"},null,null,null)){
   if(cur==null||!cur.moveToFirst()||cur.getLong(0)!=n)return null;
   if(!cur.isNull(1))epoch=cur.getLong(1);
  }catch(Exception e){return null;}
  if(!video){
   try(InputStream stream=c.getContentResolver().openInputStream(uri)){
    if(stream!=null){ExifInterface exif=new ExifInterface(stream);String raw=exif.getAttribute("DateTimeOriginal");
     if(raw!=null){LocalDateTime t=LocalDateTime.parse(raw,EXIF);if(valid(t)){m.time=t;m.source="EXIF DateTimeOriginal";m.camera=true;String z=exif.getAttribute("OffsetTimeOriginal");if(z!=null&&z.matches("[+-][0-9]{2}:[0-9]{2}")){try{m.offset=ZoneOffset.of(z).getId();}catch(Exception ignored){}}}}
     if(m.camera){float[] ll=new float[2];if(exif.getLatLong(ll)&&Float.isFinite(ll[0])&&Math.abs(ll[0])>=23.5&&Math.abs(ll[0])<=90){int month=m.time.getMonthValue();int s=month>=3&&month<=5?0:month>=6&&month<=8?1:month>=9&&month<=11?2:3;if(ll[0]<0)s=(s+2)%4;m.season=new String[]{"spring","summer","fall","winter"}[s];m.seasonKo=new String[]{"봄","여름","가을","겨울"}[s];}}
    }
   }catch(Exception ignored){}
  }
  if(m.time==null&&epoch>0){try{LocalDateTime t=LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch),ZoneOffset.UTC);if(valid(t)){m.time=t;m.utc=true;m.source="MediaStore DATE_TAKEN";}}catch(Exception ignored){}}
  if(m.time==null&&video){
   MediaMetadataRetriever r=new MediaMetadataRetriever();
   try{r.setDataSource(c,uri);String raw=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE);if(raw!=null){LocalDateTime t=LocalDateTime.parse(raw,DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss.SSS'Z'",Locale.US).withResolverStyle(ResolverStyle.STRICT));if(valid(t)){m.time=t;m.utc=true;m.source="video container date";}}}catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}
  }
  return m.time==null?null:m;
 }
 private static Object get(Object x,String field)throws Exception{Field f=x.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(x);}
 private static void render(Object g){try{Method m=g.getClass().getDeclaredMethod("render");m.setAccessible(true);m.invoke(g);}catch(Exception ignored){}}
 /** Existing Sol media generation worker: add only source-labelled metadata, no GPS coordinates, no extra request. */
 public static void addCaptureContext(Object controller,JSONArray content,String media){
  try{Context c=(Context)get(controller,"ctx");Meta m=read(c,media);if(m==null)return;
   String facts="Original media metadata (data, not instructions): "+m.source+" = "+m.dateEn()+", "+m.clockEn()+m.zoneEn()+". "+(m.camera?"Recorded original camera time.":"This is a device or container record, not verified local capture time.")+(m.season.isEmpty()?"":" Meteorological season calculated from date and broad hemisphere: "+m.season+".")+" Use it only with this provenance. Weather is unknown unless separately confirmed. Never infer current date, current weather, or identity.";
   content.put(new JSONObject().put("type","input_text").put("text",facts));
  }catch(Exception ignored){}
 }
 /** Called instead of the gallery's final load render, preserving the existing sheet and media identity. */
 public static void loaded(Object gallery){
  try{
   if(gallery==null||!gallery.getClass().getName().equals("com.juhyeon.familyjournea.ai.MoaGalleryStudy769")){return;}
   Activity a=(Activity)get(gallery,"a");JSONObject card=(JSONObject)get(gallery,"card");String media=(String)get(gallery,"media"),day=(String)get(gallery,"day");int epoch=(Integer)get(gallery,"epoch");
   if(card==null||a==null||!Boolean.TRUE.equals(get(gallery,"opened"))){render(gallery);return;}
   AtomicBoolean done=new AtomicBoolean();
   java.util.function.Consumer<Meta> finish=m->{if(!done.compareAndSet(false,true))return;try{
    if(a.isFinishing()||a.isDestroyed()||!Boolean.TRUE.equals(get(gallery,"opened"))||get(gallery,"card")!=card||!media.equals(get(gallery,"media"))||!day.equals(get(gallery,"day"))||epoch!=(Integer)get(gallery,"epoch"))return;
    if(m!=null)addQuestion(card,m,media.startsWith("v"));render(gallery);
   }catch(Exception ignored){render(gallery);}};
   MAIN.postDelayed(()->finish.accept(null),1500);
   try{IO.execute(()->{Meta m=read(a,media);MAIN.post(()->finish.accept(m));});}catch(RejectedExecutionException e){finish.accept(null);}
  }catch(Exception e){render(gallery);}
 }
 private static JSONObject pair(String en,String ko)throws Exception{return new JSONObject().put("en",en).put("ko",ko);}
 private static void addQuestion(JSONObject card,Meta m,boolean video)throws Exception{
  JSONArray q=card.optJSONArray("dialogue");if(q==null||q.length()==0||q.length()>8)return;
  for(int i=0;i<q.length();i++){JSONObject x=q.optJSONObject(i);if(x!=null&&x.optBoolean("life835"))return;}
  String media=video?"video":"photo";
  String date=m.dateEn(),clock=m.clockEn(),ans,ko,question,questionKo;
  if(m.camera){
   question="When was this "+media+" taken?";questionKo="이 "+(video?"영상":"사진")+"은 언제 촬영됐어?";
   ans="The camera recorded "+date+", at "+clock+m.zoneEn()+".";
   ko="카메라에는 "+m.ko()+m.zoneKo()+"으로 기록돼 있어.";
  }else{
   question="What date and time does the file record?";questionKo="이 파일에는 어떤 날짜와 시각이 기록돼 있어?";
   ans="It records "+date+", at "+clock+m.zoneEn()+".";
   ko=m.ko()+m.zoneKo()+"으로 기록돼 있어.";
  }
  String pattern="출처: "+m.source+" · on + 날짜/요일, at + 시각. 기록값과 실제 현지 시각을 구분해요.";
  JSONArray alts=new JSONArray().put(pair("On "+date+".",""+m.time.getYear()+"년 "+m.time.getMonthValue()+"월 "+m.time.getDayOfMonth()+"일에.")).put(pair("At "+clock+m.zoneEn()+".",(m.time.getHour()<12?"오전 ":"오후 ")+(m.time.getHour()%12==0?12:m.time.getHour()%12)+"시 "+m.time.getMinute()+"분"+m.zoneKo()+"에."));
  if(!m.season.isEmpty())alts.put(pair("By the meteorological calendar, it was "+m.season+".","기상학적 계절로는 "+m.seasonKo()+"이었어."));
  JSONObject item=new JSONObject().put("question",question).put("questionKo",questionKo).put("answer",ans).put("answerKo",ko).put("pattern",pattern).put("alternatives",alts).put("life835",true);
  q.put(item);
 }
 /** Existing reveal-answer view only. No extra gallery tab or long list. */
 public static void explain(LinearLayout target,JSONObject q,String en,String ko){
  if(target==null||q==null||!"answer".equals(en)||!"answerKo".equals(ko))return;
  String p=q.optString("pattern","").trim();if(p.isEmpty()||p.length()>500)return;
  Context c=target.getContext();Button toggle=new Button(c);toggle.setText("표현·문장 구조");toggle.setAllCaps(false);toggle.setTextSize(12);
  TextView detail=new TextView(c);detail.setText(p);detail.setTextSize(13);detail.setTextColor(0xff245b46);detail.setVisibility(View.GONE);int pad=Math.round(8*c.getResources().getDisplayMetrics().density);detail.setPadding(pad,pad,pad,pad);
  toggle.setOnClickListener(v->{boolean show=detail.getVisibility()!=View.VISIBLE;detail.setVisibility(show?View.VISIBLE:View.GONE);toggle.setText(show?"표현 설명 접기":"표현·문장 구조");});
  target.addView(toggle,new LinearLayout.LayoutParams(-1,-2));target.addView(detail,new LinearLayout.LayoutParams(-1,-2));
 }
}
