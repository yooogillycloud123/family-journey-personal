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
  VoiceReadingPanel p=VoiceUnified969.panel(a);p.resetPlayback();
  Consumer<String> speak=p::preview959;Runnable stop=()->VoiceReadingPanel.stopLesson965(a);
  LinearLayout root=LearningUi1005.panel(a);
  VoiceSaved925.line(a,root,"오늘의 영어",22);
  VoiceSaved925.line(a,root,"상황을 떠올리고, 말하고, 필요한 개념을 찾아봅니다.",14);
  LearningUi1005.row(a,root,"실전 회화","AI와 질문·답변·반응·한영 혼용 교정",()->{stop.run();ConversationTutor1001.open(a,speak,stop);});
  LearningUi1005.row(a,root,"영어 개념 지도","기본 동사 · 전치사 · 어휘의 이미지와 여러 의미",()->{stop.run();LivingKnowledge987.open(a,speak,stop);});
  LearningUi1005.row(a,root,"기본기·문법","시제·조동사·동사 변화·문장 확장",()->{
   LinearLayout sub=LearningUi1005.panel(a);
   LearningUi1005.row(a,sub,"시제·시간 이미지","같은 상황을 12가지 시간 관점으로 비교",()->openTopic(a,"시제·시간 이미지",speak,stop,0));
   LearningUi1005.row(a,sub,"조동사·화자의 태도","부탁·가능성·추론·후회",()->openTopic(a,"조동사",speak,stop,1));
   LearningUi1005.row(a,sub,"동사 변화","기본형·3인칭·과거·과거분사·진행형",()->openTopic(a,"동사 변화",speak,stop,2));
   LearningUi1005.row(a,sub,"기초 기능어·인칭","be/do/have와 의문·부정·인칭 변화",()->ConversationPractice997.morphology(a,speak,stop));
   LearningUi1005.row(a,sub,"문법 이미지·말 늘리기","관사·관계사·분사·접속사 등 문장의 연결",()->openTopic(a,"문법 이미지",speak,stop,3));
   LearningUi1005.dialog(a,"기본기·문법",sub,stop);
  });
  LearningUi1005.row(a,root,"독립 어휘·사전","전체 사전 검색·대표 어휘·전치사·단어장",()->openTopic(a,"독립 어휘",speak,stop,4));
  LearningUi1005.row(a,root,"직접 말하기·복습","상황별 훈련, 회상·오답, 저장 어휘",()->{
   LinearLayout sub=LearningUi1005.panel(a);
   LearningUi1005.row(a,sub,"오늘 복습","실제 회화 답변·부족 표현·간격 복습",()->ConversationReview1001.open(a,speak,stop));
   LearningUi1005.row(a,sub,"상황별 직접 말하기","시제·조동사·문법 응용과 기존 복습 기록",()->LivingPractice985.open(a,speak,stop));
   LearningUi1005.row(a,sub,"내 저장 어휘","영어를 떠올린 후 확인하고 복습",()->review(a,speak,stop));
   LearningUi1005.dialog(a,"체화·복습",sub,stop);
  });
  LinearLayout more=LearningUi1005.fold(a,root,"기존 외부 학습·호환 기능",stop);
  LearningUi1005.row(a,more,"기존 회화 교정","수동 입력·외부 ChatGPT 결과 가져오기",()->LivingTutor985.open(a,speak,stop));
  LearningUi1005.row(a,more,"ChatGPT 튜터 지침 복사","기존 외부 프로젝트에서 별도 이용",()->{try{android.content.ClipboardManager cb=(android.content.ClipboardManager)a.getSystemService(android.content.Context.CLIPBOARD_SERVICE);cb.setPrimaryClip(android.content.ClipData.newPlainText("MOA Living English",LivingEnglish983.TUTOR));Toast.makeText(a,"복사 완료",1).show();}catch(Exception e){Toast.makeText(a,"복사 실패",0).show();}});
  LearningUi1005.dialog(a,"Life English · 학습",root,stop);
 }
 private static void openTopic(Activity a,String title,Consumer<String> speak,Runnable stop,int type){
  stop.run();LinearLayout p=LearningUi1005.panel(a);
  if(type==0)tenses(a,p,speak,stop);else if(type==1)modals(a,p,speak,stop);else if(type==2)LivingEnglish983.verbs(a,p,speak,stop);else if(type==3)LivingEnglish983.grammar(a,p,speak,stop);else words(a,p,speak,stop);
  LearningUi1005.dialog(a,title,p,stop);
 }
 private static void words(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();
  EditText q=new EditText(a);q.setSingleLine(true);q.setHint("초등~고등·성인 일상·고급 어휘 직접 검색");root.addView(q);
  Button search=new Button(a);search.setText("기존 영어 사전에서 검색");root.addView(search);search.setOnClickListener(v->{String en=q.getText().toString().trim();if(!VoiceGalleryStudy.valid(en)){q.setError("검색할 영어 단어 또는 표현을 입력하세요.");return;}stop.run();VoiceGalleryStudy.open(a,en);});
  Button review=new Button(a);review.setText("내 저장 어휘 · 회상 복습");root.addView(review);review.setOnClickListener(v->review(a,speak,stop));
  VoiceSaved925.line(a,root,"빈출 및 개념 학습 시작 예시 · 검색 범위는 이 목록으로 제한하지 않음",15);
  for(String[] x:WORDS){
   LearningUi1005.row(a,root,x[0].toUpperCase(Locale.ROOT),x[1],()->{
    LinearLayout card=LearningUi1005.panel(a);
    KnowledgeVisual989.attach(a,card,x[0],x[1],"",x[2],"");
    LearningUi1005.clip(a,card,x[2],x[3],speak,stop);
    Button keep=LearningUi1005.action(a,card,"단어장에 추가",()->{});
    keep.setOnClickListener(v->{try{new VoiceWordShelf(a).put(x[0],x[1],true);keep.setText("단어장에 추가됨");}catch(Exception e){Toast.makeText(a,"저장 실패",0).show();}});
    LearningUi1005.row(a,card,"연관 개념·확장 의미","기본 이미지와 문맥별 의미 지도",()->KnowledgeTree993.openRelated1005(a,x[0],speak,stop));
    LearningUi1005.dialog(a,x[0].toUpperCase(Locale.ROOT),card,stop);
   });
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
  root.removeAllViews();VoiceSaved925.line(a,root,"같은 상황, 다른 시간 관점",19);
  VoiceSaved925.line(a,root,"현재 · 과거 · 미래 기준을 고르고, 사건을 보는 방식을 비교합니다.",14);
  for(int g=0;g<3;g++){final int group=g;
   LearningUi1005.row(a,root,LearningUi1005.tenseGroup(g*4),"단순 · 진행 · 완료 · 완료진행",()->{
    LinearLayout sub=LearningUi1005.panel(a);
    for(int j=0;j<4;j++){final int i=group*4+j;String[] x=TENSE[i];
     LearningUi1005.row(a,sub,x[0],x[1],()->{
      LinearLayout card=LearningUi1005.panel(a);LearningUi1005.timeline(a,card,i);
      VoiceSaved925.line(a,card,x[1],18);LearningUi1005.clip(a,card,x[3],x[4],speak,stop);
      LinearLayout detail=LearningUi1005.fold(a,card,"왜 이 시제를 쓰는지",stop);VoiceSaved925.line(a,detail,x[5],15);
      LearningUi1005.row(a,card,"직접 말해 보기","기존 상황별 말하기와 시제 복습",()->LivingPractice985.open(a,speak,stop));
      LearningUi1005.dialog(a,x[0],card,stop);
     });
    }
    LearningUi1005.dialog(a,LearningUi1005.tenseGroup(group*4)+" · 시간 관점",sub,stop);
   });
  }
  LearningUi1005.row(a,root,"12개 시간 관점 전체 비교","필요할 때만 펼쳐 보는 참고표",()->{
   LinearLayout p=LearningUi1005.panel(a);for(int i=0;i<TENSE.length;i++){String[] x=TENSE[i];LinearLayout card=VoiceDashboard959.section961(a,p,x[0],false);LearningUi1005.timeline(a,card,i);LearningUi1005.clip(a,card,x[3],x[4],speak,stop);VoiceSaved925.line(a,card,x[5],14);}
   LearningUi1005.dialog(a,"시간 관점 전체 비교",p,stop);
  });
 }
 private static void modals(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();VoiceSaved925.line(a,root,"화자가 어떤 마음으로 말하는가",19);
  String[] groups={"부탁·지시","가능성·추론","과거에 대한 판단"};int[][] ranges={{0,4},{4,6},{6,8}};
  for(int g=0;g<groups.length;g++){final int group=g;LearningUi1005.row(a,root,groups[g],group==0?"직접 요청과 완곡함의 차이":group==1?"가능성 및 근거에 따른 판단":"후회와 과거 사건의 추론",()->{
   LinearLayout sub=LearningUi1005.panel(a);
   for(int j=ranges[group][0];j<ranges[group][1];j++){final int i=j;String[] x=MODAL[i];LearningUi1005.row(a,sub,x[0],x[1],()->{
    LinearLayout card=LearningUi1005.panel(a);LearningUi1005.modalImage(a,card,i);LearningUi1005.clip(a,card,x[1],x[2],speak,stop);
    LinearLayout detail=LearningUi1005.fold(a,card,"뉘앙스와 사용 상황",stop);VoiceSaved925.line(a,detail,x[3],15);
    LearningUi1005.row(a,card,"조동사 개념 확장","can · could · will · would 등의 관련 의미",()->KnowledgeTree993.openRelated1005(a,"조동사",speak,stop));
    LearningUi1005.dialog(a,x[0],card,stop);
   });}
   LearningUi1005.dialog(a,groups[group],sub,stop);
  });}
 }
}
