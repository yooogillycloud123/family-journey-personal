package com.juhyeon.familyjourney;
import android.content.Context;
import android.net.Uri;
import android.media.*;
import java.io.*;
import java.nio.*;
/** Platform-only decoder; bounded private PCM segments. */
public final class MyVoicePcmDecoder {
 private static final int RATE=16000,CHUNK=RATE*300,MAX=RATE*7200;
 public interface Consumer {void accept(File wav)throws Exception;}
 private static final class Sink implements Closeable {
  final File dir;final Consumer consumer;RandomAccessFile out;File current;int count,total;
  Sink(File dir,Consumer consumer){this.dir=dir;this.consumer=consumer;}
  void le(int v,int n)throws IOException{for(int i=0;i<n;i++)out.write((v>>>(8*i))&255);}
  void sample(int value)throws Exception{
   if(total>=MAX)throw new IOException("AUDIO_LIMIT_2H");
   if(out==null){current=File.createTempFile("pcm_",".wav",dir);out=new RandomAccessFile(current,"rw");out.write(new byte[44]);count=0;}
   le(value,2);count++;total++;if(count==CHUNK)flush();
  }
  void flush()throws Exception{
   if(out==null)return;
   File f=current;try{out.seek(0);out.writeBytes("RIFF");le(36+count*2,4);out.writeBytes("WAVEfmt ");le(16,4);le(1,2);le(1,2);le(RATE,4);le(RATE*2,4);le(2,2);le(16,2);out.writeBytes("data");le(count*2,4);out.close();out=null;current=null;consumer.accept(f);}
   finally{if(out!=null){out.close();out=null;}f.delete();current=null;}
  }
  public void close()throws IOException{if(out!=null)out.close();if(current!=null)current.delete();}
 }
 static final class Resample {
  final int sourceRate;long phase;double sum;
  Resample(int sourceRate){if(sourceRate<8000||sourceRate>192000)throw new IllegalArgumentException("BAD_RATE");this.sourceRate=sourceRate;}
  void frame(int value,Sink sink)throws Exception{
   long remain=RATE;
   while(remain>0){long take=Math.min(remain,sourceRate-phase);sum+=value*(double)take;phase+=take;remain-=take;
    if(phase==sourceRate){sink.sample((int)Math.round(sum/sourceRate));phase=0;sum=0;}
   }
  }
  void finish(Sink sink)throws Exception{if(phase>0){sink.sample((int)Math.round(sum/phase));phase=0;sum=0;}}
 }
 public static void decode(Context c,Uri uri,Consumer consumer)throws Exception{
  if(!"file".equals(uri.getScheme())&&!"content".equals(uri.getScheme()))throw new IOException("LOCAL_AUDIO_REQUIRED");
  File dir=new File(c.getCacheDir(),"myvoice_pcm");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("PCM_DIR");
  MediaExtractor ex=new MediaExtractor();MediaCodec codec=null;boolean started=false;
  try(Sink sink=new Sink(dir,consumer)){
   if("file".equals(uri.getScheme()))ex.setDataSource(uri.getPath());else ex.setDataSource(c,uri,null);
   int track=-1;MediaFormat format=null;
   for(int i=0;i<ex.getTrackCount();i++){MediaFormat f=ex.getTrackFormat(i);String m=f.getString(MediaFormat.KEY_MIME);if(m!=null&&m.startsWith("audio/")){track=i;format=f;break;}}
   if(track<0||format==null)throw new IOException("AUDIO_TRACK_MISSING");
   if(format.containsKey(MediaFormat.KEY_DURATION)&&format.getLong(MediaFormat.KEY_DURATION)>7200000000L)throw new IOException("AUDIO_LIMIT_2H");
   ex.selectTrack(track);String mime=format.getString(MediaFormat.KEY_MIME);
   codec=MediaCodec.createDecoderByType(mime);codec.configure(format,null,null,0);codec.start();started=true;
   boolean inEnd=false,outEnd=false;MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();Resample resample=null;int channels=0;long idle=android.os.SystemClock.elapsedRealtime();
   while(!outEnd){
    if(Thread.currentThread().isInterrupted())throw new IOException("DECODE_CANCELLED");
    if(!inEnd){int i=codec.dequeueInputBuffer(10000);if(i>=0){ByteBuffer b=codec.getInputBuffer(i);if(b==null)throw new IOException("INPUT_BUFFER");b.clear();int n=ex.readSampleData(b,0);if(n<0){codec.queueInputBuffer(i,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);inEnd=true;}else{codec.queueInputBuffer(i,0,n,Math.max(0,ex.getSampleTime()),0);ex.advance();}idle=android.os.SystemClock.elapsedRealtime();}}
    int o=codec.dequeueOutputBuffer(info,10000);
    if(o==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){
     MediaFormat f=codec.getOutputFormat();int enc=f.containsKey(MediaFormat.KEY_PCM_ENCODING)?f.getInteger(MediaFormat.KEY_PCM_ENCODING):AudioFormat.ENCODING_PCM_16BIT;
     int rate=f.getInteger(MediaFormat.KEY_SAMPLE_RATE),ch=f.getInteger(MediaFormat.KEY_CHANNEL_COUNT);
     if(enc!=AudioFormat.ENCODING_PCM_16BIT||ch<1||ch>8)throw new IOException("PCM_FORMAT_UNSUPPORTED");
     if(resample!=null&&(resample.sourceRate!=rate||channels!=ch))throw new IOException("PCM_FORMAT_CHANGED");
     if(resample==null)resample=new Resample(rate);channels=ch;idle=android.os.SystemClock.elapsedRealtime();
    }else if(o>=0){
     try{
      if(info.size>0&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0){
       if(resample==null||channels==0||info.size%(2*channels)!=0)throw new IOException("PCM_FRAME_INVALID");
       ByteBuffer b=codec.getOutputBuffer(o);if(b==null)throw new IOException("OUTPUT_BUFFER");
       b.position(info.offset);b.limit(info.offset+info.size);b.order(ByteOrder.LITTLE_ENDIAN);
       while(b.remaining()>=channels*2){int v=0;for(int k=0;k<channels;k++)v+=b.getShort();resample.frame(v/channels,sink);}
      }
      outEnd=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
     }finally{codec.releaseOutputBuffer(o,false);}
     idle=android.os.SystemClock.elapsedRealtime();
    }
    if(android.os.SystemClock.elapsedRealtime()-idle>30000)throw new IOException("DECODER_STALLED");
   }
   if(resample!=null)resample.finish(sink);if(sink.total==0)throw new IOException("EMPTY_PCM");sink.flush();
  }finally{if(codec!=null){if(started)try{codec.stop();}catch(Exception ignored){}codec.release();}ex.release();}
 }
 private MyVoicePcmDecoder(){}
}
