package com.moa.pipelineqa;
import android.app.*;import android.content.*;import android.os.*;import java.io.*;import java.lang.reflect.*;import java.util.*;import org.json.*;
public final class Probe933 extends Instrumentation{
 public static final class Screen extends Activity{}
 static Method m(Class<?> c,String n,Class<?>...p)throws Exception{Method v=c.getDeclaredMethod(n,p);v.setAccessible(true);return v;}
 static Class<?> cl(String n)throws Exception{return Class.forName("com.juhyeon.familyjournea.myvoice."+n);}
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 static String state(Class<?> c,Context a,String id)throws Exception{return (String)m(c,"pipelineState931",Context.class,String.class).invoke(null,a,id);}
 final ArrayList<String> report=new ArrayList<>();void log(String s){report.add(s);}
 static JSONObject lesson957(String source)throws Exception{return new JSONObject().put("title","Practice pattern").put("source",source).put("meaning","문맥 의미").put("usage","문장의 구조와 일상 사용법을 설명합니다.").put("example","This is another example.").put("translation","이것은 다른 예문이에요.").put("question","다른 예문이라고 말해 보세요.").put("answer","This is another example.").put("answerKo","이것은 다른 예문이에요.");}
 static JSONArray rows959(Context c,String bucket)throws Exception{return (JSONArray)m(cl("VoiceDashboard959"),"rows",Context.class,String.class).invoke(null,c,bucket);}
 static void exact959(Context c,String bucket,String id)throws Exception{JSONArray rows=rows959(c,bucket);ok(rows.length()==1&&id.equals(rows.getJSONObject(0).optString("id")),"exact "+bucket+" list member");}
 static JSONObject counts957(Class<?> inbox,Context c)throws Exception{return (JSONObject)m(inbox,"pipelineCounts957",Context.class).invoke(null,c);}
 static String fixture(String text)throws Exception{JSONArray a=new JSONArray();for(String ko:new LinkedHashSet<>(Arrays.asList(text.split("\\n"))))a.put(new JSONObject().put("korean",ko).put("spoken","This is a practice sentence.").put("written","This is a practice sentence.").put("pattern","Practice sentence.").put("question","What is this?").put("answer","A practice sentence.").put("questionKo","무엇인가요?").put("answerKo",ko).put("lessons",new JSONArray().put(lesson957("This is a practice sentence."))));return a.toString();}
 @Override public void onCreate(Bundle b){super.onCreate(b);start();}
 @Override public void onStart(){Bundle result=new Bundle();Screen a=null;try{
  a=(Screen)startActivitySync(new Intent(getTargetContext(),Screen.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
  Class<?> local=cl("HostLocalJob"),inbox=cl("HostGptInbox"),study=cl("HostStudy");
  File cap=new File(a.getNoBackupFilesDir(),"myvoice_capture");ok(cap.mkdirs()||cap.isDirectory(),"capture dir");
  String name="123_01234567-abcd.wav";File f=new File(cap,name);
  try(FileOutputStream out=new FileOutputStream(f)){out.write(new byte[]{82,73,70,70,1,2,3,4});}
  a.getSharedPreferences("myvoice_state",0).edit().putString("last_saved_file",name).commit();
  String id=(String)m(local,"recordingId",File.class).invoke(null,f);ok(state(inbox,a,id).contains("전사 대기"),"missing draft");exact959(a,"pending",id);
  JSONObject before=(JSONObject)m(local,"latestSavedDraft",Context.class).invoke(null,a);ok(id.equals(before.optString("id"))&&!before.has("all"),"new file no stale transcript");
  log("R933_NEW_SAVED_FILE_TRANSCRIPTION_PENDING_PASS");
  String ko="잠깐만 기다려 줘.";
  File dir=(File)m(local,"dir",Context.class).invoke(null,a);
  JSONObject row=new JSONObject().put("id",id).put("source",name).put("stage","review_required").put("parts",new JSONArray().put(new JSONObject().put("text",ko).put("startMs",0).put("endMs",1000).put("speaker","unknown")));
  m(local,"write",File.class,JSONObject.class).invoke(null,new File(dir,id+".json"),row);
  JSONObject recent=(JSONObject)m(local,"latestSavedDraft",Context.class).invoke(null,a);ok(recent.optString("all").trim().equals(ko),"cached Korean");
  ok(counts957(inbox,a).getInt("attention")==1,"transcribed, needs approval");exact959(a,"attention",id);ok(rows959(a,"pending").length()==0,"transcribed removed from pending");ok(state(inbox,a,id).contains("OFF"),"local analysis does not imply AI permission");log("R933_CACHED_KOREAN_AND_CONSENT_GUARD_PASS");
  m(inbox,"enableFull",Context.class).invoke(null,a);
  ok(state(inbox,a,id).contains("연결 시험 확인 필요"),"unverified provider blocked");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==1,"persistent full transcript batch");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==0,"no duplicate recording batch");
  log("R933_UNVERIFIED_PROVIDER_BLOCK_AND_QUEUE_DEDUP_PASS");
  // TEST-ONLY isolated preferences to exercise local queue functions; no network or provider inference.
  String acct=String.join("",Collections.nCopies(64,"a"));
  a.getSharedPreferences("myvoice_host_plan_v1",0).edit().putString("plan_only_account",acct).putBoolean("owner_confirmed_no_credits_cap_v2",true).putString("synthetic_probe_account_v2",acct).putString("gallery_model889","fixture-only").commit();
  ok(state(inbox,a,id).contains("자동 생성 대기"),"queued");ok(counts957(inbox,a).getInt("waiting")==1,"one AI waiting recording");exact959(a,"waiting",id);
  ok((Boolean)m(inbox,"dispatch",Context.class,String.class,String.class).invoke(null,a,acct,"fixture-only"),"dispatch");
  JSONObject job=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(job!=null&&job.optString("text").equals(ko),"claim exact text");
  ok(state(inbox,a,id).contains("생성 중"),"sending");ok(counts957(inbox,a).getInt("active")==1,"one sending recording");exact959(a,"active",id);
  String jid=job.getString("id");
  // Process died before the send gate; no provider request occurred.
  m(study,"recover",Context.class).invoke(null,a);
  job=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);
  ok(job!=null&&jid.equals(job.optString("id")),"pre-send crash auto requeued same id");
  log("R933_PRE_SEND_INTERRUPTION_AUTO_REQUEUE_PASS");
  m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,jid);
  m(study,"fail949",Context.class,String.class,String.class,String.class).invoke(null,a,jid,"RESPONSE_UNKNOWN","AFTER_SEND_GATE_SOCKET_TIMEOUT_LOCKED");
  ok(counts957(inbox,a).getInt("attention")==1,"one failed recording");exact959(a,"attention",id);ok(state(inbox,a,id).contains("RESPONSE_UNKNOWN")&&state(inbox,a,id).contains("SOCKET_TIMEOUT")&&state(inbox,a,id).contains("잠금 상태"),"scoped sanitized failure reason");log("R949_PER_JOB_RESPONSE_DIAGNOSTIC_PASS");
  m(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,"recording:"+id,"fixture");
  ok(rows959(a,"attention").length()==0&&f.isFile()&&new File(dir,id+".json").isFile(),"R965 reversible attention deletion, source intact");
  JSONObject trash965=(JSONObject)m(study,"trashed",Context.class).invoke(null,a);
  Set<?> hidden965=(Set<?>)m(inbox,"suppressedJobs965",Context.class,JSONObject.class).invoke(null,a,trash965);
  ok(hidden965.contains(jid),"R965 sole recording job excluded");
  JSONObject inbox965=(JSONObject)m(inbox,"load",Context.class).invoke(null,a);String extra965=String.join("",Collections.nCopies(64,"f"));
  inbox965.put(extra965,new JSONObject().put("stage","approved").put("job",jid));
  File inboxFile965=(File)m(inbox,"file",Context.class).invoke(null,a);
  m(local,"write",File.class,JSONObject.class).invoke(null,inboxFile965,inbox965);
  ok(!((Set<?>)m(inbox,"suppressedJobs965",Context.class,JSONObject.class).invoke(null,a,trash965)).contains(jid),"R965 shared job remains live");
  inbox965.remove(extra965);m(local,"write",File.class,JSONObject.class).invoke(null,inboxFile965,inbox965);
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==0,"R965 trash not re-collected");
  m(study,"restoreStudy",Context.class,String.class).invoke(null,a,"recording:"+id);
  exact959(a,"attention",id);ok(!((Set<?>)m(inbox,"suppressedJobs965",Context.class,JSONObject.class).invoke(null,a,(JSONObject)m(study,"trashed",Context.class).invoke(null,a))).contains(jid),"R965 restored original failure");
  log("R965_ATTENTION_TRASH_RESTORE_SHARED_JOB_SOURCE_PRESERVATION_PASS");
  m(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,"recording:"+id,"fixture purge");
  JSONArray tr967=(JSONArray)m(study,"trashRows967",Context.class,boolean.class).invoke(null,a,true);
  ok(tr967.length()==1&&tr967.getJSONObject(0).optString("key").equals("recording:"+id),"R967 exact trash row");
  JSONObject held967=(JSONObject)m(inbox,"load",Context.class).invoke(null,a);held967.put(extra965,new JSONObject().put("stage","approved").put("job",jid));m(local,"write",File.class,JSONObject.class).invoke(null,inboxFile965,held967);
  ok((Integer)m(study,"changeTrash967",Context.class,Collection.class,boolean.class).invoke(null,a,Collections.singletonList("recording:"+id),true)==1,"R967 permanent purge");
  ok(((JSONArray)m(study,"trashRows967",Context.class,boolean.class).invoke(null,a,true)).length()==0&&f.isFile()&&new File(dir,id+".json").isFile(),"R967 permanent trash removed and original preserved");
  m(study,"restoreStudy",Context.class,String.class).invoke(null,a,"recording:"+id);
  ok(((JSONObject)m(study,"trashed",Context.class).invoke(null,a)).has("recording:"+id),"R967 cannot restore purged key");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==0,"R967 no automatic recollect");
  held967.remove(extra965);m(local,"write",File.class,JSONObject.class).invoke(null,inboxFile965,held967);
  JSONObject state967=(JSONObject)m(study,"load",Context.class).invoke(null,a);state967.getJSONObject("studyTrash917").remove("recording:"+id);state967.getJSONObject("studyPurged967").remove("recording:"+id);
  ok(state967.getJSONObject("jobs").has(jid),"R967 shared job preserved");
  m(study,"save",Context.class,JSONObject.class).invoke(null,a,state967);
  String k967="recording:"+String.join("",Collections.nCopies(64,"a")),k2967="recording:"+String.join("",Collections.nCopies(64,"b"));
  m(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,k967,"a");m(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,k2967,"b");
  ok((Integer)m(study,"changeTrash967",Context.class,Collection.class,boolean.class).invoke(null,a,Arrays.asList(k967,k2967),false)==2,"R967 restore all");
  m(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,k967,"a");m(study,"trashStudy",Context.class,String.class,String.class).invoke(null,a,k2967,"b");
  ok((Integer)m(study,"changeTrash967",Context.class,Collection.class,boolean.class).invoke(null,a,Arrays.asList(k967,k2967),true)==2,"R967 empty all");
  ok(((JSONArray)m(study,"trashRows967",Context.class,boolean.class).invoke(null,a,true)).length()==0,"R967 no permanent rows");
  log("R967_PERMANENT_TRASH_ORIGINAL_PRESERVATION_PASS");


  m(study,"recover",Context.class).invoke(null,a);
  ok(m(study,"claim",Context.class,String.class).invoke(null,a,acct)==null,"ambiguous post-send is not automatically duplicated");
  log("R933_UNKNOWN_POST_SEND_NO_DUPLICATE_PASS");
  m(study,"retry",Context.class,String.class).invoke(null,a,acct);
  job=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(job!=null&&jid.equals(job.optString("id")),"same durable job after explicit retry");
  JSONObject card=new JSONObject().put("korean",ko).put("spoken","Hang on a second.").put("written","Please wait a moment.").put("pattern","Hang on a second.").put("question","How would you ask someone to wait?").put("answer","Hang on a second.").put("questionKo","잠깐 기다려 달라고 어떻게 말할까요?").put("answerKo",ko).put("lessons",new JSONArray().put(lesson957("Hang on a second.")));
  m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,jid);
  m(study,"stageResponse933",Context.class,String.class,String.class).invoke(null,a,jid,new JSONArray().put(card).toString());
  ok(state(inbox,a,id).contains("자동 저장 재처리"),"response received but not committed");ok(counts957(inbox,a).getInt("active")==1,"received not yet saved");
  ok(((JSONArray)m(study,"cards",Context.class).invoke(null,a)).length()==0,"not falsely saved");
  m(study,"recover",Context.class).invoke(null,a);
  m(study,"recover",Context.class).invoke(null,a);
  log("R933_DURABLE_RESPONSE_RESTART_WITHOUT_RESEND_PASS");
  ok(state(inbox,a,id).equals("영어 학습자료 저장 완료"),"only atomic commit gives done");
  JSONArray cards=(JSONArray)m(study,"cards",Context.class).invoke(null,a);ok(cards.length()==1&&cards.getJSONObject(0).optString("spoken").equals("Hang on a second."),"actual reader DB");
  ok(cards.getJSONObject(0).getJSONArray("lessons").length()==1,"detail preserved through response journal and commit");
  ok(counts957(inbox,a).getInt("done")==1&&counts957(inbox,a).getInt("active")==0,"one stored, no active");exact959(a,"done",id);
  for(String b:new String[]{"today","due"}){JSONArray actual=rows959(a,b);ok(actual.length()==1&&actual.getJSONObject(0).optString("korean").equals(ko)&&actual.getJSONObject(0).optString("spoken").equals("Hang on a second."),"matching study list "+b);ok(((JSONObject)m(local,"metrics",Context.class).invoke(null,a)).getInt(b)==actual.length(),"same count/filter "+b);}
  JSONObject studyBefore959=(JSONObject)m(study,"load",Context.class).invoke(null,a);for(String b:new String[]{"pending","today","due","waiting","active","attention","done","detail"})rows959(a,b);ok(studyBefore959.toString().equals(((JSONObject)m(study,"load",Context.class).invoke(null,a)).toString()),"read-only list query");
  Class<?> shelf961=cl("VoiceSaved925");Constructor<?> ctor961=shelf961.getDeclaredConstructor(Context.class);ctor961.setAccessible(true);Object store961=ctor961.newInstance(a);
  JSONObject today961=rows959(a,"today").getJSONObject(0),due961=rows959(a,"due").getJSONObject(0);
  String key961=(String)m(shelf961,"saveCard961",JSONObject.class).invoke(store961,today961);
  ok(key961.equals(m(shelf961,"saveCard961",JSONObject.class).invoke(store961,due961)),"today/due same identity");
  List<?> items961=(List<?>)m(shelf961,"list",String.class).invoke(store961,"회화 표현");
  ok(items961.size()==1,"one shelf entry");JSONObject copied961=((JSONObject)items961.get(0)).getJSONObject("card961");
  ok(copied961.getString("spoken").equals(today961.getString("spoken"))&&copied961.getString("korean").equals(ko)&&copied961.getString("answer").equals(today961.getString("answer"))&&copied961.getJSONArray("lessons").length()==1,"full structured shelf snapshot");
  ok(studyBefore959.toString().equals(((JSONObject)m(study,"load",Context.class).invoke(null,a)).toString()),"original study unchanged");
  log("R961_SHELF_TODAY_DUE_DEDUP_STRUCTURED_SNAPSHOT_PASS");
  Class<?> qr963=cl("QuickRecord941Activity");
  ok((Boolean)m(qr963,"autoEnabled963",Context.class).invoke(null,a),"default ON");
  m(qr963,"setAuto963",Context.class,boolean.class).invoke(null,a,false);
  ok(!(Boolean)m(qr963,"autoEnabled963",Context.class).invoke(null,a),"OFF persisted");
  m(qr963,"setAuto963",Context.class,boolean.class).invoke(null,a,true);
  ok((Boolean)m(qr963,"autoEnabled963",Context.class).invoke(null,a),"ON persisted");
  java.lang.reflect.Method eligible963=m(qr963,"eligible963",boolean.class,boolean.class,boolean.class,boolean.class,boolean.class,boolean.class);
  for(int mask963=0;mask963<64;mask963++){boolean[] v963=new boolean[6];for(int k963=0;k963<6;k963++)v963[k963]=(mask963&(1<<k963))!=0;
   boolean pass963=(Boolean)eligible963.invoke(null,v963[0],v963[1],v963[2],v963[3],v963[4],v963[5]);ok(pass963==(mask963==15),"fresh trusted locked enabled and idle only");}
  log("R963_AUTO_START_DEFAULT_TOGGLE_AND_64_GUARD_STATES_PASS");
  log("R959_METRIC_LIST_EXACT_MEMBERS_AND_READ_ONLY_PASS");
  Class<?> detail957=cl("VoiceLesson957");JSONObject invalid957=new JSONObject().put("spoken","Hang on a second.").put("lessons",new JSONArray().put(lesson957("unrelated invented phrase")));
  ok(((JSONArray)m(detail957,"valid",JSONObject.class).invoke(null,invalid957)).length()==0&&(Boolean)m(detail957,"missing",JSONObject.class).invoke(null,invalid957),"invalid source rejected; missing detail");
  for(String phrase:new String[]{"Could you hold this for a second?","Where'd the time go?","I wonder where I put my keys.","It turned into a mess.","They'll be here in a minute."})ok(!((List<?>)m(detail957,"forRecording",String.class,JSONArray.class).invoke(null,phrase,new JSONArray())).isEmpty(),"legacy useful phrase "+phrase);
  List<?> detailed957=(List<?>)m(detail957,"forRecording",String.class,JSONArray.class).invoke(null,"Hang on a second.",cards.getJSONObject(0).getJSONArray("lessons"));
  ok(!detailed957.isEmpty(),"actual detailed card conversion");Class<?> saved957=cl("VoiceSaved925"),lessonClass957=cl("VoiceLesson929$Lesson");Constructor<?> shelf957=saved957.getDeclaredConstructor(Context.class);shelf957.setAccessible(true);
  String shelfId957=(String)m(saved957,"saveLesson",lessonClass957).invoke(shelf957.newInstance(a),detailed957.get(0));ok(shelfId957.startsWith("lesson929:r957_"),"actual detail shelf save");
  log("R957_DETAIL_JOURNAL_SOURCE_VALIDATION_LEGACY_AND_SHELF_PASS");
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==0,"done not requeued");
  log("R933_FIXTURE_QUEUE_CLAIM_FAILURE_RETRY_ATOMIC_COMMIT_PASS");
  Class<?> passages=cl("VoicePassageSource");List<?> sources=(List<?>)m(passages,"load",Context.class,JSONArray.class).invoke(null,a,cards);
  ok(!sources.isEmpty(),"reader source available");log("R933_FIXTURE_READER_PROJECTION_PASS");
  // 25 ordered utterances -> 3 provider chunks, but exactly one recording passage.
  String name2="124_01234567-abcd.wav";File f2=new File(cap,name2);try(FileOutputStream o=new FileOutputStream(f2)){o.write(new byte[]{82,73,70,70,2,2,3,4});}
  String id2=(String)m(local,"recordingId",File.class).invoke(null,f2);JSONArray ps=new JSONArray();for(int i=0;i<25;i++)ps.put(new JSONObject().put("text","연습 문장 "+i).put("startMs",1000*i).put("endMs",1000*(i+1)).put("speaker","unknown"));
  m(local,"write",File.class,JSONObject.class).invoke(null,new File(dir,id2+".json"),new JSONObject().put("id",id2).put("source",name2).put("stage","review_required").put("parts",ps));
  ok(((Integer)m(inbox,"collectFull",Context.class).invoke(null,a))==1,"one recording registered");
  ok(state(inbox,a,id2).contains("내부 구간 저장 0/3"),"three internal requests");
  Set<String> failed=new HashSet<>();int n2=0;String completedId="";
  while((Boolean)m(inbox,"dispatch",Context.class,String.class,String.class).invoke(null,a,acct,"fixture-only")){
   JSONObject j=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(j!=null,"claim chunk");String ji=j.getString("id");m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,ji);
   if(n2++<2){m(study,"fail",Context.class,String.class,String.class).invoke(null,a,ji,"RESPONSE_UNKNOWN");failed.add(ji);}else{m(study,"stageResponse933",Context.class,String.class,String.class).invoke(null,a,ji,fixture(j.getString("text")));m(study,"recover",Context.class).invoke(null,a);completedId=ji;}
  }
  ok(n2==3&&state(inbox,a,id2).contains("내부 구간 저장 1/3"),"partial progress exact");ok(counts957(inbox,a).getInt("attention")==1&&counts957(inbox,a).getInt("done")==1,"three child requests counted as one recording");exact959(a,"attention",id2);
  String unrelated=(String)m(study,"enqueue",Context.class,String.class,String.class,String.class).invoke(null,a,acct,"fixture-only","별개 녹음");
  JSONObject uj=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(uj!=null&&unrelated.equals(uj.optString("id")),"unrelated claim");
  m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,unrelated);m(study,"fail",Context.class,String.class,String.class).invoke(null,a,unrelated,"RESPONSE_UNKNOWN");
  Set<?> selected=(Set<?>)m(inbox,"failedRecordingJobs935",Context.class,String.class).invoke(null,a,id2);ok(selected.equals(failed),"only this recording failure IDs");
  ok(((Integer)m(study,"retryRecording935",Context.class,String.class,Set.class).invoke(null,a,acct,selected))==2,"retry exactly two");
  for(int k=0;k<2;k++){JSONObject j=(JSONObject)m(study,"claim",Context.class,String.class).invoke(null,a,acct);ok(j!=null&&failed.contains(j.getString("id")),"no completed/unrelated claim");String ji=j.getString("id");m(study,"markSendStarted933",Context.class,String.class).invoke(null,a,ji);m(study,"stageResponse933",Context.class,String.class,String.class).invoke(null,a,ji,fixture(j.getString("text")));m(study,"recover",Context.class).invoke(null,a);}
  ok(m(study,"claim",Context.class,String.class).invoke(null,a,acct)==null,"no unrelated resend");
  ok(state(inbox,a,id2).equals("영어 학습자료 저장 완료"),"all chunk commits");ok(counts957(inbox,a).getInt("done")==2&&counts957(inbox,a).getInt("attention")==0,"two complete recordings, no unrelated job counted");log("R957_RECORDING_STAGE_COUNTERS_AND_CHUNK_DEDUP_PASS");
  cards=(JSONArray)m(study,"cards",Context.class).invoke(null,a);sources=(List<?>)m(passages,"load",Context.class,JSONArray.class).invoke(null,a,cards);
  int matches=0;for(Object src:sources){Field k=src.getClass().getDeclaredField("key");k.setAccessible(true);if(id2.equals(k.get(src))){matches++;Field p=src.getClass().getDeclaredField("parts");p.setAccessible(true);ok(((List<?>)p.get(src)).size()==25,"all 25 ordered utterances");}}
  ok(matches==1,"one recording one passage");
  log("R935_SCOPED_RETRY_AND_25_UTTERANCE_SINGLE_PASSAGE_PASS");
  StringBuilder longText=new StringBuilder();for(int i=0;i<240;i++)longText.append("긴 녹음 발화 ").append(i).append('\n');
  List<?> chunks=(List<?>)m(cl("VoiceQueueChunks"),"split",String.class).invoke(null,longText.toString());
  ok(chunks.size()==20&&String.join("\n",(List<String>)chunks).equals(longText.toString().trim()),"240 lines split losslessly");
  log("R935_LONG_TRANSCRIPT_240_LINES_LOSSLESS_SPLIT_PASS");
  Class<?> dialogue=cl("VoiceDialogue937");
  ArrayList<Object> groups=new ArrayList<>();float[] av=new float[32],bv=new float[32],amb=new float[32];av[0]=1;bv[1]=1;amb[0]=0.70710677f;amb[1]=0.70710677f;
  Method classify=m(dialogue,"classify",ArrayList.class,float[].class),lab=m(dialogue,"labels",ArrayList.class,int[].class);
  int[] assignment=new int[5];float[][] vv={av,bv,av,bv,amb};for(int i=0;i<5;i++)assignment[i]=(Integer)classify.invoke(null,groups,vv[i]);
  JSONArray labels=(JSONArray)lab.invoke(null,groups,assignment);
  ok(labels.optString(0).equals("화자 A")&&labels.optString(1).equals("화자 B")&&labels.optString(2).equals("화자 A")&&labels.optString(3).equals("화자 B")&&labels.optString(4).equals("화자 미확인"),"speaker candidate grouping with unknown");
  ArrayList<Object> solo=new ArrayList<>();int[] single={(Integer)classify.invoke(null,solo,av),(Integer)classify.invoke(null,solo,av)};ok(((JSONArray)lab.invoke(null,solo,single)).optString(0).equals("화자 미확인"),"no invented second speaker");
  ok(m(dialogue,"translation",JSONObject.class).invoke(null,card).equals("Hang on a second."),"reuses exact saved English card");
  log("R937_LOCAL_SPEAKER_CLUSTER_SYNTHETIC_VECTOR_AND_EXISTING_TRANSLATION_PASS"); 
  // New isolated automatic recovery checks. Preserve prior state and restore it before gallery tests.
  JSONObject backup953=(JSONObject)m(study,"load",Context.class).invoke(null,a);
  JSONObject empty953=new JSONObject().put("jobs",new JSONObject()).put("cards",new JSONArray());
  Method save953=m(study,"save",Context.class,JSONObject.class),load953=m(study,"load",Context.class),claim953=m(study,"claim",Context.class,String.class),fail953=m(study,"fail949",Context.class,String.class,String.class,String.class),gate953=m(study,"markSendStarted933",Context.class,String.class),reconcile953=m(study,"reconcile953",Context.class,String.class);
  Class<?> recovery953=cl("VoiceRecovery953");Method opt953=m(recovery953,"setOpted",Context.class,String.class,boolean.class);
  long epoch953=a.getSharedPreferences("myvoice_gpt_inbox_v1",0).getLong("since",0);
  Method enq953=m(study,"enqueue",Context.class,String.class,String.class,String.class,boolean.class,long.class,String.class);
  save953.invoke(null,a,empty953);
  String safe953=(String)enq953.invoke(null,a,acct,"fixture-only","안전한 복구 문장",true,epoch953,"full_transcript895");
  ok(safe953.equals(((JSONObject)claim953.invoke(null,a,acct)).optString("id")),"claim safe");
  fail953.invoke(null,a,safe953,"PLAN_SHARED_ENGINE_UNAVAILABLE","PREFLIGHT_ENGINE_INIT_TIMEOUT_UNLOCKED");
  JSONObject store953=(JSONObject)load953.invoke(null,a),job953=store953.getJSONObject("jobs").getJSONObject(safe953);
  ok("queued".equals(job953.optString("stage"))&&job953.optInt("safeFailures953")==1&&job953.optLong("due")>System.currentTimeMillis(),"safe pre-send queued with backoff");
  ok(claim953.invoke(null,a,acct)==null,"backoff enforced");
  job953.put("due",0);save953.invoke(null,a,store953);
  ok(safe953.equals(((JSONObject)claim953.invoke(null,a,acct)).optString("id")),"same safe job reclaimed");
  gate953.invoke(null,a,safe953);m(study,"stageResponse933",Context.class,String.class,String.class).invoke(null,a,safe953,fixture("안전한 복구 문장"));m(study,"recover",Context.class).invoke(null,a);
  ok((Boolean)m(study,"completed",Context.class,String.class).invoke(null,a,safe953),"successful recovery commits");
  reconcile953.invoke(null,a,acct);ok(claim953.invoke(null,a,acct)==null,"completed never replayed");
  log("R953_SAFE_PREFLIGHT_BACKOFF_AND_SAME_JOB_COMMIT_PASS");
  String amb953=(String)enq953.invoke(null,a,acct,"fixture-only","응답 미확인 문장",true,epoch953,"full_transcript895");
  claim953.invoke(null,a,acct);gate953.invoke(null,a,amb953);fail953.invoke(null,a,amb953,"PLAN_SHARED_ENGINE_UNAVAILABLE","AFTER_SEND_GATE_IO_ERROR_LOCKED");
  reconcile953.invoke(null,a,acct);ok(claim953.invoke(null,a,acct)==null,"post-send shared failure not silently replayed");
  ok((Boolean)opt953.invoke(null,a,acct,true),"test-only opt-in");
  reconcile953.invoke(null,a,acct);store953=(JSONObject)load953.invoke(null,a);job953=store953.getJSONObject("jobs").getJSONObject(amb953);
  ok("queued".equals(job953.optString("stage"))&&job953.optBoolean("replayUsed953")&&job953.optBoolean("replayPending953")&&job953.optLong("due")>System.currentTimeMillis(),"one replay reserved with delay");
  job953.put("due",0);save953.invoke(null,a,store953);ok(amb953.equals(((JSONObject)claim953.invoke(null,a,acct)).optString("id")),"same uncertain job reclaimed");
  gate953.invoke(null,a,amb953);fail953.invoke(null,a,amb953,"RESPONSE_UNKNOWN","AFTER_SEND_GATE_IO_ERROR_LOCKED");reconcile953.invoke(null,a,acct);
  ok(claim953.invoke(null,a,acct)==null,"second ambiguous failure held");
  log("R953_OPT_IN_ONE_AMBIGUOUS_REPLAY_ONLY_PASS");
  String legacy953=(String)enq953.invoke(null,a,acct,"fixture-only","기존 안전 실패",true,epoch953,"full_transcript895");
  store953=(JSONObject)load953.invoke(null,a);store953.getJSONObject("jobs").getJSONObject(legacy953).put("stage","blocked").put("error","PLAN_SHARED_ENGINE_UNAVAILABLE").put("sendStarted933",false);save953.invoke(null,a,store953);reconcile953.invoke(null,a,acct);
  store953=(JSONObject)load953.invoke(null,a);job953=store953.getJSONObject("jobs").getJSONObject(legacy953);ok("queued".equals(job953.optString("stage")),"legacy confirmed preflight migrated");
  for(int attempt953=1;attempt953<=7;attempt953++){store953=(JSONObject)load953.invoke(null,a);job953=store953.getJSONObject("jobs").getJSONObject(legacy953);job953.put("due",0);save953.invoke(null,a,store953);ok(legacy953.equals(((JSONObject)claim953.invoke(null,a,acct)).optString("id")),"claim bounded retry");fail953.invoke(null,a,legacy953,"PLAN_SHARED_ENGINE_UNAVAILABLE","PREFLIGHT_IO_ERROR_UNLOCKED");}
  reconcile953.invoke(null,a,acct);store953=(JSONObject)load953.invoke(null,a);ok("blocked".equals(store953.getJSONObject("jobs").getJSONObject(legacy953).optString("stage"))&&claim953.invoke(null,a,acct)==null,"safe cap holds");
  log("R953_LEGACY_RECOVERY_AND_SAFE_RETRY_CAP_PASS");
  String revoked953=(String)enq953.invoke(null,a,acct,"fixture-only","허용 철회 문장",true,epoch953,"full_transcript895");claim953.invoke(null,a,acct);gate953.invoke(null,a,revoked953);fail953.invoke(null,a,revoked953,"RESPONSE_UNKNOWN","AFTER_SEND_GATE_IO_ERROR_LOCKED");reconcile953.invoke(null,a,acct);
  store953=(JSONObject)load953.invoke(null,a);store953.getJSONObject("jobs").getJSONObject(revoked953).put("due",0);save953.invoke(null,a,store953);opt953.invoke(null,a,acct,false);
  ok(claim953.invoke(null,a,acct)==null,"revoked opt-in prevents queued replay");
  log("R953_REPLAY_OPT_OUT_BEFORE_SEND_PASS");
  save953.invoke(null,a,backup953);

  // R943 local media links: real MediaStore JPEG, actual candidate DEX, no network.
  Class<?> context=cl("VoiceContext943"),diag=cl("VoiceAi943Diag");
  ok(m(context,"keyFromId",Context.class,String.class).invoke(null,a,id2).equals(name2),"stable draft source key");
  long at=System.currentTimeMillis();String timed=at+"_01234567-abcd.wav";File timedFile=new File(cap,timed);try(FileOutputStream o=new FileOutputStream(timedFile)){o.write(new byte[32044]);}
  android.content.ContentValues cv=new android.content.ContentValues();cv.put("_display_name","MOA_R943_TEST_"+at+".jpg");cv.put("mime_type","image/jpeg");cv.put("relative_path","Pictures/MOA_fixture");cv.put("is_pending",1);cv.put("datetaken",at);
  android.net.Uri image=a.getContentResolver().insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,cv);ok(image!=null,"fixture image insert");
  try{
   android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(24,24,android.graphics.Bitmap.Config.ARGB_8888);
   try(OutputStream o=a.getContentResolver().openOutputStream(image)){ok(bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG,90,o),"fixture image bytes");}finally{bitmap.recycle();}
   android.content.ContentValues done=new android.content.ContentValues();done.put("is_pending",0);done.put("datetaken",at);a.getContentResolver().update(image,done,null,null);
   ok((Boolean)m(context,"readable",Context.class,android.net.Uri.class).invoke(null,a,image),"real image readable");
   String beforeCards=((JSONArray)m(study,"cards",Context.class).invoke(null,a)).toString();String beforeDraft=new String(java.nio.file.Files.readAllBytes(new File(dir,id2+".json").toPath()),java.nio.charset.StandardCharsets.UTF_8);
   Method add=m(context,"add",Context.class,String.class,android.net.Uri.class,int.class,int.class,long.class,long.class,String.class),ls=m(context,"list",Context.class,String.class);
   add.invoke(null,a,name2,image,-1,-1,-1L,-1L,"manual");add.invoke(null,a,name2,image,-1,-1,-1L,-1L,"manual");add.invoke(null,a,name2,image,7,0,7000L,8000L,"manual");
   JSONArray links=(JSONArray)ls.invoke(null,a,name2);ok(links.length()==2&&links.getJSONObject(1).getInt("part")==7&&links.getJSONObject(1).getLong("startMs")==7000L,"whole and exact occurrence links / dedup");
   m(context,"recorded",Context.class,String.class,String.class).invoke(null,a,timed,image.toString());JSONArray recall=(JSONArray)ls.invoke(null,a,timed);ok(recall.length()==1&&"recall".equals(recall.getJSONObject(0).getString("origin")),"recall association");
   try(android.database.Cursor dates=a.getContentResolver().query(image,new String[]{"datetaken","date_added"},null,null,null)){ok(dates!=null&&dates.moveToFirst(),"fixture indexed");log("R943_TEST_MEDIA_TIMESTAMPS captured="+(dates.isNull(0)?"missing":dates.getLong(0))+" added="+dates.getLong(1));}
   ArrayList<?> found=(ArrayList<?>)m(context,"suggestions",Context.class,String.class).invoke(null,a,timed);ok(!found.isEmpty(),"capture-time or explicitly approximate registration-time media suggestion");
   m(context,"unlink",Context.class,String.class,int.class).invoke(null,a,name2,0);ok(((JSONArray)ls.invoke(null,a,name2)).length()==1,"unlink selected reference only");
   ok((Boolean)m(context,"readable",Context.class,android.net.Uri.class).invoke(null,a,image),"original still readable");
   ok(beforeCards.equals(((JSONArray)m(study,"cards",Context.class).invoke(null,a)).toString())&&beforeDraft.equals(new String(java.nio.file.Files.readAllBytes(new File(dir,id2+".json").toPath()),java.nio.charset.StandardCharsets.UTF_8)),"study and draft bytes preserved");
   ok(m(study,"claim",Context.class,String.class).invoke(null,a,acct)==null,"link does not create AI request");
   log("R943_REAL_MEDIASTORE_LINK_DEDUP_PART_RECALL_SUGGEST_UNLINK_PRESERVES_CARD_PASS");
   // Actual R945 viewer: open the real fixture photo in a native MOA Dialog, not external ACTION_VIEW.
   Class<?> viewer=cl("VoiceContext945Viewer"),item=cl("VoiceContext945Viewer$Item");
   Constructor<?> ic=item.getDeclaredConstructor(android.net.Uri.class,String.class);ic.setAccessible(true);
   ArrayList<Object> vv945=new ArrayList<>();vv945.add(ic.newInstance(image,"fixture one"));vv945.add(ic.newInstance(image,"fixture two"));
   Constructor<?> ctor=viewer.getDeclaredConstructor(Activity.class,List.class,int.class);ctor.setAccessible(true);
   final Screen screen=a;final java.util.concurrent.atomic.AtomicReference<android.app.Dialog> holder=new java.util.concurrent.atomic.AtomicReference<>();
   final java.util.concurrent.atomic.AtomicReference<Throwable> uiError=new java.util.concurrent.atomic.AtomicReference<>();
   runOnMainSync(()->{try{android.app.Dialog d=(android.app.Dialog)ctor.newInstance(screen,vv945,0);holder.set(d);d.show();ok(d.isShowing(),"native photo dialog visible");}catch(Throwable t){uiError.set(t);}});if(uiError.get()!=null)throw new Exception(uiError.get());final android.app.Dialog dialog=holder.get();
   waitForIdleSync();android.os.SystemClock.sleep(700);
   Field ix=viewer.getDeclaredField("index");ix.setAccessible(true);Method move=m(viewer,"move",int.class);
   runOnMainSync(()->{try{move.invoke(dialog,1);ok(ix.getInt(dialog)==1,"native gallery navigation");move.invoke(dialog,1);ok(ix.getInt(dialog)==1,"bounded navigation");dialog.dismiss();ok(!dialog.isShowing(),"close returns to original activity");}catch(Throwable t){uiError.set(t);}});if(uiError.get()!=null)throw new Exception(uiError.get());
   ok(!screen.isFinishing(),"reader activity survives native viewer");log("R945_NATIVE_VIEWER_OPEN_NAVIGATE_CLOSE_PASS");
   // Real original native engine from classes6.dex plus R947 selection/activity.
   Class<?> galleryClass=cl("VoiceGallery947");String mediaId=(String)m(galleryClass,"mediaId",Context.class,android.net.Uri.class).invoke(null,a,image);ok(mediaId!=null,"canonical native media id");
   ArrayList<String> u947=new ArrayList<>();u947.add(image.toString());u947.add(image.toString());
   Intent gi=new Intent(screen,galleryClass).putStringArrayListExtra("uris",u947).putExtra("index",0).putExtra("key",timed).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
   Activity ga=startActivitySync(gi);waitForIdleSync();android.os.SystemClock.sleep(600);
   Field gf=galleryClass.getDeclaredField("gallery");gf.setAccessible(true);Object original=gf.get(ga);ok(original!=null&&original.getClass().getName().equals("com.juhyeon.familyjourney.MoaNativeGallery"),"actual original native engine");
   ok(!ga.isFinishing()&&Boolean.TRUE.equals(m(original.getClass(),"isOpen").invoke(original)),"actual native gallery opened");
   Field dock=galleryClass.getDeclaredField("dock");dock.setAccessible(true);android.widget.LinearLayout actualDock=(android.widget.LinearLayout)dock.get(ga);ok(actualDock!=null&&actualDock.isShown()&&actualDock.getChildCount()>=8,"native action capsule visible");
   Field sf=galleryClass.getDeclaredField("scrub");sf.setAccessible(true);Field choose=galleryClass.getDeclaredField("choose");choose.setAccessible(true);Field save=galleryClass.getDeclaredField("save");save.setAccessible(true);
   runOnMainSync(()->{try{m(galleryClass,"toggleFast").invoke(ga);ok(sf.get(ga)!=null,"original stage 44dp adapter mounted");m(galleryClass,"toggleFast").invoke(ga);((android.view.View)choose.get(ga)).performClick();((android.view.View)save.get(ga)).performClick();}catch(Throwable t){uiError.set(t);}});
   if(uiError.get()!=null)throw new Exception(uiError.get());android.os.SystemClock.sleep(900);ok(ga.isFinishing(),"gallery selection commits without returning to checkbox list");
   ok(((JSONArray)ls.invoke(null,a,timed)).length()==1,"same recording+media dedup after gallery selection");
   ok((Boolean)m(context,"readable",Context.class,android.net.Uri.class).invoke(null,a,image),"native gallery did not mutate original");
   log("R947_EXACT_NATIVE_ENGINE_CAPSULE_FAST_ADAPTER_SELECTION_PASS");
   // Original AI book hook with its real exact-eight-child contract and independent mic.
   final java.util.concurrent.atomic.AtomicReference<android.widget.FrameLayout> host949=new java.util.concurrent.atomic.AtomicReference<>();
   final java.util.concurrent.atomic.AtomicReference<android.widget.FrameLayout> deck949=new java.util.concurrent.atomic.AtomicReference<>();
   final java.util.concurrent.atomic.AtomicReference<android.widget.LinearLayout> row949=new java.util.concurrent.atomic.AtomicReference<>();
   runOnMainSync(()->{try{
    android.widget.FrameLayout host=new android.widget.FrameLayout(screen);host949.set(host);
    android.widget.FrameLayout deck=new android.widget.FrameLayout(screen);deck.setTag("moa.gallery.action.deck.r443");deck949.set(deck);
    android.widget.LinearLayout capsule949=new android.widget.LinearLayout(screen);row949.set(capsule949);capsule949.setOrientation(0);
    for(int i=0;i<8;i++){android.widget.LinearLayout child=new android.widget.LinearLayout(screen);child.setTag("prior949-"+i);capsule949.addView(child,new android.widget.LinearLayout.LayoutParams(0,84,1f));}
    deck.addView(capsule949,new android.widget.FrameLayout.LayoutParams(-1,84,android.view.Gravity.TOP));host.addView(deck,new android.widget.FrameLayout.LayoutParams(-1,120,android.view.Gravity.TOP));screen.setContentView(host);
   }catch(Throwable t){uiError.set(t);}});if(uiError.get()!=null)throw new Exception(uiError.get());waitForIdleSync();
   runOnMainSync(()->{try{
    android.widget.LinearLayout capsule949=row949.get();android.widget.FrameLayout deck=deck949.get();
    ok(capsule949.getWidth()>0&&capsule949.getHeight()>0,"capsule laid out");
    Class<?> slotClass=cl("VoiceDiary945Hook$Slot949");Constructor<?> slotCtor=slotClass.getDeclaredConstructor(Activity.class,android.widget.LinearLayout.class,Runnable.class);slotCtor.setAccessible(true);
    Object slot=slotCtor.newInstance(screen,capsule949,(Runnable)()->{});ok(capsule949.getChildCount()==8,"mic preserves exact eight-child contract");
    Field micField=slotClass.getDeclaredField("mic");micField.setAccessible(true);android.view.View mic=(android.view.View)micField.get(slot);
    ok(mic.getParent()==host949.get()&&deck.getChildCount()==1&&capsule949.getPaddingRight()>0,"outer-host mic preserves one-child deck and eight-child capsule");
    Class<?> bookClass=Class.forName("com.juhyeon.familyjournea.ai.MoaGalleryStudy769");Constructor<?> bc=bookClass.getDeclaredConstructor(Activity.class,android.webkit.WebView.class);bc.setAccessible(true);
    android.webkit.WebView web=new android.webkit.WebView(screen);Object book=bc.newInstance(screen,web);Field hostField=bookClass.getDeclaredField("host");hostField.setAccessible(true);hostField.set(book,host949.get());
    m(bookClass,"attachOriginal853").invoke(book);
    android.view.View actualBook=capsule949.findViewWithTag("moa.gallery.study.r773");ok(actualBook!=null&&actualBook.getParent()==capsule949&&capsule949.getChildCount()==9,"prior949 AI book glyph attaches with mic slot active");
    m(slotClass,"sync").invoke(slot);int count949=capsule949.getChildCount();android.view.View[] prior949=new android.view.View[count949];for(int i=0;i<count949;i++)prior949[i]=capsule949.getChildAt(i);
    for(android.view.View v:prior949){android.view.ViewGroup.LayoutParams lp=v.getLayoutParams();capsule949.removeView(v);capsule949.addView(v,lp);}
    m(slotClass,"sync").invoke(slot);ok(capsule949.getChildCount()==9&&capsule949.findViewWithTag("moa.gallery.study.r773")==actualBook&&mic.getParent()==host949.get()&&deck.getChildCount()==1,"book and independent mic survive reorder");
    m(slotClass,"close").invoke(slot);ok(mic.getParent()==null&&capsule949.getChildCount()==9&&capsule949.getPaddingRight()==0,"cleanup restores padding and retains book");
    web.destroy();log("R951_ORIGINAL_BOOK_ONE_CHILD_DECK_EIGHT_CHILD_ROW_AND_MIC_SLOT_PASS");
   }catch(Throwable t){uiError.set(t);}});if(uiError.get()!=null)throw new Exception(uiError.get());
  final Screen readerScreen=a;final java.util.concurrent.atomic.AtomicReference<Throwable> readerError=new java.util.concurrent.atomic.AtomicReference<>();
  runOnMainSync(()->{try{
   Class<?> panel=cl("VoiceReadingPanel"),passage=cl("VoicePassageSource$Passage"),sp=cl("VoiceReadingPanel$Speak"),sel=cl("VoiceReadingPanel$Select");
   Constructor<?> pc=panel.getDeclaredConstructor(Activity.class,android.widget.LinearLayout.class,sp,sel);pc.setAccessible(true);
   Object speak=Proxy.newProxyInstance(sp.getClassLoader(),new Class[]{sp},(o,method,args)->method.getReturnType()==boolean.class?false:method.getReturnType()==String.class?"":null);
   Object select=Proxy.newProxyInstance(sel.getClassLoader(),new Class[]{sel},(o,method,args)->null);
   android.widget.LinearLayout root=new android.widget.LinearLayout(readerScreen);Object reader=pc.newInstance(readerScreen,root,speak,select);
   Constructor<?> sc=passage.getDeclaredConstructor(String.class,String.class,String.class,String.class,String.class,ArrayList.class,int.class);sc.setAccessible(true);
   Object one=sc.newInstance("one","짧은 제목","Short title","one","detail",new ArrayList<>(),1);
   Object two=sc.newInstance("two","길고 긴 제목을 여러 줄로 보여 주는 합성 시험 제목","An intentionally long title that wraps over several lines on a narrow display","two","detail",new ArrayList<>(),1);
   Method pane=m(panel,"pagePane",passage,android.view.View.class,boolean.class);
   int[] widths={320,412,800};float density=readerScreen.getResources().getDisplayMetrics().density;
   for(int width:widths){
    int w=Math.round(width*density),h=Math.round(640*density),expected=-1;
    for(Object source:new Object[]{one,two})for(boolean interactive:new boolean[]{false,true}){
     android.widget.ScrollView body=new android.widget.ScrollView(readerScreen);body.addView(new android.widget.TextView(readerScreen));
     android.widget.LinearLayout p=(android.widget.LinearLayout)pane.invoke(reader,source,body,interactive);
     p.measure(android.view.View.MeasureSpec.makeMeasureSpec(w,android.view.View.MeasureSpec.EXACTLY),android.view.View.MeasureSpec.makeMeasureSpec(h,android.view.View.MeasureSpec.EXACTLY));p.layout(0,0,w,h);
     ok(p.getChildCount()==3,"same title shortcuts body tree");
     android.widget.LinearLayout row955=(android.widget.LinearLayout)p.getChildAt(1);
     ok(row955.getChildCount()==2&&"표현·문법".contentEquals(((android.widget.Button)row955.getChildAt(0)).getText())&&"내 학습 보관함".contentEquals(((android.widget.Button)row955.getChildAt(1)).getText()),"both shortcuts present");
     for(int k=0;k<2;k++)ok(row955.getChildAt(k).isClickable()==interactive,"preview cannot invoke active recording action");
     if(expected<0)expected=body.getTop();ok(body.getTop()==expected,"identical body top across title and swipe state");ok(body.getHeight()>0,"body visible");
    }
   }
   log("R955_READER_PREVIEW_ACTIVE_HEADER_SHORTCUT_BODY_GEOMETRY_PASS");
  }catch(Throwable t){readerError.set(t);}});if(readerError.get()!=null)throw new Exception(readerError.get());

   Class<?> controls=cl("QuickRecord943Controls"),access=cl("QuickRecord941Access");
   // Dynamic shortcut registration does not change normal launcher and needs no additional APK.
   boolean[] published={false};runOnMainSync(()->{try{published[0]=(Boolean)m(access,"publish945",Activity.class).invoke(null,screen);}catch(Throwable t){uiError.set(t);}});
   if(uiError.get()!=null)throw new Exception(uiError.get());ok(published[0],"publish dynamic shortcut");
   android.content.pm.ShortcutManager sm=a.getSystemService(android.content.pm.ShortcutManager.class);boolean foundShortcut=false;for(android.content.pm.ShortcutInfo si:sm.getDynamicShortcuts()){if("moa_myvoice_quick941".equals(si.getId()))foundShortcut=true;}
   ok(foundShortcut,"registered MOA shortcut");log("R945_DYNAMIC_SHORTCUT_REGISTERED_PASS");
   // Notification restore action in the actual candidate class, with explicit fixture opt-in.
   a.getSharedPreferences("myvoice_quick943",0).edit().putBoolean("idle",true).putBoolean("restore945",true).commit();
   Method refresh=m(controls,"refresh",Context.class);refresh.invoke(null,a);
   android.app.NotificationManager nm=a.getSystemService(android.app.NotificationManager.class);android.app.Notification nfy=null;for(int attempt=0;attempt<30&&nfy==null;attempt++){for(android.service.notification.StatusBarNotification n:nm.getActiveNotifications())if(n.getId()==9431)nfy=n.getNotification();if(nfy==null)android.os.SystemClock.sleep(100);}
   ok(nfy!=null&&nfy.deleteIntent!=null,"idle notification and restoration intent");android.app.PendingIntent restore=nfy.deleteIntent;nm.cancel(9431);restore.send();android.os.SystemClock.sleep(700);boolean back=false;for(android.service.notification.StatusBarNotification n:nm.getActiveNotifications())if(n.getId()==9431)back=true;ok(back,"notification restored via explicit intent");
   a.getSharedPreferences("myvoice_quick943",0).edit().putBoolean("idle",false).putBoolean("restore945",false).commit();refresh.invoke(null,a);restore.send();android.os.SystemClock.sleep(300);for(android.service.notification.StatusBarNotification n:nm.getActiveNotifications())ok(n.getId()!=9431,"notification opt out honored");log("R945_NOTIFICATION_RESTORE_AND_OPT_OUT_PASS");

  }finally{a.getContentResolver().delete(image,null,null);}
  ok("SOCKET_TIMEOUT".equals(m(diag,"classify",Throwable.class).invoke(null,new java.io.IOException("private example",new java.net.SocketTimeoutException("private example")))),"fixed safe timeout code");
  ok("UNCLASSIFIED".equals(m(diag,"classify",Throwable.class).invoke(null,new Exception("secret fixture text"))),"no raw message");
  log("R943_SANITIZED_DIAGNOSTIC_PASS");
  result.putString("stream","\n"+String.join("\n",report)+"\nR933_RUNTIME_PASS (local synthetic response; no real ChatGPT call)\n");finish(-1,result);
 }catch(Throwable t){result.putString("stream","\n"+String.join("\n",report)+"\nR933_RUNTIME_FAIL "+android.util.Log.getStackTraceString(t));finish(0,result);}finally{if(a!=null)a.finish();}}
}
