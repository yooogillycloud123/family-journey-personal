package com.juhyeon.familyjournea.ai;
import java.util.*;
import java.util.regex.*;
import java.net.URI;

/** Local search over caption files the user is authorized to use.
 * No scraping, network retrieval, quota rotation or media caching. */
public final class MoaCaptionIndex845 {
 public static final int MAX_TEXT=300000,MAX_CUES=6000;
 public static final class Cue { public final long start,end;public final String text; public Cue(long s,long e,String t){start=s;end=e;text=t;} }
 public static String videoId(String raw){
  try{
   URI u=new URI(raw.trim());if(!"https".equalsIgnoreCase(u.getScheme())||u.getUserInfo()!=null||u.getPort()!=-1&&u.getPort()!=443)return "";
   String h=u.getHost(),p=u.getPath(),id="";
   if("youtu.be".equalsIgnoreCase(h)&&p!=null)id=p.substring(1);
   else if(("www.youtube.com".equalsIgnoreCase(h)||"youtube.com".equalsIgnoreCase(h)||"m.youtube.com".equalsIgnoreCase(h))&&"/watch".equals(p)&&u.getRawQuery()!=null){
    for(String q:u.getRawQuery().split("&"))if(q.startsWith("v=")){id=q.substring(2);break;}
   }
   return id.matches("[A-Za-z0-9_-]{11}")?id:"";
  }catch(Exception e){return "";}
 }
 private static final Pattern TIME=Pattern.compile("(?:(\\d{1,3}):)?(\\d{1,2}):(\\d{2})[.,](\\d{3})");
 private static long millis(String s){
  Matcher m=TIME.matcher(s);if(!m.matches())throw new IllegalArgumentException("timestamp");
  long h=m.group(1)==null?0:Long.parseLong(m.group(1)),min=Long.parseLong(m.group(2)),sec=Long.parseLong(m.group(3)),ms=Long.parseLong(m.group(4));
  if(min>=60||sec>=60)throw new IllegalArgumentException("timestamp");return (h*3600+min*60+sec)*1000+ms;
 }
 public static ArrayList<Cue> parse(String input){
  if(input==null||input.length()>MAX_TEXT)throw new IllegalArgumentException("caption size");
  String[] lines=input.replace("\r","").split("\n",-1);
  ArrayList<Cue> result=new ArrayList<>();
  for(int i=0;i<lines.length;i++){
   String line=lines[i].trim();if(!line.contains("-->"))continue;
   String[] parts=line.split("\\s*-->\\s*",2);if(parts.length!=2)continue;
   long start,end;
   try{start=millis(parts[0].trim());end=millis(parts[1].trim().split("\\s+",2)[0]);}catch(Exception e){continue;}
   if(end<=start||end>360000000L)continue;
   StringBuilder t=new StringBuilder();
   while(i+1<lines.length&&!lines[i+1].trim().isEmpty()&&!lines[i+1].contains("-->")){
    String next=lines[++i].trim();t.append(' ').append(next.replaceAll("<[^>]{1,100}>"," ").replace("&amp;","&").replace("&lt;","<").replace("&gt;",">"));
   }
   String text=t.toString().trim().replaceAll("\\s+"," ");if(text.length()>1000)text=text.substring(0,1000);
   if(!text.isEmpty())result.add(new Cue(start,end,text));
   if(result.size()>=MAX_CUES)break;
  }
  result.sort(Comparator.comparingLong(c->c.start));if(result.isEmpty())throw new IllegalArgumentException("no timed captions");return result;
 }
 private static String norm(String text){return text.toLowerCase(Locale.US).replace('’','\'').replaceAll("[^a-z0-9']+"," ").trim().replaceAll("\\s+"," ");}
 public static ArrayList<Cue> find(List<Cue> rows,String phrase,int limit){
  String q=norm(phrase);ArrayList<Cue> hits=new ArrayList<>();
  if(q.isEmpty()||q.length()>70||q.split(" ").length>5)return hits;
  String needle=" "+q+" ";
  for(int i=0;i<rows.size()&&hits.size()<Math.min(100,Math.max(1,limit));i++){
   Cue a=rows.get(i);String t=" "+norm(a.text)+" ";
   if(t.contains(needle)){hits.add(a);continue;}
   if(i+1<rows.size()){
    Cue b=rows.get(i+1);String n=" "+norm(b.text)+" ";
    if(b.start>=a.start&&b.start-a.end<=1500&&b.start-a.start<=20000&&!n.contains(needle)&&(t+n.trim()+" ").contains(needle))hits.add(new Cue(a.start,b.end,a.text+" "+b.text));
   }
  }return hits;
 }
 public static String link(String id,long millis){
  if(id==null||!id.matches("[A-Za-z0-9_-]{11}")||millis<0)throw new IllegalArgumentException("id/time");
  return "https://www.youtube.com/watch?v="+id+"&t="+(millis/1000)+"s";
 }
}
