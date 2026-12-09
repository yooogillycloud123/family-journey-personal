package com.juhyeon.familyjournea.myvoice;
import java.util.*;
/** English-only TTS offsets mapped to the displayed interleaved text. */
final class VoicePassageText{
 final StringBuilder display=new StringBuilder(),speech=new StringBuilder();
 final ArrayList<Integer> offsets=new ArrayList<>();
 private boolean previousRevealed;
 int add(String en,String ko,boolean revealed,boolean paragraph){
  if(display.length()>0)display.append(paragraph||revealed||previousRevealed?"\n":" ");
  if(speech.length()>0){String sep=paragraph?"\n\n":" ";speech.append(sep);for(int i=0;i<sep.length();i++)offsets.add(-1);}
  int start=display.length();
  for(int i=0;i<en.length();i++){offsets.add(display.length());display.append(en.charAt(i));speech.append(en.charAt(i));}
  if(revealed)display.append('\n').append(ko);
  previousRevealed=revealed;
  return start;
 }
 int speechOffset(int displayOffset){return offsets.indexOf(displayOffset);}
 int[] range(int start,int end){
  if(start<0||end<=start||end>offsets.size())return null;
  int lo=start,hi=end-1;while(lo<=hi&&offsets.get(lo)<0)lo++;while(hi>=lo&&offsets.get(hi)<0)hi--;
  if(lo>hi)return null;int a=offsets.get(lo),b=offsets.get(hi)+1;
  // Do not highlight translation if engine sends a range across a unit boundary.
  for(int i=lo+1;i<=hi;i++)if(offsets.get(i)!=offsets.get(i-1)+1){b=offsets.get(i-1)+1;break;}
  return new int[]{a,b};
 }
}
