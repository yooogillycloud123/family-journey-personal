package com.moa.video;
import android.app.*;
import android.content.*;
import android.os.*;
import android.util.AtomicFile;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.*;

public final class VideoBatchService extends Service {
 private static final String CHANNEL="moa_video_batch", ACTION_STOP="com.moa.video.STOP_BATCH";
 private static final int NOTIFICATION_ID=1312;
 private static final AtomicBoolean ACTIVE=new AtomicBoolean();
 private static volatile JSONObject pending;
 private static volatile boolean stop;
 private static volatile String status="대기";
 private static volatile HttpURLConnection connection;
 private Thread worker;
 private PowerManager.WakeLock wake;
 private final Handler main=new Handler(Looper.getMainLooper());
 private static File dir(Context c){return new File(c.getFilesDir(),"native-video-batch-v1");}
 private static File file(Context c,String id){if(!id.matches("[A-Za-z0-9_-]{11}"))throw new IllegalArgumentException("invalid video id");return new File(dir(c),id+".json");}
 private static byte[] read(InputStream in,int max)throws IOException{try(InputStream s=in;ByteArrayOutputStream o=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=s.read(b))!=-1){if(o.size()+n>max)throw new IOException("응답 크기 제한 초과");o.write(b,0,n);}return o.toByteArray();}}
 private static JSONObject load(Context c,String id)throws Exception{return new JSONObject(new String(read(new AtomicFile(file(c,id)).openRead(),2*1024*1024),StandardCharsets.UTF_8));}
 private static void persist(Context c,JSONObject result)throws Exception{File d=dir(c);if(!d.isDirectory()&&!d.mkdirs())throw new IOException("결과 저장소 생성 실패");AtomicFile f=new AtomicFile(file(c,result.getString("id")));FileOutputStream o=f.startWrite();try{o.write(result.toString().getBytes(StandardCharsets.UTF_8));f.finishWrite(o);}catch(Exception e){f.failWrite(o);throw e;}}
 public static String ids(Context c){JSONArray a=new JSONArray();File[] files=dir(c).listFiles();if(files!=null)for(File f:files){String n=f.getName();if(n.matches("[A-Za-z0-9_-]{11}[.]json"))a.put(n.substring(0,11));}return a.toString();}
 public static String result(Context c,String id){try{return load(c,id).toString();}catch(Exception e){return "{}";}}
 public static boolean ack(Context c,String id,String token){try{JSONObject r=load(c,id);if(!r.getString("token").equals(token))return false;new AtomicFile(file(c,id)).delete();return true;}catch(Exception e){return false;}}
 public static boolean active(){return ACTIVE.get();}
 public static String message(){return status;}
 public static String begin(Context c,String raw){
  if(raw==null||raw.length()>2_000_000)return "요청 크기 제한";
  try{JSONObject o=new JSONObject(raw);String key=o.getString("key"),model=o.getString("model");JSONArray jobs=o.getJSONArray("jobs");
   if(!key.matches("[A-Za-z0-9_.-]{20,512}")||!model.matches("gemini-[A-Za-z0-9.-]+")||!o.optBoolean("free")||jobs.length()<1||jobs.length()>200)return "입력 또는 무료 등급 설정 확인";
   Set<String> ids=new HashSet<>();for(int i=0;i<jobs.length();i++){JSONObject j=jobs.getJSONObject(i);String id=j.getString("id");if(!id.matches("[A-Za-z0-9_-]{11}")||!ids.add(id)||j.getString("prompt").length()>20000)return "영상 목록 오류";}
   if(!ACTIVE.compareAndSet(false,true))return "이미 분석 중";
   pending=o;stop=false;status="백그라운드 분석 시작 준비";
   try{c.startForegroundService(new Intent(c,VideoBatchService.class));return "ok";}catch(Exception e){pending=null;ACTIVE.set(false);return "Android 서비스 시작 실패";}
  }catch(Exception e){return "분석 설정 오류";}
 }
 public static void cancel(){stop=true;HttpURLConnection c=connection;if(c!=null)c.disconnect();}
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent intent,int flags,int startId){
  if(intent!=null&&ACTION_STOP.equals(intent.getAction())){cancel();if(worker==null)stopSelf();return START_NOT_STICKY;}
  if(worker!=null)return START_NOT_STICKY;
  JSONObject job=pending;pending=null;
  if(job==null){ACTIVE.set(false);stopSelf();return START_NOT_STICKY;}
  try{
   NotificationManager nm=getSystemService(NotificationManager.class);
   nm.createNotificationChannel(new NotificationChannel(CHANNEL,"MOA 영상 분석",NotificationManager.IMPORTANCE_LOW));
   startForeground(NOTIFICATION_ID,notification("분석 준비 중"));
   PowerManager pm=getSystemService(PowerManager.class);wake=pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"moa:videoBatch");wake.setReferenceCounted(false);wake.acquire(6L*60*60*1000);
   worker=new Thread(()->execute(job),"moa-native-video-batch");worker.start();
  }catch(Exception e){status="서비스 시작 실패";ACTIVE.set(false);releaseWake();stopSelf();}
  return START_NOT_STICKY;
 }
 private Notification notification(String message){
  PendingIntent open=PendingIntent.getActivity(this,0,new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  PendingIntent cancel=PendingIntent.getService(this,1,new Intent(this,VideoBatchService.class).setAction(ACTION_STOP),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  return new Notification.Builder(this,CHANNEL).setContentTitle("MOA Video MAX").setContentText(message).setStyle(new Notification.BigTextStyle().bigText(message)).setSmallIcon(android.R.drawable.stat_sys_download).setOngoing(true).setContentIntent(open).addAction(android.R.drawable.ic_delete,"중단",cancel).build();
 }
 private void report(String m){status=m;main.post(()->{if(ACTIVE.get())try{getSystemService(NotificationManager.class).notify(NOTIFICATION_ID,notification(m));}catch(Exception ignored){}});}
 private void waitSeconds(int seconds)throws InterruptedException{for(int i=0;i<seconds*4&&!stop;i++)Thread.sleep(250);if(stop)throw new InterruptedException();}
 private static final class ApiError extends Exception{final int code;ApiError(int c){super("HTTP "+c);code=c;}}
 private JSONObject request(String key,String model,String id,String prompt)throws Exception{
  JSONObject body=new JSONObject().put("model",model).put("input",new JSONArray().put(new JSONObject().put("type","text").put("text",prompt)).put(new JSONObject().put("type","video").put("uri","https://www.youtube.com/watch?v="+id)));
  int[] waits={5,15,30};
  for(int a=0;;a++){if(stop)throw new InterruptedException();HttpURLConnection c=(HttpURLConnection)new URL("https://generativelanguage.googleapis.com/v1beta/interactions").openConnection();connection=c;
   try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(20000);c.setReadTimeout(180000);c.setRequestMethod("POST");c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("x-goog-api-key",key);c.setDoOutput(true);byte[] b=body.toString().getBytes(StandardCharsets.UTF_8);c.setFixedLengthStreamingMode(b.length);try(OutputStream out=c.getOutputStream()){out.write(b);}int code=c.getResponseCode();
    if(code>=200&&code<300)return new JSONObject(new String(read(c.getInputStream(),2*1024*1024),StandardCharsets.UTF_8));
    if(code!=503||a>=waits.length)throw new ApiError(code);
   }finally{connection=null;c.disconnect();}
   report("Gemini 서버 과부하 · "+waits[a]+"초 후 재시도");waitSeconds(waits[a]);
  }
 }
 private String output(JSONObject d)throws Exception{
  String state=d.optString("status","completed");if(!"completed".equals(state))throw new IOException("응답 미완료");
  StringBuilder b=new StringBuilder();JSONArray steps=d.optJSONArray("steps");if(steps!=null)for(int i=0;i<steps.length();i++){JSONObject s=steps.optJSONObject(i);if(s==null||!"model_output".equals(s.optString("type")))continue;JSONArray content=s.optJSONArray("content");if(content!=null)for(int j=0;j<content.length();j++){JSONObject p=content.optJSONObject(j);if(p!=null&&"text".equals(p.optString("type")))b.append(p.optString("text")).append('\n');}}
  String raw=b.length()>0?b.toString():d.optString("output_text");
  if(Pattern.compile("(?m)^MOA_SOURCE_FAILED[ \\t]*\\r?$").matcher(raw).find())return null;
  if(!Pattern.compile("(?m)^MOA_SOURCE_OK[ \\t]*\\r?$").matcher(raw).find())throw new IOException("원본 확인 성공 표시 없음");
  Matcher m=Pattern.compile("(?m)^\\s*MOA_RESULT_BEGIN[ \\t]*\\r?\\n([\\s\\S]+?)\\r?\\n[ \\t]*MOA_RESULT_END[ \\t]*\\r?$").matcher(raw);
  if(!m.find()||m.group(1).trim().isEmpty())throw new IOException("완결된 분석 결과 없음");return m.group(1).trim();
 }
 private void execute(JSONObject cfg){
  int done=0,held=0,consecutive=0;
  try{String key=cfg.getString("key"),model=cfg.getString("model"),profile=cfg.optString("profile");JSONArray jobs=cfg.getJSONArray("jobs");
   for(int i=0;i<jobs.length()&&!stop;i++){JSONObject j=jobs.getJSONObject(i);String id=j.getString("id");if(file(this,id).exists())continue;JSONObject r=new JSONObject().put("id",id).put("token",UUID.randomUUID().toString()).put("model",model).put("profile",profile).put("completed",System.currentTimeMillis());report("영상 "+(i+1)+"/"+jobs.length()+" · 완료 "+done);
    try{String out=output(request(key,model,id,j.getString("prompt")));if(out==null){r.put("state","unavailable").put("error","원본 접근 실패 보고");}else{r.put("state","done").put("result",out).put("provenance","Gemini 원본 접근 성공 보고 (독립 검증 필요)");done++;}consecutive=0;persist(this,r);
    }catch(ApiError e){if(stop)break;r.put("state","error").put("error",e.getMessage());persist(this,r);if(e.code==503){held++;consecutive++;if(consecutive>=3){report("서버 과부하 연속 3건 · 일시 중단");return;}waitSeconds(10);continue;}report("API 오류 "+e.code+" · 일시 중단");return;
    }catch(InterruptedException e){break;}catch(Exception e){if(stop)break;r.put("state","error").put("error","응답 또는 저장 오류 · 수동 재개 필요");persist(this,r);report("응답 또는 저장 오류 · 일시 중단");return;}
   }
   report((stop?"분석 중단":"분석 종료")+" · 완료 "+done+"개 · 보류 "+held+"개");
  }catch(Exception e){report("백그라운드 분석 중단 · 저장된 자료 유지");}
  finally{pending=null;releaseWake();ACTIVE.set(false);main.post(()->{stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();});}
 }
 private void releaseWake(){if(wake!=null&&wake.isHeld())try{wake.release();}catch(Exception ignored){}}
 @Override public void onTimeout(int startId,int fgsType){status="Android 실행 한도 도달 · 재개 필요";cancel();releaseWake();stopForeground(STOP_FOREGROUND_REMOVE);stopSelf();}
 @Override public void onDestroy(){cancel();releaseWake();super.onDestroy();}
}