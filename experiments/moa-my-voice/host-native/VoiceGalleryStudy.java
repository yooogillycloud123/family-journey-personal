package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.view.*;
import android.widget.*;
import android.content.*;
import java.util.*;
import java.util.function.Consumer;
/** Same installed gallery recommendation UI, phrase tokenizer/range, grammar and provider.
 * Only the gallery-specific media identity guard is replaced by the My Voice dialog scope.
 * Original R865 manual range UI adapted from MoaGalleryLife835.manualChoose. */
final class VoiceGalleryStudy {
 static final String NS="com.juhyeon.familyjournea.ai.";
 private static Class<?> cls(String s)throws Exception{return Class.forName(NS+s);}
 private static Object call(String type,String method,Class<?>[] sig,Object... args)throws Exception{java.lang.reflect.Method m=cls(type).getDeclaredMethod(method,sig);m.setAccessible(true);return m.invoke(null,args);}
 private static void notice(Activity a,String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
 static void choose(Activity a,String english,Consumer<String> send){
  if(a.isFinishing()||a.isDestroyed()||english==null||english.trim().isEmpty())return;
  Consumer<String> guarded=q->{if(!a.isFinishing()&&!a.isDestroyed()&&valid(q))send.accept(q);else notice(a,"영어 1~5단어를 선택하세요.");};
  // Keep the original gallery recommendation layout and range selector; filter the engine's
  // generic truncated fallback and supplement with reviewed source-matched conversational patterns.
  LinkedHashMap<String,VoiceQuality909.Phrase> hits=new LinkedHashMap<>();
  for(VoiceQuality909.Phrase x:VoiceQuality909.recommend(english))hits.put(x.query.toLowerCase(Locale.US),x);
  try{for(Object o:(List<?>)call("MoaRecommend859","recommend",new Class[]{String.class},english)){
   Class<?> k=o.getClass();String q=(String)k.getField("query").get(o),m=(String)k.getField("meaning").get(o),type=(String)k.getField("type").get(o),source=(String)k.getField("source").get(o);
   if(VoiceQuality909.acceptExisting(q,type,m,source)&&valid(q))hits.putIfAbsent(q.toLowerCase(Locale.US),new VoiceQuality909.Phrase(q,m,type,source));
  }}catch(Exception|LinkageError e){notice(a,"기존 추천 규칙 연결 실패");}
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);int p=Math.round(10*a.getResources().getDisplayMetrics().density);root.setPadding(p,p,p,p);
  TextView note=new TextView(a);note.setText("실제 원문에서 확인한 재사용 가능한 생활 표현입니다. 원어민 사용 빈도 순위는 아닙니다.");note.setTextSize(12);root.addView(note);
  Button other=new Button(a);other.setText("전체 원문 · 직접 선택");root.addView(other);other.setOnClickListener(v->manualChoose(a,english,guarded));
  ScrollView sc=new ScrollView(a);LinearLayout list=new LinearLayout(a);list.setOrientation(1);sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  for(VoiceQuality909.Phrase x:hits.values()){if(!valid(x.query))continue;
   LinearLayout row=new LinearLayout(a);row.setOrientation(1);row.setPadding(p,p,p,p);row.setBackgroundColor(0xfff0f5f1);TextView word=new TextView(a);word.setText(x.query+"  ›");word.setTextSize(18);word.setTypeface(null,1);word.setTextColor(0xff245b46);row.addView(word);TextView ko=new TextView(a);ko.setText(x.type+" · "+x.meaning);ko.setTextSize(13);row.addView(ko);
   if(!x.source.equalsIgnoreCase(x.query)){TextView src=new TextView(a);src.setText("원문: "+x.source);src.setTextSize(12);row.addView(src);}
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=p/2;list.addView(row,lp);row.setClickable(true);row.setFocusable(true);row.setOnClickListener(v->guarded.accept(x.query));row.addView(VoiceSaved925.button(a,"회화 표현",x.query,x.query,x.type+" · "+x.meaning+"\n원문: "+x.source));}
  if(list.getChildCount()==0){TextView empty=new TextView(a);empty.setText("확인된 추천 표현이 없습니다. 전체 원문에서 직접 선택할 수 있습니다.");list.addView(empty);}
  AlertDialog dialog=new AlertDialog.Builder(a).setTitle("원어민 표현 · 추천 학습").setView(root).setNegativeButton("닫기",null).create();dialog.show();dialog.getWindow().setLayout(-1,Math.min(a.getResources().getDisplayMetrics().heightPixels-p*5,p*76));
 }
 static void open(Activity a,String q){try{if(valid(q))call("MoaStudyWeb769","open",new Class[]{Activity.class,String.class},a,q);}catch(Exception|LinkageError e){notice(a,"기존 모아 검색창 연결 실패");}}
 static void expression965(Activity a,String title,String source,String context,Runnable stop){
  stop.run();String query=valid(title)&&VoiceLesson957.anchor(context,title)?title:valid(source)&&VoiceLesson957.anchor(context,source)?source:"";
  if(!query.isEmpty())open(a,query);else choose(a,context,q->open(a,q));
 }
 static Button searchButton965(Activity a,String en,Runnable stop){Button b=new Button(a);b.setAllCaps(false);b.setText("원어민 표현 · 추천 및 범위 선택");StudyCenter973.style975(a,b,false);b.setOnClickListener(v->VoiceReadingPanel.chooseClip965(a,en,stop));return b;}
 static boolean valid(String q){try{return Boolean.TRUE.equals(call("MoaChunks839","valid",new Class[]{String.class},q));}catch(Exception|LinkageError e){return false;}}
 static final class Word{final Object original;final int start,end;Word(Object o)throws Exception{original=o;start=o.getClass().getField("start").getInt(o);end=o.getClass().getField("end").getInt(o);}}
 static final class Hit{final int start,end;final String query;Hit(Object o)throws Exception{start=o.getClass().getField("start").getInt(o);end=o.getClass().getField("end").getInt(o);query=(String)o.getClass().getField("query").get(o);}}
 static List<Word> words(String en){ArrayList<Word> out=new ArrayList<>();try{for(Object o:(List<?>)call("MoaPhrase857","words",new Class[]{String.class},en))out.add(new Word(o));}catch(Exception ignored){}return out;}
 static List<Hit> hits(String en){ArrayList<Hit> out=new ArrayList<>();try{for(Object o:(List<?>)call("MoaPatterns843","matches",new Class[]{String.class},en))out.add(new Hit(o));}catch(Exception ignored){}return out;}
 static String range(String en,List<Word> ws,int a,int b){try{ArrayList<Object> raw=new ArrayList<>();for(Word w:ws)raw.add(w.original);return (String)call("MoaPhrase857","query",new Class[]{String.class,List.class,int.class,int.class},en,raw,a,b);}catch(Exception e){return "";}}
 static void grammar(Activity a,String en,String ko,String patterns,Consumer<String> speak,Runnable stop){grammar(a,en,ko,patterns,new org.json.JSONArray(),speak,stop);}
 static void grammar(Activity a,String en,String ko,String patterns,org.json.JSONArray dynamic,Consumer<String> speak,Runnable stop){grammar(a,en,ko,patterns,dynamic,new org.json.JSONArray(),speak,stop);}
 static void grammar(Activity a,String en,String ko,String patterns,org.json.JSONArray dynamic,org.json.JSONArray guides,Consumer<String> speak,Runnable stop){
  if(en==null||en.isEmpty())return;
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);int pad=Math.round(14*a.getResources().getDisplayMetrics().density);root.setPadding(pad,pad,pad,pad);
  VoiceSaved925.line(a,root,"선택 음성 · "+VoiceNeural911.routeLabel959(a),12);
  LinearLayout original=VoiceDashboard959.section961(a,root,"원문 · 듣기 / 검색",false);TextView source=new TextView(a);source.setText(en);source.setTextIsSelectable(true);source.setTextSize(17);original.addView(source);
  Button play=new Button(a);VoiceReadingPanel.bindClip965(a,source,en,play,"원문 듣기",()->{},speak);original.addView(play);original.addView(searchButton965(a,en,stop));VoiceReadingPanel panel=VoiceReadingPanel.panel965(a);if(panel!=null)panel.prepareFirst975(en);
  LinearLayout guidePanel=LearningUi1005.fold(a,root,"문장 이해·질문·답변 연습",stop);
  VoiceUnified969.addGuides(a,guidePanel,guides,speak,stop);
  org.json.JSONArray questions1005=new org.json.JSONArray();
  if(guides!=null)for(int j=0;j<guides.length();j++){org.json.JSONObject g=guides.optJSONObject(j);if(g!=null&&"ASK".equals(g.optString("kind"))&&!g.optString("source").isEmpty()&&!g.optString("answer").isEmpty()){try{questions1005.put(new org.json.JSONObject().put("question",g.optString("source")).put("answer",g.optString("answer")).put("answerKo",g.optString("answerKo")));}catch(Exception ignored){}}}
  if(questions1005.length()>0)LearningUi1005.row(a,root,"이 자료로 질문·답변 연습","실제 저장된 질문을 듣고 답한 뒤 복습 기록",()->{stop.run();try{ConversationPractice997.open(a,"context:"+LivingKnowledge987.digest(en),questions1005,speak,stop);}catch(Exception e){notice(a,"연습 자료 조회 실패");}});
  LearningUi1005.row(a,root,"별도 자유 회화","원하는 생활 주제로 질문·답변과 교정",()->{stop.run();ConversationTutor1001.open(a,speak,stop);});
  LearningUi1005.row(a,root,"개념 지도·새 의미 보완","기존 의미를 재사용하거나 문맥에 맞게 추가",()->{stop.run();LivingDetail985.open(a,en,ko==null?"":ko,patterns==null?"":patterns,speak,stop);});
  org.json.JSONArray usable=dynamic;
  try{org.json.JSONObject item=new org.json.JSONObject().put("spoken",en).put("korean",ko==null?"":ko).put("lessons",dynamic);KnowledgeAuto989.harvest(a,en,item.optString("korean"),VoiceLesson957.valid(item));KnowledgeAuto989.augment(a,item);usable=VoiceLesson957.valid(item);}catch(Exception e){android.util.Log.w("MOA989","context knowledge unavailable",e);}
  ArrayList<VoiceLesson929.Lesson> lessons=VoiceLesson957.forRecording(en,usable);
  VoiceSaved925.line(a,root,"실전 회화·문법 · 원문에서 확인된 표현",18).setTextColor(0xff245645);
  VoiceSaved925.line(a,root,"원문 자체가 아니라 아래 활용법·새 예문·연습 정답을 개별 저장합니다.",13);
  for(VoiceLesson929.Lesson l:lessons){
   LearningUi1005.row(a,root,l.title,VoiceDashboard959.shortText(l.meaning,96),()->{
    stop.run();LinearLayout card=LearningUi1005.panel(a);
    VoiceSaved925.line(a,card,"실제 원문",13);VoiceSaved925.line(a,card,l.match,17);
    VoiceSaved925.lessonContent(a,card,l.title,l.meaning,l.usage,l.example,l.translation,l.question,l.answer,l.answerKo,speak);
    card.getChildAt(2).setOnClickListener(v->expression965(a,l.title,l.match,en,stop));
    LearningUi1005.row(a,card,"이 표현 직접 말하기","저장된 상황에서 영어로 답하고 자기평가·복습",()->{stop.run();LinearLayout practice=LearningUi1005.panel(a);ConversationPractice997.drill(a,practice,"lesson:"+l.id,l.question,"",l.answer,l.answerKo,speak,stop);LearningUi1005.dialog(a,"직접 말하기",practice,stop);});
    card.addView(VoiceSaved925.lessonButton(a,l));
    LearningUi1005.row(a,card,"연관 개념 지도","기본 이미지·다른 의미·결합 표현",()->KnowledgeTree993.openRelated1005(a,l.title,speak,stop));
    LearningUi1005.dialog(a,l.title,card,stop);
   });
  }
  if(dynamic.length()==0)VoiceSaved925.line(a,root,"기존 자료 · 저장된 원문에서 확인한 오프라인 보완만 표시됩니다. 상세 AI 학습이 없는 표현은 추가 보완이 필요합니다.",13);if(lessons.isEmpty())VoiceSaved925.line(a,root,"상세 표현·문법 보완 필요 · 기존 해설을 참고하세요.",15);
  Button reference=new Button(a);reference.setText("기존 문법 해설 · 참고 펼치기");root.addView(reference);
  LinearLayout old=new LinearLayout(a);old.setTag("moa.unified969.reference");old.setOrientation(1);old.setVisibility(View.GONE);root.addView(old);
  try{call("MoaGalleryLife835","grammar",new Class[]{LinearLayout.class,Activity.class,String.class},old,a,en);}catch(Exception|LinkageError e){notice(a,"기존 표현·문법 모듈 연결 실패");}
  for(int i=0;i<old.getChildCount();i++){View v=old.getChildAt(i);if(v instanceof LinearLayout)v.setVisibility(View.VISIBLE);if(v instanceof TextView&&((TextView)v).getText().toString().startsWith("표현·문법"))v.setVisibility(View.GONE);}
  for(String line:VoiceGrammar907.explain(en))VoiceSaved925.line(a,old,line,15);
  reference.setOnClickListener(v->{boolean show=old.getVisibility()!=View.VISIBLE;if(!show)stop.run();old.setVisibility(show?View.VISIBLE:View.GONE);reference.setText(show?"기존 문법 해설 접기":"기존 문법 해설 · 참고 펼치기");});
  if(patterns!=null&&!patterns.trim().isEmpty()){Button context=new Button(a);context.setText("원문 단어·문맥 뜻 참고");root.addView(context);TextView stored=VoiceSaved925.line(a,root,patterns,15);stored.setVisibility(View.GONE);context.setOnClickListener(v->stored.setVisibility(stored.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));}
  ScrollView sc=new ScrollView(a);StudyCenter973.colorTree975(a,root);sc.addView(root);AlertDialog dlg=new AlertDialog.Builder(a).setTitle("표현·문법 학습").setView(sc).setNegativeButton("닫기",null).create();dlg.setOnDismissListener(d->stop.run());dlg.show();
 }
 private static String firstLine(String text){String t=text.split("\\r?\\n",2)[0].trim();return t.length()>65?t.substring(0,65)+"…":t;}
 private static String visibleText(View v){if(v.getVisibility()!=View.VISIBLE||v instanceof Button)return "";if(v instanceof TextView)return ((TextView)v).getText().toString().trim();if(v instanceof ViewGroup){ArrayList<String> lines=new ArrayList<>();ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){String s=visibleText(g.getChildAt(i));if(!s.isEmpty())lines.add(s);}return String.join("\n",lines);}return "";}
 private static void manualChoose(Activity a,String english,java.util.function.Consumer<String> callback){
  // All original English words are selectable; the old reviewed patterns remain optional.
  final java.util.List<Word> words=words(english);
  final java.util.List<Hit> hits=hits(english);
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);
  int dp=Math.round(8*a.getResources().getDisplayMetrics().density);root.setPadding(dp*2,dp,dp*2,dp);
  TextView note=new TextView(a);note.setText("단어를 누르고 끝 단어를 누르면 1~5단어의 구절을 선택합니다. 선택한 표현만 외부 검색에 전송됩니다.");note.setTextSize(12);root.addView(note);
  LinearLayout modes=new LinearLayout(a);Button mode=new Button(a);mode.setAllCaps(false);mode.setText("추천 표현으로 전환");modes.addView(mode,new LinearLayout.LayoutParams(0,-2,1));Button reset=new Button(a);reset.setText("선택 해제");modes.addView(reset);root.addView(modes);
  LinearLayout controls=new LinearLayout(a);controls.setGravity(android.view.Gravity.CENTER_VERTICAL);
  EditText field=new EditText(a);field.setSingleLine(true);field.setTextSize(14);field.setHint("선택한 표현 / 직접 입력");field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(70)});controls.addView(field,new LinearLayout.LayoutParams(0,-2,1));Button search=new Button(a);search.setText("검색");controls.addView(search);root.addView(controls);
  TextView paragraph=new TextView(a);paragraph.setTextSize(17);paragraph.setTextColor(0xff202b24);paragraph.setLineSpacing(dp/3f,1.08f);paragraph.setPadding(0,dp,0,dp);paragraph.setHighlightColor(0x22245b46);paragraph.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());
  android.widget.ScrollView sc=new android.widget.ScrollView(a);sc.addView(paragraph);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  final AlertDialog[] owner=new AlertDialog[1];final int[] start={-1},end={-1};final boolean[] recommend={false};final Runnable[] paint={null};
  final java.util.function.Consumer<String> send=q->{try{
   if(!valid(q)){field.setError("영어 1~5단어를 입력하세요.");return;}
   callback.accept(q);
  }catch(Exception ignored){}};
  paint[0]=()->{
   android.text.SpannableString sp=new android.text.SpannableString(english);
   if(recommend[0]){
    for(Hit h:hits)sp.setSpan(new android.text.style.ClickableSpan(){
     public void onClick(View v){callback.accept(h.query);}
     public void updateDrawState(android.text.TextPaint ds){ds.setColor(0xff14694d);ds.setUnderlineText(true);ds.setFakeBoldText(true);}
    },h.start,h.end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   }else for(int i=0;i<words.size();i++){
    final int idx=i;Word w=words.get(i);
    sp.setSpan(new android.text.style.ClickableSpan(){
     public void onClick(View v){
      if(start[0]<0||end[0]!=start[0]){start[0]=end[0]=idx;}
      else{String q=range(english,words,start[0],idx);if(q.isEmpty())start[0]=end[0]=idx;else end[0]=idx;}
      field.setText(range(english,words,start[0],end[0]));paint[0].run();
     }
     public void updateDrawState(android.text.TextPaint ds){ds.setColor(0xff245b46);ds.setUnderlineText(true);}
    },w.start,w.end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
   }
   if(!recommend[0]&&start[0]>=0&&end[0]>=0){int lo=Math.min(start[0],end[0]),hi=Math.max(start[0],end[0]);sp.setSpan(new android.text.style.BackgroundColorSpan(0xffc9e5d6),words.get(lo).start,words.get(hi).end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
   paragraph.setText(sp);
  };
  mode.setOnClickListener(v->{if(owner[0]!=null)owner[0].dismiss();});
  reset.setOnClickListener(v->{start[0]=end[0]=-1;field.setText("");paint[0].run();});
  Button save=new Button(a);save.setText("＋ 선택 표현 저장");root.addView(save,3);save.setOnClickListener(v->{String q=field.getText().toString().trim();if(!valid(q)){field.setError("영어 1~5단어를 선택하세요.");return;}try{new VoiceSaved925(a).save("회화 표현",q,q,"원문 문맥:\n"+english);notice(a,"내 학습 보관함에 저장했습니다.");}catch(Exception e){notice(a,"저장 실패");}});search.setOnClickListener(v->send.accept(field.getText().toString().trim()));paint[0].run();
  owner[0]=new AlertDialog.Builder(a).setTitle("원어민 표현 · 전체 원문").setView(root).setNegativeButton("닫기",null).create();owner[0].show();owner[0].getWindow().setLayout(-1,Math.min(a.getResources().getDisplayMetrics().heightPixels-dp*6,dp*94));owner[0].getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
 }

}
