package com.juhyeon.familyjourney;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.media.*;
import android.os.*;
import java.io.*;
import java.util.UUID;

/** User-started only. Private PCM WAV segments, no network or automatic restart. */
public final class MyVoiceRecorderService extends Service {
  public static final String START="moa.myvoice.START", STOP="moa.myvoice.STOP", VOICE_START="moa.myvoice.VOICE_START", VOICE_EXIT="moa.myvoice.VOICE_EXIT";
  private static volatile boolean assistant983;
  public static boolean isAssistantActive983(){return assistant983&&session941;}
  private final java.util.concurrent.atomic.AtomicReference<Intent> startMeta983=new java.util.concurrent.atomic.AtomicReference<>();
  private volatile boolean voiceStandby977,voiceMode977;
  private final java.util.concurrent.atomic.AtomicReference<VoiceCommand977.Command> manual977=new java.util.concurrent.atomic.AtomicReference<>(VoiceCommand977.Command.NONE);
  private static final int RATE=16000, LIMIT=RATE*300*2, NOTIFY=8127;
  private volatile boolean stop;private static volatile boolean live,session941;public static boolean isRecording(){return live;}public static boolean isSessionBusy941(){return session941;}
  private Thread worker; private long gptSoloEpoch;private String context943="";
  private volatile AudioRecord activeRecorder;
  private PowerManager.WakeLock lock;
  private final Handler main=new Handler(Looper.getMainLooper());
  private void state(String s){getSharedPreferences("myvoice_state",0).edit().putString("status",s).apply();}
  @Override public IBinder onBind(Intent i){return null;}
  @Override public int onStartCommand(Intent i,int flags,int id){
    // R987: retire experimental always-listening assistant, including stale shortcuts/intents.
    // Never turn an old standby request into a manual recording or disrupt an active manual recording.
    if(i!=null&&(VOICE_START.equals(i.getAction())||VOICE_EXIT.equals(i.getAction())||i.getBooleanExtra("voice_standby977",false))){
      if(worker==null){assistant983=false;voiceStandby977=false;voiceMode977=false;state("stopped");stopSelf();}
      return START_NOT_STICKY;
    }
    if(i!=null&&VOICE_EXIT.equals(i.getAction())&&worker!=null&&voiceStandby977){manual977.set(VoiceCommand977.Command.EXIT);return START_NOT_STICKY;}
    if(i!=null&&STOP.equals(i.getAction())&&worker!=null&&voiceStandby977&&live){manual977.set(VoiceCommand977.Command.SAVE);return START_NOT_STICKY;}
    if(i==null || STOP.equals(i.getAction())){if(worker!=null)state("saving");stop=true;AudioRecord a=activeRecorder;if(a!=null)try{a.stop();}catch(Exception ignored){}if(worker==null){state("stopped");stopSelf();}return START_NOT_STICKY;}
    if(VOICE_START.equals(i.getAction())){if(worker!=null&&voiceStandby977)manual977.set(VoiceCommand977.Command.START);return START_NOT_STICKY;}
    if(!START.equals(i.getAction()) || !i.getBooleanExtra("consent",false) ||
      checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED ||
      (Build.VERSION.SDK_INT>=33 && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)){
      if(worker==null){state("permission_or_consent_required");stopSelf();}return START_NOT_STICKY;}
    if(worker!=null){if(voiceStandby977&&!live){startMeta983.set(new Intent(i));manual977.set(VoiceCommand977.Command.START);}return START_NOT_STICKY;}
    voiceStandby977=i.getBooleanExtra("voice_standby977",false);
    voiceMode977=voiceStandby977;assistant983=voiceStandby977;startMeta983.set(null);
    manual977.set(VoiceCommand977.Command.NONE);
    session941=true;
    if(voiceStandby977)state("voice_preparing");
    if(voiceMode977)getSharedPreferences("myvoice_command981",0).edit().putString("last","음성 제어 준비 중").apply();
    try {
      NotificationManager nm=getSystemService(NotificationManager.class);
      nm.createNotificationChannel(new NotificationChannel("myvoice_record","My Voice 녹음 상태",NotificationManager.IMPORTANCE_LOW));
      PendingIntent end=PendingIntent.getService(this,0,new Intent(this,MyVoiceRecorderService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE);
      Notification n=voiceMode977?voiceNotification977(voiceStandby977?"음성 대기 준비 중 · 모델 확인":"녹음 준비 중"):new Notification.Builder(this,"myvoice_record").setSmallIcon(android.R.drawable.ic_btn_speak_now)
        .setContentTitle("모아 생활 녹음 중").setContentText("종료 · 저장 버튼으로 녹음 파일 확정")
        .setOngoing(true).addAction(new Notification.Action.Builder(null,"종료 · 저장",end).build()).build();
      if(Build.VERSION.SDK_INT>=30) startForeground(NOTIFY,n,ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE); else startForeground(NOTIFY,n);
      gptSoloEpoch=i.getLongExtra("gpt_solo_epoch",0);context943=i.getStringExtra("context943");com.juhyeon.familyjournea.myvoice.QuickRecord943Controls.refresh(this);stop=false; worker=new Thread(voiceMode977?this::captureVoice977:this::capture,"myvoice-capture");worker.start();
    }catch(Exception e){session941=false;assistant983=false;state("start_failed:"+e.getClass().getSimpleName());stopSelf();}
    return START_NOT_STICKY;
  }
  private boolean protectedStop(File dir){
    BatteryManager b=getSystemService(BatteryManager.class);
    int pct=b.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    return (pct>=0 && pct<=20) || dir.getUsableSpace()<128L*1024*1024;
  }
  private Notification voiceNotification977(String text){
    PendingIntent end=PendingIntent.getService(this,0,new Intent(this,MyVoiceRecorderService.class).setAction(STOP),PendingIntent.FLAG_IMMUTABLE);
    PendingIntent start=PendingIntent.getService(this,977,new Intent(this,MyVoiceRecorderService.class).setAction(VOICE_START),PendingIntent.FLAG_IMMUTABLE);
    PendingIntent exit=PendingIntent.getService(this,983,new Intent(this,MyVoiceRecorderService.class).setAction(VOICE_EXIT),PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder n=new Notification.Builder(this,"myvoice_record").setSmallIcon(android.R.drawable.ic_btn_speak_now)
      .setContentTitle("모아 음성 비서 · 시험 기능").setContentText(text).setOnlyAlertOnce(true).setOngoing(true);
    if(live)n.addAction(new Notification.Action.Builder(null,"종료 · 저장",end).build());
    else n.addAction(new Notification.Action.Builder(null,"녹음 시작",start).build());
    n.addAction(new Notification.Action.Builder(null,"비서 끄기",exit).build());
    return n.build();
  }
  private void voiceState977(String status,String text){state(status);main.post(()->{
    if(session941){getSystemService(NotificationManager.class).notify(NOTIFY,voiceNotification977(text));com.juhyeon.familyjournea.myvoice.QuickRecord943Controls.refresh(this);}
  });}
  private void signal977(boolean ok){try{
    ToneGenerator t=new ToneGenerator(AudioManager.STREAM_NOTIFICATION,45);
    t.startTone(ok?ToneGenerator.TONE_PROP_ACK:ToneGenerator.TONE_PROP_NACK,120);
    main.postDelayed(t::release,250);
  }catch(Exception ignored){}}
  private String finalize977(Wav out,String context)throws Exception{
    out.finish();if(out.size<=0)return "";
    String name=out.done.getName();com.juhyeon.familyjournea.myvoice.VoiceContext943.recorded(this,name,context);
    com.juhyeon.familyjournea.myvoice.HostLocalJob.noteSaved(this,name);return name;
  }
  /** Explicitly enabled experimental mode. Idle/paused input is transient and never written to disk. */
  private void captureVoice977(){
    AudioRecord rec=null;Wav out=null;VoiceAssistant983 command=null;String status="stopped",last="";
    int saved=0,sessionSaved=0;boolean recording=!voiceStandby977,paused=false,recognitionFailed=false;long quietUntil=0;
    try{
      File dir=new File(getNoBackupFilesDir(),"myvoice_capture");
      if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("directory");
      if(protectedStop(dir))throw new IOException("battery_or_storage");
      try{command=new VoiceAssistant983(this);}
      catch(Exception|LinkageError e){getSharedPreferences("myvoice_command981",0).edit().putString("last","호출어 엔진 준비 실패: "+e.getClass().getSimpleName()).apply();throw new IOException("KWS_MODEL_OR_ENGINE",e);}
      if(stop)return;
      lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"moa:voice977");lock.acquire(16L*60*60*1000);
      int min=AudioRecord.getMinBufferSize(RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
      if(min<=0)throw new IOException("audio_format");
      rec=new AudioRecord(MediaRecorder.AudioSource.MIC,RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min*2,8192));
      if(rec.getState()!=AudioRecord.STATE_INITIALIZED)throw new IOException("microphone");
      activeRecorder=rec;rec.startRecording();if(rec.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException("recording_not_started");
      long start=SystemClock.elapsedRealtime(),check=0;live=recording;
      if(recording)getSharedPreferences("myvoice_state",0).edit().putLong("started_elapsed",start).apply();
      voiceState977(recording?"recording":"voice_standby",recognitionFailed?"녹음 중 · 음성 모델 필요 · 버튼 사용":recording?"녹음 중 · 모아야 → 확인음 → 녹음 저장":"음성 대기 · 일반 음성 미저장");
      byte[] buf=new byte[3200];
      while(!stop){
        long now=SystemClock.elapsedRealtime();
        if(now-start>=16L*60*60*1000){status="session_limit";break;}
        if(now>=check){check=now+10000;if(protectedStop(dir)){status="battery_or_storage";break;}}
        if(command!=null&&command.failed()&&!recognitionFailed){recognitionFailed=true;if(!recording){status="voice_recognition_failed";break;}voiceState977(paused?"paused":"recording","음성 인식 실패 · 알림에서 종료 · 저장");}
        VoiceCommand977.Command cmd=manual977.getAndSet(VoiceCommand977.Command.NONE);
        if(cmd==VoiceCommand977.Command.NONE&&command!=null)cmd=command.take();
        if(cmd==VoiceCommand977.Command.EXIT){break;}
        if(cmd==VoiceCommand977.Command.WAKE){signal977(true);quietUntil=now+350;voiceState977(paused?"paused":recording?"recording":"voice_standby","호출어 인식 · 명령을 말해 주세요");}
        if((cmd==VoiceCommand977.Command.SAVE||cmd==VoiceCommand977.Command.RESTART)&&recording){
          if(out!=null){Wav w=out;out=null;String name=finalize977(w,context943);if(!name.isEmpty()){last=name;saved++;}}
          boolean ok=saved>sessionSaved;sessionSaved=saved;
          getSharedPreferences("myvoice_state",0).edit().putString("last_result",ok?"녹음 저장 완료 · 한국어 전사 예정":"저장된 녹음 없음").putInt("last_saved_segments",saved).putString("last_saved_file",last).commit();
          if(command!=null)command.invalidate();
          recording=false;live=false;paused=false;signal977(ok);quietUntil=now+500;
          if(cmd==VoiceCommand977.Command.RESTART&&ok){recording=true;live=true;context943="";gptSoloEpoch=0;getSharedPreferences("myvoice_state",0).edit().putLong("started_elapsed",now).apply();voiceState977("recording","새 녹음 중 · 모아야 → 확인음 → 녹음 저장");}
          else if(voiceStandby977){context943="";gptSoloEpoch=0;voiceState977("voice_standby",ok?"저장 완료 · 음성 대기":"저장된 녹음 없음 · 음성 대기");main.post(()->com.juhyeon.familyjournea.myvoice.HostLocalJob.kickAfterSave(this));}
          else break;
        }else if(cmd==VoiceCommand977.Command.START&&!recording&&voiceStandby977){
          Intent meta=startMeta983.getAndSet(null);if(meta!=null){context943=meta.getStringExtra("context943");gptSoloEpoch=meta.getLongExtra("gpt_solo_epoch",0);}
          recording=true;live=true;paused=false;sessionSaved=saved;if(command!=null)command.invalidate();quietUntil=now+500;
          getSharedPreferences("myvoice_state",0).edit().putLong("started_elapsed",now).apply();voiceState977("recording","녹음 중 · 모아야 → 확인음 → 녹음 저장");signal977(true);
        }else if(cmd==VoiceCommand977.Command.PAUSE&&recording&&!paused){
          paused=true;if(command!=null)command.invalidate();quietUntil=now+500;voiceState977("paused","일시정지 · 모아야 → 확인음 → 다시 녹음해");signal977(true);
        }else if(cmd==VoiceCommand977.Command.RESUME&&recording&&paused){
          paused=false;if(command!=null)command.invalidate();quietUntil=now+500;voiceState977("recording","녹음 재개 · 모아야 → 확인음 → 녹음 저장");signal977(true);
        }else if(cmd==VoiceCommand977.Command.STATUS){signal977(recording&&!paused);quietUntil=now+500;}
        int n=rec.read(buf,0,buf.length,AudioRecord.READ_BLOCKING);
        if(stop)break;if(n<=0||n%2!=0)throw new IOException("capture_interrupted");
        if(command!=null&&now>=quietUntil)command.feed(buf,n);
        if(recording&&!paused){
          int offset=0;while(offset<n){
            if(out==null)out=new Wav(dir,gptSoloEpoch);
            int count=Math.min(n-offset,LIMIT-out.size);out.write(buf,offset,count);offset+=count;
            if(out.size==LIMIT){Wav w=out;out=null;String name=finalize977(w,context943);if(!name.isEmpty()){last=name;saved++;}}
          }
        }
        java.util.Arrays.fill(buf,(byte)0);
      }
    }catch(Exception|LinkageError e){status="interrupted:"+e.getMessage();}
    finally{
      if(command!=null)command.close();live=false;activeRecorder=null;
      if(rec!=null){try{rec.stop();}catch(Exception ignored){}rec.release();}
      if(out!=null)try{String name=finalize977(out,context943);if(!name.isEmpty()){last=name;saved++;}}catch(Exception e){status="segment_finalize_failed";}
      if(lock!=null&&lock.isHeld())lock.release();
      android.content.SharedPreferences.Editor result=getSharedPreferences("myvoice_state",0).edit().putString("status",status).putString("last_result",saved>0?"녹음 저장 완료 · "+saved+"개 파일 · 한국어 전사 예정":"저장된 녹음 없음").putInt("last_saved_segments",saved);if(saved>0)result.putString("last_saved_file",last);result.commit();
      main.post(()->{worker=null;session941=false;assistant983=false;voiceStandby977=false;voiceMode977=false;startMeta983.set(null);stopForeground(STOP_FOREGROUND_REMOVE);com.juhyeon.familyjournea.myvoice.QuickRecord943Controls.refresh(this);com.juhyeon.familyjournea.myvoice.HostLocalJob.kickAfterSave(this);com.juhyeon.familyjournea.myvoice.HostLocalJob.kick(this);stopSelf();});
    }
  }
  private void capture(){
    AudioRecord rec=null; Wav out=null; String status="stopped";int saved=0;String lastSaved="";
    try{
      File dir=new File(getNoBackupFilesDir(),"myvoice_capture");
      if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("directory");
      if(protectedStop(dir))throw new IOException("battery_or_storage");
      lock=getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"moa:myvoice");
      lock.acquire(16L*60*60*1000);
      int min=AudioRecord.getMinBufferSize(RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT);
      if(min<=0)throw new IOException("audio_format");
      rec=new AudioRecord(MediaRecorder.AudioSource.MIC,RATE,AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min*2,8192));
      if(rec.getState()!=AudioRecord.STATE_INITIALIZED)throw new IOException("microphone");
      activeRecorder=rec;rec.startRecording();if(rec.getRecordingState()!=AudioRecord.RECORDSTATE_RECORDING)throw new IOException("recording_not_started");
      long start=SystemClock.elapsedRealtime();live=true;main.post(()->com.juhyeon.familyjournea.myvoice.QuickRecord943Controls.refresh(this));getSharedPreferences("myvoice_state",0).edit().putString("status","recording").putLong("started_elapsed",start).apply(); byte[] buf=new byte[3200];long check=0;
      while(!stop){
        long now=SystemClock.elapsedRealtime();
        if(now-start>=16L*60*60*1000){status="session_limit";break;}
        if(now>=check){check=now+10000;if(protectedStop(dir)){status="battery_or_storage";break;}}
        int n=rec.read(buf,0,buf.length,AudioRecord.READ_BLOCKING);
        if(stop)break;
        if(n<=0 || n%2!=0)throw new IOException("capture_interrupted");
        int offset=0;
        while(offset<n){
          if(out==null)out=new Wav(dir,gptSoloEpoch);
          int count=Math.min(n-offset,LIMIT-out.size);
          out.write(buf,offset,count);offset+=count;
          if(out.size==LIMIT){out.finish();saved++;lastSaved=out.done.getName();com.juhyeon.familyjournea.myvoice.VoiceContext943.recorded(this,lastSaved,context943);com.juhyeon.familyjournea.myvoice.HostLocalJob.noteSaved(this,lastSaved);out=null;}
        }
      }
    }catch(Exception e){status="interrupted:"+e.getMessage();}
    finally {
      live=false;activeRecorder=null;
      if(rec!=null){try{rec.stop();}catch(Exception ignored){}rec.release();}
      if(out!=null)try{out.finish();if(out.size>0){saved++;lastSaved=out.done.getName();com.juhyeon.familyjournea.myvoice.VoiceContext943.recorded(this,lastSaved,context943);com.juhyeon.familyjournea.myvoice.HostLocalJob.noteSaved(this,lastSaved);}}catch(Exception e){status="segment_finalize_failed";}
      if(lock!=null&&lock.isHeld())lock.release();
      android.content.SharedPreferences.Editor result=getSharedPreferences("myvoice_state",0).edit().putString("status",status).putString("last_result",saved>0?"녹음 저장 완료 · "+saved+"개 파일 · 한국어 전사 예정":"저장된 녹음 없음").putInt("last_saved_segments",saved);if(saved>0)result.putString("last_saved_file",lastSaved);result.commit();main.post(()->{worker=null;session941=false;stopForeground(STOP_FOREGROUND_REMOVE);com.juhyeon.familyjournea.myvoice.QuickRecord943Controls.refresh(this);
        // Same automatic analysis conditions as the native host; no extra forced charging.
        com.juhyeon.familyjournea.myvoice.HostLocalJob.kickAfterSave(this);com.juhyeon.familyjournea.myvoice.HostLocalJob.kick(this);
        stopSelf();});
    }
  }
  @Override public void onDestroy(){stop=true;AudioRecord a=activeRecorder;if(a!=null)try{a.stop();}catch(Exception ignored){}super.onDestroy();}
  static final class Wav {
    final File pending, done;final RandomAccessFile f;int size;final long gptEpoch;
    Wav(File dir,long epoch)throws IOException {
      gptEpoch=epoch;
      String key=System.currentTimeMillis()+"_"+UUID.randomUUID();
      pending=new File(dir,key+".partial");done=new File(dir,key+".wav");
      f=new RandomAccessFile(pending,"rw");f.write(new byte[44]);
    }
    void write(byte[] b,int off,int n)throws IOException{f.write(b,off,n);size+=n;}
    void le(int x,int bytes)throws IOException{for(int i=0;i<bytes;i++)f.write((x>>>(i*8))&255);}
    void finish()throws IOException{
      try{f.seek(0);f.writeBytes("RIFF");le(36+size,4);f.writeBytes("WAVEfmt ");le(16,4);le(1,2);le(1,2);le(RATE,4);le(RATE*2,4);le(2,2);le(16,2);f.writeBytes("data");le(size,4);f.getFD().sync();}
      finally{f.close();}
      if(size==0){pending.delete();return;}
      if(!pending.renameTo(done))throw new IOException("atomic_rename_failed");
      // Fail closed: missing or incomplete scope marker forces review. Recording itself is retained.
      if(gptEpoch>0)try(FileOutputStream mark=new FileOutputStream(new File(done.getParentFile(),done.getName()+".gptsolo"))){mark.write(Long.toString(gptEpoch).getBytes(java.nio.charset.StandardCharsets.US_ASCII));mark.getFD().sync();}catch(IOException ignored){}
    }
  }
}
