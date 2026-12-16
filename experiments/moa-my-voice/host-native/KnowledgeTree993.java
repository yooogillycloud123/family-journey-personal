package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.database.Cursor;import android.widget.*;import java.util.*;import java.util.function.Consumer;import org.json.*;

/** Presentation hierarchy over existing stable sense IDs. No database reset or automatic approval.
 * Curated conceptual roots are learning aids, not claims that all meanings derive from one image.
 */
final class KnowledgeTree993 {
 static final String VERB="기본 동사",PARTICLE="전치사·입자",GRAMMAR="문장·문법",OTHER="기타 어휘·표현";
 static final class Core{
  final String key,category,concept,usage,example,ko,diagram;
  Core(String k,String c,String m,String u,String e,String t,String d){key=k;category=c;concept=m;usage=u;example=e;ko=t;diagram=d;}
 }
 static final Map<String,Core> CORE=new LinkedHashMap<>();
 static void add(String k,String c,String m,String u,String e,String t,String d){CORE.put(k,new Core(k,c,m,u,e,t,d));}
 static{
  add("turn",VERB,"방향·상태의 전환","turn left는 방향, turn red는 색, turn five는 나이의 변화. turn on/off는 작동 상태, turn up/down은 세기 변화 등. 관용적 용법은 문맥에서 별도로 익힌다.","The leaves are turning red.","잎이 빨갛게 변하고 있어.","direction");
  add("get",VERB,"획득·도달·상태 변화","get + 명사(획득), get + 장소(도달), get + 형용사(변화), get it(이해), get + 사람 + to동사(행동을 이끌어 냄). get–got–got/gotten–getting. 단일 이미지로 모든 뜻을 설명하지 않는다.","I'm getting tired.","점점 피곤해져.","change");
  add("have",VERB,"소유·관계·경험","have a car(소유), have lunch(식사), have a problem(상태), have + 과거분사(완료)는 별도의 보조동사 기능.","I have a question.","질문이 있어.","meaning_map");
  add("take",VERB,"대상을 취하여 이동·처리","take the keys(가져가기), take a break(휴식), take time(시간이 걸림), take care of(돌봄). 결합별 실제 패턴을 익힌다.","Take your umbrella.","우산 가져가.","transfer");
  add("give",VERB,"대상·정보의 전달","give someone something / give something to someone. give up처럼 관용화된 표현은 별도 의미.","Give me a minute.","잠깐만 기다려 줘.","transfer");
  add("make",VERB,"결과를 만들어 냄","make dinner(만들다), make me happy(상태 유발), make him wait(행동 유발).","That made me smile.","그것 때문에 웃음이 났어.","cause");
  add("do",VERB,"행동·과업 수행","do homework(과업), do well(수행). 의문문·부정문의 do는 보조동사 역할.","What are you doing?","뭐 하고 있어?","meaning_map");
  add("be",VERB,"존재·상태·정체성","am/is/are, was/were, been, being. be + -ing는 진행, be + p.p.는 수동 또는 결과 상태가 될 수 있다.","I'm ready.","준비됐어.","meaning_map");
  add("go",VERB,"기준점에서 이동·진행","go home(이동), go wrong(상태 변화), go on(계속).","Let's go home.","집에 가자.","arrive");
  add("come",VERB,"기준점을 향한 이동","come here(화자 쪽), come back(돌아오다), come true(실현).","Come here for a second.","잠깐 이리 와.","arrive");
  add("put",VERB,"대상을 특정 위치·상태에 놓음","put + 대상 + 위치가 기본. put on, put off 등은 별도 결합으로 익힌다.","Put it on the table.","탁자 위에 놓아.","contact");
  add("keep",VERB,"상태·행동의 유지","keep the door closed, keep going, keep it. 유지 대상과 형태를 구분한다.","Keep going.","계속해.","duration");
  add("let",VERB,"허용·방해하지 않음","let + 사람 + 동사원형. let go는 놓아주다, let's는 함께 하자는 제안.","Let me try.","내가 해 볼게.","meaning_map");
  add("bring",VERB,"대상을 기준점으로 가져옴","bring과 take의 방향 관점 비교. bring up은 화제를 꺼내거나 키우는 별도 의미.","Bring it here.","이리 가져와.","transfer");
  add("hold",VERB,"잡거나 상태를 유지","hold my hand, hold the door open, hold on.","Hold my hand.","내 손 잡아.","duration");
  add("run",VERB,"움직임·작동의 진행","run fast, run a business, run out of. 구동사별 의미는 따로 확인.","We're running late.","우리 늦고 있어.","duration");
  add("look",VERB,"시선을 향하게 함","look at, look for, look after, look up. 시선·탐색·돌봄의 실제 패턴 구분.","Look at this.","이거 봐.","direction");
  add("see",VERB,"보거나 인지함","see a person, see what you mean, see a doctor. 문맥별로 구분.","I see what you mean.","무슨 말인지 알겠어.","thought");
  add("know",VERB,"정보·사실을 알고 있는 상태","know someone, know that, know how to. 알게 되는 과정과 구분.","I don't know yet.","아직 모르겠어.","thought");
  add("think",VERB,"생각·판단","think about, think of, think that. 의견과 사고 과정 구분.","I think so.","그런 것 같아.","thought");
  add("feel",VERB,"감각·감정의 경험","feel tired, feel like -ing, feel the fabric.","I feel better now.","이제 좀 괜찮아.","change");
  add("say",VERB,"말의 내용 전달","say something / say something to someone. tell은 상대를 직접 목적어로 쓰는 경우가 많다.","What did she say?","그녀가 뭐라고 했어?","speech");
  add("tell",VERB,"상대에게 말·정보 전달","tell me, tell a story, tell someone to do something.","Tell me what happened.","무슨 일인지 말해 줘.","speech");
  add("want",VERB,"바람·욕구","want a noun / want to do / want someone to do.","I want to go home.","집에 가고 싶어.","meaning_map");
  add("need",VERB,"필요","need something / need to do. 문맥에 따라 필요와 의무의 강도가 달라진다.","I need some help.","도움이 좀 필요해.","meaning_map");
  add("use",VERB,"대상·수단의 활용","use something to do something. used to와 be used to는 별도 문법.","Can I use your phone?","네 폰 좀 써도 돼?","meaning_map");
  add("in",PARTICLE,"경계 안·범위 안","in a box, in June, in trouble. 공간·시간·추상 범위로 확장.","The keys are in the bag.","열쇠는 가방 안에 있어.","inside");
  add("on",PARTICLE,"접촉·기반·작동","on the table, on Monday, on duty, turn on. 구동사의 입자 on과 전치사 on의 역할은 구분.","It's on the table.","탁자 위에 있어.","contact");
  add("off",PARTICLE,"분리·이탈·중단","take off, get off, turn off. 모든 관용 표현에 한 가지 뜻을 강제하지 않는다.","Take your shoes off.","신발 벗어.","on_off");
  add("out",PARTICLE,"경계 밖·드러남","go out, find out, run out. 공간에서 추상적 용법으로 확장.","Let's go out.","밖에 나가자.","inside_out");
  add("up",PARTICLE,"위쪽·증가·완료 등","stand up, turn up, use up. 문맥에 따라 다른 의미.","Turn it up a little.","조금 더 크게 해 줘.","low_high");
  add("down",PARTICLE,"아래쪽·감소 등","sit down, slow down, turn down. 거절 의미는 관용적 결합.","Slow down.","속도 좀 줄여.","high_low");
  add("to",PARTICLE,"목표 지점·방향","go to school, give it to me. 부정사 to는 다른 문법 역할.","I'm going to the store.","가게에 가는 중이야.","arrive");
  add("from",PARTICLE,"출발점·근원","from home, from Monday, a message from her.","I got a message from her.","그녀에게서 메시지를 받았어.","direction");
  add("for",PARTICLE,"대상·목적·기간","for you, for lunch, for two days. 용법별 관계를 구분.","This is for you.","이건 네 거야.","meaning_map");
  add("with",PARTICLE,"함께·수단","with my family, with a spoon. 관계와 방식 구분.","Come with me.","나랑 같이 가.","meaning_map");
  add("at",PARTICLE,"특정 지점","at the door, at seven, look at. 시간과 공간의 지점 관점.","See you at seven.","일곱 시에 봐.","meaning_map");
  add("over",PARTICLE,"위·넘어감·범위","over the bridge, get over, over two hours. 실제 용법 분리.","We walked over the bridge.","다리를 건너 걸었어.","direction");
  add("under",PARTICLE,"아래·제약","under the table, under pressure, under ten. 물리적 위치와 추상 범위.","It's under the bed.","침대 밑에 있어.","meaning_map");
  add("through",PARTICLE,"내부를 통과","through the tunnel, go through a hard time.","We drove through the tunnel.","터널을 지나갔어.","direction");
  add("around",PARTICLE,"주변·방향 전환·대략","walk around, turn around, around five.","Turn around.","뒤돌아 봐.","direction");
  add("by",PARTICLE,"곁·수단·기한","by the door, by bus, by Friday. 의미에 따라 별도 관계.","I'll finish it by Friday.","금요일까지 끝낼게.","meaning_map");
  add("문장 뼈대",GRAMMAR,"누가 → 상태·행동 → 필요한 대상·보어","S+V, S+V+C, S+V+O, SVOO, SVOC와 필수 위치 표현을 실제 동사 패턴으로 구분한다.","She made me happy.","그녀 덕분에 행복해졌어.","cause");
  add("시제·상",GRAMMAR,"시간 기준점과 사건을 바라보는 방식","현재·과거·미래 표현과 진행·완료를 구별. 미래 표현은 will/going to 등 선택에 따라 의도가 다르다.","I was cooking when you called.","네가 전화했을 때 요리 중이었어.","duration");
  add("완료형",GRAMMAR,"앞선 사건과 기준 시점의 연결","have + p.p.는 경험·결과·계속 등을 나타낸다. 과거완료는 과거 기준점 앞선 사건을 표현.","I've already eaten.","나 이미 먹었어.","duration");
  add("조동사",GRAMMAR,"화자의 판단·의지·가능성·의무","can/could, will/would, may/might, must, should. 단순한 시간 표시가 아니다.","Could you turn on the light?","불 좀 켜 줄래?","speech");
  add("조동사 + 완료",GRAMMAR,"과거 상황에 대한 현재 판단·후회·추측","should have, could have, would have, might have, must have. should've 등 축약과 문맥 차이.","I should've gone to bed earlier.","좀 더 일찍 잘 걸.","duration");
  add("의문문",GRAMMAR,"상대에게 정보·확인·요청을 구함","be/do/have/modal + 주어 + 나머지. WH 질문, 주어 질문, 간접의문문은 각각의 구조를 익힌다.","What did you do today?","오늘 뭐 했어?","speech");
  add("부정문",GRAMMAR,"상태·행동·판단의 부정","be not, do not, have not, modal not. 시제와 보조동사에 따라 변한다.","I didn't know that.","그건 몰랐어.","meaning_map");
  add("to부정사",GRAMMAR,"행동·목표·선택 등을 다른 문장 성분으로 연결","want to go, something to eat, to buy milk. 동사별 선택 패턴과 문맥 구분.","I went out to buy milk.","우유 사러 나갔어.","arrive");
  add("동명사",GRAMMAR,"행동을 하나의 활동·대상처럼 표현","enjoy reading, swimming is fun. -ing가 모두 동명사는 아니다.","I enjoy cooking.","요리하는 걸 좋아해.","meaning_map");
  add("분사",GRAMMAR,"동사의 모습·결과를 명사 또는 문장과 연결","a sleeping baby, a broken cup, walking home. 현재분사와 과거분사는 시간만의 차이가 아니다.","Look at the sleeping baby.","자고 있는 아기 봐.","duration");
  add("관계사",GRAMMAR,"명사에 설명을 붙여 대상의 범위를 정함","who/which/that/whose/where 등. 주어 관계절과 목적어 관계절을 구분.","That's the book I bought.","저게 내가 산 책이야.","meaning_map");
  add("접속사·절",GRAMMAR,"사건과 사건의 관계 연결","because, if, when, although, and, but 등으로 이유·조건·시간·대조 연결.","Call me when you get home.","집에 도착하면 전화해.","cause");
  add("전치사구",GRAMMAR,"대상과 위치·시간·방향 등 관계 연결","in the morning, on the table, with my family. 필수 성분과 추가 수식을 구별.","I'll see you after work.","퇴근 후에 보자.","meaning_map");
  add("관사·명사",GRAMMAR,"대상을 특정하거나 종류·수량·범위를 나타냄","a/an, the, 무관사, 복수, 셀 수 있는 명사와 없는 명사 구분.","I saw a dog. The dog was cute.","개 한 마리를 봤어. 그 개는 귀여웠어.","meaning_map");
  add("수동태",GRAMMAR,"행동을 받는 대상에 초점","be + p.p. 중심. 행위자 생략과 결과 상태, get 수동을 문맥별로 구별.","The window was broken.","창문이 깨졌어.","change");
  add("조건·가정",GRAMMAR,"조건과 예상·가상 결과 연결","if + 조건과 결과. 실제 가능성, 가정, 과거 반사실 조건은 의미와 형식이 다르다.","If I had time, I'd help.","시간이 있다면 도와줄 텐데.","cause");
  add("it",GRAMMAR,"대상 또는 상황을 이어서 말하는 주어","앞서 언급된 단수 대상, 공유된 상황, 날씨·시간의 비지시적 it, 가주어 it을 구분한다. 모르면 무조건 it을 쓰는 규칙은 아니다.","It's getting cold.","점점 추워지네.","meaning_map");
  add("this / that / there",GRAMMAR,"대상 가리키기와 존재 소개","this/that은 물리적 거리뿐 아니라 대화상의 관심과 공유 정보; there is/are는 존재를 소개하는 구조. it과 비교한다.","There's a problem.","문제가 있어.","meaning_map");
  add("인칭·동사 변화",GRAMMAR,"주어와 유한동사의 결합","I am/you are/she is; I have/she has; I do/she does; she feels. does/did 뒤 일반동사는 원형; can/will/should 등 핵심 조동사는 인칭 변화 없음.","Does she feel better?","그녀는 좀 나아졌어?","meaning_map");
  add("감각·판단",GRAMMAR,"내가 경험하는 느낌과 상황이 주는 인상","I feel cold와 It's cold; I feel like eating pizza와 It feels like summer; look/sound/smell/taste/seem like를 실제 감각과 판단에 연결.","It feels like summer.","여름 같네.","thought");
  add("회화 표현 덩어리",OTHER,"하나의 의미 단위로 말을 시작하고 이어감","I've been, I'm about to, I feel like, I'm supposed to, I wonder 등을 상황과 연결. 문장 전체를 번역하지 않고 자연스럽게 확장한다.","I was about to call you.","막 전화하려던 참이었어.","speech");
  add("담화 표지·반응",OTHER,"상대와 생각을 공유하고 말을 조절","Exactly, I mean, you know, well, actually 등은 문맥과 억양에 따라 반응·보충·정정·완곡화 기능을 한다. 불필요하게 반복하지 않는다.","Exactly! That's what I meant.","맞아! 그게 내 말이야.","speech");
  add("대화 회복·자기 수정",OTHER,"막혀도 의사소통을 이어감","말을 멈추거나 고쳐도 된다. 단어 찾기, 바꿔 말하기, 반복 요청, 의도 확인, 화제 전환. 모든 머뭇거림을 오류로 보지 않는다.","Sorry, what I meant was Friday.","미안, 내 말은 금요일이었어.","speech");
  add("구어체·서술체",OTHER,"상대와 목적에 맞춘 표현 선택","구어체/문어체와 대화/서술은 다른 축. 일상 대화, 경험 이야기, 독서, 공식 표현을 구분한다. 자연스러운 생략과 완전형 모두 학습.","Ready to go?","갈 준비 됐어?","speech");
  add("연결 발음",OTHER,"발화에서 소리가 연결되거나 약해지는 현상","축약, 약형, 연음, 동화, 탈락, 강세, 리듬, 억양을 구분한다. 예문 재생은 합성 음성일 수 있으며 실제 원어민 발화나 평가로 단정하지 않는다.","I've been waiting.","나 기다리고 있었어.","speech");
  add("관점 전환",GRAMMAR,"한 사건의 서로 다른 초점","행위자, 대상, 상태, 장소, 배경을 중심으로 선택. 능동·수동·존재·생략 표현은 문맥에 맞게 선택한다.","The floor is covered in milk.","바닥에 우유가 온통 묻었어.","meaning_map");
 }
 // Built-in examples are curriculum, not newly generated/verified personal senses.
 static final Map<String,List<Core>> BRANCHES=new LinkedHashMap<>();
 static void branch(String parent,String key,String meaning,String explanation,String en,String ko,String diagram){
  BRANCHES.computeIfAbsent(parent,k->new ArrayList<>()).add(new Core(key,category(parent),meaning,explanation,en,ko,diagram));
 }
 static{
  branch("turn","turn","방향을 바꾸다","turn + 방향; 실제 이동의 방향이 바뀐다.","Turn left at the corner.","모퉁이에서 왼쪽으로 돌아.","direction");
  branch("turn","turn","상태가 바뀌다","turn + 형용사 또는 나이; 색·온도·나이의 변화를 나타낸다.","She just turned five.","그녀는 이제 막 다섯 살이 됐어.","change");
  branch("turn","turn on","작동·활성화","on을 작동 상태로 이해. turn it on처럼 대명사는 가운데 둔다.","Can you turn on the light?","불 좀 켜 줄래?","off_on");
  branch("turn","turn off","작동 중단","off는 작동 중단. turn it off.","Turn off the TV.","TV 꺼.","on_off");
  branch("turn","turn up","세기를 높이다","up은 이 용법에서 세기 증가.","Turn up the volume.","볼륨 좀 높여.","low_high");
  branch("turn","turn up","나타나다","이 용법은 세기를 높이는 뜻과 별개로 익힌다.","He finally turned up.","그가 마침내 나타났어.","arrive");
  branch("turn","turn down","소리·세기를 낮추다","down은 이 용법에서 세기 감소.","Turn down the music.","음악 소리 줄여.","high_low");
  branch("turn","turn down","제안·요청을 거절하다","소리를 낮추는 뜻과 구별하는 관용적 용법.","She turned down the offer.","그녀가 제안을 거절했어.","offer_no");
  branch("turn","turn around","방향을 반대로 바꾸다","물리적으로 방향을 바꾸거나 상황이 개선되는 문맥에 사용.","Turn around and look at me.","뒤돌아서 나를 봐.","direction");
  branch("turn","turn into","다른 상태·형태로 변하다","into는 새로운 형태에 이르는 관계를 나타낸다.","The caterpillar turned into a butterfly.","애벌레가 나비로 변했어.","change");
  branch("get","get","물건·정보를 얻다","get + 명사: 받거나 얻음.","I got a gift.","선물을 받았어.","acquire");
  branch("get","get","장소에 도착하다","get home/here/there; 일반 목적지는 get to.","I got home late.","집에 늦게 도착했어.","arrive");
  branch("get","get","새로운 상태가 되다","get + 형용사: 상태 변화.","I'm getting tired.","점점 피곤해져.","change");
  branch("get","get","이해하다","get it은 이해함을 표현하는 일상적 용법.","I get it now.","이제 이해했어.","thought");
  branch("get","get","행동을 이끌어 내다","get + 사람 + to동사.","I got him to help.","그가 돕도록 했어.","cause");
  branch("get","get up","일어나다","잠자리에서 또는 앉은 자세에서 일어남.","I got up early.","일찍 일어났어.","direction");
  branch("get","get in","들어가다·타다","공간 또는 자동차에 들어감.","Get in the car.","차에 타.","inside");
  branch("get","get out","나가다·빠져나오다","경계 밖으로 이동.","Let's get out of here.","여기서 나가자.","inside_out");
  branch("get","get over","극복·회복하다","질병이나 어려움을 지나 회복하는 용법.","I'm getting over a cold.","감기가 낫고 있어.","change");
  branch("get","get back","돌아오다·되찾다","기준 위치로 돌아오거나 소유를 되찾음.","When did you get back?","언제 돌아왔어?","arrive");
  branch("get","get along","잘 지내다","사람 사이 관계의 관용적 용법.","We get along well.","우리 잘 지내.","meaning_map");
  branch("조동사","can / could","능력·가능성·요청","can은 능력/가능성/허가, could는 과거 능력 또는 완곡한 요청 등에 쓰인다.","Could you help me?","도와줄래?","speech");
  branch("조동사","will / would","의지·예측·가정·완곡함","will은 의지와 예측 등, would는 가정·완곡함 등 문맥으로 구분.","Would you like some coffee?","커피 좀 마실래?","speech");
  branch("조동사","may / might","가능성·허가","가능성을 나타내며 may는 허가에도 사용한다.","It might rain.","비가 올지도 몰라.","meaning_map");
  branch("조동사","must / should","강한 판단·의무 / 권고","must와 should는 의무·판단의 강도와 용법이 다르다.","You should get some rest.","좀 쉬는 게 좋겠어.","meaning_map");
  branch("시제·상","현재","습관·사실·상태","현재 단순형과 현재 진행형은 관점이 다르다.","I work here.","나 여기서 일해.","duration");
  branch("시제·상","과거","과거 기준의 사건·상태","과거 단순형과 과거 진행형 비교.","I was cooking when you called.","전화했을 때 요리 중이었어.","duration");
  branch("시제·상","미래 표현","앞으로의 계획·예상·의지","will, be going to, 현재 진행형 등 실제 말하기에서의 차이.","I'm going to call her.","그녀에게 전화할 거야.","arrive");
  branch("의문문","be / do / have / modal","의문문에서 보조 역할","Are you ready? Did you eat? Have you eaten? Can you help? 각각의 출발점이 다르다.","Have you eaten yet?","벌써 밥 먹었어?","speech");
  branch("의문문","WH 질문","정보가 비어 있는 부분을 질문","what/where/why/how와 who 주어 질문, 간접의문문은 구조를 구분한다.","What are you looking for?","뭘 찾고 있어?","speech");
  branch("분사","현재분사","동작·특징을 묘사","명사 수식, 진행, 분사절 등의 역할을 구별한다.","Look at the sleeping baby.","자고 있는 아기 봐.","duration");
  branch("분사","과거분사","완료·수동·결과적 특징 등","과거 시제와 과거분사는 같은 개념이 아니다.","That's a broken cup.","그건 깨진 컵이야.","change");
  branch("관계사","who / which / that","명사에 연결되는 설명","주어 관계절과 목적어 관계절에서 빠진 성분의 위치가 다르다.","That's the man who helped me.","저 사람이 나를 도와준 사람이야.","meaning_map");
  branch("to부정사","목적·의도","행동에서 목표 행동으로 연결","목적 외에도 명사·형용사 성분과 동사 보충어로 쓰인다.","I went out to buy milk.","우유 사러 나갔어.","arrive");
  branch("it","it","앞서 말한 대상","I bought a phone. It works well. 상대도 어떤 휴대폰인지 알고 있는 문맥.","It works well.","잘 작동해.","meaning_map");
  branch("it","it","날씨·시간·환경","특정 사물을 가리키지 않는 주어. It's raining = It is raining.","It's raining again.","또 비 오네.","duration");
  branch("it","it","가주어","It's hard to explain에서 실제 평가 대상은 뒤의 to explain. it이 설명을 먼저 받을 자리를 마련한다.","It's hard to explain.","설명하기가 어려워.","meaning_map");
  branch("it","it's / its","축약과 소유","It's been raining = It has been raining. It's cold = It is cold. Its color의 its는 소유 한정사.","It's been raining all day.","하루 종일 비가 왔어.","duration");
  branch("감각·판단","I feel like","욕구·주관적 인상","feel like + -ing는 하고 싶은 마음; feel like + 절은 주관적 느낌이나 판단.","I feel like having coffee.","커피 마시고 싶네.","thought");
  branch("감각·판단","It feels like","대상이나 상황의 인상","외부 환경이나 대상이 주는 느낌을 like로 비교하거나 절로 표현.","It feels like it's going to rain.","비 올 것 같은 느낌이야.","thought");
  branch("인칭·동사 변화","does / doesn't","인칭 변화와 일반동사의 원형","She feels tired / She doesn't feel tired / Does she feel tired? does가 인칭을 담당한다.","She doesn't feel tired.","그녀는 피곤하지 않아.","meaning_map");
  branch("의문문","질문 → 응답 → 후속 질문","대화의 상호작용","한 번에 한 가지 질문부터 연습하고, 답변을 듣고 다음 질문을 연결한다. Who called?에는 do를 넣지 않는다.","Have you eaten yet?","밥 먹었어?","speech");
  branch("담화 표지·반응","exactly","생각이 정확히 일치하는 반응","Exactly!는 바로 그거야라는 동의. Perfect!는 결과나 상태가 좋다는 평가. 문맥과 억양에 따라 차이가 있다.","Exactly. That's what I was thinking.","바로 그거야. 나도 그렇게 생각했어.","speech");
  branch("담화 표지·반응","i mean","의미 보충과 자기 수정","앞의 말이 틀리지 않아도 부연하거나 조정할 수 있다.","Friday. I mean, Saturday.","금요일. 아니, 토요일.","speech");
  branch("담화 표지·반응","you know","공유 이해와 공감","상대도 알거나 공감할 만한 내용을 연결한다. Do you know? 질문과 다르다.","It's hard, you know?","힘들잖아, 알지?","speech");
  branch("대화 회복·자기 수정","what's the word?","표현을 찾는 중","모르는 단어를 한국어로 섞거나 아는 영어로 묘사하며 말을 이어간다.","What's the word? The thing you use to change channels.","뭐라고 하지? 채널 바꿀 때 쓰는 거.","speech");
  branch("대화 회복·자기 수정","do you mean","상대방 의도 확인","정확히 이해하지 못했을 때 추측을 확인하고 대화에 복귀한다.","Do you mean tomorrow morning?","내일 아침 말하는 거야?","speech");
  branch("회화 표현 덩어리","i've been","과거부터 기준 시점까지의 연결","I have been의 축약. 뒤에 -ing, 형용사, 장소 등이 올 수 있으며 의미는 문맥에 따른다.","I've been busy lately.","요즘 바빴어.","duration");
  branch("회화 표현 덩어리","i wanna","욕구를 이어 말하는 비격식 형태","I want to의 약화 표기. 공식 글에서는 want to. 원어민처럼 보이기 위해 강제로 쓰지 않는다.","I wanna go home.","집에 가고 싶어.","speech");
 }
 static final Map<String,String[]> PRACTICE=new LinkedHashMap<>();
 static{
  PRACTICE.put("it",new String[]{"창문을 열고 밖이 점점 추워지는 것을 느꼈다. 배우자에게 주변 날씨가 변한다고 말해 봐.","It's getting colder.","점점 추워지네."});
  PRACTICE.put("it's / its",new String[]{"아침부터 지금까지 비가 계속 왔다. 배우자가 밖을 바라보는 상황에서 이야기해 봐.","It's been raining since this morning.","오늘 아침부터 계속 비가 왔어."});
  PRACTICE.put("this / that / there",new String[]{"여행 중 숙소 근처에 카페가 있다는 사실을 배우자에게 알려 줘.","There's a cafe near our hotel.","우리 숙소 근처에 카페가 있어."});
  PRACTICE.put("인칭·동사 변화",new String[]{"배우자에게 아이가 이제 좀 괜찮은지 물어봐.","Does she feel better now?","이제 좀 괜찮아졌어?"});
  PRACTICE.put("감각·판단",new String[]{"겨울인데 날씨가 여름처럼 느껴진다. 상대에게 인상을 말해 봐.","It feels like summer.","여름 같네."});
  PRACTICE.put("i feel like",new String[]{"배우자가 뭐 먹고 싶은지 물었어. 오늘은 피자가 당긴다고 대답해 봐.","I feel like having pizza.","피자가 먹고 싶네."});
  PRACTICE.put("it feels like",new String[]{"차 밖의 공기가 차갑고 눈이 올 듯하다. 주변 상황이 주는 인상을 전달해 봐.","It feels like it's going to snow.","눈이 올 것 같은 느낌이야."});
  PRACTICE.put("exactly",new String[]{"상대: I think we should practice speaking more. 상대의 생각이 네 생각과 정확하게 일치한다. 자연스럽게 반응해 봐.","Exactly! That's what I was thinking.","바로 그거야! 나도 그렇게 생각했어."});
  PRACTICE.put("i mean",new String[]{"약속 날짜를 Friday라고 말했지만 Saturday가 맞다. 자연스럽게 정정해 봐.","Friday. I mean, Saturday.","금요일. 아니, 토요일."});
  PRACTICE.put("you know",new String[]{"상대도 오늘 얼마나 힘들었는지 알고 있다. 공감하며 말을 이어 봐.","It's been a long day, you know?","오늘 하루 정말 길었잖아, 알지?"});
  PRACTICE.put("대화 회복·자기 수정",new String[]{"상대가 한 말을 잘 못 들었다. 정중하게 다시 말해 달라고 해 봐.","Sorry, could you say that again?","미안한데 다시 말해 줄래?"});
  PRACTICE.put("what's the word?",new String[]{"리모컨이라는 단어가 생각나지 않는다. 포기하지 말고 그 물건을 묘사해 봐.","What's the word? The thing you use to change channels.","뭐라고 하지? 채널 바꿀 때 쓰는 거."});
  PRACTICE.put("i've been",new String[]{"친구가 How have you been?이라고 물었다. 최근 일이 많았다고 답해 봐.","I've been busy lately.","요즘 바빴어."});
  PRACTICE.put("i wanna",new String[]{"배우자가 What do you wanna do?라고 물었다. 이제 집에 가고 싶다고 말해 봐.","I wanna go home.","집에 가고 싶어."});
  PRACTICE.put("구어체·서술체",new String[]{"외출할 때 가족에게 준비됐는지 짧게 물어봐.","Ready to go?","갈 준비 됐어?"});
  PRACTICE.put("관점 전환",new String[]{"아이가 우유를 쏟았다. 행동한 아이가 아닌 바닥의 상태를 중심으로 말해 봐.","The floor is covered in milk.","바닥에 우유가 온통 묻었어."});
 }
 static void practice(Activity a,String[] item,Consumer<String> speak,Runnable stop){
  LinearLayout p=panel(a);ConversationPractice997.drill(a,p,"concept:"+item[0],item[0],"",item[1],item[2],speak,stop);dialog(a,p,"실전 발화 연습",stop);
 }
 static void showCore(Activity a,LinearLayout l,Core c,Consumer<String> speak,Runnable stop){
  VoiceSaved925.line(a,l,c.concept,19);KnowledgeVisual989.attach(a,l,c.key,c.concept,c.usage,c.example,c.diagram);VoiceSaved925.line(a,l,c.usage,15);VoiceUnified969.clip(a,l,c.example,"대표 예문 듣기",speak,stop);VoiceSaved925.line(a,l,c.ko,15);
  String[] exercise=PRACTICE.get(norm(c.key));if(exercise!=null)button(a,l,"새 상황에서 말하기",()->{stop.run();practice(a,exercise,speak,stop);});
 }
 static final Set<String> PARTICLES=new HashSet<>(Arrays.asList("on","off","up","down","in","out","over","under","to","from","for","with","at","through","around","away","back","into","about","along","by","after","against"));
 static final Map<String,String> FORMS=new HashMap<>();
 static {String[][] f={{"get","gets","got","gotten","getting"},{"turn","turns","turned","turning"},{"have","has","had","having"},{"be","am","is","are","was","were","been","being"},{"take","takes","took","taken","taking"},{"make","makes","made","making"},{"do","does","did","done","doing"},{"go","goes","went","gone","going"},{"come","comes","came","coming"},{"give","gives","gave","given","giving"},{"put","puts","putting"},{"keep","keeps","kept","keeping"},{"bring","brings","brought","bringing"},{"hold","holds","held","holding"},{"run","runs","ran","running"},{"see","sees","saw","seen","seeing"},{"say","says","said","saying"},{"tell","tells","told","telling"},{"think","thinks","thought","thinking"},{"feel","feels","felt","feeling"}};for(String[] x:f)for(String v:x)FORMS.put(v,x[0]);}
 static String norm(String x){return LivingKnowledge987.norm(x==null?"":x);}
 static String root(String expression){
  String e=norm(expression);if(CORE.containsKey(e))return e;
  for(String g:new String[]{"조동사 + 완료","완료형","to부정사","동명사","분사","관계사","접속사·절","의문문","부정문","수동태","조건·가정","시제·상","조동사","문장 뼈대","전치사구","관사·명사","인칭·동사 변화","감각·판단","회화 표현 덩어리","담화 표지·반응","대화 회복·자기 수정","구어체·서술체","연결 발음","관점 전환","this / that / there"})if(e.equals(g)||e.startsWith(g+" ")||e.startsWith(g+" ·"))return g;
  // Only exact known curated phrase keys, never guess a root for arbitrary learner sentences.
  for(Map.Entry<String,List<Core>> group:BRANCHES.entrySet())for(Core b:group.getValue())if(e.equals(norm(b.key))&&!CORE.containsKey(e))return group.getKey();
  String[] t=e.split(" ");String base=FORMS.getOrDefault(t[0],t[0]);
  if(t.length==1&&CORE.containsKey(base))return base;
  if(t.length>=2&&t.length<=4&&PARTICLES.contains(t[1])&&CORE.containsKey(base)&&VERB.equals(CORE.get(base).category))return base;
  // Do not invent a root from an arbitrary sentence or homograph. Retain the exact expression.
  return e.isEmpty()?"분류 미정":e;
 }
 static String expression(String e){String n=norm(e),r=root(n);if(n.equals(r)||FORMS.getOrDefault(n,n).equals(r))return r;String[] t=n.split(" ",2);return t.length==2&&FORMS.getOrDefault(t[0],t[0]).equals(r)?r+" "+t[1]:n;}
 static String category(String r){Core c=CORE.get(r);return c==null?OTHER:c.category;}
 static final class Entry{
  final LivingKnowledge987.Sense sense;final JSONObject pending;final String id,hash,expression,meaning;
  Entry(LivingKnowledge987.Sense s){sense=s;pending=null;id=s.id;hash="";expression=s.expression;meaning=s.meaning;}
  Entry(JSONObject p,String i,String h){sense=null;pending=p;id=i;hash=h;expression=p.optString("title");meaning=p.optString("meaning");}
 }
 static Button button(Activity a,LinearLayout l,String name,Runnable fn){Button b=new Button(a);b.setText(name);b.setOnClickListener(v->fn.run());l.addView(b);return b;}
 static LinearLayout panel(Activity a){LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(16,12,16,12);return l;}
 static void dialog(Activity a,LinearLayout l,String title,Runnable stop){ScrollView s=new ScrollView(a);s.addView(l);StudyCenter973.colorTree975(a,l);AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(s).setPositiveButton("닫기",null).create();d.setOnDismissListener(z->stop.run());d.show();}
 static List<Entry> entries(Activity a)throws Exception{
  ArrayList<Entry> list=new ArrayList<>();for(LivingKnowledge987.Sense s:LivingKnowledge987.list(a,""))list.add(new Entry(s));
  try(LivingKnowledge987 h=new LivingKnowledge987(a);Cursor cur=h.getReadableDatabase().rawQuery("SELECT id,lesson,source_hash FROM pending WHERE state=0 ORDER BY id",null)){
   while(cur.moveToNext()){try{list.add(new Entry(new JSONObject(cur.getString(1)),cur.getString(0),cur.getString(2)));}catch(Exception ignored){}}
  }return list;
 }
 static void openRelated1005(Activity a,String expression,Consumer<String> speak,Runnable stop){
  String key=root(expression);ArrayList<Entry> found=new ArrayList<>();
  try{LivingKnowledge987.seed(a);for(Entry x:entries(a))if(root(x.expression).equals(key))found.add(x);}
  catch(Exception e){Toast.makeText(a,"연관 자료 조회 실패",0).show();return;}
  if(CORE.containsKey(key)||!found.isEmpty()){showRoot(a,key,found,speak,stop);return;}
  if(VoiceGalleryStudy.valid(expression)){VoiceGalleryStudy.open(a,expression);return;}
  open(a,speak,stop);
 }
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout l=panel(a);EditText q=new EditText(a);q.setSingleLine(true);q.setHint("기본 단어·구동사·문법·뜻 검색");q.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);l.addView(q);
  TextView status=VoiceSaved925.line(a,l,"기존 지식과 새로 발견한 의미를 함께 표시합니다.",14);
  Spinner filter=new Spinner(a);String[] cats={"전체",VERB,PARTICLE,GRAMMAR,OTHER};filter.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,cats));l.addView(filter);
  CheckBox due=new CheckBox(a);due.setText("복습 예정 의미가 있는 개념만");l.addView(due);
  LinearLayout rows=new LinearLayout(a);rows.setOrientation(1);l.addView(rows);
  Map<String,List<Entry>> roots=new LinkedHashMap<>();Set<String> dueIds=new HashSet<>();int[] totals={0,0};boolean[] loaded={false};boolean[] alive={true};
  Runnable render=()->{if(!alive[0])return;rows.removeAllViews();
   if(!loaded[0]){status.setText("지식 자료 읽는 중");return;}
   String term=norm(q.getText().toString()),cat=cats[Math.max(0,filter.getSelectedItemPosition())];
   status.setText("개념 "+roots.size()+"개 · 등록 의미 "+totals[0]+"개 · 미검토 "+totals[1]+"건");
   if(term.isEmpty()&&cat.equals("전체")&&!due.isChecked()){
    VoiceSaved925.line(a,rows,"학습할 개념의 종류",18);
    for(int j=1;j<cats.length;j++){final int ix=j;int count=0;for(String key:roots.keySet())if(category(key).equals(cats[j]))count++;
     LearningUi1005.row(a,rows,cats[j],count+"개 개념 · 기본 이미지와 하위 의미",()->filter.setSelection(ix));}
    return;
   }
   int shown=0;
   for(Map.Entry<String,List<Entry>> group:roots.entrySet()){String r=group.getKey();Core c=CORE.get(r);List<Entry> values=group.getValue();
    if(!cat.equals("전체")&&!cat.equals(category(r)))continue;
    boolean match=norm(r).contains(term)||(c!=null&&(norm(c.concept).contains(term)||norm(c.usage).contains(term))),review=false;
    for(Entry x:values){match|=norm(x.expression).contains(term)||norm(x.meaning).contains(term);review|=x.sense!=null&&dueIds.contains(x.id);}
    for(Core b:BRANCHES.getOrDefault(r,Collections.emptyList()))match|=norm(b.key).contains(term)||norm(b.concept).contains(term)||norm(b.usage).contains(term);
    if(!match||(due.isChecked()&&!review))continue;int n=0;for(Entry x:values)if(x.sense!=null)n++;
    LearningUi1005.row(a,rows,r.toUpperCase(Locale.ROOT),(c==null?"":c.concept+" · ")+"등록 "+n+" · 새 자료 "+(values.size()-n),()->{stop.run();showRoot(a,r,new ArrayList<>(values),speak,stop);});shown++;
   }
   if(shown==0)VoiceSaved925.line(a,rows,"조건에 맞는 개념이 없습니다. 다른 검색어·분류를 선택하세요.",14);
   else status.append(" · 검색 결과 "+shown+"개");
  };
  final java.util.concurrent.ExecutorService io=java.util.concurrent.Executors.newSingleThreadExecutor();
  Runnable refresh=()->{if(!alive[0])return;io.execute(()->{
   try{LivingKnowledge987.seed(a);List<Entry> all=entries(a);Map<String,List<Entry>> fresh=new LinkedHashMap<>();for(String key:CORE.keySet())fresh.put(key,new ArrayList<>());
    int pending=0,confirmed=0;Set<String> dueSet=new HashSet<>();for(Entry x:all){if(x.sense==null)pending++;else{confirmed++;if(KnowledgeAuto989.due(a,x.id))dueSet.add(x.id);}fresh.computeIfAbsent(root(x.expression),k->new ArrayList<>()).add(x);}
    final int p=pending,n=confirmed;a.runOnUiThread(()->{if(!alive[0])return;roots.clear();roots.putAll(fresh);dueIds.clear();dueIds.addAll(dueSet);totals[0]=n;totals[1]=p;loaded[0]=true;render.run();});
   }catch(Exception e){a.runOnUiThread(()->{if(alive[0])status.setText("지식 읽기 실패 · 다시 읽기");});}
  });};
  // Search reads the loaded snapshot; typing does not re-open the DB for each keystroke.
  q.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int after){}public void onTextChanged(CharSequence s,int st,int before,int count){q.removeCallbacks(render);q.postDelayed(render,180);}public void afterTextChanged(android.text.Editable e){}});
  q.setOnEditorActionListener((v,action,event)->{if(action!=android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH)return false;q.removeCallbacks(render);render.run();android.view.inputmethod.InputMethodManager im=(android.view.inputmethod.InputMethodManager)a.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);if(im!=null)im.hideSoftInputFromWindow(q.getWindowToken(),0);return true;});
  due.setOnCheckedChangeListener((v,b)->render.run());filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int i,long id){render.run();}public void onNothingSelected(android.widget.AdapterView<?> p){}});
  LinearLayout tools=LearningUi1005.fold(a,l,"자료 관리·복습",stop);
  button(a,tools,"회상·오답 복습",()->{stop.run();ConversationReview1001.open(a,speak,stop);});
  button(a,tools,"실전 자유 회화",()->{stop.run();ConversationTutor1001.open(a,speak,stop);});
  button(a,tools,"인칭·동사 변화 직접 연습",()->{stop.run();ConversationPractice997.morphology(a,speak,stop);});
  button(a,tools,"다시 읽기",refresh);button(a,tools,"기존 사진·영상·일기 표현",()->KnowledgeMediaUi991.open(a,speak,stop));button(a,tools,"백업 / 가져오기",()->KnowledgeBackup989.open(a));button(a,tools,"공유 폴더 동기화",()->KnowledgeSync989.options(a));
  KnowledgeSync989.schedule(a);
  render.run();ScrollView scroll=new ScrollView(a);scroll.addView(l);StudyCenter973.colorTree975(a,l);
  AlertDialog d=new AlertDialog.Builder(a).setTitle("영어 개념 지도").setView(scroll).setPositiveButton("닫기",null).create();
  d.setOnDismissListener(x->{alive[0]=false;q.removeCallbacks(render);io.shutdown();stop.run();});d.show();
  refresh.run();io.execute(()->{try{KnowledgeAuto989.harvestAll(a.getApplicationContext());a.runOnUiThread(()->{if(alive[0])refresh.run();});}catch(Exception e){android.util.Log.w("MOA1005","existing study index unavailable",e);}});
 }
 static void showRoot(Activity a,String root,List<Entry> old,Consumer<String> speak,Runnable stop){
  LinearLayout l=panel(a);Core c=CORE.get(root);VoiceSaved925.line(a,l,root.toUpperCase(Locale.ROOT),23);
  if(c!=null)showCore(a,l,c,speak,stop);
  else VoiceSaved925.line(a,l,"기존 자료에서 발견한 표현입니다. 기본 개념 연결이 확인되기 전에는 다른 단어에 임의로 합치지 않습니다.",14);
  Map<String,List<Entry>> groups=new LinkedHashMap<>();for(Entry x:old)groups.computeIfAbsent(expression(x.expression),k->new ArrayList<>()).add(x);
  if(groups.containsKey(root)){List<Entry> base=groups.remove(root);showExpression(a,l,root,base,speak,stop);}
  Map<String,List<Core>> basics=new LinkedHashMap<>();for(Core b:BRANCHES.getOrDefault(root,Collections.emptyList()))basics.computeIfAbsent(norm(b.key),k->new ArrayList<>()).add(b);
  if(basics.containsKey(root)){for(Core b:basics.remove(root)){boolean already=false;for(Entry x:old)if(expression(x.expression).equals(root)&&norm(x.meaning).equals(norm(b.concept)))already=true;if(!already)button(a,l,b.concept+" · 기본 학습",()->{LinearLayout p=panel(a);showCore(a,p,b,speak,stop);dialog(a,p,root,stop);});}}
  Set<String> all=new LinkedHashSet<>(basics.keySet());all.addAll(groups.keySet());
  for(String e:all){List<Entry> v=groups.getOrDefault(e,Collections.emptyList());List<Core> core=basics.getOrDefault(e,Collections.emptyList());button(a,l,e.toUpperCase(Locale.ROOT)+" · 확장",()->{LinearLayout p=panel(a);for(Core b:core){boolean already=false;for(Entry x:v)if(norm(x.meaning).equals(norm(b.concept)))already=true;if(!already)showCore(a,p,b,speak,stop);}if(!v.isEmpty())showExpression(a,p,e,v,speak,stop);for(String word:e.split(" ")){Core rel=CORE.get(word);if(rel!=null&&PARTICLE.equals(rel.category))button(a,p,word.toUpperCase(Locale.ROOT)+" · 입자의 개념",()->openRelated1005(a,word,speak,stop));}dialog(a,p,e.toUpperCase(Locale.ROOT),stop);});}
  if(old.isEmpty())VoiceSaved925.line(a,l,"아직 연결된 의미별 자료가 없습니다. 위 기본 개념을 시작으로 실제 학습에서 발견한 내용을 이곳에 추가합니다.",14);
  dialog(a,l,"기본 개념과 확장",stop);
 }
 static void showExpression(Activity a,LinearLayout l,String expr,List<Entry> entries,Consumer<String> speak,Runnable stop){
  VoiceSaved925.line(a,l,expr.toUpperCase(Locale.ROOT)+" · 의미와 실제 사용",17);
  Map<String,List<Entry>> groups=new LinkedHashMap<>();for(Entry x:entries)groups.computeIfAbsent(norm(x.meaning),k->new ArrayList<>()).add(x);
  for(List<Entry> rows:groups.values()){
   Entry first=rows.get(0);int reviewed=0;for(Entry x:rows)if(x.sense!=null)reviewed++;
   button(a,l,first.meaning+" · "+(reviewed>0?"등록":"미검토")+" ("+rows.size()+"건)",()->{LinearLayout p=panel(a);for(Entry x:rows){if(x.sense!=null){LivingKnowledge987.display(a,p,x.sense,speak,stop);continue;}
    JSONObject j=x.pending;VoiceSaved925.line(a,p,"미검토 · 기존 문맥 학습자료",14);VoiceSaved925.line(a,p,j.optString("source"),16);VoiceSaved925.line(a,p,j.optString("usage"),15);KnowledgeVisual989.attach(a,p,x.expression,x.meaning,j.optString("usage"),j.optString("example"),"");VoiceUnified969.clip(a,p,j.optString("example"),"예문 듣기",speak,stop);VoiceSaved925.line(a,p,j.optString("translation"),14);
    Button review=new Button(a);review.setText("공통 의미로 확인·등록 (선택)");p.addView(review);review.setOnClickListener(z->KnowledgeAuto989.review(a,x.id,x.hash,j,review));
   }dialog(a,p,expr+" · "+first.meaning,stop);});
  }
 }
}
