package com.moa.r807gate;
import android.app.*;
import android.app.job.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.os.*;
import android.util.Log;
public class MoaStudyJob785 extends JobService {
    static final Handler MAIN=new Handler(Looper.getMainLooper());
    static MoaRelayHost8 relayPending;
    static MoaStudyJob785 relayService,live;
    static final String RELAY_ACTION="com.juhyeon.familyjournea.RELAY805";
    static boolean startRelay805(Activity a,MoaRelayHost8 owner){
        if(relayPending!=null||relayService!=null||live!=null||a==null||a.isFinishing()||a.isDestroyed()||!owner.granted805())return false;
        // Reserve the approved owner before waiting for the Activity's dialog focus to return.
        // Dialog.dismiss() is asynchronous: checking focus inline falsely rejects valid consent.
        relayPending=owner;
        MAIN.post(()->launchRelay807(a,owner,SystemClock.elapsedRealtime()+5000L));
        return true;
    }
    private static void launchRelay807(Activity a,MoaRelayHost8 owner,long deadline){
        if(relayPending!=owner)return;
        if(!owner.granted805()){relayPending=null;return;}
        if(a.isFinishing()||a.isDestroyed()){failLaunch807(owner,"LOCAL_WORKER_ACTIVITY_GONE");return;}
        if(relayService!=null||live!=null){failLaunch807(owner,"SOL_WRITER_BUSY");return;}
        if(!a.hasWindowFocus()){
            if(SystemClock.elapsedRealtime()>=deadline){failLaunch807(owner,"LOCAL_WORKER_FOCUS_TIMEOUT");return;}
            MAIN.postDelayed(()->launchRelay807(a,owner,deadline),100L);return;
        }
        try{
            ComponentName started=a.startForegroundService(new Intent(a,MoaStudyJob785.class).setAction(RELAY_ACTION));
            if(started==null)failLaunch807(owner,"LOCAL_WORKER_COMPONENT_MISSING");
        }catch(SecurityException e){failLaunch807(owner,"LOCAL_WORKER_START_SECURITY");}
        catch(Exception e){failLaunch807(owner,"ForegroundServiceStartNotAllowedException".equals(e.getClass().getSimpleName())?"LOCAL_WORKER_START_OS_RESTRICTED":"LOCAL_WORKER_START_EXCEPTION");}
    }
    private static void failLaunch807(MoaRelayHost8 owner,String code){
        if(relayPending!=owner)return;
        relayPending=null;owner.serviceFailed807(code);
    }

    @Override public boolean onStartJob(JobParameters p){return false;}
    @Override public boolean onStopJob(JobParameters p){return false;}
    @Override public int onStartCommand(Intent i,int flags,int startId){
      try {
        if(i==null||!RELAY_ACTION.equals(i.getAction())||relayPending==null||!relayPending.granted805())throw new IllegalStateException("missing approved owner");
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("relay","Relay test",NotificationManager.IMPORTANCE_LOW));
        startForeground(789071,new Notification.Builder(this,"relay").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("MOA startup test").build(),ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
        relayPending=null;relayService=this;
        Log.i("MOA_GATE","SERVICE_FOREGROUND_PASS");
        MAIN.postDelayed(()->{stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();},3000);
      }catch(Exception e){Log.e("MOA_GATE","FAIL_SERVICE "+e.getClass().getSimpleName());stopSelf();}
      return START_NOT_STICKY;
    }
}
class MoaRelayHost8 {boolean granted805(){return true;}void serviceFailed807(String code){Log.e("MOA_GATE","FAIL_LAUNCH "+code);}}
