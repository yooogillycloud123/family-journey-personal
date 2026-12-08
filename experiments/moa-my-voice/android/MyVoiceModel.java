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
  }finally{tmp.delete();}
 }
 private MyVoiceModel(){}
}
