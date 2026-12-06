package com.juhyeon.familyjournea.ai;
import java.util.*;
import java.util.regex.*;
/** Contextual teaching chunks, not a corpus-frequency claim. Query is a reusable form;
 * the exact span remains in the card. No names or entire diary transmitted automatically. */
public final class MoaRecommend859 {
 public static final class Hit {
  public final String query,meaning,type,source;public final int start,end,priority;
  Hit(String q,String k,String t,String s,int a,int b,int p){query=q;meaning=k;type=t;source=s;start=a;end=b;priority=p;}
 }
 private static final class Rule{
  final String query,meaning,type;final Pattern re;final int priority;
  Rule(String q,String k,String t,int p,String regex){query=q;meaning=k;type=t;priority=p;re=Pattern.compile("(?<![a-z'])(?:"+regex+")(?![a-z'])",Pattern.CASE_INSENSITIVE);}
 }
 private static final List<Rule> RULES=new ArrayList<>();
 private static void r(String q,String k,String t,String regex){RULES.add(new Rule(q,k,t,4,regex));}
 static{
  r("hold on to","~을 꽉 잡다 / 놓지 않다","구동사·전치사","hold(?:s|ing)? on to|held on to");
  r("fall down","넘어지다","구동사","fall(?:s|ing)? down|fell down|fallen down");
  r("get up","일어나다","구동사","get(?:s|ting)? up|got up|gotten up");
  r("stand up","일어서다","구동사","stand(?:s|ing)? up|stood up");
  r("sit down","앉다","구동사","sit(?:s|ting)? down|sat down");
  r("lean down","몸을 아래로 숙이다","동작·방향","lean(?:s|ing|ed)? down");
  r("lean forward","몸을 앞으로 숙이다","동작·방향","lean(?:s|ing|ed)? forward");
  r("bend down","몸을 굽히다","동작·방향","bend(?:s|ing)? down|bent down");
  r("reach for","~을 잡으려고 손을 뻗다","동사·전치사","reach(?:es|ing|ed)? for");
  r("reach out","손을 뻗다 / 연락하다","구동사","reach(?:es|ing|ed)? out");
  r("hold onto","~을 붙들다","동사·전치사","hold(?:s|ing)? onto|held onto");
  r("hold hands","손을 잡다","생활 표현","hold(?:s|ing)? hands|held hands");
  r("on their knees","무릎을 꿇은 상태로","자세·전치사","(?:down )?on (?:their|his|her|my|your|our) knees");
  r("get down","내려가다 / 몸을 낮추다","구동사","get(?:s|ting)? down|got down");
  r("give me a hand","도와주다","생활 관용 표현","giv(?:e|es|ing) (?:me|him|her|us|them|you) a hand|gave (?:me|him|her|us|them|you) a hand" );
  r("give them some room","공간을 내주다","생활 표현","giv(?:e|es|ing) (?:me|him|her|us|them|you) (?:some )?room|gave (?:me|him|her|us|them|you) (?:some )?room");
  r("make some room","자리를 조금 비우다","생활 표현","mak(?:e|es|ing) (?:some )?room|made (?:some )?room");
  r("up front","앞쪽에","위치 표현","up front");
  r("farther back","더 뒤쪽에","위치 표현","(?:farther|further) back");
  r("right in front of","바로 ~ 앞에","위치 표현","right in front of");
  r("in front of","~ 앞에","위치 표현","in front of");
  r("next to","~ 옆에","위치 표현","(?:right )?next to");
  r("on the floor","바닥에","위치 표현","on the floor");
  r("in the back","뒤쪽에","위치 표현","in the back");
  r("a pair of","한 쌍의","수량 표현","a pair of");
  r("a little bit","조금","정도 표현","a little bit");
  r("rows of","여러 줄의","수량 표현","rows of");
  r("take a picture with","~와 사진을 찍다","생활 표현","tak(?:e|es|ing) (?:a picture|a photo) with|took (?:a picture|a photo) with");
  r("take a picture","사진을 찍다","생활 표현","tak(?:e|es|ing) (?:a picture|a photo)|took (?:a picture|a photo)");
  r("come to visit","놀러 오다 / 방문하러 오다","동사·부정사","com(?:e|es|ing) to visit|came to visit");
  r("on a rainy day","비 오는 날에","시간 표현","on a rainy day");
  r("in the shot","촬영 화면에","촬영 표현","in the shot");
  r("pick up","집어 들다 / 데리러 가다","구동사","pick(?:s|ing|ed)? (?:it |them )?up");
  r("put away","정리하다","구동사","put(?:s|ting)? (?:it |them )?away");
  r("put on","착용하다","구동사","put(?:s|ting)? (?:it |them )?on");
  r("take off","벗다 / 이륙하다","구동사","tak(?:e|es|ing) (?:it |them )?off|took (?:it |them )?off");
  r("look for","찾다","구동사","look(?:s|ing|ed)? for");
  r("look at","~을 보다","동사·전치사","look(?:s|ing|ed)? at");
  r("look after","돌보다","구동사","look(?:s|ing|ed)? after");
  r("turn around","뒤돌다","구동사","turn(?:s|ing|ed)? around");
  r("come over","놀러 오다 / 이쪽으로 오다","구동사","com(?:e|es|ing) over|came over");
  r("go back","돌아가다","구동사","go(?:es|ing)? back|went back");
  r("come back","돌아오다","구동사","com(?:e|es|ing) back|came back");
  r("move over","옆으로 비키다","구동사","mov(?:e|es|ing|ed) over");
  r("scoot over","조금 옆으로 비키다","구동사","scoot(?:s|ing|ed)? over");
  r("help out","도움을 주다","구동사","help(?:s|ing|ed)? out");
  r("hang on","잠깐 기다리다 / 붙들다","구동사","hang(?:s|ing)? on|hung on");
  r("take your time","천천히 하다","생활 표현","tak(?:e|es|ing) (?:your|my|his|her|their|our) time");
  r("get ready","준비하다","생활 표현","get(?:s|ting)? ready|got ready");
  r("take care of","돌보다 / 처리하다","생활 표현","tak(?:e|es|ing) care of|took care of");
  r("make sure","꼭 확인하다","생활 표현","mak(?:e|es|ing) sure|made sure");
  r("feel like","~하고 싶은 기분이다","생활 표현","feel(?:s|ing)? like|felt like");
  r("figure out","알아내다 / 이해하다","구동사","figur(?:e|es|ing|ed) out");
  r("find out","알아내다","구동사","find(?:s|ing)? out|found out");
  r("get used to","~에 익숙해지다","동사 패턴","get(?:s|ting)? used to|got used to");
  r("on my way","가는 길에","생활 표현","on (?:my|your|his|her|our|their) way");
  r("a little later","조금 뒤에","시간 표현","a little later");
  r("right away","즉시","시간 표현","right away");
  r("for a while","잠시 동안","시간 표현","for a while");
  r("as soon as","~하자마자","접속 표현","as soon as");
  r("all of a sudden","갑자기","시간 표현","all of a sudden");
  r("at the same time","동시에","시간 표현","at the same time");
  r("in the middle of","~ 한가운데 / ~하는 중","위치·상황","in the middle of");
  r("by the way","그런데","회화 연결","by the way");
  r("are you okay","괜찮아?","생활 회화","are you (?:okay|ok|all right)");
  r("want a hand","도와줄까?","생활 회화","want a hand");
  r("such a cutie","정말 귀엽다","생활 표현","such (?:a cutie|cuties)");
  r("so cute","정말 귀여워","생활 표현","so cute");
  r("want to play","놀고 싶다","생활 회화","want(?:s|ed)? to play");
  r("over here","이쪽에 / 이리로","위치 표현","over here");
  r("over there","저쪽에","위치 표현","over there");
  r("ball pit","볼풀 놀이 공간","생활 어휘","ball pit");
  r("knit hat","뜨개 모자","생활 어휘","knit(?:ted)? hat");
  r("play mat","놀이 매트","생활 어휘","play mat");
  r("stuffed animal","동물 모양 인형","생활 어휘","stuffed animals?");
  r("read a book","책을 읽다","생활 표현","read(?:s|ing)? a book");
  r("down low","낮게 / 몸을 낮춰","자세 표현","down low");
  r("a little one","어린아이","생활 표현","(?:a|the) little one");
  r("a row of","한 줄의","수량 표현","a row of");
 }
 private static final Set<String> BASIC=new HashSet<>(Arrays.asList("i can see","can you","i think","there is","there are","i mean","do you","did you"));
 public static List<Hit> recommend(String input){
  if(input==null||input.isEmpty())return Collections.emptyList();
  String n=input.replace('’','\'');ArrayList<Hit> all=new ArrayList<>();
  for(Rule r:RULES){Matcher m=r.re.matcher(n);while(m.find()){if(MoaChunks839.valid(r.query))all.add(new Hit(r.query,r.meaning,r.type,input.substring(m.start(),m.end()),m.start(),m.end(),r.priority));}}
  for(MoaPatterns843.Hit h:MoaPatterns843.matches(input)){
   String q=h.rule.query; if(MoaChunks839.valid(q))all.add(new Hit(q,h.rule.meaning,h.rule.type,input.substring(h.start,h.end),h.start,h.end,BASIC.contains(q.toLowerCase(Locale.US))?1:3));
  }
  // Longer, more meaningful chunks win overlaps. Basic grammar is kept as a secondary suggestion.
  all.sort(Comparator.comparingInt((Hit h)->-h.priority).thenComparingInt(h->-(h.end-h.start)).thenComparingInt(h->h.start));
  ArrayList<Hit> chosen=new ArrayList<>();HashSet<String> seen=new HashSet<>();
  for(Hit h:all){String k=h.query.toLowerCase(Locale.US);if(seen.contains(k))continue;boolean overlap=false;for(Hit x:chosen)if(h.start<x.end&&h.end>x.start){overlap=true;break;}if(!overlap){seen.add(k);chosen.add(h);}}
  // Derive genuinely occurring short action/location chunks from the existing
  // deterministic chunk engine, only when the exact phrase is present. Not a measured frequency.
  for(String q:MoaChunks839.select(input)){
   if(!q.contains(" ")||!MoaChunks839.valid(q)||seen.contains(q.toLowerCase(Locale.US)))continue;
   Matcher m=Pattern.compile("(?<![a-z'])"+Pattern.quote(q)+"(?![a-z'])",Pattern.CASE_INSENSITIVE).matcher(n);
   if(!m.find())continue;boolean overlap=false;for(Hit x:chosen)if(m.start()<x.end&&m.end()>x.start){overlap=true;break;}
   if(!overlap){seen.add(q.toLowerCase(Locale.US));chosen.add(new Hit(q,"원문에서 확인한 표현 · 뜻은 학습자료와 함께 확인","원문 구절",input.substring(m.start(),m.end()),m.start(),m.end(),2));}
  }
  chosen.sort(Comparator.comparingInt((Hit h)->-h.priority).thenComparingInt(h->h.start));
  return chosen;
 }
}
