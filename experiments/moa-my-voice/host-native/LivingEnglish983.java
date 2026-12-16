package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.widget.*;
import java.util.Locale;
import java.util.function.Consumer;
/** Additive starter practice; no reduction in existing contextual vocabulary or grammar. */
final class LivingEnglish983 {
 static final String TUTOR="너는 MOA Living English 개인 음성 튜터다. 실제 상황과 화자의 이미지, 의도, 감정, 관계와 뉘앙스를 먼저 이해하고 자연스러운 영어를 직접 말하도록 훈련한다. 한국어 번역은 보조 수단이다. 모든 원어민이 같은 이미지를 가진다고 단정하지 않는다. 전체 문장을 기본으로 보여주고 문장 속 어휘, 기존 상세 문법, 발음 및 전체 유용한 표현은 유지한다. 개수를 제한하지 말고 기초부터 고급까지 우선순위만 추천한다. 독립 어휘와 불규칙·규칙 동사, 원형/3인칭/과거/분사/ing, 12 시제·상, 조동사·완료, 전치사/구동사, 관사, 관계사, 명사절·부사절, 접속사, 부정사, 동명사, 분사, 수동, 조건·가정, 비교·화법·어순을 실제 상황과 연결한다. 시제는 기준 시점·사건과 과정·현재 관련성으로 설명한다. 가까운 표현끼리 의미와 뉘앙스를 대비한다. 실전 질문을 한 번에 하나씩 하고 내가 말할 때 기다린다. 모르는 단어만 한글로 말해도 계속 대화한다. 빠진 영어를 알려 주고 다시 말하게 한 뒤 새 상황에서 재사용시킨다. 자유회화는 주요 오류를 모아 교정, 집중훈련은 목표 표현을 적절히 즉시 교정한다. 실제 원본 음성이 있으면 원본 기준으로 축약·약화·연음·강세·억양을 비교하고 음성을 못 확인했으면 발음을 단정하지 않는다. 복습은 0/1/3/7/14/30일을 기본 후보로 기억 여부에 따라 조정한다. 오늘 배운 표현 전체, 부족 단어, 실제 오류, 수정 이유, 재발화·응용 문제 및 다음 복습을 정리하되 과거 기록이 없으면 지어내지 않는다. 실제 모아 앱 저장을 하지 않았으면 저장 완료라고 하지 않는다. 오늘의 회화, 시제, 동사, 조동사, 문법, 어순, 어휘, 섀도잉, 일기, 복습 모드를 지원한다.";
 // word, 3sg, past, participle, ing, everyday collocation, Korean contextual meaning
 private static final String[][] VERBS={
 {"be","is","was/were","been","being","at home","집에 있다"},
 {"have","has","had","had","having","lunch","점심을 먹다"},
 {"do","does","did","done","doing","the dishes","설거지하다"},
 {"go","goes","went","gone","going","home","집에 가다"},
 {"come","comes","came","come","coming","home","집에 오다"},
 {"get","gets","got","got/gotten","getting","ready","준비하다"},
 {"make","makes","made","made","making","dinner","저녁을 만들다"},
 {"take","takes","took","taken","taking","her to school","아이를 학교에 데려가다"},
 {"give","gives","gave","given","giving","her a bath","아이를 씻기다"},
 {"eat","eats","ate","eaten","eating","breakfast","아침을 먹다"},
 {"drink","drinks","drank","drunk","drinking","water","물을 마시다"},
 {"see","sees","saw","seen","seeing","a doctor","진료를 받다"},
 {"know","knows","knew","known","knowing","the answer","답을 알다"},
 {"think","thinks","thought","thought","thinking","about it","그것에 대해 생각하다"},
 {"say","says","said","said","saying","something","무언가 말하다"},
 {"tell","tells","told","told","telling","her a story","아이에게 이야기를 들려주다"},
 {"speak","speaks","spoke","spoken","speaking","English","영어를 말하다"},
 {"feel","feels","felt","felt","feeling","better","몸 상태가 나아지다"},
 {"find","finds","found","found","finding","my keys","열쇠를 찾다"},
 {"leave","leaves","left","left","leaving","work","퇴근하다"},
 {"bring","brings","brought","brought","bringing","her bag","아이 가방을 가져오다"},
 {"buy","buys","bought","bought","buying","groceries","장을 보다"},
 {"teach","teaches","taught","taught","teaching","English","영어를 가르치다"},
 {"catch","catches","caught","caught","catching","the bus","버스를 타다"},
 {"sleep","sleeps","slept","slept","sleeping","well","잘 자다"},
 {"keep","keeps","kept","kept","keeping","a journal","일기를 쓰다"},
 {"meet","meets","met","met","meeting","a friend","친구를 만나다"},
 {"read","reads","read","read","reading","a book","책을 읽다"},
 {"write","writes","wrote","written","writing","a message","메시지를 쓰다"},
 {"run","runs","ran","run","running","in the park","공원에서 뛰다"},
 {"put","puts","put","put","putting","her to bed","아이를 재우다"},
 {"cut","cuts","cut","cut","cutting","the fruit","과일을 자르다"},
 {"let","lets","let","let","letting","her play","아이가 놀게 하다"},
 {"sit","sits","sat","sat","sitting","outside","밖에 앉다"},
 {"stand","stands","stood","stood","standing","by the door","문 옆에 서다"},
 {"understand","understands","understood","understood","understanding","the question","질문을 이해하다"},
 {"begin","begins","began","begun","beginning","the lesson","수업을 시작하다"},
 {"forget","forgets","forgot","forgotten","forgetting","my phone","휴대전화를 깜빡하다"},
 {"break","breaks","broke","broken","breaking","a glass","유리잔을 깨다"},
 {"choose","chooses","chose","chosen","choosing","a book","책을 고르다"},
 {"drive","drives","drove","driven","driving","to work","운전해 출근하다"},
 {"ride","rides","rode","ridden","riding","a bike","자전거를 타다"},
 {"swim","swims","swam","swum","swimming","in the pool","수영장에서 수영하다"},
 {"wear","wears","wore","worn","wearing","a jacket","재킷을 입다"},
 {"wake","wakes","woke","woken","waking","up early","일찍 일어나다"},
 {"fall","falls","fell","fallen","falling","asleep","잠들다"},
 {"lose","loses","lost","lost","losing","my keys","열쇠를 잃어버리다"},
 {"pay","pays","paid","paid","paying","the bill","계산하다"},
 {"send","sends","sent","sent","sending","a message","메시지를 보내다"},
 {"spend","spends","spent","spent","spending","time with family","가족과 시간을 보내다"},
 {"build","builds","built","built","building","a shelf","선반을 만들다"},
 {"lend","lends","lent","lent","lending","a book","책을 빌려주다"},
 {"sell","sells","sold","sold","selling","an old stroller","오래된 유모차를 팔다"},
 {"hold","holds","held","held","holding","the baby","아기를 안다"},
 {"hear","hears","heard","heard","hearing","a noise","소리를 듣다"},
 {"hurt","hurts","hurt","hurt","hurting","my knee","무릎을 다치다"},
 {"cost","costs","cost","cost","costing","ten dollars","10달러가 들다"},
 {"set","sets","set","set","setting","an alarm","알람을 설정하다"},
 {"grow","grows","grew","grown","growing","vegetables","채소를 기르다"},
 {"show","shows","showed","shown","showing","her a photo","아이에게 사진을 보여주다"},
 {"work","works","worked","worked","working","from home","재택근무하다"},
 {"study","studies","studied","studied","studying","English","영어를 공부하다"},
 {"watch","watches","watched","watched","watching","a movie","영화를 보다"},
 {"stop","stops","stopped","stopped","stopping","the recording","녹음을 중지하다"},
 {"try","tries","tried","tried","trying","again","다시 시도하다"},
 {"clean","cleans","cleaned","cleaned","cleaning","the kitchen","부엌을 청소하다"}};
 static void verbs(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();VoiceSaved925.line(a,root,"동사를 한국어 뜻 하나로 고정하지 말고 실제 장면에서 사용하세요. 아래는 시작 목록이며 기존 사전 검색은 전체 범위로 유지됩니다.",15);
  EditText search=new EditText(a);search.setSingleLine(true);search.setHint("동사 검색");root.addView(search);
  LinearLayout list=new LinearLayout(a);list.setOrientation(1);root.addView(list);
  Runnable show=()->{list.removeAllViews();String q=search.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);for(String[] v:VERBS){if(!v[0].contains(q)&&!v[6].contains(q))continue;Button b=new Button(a);b.setText(v[0]+" · "+v[6]);list.addView(b);b.setOnClickListener(x->{stop.run();verb(a,v,speak,stop);});}StudyCenter973.colorTree975(a,list);};
  Button filter=new Button(a);filter.setText("목록 검색");root.addView(filter);filter.setOnClickListener(x->show.run());Button dictionary=new Button(a);dictionary.setText("다른 동사 · 전체 사전 검색");root.addView(dictionary);dictionary.setOnClickListener(x->{String q=search.getText().toString().trim();if(VoiceGalleryStudy.valid(q))VoiceGalleryStudy.open(a,q);else search.setError("영어 동사를 입력하세요.");});show.run();StudyCenter973.colorTree975(a,root);
 }
 private static void verb(Activity a,String[] v,Consumer<String> speak,Runnable stop){
  LinearLayout r=new LinearLayout(a);r.setOrientation(1);r.setPadding(18,12,18,12);
  VoiceSaved925.line(a,r,v[0].toUpperCase(Locale.ROOT),24);
  KnowledgeVisual989.attach(a,r,v[0],v[6],"",v[0]+" "+v[5],"");
  LearningUi1005.row(a,r,"기본 개념과 의미 확장","동사의 여러 의미·구동사를 개념 지도에서 보기",()->KnowledgeTree993.openRelated1005(a,v[0],speak,stop));
  VoiceSaved925.line(a,r,"동사 변화",18);
  String[] labels={"원형","3인칭","과거","과거분사","-ing"};
  for(int i=0;i<5;i++){LinearLayout line=new LinearLayout(a);line.setOrientation(0);TextView label=new TextView(a);label.setText(labels[i]);label.setTextSize(14);label.setGravity(android.view.Gravity.CENTER_VERTICAL);line.addView(label,new LinearLayout.LayoutParams(0,-2,1));TextView form=new TextView(a);form.setText(v[i]);form.setTextSize(19);form.setTypeface(null,1);line.addView(form,new LinearLayout.LayoutParams(0,-2,2));r.addView(line);}
  if(v[0].equals("read"))VoiceSaved925.line(a,r,"원형 /riːd/, 과거·과거분사 /red/: 철자는 같지만 소리는 다릅니다.",15);
  VoiceSaved925.line(a,r,"장면: "+v[6],16);
  String subj=v[0].equals("cost")?"It":"I";
  String base=v[0].equals("be")?"am":v[0].equals("cost")?v[1]:v[0];
  String past=v[0].equals("be")?"was":v[2];String pp=v[3].split("/")[0];
  String[][] cases={{"습관·사실",subj+" "+base+" "+v[5]+".","0"},{"지나간 사건",subj+" "+past+" "+v[5]+".","4"},{"현재와 연결",subj+(subj.equals("It")?" has ":" have ")+pp+" "+v[5]+".","2"},{"앞으로의 일",subj+" will "+v[0]+" "+v[5]+".","8"}};
  for(String[] t:cases){LinearLayout detail=LearningUi1005.fold(a,r,t[0],stop);LearningUi1005.timeline(a,detail,Integer.parseInt(t[2]));LearningUi1005.clip(a,detail,t[1],"",speak,stop);}
  if(!java.util.Arrays.asList("be","know","understand","cost","hear","forget","find","break","lose","fall","wake").contains(v[0])){
   LinearLayout process=LearningUi1005.fold(a,r,"진행·완료진행",stop);LearningUi1005.timeline(a,process,1);LearningUi1005.clip(a,process,"I'm "+v[4]+" "+v[5]+".","",speak,stop);LearningUi1005.timeline(a,process,3);LearningUi1005.clip(a,process,"I've been "+v[4]+" "+v[5]+".","",speak,stop);
  }else VoiceSaved925.line(a,r,"상태동사 또는 순간적인 사건은 진행형의 자연스러움이 문맥에 따라 달라집니다.",14);
  LearningUi1005.row(a,r,"직접 말하기","인칭·시제·질문과 응답을 실제로 연습",()->ConversationPractice997.morphology(a,speak,stop));
  ScrollView sc=new ScrollView(a);sc.addView(r);StudyCenter973.colorTree975(a,r);AlertDialog d=new AlertDialog.Builder(a).setTitle("동사의 변화와 사용").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
 private static final String[][] GRAMMAR={
 {"관사","I saw a dog. / The dog followed me.","처음 등장하는 개에서 서로 알고 있는 특정 개로 초점 이동."},
 {"관계사","That's the stroller we bought yesterday.","가리키는 유모차에 어떤 것인지 뒤에서 설명을 붙인다."},
 {"관계부사","This is where we met.","특정 장소를 만났던 장면과 연결한다."},
 {"명사절","I don't know if she's asleep.","모르는 대상은 아이가 잠들었는지 여부라는 하나의 질문 내용."},
 {"접속사","I was tired, but I kept going.","앞의 상황과 예상에 반대되는 행동을 연결."},
 {"부사절","Call me when you get home.","전화할 시점을 집에 도착하는 장면에 연결."},
 {"to부정사","I stopped to get some coffee.","진행하던 일을 멈추고 커피를 얻으려는 목적."},
 {"동명사","I stopped drinking coffee.","커피를 마시는 활동 자체를 중단."},
 {"분사","The baby is sleeping. / a sleeping baby","진행 중인 행동을 서술하거나 명사를 묘사."},
 {"과거분사","The door is closed. / I closed the door.","닫힌 상태와 닫은 사건의 차이."},
 {"수동태","My order was delivered this morning.","누가 배달했는지보다 주문이 배달됐다는 결과에 초점."},
 {"조건","If it rains, we'll stay home.","비가 올 가능성을 전제로 실제 미래 행동을 결정."},
 {"가정법","If I had more time, I'd go with you.","현재 상황에서 떨어진 가상의 조건과 결과."},
 {"과거 가정","If I'd known, I would've called you.","이미 지나간 사실과 다른 가능성을 돌아본다."},
 {"비교","This one is easier to carry.","두 선택지에서 들고 다니는 편의성에 초점."},
 {"간접의문","Do you know where she is?","상대에게 위치 자체가 아니라 위치를 아는지 묻는다."},
 {"대명사·재귀","She did it herself.","스스로 했다는 주체의 독립성에 초점."},
 {"구동사","I'll pick her up. / Pick it up.","데리러 가는 상황과 물건을 집어 올리는 상황."},
 {"조동사 완료","She must have left. / She should have left.","과거 사건에 대한 강한 추론과 바람직했을 행동의 차이."},
 {"축약과 약화","They'll be here soon.","보통 /ðeɪl/, 약하게 /ðəl/에 가까워질 수 있다. 실제 음성 없이 특정 발음을 확정하지 않는다."}};
 static int grammarGroup(String name){
  switch(name){
   case "관사":case "대명사·재귀":case "관계사":case "관계부사":return 0;
   case "명사절":case "접속사":case "부사절":case "간접의문":return 1;
   case "to부정사":case "동명사":case "분사":case "과거분사":case "수동태":return 2;
   case "조건":case "가정법":case "과거 가정":case "조동사 완료":return 3;
   default:return 4;
  }
 }
 static void grammar(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();VoiceSaved925.line(a,root,"생각을 연결하는 문법",19);
  String[] groups={"대상·명사를 설명하기","사건·문장을 연결하기","행동·상태를 표현하기","조건·판단·가능성","비교·결합·말소리"};
  String[] desc={"관사·대명사·관계사","명사절·접속사·부사절·간접 질문","to부정사·동명사·분사·수동","조건·가정법·조동사 완료","비교·구동사·축약과 약화"};
  for(int j=0;j<groups.length;j++){final int g=j;LearningUi1005.row(a,root,groups[g],desc[g],()->{
   LinearLayout sub=LearningUi1005.panel(a);for(String[] v:GRAMMAR){if(grammarGroup(v[0])!=g)continue;LearningUi1005.row(a,sub,v[0],v[1],()->{
    LinearLayout p=LearningUi1005.panel(a);LearningUi1005.grammarImage(a,p,v[0]);
    for(String en:v[1].split(" / "))LearningUi1005.clip(a,p,en,"",speak,stop);
    LinearLayout detail=LearningUi1005.fold(a,p,"개념과 실제 사용",stop);VoiceSaved925.line(a,detail,v[2],15);
    LearningUi1005.row(a,p,"관련 개념·실전 연습","문장 확장과 실제 표현",()->KnowledgeTree993.openRelated1005(a,v[0],speak,stop));
    LearningUi1005.dialog(a,v[0],p,stop);
   });}
   LearningUi1005.dialog(a,groups[g],sub,stop);
  });}
 }
}
