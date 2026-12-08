package com.juhyeon.familyjournea.myvoice;
import android.app.job.*;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.util.AtomicFile;
import com.juhyeon.familyjourney.*;
import org.json.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.*;

/** Opt-in local-only charging worker. Explicit directory grant; no private Samsung paths, no cloud. */
public final class HostLocalJob extends JobService {
 private static final int ID=386730;
 private static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
 private static final Object STT_LOCK=new Object(), FILE_LOCK=new Object();
 private volatile Future<?> future;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("myvoice_host_local_v1",0);}
 static File dir(Context c)throws IOException{File d=new File(c.getNoBackupFilesDir(),"myvoice_host_drafts");if(!d.isDirectory()&&!d.mkdirs())throw new IOException("DRAFT_DIR");return d;}
 static void write(File f,JSONObject j)throws Exception{AtomicFile a=new AtomicFile(f);FileOutputStream out=a.startWrite();try{out.write(j.toString().getBytes(StandardCharsets.UTF_8));a.finishWrite(out);}catch(Exception e){a.failWrite(out);throw e;}}
 static JSONObject read(File f)throws Exception{return new JSONObject(HostPlan.read(new AtomicFile(f).openRead(),2000000));}
 static String hash(File f)throws Exception{MessageDigest d=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("CANCELLED");if(n>0)d.update(b,0,n);}}StringBuilder x=new StringBuilder();for(byte v:d.digest())x.append(String.format(Locale.ROOT,"%02x",v&255));return x.toString();}
 static boolean localCapture(Context c,Uri u)throws Exception{return "file".equals(u.getScheme())&&u.getPath()!=null&&new File(u.getPath()).getCanonicalFile().getParentFile().equals(new File(c.getNoBackupFilesDir(),"myvoice_capture").getCanonicalFile());}
 static JSONArray infer(Context c,File f)throws Exception{
  synchronized(STT_LOCK){if(Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");MyVoiceModel.verify(c);File vad=MyVoiceModel.verifiedVad(c);return new JSONArray(MoaWhisperNative.transcribeWithVad(MyVoiceModel.file(c),vad,f,4));}
 }
 static String transcribe(Context c,Uri u)throws Exception{
  StringBuilder text=new StringBuilder();MyVoicePcmDecoder.Consumer sink=f->{JSONArray a=infer(c,f);for(int i=0;i<a.length();i++){String t=a.getJSONObject(i).getString("text").trim();if(!t.isEmpty())text.append(t).append('\n');if(text.length()>500000)throw new IOException("TEXT_LIMIT");}};
  if(localCapture(c,u))sink.accept(new File(u.getPath()));else MyVoicePcmDecoder.decode(c,u,sink);return text.toString();
 }
 public static void configure(Context c,boolean enabled)throws Exception{JobScheduler s=c.getSystemService(JobScheduler.class);if(!enabled){prefs(c).edit().putBoolean("enabled",false).commit();s.cancel(ID);return;}HostPlan.require(prefs(c).edit().putBoolean("enabled",true).putLong("enabled_since",System.currentTimeMillis()).remove("snapshot").commit(),"SETTINGS");try{HostPlan.require(s.schedule(new JobInfo.Builder(ID,new ComponentName(c,HostLocalJob.class)).setRequiresCharging(true).setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).setPersisted(true).setPeriodic(15*60*1000L).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");}catch(Exception e){prefs(c).edit().putBoolean("enabled",false).commit();throw e;}}
 static boolean enabled(Context c){return prefs(c).getBoolean("enabled",false);}
 static void folder(Context c,Uri tree,int flags)throws Exception{
  HostPlan.require(DocumentsContract.isTreeUri(tree)&&(flags&Intent.FLAG_GRANT_READ_URI_PERMISSION)!=0,"FOLDER_GRANT_REQUIRED");
  String id=DocumentsContract.getTreeDocumentId(tree).toLowerCase(Locale.ROOT);HostPlan.require(!id.contains("call")&&!id.contains("통화")&&!id.contains("전화")&&!id.endsWith(":"),"NON_CALL_RECORDING_FOLDER_REQUIRED");
  c.getContentResolver().takePersistableUriPermission(tree,Intent.FLAG_GRANT_READ_URI_PERMISSION);
  HostPlan.require(prefs(c).edit().putString("folder",tree.toString()).putLong("folder_since",System.currentTimeMillis()).remove("snapshot").commit(),"FOLDER_SAVE");
 }
 static void collect(Context c)throws Exception{
  String s=prefs(c).getString("folder",null);if(s==null)return;Uri tree=Uri.parse(s);
  long folderSince=prefs(c).getLong("folder_since",0),enabledSince=prefs(c).getLong("enabled_since",0);
  if(folderSince<=0||enabledSince<=0){prefs(c).edit().putString("last_error","FOLDER_RECONSENT_REQUIRED").commit();return;}
  final long cutoff=Math.max(folderSince,enabledSince);
  boolean granted=false;for(android.content.UriPermission p:c.getContentResolver().getPersistedUriPermissions())if(p.isReadPermission()&&tree.equals(p.getUri())){granted=true;break;}
  if(!granted){prefs(c).edit().putString("last_error","FOLDER_GRANT_REVOKED").commit();return;}
  JSONObject old=new JSONObject(prefs(c).getString("snapshot","{}")),now=new JSONObject();
  Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,DocumentsContract.getTreeDocumentId(tree));
  String[] cols={DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE,DocumentsContract.Document.COLUMN_SIZE,DocumentsContract.Document.COLUMN_LAST_MODIFIED};
  int imported=0,count=0;
  try(Cursor q=c.getContentResolver().query(children,cols,null,null,null)){
   if(q==null)throw new IOException("FOLDER_UNAVAILABLE");
   while(q.moveToNext()){
    if(Thread.currentThread().isInterrupted()||!enabled(c))throw new IOException("CANCELLED");
    if(++count>10000)throw new IOException("FOLDER_LIMIT");
    String id=q.getString(0),name=q.getString(1),mime=q.getString(2);if(id==null||name==null||mime==null||!mime.startsWith("audio/"))continue;
    String low=name.toLowerCase(Locale.ROOT);if(low.contains("call")||low.contains("통화")||low.contains("전화"))continue;
    long size=q.getLong(3),modified=q.getLong(4);if(size<=0||size>1024L*1024*1024||modified<=cutoff||modified>System.currentTimeMillis())continue;
    String fingerprint=size+":"+modified;now.put(id,fingerprint);
    String seenKey="imported_"+HostStudy.hash(s+"\n"+id+"\n"+fingerprint);
    if(imported>=3||!fingerprint.equals(old.optString(id))||System.currentTimeMillis()-modified<60000||prefs(c).getBoolean(seenKey,false))continue;
    if(!sameScope(c,s,folderSince,enabledSince))throw new IOException("SCOPE_CHANGED");
    MoaVoiceImport.importAudio(c,DocumentsContract.buildDocumentUriUsingTree(tree,id),true,1024L*1024*1024);
    prefs(c).edit().putBoolean(seenKey,true).commit();imported++;
   }
  }
  if(sameScope(c,s,folderSince,enabledSince))prefs(c).edit().putString("snapshot",now.toString()).commit();
 }
 static boolean sameScope(Context c,String folder,long folderSince,long enabledSince){return enabled(c)&&folder.equals(prefs(c).getString("folder",null))&&folderSince==prefs(c).getLong("folder_since",0)&&enabledSince==prefs(c).getLong("enabled_since",0)&&!Thread.currentThread().isInterrupted();}
 static final class ContinueLater extends IOException{ContinueLater(){super("SEGMENT_CHECKPOINT");}}
 static synchronized void one(Context c,File f,boolean manual)throws Exception{synchronized(FILE_LOCK){oneInternal(c,f,false);}}
 static void oneInternal(Context c,File f,boolean manual)throws Exception{
  String id=hash(f);File target=new File(dir(c),id+".json"),partial=new File(dir(c),id+".progress");if(target.isFile())return;
  JSONObject checkpoint=partial.isFile()?read(partial):new JSONObject().put("id",id).put("source",f.getName()).put("parts",new JSONArray()).put("next",0);
  JSONArray parts=checkpoint.getJSONArray("parts");int[] index={0},done={0};
  MyVoicePcmDecoder.Consumer consumer=wav->{
   if((!manual&&!enabled(c))||Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");
   int k=index[0]++;if(k<checkpoint.getInt("next"))return;if(!manual&&done[0]>=1)throw new ContinueLater();
   JSONArray a=infer(c,wav);try{HostOwnerVoice.score(c,wav,a);}catch(Exception|LinkageError e){for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);x.put("speaker","unknown").put("verified",false);x.remove("ownerSimilarity");x.remove("ownerMinSimilarity");x.remove("ownerProfileRevision");}}if((!manual&&!enabled(c))||Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");for(int i=0;i<a.length();i++){JSONObject segment=a.getJSONObject(i);String text=segment.getString("text").trim();if(!text.isEmpty())parts.put(new JSONObject().put("chunk",k).put("startMs",segment.getLong("startMs")).put("endMs",segment.getLong("endMs")).put("speaker",segment.optString("speaker","unknown")).put("verified",false).put("text",text).put("ownerSimilarity",segment.has("ownerSimilarity")?segment.get("ownerSimilarity"):JSONObject.NULL).put("ownerProfileRevision",segment.optString("ownerProfileRevision","")));}
   checkpoint.put("next",k+1);write(partial,checkpoint);done[0]++;
  };
  Uri u=Uri.fromFile(f);
  try{if(localCapture(c,u))consumer.accept(f);else MyVoicePcmDecoder.decode(c,u,consumer);}catch(ContinueLater e){return;}
  if((!manual&&!enabled(c))||Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");checkpoint.put("stage",parts.length()==0?"no_speech":"review_required");write(target,checkpoint);partial.delete();
 }
 static String analyzeSelected(Context c,Uri u,boolean ownerOnly)throws Exception{
  if(u==null||!"file".equals(u.getScheme())||u.getPath()==null)throw new IOException("SELECT_RECORDING_FIRST");
  File f=new File(u.getPath()).getCanonicalFile();
  File imp=new File(c.getNoBackupFilesDir(),"moa_my_voice_v1").getCanonicalFile();
  if(!f.isFile()||!(localCapture(c,u)||imp.equals(f.getParentFile())))throw new IOException("LOCAL_RECORDING_REQUIRED");
  synchronized(FILE_LOCK){
   String id=hash(f);File target=new File(dir(c),id+".json");
   oneInternal(c,f,true);
   if(!target.isFile())throw new IOException("SEGMENT_CHECKPOINT · 긴 녹음 다음 구간은 다시 지금 분석을 눌러 처리");
   if(ownerOnly){if(HostOwnerVoice.currentRevision(c).isEmpty())throw new IOException("OWNER_PROFILE_3_REQUIRED");return candidateDraft(c,target);}
   return draft(target);
  }
 }
 static String analyzeSelected(Context c,Uri u)throws Exception{
  if(u==null||!"file".equals(u.getScheme())||u.getPath()==null)throw new IOException("SELECT_RECORDING_FIRST");
  File f=new File(u.getPath()).getCanonicalFile();File parent=f.getParentFile();
  if(parent==null||!f.isFile()||f.getName().endsWith(".partial")||!(parent.equals(new File(c.getNoBackupFilesDir(),"myvoice_capture").getCanonicalFile())||parent.equals(new File(c.getNoBackupFilesDir(),"moa_my_voice_v1").getCanonicalFile())))throw new IOException("LOCAL_RECORDING_REQUIRED");
  one(c,f,true);File target=new File(dir(c),hash(f)+".json");
  if(!target.isFile())throw new IOException("ANALYSIS_INCOMPLETE");
  return draft(target);
 }
 static void process(Context c)throws Exception{
  if(!enabled(c))return;collect(c);if(!MyVoiceModel.available(c))return;
  try{MyVoiceModel.verifiedVad(c);}catch(IOException e){prefs(c).edit().putString("last_error",e.getMessage()).commit();return;}
  ArrayList<File> fs=new ArrayList<>();File[] a=new File(c.getNoBackupFilesDir(),"myvoice_capture").listFiles((d,n)->n.endsWith(".wav")),b=new File(c.getNoBackupFilesDir(),"moa_my_voice_v1").listFiles((d,n)->!n.endsWith(".partial"));
  if(a!=null)Collections.addAll(fs,a);if(b!=null)Collections.addAll(fs,b);fs.sort(Comparator.comparingLong(File::lastModified));
  for(File f:fs){if(!enabled(c)||Thread.currentThread().isInterrupted())return;if(!f.isFile())continue;String id=hash(f);if(new File(dir(c),id+".json").isFile()||prefs(c).getInt("fail_"+id,0)>=3)continue;
   try{one(c,f,false);prefs(c).edit().remove("fail_"+id).remove("last_error").commit();}catch(Exception e){if(Thread.currentThread().isInterrupted()||!enabled(c))return;String code=e.getMessage();
    if(Arrays.asList("MODEL_REQUIRED","MODEL_SHA_MISMATCH","VAD_MODEL_REQUIRED","VAD_SHA_MISMATCH","CANCELLED").contains(code)){prefs(c).edit().putString("last_error",code).commit();return;}
    prefs(c).edit().putInt("fail_"+id,prefs(c).getInt("fail_"+id,0)+1).putString("last_error",code!=null&&code.matches("[A-Z_0-9]+")?code:"LOCAL_PROCESS_FAILED").commit();}break;
  }
 }
 public static File[] drafts(Context c)throws Exception{File[] f=dir(c).listFiles((d,n)->n.endsWith(".json"));if(f==null)return new File[0];ArrayList<File> review=new ArrayList<>();for(File item:f){if("review_required".equals(read(item).optString("stage")))review.add(item);}f=review.toArray(new File[0]);Arrays.sort(f,(a,b)->Long.compare(b.lastModified(),a.lastModified()));return f;}
 public static String draft(File f)throws Exception{JSONArray a=read(f).getJSONArray("parts");StringBuilder s=new StringBuilder();for(int i=0;i<a.length();i++)s.append(a.getJSONObject(i).getString("text")).append('\n');return s.toString();}
 static String candidateDraft(Context c,File f)throws Exception{
  String revision=HostOwnerVoice.currentRevision(c);if(revision.isEmpty())return "";
  JSONArray a=read(f).getJSONArray("parts");StringBuilder s=new StringBuilder();
  for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if("self_candidate".equals(x.optString("speaker"))&&revision.equals(x.optString("ownerProfileRevision")))s.append(x.getString("text")).append('\n');}
  if(!revision.equals(HostOwnerVoice.currentRevision(c)))return "";return s.toString();
 }
 static File[] candidateDrafts(Context c)throws Exception{ArrayList<File> out=new ArrayList<>();for(File f:drafts(c))if(!candidateDraft(c,f).trim().isEmpty())out.add(f);return out.toArray(new File[0]);}
 @Override public boolean onStartJob(JobParameters p){if(!enabled(this)||future!=null&&!future.isDone())return false;future=EXEC.submit(()->{try{process(this);}catch(Exception|LinkageError e){prefs(this).edit().putString("last_error","LOCAL_JOB_FAILED").commit();}finally{if(!Thread.currentThread().isInterrupted())jobFinished(p,false);}});return true;}
 @Override public boolean onStopJob(JobParameters p){if(future!=null)future.cancel(true);return true;}
}
