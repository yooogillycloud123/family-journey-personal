package com.moa.neuraltest;
import android.app.Instrumentation;
import android.os.Bundle;
import android.os.SystemClock;
import java.io.*;
import java.util.*;
import com.google.mediapipe.tasks.core.*;
import com.google.mediapipe.tasks.audio.texttospeech.*;
public final class Probe extends Instrumentation {
 static void writeWav(OutputStream out,float[] pcm,int rate)throws IOException{
  java.nio.ByteBuffer h=java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);h.put("RIFF".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt(36+pcm.length*2).put("WAVEfmt ".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt(16).putShort((short)1).putShort((short)1).putInt(rate).putInt(rate*2).putShort((short)2).putShort((short)16).put("data".getBytes(java.nio.charset.StandardCharsets.US_ASCII)).putInt(pcm.length*2);out.write(h.array());
  java.nio.ByteBuffer b=java.nio.ByteBuffer.allocate(pcm.length*2).order(java.nio.ByteOrder.LITTLE_ENDIAN);for(float x:pcm)b.putShort((short)Math.round(Math.max(-1f,Math.min(1f,x))*32767f));out.write(b.array());
 }
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 @Override public void onStart(){Bundle result=new Bundle();try {
  File model=new File(getTargetContext().getFilesDir(),"kokoro.litertlm");
  BaseOptions options=BaseOptions.builder().setModelAssetPath(model.getAbsolutePath()).setDelegate(Delegate.CPU).build();
  long load=SystemClock.elapsedRealtime();
  try(TextToSpeech engine=TextToSpeech.create(new TextToSpeechOptions(options,"af_heart","en-US",1f,64,getTargetContext().getCacheDir().getAbsolutePath()))){
   long loaded=SystemClock.elapsedRealtime()-load;
   ArrayList<String> evidence=new ArrayList<>();
   boolean female=false,male=false;for(VoiceInfo v:engine.listVoices()){female|="af_heart".equals(v.getVoiceId());male|="am_michael".equals(v.getVoiceId());}
   if(!female||!male)throw new AssertionError("Expected voices unavailable");
   String[] tests={"Hey, how's it going? I've been thinking about what you said. I'll give you a call in a bit.","Could you help me with this? I'd like to start my day with a cup of coffee.","The children are asleep in the bedroom. Please keep your voice down."};
   for(int i=0;i<tests.length;i++){String text=tests[i];long begin=SystemClock.elapsedRealtime();AudioResult audio=engine.synthesize(text);long ms=SystemClock.elapsedRealtime()-begin;
    // Invoke the exact production alignment gate, not a reimplementation.
    java.lang.reflect.Method m=Class.forName("com.juhyeon.familyjournea.myvoice.VoiceNeural911").getDeclaredMethod("validate",String.class,AudioResult.class);m.setAccessible(true);m.invoke(null,text,audio);
    if(audio.getDurationSeconds()<=0||audio.getWordTimestamps().size()<3)throw new AssertionError("empty");
    try(FileOutputStream out=new FileOutputStream(new File(getTargetContext().getFilesDir(),"sample"+i+".wav"))){writeWav(out,audio.getSamples(),audio.getSampleRateHz());}
    String line="NEURAL_AUDIO_PASS "+i+" ms="+ms+" duration="+audio.getDurationSeconds()+" rate="+audio.getSampleRateHz()+" words="+audio.getWordTimestamps().size()+" rtf="+(ms/1000.0/audio.getDurationSeconds());evidence.add(line);android.util.Log.i("MOA_NEURAL911",line);
   }
   evidence.add("MODEL_LOAD_MS "+loaded);result.putString("stream","\n"+String.join("\n",evidence)+"\nNEURAL_RUNTIME_PASS\n");
  }
  finish(-1,result);
 }catch(Throwable t){result.putString("stream","\nNEURAL_RUNTIME_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}}
}
