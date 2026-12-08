package com.juhyeon.familyjournea.myvoice;
import android.content.Context;
import android.net.Uri;
import android.security.keystore.*;
import android.util.AtomicFile;
import com.juhyeon.familyjourney.MyVoicePcmDecoder;
import com.k2fsa.sherpa.onnx.*;
import java.io.*;
import java.net.*;
import java.security.*;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import org.json.*;

/** Opt-in owner enrollment and on-device similarity scoring. Never authorizes cloud transfer. */
public final class HostOwnerVoice {
 private static final String SHA="53cab20ba8f2eb2f6e2d89ecc18e88ef3222169b61b4419cbc13666744a4574b", ALIAS="moa_myvoice_owner_v1";
 private static final String URL="https://github.com/k2-fsa/sherpa-onnx/releases/download/speaker-recongition-models/3dspeaker_speech_campplus_sv_zh_en_16k-common_advanced.onnx";
 private static final long SIZE=28281165L;
 private static final Object LOCK=new Object();
 private static long verified=-1;
 static File model(Context c){return new File(c.getNoBackupFilesDir(),"myvoice_owner_campplus.onnx");}
 static AtomicFile profile(Context c){return new AtomicFile(new File(c.getNoBackupFilesDir(),"myvoice_owner_profile_v1.enc"));}
 static String digest(File f)throws Exception{MessageDigest d=MessageDigest.getInstance("SHA-256");try(InputStream in=new FileInputStream(f)){byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("CANCELLED");if(n>0)d.update(b,0,n);}}StringBuilder x=new StringBuilder();for(byte v:d.digest())x.append(String.format(Locale.ROOT,"%02x",v&255));return x.toString();}
 static void verify(Context c)throws Exception{synchronized(LOCK){File f=model(c);if(!f.isFile()||f.length()!=SIZE)throw new IOException("OWNER_MODEL_REQUIRED");if(verified!=f.lastModified()){if(!SHA.equals(digest(f)))throw new IOException("OWNER_MODEL_SHA_MISMATCH");verified=f.lastModified();}}}
 static boolean trusted(URL u){return "https".equals(u.getProtocol())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443)&&Arrays.asList("github.com","release-assets.githubusercontent.com","objects.githubusercontent.com").contains(u.getHost().toLowerCase(Locale.ROOT));}
 public static void download(Context c)throws Exception{synchronized(LOCK){
  try{verify(c);return;}catch(IOException e){if(Thread.currentThread().isInterrupted())throw e;}
  File dst=model(c),tmp=new File(dst.getParentFile(),dst.getName()+".partial");if(dst.getParentFile().getUsableSpace()<SIZE+32L*1024*1024)throw new IOException("OWNER_MODEL_STORAGE_LOW");
  URL u=new URL(URL);HttpURLConnection h=null;
  try{int status=-1;for(int i=0;i<6;i++){if(!trusted(u))throw new IOException("OWNER_MODEL_REDIRECT_DENIED");h=(HttpURLConnection)u.openConnection();h.setInstanceFollowRedirects(false);h.setConnectTimeout(20000);h.setReadTimeout(30000);h.setRequestProperty("Accept-Encoding","identity");status=h.getResponseCode();if(Arrays.asList(301,302,303,307,308).contains(status)){String next=h.getHeaderField("Location");if(next==null)throw new IOException("OWNER_MODEL_REDIRECT_MISSING");u=new URL(u,next);h.disconnect();h=null;continue;}break;}
   if(h==null||status!=200)throw new IOException("OWNER_MODEL_HTTP_"+status);
   long total=0;try(InputStream in=h.getInputStream();FileOutputStream out=new FileOutputStream(tmp)){byte[] b=new byte[65536];for(int n;(n=in.read(b))!=-1;){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("CANCELLED");if(n<=0)continue;if(n>SIZE-total)throw new IOException("OWNER_MODEL_SIZE");out.write(b,0,n);total+=n;}out.getFD().sync();}
   if(total!=SIZE||!SHA.equals(digest(tmp)))throw new IOException("OWNER_MODEL_SHA_MISMATCH");if(!tmp.renameTo(dst))throw new IOException("OWNER_MODEL_COMMIT");verified=-1;verify(c);
  }finally{if(h!=null)h.disconnect();tmp.delete();}
 }}
 static SecretKey key()throws Exception{KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);Key old=k.getKey(ALIAS,null);if(old instanceof SecretKey)return(SecretKey)old;KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());return g.generateKey();}
 static JSONArray read(Context c)throws Exception{AtomicFile f=profile(c);if(!f.getBaseFile().isFile())return new JSONArray();try(DataInputStream in=new DataInputStream(f.openRead())){int n=in.readInt();if(n!=12)throw new IOException("OWNER_PROFILE_IV");byte[] iv=new byte[n];in.readFully(iv);int len=in.readInt();if(len<16||len>262144)throw new IOException("OWNER_PROFILE_SIZE");byte[] ct=new byte[len];in.readFully(ct);if(in.read()!=-1)throw new IOException("OWNER_PROFILE_TRAILING");Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,iv));JSONObject o=new JSONObject(new String(cipher.doFinal(ct),java.nio.charset.StandardCharsets.UTF_8));if(!SHA.equals(o.getString("model")))throw new IOException("OWNER_MODEL_CHANGED");return o.getJSONArray("samples");}}
 static void save(Context c,JSONArray rows)throws Exception{Cipher cipher=Cipher.getInstance("AES/GCM/NoPadding");cipher.init(Cipher.ENCRYPT_MODE,key());byte[] ct=cipher.doFinal(new JSONObject().put("model",SHA).put("samples",rows).toString().getBytes(java.nio.charset.StandardCharsets.UTF_8)),iv=cipher.getIV();AtomicFile f=profile(c);FileOutputStream out=f.startWrite();try{DataOutputStream d=new DataOutputStream(out);d.writeInt(iv.length);d.write(iv);d.writeInt(ct.length);d.write(ct);d.flush();f.finishWrite(out);}catch(Exception e){f.failWrite(out);throw e;}}
 public static int count(Context c)throws Exception{synchronized(LOCK){return read(c).length();}}
 static android.content.SharedPreferences revisions(Context c){return c.getSharedPreferences("myvoice_owner_revision_v1",0);}
 static String currentRevision(Context c)throws Exception{synchronized(LOCK){return read(c).length()==3?revisions(c).getString("revision",""):"";}}
 static String scoringRevision(Context c)throws Exception{String rev=revisions(c).getString("revision","");if(rev.isEmpty()){rev=UUID.randomUUID().toString();if(!revisions(c).edit().putString("revision",rev).commit())throw new IOException("OWNER_REVISION_SAVE");}return rev;}
 public static void clear(Context c)throws Exception{synchronized(LOCK){if(!revisions(c).edit().remove("revision").commit())throw new IOException("OWNER_REVISION_DELETE");profile(c).delete();KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);if(k.containsAlias(ALIAS))k.deleteEntry(ALIAS);}}
 static float[] normal(float[] a)throws IOException{if(a==null||a.length<32||a.length>4096)throw new IOException("OWNER_EMBEDDING_DIM");double ss=0;for(float v:a){if(!Float.isFinite(v))throw new IOException("OWNER_EMBEDDING_INVALID");ss+=v*(double)v;}if(ss<1e-12)throw new IOException("OWNER_EMBEDDING_EMPTY");double n=Math.sqrt(ss);float[] x=a.clone();for(int i=0;i<x.length;i++)x[i]/=n;return x;}
 static double cosine(float[] a,float[] b)throws IOException{if(a.length!=b.length)throw new IOException("OWNER_EMBEDDING_DIM");double s=0;for(int i=0;i<a.length;i++)s+=a[i]*(double)b[i];return Math.max(-1,Math.min(1,s));}
 static float[] vector(JSONObject o)throws Exception{JSONArray a=o.getJSONArray("embedding");float[] x=new float[a.length()];for(int i=0;i<x.length;i++)x[i]=(float)a.getDouble(i);return normal(x);}
 static SpeakerEmbeddingExtractor extractor(Context c)throws Exception{verify(c);return new SpeakerEmbeddingExtractor(SpeakerEmbeddingExtractorConfig.builder().setModel(model(c).getCanonicalPath()).setProvider("cpu").setDebug(false).setNumThreads(2).build());}
 static float[] embed(SpeakerEmbeddingExtractor e,short[] pcm,int lo,int hi)throws Exception{if(lo<0||hi>pcm.length||hi-lo<32000||hi-lo>320000)throw new IOException("OWNER_AUDIO_LENGTH");float[] x=new float[hi-lo];for(int i=0;i<x.length;i++)x[i]=pcm[lo+i]/32768f;OnlineStream st=e.createStream();try{st.acceptWaveform(x,16000);st.inputFinished();if(!e.isReady(st))throw new IOException("OWNER_AUDIO_NOT_READY");return normal(e.compute(st));}finally{st.release();}}
 /** A separate user-confirmed short sample of the owner's voice is required for every enrollment. */
 public static int enroll(Context c,Uri u)throws Exception{
  final short[][] pcm={null};final int[] parts={0};
  MyVoicePcmDecoder.Consumer sink=f->{if(++parts[0]!=1)throw new IOException("OWNER_SHORT_SAMPLE_REQUIRED");short[] x=MoaWhisperNative.readPcm(f);if(x.length<32000||x.length>320000)throw new IOException("OWNER_SAMPLE_2_TO_20_SECONDS");JSONArray speech=HostLocalJob.infer(c,f);if(speech.length()==0)throw new IOException("OWNER_NO_SPEECH");pcm[0]=x;};
  if(HostLocalJob.localCapture(c,u))sink.accept(new File(u.getPath()));else MyVoicePcmDecoder.decode(c,u,sink);
  if(pcm[0]==null)throw new IOException("OWNER_SAMPLE_MISSING");
  MessageDigest md=MessageDigest.getInstance("SHA-256");for(short v:pcm[0]){md.update((byte)v);md.update((byte)(v>>>8));}String id=java.util.Base64.getEncoder().encodeToString(md.digest());
  synchronized(LOCK){JSONArray rows=read(c);if(rows.length()>=3)throw new IOException("OWNER_PROFILE_FULL");for(int i=0;i<rows.length();i++)if(id.equals(rows.getJSONObject(i).getString("id")))throw new IOException("OWNER_DUPLICATE_SAMPLE");SpeakerEmbeddingExtractor e=extractor(c);try{float[] x=embed(e,pcm[0],0,pcm[0].length);for(int i=0;i<rows.length();i++)if(cosine(x,vector(rows.getJSONObject(i)))<0.60)throw new IOException("OWNER_INCONSISTENT_SAMPLE");JSONArray a=new JSONArray();for(float v:x)a.put((double)v);rows.put(new JSONObject().put("id",id).put("embedding",a));save(c,rows);return rows.length();}finally{e.release();}}
 }
 /** Labels only candidate matches; uncalibrated scores are NOT identity proof or consent. */
 static void score(Context c,File wav,JSONArray segments)throws Exception{synchronized(LOCK){
  JSONArray rows=read(c);if(rows.length()!=3)return;String revision=scoringRevision(c);verify(c);short[] pcm=MoaWhisperNative.readPcm(wav);SpeakerEmbeddingExtractor e=extractor(c);
  try{float[][] refs=new float[3][];for(int i=0;i<3;i++)refs[i]=vector(rows.getJSONObject(i));for(int i=0;i<segments.length();i++){if(Thread.currentThread().isInterrupted())throw new InterruptedIOException("CANCELLED");JSONObject s=segments.getJSONObject(i);long start=s.optLong("startMs",-1),end=s.optLong("endMs",-1);if(start<0||end<=start||end>pcm.length/16L||end-start<2000||end-start>20000)continue;try{float[] x=embed(e,pcm,(int)(start*16),(int)(end*16));double min=1,sum=0;for(float[] r:refs){double v=cosine(x,r);min=Math.min(min,v);sum+=v;}s.put("ownerSimilarity",sum/3).put("ownerMinSimilarity",min).put("speaker",min>=0.70&&sum/3>=0.78?"self_candidate":"unknown").put("ownerProfileRevision",revision).put("verified",false);}catch(IOException uncertain){s.put("speaker","unknown").put("verified",false);}}}finally{e.release();}
 }}
 private HostOwnerVoice(){}
}
