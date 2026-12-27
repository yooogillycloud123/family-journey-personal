package com.juhyeon.familyjournea.myvoice;
import android.content.Context;
import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

public final class HostStudy{
 static String hash(String s)throws Exception{byte[] b=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder x=new StringBuilder();for(byte v:b)x.append(String.format(Locale.ROOT,"%02x",v&255));return x.toString();}
 static Set<String> lines(String t){Set<String> a=new LinkedHashSet<>();for(String l:t.split("\\r?\\n"))if(!l.trim().isEmpty())a.add(l.trim());return a;}
 static AtomicFile file(Context c){return new AtomicFile(new File(c.getNoBackupFilesDir(),"myvoice_host_study_v1.json"));}
 static JSONObject load(Context c)throws Exception{AtomicFile f=file(c);if(f.getBaseFile().exists()||new File(f.getBaseFile()+".bak").exists())return new JSONObject(HostPlan.read(f.openRead(),16000000));return new JSONObject().put("jobs",new JSONObject()).put("cards",new JSONArray());}
 static void save(Context c,JSONObject o)throws Exception{byte[] b=o.toString().getBytes(StandardCharsets.UTF_8);HostPlan.require(b.length<=16000000,"STORE_LIMIT");AtomicFile f=file(c);FileOutputStream out=f.startWrite();try{out.write(b);f.finishWrite(out);}catch(Exception e){f.failWrite(out);throw e;}}
 public static synchronized String enqueue(Context c,String a,String m,String t)throws Exception{return enqueue(c,a,m,t,false,0);}
 public static synchronized String enqueue(Context c,String a,String m,String t,boolean auto,long epoch)throws Exception{return enqueue(c,a,m,t,auto,epoch,"");}
 public static synchronized String enqueue(Context c,String a,String m,String t,boolean auto,long epoch,String profile)throws Exception{Set<String> rows=lines(t);HostPlan.require(a.matches("[a-f0-9]{64}")&&!m.isEmpty()&&!rows.isEmpty()&&rows.size()<=100,"INVALID_INPUT");t=String.join("\n",rows);HostPlan.require(t.length()<=12000,"TEXT_LIMIT");String id=hash(a+"\n"+t);JSONObject s=load(c),j=s.getJSONObject("jobs");if(!j.has(id)){HostPlan.require(j.length()<10000,"QUEUE_LIMIT");j.put(id,new JSONObject().put("id",id).put("account",a).put("model",m).put("text",t).put("stage","queued").put("due",0).put("tries",0).put("auto",auto).put("epoch",epoch).put("profile",profile));save(c,s);}else if(auto&&HostGptInbox.FULL_PROFILE.equals(profile)&&!"done".equals(j.getJSONObject(id).optString("stage"))){JSONObject old=j.getJSONObject(id);if(old.optBoolean("auto")){old.put("epoch",epoch).put("profile",profile);if("blocked".equals(old.optString("stage"))&&"PLAN_OWNER_REVIEW_REQUIRED".equals(old.optString("error"))){old.put("stage","queued").put("due",0).put("tries",0).put("model",m);old.remove("error");}save(c,s);}}else if(!auto&&j.getJSONObject(id).optBoolean("auto")){JSONObject old=j.getJSONObject(id);old.put("auto",false);if("blocked".equals(old.optString("stage"))&&"PLAN_OWNER_REVIEW_REQUIRED".equals(old.optString("error"))){old.put("stage","queued").put("due",0).put("tries",0).put("model",m);old.remove("error");}save(c,s);}return id;}
 public static synchronized void recover(Context c)throws Exception{
 JSONObject s=load(c),j=s.getJSONObject("jobs");boolean change=false;ArrayList<String> received=new ArrayList<>();
 for(Iterator<String> it=j.keys();it.hasNext();){String id=it.next();JSONObject v=j.getJSONObject(id);String stage=v.optString("stage");
  if("response_ready".equals(stage)){received.add(id);continue;}
  if("sending".equals(stage)){if(v.has("sendStarted933")&&!v.optBoolean("sendStarted933")){v.put("stage","queued").put("due",0).put("tries",Math.max(0,v.optInt("tries")-1));v.remove("error");}else {v.put("stage","uncertain").put("error","RESPONSE_UNKNOWN");v.put("diagnostic949","AFTER_SEND_GATE_NO_RESULT_JOURNAL_ON_RECOVERY");v.put("failedAt953",System.currentTimeMillis());v.remove("replayPending953");}change=true;}
 }if(change)save(c,s);
 for(String id:received){try{JSONObject v=load(c).getJSONObject("jobs").getJSONObject(id);commit(c,id,v.getString("response933"));}catch(Exception e){HostAiJob.status(c,"LOCAL_SAVE_PENDING");}}
 }
 static synchronized void reconcile953(Context c,String a)throws Exception{JSONObject s=load(c),jobs=s.getJSONObject("jobs");Set<String> excluded=HostGptInbox.suppressedJobs965(c,excluded967(s));boolean changed=false;long now=System.currentTimeMillis();for(Iterator<String> it=jobs.keys();it.hasNext();){String k=it.next();JSONObject j=jobs.getJSONObject(k);if(excluded.contains(k)||!VoiceRecovery953.mayRecover(c,j,a))continue;if("blocked".equals(j.optString("stage"))){j.put("safeFailures953",0).put("due",now+5000L);}else{VoiceRepair1007.enable(j);j.put("replayUsed953",true).put("replayPending953",true).put("safeFailures953",0).put("due",Math.max(now,j.optLong("failedAt953",now)+120000L));}j.put("stage","queued").put("tries",0);changed=true;}if(changed)save(c,s);}
 static synchronized void markSendStarted933(Context c,String id)throws Exception{JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(v.optString("stage")),"STALE_JOB");if(v.optBoolean("replayPending953")){HostPlan.require(VoiceRecovery953.opted(c,v.optString("account"))&&VoiceRecovery953.authorized(c,v,v.optString("account")),"PLAN_REPLAY_OPT_IN_REQUIRED");v.remove("replayPending953");}v.put("sendStarted933",true);save(c,s);}
 static synchronized void stageResponse933(Context c,String id,String raw)throws Exception{JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(v.optString("stage")),"STALE_JOB");JSONArray validated;try{validated=validateCloud(raw,v.getString("text"));}catch(Exception e){throw new IOException("INVALID_CARD");}v.put("response933",validated.toString()).put("stage","response_ready");save(c,s);}
 /** Atomically checkpoint one successful phase. A failed detail cannot erase a validated core.
  * A single original job and exact source mapping survive interruptions and user retries. */
 static synchronized String saveRecoveryStep1007(Context c,String id,VoiceRepair1007.Step sent,String raw)throws Exception{
  JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);
  HostPlan.require("sending".equals(v.optString("stage"))&&v.optBoolean("repair1007"),"STALE_JOB");
  VoiceRepair1007.Step step=VoiceRepair1007.next(v);
  HostPlan.require(step!=null&&step.index==sent.index&&step.detail==sent.detail&&step.target.equals(sent.target),"STALE_JOB");
  boolean valid;
  try{valid=VoiceRepair1007.apply(v,step,raw);}
  catch(Exception e){throw new IOException(step.detail?"RECOVERY_DETAIL_FORMAT":"RECOVERY_CORE_INVALID",e);}
  if(!valid){save(c,s);publishPartialsBestEffort1009(c);throw new IOException("RECOVERY_DETAIL_INVALID");}
  if(VoiceRepair1007.next(v)==null){
   String all=VoiceRepair1007.complete(v);v.put("response933",all).put("stage","response_ready");save(c,s);return all;
  }
  v.put("stage","queued").put("due",0).put("tries",0).put("sendStarted933",false);v.remove("error");v.remove("diagnostic949");v.remove("replayPending953");v.remove("safeFailures953");save(c,s);publishPartialsBestEffort1009(c);return null;
 }
 static synchronized boolean responsePending933(Context c,String id)throws Exception{JSONObject v=load(c).getJSONObject("jobs").optJSONObject(id);return v!=null&&"response_ready".equals(v.optString("stage"));}
 public static synchronized JSONObject claim(Context c,String a)throws Exception{JSONObject s=load(c),j=s.getJSONObject("jobs");Set<String> excluded=HostGptInbox.suppressedJobs965(c,excluded967(s));for(Iterator<String> it=j.keys();it.hasNext();){String k=it.next();JSONObject v=j.getJSONObject(k);if(v.optBoolean("auto")&&excluded.contains(k))continue;if("queued".equals(v.optString("stage"))&&a.equals(v.optString("account"))&&v.optLong("due")<=System.currentTimeMillis()){if(v.optBoolean("replayPending953")&&(!VoiceRecovery953.opted(c,a)||!VoiceRecovery953.authorized(c,v,a))){v.put("stage","uncertain").put("error","RESPONSE_UNKNOWN");v.remove("replayPending953");save(c,s);continue;}if(!HostGptInbox.authorized(c,v)){v.put("stage","blocked").put("error","PLAN_OWNER_REVIEW_REQUIRED");save(c,s);continue;}v.put("stage","sending").put("tries",v.optInt("tries")+1).put("sendStarted933",false);v.remove("diagnostic949");save(c,s);return v;}}return null;}
 static synchronized long nextDue(Context c,String account)throws Exception{long due=Long.MAX_VALUE;JSONObject state=load(c),jobs=state.getJSONObject("jobs");Set<String> excluded=HostGptInbox.suppressedJobs965(c,excluded967(state));for(Iterator<String> it=jobs.keys();it.hasNext();){String k=it.next();JSONObject j=jobs.getJSONObject(k);if(j.optBoolean("auto")&&excluded.contains(k)&&!"response_ready".equals(j.optString("stage")))continue;if(account.equals(j.optString("account"))){if("queued".equals(j.optString("stage")))due=Math.min(due,j.optLong("due"));else if("response_ready".equals(j.optString("stage")))due=Math.min(due,System.currentTimeMillis()+60000L);else if(VoiceRecovery953.mayRecover(c,j,account))due=Math.min(due,System.currentTimeMillis());}}return due;}
 static synchronized boolean failed(Context c,String id)throws Exception{JSONObject j=load(c).getJSONObject("jobs").optJSONObject(id);return j!=null&&Arrays.asList("blocked","uncertain").contains(j.optString("stage"));}
 static synchronized boolean completed(Context c,String id)throws Exception{JSONObject j=load(c).getJSONObject("jobs").optJSONObject(id);return j!=null&&"done".equals(j.optString("stage"));}
 static synchronized boolean belongs(Context c,String id,String account)throws Exception{JSONObject j=load(c).getJSONObject("jobs").optJSONObject(id);return j!=null&&account.equals(j.optString("account"));}
 public static synchronized void fail(Context c,String id,String code)throws Exception{fail949(c,id,code,"");}
 static synchronized void fail949(Context c,String id,String code,String diagnostic)throws Exception{
 JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(v.optString("stage")),"STALE_JOB");int n=v.optInt("tries");boolean before=VoiceRecovery953.preSend(v),replay=v.optBoolean("replayPending953");
 if("RESPONSE_UNKNOWN".equals(code)&&before)code="PLAN_SHARED_PREFLIGHT_FAILED";if(!before&&VoiceRecovery953.safeCode(code))code="RESPONSE_UNKNOWN";
 if(v.optBoolean("repair1007")&&!before&&"RESPONSE_UNKNOWN".equals(code)){try{VoiceRepair1007.alternate1009(v);}catch(Exception ignored){}}
 if(before&&VoiceRecovery953.safeCode(code)&&HostGptInbox.authorized(c,v)&&(!replay||VoiceRecovery953.opted(c,v.optString("account")))){int f=Math.min(VoiceRecovery953.MAX_SAFE+1,v.optInt("safeFailures953")+1);v.put("safeFailures953",f);if(f<=VoiceRecovery953.MAX_SAFE)v.put("stage","queued").put("due",System.currentTimeMillis()+VoiceRecovery953.delay(f));else if(replay){v.put("stage","uncertain");v.remove("replayPending953");code="RESPONSE_UNKNOWN";}else v.put("stage","blocked");}
 else if(replay){v.put("stage","uncertain");v.remove("replayPending953");code="RESPONSE_UNKNOWN";}
 else if("INVALID_CARD".equals(code)&&n<2&&HostGptInbox.authorized(c,v))v.put("stage","queued").put("due",System.currentTimeMillis()+60000L);
 else if("PLAN_TEMPORARY".equals(code)&&n<6)v.put("stage","queued").put("due",System.currentTimeMillis()+900000L*(1L<<Math.min(n-1,5)));
 else v.put("stage",code.startsWith("PLAN_")||code.matches("HTTP_4[0-9]{2}")||code.equals("PROVIDER_OUTPUT_LIMIT")||code.equals("INVALID_CARD")||code.equals("MODEL_NOT_AVAILABLE")?"blocked":"uncertain");
 v.put("error",code).put("failedAt953",System.currentTimeMillis());if(diagnostic!=null&&diagnostic.matches("[A-Z0-9_]{1,140}"))v.put("diagnostic949",diagnostic);else v.remove("diagnostic949");save(c,s);}

 public static JSONArray validate(String raw,String text)throws Exception{
  String normalized=raw.trim();if(normalized.startsWith("```json\n")&&normalized.endsWith("```"))normalized=normalized.substring(8,normalized.length()-3).trim();else if(normalized.startsWith("```\n")&&normalized.endsWith("```"))normalized=normalized.substring(4,normalized.length()-3).trim();JSONArray a=new JSONArray(normalized);Set<String> expected=lines(text),seen=new HashSet<>(),keys=new HashSet<>(Arrays.asList("korean","spoken","written","pattern","question","answer"));
  HostPlan.require(a.length()==expected.size()&&!expected.isEmpty(),"INVALID_CARD");
  for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);Set<String> actual=new HashSet<>();for(Iterator<String> it=v.keys();it.hasNext();)actual.add(it.next());Set<String> extended=new HashSet<>(keys);extended.add("questionKo");extended.add("answerKo");actual.remove("pairs");actual.remove("lessons");VoiceLesson957.clean(v);HostPlan.require(keys.equals(actual)||extended.equals(actual),"INVALID_CARD");VoiceReadingUnits.clean(v);for(String k:actual)HostPlan.require(v.get(k) instanceof String&&!v.getString(k).trim().isEmpty()&&v.getString(k).length()<=3000,"INVALID_CARD");HostPlan.require(VoiceReadingUnits.english(v.getString("spoken"))&&VoiceReadingUnits.english(v.getString("written")),"INVALID_CARD_LANGUAGE");String ko=v.getString("korean");HostPlan.require(expected.contains(ko)&&seen.add(ko),"INVALID_CARD");HostPlan.require(!VoiceTextQuality1011.unsupportedRepeat(ko,v.getString("spoken"))&&!VoiceTextQuality1011.unsupportedRepeat(ko,v.getString("written")),"INVALID_CARD");}
  return a;
 }
 public static JSONArray validateCloud(String raw,String text)throws Exception{JSONArray a=validate(raw,text);for(int i=0;i<a.length();i++)HostPlan.require(a.getJSONObject(i).has("questionKo")&&a.getJSONObject(i).has("answerKo"),"INVALID_CARD_TRANSLATION");return a;}
 public static synchronized void commit(Context c,String id,String raw)throws Exception{JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(v.optString("stage"))||"response_ready".equals(v.optString("stage")),"STALE_JOB");JSONArray incoming;try{incoming=validateCloud(raw,v.getString("text"));}catch(Exception e){throw new IOException("INVALID_CARD");}JSONArray a=s.getJSONArray("cards");boolean missing957=false;for(int i=0;i<incoming.length();i++){JSONObject x=incoming.getJSONObject(i);if(purged967(s).has("card:"+hash(x.getString("korean"))))continue;knowledge(c,x);JSONObject existing=null;for(int k=0;k<a.length();k++){JSONObject y=a.getJSONObject(k);if(x.getString("korean").equals(y.getString("korean"))){existing=y;break;}}if(existing==null)a.put(x.put("level",0).put("due",System.currentTimeMillis()).put("frequency",1).put("createdAt",System.currentTimeMillis()).put("provider","ChatGPT"));else {if(existing.optBoolean("localCandidate")){JSONObject previous=new JSONObject();for(String k:new String[]{"spoken","written","pattern","question","answer","localModel","ownerProfileRevision","pairs","lessons"})if(existing.has(k))previous.put(k,existing.get(k));existing.put("localAlternative",previous);for(String k:new String[]{"spoken","written","pattern","question","answer","questionKo","answerKo"})existing.put(k,x.getString(k));existing.remove("pairs");if(x.has("pairs"))existing.put("pairs",x.getJSONArray("pairs"));existing.put("provider","ChatGPT");existing.remove("localCandidate");existing.remove("lessons");}else if(!existing.has("questionKo")){existing.put("chatGPTAlternative",x);}VoiceLesson957.merge(existing,x);if(!id.equals(existing.optString("partialOwner1009")))existing.put("frequency",existing.optInt("frequency",1)+1);existing.remove("partialOwner1009");}missing957|=VoiceLesson957.missing(existing==null?x:existing);}JSONArray savedLines=new JSONArray();for(int i=0;i<incoming.length();i++)savedLines.put(incoming.getJSONObject(i).getString("korean"));v.put("savedKorean",savedLines).put("stage","done").put("lessonMissing957",missing957);v.remove("text");v.remove("parts1007");v.remove("repair1007");v.remove("error");v.remove("response933");v.remove("sendStarted933");v.remove("diagnostic949");save(c,s);}
 /** Explicitly pasted response: validate against the exact approved Korean lines, no network. */
 public static synchronized int importReviewed(Context c,String korean,String raw)throws Exception{
  HostPlan.require(korean.length()<=12000&&lines(korean).size()<=100&&raw.length()<=500000,"IMPORT_LIMIT");
  String normalized=raw.trim();if(normalized.startsWith("```")&&normalized.endsWith("```")){int nl=normalized.indexOf('\n');if(nl>0)normalized=normalized.substring(nl+1,normalized.length()-3).trim();}
  JSONArray incoming=validate(normalized,korean);JSONObject state=load(c);JSONArray cards=state.getJSONArray("cards");Set<String> existing=new HashSet<>();
  for(int i=0;i<cards.length();i++)existing.add(cards.getJSONObject(i).getString("korean"));
  int added=0;long now=System.currentTimeMillis();
  for(int i=0;i<incoming.length();i++){JSONObject row=incoming.getJSONObject(i);if(!purged967(state).has("card:"+hash(row.getString("korean")))&&existing.add(row.getString("korean"))){knowledge(c,row);cards.put(row.put("level",0).put("due",now).put("frequency",1).put("createdAt",now));added++;}}
  if(added>0)save(c,state);return added;
 }
 static synchronized boolean hasLocalSource(Context c,String id)throws Exception{JSONObject s=load(c),m=s.optJSONObject("localSources");return m!=null&&m.has(id);}
 static synchronized void commitLocalCandidate(Context c,String id,String rev,JSONObject card)throws Exception{
  JSONObject s=load(c),m=s.optJSONObject("localSources");if(m==null){m=new JSONObject();s.put("localSources",m);}if(m.has(id))return;
  HostPlan.require(m.length()<50000,"LOCAL_SOURCE_LIMIT");String ko=card.getString("korean");if(purged967(s).has("card:"+hash(ko)))return;validate(new JSONArray().put(card).toString(),ko);knowledge(c,card);
  JSONArray a=s.getJSONArray("cards");JSONObject match=null;for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(ko.equals(x.getString("korean"))){match=x;break;}}
  if(match==null)a.put(card.put("level",0).put("due",System.currentTimeMillis()).put("frequency",1).put("createdAt",System.currentTimeMillis()).put("localCandidate",true).put("localModel","Qwen3-4B-Instruct-2507").put("ownerProfileRevision",rev));
  else if(match.optBoolean("localCandidate")&&rev.equals(match.optString("ownerProfileRevision")))match.put("frequency",match.optInt("frequency",1)+1);
  m.put(id,System.currentTimeMillis());save(c,s);
 }
 static synchronized boolean needsOwnerReview(Context c,String id)throws Exception{
  JSONObject v=load(c).getJSONObject("jobs").optJSONObject(id);
  return v!=null&&"blocked".equals(v.optString("stage"))&&"PLAN_OWNER_REVIEW_REQUIRED".equals(v.optString("error"));
 }
 static JSONObject trash(JSONObject s)throws Exception{JSONObject t=s.optJSONObject("studyTrash917");if(t==null){t=new JSONObject();s.put("studyTrash917",t);}return t;}
 static synchronized void trashStudy(Context c,String key,String label)throws Exception{HostPlan.require(key.matches("(recording|card):[a-f0-9]{64}"),"INVALID_TRASH_KEY");JSONObject s=load(c);if(purged967(s).has(key))throw new IOException("PERMANENTLY_REMOVED");trash(s).put(key,label);save(c,s);}
 static synchronized JSONObject trashed(Context c)throws Exception{return trash(load(c));}
 static JSONObject purged967(JSONObject s)throws Exception{JSONObject p=s.optJSONObject("studyPurged967");if(p==null){p=new JSONObject();s.put("studyPurged967",p);}return p;}
 static JSONObject excluded967(JSONObject s)throws Exception{JSONObject x=new JSONObject(trash(s).toString()),p=purged967(s);for(Iterator<String> it=p.keys();it.hasNext();)x.put(it.next(),true);return x;}
 static synchronized JSONObject excludedStudy967(Context c)throws Exception{return excluded967(load(c));}
 static synchronized int trashAction967(Context c,Set<String> selected,boolean purge)throws Exception{
  JSONObject s=load(c),t=trash(s),p=purged967(s);Set<String> cards=new HashSet<>();int n=0;
  for(String k:selected){if(!k.matches("(recording|card):[a-f0-9]{64}")||!t.has(k))continue;t.remove(k);n++;if(purge){p.put(k,true);if(k.startsWith("card:"))cards.add(k);}}
  if(!cards.isEmpty()){JSONArray a=s.getJSONArray("cards"),keep=new JSONArray();for(int i=0;i<a.length();i++){JSONObject row=a.getJSONObject(i);if(!cards.contains("card:"+hash(row.getString("korean"))))keep.put(row);}s.put("cards",keep);}
  if(n>0)save(c,s);return n;
 }
 static synchronized void restoreStudy(Context c,String key)throws Exception{trashAction967(c,Collections.singleton(key),false);}
 /** Explicit supplementary lesson on an existing card; does not alter source or provider. */
 static synchronized int addLesson985(Context c,String ko,String en,JSONObject lesson)throws Exception{
  JSONObject state=load(c);if(excluded967(state).has("card:"+hash(ko)))throw new IOException("CARD_NOT_VISIBLE");
  JSONArray cards=state.getJSONArray("cards");
  JSONObject source=new JSONObject().put("spoken",en).put("lessons",new JSONArray().put(lesson));
  if(VoiceLesson957.valid(source).length()!=1)throw new IOException("INVALID_SUPPLEMENT");
  for(int i=0;i<cards.length();i++){JSONObject row=cards.getJSONObject(i);if(ko.equals(row.optString("korean"))&&en.equals(row.optString("spoken"))){
    int before=VoiceLesson957.valid(row).length();VoiceLesson957.merge(row,source);int after=VoiceLesson957.valid(row).length();
    if(after>before)save(c,state);return after-before;
  }}
  throw new IOException("CARD_CHANGED");
 }
 /** Materialize only validated journal rows. Existing reviewed/final cards and review history are never overwritten. */
 static boolean publishPartialCard1009(JSONObject s,JSONObject job,JSONObject part,String target)throws Exception{
  JSONObject core=part.optJSONObject("core");if(core==null||!target.equals(core.optString("korean")))return false;
  String digest=hash(core.toString());if(digest.equals(part.optString("published1009")))return false;
  JSONObject x=validateCloud(new JSONArray().put(new JSONObject(core.toString())).toString(),target).getJSONObject(0);
  if(excluded967(s).has("card:"+hash(target)))return false;
  JSONArray cards=s.getJSONArray("cards");JSONObject existing=null;
  for(int i=0;i<cards.length();i++){JSONObject y=cards.getJSONObject(i);if(target.equals(y.optString("korean"))){existing=y;break;}}
  if(existing==null){long now=System.currentTimeMillis();cards.put(x.put("level",0).put("due",now).put("frequency",1).put("createdAt",now).put("provider","ChatGPT").put("partialOwner1009",job.getString("id")));}
  else if(existing.has("partialOwner1009")&&existing.optString("spoken").equals(x.optString("spoken")))VoiceLesson957.merge(existing,x);
  part.put("published1009",digest);return true;
 }
 static boolean materializePartials1009(Context c,JSONObject s)throws Exception{
  JSONObject jobs=s.getJSONObject("jobs"),excluded=excluded967(s);Set<String> hidden=HostGptInbox.suppressedJobs965(c,excluded);boolean changed=false;
  for(Iterator<String> it=jobs.keys();it.hasNext();){String id=it.next();JSONObject job=jobs.getJSONObject(id);JSONArray rows=job.optJSONArray("parts1007");if(rows==null||!job.optBoolean("repair1007")||!job.has("text")||hidden.contains(id)||!HostGptInbox.authorized(c,job))continue;
   java.util.List<String> targets=VoiceRepair1007.targets(job);for(int i=0;i<rows.length()&&i<targets.size();i++){JSONObject part=rows.optJSONObject(i);if(part!=null)try{changed|=publishPartialCard1009(s,job,part,targets.get(i));}catch(Exception ignored){}}
  }return changed;
 }
 static synchronized void publishPartialsBestEffort1009(Context c){try{JSONObject s=load(c);if(materializePartials1009(c,s))save(c,s);}catch(Exception ignored){/* accepted journal already durable; never resend because local projection failed */}}
 static synchronized String finishRecovery1009(Context c,String id)throws Exception{JSONObject s=load(c),j=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(j.optString("stage"))&&j.optBoolean("repair1007"),"STALE_JOB");String raw=VoiceRepair1007.complete(j);j.put("response933",raw).put("stage","response_ready");save(c,s);return raw;}
 public static synchronized JSONArray cards(Context c)throws Exception{publishPartialsBestEffort1009(c);JSONObject s=load(c),t=excluded967(s);JSONArray all=s.getJSONArray("cards"),visible=new JSONArray();for(int i=0;i<all.length();i++){JSONObject row=all.getJSONObject(i);if(!t.has("card:"+hash(row.getString("korean"))))visible.put(row);}return visible;}
 static synchronized String idleState(Context c,String account)throws Exception{
 JSONObject j=load(c).getJSONObject("jobs");boolean queued=false,blocked=false,uncertain=false,other=false;
 for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());String stage=v.optString("stage");if("done".equals(stage))continue;if(!account.equals(v.optString("account"))){other=true;continue;}queued|="queued".equals(stage)||"response_ready".equals(stage);blocked|="blocked".equals(stage);uncertain|="uncertain".equals(stage);}
 return queued?"WAIT_RETRY_TIME":uncertain?"RESPONSE_REVIEW_REQUIRED":blocked?"FAILED_JOB_REVIEW_REQUIRED":other?"OTHER_ACCOUNT_JOB":"NO_DUE_JOB";
 }
 static synchronized String details(Context c,String account)throws Exception{
 JSONObject j=load(c).getJSONObject("jobs");StringBuilder b=new StringBuilder();int n=0;
 for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());String stage=v.optString("stage");if("done".equals(stage))continue;if(n++>=100){b.append("\n… 추가 작업 있음");break;}b.append("\n").append(n).append(". ").append(stage).append(" · ").append(account.equals(v.optString("account"))?"현재 계정":"다른 계정").append(" · ").append(v.optString("error","오류 없음")).append(" · 시도 ").append(v.optInt("tries"));if("queued".equals(stage)&&v.optLong("due")>System.currentTimeMillis())b.append(" · 다음 시도 ").append(new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(v.optLong("due"))));}
 return b.length()==0?"\n미완료 요청 없음":b.toString();
 }
 public static synchronized String summary(Context c)throws Exception{JSONObject j=load(c).getJSONObject("jobs");Map<String,Integer> n=new HashMap<>();for(Iterator<String> it=j.keys();it.hasNext();){String s=j.getJSONObject(it.next()).optString("stage");n.put(s,n.getOrDefault(s,0)+1);}return "대기 "+(n.getOrDefault("queued",0)+n.getOrDefault("response_ready",0))+" · 처리 중 "+n.getOrDefault("sending",0)+" · 저장 "+n.getOrDefault("done",0)+" · 확인 "+(n.getOrDefault("blocked",0)+n.getOrDefault("uncertain",0));}
 static synchronized int retryRecording935(Context c,String account,Set<String> ids)throws Exception{JSONObject s=load(c),jobs=s.getJSONObject("jobs");int n=0;for(String id:ids){JSONObject v=jobs.optJSONObject(id);if(v==null||!account.equals(v.optString("account"))||!Arrays.asList("blocked","uncertain").contains(v.optString("stage"))||!HostGptInbox.authorized(c,v))continue;VoiceRepair1007.enable(v);v.put("stage","queued").put("tries",0).put("due",0);v.remove("error");v.remove("replayPending953");v.remove("safeFailures953");n++;}if(n>0)save(c,s);return n;}
 public static synchronized void retry(Context c,String a)throws Exception{JSONObject s=load(c),j=s.getJSONObject("jobs");for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());if(a.equals(v.optString("account"))&&Arrays.asList("blocked","uncertain").contains(v.optString("stage"))&&HostGptInbox.authorized(c,v)){VoiceRepair1007.enable(v);v.put("stage","queued").put("tries",0).put("due",0);v.remove("replayPending953");v.remove("safeFailures953");}}save(c,s);}
 public static synchronized void review(Context c,String ko,boolean ok)throws Exception{JSONObject s=load(c);JSONArray a=s.getJSONArray("cards");for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);if(ko.equals(v.getString("korean"))){int level=ok?Math.min(5,v.optInt("level")+1):0;v.put("level",level).put("due",System.currentTimeMillis()+(ok?new long[]{0,1,3,7,14,30}[level]*86400000L:600000L));save(c,s);return;}}throw new IOException("CARD_MISSING");}
 private static void knowledge(Context c,JSONObject card){try{KnowledgeAuto989.augment(c,card);}catch(Exception e){android.util.Log.w("MOA989","knowledge augmentation unavailable",e);}knowledgeIndex(c,card);}
 private static void knowledgeIndex(Context c,JSONObject card){try{KnowledgeUniversal991.linkReviewed(c,card.optString("spoken"),card.optString("korean"),VoiceLesson957.valid(card));KnowledgeAuto989.harvest(c,card.optString("spoken"),card.optString("korean"),VoiceLesson957.valid(card));}catch(Exception e){android.util.Log.w("MOA989","knowledge indexing unavailable",e);}}

}
