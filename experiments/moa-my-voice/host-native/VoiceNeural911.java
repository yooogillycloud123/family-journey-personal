package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.core.Delegate;
import com.google.mediapipe.tasks.audio.texttospeech.*;
/** On-device Kokoro, real PCM and alignment. Explicit install/enable, no transcript upload. */
final class VoiceNeural911 {
 static final long MODEL_BYTES=294783298L;
 static final String MODEL_HASH="e7b931ee5d4b7104012a838c9eee240d19ea69cb3ca269041a3274f83dbb7fa1";
 static final String MODEL_URL="https://huggingface.co/litert-community/Kokoro-82M/resolve/bf1c2405642aa310bd210205c22d3ae1abc253fb/kokoro_int8_fp16.litertlm";
 static final long GPU_BYTES=294750530L;
 static final String GPU_HASH="1ef178b127ec48c737daf17eabb4cea5f6b3ffbc510aced270fe5c267bbeac52";
 static final String GPU_URL="https://huggingface.co/litert-community/Kokoro-82M/resolve/bf1c2405642aa310bd210205c22d3ae1abc253fb/kokoro_int8_gpu_fp16.litertlm";
 static final String[] VOICES={"af_heart","af_bella","af_alloy","af_aoede","af_jessica","af_kore","af_nicole","af_nova","af_river","af_sarah","af_sky","am_michael","am_adam","am_echo","am_eric","am_fenrir","am_liam","am_onyx","am_puck","am_santa"};
 static final String SAMPLE="Hey, how's it going? I've been thinking about what you said. I'll give you a call in a bit.";
 interface Listener {boolean fallback(String text,String id);void range(String id,int start,int end);void done(String id);void error(String id);void stopLegacy();void chooseLegacy();void reset();}
 final Activity a;final Listener listener;final SharedPreferences prefs;final File model,gpuModel;
 final ExecutorService executor=Executors.newSingleThreadExecutor(),downloads=Executors.newSingleThreadExecutor();
 final java.util.concurrent.atomic.AtomicLong epoch=new java.util.concurrent.atomic.AtomicLong();
 final ExecutorService player=Executors.newSingleThreadExecutor();final java.util.concurrent.atomic.AtomicLong prefetchEpoch=new java.util.concurrent.atomic.AtomicLong();volatile String prepared="";volatile String stage="idle",progress="";volatile boolean bulk;volatile long pending929=-1;volatile java.util.List<String> bulkTargets929=java.util.Collections.emptyList();
 volatile AudioTrack track;volatile boolean closed,installing,cancelDownload;volatile HttpURLConnection downloadConnection;
 TextToSpeech engine;String loadedVoice="",loadedHash="",verifiedHash="";long cacheBytes;
 VoiceNeural911(Activity a,Listener l){this.a=a;listener=l;prefs=a.getSharedPreferences("moa_neural911",0);model=new File(new File(a.getFilesDir(),"neural_tts"),"kokoro_int8_fp16.litertlm");gpuModel=new File(model.getParentFile(),"kokoro_int8_gpu_fp16.litertlm");}
 boolean enabled(){return prefs.getBoolean("enabled",false);}
 String voice(){return prefs.getString("voice","af_heart");}
 void toast(String s){a.runOnUiThread(()->{if(!closed&&!a.isFinishing()&&!a.isDestroyed())Toast.makeText(a,s,Toast.LENGTH_LONG).show();});}
 boolean active(long token){return !closed&&epoch.get()==token;}
 void ui(long token,Runnable r){a.runOnUiThread(()->{if(active(token)&&!a.isFinishing()&&!a.isDestroyed())r.run();});}
 boolean gpu(){return prefs.getBoolean("gpu919",false);}
 boolean present(boolean g){File f=g?gpuModel:model;return f.isFile()&&f.length()==(g?GPU_BYTES:MODEL_BYTES);}
 boolean modelPresent(){return present(gpu());}
 String modelHash(){return gpu()?GPU_HASH:MODEL_HASH;}
 void selectBackend(boolean g){listener.reset();stop();prefetchEpoch.incrementAndGet();bulk=false;bulkTargets929=java.util.Collections.emptyList();prefs.edit().putBoolean("gpu919",g).apply();}
 boolean ready(String text,int offset,String selected){try{for(int[] p:VoiceAudio917.parts(text))if(p[1]>offset&&!cacheFile(text.substring(p[0],p[1]),selected).isFile())return false;return true;}catch(Exception e){return false;}}
 boolean play(String text,int offset,String id){return playMode(text,offset,id,1f,false);}
 boolean practiceReady(String text){return enabled()&&modelPresent()&&ready(text,0,voice());}
 boolean practicePlay(String text,String id,float speed){return playMode(text,0,id,speed,true);}
 void preparePractice(java.util.List<String> texts){if(!enabled()||!modelPresent()||bulk||pending929>=0)return;boolean missing=false;for(String t:texts)if(!ready(t,0,voice()))missing=true;if(missing)queuePrepare(texts,false);}
 boolean playMode(String text,int offset,String id,float speed,boolean neuralOnly){stop();listener.stopLegacy();if(text==null||offset<0||offset>=text.length()||closed)return false;
  if(!enabled()){if(neuralOnly){toast("신경망 음성을 먼저 선택하세요.");return false;}return listener.fallback(text.substring(offset),id);}
  if(!modelPresent()||text.length()>6000){toast(!modelPresent()?"선택한 신경망 모델을 설치하세요.":"본문이 너무 깁니다. 페이지 또는 문장별로 재생하세요.");return false;}
  long token=epoch.get();String selected=voice();String hash=modelHash();boolean cold=!ready(text,offset,selected);
  if(cold||id.equals("voice911-sample")){prefetchEpoch.incrementAndGet();bulk=false;}
  pending929=token;progress=cold?"신경망 "+(gpu()?"GPU":"CPU")+" 준비 중 · 완료 즉시 자동 재생":"신경망 음성 재생 준비";
  player.execute(()->run(text,offset,id,selected,token,hash,speed,neuralOnly));return true;
 }
 void stop(){epoch.incrementAndGet();pending929=-1;progress="";AudioTrack t=track;if(t!=null)try{t.pause();}catch(Exception ignored){}}
 void close(){closed=true;stop();cancelDownload=true;HttpURLConnection c=downloadConnection;if(c!=null)c.disconnect();downloads.shutdownNow();prefetchEpoch.incrementAndGet();player.shutdownNow();executor.execute(()->{if(engine!=null)try{engine.close();}catch(Throwable ignored){}engine=null;});executor.shutdown();}
 void settings(){
  String info=enabled()&&modelPresent()?(gpu()?"Kokoro GPU 모델 선택":"Kokoro CPU 모델 선택"):"기존 기기 음성 사용 중";
  String[] choices={present(true)?"GPU 최적화 Kokoro · 음성 선택":"GPU 최적화 Kokoro 설치 (약 295MB)",present(false)?"CPU 호환 Kokoro · 음성 선택":"CPU 호환 Kokoro 설치 (약 295MB)","기존 오프라인 음성 선택 · 비교 듣기","기존 음성으로 전환","신경망 음성 정보 · 마지막 오류","현재 본문 음성 미리 준비","재생 모델 팝업 · "+(routeToast961(a)?"ON":"OFF")};
  new AlertDialog.Builder(a).setTitle("영어 음성 · "+info).setItems(choices,(d,i)->{if(i<2){boolean g=i==0;if(present(g)){selectBackend(g);voiceDialog();}else consent(g);}else if(i==2){listener.reset();stop();prefs.edit().putBoolean("enabled",false).apply();listener.chooseLegacy();}else if(i==3){listener.reset();stop();listener.stopLegacy();prefs.edit().putBoolean("enabled",false).apply();toast("기존 음성으로 전환");}else if(i==6){setRouteToast961(a,!routeToast961(a));settings();}else if(i==5){String t=prepared;prepared="";prepare(t);toast("현재 본문 음성 준비 요청");}else new AlertDialog.Builder(a).setTitle("Kokoro-82M · 오프라인 베타").setMessage("MediaPipe 1.3.0 · "+(gpu()?"GPU 전용 모델 (실제 가속 여부 미검증)":"CPU 호환 모델")+"\n합성: "+prefs.getLong("synth_ms919",-1)+" ms / 음성 "+prefs.getLong("audio_ms919",-1)+" ms · 첫 PCM 전달 "+prefs.getLong("first_write_ms919",-1)+" ms\n마지막 상태: "+prefs.getString("last_diag917","기록 없음")+"\nGPU 마지막 오류: "+prefs.getString("last_gpu_error925","기록 없음")+"\n연속 재생 구간: "+prefs.getInt("segments925",0)+" / 버퍼 언더런: "+prefs.getInt("underrun925",-1)).setPositiveButton("확인",null).show();}).setNegativeButton("닫기",null).show();
 }
 void consent(boolean g){if(installing){toast("모델 다운로드 진행 중");return;}new AlertDialog.Builder(a).setTitle(g?"GPU 최적화 음성 모델":"CPU 호환 음성 모델").setMessage("약 295MB를 한 번 다운로드합니다. 기존 모델은 유지합니다. Wi-Fi 권장. 녹음·영어 본문은 전송하지 않습니다. SHA-256 검증 후에만 사용합니다.").setPositiveButton("다운로드",(d,i)->install(g)).setNegativeButton("취소",null).show();}
 void install(boolean g){if(installing||closed)return;final File target=g?gpuModel:model;final long bytes=g?GPU_BYTES:MODEL_BYTES;final String hash=g?GPU_HASH:MODEL_HASH,url=g?GPU_URL:MODEL_URL;installing=true;cancelDownload=false;ProgressDialog dialog=new ProgressDialog(a);dialog.setTitle("Kokoro 음성 모델");dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);dialog.setMax(100);dialog.setCancelable(false);dialog.setButton(ProgressDialog.BUTTON_NEGATIVE,"취소",(d,i)->{cancelDownload=true;HttpURLConnection c=downloadConnection;if(c!=null)c.disconnect();});dialog.show();
  downloads.execute(()->{File tmp=new File(target.getParentFile(),target.getName()+".partial");String error=null;try{if(!model.getParentFile().isDirectory()&&!model.getParentFile().mkdirs())throw new IOException("directory");if(model.getParentFile().getUsableSpace()<bytes+64*1024*1024L)throw new IOException("저장 공간 부족");
   HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();downloadConnection=c;c.setConnectTimeout(20000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(true);c.setRequestProperty("Accept-Encoding","identity");if(c.getResponseCode()!=200||!"https".equals(c.getURL().getProtocol()))throw new IOException("model response");
   MessageDigest md=MessageDigest.getInstance("SHA-256");long count=0;int previous=-1;try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){if(closed||cancelDownload)throw new InterruptedIOException("cancelled");count+=n;if(count>bytes)throw new IOException("model size");out.write(b,0,n);md.update(b,0,n);int pc=(int)(count*100/bytes);if(pc!=previous){previous=pc;a.runOnUiThread(()->{if(dialog.isShowing())dialog.setProgress(pc);});}}out.getFD().sync();}
   if(count!=bytes||!hash.equals(hex(md.digest())))throw new IOException("model hash/size mismatch");if(closed||cancelDownload)throw new InterruptedIOException("cancelled");if(!tmp.renameTo(target))throw new IOException("model rename");
  }catch(Exception e){error=e.getMessage()==null?"download error":e.getMessage();}finally{HttpURLConnection c=downloadConnection;downloadConnection=null;if(c!=null)c.disconnect();tmp.delete();installing=false;String failure=error;a.runOnUiThread(()->{if(closed||a.isFinishing())return;if(dialog.isShowing())dialog.dismiss();if(failure==null){selectBackend(g);voiceDialog();}else toast("음성 모델 설치 실패 · 기존 음성 유지 ("+failure+")");});}});
 }
 void voiceDialog(){String[] names=new String[VOICES.length];int selected=0;for(int i=0;i<VOICES.length;i++){String v=VOICES[i],n=v.substring(3);names[i]=(v.startsWith("af_")?"미국 영어 여성 · ":"미국 영어 남성 · ")+Character.toUpperCase(n.charAt(0))+n.substring(1)+(v.equals("af_heart")||v.equals("af_bella")?" · 추천":"");if(v.equals(voice()))selected=i;}new AlertDialog.Builder(a).setTitle("미국 영어 20종 · 선택 및 비교 듣기").setSingleChoiceItems(names,selected,(d,i)->{listener.reset();stop();prefetchEpoch.incrementAndGet();bulk=false;bulkTargets929=java.util.Collections.emptyList();prefs.edit().putString("voice",VOICES[i]).putBoolean("enabled",true).apply();d.dismiss();toast("신경망 샘플 · 최초 합성은 시간이 걸릴 수 있습니다.");play(SAMPLE,0,"voice911-sample");}).setNegativeButton("닫기",null).show();}
 static String hex(byte[] bytes){StringBuilder s=new StringBuilder();for(byte b:bytes)s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();}
 void ensure(String selected)throws Exception{boolean g=gpu();String hash=modelHash();File f=g?gpuModel:model;if(!hash.equals(verifiedHash)){if(!present(g))throw new IOException("model missing");MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}if(!hash.equals(hex(md.digest())))throw new IOException("model hash");verifiedHash=hash;}
  if(engine!=null&&(!selected.equals(loadedVoice)||!hash.equals(loadedHash)))resetEngine925();
  if(engine==null){BaseOptions options=BaseOptions.builder().setModelAssetPath(f.getAbsolutePath()).setDelegate(g?Delegate.GPU:Delegate.CPU).build();try{engine=TextToSpeech.create(new TextToSpeechOptions(options,selected,"en-US",1f,64,a.getCacheDir().getAbsolutePath()));boolean found=false;for(VoiceInfo v:engine.listVoices())if(selected.equals(v.getVoiceId()))found=true;if(!found)throw new IOException("selected voice unavailable");loadedVoice=selected;loadedHash=hash;}catch(Exception|LinkageError e){resetEngine925();throw e;}}
 }
 void resetEngine925(){TextToSpeech old=engine;engine=null;loadedVoice="";loadedHash="";if(old!=null)try{old.close();}catch(Throwable ignored){}}
 static final class Inference925 extends IOException {final String phase;Inference925(String p,Throwable e){super(p,e);phase=p;}}
 static String detail925(Throwable e){Throwable c=e instanceof Inference925&&e.getCause()!=null?e.getCause():e;StringBuilder out=new StringBuilder(e instanceof Inference925?((Inference925)e).phase+" · ":"");out.append(c.getClass().getSimpleName()).append(" · ").append(safeReason(c));int n=0;for(StackTraceElement x:c.getStackTrace())if(x.getClassName().startsWith("com.google.mediapipe.")||x.getClassName().startsWith("android.media.")){out.append(" · ").append(x.getClassName().substring(x.getClassName().lastIndexOf('.')+1)).append(".").append(x.getMethodName());if(++n>=2)break;}return out.toString();}
 static final class Clip {final short[] pcm;final int[] lo,hi,frame;Clip(short[] p,int[] l,int[] h,int[] f){pcm=p;lo=l;hi=h;frame=f;}}
 File cacheDir(){return new File(a.getNoBackupFilesDir(),"neural_pcm917");}
 File cacheFile(String t,String v)throws Exception{return cacheFile(t,v,modelHash());}
 File cacheFile(String t,String v,String hash)throws Exception{return new File(cacheDir(),hex(MessageDigest.getInstance("SHA-256").digest(("917:"+hash+":"+v+":"+t).getBytes(java.nio.charset.StandardCharsets.UTF_8)))+".pcm");}
 Clip readClip(File f,String text){if(!f.isFile())return null;try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(f)))){if(in.readInt()!=917)throw new IOException("format");int count=in.readInt(),w=in.readInt();if(count<200||count>24000*300||w<0||w>text.length())throw new IOException("length");if(f.length()!=12L+12L*w+2L*count)throw new IOException("size");int[] l=new int[w],h=new int[w],p=new int[w];for(int i=0;i<w;i++){l[i]=in.readInt();h[i]=in.readInt();p[i]=in.readInt();if(l[i]<0||h[i]<=l[i]||h[i]>text.length()||p[i]<0||p[i]>=count||(i>0&&(p[i]<p[i-1]||l[i]<l[i-1])))throw new IOException("offset");}short[] pcm=new short[count];for(int i=0;i<count;i++)pcm[i]=in.readShort();f.setLastModified(System.currentTimeMillis());return new Clip(pcm,l,h,p);}catch(Exception e){f.delete();return null;}}
 void saveClip(File f,Clip c)throws Exception{File dir=f.getParentFile();if(!dir.isDirectory()&&!dir.mkdirs())return;android.util.AtomicFile af=new android.util.AtomicFile(f);FileOutputStream raw=af.startWrite();try{DataOutputStream out=new DataOutputStream(new BufferedOutputStream(raw));out.writeInt(917);out.writeInt(c.pcm.length);out.writeInt(c.lo.length);for(int i=0;i<c.lo.length;i++){out.writeInt(c.lo[i]);out.writeInt(c.hi[i]);out.writeInt(c.frame[i]);}for(short x:c.pcm)out.writeShort(x);out.flush();af.finishWrite(raw);}catch(Exception e){af.failWrite(raw);throw e;}File[] files=dir.listFiles((d,k)->k.endsWith(".pcm"));if(files!=null){Arrays.sort(files,Comparator.comparingLong(File::lastModified));long total=0;for(File x:files)total+=x.length();for(File x:files){if(total<=192L*1024*1024)break;long z=x.length();if(x.delete())total-=z;}}}
 Clip clip(String text,String selected)throws Exception{String hash=modelHash();stage="CACHE";File f=cacheFile(text,selected,hash);Clip c=readClip(f,text);if(c!=null)return c;stage="MODEL_INIT";try{ensure(selected);}catch(Exception|LinkageError e){throw new Inference925("MODEL_INIT",e);}if(!hash.equals(loadedHash)||!hash.equals(modelHash()))throw new InterruptedIOException("cancelled");stage="SYNTHESIS";long begin=SystemClock.elapsedRealtime();AudioResult r;try{r=engine.synthesize(text);}catch(IllegalStateException e){resetEngine925();if(!hash.equals(modelHash())||!selected.equals(voice()))throw new InterruptedIOException("cancelled");try{ensure(selected);r=engine.synthesize(text);}catch(Exception|LinkageError retry){resetEngine925();throw new Inference925("SYNTHESIS_RETRY",retry);}}catch(Exception|LinkageError e){resetEngine925();throw new Inference925("SYNTHESIS",e);}prefs.edit().putLong("synth_ms919",SystemClock.elapsedRealtime()-begin).putLong("audio_ms919",r.getSamples().length*1000L/r.getSampleRateHz()).apply();stage="ALIGNMENT";validatePcm(r);float[] samples=r.getSamples();List<WordTimestamp> words=usableWords(text,r);short[] pcm=new short[samples.length];for(int i=0;i<pcm.length;i++)pcm[i]=(short)Math.round(Math.max(-1f,Math.min(1f,samples[i]))*32767f);int[] lo=new int[words.size()],hi=lo.clone(),frame=lo.clone();for(int i=0;i<lo.length;i++){WordTimestamp w=words.get(i);lo[i]=w.getStartChar();hi[i]=w.getEndChar();frame[i]=Math.max(0,Math.min(pcm.length-1,Math.round(w.getStartSec()*24000)));}c=new Clip(pcm,lo,hi,frame);if(!hash.equals(modelHash()))throw new InterruptedIOException("cancelled");try{saveClip(f,c);}catch(Exception ignored){}return c;}
 void diagnostic(String s){prefs.edit().putString("last_diag917",s).apply();android.util.Log.w("MOA_NEURAL917",s);}
 static boolean routeToast961(Context c){return c.getSharedPreferences("moa_neural911",0).getBoolean("route_toast961",false);}
 static void setRouteToast961(Context c,boolean on){c.getSharedPreferences("moa_neural911",0).edit().putBoolean("route_toast961",on).apply();}
 static String routeLabel959(Context c){SharedPreferences p=c.getSharedPreferences("moa_neural911",0);return p.getBoolean("enabled",false)?"Kokoro "+(p.getBoolean("gpu919",false)?"GPU 모델":"CPU 모델")+" · "+p.getString("voice","af_heart"):"선택된 기기 오프라인 음성";}
 String route959(){return routeLabel959(a);}
 String status(){return enabled()?progress:"";}
 void prepare(String text){prepareNearby(text,java.util.Collections.emptyList());}
 void prepareNearby(String text,java.util.List<String> nearby){if(text==null||text.trim().isEmpty())return;prepared=text;if(!enabled()||!modelPresent()||bulk||pending929>=0)return;ArrayList<String> ordered=new ArrayList<>();ordered.add(text);ordered.addAll(nearby);for(String t:ordered)if(!ready(t,0,voice())){queuePrepare(ordered,false);return;}}
 void prepareAll(java.util.List<String> texts){if(!enabled()||!modelPresent()){toast("Kokoro 음성을 먼저 설치하고 선택하세요.");return;}queuePrepare(texts,true);}
 void queuePrepare(java.util.List<String> texts,boolean all){if(all)bulkTargets929=new ArrayList<>(texts);long ticket=prefetchEpoch.incrementAndGet();bulk=all;String selected=voice();LinkedHashSet<String> segments=VoiceSpeech921.preparation(texts);if(segments.isEmpty()){bulk=false;return;}progress="신경망 음성 준비 0/"+segments.size();executor.execute(()->{int done=0;for(String segment:segments){if(closed||ticket!=prefetchEpoch.get())return;try{clip(segment,selected);if(ticket==prefetchEpoch.get())progress="신경망 음성 준비 "+(++done)+"/"+segments.size();}catch(Exception|LinkageError e){if(gpu()&&ticket==prefetchEpoch.get()&&e instanceof Inference925&&present(false)){prefs.edit().putBoolean("gpu919",false).apply();prefs.edit().putString("last_gpu_error925",detail925(e)).apply();diagnostic("GPU 준비 실패 · "+detail925(e));bulk=false;toast("GPU 합성 실패 · CPU 신경망으로 다시 준비합니다.");queuePrepare(texts,all);return;}diagnostic("PREPARE · "+detail925(e));if(ticket==prefetchEpoch.get()){bulk=false;progress="신경망 음성 준비 실패 · 메뉴에서 오류 확인";}return;}}if(ticket==prefetchEpoch.get()){bulk=false;if(all)bulkTargets929=java.util.Collections.emptyList();if(pending929<0)progress="신경망 음성 준비 완료";}});}
 void clearPrepared(){String old=prepared;prepared="";bulk=false;prefetchEpoch.incrementAndGet();executor.execute(()->{for(String segment:VoiceSpeech921.preparation(java.util.Collections.singletonList(old)))for(String v:VOICES)for(String hash:new String[]{MODEL_HASH,GPU_HASH})try{cacheFile(segment,v,hash).delete();}catch(Exception ignored){}});}
 static String safeReason(Throwable e){String m=e.getMessage();if(m==null)return "";for(String s:new String[]{"model missing","model hash","selected voice unavailable","PCM size/rate","nonfinite PCM","silent PCM","missing word timestamps","invalid alignment","incomplete alignment","seek alignment","AudioTrack","playback timeout"})if(m.equals(s))return s;return "details omitted";}
 static void validatePcm(AudioResult r)throws IOException{float[] samples=r.getSamples();int rate=r.getSampleRateHz();if(rate!=24000||samples.length<200||samples.length>rate*300)throw new IOException("PCM size/rate");float peak=0;for(float f:samples){if(!Float.isFinite(f))throw new IOException("nonfinite PCM");peak=Math.max(peak,Math.abs(f));}if(peak<.0001f)throw new IOException("silent PCM");}
 static List<WordTimestamp> usableWords(String text,AudioResult r){ArrayList<WordTimestamp> out=new ArrayList<>();List<WordTimestamp> words=r.getWordTimestamps();if(words==null)return out;int last=0;float time=0;for(WordTimestamp w:words){int b=w.getStartChar(),e=w.getEndChar();float st=w.getStartSec(),en=w.getEndSec();if(b<last||e<=b||e>text.length()||!Float.isFinite(st)||!Float.isFinite(en)||st<time||en<st||en>r.getSamples().length/(float)r.getSampleRateHz()+.1f)continue;out.add(w);last=e;time=st;}return out;}
 static void validate(String text,AudioResult r)throws IOException{validatePcm(r);float[] samples=r.getSamples();int rate=r.getSampleRateHz();List<WordTimestamp> words=r.getWordTimestamps();if(words==null||words.isEmpty())throw new IOException("missing word timestamps");int last=0;float time=0;boolean[] covered=new boolean[text.length()];for(WordTimestamp w:words){int b=w.getStartChar(),e=w.getEndChar();float st=w.getStartSec(),en=w.getEndSec();if(b<last||e<=b||e>text.length()||!Float.isFinite(st)||!Float.isFinite(en)||st<time-.04f||en<st||en>samples.length/(float)rate+.1f)throw new IOException("invalid alignment");for(int i=b;i<e;i++)covered[i]=true;last=e;time=st;}for(int i=0;i<text.length();i++)if(Character.isLetterOrDigit(text.charAt(i))&&!covered[i])throw new IOException("incomplete alignment");
 }
 void run(String text,int offset,String id,String selected,long token){run(text,offset,id,selected,token,modelHash());}
 void run(String text,int offset,String id,String selected,long token,String hash){run(text,offset,id,selected,token,hash,1f,false);}
 void run(String text,int offset,String id,String selected,long token,String hash,float speed,boolean neuralOnly){
  boolean started=false;long startMs=SystemClock.elapsedRealtime();String step="CACHE_READ";AudioTrack t=null;
  try{
   ArrayList<int[]> remain=new ArrayList<>();for(int[] part:VoiceAudio917.parts(text))if(part[1]>offset)remain.add(part);
   boolean streaming=id.startsWith("voice907-preview-")&&remain.size()>1&&!ready(text,offset,selected);
   int groups=streaming?remain.size():1,totalSegments=0,totalUnderruns=0;boolean partial=false;
   for(int group=0;group<groups;group++){
   ArrayList<VoiceContinuous925.Part> clips=new ArrayList<>();
   java.util.List<int[]> portion=streaming?remain.subList(group,group+1):remain;
   for(int[] part:portion){
    if(!active(token))return;String segment=text.substring(part[0],part[1]);Clip c=readClip(cacheFile(segment,selected,hash),segment);
    if(c==null){step="SYNTHESIS";progress="신경망 "+(hash.equals(GPU_HASH)?"GPU":"CPU")+" 준비 중 · 완료 즉시 자동 재생";c=executor.submit(()->{if(!active(token)||!hash.equals(modelHash()))throw new InterruptedIOException("cancelled");return clip(segment,selected);}).get();}
    if(!active(token))return;clips.add(new VoiceContinuous925.Part(c.pcm,c.lo,c.hi,c.frame,part[0],part[1]));
   }
   if(streaming&&group+1<groups){int[] next=remain.get(group+1);String ahead=text.substring(next[0],next[1]);executor.execute(()->{if(active(token)&&hash.equals(modelHash()))try{clip(ahead,selected);}catch(Exception|LinkageError ignored){}});}
   step="JOIN";VoiceContinuous925.Joined j=VoiceContinuous925.join(text,offset,clips);if(j.pcm.length==0)throw new IOException("PCM size/rate");if(!active(token))return;
   step="PLAYBACK";int buffer=Math.max(9600,2*Math.max(4800,AudioTrack.getMinBufferSize(24000,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT)));
   t=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(24000).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(buffer).setTransferMode(AudioTrack.MODE_STREAM).build();
   if(t.getState()!=AudioTrack.STATE_INITIALIZED)throw new IOException("AudioTrack");if(!active(token))return;track=t;step="PLAYBACK_SPEED";if(speed!=1f)t.setPlaybackParams(new PlaybackParams().allowDefaults().setSpeed(Math.max(.75f,Math.min(1.15f,speed))).setPitch(1f));
   step="PLAYBACK";int sent=t.write(j.pcm,0,Math.min(j.pcm.length,buffer/2),AudioTrack.WRITE_NON_BLOCKING);if(sent<0)throw new IOException("AudioTrack");if(!active(token))return;t.play();if(sent>0&&!started){started=true;prefs.edit().putLong("first_write_ms919",SystemClock.elapsedRealtime()-startMs).apply();}progress="신경망 "+(hash.equals(GPU_HASH)?"GPU 모델":"CPU 모델")+" · 연속 재생 중";
   int ix=0,previous=-1;long last=SystemClock.elapsedRealtime();
   while(active(token)){int head=t.getPlaybackHeadPosition();while(ix<j.lo.length&&j.frames[ix]<=head+360){int lo=j.lo[ix],hi=j.hi[ix];if(hi>lo)ui(token,()->listener.range(id,lo,hi));ix++;}if(head>=j.pcm.length)break;if(head!=previous){last=SystemClock.elapsedRealtime();previous=head;}if(SystemClock.elapsedRealtime()-last>5000)throw new IOException("playback timeout");
    if(sent<j.pcm.length){int wrote=t.write(j.pcm,sent,Math.min(1920,j.pcm.length-sent),AudioTrack.WRITE_NON_BLOCKING);if(wrote<0)throw new IOException("AudioTrack");if(wrote>0){sent+=wrote;if(!started)prefs.edit().putLong("first_write_ms919",SystemClock.elapsedRealtime()-startMs).apply();started=true;}}SystemClock.sleep(8);
   }
   if(active(token)){totalSegments+=j.segments;totalUnderruns+=t.getUnderrunCount();partial|=j.partial;}
   if(track==t)track=null;try{t.stop();}catch(Exception ignored){}t.release();t=null;
   if(!active(token))return;
   }
   if(active(token)){prefs.edit().putInt("segments925",totalSegments).putInt("underrun925",totalUnderruns).apply();progress=partial?"신경망 재생 완료 · 일부 단어 강조 없음":"신경망 음성 준비 완료";diagnostic(partial?"CONTINUOUS_PLAYBACK_OK_PARTIAL_ALIGNMENT":"CONTINUOUS_PLAYBACK_OK");ui(token,()->{listener.done(id);});}
  }catch(Exception|LinkageError e){if(active(token)){Throwable cause=e instanceof ExecutionException&&e.getCause()!=null?e.getCause():e;boolean heard=started;String d=step+" · "+detail925(cause);
   if(!heard&&hash.equals(GPU_HASH)&&gpu()&&cause instanceof Inference925&&present(false)){prefs.edit().putBoolean("gpu919",false).putString("last_gpu_error925",d).apply();prefetchEpoch.incrementAndGet();bulk=false;diagnostic("GPU 합성 실패 · "+d);toast("GPU 합성 실패 · CPU 신경망으로 재시도");if(t!=null){if(track==t)track=null;try{t.release();}catch(Exception ignored){}t=null;}run(text,offset,id,selected,token,MODEL_HASH,speed,neuralOnly);return;}
   progress="신경망 음성 오류 · 기존 음성 자동 전환 안 함";diagnostic(d);ui(token,()->{toast("신경망 음성 오류 · "+d+" · 음성 설정에서 확인");listener.error(id);});}}
  finally{if(t!=null){if(track==t)track=null;try{t.stop();}catch(Exception ignored){}t.release();}if(active(token)&&pending929==token){pending929=-1;if(!bulkTargets929.isEmpty()&&!bulk){queuePrepare(new ArrayList<>(bulkTargets929),true);}else if(id.equals("voice911-sample")&&!prepared.isEmpty())prepare(prepared);}}
 }

}
