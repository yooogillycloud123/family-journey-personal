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
import java.util.concurrent.atomic.AtomicLong;
import com.google.mediapipe.tasks.audio.texttospeech.AudioResult;
import com.google.mediapipe.tasks.audio.texttospeech.WordTimestamp;
import com.google.mediapipe.tasks.audio.texttospeech.TextToSpeech;
import com.google.mediapipe.tasks.audio.texttospeech.TextToSpeechOptions;
import com.google.mediapipe.tasks.audio.texttospeech.SynthesisOptions;
import com.google.mediapipe.tasks.core.BaseOptions;
import com.google.mediapipe.tasks.core.Delegate;

/** Optional offline neural speech. Private text never leaves this process.
 * Official Google sample model revision and SHA; no executable downloads.
 * Existing Android TTS is default and remains an explicit alternative. */
final class VoiceNeural911 {
 interface Events {void range(String id,int start,int end);void done(String id);void error(String id);}
 static final String URL="https://huggingface.co/litert-community/Kokoro-82M/resolve/bf1c2405642aa310bd210205c22d3ae1abc253fb/kokoro_int8_fp16.litertlm";
 static final String SHA="e7b931ee5d4b7104012a838c9eee240d19ea69cb3ca269041a3274f83dbb7fa1";
 static final long MAX_BYTES=600L*1024*1024;
 static final String SAMPLE="Hey, how's it going? I've been thinking about what you said. I'll give you a call in a bit.";
 private final Activity a;private final Events events;private final SharedPreferences pref;
 private final File dir,model;private final ExecutorService worker=Executors.newSingleThreadExecutor();private final Handler ui=new Handler(Looper.getMainLooper());private final AtomicLong generation=new AtomicLong();
 private volatile TextToSpeech engine;private volatile AudioTrack track;private volatile boolean closed,installing,verified;
 private final LinkedHashMap<String,AudioResult> cache=new LinkedHashMap<>(4,.75f,true);private long cachedSamples;
 VoiceNeural911(Activity a,Events e){this.a=a;events=e;pref=a.getSharedPreferences("voice_neural911",0);dir=new File(a.getFilesDir(),"voice_neural911");model=new File(dir,"kokoro.litertlm");}
 boolean enabled(){return pref.getBoolean("enabled",false)&&model.isFile();}
 void disable(){stop();pref.edit().putBoolean("enabled",false).apply();}
 private String voice(){return pref.getString("voice","af_heart");}
 private void toast(String s){ui.post(()->{if(!closed&&!a.isFinishing())Toast.makeText(a,s,Toast.LENGTH_LONG).show();});}
 void settings(){String state=model.isFile()?"모델 저장됨":"모델 미설치";new AlertDialog.Builder(a).setTitle("Kokoro 신경망 음성 · "+state).setItems(new String[]{"모델 설치 / 무결성 확인","Kokoro 사용 · 비교 듣기","미국식 음성 선택","기존 기기 음성으로 복귀"},(d,i)->{if(i==0)confirmInstall();else if(i==1){if(!model.isFile()){confirmInstall();return;}pref.edit().putBoolean("enabled",true).apply();play(SAMPLE,"neural911-sample");}else if(i==2){if(!model.isFile()){confirmInstall();return;}chooseVoice();}else{disable();toast("기존 기기 음성 사용");}}).show();}
 private void confirmInstall(){new AlertDialog.Builder(a).setTitle("오프라인 신경망 음성 모델").setMessage("공식 Kokoro 모델을 한 번 다운로드합니다. 수백 MB의 저장 공간과 Wi-Fi 연결을 권장합니다. 이후 영어 문장과 녹음은 외부로 전송하지 않습니다.").setNegativeButton("취소",null).setPositiveButton("다운로드",(d,i)->install()).show();}
 private static String digest(File f)throws Exception{MessageDigest md=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)md.update(b,0,n);}StringBuilder h=new StringBuilder();for(byte b:md.digest())h.append(String.format(Locale.US,"%02x",b&255));return h.toString();}
 private void install(){if(installing||closed)return;installing=true;stop();worker.execute(()->{File tmp=new File(dir,"kokoro.part");HttpURLConnection conn=null;try{if(!dir.mkdirs()&&!dir.isDirectory())throw new IOException("storage");if(model.isFile()&&SHA.equals(digest(model))){verified=true;toast("기존 모델 무결성 확인 완료");return;}
 if(dir.getUsableSpace()<MAX_BYTES+64L*1024*1024)throw new IOException("storage space");
 conn=(HttpURLConnection)new URL(URL).openConnection();conn.setConnectTimeout(20000);conn.setReadTimeout(45000);conn.setInstanceFollowRedirects(true);if(conn.getResponseCode()!=200)throw new IOException("HTTP "+conn.getResponseCode());
 long total=0;try(InputStream in=conn.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){if(closed)throw new InterruptedIOException();total+=n;if(total>MAX_BYTES)throw new IOException("model size");out.write(b,0,n);}out.getFD().sync();}
 if(!SHA.equals(digest(tmp)))throw new IOException("SHA mismatch");if(!tmp.renameTo(model))throw new IOException("atomic model install");verified=true;toast("모델 저장 및 SHA-256 확인 완료. 음성 엔진 메뉴에서 사용을 선택하세요.");
 }catch(Exception e){toast("모델 설치 실패 · 기존 음성 유지");}finally{if(conn!=null)conn.disconnect();tmp.delete();installing=false;}});}
 private TextToSpeech getEngine()throws Exception{if(engine!=null)return engine;if(!verified){if(!model.isFile()||!SHA.equals(digest(model)))throw new IOException("model checksum");verified=true;}BaseOptions base=BaseOptions.builder().setModelAssetPath(model.getAbsolutePath()).setDelegate(Delegate.CPU).build();
 engine=TextToSpeech.create(new TextToSpeechOptions(base,"af_heart","en-US",1.0f,64,a.getCacheDir().getAbsolutePath()));return engine;}
 private void chooseVoice(){worker.execute(()->{try{java.util.ArrayList<String> ids=new java.util.ArrayList<>();for(com.google.mediapipe.tasks.audio.texttospeech.VoiceInfo v:getEngine().listVoices())if(v.getVoiceId().startsWith("af_")||v.getVoiceId().startsWith("am_"))ids.add(v.getVoiceId());if(ids.isEmpty())throw new IOException("no English voice");ui.post(()->{if(closed||a.isFinishing())return;new AlertDialog.Builder(a).setTitle("미국식 신경망 음성").setSingleChoiceItems(ids.toArray(new String[0]),ids.indexOf(voice()),(d,i)->{stop();pref.edit().putString("voice",ids.get(i)).putBoolean("enabled",true).apply();play(SAMPLE,"neural911-sample");}).setPositiveButton("닫기",(d,i)->stop()).setOnCancelListener(d->stop()).show();});}catch(Exception|LinkageError e){toast("신경망 음성 로딩 실패 · 기존 기기 음성 사용 가능");}});}
 boolean play(String text,String id){if(closed||installing||!model.isFile()||text==null||text.trim().isEmpty())return false;stop();long token=generation.get();String v=voice();worker.execute(()->speak(text,id,v,token));return true;}
 private boolean live(long token){return !closed&&generation.get()==token;}
 private void speak(String text,String id,String v,long token){AudioTrack local=null;try{if(!live(token))return;String key=v+"\u0000"+text;AudioResult audio=cache.get(key);
 if(audio==null){long begin=SystemClock.elapsedRealtime();audio=getEngine().synthesize(text,new SynthesisOptions(v,"en-US"));if(!live(token))return;validate(audio,text);if(audio.getSamples().length<=24000*180){cache.put(key,audio);cachedSamples+=audio.getSamples().length;while(cachedSamples>24000L*180||cache.size()>4){Iterator<AudioResult> it=cache.values().iterator();AudioResult old=it.next();cachedSamples-=old.getSamples().length;it.remove();}}}
 if(!live(token))return;float[] samples=audio.getSamples();int rate=audio.getSampleRateHz();java.util.List<WordTimestamp> words=audio.getWordTimestamps();
 local=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()).setAudioFormat(new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_FLOAT).setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()).setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(Math.multiplyExact(samples.length,4)).build();track=local;
 if(local.getState()!=AudioTrack.STATE_INITIALIZED||local.write(samples,0,samples.length,AudioTrack.WRITE_BLOCKING)!=samples.length)throw new IOException("PCM output");if(!live(token))return;local.play();int ix=0;long deadline=SystemClock.elapsedRealtime()+samples.length*1000L/rate+10000;
 while(live(token)){long head=Integer.toUnsignedLong(local.getPlaybackHeadPosition());float sec=head/(float)rate;while(ix<words.size()&&words.get(ix).getStartSec()<=sec){WordTimestamp w=words.get(ix++);if(live(token))events.range(id,w.getStartChar(),w.getEndChar());}if(head>=samples.length)break;if(SystemClock.elapsedRealtime()>deadline)throw new IOException("playback timeout");SystemClock.sleep(15);}
 if(live(token))events.done(id);
 }catch(Exception|LinkageError e){if(live(token)){events.error(id);toast("신경망 재생 실패 · 음성 설정에서 기존 기기 음성을 선택할 수 있습니다.");}}finally{if(local!=null){if(track==local)track=null;try{local.stop();}catch(Exception ignored){}local.release();}}}
 static void validate(AudioResult r,String text)throws IOException{float[] s=r.getSamples();int rate=r.getSampleRateHz();if(rate!=24000||s.length<rate/10||s.length>rate*600)throw new IOException("invalid PCM length");double energy=0;for(float v:s){if(!Float.isFinite(v)||Math.abs(v)>1.01)throw new IOException("invalid PCM");energy+=v*v;}if(energy/s.length<1e-8)throw new IOException("silent PCM");int end=0;float last=0;java.util.List<WordTimestamp> words=r.getWordTimestamps();if(words.isEmpty())throw new IOException("missing word timing");for(WordTimestamp w:words){if(w.getStartChar()<end||w.getEndChar()<=w.getStartChar()||w.getEndChar()>text.length()||!Float.isFinite(w.getStartSec())||!Float.isFinite(w.getEndSec())||w.getStartSec()<last||w.getEndSec()<w.getStartSec()||w.getEndSec()>s.length/(float)rate+.05f)throw new IOException("invalid alignment");end=w.getEndChar();last=w.getStartSec();}}
 void stop(){generation.incrementAndGet();AudioTrack t=track;if(t!=null)try{t.pause();}catch(Exception ignored){}TextToSpeech e=engine;if(e!=null)try{e.cancel();}catch(Exception|LinkageError ignored){}}
 void close(){closed=true;stop();worker.execute(()->{cache.clear();cachedSamples=0;if(engine!=null){engine.close();engine=null;}});worker.shutdown();}
}
