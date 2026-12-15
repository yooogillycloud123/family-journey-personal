package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;
import org.json.JSONObject;

/** Additive, offline concept practice. Existing corpus, dictionary, neural playback and saved words retained. */
final class LivingEnglish977 {
 private LivingEnglish977(){}
 private static final String[][] TENSE={
 {"현재 단순","습관·사실","●──●──●","I feed her every morning.","매일 아침 아이에게 밥을 먹여.","반복하는 생활 습관을 말할 때."},
 {"현재 진행","지금의 과정","──[ NOW ]──","I'm feeding her right now.","지금 아이에게 밥을 먹이고 있어.","지금 진행 중인 장면 안을 본다."},
 {"현재 완료","지금 기준 이전 사건","●────→NOW","I've already fed her.","이미 아이에게 밥을 먹였어.","지금 다시 밥을 줄 필요가 있는지와 연결."},
 {"현재 완료진행","현재까지의 과정","══════NOW","I've been feeding her for twenty minutes.","20분째 아이에게 밥을 먹이고 있어.","시작 시점보다 지금까지의 지속에 초점."},
 {"과거 단순","과거의 사건","●────│NOW","I fed her at seven.","7시에 아이에게 밥을 먹였어.","지나간 사건을 특정 시간에 놓는다."},
 {"과거 진행","과거 장면 안","──[THEN]──│NOW","I was feeding her when you called.","네가 전화했을 때 아이에게 밥을 먹이고 있었어.","전화가 왔을 때 진행 중인 배경 장면."},
 {"과거 완료","과거 기준 이전","●──→THEN──NOW","I'd already fed her when you got home.","네가 집에 왔을 때는 이미 밥을 먹인 뒤였어.","집에 온 과거 시점보다 앞선 사건."},
 {"과거 완료진행","과거 기준까지 과정","════THEN──NOW","I'd been feeding her for ten minutes when you called.","네가 전화했을 때 10분째 밥을 먹이고 있었어.","과거 기준까지 이어진 시간에 초점."},
 {"미래 단순","예상·결정","NOW────→●","I'll feed her after we get home.","집에 도착하면 내가 밥을 먹일게.","지금 앞으로의 행동을 결정한다."},
 {"미래 진행","미래 장면 안","NOW──[THEN]──","I'll be feeding her around six.","6시쯤 아이에게 밥을 먹이고 있을 거야.","미래의 특정 장면을 미리 그린다."},
 {"미래 완료","미래 기준까지 이전","NOW──●→THEN","I'll have fed her by seven.","7시까지는 아이에게 밥을 먹여 놓을 거야.","미래 마감 시점 이전에 끝날 일."},
 {"미래 완료진행","미래 기준까지 지속","NOW═══→THEN","By seven, I'll have been feeding her for thirty minutes.","7시가 되면 30분째 아이에게 밥을 먹이고 있을 거야.","미래 기준까지 이어진 기간. 일상에서는 더 간단하게 말하기도 한다."}};
 private static final String[][] MODAL={
 {"직접 지시","Close the door.","문 닫아.","상대의 행동을 바로 요구."},
 {"일상 부탁","Can you close the door?","문 좀 닫아 줄래?","능력·가능 여부를 묻는 형태의 부탁."},
 {"조심스러운 부탁","Could you close the door?","문 좀 닫아 주시겠어요?","상대에게 선택의 여지를 주는 느낌. 억양에 따라 다름."},
 {"상대의 불편 고려","Would you mind closing the door?","문 좀 닫아 주실래요?","그 행동이 상대에게 불편한지 물으며 부탁."},
 {"가능성","She might be asleep.","아이가 자고 있을지도 몰라.","확실하지 않은 가능성."},
 {"근거 있는 추론","She must be asleep.","아이가 자고 있나 봐. 틀림없겠어.","관찰한 근거로 강하게 추론."},
 {"과거 후회","I should've checked first.","내가 먼저 확인했어야 했는데.","과거 행동을 지금 돌아보며 판단."},
 {"과거 추론","She must have fallen asleep.","아이가 잠든 게 틀림없겠어.","이전 사건을 근거로 추론."}};
 private static final String[][] WORDS={
 {"get","도달·획득·변화","I get it. / I'm getting tired.","이해했어. / 피곤해지고 있어."},
 {"take","취하거나 이동·사용","I'll take her home. / Take your time.","내가 아이를 집에 데려갈게. / 천천히 해."},
 {"make","무언가 만들어 내거나 상태를 유발","That made me laugh.","그게 날 웃게 했어."},
 {"have","소유뿐 아니라 경험·상태","We're having lunch.","우리 점심 먹는 중이야."},
 {"go","이동 및 상태 변화","Something went wrong.","뭔가 잘못됐어."},
 {"keep","상태·행동을 지속","Keep going.","계속해."},
 {"put","위치나 상태에 놓기","Let's put her to bed.","아이를 재우자."},
 {"pick up","집어 올리거나 데리러 가기","I'll pick her up at five.","5시에 아이를 데리러 갈게."},
 {"figure out","생각해 답을 찾아내기","I'll figure it out.","내가 어떻게든 알아낼게."},
 {"end up","결국 어떤 결과에 이르기","We ended up staying home.","결국 집에 있었어."},
 {"overwhelmed","감당하기 벅찬 상태","I'm a little overwhelmed.","좀 벅차네."},
 {"reluctant","마음이 선뜻 움직이지 않음","I'm reluctant to change it.","그걸 바꾸기가 좀 꺼려져."},
 {"in","공간·범위 안","She's in the room. / We're in trouble.","아이는 방에 있어. / 우리 곤란해졌어."},
 {"on","접촉·지지 등","It's on the table. / I'm on duty.","탁자 위에 있어. / 근무 중이야."},
 {"at","지점·장소에 초점","I'm at work. / We're at risk.","직장에 있어. / 위험에 처해 있어."},
 {"through","통과·경험을 거침","We'll get through this.","우리 이걸 잘 헤쳐 나갈 거야."}};
 static void open(Activity a){
  VoiceReadingPanel p=VoiceUnified969.panel(a);
  p.resetPlayback();Consumer<String> speak=p::preview959;Runnable stop=()->VoiceReadingPanel.stopLesson965(a);
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setPadding(18,12,18,12);
  VoiceSaved925.line(a,root,"상황 → 관점과 이미지 → 자연스러운 표현 → 문법 → 직접 말하기",17);
  VoiceSaved925.line(a,root,"기존 문장 속 어휘는 그대로 유지합니다. 아래는 추가 독립 학습의 시작 예시이며 전체 어휘·문법 목록이 아닙니다.",14);
  Button vocab=new Button(a),tense=new Button(a),modal=new Button(a);
  vocab.setText("독립 어휘 · 전치사");tense.setText("시제 · 시간 이미지");modal.setText("조동사 · 화자의 느낌");
  root.addView(vocab);root.addView(tense);root.addView(modal);
  Button verbs=new Button(a),grammar=new Button(a),tutor=new Button(a);
  verbs.setText("동사 변화 · 실제 상황 활용");grammar.setText("문법 이미지 · 실제 뉘앙스");tutor.setText("ChatGPT 음성 튜터 지침 복사");
  root.addView(verbs);root.addView(grammar);root.addView(tutor);
  Button knowledge=new Button(a);knowledge.setText("영어 지식 저장소 · 핵심 이미지와 의미");root.addView(knowledge);knowledge.setOnClickListener(v->{stop.run();LivingKnowledge987.open(a,speak,stop);});
  Button coach=new Button(a);coach.setText("실전 회화 튜터 · 한영 혼용 · 교정 · 복습");root.addView(coach);coach.setOnClickListener(v->{stop.run();LivingTutor985.open(a,speak,stop);});
  Button drill=new Button(a);drill.setText("시제·조동사·문법 직접 말하기 훈련");root.addView(drill);drill.setOnClickListener(v->{stop.run();LivingPractice985.open(a,speak,stop);});
  tutor.setOnClickListener(v->{try{android.content.ClipboardManager cb=(android.content.ClipboardManager)a.getSystemService(android.content.Context.CLIPBOARD_SERVICE);cb.setPrimaryClip(android.content.ClipData.newPlainText("MOA Living English V3",LivingEnglish983.TUTOR));Toast.makeText(a,"복사 완료 · ChatGPT 프로젝트 지침에 붙여넣기",1).show();}catch(Exception e){Toast.makeText(a,"복사 실패",0).show();}});
  LinearLayout section=new LinearLayout(a);section.setOrientation(1);root.addView(section);
  vocab.setOnClickListener(v->{stop.run();words(a,section,speak,stop);});
  tense.setOnClickListener(v->{stop.run();tenses(a,section,speak,stop);});
  modal.setOnClickListener(v->{stop.run();modals(a,section,speak,stop);});
  verbs.setOnClickListener(v->{stop.run();LivingEnglish983.verbs(a,section,speak,stop);});
  grammar.setOnClickListener(v->{stop.run();LivingEnglish983.grammar(a,section,speak,stop);});
  words(a,section,speak,stop);StudyCenter973.colorTree975(a,root);
  ScrollView sc=new ScrollView(a);sc.addView(root);
  AlertDialog d=new AlertDialog.Builder(a).setTitle("MOA Living English · 개념 학습").setView(sc).setPositiveButton("닫기",null).create();
  d.setOnDismissListener(x->stop.run());d.show();
 }
 private static void words(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();
  EditText q=new EditText(a);q.setSingleLine(true);q.setHint("초등~고등·성인 일상·고급 어휘 직접 검색");root.addView(q);
  Button search=new Button(a);search.setText("기존 영어 사전에서 검색");root.addView(search);search.setOnClickListener(v->{String en=q.getText().toString().trim();if(!VoiceGalleryStudy.valid(en)){q.setError("검색할 영어 단어 또는 표현을 입력하세요.");return;}stop.run();VoiceGalleryStudy.open(a,en);});
  Button review=new Button(a);review.setText("내 저장 어휘 · 회상 복습");root.addView(review);review.setOnClickListener(v->review(a,speak,stop));
  VoiceSaved925.line(a,root,"빈출 및 개념 학습 시작 예시 · 검색 범위는 이 목록으로 제한하지 않음",15);
  for(String[] x:WORDS){
   LinearLayout card=VoiceDashboard959.section961(a,root,x[0],false);
   VoiceSaved925.line(a,card,x[1],15);VoiceUnified969.clip(a,card,x[2],"예문 듣기",speak,stop);VoiceSaved925.line(a,card,x[3],14);
   Button keep=new Button(a);keep.setText("단어장에 추가");card.addView(keep);keep.setOnClickListener(v->{try{new VoiceWordShelf(a).put(x[0],x[1],true);keep.setText("단어장에 추가됨");}catch(Exception e){Toast.makeText(a,"저장 실패",0).show();}});
  }
  StudyCenter973.colorTree975(a,root);
 }
 private static void review(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);
  try{ArrayList<JSONObject> words=new VoiceWordShelf(a).list();if(words.isEmpty())VoiceSaved925.line(a,root,"아직 저장 어휘가 없습니다.",15);
   for(JSONObject x:words){String word=x.optString("word"),ko=x.optString("ko");LinearLayout c=VoiceDashboard959.section961(a,root,"상황과 의미를 보고 영어로 말하기",false);VoiceSaved925.line(a,c,ko.isEmpty()?"저장한 단어의 의미를 회상해 보세요.":ko,15);
    LinearLayout answer=new LinearLayout(a);answer.setOrientation(1);VoiceUnified969.clip(a,answer,word,"정답 듣기",speak,stop);answer.setVisibility(View.GONE);c.addView(answer);
    Button show=new Button(a);show.setText("정답 보기");c.addView(show);show.setOnClickListener(v->answer.setVisibility(View.VISIBLE));
    for(boolean known:new boolean[]{true,false}){Button b=new Button(a);b.setText(known?"스스로 말했어요":"다시 복습");c.addView(b);b.setOnClickListener(v->{try{new VoiceWordShelf(a).review(word,known);c.setVisibility(View.GONE);}catch(Exception e){Toast.makeText(a,"복습 기록 실패",0).show();}});}
   }
  }catch(Exception e){VoiceSaved925.line(a,root,"저장 어휘 읽기 실패",15);}
  ScrollView sc=new ScrollView(a);sc.addView(root);StudyCenter973.colorTree975(a,root);AlertDialog d=new AlertDialog.Builder(a).setTitle("독립 어휘 복습").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
 private static void tenses(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();VoiceSaved925.line(a,root,"같은 육아 상황에서 사건을 어느 시점·관점으로 바라보는지 비교하세요. ● 사건 / ═ 지속 / NOW 현재 / THEN 다른 기준 시점",15);
  for(String[] x:TENSE){LinearLayout c=VoiceDashboard959.section961(a,root,x[0]+" · "+x[1],false);TextView timeline=VoiceSaved925.line(a,c,x[2],23);timeline.setTypeface(android.graphics.Typeface.MONOSPACE);VoiceSaved925.line(a,c,x[5],15);VoiceUnified969.clip(a,c,x[3],"실제 문장 듣기",speak,stop);VoiceSaved925.line(a,c,x[4],14);}
  StudyCenter973.colorTree975(a,root);
 }
 private static void modals(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();VoiceSaved925.line(a,root,"부탁의 거리감, 가능성, 의무, 추론, 후회를 비교합니다. 문맥·억양에 따라 느낌이 달라질 수 있습니다.",15);
  for(String[] x:MODAL){LinearLayout c=VoiceDashboard959.section961(a,root,x[0],false);VoiceSaved925.line(a,c,x[3],15);VoiceUnified969.clip(a,c,x[1],"표현 듣기",speak,stop);VoiceSaved925.line(a,c,x[2],14);}
  StudyCenter973.colorTree975(a,root);
 }
}
