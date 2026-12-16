package com.juhyeon.familyjournea.myvoice;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.*;
public final class VoiceTransport1009Test {
 static void yes(boolean v,String m){if(!v)throw new AssertionError(m);}
 static String read(String v)throws Exception{return VoiceTransport1009.read(new ByteArrayInputStream(v.getBytes(StandardCharsets.UTF_8)),"",null,null);}
 static void fails(String v,String code)throws Exception{try{read(v);throw new AssertionError("accepted "+code);}catch(IOException e){yes(code.equals(e.getMessage()),e.getMessage());}}
 static JSONObject response(String status,String type,String text)throws Exception{return new JSONObject().put("status",status).put("output",new JSONArray().put(new JSONObject().put("type","message").put("content",new JSONArray().put(new JSONObject().put("type",type).put("text",text)))));}
 public static void main(String[] args)throws Exception{
  JSONObject complete=response("completed","output_text","Wait a second.");
  VoiceTransport1009.begin(false);yes(!VoiceTransport1009.stream()&&VoiceTransport1009.timeout(90000)==180000,"JSON transport");VoiceTransport1009.uploaded();VoiceTransport1009.header(200);
  yes(read(complete.toString()).equals("Wait a second."),"whole JSON");VoiceTransport1009.end();
  VoiceTransport1009.begin(true);
  String delta="data: {\"type\":\"response.output_text.delta\",\"delta\":\"Wait \"}\n\n";
  String terminal="data: "+new JSONObject().put("type","response.completed").put("response",complete).toString();
  yes(read(delta+terminal).equals("Wait a second."),"terminal SSE without trailing blank line");
  fails(delta+"data: [DONE]\n","STREAM_INCOMPLETE");
  fails(response("incomplete","output_text","partial").toString(),"STREAM_INCOMPLETE");
  fails(response("completed","refusal","").toString(),"PLAN_RESPONSE_REFUSED");
  fails("data: broken\n\n","STREAM_FORMAT");
  VoiceTransport1009.header(502);yes(VoiceTransport1009.safeCode(new IOException(),false).equals("HTTP_502"),"HTTP status preserved");
  yes(VoiceTransport1009.kind(new IOException(new SocketTimeoutException())).equals("SOCKET_TIMEOUT"),"nested timeout preserved");
  VoiceTransport1009.end();yes(!VoiceTransport1009.active()&&VoiceTransport1009.stream(),"normal route unchanged");
  JSONObject job=new JSONObject().put("id","fixture-job").put("text","잠깐만 기다려 줘.\n아,").put("repair1007",true);
  VoiceRepair1007.Step first=VoiceRepair1007.next(job);yes(!first.stream,"short recovery core JSON");VoiceRepair1007.alternate1009(job);yes(VoiceRepair1007.next(job).stream,"different transport after failure");
  JSONObject card=new JSONObject().put("korean",first.target).put("spoken","Wait a second.").put("written","Wait a second.").put("pattern","wait = 기다리다").put("question","Can you wait?").put("answer","Yes, I can.").put("questionKo","기다릴 수 있어?").put("answerKo","응, 기다릴 수 있어.");
  yes(VoiceRepair1007.apply(job,first,new JSONArray().put(card).toString()),"checkpoint core");
  JSONObject state=new JSONObject().put("jobs",new JSONObject()).put("cards",new JSONArray());JSONObject part=VoiceRepair1007.journal(job).getJSONObject(0);
  yes(HostStudy.publishPartialCard1009(state,job,part,first.target),"first core saved");
  yes(!HostStudy.publishPartialCard1009(state,job,part,first.target),"idempotent partial");
  yes(state.getJSONArray("cards").length()==1&&state.getJSONArray("cards").getJSONObject(0).has("partialOwner1009"),"pending material readable, not marked complete");
  yes(VoiceRepair1007.next(job).detail,"resume detail only");
  System.out.println("R1009_TRANSPORT_AND_PARTIAL_FIXTURE_PASS");
 }
}
