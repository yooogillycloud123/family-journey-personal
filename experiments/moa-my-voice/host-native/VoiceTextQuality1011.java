package com.juhyeon.familyjournea.myvoice;

import java.util.Locale;

/** Reject only obvious unsupported looping. Never rewrite or erase the source. */
final class VoiceTextQuality1011 {
 private static String[] units(String text) {
  return text.trim().split("(?<=[.!?。！？])\\s*|[\\r\\n]+");
 }
 private static String norm(String text) {
  return text.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+"," ").trim();
 }
 static boolean unsupportedRepeat(String source,String english) {
  String previous="";int run=0,max=0;
  for(String row:units(english)){
   String s=norm(row);if(s.isEmpty())continue;
   if(s.split(" ").length<3){previous="";run=0;continue;}
   run=s.equals(previous)?run+1:1;previous=s;max=Math.max(max,run);
  }
  if(max<4)return false;
  // Actual repeated utterances and multi-clause source are not silently removed.
  int count=0;for(String row:units(source))if(!norm(row).isEmpty())count++;
  if(count>=max)return false;
  String raw=norm(source).replace(" ","");
  for(int width=1;width<=Math.min(80,raw.length()/max);width++){
   for(int start=0;start+width*max<=raw.length();start++){
    int matches=1;
    while(matches<max&&raw.regionMatches(start,raw,start+width*matches,width))matches++;
    if(matches>=max)return false;
   }
  }
  return true;
 }
}
