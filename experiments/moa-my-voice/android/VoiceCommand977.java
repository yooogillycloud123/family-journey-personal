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
 public enum Command { NONE, START, SAVE, PAUSE, RESUME, STATUS, RESTART, EXIT }
 private static final int RATE=16000, MAX=RATE*5, MIN=RATE/2, TAIL=RATE/2;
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
 public static Command parse(String raw){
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
 public boolean failed(){return failed;}
 public Command take(){return ready.getAndSet(Command.NONE);}
 public synchronized void invalidate(){generation++;ready.set(Command.NONE);Arrays.fill(speech,0,used,(short)0);used=quiet=0;tooLong=false;}
 /** Capture thread only; never block it on speech recognition. */
 public void feed(byte[] bytes,int length){
  if(closed||failed||length<=0||length>bytes.length||length%2!=0)return;
  int n=length/2;long energy=0;
  for(int i=0;i<n;i++){short x=(short)((bytes[2*i]&255)|(bytes[2*i+1]<<8));energy+=(long)x*x;}
  boolean voiced=energy/n>350L*350L;
  if(used==0&&!voiced)return;
  if(voiced)quiet=0;else quiet+=n;
  if(!tooLong){
   if(used+n>MAX)tooLong=true;
   else for(int i=0;i<n;i++)speech[used++]=(short)((bytes[2*i]&255)|(bytes[2*i+1]<<8));
  }
  if(quiet>=TAIL){
   if(!tooLong&&used>=MIN&&!busy.getAndSet(true)){
    short[] sample=Arrays.copyOf(speech,used);
    long ticket=generation, deadline=SystemClock.elapsedRealtime()+8000L;
    try{work.execute(()->{
     try{
      if(closed||ticket!=generation)return;
      MyVoiceModel.verify(c);File vad=MyVoiceModel.verifiedVad(c);
      JSONArray result=new JSONArray(MoaWhisperNative.commandPcm(MyVoiceModel.file(c),vad,sample));
      StringBuilder text=new StringBuilder();for(int i=0;i<result.length();i++)text.append(result.getJSONObject(i).getString("text"));
      Command cmd=parse(text.toString());
      synchronized(this){if(!closed&&ticket==generation&&SystemClock.elapsedRealtime()<=deadline&&cmd!=Command.NONE)ready.compareAndSet(Command.NONE,cmd);}
     }catch(Exception|LinkageError e){failed=true;}finally{Arrays.fill(sample,(short)0);busy.set(false);}
    });}catch(RejectedExecutionException e){Arrays.fill(sample,(short)0);busy.set(false);}
   }
   Arrays.fill(speech,0,used,(short)0);used=quiet=0;tooLong=false;
  }
 }
 @Override public void close(){closed=true;invalidate();Arrays.fill(speech,(short)0);work.shutdownNow();}
}
