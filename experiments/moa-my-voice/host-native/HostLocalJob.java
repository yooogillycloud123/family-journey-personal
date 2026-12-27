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
 private static final int ID=386730, IMMEDIATE_ID=386731, SAVE_ID=386733;
 private static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
 private static final Object STT_LOCK=new Object(), FILE_LOCK=new Object();
 // Lifecycle ownership is held until the actual worker exits, not Future.isDone() after cancel.
 private static final class Run1015 {
  final JobParameters params;volatile boolean stopped;volatile Thread thread;
  Run1015(JobParameters p){params=p;}
 }
 private Run1015 run1015;
 private final android.os.Handler main1015=new android.os.Handler(android.os.Looper.getMainLooper());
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
 static boolean chargeRequired(Context c){return !HostGptInbox.full(c)&&(!HostGptInbox.automatic(c)||GalleryPlanBridge.charge(c));}
 public static void configure(Context c,boolean enabled)throws Exception{JobScheduler s=c.getSystemService(JobScheduler.class);if(!enabled){prefs(c).edit().putBoolean("enabled",false).commit();s.cancel(ID);s.cancel(IMMEDIATE_ID);return;}HostPlan.require(prefs(c).edit().putBoolean("enabled",true).putLong("enabled_since",System.currentTimeMillis()).remove("snapshot").commit(),"SETTINGS");try{HostPlan.require(s.schedule(new JobInfo.Builder(ID,new ComponentName(c,HostLocalJob.class)).setRequiresCharging(chargeRequired(c)).setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).setPersisted(true).setPeriodic(15*60*1000L).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");}catch(Exception e){prefs(c).edit().putBoolean("enabled",false).commit();throw e;}}
 static void refreshConstraints(Context c)throws Exception{if(!enabled(c))return;JobScheduler s=c.getSystemService(JobScheduler.class);JobInfo old=s.getPendingJob(ID);if(old==null||!old.getService().equals(new ComponentName(c,HostLocalJob.class))||old.isRequireCharging()!=chargeRequired(c)){s.cancel(ID);s.cancel(IMMEDIATE_ID);HostPlan.require(s.schedule(new JobInfo.Builder(ID,new ComponentName(c,HostLocalJob.class)).setRequiresCharging(chargeRequired(c)).setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).setPersisted(true).setPeriodic(15*60*1000L).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");}}
 public static void kick(Context c){
  if(!enabled(c))return;
  try{JobScheduler s=c.getSystemService(JobScheduler.class);if(s.getPendingJob(IMMEDIATE_ID)==null)s.schedule(new JobInfo.Builder(IMMEDIATE_ID,new ComponentName(c,HostLocalJob.class)).setRequiresCharging(chargeRequired(c)).setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).setMinimumLatency(1000).build());}catch(Exception ignored){}
 }
 private static final Object SAVE_LOCK=new Object();
 private static boolean savedName(String name){return name.matches("[0-9]+_[a-f0-9-]+\\.wav");}
 private static LinkedHashSet<String> saveQueue(Context c)throws Exception{
  LinkedHashSet<String> out=new LinkedHashSet<>();JSONArray a=new JSONArray(prefs(c).getString("saved_transcript_queue893","[]"));
  for(int i=0;i<a.length();i++){String name=a.getString(i);if(savedName(name))out.add(name);}return out;
 }
 public static void noteSaved(Context c,String name){
  if(!savedName(name))return;
  try{synchronized(SAVE_LOCK){LinkedHashSet<String> q=saveQueue(c);q.add(name);HostPlan.require(prefs(c).edit().putString("saved_transcript_queue893",new JSONArray(q).toString()).putString("save_transcript_status","전사 대기").commit(),"SAVE_FAILED");}}
  catch(Exception e){prefs(c).edit().putString("save_transcript_status","SAVE_QUEUE_FAILED").apply();}
 }
 public static void kickAfterSave(Context c){
  try{String latest=c.getSharedPreferences("myvoice_state",0).getString("last_saved_file","");
   if(com.juhyeon.familyjourney.MyVoiceRecorderService.isRecording())return;
   if(!MyVoiceModel.available(c)){prefs(c).edit().putString("save_transcript_status","MODEL_REQUIRED").apply();return;}
   synchronized(SAVE_LOCK){if(saveQueue(c).isEmpty()){if(!savedName(latest))return;File f=new File(c.getNoBackupFilesDir(),"myvoice_capture/"+latest);if(!f.isFile()||new File(dir(c),recordingId(f)+".json").isFile())return;noteSaved(c,latest);}}
   JobScheduler s=c.getSystemService(JobScheduler.class);if(s.getPendingJob(SAVE_ID)!=null)return;
   HostPlan.require(s.schedule(new JobInfo.Builder(SAVE_ID,new ComponentName(c,HostLocalJob.class)).setRequiresBatteryNotLow(true).setRequiresStorageNotLow(true).setPersisted(true).setMinimumLatency(1000).setBackoffCriteria(30000L,JobInfo.BACKOFF_POLICY_EXPONENTIAL).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");
  }catch(Exception e){prefs(c).edit().putString("save_transcript_status","SCHEDULE_FAILED").apply();}
 }
 static String recordingId(File f)throws Exception{return metricHash(f);}
 static JSONObject latestSavedDraft(Context c)throws Exception{
  String name=c.getSharedPreferences("myvoice_state",0).getString("last_saved_file","");
  if(!name.matches("[0-9]+_[a-f0-9-]+\\.wav"))return new JSONObject();
  File f=new File(c.getNoBackupFilesDir(),"myvoice_capture/"+name);if(!f.isFile())return new JSONObject();
  String id=recordingId(f);File target=new File(dir(c),id+".json");if(!target.isFile())return new JSONObject().put("id",id);
  return new JSONObject().put("id",id).put("all",draft(target)).put("own",candidateDraft(c,target));
 }
 static boolean processSaved(Context c)throws Exception{
  if(com.juhyeon.familyjourney.MyVoiceRecorderService.isRecording()||!MyVoiceModel.available(c))return false;
  String name; synchronized(SAVE_LOCK){LinkedHashSet<String> q=saveQueue(c);if(q.isEmpty())return false;name=q.iterator().next();}
  File f=new File(c.getNoBackupFilesDir(),"myvoice_capture/"+name);if(f.isFile()){
   String id=recordingId(f);File target=new File(dir(c),id+".json");
   if(!target.isFile()){
    prefs(c).edit().putString("save_transcript_status","전사 중").putString("active_saved_id1015",id).apply();
    synchronized(FILE_LOCK){oneInternal(c,f,true,true);}
    if(!target.isFile())return true; // Keep queue entry until the final draft is atomically committed.
   }
   prefs(c).edit().remove("fail_"+id).remove("active_saved_id1015").remove("last_error").apply();
  }
  synchronized(SAVE_LOCK){LinkedHashSet<String> q=saveQueue(c);q.remove(name);HostPlan.require(prefs(c).edit().putString("saved_transcript_queue893",new JSONArray(q).toString()).putString("save_transcript_status",q.isEmpty()?"전사 완료":"다음 구간 전사 대기").commit(),"SAVE_FAILED");}
  HostGptInbox.collect(c);if(HostGptInbox.historyEnabled(c))HostGptInbox.registerHistorical(c);if(HostAiJob.automaticAllowed(c))HostAiJob.schedule(c);if(f.isFile())try{VoiceDialogue937.enqueue(c,recordingId(f));}catch(Exception ignored){}return true;
 }
 static File[] recordings(Context c){
  ArrayList<File> fs=new ArrayList<>();File[] a=new File(c.getNoBackupFilesDir(),"myvoice_capture").listFiles((d,n)->n.endsWith(".wav")),b=new File(c.getNoBackupFilesDir(),"moa_my_voice_v1").listFiles((d,n)->n.matches("[a-f0-9]{64}\\.(m4a|mp3|wav|flac|ogg|audio)"));
  if(a!=null)Collections.addAll(fs,a);if(b!=null)Collections.addAll(fs,b);fs.removeIf(f->!f.isFile());fs.sort((x,y)->Long.compare(y.lastModified(),x.lastModified()));return fs.toArray(new File[0]);
 }
 private static final Map<String,String> metricHashes=new LinkedHashMap<>();
 private static synchronized String metricHash(File f)throws Exception{
  String key=f.getAbsolutePath()+":"+f.length()+":"+f.lastModified(),id=metricHashes.get(key);if(id==null){id=hash(f);if(metricHashes.size()>=2048)metricHashes.clear();metricHashes.put(key,id);}return id;
 }
 static boolean pending959(Context c,String id)throws Exception{return !new File(dir(c),id+".json").isFile()&&prefs(c).getInt("fail_"+id,0)<3;}
 static long midnight959(long now){Calendar midnight=Calendar.getInstance();midnight.setTimeInMillis(now);midnight.set(Calendar.HOUR_OF_DAY,0);midnight.set(Calendar.MINUTE,0);midnight.set(Calendar.SECOND,0);midnight.set(Calendar.MILLISECOND,0);return midnight.getTimeInMillis();}
 static boolean studyBucket959(JSONObject row,String bucket,long now,long midnight){return "today".equals(bucket)?row.optLong("createdAt",0)>=midnight&&row.optLong("createdAt",0)<=now:"due".equals(bucket)&&row.optLong("due",Long.MAX_VALUE)<=now;}
 static JSONArray metricRows959(Context c,String bucket)throws Exception{JSONArray result=new JSONArray();if("pending".equals(bucket)){Set<String> seen=new HashSet<>();for(File f:recordings(c)){String id=metricHash(f);if(seen.add(id)&&pending959(c,id))result.put(new JSONObject().put("id",id).put("time",f.lastModified()).put("file",f.getName()));}}else if("today".equals(bucket)||"due".equals(bucket)){long now=System.currentTimeMillis(),midnight=midnight959(now);JSONArray cards=HostStudy.cards(c);for(int i=0;i<cards.length();i++){JSONObject row=cards.getJSONObject(i);if(studyBucket959(row,bucket,now,midnight))result.put(row);}}return result;}
 static JSONObject metrics(Context c)throws Exception{
  int pending=0,failed=0,complete=0;Set<String> seen=new HashSet<>();
  for(File f:recordings(c)){String id=metricHash(f);if(!seen.add(id))continue;if(new File(dir(c),id+".json").isFile())complete++;else if(pending959(c,id))pending++;else failed++;}
  JSONArray cards=HostStudy.cards(c);int due=0,today=0;long now=System.currentTimeMillis();long midnight=midnight959(now);
  for(int i=0;i<cards.length();i++){JSONObject row=cards.getJSONObject(i);if(studyBucket959(row,"due",now,midnight))due++;if(studyBucket959(row,"today",now,midnight))today++;}
  return new JSONObject().put("pending",pending).put("failed",failed).put("complete",complete).put("today",today).put("saved",cards.length()).put("due",due).put("review",drafts(c).length).put("error",prefs(c).getString("last_error",""));
 }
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
 static void one(Context c,File f,boolean manual)throws Exception{synchronized(FILE_LOCK){oneInternal(c,f,manual);}}
 static void oneInternal(Context c,File f,boolean manual)throws Exception{oneInternal(c,f,manual,!manual);}
 static void oneInternal(Context c,File f,boolean manual,boolean bounded)throws Exception{
  String id=hash(f);File target=new File(dir(c),id+".json"),partial=new File(dir(c),id+".progress");if(target.isFile())return;
  JSONObject checkpoint=partial.isFile()?read(partial):new JSONObject().put("id",id).put("source",f.getName()).put("parts",new JSONArray()).put("next",0);
  JSONArray parts=checkpoint.getJSONArray("parts");int[] index={0},done={0};long[] offset={0};
  Uri u=Uri.fromFile(f);boolean local=localCapture(c,u);
  // A completed legacy whole-file checkpoint must not be interpreted as a new slice index.
  boolean sliced=local&&(checkpoint.optInt("sliceVersion")==1015||checkpoint.getInt("next")==0);
  if(sliced)checkpoint.put("sliceVersion",1015);
  MyVoicePcmDecoder.Consumer consumer=wav->{
   if((!manual&&!enabled(c))||Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");
   int k=index[0]++;if(k<checkpoint.getInt("next"))return;if(bounded&&done[0]>=1)throw new ContinueLater();
   JSONArray a=infer(c,wav);try{if(!HostGptInbox.full(c))HostOwnerVoice.score(c,wav,a);}catch(Exception|LinkageError e){for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);x.put("speaker","unknown").put("verified",false);x.remove("ownerSimilarity");x.remove("ownerMinSimilarity");x.remove("ownerProfileRevision");}}if((!manual&&!enabled(c))||Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");for(int i=0;i<a.length();i++){JSONObject segment=a.getJSONObject(i);String text=segment.getString("text").trim();if(!text.isEmpty())parts.put(new JSONObject().put("chunk",k).put("startMs",segment.getLong("startMs")).put("endMs",segment.getLong("endMs")).put("sourceStartMs",(sliced?offset[0]:local?0:k*300000L)+segment.getLong("startMs")).put("sourceEndMs",(sliced?offset[0]:local?0:k*300000L)+segment.getLong("endMs")).put("speaker",segment.optString("speaker","unknown")).put("verified",false).put("text",text).put("ownerSimilarity",segment.has("ownerSimilarity")?segment.get("ownerSimilarity"):JSONObject.NULL).put("ownerProfileRevision",segment.optString("ownerProfileRevision","")));}
   checkpoint.put("next",k+1);write(partial,checkpoint);done[0]++;
  };
  try{
   if(sliced)VoiceSlice1015.each(f,c.getCacheDir(),(wav,ms)->{offset[0]=ms;consumer.accept(wav);});
   else if(local)consumer.accept(f);else MyVoicePcmDecoder.decode(c,u,consumer);
  }catch(ContinueLater e){return;}
  if((!manual&&!enabled(c))||Thread.currentThread().isInterrupted())throw new IOException("CANCELLED");checkpoint.put("stage",parts.length()==0?"no_speech":"review_required");write(target,checkpoint);partial.delete();
 }
 static String analyzeSelected(Context c,Uri u,boolean ownerOnly)throws Exception{
  if(u==null||!"file".equals(u.getScheme())||u.getPath()==null)throw new IOException("SELECT_RECORDING_FIRST");
  File f=new File(u.getPath()).getCanonicalFile();
  File imp=new File(c.getNoBackupFilesDir(),"moa_my_voice_v1").getCanonicalFile();
  if(!f.isFile()||f.getName().endsWith(".partial")||!(localCapture(c,u)||imp.equals(f.getParentFile())))throw new IOException("LOCAL_RECORDING_REQUIRED");
  synchronized(FILE_LOCK){
   String id=hash(f);File target=new File(dir(c),id+".json");
   oneInternal(c,f,true);
   if(!target.isFile())throw new IOException("ANALYSIS_INCOMPLETE");
   if(ownerOnly){if(HostOwnerVoice.currentRevision(c).isEmpty())throw new IOException("OWNER_PROFILE_3_REQUIRED");return candidateDraft(c,target);}
   return draft(target);
  }
 }
 static JSONObject result(Context c,Uri u)throws Exception{
  String all=analyzeSelected(c,u,false);
  if(HostGptInbox.full(c))return new JSONObject().put("all",all).put("own",all).put("profileError","");String own="",profileError="";
  try{own=analyzeSelected(c,u,true);}catch(IOException e){profileError=String.valueOf(e.getMessage());}
  return new JSONObject().put("all",all).put("own",own).put("profileError",profileError);
 }
 static boolean process(Context c)throws Exception{
  if(!enabled(c)||com.juhyeon.familyjourney.MyVoiceRecorderService.isRecording())return false;collect(c);HostGptInbox.collect(c);if(HostGptInbox.historyEnabled(c))HostGptInbox.registerHistorical(c);if(HostAiJob.automaticAllowed(c))HostAiJob.schedule(c);if(HostOfflineEnglish.processOne(c))return true;if(!MyVoiceModel.available(c))return false;
  try{MyVoiceModel.verifiedVad(c);}catch(IOException e){prefs(c).edit().putString("last_error",e.getMessage()).commit();return false;}
  ArrayList<File> fs=new ArrayList<>(Arrays.asList(recordings(c)));fs.sort(Comparator.comparingLong(File::lastModified));
  for(File f:fs){if(!enabled(c)||Thread.currentThread().isInterrupted())return false;if(!f.isFile())continue;String id=hash(f);if(new File(dir(c),id+".json").isFile()||prefs(c).getInt("fail_"+id,0)>=3)continue;
   if(com.juhyeon.familyjourney.MyVoiceRecorderService.isRecording())return false;
   try{one(c,f,false);prefs(c).edit().remove("fail_"+id).remove("last_error").commit();return true;}catch(Exception e){if(Thread.currentThread().isInterrupted()||!enabled(c))return false;String code=e.getMessage();
    if(Arrays.asList("MODEL_REQUIRED","MODEL_SHA_MISMATCH","VAD_MODEL_REQUIRED","VAD_SHA_MISMATCH","CANCELLED").contains(code)){prefs(c).edit().putString("last_error",code).commit();return false;}
    prefs(c).edit().putInt("fail_"+id,prefs(c).getInt("fail_"+id,0)+1).putString("last_error",code!=null&&code.matches("[A-Z_0-9]+")?code:"LOCAL_PROCESS_FAILED").commit();}break;
  }
  return false;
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
 static String retryPending1015(Context c,String id)throws Exception{
  if(!id.matches("[a-f0-9]{64}"))return "녹음 확인 필요";
  if(new File(dir(c),id+".json").isFile())return "이미 전사 완료";
  for(File f:recordings(c))if(id.equals(recordingId(f))){
   if(!MyVoiceModel.available(c))return "한국어 음성 인식 모델 확인 필요";
   prefs(c).edit().remove("fail_"+id).apply();
   if(localCapture(c,Uri.fromFile(f))){noteSaved(c,f.getName());kickAfterSave(c);return "원본·완료 구간 유지 · 전사 재등록";}
   if(!enabled(c))return "기기 내 자동 전사 설정 확인 필요";
   kick(c);return "원본·완료 구간 유지 · 전사 재등록";
  }
  return "원본 녹음 확인 필요";
 }
 static String pendingStatus1015(Context c,String id)throws Exception{
  File partial=new File(dir(c),id+".progress");
  String base=partial.isFile()?"한국어 전사 중 · "+read(partial).optInt("next")+"개 내부 구간 저장":"한국어 전사 대기";
  if(id.equals(prefs(c).getString("active_saved_id1015",""))){
   String reason=prefs(c).getString("save_transcript_status","");
   if(reason.matches("[A-Z_0-9]+"))base+=" · "+reason;
  }
  return base;
 }
 @Override public boolean onStartJob(JobParameters p){
  if(p.getJobId()!=SAVE_ID&&!enabled(this))return false;
  if(run1015!=null){
   if(p.getJobId()==SAVE_ID)main1015.postDelayed(()->kickAfterSave(getApplicationContext()),5000);
   return false;
  }
  final Run1015 run=new Run1015(p);run1015=run;
  EXEC.execute(()->{
   boolean progressed=false,retry=false;synchronized(run){run.thread=Thread.currentThread();}
   try{
    if(run.stopped)return;
    if(p.getJobId()==SAVE_ID){
     long deadline=android.os.SystemClock.elapsedRealtime()+90000L;
     for(int i=0;i<4&&!run.stopped&&!Thread.currentThread().isInterrupted();i++){
      boolean one=processSaved(this);progressed|=one;
      if(!one||android.os.SystemClock.elapsedRealtime()>=deadline)break;
     }
    }else progressed=process(this);
   }catch(Exception|LinkageError e){
    String code=e.getMessage();
    if(!run.stopped){
     String safe=code!=null&&code.matches("[A-Z_0-9]+")?code:"LOCAL_JOB_FAILED";
     prefs(this).edit().putString(p.getJobId()==SAVE_ID?"save_transcript_status":"last_error",safe).commit();
     retry=p.getJobId()==SAVE_ID&&(safe.endsWith("CANCELLED")||safe.equals("SEGMENT_CHECKPOINT"));
    }
   }finally{
    synchronized(run){run.thread=null;}Thread.interrupted();
    final boolean more=progressed,again=retry;
    main1015.post(()->{
     if(run1015!=run)return;run1015=null;
     if(!run.stopped)jobFinished(p,again);
     if(more&&!again&&!run.stopped)main1015.postDelayed(()->{Context c=getApplicationContext();kickAfterSave(c);if(enabled(c))kick(c);},1000);
    });
   }
  });return true;
 }
 @Override public boolean onStopJob(JobParameters p){
  Run1015 run=run1015;
  if(run!=null&&run.params.getJobId()==p.getJobId()){
   synchronized(run){run.stopped=true;Thread thread=run.thread;if(thread!=null)thread.interrupt();}
   if(p.getJobId()==SAVE_ID){
    int reason=android.os.Build.VERSION.SDK_INT>=31?p.getStopReason():-1;
    prefs(this).edit().putString("save_transcript_status","SYSTEM_STOP_"+(reason<0?"UNKNOWN":reason)).apply();
   }
   if(p.getJobId()!=SAVE_ID)HostOfflineEnglish.cancel();
  }
  return p.getJobId()==SAVE_ID||enabled(this);
 }
}
