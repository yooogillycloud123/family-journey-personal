package com.juhyeon.familyjournea.myvoice;
import java.util.*;
import java.util.regex.*;
/** Source-matched, reviewed American conversational patterns. Examples are practice, not transcripts. */
final class VoiceLesson929 {
 static final class Lesson {
  final String id,title,match,meaning,usage,example,translation,question,answer,answerKo;
  Lesson(String id,String title,String match,String meaning,String usage,String example,String translation,String question,String answer,String answerKo){this.id=id;this.title=title;this.match=match;this.meaning=meaning;this.usage=usage;this.example=example;this.translation=translation;this.question=question;this.answer=answer;this.answerKo=answerKo;}
  String detail(){return "뜻 · "+meaning+"\n실제 사용 · "+usage+"\n예문 · "+example+"\n"+translation+"\n변형 연습 · "+question+"\n정답 예시 · "+answer+"\n"+answerKo;}
 }
 static final Lesson[] RULES={
  new Lesson("i_mean","I mean","I mean","내 말은 / 그러니까","앞의 말을 정정하거나 좀 더 정확하게 설명할 때. 상대에게 비난처럼 들릴 말을 부드럽게 고칠 수도 있다. 습관적으로 모든 문장에 넣지는 않는다.","I mean, it's not that hard.","내 말은, 그렇게 어렵지 않다는 거야.","그러니까, 네 잘못이라는 뜻은 아니야.","I mean, it's not your fault.","내 말은, 네 잘못은 아니라는 거야."),
  new Lesson("you_know","you know","you know","있잖아 / 알잖아 / 그게","공유된 상황을 떠올리게 하거나 말을 이어갈 때. 반드시 상대가 실제로 안다는 뜻은 아니다. Do you know ...?라는 질문과 다르다.","You know, it takes time.","알다시피 시간이 걸려.","있잖아, 우리 모두 실수하잖아.","You know, we all make mistakes.","있잖아, 우리 모두 실수하잖아."),
  new Lesson("right_tag","..., right\\u003f","right\\s*\\?","그렇지? / 맞지?","상대의 동의나 확인을 구하는 짧은 말. 문장 끝에서 상승 억양이면 확인 질문, 하강 억양이면 동의를 기대하는 말이 될 수 있다.","You're coming with us, right?","우리랑 같이 가는 거지?","내일 쉬는 거 맞지?","You're off tomorrow, right?","내일 쉬는 거 맞지?"),
  new Lesson("go_ahead","Go ahead","go ahead","어서 해 / 먼저 해 / 해도 돼","허락하거나 상대가 말하거나 행동하도록 격려할 때. 명령처럼 강요하기보다 자연스럽게 차례를 넘기는 표현이다.","Go ahead and tell me.","어서 말해 봐.","먼저 먹어도 돼.","Go ahead and eat.","먼저 먹어도 돼."),
  new Lesson("like_you_to","I'd like you to + 동사","I['’]d like you to","네가 ~해 줬으면 좋겠어","I want you to보다 부드럽게 요청할 수 있다. to 뒤에는 동사원형을 쓰며, 관계와 억양에 따라 지시처럼 들릴 수도 있다.","I'd like you to try again.","네가 다시 해 봤으면 좋겠어.","네가 동생을 도와줬으면 좋겠어.","I'd like you to help your sister.","네가 동생을 도와줬으면 좋겠어."),
  new Lesson("like_to","I'd like to + 동사","I['’]d like to","~하고 싶어요","원하는 행동을 정중하게 말할 때. I like to는 평소 좋아하는 습관을 뜻할 수 있어 구분한다.","I'd like to ask you something.","뭐 하나 물어보고 싶어요.","잠깐 쉬고 싶어요.","I'd like to take a break.","잠깐 쉬고 싶어요."),
  new Lesson("sounds_like","It sounds like ...","sounds? (?:more )?like","~인 것처럼 들려","들은 말이나 정보를 바탕으로 인상을 설명할 때. 단정하지 않고 추측을 전달하는 데 유용하다.","It sounds like you're upset.","속상한 것 같네.","네가 피곤한 것 같아.","It sounds like you're tired.","네가 피곤한 것 같아."),
  new Lesson("say_like_that","say it like that","say (?:it|that) like that","그렇게 말하다","말의 내용뿐 아니라 말투나 표현 방식도 가리킨다. 상대를 탓하기보다 자신의 표현을 돌아볼 때 쓸 수 있다.","I shouldn't have said it like that.","그렇게 말하지 말았어야 했어.","그런 뜻으로 말한 건 아니야.","I didn't mean it like that.","그런 뜻으로 말한 건 아니야."),
  new Lesson("shouldnt","shouldn't + 동사","shouldn['’]t\\s+[a-z]+","~하면 안 되겠다 / ~하지 않는 게 좋겠다","조언이나 자기 판단을 나타낸다. 과거 후회는 shouldn't have + 과거분사로 표현한다.","We shouldn't rush.","우리 서두르지 않는 게 좋겠어.","그렇게 말하면 안 되겠어.","I shouldn't say that.","그렇게 말하면 안 되겠어."),
  new Lesson("if_i","If I ..., ...","if I\\s+[a-z]+","내가 ~하면 / ~할 경우","가능한 상황과 그 결과를 연결한다. 일반적인 미래 조건에서는 if절에 현재형을 쓸 수 있다.","If I say it that way, it sounds rude.","내가 그렇게 말하면 무례하게 들려.","내가 지금 가면 늦지 않을 거야.","If I leave now, I won't be late.","내가 지금 출발하면 늦지 않을 거야."),
  new Lesson("right_now","right now","right now","바로 지금","현재 순간이나 당장의 필요를 강조한다. now보다 지금이라는 의미가 강할 수 있다.","I'm busy right now.","나 지금 바빠.","지금은 이야기할 수 없어.","I can't talk right now.","지금은 이야기할 수 없어."),
  new Lesson("what_saying","what I'm saying","what (?:I['’]m|you['’]re) saying","내가/네가 말하는 내용","what절은 말하고 있는 내용 전체를 가리킨다. 상대의 뜻을 확인하거나 오해를 풀 때 자주 활용할 수 있다.","Do you get what I'm saying?","내가 무슨 말 하는지 알겠어?","네가 하는 말은 이해해.","I get what you're saying.","네가 하는 말은 이해해."),
  new Lesson("exactly_as","exactly as ...","exactly as (?:I|you) say it","말하는 그대로","as는 여기서 ~하는 방식대로라는 뜻이다. 지시를 그대로 따르거나 표현을 정확히 전달할 때 쓴다.","Do it exactly as I showed you.","내가 보여 준 그대로 해 봐.","내가 말한 그대로 써 줘.","Write it exactly as I said it.","내가 말한 그대로 써 줘."),
  new Lesson("asleep","be asleep","(?:are|is|was|were) asleep","잠들어 있다","asleep은 잠이 든 상태, fall asleep은 잠드는 순간이다. be sleeping은 자고 있는 행동에 초점을 둔다.","The kids are asleep.","아이들이 잠들어 있어.","아기가 방금 잠들었어.","The baby just fell asleep.","아기가 방금 잠들었어."),
  new Lesson("going_to","be going to + 동사","(?:am|is|are|I['’]m|you['’]re|we['’]re|they['’]re|he['’]s|she['’]s|it['’]s)\\s*going to\\s+(?:do|get|go|make|eat|call|try|have|take|tell|say|help|play|leave|see|start)\\b","~할 거야","계획이나 예상에 쓴다. 일상 회화에서는 gonna로 축약할 수 있지만 장소로 이동하는 going to에는 적용하지 않는다.","I'm gonna call you later.","나중에 전화할게.","이제 저녁 먹을 거야.","I'm gonna eat dinner now.","이제 저녁 먹을 거야."),
  new Lesson("want_to","want to + 동사","want to\\s+[a-z]+","~하고 싶다","일상 대화에서 want to는 wanna처럼 들릴 수 있다. 정식 글에서는 want to를 유지한다.","Do you wanna play?","놀고 싶어?","뭐 좀 먹고 싶어?","Do you wanna eat something?","뭐 좀 먹고 싶어?"),
  new Lesson("have_been","have been + -ing","(?:I['’]ve|we['’]ve|you['’]ve|have|has) been\\s+[a-z]+ing","계속 ~해 왔다","과거부터 이어지는 행동을 말한다. 단순 과거와 달리 지금까지의 과정에 초점을 둔다.","I've been trying to learn English.","계속 영어를 배우려고 노력해 왔어.","계속 너를 기다리고 있었어.","I've been waiting for you.","계속 너를 기다리고 있었어.")
 };
 static ArrayList<Lesson> find(String en){ArrayList<Lesson> a=new ArrayList<>();if(en==null)return a;for(Lesson l:RULES)if(Pattern.compile("(?<![A-Za-z])(?:"+l.match+")(?![A-Za-z])",Pattern.CASE_INSENSITIVE).matcher(en).find())a.add(l);return a;}
}
