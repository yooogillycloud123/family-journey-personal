package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.widget.*;import android.view.*;import java.util.*;import java.util.function.Consumer;

/** Additional independent study; contextual examples and recall, never replaces existing source cards. */
final class LivingGrammar983{
 private static final String[][] VERBS={
 {"be","was/were","been","am/is/are","being","상태·존재"},{"have","had","had","has","having","소유·경험"},{"do","did","done","does","doing","행동·처리"},{"go","went","gone","goes","going","이동·상태 변화"},{"come","came","come","comes","coming","기준 위치로 이동"},{"get","got","got/gotten","gets","getting","획득·도달·변화"},{"take","took","taken","takes","taking","취하기·이동시키기"},{"give","gave","given","gives","giving","전달"},{"make","made","made","makes","making","생성·유발"},{"eat","ate","eaten","eats","eating","먹기"},{"drink","drank","drunk","drinks","drinking","마시기"},{"feed","fed","fed","feeds","feeding","먹이기"},{"see","saw","seen","sees","seeing","눈에 들어오기·이해"},{"hear","heard","heard","hears","hearing","소리를 인지하기"},{"say","said","said","says","saying","말의 내용"},{"tell","told","told","tells","telling","상대에게 전달"},{"speak","spoke","spoken","speaks","speaking","말하기"},{"think","thought","thought","thinks","thinking","생각·판단"},{"know","knew","known","knows","knowing","알고 있는 상태"},{"feel","felt","felt","feels","feeling","느낌·상태"},{"find","found","found","finds","finding","발견"},{"leave","left","left","leaves","leaving","떠남·남겨둠"},{"bring","brought","brought","brings","bringing","기준점으로 가져옴"},{"buy","bought","bought","buys","buying","구매"},{"sell","sold","sold","sells","selling","판매"},{"pay","paid","paid","pays","paying","지불"},{"send","sent","sent","sends","sending","전송"},{"meet","met","met","meets","meeting","만남"},{"read","read /red/","read /red/","reads","reading","읽기 · 원형 /riːd/"},{"write","wrote","written","writes","writing","쓰기"},{"sleep","slept","slept","sleeps","sleeping","잠자기"},{"wake","woke","woken","wakes","waking","깨어나기"},{"run","ran","run","runs","running","달리기·운영"},{"sit","sat","sat","sits","sitting","앉기"},{"stand","stood","stood","stands","standing","서기"},{"put","put","put","puts","putting","위치·상태에 놓기"},{"cut","cut","cut","cuts","cutting","자르기"},{"let","let","let","lets","letting","허용"},{"set","set","set","sets","setting","설정·놓기"},{"keep","kept","kept","keeps","keeping","유지·지속"},{"hold","held","held","holds","holding","잡기·유지"},{"wear","wore","worn","wears","wearing","착용 상태"},{"break","broke","broken","breaks","breaking","파손·중단"},{"choose","chose","chosen","chooses","choosing","선택"},{"begin","began","begun","begins","beginning","시작"},{"forget","forgot","forgotten","forgets","forgetting","잊기"},{"remember","remembered","remembered","remembers","remembering","기억"},{"drive","drove","driven","drives","driving","운전"},{"ride","rode","ridden","rides","riding","탑승"},{"catch","caught","caught","catches","catching","잡기·타기"},{"teach","taught","taught","teaches","teaching","가르치기"},{"understand","understood","understood","understands","understanding","이해"},{"grow","grew","grown","grows","growing","성장"},{"fall","fell","fallen","falls","falling","떨어짐·상태 변화"},{"lose","lost","lost","loses","losing","상실"},{"win","won","won","wins","winning","이김"},{"swim","swam","swum","swims","swimming","수영"},{"throw","threw","thrown","throws","throwing","던지기"},{"show","showed","shown","shows","showing","보여주기"},{"hurt","hurt","hurt","hurts","hurting","아픔·손상"},{"cost","cost","cost","costs","costing","비용"},{"build","built","built","builds","building","구축"},{"lead","led","led","leads","leading","이끌기"},{"mean","meant","meant","means","meaning","의미·의도"},{"happen","happened","happened","happens","happening","사건 발생"},{"try","tried","tried","tries","trying","시도"},{"stop","stopped","stopped","stops","stopping","중지"},{"watch","watched","watched","watches","watching","관찰·시청"}};
 private static final String[][] GRAMMAR={
 {"관사 · a/the","A stroller is outside. The stroller is ours.","유모차 하나가 밖에 있어. 그 유모차는 우리 거야.","a는 처음 도입하는 하나, the는 서로 어떤 대상을 말하는지 알 수 있을 때.","어떤 유모차인지 상대가 이미 아는 상황에서 '그 유모차는 차에 있어.'라고 말해 보세요.","The stroller is in the car."},
 {"명사 · 가산/불가산","I need some water and a bottle.","물 좀 필요하고 물병 하나도 필요해.","물은 양으로, 병은 개별 물건으로 바라본다.","우유 좀 필요하고 컵 하나도 필요하다고 해 보세요.","I need some milk and a cup."},
 {"대명사 · 지칭","I bought it for her.","그걸 아이에게 사 줬어.","it과 her는 이미 대화에서 알고 있는 대상과 사람을 가리킨다.","그걸 아내에게 보여줬다고 말해 보세요.","I showed it to my wife."},
 {"형용사와 부사","She's quiet. She speaks quietly.","아이가 조용해. 조용하게 말해.","quiet는 사람의 상태, quietly는 말하는 방식.","그는 조심스러운 사람이야. 조심스럽게 운전해.","He's careful. He drives carefully."},
 {"동명사와 to부정사","I stopped talking. I stopped to talk to her.","말하는 것을 멈췄어. 아이와 이야기하려고 멈췄어.","같은 stop이라도 멈춘 행동 자체와 멈춘 목적이 다르다.","잠깐 쉬려고 멈췄다고 해 보세요.","I stopped to take a break."},
 {"전치사 뒤 -ing","I'm used to getting up early.","일찍 일어나는 게 익숙해.","여기서 to는 부정사 표지가 아니라 익숙한 대상에 연결되는 전치사.","아이를 돌보는 게 익숙하다고 말해 보세요.","I'm used to taking care of my kids."},
 {"관계대명사","That's the stroller we bought last week.","저게 지난주에 산 유모차야.","먼저 대상을 말하고 뒤에서 어떤 대상인지 정보를 덧붙인다.","저게 어제 본 차라고 해 보세요.","That's the car we saw yesterday."},
 {"관계부사","This is where we met.","여기가 우리가 만난 곳이야.","장소와 그 장소에서 벌어진 일을 연결한다.","여기가 우리가 점심 먹은 곳이라고 말해 보세요.","This is where we had lunch."},
 {"명사절 · that/what","I think she's tired. I know what you mean.","아이가 피곤한 것 같아. 네가 무슨 말인지 알아.","사건이나 의미 전체를 생각·이해의 대상으로 묶는다.","무엇을 원하는지 안다고 해 보세요.","I know what you want."},
 {"간접의문문","Do you know where she is?","아이가 어디 있는지 알아?","큰 질문 안에 하나의 정보를 넣으므로 내부는 평서문 어순.","가게가 언제 문을 여는지 아는지 물어보세요.","Do you know when the store opens?"},
 {"부사절 · when/while","I'll call you when I get home.","집에 도착하면 전화할게.","전화는 미래 행동이지만 when절은 그 행동이 이루어지는 조건 시점을 그린다.","일이 끝나면 전화하겠다고 말해 보세요.","I'll call you when I finish work."},
 {"접속사 · so/because","I stayed home because she was sick.","아이가 아파서 집에 있었어.","이미 말한 사건에 이유를 연결한다. so는 결과에 초점을 둔다.","비가 와서 집에 있었다고 말해 보세요.","I stayed home because it was raining."},
 {"수동태","The window was broken.","창문이 깨졌어.","누가 했는지보다 대상에게 일어난 일을 중심으로 이야기한다.","문이 잠겼다고 말해 보세요.","The door was locked."},
 {"조건문 · 현실 가능성","If it rains, we'll stay home.","비가 오면 집에 있을 거야.","실제로 가능한 조건과 예상 행동을 연결한다.","아이가 피곤하면 집에 갈 거라고 말해 보세요.","If she's tired, we'll go home."},
 {"가정법 · 현실과 거리","If I had more time, I'd study more.","시간이 더 있다면 공부를 더 할 텐데.","과거형이 지금 현실에서 거리를 두는 상상을 표현할 수 있다.","돈이 더 있다면 여행을 더 할 텐데.","If I had more money, I'd travel more."},
 {"과거 가정 · 후회","If I'd known, I would've called you.","알았더라면 전화했을 텐데.","이미 지난 사건을 되돌려 다른 결과를 상상한다.","알았더라면 기다렸을 텐데.","If I'd known, I would've waited."},
 {"비교 · 상대적 기준","It's cheaper than I expected.","예상보다 싸네.","실제 가격을 마음속 예상 가격과 비교한다.","생각보다 시간이 오래 걸렸다고 말해 보세요.","It took longer than I expected."},
 {"분사 · 상태와 원인","I'm bored. This is boring.","나 지루해. 이건 지루하네.","bored는 느끼는 사람의 상태, boring은 그 느낌을 일으키는 대상.","나는 신났고 여행은 신나는 일이라고 말해 보세요.","I'm excited. The trip is exciting."},
 {"가주어 · it takes","It takes me ten minutes to get there.","거기 가는 데 10분 걸려.","소요 시간부터 제시하고 무엇에 걸리는지는 뒤에서 설명한다.","준비하는 데 20분 걸려.","It takes me twenty minutes to get ready."},
 {"구동사 · out","I'll figure it out.","내가 알아낼게.","생각을 통해 답을 분명하게 찾아낸다는 관용적 표현.","우리가 해결책을 찾아낼 거라고 말해 보세요.","We'll figure it out."},
 {"조동사 완료 · 추론/후회","She must've left. I should've called.","떠난 게 틀림없어. 내가 전화했어야 했는데.","must have는 이전 사건 추론, should have는 지나간 행동에 대한 판단.","그가 잊은 게 틀림없다고 말해 보세요.","He must've forgotten."},
 {"간접화법","She said she was tired.","아이가 피곤하다고 했어.","다른 사람이 말했던 내용과 당시 관점을 전달한다.","그가 바쁘다고 말했다고 해 보세요.","He said he was busy."},
 {"강조 · do","I do understand.","정말 이해해.","상대가 이해하지 못한다고 생각할 때 긍정의 확신을 강조할 수 있다.","정말 기억한다고 강조해 보세요.","I do remember."}};
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setPadding(18,12,18,12);
  VoiceSaved925.line(a,root,"실제 상황 → 화자의 관점 → 직접 말하기. 기존 모든 문장 학습은 그대로 유지합니다.",15);
  Button verbs=new Button(a),grammar=new Button(a),tutor=new Button(a);verbs.setText("동사 변화 · 검색·회상");grammar.setText("문법의 실제 상황 · 말하기");tutor.setText("ChatGPT 회화 튜터 지침 복사");root.addView(verbs);root.addView(grammar);root.addView(tutor);
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);root.addView(body);
  verbs.setOnClickListener(v->{stop.run();verbs(a,body,speak,stop);});grammar.setOnClickListener(v->{stop.run();grammar(a,body,speak,stop);});
  tutor.setOnClickListener(v->{((android.content.ClipboardManager)a.getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("MOA Living English tutor","너는 나의 Living English 실전 영어 튜터다. 실제 상황·화자 관점·감정·이미지와 자연스러운 영어를 우선한다. 문법과 단어를 삭제하지 말고 보완한다. 표현 개수를 제한하지 않는다. 기초부터 원어민 일상·고급 어휘까지 다룬다. 한 번에 질문 하나, 답변을 기다리고 모르는 단어는 한국어로 섞어 말하게 한다. 정확한 부분은 유지하고 부족 어휘·문법·시제를 교정한 뒤 다시 말하게 하고 다른 상황으로 확장한다. 자유회화는 흐름 유지, 집중훈련은 즉시 교정. 12시제·상, 조동사, 관사, 전치사, 관계사, 구동사, 절, 불규칙 동사 등 전체 문법을 실제 상황에 연결한다. 실제 음성 확인 없이 발음 오류를 단정하지 않는다. 끝에는 실제 부족 어휘, 오류, 응용문장, 복습 대상을 기록한다."));Toast.makeText(a,"복사 완료 · ChatGPT 프로젝트 지침에 붙여넣기",1).show();});
  verbs(a,body,speak,stop);StudyCenter973.colorTree975(a,root);
  ScrollView sc=new ScrollView(a);sc.addView(root);AlertDialog d=new AlertDialog.Builder(a).setTitle("Living English · 실전 문법과 동사").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
 private static void verbs(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();VoiceSaved925.line(a,root,"빈출 동사 시작 목록 · 다른 동사는 기존 어휘 검색으로 학습. 형태를 보고 뜻을 외우기보다 상황에서 떠올리세요.",14);
  EditText q=new EditText(a);q.setSingleLine(true);q.setHint("동사 검색");root.addView(q);
  LinearLayout rows=new LinearLayout(a);rows.setOrientation(1);root.addView(rows);
  Runnable draw=()->{rows.removeAllViews();String f=q.getText().toString().trim().toLowerCase(Locale.ROOT);
   for(String[] x:VERBS)if(String.join(" ",x).toLowerCase(Locale.ROOT).contains(f)){
    LinearLayout card=VoiceDashboard959.section961(a,rows,x[0]+" · "+x[5],false);
    VoiceSaved925.line(a,card,"과거형과 과거분사를 직접 말해 보세요.",14);
    Button reveal=new Button(a);reveal.setText("동사 형태 확인");card.addView(reveal);
    LinearLayout answer=new LinearLayout(a);answer.setOrientation(1);card.addView(answer);answer.setVisibility(View.GONE);
    VoiceSaved925.line(a,answer,"원형 "+x[0]+"  ·  과거 "+x[1]+"  ·  과거분사 "+x[2]+"\n3인칭 "+x[3]+"  ·  진행 "+x[4],16);
    VoiceUnified969.clip(a,answer,x[0]+", "+x[1].replace(" /red/","")+", "+x[2].replace(" /red/",""),"형태 듣기",speak,stop);
    reveal.setOnClickListener(v->answer.setVisibility(answer.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
    Button lookup=new Button(a);lookup.setText("이 동사의 실제 표현 검색");card.addView(lookup);lookup.setOnClickListener(v->{stop.run();VoiceGalleryStudy.open(a,x[0]);});
   }StudyCenter973.colorTree975(a,rows);};
  q.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int f){}public void onTextChanged(CharSequence s,int st,int b,int c){draw.run();}public void afterTextChanged(android.text.Editable e){}});draw.run();
 }
 private static void grammar(Activity a,LinearLayout root,Consumer<String> speak,Runnable stop){
  root.removeAllViews();
  for(String[] x:GRAMMAR){
   LinearLayout card=VoiceDashboard959.section961(a,root,x[0],false);
   VoiceUnified969.clip(a,card,x[1],"실제 표현 듣기",speak,stop);VoiceSaved925.line(a,card,x[2],14);VoiceSaved925.line(a,card,x[3],16);
   VoiceSaved925.line(a,card,x[4],15);Button reveal=new Button(a);reveal.setText("내가 말한 후 예시 확인");card.addView(reveal);
   LinearLayout ans=new LinearLayout(a);ans.setOrientation(1);card.addView(ans);ans.setVisibility(View.GONE);VoiceUnified969.clip(a,ans,x[5],"응용 예시 듣기",speak,stop);reveal.setOnClickListener(v->ans.setVisibility(View.VISIBLE));
  }StudyCenter973.colorTree975(a,root);
 }
}
