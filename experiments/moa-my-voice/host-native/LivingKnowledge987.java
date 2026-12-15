package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.graphics.*;
import android.view.View;
import android.widget.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Consumer;
import org.json.*;

/** Private local, additive, sense-aware library. Never guess a sense from spelling alone.
 * Reviewed reusable records are separate from source cards and curated saved shelf.
 * AI suggestions remain contextual until explicitly accepted as reusable by the user.
 */
final class LivingKnowledge987 extends SQLiteOpenHelper {
 private static final String DB="moa_english_knowledge987.db";
 private static final String[] FIELDS=VoiceLesson957.KEYS;
 LivingKnowledge987(Context c){super(c.getApplicationContext(),DB,null,3);}
 public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE senses (id TEXT PRIMARY KEY, expression TEXT NOT NULL, meaning TEXT NOT NULL, lesson TEXT NOT NULL, diagram TEXT NOT NULL, origin TEXT NOT NULL, created INTEGER NOT NULL)");
  db.execSQL("CREATE TABLE links (context_key TEXT PRIMARY KEY, sense_id TEXT NOT NULL REFERENCES senses(id))");
  db.execSQL("CREATE INDEX sense_expr ON senses(expression)");
  extra(db);media991(db);
 }
 private static void extra(SQLiteDatabase db){
  db.execSQL("CREATE TABLE IF NOT EXISTS pending (id TEXT PRIMARY KEY, lesson TEXT NOT NULL, source_hash TEXT NOT NULL, state INTEGER NOT NULL)");
  db.execSQL("CREATE TABLE IF NOT EXISTS progress (sense_id TEXT PRIMARY KEY, level INTEGER NOT NULL, due INTEGER NOT NULL, updated INTEGER NOT NULL)");
 }
 private static void media991(SQLiteDatabase db){
  db.execSQL("CREATE TABLE IF NOT EXISTS media991 (source_id TEXT PRIMARY KEY, revision TEXT NOT NULL, indexed INTEGER NOT NULL)");
  db.execSQL("CREATE TABLE IF NOT EXISTS media_pairs991 (id TEXT PRIMARY KEY, source_id TEXT NOT NULL, expression TEXT NOT NULL, meaning TEXT NOT NULL, example TEXT NOT NULL, translation TEXT NOT NULL)");
  db.execSQL("CREATE INDEX IF NOT EXISTS media_pairs991_expr ON media_pairs991(expression)");
 }
 public void onUpgrade(SQLiteDatabase db,int old,int next){if(old<1||next!=3)throw new IllegalStateException("Unknown knowledge migration");if(old==1)extra(db);if(old<=2)media991(db);}
 static String norm(String s){return s.trim().toLowerCase(Locale.ROOT).replace('’','\'').replaceAll("\\s+"," ");}
 static String digest(String s)throws Exception{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));StringBuilder b=new StringBuilder();for(byte v:bytes)b.append(String.format(Locale.ROOT,"%02x",v&255));return b.toString();}
 static String contextKey(String en,String ko,String excerpt)throws Exception{return digest("v1\n"+en+"\n"+ko+"\n"+excerpt);}
 static String senseKey(String expression,String meaning)throws Exception{return digest("v1\n"+norm(expression)+"\n"+norm(meaning));}
 static JSONObject lesson(String title,String source,String meaning,String usage,String example,String translation,String question,String answer,String answerKo)throws Exception{
  JSONObject o=new JSONObject();String[] values={title,source,meaning,usage,example,translation,question,answer,answerKo};for(int i=0;i<FIELDS.length;i++)o.put(FIELDS[i],values[i]);return o;
 }
 static final class Sense{
  final String id,expression,meaning,diagram,origin; final JSONObject data;
  Sense(String id,String expression,String meaning,JSONObject data,String diagram,String origin){this.id=id;this.expression=expression;this.meaning=meaning;this.data=data;this.diagram=diagram;this.origin=origin;}
  JSONObject forSource(String en,String source)throws Exception{
   JSONObject copy=new JSONObject(data.toString()).put("source",source);
   return LivingDetail985.valid(en,source,copy);
  }
 }
 private static Sense read(Cursor c)throws Exception{return new Sense(c.getString(0),c.getString(1),c.getString(2),new JSONObject(c.getString(3)),c.getString(4),c.getString(5));}
 private static final String COLS="id,expression,meaning,lesson,diagram,origin";
 static Sense exact(Context c,String en,String ko,String excerpt)throws Exception{
  try(LivingKnowledge987 h=new LivingKnowledge987(c);Cursor cur=h.getReadableDatabase().rawQuery("SELECT s.id,s.expression,s.meaning,s.lesson,s.diagram,s.origin FROM senses s JOIN links l ON s.id=l.sense_id WHERE l.context_key=?",new String[]{contextKey(en,ko,excerpt)})){
   return cur.moveToFirst()?read(cur):null;
  }
 }
 static List<Sense> list(Context c,String query)throws Exception{
  String q=norm(query);ArrayList<Sense> a=new ArrayList<>();
  try(LivingKnowledge987 h=new LivingKnowledge987(c);Cursor cur=h.getReadableDatabase().rawQuery("SELECT "+COLS+" FROM senses ORDER BY expression, meaning",null)){
   while(cur.moveToNext()){Sense s=read(cur);if(q.isEmpty()||norm(s.expression).contains(q)||norm(s.meaning).contains(q))a.add(s);}
  }return a;
 }
 static Sense save(Context c,String expression,String meaning,JSONObject lesson,String diagram,String origin)throws Exception{
  expression=norm(expression);meaning=meaning.trim();if(expression.isEmpty()||expression.length()>200||meaning.isEmpty()||meaning.length()>500)throw new IllegalArgumentException("표현과 의미를 확인하세요");
  LivingDetail985.valid(lesson.getString("source"),lesson.getString("source"),lesson);
  String id=senseKey(expression,meaning);
  try(LivingKnowledge987 h=new LivingKnowledge987(c)){
   SQLiteDatabase db=h.getWritableDatabase();ContentValues row=new ContentValues();
   row.put("id",id);row.put("expression",expression);row.put("meaning",meaning);row.put("lesson",lesson.toString());row.put("diagram",diagram.isEmpty()?KnowledgeAuto989.diagramFor(expression,meaning,lesson.optString("usage")):diagram);row.put("origin",origin);row.put("created",System.currentTimeMillis());
   db.insertWithOnConflict("senses",null,row,SQLiteDatabase.CONFLICT_IGNORE);
   try(Cursor cur=db.rawQuery("SELECT "+COLS+" FROM senses WHERE id=?",new String[]{id})){if(!cur.moveToFirst())throw new java.io.IOException("SAVE_FAILED");return read(cur);}
  }
 }
 static void link(Context c,Sense s,String en,String ko,String excerpt)throws Exception{
  s.forSource(en,excerpt);try(LivingKnowledge987 h=new LivingKnowledge987(c)){ContentValues v=new ContentValues();v.put("context_key",contextKey(en,ko,excerpt));v.put("sense_id",s.id);h.getWritableDatabase().insertWithOnConflict("links",null,v,SQLiteDatabase.CONFLICT_REPLACE);}KnowledgeSync989.schedule(c);
 }
 // Seed meanings are independently reviewed examples, never assertions about the user's source.
 private static boolean seeded;
 static synchronized void seed(Context c)throws Exception{if(seeded)return;
  String[][] rows={
   {"turn on","작동·활성화","off_on","작동하지 않던 기기나 기능을 작동 상태로 바꾼다. 대명사는 turn it on처럼 가운데 둔다.","Can you turn on the light?","불 좀 켜 줄래?","TV 좀 켜 줄래?","Can you turn on the TV?","TV 좀 켜 줄래?"},
   {"turn off","작동 중단","on_off","작동 중인 기기나 기능을 멈추게 한다. turn it off처럼 대명사는 가운데 둔다.","Turn off the TV before bed.","자기 전에 TV를 꺼.","불 좀 꺼 줄래?","Can you turn off the light?","불 좀 꺼 줄래?"},
   {"turn down","소리·세기를 낮추다","high_low","볼륨이나 세기를 낮춘다. 제안을 거절하는 의미와 구별한다.","Could you turn down the music?","음악 소리 좀 줄여 줄래?","TV 소리 좀 줄여 줘.","Could you turn down the TV?","TV 소리 좀 줄여 줘."},
   {"turn down","제안·요청을 거절하다","offer_no","제안이나 요청을 받아들이지 않는 관용적 의미. 볼륨을 낮추는 뜻과 구별한다.","She turned down the offer.","그녀는 제안을 거절했어.","그가 그 일자리 제안을 거절했어.","He turned down the job offer.","그가 그 일자리 제안을 거절했어."},
   {"turn on","누군가를 공격하거나 적대적으로 돌아서다","direction","사람을 대상으로 갑자기 공격하거나 적대적으로 돌아서는 의미. 기기 작동이나 성적 흥분과 구별한다.","His friends turned on him.","친구들이 그에게 등을 돌렸어.","그 개가 주인에게 갑자기 달려들었어.","The dog turned on its owner.","그 개가 주인에게 갑자기 달려들었어."},
   {"get","물건·정보를 얻다","acquire","무언가를 얻거나 받는다. get home의 도착, get tired의 상태 변화와 구별한다.","I got a message from her.","그녀에게서 메시지를 받았어.","선물을 받았어.","I got a gift.","선물을 받았어."},
   {"get","새로운 상태가 되다","change","get + 형용사는 새로운 상태로 변함을 나타낼 수 있다.","I'm getting tired.","나 점점 피곤해져.","날씨가 추워지고 있어.","It's getting cold.","날씨가 추워지고 있어."},
   {"get","장소에 도착하다","arrive","장소에 도달한다. home, here, there 앞에는 보통 to를 넣지 않는다.","Text me when you get home.","집에 도착하면 문자해.","몇 시에 도착했어?","What time did you get there?","몇 시에 거기 도착했어?"},
   {"out","경계 안에서 밖으로","inside_out","공간의 내부에서 외부로 이동하는 대표 이미지. 모든 out의 관용 의미에 그대로 적용하지 않는다.","Let's go out.","밖에 나가자.","장난감을 상자에서 꺼내.","Take the toy out of the box.","장난감을 상자에서 꺼내."},
   {"in","경계 안에 위치","inside","공간 안에 있거나 문맥에 따라 범위 안에 있음을 나타낸다.","The keys are in the bag.","열쇠가 가방 안에 있어.","컵은 상자 안에 있어.","The cup is in the box.","컵은 상자 안에 있어."},
   {"on","표면과의 접촉·위치","contact","대표적인 공간 의미는 표면과 접촉하거나 그 위에 위치하는 것이다. 작동 on과 구분한다.","Put it on the table.","탁자 위에 놓아.","책을 선반에 놓아.","Put the book on the shelf.","책을 선반에 놓아."},
   {"to","목표 지점으로 향함","arrive","방향이나 목적지를 표시하는 대표 공간 의미. 부정사 to와는 문법 역할을 구별한다.","I'm going to the store.","가게에 가는 중이야.","학교에 가고 있어.","I'm going to school.","학교에 가고 있어."}
  };
  for(String[] x:rows)save(c,x[0],x[1],lesson(x[0],x[0],x[1],x[3],x[4],x[5],x[6],x[7],x[8]),x[2],"starter-v1");
  seeded=true;
 }
 static void diagram(Activity a,LinearLayout root,String type){
  if(type==null||type.isEmpty())return;
  View view=new View(a){
   final Paint p=new Paint(3);
   void label(Canvas c,String s,float x,float y){p.setColor(0xff243b31);p.setTextSize(13);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
   void arrow(Canvas c,float x,float y,float end){p.setColor(0xff486b5d);p.setStrokeWidth(2);c.drawLine(x,y,end,y,p);c.drawLine(end,y,end-7,y-5,p);c.drawLine(end,y,end-7,y+5,p);}
   void dot(Canvas c,float x,float y,boolean on){p.setColor(on?0xff16965b:0xff9ca3af);c.drawCircle(x,y,12,p);}
   @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);canvas.save();canvas.scale(getWidth()/300f,getHeight()/100f);canvas.drawColor(0xfff3f7f3);
    if(type.equals("off_on")||type.equals("on_off")){boolean off=type.equals("off_on");dot(canvas,65,39,!off);dot(canvas,235,39,off);arrow(canvas,90,39,210);label(canvas,off?"OFF":"ON",65,76);label(canvas,off?"ON":"OFF",235,76);}
    else if(type.equals("inside_out")||type.equals("inside")||type.equals("contact")){p.setColor(0xff7f998c);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);canvas.drawRect(40,15,143,66,p);p.setStyle(Paint.Style.FILL);dot(canvas,90,40,true);if(type.equals("inside_out")){arrow(canvas,107,40,220);dot(canvas,240,40,true);label(canvas,"OUT",240,84);}else if(type.equals("contact")){p.setColor(0xff486b5d);canvas.drawRect(198,50,268,55,p);dot(canvas,233,37,true);label(canvas,"ON",233,84);}label(canvas,"IN",90,84);}
    else {String left="기존",right="새 상태";if(type.equals("high_low")){left="높음";right="낮음";}else if(type.equals("offer_no")){left="제안";right="거절";}else if(type.equals("acquire")){left="없음";right="획득";}else if(type.equals("arrive")){left="출발";right="도착";}else if(type.equals("direction")){left="기존 방향";right="방향 전환";}dot(canvas,65,39,false);arrow(canvas,90,39,210);dot(canvas,235,39,true);label(canvas,left,65,76);label(canvas,right,235,76);}
    canvas.restore();}
  };root.addView(view,new LinearLayout.LayoutParams(-1,VoiceDashboard959.dp961(a,108)));
 }
 static void display(Activity a,LinearLayout root,Sense s,Consumer<String> speak,Runnable stop){
  VoiceSaved925.line(a,root,s.expression+" · "+s.meaning,18);
  KnowledgeVisual989.attach(a,root,s.expression,s.meaning,s.data.optString("usage"),s.data.optString("example"),s.diagram);
  VoiceSaved925.line(a,root,s.data.optString("usage"),15);
  VoiceUnified969.clip(a,root,s.data.optString("example"),"예문 듣기",speak,stop);VoiceSaved925.line(a,root,s.data.optString("translation"),15);
  VoiceSaved925.line(a,root,s.data.optString("question"),15);
  Button b=new Button(a);b.setText("직접 말한 뒤 정답 보기");root.addView(b);LinearLayout answer=new LinearLayout(a);answer.setOrientation(1);answer.setVisibility(View.GONE);root.addView(answer);
  VoiceUnified969.clip(a,answer,s.data.optString("answer"),"정답 듣기",speak,stop);VoiceSaved925.line(a,answer,s.data.optString("answerKo"),15);
  b.setOnClickListener(v->{boolean show=answer.getVisibility()!=View.VISIBLE;if(!show)stop.run();answer.setVisibility(show?View.VISIBLE:View.GONE);b.setText(show?"정답 숨기기":"직접 말한 뒤 정답 보기");});
  KnowledgeAuto989.reviewButtons(a,root,s);
 }
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout r=new LinearLayout(a);r.setOrientation(1);r.setPadding(18,12,18,12);EditText query=new EditText(a);query.setSingleLine(true);query.setHint("단어 또는 의미 검색");r.addView(query);Button search=new Button(a);search.setText("지식 검색");r.addView(search);
  Button pending=new Button(a);pending.setText("기존 학습자료 · 검토할 새 의미");r.addView(pending);pending.setOnClickListener(v->KnowledgeAuto989.pending(a,speak,stop));
  Button media=new Button(a);media.setText("기존 사진·영상·일기에서 가져온 표현");r.addView(media);media.setOnClickListener(v->KnowledgeMediaUi991.open(a,speak,stop));
  Button backup=new Button(a);backup.setText("지식·복습 백업 / 다른 기기에서 병합");r.addView(backup);backup.setOnClickListener(v->KnowledgeBackup989.open(a));
  Button sync=new Button(a);sync.setText("공유 폴더 자동 동기화");r.addView(sync);sync.setOnClickListener(v->KnowledgeSync989.options(a));KnowledgeSync989.schedule(a);
  CheckBox due=new CheckBox(a);due.setText("복습 예정만 보기");r.addView(due);
  LinearLayout results=new LinearLayout(a);results.setOrientation(1);r.addView(results);
  Runnable refresh=()->{results.removeAllViews();try{seed(a);List<Sense> all=list(a,query.getText().toString());VoiceSaved925.line(a,results,"의미별 "+all.size()+"개 · 기존 자료 재사용 / 신규 의미 별도 등록",14);
   for(Sense s:all){if(due.isChecked()&&!KnowledgeAuto989.due(a,s.id))continue;Button b=new Button(a);b.setText(s.expression+" · "+s.meaning);results.addView(b);b.setOnClickListener(v->{stop.run();LinearLayout card=new LinearLayout(a);card.setOrientation(1);card.setPadding(16,12,16,12);display(a,card,s,speak,stop);ScrollView scroll=new ScrollView(a);scroll.addView(card);AlertDialog d=new AlertDialog.Builder(a).setTitle("의미별 학습").setView(scroll).setPositiveButton("닫기",null).create();d.setOnDismissListener(z->stop.run());d.show();});}
  }catch(Exception e){VoiceSaved925.line(a,results,"지식 저장소 읽기 실패: "+e.getMessage(),14);}StudyCenter973.colorTree975(a,r);};
  search.setOnClickListener(v->refresh.run());due.setOnCheckedChangeListener((v,checked)->refresh.run());refresh.run();ScrollView scroll=new ScrollView(a);scroll.addView(r);AlertDialog d=new AlertDialog.Builder(a).setTitle("영어 지식 저장소").setView(scroll).setPositiveButton("닫기",null).create();d.setOnDismissListener(z->stop.run());d.show();
 }
}
