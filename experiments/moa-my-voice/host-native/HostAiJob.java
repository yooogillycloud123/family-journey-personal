package com.juhyeon.familyjournea.myvoice;
import android.app.job.*;
import android.content.*;
import android.net.*;
import android.os.*;
import org.json.*;
import java.util.concurrent.*;
import java.io.IOException;
public final class HostAiJob extends JobService{
 private static final int ID=386729, NOW=386732;
 private static final Object RUN=new Object();
 private static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
 private volatile Future<?> future;private volatile Thread jobThread;
 private static JobInfo.Builder constraints(Context c,int id){
  JobInfo.Builder b=new JobInfo.Builder(id,new ComponentName(c,HostAiJob.class)).setRequiresBatteryNotLow(true).setPersisted(true);
  if(HostGalleryEngine889.selected(c)){
   b.setRequiresCharging(HostGalleryEngine889.charge(c));
   if(HostGalleryEngine889.wifi(c))b.setRequiredNetwork(new NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build());else b.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);
  }else b.setRequiresCharging(true).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);return b;
 }
 public static void schedule(Context c)throws Exception{
  if(!automaticAllowed(c)){cancel(c);return;}JobScheduler s=c.getSystemService(JobScheduler.class);
  if(s.getPendingJob(ID)==null)HostPlan.require(s.schedule(constraints(c,ID).setPeriodic(15*60*1000L).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");
  if(HostGalleryEngine889.selected(c)&&HostGptInbox.galleryWork(c,HostGalleryEngine889.account(c)))kick(c,1000);
 }
 private static void kick(Context c,long delay)throws Exception{
  if(!automaticAllowed(c))return;JobScheduler s=c.getSystemService(JobScheduler.class);
  if(s.getPendingJob(NOW)==null)HostPlan.require(s.schedule(constraints(c,NOW).setMinimumLatency(delay).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");
 }
 public static void refresh(Context c)throws Exception{JobScheduler s=c.getSystemService(JobScheduler.class);s.cancel(ID);s.cancel(NOW);schedule(c);}
 public static void cancel(Context c){JobScheduler s=c.getSystemService(JobScheduler.class);s.cancel(ID);s.cancel(NOW);}
 static boolean legacyAllowed(Context c){try{HostPlan p=new HostPlan(c);return p.verified(p.account())&&!p.chosenModel().isEmpty();}catch(Exception e){return false;}}
 static boolean automaticAllowed(Context c){return HostGalleryEngine889.selected(c)?HostGalleryEngine889.confirmed(c):HostGalleryEngine889.legacy(c)&&legacyAllowed(c);}
 public static String runOne(Context c)throws Exception{
  if(!HostGalleryEngine889.selected(c))return HostGalleryEngine889.legacy(c)?legacyOne(c):"ENGINE_OFFLINE_SELECTED";
  if(!HostGalleryEngine889.confirmed(c))return "GALLERY_ONE_TIME_CONFIRMATION";
  synchronized(RUN){
   String account=HostGalleryEngine889.account(c);HostStudy.recover(c);
   if(!HostGptInbox.galleryWork(c,account))return "NO_DUE_JOB";
   String outcome;
   try(HostGalleryEngine889 e=HostGalleryEngine889.open(c)){
    if(!account.equals(e.account))throw new IOException("GALLERY_ACCOUNT_CHANGED");
    HostGptInbox.prepareGallery(c,account);HostGptInbox.dispatch(c,account,e.model);
    JSONObject job=HostStudy.claim(c,account);if(job==null)return "NO_DUE_JOB";
    String id=job.getString("id");
    try{String raw=e.generate(job);HostStudy.commit(c,id,raw);outcome="COMMITTED";}
    catch(Exception ex){String code=ex.getMessage();if(code==null||!code.matches("[A-Z_0-9]+"))code="GALLERY_REQUEST_UNKNOWN";HostStudy.fail(c,id,code);outcome=code;}
   }catch(Exception e){outcome=e.getMessage();if(outcome==null||!outcome.matches("[A-Z_0-9]+"))outcome="GALLERY_CONNECTION_REQUIRED";}
   HostGalleryEngine889.status(c,outcome);return outcome;
  }
 }
 private static String legacyOne(Context c)throws Exception{if(!legacyAllowed(c))return "PLUS_COST_VERIFICATION_REQUIRED";synchronized(RUN){HostStudy.recover(c);HostPlan p=new HostPlan(c);String a=p.account();if(!p.verified(a))return "PLAN_SETTINGS_CONFIRMATION_REQUIRED";HostGptInbox.dispatch(c,a,p.chosenModel());JSONObject job=HostStudy.claim(c,a);if(job==null)return "NO_DUE_JOB";String id=job.getString("id");try{if(!p.verified(a))throw new IOException("PLAN_PAUSED");if(!HostGptInbox.authorized(c,job))throw new IOException("PLAN_OWNER_REVIEW_REQUIRED");String result=p.generate(a,job.getString("model"),job.getString("text"),()->{HostPlan.require(p.verified(a),"PLAN_PAUSED");HostPlan.require(HostGptInbox.authorized(c,job),"PLAN_OWNER_REVIEW_REQUIRED");});HostStudy.commit(c,id,result);return "COMMITTED";}catch(Exception e){String code=e.getMessage();if(code==null||!code.matches("[A-Z_0-9]+"))code="RESPONSE_UNKNOWN";HostStudy.fail(c,id,code);return code;}}}

 @Override public boolean onStartJob(JobParameters p){
  if(!automaticAllowed(this))return false;if(future!=null&&!future.isDone())return false;
  future=EXEC.submit(()->{jobThread=Thread.currentThread();String result="";
   try{result=runOne(this);}catch(Exception e){HostGalleryEngine889.status(this,"GALLERY_JOB_FAILED");}
   finally{jobThread=null;if(!Thread.currentThread().isInterrupted()){jobFinished(p,false);
    if(HostGalleryEngine889.selected(this)&&("COMMITTED".equals(result)||"GALLERY_BUSY".equals(result))){
     Context c=getApplicationContext();long delay="COMMITTED".equals(result)?1000:30000;
     new Handler(Looper.getMainLooper()).postDelayed(()->{try{if(HostGptInbox.galleryWork(c,HostGalleryEngine889.account(c)))kick(c,1000);}catch(Exception ignored){}},delay);
    }
   }}
  });return true;
 }
 @Override public boolean onStopJob(JobParameters p){Thread t=jobThread;if(t!=null)HostGalleryEngine889.cancelFor(t);Future<?> f=future;if(f!=null)f.cancel(true);return false;}
}