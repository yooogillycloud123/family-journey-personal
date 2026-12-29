package com.juhyeon.familyjournea.myvoice;
import org.json.*;
import java.io.*;
import java.util.*;
public final class VoiceRetry1021Test {
 static void yes(boolean ok,String label){if(!ok)throw new AssertionError(label);}
 static JSONObject card(String ko,String en)throws Exception{return new JSONObject().put("korean",ko).put("spoken",en).put("written",en).put("pattern","wait = 기다리다").put("question","Can you wait?").put("answer","Yes, I can.").put("questionKo","기다릴 수 있어?").put("answerKo","응, 기다릴 수 있어.");}
 static void check(String expected,String raw,String source)throws Exception{
  try{HostStudy.validateCloud(raw,source);throw new AssertionError("accepted "+expected);}
  catch(Exception e){yes(expected.equals(VoiceRetry1021.reason(new IOException("INVALID_CARD",e))),"reason "+expected);}
 }
 public static void main(String[] args)throws Exception{
  String t="잠깐만 기다려 줘.";
  JSONObject job=new JSONObject().put("text",t+"\n아,").put("stage","blocked").put("error","INVALID_CARD");
  JSONObject[] siblings=new JSONObject[8];String[] before=new String[8];
  for(int i=0;i<8;i++){siblings[i]=new JSONObject().put("stage","done").put("savedKorean",new JSONArray().put("기존 표현 "+i));before[i]=siblings[i].toString();}
  yes(!VoiceRollback1013.resumeExisting(job),"old path would resend batch");
  VoiceRetry1021.prepare(job);job.remove("error");job=new JSONObject(job.toString());
  yes(VoiceRollback1013.resumeExisting(job),"explicit retry enters repair with empty journal");
  var step=VoiceRepair1007.next(job);
  yes(step.index==0&&!step.detail&&step.instruction.contains("explicitly approved retry"),"selective core");
  VoiceRepair1007.apply(job,step,new JSONArray().put(card(t,"Wait a second.")).toString());
  JSONObject core=VoiceRepair1007.part(VoiceRepair1007.journal(job),0).getJSONObject("core");
  String accepted=core.toString();
  job=new JSONObject(job.toString()).put("error","RECOVERY_DETAIL_INVALID");
  VoiceRetry1021.prepare(job);
  step=VoiceRepair1007.next(job);yes(step.detail&&step.index==0,"resume accepted core");
  yes(!VoiceRepair1007.apply(job,step,"{\"lessons\":[]}"),"missing meaningful detail stays pending");
  yes(accepted.equals(VoiceRepair1007.part(VoiceRepair1007.journal(job),0).getJSONObject("core").toString()),"accepted core retained");
  JSONObject lesson=new JSONObject().put("title","wait a second").put("source","Wait a second").put("meaning","잠깐 기다리다").put("usage","잠시 기다려 달라는 표현.").put("example","Wait a second, please.").put("translation","잠시 기다려 주세요.").put("question","기다려 달라고 말해 보세요.").put("answer","Wait a second.").put("answerKo","잠깐 기다려 줘.");
  yes(VoiceRepair1007.apply(job,step,new JSONObject().put("lessons",new JSONArray().put(lesson)).toString()),"detail saved");
  step=VoiceRepair1007.next(job);yes(step.index==1&&!step.detail,"next target");
  VoiceRepair1007.apply(job,step,new JSONArray().put(card("아,","Oh.")).toString());
  yes(VoiceRepair1007.apply(job,VoiceRepair1007.next(job),"{\"lessons\":[]}"),"interjection");
  yes(VoiceRepair1007.next(job)==null&&new JSONArray(VoiceRepair1007.complete(job)).length()==2,"full failed segment repaired");
  for(int i=0;i<8;i++)yes(before[i].equals(siblings[i].toString()),"sibling unchanged");
  JSONObject normal=new JSONObject().put("text",t);VoiceRetry1021.prepare(normal);yes(!VoiceRollback1013.resumeExisting(normal),"new normal unchanged");
  JSONObject unknown=new JSONObject().put("text",t).put("error","RESPONSE_UNKNOWN");VoiceRetry1021.prepare(unknown);yes(!VoiceRollback1013.resumeExisting(unknown),"unknown no new auto replay");
  check("CARD_JSON","not JSON",t);
  check("CARD_COUNT","[]",t);
  check("CARD_KEYS",new JSONArray().put(card(t,"Wait.").put("extra","x")).toString(),t);
  check("CARD_FIELD",new JSONArray().put(card(t,"Wait.").put("pattern","")).toString(),t);
  check("CARD_LANGUAGE",new JSONArray().put(card(t,"123")).toString(),t);
  check("CARD_SOURCE",new JSONArray().put(card("다른 원문","Wait.")).toString(),t);
  JSONObject noTranslations=card(t,"Wait.");noTranslations.remove("questionKo");noTranslations.remove("answerKo");check("CARD_TRANSLATION",new JSONArray().put(noTranslations).toString(),t);
  JSONObject number=new JSONObject().put("text","123").put("error","INVALID_CARD").put("diagnostic949","AFTER_SEND_GATE_CARD_LANGUAGE_UNLOCKED");
  VoiceRetry1021.prepare(number);yes(VoiceRepair1007.next(number).instruction.contains("number-only"),"numeric hint");
  yes(HostStudy.validateCloud(new JSONArray().put(card("123","One two three.")).toString(),"123").length()==1,"numeric speech preserved without weakening validation");
  System.out.println("R1021_EXPLICIT_RETRY_AND_VALIDATION_FIXTURE_PASS");
 }
}
