package com.juhyeon.familyjournea.ai;
import java.util.*;
/** Sentence/short phrase ranges; no timer and no synthesizer range timing assumptions. */
public final class MoaShelf863Speech {
 public static List<int[]> segments(String text){
  ArrayList<int[]> out=new ArrayList<>();int n=text.length(),start=0;
  int words=0;for(int i=0;i<n;i++)if(!Character.isWhitespace(text.charAt(i))&&(i==0||Character.isWhitespace(text.charAt(i-1))))words++;
  int limit=Math.max(7,(words+45)/46);
  while(start<n){
   while(start<n&&Character.isWhitespace(text.charAt(start)))start++;
   if(start==n)break;
   int end=start,count=0,last=start;
   while(end<n&&end-start<1700){
    char c=text.charAt(end++);
    if(Character.isWhitespace(c)){count++;last=end-1;if(count>=limit)break;}
    if(words<=300&&out.size()<48&&(c=='\n'||((c=='.'||c=='!'||c=='?'||c==';')&&(end==n||Character.isWhitespace(text.charAt(end))))))break;
   }
   if(end-start>=1700&&last>start)end=last;
   if(end<n&&end>start&&Character.isHighSurrogate(text.charAt(end-1)))end--;
   if(end<=start)end=Math.min(n,start+1);
   int e=end;while(e>start&&Character.isWhitespace(text.charAt(e-1)))e--;
   if(e>start)out.add(new int[]{start,e});start=end;
  }
  return out;
 }
 public static int[] highlight(String kind,int index,int start,List<int[]> ranges){
  if(!"start".equals(kind)||index<0||index>=ranges.size())return null;
  int[] r=ranges.get(index);return new int[]{Math.max(r[0],Math.min(r[1]-1,r[0]+Math.max(0,start))),r[1]};
 }
}