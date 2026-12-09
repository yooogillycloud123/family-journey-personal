package com.juhyeon.familyjournea.myvoice;
import android.app.job.*;
import android.content.*;
import org.json.*;
import java.util.concurrent.*;
import java.io.IOException;
public final class HostAiJob extends JobService{
 private static final int ID=386729;
 private static final Object RUN=new Object();
 private static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
 private volatile Future<?> future;
 public static void schedule(Context c)throws Exception{if(!automaticAllowed(c)){cancel(c);return;}JobScheduler s=c.getSystemService(JobScheduler.class);if(s.getPendingJob(ID)==null)HostPlan.require(s.schedule(new JobInfo.Builder(ID,new ComponentName(c,HostAiJob.class)).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setRequiresBatteryNotLow(true).setRequiresCharging(true).setPersisted(true).setPeriodic(15*60*1000L).build())==JobScheduler.RESULT_SUCCESS,"SCHEDULE_FAILED");}
 public static void cancel(Context c){c.getSystemService(JobScheduler.class).cancel(ID);}
 /** No automatic cloud traffic until a supported account-specific no-credit gate is verified. */
 static boolean automaticAllowed(Context c){try{HostPlan p=new HostPlan(c);return p.verified(p.account())&&!p.chosenModel().isEmpty();}catch(Exception e){return false;}}
 public static String runOne(Context c)throws Exception{if(!automaticAllowed(c))return "PLUS_COST_VERIFICATION_REQUIRED";synchronized(RUN){HostStudy.recover(c);HostPlan p=new HostPlan(c);String a=p.account();if(!p.verified(a))return "PLAN_SETTINGS_CONFIRMATION_REQUIRED";HostGptInbox.dispatch(c,a,p.chosenModel());JSONObject job=HostStudy.claim(c,a);if(job==null)return "NO_DUE_JOB";String id=job.getString("id");try{if(!p.verified(a))throw new IOException("PLAN_PAUSED");if(!HostGptInbox.authorized(c,job))throw new IOException("PLAN_OWNER_REVIEW_REQUIRED");String result=p.generate(a,job.getString("model"),job.getString("text"),()->{HostPlan.require(p.verified(a),"PLAN_PAUSED");HostPlan.require(HostGptInbox.authorized(c,job),"PLAN_OWNER_REVIEW_REQUIRED");});HostStudy.commit(c,id,result);return "COMMITTED";}catch(Exception e){String code=e.getMessage();if(code==null||!code.matches("[A-Z_0-9]+"))code="RESPONSE_UNKNOWN";HostStudy.fail(c,id,code);return code;}}}
 @Override public boolean onStartJob(JobParameters p){if(!automaticAllowed(this))return false;if(future!=null&&!future.isDone())return false;future=EXEC.submit(()->{try{runOne(this);}catch(Exception ignored){}finally{if(!Thread.currentThread().isInterrupted())jobFinished(p,false);}});return true;}
 @Override public boolean onStopJob(JobParameters p){Future<?> f=future;if(f!=null)f.cancel(true);return false;}
}
