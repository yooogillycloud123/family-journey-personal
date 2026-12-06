package com.juhyeon.familyjournea.ai;
public final class TestPhrase857{
 public static void main(String[] args){
  String s="I can see a little knit hat. The child is reaching for the red board. There are rows of little bumps on it.\nCan you feel the bumps?";
  java.util.List<MoaPhrase857.Word> w=MoaPhrase857.words(s);
  if(w.size()<25)throw new AssertionError("full source token coverage");
  if(!"little knit hat".equals(MoaPhrase857.query(s,w,4,6)))throw new AssertionError("noun phrase");
  if(!"hat".equals(MoaPhrase857.query(s,w,6,6)))throw new AssertionError("single word");
  if(!MoaPhrase857.query(s,w,6,7).isEmpty())throw new AssertionError("punctuation boundary");
  if(!MoaPhrase857.query(s,w,0,5).isEmpty())throw new AssertionError("five word safety cap");
  if(!"I can see a little".equals(MoaPhrase857.query(s,w,0,4)))throw new AssertionError("five words");
  System.out.println("R857_FULL_ORIGINAL_WORD_AND_RANGE_PASS "+w.size());
 }
}
