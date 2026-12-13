package com.juhyeon.familyjournea.myvoice;
import android.content.Context;
import java.io.*;
import java.util.*;
import org.json.*;
/** One recording per study passage. Shared cards remain deduplicated, original order and repeats remain. */
final class VoicePassageSource {
 static final class Part {final int card;final boolean gap;Part(int c,boolean g){card=c;gap=g;}}
 static final class Passage {
  final String key,title,englishTitle,label,detail;final ArrayList<Part> parts;final int total;
  Passage(String k,String t,String e,String l,String d,ArrayList<Part> p,int n){key=k;title=t;englishTitle=e;label=l;detail=d;parts=p;total=n;}
 }
 static ArrayList<Part> ordered(List<String> source,Map<String,Integer> cards){
  ArrayList<Part> out=new ArrayList<>();boolean gap=false;
  for(String ko:source){Integer idx=ko==null?null:cards.get(ko.trim());if(idx==null){gap=true;continue;}out.add(new Part(idx,gap));gap=false;}
  return out;
 }
 static ArrayList<Passage> load(Context c,JSONArray cards)throws Exception{
  ArrayList<Passage> out=new ArrayList<>();HashMap<String,Integer> index=new HashMap<>();
  for(int i=0;i<cards.length();i++)index.putIfAbsent(cards.getJSONObject(i).getString("korean").trim(),i);
  HashMap<String,Long> times=new HashMap<>();for(File f:HostLocalJob.recordings(c))times.put(f.getName(),f.lastModified());
  boolean full=HostGptInbox.fullConsent(c);String rev="";try{if(!full)rev=HostOwnerVoice.currentRevision(c);}catch(Exception ignored){}
  JSONObject trash=HostStudy.excludedStudy967(c);Set<String> seenRecording935=new HashSet<>();for(File file:HostLocalJob.drafts(c)){
   if(Thread.currentThread().isInterrupted())break;
   try{
    JSONObject draft=HostLocalJob.read(file);String id=draft.optString("id");if(!id.matches("[a-f0-9]{64}")||trash.has("recording:"+id))continue;
    JSONArray parts=draft.getJSONArray("parts");ArrayList<String> source=new ArrayList<>();StringBuilder context=new StringBuilder();
    for(int i=0;i<parts.length();i++){JSONObject p=parts.getJSONObject(i);String line=p.optString("text").trim();if(line.isEmpty())continue;
     if(full||"self_candidate".equals(p.optString("speaker"))&&rev.equals(p.optString("ownerProfileRevision"))&&!rev.isEmpty()){
      context.append(line).append('\n');
      if(index.containsKey(line))source.add(line);
      else for(String chunk:VoiceQueueChunks.split(line))for(String s:chunk.split("\\n"))if(!s.trim().isEmpty())source.add(s.trim());
     }
    }
    ArrayList<Part> matched=ordered(source,index);VoiceSituationTitle.Topic topic=VoiceSituationTitle.title(context.toString());String enTitle=topic.en;if(enTitle.isEmpty()){String en=matched.isEmpty()?"":cards.getJSONObject(matched.get(0).card).optString("spoken");enTitle=VoiceSituationTitle.englishFallback(en);}
    Long recorded=times.get(draft.optString("source"));String stamp=new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(recorded==null?file.lastModified():recorded));
    String status=HostGptInbox.recordingState(c,id);
    String coverage=matched.size()+"/"+source.size()+" 표현";
    String detail=(recorded==null?"전사 저장 ":"녹음 파일 ")+stamp+" · "+coverage+" · "+status;
    if(matched.size()<source.size())detail+=" · 미생성 표현 제외";
    if(seenRecording935.add(id))out.add(new Passage(id,topic.ko,enTitle,stamp+" · "+topic.ko+" · "+coverage,detail,matched,source.size()));
   }catch(Exception ignored){}
  }
  return out;
 }
 static ArrayList<Passage> library(JSONArray cards)throws Exception{
  ArrayList<Passage> out=new ArrayList<>();
  for(int i=0;i<cards.length();i++){JSONObject card=cards.getJSONObject(i);String ko=card.getString("korean");String label=ko.length()>48?ko.substring(0,48)+"…":ko;
   ArrayList<Part> p=new ArrayList<>();p.add(new Part(i,true));out.add(new Passage("card:"+i,label,VoiceSituationTitle.englishFallback(card.optString("spoken")),label,"저장된 개별 표현 · 녹음 본문과 별도",p,1));}
  return out;
 }
}
