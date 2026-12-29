package com.juhyeon.familyjournea.myvoice;
import android.content.*;
import java.io.*;
import java.util.*;
import org.json.*;
/** Queue references stay local until explicit review and a verified official plan grant. */
final class HostGptInbox {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("myvoice_gpt_inbox_v1",0);}
 static boolean automatic(Context c){return prefs(c).getBoolean("automatic",false);}
 static void configure(Context c,boolean on)throws Exception{
  SharedPreferences.Editor e=prefs(c).edit().putBoolean("automatic",on);
  if(on&&!automatic(c))e.putLong("since",System.currentTimeMillis());
  HostPlan.require(e.commit(),"INBOX_SETTINGS");
 }
 static final String FULL_PROFILE="full_transcript895";
 static boolean fullConsent(Context c){return prefs(c).getBoolean("full_transcript_consent895",false);}
 static boolean full(Context c){return automatic(c)&&fullConsent(c);}
 static void enableFull(Context c)throws Exception{
  long epoch=System.currentTimeMillis();HostPlan.require(prefs(c).edit().putBoolean("automatic",true).putBoolean("full_transcript_consent895",true).putLong("since",epoch).commit(),"INBOX_SETTINGS");
 }
 static String fullKey(String source)throws Exception{return HostStudy.hash("full895\n"+source);}
 static boolean authorized(Context c,JSONObject row){
  if(!row.optBoolean("auto"))return true; if(FULL_PROFILE.equals(row.optString("profile")))return full(c)&&row.optLong("epoch")>0&&row.optLong("epoch")==prefs(c).getLong("since",0);
  try{return GptConsentGate.permits(automatic(c),prefs(c).getLong("since",0),row.optLong("epoch"),HostOwnerVoice.currentRevision(c),row.optString("profile"));}catch(Exception e){return false;}
 }
 static File file(Context c){return new File(c.getNoBackupFilesDir(),"myvoice_gpt_inbox_v1.json");}
 static JSONObject load(Context c)throws Exception{
  android.util.AtomicFile f=new android.util.AtomicFile(file(c));
  if(f.getBaseFile().exists()||new File(f.getBaseFile()+".bak").exists())return new JSONObject(HostPlan.read(f.openRead(),2000000));
  return new JSONObject();
 }
 static synchronized void collect(Context c)throws Exception{
  if(!automatic(c))return;if(full(c)){collectFull(c);return;}
  long since=prefs(c).getLong("since",Long.MAX_VALUE);JSONObject jobs=load(c),trash=HostStudy.excludedStudy967(c);boolean changed=false;
  for(File f:HostLocalJob.drafts(c)){
   JSONObject row=HostLocalJob.read(f);String id=row.optString("id");
   if(!id.matches("[a-f0-9]{64}")||trash.has("recording:"+id)||jobs.has(id)||jobs.length()>=10000)continue;
   // Use actual source recording time rather than the later analysis completion time.
   File source=null;
   for(File r:HostLocalJob.recordings(c))if(r.getName().equals(row.optString("source"))&&r.lastModified()>=since){if(HostLocalJob.hash(r).equals(id)){source=r;break;}}
   if(source==null||HostLocalJob.candidateDraft(c,f).trim().isEmpty())continue;
   JSONObject entry=new JSONObject().put("created",System.currentTimeMillis()).put("stage","review_required");
   // Only a recording explicitly declared solo and approved for external text transfer at start
   // can bypass individual review. Unknown segments or stale profile force local review.
   File mark=new File(source.getParentFile(),source.getName()+".gptsolo");
   if(source.getParentFile().getName().equals("myvoice_capture")&&mark.isFile()){
    String epoch=HostPlan.read(new FileInputStream(mark),64);
    String rev=HostOwnerVoice.currentRevision(c);JSONArray parts=row.optJSONArray("parts");
    boolean safe=epoch.equals(Long.toString(since))&&!rev.isEmpty()&&parts!=null&&parts.length()>0;
    if(safe)for(int k=0;k<parts.length();k++){JSONObject part=parts.getJSONObject(k);if(!"self_candidate".equals(part.optString("speaker"))||!rev.equals(part.optString("ownerProfileRevision"))){safe=false;break;}}
    String text=HostLocalJob.candidateDraft(c,f).trim();
    if(safe&&text.length()<=12000&&HostStudy.lines(text).size()<=100)entry.put("stage","ready").put("text",text).put("auto",true).put("epoch",since).put("profile",rev);
   }
   jobs.put(id,entry);changed=true;
  }
  if(changed&&automatic(c))HostLocalJob.write(file(c),jobs);
 }
 static synchronized int collectFull(Context c)throws Exception{
  if(!full(c))return 0;long epoch=prefs(c).getLong("since",0);int n=0;JSONObject rows=load(c),trash=HostStudy.excludedStudy967(c);
  for(File f:HostLocalJob.drafts(c)){
   String id=HostLocalJob.read(f).optString("id");if(!id.matches("[a-f0-9]{64}")||trash.has("recording:"+id))continue;
   String text=HostLocalJob.draft(f).trim();if(text.isEmpty())continue;String key=fullKey(id);JSONObject prior=rows.optJSONObject(key);
   if(prior!=null){if(completedSource(c,rows,prior))continue;if(prior.optLong("epoch")==epoch)continue;}
   List<String> chunks=VoiceQueueChunks.split(text);if(chunks.isEmpty()||rows.length()+chunks.size()+1>10000)continue;
   JSONArray children=new JSONArray();for(int k=0;k<chunks.size();k++){
    String ck=HostStudy.hash("full895-chunk\n"+id+"\n"+k+"\n"+chunks.get(k));children.put(ck);
    JSONObject old=rows.optJSONObject(ck);if(old!=null&&"approved".equals(old.optString("stage"))&&HostStudy.completed(c,old.optString("job")))continue;
    if(old!=null&&"approved".equals(old.optString("stage"))&&old.optLong("epoch")==epoch)continue;
    rows.put(ck,new JSONObject().put("stage","ready").put("created",System.currentTimeMillis()).put("text",chunks.get(k)).put("auto",true).put("epoch",epoch).put("profile",FULL_PROFILE).put("parent",key));
   }
   rows.put(key,new JSONObject().put("stage","batch").put("created",System.currentTimeMillis()).put("epoch",epoch).put("children",children));n++;
  }
  if(n>0&&full(c)&&epoch==prefs(c).getLong("since",0))HostLocalJob.write(file(c),rows);return n;
 }
 static synchronized int registerHistorical(Context c)throws Exception{
 if(full(c))return collectFull(c);JSONObject rows=load(c),trash=HostStudy.excludedStudy967(c);int added=0;for(File f:HostLocalJob.drafts(c)){String id=HostLocalJob.read(f).optString("id");if(!id.matches("[a-f0-9]{64}")||trash.has("recording:"+id)||rows.has(id)||rows.length()>=10000||HostLocalJob.candidateDraft(c,f).trim().isEmpty())continue;rows.put(id,new JSONObject().put("created",System.currentTimeMillis()).put("stage","review_required"));added++;}if(added>0)HostLocalJob.write(file(c),rows);return added;
 }
 static boolean historyEnabled(Context c){return prefs(c).getBoolean("history_review_optin893",false);}
 static void enableHistory(Context c)throws Exception{HostPlan.require(prefs(c).edit().putBoolean("history_review_optin893",true).commit(),"INBOX_SETTINGS");}
 static boolean completedSource(Context c,JSONObject rows,JSONObject row)throws Exception{
  if(row==null)return false;
  if("approved".equals(row.optString("stage")))return HostStudy.completed(c,row.optString("job"));
  if(!"batch".equals(row.optString("stage")))return false;
  JSONArray children=row.optJSONArray("children");if(children==null||children.length()==0)return false;
  for(int k=0;k<children.length();k++){JSONObject child=rows.optJSONObject(children.getString(k));if(child==null||!"approved".equals(child.optString("stage"))||!HostStudy.completed(c,child.optString("job")))return false;}return true;
 }
 /** Count distinct saved recordings, not child requests. */
 static synchronized JSONObject pipelineRows959(Context c)throws Exception{
  JSONObject rows=load(c),jobs=HostStudy.load(c).getJSONObject("jobs"),trash=HostStudy.excludedStudy967(c);Set<String> seen=new HashSet<>();JSONArray waiting=new JSONArray(),active=new JSONArray(),attention=new JSONArray(),done=new JSONArray(),detail=new JSONArray();boolean consent=fullConsent(c),ready=full(c)&&HostAiJob.automaticAllowed(c);
  for(File f:HostLocalJob.recordings(c)){String id=HostLocalJob.recordingId(f);if(!seen.add(id)||trash.has("recording:"+id))continue;File draft=new File(HostLocalJob.dir(c),id+".json");if(!draft.isFile()||HostLocalJob.draft(draft).trim().isEmpty())continue;
   JSONObject row=rows.optJSONObject(fullKey(id));if(row==null&&!consent)row=rows.optJSONObject(id);ArrayList<JSONObject> entries=new ArrayList<>();
   if(row!=null){JSONArray children=row.optJSONArray("children");if(children==null)entries.add(row);else for(int i=0;i<children.length();i++){JSONObject x=rows.optJSONObject(children.optString(i));if(x!=null)entries.add(x);}}
   boolean complete=!entries.isEmpty(),busy=false,blocked=false,missing=false;JSONArray expected=row==null?null:row.optJSONArray("children");if(expected!=null&&entries.size()!=expected.length())complete=false;
   for(JSONObject x:entries){JSONObject j=jobs.optJSONObject(x.optString("job"));String stage=j==null?"":j.optString("stage");complete&="approved".equals(x.optString("stage"))&&"done".equals(stage);busy|="sending".equals(stage)||"response_ready".equals(stage);blocked|="blocked".equals(stage)||"uncertain".equals(stage);missing|=j!=null&&j.optBoolean("lessonMissing957");}
   JSONObject item=new JSONObject().put("id",id).put("time",f.lastModified()).put("file",f.getName());if(complete){done.put(item);if(missing)detail.put(item);}else if(blocked)attention.put(item);else if(busy)active.put(item);else if(ready)waiting.put(item);else attention.put(item);
  }
  return new JSONObject().put("waiting",waiting).put("active",active).put("attention",attention).put("done",done).put("detail",detail);
 }
 static synchronized JSONObject pipelineCounts957(Context c)throws Exception{JSONObject rows=pipelineRows959(c),counts=new JSONObject();for(String k:new String[]{"waiting","active","attention","done","detail"})counts.put(k,rows.getJSONArray(k).length());return counts;}
 private static boolean detailMissing957(Context c,JSONObject rows,JSONObject row)throws Exception{
  if(row==null)return false;JSONObject jobs=HostStudy.load(c).getJSONObject("jobs");JSONArray children=row.optJSONArray("children");if(children==null){JSONObject j=jobs.optJSONObject(row.optString("job"));return j!=null&&j.optBoolean("lessonMissing957");}
  for(int i=0;i<children.length();i++){JSONObject child=rows.optJSONObject(children.optString(i));JSONObject j=child==null?null:jobs.optJSONObject(child.optString("job"));if(j!=null&&j.optBoolean("lessonMissing957"))return true;}return false;
 }
 /** Read-only recording-specific status: no text, account identifiers or secrets. */
 static synchronized String pipelineState931(Context c,String id)throws Exception{
  if(id==null||!id.matches("[a-f0-9]{64}"))return "최근 녹음 없음";
  File draft=new File(HostLocalJob.dir(c),id+".json");if(!draft.isFile())return HostLocalJob.pendingStatus1017(c,id);
  if(HostLocalJob.draft(draft).trim().isEmpty())return "전사 완료 · 인식된 발화 없음";
  JSONObject rows=load(c),row=rows.optJSONObject(fullKey(id));if(row==null&&!fullConsent(c))row=rows.optJSONObject(id);
  if(completedSource(c,rows,row))return detailMissing957(c,rows,row)?"영어 본문 저장 완료 · 표현·문법 보완 필요":"영어 학습자료 저장 완료";
  if(!full(c))return "전사 완료 · ChatGPT 전체 자동 학습 OFF / 동의 필요";
  if(!HostAiJob.automaticAllowed(c))return "전사 완료 · ChatGPT 계정/사용량 설정/연결 시험 확인 필요";
  if(row==null)return "전사 완료 · 자동 등록 대기";
  JSONArray children=row.optJSONArray("children");ArrayList<JSONObject> entries=new ArrayList<>();
  if(children!=null){for(int i=0;i<children.length();i++){JSONObject child=rows.optJSONObject(children.optString(i));if(child!=null)entries.add(child);}}else entries.add(row);
  JSONObject jobs=HostStudy.load(c).getJSONObject("jobs");int done=0,waiting=0,sending=0,blocked=0,received=0,retry953=0;String reason="",detail949="",repair1007="";
  for(JSONObject item:entries){JSONObject j=jobs.optJSONObject(item.optString("job"));if(j==null){waiting++;continue;}
   String stage=j.optString("stage");repair1007+=VoiceRepair1007.progress(j);if("done".equals(stage))done++;else if("sending".equals(stage))sending++;else if("response_ready".equals(stage))received++;else if("blocked".equals(stage)||"uncertain".equals(stage)){blocked++;String e=j.optString("error");if(e.matches("[A-Z0-9_]{1,80}")){reason=e;String dg=j.optString("diagnostic949");detail949=dg.matches("[A-Z0-9_]{1,140}")?dg:"";}}else{waiting++;if("queued".equals(stage)&&(j.has("safeFailures953")||j.optBoolean("replayPending953")))retry953++;}}
  String counts=" · 녹음 1개 · 내부 구간 저장 "+done+"/"+entries.size()+repair1007;
  if(blocked>0)return "ChatGPT 요청 확인 필요 "+blocked+"건"+counts+(reason.isEmpty()?"":" · "+reason)+("RESPONSE_UNKNOWN".equals(reason)?" · "+(detail949.isEmpty()?"응답 미확인(상세 기록 없음)":detail949.replace("AFTER_SEND_GATE_","전송 후 · ").replace("PREFLIGHT_","전송 전 · ").replace("_UNLOCKED"," · 잠금 해제 상태").replace("_LOCKED"," · 잠금 상태"))+" · 확인 없이 재전송하지 않음":VoiceRetry1021.validationError(reason)&&!detail949.isEmpty()?" · "+detail949:"");
  if(received>0)return "영어 결과 수신 · 자동 저장 재처리 중"+counts;
  if(sending>0)return "ChatGPT 학습자료 생성 중"+counts;
  if(retry953>0)return "일시적 오류 · 자동 복구 대기 "+retry953+"건"+counts;return "ChatGPT 자동 생성 대기 "+waiting+"건"+counts;
 }
 static synchronized String recordingState(Context c,String id)throws Exception{
  JSONObject rows=load(c),r=rows.optJSONObject(fullKey(id));if(r==null&&!fullConsent(c))r=rows.optJSONObject(id);if(completedSource(c,rows,r))return "학습자료 저장 완료";
  if(r!=null){String s=r.optString("stage");if("ready".equals(s))return "전송 대기";if("batch".equals(s)){JSONArray children=r.optJSONArray("children");if(children!=null)for(int k=0;k<children.length();k++){JSONObject child=rows.optJSONObject(children.getString(k));if(child!=null&&"approved".equals(child.optString("stage"))&&HostStudy.failed(c,child.optString("job")))return "일부 요청 확인 필요";}return "분할 요청 진행";}
   if("approved".equals(s))return HostStudy.failed(c,r.optString("job"))?"요청 확인 필요":"요청 등록"; }
  File f=new File(HostLocalJob.dir(c),id+".json");if(!f.isFile())return "미전사";return HostLocalJob.draft(f).trim().isEmpty()?"발화 없음":"전사 완료 · 생성 가능";
 }
 static synchronized String recordingProgress(Context c)throws Exception{
 JSONObject rows=load(c);Set<String> ids=new HashSet<>();int total=0,done=0,registered=0,review=0,notAnalyzed=0,noCandidate=0;
 for(File f:HostLocalJob.recordings(c)){String id=HostLocalJob.recordingId(f);if(!ids.add(id))continue;total++;JSONObject row=rows.optJSONObject(fullKey(id));if(row==null&&!fullConsent(c))row=rows.optJSONObject(id);File draft=new File(HostLocalJob.dir(c),id+".json");
 if(completedSource(c,rows,row))done++;
 else if(row!=null&&("batch".equals(row.optString("stage"))||"ready".equals(row.optString("stage"))||"approved".equals(row.optString("stage"))&&!HostStudy.needsOwnerReview(c,row.optString("job"))))registered++;
 else if(!draft.isFile())notAnalyzed++;else if(HostLocalJob.draft(draft).trim().isEmpty())noCandidate++;else review++;}
 return "전체 녹음 "+total+" · AI 저장 완료 "+done+" · 남음 "+(total-done)+"\n등록/처리 "+registered+" · 발화 검토 "+review+" · 미전사 "+notAnalyzed+" · 발화 없음 "+noCandidate;
 }
 static synchronized String[] pending(Context c)throws Exception{
  JSONObject jobs=load(c),trash=HostStudy.excludedStudy967(c);Set<String> excluded=excludedRows965(jobs,trash);ArrayList<String> ids=new ArrayList<>();
  for(Iterator<String> it=jobs.keys();it.hasNext();){String id=it.next();JSONObject row=jobs.getJSONObject(id);if(!excluded.contains(id)&&!trash.has("recording:"+id)&&id.matches("[a-f0-9]{64}")&&new File(HostLocalJob.dir(c),id+".json").isFile()&&("review_required".equals(row.optString("stage"))||("approved".equals(row.optString("stage"))&&HostStudy.needsOwnerReview(c,row.optString("job")))))ids.add(id);}
  Collections.sort(ids,(a,b)->Long.compare(jobs.optJSONObject(b).optLong("created"),jobs.optJSONObject(a).optLong("created")));
  return ids.toArray(new String[0]);
 }
 static File draft(Context c,String id)throws Exception{HostPlan.require(id.matches("[a-f0-9]{64}"),"INBOX_ID");File f=new File(HostLocalJob.dir(c),id+".json");HostPlan.require(f.isFile(),"DRAFT_MISSING");return f;}
 static synchronized void approveSelectedFull(Context c,String id,String text)throws Exception{if(id!=null&&id.matches("[a-f0-9]{64}"))approveText(c,fullKey(id),text);else approveText(c,id,text);}
 static synchronized void approveText(Context c,String id,String text)throws Exception{
  text=text.trim();HostPlan.require(!text.isEmpty()&&text.length()<=500000,"TEXT_LIMIT");
  JSONObject rows=load(c);String k=id!=null&&id.matches("[a-f0-9]{64}")?id:HostStudy.hash("manual\n"+text);
  JSONObject excluded=HostStudy.excludedStudy967(c);HostPlan.require(!excluded.has("recording:"+k)&&!excludedRows965(rows,excluded).contains(k),"STUDY_REMOVED");JSONObject prev=rows.optJSONObject(k);
  if(prev!=null&&("batch".equals(prev.optString("stage"))||completedSource(c,rows,prev)))return;
  if(prev!=null&&"approved".equals(prev.optString("stage"))){String job=prev.optString("job");String account=new HostPlan(c).readyAccount();if(!account.isEmpty()&&HostStudy.belongs(c,job,account)&&!HostStudy.needsOwnerReview(c,job))return;}
  HostPlan.require(rows.has(k)||rows.length()<10000,"INBOX_LIMIT");
  List<String> chunks=VoiceQueueChunks.split(text);
  if(chunks.size()==1){rows.put(k,new JSONObject().put("stage","ready").put("created",System.currentTimeMillis()).put("text",chunks.get(0)).put("auto",false));}
  else{
   HostPlan.require(rows.length()+chunks.size()+1<=10000,"INBOX_LIMIT");JSONArray children=new JSONArray();
   for(int n=0;n<chunks.size();n++){String ck=HostStudy.hash("voice-batch893\n"+k+"\n"+n+"\n"+chunks.get(n));children.put(ck);if(!rows.has(ck))rows.put(ck,new JSONObject().put("stage","ready").put("created",System.currentTimeMillis()).put("text",chunks.get(n)).put("auto",false).put("parent",k));}
   rows.put(k,new JSONObject().put("stage","batch").put("created",System.currentTimeMillis()).put("children",children));
  }
  HostLocalJob.write(file(c),rows);
 }
 static synchronized Set<String> failedRecordingJobs935(Context c,String id)throws Exception{
  Set<String> out=new LinkedHashSet<>();if(id==null||!id.matches("[a-f0-9]{64}"))return out;
  JSONObject rows=load(c),r=rows.optJSONObject(fullKey(id));if(r==null)r=rows.optJSONObject(id);if(r==null)return out;
  JSONArray children=r.optJSONArray("children");if(children==null){String j=r.optString("job");if(HostStudy.failed(c,j))out.add(j);}else for(int i=0;i<children.length();i++){JSONObject child=rows.optJSONObject(children.optString(i));if(child!=null){String j=child.optString("job");if(HostStudy.failed(c,j))out.add(j);}}
  return out;
 }

 // Read-only mapping of trashed recording keys to inbox entries. A shared or unknown owner must not be suppressed.
 static Set<String> excludedRows965(JSONObject rows,JSONObject trash)throws Exception{
  Set<String> excluded=new HashSet<>();
  for(Iterator<String> it=trash.keys();it.hasNext();){String k=it.next();if(!k.matches("recording:[a-f0-9]{64}"))continue;String id=k.substring(10);for(String rk:new String[]{id,fullKey(id)}){JSONObject row=rows.optJSONObject(rk);if(row==null)continue;excluded.add(rk);JSONArray children=row.optJSONArray("children");if(children!=null)for(int i=0;i<children.length();i++)excluded.add(children.getString(i));}}
  // Child references from any non-trashed parent remain live.
  for(Iterator<String> it=rows.keys();it.hasNext();){String k=it.next();if(excluded.contains(k))continue;JSONArray ch=rows.getJSONObject(k).optJSONArray("children");if(ch!=null)for(int i=0;i<ch.length();i++)excluded.remove(ch.getString(i));}
  return excluded;
 }
 static Set<String> suppressedJobs965(Context c,JSONObject trash)throws Exception{
  JSONObject rows=load(c);Set<String> excluded=excludedRows965(rows,trash),hidden=new HashSet<>(),live=new HashSet<>();
  for(Iterator<String> it=rows.keys();it.hasNext();){String k=it.next(),job=rows.getJSONObject(k).optString("job");if(job.isEmpty())continue;(excluded.contains(k)?hidden:live).add(job);}hidden.removeAll(live);return hidden;
 }
 static synchronized boolean hasReady(Context c)throws Exception{JSONObject rows=load(c);Set<String> excluded=excludedRows965(rows,HostStudy.excludedStudy967(c));for(Iterator<String> it=rows.keys();it.hasNext();){String k=it.next();if(!excluded.contains(k)&&"ready".equals(rows.getJSONObject(k).optString("stage")))return true;}return false;}
 static synchronized boolean dispatch(Context c,String account,String model)throws Exception{
  JSONObject rows=load(c);Set<String> excluded=excludedRows965(rows,HostStudy.excludedStudy967(c));for(Iterator<String> it=rows.keys();it.hasNext();){String id=it.next();JSONObject row=rows.getJSONObject(id);if(excluded.contains(id)||!"ready".equals(row.optString("stage")))continue;
   boolean auto=row.optBoolean("auto");
   if(auto&&!authorized(c,row)){
    row.put("stage","review_required");HostLocalJob.write(file(c),rows);continue;
   }
   String job=HostStudy.enqueue(c,account,model,row.getString("text"),auto,row.optLong("epoch"),row.optString("profile"));
   row.put("stage","approved").put("job",job);row.remove("text");HostLocalJob.write(file(c),rows);return true;
  }return false;
 }
 static synchronized String summary(Context c)throws Exception{
  JSONObject rows=load(c);int ready=0,review=0,registered=0;
  for(Iterator<String> it=rows.keys();it.hasNext();){String id=it.next();String stage=rows.getJSONObject(id).optString("stage");if("ready".equals(stage))ready++;else if("review_required".equals(stage))review++;else if("approved".equals(stage)){if(HostStudy.needsOwnerReview(c,rows.getJSONObject(id).optString("job")))review++;else registered++;}}
  return "ChatGPT 자동 등록 "+(automatic(c)?"ON":"OFF")+" · 검토 "+review+" · 전송 대기 "+ready+" · 요청 등록 "+registered+"\n"+HostStudy.summary(c);
 }
 static synchronized void approved(Context c,String id,String job)throws Exception{
  if(id==null||id.isEmpty())return;
  JSONObject rows=load(c);JSONObject r=rows.optJSONObject(id);if(r==null)r=new JSONObject().put("created",System.currentTimeMillis());
  r.put("stage","approved").put("job",job);rows.put(id,r);HostLocalJob.write(file(c),rows);
 }
}
