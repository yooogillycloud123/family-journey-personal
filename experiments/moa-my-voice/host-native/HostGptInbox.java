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
 static File file(Context c){return new File(c.getNoBackupFilesDir(),"myvoice_gpt_inbox_v1.json");}
 static JSONObject load(Context c)throws Exception{
  android.util.AtomicFile f=new android.util.AtomicFile(file(c));
  if(f.getBaseFile().exists()||new File(f.getBaseFile()+".bak").exists())return new JSONObject(HostPlan.read(f.openRead(),2000000));
  return new JSONObject();
 }
 static synchronized void collect(Context c)throws Exception{
  if(!automatic(c))return;
  long since=prefs(c).getLong("since",Long.MAX_VALUE);JSONObject jobs=load(c);boolean changed=false;
  for(File f:HostLocalJob.drafts(c)){
   JSONObject row=HostLocalJob.read(f);String id=row.optString("id");
   if(!id.matches("[a-f0-9]{64}")||jobs.has(id)||jobs.length()>=10000)continue;
   // Use actual source recording time rather than the later analysis completion time.
   File source=null;
   for(File r:HostLocalJob.recordings(c))if(r.getName().equals(row.optString("source"))&&r.lastModified()>=since){if(HostLocalJob.hash(r).equals(id)){source=r;break;}}
   if(source==null||HostLocalJob.candidateDraft(c,f).trim().isEmpty())continue;
   jobs.put(id,new JSONObject().put("created",System.currentTimeMillis()).put("stage","review_required"));changed=true;
  }
  if(changed&&automatic(c))HostLocalJob.write(file(c),jobs);
 }
 static synchronized String[] pending(Context c)throws Exception{
  JSONObject jobs=load(c);ArrayList<String> ids=new ArrayList<>();
  for(Iterator<String> it=jobs.keys();it.hasNext();){String id=it.next();if(id.matches("[a-f0-9]{64}")&&"review_required".equals(jobs.getJSONObject(id).optString("stage")))ids.add(id);}
  Collections.sort(ids,(a,b)->Long.compare(jobs.optJSONObject(b).optLong("created"),jobs.optJSONObject(a).optLong("created")));
  return ids.toArray(new String[0]);
 }
 static File draft(Context c,String id)throws Exception{HostPlan.require(id.matches("[a-f0-9]{64}"),"INBOX_ID");File f=new File(HostLocalJob.dir(c),id+".json");HostPlan.require(f.isFile(),"DRAFT_MISSING");return f;}
 static synchronized void approved(Context c,String id,String job)throws Exception{
  if(id==null||id.isEmpty())return;
  JSONObject rows=load(c);JSONObject r=rows.optJSONObject(id);if(r==null)r=new JSONObject().put("created",System.currentTimeMillis());
  r.put("stage","approved").put("job",job);rows.put(id,r);HostLocalJob.write(file(c),rows);
 }
}
