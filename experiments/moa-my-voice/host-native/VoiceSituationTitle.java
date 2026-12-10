package com.juhyeon.familyjournea.myvoice;
import java.util.*;
/** Local conservative topic label; not an observed scene or a claim of AI generation. */
final class VoiceSituationTitle {
 static final class Topic{final String ko,en;Topic(String k,String e){ko=k;en=e;}}
 static String englishFallback(String spoken){String en=spoken==null?"":spoken.replaceAll("\\s+"," ").trim();if(en.isEmpty()||!en.matches("(?s).*[A-Za-z].*"))return "Everyday conversation";String[] words=en.split(" ");int n=Math.min(7,words.length);String head=String.join(" ",java.util.Arrays.copyOf(words,n));return head+(n<words.length?"…":"");}
 static boolean any(String t,String... v){for(String x:v)if(t.contains(x))return true;return false;}
 static Topic title(String text){
  String t=text==null?"":text.replaceAll("\\s+"," ").trim();
  if(any(t,"싸우지","싸우면","싸우고","싸우는","싸우지 마","다투지")&&any(t,"너희","둘","아이","애들","동생"))return new Topic("아이들 다툼 말리기","Calming the kids down");
  if(any(t,"공부","영어","표현","학습")&&any(t,"평소","일상","쓰는","배우","공부"))return new Topic("일상 영어 표현 공부","Learning everyday English");
  if(any(t,"녹음","발화","전사")&&any(t,"테스트","확인","등록","학습","처리","만들어"))return new Topic("녹음 및 학습 기능 확인","Checking the recording and study features");
  if(any(t,"커피")&&any(t,"아침","일어나","하루"))return new Topic("아침 커피와 하루 시작","Starting the day with coffee");
  if(any(t,"집에","귀가","퇴근")&&any(t,"저녁","밥","식사","아이들","놀"))return new Topic("귀가 후 가족과 일상","Family time after getting home");
  if(any(t,"자고","잠들","재우","잘 자")&&any(t,"아이","둘째","아기","배우자","엄마","아빠"))return new Topic("가족의 잠자리 일상","Family bedtime");
  if(any(t,"아프","다쳤","병원","상처"))return new Topic("아픈 곳과 상태 이야기","Talking about how someone feels");
  if(any(t,"밥","식사","먹어","먹자","간식","음식"))return new Topic("식사와 음식 이야기","Meals and food");
  if(any(t,"출근","퇴근","회사","일하"))return new Topic("출퇴근과 일상 이야기","Daily routine");
  if(any(t,"내일","오늘","계획","해야지","할 거"))return new Topic("하루 일정과 계획","Daily plans");
  if(t.isEmpty())return new Topic("발화 내용 없음","");
  int end=Math.min(42,t.length());if(end<t.length()&&Character.isHighSurrogate(t.charAt(end-1)))end--;
  return new Topic("“"+t.substring(0,end)+(end<t.length()?"…":"")+"”","");
 }
}
