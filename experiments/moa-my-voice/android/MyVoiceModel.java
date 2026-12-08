package com.juhyeon.familyjourney;
import android.content.Context;
import android.net.Uri;
import java.io.*;
import java.security.MessageDigest;
public final class MyVoiceModel {
 public static final String URL="https://huggingface.co/ggerganov/whisper.cpp/resolve/0b364b566045a405be7225ee1e415a073e04da77/ggml-small-q5_1.bin";
 private static final String SHA="ae85e4a935d7a567bd102fe55afc16bb595bdb618e11b2fc7591bc08120411bb";
 public static File file(Context c){return new File(c.getNoBackupFilesDir(),"myvoice_small_q5_1.bin");}
 public static boolean available(Context c){return file(c).isFile()&&file(c).length()>180000000L&&file(c).length()<200000000L;}
 public static synchronized void install(Context c,Uri uri)throws Exception{
  if(uri==null||!"content".equals(uri.getScheme()))throw new IOException("MODEL_URI_REQUIRED");
  File dst=file(c),tmp=new File(dst.getParentFile(),dst.getName()+".partial");
  try{
   MessageDigest d=MessageDigest.getInstance("SHA-256"); long n=0;
   try(InputStream in=c.getContentResolver().openInputStream(uri);FileOutputStream out=new FileOutputStream(tmp)){
    if(in==null)throw new IOException("MODEL_READ_FAILED");
    byte[] b=new byte[65536];for(int k;(k=in.read(b))!=-1;){if(k==0)continue;n+=k;if(n>200000000L)throw new IOException("MODEL_TOO_LARGE");out.write(b,0,k);d.update(b,0,k);}out.getFD().sync();
   }
   StringBuilder h=new StringBuilder();for(byte b:d.digest())h.append(String.format(java.util.Locale.ROOT,"%02x",b&255));
   if(!SHA.equals(h.toString()))throw new IOException("MODEL_SHA_MISMATCH");
   if(!tmp.renameTo(dst))throw new IOException("MODEL_COMMIT_FAILED");
   verifiedSize=-1;verifiedModified=-1;
  }finally{tmp.delete();}
 }
 private static final long MAX_BYTES=200000000L;
 private static volatile long verifiedSize=-1,verifiedModified=-1;
 private static String digest(File f)throws Exception{
  MessageDigest d=MessageDigest.getInstance("SHA-256");
  try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("MODEL_CANCELLED");if(n>0)d.update(b,0,n);}}
  StringBuilder h=new StringBuilder();for(byte v:d.digest())h.append(String.format(java.util.Locale.ROOT,"%02x",v&255));return h.toString();
 }
 public static synchronized void verify(Context c)throws Exception{
  File f=file(c);if(!available(c))throw new IOException("MODEL_REQUIRED");
  if(verifiedSize==f.length()&&verifiedModified==f.lastModified())return;
  if(!SHA.equals(digest(f)))throw new IOException("MODEL_SHA_MISMATCH");
  verifiedSize=f.length();verifiedModified=f.lastModified();
 }
 private static boolean trusted(java.net.URL u){
  String h=u.getHost().toLowerCase(java.util.Locale.ROOT);
  return "https".equals(u.getProtocol())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443)&&(h.equals("huggingface.co")||h.endsWith(".huggingface.co")||h.endsWith(".hf.co"));
 }
 /** User-triggered resumable download of a pinned public model. No account, no audio upload. */
 public static synchronized void download(Context c)throws Exception{
  File dst=file(c),part=new File(dst.getParentFile(),dst.getName()+".download");
  if(available(c)){try{verify(c);return;}catch(InterruptedIOException e){throw e;}catch(IOException bad){if(!"MODEL_SHA_MISMATCH".equals(bad.getMessage()))throw bad;}}
  if(part.length()>MAX_BYTES&&!part.delete())throw new IOException("MODEL_PARTIAL_INVALID");
  if(part.length()>180000000L&&SHA.equals(digest(part))){commitDownload(c,part,dst);return;}
  long offset=part.length();
  if(dst.getParentFile().getUsableSpace()<MAX_BYTES-offset+32L*1024*1024)throw new IOException("MODEL_STORAGE_LOW");
  java.net.URL u=new java.net.URL(URL);java.net.HttpURLConnection conn=null;
  try{
   int status=-1;
   for(int hops=0;hops<6;hops++){
    if(!trusted(u))throw new IOException("MODEL_REDIRECT_DENIED");
    conn=(java.net.HttpURLConnection)u.openConnection();conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(20000);conn.setReadTimeout(30000);conn.setRequestProperty("Accept-Encoding","identity");
    if(offset>0)conn.setRequestProperty("Range","bytes="+offset+"-");
    status=conn.getResponseCode();if(status==301||status==302||status==303||status==307||status==308){
     String next=conn.getHeaderField("Location");if(next==null)throw new IOException("MODEL_REDIRECT_MISSING");u=new java.net.URL(u,next);conn.disconnect();conn=null;continue;
    }break;
   }
   if(conn==null)throw new IOException("MODEL_REDIRECT_LIMIT");
   long expected=-1,totalExpected=-1;boolean append=false;
   if(status==206){
    String range=conn.getHeaderField("Content-Range");java.util.regex.Matcher m=java.util.regex.Pattern.compile("bytes ([0-9]+)-([0-9]+)/([0-9]+)").matcher(range==null?"":range);
    if(!m.matches())throw new IOException("MODEL_RANGE_INVALID");
    long first=Long.parseLong(m.group(1)),last=Long.parseLong(m.group(2)),total=Long.parseLong(m.group(3));
    if(first!=offset||last<first||last>=total||total>MAX_BYTES||total<=180000000L)throw new IOException("MODEL_RANGE_INVALID");
    expected=last+1;totalExpected=total;append=offset>0;
   }else if(status==200){offset=0;long n=conn.getContentLengthLong();if(n>MAX_BYTES)throw new IOException("MODEL_TOO_LARGE");expected=n;}
   else if(status==416){if(!part.delete()&&part.exists())throw new IOException("MODEL_PARTIAL_INVALID");throw new IOException("MODEL_RANGE_RESTART_REQUIRED");}
   else throw new IOException("MODEL_HTTP_"+status);
   long size=offset;
   try(InputStream in=conn.getInputStream();FileOutputStream out=new FileOutputStream(part,append)){
    byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("MODEL_CANCELLED");if(n==0)continue;if(n>MAX_BYTES-size)throw new IOException("MODEL_TOO_LARGE");out.write(b,0,n);size+=n;}out.getFD().sync();
   }
   if(expected>=0&&size!=expected||totalExpected>=0&&size<totalExpected)throw new IOException("MODEL_DOWNLOAD_INCOMPLETE");
   if(size<=180000000L)throw new IOException("MODEL_DOWNLOAD_INCOMPLETE");
   if(!SHA.equals(digest(part))){part.delete();throw new IOException("MODEL_SHA_MISMATCH");}
   commitDownload(c,part,dst);
  }finally{if(conn!=null)conn.disconnect();}
 }
 private static void commitDownload(Context c,File part,File dst)throws Exception{
  if(!part.renameTo(dst))throw new IOException("MODEL_COMMIT_FAILED");
  verifiedSize=-1;verifiedModified=-1;verify(c);
 }
 private static final String VAD_URL="https://huggingface.co/ggml-org/whisper-vad/resolve/9ffd54a1e1ee413ddf265af9913beaf518d1639b/ggml-silero-v6.2.0.bin";
 private static final String VAD_SHA="2aa269b785eeb53a82983a20501ddf7c1d9c48e33ab63a41391ac6c9f7fb6987";
 private static final long VAD_BYTES=885098L;
 private static File vadFile(Context c){return new File(c.getNoBackupFilesDir(),"myvoice_silero_v6_2_0.bin");}
 private static long vadVerifiedModified=-1;
 public static synchronized File verifiedVad(Context c)throws Exception{
  File f=vadFile(c);
  if(!f.isFile()||f.length()!=VAD_BYTES)throw new IOException("VAD_MODEL_REQUIRED");
  if(vadVerifiedModified!=f.lastModified()){
   if(!VAD_SHA.equals(digest(f)))throw new IOException("VAD_SHA_MISMATCH");
   vadVerifiedModified=f.lastModified();
  }
  return f;
 }
 /** Pinned public MIT-licensed speech detection model, user-triggered only. */
 public static synchronized void downloadVad(Context c)throws Exception{
  File dst=vadFile(c),tmp=new File(dst.getParentFile(),dst.getName()+".partial");
  try{verifiedVad(c);return;}catch(IOException e){if(Thread.currentThread().isInterrupted())throw e;}
  java.net.URL u=new java.net.URL(VAD_URL);java.net.HttpURLConnection conn=null;
  try{
   int status=-1;
   for(int hops=0;hops<6;hops++){
    if(!trusted(u))throw new IOException("VAD_REDIRECT_DENIED");
    conn=(java.net.HttpURLConnection)u.openConnection();conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(20000);conn.setReadTimeout(30000);conn.setRequestProperty("Accept-Encoding","identity");
    status=conn.getResponseCode();if(status==301||status==302||status==303||status==307||status==308){
     String next=conn.getHeaderField("Location");if(next==null)throw new IOException("VAD_REDIRECT_MISSING");u=new java.net.URL(u,next);conn.disconnect();conn=null;continue;
    }break;
   }
   if(conn==null||status!=200)throw new IOException("VAD_HTTP_"+status);
   long size=0;
   try(InputStream in=conn.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){
    byte[] b=new byte[32768];for(int n;(n=in.read(b))!=-1;){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("VAD_CANCELLED");if(n==0)continue;if(n>VAD_BYTES-size)throw new IOException("VAD_SIZE");out.write(b,0,n);size+=n;}out.getFD().sync();
   }
   if(size!=VAD_BYTES||!VAD_SHA.equals(digest(tmp)))throw new IOException("VAD_SHA_MISMATCH");
   if(!tmp.renameTo(dst))throw new IOException("VAD_COMMIT_FAILED");vadVerifiedModified=-1;verifiedVad(c);
  }finally{if(conn!=null)conn.disconnect();tmp.delete();}
 }
 private MyVoiceModel(){}
}
