package com.juhyeon.familyjournea.ai;
import java.util.*;
import java.util.regex.*;
/** Deterministic, offline phrase candidates. Not a prediction of YouGlish result availability. */
public final class MoaChunks839 {
 private static final String WORD="[A-Za-z]+(?:['’][A-Za-z]+)?(?:-[A-Za-z]+)?";
 private static final Pattern TOK=Pattern.compile(WORD);
 private static final Pattern VALID=Pattern.compile(WORD+"(?:\\s+"+WORD+"){0,4}");
 private static final Set<String> STOP=new HashSet<>(Arrays.asList(("a an the i you he she it we they me him her us them my your his its our their this that these those is am are was were be been being do does did have has had can could will would shall should may might must and or but so because if when while as of to for at in on by with from into over under not no yes what which who how where why very just also too then there here").split(" ")));
 private static final String[] FRAMES={"i can see","can you","could you","would you","do you","did you","i've got","i have to","i want to","i need to","i'm going to","i'm trying to","i don't know","i think","i mean","look at","make some room","make room","take a look","take care of","take your time","get ready","get used to","get some sleep","get up","go ahead","go back","go to bed","come on","come over","pick up","put it away","put it on","turn on","turn off","hang on","here you go","no worries","sounds good","got it","not yet","lean forward","leaning forward","leans forward","hold a baby","hold the baby","holding a baby","holding the baby","on the couch","on my lap","on their lap","on her lap","next to me","right next to","in front of","behind them","beside me","at home","on time","in time","by the way","a lot of","kind of","sort of","find out","look for","look after","feel like","have a seat","make sure","help me","let me","give me","tell me","ask me","try to","keep going","in the morning","at night"};
 private static final Set<String> PREP=new HashSet<>(Arrays.asList("in on at by near beside behind under over across through around into from with without between along past before after".split(" ")));
 private static final Set<String> VERB=new HashSet<>(Arrays.asList("hold holds holding held sit sits sitting sat stand stands standing stood lean leans leaning leaned look looks looking looked see sees seeing saw make makes making made get gets getting got go goes going went take takes taking took put puts putting give gives giving gave keep keeps keeping kept find finds finding found feel feels feeling felt want wants wanting need needs needing try tries trying help helps helping carry carries carrying carried play plays playing walk walks walking run runs running eat eats eating drink drinks drinking sleep sleeps sleeping read reads reading open opens opening close closes closing turn turns turning pick picks picking move moves moving wait waits waiting come comes coming".split(" ")));
 private static final Set<String> PARTICLE=new HashSet<>(Arrays.asList("up down out off on in back away over around forward together through along".split(" ")));
 public static boolean valid(String s){return s!=null&&s.length()<=70&&VALID.matcher(s.trim()).matches();}
 private static void add(LinkedHashMap<String,String> out,String v){v=v.trim().replace('’','\'').replaceAll("\\s+"," ");if(!valid(v)||STOP.contains(v.toLowerCase(Locale.US)))return;out.putIfAbsent(v.toLowerCase(Locale.US),v);}
 private static String join(List<String> t,int i,int j){return String.join(" ",t.subList(i,j));}
 private static String lower(String s){return s.toLowerCase(Locale.US);}
 public static ArrayList<String> select(String input){
  LinkedHashMap<String,String> preferred=new LinkedHashMap<>(),derived=new LinkedHashMap<>(),words=new LinkedHashMap<>();
  if(input==null)return new ArrayList<>();
  String clean=input.replace('’','\'');
  for(String sentence:clean.split("[.!?;,:\\n\\r]+")){
   ArrayList<String> t=new ArrayList<>();Matcher m=TOK.matcher(sentence);while(m.find()&&t.size()<120)t.add(m.group());if(t.isEmpty())continue;
   String normalized=lower(join(t,0,t.size()));
   for(String f:FRAMES){Matcher match=Pattern.compile("(?<![A-Za-z'])"+Pattern.quote(f)+"(?![A-Za-z'])",Pattern.CASE_INSENSITIVE).matcher(normalized);if(match.find())add(preferred,f);}
   // Keep complete short turns if meaningful; longer sentences never sent wholesale.
   if(t.size()<=5)add(derived,join(t,0,t.size()));
   for(int i=0;i<t.size();i++){
    String w=lower(t.get(i));if(!STOP.contains(w)&&!Character.isUpperCase(t.get(i).charAt(0))&&w.length()>2)add(words,w);
    if(i+1>=t.size())continue;String next=lower(t.get(i+1));
    if(VERB.contains(w)){
     if(PARTICLE.contains(next))add(preferred,join(t,i,i+2));
     if(w.equals("leaning")&&next.equals("forward"))add(preferred,"lean forward");
     if(w.equals("holding")&&(next.equals("a")||next.equals("the"))&&i+2<t.size())add(derived,"hold "+join(t,i+1,i+3));
     if(i+2<t.size()&&(next.equals("a")||next.equals("an")||next.equals("the")||next.equals("my")||next.equals("your")||next.equals("some")||next.equals("their"))&&!STOP.contains(lower(t.get(i+2))))add(derived,join(t,i,i+3));
     else if(!STOP.contains(next))add(derived,join(t,i,i+2));
    }
    if(PREP.contains(w)){
     if(i+2<t.size()&&STOP.contains(next)&&!STOP.contains(lower(t.get(i+2))))add(derived,join(t,i,i+3));
     else if(!STOP.contains(next)||Arrays.asList("me","you","him","her","us","them").contains(next))add(derived,join(t,i,i+2));
    }
   }
  }
  ArrayList<String> result=new ArrayList<>();LinkedHashMap<String,String> all=new LinkedHashMap<>();all.putAll(preferred);for(String s:derived.values())add(all,s);for(String s:words.values())add(all,s);
  for(String s:all.values()){result.add(s);if(result.size()==16)break;}
  return result;
 }
}
