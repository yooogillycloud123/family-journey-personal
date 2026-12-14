package com.juhyeon.familyjourney;

import android.content.Context;
import android.os.SystemClock;
import com.juhyeon.familyjournea.myvoice.MoaWhisperNative;
import org.json.JSONArray;
import java.io.File;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/** Experimental opt-in active-recording command recognizer. One PCM owner, no file or network. */
public final class VoiceCommand977 implements AutoCloseable {
 public enum Command { NONE, WAKE, START, SAVE, PAUSE, RESUME, STATUS, RESTART, EXIT }
 private static final int RATE=16000, MAX=RATE*8, MIN=RATE/3, TAIL=RATE*7/10;
 private final Context c;
 private final ExecutorService work=Executors.newSingleThreadExecutor();
 private final AtomicBoolean busy=new AtomicBoolean();
 private final AtomicReference<Command> ready=new AtomicReference<>(Command.NONE);
 private final short[] speech=new short[MAX];
 private int used=0,quiet=0;
 private boolean tooLong=false;
 private volatile boolean closed=false, failed=false;
 private volatile long generation=0;
 public VoiceCommand977(Context context){c=context.getApplicationContext();}
 private static Command single(String raw){
  if(raw==null)return Command.NONE;
  String x=raw.replaceAll("[\\s\\p{Punct}\\p{P}]","").trim();
  switch(x){
   case "모아야녹음시작":return Command.START;
   case "모아야음성대기종료":return Command.EXIT;
   case "모아야녹음저장":case "모아야녹음중지":case "모아야녹음종료":return Command.SAVE;
   case "모아야잠시멈춰":case "모아야녹음일시정지":return Command.PAUSE;
   case "모아야다시녹음해":case "모아야계속녹음해":case "모아야녹음재개":return Command.RESUME;
   case "모아야녹음상태":case "모아야녹음상태알려줘":return Command.STATUS;
   case "모아야새로녹음해":case "모아야새로녹음":return Command.RESTART;
   default:return Command.NONE;
  }
 }
 /** Accept a complete command, repeated identical commands, or a complete final sentence after punctuation.
  * Never match arbitrary substrings, negated requests, mixed commands or a quoted mid-sentence phrase. */
 public static Command parse(String raw){
  if(raw==null)return Command.NONE;
  String[] sentences=raw.trim().split("[.!?。！？\\n]+");
  String last=sentences.length==0?"":sentences[sentences.length-1];
  String normalized=last.replaceAll("[\\s\\p{Punct}\\p{P}]","");
  if(normalized.isEmpty())return Command.NONE;
  String[] repeated=normalized.split("(?=모아야)");
  Command found=Command.NONE;
  for(String part:repeated){
   if(part.isEmpty())continue;
   Command one=single(part);
   if(one==Command.NONE||(found!=Command.NONE&&one!=found))return Command.NONE;
   found=one;
  }
  return found;
 }
 private void diag(String value){c.getSharedPreferences("myvoice_command981",0).edit().putString("last",value).putLong("elapsed",SystemClock.elapsedRealtime()).apply();}
 public boolean failed(){return failed;}
 public Command take(){return ready.getAndSet(Command.NONE);}
 public synchronized void invalidate(){generation++;ready.set(Command.NONE);Arrays.fill(speech,0,used,(short)0);used=quiet=0;tooLong=false;}
 /** Capture thread only; never block it on speech recognition. */
 public void feed(byte[] bytes,int length){
  if(closed||failed||length<=0||length>bytes.length||length%2!=0)return;
  int n=length/2;long energy=0;
  for(int i=0;i<n;i++){short x=(short)((bytes[2*i]&255)|(bytes[2*i+1]<<8));energy+=(long)x*x;}
  boolean voiced=energy/n>180L*180L;
  if(used==0&&!voiced)return;
  if(voiced)quiet=0;else quiet+=n;
  if(!tooLong){
   if(used+n>MAX)tooLong=true;
   else for(int i=0;i<n;i++)speech[used++]=(short)((bytes[2*i]&255)|(bytes[2*i+1]<<8));
  }
  if(quiet>=TAIL){
   if(tooLong)diag("발화가 너무 길어 명령 검사 생략 · 호출어와 명령을 따로 말해 주세요");
   else if(used>=MIN&&busy.get())diag("이전 음성 인식 처리 중 · 잠시 후 명령을 다시 말해 주세요");
   if(!tooLong&&used>=MIN&&!busy.getAndSet(true)){
    diag("명령 후보 음성 분석 중");
    short[] sample=Arrays.copyOf(speech,used);
    long ticket=generation, deadline=SystemClock.elapsedRealtime()+20000L;
    try{work.execute(()->{
     try{
      if(closed||ticket!=generation)return;
      MyVoiceModel.verify(c);File vad=MyVoiceModel.verifiedVad(c);
      JSONArray result=new JSONArray(MoaWhisperNative.commandPcm(MyVoiceModel.file(c),vad,sample));
      StringBuilder text=new StringBuilder();for(int i=0;i<result.length();i++)text.append(result.getJSONObject(i).getString("text"));
      Command cmd=parse(text.toString());
      if(!closed&&ticket==generation)diag(SystemClock.elapsedRealtime()>deadline?"인식 시간 초과":cmd==Command.NONE?"음성 인식 완료 · 독립 명령과 일치하지 않음":"명령 인식: "+cmd.name());
      synchronized(this){if(!closed&&ticket==generation&&SystemClock.elapsedRealtime()<=deadline&&cmd!=Command.NONE)ready.compareAndSet(Command.NONE,cmd);}
     }catch(Exception|LinkageError e){failed=true;diag("인식 엔진 실패: "+e.getClass().getSimpleName());}finally{Arrays.fill(sample,(short)0);busy.set(false);}
    });}catch(RejectedExecutionException e){Arrays.fill(sample,(short)0);busy.set(false);}
   }
   Arrays.fill(speech,0,used,(short)0);used=quiet=0;tooLong=false;
  }
 }
 @Override public void close(){closed=true;invalidate();Arrays.fill(speech,(short)0);work.shutdownNow();}
}
