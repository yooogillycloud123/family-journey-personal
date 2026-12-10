package com.juhyeon.familyjournea.myvoice;
import android.content.Context;
import java.io.*;
import java.util.*;
import org.json.*;
/** Read-only source-order projection. A matching legacy card is not proof of generation provenance. */
final class VoicePassageSource {
 static final class Part {final int card;final boolean gap;Part(int c,boolean g){card=c;gap=g;}}
 static final class Passage {final String label;final ArrayList<Part> parts;Passage(String l,ArrayList<Part> p){label=l;parts=p;}}
 static ArrayList<Part> ordered(List<String> source,Map<String,Integer> cards){
  ArrayList<Part> out=new ArrayList<>();boolean gap=false;
  for(String ko:source){Integer idx=ko==null?null:cards.get(ko.trim());if(idx==null){gap=true;continue;}out.add(new Part(idx,gap));gap=false;}
  return out;
 }
 static ArrayList<Passage> load(Context c,JSONArray cards)throws Exception{
  ArrayList<Passage> out=new ArrayList<>();HashMap<String,Integer> index=new HashMap<>();
  for(int i=0;i<cards.length();i++)index.putIfAbsent(cards.getJSONObject(i).getString("korean").trim(),i);
  String rev=HostOwnerVoice.currentRevision(c);
  if(HostGptInbox.fullConsent(c)||!rev.isEmpty())for(File file:HostLocalJob.drafts(c)){
   if(Thread.currentThread().isInterrupted())break;
   try{
    JSONArray parts=HostLocalJob.read(file).getJSONArray("parts");ArrayList<String> source=new ArrayList<>();
    for(int i=0;i<parts.length();i++){JSONObject p=parts.getJSONObject(i);source.add(HostGptInbox.fullConsent(c)||"self_candidate".equals(p.optString("speaker"))&&rev.equals(p.optString("ownerProfileRevision"))?p.optString("text").trim():null);}
    ArrayList<Part> ordered=ordered(source,index);if(ordered.isEmpty())continue;
    String stamp=new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(file.lastModified()));
    out.add(new Passage("녹음 분석 "+stamp+" · 일치 표현 "+ordered.size()+"개",ordered));if(out.size()>=100)break;
   }catch(Exception ignored){}
  }
  ArrayList<Part> library=new ArrayList<>();for(int i=0;i<cards.length();i++)library.add(new Part(i,true));
  out.add(new Passage("전체 저장 표현 · 녹음 연결 미확인",library));return out;
 }
}
