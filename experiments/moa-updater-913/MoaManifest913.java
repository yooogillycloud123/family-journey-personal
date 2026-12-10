package com.juhyeon.familyjournea;
import android.app.*;
import android.content.pm.*;
import android.os.*;
import android.util.Base64;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import org.json.JSONObject;

/** Independent public discovery; signed APK verification remains in the R869-derived worker. */
public final class MoaManifest913 {
 static final String PKG="com.juhyeon.familyjournea",CERT="5a86862beacac780a83729f3c01584d6d0ea5be88cf51827cb0b257d9caa0f15";
 static final String OWNER="yooogillycloud123/family-journey-personal";
 static final String RAW="https://raw.githubusercontent.com/"+OWNER+"/moa-update-channel/android/";
 static final String API="https://api.github.com/repos/"+OWNER+"/contents/android/latest.json?ref=moa-update-channel";
 static final String RELEASE="https://github.com/"+OWNER+"/releases/download/moa-r";
 static final long LIMIT=200L*1024*1024;
 static final java.util.concurrent.atomic.AtomicBoolean BUSY=new java.util.concurrent.atomic.AtomicBoolean();
 static boolean allowed(String url,long v){return url.equals(RAW+"releases/moa-r"+v+".apk")||url.equals(RELEASE+v+"/moa-r"+v+".apk");}
 static HttpURLConnection openArtifact(String url,long version)throws IOException{
  if(!allowed(url,version))throw new IOException("허용되지 않은 APK 주소");boolean release=url.startsWith(RELEASE);
  URL u=new URL(url+(release?"":"?moa="+System.currentTimeMillis()));
  for(int i=0;i<6;i++){HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setUseCaches(false);c.setInstanceFollowRedirects(false);c.setRequestProperty("Cache-Control","no-cache");c.setRequestProperty("Accept-Encoding","identity");
   int status=c.getResponseCode();if(status==200)return c;
   String location=c.getHeaderField("Location");c.disconnect();
   if(!release||!(status==301||status==302||status==303||status==307||status==308)||location==null)throw new IOException("HTTP "+status);
   URL next=new URL(u,location);String host=next.getHost().toLowerCase(Locale.ROOT);
   if(!"https".equals(next.getProtocol())||next.getUserInfo()!=null||(next.getPort()!=-1&&next.getPort()!=443)||!(host.equals("release-assets.githubusercontent.com")||host.equals("objects.githubusercontent.com")||host.equals("github-releases.githubusercontent.com")))throw new IOException("허용되지 않은 릴리스 리디렉션");
   u=next;
  }throw new IOException("릴리스 리디렉션 제한");
 }
 static JSONObject validate(JSONObject j)throws Exception{long v=j.getLong("versionCode"),n=j.getLong("bytes");if(!PKG.equals(j.getString("packageName"))||!CERT.equals(j.getString("signerSha256"))||!j.getBoolean("published")||v<=0||v>Integer.MAX_VALUE||n<=0||n>LIMIT||!j.getString("sha256").matches("[a-f0-9]{64}")||!allowed(j.getString("apkUrl"),v))throw new IOException("배포 정보 검증 실패");return j;}
 static boolean same(JSONObject a,JSONObject b)throws Exception{return a.getLong("versionCode")==b.getLong("versionCode")&&a.getLong("bytes")==b.getLong("bytes")&&a.getString("sha256").equals(b.getString("sha256"))&&a.getString("apkUrl").equals(b.getString("apkUrl"));}
 static final class Result{JSONObject j;String label;Result(JSONObject j,String label){this.j=j;this.label=label;}}
 static Result fetch(boolean api){String name=api?"GitHub API":"GitHub Raw";HttpURLConnection c=null;try{
  c=(HttpURLConnection)new URL((api?API+"&":"https://raw.githubusercontent.com/"+OWNER+"/moa-update-channel/android/latest.json?")+"moa_check="+UUID.randomUUID()).openConnection();c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setUseCaches(false);c.setInstanceFollowRedirects(false);c.setRequestProperty("Cache-Control","no-cache, max-age=0");c.setRequestProperty("Pragma","no-cache");c.setRequestProperty("Accept-Encoding","identity");c.setRequestProperty("User-Agent","MOA-Update913");
  if(c.getResponseCode()!=200)throw new IOException("HTTP "+c.getResponseCode());JSONObject j;try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>262144)throw new IOException("응답 크기 제한");out.write(b,0,n);}j=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));}
  if(api){if(!"base64".equals(j.getString("encoding")))throw new IOException("API encoding");j=new JSONObject(new String(Base64.decode(j.getString("content"),Base64.DEFAULT),StandardCharsets.UTF_8));}validate(j);return new Result(j,name+" R"+j.getLong("versionCode")+" · HTTP 200 · Age "+String.valueOf(c.getHeaderField("Age")));
 }catch(Exception e){return new Result(null,name+" 조회 실패 · "+e.getClass().getSimpleName()+": "+e.getMessage());}finally{if(c!=null)c.disconnect();}}
 static JSONObject select(Result a,Result b)throws Exception{if(a.j==null)return b.j;if(b.j==null)return a.j;long av=a.j.getLong("versionCode"),bv=b.j.getLong("versionCode");if(av==bv&&!same(a.j,b.j))throw new IOException("동일 버전의 배포 정보 충돌");return av>=bv?a.j:b.j;}
 static void show(Activity a,String title,String msg){if(!a.isFinishing()&&!a.isDestroyed())new AlertDialog.Builder(a).setTitle(title).setMessage(msg).setPositiveButton("확인",null).show();}
 public static void open(Activity a){if(a==null||a.isFinishing()||a.isDestroyed()||!BUSY.compareAndSet(false,true))return;new Thread(()->{ExecutorService pool=Executors.newFixedThreadPool(2);try{
  long local=a.getPackageManager().getPackageInfo(PKG,0).getLongVersionCode();Future<Result> x=pool.submit(()->fetch(false)),y=pool.submit(()->fetch(true));Result r=x.get(30,TimeUnit.SECONDS),s=y.get(30,TimeUnit.SECONDS);String info="설치 R"+local+"\n"+r.label+"\n"+s.label+"\n조회 "+new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.KOREA).format(new Date());JSONObject selected=select(r,s);
  if(selected==null){a.runOnUiThread(()->show(a,"업데이트 확인 실패",info));return;}long v=selected.getLong("versionCode");boolean agree=r.j!=null&&s.j!=null&&same(r.j,s.j);
  if(v<=local){String msg=agree&&v==local?"두 조회 경로의 응답이 설치 버전과 동일합니다.":"최신 버전을 확정하지 못했습니다. 다시 확인하세요.";a.runOnUiThread(()->show(a,"모아 업데이트",info+"\n"+msg));return;}
  String note=selected.optString("notes","");a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())new AlertDialog.Builder(a).setTitle("모아 새 업데이트 R"+v).setMessage(info+"\n"+(agree?"교차 검증 일치":"조회 응답 차이 · 신규 APK 원본 서명 및 해시 검증 후 설치")+"\n\n"+note).setPositiveButton("다운로드 및 설치",(d,i)->MoaUpdate913.begin(a,selected)).setNegativeButton("취소",null).show();});
 }catch(Exception e){a.runOnUiThread(()->show(a,"업데이트 확인 실패",e.toString()));}finally{pool.shutdownNow();BUSY.set(false);}},"MOA-Manifest913").start();}
 private MoaManifest913(){}
}
