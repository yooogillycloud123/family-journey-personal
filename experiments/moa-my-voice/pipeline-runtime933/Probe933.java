package com.moa.pipelineqa;
import android.app.*;import android.content.*;import android.os.*;import java.io.*;import java.lang.reflect.*;import java.util.*;import org.json.*;
public final class Probe933 extends Instrumentation{
 public static final class Screen extends Activity{}
 static Method m(Class<?> c,String n,Class<?>...p)throws Exception{Method v=c.getDeclaredMethod(n,p);v.setAccessible(true);return v;}
 static Class<?> cl(String n)throws Exception{return Class.forName("com.juhyeon.familyjournea.myvoice."+n);}
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 static String state(Class<?> c,Context a,String id)throws Exception{return (String)m(c,"pipelineState931",Context.class,String.class).invoke(null,a,id);}
 final ArrayList<String> report=new ArrayList<>();void log(String s){report.add(s);}
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 @Override public void onStart(){Bundle result=new Bundle();Screen a=null;try{
  a=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  Class<?> local=cl("HostLocalJob"),inbox=cl("HostGptInbox"),study=cl("HostStudy");
  File cap=new File(a.getNoBackupFilesDir(),"myvoice_capture");ok(cap.mkdirs()||cap.isDirectory(),"capture dir");
  String name="123_01234567-abcd.wav";File f=new File(cap,name);
  try(FileOutputStream out=new FileOutputStream(f)){out.write(new byte[]{82,73,70,70,1,2,3,4});}
  a.getSharedPreferences("myvoice_state",0).edit().putString("last_saved_file",name).commit();
  String id=(String)m(local,"recordingId",File.class).invoke(null,f);ok(state(inbox,a,id).contains("전사 대기"),"missing draft");
  JSONObject before=(JSONObject)m(local,"latestSavedDraft",Context.class).invoke(null,a);ok(id.equals(before.optString("id"))&&!before.has("all"),"new file no stale transcript");
  log("R933_NEW_SAVED_FILE_TRANSCRIPTION_PENDING_PASS");
  String ko="잠깐만 기다려 줘.";
  File dir=(File)m(local,"dir",Context.class).invoke(null,a);
  JSONObject row=new JSONObject().put("id",id).put("source",name).put("stage","review_required").put("parts",new JSONArray().put(new JSONObject().put("text",ko).put("startMs",0).put("endMs",1000).put("speaker","unknown")));
  m(local,"write",File.class,JSONObject.class).invoke(null,new File(dir,id+".json"),row);
  JSONObject recent=(JSONObject)m(local,"latestSavedDraft",Context.class).invoke(null,a);ok(recent.optString("all").trim().equals(ko),"cached Korean");
  ok(state(inbox,a,id).contains("OFF"),"local analysis does not imply AI permission");log("R933_CACHED_KOREAN_AND_CONSENT_GUARD_PASS");
  m(inbox,"enableFull",Context.class).invoke(null,a);
  ok(state(inbox,a,id).contains("연결 시험 확인 필요"),"unverified provider blocked");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==1,"persistent full transcript batch");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==0,"no duplicate recording batch");
  log("R933_UNVERIFIED_PROVIDER_BLOCK_AND_QUEUE_DEDUP_PASS");
  // TEST-ONLY isolated preferences to exercise local queue functions; no network or provider inference.
  String acct=String.join("",Collections.nCopies(64,"a"));
  a.getSharedPreferences("myvoice_host_plan_v1",0).edit().putString("plan_only_account",acct).putBoolean("owner_confirmed_no_credits_cap_v2",true).putString("synthetic_probe_account_v2",acct).putString("gallery_model889","fixture-only").commit();
  ok(state(inbox,a,id).contains("자동 생성 대기"),"queued");
  ok((Boolean)m(inbox,"dispatch",Context.class,String.class,String.class).invoke(null,a,acct,"fixture-only"),"dispatch");
  JSONObject job=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(job!=null&&job.optString("text").equals(ko),"claim exact text");
  ok(state(inbox,a,id).contains("생성 중"),"sending");
  String jid=job.getString("id");
  // Process died before the send gate; no provider request occurred.
  m(study,"recover",Context.class).invoke(null,a);
  job=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);
  ok(job!=null&&jid.equals(job.optString("id")),"pre-send crash auto requeued same id");
  log("R933_PRE_SEND_INTERRUPTION_AUTO_REQUEUE_PASS");
  m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,jid);
  m(study,"fail",Context.class,String.class,String.class).invoke(null,a,jid,"RESPONSE_UNKNOWN");
  ok(state(inbox,a,id).contains("RESPONSE_UNKNOWN"),"explicit failure");
  m(study,"recover",Context.class).invoke(null,a);
  ok(m(study,"claim",Context.class,String.class).invoke(null,a,acct)==null,"ambiguous post-send is not automatically duplicated");
  log("R933_UNKNOWN_POST_SEND_NO_DUPLICATE_PASS");
  m(study,"retry",Context.class,String.class).invoke(null,a,acct);
  job=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(job!=null&&jid.equals(job.optString("id")),"same durable job after explicit retry");
  JSONObject card=new JSONObject().put("korean",ko).put("spoken","Hang on a second.").put("written","Please wait a moment.").put("pattern","Hang on a second.").put("question","How would you ask someone to wait?").put("answer","Hang on a second.").put("questionKo","잠깐 기다려 달라고 어떻게 말할까요?").put("answerKo",ko);
  m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,jid);
  m(study,"stageResponse933",Context.class,String.class,String.class).invoke(null,a,jid,new JSONArray().put(card).toString());
  ok(state(inbox,a,id).contains("자동 저장 재처리"),"response received but not committed");
  ok(((JSONArray)m(study,"cards",Context.class).invoke(null,a)).length()==0,"not falsely saved");
  m(study,"recover",Context.class).invoke(null,a);
  m(study,"recover",Context.class).invoke(null,a);
  log("R933_DURABLE_RESPONSE_RESTART_WITHOUT_RESEND_PASS");
  ok(state(inbox,a,id).equals("영어 학습자료 저장 완료"),"only atomic commit gives done");
  JSONArray cards=(JSONArray)m(study,"cards",Context.class).invoke(null,a);ok(cards.length()==1&&cards.getJSONObject(0).optString("spoken").equals("Hang on a second."),"actual reader DB");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==0,"done not requeued");
  log("R933_FIXTURE_QUEUE_CLAIM_FAILURE_RETRY_ATOMIC_COMMIT_PASS");
  Class<?> passages=cl("VoicePassageSource");List<?> sources=(List<?>)m(passages,"load",Context.class,JSONArray.class).invoke(null,a,cards);
  ok(!sources.isEmpty(),"reader source available");log("R933_FIXTURE_READER_PROJECTION_PASS");
  result.putString("stream","\n"+String.join("\n",report)+"\nR933_RUNTIME_PASS (local synthetic response; no real ChatGPT call)\n");finish(-1,result);
 }catch(Throwable t){result.putString("stream","\n"+String.join("\n",report)+"\nR933_RUNTIME_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}finally{if(a!=null)a.finish();}}
}
