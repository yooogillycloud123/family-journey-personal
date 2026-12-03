package com.juhyeon.familyjournea.ai;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import java.io.IOException;
public final class VideoFrame825Test {
 static int n;
 static void ok(boolean b,String label){if(!b)throw new AssertionError(label);n++;System.out.println("PASS "+label);}
 static MediaMetadataRetriever r(){return new MediaMetadataRetriever();}
 public static void main(String[] args)throws Exception{
  MediaMetadataRetriever a=r();a.successOption=3;
  ok(MoaVideoFrame825.frame(a,5000,3,640,480)!=null&&a.scaledCalls==1&&a.fullCalls==0,"existing frame succeeds on first original call");
  a=r();a.successOption=2;ok(MoaVideoFrame825.frame(a,5000,3,640,480)!=null&&a.scaledCalls==2&&a.lastTime==5000,"null frame recovered by same-time sync fallback");
  a=r();a.throwFirst=true;a.successOption=0;ok(MoaVideoFrame825.frame(a,5000,3,640,480)!=null&&a.scaledCalls==3,"decoder exception recovered with alternate sync");
  a=r();a.fullSuccess=true;ok(MoaVideoFrame825.frame(a,5000,3,640,480)!=null&&a.scaledCalls==4&&a.fullCalls==1&&a.lastRaw.recycled,"bounded full fallback scales and releases raw bitmap");
  a=r();a.width="7680";a.height="4320";a.fullSuccess=true;ok(MoaVideoFrame825.frame(a,5000,3,640,480)==null&&a.scaledCalls==4&&a.fullCalls==0,"8K full decode blocked; failed sample may be skipped");
  a=r();a.fullSuccess=false;ok(MoaVideoFrame825.frame(a,5000,3,640,480)==null&&a.fullCalls==1,"all attempts fail without fake image");
  a=r();a.security=true;try{MoaVideoFrame825.frame(a,5000,3,640,480);throw new AssertionError("permission swallowed");}catch(SecurityException e){ok(a.scaledCalls==1,"permission failure never bypassed");}
  a=r();a.width=null;try{MoaVideoFrame825.metadata(a,18);throw new AssertionError("metadata not rejected");}catch(IOException e){ok("VIDEO_METADATA_FAILED".equals(e.getMessage()),"missing metadata has exact stage");}
  a=r();a.sourceFailure=true;try{MoaVideoFrame825.setSource(a,new java.io.FileDescriptor());throw new AssertionError("source not rejected");}catch(IOException e){ok("VIDEO_SOURCE_FAILED".equals(e.getMessage()),"source failure has exact stage");}
  Thread.currentThread().interrupt();try{MoaVideoFrame825.frame(r(),5000,3,640,480);throw new AssertionError("interrupt ignored");}catch(java.io.InterruptedIOException e){ok(true,"cancel before decoder");}finally{Thread.interrupted();}
  ok(MoaVideoFrame825.isVideoReadError("VIDEO_FRAMES_UNAVAILABLE")&&!MoaVideoFrame825.isVideoReadError("MEDIA_NOT_AUTHORIZED"),"specific read failure skip without bypassing scope");
  System.out.println("VIDEO_FRAME_825_TEST_PASS "+n);
 }
}
