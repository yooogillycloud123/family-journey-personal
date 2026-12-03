package com.juhyeon.familyjournea.ai;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.net.Uri;
import android.os.*;
import android.util.Base64;
import android.webkit.WebView;
import org.json.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

// User-driven attachment/return only. Never invokes an AI API.
public final class MoaFree827 {
 private static final String AUTH="com.juhyeon.familyjournea.free827";
 private static final AtomicBoolean WORK=new AtomicBoolean();
 private static final long TTL=30*60*1000L;
 private static final String TOKEN="[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";
 private static final String KEY="[0-9]{4}-[0-9]{2}-[0-9]{2}\\|v?[0-9]{1,18}";
 private static Activity activity(WebView w){Context c=w.getContext();while(c instanceof ContextWrapper && !(c instanceof Activity)){Context n=((ContextWrapper)c).getBaseContext();if(n==c)break;c=n;}return c instanceof Activity?(Activity)c:null;}
 private static boolean alive(WebView w,Activity a){return a!=null&&!a.isFinishing()&&!a.isDestroyed()&&MoaInline755.trusted(w);}
 private static JSONObject obj(Object...v)throws JSONException{JSONObject j=new JSONObject();for(int i=0;i<v.length;i+=2)j.put((String)v[i],v[i+1]);return j;}
 private static void reply(WebView w,String id,JSONObject data){if(w==null)return;w.post(()->{if(MoaInline755.trusted(w))w.evaluateJavascript("window.MoaInline755?.freeResult827?.("+JSONObject.quote(id)+","+data.toString()+")",null);});}
 private static void error(WebView w,String id,String code){try{reply(w,id,obj("status","error","code",code));}catch(Exception ignored){}}
 private static File root(Context c){File f=new File(c.getCacheDir(),"moa-free827");f.mkdirs();return f;}
 private static File file(Context c,String token){if(!token.matches(TOKEN))throw new IllegalArgumentException("BAD_PACKET");return new File(root(c),token+".jpg");}
 private static LinkedHashSet<String> keys(JSONObject req)throws Exception{JSONArray a=req.getJSONArray("keys");if(a.length()<1||a.length()>10)throw new IOException("BAD_COUNT");LinkedHashSet<String> s=new LinkedHashSet<>();for(int i=0;i<a.length();i++){String k=a.getString(i);if(!k.matches(KEY)||!s.add(k))throw new IOException("BAD_SCOPE");}return s;}
 public static boolean handle(WebView w,JSONObject q,boolean background,boolean busy){
  String op=q.optString("op");if(!op.startsWith("free827"))return false;
  String id=q.optString("id");if(w==null||background||busy||!MoaInline755.trusted(w)){error(w,id,"LOCAL_NOT_READY");return true;}
  Activity a=activity(w);if(!alive(w,a)||!a.hasWindowFocus()){error(w,id,"FOREGROUND_REQUIRED");return true;}
  boolean owned=false;
  try{
   if("free827LifeMeta".equals(op)){if(WORK.get())throw new IOException("BUSY");return MoaLife833Meta.start(w,a,id,q);}
   if("free827Pick".equals(op)||"free827Clipboard".equals(op)){
    if(WORK.get())throw new IOException("BUSY");
    return MoaFree829Import.start(w,a,id,"free827Clipboard".equals(op));
   }
   if("free827Discard".equals(op)){
    String token=q.getString("token");File f=file(a,token);
    a.revokeUriPermission(Uri.parse("content://"+AUTH+"/"+token+".jpg"),Intent.FLAG_GRANT_READ_URI_PERMISSION);
    if(f.exists())f.delete();
    reply(w,id,obj("status","discarded"));return true;
   }
   if("free827Share".equals(op)){
    String token=q.getString("token"),prompt=q.getString("prompt");
    File f=file(a,token);if(!f.isFile()||System.currentTimeMillis()-f.lastModified()>TTL||prompt.length()>40000)throw new IOException("PACKET_EXPIRED");
    if(WORK.get())throw new IOException("BUSY");
    Uri uri=Uri.parse("content://"+AUTH+"/"+token+".jpg");
    Intent i=new Intent(Intent.ACTION_SEND);i.setType("image/jpeg");i.putExtra(Intent.EXTRA_STREAM,uri);i.putExtra(Intent.EXTRA_TEXT,prompt);i.setClipData(ClipData.newUri(a.getContentResolver(),"MOA learning frames",uri));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);i.setPackage("com.openai.chatgpt");
    ClipboardManager clip=(ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE);clip.setPrimaryClip(ClipData.newPlainText("MOA 학습 요청",prompt));
    try{a.startActivity(i);reply(w,id,obj("status","opened","route","chatgpt"));}catch(ActivityNotFoundException e){a.startActivity(Intent.createChooser(i.setPackage(null),"ChatGPT 선택"));reply(w,id,obj("status","opened","route","chooser"));}
    return true;
   }
   boolean verify="free827Verify".equals(op);
   if(!verify&&!"free827Prepare".equals(op))throw new IOException("INVALID_REQUEST");
   LinkedHashSet<String> scope=keys(q);if(!WORK.compareAndSet(false,true))throw new IOException("BUSY");owned=true;
   String msg=verify?"반환된 카드의 원본 미디어가 변경되지 않았는지 기기에서만 확인합니다.":"등록된 미학습 자료 "+scope.size()+"건의 사진과 영상 일부 프레임을 학습용 이미지로 만듭니다. 다음 화면에서 ChatGPT 전송 여부를 직접 확인하세요.";
   new AlertDialog.Builder(a).setTitle(verify?"학습자료 가져오기":"ChatGPT 무료 반자동").setMessage(msg).setNegativeButton("취소",(dialog,which)->{WORK.set(false);error(w,id,"CANCELLED");}).setOnCancelListener(d->{WORK.set(false);error(w,id,"CANCELLED");}).setPositiveButton("확인",(dialog,which)->{
     new Thread(()->{try{
      long started=SystemClock.elapsedRealtime();JSONArray rows=new JSONArray();ArrayList<Bitmap> tiles=new ArrayList<>();ArrayList<String> titles=new ArrayList<>();
      MoaRelayMedia reader=new MoaRelayMedia(a.getContentResolver(),(day,media)->scope.contains(day+"|"+media)&&SystemClock.elapsedRealtime()-started<240000&&!Thread.currentThread().isInterrupted());
      int n=0;
      try{
       for(String k:scope){
        String[] p=k.split("\\|",-1);JSONObject m=reader.read(p[0],p[1],verify);
        JSONObject row=obj("key",k,"sha",m.getString("originalSha256"),"kind",m.getString("kind"));
        if(!verify){
         JSONArray imgs=m.getJSONArray("images");if(imgs.length()<1||imgs.length()>6)throw new IOException("MEDIA_UNAVAILABLE");if(tiles.size()+imgs.length()>30)throw new IOException("FRAME_LIMIT_CHOOSE_FEWER");
         for(int j=0;j<imgs.length();j++){JSONObject v=imgs.getJSONObject(j);byte[] bytes=Base64.decode(v.getString("data"),Base64.DEFAULT);BitmapFactory.Options options=new BitmapFactory.Options();options.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);
         if(options.outWidth<=0||options.outHeight<=0)throw new IOException("MEDIA_UNAVAILABLE");
         int sample=1;while(Math.max(options.outWidth,options.outHeight)/sample>1200)sample*=2;options.inJustDecodeBounds=false;options.inSampleSize=sample;options.inPreferredConfig=Bitmap.Config.RGB_565;
         Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,options);if(bitmap==null)throw new IOException("MEDIA_UNAVAILABLE");tiles.add(bitmap);titles.add("ITEM "+(n+1)+(p[1].startsWith("v")?" / VIDEO FRAME "+(j+1)+" / "+v.optLong("timestampMs")+" ms":" / PHOTO"));}
         row.put("frames",imgs.length());
        }
        rows.put(row);n++;
       }
       JSONObject result=obj("status",verify?"verified":"prepared","rows",rows);
       if(!verify){
        String token=UUID.randomUUID().toString();File out=file(a,token);
        for(File old:Objects.requireNonNull(root(a).listFiles()))if(old.isFile()&&System.currentTimeMillis()-old.lastModified()>TTL)old.delete();
        int cols=tiles.size()<=6?2:tiles.size()<=15?3:5,tileW=780,tileH=610,rowsN=(tiles.size()+cols-1)/cols;
        Bitmap sheet=Bitmap.createBitmap(cols*tileW,rowsN*tileH,Bitmap.Config.RGB_565);
        try{
         Canvas canvas=new Canvas(sheet);canvas.drawColor(Color.WHITE);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);paint.setTextSize(26);paint.setColor(Color.BLACK);
         for(int t=0;t<tiles.size();t++){Bitmap bm=tiles.get(t);int x=(t%cols)*tileW,y=(t/cols)*tileH;float scale=Math.min((tileW-16f)/bm.getWidth(),(tileH-54f)/bm.getHeight());float w1=bm.getWidth()*scale,h1=bm.getHeight()*scale;canvas.drawText(titles.get(t),x+8,y+34,paint);canvas.drawBitmap(bm,null,new RectF(x+(tileW-w1)/2,y+48,x+(tileW+w1)/2,y+48+h1),paint);}
         try(FileOutputStream fos=new FileOutputStream(out)){if(!sheet.compress(Bitmap.CompressFormat.JPEG,88,fos))throw new IOException("ENCODE_FAILED");fos.getFD().sync();}
        }finally{sheet.recycle();}
        if(out.length()>20L*1024*1024) {out.delete();throw new IOException("PACKET_TOO_LARGE");}
        result.put("token",token);
       }
       reply(w,id,result);
      }finally{for(Bitmap bm:tiles)bm.recycle();}
     }catch(OutOfMemoryError e){error(w,id,"FRAME_MEMORY_LIMIT_CHOOSE_FEWER");}catch(Exception e){String code=e.getMessage();error(w,id,code!=null&&code.matches("[A-Z0-9_]{1,64}")?code:"MEDIA_PREPARE_FAILED");}finally{WORK.set(false);}},"moa-free827").start();
   }).show();
  }catch(Exception e){if(owned)WORK.set(false);error(w,id,"FREE_REQUEST_FAILED");}
  return true;
 }
 public static final class Provider extends ContentProvider {
  @Override public boolean onCreate(){return true;}
  private File resolve(Uri uri)throws FileNotFoundException{String s=uri.getLastPathSegment();if(!AUTH.equals(uri.getAuthority())||uri.getPathSegments().size()!=1||s==null||!s.matches(TOKEN+"\\.jpg"))throw new FileNotFoundException();File f=file(getContext(),s.substring(0,s.length()-4));if(!f.isFile()||System.currentTimeMillis()-f.lastModified()>TTL)throw new FileNotFoundException();return f;}
  @Override public ParcelFileDescriptor openFile(Uri uri,String mode)throws FileNotFoundException{if(!"r".equals(mode))throw new FileNotFoundException();return ParcelFileDescriptor.open(resolve(uri),ParcelFileDescriptor.MODE_READ_ONLY);}
  @Override public String getType(Uri u){return "image/jpeg";}
  @Override public android.database.Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort){try{File f=resolve(uri);String[] cols=projection==null?new String[]{"_display_name","_size"}:projection;android.database.MatrixCursor c=new android.database.MatrixCursor(cols);Object[] row=new Object[cols.length];for(int j=0;j<cols.length;j++)row[j]="_display_name".equals(cols[j])?"MOA-learning.jpg":"_size".equals(cols[j])?f.length():null;c.addRow(row);return c;}catch(Exception e){return null;}}
  @Override public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
  @Override public int update(Uri u,ContentValues v,String s,String[] a){throw new UnsupportedOperationException();}
  @Override public int delete(Uri u,String s,String[] a){throw new UnsupportedOperationException();}
 }
}
