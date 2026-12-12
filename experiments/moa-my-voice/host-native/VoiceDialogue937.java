package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.widget.*;
import com.juhyeon.familyjourney.MyVoicePcmDecoder;
import com.k2fsa.sherpa.onnx.SpeakerEmbeddingExtractor;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import org.json.*;

/** Optional recording-scoped, local-only speaker candidate clustering. No identity inference,
 * no cloud voice/embedding transfer, no changes to transcript or existing learning cards. */
final class VoiceDialogue937 {
 private static final ExecutorService EXEC=Executors.newSingleThreadExecutor();
 private static final Set<String> pending=new HashSet<>();
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("myvoice_dialogue937",0);}
 static File side(Context c,String id)throws Exception{HostPlan.require(id.matches("[a-f0-9]{64}"),"DIALOGUE_ID");File d=new File(c.getNoBackupFilesDir(),"myvoice_dialogue937");if(!d.isDirectory()&&!d.mkdirs())throw new IOException("DIALOGUE_DIR");return new File(d,id+".json");}
 static JSONObject draft(Context c,String id)throws Exception{return HostLocalJob.read(HostGptInbox.draft(c,id));}
 static File source(Context c,String id,JSONObject d)throws Exception{for(File f:HostLocalJob.recordings(c))if(f.getName().equals(d.optString("source"))&&HostLocalJob.recordingId(f).equals(id))return f;throw new IOException("DIALOGUE_SOURCE_MISSING");}
 static final class Cluster {
  float[] center;int count=1;
  Cluster(float[] x){center=x.clone();}
  void add(float[] x)throws Exception{float[] sum=center.clone();for(int i=0;i<x.length;i++)sum[i]=center[i]*count+x[i];center=HostOwnerVoice.normal(sum);count++;}
 }
 static int classify(ArrayList<Cluster> groups,float[] x)throws Exception{
  int best=-1;double top=-2,second=-2;
  for(int i=0;i<groups.size();i++){double v=HostOwnerVoice.cosine(groups.get(i).center,x);if(v>top){second=top;top=v;best=i;}else second=Math.max(second,v);}
  if(best>=0&&top>=0.78&&top-second>=0.08){groups.get(best).add(x);return best;}
  if((best<0||top<=0.55)&&groups.size()<8){groups.add(new Cluster(x));return groups.size()-1;}
  return -1;
 }
 static JSONArray labels(ArrayList<Cluster> groups,int[] assignments)throws Exception{
  int count=0;for(Cluster g:groups)if(g.count>=2)count++;
  JSONArray out=new JSONArray();for(int i:assignments)out.put(count>=2&&i>=0&&groups.get(i).count>=2?"화자 "+(char)('A'+i):"화자 미확인");return out;
 }
 static synchronized JSONObject analyze(Context c,String id)throws Exception{
  File dest=side(c,id);JSONObject d=draft(c,id);JSONArray parts=d.getJSONArray("parts");
  if(dest.isFile()){JSONObject old=HostLocalJob.read(dest);if(id.equals(old.optString("id"))&&old.optJSONArray("labels")!=null&&old.getJSONArray("labels").length()==parts.length())return old;}
  if(com.juhyeon.familyjourney.MyVoiceRecorderService.isRecording())throw new IOException("DIALOGUE_RECORDING_ACTIVE");
  HostOwnerVoice.verify(c);File input=source(c,id,d);ArrayList<Cluster> groups=new ArrayList<>();int[] assigned=new int[parts.length()];Arrays.fill(assigned,-1);
  int[] chunk={0};SpeakerEmbeddingExtractor extractor=HostOwnerVoice.extractor(c);
  try{MyVoicePcmDecoder.Consumer sink=wav->{if(Thread.currentThread().isInterrupted()||com.juhyeon.familyjourney.MyVoiceRecorderService.isRecording())throw new IOException("DIALOGUE_RECORDING_ACTIVE");int k=chunk[0]++;short[] pcm=MoaWhisperNative.readPcm(wav);
    for(int i=0;i<parts.length();i++){JSONObject part=parts.getJSONObject(i);if(part.optInt("chunk",0)!=k)continue;long start=part.optLong("startMs",-1),end=part.optLong("endMs",-1);if(start<0||end-start<2000||end>pcm.length/16L)continue;
     try{long middle=start+(end-start)/2;long lo=Math.max(start,middle-5000),hi=Math.min(end,middle+5000);float[] v=HostOwnerVoice.embed(extractor,pcm,(int)(lo*16),(int)(hi*16));assigned[i]=classify(groups,v);}catch(Exception ignored){}
    }
   };
   Uri u=Uri.fromFile(input);if(HostLocalJob.localCapture(c,u))sink.accept(input);else MyVoicePcmDecoder.decode(c,u,sink);
  }finally{extractor.release();}
  JSONObject out=new JSONObject().put("id",id).put("labels",labels(groups,assigned)).put("partCount",parts.length()).put("version",937);
  HostLocalJob.write(dest,out);return out;
 }
 static void enqueue(Context c,String id)throws Exception{
  if(!prefs(c).getBoolean("auto",false)||side(c,id).isFile())return;
  HostOwnerVoice.verify(c);Context app=c.getApplicationContext();synchronized(pending){if(pending.size()>=8||!pending.add(id))return;}
  EXEC.execute(()->{try{analyze(app,id);}catch(Exception|LinkageError ignored){}finally{synchronized(pending){pending.remove(id);}}});
 }
 static void settings(Activity a){
  boolean on=prefs(a).getBoolean("auto",false);
  new AlertDialog.Builder(a).setTitle("화자별 대화 자동 분석").setMessage("동의받은 녹음만 기기 내부에서 분석합니다. 공개 화자 모델 약 28MB가 필요합니다. 화자 A/B는 추정 그룹이며 실제 인물의 신원을 확인하지 않습니다. 짧거나 겹친 발화는 미확인일 수 있습니다. 영어 생성과 기존 본문은 그대로 유지합니다.").setNegativeButton("닫기",null).setNeutralButton("끄기",(d,w)->prefs(a).edit().putBoolean("auto",false).apply()).setPositiveButton(on?"모델 확인":"모델 설치 · 자동 분석 켜기",(d,w)->{Toast.makeText(a,"화자 모델 확인 중",0).show();EXEC.execute(()->{try{HostOwnerVoice.download(a.getApplicationContext());prefs(a).edit().putBoolean("auto",true).commit();a.runOnUiThread(()->{if(!a.isDestroyed())Toast.makeText(a,"화자 자동 분석 ON",1).show();});}catch(Exception|LinkageError e){a.runOnUiThread(()->{if(!a.isDestroyed())Toast.makeText(a,"화자 모델 준비 실패",1).show();});}});}).show();
 }
 static String safeLabel(JSONArray a,int i){String s=a.optString(i,"화자 미확인");return s.matches("화자 [A-H]")?s:"화자 미확인";}
 static String translation(JSONObject card){return card==null?"":card.optString("spoken","").trim();}
 static void open(Activity a,String id,JSONArray cards,Consumer<String> speak,Runnable stop){
  new AlertDialog.Builder(a).setTitle("화자별 대화 학습").setMessage("이 녹음의 화자 그룹을 기기 안에서 추정합니다. 기존 영어 학습자료를 재사용합니다. 모델이 없다면 공개 모델만 다운로드합니다. 원본 음성이나 목소리 특징을 외부로 전송하지 않습니다.").setNegativeButton("취소",null).setPositiveButton("대화 보기",(d,w)->{
   Toast.makeText(a,"화자 분석 중 · 기존 학습자료 유지",1).show();Context app=a.getApplicationContext();
   EXEC.execute(()->{try{File file=side(app,id);if(!file.isFile())HostOwnerVoice.download(app);JSONObject meta=analyze(app,id),original=draft(app,id);a.runOnUiThread(()->{if(!a.isDestroyed()&&!a.isFinishing())try{show(a,original.getJSONArray("parts"),meta.getJSONArray("labels"),cards,speak,stop);}catch(Exception e){Toast.makeText(a,"대화 화면 열기 실패",1).show();}});}catch(Exception|LinkageError e){a.runOnUiThread(()->{if(!a.isDestroyed())Toast.makeText(a,"화자 분석 미완료 · 녹음 종료 후 다시 시도",1).show();});}});
  }).show();
 }
 static int dp(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 static TextView text(Activity a,String value,int sp){TextView t=new TextView(a);t.setText(value);t.setTextSize(sp);t.setPadding(dp(a,8),dp(a,4),dp(a,8),dp(a,4));return t;}
 static void show(Activity a,JSONArray parts,JSONArray labels,JSONArray cards,Consumer<String> speak,Runnable stop)throws Exception{
  Map<String,JSONObject> byKo=new HashMap<>();for(int i=0;i<cards.length();i++){JSONObject card=cards.getJSONObject(i);byKo.putIfAbsent(card.optString("korean").trim(),card);}
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);body.setPadding(dp(a,12),dp(a,8),dp(a,12),dp(a,8));ScrollView scroll=new ScrollView(a);scroll.addView(body);
  body.addView(text(a,"화자 그룹은 음성 유사도 기반 추정입니다. 정확한 신원·겹친 발화 분리는 보장하지 않습니다.",12));
  // Use a ListView rather than a view for every utterance in very long recordings.
  ArrayList<String> rows=new ArrayList<>(),speech=new ArrayList<>();
  for(int i=0;i<parts.length();i++){JSONObject part=parts.getJSONObject(i);String ko=part.optString("text").trim();if(ko.isEmpty())continue;String label=safeLabel(labels,i);String en=translation(byKo.get(ko));if(en.isEmpty()){ArrayList<String> es=new ArrayList<>();for(String chunk:VoiceQueueChunks.split(ko))for(String line:chunk.split("\\n")){String e=translation(byKo.get(line.trim()));if(!e.isEmpty())es.add(e);}en=String.join("\n",es);}
   rows.add(label+"\n"+(en.isEmpty()?"[영어 생성 대기]":en)+"\n"+ko);speech.add(en);
  }
  LinearLayout layout=new LinearLayout(a);layout.setOrientation(1);layout.addView(text(a,"화자 구분은 추정입니다 · 항목을 누르면 영어를 듣습니다.",12));ListView list=new ListView(a);list.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_list_item_1,rows));layout.addView(list,new LinearLayout.LayoutParams(-1,dp(a,420)));list.setOnItemClickListener((p,v,i,k)->{String e=speech.get(i);if(!e.isEmpty())speak.accept(e);});
  AlertDialog dlg=new AlertDialog.Builder(a).setTitle("녹음별 대화 · "+rows.size()+"개 발화").setView(layout).setNegativeButton("닫기",null).create();dlg.setOnDismissListener(d->stop.run());dlg.show();
 }
}
