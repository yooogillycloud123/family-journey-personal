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
 static final String SAMPLE="Hey, how's it going? I've been thinking about what you said. I'll give you a call in a bit.";
 interface Listener {boolean fallback(String text,String id);void range(String id,int start,int end);void done(String id);void error(String id);void stopLegacy();void chooseLegacy();void reset();}
 final Activity a;final Listener listener;final SharedPreferences prefs;final File model;
 final ExecutorService executor=Executors.newSingleThreadExecutor(),downloads=Executors.newSingleThreadExecutor(),playback=Executors.newSingleThreadExecutor();
 final Set<String> pending=Collections.synchronizedSet(new HashSet<>());final ConcurrentHashMap<String,Long> failed=new ConcurrentHashMap<>();final java.util.concurrent.atomic.AtomicLong cacheEpoch=new java.util.concurrent.atomic.AtomicLong();
 final java.util.concurrent.atomic.AtomicLong epoch=new java.util.concurrent.atomic.AtomicLong();
 final LinkedHashMap<String,AudioResult> cache=new LinkedHashMap<>(4,.75f,true);
 volatile AudioTrack track;volatile boolean closed,installing,cancelDownload;volatile HttpURLConnection downloadConnection;
 TextToSpeech engine;String loadedVoice="";boolean verified;long cacheBytes;
 VoiceNeural911(Activity a,Listener l){this.a=a;listener=l;prefs=a.getSharedPreferences("moa_neural911",0);model=new File(new File(a.getFilesDir(),"neural_tts"),"kokoro_int8_fp16.litertlm");}
 boolean enabled(){return prefs.getBoolean("enabled",false);}
 String voice(){return prefs.getString("voice","af_heart");}
 void toast(String s){if(!closed&&!a.isFinishing())Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
 boolean active(long token){return !closed&&epoch.get()==token;}
 void ui(long token,Runnable r){a.runOnUiThread(()->{if(active(token)&&!a.isFinishing()&&!a.isDestroyed())r.run();});}
 boolean modelPresent(){return model.isFile()&&model.length()==MODEL_BYTES;}
 boolean play(String text,int offset,String id){stop();listener.stopLegacy();if(text==null||offset<0||offset>=text.length()||closed)return false;
  if(!enabled()||!modelPresent()||text.length()>6000){if(enabled())toast(!modelPresent()?"신경망 모델 미설치 · 기존 음성":"긴 본문 · 기존 음성");return listener.fallback(text.substring(offset),id);}
  long token=epoch.get();String selected=voice();String key=clipKey(text,selected);
  if(!clipFile(key).isFile()){prepare(text);toast("신경망 음성 준비 중 · 이번 재생은 기존 음성");return listener.fallback(text.substring(offset),id);}
  playback.execute(()->run(text,offset,id,selected,token));return true;
 }
 void stop(){epoch.incrementAndGet();AudioTrack t=track;if(t!=null)try{t.pause();}catch(Exception ignored){}}
 void close(){closed=true;stop();cancelDownload=true;HttpURLConnection c=downloadConnection;if(c!=null)c.disconnect();downloads.shutdownNow();playback.shutdownNow();executor.execute(()->{if(engine!=null)try{engine.close();}catch(Throwable ignored){}engine=null;cache.clear();});executor.shutdown();}
 void settings(){
  String info=enabled()&&modelPresent()?"Kokoro 신경망 음성 사용 중":"기존 기기 음성 사용 중";
  String[] choices={modelPresent()?"Kokoro 신경망 음성 사용 · 비교 듣기":"Kokoro 모델 설치 (약 295MB)","기존 오프라인 음성 선택 · 비교 듣기","기존 음성으로 전환","신경망 음성 정보 및 최근 오류"};
  new AlertDialog.Builder(a).setTitle("영어 음성 · "+info).setItems(choices,(d,i)->{if(i==0){if(modelPresent())voiceDialog();else consent();}else if(i==1){listener.reset();stop();prefs.edit().putBoolean("enabled",false).apply();listener.chooseLegacy();}else if(i==2){listener.reset();stop();listener.stopLegacy();prefs.edit().putBoolean("enabled",false).apply();toast("기존 음성으로 전환");}else new AlertDialog.Builder(a).setTitle("Kokoro-82M · 오프라인 베타").setMessage("공식 MediaPipe Tasks Audio 1.3.0, CPU 모델. 모델 294,783,298 bytes, Apache 2.0. 최초 모델 다운로드 이후 영어 본문은 기기 안에서 합성합니다. 실제 기기 품질·속도는 비교 듣기로 확인하세요. 준비된 음성은 기기에 저장되며, 준비 중에는 기존 음성으로 즉시 재생합니다. 최근 오류: "+prefs.getString("last_error917","없음")+"").setPositiveButton("확인",null).show();}).setNegativeButton("닫기",null).show();
 }
 void consent(){if(installing){toast("모델 다운로드 진행 중");return;}new AlertDialog.Builder(a).setTitle("고품질 음성 모델 설치").setMessage("약 295MB를 한 번 다운로드합니다. Wi-Fi 권장. 녹음·영어 본문은 전송하지 않습니다. SHA-256 검증 후에만 사용합니다.").setPositiveButton("다운로드",(d,i)->install()).setNegativeButton("취소",null).show();}
 void install(){if(installing||closed)return;installing=true;cancelDownload=false;ProgressDialog dialog=new ProgressDialog(a);dialog.setTitle("Kokoro 음성 모델");dialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);dialog.setMax(100);dialog.setCancelable(false);dialog.setButton(ProgressDialog.BUTTON_NEGATIVE,"취소",(d,i)->{cancelDownload=true;HttpURLConnection c=downloadConnection;if(c!=null)c.disconnect();});dialog.show();
  downloads.execute(()->{File tmp=new File(model.getParentFile(),"kokoro.partial");String error=null;try{if(!model.getParentFile().isDirectory()&&!model.getParentFile().mkdirs())throw new IOException("directory");if(model.getParentFile().getUsableSpace()<MODEL_BYTES+64*1024*1024L)throw new IOException("저장 공간 부족");
   HttpURLConnection c=(HttpURLConnection)new URL(MODEL_URL).openConnection();downloadConnection=c;c.setConnectTimeout(20000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(true);c.setRequestProperty("Accept-Encoding","identity");if(c.getResponseCode()!=200||!"https".equals(c.getURL().getProtocol()))throw new IOException("model response");
   MessageDigest md=MessageDigest.getInstance("SHA-256");long count=0;int previous=-1;try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){if(closed||cancelDownload)throw new InterruptedIOException("cancelled");count+=n;if(count>MODEL_BYTES)throw new IOException("model size");out.write(b,0,n);md.update(b,0,n);int pc=(int)(count*100/MODEL_BYTES);if(pc!=previous){previous=pc;a.runOnUiThread(()->{if(dialog.isShowing())dialog.setProgress(pc);});}}out.getFD().sync();}
   if(count!=MODEL_BYTES||!MODEL_HASH.equals(hex(md.digest())))throw new IOException("model hash/size mismatch");if(closed||cancelDownload)throw new InterruptedIOException("cancelled");if(!tmp.renameTo(model))throw new IOException("model rename");
  }catch(Exception e){error=e.getMessage()==null?"download error":e.getMessage();}finally{HttpURLConnection c=downloadConnection;downloadConnection=null;if(c!=null)c.disconnect();tmp.delete();installing=false;String failure=error;a.runOnUiThread(()->{if(closed||a.isFinishing())return;if(dialog.isShowing())dialog.dismiss();if(failure==null)voiceDialog();else toast("음성 모델 설치 실패 · 기존 음성 유지 ("+failure+")");});}});
 }
 void voiceDialog(){String[] names={"미국 영어 여성 · Heart","미국 영어 남성 · Michael"};String[] ids={"af_heart","am_michael"};int selected=voice().equals(ids[1])?1:0;new AlertDialog.Builder(a).setTitle("신경망 음성 선택").setSingleChoiceItems(names,selected,(d,i)->{listener.reset();prefs.edit().putString("voice",ids[i]).putBoolean("enabled",true).apply();d.dismiss();toast("신경망 샘플 준비 중 · 준비 후 다시 비교 듣기");play(SAMPLE,0,"voice911-sample");}).setNegativeButton("닫기",null).show();}
 static String hex(byte[] bytes){StringBuilder s=new StringBuilder();for(byte b:bytes)s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();}
 void ensure(String selected)throws Exception{if(!verified){if(!modelPresent())throw new IOException("model missing");MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(model)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}if(!MODEL_HASH.equals(hex(md.digest())))throw new IOException("model hash");verified=true;}
  if(engine!=null&&!selected.equals(loadedVoice)){engine.close();engine=null;cache.clear();cacheBytes=0;}
  if(engine==null){BaseOptions options=BaseOptions.builder().setModelAssetPath(model.getAbsolutePath()).setDelegate(Delegate.CPU).build();engine=TextToSpeech.create(new TextToSpeechOptions(options,selected,"en-US",1f,64,a.getCacheDir().getAbsolutePath()));boolean found=false;for(VoiceInfo v:engine.listVoices())if(selected.equals(v.getVoiceId()))found=true;if(!found){engine.close();engine=null;throw new IOException("selected voice unavailable");}loadedVoice=selected;}
 }
 AudioResult synth(String text,String selected)throws Exception{String key=selected+"\u0000"+text;AudioResult r=cache.get(key);if(r!=null)return r;ensure(selected);r=engine.synthesize(text);validate(text,r);long bytes=r.getSamples().length*4L;if(bytes<=32L*1024*1024){while(!cache.isEmpty()&&(cacheBytes+bytes>32L*1024*1024||cache.size()>=3)){Iterator<AudioResult> it=cache.values().iterator();cacheBytes-=it.next().getSamples().length*4L;it.remove();}cache.put(key,r);cacheBytes+=bytes;}return r;}
 static void validate(String text,AudioResult r)throws IOException{float[] samples=r.getSamples();int rate=r.getSampleRateHz();if(rate!=24000||samples.length<200||samples.length>rate*300)throw new IOException("PCM size/rate");float peak=0;for(float f:samples){if(!Float.isFinite(f))throw new IOException("nonfinite PCM");peak=Math.max(peak,Math.abs(f));}if(peak<.0001f)throw new IOException("silent PCM");
  List<WordTimestamp> words=r.getWordTimestamps();if(words==null||words.isEmpty())throw new IOException("missing word timestamps");int last=0;float time=0;boolean[] covered=new boolean[text.length()];for(WordTimestamp w:words){int b=w.getStartChar(),e=w.getEndChar();float st=w.getStartSec(),en=w.getEndSec();if(b<last||e<=b||e>text.length()||!Float.isFinite(st)||!Float.isFinite(en)||st<time-.04f||en<st||en>samples.length/(float)rate+.1f)throw new IOException("invalid alignment");for(int i=b;i<e;i++)covered[i]=true;last=e;time=st;}for(int i=0;i<text.length();i++)if(Character.isLetterOrDigit(text.charAt(i))&&!covered[i])throw new IOException("incomplete alignment");
 }

 static final class Mark {final int b,e;final float st,en;Mark(int b,int e,float st,float en){this.b=b;this.e=e;this.st=st;this.en=en;}}
 static final class Clip {final short[] pcm;final ArrayList<Mark> words;Clip(short[] p,ArrayList<Mark> w){pcm=p;words=w;}}
 String clipKey(String text,String selected){try{return HostStudy.hash("917-pcm-v1\n"+MODEL_HASH+"\n"+selected+"\n"+text);}catch(Exception e){throw new IllegalStateException(e);}}
 File clipDir(){return new File(a.getNoBackupFilesDir(),"neural_tts_pcm917");}
 File clipFile(String key){return new File(clipDir(),key+".pcm");}
 void diagnostic(String stage,Throwable e){String reason=e.getClass().getSimpleName();String message=e.getMessage();if(message!=null&&Arrays.asList("model missing","model hash","selected voice unavailable","PCM size/rate","nonfinite PCM","silent PCM","missing word timestamps","invalid alignment","incomplete alignment","seek alignment","AudioTrack","playback timeout","cache format","cache bounds","cache alignment","cache silent").contains(message))reason+=":"+message;prefs.edit().putString("last_error917",stage+" / "+reason).apply();android.util.Log.w("MOA_NEURAL917",stage+" / "+reason);}
 void prepare(String text){if(closed||!enabled()||!modelPresent()||text==null||text.isEmpty()||text.length()>6000)return;String selected=voice(),key=clipKey(text,selected);if(clipFile(key).isFile()||failed.getOrDefault(key,0L)>SystemClock.elapsedRealtime())return;
  synchronized(pending){if(pending.size()>=2||!pending.add(key))return;}long generation=cacheEpoch.get();
  executor.execute(()->{try{if(closed||generation!=cacheEpoch.get())return;AudioResult r=synth(text,selected);if(closed||generation!=cacheEpoch.get())return;writeClip(key,r);prefs.edit().remove("last_error917").apply();}catch(Exception|LinkageError e){failed.put(key,SystemClock.elapsedRealtime()+120000L);diagnostic("PREPARE",e);}finally{pending.remove(key);}});
 }
 void clearPrepared(){cacheEpoch.incrementAndGet();executor.execute(()->{cache.clear();cacheBytes=0;failed.clear();File[] files=clipDir().listFiles();if(files!=null)for(File f:files)if(f.getName().endsWith(".pcm")||f.getName().endsWith(".new")||f.getName().endsWith(".bak"))f.delete();});}
 void writeClip(String key,AudioResult r)throws IOException{File dir=clipDir();if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("cache directory");File target=clipFile(key);android.util.AtomicFile af=new android.util.AtomicFile(target);FileOutputStream raw=af.startWrite();try{DataOutputStream out=new DataOutputStream(new BufferedOutputStream(raw));float[] samples=r.getSamples();List<WordTimestamp> words=r.getWordTimestamps();out.writeInt(0x4d393137);out.writeInt(samples.length);out.writeInt(words.size());for(WordTimestamp w:words){out.writeInt(w.getStartChar());out.writeInt(w.getEndChar());out.writeFloat(w.getStartSec());out.writeFloat(w.getEndSec());}for(float f:samples)out.writeShort((short)Math.round(Math.max(-1f,Math.min(1f,f))*32767f));out.flush();af.finishWrite(raw);}catch(IOException|RuntimeException e){af.failWrite(raw);throw e;}File[] all=dir.listFiles((d,name)->name.endsWith(".pcm"));if(all!=null){Arrays.sort(all,Comparator.comparingLong(File::lastModified));long total=0;for(File f:all)total+=f.length();for(File f:all)if(total>128L*1024*1024&&!f.equals(target)){long size=f.length();if(f.delete())total-=size;}}}
 Clip readClip(String text,String key)throws IOException{File f=clipFile(key);try(DataInputStream in=new DataInputStream(new BufferedInputStream(new FileInputStream(f)))){if(in.readInt()!=0x4d393137)throw new IOException("cache format");int count=in.readInt(),n=in.readInt();if(count<200||count>24000*300||n<1||n>text.length()||f.length()!=12L+16L*n+2L*count)throw new IOException("cache bounds");ArrayList<Mark> words=new ArrayList<>();boolean[] covered=new boolean[text.length()];int last=0;float time=0;for(int i=0;i<n;i++){int b=in.readInt(),e=in.readInt();float st=in.readFloat(),en=in.readFloat();if(b<last||e<=b||e>text.length()||!Float.isFinite(st)||!Float.isFinite(en)||st<time-.04f||en<st||en>count/24000f+.1f)throw new IOException("cache alignment");for(int j=b;j<e;j++)covered[j]=true;last=e;time=st;words.add(new Mark(b,e,st,en));}for(int i=0;i<text.length();i++)if(Character.isLetterOrDigit(text.charAt(i))&&!covered[i])throw new IOException("cache alignment");short[] pcm=new short[count];int peak=0;for(int i=0;i<count;i++){pcm[i]=in.readShort();peak=Math.max(peak,Math.abs((int)pcm[i]));}if(peak<3)throw new IOException("cache silent");f.setLastModified(System.currentTimeMillis());return new Clip(pcm,words);}}

 void run(String text,int offset,String id,String selected,long token){AudioTrack t=null;boolean started=false;try{if(!active(token))return;Clip r=readClip(text,clipKey(text,selected));if(!active(token))return;int rate=24000;ArrayList<Mark> words=r.words;int ix=0;while(ix<words.size()&&words.get(ix).e<=offset)ix++;if(ix>=words.size())throw new IOException("seek alignment");int frame=offset==0?0:Math.max(0,Math.min(r.pcm.length-1,Math.round(words.get(ix).st*rate)));short[] pcm=Arrays.copyOfRange(r.pcm,frame,r.pcm.length);
   t=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).setAudioFormat(new AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build()).setBufferSizeInBytes(pcm.length*2).setTransferMode(AudioTrack.MODE_STATIC).build();if(t.getState()!=AudioTrack.STATE_INITIALIZED||t.write(pcm,0,pcm.length,AudioTrack.WRITE_BLOCKING)!=pcm.length)throw new IOException("AudioTrack");if(!active(token))return;track=t;t.play();started=true;long deadline=SystemClock.elapsedRealtime()+pcm.length*1000L/rate+3000;
   while(active(token)&&SystemClock.elapsedRealtime()<deadline){int head=t.getPlaybackHeadPosition();float now=(frame+head)/(float)rate;while(ix<words.size()&&words.get(ix).st<=now+.015f){Mark w=words.get(ix++);int lo=Math.max(offset,w.b)-offset,hi=w.e-offset;if(hi>lo)ui(token,()->listener.range(id,lo,hi));}if(head>=pcm.length)break;SystemClock.sleep(20);}
   if(active(token)){if(t.getPlaybackHeadPosition()<pcm.length-1)throw new IOException("playback timeout");ui(token,()->listener.done(id));}
  }catch(Exception|LinkageError e){diagnostic("PLAYBACK",e);if(!started&&e instanceof IOException&&String.valueOf(e.getMessage()).startsWith("cache")){clipFile(clipKey(text,selected)).delete();prepare(text);}if(active(token)){boolean heard=started;ui(token,()->{toast("신경망 음성 오류 · "+(heard?"재생 중단":"기존 음성으로 재생")+" · 설정에서 원인 확인");if(heard||!listener.fallback(text.substring(offset),id))listener.error(id);});}}finally{if(t!=null){if(track==t)track=null;try{t.stop();}catch(Exception ignored){}t.release();}}
 }
}
