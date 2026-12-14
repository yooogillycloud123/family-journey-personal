package com.juhyeon.familyjourney;
import android.content.Context;
import android.os.SystemClock;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Dedicated local streaming keyword detector. Audio is never written by this class.
 * Reuses the app's existing Sherpa 1.13.4 native library; no competing AudioRecord. */
public final class MoaKeyword983 implements AutoCloseable {
 private final KeywordSpotter spotter;
 private OnlineStream stream;
 private final ThreadPoolExecutor executor=new ThreadPoolExecutor(1,1,0,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<Runnable>(24),new ThreadPoolExecutor.AbortPolicy());
 private final AtomicReference<VoiceCommand977.Command> ready=new AtomicReference<>(VoiceCommand977.Command.NONE);
 private final AtomicLong epoch=new AtomicLong();
 private volatile boolean failed,closed;
 private final Context c;
 private long lastHit;
 public MoaKeyword983(Context context)throws Exception{
  c=context.getApplicationContext();
  File dir=new File(c.getNoBackupFilesDir(),"moa_kws_983");
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("KWS directory");
  // Extract versioned bundled assets once, verifying every file against bundled manifest.
  java.util.Properties checks=new java.util.Properties();
  try(InputStream in=c.getAssets().open("moa_kws983/checks.properties")){checks.load(in);}
  for(String name:new String[]{"encoder.int8.onnx","decoder.int8.onnx","joiner.int8.onnx","tokens.txt","keywords.txt","bpe.model"}){
   String expected=checks.getProperty(name);
   if(expected==null||!expected.matches("[a-f0-9]{64}"))throw new IOException("KWS manifest");
   File target=new File(dir,name);
   if(!target.isFile()||!expected.equals(sha(target))){
    File tmp=new File(dir,name+".tmp");
    try(InputStream in=c.getAssets().open("moa_kws983/"+name);FileOutputStream out=new FileOutputStream(tmp)){
      byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;)out.write(b,0,n);out.getFD().sync();
    }
    if(!expected.equals(sha(tmp))||!tmp.renameTo(target)){tmp.delete();throw new IOException("KWS asset mismatch "+name);}
   }
  }
  OnlineTransducerModelConfig transducer=OnlineTransducerModelConfig.builder()
    .setEncoder(new File(dir,"encoder.int8.onnx").getAbsolutePath()).setDecoder(new File(dir,"decoder.int8.onnx").getAbsolutePath()).setJoiner(new File(dir,"joiner.int8.onnx").getAbsolutePath()).build();
  OnlineModelConfig model=OnlineModelConfig.builder().setTransducer(transducer).setTokens(new File(dir,"tokens.txt").getAbsolutePath())
   .setModelType("zipformer2").setModelingUnit("bpe").setBpeVocab(new File(dir,"bpe.model").getAbsolutePath()).setNumThreads(1).setDebug(false).build();
  spotter=new KeywordSpotter(KeywordSpotterConfig.builder().setOnlineModelConfig(model)
   .setKeywordsFile(new File(dir,"keywords.txt").getAbsolutePath()).setMaxActivePaths(4)
   .setKeywordsScore(1.0f).setKeywordsThreshold(0.50f).setNumTrailingBlanks(2).build());
  stream=spotter.createStream();
  if(stream==null||stream.getPtr()==0){spotter.release();throw new IOException("KWS stream");}
 }
 private static String sha(File f)throws Exception{
  java.security.MessageDigest d=java.security.MessageDigest.getInstance("SHA-256");
  try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;)d.update(b,0,n);}
  StringBuilder s=new StringBuilder();for(byte b:d.digest())s.append(String.format(java.util.Locale.ROOT,"%02x",b&255));return s.toString();
 }
 private void diag(String s){c.getSharedPreferences("myvoice_command981",0).edit().putString("last",s).putLong("elapsed",SystemClock.elapsedRealtime()).apply();}
 public boolean failed(){return failed;}
 public VoiceCommand977.Command take(){return ready.getAndSet(VoiceCommand977.Command.NONE);}
 public void invalidate(){
  long ticket=epoch.incrementAndGet();ready.set(VoiceCommand977.Command.NONE);
  executor.getQueue().clear();
  try{executor.execute(()->{if(!closed&&!failed&&epoch.get()==ticket)spotter.reset(stream);});}catch(RejectedExecutionException ignored){}
 }
 public void feed(byte[] data,int length){
  if(closed||failed||length<=0||length>data.length||length%2!=0)return;
  final float[] frames=new float[length/2];for(int i=0;i<frames.length;i++)frames[i]=(short)((data[2*i]&255)|(data[2*i+1]<<8))/32768f;
  final long ticket=epoch.get();
  try{executor.execute(()->{
   try{
    if(closed||failed||ticket!=epoch.get())return;
    stream.acceptWaveform(frames,16000);
    while(spotter.isReady(stream)){
     spotter.decode(stream);
     String hit=spotter.getResult(stream).getKeyword();
     if(hit!=null&&!hit.isEmpty()){
      spotter.reset(stream);
      VoiceCommand977.Command cmd=map(hit);
      long now=SystemClock.elapsedRealtime();
      if(cmd!=VoiceCommand977.Command.NONE&&ticket==epoch.get()&&now-lastHit>1100){
       if(ready.compareAndSet(VoiceCommand977.Command.NONE,cmd)){lastHit=now;diag("호출어 인식: "+cmd.name());}
      }
     }
    }
   }catch(Exception|LinkageError e){failed=true;diag("호출어 엔진 오류: "+e.getClass().getSimpleName());}
   finally{Arrays.fill(frames,0f);}
  });}catch(RejectedExecutionException e){Arrays.fill(frames,0f);invalidate();diag("호출어 분석 지연 · 스트림 재설정");}
 }
 public static VoiceCommand977.Command map(String raw){
  if(raw==null)return VoiceCommand977.Command.NONE;
  try{return VoiceCommand977.Command.valueOf(raw.trim());}catch(IllegalArgumentException e){return VoiceCommand977.Command.NONE;}
 }
 @Override public void close(){
  if(closed)return;closed=true;epoch.incrementAndGet();ready.set(VoiceCommand977.Command.NONE);executor.getQueue().clear();
  // Release only after running native inference returns; never free an in-use native pointer.
  try{executor.execute(()->{try{stream.release();}finally{spotter.release();}});}finally{executor.shutdown();}
 }
}
