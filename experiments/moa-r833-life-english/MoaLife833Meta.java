package com.juhyeon.familyjournea.ai;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.database.Cursor;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.provider.MediaStore;
import android.webkit.WebView;
import org.json.JSONObject;
import java.io.InputStream;
import java.util.concurrent.atomic.AtomicBoolean;

final class MoaLife833Meta {
 private static final AtomicBoolean BUSY=new AtomicBoolean();
 private static void reply(WebView w,String id,JSONObject o){w.post(()->{if(MoaInline755.trusted(w))w.evaluateJavascript("window.MoaInline755?.freeResult827?.("+JSONObject.quote(id)+","+o.toString()+")",null);});}
 private static void error(WebView w,String id,String s){try{reply(w,id,new JSONObject().put("status","error").put("code",s));}catch(Exception ignored){}}
 private static String clean(String s,int n){return s!=null&&s.length()<=n?s.trim():"";}
 static boolean start(WebView w,Activity a,String id,JSONObject q){
  final String k=q.optString("key");if(!k.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}\\|v?[0-9]{1,18}")){error(w,id,"BAD_SCOPE");return true;}
  if(!BUSY.compareAndSet(false,true)){error(w,id,"BUSY");return true;}
  new AlertDialog.Builder(a).setTitle("원본 촬영정보 확인").setMessage("선택한 등록 미디어의 날짜 메타데이터만 기기에서 읽습니다. 외부 전송은 하지 않습니다.").setNegativeButton("취소",(d,x)->{BUSY.set(false);error(w,id,"CANCELLED");}).setOnCancelListener(d->{BUSY.set(false);error(w,id,"CANCELLED");}).setPositiveButton("확인",(d,x)->new Thread(()->{
   try{
    String media=k.substring(k.indexOf('|')+1);boolean video=media.startsWith("v");long n=Long.parseLong(video?media.substring(1):media);if(n<1)throw new IllegalArgumentException();
    Uri u=ContentUris.withAppendedId(video?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,n);ContentResolver cr=a.getContentResolver();
    long taken=0;
    try(Cursor c=cr.query(u,new String[]{"_id","datetaken"},null,null,null)){if(c==null||!c.moveToFirst()||c.getLong(0)!=n)throw new IllegalArgumentException();if(!c.isNull(1))taken=c.getLong(1);}
    JSONObject out=new JSONObject().put("status","metadata").put("key",k).put("mediaStoreTaken",Math.max(0,taken));
    if(video){MediaMetadataRetriever r=new MediaMetadataRetriever();try{r.setDataSource(a,u);String s=clean(r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE),80);if(!s.isEmpty())out.put("videoDate",s);}catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}}
    else {try(InputStream is=cr.openInputStream(u)){if(is!=null){ExifInterface e=new ExifInterface(is);String dt=clean(e.getAttribute("DateTimeOriginal"),32),off=clean(e.getAttribute("OffsetTimeOriginal"),8);if(dt.matches("[0-9]{4}:[0-9]{2}:[0-9]{2} [0-9]{2}:[0-9]{2}:[0-9]{2}")){out.put("exifOriginal",dt);if(off.matches("[+-][0-9]{2}:[0-9]{2}"))out.put("exifOffset",off);}}}catch(Exception ignored){}}
    reply(w,id,out);
   }catch(Exception e){error(w,id,"ORIGINAL_METADATA_UNAVAILABLE");}finally{BUSY.set(false);}
  },"moa-life833-meta").start()).show();
  return true;
 }
}
