package com.juhyeon.familyjournea.myvoice;
import java.io.*;
import java.util.*;

/** Bounded, contiguous PCM slices. Only derived cache files, never source edits. */
final class VoiceSlice1015 {
 static final int RATE=16000, TARGET=RATE*60, MAX=RATE*75;
 static int[] boundaries(short[] pcm){
  ArrayList<Integer> ends=new ArrayList<>();
  int start=0;
  while(pcm.length-start>MAX){
   int center=start+TARGET,best=center;long bestEnergy=Long.MAX_VALUE;
   // Prefer a low-energy 20 ms boundary in the last/next 2 s; no overlap or dropped samples.
   for(int k=center-RATE*2;k<=center+RATE*2;k+=320){
    long energy=0;for(int j=k-160;j<k+160;j++)energy+=Math.abs((int)pcm[j]);
    if(energy<bestEnergy||(energy==bestEnergy&&Math.abs(k-center)<Math.abs(best-center))){best=k;bestEnergy=energy;}
   }
   if(bestEnergy>320L*500)best=center;
   ends.add(best);start=best;
  }
  ends.add(pcm.length);int[] result=new int[ends.size()];for(int i=0;i<result.length;i++)result[i]=ends.get(i);return result;
 }
 interface Sink{void accept(File wav,long offsetMs)throws Exception;}
 static void each(File source,File cache,Sink sink)throws Exception{
  short[] pcm=MoaWhisperNative.readPcm(source);
  int start=0;for(int end:boundaries(pcm)){
   if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("CANCELLED");
   File temp=File.createTempFile("stt1015_",".wav",cache);
   try{write(temp,pcm,start,end);sink.accept(temp,start*1000L/RATE);}finally{temp.delete();}
   start=end;
  }
 }
 static void le(DataOutputStream out,int v,int n)throws IOException{for(int i=0;i<n;i++)out.writeByte(v>>>(8*i));}
 static void write(File file,short[] pcm,int start,int end)throws IOException{
  int n=(end-start)*2;
  try(DataOutputStream o=new DataOutputStream(new BufferedOutputStream(new FileOutputStream(file)))){
   o.writeBytes("RIFF");le(o,36+n,4);o.writeBytes("WAVEfmt ");le(o,16,4);le(o,1,2);le(o,1,2);le(o,RATE,4);le(o,RATE*2,4);le(o,2,2);le(o,16,2);o.writeBytes("data");le(o,n,4);
   for(int i=start;i<end;i++)le(o,pcm[i],2);
  }
 }
 private VoiceSlice1015(){}
}
