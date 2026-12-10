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
 public static synchronized String enqueue(Context c,String a,String m,String t,boolean auto,long epoch,String profile)throws Exception{Set<String> rows=lines(t);HostPlan.require(a.matches("[a-f0-9]{64}")&&!m.isEmpty()&&!rows.isEmpty()&&rows.size()<=100,"INVALID_INPUT");t=String.join("\n",rows);HostPlan.require(t.length()<=12000,"TEXT_LIMIT");String id=hash(a+"\n"+t);JSONObject s=load(c),j=s.getJSONObject("jobs");if(!j.has(id)){HostPlan.require(j.length()<10000,"QUEUE_LIMIT");j.put(id,new JSONObject().put("id",id).put("account",a).put("model",m).put("text",t).put("stage","queued").put("due",0).put("tries",0).put("auto",auto).put("epoch",epoch).put("profile",profile));save(c,s);}else if(!auto&&j.getJSONObject(id).optBoolean("auto")){JSONObject old=j.getJSONObject(id);old.put("auto",false);if("blocked".equals(old.optString("stage"))&&"PLAN_OWNER_REVIEW_REQUIRED".equals(old.optString("error"))){old.put("stage","queued").put("due",0).put("tries",0).put("model",m);old.remove("error");}save(c,s);}return id;}
 public static synchronized void recover(Context c)throws Exception{JSONObject s=load(c),j=s.getJSONObject("jobs");boolean change=false;for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());if("sending".equals(v.optString("stage"))){v.put("stage","uncertain").put("error","RESPONSE_UNKNOWN");change=true;}}if(change)save(c,s);}
 public static synchronized JSONObject claim(Context c,String a)throws Exception{JSONObject s=load(c),j=s.getJSONObject("jobs");for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());if("queued".equals(v.optString("stage"))&&a.equals(v.optString("account"))&&v.optLong("due")<=System.currentTimeMillis()){if(!HostGptInbox.authorized(c,v)){v.put("stage","blocked").put("error","PLAN_OWNER_REVIEW_REQUIRED");save(c,s);continue;}v.put("stage","sending").put("tries",v.optInt("tries")+1);save(c,s);return v;}}return null;}
 static synchronized long nextDue(Context c,String account)throws Exception{long due=Long.MAX_VALUE;JSONObject jobs=load(c).getJSONObject("jobs");for(Iterator<String> it=jobs.keys();it.hasNext();){JSONObject j=jobs.getJSONObject(it.next());if(account.equals(j.optString("account"))&&"queued".equals(j.optString("stage")))due=Math.min(due,j.optLong("due"));}return due;}
 static synchronized boolean failed(Context c,String id)throws Exception{JSONObject j=load(c).getJSONObject("jobs").optJSONObject(id);return j!=null&&Arrays.asList("blocked","uncertain").contains(j.optString("stage"));}
 static synchronized boolean completed(Context c,String id)throws Exception{JSONObject j=load(c).getJSONObject("jobs").optJSONObject(id);return j!=null&&"done".equals(j.optString("stage"));}
 static synchronized boolean belongs(Context c,String id,String account)throws Exception{JSONObject j=load(c).getJSONObject("jobs").optJSONObject(id);return j!=null&&account.equals(j.optString("account"));}
 public static synchronized void fail(Context c,String id,String code)throws Exception{JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(v.optString("stage")),"STALE_JOB");int n=v.optInt("tries");if("PLAN_ENGINE_BUSY".equals(code)){v.put("stage","queued").put("tries",Math.max(0,n-1)).put("due",System.currentTimeMillis()+60000L);}else if("PLAN_TEMPORARY".equals(code)&&n<6)v.put("stage","queued").put("due",System.currentTimeMillis()+900000L*(1L<<Math.min(n-1,5)));else v.put("stage",code.startsWith("PLAN_")||code.equals("HTTP_401")||code.equals("HTTP_403")||code.equals("INVALID_CARD")||code.equals("MODEL_NOT_AVAILABLE")?"blocked":"uncertain");v.put("error",code);save(c,s);}
 public static JSONArray validate(String raw,String text)throws Exception{
  String normalized=raw.trim();if(normalized.startsWith("```json\n")&&normalized.endsWith("```"))normalized=normalized.substring(8,normalized.length()-3).trim();else if(normalized.startsWith("```\n")&&normalized.endsWith("```"))normalized=normalized.substring(4,normalized.length()-3).trim();JSONArray a=new JSONArray(normalized);Set<String> expected=lines(text),seen=new HashSet<>(),keys=new HashSet<>(Arrays.asList("korean","spoken","written","pattern","question","answer"));
  HostPlan.require(a.length()==expected.size()&&!expected.isEmpty(),"INVALID_CARD");
  for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);Set<String> actual=new HashSet<>();for(Iterator<String> it=v.keys();it.hasNext();)actual.add(it.next());Set<String> extended=new HashSet<>(keys);extended.add("questionKo");extended.add("answerKo");actual.remove("pairs");HostPlan.require(keys.equals(actual)||extended.equals(actual),"INVALID_CARD");VoiceReadingUnits.clean(v);for(String k:actual)HostPlan.require(v.get(k) instanceof String&&!v.getString(k).trim().isEmpty()&&v.getString(k).length()<=3000,"INVALID_CARD");HostPlan.require(VoiceReadingUnits.english(v.getString("spoken"))&&VoiceReadingUnits.english(v.getString("written")),"INVALID_CARD_LANGUAGE");String ko=v.getString("korean");HostPlan.require(expected.contains(ko)&&seen.add(ko),"INVALID_CARD");}
  return a;
 }
 public static JSONArray validateCloud(String raw,String text)throws Exception{JSONArray a=validate(raw,text);for(int i=0;i<a.length();i++)HostPlan.require(a.getJSONObject(i).has("questionKo")&&a.getJSONObject(i).has("answerKo"),"INVALID_CARD_TRANSLATION");return a;}
 public static synchronized void commit(Context c,String id,String raw)throws Exception{JSONObject s=load(c),v=s.getJSONObject("jobs").getJSONObject(id);HostPlan.require("sending".equals(v.optString("stage")),"STALE_JOB");JSONArray incoming;try{incoming=validateCloud(raw,v.getString("text"));}catch(Exception e){throw new IOException("INVALID_CARD");}JSONArray a=s.getJSONArray("cards");for(int i=0;i<incoming.length();i++){JSONObject x=incoming.getJSONObject(i);JSONObject existing=null;for(int k=0;k<a.length();k++){JSONObject y=a.getJSONObject(k);if(x.getString("korean").equals(y.getString("korean"))){existing=y;break;}}if(existing==null)a.put(x.put("level",0).put("due",System.currentTimeMillis()).put("frequency",1).put("createdAt",System.currentTimeMillis()).put("provider","ChatGPT"));else {if(existing.optBoolean("localCandidate")){JSONObject previous=new JSONObject();for(String k:new String[]{"spoken","written","pattern","question","answer","localModel","ownerProfileRevision","pairs"})if(existing.has(k))previous.put(k,existing.get(k));existing.put("localAlternative",previous);for(String k:new String[]{"spoken","written","pattern","question","answer","questionKo","answerKo"})existing.put(k,x.getString(k));existing.remove("pairs");if(x.has("pairs"))existing.put("pairs",x.getJSONArray("pairs"));existing.put("provider","ChatGPT");existing.remove("localCandidate");}else if(!existing.has("questionKo")){existing.put("chatGPTAlternative",x);}existing.put("frequency",existing.optInt("frequency",1)+1);}}v.put("stage","done");v.remove("text");v.remove("error");save(c,s);}
 /** Explicitly pasted response: validate against the exact approved Korean lines, no network. */
 public static synchronized int importReviewed(Context c,String korean,String raw)throws Exception{
  HostPlan.require(korean.length()<=12000&&lines(korean).size()<=100&&raw.length()<=500000,"IMPORT_LIMIT");
  String normalized=raw.trim();if(normalized.startsWith("```")&&normalized.endsWith("```")){int nl=normalized.indexOf('\n');if(nl>0)normalized=normalized.substring(nl+1,normalized.length()-3).trim();}
  JSONArray incoming=validate(normalized,korean);JSONObject state=load(c);JSONArray cards=state.getJSONArray("cards");Set<String> existing=new HashSet<>();
  for(int i=0;i<cards.length();i++)existing.add(cards.getJSONObject(i).getString("korean"));
  int added=0;long now=System.currentTimeMillis();
  for(int i=0;i<incoming.length();i++){JSONObject row=incoming.getJSONObject(i);if(existing.add(row.getString("korean"))){cards.put(row.put("level",0).put("due",now).put("frequency",1).put("createdAt",now));added++;}}
  if(added>0)save(c,state);return added;
 }
 static synchronized boolean hasLocalSource(Context c,String id)throws Exception{JSONObject s=load(c),m=s.optJSONObject("localSources");return m!=null&&m.has(id);}
 static synchronized void commitLocalCandidate(Context c,String id,String rev,JSONObject card)throws Exception{
  JSONObject s=load(c),m=s.optJSONObject("localSources");if(m==null){m=new JSONObject();s.put("localSources",m);}if(m.has(id))return;
  HostPlan.require(m.length()<50000,"LOCAL_SOURCE_LIMIT");String ko=card.getString("korean");validate(new JSONArray().put(card).toString(),ko);
  JSONArray a=s.getJSONArray("cards");JSONObject match=null;for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(ko.equals(x.getString("korean"))){match=x;break;}}
  if(match==null)a.put(card.put("level",0).put("due",System.currentTimeMillis()).put("frequency",1).put("createdAt",System.currentTimeMillis()).put("localCandidate",true).put("localModel","Qwen3-4B-Instruct-2507").put("ownerProfileRevision",rev));
  else if(match.optBoolean("localCandidate")&&rev.equals(match.optString("ownerProfileRevision")))match.put("frequency",match.optInt("frequency",1)+1);
  m.put(id,System.currentTimeMillis());save(c,s);
 }
 static synchronized boolean needsOwnerReview(Context c,String id)throws Exception{
  JSONObject v=load(c).getJSONObject("jobs").optJSONObject(id);
  return v!=null&&"blocked".equals(v.optString("stage"))&&"PLAN_OWNER_REVIEW_REQUIRED".equals(v.optString("error"));
 }
 public static synchronized JSONArray cards(Context c)throws Exception{return load(c).getJSONArray("cards");}
 static synchronized String idleState(Context c,String account)throws Exception{
 JSONObject j=load(c).getJSONObject("jobs");boolean queued=false,blocked=false,uncertain=false,other=false;
 for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());String stage=v.optString("stage");if("done".equals(stage))continue;if(!account.equals(v.optString("account"))){other=true;continue;}queued|="queued".equals(stage);blocked|="blocked".equals(stage);uncertain|="uncertain".equals(stage);}
 return queued?"WAIT_RETRY_TIME":uncertain?"RESPONSE_REVIEW_REQUIRED":blocked?"FAILED_JOB_REVIEW_REQUIRED":other?"OTHER_ACCOUNT_JOB":"NO_DUE_JOB";
 }
 static synchronized String details(Context c,String account)throws Exception{
 JSONObject j=load(c).getJSONObject("jobs");StringBuilder b=new StringBuilder();int n=0;
 for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());String stage=v.optString("stage");if("done".equals(stage))continue;if(n++>=100){b.append("\n… 추가 작업 있음");break;}b.append("\n").append(n).append(". ").append(stage).append(" · ").append(account.equals(v.optString("account"))?"현재 계정":"다른 계정").append(" · ").append(v.optString("error","오류 없음")).append(" · 시도 ").append(v.optInt("tries"));if("queued".equals(stage)&&v.optLong("due")>System.currentTimeMillis())b.append(" · 다음 시도 ").append(new java.text.SimpleDateFormat("MM-dd HH:mm",Locale.KOREA).format(new Date(v.optLong("due"))));}
 return b.length()==0?"\n미완료 요청 없음":b.toString();
 }
 public static synchronized String summary(Context c)throws Exception{JSONObject j=load(c).getJSONObject("jobs");Map<String,Integer> n=new HashMap<>();for(Iterator<String> it=j.keys();it.hasNext();){String s=j.getJSONObject(it.next()).optString("stage");n.put(s,n.getOrDefault(s,0)+1);}return "대기 "+n.getOrDefault("queued",0)+" · 처리 중 "+n.getOrDefault("sending",0)+" · 저장 "+n.getOrDefault("done",0)+" · 확인 "+(n.getOrDefault("blocked",0)+n.getOrDefault("uncertain",0));}
 public static synchronized void retry(Context c,String a)throws Exception{JSONObject s=load(c),j=s.getJSONObject("jobs");for(Iterator<String> it=j.keys();it.hasNext();){JSONObject v=j.getJSONObject(it.next());if(a.equals(v.optString("account"))&&Arrays.asList("blocked","uncertain").contains(v.optString("stage"))&&HostGptInbox.authorized(c,v))v.put("stage","queued").put("tries",0).put("due",0);}save(c,s);}
 public static synchronized void review(Context c,String ko,boolean ok)throws Exception{JSONObject s=load(c);JSONArray a=s.getJSONArray("cards");for(int i=0;i<a.length();i++){JSONObject v=a.getJSONObject(i);if(ko.equals(v.getString("korean"))){int level=ok?Math.min(5,v.optInt("level")+1):0;v.put("level",level).put("due",System.currentTimeMillis()+(ok?new long[]{0,1,3,7,14,30}[level]*86400000L:600000L));save(c,s);return;}}throw new IOException("CARD_MISSING");}
}
