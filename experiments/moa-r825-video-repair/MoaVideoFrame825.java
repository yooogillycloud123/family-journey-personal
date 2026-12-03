package com.juhyeon.familyjournea.ai;

import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.util.Log;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.InterruptedIOException;

/** Exact R823 video-only call-site replacement. Does not change photo decoder,
 * registration scope, original SHA-256, card schema, media limits or storage. */
public final class MoaVideoFrame825 {
 private static final String TAG="MoaVideoFrame825";
 private static final long MAX_FULL_PIXELS=12_000_000L;
 private MoaVideoFrame825(){}
 private static void interruptCheck() throws InterruptedIOException {
  if(Thread.currentThread().isInterrupted()) throw new InterruptedIOException("VIDEO_READ_INTERRUPTED");
 }
 public static void setSource(MediaMetadataRetriever r,FileDescriptor fd)throws IOException{
  interruptCheck();
  try{r.setDataSource(fd);}catch(SecurityException e){throw e;}catch(RuntimeException e){throw new IOException("VIDEO_SOURCE_FAILED",e);}
 }
 public static String metadata(MediaMetadataRetriever r,int key)throws IOException{
  interruptCheck();
  try{
   String value=r.extractMetadata(key);
   if(value==null||!value.matches("[0-9]{1,18}"))throw new IOException("VIDEO_METADATA_FAILED");
   long n=Long.parseLong(value);
   if((key==18||key==19)&&n>Integer.MAX_VALUE)throw new IOException("VIDEO_METADATA_FAILED");
   return value;
  }catch(SecurityException e){throw e;}catch(RuntimeException e){throw new IOException("VIDEO_METADATA_FAILED",e);}
 }
 private static Bitmap scaled(MediaMetadataRetriever r,long us,int opt,int w,int h){
  try{return r.getScaledFrameAtTime(us,opt,w,h);}catch(SecurityException e){throw e;}catch(RuntimeException e){return null;}
 }
 public static Bitmap frame(MediaMetadataRetriever r,long us,int originalOpt,int w,int h)throws IOException{
  interruptCheck();
  if(us<0||w<1||h<1)throw new IOException("VIDEO_DIMENSIONS_INVALID");
  // First call exactly preserves the original closest-frame path. Only failed
  // samples take alternate sync modes, with the same requested sample time.
  Bitmap b=scaled(r,us,originalOpt,w,h);
  if(b!=null)return b;
  for(int opt:new int[]{MediaMetadataRetriever.OPTION_CLOSEST_SYNC,MediaMetadataRetriever.OPTION_PREVIOUS_SYNC,MediaMetadataRetriever.OPTION_NEXT_SYNC}){
   if(opt==originalOpt)continue;
   interruptCheck();b=scaled(r,us,opt,w,h);
   if(b!=null){Log.i(TAG,"VIDEO_FRAME_SYNC_FALLBACK");return b;}
  }
  // Never decode an unbounded 4K/8K bitmap; no guessed or unrelated thumbnail.
  // This fallback is deliberately limited and never runs for successful samples.
  long width=0,height=0;
  try{width=Long.parseLong(metadata(r,18));height=Long.parseLong(metadata(r,19));}
  catch(SecurityException e){throw e;}catch(InterruptedIOException e){throw e;}catch(IOException|RuntimeException e){Log.i(TAG,"VIDEO_FRAME_FULL_METADATA_UNAVAILABLE");}
  if(width>0&&height>0&&width<=MAX_FULL_PIXELS/height){
   interruptCheck();
   Bitmap raw=null;
   try{
    raw=r.getFrameAtTime(us,MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
    if(raw!=null){
     Bitmap result=Bitmap.createScaledBitmap(raw,w,h,true);
     if(result==raw)raw=null;
     Log.i(TAG,"VIDEO_FRAME_BOUNDED_FULL_FALLBACK");
     return result;
    }
   }catch(SecurityException e){throw e;}catch(RuntimeException e){Log.i(TAG,"VIDEO_FRAME_FULL_FAILED");}
   finally{if(raw!=null)raw.recycle();}
  }
  Log.i(TAG,"VIDEO_FRAME_NULL_SKIPPED");
  return null;
 }
 public static boolean isVideoReadError(String c){
  return "VIDEO_FRAMES_UNAVAILABLE".equals(c)||"VIDEO_DIMENSIONS_INVALID".equals(c)||"VIDEO_TOO_SHORT".equals(c)||"VIDEO_UNAVAILABLE".equals(c)||"VIDEO_SOURCE_FAILED".equals(c)||"VIDEO_METADATA_FAILED".equals(c);
 }
}
