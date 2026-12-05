package com.juhyeon.familyjournea.ai;

import android.content.*;
import android.net.*;
import android.database.sqlite.SQLiteDatabase;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.GZIPInputStream;
import org.json.*;

/** Optional corpus updates from MOA's dedicated, creator-reviewed HTTPS catalog.
 * No search phrase or private device information is sent. On failure use bundled data.
 * Network updates occur on unmetered validated connections; local search works offline.
 */
public final class MoaCorpus849 {
 private static final String ROOT="https://raw.githubusercontent.com/yooogillycloud123/family-journey-personal/moa-utterance-corpus/";
 private static final Object LOCK=new Object();
 private static final long MAX=240000000L, MAX_GZIP=80000000L;
 private static File dir(Context ctx)throws IOException{File d=new File(ctx.getNoBackupFilesDir(),"moa-utterance-corpus849");if(!d.isDirectory()&&!d.mkdirs())throw new IOException("corpus dir");return d;}
 private static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.US,"%02x",x&255));return s.toString();}
 private static byte[] read(InputStream in,int cap)throws IOException{try(InputStream i=in;ByteArrayOutputStream o=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=i.read(b))!=-1){if(o.size()+n>cap)throw new IOException("size");o.write(b,0,n);}return o.toByteArray();}}
 private static HttpURLConnection connect(String path)throws Exception{
  if(!path.equals("manifest.json")&&!path.matches("index-[a-f0-9]{64}\\.sqlite\\.gz"))throw new IOException("path");
  HttpURLConnection c=(HttpURLConnection)new URL(ROOT+path).openConnection();
  c.setInstanceFollowRedirects(false);c.setConnectTimeout(4000);c.setReadTimeout(12000);c.setUseCaches(false);c.setRequestProperty("Cache-Control","no-cache");
  if(c.getResponseCode()!=200){c.disconnect();throw new IOException("corpus unavailable");}return c;
 }
 private static boolean valid(JSONObject m,JSONObject base){
  try{
   if(m.getInt("schema")!=1||!m.getString("sha256").matches("[a-f0-9]{64}")||!m.getString("gzip_sha256").matches("[a-f0-9]{64}")||m.getLong("bytes")<=0||m.getLong("bytes")>MAX||m.getLong("gzip_bytes")<=0||m.getLong("gzip_bytes")>MAX_GZIP||m.getInt("videos")<base.getInt("videos")||m.getInt("cues")<base.getInt("cues")||!"CC BY-NC 4.0".equals(m.getString("license")))return false;
   JSONArray sources=m.getJSONArray("sources");if(sources.length()<2||sources.length()>64)return false;
   Set<String> have=new HashSet<>();
   for(int i=0;i<sources.length();i++){JSONObject src=sources.getJSONObject(i);String repo=src.getString("repo");
    if(!repo.matches("[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+")||!have.add(repo)||!src.getString("revision").matches("[a-f0-9]{40}")||!src.getString("source_sha256").matches("[a-f0-9]{64}")||!src.getString("doi").matches("10\\.[0-9]{4,9}/[A-Za-z0-9./_-]+"))return false;}
   JSONArray prior=base.getJSONArray("sources");for(int i=0;i<prior.length();i++)if(!have.contains(prior.getJSONObject(i).getString("repo")))return false;
   return true;
  }catch(Exception e){return false;}
 }
 private static boolean unmetered(Context ctx){
  try{ConnectivityManager cm=ctx.getSystemService(ConnectivityManager.class);NetworkCapabilities n=cm.getNetworkCapabilities(cm.getActiveNetwork());return n!=null&&n.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)&&n.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);}catch(Exception e){return false;}
 }
 public static JSONObject active(Context ctx,JSONObject base){
  try{synchronized(LOCK){File d=dir(ctx);JSONObject m=new JSONObject(new String(read(new FileInputStream(new File(d,"manifest.json")),65536),"UTF-8"));File f=file(ctx,m);if(valid(m,base)&&f.isFile()&&f.length()==m.getLong("bytes"))return m;}}catch(Exception ignored){}
  return base;
 }
 public static File file(Context ctx,JSONObject m)throws Exception{String sha=m.getString("sha256");if(!sha.matches("[a-f0-9]{64}"))throw new IOException("digest");return new File(dir(ctx),sha+".sqlite");}
 public static void check(Context ctx,JSONObject base){
  if(!unmetered(ctx))return;
  synchronized(LOCK){
   android.content.SharedPreferences p=ctx.getSharedPreferences("moa.corpus849",0);
   long now=System.currentTimeMillis(),last=p.getLong("attempt",0);if(now>=last&&now-last<86400000L)return;
   p.edit().putLong("attempt",now).apply();
  }
  new Thread(()->{try{refresh(ctx,base);}catch(Exception|LinkageError e){android.util.Log.i("MOA849","Corpus refresh deferred; bundled index retained");}},"MOA-corpus849").start();
 }
 private static void refresh(Context ctx,JSONObject base)throws Exception{
  HttpURLConnection c=connect("manifest.json");JSONObject m;
  try{m=new JSONObject(new String(read(c.getInputStream(),65536),"UTF-8"));}finally{c.disconnect();}
  if(!valid(m,base))throw new IOException("catalog validation");
  JSONObject old=active(ctx,base);
  if(!valid(m,old)||m.getString("sha256").equals(old.getString("sha256")))return;
  File d=dir(ctx),db=file(ctx,m),tmp=new File(d,"candidate.tmp"),gz=new File(d,"candidate.gz");
  try{
   MessageDigest gd=MessageDigest.getInstance("SHA-256");long total=0;
   c=connect("index-"+m.getString("sha256")+".sqlite.gz");
   try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(gz)){
    byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){total+=n;if(total>m.getLong("gzip_bytes"))throw new IOException("gzip size");gd.update(b,0,n);out.write(b,0,n);}
   }finally{c.disconnect();}
   if(total!=m.getLong("gzip_bytes")||!hex(gd.digest()).equals(m.getString("gzip_sha256")))throw new IOException("gzip digest");
   MessageDigest dd=MessageDigest.getInstance("SHA-256");total=0;
   try(InputStream in=new GZIPInputStream(new FileInputStream(gz));FileOutputStream out=new FileOutputStream(tmp)){
    byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){total+=n;if(total>m.getLong("bytes"))throw new IOException("index size");dd.update(b,0,n);out.write(b,0,n);}out.getFD().sync();
   }
   if(total!=m.getLong("bytes")||!hex(dd.digest()).equals(m.getString("sha256")))throw new IOException("index digest");
   try(SQLiteDatabase sql=SQLiteDatabase.openDatabase(tmp.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY|SQLiteDatabase.NO_LOCALIZED_COLLATORS);
       android.database.Cursor cur=sql.rawQuery("SELECT count(*) FROM cues",null)){
    if(!cur.moveToFirst()||cur.getInt(0)!=m.getInt("cues"))throw new IOException("index rows");
   }
   synchronized(LOCK){
    if(!tmp.renameTo(db)&&!db.isFile())throw new IOException("index rename");
    File pending=new File(d,"manifest.tmp");try(FileOutputStream out=new FileOutputStream(pending)){out.write(m.toString().getBytes("UTF-8"));out.getFD().sync();}
    if(!pending.renameTo(new File(d,"manifest.json")))throw new IOException("catalog commit");
    // Keep current and previous pack; prune older files only after verified manifest commit.
    String prior=old.getString("sha256");File[] fs=d.listFiles();if(fs!=null)for(File f:fs)if(f.getName().matches("[a-f0-9]{64}\\.sqlite")&&!f.equals(db)&&!f.getName().equals(prior+".sqlite"))f.delete();
   }
  }finally{tmp.delete();gz.delete();}
 }
}
