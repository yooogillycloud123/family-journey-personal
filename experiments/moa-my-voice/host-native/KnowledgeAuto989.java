package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import android.widget.*;import android.view.View;import java.util.*;import java.util.regex.*;import java.util.function.Consumer;import org.json.*;

/** Conservative automatic linking: exact confirmed context or an unambiguous curated sense rule.
 * Unknown lessons become review candidates, not silently trusted dictionary facts.
 * All operations are local. No independent AI calls or changes to original cards.
 */
final class KnowledgeAuto989 {
 private static final String[][] RULES={
  {"turn on","작동·활성화","\\bturn(?:s|ed|ing)?\\s+(?:on\\s+(?:the |a |my |your |our )?(?:light|lights|tv|television|radio|heater|computer|fan|music|water|gas|device|phone|bluetooth)\\b|(?:the |a |my |your |our )?(?:light|lights|tv|radio|heater|computer|fan|music|device|phone)\\s+on\\b)"},
  {"turn off","작동 중단","\\bturn(?:s|ed|ing)?\\s+(?:off\\s+(?:the |a |my |your |our )?(?:light|lights|tv|television|radio|heater|computer|fan|music|water|gas|device|phone|bluetooth)\\b|(?:the |a |my |your |our )?(?:light|lights|tv|radio|heater|computer|fan|music|device|phone)\\s+off\\b)"},
  {"turn down","소리·세기를 낮추다","\\bturn(?:s|ed|ing)?\\s+(?:down\\s+(?:the |a |my |your |our )?(?:volume|music|heat|sound|radio|tv)\\b|(?:the |a |my |your |our )?(?:volume|music|heat|sound|radio|tv)\\s+down\\b)"},
  {"turn down","제안·요청을 거절하다","\\bturn(?:s|ed|ing)?\\s+(?:down\\s+(?:the |a |an |my |your |his |her |their )?(?:job offer|offer|request|invitation|proposal)\\b|(?:the |a |an |my |your |his |her |their )?(?:job offer|offer|request|invitation|proposal)\\s+down\\b)"},
  {"get","새로운 상태가 되다","\\b(?:get|gets|getting|got|gotten)\\s+(?:really |very |so |a little )?(?:tired|cold|warm|better|worse|angry|ready|dark|late)\\b"},
  {"get","장소에 도착하다","\\b(?:get|gets|getting|got|gotten)\\s+(?:home|here|there)\\b"},
  {"get","물건·정보를 얻다","\\b(?:get|gets|getting|got|gotten)\\s+(?:a|the|my|your|some)\\s+(?:message|gift|email|letter|ticket)\\b"}
 };
 static final class Match{final String expression,meaning,source;Match(String e,String m,String s){expression=e;meaning=m;source=s;}}
 static ArrayList<Match> matches(String en){
  ArrayList<Match> out=new ArrayList<>();for(String[] row:RULES){Matcher m=Pattern.compile(row[2],Pattern.CASE_INSENSITIVE).matcher(en);while(m.find())out.add(new Match(row[0],row[1],m.group()));}return out;
 }
 static ArrayList<LivingKnowledge987.Sense> known(Context c,String en,String ko)throws Exception{
  ArrayList<LivingKnowledge987.Sense> out=new ArrayList<>();LivingKnowledge987.seed(c);
  for(Match m:matches(en)){
   // Curated pattern matches are suggestions. Do not override an explicitly selected sense.
   LivingKnowledge987.Sense prior=LivingKnowledge987.exact(c,en,ko,m.source);
   if(prior!=null){out.add(prior);continue;}
   for(LivingKnowledge987.Sense s:LivingKnowledge987.list(c,m.expression))if(s.expression.equals(m.expression)&&s.meaning.equals(m.meaning)){out.add(s);break;}
  }return out;
 }
 static void augment(Context c,JSONObject card)throws Exception{
  String en=card.optString("spoken"),ko=card.optString("korean");if(en.isEmpty())return;
  JSONArray old=VoiceLesson957.valid(card),merged=new JSONArray();for(int i=0;i<old.length();i++)merged.put(old.getJSONObject(i));
  LivingKnowledge987.seed(c);
  for(Match m:matches(en)){
   LivingKnowledge987.Sense prior=LivingKnowledge987.exact(c,en,ko,m.source);
   if(prior==null){for(LivingKnowledge987.Sense s:LivingKnowledge987.list(c,m.expression))if(s.expression.equals(m.expression)&&s.meaning.equals(m.meaning)){prior=s;break;}}
   if(prior==null)continue;
   boolean covered=false;for(int i=0;i<old.length();i++){JSONObject x=old.getJSONObject(i);if(VoiceLesson957.anchor(m.source,x.optString("source"))||VoiceLesson957.anchor(x.optString("source"),m.source)){covered=true;break;}}
   // Keep the contextual lesson if it exists. Reused generic lesson fills a missing explanation only.
   if(!covered)merged.put(prior.forSource(en,m.source));
  }
  // An exact expression AND exact reviewed contextual gloss may reuse a non-starter meaning.
  // Do not fuzzy-merge synonyms or infer a sense from the English spelling alone.
  for(String line:card.optString("pattern").split("\\n")){
   String[] pair=line.split("=",2);if(pair.length!=2)continue;String source=pair[0].trim(),gloss=pair[1].trim();
   if(!VoiceLesson957.anchor(en,source)||gloss.isEmpty())continue;
   LivingKnowledge987.Sense choice=LivingKnowledge987.exact(c,en,ko,source);
   if(choice==null){for(LivingKnowledge987.Sense s:LivingKnowledge987.list(c,source)){
    if(LivingKnowledge987.norm(source).equals(s.expression)&&LivingKnowledge987.norm(gloss).equals(LivingKnowledge987.norm(s.meaning))){if(choice!=null){choice=null;break;}choice=s;}
   }}
   if(choice==null)continue;boolean covered=false;for(int i=0;i<merged.length();i++){JSONObject x=merged.getJSONObject(i);if(VoiceLesson957.anchor(x.optString("source"),source)||VoiceLesson957.anchor(source,x.optString("source"))){covered=true;break;}}
   if(!covered)merged.put(choice.forSource(en,source));
  }
  if(merged.length()>0)card.put("lessons",merged);
 }
 static String promptHints(Context c,String text){
  // Only reusable, non-personal seed meanings. Korean lexical hints are suggestions, not translations.
  String[][] rows={{"켜","turn on","작동 활성화"},{"끄","turn off","작동 중단"},{"소리","turn down","음량 감소"},{"거절","turn down","제안 거절"},{"피곤","get","상태 변화"},{"도착","get","도착"}};
  StringBuilder b=new StringBuilder();for(String[] r:rows)if(text.contains(r[0]))b.append(r[1]).append(" = ").append(r[2]).append("; ");
  if(b.length()==0)return "";
  return " Existing local starter concepts (candidates only): "+b+" If the exact natural English matches a listed sense, you may omit its generic lesson only if the source excerpt and Korean contextual meaning are present in pattern; retain any source-specific grammar or nuance and generate all other new useful lessons. Never force a candidate into the translation. ";
 }
 static String diagramFor(String expression,String meaning,String usage){
  String x=(expression+" "+meaning+" "+usage).toLowerCase(Locale.ROOT);
  if(x.contains("비활성")&&x.contains("활성"))return "off_on";
  if(meaning.contains("거절"))return "offer_no";
  if(meaning.contains("낮추")||meaning.contains("감소"))return "high_low";
  if(meaning.contains("획득")||meaning.contains("얻다")||meaning.contains("받다"))return "acquire";
  if(meaning.contains("도착")||meaning.contains("도달"))return "arrive";
  if(meaning.contains("상태")&&meaning.contains("변"))return "change";
  if(meaning.contains("밖으로"))return "inside_out";
  if(meaning.contains("접촉"))return "contact";
  // Concept-specific text rendered as a meaning-to-use map, not fabricated spatial imagery.
  return "meaning_map";
 }
 // Collect already-generated lessons as unreviewed candidates directly from existing source cards.
 static int harvest(Context c,String en,String ko,JSONArray lessons)throws Exception{
  if(en.isEmpty()||lessons==null)return 0;int n=0;
  try(LivingKnowledge987 h=new LivingKnowledge987(c)){
   SQLiteDatabase db=h.getWritableDatabase();db.beginTransaction();try{
    for(int i=0;i<lessons.length();i++){
     JSONObject x=lessons.optJSONObject(i);if(x==null||!VoiceLesson957.anchor(en,x.optString("source")))continue;
     String key=LivingKnowledge987.contextKey(en,ko,x.optString("source"))+"_"+LivingKnowledge987.digest(x.optString("title"));
     try(Cursor linked=db.rawQuery("SELECT 1 FROM links WHERE context_key=?",new String[]{LivingKnowledge987.contextKey(en,ko,x.optString("source"))})){if(linked.moveToFirst())continue;}
     ContentValues v=new ContentValues();v.put("id",key);v.put("lesson",x.toString());v.put("source_hash",LivingKnowledge987.contextKey(en,ko,x.optString("source")));v.put("state",0);
     if(db.insertWithOnConflict("pending",null,v,SQLiteDatabase.CONFLICT_IGNORE)!=-1)n++;
    }db.setTransactionSuccessful();
   }finally{db.endTransaction();}
  }return n;
 }
 static int harvestAll(Context c)throws Exception{
  JSONArray cards=HostStudy.cards(c);int n=0;for(int i=0;i<cards.length();i++){JSONObject x=cards.getJSONObject(i);n+=harvest(c,x.optString("spoken"),x.optString("korean"),VoiceLesson957.valid(x));}return n;
 }
 static void pending(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setPadding(16,12,16,12);
  VoiceSaved925.line(a,root,"기존 자료에서 찾은 미검토 학습 후보입니다. 원문에 맞는 설명과 일반화 가능한 의미를 확인한 뒤 등록합니다.",15);
  try{harvestAll(a);try(LivingKnowledge987 h=new LivingKnowledge987(a);Cursor cur=h.getReadableDatabase().rawQuery("SELECT id,lesson,source_hash FROM pending WHERE state=0 ORDER BY id LIMIT 100",null)){
   while(cur.moveToNext()){String id=cur.getString(0),hash=cur.getString(2);JSONObject x=new JSONObject(cur.getString(1));
    Button b=new Button(a);b.setText(x.optString("title")+" · "+x.optString("meaning"));root.addView(b);b.setOnClickListener(v->review(a,id,hash,x,b));
   }
  }}catch(Exception e){VoiceSaved925.line(a,root,"후보 읽기 실패: "+e.getMessage(),14);}
  ScrollView s=new ScrollView(a);s.addView(root);StudyCenter973.colorTree975(a,root);new AlertDialog.Builder(a).setTitle("기존 학습자료 통합 · 검토 대기").setView(s).setPositiveButton("닫기",null).show();
 }
 static void review(Activity a,String id,String hash,JSONObject x,Button b){
  LinearLayout r=new LinearLayout(a);r.setOrientation(1);EditText exp=new EditText(a),mean=new EditText(a),usage=new EditText(a);exp.setText(x.optString("title"));mean.setText(x.optString("meaning"));usage.setText(x.optString("usage"));r.addView(exp);r.addView(mean);r.addView(usage);
  VoiceSaved925.line(a,r,"예문: "+x.optString("example")+"\n"+x.optString("translation")+"\n개인 정보 없는 재사용 가능한 설명인지 확인하세요.",14);
  new AlertDialog.Builder(a).setTitle("의미 확인").setView(r).setNegativeButton("취소",null).setNeutralButton("후보 제외",(d,w)->{try{mark(a,id,2);b.setEnabled(false);}catch(Exception e){Toast.makeText(a,e.getMessage(),1).show();}}).setPositiveButton("등록",(d,w)->{try{
   String e=exp.getText().toString().trim(),m=mean.getText().toString().trim(),u=usage.getText().toString().trim();
   JSONObject lesson=new JSONObject(x.toString()).put("source",e).put("title",e).put("meaning",m).put("usage",u);
   LivingKnowledge987.Sense s=LivingKnowledge987.save(a,e,m,lesson,diagramFor(e,m,u),"reviewed-existing");
   try(LivingKnowledge987 h=new LivingKnowledge987(a)){SQLiteDatabase db=h.getWritableDatabase();ContentValues link=new ContentValues();link.put("context_key",hash);link.put("sense_id",s.id);db.insertWithOnConflict("links",null,link,SQLiteDatabase.CONFLICT_IGNORE);}
   mark(a,id,1);KnowledgeSync989.schedule(a);b.setText("등록됨 · "+e);b.setEnabled(false);
  }catch(Exception e){Toast.makeText(a,"등록 실패: "+e.getMessage(),1).show();}}).show();
 }
 static void mark(Context c,String id,int state)throws Exception{try(LivingKnowledge987 h=new LivingKnowledge987(c)){ContentValues v=new ContentValues();v.put("state",state);h.getWritableDatabase().update("pending",v,"id=?",new String[]{id});}}
 static void reviewButtons(Activity a,LinearLayout root,LivingKnowledge987.Sense s){
  try(LivingKnowledge987 h=new LivingKnowledge987(a);Cursor cur=h.getReadableDatabase().rawQuery("SELECT level,due FROM progress WHERE sense_id=?",new String[]{s.id})){
   if(cur.moveToFirst())VoiceSaved925.line(a,root,"자기평가 숙련도 "+cur.getInt(0)+"/5 · "+(cur.getLong(1)<=System.currentTimeMillis()?"복습 예정":"다음 복습 "+new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.KOREA).format(new java.util.Date(cur.getLong(1)))),14);
  }catch(Exception e){VoiceSaved925.line(a,root,"복습 상태 읽기 실패",14);}
  for(boolean good:new boolean[]{true,false}){Button b=new Button(a);b.setText(good?"도움 없이 말했어요":"다시 연습");root.addView(b);b.setOnClickListener(v->{try{int level=rate(a,s.id,good);KnowledgeSync989.schedule(a);b.setText("기록됨 · 숙련도 "+level);b.setEnabled(false);}catch(Exception e){Toast.makeText(a,"기록 실패",0).show();}});}
 }
 static int rate(Context c,String id,boolean good)throws Exception{
  try(LivingKnowledge987 h=new LivingKnowledge987(c)){SQLiteDatabase db=h.getWritableDatabase();db.beginTransaction();try{int level=0;try(Cursor cur=db.rawQuery("SELECT level FROM progress WHERE sense_id=?",new String[]{id})){if(cur.moveToFirst())level=cur.getInt(0);}level=good?Math.min(5,level+1):0;long now=System.currentTimeMillis();ContentValues v=new ContentValues();v.put("sense_id",id);v.put("level",level);v.put("due",now+(good?new long[]{0,1,3,7,14,30}[level]*86400000L:600000L));v.put("updated",now);db.insertWithOnConflict("progress",null,v,SQLiteDatabase.CONFLICT_REPLACE);db.setTransactionSuccessful();return level;}finally{db.endTransaction();}}
 }
 static boolean due(Context c,String id){try(LivingKnowledge987 h=new LivingKnowledge987(c);Cursor cur=h.getReadableDatabase().rawQuery("SELECT due FROM progress WHERE sense_id=?",new String[]{id})){return !cur.moveToFirst()||cur.getLong(0)<=System.currentTimeMillis();}catch(Exception e){return true;}}
 static JSONObject cached(Context c,String en,String ko,String source)throws Exception{
  try(LivingKnowledge987 h=new LivingKnowledge987(c);Cursor cur=h.getReadableDatabase().rawQuery("SELECT lesson FROM pending WHERE source_hash=? AND state<>2 ORDER BY state DESC,id LIMIT 2",new String[]{LivingKnowledge987.contextKey(en,ko,source)})){
   if(!cur.moveToFirst())return null;JSONObject x=new JSONObject(cur.getString(0));if(cur.moveToNext())return null;return LivingDetail985.valid(en,source,x);
  }
 }

}
