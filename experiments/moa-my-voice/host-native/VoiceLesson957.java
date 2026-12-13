package com.juhyeon.familyjournea.myvoice;
import org.json.*;
import java.util.*;
import java.util.regex.*;
/** Additive detailed lesson contract; never changes spoken/translation or resends a job. */
final class VoiceLesson957 {
 static final String[] KEYS={"title","source","meaning","usage","example","translation","question","answer","answerKo"};
 private static String norm(String s){return s.replace('’','\'').trim().replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);}
 static boolean anchor(String en,String excerpt){String a=norm(en),b=norm(excerpt);return !b.isEmpty()&&Pattern.compile("(?<![a-z])"+Pattern.quote(b)+"(?![a-z])").matcher(a).find();}
 static JSONArray valid(JSONObject card){JSONArray out=new JSONArray();JSONArray in=card.optJSONArray("lessons");if(in==null)return out;Set<String> seen=new HashSet<>();
  for(int i=0;i<Math.min(8,in.length());i++){JSONObject x=in.optJSONObject(i);if(x==null||x.length()!=KEYS.length)continue;boolean ok=true;for(String k:KEYS){Object v=x.opt(k);ok&=v instanceof String&&!((String)v).trim().isEmpty()&&((String)v).length()<=2500;}if(!ok||!anchor(card.optString("spoken"),x.optString("source"))||!VoiceReadingUnits.english(x.optString("example"))||!VoiceReadingUnits.english(x.optString("answer")))continue;
   for(String k:new String[]{"meaning","usage","translation","question","answerKo"})ok&=x.optString(k).matches("(?s).*\\p{IsHangul}.*");if(ok&&seen.add(norm(x.optString("title"))+"\n"+norm(x.optString("source"))))out.put(x);}
  return out;
 }
 static void clean(JSONObject c)throws JSONException{if(c.has("lessons"))c.put("lessons",valid(c));}
 static boolean missing(JSONObject c){String en=norm(c.optString("spoken"));return !en.matches("(?:ooh|oh|ah|uh|um|hmm|hm|huh|wow|mm|mhm|[.!?\\s])+[.!?\\s]*")&&!en.isEmpty()&&valid(c).length()==0;}
 static void merge(JSONObject prior,JSONObject incoming)throws JSONException{JSONArray old=valid(prior),fresh=valid(incoming);Set<String> seen=new HashSet<>();for(int i=0;i<old.length();i++){JSONObject x=old.getJSONObject(i);seen.add(norm(x.optString("title"))+"\n"+norm(x.optString("source")));}for(int i=0;i<fresh.length()&&old.length()<8;i++){JSONObject x=fresh.getJSONObject(i);if(anchor(prior.optString("spoken"),x.optString("source"))&&seen.add(norm(x.optString("title"))+"\n"+norm(x.optString("source"))))old.put(x);}if(old.length()>0)prior.put("lessons",old);}
 static ArrayList<VoiceLesson929.Lesson> forRecording(String en,JSONArray dynamic){ArrayList<VoiceLesson929.Lesson> out=new ArrayList<>();Set<String> seen=new HashSet<>();for(int i=0;i<dynamic.length();i++){JSONObject x=dynamic.optJSONObject(i);if(x==null||!anchor(en,x.optString("source")))continue;String key=norm(x.optString("title"))+"\n"+norm(x.optString("meaning"));if(!seen.add(key))continue;
  try{String id="r957_"+VoiceSaved925.key("grammar",key,x.optString("source")+"\n"+x.optString("usage"));out.add(new VoiceLesson929.Lesson(id,x.getString("title"),x.getString("source"),x.getString("meaning"),"원문: "+x.getString("source")+"\n"+x.getString("usage"),x.getString("example"),x.getString("translation"),x.getString("question"),x.getString("answer"),x.getString("answerKo")));}catch(Exception ignored){}
 }
 for(VoiceLesson929.Lesson l:VoiceLesson929.find(en))if(seen.add(norm(l.title)+"\n"+norm(l.meaning)))out.add(l);
 for(VoiceLesson929.Lesson l:LEGACY)if(Pattern.compile("(?<![A-Za-z])(?:"+l.match+")(?![A-Za-z])",Pattern.CASE_INSENSITIVE).matcher(en).find()&&seen.add(norm(l.title)+"\n"+norm(l.meaning)))out.add(l);return out;}
 static final VoiceLesson929.Lesson[] LEGACY={
 new VoiceLesson929.Lesson("r957_could_you","Could you + 동사","could you\\s+[a-z]+","~해 줄래요?","could you 뒤에는 동사원형을 사용한다. 능력을 직접 묻는 말이 아니라 정중한 부탁으로 자주 쓴다. Can you보다 부드러울 수 있다.","Could you hold this for a second?","이것 좀 잠깐 들어 줄래요?","문 좀 열어 줄래요?","Could you open the door?","문 좀 열어 줄래요?"),
 new VoiceLesson929.Lesson("r957_can_you","Can you + 동사","can you\\s+[a-z]+","~해 줄래? / ~할 수 있어?","동사원형 앞에 can을 놓고 상대에게 부탁하거나 가능 여부를 묻는다. 억양과 문맥에 따라 구분한다.","Can you pass me the water?","물 좀 건네줄래?","잠깐 도와줄래?","Can you help me for a second?","잠깐 도와줄래?"),
 new VoiceLesson929.Lesson("r957_where_d","Where'd ... go?","where['’]d\\s+[^.!?\\n]{1,90}\\s+go","어디로 갔어?","Where did의 일상 회화 축약. did 뒤에는 과거형 went 대신 동사원형 go를 쓴다.","Where'd the time go?","시간이 다 어디로 갔지?","내 가방이 어디로 갔지?","Where'd my bag go?","내 가방이 어디로 갔지?"),
 new VoiceLesson929.Lesson("r957_wonder_where","I wonder where ...","I wonder where\\s+[a-z]+","어디인지 궁금하다","간접의문문이므로 where 뒤에 주어와 동사 순서가 온다. 직접 질문보다 부드럽게 궁금증을 표현한다.","I wonder where I put my keys.","열쇠를 어디에 뒀더라?","아이들이 어디로 갔는지 궁금하네.","I wonder where the kids went.","아이들이 어디로 갔는지 궁금하네."),
 new VoiceLesson929.Lesson("r957_turn_into","turn into + 명사","turn(?:ed|s|ing)? into\\s+[a-z]+","~로 변하다 / ~이 되다","into 뒤에는 변화한 결과 상태나 대상이 온다. 실제 변화나 비유적 상황에 쓴다.","The little argument turned into a big fight.","작은 말다툼이 큰 싸움으로 번졌어.","그 일이 큰 문제로 번졌어.","It turned into a big problem.","그 일이 큰 문제로 번졌어."),
 new VoiceLesson929.Lesson("r957_theyll","They'll + 동사","they['’]ll\\s+[a-z]+","그들이 ~할 거야","they will의 회화 축약형. 뒤에는 동사원형을 쓴다. 예상이나 앞으로 할 행동을 표현한다.","They'll be here in a minute.","그들은 곧 여기 올 거야.","그들이 나중에 전화할 거야.","They'll call later.","그들이 나중에 전화할 거야.")
 };
}
