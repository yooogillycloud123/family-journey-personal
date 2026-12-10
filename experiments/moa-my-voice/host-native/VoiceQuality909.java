package com.juhyeon.familyjournea.myvoice;
import java.util.*;
import java.util.regex.*;
import java.text.BreakIterator;
/** Conservative source-grounded recommendations and length-preserving TTS input. */
final class VoiceQuality909 {
 static int normalTarget(int origin,float fraction,float vx,int count,int density){float d=fraction-origin;int dir=Math.abs(d)>=.28f?(d>0?1:-1):Math.abs(d)>=.04f&&Math.abs(vx)>=550*density&&Math.signum(d)==-Math.signum(vx)?(d>0?1:-1):0;return Math.max(0,Math.min(count-1,origin+dir));}
 static String flow(String text){return text==null?"":text.replace('\r',' ').replace('\n',' ').replace('\t',' ');}
 static String sentence(String spoken,String chunk){if(spoken==null||chunk==null||chunk.isEmpty())return chunk==null?"":chunk;int at=spoken.indexOf(chunk);if(at<0||spoken.indexOf(chunk,at+1)>=0)return chunk;BreakIterator bi=BreakIterator.getSentenceInstance(Locale.US);bi.setText(spoken);int lo=bi.preceding(at+1),hi=bi.following(at+chunk.length()-1);if(lo<0||hi<0||hi<at+chunk.length())return chunk;return spoken.substring(lo,hi).trim();}
 static final class Phrase{final String query,meaning,type,source;Phrase(String q,String m,String t,String s){query=q;meaning=m;type=t;source=s;}}
 static boolean acceptExisting(String q,String type,String meaning,String source){if(q==null||type==null||meaning==null||source==null||type.equals("원문 구절")||meaning.contains("뜻은 학습자료와 함께 확인"))return false;String n=q.toLowerCase(Locale.US).trim();return !n.matches(".*\\b(?:the|a|an|my|your|our|their|his|her|main)$")&&!n.equals("in the main");}
 static void add(List<Phrase> out,String en,String re,String meaning,String type){Matcher m=Pattern.compile("(?<![A-Za-z])(?:"+re+")(?![A-Za-z])",Pattern.CASE_INSENSITIVE).matcher(en);if(m.find())out.add(new Phrase(m.group(),meaning,type,m.group()));}
 static List<Phrase> recommend(String en){ArrayList<Phrase> out=new ArrayList<>();if(en==null)return out;
 add(out,en,"I['’]d like you to","네가 ~해 줬으면 좋겠어 (부드러운 요청)","회화 패턴");
 add(out,en,"I['’]d like to","~하고 싶어요 (공손한 희망)","회화 패턴");
 add(out,en,"(?:I['’]ve|we['’]ve|you['’]ve) been [a-z]+ing","계속 ~해 왔다","현재완료진행");
 add(out,en,"(?:I|we|you) want to [a-z]+","~하고 싶다","동사 패턴");
 add(out,en,"(?:what I['’]m saying|what you['’]re saying)","내가/네가 말하고 있는 내용","명사절");
 add(out,en,"exactly as (?:I|you) say it","말하는 그대로","회화 패턴");
 add(out,en,"right now","바로 지금","시간 표현");
 add(out,en,"(?:just came|just come) into the room","방에 막 들어왔다 / 들어오다","상황 표현");
 add(out,en,"(?:are|is|was|were) asleep","잠들어 있다","상태 표현");
 add(out,en,"in the main bedroom","안방에 / 안방에서","위치 표현");
 add(out,en,"in everyday life","일상생활에서","생활 표현");
 add(out,en,"sounds more like","~에 더 가깝게 들린다","회화 패턴");
 add(out,en,"you know","있잖아 / 알잖아","회화 연결");
 add(out,en,"I mean","내 말은 / 그러니까","회화 연결");
 add(out,en,"go ahead","어서 해 / 먼저 해","생활 표현");
 add(out,en,"a cup of coffee","커피 한 잔","생활 표현");
 return out;
 }
}
