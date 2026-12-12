package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.provider.MediaStore;
import android.database.Cursor;
import org.json.*;
import java.io.*;
import java.util.*;
/** Local sidecar only. Never edits media, transcripts, cards or the AI queue. */
public final class VoiceContext943 {
 static boolean validKey(String k){return k!=null&&k.matches("[A-Za-z0-9_.-]{1,180}")&&!k.equals(".")&&!k.equals("..");}
 static File file(Context c,String key)throws Exception{if(!validKey(key))throw new IOException("CONTEXT_KEY");File d=new File(c.getNoBackupFilesDir(),"myvoice_context943");if(!d.isDirectory()&&!d.mkdirs())throw new IOException("CONTEXT_DIR");return new File(d,key+".json");}
 static synchronized JSONArray list(Context c,String key)throws Exception{File f=file(c,key);return f.isFile()?HostLocalJob.read(f).getJSONArray("links"):new JSONArray();}
 static synchronized void add(Context c,String key,Uri uri,int part,int chunk,long start,long end,String origin)throws Exception{
  if(!readable(c,uri))throw new IOException("MEDIA_ACCESS_REQUIRED");
  JSONArray links=list(c,key);if(links.length()>=200)throw new IOException("CONTEXT_LIMIT");
  String kind=c.getContentResolver().getType(uri);
  for(int i=0;i<links.length();i++){JSONObject j=links.getJSONObject(i);if(uri.toString().equals(j.optString("uri"))&&part==j.optInt("part",-1))return;}
  links.put(new JSONObject().put("uri",uri.toString()).put("mime",kind).put("part",part).put("chunk",chunk).put("startMs",start).put("endMs",end).put("origin",origin).put("linkedAt",System.currentTimeMillis()));
  HostLocalJob.write(file(c,key),new JSONObject().put("links",links));
 }
 static synchronized void unlink(Context c,String key,int i)throws Exception{JSONArray a=list(c,key);if(i<0||i>=a.length())return;a.remove(i);HostLocalJob.write(file(c,key),new JSONObject().put("links",a));}
 static boolean readable(Context c,Uri u){if(u==null||!"content".equals(u.getScheme()))return false;try{String t=c.getContentResolver().getType(u);if(t==null||!(t.startsWith("image/")||t.startsWith("video/")))return false;try(android.content.res.AssetFileDescriptor f=c.getContentResolver().openAssetFileDescriptor(u,"r")){return f!=null;}}catch(Exception e){return false;}}
 static Uri durable(Context c,Uri u,int flags){if(u==null)return null;try{c.getContentResolver().takePersistableUriPermission(u,flags&Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}try{Uri media=MediaStore.getMediaUri(c,u);if(media!=null&&"media".equals(media.getAuthority())&&readable(c,media))return media;}catch(Exception ignored){}if(!readable(c,u))return null;if("media".equals(u.getAuthority()))return u;for(android.content.UriPermission grant:c.getContentResolver().getPersistedUriPermissions())if(grant.isReadPermission()&&u.equals(grant.getUri()))return u;return null;}
 static String keyFromId(Context c,String id)throws Exception{if(id==null||!id.matches("[a-f0-9]{64}"))throw new IOException("RECORDING_ID");JSONObject j=HostLocalJob.read(new File(HostLocalJob.dir(c),id+".json"));String k=j.optString("source");if(!validKey(k))throw new IOException("SOURCE_KEY");return k;}
 static JSONArray parts(Context c,String id)throws Exception{if(id==null||!id.matches("[a-f0-9]{64}"))return new JSONArray();return HostLocalJob.read(new File(HostLocalJob.dir(c),id+".json")).getJSONArray("parts");}
 public static void recorded(Context c,String filename,String uri){if(uri==null||uri.isEmpty())return;try{add(c,filename,Uri.parse(uri),-1,-1,-1,-1,"recall");}catch(Exception e){c.getSharedPreferences("myvoice_context943",0).edit().putString("last_error","MEDIA_LINK_SAVE_FAILED").apply();}}
 static Uri mediaUri945(String id,boolean video){if(id==null||!id.matches("v?[0-9]{1,18}"))return null;try{long n=Long.parseLong(id.startsWith("v")?id.substring(1):id);return ContentUris.withAppendedId(video||id.startsWith("v")?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,n);}catch(Exception e){return null;}}
 static void addFromReader945(Activity a,String id){a.startActivity(new Intent(a,VoiceContext943Activity.class).putExtra("id",id).putExtra("directAdd945",true));}
 static void gallery945(Activity a,String id){new Thread(()->{try{String key=keyFromId(a,id);JSONArray links=list(a,key);LinkedHashMap<String,VoiceContext945Viewer.Item> result=new LinkedHashMap<>();for(int i=0;i<links.length();i++){JSONObject j=links.getJSONObject(i);String u=j.optString("uri");if(u.isEmpty())continue;String label=j.optInt("part",-1)<0?"연결된 사진·영상":"발화 "+(j.optInt("part")+1);result.putIfAbsent(u,new VoiceContext945Viewer.Item(Uri.parse(u),label));}a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())VoiceContext945Viewer.show(a,new ArrayList<>(result.values()),0);});}catch(Exception e){a.runOnUiThread(()->android.widget.Toast.makeText(a,"연결된 사진·영상 조회 실패",0).show());}},"moa-context-gallery").start();}
 static void open(Activity a,String id){a.startActivity(new Intent(a,VoiceContext943Activity.class).putExtra("id",id));}
 static void recent(Activity a){String key=a.getSharedPreferences("myvoice_state",0).getString("last_saved_file","");if(!validKey(key)){android.widget.Toast.makeText(a,"저장된 녹음 없음",0).show();return;}a.startActivity(new Intent(a,VoiceContext943Activity.class).putExtra("source",key));}
 static void fromPhoto(Activity a,Uri u){Intent i=new Intent(a,VoiceContext943Activity.class).putExtra("recall",true);if(u!=null)i.putExtra("selected",u.toString());a.startActivity(i);}
 static final class Candidate {final Uri uri;final long time;final boolean approximate;Candidate(Uri u,long t,boolean a){uri=u;time=t;approximate=a;}}
 static ArrayList<Candidate> suggestions(Context c,String key)throws Exception{
  ArrayList<Candidate> out=new ArrayList<>();if(!validKey(key)||!key.matches("[0-9]+_[a-f0-9-]+\\.wav"))return out;
  File f=new File(c.getNoBackupFilesDir(),"myvoice_capture/"+key);if(!f.isFile())return out;
  long start=Long.parseLong(key.substring(0,key.indexOf('_'))),end=start+Math.max(0,f.length()-44)*1000L/32000L;
  long low=start-120000,high=end+120000;
  // Actual date taken wins. Missing capture time may use MediaStore date added, explicitly labeled approximate.
  for(Uri collection:new Uri[]{MediaStore.Images.Media.EXTERNAL_CONTENT_URI,MediaStore.Video.Media.EXTERNAL_CONTENT_URI}){
   try(Cursor q=c.getContentResolver().query(collection,new String[]{"_id","datetaken","date_added"},"(datetaken>=? AND datetaken<=?) OR ((datetaken IS NULL OR datetaken<=0) AND date_added>=? AND date_added<=?)",new String[]{Long.toString(low),Long.toString(high),Long.toString(Math.floorDiv(low,1000L)),Long.toString(Math.floorDiv(high+999L,1000L))},null)){
    if(q!=null)while(q.moveToNext()&&out.size()<100){long taken=q.isNull(1)?0:q.getLong(1),added=q.getLong(2)*1000L;boolean approximate=taken<=0;long time=approximate?added:taken;if(time<low||time>high)continue;Uri u=ContentUris.withAppendedId(collection,q.getLong(0));if(readable(c,u))out.add(new Candidate(u,time,approximate));}
   }catch(SecurityException ignored){}
  }out.sort(Comparator.comparingLong(x->x.time));return out;
 }
}
