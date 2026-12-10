package com.juhyeon.familyjournea.myvoice;
import java.util.*;import java.text.BreakIterator;
/** Sentence groups retain absolute source offsets. First short sentence is independently cacheable. */
final class VoiceAudio917 {
 static ArrayList<int[]> parts(String text){ArrayList<int[]> out=new ArrayList<>();if(text==null||text.trim().isEmpty())return out;BreakIterator bi=BreakIterator.getSentenceInstance(Locale.US);bi.setText(text);int start=bi.first();for(int end=bi.next();end!=BreakIterator.DONE;start=end,end=bi.next()){int lo=start,hi=end;while(lo<hi&&Character.isWhitespace(text.charAt(lo)))lo++;while(hi>lo&&Character.isWhitespace(text.charAt(hi-1)))hi--;if(lo<hi)out.add(new int[]{lo,hi});}return out;}
}
