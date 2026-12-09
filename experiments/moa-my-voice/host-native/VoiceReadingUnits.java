package com.juhyeon.familyjournea.myvoice;
import org.json.*;
import java.util.*;
import java.util.regex.*;
final class VoiceReadingUnits {
 static String norm(String s){return s.trim().replaceAll("\\s+"," ");}
 static boolean valid(String spoken,JSONArray a){
  if(a==null||a.length()<1||a.length()>40)return false;
  StringBuilder join=new StringBuilder();
  for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null||o.length()!=2||!(o.opt("en") instanceof String)||!(o.opt("ko") instanceof String))return false;
   String en=o.optString("en").trim(),ko=o.optString("ko").trim();if(en.isEmpty()||ko.isEmpty()||en.length()>3000||ko.length()>3000||!ko.matches("(?s).*\\p{IsHangul}.*"))return false;
   if(join.length()>0)join.append(' ');join.append(en);
  }return norm(spoken).equals(norm(join.toString()));
 }
 static JSONArray rows(JSONObject c)throws JSONException{
  JSONArray a=c.optJSONArray("pairs");String en=c.getString("spoken");if(valid(en,a))return a;
  return new JSONArray().put(new JSONObject().put("en",en).put("ko",c.getString("korean")));
 }
 static void clean(JSONObject c){if(c.has("pairs")&&!valid(c.optString("spoken"),c.optJSONArray("pairs")))c.remove("pairs");}
 static boolean english(String s){return s.matches("(?s).*[A-Za-z].*")&&!s.matches("(?s).*\\p{IsHangul}.*");}
 static final Pattern TOKEN=Pattern.compile("[A-Za-z]+(?:['’\\-][A-Za-z]+)*");
 static LinkedHashMap<String,String> choices(JSONObject c,String en){
  LinkedHashMap<String,String> a=new LinkedHashMap<>();Matcher m=TOKEN.matcher(en);
  while(m.find()&&a.size()<150)a.putIfAbsent(m.group().toLowerCase(Locale.ROOT),"");
  for(String l:c.optString("pattern").split("\\r?\\n")){int k=l.indexOf('=');if(k<1)continue;String w=norm(l.substring(0,k)),ko=l.substring(k+1).trim();
   if(w.length()<=80&&ko.length()<=300&&english(w)&&!ko.isEmpty()&&Pattern.compile("(?i)(?<![A-Za-z])"+Pattern.quote(w)+"(?![A-Za-z])").matcher(en).find())a.put(w.toLowerCase(Locale.ROOT),ko);
  }return a;
 }
}
