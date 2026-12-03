package com.juhyeon.familyjournea.ai;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.webkit.WebView;
import java.io.*;
import java.lang.ref.WeakReference;
import java.nio.*;
import java.nio.charset.*;
import org.json.*;

// Only user-triggered reading of an already downloaded file or clipboard text.
// No accessibility service, external UI extraction, broad storage permission, or network.
public final class MoaFree829Import extends Activity {
 private static final int MAX=2700000, CHUNK=24000;
 private static final int PICK=829;
 private static Pending pending;
 private static final class Pending {
  final WeakReference<WebView> w;final String id;final long started;
  Pending(WebView view,String i){w=new WeakReference<>(view);id=i;started=SystemClock.elapsedRealtime();}
 }
 private static synchronized Pending take(){Pending p=pending;pending=null;return p;}
 private static void emit(Pending p,JSONObject data){
  WebView w=p.w.get();if(w==null)return;
  w.post(()->{if(MoaInline755.trusted(w))w.evaluateJavascript("window.MoaInline755?.freeResult827?.("+JSONObject.quote(p.id)+","+data.toString()+")",null);});
 }
 private static JSONObject obj(Object...args)throws JSONException{JSONObject o=new JSONObject();for(int i=0;i<args.length;i+=2)o.put((String)args[i],args[i+1]);return o;}
 private static void err(Pending p,String code){if(p!=null)try{emit(p,obj("status","error","code",code));}catch(Exception e){}}
 private static void deliver(Pending p,String raw)throws Exception{
  if(SystemClock.elapsedRealtime()-p.started>300000)throw new IOException("FILE_REQUEST_EXPIRED");
  if(raw==null||raw.length()>MAX||raw.getBytes(StandardCharsets.UTF_8).length>MAX)throw new IOException("FILE_TOO_LARGE");
  if(raw.startsWith("\uFEFF"))raw=raw.substring(1);
  String t=raw.trim();
  // The same JS parser independently validates packet, full R791 schema and actual local source.
  if(t.startsWith("```")){int start=t.indexOf('\n');if(start<0||!t.endsWith("```"))throw new IOException("INVALID_MOA_JSON");t=t.substring(start+1,t.length()-3).trim();}
  JSONObject o=new JSONObject(t);
  if(!"MOA_FREE_BATCH_R791_V1".equals(o.optString("format"))||o.optJSONArray("cards")==null||o.optJSONArray("cards").length()<1||o.optJSONArray("cards").length()>10)throw new IOException("INVALID_MOA_JSON");
  java.util.ArrayList<String> pieces=new java.util.ArrayList<>();int pos=0;
  while(pos<raw.length()){int end=Math.min(raw.length(),pos+CHUNK);if(end<raw.length()&&Character.isHighSurrogate(raw.charAt(end-1)))end--;pieces.add(raw.substring(pos,end));pos=end;}
  int n=pieces.size();for(int i=0;i<n;i++)emit(p,obj("status","fileChunk","index",i,"total",n,"text",pieces.get(i)));
  emit(p,obj("status","fileComplete","total",n));
 }
 public static boolean start(WebView w,Activity a,String id,boolean clip){
  Pending p=new Pending(w,id);
  if(!MoaInline755.trusted(w)||!a.hasWindowFocus()){err(p,"FOREGROUND_REQUIRED");return true;}
  if(clip){
   try{ClipboardManager m=(ClipboardManager)a.getSystemService(CLIPBOARD_SERVICE);ClipData d=m.getPrimaryClip();if(d==null||d.getItemCount()!=1||d.getItemAt(0).getText()==null)throw new IOException("CLIPBOARD_EMPTY");
    String s=d.getItemAt(0).getText().toString();new Thread(()->{try{deliver(p,s);}catch(Exception e){err(p,"INVALID_MOA_JSON");}},"moa-return-clipboard").start();
   }catch(Exception e){err(p,"CLIPBOARD_EMPTY");}return true;
  }
  synchronized(MoaFree829Import.class){if(pending!=null&&SystemClock.elapsedRealtime()-pending.started<300000){err(p,"FILE_PICKER_BUSY");return true;}pending=p;}
  try{a.startActivity(new Intent(a,MoaFree829Import.class));}catch(Exception e){take();err(p,"FILE_PICKER_UNAVAILABLE");}return true;
 }
 @Override public void onCreate(Bundle state){
  super.onCreate(state);if(pending==null){finish();return;}if(state!=null)return;
  try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivityForResult(i,PICK);}
  catch(Exception e){err(take(),"FILE_PICKER_UNAVAILABLE");finish();}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);if(request!=PICK)return;
  Pending p=take();if(p==null){finish();return;}
  Uri u=data==null?null:data.getData();
  if(result!=RESULT_OK||u==null){err(p,"CANCELLED");finish();return;}
  if(!"content".equals(u.getScheme())){err(p,"INVALID_DOCUMENT_URI");finish();return;}
  new Thread(()->{try(InputStream in=getContentResolver().openInputStream(u)){
   if(in==null)throw new IOException("FILE_READ_FAILED");
   ByteArrayOutputStream buf=new ByteArrayOutputStream();byte[] a=new byte[16384];int n;
   while((n=in.read(a))!=-1){if(buf.size()+n>MAX)throw new IOException("FILE_TOO_LARGE");buf.write(a,0,n);}
   String raw=StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(buf.toByteArray())).toString();
   deliver(p,raw);
  }catch(Exception e){String msg=e.getMessage();err(p,msg!=null&&msg.matches("[A-Z0-9_]{1,64}")?msg:"FILE_READ_FAILED");}finally{runOnUiThread(()->finish());}},"moa-return-file").start();
 }
}
