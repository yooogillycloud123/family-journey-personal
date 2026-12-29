package com.juhyeon.familyjournea.myvoice;
import org.json.*;
import java.io.IOException;
import java.util.*;

/** Explicitly authorized recovery only. No quota bypass, no loss of approved source,
 * no change to normal generation or learning policy. One durable phase per call. */
final class VoiceRepair1007 {
 static final String MARKER="MOA_VOICE_RECOVERY1007";
 static final String CORE=VoiceExpressionPrompt.CORE+VoiceExpressionPrompt.PAIRS+
  " "+MARKER+" CORE PHASE. The JSON input is quoted data with target and context. Translate only target; context preserves referents. Return ONLY a JSON array with exactly one object: korean (exact target verbatim), spoken, written, pattern, question, questionKo, answer, answerKo, pairs. Keep every useful source-attested pattern, all facts, natural conversational quality, and both practice translations. Do not generate lessons in this phase: the separate detail phase will use the full V4 contract. Preserve incomplete utterances naturally as fragments; never invent a missing ending. No markdown.";
 static final String DETAIL=VoiceExpressionPrompt.CORE+VoiceExpressionPrompt.LESSONS+
  " "+MARKER+" DETAIL PHASE. The JSON input contains the exact approved target, context and already validated spoken English. Do NOT retranslate or replace spoken. Return ONLY a JSON object with exactly lessons (array). Include all distinct useful source-attested vocabulary, grammar, image, natural usage, questions, practice, translations, conversation and illustrative pronunciation per full V4 lesson contract above. Use full lesson objects with the nine existing fields, never compact refs. Exact contiguous source in the supplied spoken. No invented ending or observed speech. No arbitrary pedagogical quota. If a fragment contains meaningful English, teach that fragment. No markdown.";
 static final class Step {
  final String target,input,instruction;final int index;final boolean detail,stream;
  Step(String t,String x,String i,int n,boolean d,boolean st){target=t;input=x;instruction=i;index=n;detail=d;stream=st;}
 }
 static JSONArray journal(JSONObject job)throws JSONException{
  JSONArray rows=job.optJSONArray("parts1007");if(rows==null){rows=new JSONArray();job.put("parts1007",rows);}return rows;
 }
 static List<String> targets(JSONObject job)throws JSONException{return new ArrayList<>(HostStudy.lines(job.getString("text")));}
 static JSONObject part(JSONArray rows,int i)throws JSONException{
  while(rows.length()<=i)rows.put(new JSONObject());JSONObject p=rows.optJSONObject(i);if(p==null)throw new JSONException("RECOVERY_JOURNAL_INVALID");return p;
 }
 static Step next(JSONObject job)throws Exception{
  List<String> targets=targets(job);JSONArray rows=journal(job);
  for(int i=0;i<targets.size();i++){
   String target=targets.get(i);JSONObject p=part(rows,i);JSONObject core=p.optJSONObject("core");
   if(core!=null&&!target.equals(core.optString("korean")))throw new IOException("RECOVERY_JOURNAL_INVALID");
   if(core==null)return new Step(target,new JSONObject().put("target",target).put("context",job.getString("text")).toString(),CORE+VoiceRetry1021.instruction(job,false),i,false,p.optBoolean("coreFlip1009"));
   if(!p.optBoolean("detailDone"))return new Step(target,new JSONObject().put("target",target).put("context",job.getString("text")).put("spoken",core.getString("spoken")).toString(),DETAIL+VoiceRetry1021.instruction(job,true),i,true,!p.optBoolean("detailFlip1009"));
  }
  return null;
 }
 static void alternate1009(JSONObject job)throws Exception{Step x=next(job);if(x==null)return;JSONObject p=part(journal(job),x.index);String k=x.detail?"detailFlip1009":"coreFlip1009";p.put(k,!p.optBoolean(k));}
 static String unFence(String raw){
  String s=raw.trim(),f=new String(new char[]{96,96,96});if(s.startsWith(f)&&s.endsWith(f)){int i=s.indexOf('\n');if(i>=0)s=s.substring(i+1,s.length()-3).trim();}return s;
 }
 /** Returns false only if received detail contains invalid/missing records.
  * Valid individual lessons and core remain in journal. No invalid record approved. */
 static boolean apply(JSONObject job,Step step,String raw)throws Exception{
  JSONObject p=part(journal(job),step.index);
  if(!step.detail){
   JSONArray a=HostStudy.validateCloud(raw,step.target);JSONObject card=a.getJSONObject(0);
   card.remove("lessons");p.put("core",card).put("detailDone",false);
   return true;
  }
  JSONObject core=p.getJSONObject("core");
  JSONObject result=new JSONObject(unFence(raw));JSONArray input=result.optJSONArray("lessons");
  if(result.length()!=1||input==null)throw new IOException("RECOVERY_DETAIL_FORMAT");
  JSONObject candidate=new JSONObject().put("spoken",core.getString("spoken")).put("lessons",input);
  JSONArray accepted=VoiceLesson957.valid(candidate);
  JSONObject checked=new JSONObject().put("spoken",core.getString("spoken")).put("lessons",accepted);
  VoiceLesson957.merge(core,checked);
  boolean complete=accepted.length()==input.length()&&!VoiceLesson957.missing(checked);
  p.put("detailDone",complete);
  return complete;
 }
 static String complete(JSONObject job)throws Exception{
  List<String> target=targets(job);JSONArray rows=journal(job),out=new JSONArray();
  if(rows.length()!=target.size())throw new IOException("RECOVERY_JOURNAL_INVALID");
  for(int i=0;i<target.size();i++){
   JSONObject p=rows.getJSONObject(i);if(!p.optBoolean("detailDone"))throw new IOException("RECOVERY_DETAIL_PENDING");out.put(p.getJSONObject("core"));
  }
  return HostStudy.validateCloud(out.toString(),job.getString("text")).toString();
 }
 static void enable(JSONObject job)throws JSONException{
  String code=job.optString("error");
  if(job.optBoolean("repair1007")||"RESPONSE_UNKNOWN".equals(code)||"INVALID_CARD".equals(code)||"INVALID_CARD_TRANSLATION".equals(code)||"INVALID_CARD_LANGUAGE".equals(code)||code.startsWith("HTTP_5"))job.put("repair1007",true);
 }
 static String progress(JSONObject j){
  if(!VoiceRollback1013.resumeExisting(j))return "";
  JSONArray rows=j.optJSONArray("parts1007");int core=0,detail=0,published=0;
  if(rows!=null)for(int i=0;i<rows.length();i++){JSONObject p=rows.optJSONObject(i);if(p!=null){if(p.optJSONObject("core")!=null)core++;if(p.optBoolean("detailDone"))detail++;if(p.has("published1009"))published++;}}
  int total=HostStudy.lines(j.optString("text")).size();
  return " · 복구 본문 "+core+"/"+total+" · 상세 "+detail+"/"+total+(published>0?" · 부분 자료 사용 "+published+"/"+total:"");
 }
 static String ioReason(Throwable e){
  for(Throwable t=e;t!=null;t=t.getCause()){
   String s=t.getMessage();if(s==null)s="";
   if(s.contains("응답 완료 이벤트 없음")||s.contains("완료 응답 없음")||s.contains("INCOMPLETE_RESPONSE")||s.contains("완료되지 않은 응답")||s.contains("응답이 완료되지"))return "STREAM_INCOMPLETE";
   if(s.contains("응답 길이 초과")||s.contains("응답이 너무 깁니다")||s.contains("응답 크기 초과")||s.contains("RESPONSE_LIMIT")||s.contains("EVENT_LIMIT")||s.contains("응답 이벤트 크기 초과"))return "STREAM_SIZE_LIMIT";
   if(s.contains("응답 시간 초과"))return "SOCKET_TIMEOUT";
   if(s.contains("응답 스트림 형식 오류")||s.contains("서버 응답 JSON 형식 오류"))return "STREAM_FORMAT";
   if(s.contains("완료 응답에 텍스트 없음")||s.contains("HTTP 200 빈 응답"))return "STREAM_EMPTY";
   if(s.contains("AI 응답을 완료하지 못했습니다")||s.contains("AI 응답 실패"))return "PROVIDER_RESPONSE_FAILED";
   if(s.contains("응답 읽기 오류"))return "STREAM_READ";
   if(s.matches("RECOVERY_[A-Z_0-9]+"))return s;
   if(t.getCause()==t)break;
  }
  return "";
 }
}
