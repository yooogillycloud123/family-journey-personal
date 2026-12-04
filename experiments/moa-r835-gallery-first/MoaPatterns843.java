package com.juhyeon.familyjournea.ai;
import java.util.*;
import java.util.regex.*;
/** Reviewed reusable patterns; no claim of measured corpus rank or live search availability. */
public final class MoaPatterns843 {
 public static final class Rule {
  public final String type,query,meaning,example,ko,variation,variationKo; final String[] forms;
  Rule(String t,String q,String m,String e,String k,String v,String vk,String aliases){type=t;query=q;meaning=m;example=e;ko=k;variation=v;variationKo=vk;forms=(q+"|"+aliases).split("\\|");}
 }
 public static final class Hit { public final int start,end; public final Rule rule; public final String query; Hit(int s,int e,Rule r,String q){start=s;end=e;rule=r;query=q;} }
 private static final ArrayList<Rule> RULES=new ArrayList<>();
 private static void r(String t,String q,String m,String e,String k,String v,String vk,String a){RULES.add(new Rule(t,q,m,e,k,v,vk,a));}
 static {
  r("조동사 · can","I can see","can + 동사원형: 할 수 있다. see는 보이다/보다.","I can see the door.","문이 보여.","Can you see it?","그게 보여?","we can see|you can see");
  r("조동사 · 요청","could you","Could you + 동사원형: 정중한 부탁.","Could you help me?","좀 도와줄래?","Could you wait a minute?","잠깐 기다려 줄래?","");
  r("조동사 · 요청","can you","Can you + 동사원형: 가능 여부나 부탁.","Can you hold this?","이것 좀 들어줄래?","Can you put it away?","그거 정리해 줄래?","");
  r("조동사 · 권유","would you like","Would you like + 명사/to 동사: 정중한 권유.","Would you like some water?","물 좀 마실래?","Would you like to sit down?","앉을래?","");
  r("조동사 · 조언","you should","should + 동사원형: 조언이나 기대.","You should take a break.","좀 쉬는 게 좋겠어.","You shouldn't rush.","서두르지 않는 게 좋아.","you shouldn't|we should|we shouldn't");
  r("조동사 · 의무","have to","have to + 동사원형: 필요/의무. don't have to는 하지 않아도 된다.","I have to go.","나 가야 해.","You don't have to wait.","기다리지 않아도 돼.","has to|had to|don't have to|doesn't have to");
  r("조동사 · 가능성","might be","might + 동사원형: 확실하지 않은 가능성.","It might be cold.","추울 수도 있어.","It might not be open.","열려 있지 않을 수도 있어.","might not be");
  r("조동사 · 미래","I'll be","will + 동사원형: 미래/결정. I'll은 I will의 축약.","I'll be right back.","곧 돌아올게.","Will you be there?","거기 있을 거야?","i will be");
  r("시제 · 계획","I'm going to","be going to + 동사원형: 계획. 장소로 이동할 때와 구분.","I'm going to call her.","전화할 거야.","Are you going to stay?","머물 거야?","i am going to|we're going to|she's going to");
  r("시제 · 현재완료","I've been","have + 과거분사: 이전부터 현재까지 연결.","I've been busy lately.","요즘 계속 바빴어.","Have you been here before?","전에 여기 와 봤어?","i have been|we've been|she's been");
  r("시제 · 현재완료","I've already","have + already + 과거분사: 이미 끝난 일.","I've already eaten.","이미 먹었어.","Have you eaten yet?","벌써 먹었어?","i have already|we've already");
  r("시제 · 과거 질문","did you","Did + 주어 + 동사원형: 과거 질문.","Did you see that?","그거 봤어?","I didn't see it.","못 봤어.","didn't you");
  r("현재 · 질문","do you","Do + 주어 + 동사원형: 습관이나 상태 질문.","Do you like it?","그거 좋아해?","I don't like it.","그거 안 좋아해.","don't you");
  r("동사 패턴","I want to","want + to 동사원형: 하고 싶은 일.","I want to go home.","집에 가고 싶어.","Do you want to come?","같이 갈래?","we want to|do you want to");
  r("동사 패턴","I need to","need + to 동사원형: 해야 할 필요.","I need to rest.","쉬어야겠어.","Do you need to leave?","가야 해?","we need to|do you need to");
  r("동사 패턴","I'm trying to","try to + 동사원형: ~하려고 노력하다.","I'm trying to open it.","열어 보려고 하고 있어.","I tried to open it.","열어 보려고 했어.","trying to|i tried to");
  r("회화 · 소유/상태","I've got","have got: 소유하거나 현재 확보한 상태.","I've got the keys.","열쇠는 내가 갖고 있어.","Have you got the keys?","열쇠 있어?","i have got|you've got|we've got");
  r("회화 · 생각","I think","I think + 문장: 내 생각을 자연스럽게 말하기.","I think it's ready.","준비된 것 같아.","I don't think it's ready.","아직 준비 안 된 것 같아.","i don't think");
  r("회화 · 불확실","I don't know","don't know + 대상/의문절: 모르는 상태.","I don't know where it is.","어디 있는지 모르겠어.","Do you know where it is?","어디 있는지 알아?","i do not know");
  r("회화 · 연결","I mean","말을 보충하거나 정정할 때.","I mean, it's not that hard.","내 말은, 그렇게 어렵지 않다는 거야.","What do you mean?","무슨 뜻이야?","what do you mean");
  r("회화 · 연결","you know","대화에서 공유된 맥락을 상기하는 표현.","You know, it takes time.","알다시피 시간이 걸려.","You know what I mean?","무슨 말인지 알지?","you know what i mean");
  r("구동사 · 시선","look down at","look down at + 대상: 아래쪽 대상을 보다.","Look down at your feet.","발을 내려다봐.","She looked down at the floor.","바닥을 내려다봤어.","looking down at|looks down at|looked down at");
  r("구동사 · 시선","look up at","look up at + 대상: 위쪽 대상을 보다.","Look up at the sky.","하늘을 올려다봐.","He's looking up at the sky.","하늘을 올려다보고 있어.","looking up at|looks up at|looked up at");
  r("구동사 · 방향","look down","look + down: 아래를 보다.","Don't look down.","아래 보지 마.","She is looking down.","아래를 보고 있어.","looking down|looks down|looked down");
  r("구동사 · 방향","look up","look + up: 위를 보다; look up a word는 찾아보다.","Look up for a second.","잠깐 위를 봐.","He looked up.","그는 올려다봤어.","looking up|looks up|looked up");
  r("동사 + 전치사","look at","look at + 대상: ~을 보다.","Look at this.","이것 봐.","What are you looking at?","뭐 보고 있어?","looking at|looked at|looks at");
  r("동사 + 전치사","look for","look for + 대상: 찾다.","I'm looking for my keys.","열쇠를 찾고 있어.","Did you find them?","찾았어?","looking for|looked for");
  r("동작 · 진행/과거","lean forward","lean + forward: 몸을 앞으로 기울이다.","She's leaning forward.","앞으로 몸을 기울이고 있어.","Could you lean forward a little?","조금 앞으로 숙여 줄래?","leaning forward|leans forward|leaned forward");
  r("동작 · 진행/과거","sit down","sit down: 앉다.","Come and sit down.","와서 앉아.","She sat down.","앉았어.","sitting down|sat down");
  r("구동사","pick up","pick up + 대상: 집어 들다.","Pick up your toys.","장난감 좀 주워.","I picked it up.","내가 집었어.","picking up|picked up|pick it up|pick them up");
  r("구동사","put away","put away: 제자리에 넣다. 대명사는 put it away.","Put your toys away.","장난감 정리해.","Did you put it away?","정리했어?","put it away|put them away|putting away");
  r("구동사","put on","put on: 옷 등을 착용하다.","Put on your shoes.","신발 신어.","She's putting on her coat.","코트를 입고 있어.","put it on|putting on");
  r("구동사","take off","take off: 벗다, 이륙하다 등 문맥별 의미.","Take off your shoes.","신발 벗어.","I took my shoes off.","신발을 벗었어.","take it off|taking off|took off");
  r("구동사","turn on","turn on: 켜다.","Turn on the light.","불 켜 줘.","I turned it on.","내가 켰어.","turn it on|turned on|turning on");
  r("구동사","turn off","turn off: 끄다.","Turn off the light.","불 꺼 줘.","Did you turn it off?","껐어?","turn it off|turned off|turning off");
  r("구동사","get ready","get + 형용사: 상태가 되다. 준비하다.","Let's get ready.","준비하자.","Are you ready yet?","이제 준비됐어?","getting ready|got ready");
  r("동사 패턴","get used to","get used to + 명사/-ing: 익숙해지다.","I'm getting used to it.","익숙해지고 있어.","I got used to waking up early.","일찍 일어나는 데 익숙해졌어.","getting used to|got used to");
  r("동사 패턴","make sure","make sure + 문장: 반드시 확인하다.","Make sure the door is closed.","문 닫혔는지 확인해.","Did you make sure?","확인했어?","");
  r("생활 표현","make some room","자리를 좀 비우다.","Can you make some room?","자리 좀 만들어 줄래?","I'll make room for you.","네 자리 만들어 줄게.","make room");
  r("생활 표현","take care of","~을 돌보다, 처리하다.","I'll take care of it.","내가 처리할게.","Can you take care of this?","이것 좀 처리해 줄래?","taking care of");
  r("생활 표현","take your time","서두르지 말라는 표현.","Take your time.","천천히 해.","There's no rush.","급할 것 없어.","");
  r("생활 표현","have a seat","앉으라는 정중한 표현.","Please have a seat.","앉으세요.","You can sit here.","여기 앉아도 돼.","");
  r("생활 표현","go to bed","잠자리에 들다.","It's time to go to bed.","잘 시간이야.","I went to bed early.","일찍 잤어.","going to bed|went to bed");
  r("생활 표현","come on","격려하거나 재촉하는 표현.","Come on, let's go.","자, 가자.","Come on over.","이리 와.","");
  r("생활 표현","here you go","무언가 건네줄 때.","Here you go.","자, 여기.","Here it is.","여기 있어.","");
  r("생활 표현","watch out","위험이나 주의를 알릴 때.","Watch out!","조심해!","Be careful.","조심해.","");
  r("생활 표현","no worries","괜찮다는 답변.","No worries.","괜찮아.","That's okay.","괜찮아.","");
  r("생활 표현","sounds good","제안에 동의할 때.","Sounds good.","좋아.","That sounds great.","그거 좋네.","");
  r("생활 표현","not yet","아직 아니라는 답.","Not yet.","아직 아니야.","I'm not ready yet.","아직 준비 안 됐어.","");
  r("전치사 · 위치","on the left","왼쪽에. on the right와 대비.","It's on the left.","왼쪽에 있어.","It's on the right.","오른쪽에 있어.","");
  r("전치사 · 위치","on the right","오른쪽에. on the left와 대비.","It's on the right.","오른쪽에 있어.","It's on the left.","왼쪽에 있어.","");
  r("전치사 · 인접","next to","~ 바로 옆에.","Sit next to me.","내 옆에 앉아.","It's right next to the door.","문 바로 옆에 있어.","right next to");
  r("전치사 · 인접","beside","~ 옆에. next to와 유사.","Sit beside me.","내 옆에 앉아.","It's beside the table.","탁자 옆에 있어.","");
  r("전치사 · 방향","in front of","~ 앞에.","It's in front of the door.","문 앞에 있어.","It's behind the door.","문 뒤에 있어.","");
  r("전치사 · 위치","behind","~ 뒤에.","It's behind the couch.","소파 뒤에 있어.","It's in front of the couch.","소파 앞에 있어.","");
  r("전치사 · 경로","across the street","길 건너편에/길을 가로질러.","It's across the street.","길 건너편에 있어.","Walk across the street.","길을 건너 걸어가.","");
  r("전치사 · 위치","on the floor","바닥 표면에.","It's on the floor.","바닥에 있어.","Put it on the floor.","바닥에 놓아.","");
  r("전치사 · 위치","on the couch","소파 위에/소파에 앉아서.","Sit on the couch.","소파에 앉아.","I'm sitting on the couch.","소파에 앉아 있어.","");
  r("전치사 · 위치","on my lap","무릎 위에.","Sit on my lap.","내 무릎에 앉아.","She's sitting on my lap.","내 무릎에 앉아 있어.","on her lap|on his lap|on their lap");
  r("전치사 · 시간","in the morning","in + 시간대: 아침에.","I go out in the morning.","아침에 나가.","I go out at night.","밤에 나가.","in the afternoon|in the evening");
  r("전치사 · 시간","at night","at night: 밤에.","I don't drive at night.","밤에 운전 안 해.","I drive in the morning.","아침에 운전해.","");
  r("전치사 · 시간","on time","정시에. in time은 늦기 전에.","We arrived on time.","제시간에 도착했어.","We got there in time.","늦기 전에 도착했어.","");
  r("전치사 · 시간","in time","늦기 전에, 필요한 시간 안에.","We got there in time.","늦기 전에 도착했어.","We arrived on time.","정시에 도착했어.","");
  r("전치사 · 수단","by car","by + 교통수단: ~을 타고/이용해.","We went by car.","차로 갔어.","We went by bus.","버스로 갔어.","by bus|by train");
  r("전치사 · 탑승","on the bus","버스 안에/탑승한 상태.","I'm on the bus.","버스 타고 있어.","I'm in the car.","차 안에 있어.","on the train");
  r("전치사 · 탑승","in the car","차 내부에 있는 상태. by car는 이동 수단.","I left it in the car.","차 안에 두고 왔어.","I went by car.","차로 갔어.","");
  r("수량 표현","a lot of","많은 + 명사.","There are a lot of toys.","장난감이 많아.","There aren't many toys.","장난감이 많지 않아.","lots of");
  r("수량 표현","a bit of","조금의 + 주로 불가산 명사.","I need a bit of time.","시간이 조금 필요해.","I need a little more time.","시간이 조금 더 필요해.","a little bit of");
  r("회화 · 완곡","kind of","약간, 어느 정도. 구어에서 완곡하게 표현.","I'm kind of tired.","좀 피곤해.","I'm a little tired.","조금 피곤해.","sort of");
  r("현재 · 존재","there is","There is + 단수/불가산; there are + 복수.","There is a box here.","여기 상자가 하나 있어.","There are two boxes here.","여기 상자가 두 개 있어.","there's|there are");
  r("조동사 · 의견","I'd say","I would say의 축약: 조심스럽게 의견이나 추정을 말함.","I'd say it's ready.","준비된 것 같아.","What would you say?","넌 뭐라고 말하겠어?","i would say");
  r("조동사 · 가능성","could be","could + 동사원형: 가능성이나 가정.","It could be a toy.","장난감일 수도 있어.","It might be a toy.","장난감일지도 몰라.","");
  r("동작 · 방향","reach for","reach for + 대상: 손을 뻗어 잡으려 하다.","She's reaching for a toy.","장난감에 손을 뻗고 있어.","He reached for his cup.","컵을 잡으려고 손을 뻗었어.","reaching for|reached for");
  r("동작 · 방향","reach toward","reach toward + 대상: ~쪽으로 손을 뻗다.","Reach toward the table.","탁자 쪽으로 손을 뻗어.","She reached toward the box.","상자 쪽으로 손을 뻗었어.","reaching toward|reaches toward|reached toward");
  r("문장 · 대조","the other","둘 중 나머지 하나를 가리킴. one ... the other.","One is red; the other is blue.","하나는 빨갛고 다른 하나는 파래.","One is open; the other is closed.","하나는 열려 있고 다른 하나는 닫혀 있어.","");
  r("전치사 · 위치","in the room","공간 안에. at은 지점/장소, on은 표면.","She's in the room.","방 안에 있어.","She's at the door.","문 앞에 있어.","");
  r("전치사 · 방향","out of","~ 밖으로, ~에서 벗어나.","Take it out of the box.","상자에서 꺼내.","Put it back in the box.","상자 안에 다시 넣어.","");
  r("전치사 · 위치","at the door","문이라는 지점에.","Someone is at the door.","문 앞에 누군가 있어.","Someone is in the room.","방 안에 누군가 있어.","");
  r("시제 · 현재진행","is leaning","be + -ing: 지금 진행 중인 동작. was/were는 과거 진행.","She is leaning forward.","앞으로 몸을 숙이고 있어.","She was leaning forward.","앞으로 몸을 숙이고 있었어.","are leaning|am leaning|was leaning|were leaning");
  r("시제 · 현재진행","is looking","be + -ing: 지금 보고 있는 동작.","She is looking at the box.","상자를 보고 있어.","She was looking at the box.","상자를 보고 있었어.","are looking|am looking|was looking|were looking");
  r("시제 · 현재진행","is holding","be + -ing: 지금 진행 중인 동작.","She is holding a cup.","컵을 들고 있어.","She held a cup.","컵을 들었어.","are holding|am holding|was holding|were holding");
  r("시제 · 현재진행","is sitting","be + -ing: 진행 중인 행동/자세.","She is sitting on the floor.","바닥에 앉아 있어.","She was sitting on the floor.","바닥에 앉아 있었어.","are sitting|am sitting|was sitting|were sitting");
 }
 private static String norm(String s){return s.replace('’','\'').toLowerCase(Locale.US);}
 private static List<Hit> raw(String text){
  if(text==null||text.isEmpty())return Collections.emptyList();
  String n=norm(text);ArrayList<Hit> all=new ArrayList<>();
  for(Rule rule:RULES)for(String f:rule.forms){
   if(f.isEmpty())continue;
   Matcher m=Pattern.compile("(?<![a-z'])"+Pattern.quote(norm(f))+"(?![a-z'])").matcher(n);
   while(m.find()){
    if(rule.query.equals("I'm going to")){
     String tail=n.substring(m.end()).trim();
     if(!tail.matches("(?s)^(?:go|come|call|take|make|get|have|do|be|see|look|try|help|stay|leave|eat|drink|sleep|buy|play|watch|read|put|open|close|meet|visit|work|ask|tell|give|find|drive|walk|run|wait|pick|start|stop|clean|cook|learn|study|travel|change|send|talk|write|say|use|need|want|move|sit|stand|hold|bring|turn)\\b.*"))continue;
    }
    all.add(new Hit(m.start(),m.end(),rule,f));
   }
  }
  return all;
 }
 private static int priority(Hit h){String t=h.rule.type;return t.startsWith("구동사")||t.startsWith("동작")||t.startsWith("생활 표현")?3:t.startsWith("시제 · 현재진행")?1:2;}
 public static List<Hit> matches(String text){
  ArrayList<Hit> all=new ArrayList<>(raw(text)),result=new ArrayList<>();
  all.sort(Comparator.comparingInt((Hit h)->-priority(h)).thenComparingInt(h->-(h.end-h.start)).thenComparingInt(h->h.start));
  for(Hit h:all){boolean clash=false;for(Hit x:result)if(h.start<x.end&&h.end>x.start){clash=true;break;}if(!clash)result.add(h);if(result.size()==48)break;}
  result.sort(Comparator.comparingInt(h->h.start));return result;
 }
 public static ArrayList<Rule> relevant(String text,int max){
  ArrayList<Rule> a=new ArrayList<>();HashSet<String> seen=new HashSet<>();
  ArrayList<Hit> all=new ArrayList<>(raw(text));all.sort(Comparator.comparingInt((Hit h)->h.start).thenComparingInt(h->-(h.end-h.start)));
  for(Hit h:all)if(seen.add(h.rule.query)){a.add(h.rule);if(a.size()>=max)break;}
  return a;
 }
 public static boolean safeQuery(String q){if(q==null)return false;String n=norm(q.trim());for(Rule r:RULES)for(String f:r.forms)if(!f.isEmpty()&&norm(f).equals(n))return true;return false;}
}
