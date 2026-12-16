package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.view.*;import android.widget.*;import org.json.*;import java.util.*;import java.security.*;import java.nio.charset.StandardCharsets;import java.util.function.Consumer;
/** Local user-selected grammar, expressions and pronunciation. Existing cards/word shelf untouched. */
final class VoiceSaved925 {
 private final SharedPreferences prefs;
 VoiceSaved925(Context c){prefs=c.getSharedPreferences("myvoice_saved_learning925",Context.MODE_PRIVATE);}
 static String key(String type,String en,String detail)throws Exception{byte[] b=MessageDigest.getInstance("SHA-256").digest((type+"\n"+en+"\n"+detail).getBytes(StandardCharsets.UTF_8));StringBuilder s=new StringBuilder();for(byte v:b)s.append(String.format(Locale.ROOT,"%02x",v&255));return s.toString();}
 synchronized String save(String type,String title,String en,String detail)throws Exception{
  if(title==null||title.trim().isEmpty()||en==null||detail==null||en.length()>60000||detail.length()>80000)throw new IllegalArgumentException("saved lesson size");
  String k=key(type,en,detail);JSONObject o=new JSONObject(prefs.getString(k,"{}"));o.put("id",k).put("type",type).put("title",title).put("en",en).put("detail",detail);if(!o.has("saved"))o.put("saved",System.currentTimeMillis());if(!prefs.edit().putString(k,o.toString()).commit())throw new java.io.IOException("save");return k;
 }
 static String cardKey961(JSONObject item)throws Exception{return key("회화 표현",item.getString("spoken"),item.getString("korean"));}
 synchronized boolean hasCard961(JSONObject item)throws Exception{return prefs.contains(cardKey961(item));}
 synchronized String saveCard961(JSONObject item)throws Exception{
  String en=item.getString("spoken"),ko=item.getString("korean");if(en.trim().isEmpty()||ko.trim().isEmpty())throw new IllegalArgumentException("empty expression");
  String id=cardKey961(item);JSONObject o=new JSONObject(prefs.getString(id,"{}")),copy=new JSONObject();
  for(String k:new String[]{"spoken","korean","written","pattern","question","questionKo","answer","answerKo"})if(item.has(k))copy.put(k,item.optString(k));
  copy.put("lessons",VoiceLesson957.valid(item));o.put("id",id).put("type","회화 표현").put("title",en.length()>90?en.substring(0,90)+"…":en).put("en",en).put("detail",ko).put("card961",copy);
  if(!o.has("saved"))o.put("saved",System.currentTimeMillis());if(!prefs.edit().putString(id,o.toString()).commit())throw new java.io.IOException("save");return id;
 }
 static Button cardButton961(Activity a,JSONObject item){VoiceSaved925 shelf=new VoiceSaved925(a);Button b=new Button(a);b.setAllCaps(false);b.setText("＋ 내 학습 보관함에 저장");StudyCenter973.style975(a,b,false);
  try{if(shelf.hasCard961(item))b.setText("저장됨 · 내 학습 보관함");}catch(Exception ignored){}
  b.setOnClickListener(v->{try{shelf.saveCard961(item);b.setText("저장됨 · 내 학습 보관함");}catch(Exception e){Toast.makeText(a,"학습자료 저장 실패",Toast.LENGTH_SHORT).show();}});return b;
 }
 synchronized String saveLesson(VoiceLesson929.Lesson l)throws Exception{
  String id="lesson929:"+l.id;JSONObject o=new JSONObject(prefs.getString(id,"{}"));o.put("id",id).put("type","문법").put("title",l.title).put("en",l.example).put("detail",l.detail()).put("lesson929",true).put("meaning",l.meaning).put("usage",l.usage).put("translation",l.translation).put("question",l.question).put("answer",l.answer).put("answerKo",l.answerKo);
  if(!o.has("saved"))o.put("saved",System.currentTimeMillis());if(!prefs.edit().putString(id,o.toString()).commit())throw new java.io.IOException("save");return id;
 }
 static Button lessonButton(Activity a,VoiceLesson929.Lesson l){VoiceSaved925 shelf=new VoiceSaved925(a);Button b=new Button(a);b.setAllCaps(false);b.setText(shelf.prefs.contains("lesson929:"+l.id)?"★ 보관함 저장됨":"＋ 내 보관함에 저장");StudyCenter973.style975(a,b,false);b.setOnClickListener(v->{try{shelf.saveLesson(l);b.setText("★ 보관함 저장됨");Toast.makeText(a,"내 학습 보관함 → 문법에 저장",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(a,"저장 실패",Toast.LENGTH_SHORT).show();}});return b;}
 static TextView line(Activity a,LinearLayout l,String value,int size){TextView t=new TextView(a);t.setText(value);t.setTextSize(size);t.setTextColor(size>=17?0xff20342a:0xff52645a);t.setLineSpacing(VoiceDashboard959.dp961(a,3),1f);t.setTextIsSelectable(true);l.addView(t);return t;}
 static void lessonContent(Activity a,LinearLayout l,String title,String meaning,String usage,String example,String translation,String question,String answer,String answerKo,Consumer<String> speak){
  TextView head=line(a,l,title,20);head.setTextColor(0xff245645);head.setTypeface(null,1);
  Runnable stop=()->VoiceReadingPanel.stopLesson965(a);
  head.setTextIsSelectable(false);head.setOnClickListener(v->VoiceGalleryStudy.expression965(a,title,"",example,stop));
  line(a,l,meaning,16);
  KnowledgeVisual989.attach(a,l,title,meaning,usage,example,"");
  LinearLayout explanation=LearningUi1005.fold(a,l,"개념·문장 구조·실제 사용",stop);
  LearningUi1005.usage(a,explanation,usage,stop);
  TextView exampleText=line(a,l,example,16);line(a,l,translation,16);
  Button listen=new Button(a);VoiceReadingPanel.bindClip965(a,exampleText,example,listen,"예문 듣기",()->{},speak);l.addView(listen);
  LinearLayout more=LearningUi1005.fold(a,l,"예문 더 알아보기",stop);more.addView(VoiceGalleryStudy.searchButton965(a,example,stop));
  line(a,l,"영어로 말해 보기 · "+question,15);
  LinearLayout solution=new LinearLayout(a);solution.setOrientation(1);TextView answerText=line(a,solution,answer,16);line(a,solution,answerKo,16);solution.addView(VoiceGalleryStudy.searchButton965(a,answer,stop));l.addView(solution);solution.setVisibility(View.GONE);
  Button reveal=new Button(a);reveal.setText("정답 예시 보기");reveal.setOnClickListener(v->{boolean show=solution.getVisibility()!=View.VISIBLE;if(!show)VoiceReadingPanel.stopClip965(a,answerText);solution.setVisibility(show?View.VISIBLE:View.GONE);reveal.setText(show?"정답 숨기기":"정답 예시 보기");});l.addView(reveal);
  Button listenAnswer=new Button(a);VoiceReadingPanel.bindClip965(a,answerText,answer,listenAnswer,"정답 듣기",()->{solution.setVisibility(View.VISIBLE);reveal.setText("정답 숨기기");},speak);l.addView(listenAnswer);
 }
 synchronized ArrayList<JSONObject> list(String type){ArrayList<JSONObject> out=new ArrayList<>();for(Object raw:prefs.getAll().values())if(raw instanceof String)try{JSONObject o=new JSONObject((String)raw);if(type.isEmpty()||type.equals(o.optString("type")))out.add(o);}catch(JSONException ignored){}out.sort((a,b)->Long.compare(b.optLong("saved"),a.optLong("saved")));return out;}
 synchronized boolean remove(String id){return prefs.edit().remove(id).commit();}
 static void saveButton(Activity a,Button b,String type,String title,String en,String detail){
  VoiceSaved925 shelf=new VoiceSaved925(a);try{if(shelf.prefs.contains(key(type,en,detail)))b.setText("저장됨 · 내 학습 보관함");}catch(Exception ignored){}
  b.setOnClickListener(v->{try{shelf.save(type,title,en,detail);b.setText("저장됨 · 내 학습 보관함");Toast.makeText(a,"내 학습 보관함에 저장했습니다.",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(a,"학습자료 저장 실패",Toast.LENGTH_SHORT).show();}});
 }
 static Button button(Activity a,String type,String title,String en,String detail){Button b=new Button(a);b.setText("＋ "+type+" 저장");b.setAllCaps(false);saveButton(a,b,type,title,en,detail);return b;}
 void open(Activity a,Runnable words,Runnable generated,Consumer<String> speak,Runnable stop){
  String[] types={"단어·구절 (기존 내 단어장)","자동 생성된 저장 표현 (기존 자료)","문법 ("+list("문법").size()+")","회화 표현 ("+list("회화 표현").size()+")","발음 학습 ("+list("발음 학습").size()+")","직접 저장한 자료 전체 ("+list("").size()+")"};
  new AlertDialog.Builder(a).setTitle("내 학습 보관함").setItems(types,(d,i)->{if(i==0)words.run();else if(i==1)generated.run();else showList(a,i==2?"문법":i==3?"회화 표현":i==4?"발음 학습":"",speak,stop);}).setNegativeButton("닫기",null).show();
 }
 void showList(Activity a,String type,Consumer<String> speak,Runnable stop){ArrayList<JSONObject> items=list(type);if(items.isEmpty()){new AlertDialog.Builder(a).setTitle("내 학습 보관함").setMessage("아직 직접 저장한 자료가 없습니다. 학습 화면의 저장 버튼을 이용하세요.").setPositiveButton("닫기",null).show();return;}
  String[] names=new String[items.size()];for(int i=0;i<names.length;i++){JSONObject o=items.get(i);names[i]=o.optString("type")+" · "+o.optString("title");}
  new AlertDialog.Builder(a).setTitle(type.isEmpty()?"직접 저장한 자료":type).setItems(names,(d,i)->detail(a,items.get(i),type,speak,stop)).setNegativeButton("닫기",null).show();}
 void detail(Activity a,JSONObject o,String type,Consumer<String> speak,Runnable stop){LinearLayout l=new LinearLayout(a);l.setOrientation(1);int p=Math.round(16*a.getResources().getDisplayMetrics().density);l.setPadding(p,p,p,p);line(a,l,"선택 음성 · "+VoiceNeural911.routeLabel959(a),12);if(o.optJSONObject("card961")!=null){VoiceDashboard959.studyBody961(a,l,o.optJSONObject("card961"),speak,stop,false);}else if(o.optBoolean("lesson929")){lessonContent(a,l,o.optString("title"),o.optString("meaning"),o.optString("usage"),o.optString("en"),o.optString("translation"),o.optString("question"),o.optString("answer"),o.optString("answerKo"),speak);}else{TextView t=new TextView(a);t.setText(o.optString("en")+"\n\n"+o.optString("detail"));t.setTextSize(16);t.setTextIsSelectable(true);l.addView(t);Button play=new Button(a);play.setText("▶ 원문 듣기");play.setOnClickListener(v->speak.accept(o.optString("en")));l.addView(play);}ScrollView sc=new ScrollView(a);sc.addView(l);AlertDialog dialog=new AlertDialog.Builder(a).setTitle(o.optString("title")).setView(sc).setNeutralButton("저장 삭제",(d,w)->new AlertDialog.Builder(a).setTitle("저장 자료 삭제").setMessage("보관함 항목만 삭제합니다. 원본 학습자료는 유지합니다.").setNegativeButton("취소",null).setPositiveButton("삭제",(x,y)->{if(!remove(o.optString("id")))Toast.makeText(a,"삭제 실패",Toast.LENGTH_SHORT).show();showList(a,type,speak,stop);}).show()).setNegativeButton("목록",(d,w)->showList(a,type,speak,stop)).create();dialog.setOnDismissListener(d->stop.run());dialog.show();}
}
