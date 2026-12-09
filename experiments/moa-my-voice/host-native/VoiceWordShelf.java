package com.juhyeon.familyjournea.myvoice;
import android.content.*;
import org.json.*;
import java.io.*;
import java.util.*;
/** Separate local-only vocabulary storage; no changes to old cards or recall progress. */
final class VoiceWordShelf{
 private final SharedPreferences p;
 VoiceWordShelf(Context c){p=c.getSharedPreferences("myvoice_checked_words_v1",Context.MODE_PRIVATE);}
 private static String key(String w){return VoiceReadingUnits.norm(w).toLowerCase(Locale.ROOT);}
 synchronized JSONObject get(String w)throws JSONException{return new JSONObject(p.getString(key(w),"{}"));}
 synchronized boolean checked(String w){return p.contains(key(w));}
 synchronized void put(String w,String ko,boolean checked)throws Exception{
  String k=key(w);if(k.isEmpty()||k.length()>80||ko.length()>300)throw new IOException("WORD_LIMIT");
  if(!checked){if(!p.edit().remove(k).commit())throw new IOException("WORD_SAVE");return;}
  JSONObject o=get(w);o.put("word",w);if(!ko.isEmpty()||!o.has("ko"))o.put("ko",ko);
  if(!o.has("level"))o.put("level",0).put("due",0);
  if(!p.edit().putString(k,o.toString()).commit())throw new IOException("WORD_SAVE");
 }
 synchronized ArrayList<JSONObject> list()throws JSONException{
  ArrayList<JSONObject> a=new ArrayList<>();for(Object v:p.getAll().values())if(v instanceof String)a.add(new JSONObject((String)v));
  a.sort(Comparator.comparingLong(o->o.optLong("due")));return a;
 }
 synchronized void review(String w,boolean known)throws Exception{
  if(!checked(w))return;JSONObject o=get(w);int level=known?Math.min(5,o.optInt("level")+1):0;
  o.put("level",level).put("due",System.currentTimeMillis()+(known?new long[]{0,1,3,7,14,30}[level]*86400000L:600000L));
  if(!p.edit().putString(key(w),o.toString()).commit())throw new IOException("WORD_SAVE");
 }
}
