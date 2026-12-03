package com.juhyeon.familyjournea.ai;

import android.app.*;
import android.app.job.*;
import android.content.*;
import android.content.pm.ServiceInfo;
import android.net.*;
import android.os.*;
import android.webkit.*;
import java.io.*;
import java.util.Collections;
import org.json.*;

/** One worker, two legal Android execution modes. A visible user's enabled auto-study
 * starts a notification-backed dataSync service; persisted constrained jobs recover it
 * when the OS permits. No new account, media store, or external service. */
public final class MoaStudyJob785 extends JobService {
    private static final int JOB=785071, WATCH=785072, AUTO_JOB815=785073, NOTICE=789071;
    private static final java.util.concurrent.atomic.AtomicBoolean AUTO_LOCK815=new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final String PREF="moa.study.scheduler.v785", CHANNEL="moa.study.v789";
    private static final String PAGE="https://familyjourney.local/__moa_study785/index.html";
    private static final String SCRIPT="https://familyjourney.local/__moa_study785/inline.js";
    private static final long JOB_MAX=8*60*1000L, FG_MAX=45*60*1000L;
    private static final Handler MAIN=new Handler(Looper.getMainLooper());
    private static MoaStudyJob785 live;
    // Explicit photo consent; native foreground service owns the isolated worker.
    private static volatile MoaRelayHost8 relayPending;
    private static volatile MoaStudyJob785 relayService;
    private volatile MoaRelayHost8 relayOwner;
    private volatile WebView relayWeb;
    private long relayStarted;
    private JobParameters relayAutoParams815;
    private boolean relayAutoForeground819;
    private String relayAutoCode815="";
    private static final String RELAY_ACTION="com.juhyeon.familyjournea.RELAY805", RELAY_STOP="com.juhyeon.familyjournea.RELAY805_STOP";
    private static final String RELAY_PAGE="https://familyjourney.local/__moa_relay805/index.html";
    private static final String RELAY_SCRIPT="https://familyjourney.local/__moa_relay805/inline.js";
    static boolean startRelay805(Activity a,MoaRelayHost8 owner){
        if(relayPending!=null||relayService!=null||live!=null||solStarting809()||a==null||a.isFinishing()||a.isDestroyed()||!owner.granted805())return false;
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
    static boolean stopRelay805(){MoaRelayHost8 o=relayPending!=null?relayPending:relayService==null?null:relayService.relayOwner;if(o==null)return false;o.stop();return true;}
    static void releaseRelay805(MoaRelayHost8 o){
        if(relayPending==o)relayPending=null;
        if(relayService!=null&&relayService.relayOwner==o)relayService.cleanupRelay805(true);
    }
    static boolean ownsRelay805(MoaRelayHost8 o){return relayService!=null&&relayService.relayOwner==o&&relayService.relayWeb!=null;}
    private void cleanupRelay805(boolean initiatedByOwner){
        MoaRelayHost8 o=relayOwner;relayOwner=null;
        if(relayService==this)relayService=null;
        WebView w=relayWeb;relayWeb=null;
        if(w!=null){try{w.removeJavascriptInterface("MoaRelayNative805");w.stopLoading();w.destroy();}catch(Exception ignored){}}
        releaseWake();
        JobParameters auto=relayAutoParams815;relayAutoParams815=null;
        boolean autoFg=relayAutoForeground819;relayAutoForeground819=false;
        if(o!=null&&!initiatedByOwner)o.serviceLost805();
        if(auto!=null){
            final Context ctx=getApplicationContext();final long delay=nextAutoDelay815(o!=null&&!o.terminal819().isEmpty()?o.terminal819():relayAutoCode815);
            MAIN.post(()->{jobFinished(auto,false);MAIN.postDelayed(()->scheduleAuto815(ctx,delay),1000L);});
        }
        else {
            stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();
            if(autoFg){final Context ctx=getApplicationContext();final long delay=nextAutoDelay815(o!=null&&!o.terminal819().isEmpty()?o.terminal819():relayAutoCode815);MAIN.postDelayed(()->scheduleAuto815(ctx,delay),1000L);}
        }
    }
    private Notification relayNotice805(){
        Notification n=notice(relayAutoForeground819?"외부 AI 학습 연결 · 종료 가능":"외부 AI 사진 1장 학습 연결 · 종료 가능");
        Intent stop=new Intent(this,MoaStudyJob785.class).setAction(RELAY_STOP);
        PendingIntent pending=PendingIntent.getService(this,NOTICE+1,stop,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        return Notification.Builder.recoverBuilder(this,n).addAction(new Notification.Action.Builder(android.R.drawable.ic_menu_close_clear_cancel,"연결 종료",pending).build()).build();
    }
    private int beginRelay805(){
        MoaRelayHost8 owner=relayPending;relayPending=null;
        if(owner==null||!owner.granted805()||live!=null||relayService!=null){if(owner!=null)owner.serviceLost805();if(!active&&relayOwner==null)stopSelf();return START_NOT_STICKY;}
        relayAutoForeground819=owner.isAuto819();openRelay815(owner,true);return START_NOT_STICKY;
    }
    private void openRelay815(MoaRelayHost8 owner,boolean foregroundRelay){
        relayOwner=owner;relayService=this;relayStarted=SystemClock.elapsedRealtime();
        try{
            if(foregroundRelay){startForeground(NOTICE,relayNotice805(),ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);acquireWake();}
            WebView w=new WebView(getApplicationContext());relayWeb=w;if(owner.isAuto819()){w.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT,false);w.onResume();}WebSettings s=w.getSettings();
            s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setCacheMode(WebSettings.LOAD_NO_CACHE);
            w.setWebViewClient(new WebViewClient(){
                @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(RELAY_PAGE.equals(u)&&r.isForMainFrame()){
                    try(InputStream in=getAssets().open("web/moa-r785-worker.html")){String html=new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).replace("window.MoaBackground785=true;","window.MoaBackground785=true;window.MoaRelayWorker805=true;");return new WebResourceResponse("text/html","UTF-8",new ByteArrayInputStream(html.getBytes(java.nio.charset.StandardCharsets.UTF_8)));}catch(Exception e){return denied();}}
                    if(RELAY_SCRIPT.equals(u)&&!r.isForMainFrame())return asset("moa-r755-inline-ai.js","application/javascript");return denied();}
                @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !RELAY_PAGE.equals(r.getUrl().toString());}
                @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())MAIN.post(()->{if(v==relayWeb)failWorker807("LOCAL_WORKER_PAGE_ERROR");});}
                @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){MAIN.post(()->{if(v==relayWeb)failWorker807("LOCAL_WORKER_RENDER_GONE");});return true;}
            });
            w.addJavascriptInterface(new Object(){
                @JavascriptInterface public boolean scopePermitted815(String epoch){return owner.scopePermitted815(epoch);}
                @JavascriptInterface public void reply(String rid,String raw){
                if(rid==null||raw==null||raw.length()>8192)return;
                MAIN.post(()->{if(relayWeb==w&&relayOwner==owner&&RELAY_PAGE.equals(w.getUrl()))owner.reply805(rid,raw);});
            }},"MoaRelayNative805");
            w.loadUrl(RELAY_PAGE);awaitRelay805(owner,w);
            MAIN.postDelayed(()->{if(relayOwner==owner&&relayWeb==w&&!owner.workerStarted805())failWorker807("LOCAL_WORKER_READY_TIMEOUT");},22000);
        }catch(SecurityException e){failWorker807("LOCAL_WORKER_FOREGROUND_SECURITY");}
        catch(Exception e){failWorker807("LOCAL_WORKER_INIT_FAILED");}
    }
    private void failWorker807(String code){
        MoaRelayHost8 owner=relayOwner;
        cleanupRelay805(true);
        if(owner!=null)owner.serviceFailed807(code);
    }
    private void awaitRelay805(MoaRelayHost8 owner,WebView w){
        if(relayOwner!=owner||relayWeb!=w)return;
        if(!owner.granted805()){cleanupRelay805(false);return;}
        if(SystemClock.elapsedRealtime()-relayStarted>20000){failWorker807("LOCAL_WORKER_READY_TIMEOUT");return;}
        w.evaluateJavascript("!!(window.MoaInline755&&window.MoaInline755.relayWorkerReady805&&window.MoaInline755.relayWorkerReady805())",raw->{
            if(relayOwner!=owner||relayWeb!=w)return;
            if("true".equals(raw)){owner.workerReady805(w);return;}
            MAIN.postDelayed(()->awaitRelay805(owner,w),250);
        });
    }
    private static long startPending;
    private static boolean autoDialog815=false;
    private static final String AUTO_STATUS815="autoRelayStatus815";
    private static void configureExternal815(Context ctx,JSONObject j,Activity activity){
        String action=j.optString("externalAction815","");
        if(action.isEmpty())return;
        MoaAutorunScope815 scope=new MoaAutorunScope815(ctx);
        if("off".equals(action)){
            try{scope.revoke();}finally{cancelAuto815(ctx);}
            pref(ctx).edit().putString(AUTO_STATUS815,"AUTORUN_CONSENT_OFF").apply();return;
        }
        if(!"approve".equals(action)||!"claude".equals(j.optString("engine815")))return;
        if(activity==null||activity.isFinishing()||activity.isDestroyed()||!activity.hasWindowFocus()||autoDialog815)return;
        if(scope.snapshot().enabled){scheduleAuto815(ctx,1000L);return;}
        autoDialog815=true;
        final long requestedEpoch=scope.snapshot().epoch;
        // Only a trusted, visible native dialog records a user's scope consent.
        // Server remains independently probe/off/pilot gated; consent is not evidence of a successful provider run.
        AlertDialog d=new AlertDialog.Builder(activity).setTitle("Claude 자동 학습 · 최초 범위 승인")
            .setMessage("모아에 직접 등록한 미생성 사진과 영상의 순서 있는 축소 프레임만 Claude에 자동 전송합니다. 미등록 자료, 영상 원본·음성은 제외합니다. 기존 Claude 구독 사용량을 사용합니다. 추가 사용량 크레딧은 꺼 두고, 공식 연결 검증 및 pilot 설정이 끝난 경우에만 사용하세요. 시범 한도는 하루 1회·1건입니다. OFF로 언제든 철회할 수 있습니다.")
            .setNegativeButton("취소",null)
            .setPositiveButton("범위 승인 및 시범 ON",(dialog,which)->{
                try{
                    if(!"claude".equals(pref(ctx).getString("externalEngine815",""))||scope.snapshot().epoch!=requestedEpoch||activity.isFinishing()||activity.isDestroyed())return;
                    scope.recordPilotConsent("claude",true,true);
                    pref(ctx).edit().putString(AUTO_STATUS815,"AUTORUN_CONSENT_SAVED").apply();
                    scheduleAuto815(ctx,1000L);
                }catch(Exception e){pref(ctx).edit().putString(AUTO_STATUS815,"AUTORUN_SCOPE_WRITE_FAILED").apply();}
            }).create();
        d.setOnDismissListener(x->autoDialog815=false);
        d.show();
    }
    private WebView web;
    private JobParameters params;
    private long started, lastNotice;
    private int epoch;
    private boolean active, foreground, ticking;
    private PowerManager.WakeLock wake;
    private String phase="작업 준비 중";
    static SharedPreferences pref(Context c){return c.getSharedPreferences(PREF,Context.MODE_PRIVATE);}
    static boolean enabled(Context c){return pref(c).getBoolean("enabled",false);}
    static boolean ownsWorker(){return live!=null||relayPending!=null||relayService!=null||solStarting809();}
    private static boolean solStarting809(){return startPending>0&&SystemClock.elapsedRealtime()-startPending<15000;}
    static boolean yieldToManual(){
        if(live==null)return true;
        if(MoaInline755.aiBusy785())return false;
        live.finish(30000,"수동 AI 작업 우선");return true;
    }
    private static String constraint(Context c){
        try{
            SharedPreferences p=pref(c);
            ConnectivityManager cm=c.getSystemService(ConnectivityManager.class);
            NetworkCapabilities n=cm==null?null:cm.getNetworkCapabilities(cm.getActiveNetwork());
            if(n==null||!n.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))return "인터넷 연결 대기";
            if(p.getBoolean("wifi",false)&&!n.hasTransport(NetworkCapabilities.TRANSPORT_WIFI))return "Wi-Fi 연결 대기";
            if(p.getBoolean("charge",false)){
                Intent b=c.registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                if(b==null||b.getIntExtra(BatteryManager.EXTRA_PLUGGED,0)==0)return "충전 연결 대기";
            }
            return "";
        }catch(Exception e){return "연결 조건 확인 실패";}
    }
    static JSONObject status(Context c)throws JSONException{
        JobScheduler js=c.getSystemService(JobScheduler.class);SharedPreferences p=pref(c);
        return new JSONObject().put("enabled",enabled(c)).put("running",live!=null&&live.active)
            .put("foreground",live!=null&&live.foreground).put("scheduled",js!=null&&(js.getPendingJob(JOB)!=null||js.getPendingJob(WATCH)!=null))
            .put("starting",startPending>0&&SystemClock.elapsedRealtime()-startPending<15000)
            .put("error",p.getString("lastError","")).put("startError",p.getString("startError",""))
            .put("reason",constraint(c)).put("nextAt",p.getLong("nextDue789",0))
            .put("lastStop",p.getString("lastStop789","")).put("phase",live==null?"":live.phase)
            .put("externalMode825",p.getString("externalMode825","auto")).put("externalSemi825",relayService!=null&&relayService.relayOwner!=null&&relayService.relayOwner.isSemi825()).put("externalSemiReady825",relayService!=null&&relayService.relayOwner!=null&&relayService.relayOwner.semiReady825()).put("externalErrorAt825",p.getLong("autoLastErrorAt825",0L)).put("externalBatchDone825",p.getInt("autoBatchDone825",0)).put("externalSuccessProvider825",p.getString("autoLastSuccessProvider825","")).put("externalAuto815",autoApproved815(c)).put("externalScheduled815",js!=null&&js.getPendingJob(AUTO_JOB815)!=null)
            .put("externalRunning815",relayService!=null&&relayService.relayOwner!=null&&relayService.relayOwner.isAuto819())
            .put("externalCode815",p.getString("autoRelayStatus815",""))
            .put("externalError819",p.getString("autoLastError819","")).put("externalServer819",p.getString("autoLastServer819","")).put("externalAt819",p.getLong("autoStatusAt819",0)).put("externalPending819",p.getInt("autoPending819",0)).put("externalRpc821",p.getString("autoRpc821","")).put("externalRpcAt821",p.getLong("autoRpcAt821",0))
             .put("externalMedia823",p.getString("autoMedia823","")).put("externalMediaAt823",p.getLong("autoMediaAt823",0)).put("externalSkipped823",p.getString("autoSkipped823","[]")).put("externalJournal823",p.getString("autoJournal823","")).put("externalSavedKey823",p.getString("autoSavedKey823","")).put("externalSavedAt823",p.getLong("autoSavedAt823",0));
    }
    static void configure(Context c,JSONObject j,Activity activity)throws IOException{
        Context ctx=c.getApplicationContext();SharedPreferences p=pref(ctx);
        boolean on=j.optBoolean("enabled"),wifi=j.optBoolean("wifi"),charge=j.optBoolean("charge");
        boolean changed=on!=p.getBoolean("enabled",false)||wifi!=p.getBoolean("wifi",false)||charge!=p.getBoolean("charge",false)||p.getInt("schema789",0)!=789;
        if(!p.edit().putBoolean("enabled",on).putBoolean("wifi",wifi).putBoolean("charge",charge).putInt("schema789",789).commit())
            throw new IOException("자동 학습 설정 저장 실패");
        JobScheduler js=ctx.getSystemService(JobScheduler.class);
        if(js==null)throw new IOException("Android 작업 예약 서비스 없음");
        // Explicit external engine information only; legacy callers without it stay unchanged.
        if(j.has("engine815")&&!p.edit().putString("externalEngine815",j.optString("engine815")).commit())throw new IOException("외부 AI 설정 저장 실패");
        if(j.has("engine815")&&!"claude".equals(j.optString("engine815"))){
            MoaAutorunScope815 scope=new MoaAutorunScope815(ctx);
            if(scope.snapshot().enabled)scope.revoke();
            cancelAuto815(ctx);
        }
        configureExternal815(ctx,j,activity);
        if(!on){
            js.cancel(JOB);js.cancel(WATCH);if(live!=null)live.finish(-1,"자동 생성 OFF");
            if("claude".equals(j.optString("engine815"))&&autoApproved815(ctx))scheduleAuto815(ctx,1000L);
            return;
        }
        if(changed){js.cancel(JOB);js.cancel(WATCH);p.edit().putLong("nextDue789",0).remove("startError").apply();if(live!=null)live.finish(1000,"설정 변경");}
        scheduleWatch(ctx);
        boolean retry=j.optBoolean("retry");
        if(retry&&live==null)p.edit().putLong("nextDue789",0).apply();
        if(live==null)schedule(ctx,Math.max(1000,p.getLong("nextDue789",0)-System.currentTimeMillis()),changed||retry);
        // Only a visible Activity with prior explicit automatic-learning consent can request a foreground start.
        // A background JobScheduler callback or boot never starts a dataSync foreground service.
        boolean visible=j.optBoolean("interactive")&&activity!=null&&!activity.isFinishing()&&!activity.isDestroyed()&&activity.hasWindowFocus();
        boolean due=p.getLong("nextDue789",0)<=System.currentTimeMillis()+2500;
        boolean want=j.optBoolean("wantWork",true);
        if(visible&&want&&relayPending==null&&relayService==null&&(retry||due||live!=null)&&constraint(ctx).isEmpty()
                &&(live==null||!live.foreground)&&!MoaInline755.aiBusy785()
                &&(startPending==0||SystemClock.elapsedRealtime()-startPending>15000)){
            startPending=SystemClock.elapsedRealtime();
            try{activity.startForegroundService(new Intent(activity,MoaStudyJob785.class).setAction("com.juhyeon.familyjournea.STUDY789"));p.edit().remove("startError").apply();}
            catch(Exception e){startPending=0;p.edit().putString("startError","즉시 시작 제한 · "+e.getClass().getSimpleName()).apply();}
        }
    }
    static void invalidate(Context c,String day){
        Context ctx=c.getApplicationContext();
        if(autoApproved815(ctx))scheduleAuto815(ctx,1000L);
        if(!enabled(ctx))return;
        if(live!=null&&live.web!=null&&MoaInline755.backgroundDay785(live.web).equals(day)){live.finish(3000,"등록 내용 변경 · 다시 확인");}
        else if(live!=null&&live.web!=null){live.web.evaluateJavascript("window.MoaInline755&&window.MoaInline755.invalidateScope789()",null);}
        else{pref(ctx).edit().putLong("nextDue789",0).apply();schedule(ctx,1000,true);}
    }
    private static JobInfo.Builder builder(Context c,int id){
        SharedPreferences p=pref(c);JobInfo.Builder b=new JobInfo.Builder(id,new ComponentName(c,MoaStudyJob785.class)).setPersisted(true).setRequiresCharging(p.getBoolean("charge",false));
        if(p.getBoolean("wifi",false))b.setRequiredNetwork(new NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build());
        else b.setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY);return b;
    }
    private static void scheduleWatch(Context c){
        if(!enabled(c))return;
        try{JobScheduler js=c.getSystemService(JobScheduler.class);if(js!=null&&js.getPendingJob(WATCH)==null)js.schedule(builder(c,WATCH).setPeriodic(15*60*1000L).build());}catch(Exception ignored){}
    }
    private static void schedule(Context c,long delay,boolean replace){
        if(!enabled(c)||live!=null)return;
        try{JobScheduler js=c.getSystemService(JobScheduler.class);if(js==null||(!replace&&js.getPendingJob(JOB)!=null))return;
            delay=Math.max(1000,Math.min(delay,21600000L));
            if(js.schedule(builder(c,JOB).setMinimumLatency(delay).build())!=JobScheduler.RESULT_SUCCESS)pref(c).edit().putString("lastError","OS 작업 예약 거부").apply();
            else pref(c).edit().remove("lastError").putLong("nextDue789",System.currentTimeMillis()+delay).apply();
        }catch(Exception e){pref(c).edit().putString("lastError","OS 작업 예약 실패 · "+e.getClass().getSimpleName()).apply();}
    }
    private Notification notice(String message){
        NotificationManager nm=getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel(CHANNEL,"모아 자동 학습",NotificationManager.IMPORTANCE_LOW));
        Intent i=getPackageManager().getLaunchIntentForPackage(getPackageName());
        Notification.Builder b=new Notification.Builder(this,CHANNEL).setSmallIcon(android.R.drawable.stat_notify_sync)
            .setContentTitle("모아 자동 학습").setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message))
            .setOnlyAlertOnce(true).setOngoing(true).setVisibility(Notification.VISIBILITY_PRIVATE);
        if(i!=null)b.setContentIntent(PendingIntent.getActivity(this,NOTICE,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE));
        if(Build.VERSION.SDK_INT>=31)b.setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE);
        return b.build();
    }
    private void acquireWake(){
        if(wake!=null)return;
        try{PowerManager pm=getSystemService(PowerManager.class);wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"MOA:study789");wake.setReferenceCounted(false);wake.acquire(FG_MAX+60000L);}catch(Exception e){wake=null;}
    }
    private void releaseWake(){if(wake!=null){try{if(wake.isHeld())wake.release();}catch(Exception ignored){}wake=null;}}
    @Override public int onStartCommand(Intent i,int flags,int startId){
        if(i!=null&&RELAY_STOP.equals(i.getAction())){if(!stopRelay805()&&!active)stopSelf();return START_NOT_STICKY;}
        if(i!=null&&RELAY_ACTION.equals(i.getAction()))return beginRelay805();
        startPending=0;
        if(relayOwner!=null||relayPending!=null){
            // A late SOL start must not run a second worker. Satisfy a startForegroundService
            // delivery even if the explicit relay is currently reserved; the relay start replaces it.
            try{startForeground(NOTICE,relayNotice805(),ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);}catch(Exception e){if(relayOwner!=null)failWorker807("LOCAL_WORKER_FOREGROUND_SECURITY");else if(relayPending!=null)failLaunch807(relayPending,"LOCAL_WORKER_FOREGROUND_SECURITY");}
            return START_NOT_STICKY;
        }
        try{startForeground(NOTICE,notice("학습 저장소 확인 중"),ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);foreground=true;}
        catch(Exception e){pref(this).edit().putString("startError","즉시 시작 실패 · "+e.getClass().getSimpleName()).apply();if(!active)stopSelf();return START_NOT_STICKY;}
        if(!enabled(this)||!constraint(this).isEmpty()){if(active)finish(30000,"실행 조건 대기");else{foreground=false;stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}return START_NOT_STICKY;}
        if(live!=null&&live!=this){foreground=false;stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();return START_NOT_STICKY;}
        acquireWake();
        if(active){JobParameters old=params;params=null;if(old!=null)jobFinished(old,false);}
        else begin(null);
        scheduleWatch(getApplicationContext());return START_NOT_STICKY;
    }
    // Separate persisted job; original SOL scheduler path below is unchanged.
    // It never starts a foreground service from a background JobScheduler callback.
    static boolean autoApproved815(Context c){
        MoaAutorunScope815.Grant g=new MoaAutorunScope815(c).snapshot();
        return "auto".equals(pref(c).getString("externalMode825","auto"))&&g.enabled&&"claude".equals(g.provider)&&"claude".equals(pref(c).getString("externalEngine815",""));
    }
    static String requestSemiNow825(Activity a,String provider){
        Context c=a.getApplicationContext();
        if(!a.hasWindowFocus()||ownsWorker()||MoaInline755.aiBusy785())return "SEMIAUTO_OTHER_WORKER_BUSY";
        if(!constraint(c).isEmpty())return "SEMIAUTO_CONSTRAINT_WAIT";
        MoaRelayHost8 owner=newAutoOwner819(c);
        if(!owner.prepareSemi825(provider))return "SEMIAUTO_PREPARE_FAILED";
        if(!startRelay805(a,owner)){owner.stopForCode819("LOCAL_WORKER_START_FAILED");return "SEMIAUTO_PREPARE_FAILED";}
        pref(c).edit().putString("autoRelayStatus815","SEMIAUTO_CONNECT_REQUESTED").putLong("autoStatusAt819",System.currentTimeMillis()).apply();
        return "SEMIAUTO_CONNECT_REQUESTED";
    }
    static void scheduleAuto815(Context c,long delay){
        if(!autoApproved815(c)||!pref(c).getBoolean("externalBackground825",true))return;
        try{
            JobScheduler js=c.getSystemService(JobScheduler.class);
            if(js==null||js.getPendingJob(AUTO_JOB815)!=null||relayPending!=null&&relayPending.isAuto819()||relayService!=null&&relayService.relayOwner!=null&&relayService.relayOwner.isAuto819())return;
            if(js.schedule(builder(c,AUTO_JOB815).setMinimumLatency(Math.max(1000L,Math.min(86400000L,delay))).build())!=JobScheduler.RESULT_SUCCESS)
                pref(c).edit().putString("autoRelayStatus815","AUTORUN_SCHEDULE_REJECTED").apply();
        }catch(Exception e){pref(c).edit().putString("autoRelayStatus815","AUTORUN_SCHEDULE_ERROR").apply();}
    }
    static void background825(Context c,boolean on){
        SharedPreferences p=pref(c);boolean changed=p.getBoolean("externalBackground825",true)!=on;
        if(!changed)return;
        p.edit().putBoolean("externalBackground825",on).apply();
        if(on)scheduleAuto815(c,1000L);else{JobScheduler js=c.getSystemService(JobScheduler.class);if(js!=null)js.cancel(AUTO_JOB815);}
    }
    static void cancelAuto815(Context c){
        JobScheduler js=c.getSystemService(JobScheduler.class);if(js!=null)js.cancel(AUTO_JOB815);
        MoaStudyJob785 s=relayService;
        MoaRelayHost8 p=relayPending;String reason=pref(c).getString("autoLastError819","");if(!reason.equals("CONSENT_REQUIRED_ENGINE")&&!reason.equals("CONSENT_REQUIRED_CANCEL"))reason="CONSENT_REQUIRED_CANCEL";
        if(p!=null&&p.isAuto819())p.stopForCode819(reason);
        if(s!=null&&s.relayOwner!=null&&s.relayOwner.isAuto819())s.relayOwner.stopForCode819(reason);
    }
    private static long nextAutoDelay815(String code){
        if("AUTORUN_BLOCKED_UNCONFIRMED".equals(code)||"AUTORUN_DAILY_CAP".equals(code))return 6*60*60*1000L;
        if("AUTORUN_RUN_ENDED".equals(code))return 2*60*1000L;
        if("AUTORUN_NOTHING_PENDING".equals(code)||"AUTORUN_MEDIA_SKIPPED_ALL".equals(code))return 30*60*1000L;
        if(code.startsWith("FAIL_HTTP_401")||code.startsWith("FAIL_HTTP_403")||code.startsWith("FAIL_WS_CLOSE_1008")||code.startsWith("FAIL_WS_CLOSE_1009"))return 15*60*1000L;
        if(code.startsWith("FAIL_")||code.startsWith("LOCAL_WORKER_"))return 60*1000L;
        return 15*60*1000L;
    }
    private static MoaRelayHost8 newAutoOwner819(Context c){
        final MoaRelayHost8[] slot=new MoaRelayHost8[1];
        slot[0]=new MoaRelayHost8(c,event->MAIN.post(()->{
            MoaRelayHost8 owner=slot[0];MoaStudyJob785 s=relayService;
            if(s==null||s.relayOwner!=owner||owner.finishing819())return;
            String code=event.optString("code","");s.relayAutoCode815=code;
            if(code.equals("AUTORUN_RUN_ENDED")||code.equals("AUTORUN_BLOCKED_UNCONFIRMED")||code.equals("AUTORUN_DAILY_CAP")||code.equals("AUTORUN_NOT_CONFIGURED")||code.equals("AUTORUN_MODE_PROBE_ONLY")||code.equals("AUTORUN_BACKOFF")||code.equals("AUTORUN_RATE_LIMITED")||code.equals("AUTORUN_MIN_GAP"))owner.stopForCode819(code);
        }),AUTO_LOCK815);return slot[0];
    }
    // Explicit visible user action only; background remains on constrained JobScheduler.
    static String requestAutoNow819(Activity a){
        Context c=a.getApplicationContext();
        if(!autoApproved815(c))return "AUTORUN_CONSENT_REQUIRED";
        if(relayPending!=null&&relayPending.isAuto819()||relayService!=null&&relayService.relayOwner!=null&&relayService.relayOwner.isAuto819())return "AUTORUN_ALREADY_ACTIVE";
        if(ownsWorker()||MoaInline755.aiBusy785())return "AUTORUN_OTHER_WORKER_BUSY";
        if(!constraint(c).isEmpty())return "AUTORUN_CONSTRAINT_WAIT";
        MoaAutorunScope815 scope=new MoaAutorunScope815(c);
        MoaRelayHost8 owner=newAutoOwner819(c);
        if(!owner.prepareAuto815(scope,scope.snapshot()))return "AUTORUN_LOCAL_PREPARE_FAILED";
        if(!startRelay805(a,owner)){owner.stopForCode819("LOCAL_WORKER_START_FAILED");return "LOCAL_WORKER_START_FAILED";}
        try{JobScheduler js=c.getSystemService(JobScheduler.class);if(js!=null)js.cancel(AUTO_JOB815);}catch(Exception ignored){}
        pref(c).edit().putString("autoRelayStatus815","AUTORUN_CONNECT_REQUESTED").putLong("autoStatusAt819",System.currentTimeMillis()).apply();
        return "AUTORUN_CONNECT_REQUESTED";
    }
    private boolean startAutoJob815(JobParameters p){
        MoaAutorunScope815 scope=new MoaAutorunScope815(this);
        MoaAutorunScope815.Grant grant=scope.snapshot();
        if(!autoApproved815(this)||!pref(this).getBoolean("externalBackground825",true)||!scope.permits(grant,"claude"))return false;
        if(ownsWorker()||MoaInline755.aiBusy785()||!constraint(this).isEmpty()){
            MAIN.postDelayed(()->scheduleAuto815(getApplicationContext(),60000L),1000L);return false;
        }
        relayAutoCode815="";
        MoaRelayHost8 owner=newAutoOwner819(this);
        if(!owner.prepareAuto815(scope,grant)){
            MAIN.postDelayed(()->scheduleAuto815(getApplicationContext(),15*60*1000L),1000L);return false;
        }
        relayAutoParams815=p;openRelay815(owner,false);return true;
    }
    @Override public boolean onStartJob(JobParameters p){
        if(p.getJobId()==AUTO_JOB815)return startAutoJob815(p);
        if(!"sol".equals(pref(this).getString("externalEngine815","sol"))||!enabled(this)||live!=null||relayPending!=null||relayService!=null||!constraint(this).isEmpty()||pref(this).getLong("nextDue789",0)>System.currentTimeMillis()+2000)return false;
        begin(p);return true;
    }
    private void begin(JobParameters p){
        live=this;active=true;params=p;started=SystemClock.elapsedRealtime();phase="학습 저장소 준비 중";
        pref(this).edit().putLong("nextDue789",0).remove("lastError").apply();int run=++epoch;
        MAIN.post(()->openWhenReady(run));
    }
    private void openWhenReady(int run){
        if(!active||epoch!=run)return;
        if(MoaInline755.aiBusy785()){if(SystemClock.elapsedRealtime()-started>30000){finish(30000,"다른 AI 작업 실행 중");return;}MAIN.postDelayed(()->openWhenReady(run),1000);return;}
        try{openWorker();poll(run);}catch(Exception e){finish(60000,"작업 초기화 오류 · "+e.getClass().getSimpleName());}
    }
    private WebResourceResponse asset(String name,String type){try{return new WebResourceResponse(type,"UTF-8",getAssets().open("web/"+name));}catch(IOException e){return denied();}}
    private static WebResourceResponse denied(){return new WebResourceResponse("text/plain","UTF-8",403,"Forbidden",Collections.emptyMap(),new ByteArrayInputStream(new byte[0]));}
    private void openWorker(){
        web=new WebView(getApplicationContext());WebSettings s=web.getSettings();
        s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);
        s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){String u=r.getUrl().toString();if(PAGE.equals(u)&&r.isForMainFrame())return asset("moa-r785-worker.html","text/html");if(SCRIPT.equals(u)&&!r.isForMainFrame())return asset("moa-r755-inline-ai.js","application/javascript");return denied();}
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !PAGE.equals(r.getUrl().toString());}
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())MAIN.post(()->{if(v==web)finish(60000,"학습 저장소 화면 초기화 실패");});}
            @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail d){MAIN.post(()->{if(v==web)finish(60000,"학습 저장소 프로세스 재시작 필요");});return true;}
        });
        final WebView owner=web;
        web.addJavascriptInterface(new Object(){@JavascriptInterface public boolean send(String encoded){
            if(encoded==null||encoded.length()>65000)return false;
            MAIN.post(()->{if(web==owner&&active&&PAGE.equals(owner.getUrl())&&enabled(MoaStudyJob785.this)&&constraint(MoaStudyJob785.this).isEmpty())MoaInline755.dispatchBackground785(owner,encoded);});
            return true;
        }},"MoaBackgroundNative785");web.loadUrl(PAGE);
    }
    private void poll(int run){
        if(!active||epoch!=run)return;
        if(!enabled(this)){finish(-1,"자동 생성 OFF");return;}
        String reason=constraint(this);if(!reason.isEmpty()){finish(30000,reason);return;}
        if(SystemClock.elapsedRealtime()-started>(foreground?FG_MAX:JOB_MAX)){finish(30000,"실행 시간 구간 종료 · 저장된 작업 이어서 처리");return;}
        if(web==null){finish(60000,"학습 저장소 연결 없음");return;}
        if(!ticking){
            ticking=true;
            web.evaluateJavascript("(window.MoaInline755&&window.MoaInline755.backgroundTick785)?window.MoaInline755.backgroundTick785():'loading'",value->{
                ticking=false;if(!active||epoch!=run)return;
                try{String a=String.valueOf(new JSONTokener(value).nextValue());
                    if(a.equals("stop")){finish(-1,"자동 생성 OFF");return;}
                    if(a.startsWith("done:")){String[] z=a.split(":",3);finish(Long.parseLong(z[1]),z.length>2?z[2]:"다음 작업 대기");return;}
                    phase=a.equals("loading")?"학습 저장소 준비 중":"등록 학습 작업 실행 중";
                }catch(Exception ignored){}
                if(foreground&&SystemClock.elapsedRealtime()-lastNotice>=5000){lastNotice=SystemClock.elapsedRealtime();web.evaluateJavascript("window.MoaInline755&&window.MoaInline755.backgroundNotice789?window.MoaInline755.backgroundNotice789():'학습 상태 확인 중'",v->{if(!active||!foreground||epoch!=run)return;try{String label=String.valueOf(new JSONTokener(v).nextValue());getSystemService(NotificationManager.class).notify(NOTICE,notice(label.substring(0,Math.min(180,label.length()))));}catch(Exception ignored){}});}
            });
        }
        MAIN.postDelayed(()->poll(run),1500);
    }
    private void cleanup(){
        ++epoch;active=false;params=null;ticking=false;releaseWake();WebView w=web;web=null;
        if(w!=null){MoaInline755.closeBackground785(w);try{w.removeJavascriptInterface("MoaBackgroundNative785");w.stopLoading();w.destroy();}catch(Exception ignored){}}
        if(live==this)live=null;
    }
    private void finish(long next,String reason){
        JobParameters p=params;boolean fg=foreground;if(!active&&!fg)return;
        cleanup();foreground=false;pref(this).edit().putString("lastStop789",reason==null?"":reason).putLong("nextDue789",next<0?0:System.currentTimeMillis()+Math.max(1000,next)).apply();
        if(p!=null)jobFinished(p,false);if(fg){stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
        if(next>=0&&enabled(this)){Context c=getApplicationContext();scheduleWatch(c);MAIN.postDelayed(()->schedule(c,next,true),1000);}
    }
    @Override public boolean onStopJob(JobParameters p){
        if(relayAutoParams815==p){
            // OS ended this job. Do not acknowledge a stopped JobParameters twice.
            MoaRelayHost8 owner=relayOwner;
            relayAutoParams815=null;relayOwner=null;if(relayService==this)relayService=null;
            WebView w=relayWeb;relayWeb=null;
            if(w!=null){try{w.removeJavascriptInterface("MoaRelayNative805");w.stopLoading();w.destroy();}catch(Exception ignored){}}
            if(owner!=null)owner.serviceLost805();
            return autoApproved815(this);
        }
        if(params!=p)return false;cleanup();pref(this).edit().putString("lastStop789","Android 작업 중단 · 재예약").apply();return enabled(this);}
    @Override public void onTimeout(int startId,int fgsType){if(relayOwner!=null){cleanupRelay805(false);return;}finish(1800000,"Android 포그라운드 서비스 시간 제한");stopSelf();}
    @Override public void onDestroy(){if(relayOwner!=null)cleanupRelay805(false);cleanup();foreground=false;super.onDestroy();}
}
