package com.juhyeon.familyjourney;

import android.content.Context;
import android.os.SystemClock;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicLong;

/** Dedicated streaming Korean keyword spotter. Reuses the existing signed Sherpa JNI.
 * One AudioRecord owned by the existing recorder. No general ASR, cloud or idle audio persistence.
 * A separate wake word and command are required; a command alone is never sufficient.
 */
public final class VoiceAssistant983 implements AutoCloseable {
 private static final String ASSET="moa_kws983/";
 private static final String[] FILES={"encoder.int8.onnx","decoder.int8.onnx","joiner.int8.onnx","tokens.txt","wake.txt","commands.txt"};
 private static final long WINDOW=6500;
 private final Context ctx;
 private final KeywordSpotter wake,command;
 private OnlineStream wakeStream,commandStream;
 private final ThreadPoolExecutor executor=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(12),new ThreadPoolExecutor.AbortPolicy());
 private final AtomicReference<VoiceCommand977.Command> ready=new AtomicReference<>(VoiceCommand977.Command.NONE);
 private final AtomicLong epoch=new AtomicLong();
 private volatile boolean closed,failed;
 private volatile long armedUntil;
 private long workerEpoch=-1;
 private long lastHit;
 public VoiceAssistant983(Context c)throws Exception {
  ctx=c.getApplicationContext();
  File dir=new File(ctx.getNoBackupFilesDir(),"moa_kws983");
  if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("KWS_DIR");
  // APK signing protects bundled models; compare every installed cache against the signed asset hash.
  java.util.Properties manifest=new java.util.Properties();
  try(InputStream in=ctx.getAssets().open(ASSET+"sha256.properties")){manifest.load(in);}
  for(String name:FILES)ensure(dir,name,manifest.getProperty(name));
  KeywordSpotter w=null,k=null;
  try {
   w=spotter(dir,"wake.txt");
   k=spotter(dir,"commands.txt");
   wakeStream=w.createStream(); commandStream=k.createStream();
  }catch(RuntimeException|LinkageError e){
   if(wakeStream!=null)wakeStream.release();if(commandStream!=null)commandStream.release();
   if(w!=null)w.release();if(k!=null)k.release();throw e;
  }
  wake=w;command=k;
  diag("호출어 대기 · 모아야");
 }
 private static KeywordSpotter spotter(File dir,String words){
  OnlineTransducerModelConfig trans=OnlineTransducerModelConfig.builder()
    .setEncoder(new File(dir,FILES[0]).getAbsolutePath()).setDecoder(new File(dir,FILES[1]).getAbsolutePath())
    .setJoiner(new File(dir,FILES[2]).getAbsolutePath()).build();
  OnlineModelConfig model=OnlineModelConfig.builder().setTransducer(trans).setTokens(new File(dir,"tokens.txt").getAbsolutePath())
    .setNumThreads(1).setDebug(false).setProvider("cpu").setModelType("zipformer2").build();
  return new KeywordSpotter(KeywordSpotterConfig.builder().setOnlineModelConfig(model)
    .setFeatureConfig(FeatureConfig.builder().setSampleRate(16000).setFeatureDim(80).build())
    .setKeywordsFile(new File(dir,words).getAbsolutePath()).setMaxActivePaths(4)
    .setKeywordsScore(1.0f).setKeywordsThreshold(0.65f).setNumTrailingBlanks(2).build());
 }
 private static String hash(File f)throws Exception{
  java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");
  try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)if(n>0)md.update(b,0,n);}
  StringBuilder out=new StringBuilder();for(byte x:md.digest())out.append(String.format(java.util.Locale.ROOT,"%02x",x&255));return out.toString();
 }
 private void ensure(File dir,String name,String expected)throws Exception {
  if(expected==null||!expected.matches("[a-f0-9]{64}"))throw new IOException("KWS_MANIFEST");
  File target=new File(dir,name),tmp=new File(dir,name+".partial");
  if(target.isFile()&&expected.equals(hash(target)))return;
  try{
   try(InputStream in=ctx.getAssets().open(ASSET+name);FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)if(n>0)out.write(b,0,n);out.getFD().sync();}
   if(!expected.equals(hash(tmp))||!tmp.renameTo(target))throw new IOException("KWS_ASSET_HASH");
  }finally{tmp.delete();}
 }
 private void diag(String s){ctx.getSharedPreferences("myvoice_command981",0).edit().putString("last",s).putLong("elapsed",SystemClock.elapsedRealtime()).apply();}
 public boolean failed(){return failed;}
 public VoiceCommand977.Command take(){return ready.getAndSet(VoiceCommand977.Command.NONE);}
 public void invalidate(){epoch.incrementAndGet();armedUntil=0;ready.set(VoiceCommand977.Command.NONE);}
 private void resetStreams(){wake.reset(wakeStream);command.reset(commandStream);}
 // Only the native worker may touch native streams. Overflow invalidates the pending command.
 public void feed(byte[] bytes,int length){
  if(closed||failed||length<=0||length>bytes.length||length%2!=0)return;
  float[] data=new float[length/2];for(int i=0;i<data.length;i++)data[i]=(short)((bytes[i*2]&255)|(bytes[i*2+1]<<8))/32768.0f;
  long ticket=epoch.get(), captured=SystemClock.elapsedRealtime();
  try {executor.execute(()->{try{
   if(closed||ticket!=epoch.get())return;
   if(workerEpoch!=ticket){resetStreams();workerEpoch=ticket;armedUntil=0;}
   long now=SystemClock.elapsedRealtime();
   if(now-captured>1000){invalidate();diag("호출어 처리 지연 · 다시 불러 주세요");return;}
   if(armedUntil>0&&now>armedUntil){armedUntil=0;resetStreams();diag("호출어 대기 · 명령 시간 종료");}
   if(armedUntil==0){
    wakeStream.acceptWaveform(data,16000);while(wake.isReady(wakeStream)){
     wake.decode(wakeStream);String hit=wake.getResult(wakeStream).getKeyword();
     if("WAKE".equals(hit)&&now-lastHit>800){
      if(closed||ticket!=epoch.get())return;
      resetStreams();armedUntil=now+WINDOW;lastHit=now;ready.set(VoiceCommand977.Command.WAKE);diag("호출어 인식 · 명령을 말해 주세요");break;
     }
    }
   }else{
    // Suppress the wake confirmation tone, and do not act on audio captured before it.
    if(now-lastHit<350)return;
    commandStream.acceptWaveform(data,16000);while(command.isReady(commandStream)){
     command.decode(commandStream);String hit=command.getResult(commandStream).getKeyword();
     if(hit==null||hit.isEmpty())continue;
     VoiceCommand977.Command cmd=decode(hit);
     if(cmd!=VoiceCommand977.Command.NONE&&ticket==epoch.get()&&!closed&&SystemClock.elapsedRealtime()<=armedUntil){
      ready.set(cmd);armedUntil=0;lastHit=now;resetStreams();diag("음성 명령 인식: "+cmd.name());break;
     }
    }
   }
  }catch(RuntimeException|LinkageError ex){failed=true;diag("호출어 엔진 오류: "+ex.getClass().getSimpleName());}finally{Arrays.fill(data,0f);}});}
  catch(RejectedExecutionException e){Arrays.fill(data,0f);if(!closed){invalidate();diag("호출어 처리 지연 · 다시 불러 주세요");}}
 }
 static VoiceCommand977.Command decode(String label){
  if(label==null)return VoiceCommand977.Command.NONE;
  switch(label){
   case "START":return VoiceCommand977.Command.START;
   case "SAVE":return VoiceCommand977.Command.SAVE;
   case "PAUSE":return VoiceCommand977.Command.PAUSE;
   case "RESUME":return VoiceCommand977.Command.RESUME;
   case "STATUS":return VoiceCommand977.Command.STATUS;
   case "RESTART":return VoiceCommand977.Command.RESTART;
   case "EXIT":return VoiceCommand977.Command.EXIT;
   default:return VoiceCommand977.Command.NONE;
  }
 }
 @Override public void close(){
  if(closed)return;closed=true;invalidate();
  // Finish any native call before releasing native pointers; never release from capture thread.
  executor.getQueue().clear();
  try{executor.execute(()->{try{wakeStream.release();commandStream.release();}finally{wake.release();command.release();}});}catch(RejectedExecutionException ignored){}
  executor.shutdown();
 }
}
