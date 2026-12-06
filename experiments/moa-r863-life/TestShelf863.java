package com.juhyeon.familyjournea.ai;
import java.util.*;
public final class TestShelf863 {
 public static void main(String[] args){
  String t="First we get ready for bed. Then we turn out the light. We read a book together.\nGood night.";
  List<int[]> r=MoaShelf863Speech.segments(t);
  if(r.size()<3||r.size()>60)throw new AssertionError("segments");
  int previous=-1;for(int[] x:r){if(x[0]<=previous||x[1]<=x[0]||x[1]>t.length())throw new AssertionError("bounds");previous=x[1]-1;}
  if(MoaShelf863Speech.highlight("range",0,12,r)!=null)throw new AssertionError("early range must not move highlight");
  int[] h=MoaShelf863Speech.highlight("start",1,3,r);
  if(h[0]!=r.get(1)[0]+3||h[1]!=r.get(1)[1])throw new AssertionError("seek mapping");
  String longText="The family is practicing a new expression. ".repeat(100);List<int[]> q=MoaShelf863Speech.segments(longText);
  if(q.size()>60)throw new AssertionError("long paragraph queue: "+q.size());
  System.out.println("R863_REAL_UTTERANCE_START_ONLY_SEEK_MAPPING_PASS");
 }
}