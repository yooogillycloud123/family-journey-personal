package com.juhyeon.familyjournea.myvoice;
import android.app.job.*;
import android.content.*;
import android.net.*;
import org.json.*;
import java.util.concurrent.*;
import java.io.IOException;
public final class HostAiJob extends JobService{
 private static final int ID=386729,IMMEDIATE=386732;
 private static final Object RUN=new Object();
 private static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
 private volatile Future<?> future;
 private static JobInfo.Builder builder(Context c,int id){
  JobInfo.Builder b=new JobInfo.Builder(id,new ComponentName(c,HostAiJob.class)).setRequiresBatteryNotLow(true).setRequiresCharging(!HostGptInbox.full(c)&&GalleryPlanBridge.charge(c)).setPersisted(true);
  if(GalleryPlanBridge.wifi(c))b.setRequiredNetwork(new NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build());else b.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);
  return b;
 }
 public static void schedule(Context c)throws Exception{
  if(!automaticAllowed(c)){cancel(c);return;}
  JobScheduler s=c.getSystemService(JobScheduler.class);
  JobInfo old=s.getPendingJob(ID);if(old==null||!old.getService().equals(new ComponentName(c,HostAiJob.class))||old.isRequireCharging()!=(!HostGptInbox.full(c)&&GalleryPlanBridge.charge(c)))HostPlan.require(s.schedule(builder(c,ID).setPeriodic(15*60*1000L).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");
  kick(c);
 }
 static void kick(Context c)throws Exception{
  String a=new HostPlan(c).readyAccount();if(a.isEmpty())return;
  long due=HostGptInbox.hasReady(c)?0:HostStudy.nextDue(c,a);if(due==Long.MAX_VALUE)return;due=Math.max(due,VoiceRecovery953.accountDue(c,a));
  JobScheduler s=c.getSystemService(JobScheduler.class);JobInfo old=s.getPendingJob(IMMEDIATE);if(old!=null){if(old.isRequireCharging()==(!HostGptInbox.full(c)&&GalleryPlanBridge.charge(c)))return;s.cancel(IMMEDIATE);}
  long delay=Math.max(1000,Math.min(21600000L,due-System.currentTimeMillis()));
  HostPlan.require(s.schedule(builder(c,IMMEDIATE).setMinimumLatency(delay).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");
 }
 public static void cancel(Context c){JobScheduler s=c.getSystemService(JobScheduler.class);s.cancel(ID);s.cancel(IMMEDIATE);}
 static boolean automaticAllowed(Context c){return !new HostPlan(c).readyAccount().isEmpty();}
 static void status(Context c,String code){HostGptInbox.prefs(c).edit().putString("last_run889",code).apply();}
 public static String runOne(Context c)throws Exception{
  if(!automaticAllowed(c))return "PLUS_COST_VERIFICATION_REQUIRED";
  synchronized(RUN){
   HostStudy.recover(c);HostPlan p=new HostPlan(c);String a,ready=p.readyAccount();if(ready.isEmpty())return "PLUS_COST_VERIFICATION_REQUIRED";if(VoiceRecovery953.accountDue(c,ready)>System.currentTimeMillis()){status(c,"WAIT_ENGINE_RETRY");return "WAIT_ENGINE_RETRY";}try{a=p.account();VoiceRecovery953.accountReady(c);}catch(Exception e){String code=GalleryPlanContract.safeError(e.getMessage(),true);VoiceAi943Diag.save(c,"PREFLIGHT_ACCOUNT",e);if(VoiceRecovery953.safeCode(code))VoiceRecovery953.accountFailed(c,ready);status(c,code);return code;}
   if(!p.verified(a)){status(c,"PLAN_ACCOUNT_CHANGED");return "PLAN_ACCOUNT_CHANGED";}
   HostStudy.reconcile953(c,a);if(HostGptInbox.full(c))HostGptInbox.collectFull(c);HostGptInbox.dispatch(c,a,p.chosenModel());
   JSONObject job=HostStudy.claim(c,a);if(job==null){String state=HostStudy.idleState(c,a);status(c,state);return state;}
   String id=job.getString("id");status(c,"SENDING");final boolean[] sent949={false};
   try{
    if(!p.verified(a))throw new IOException("PLAN_PAUSED");if(!HostGptInbox.authorized(c,job))throw new IOException("PLAN_OWNER_REVIEW_REQUIRED");
    HostPlan.SendGate gate=()->{HostPlan.require(p.verified(a),"PLAN_PAUSED");HostPlan.require(HostGptInbox.authorized(c,job),"PLAN_OWNER_REVIEW_REQUIRED");HostStudy.markSendStarted933(c,id);sent949[0]=true;};
    if(job.optBoolean("repair1007")){
     VoiceRepair1007.Step step=VoiceRepair1007.next(job);if(step==null){String ready1009=HostStudy.finishRecovery1009(c,id);HostStudy.commit(c,id,ready1009);status(c,"COMMITTED");return "COMMITTED";}VoiceTransport1009.begin(step.stream);
     String result=p.generate(a,job.getString("model"),step.input,step.instruction,gate);
     String all=HostStudy.saveRecoveryStep1007(c,id,step,result);
     if(all==null){status(c,"RECOVERY_PROGRESS");return "RECOVERY_PROGRESS";}
     HostStudy.commit(c,id,all);status(c,"COMMITTED");return "COMMITTED";
    }
    VoiceTransport1009.begin(true); // Same authorized SSE request; validate the completed response on the normal path too.
     String result=p.generate(a,job.getString("model"),job.getString("text"),gate);
    HostStudy.stageResponse933(c,id,result);HostStudy.commit(c,id,result);status(c,"COMMITTED");return "COMMITTED";
   }catch(Exception e){if(!(e.getCause()!=null&&"RESPONSE_UNKNOWN".equals(e.getMessage())))VoiceAi943Diag.save(c,"AI_JOB",e);String code=e.getMessage();if(code==null||!code.matches("[A-Z_0-9]+"))code="RESPONSE_UNKNOWN";if(HostStudy.responsePending933(c,id)){status(c,"LOCAL_SAVE_PENDING");return "LOCAL_SAVE_PENDING";}if("PLAN_LIMIT".equals(code))p.pause();android.app.KeyguardManager kg=c.getSystemService(android.app.KeyguardManager.class);String lock=(kg!=null&&kg.isDeviceLocked())?"LOCKED":"UNLOCKED";String diag=(sent949[0]?"AFTER_SEND_GATE_":"PREFLIGHT_")+VoiceAi943Diag.classify(e)+"_"+lock;HostStudy.fail949(c,id,code,diag);status(c,code);return code;}finally{VoiceTransport1009.end();}
  }
 }
 @Override public boolean onStartJob(JobParameters p){
  if(!automaticAllowed(this))return false;
  if(future!=null&&!future.isDone())return false;
  future=EXEC.submit(()->{String result="";try{long deadline=android.os.SystemClock.elapsedRealtime()+90000L;for(int i=0;i<4&&!Thread.currentThread().isInterrupted();i++){result=runOne(this);if(!java.util.Arrays.asList("COMMITTED","RECOVERY_PROGRESS","RESPONSE_UNKNOWN","INVALID_CARD","INVALID_CARD_TRANSLATION").contains(result)||android.os.SystemClock.elapsedRealtime()>=deadline||!automaticAllowed(this))break;}}catch(Exception e){status(this,"LOCAL_QUEUE_FAILED");}
   finally{if(!Thread.currentThread().isInterrupted()){
    jobFinished(p,false);
    if(automaticAllowed(this)&&!result.isEmpty()&&!java.util.Arrays.asList("PLAN_ACCOUNT_CHANGED","PLAN_AUTH_REQUIRED","PLAN_NOT_ELIGIBLE","PLAN_PAUSED","PLAN_LIMIT").contains(result)){
     Context c=getApplicationContext();new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(()->{try{kick(c);}catch(Exception e){status(c,"SCHEDULE_FAILED");}},250);
    }
   }}
  });return true;
 }
 @Override public boolean onStopJob(JobParameters p){Future<?> f=future;if(f!=null)f.cancel(true);return automaticAllowed(this);}
}
