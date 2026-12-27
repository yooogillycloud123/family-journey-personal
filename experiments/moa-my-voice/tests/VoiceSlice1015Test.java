package com.juhyeon.familyjournea.myvoice;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class VoiceSlice1015Test {
 static void yes(boolean v,String m){if(!v)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception{
  Path dir=Files.createTempDirectory("stt1015-test");
  try{
   // Four original five-minute capture files = twenty minutes. Two = ten minutes.
   long total=0;
   for(int f=0;f<4;f++){
    short[] src=new short[16000*300];
    for(int i=0;i<src.length;i++)src[i]=(short)((i*19+f*7)%24000-12000);
    for(int i=16000*59;i<16000*59+640;i++)src[i]=0;
    File wav=dir.resolve("source"+f+".wav").toFile();
    VoiceSlice1015.write(wav,src,0,src.length);
    byte[] original=Files.readAllBytes(wav.toPath());
    int[] bounds=VoiceSlice1015.boundaries(src);
    yes(bounds.length>=4&&bounds[bounds.length-1]==src.length,"all samples planned");
    int[] cursor={0},count={0};
    // Interrupt after the first successful slice; resumed processing skips that slice.
    try{VoiceSlice1015.each(wav,dir.toFile(),(tmp,ms)->{
      if(count[0]++==1)throw new InterruptedIOException("CANCELLED");
      short[] actual=MoaWhisperNative.readPcm(tmp);
      yes(actual.length==bounds[0],"first checkpoint");cursor[0]=actual.length;
    });throw new AssertionError("cancel not observed");}catch(InterruptedIOException expected){}
    count[0]=0;
    VoiceSlice1015.each(wav,dir.toFile(),(tmp,ms)->{
      if(count[0]++==0)return;
      short[] actual=MoaWhisperNative.readPcm(tmp);
      yes(ms==cursor[0]*1000L/16000,"offset continuous");
      yes(actual.length<=16000*75,"slice bounded");
      for(int k=0;k<actual.length;k++)if(actual[k]!=src[cursor[0]+k])throw new AssertionError("PCM changed");
      cursor[0]+=actual.length;
    });
    yes(cursor[0]==src.length,"complete resume without gaps");
    yes(Arrays.equals(original,Files.readAllBytes(wav.toPath())),"source immutable");
    total+=cursor[0];if(f==1)yes(total==16000L*600,"ten minutes");
   }
   yes(total==16000L*1200,"twenty minutes");
   try(var fs=Files.list(dir)){yes(fs.noneMatch(p->p.getFileName().toString().startsWith("stt1015_")),"temp cleaned");}
   short[] shortSpeech=new short[16000*2];
   yes(VoiceSlice1015.boundaries(shortSpeech).length==1,"short recording unchanged");
   System.out.println("R1015_PCM_10_20_MIN_RESUME_FIXTURE_PASS");
  }finally{try(var fs=Files.list(dir)){for(Path p:fs.toList())Files.delete(p);}Files.delete(dir);}
 }
}
