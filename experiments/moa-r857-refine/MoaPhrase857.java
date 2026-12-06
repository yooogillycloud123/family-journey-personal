package com.juhyeon.familyjournea.ai;
import java.util.*;
import java.util.regex.*;
/** Exact word spans from the actual original paragraph, without a pattern dictionary filter. */
public final class MoaPhrase857 {
 public static final class Word{public final int start,end;Word(int s,int e){start=s;end=e;}}
 private static final Pattern TOKEN=Pattern.compile("[A-Za-z]+(?:['’][A-Za-z]+)?(?:-[A-Za-z]+)?");
 public static List<Word> words(String input){
  ArrayList<Word> a=new ArrayList<>();if(input==null)return a;
  Matcher m=TOKEN.matcher(input);while(m.find())a.add(new Word(m.start(),m.end()));return a;
 }
 public static String query(String source,List<Word> words,int first,int last){
  if(source==null||first<0||last<0||first>=words.size()||last>=words.size())return "";
  int lo=Math.min(first,last),hi=Math.max(first,last);if(hi-lo>=5)return "";
  String q=source.substring(words.get(lo).start,words.get(hi).end);
  // No crossing punctuation, headings, or paragraph boundaries.
  if(q.indexOf('\n')>=0||q.indexOf('\r')>=0)return "";
  q=q.replaceAll("\\s+"," ").trim();return MoaChunks839.valid(q)?q:"";
 }
}
