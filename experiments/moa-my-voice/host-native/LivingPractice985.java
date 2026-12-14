package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;

/** Scenario-first recall: all cards available, no forced lesson quota. */
final class LivingPractice985 {
 private static final String[][] ITEMS={
 {"시제","매일 아침 아이에게 밥을 먹이는 습관을 말한다.","I feed her every morning.","반복되는 사실을 통째로 본다. feed는 먹이를 주거나 식사를 먹여 주는 행동."},
 {"시제","지금 전화가 왔고, 나는 아이에게 밥을 먹이고 있다.","I'm feeding her right now.","지금 진행되는 장면 안을 바라본다."},
 {"시제","배우자가 아이에게 다시 밥을 줄지 묻는다. 이미 먹였다고 답한다.","I've already fed her.","이전 사건이 현재의 결정과 연결된다. 미국 일상에서는 I already fed her도 자연스럽다."},
 {"시제","아이가 잘 먹지 않아 20분째 먹이고 있다.","I've been feeding her for twenty minutes.","현재까지 이어지는 활동과 소요 시간에 관심이 있다."},
 {"시제","아침 7시에 아이에게 밥을 먹인 일을 이야기한다.","I fed her at seven.","특정 과거 사건을 말한다."},
 {"시제","배우자가 전화했을 때 아이에게 밥을 먹이고 있었다.","I was feeding her when you called.","과거 사건을 기준으로 진행 중이던 장면."},
 {"시제","배우자가 귀가했을 때는 이미 아이가 식사를 마친 상태였다.","I'd already fed her when you got home.","귀가라는 과거 기준점보다 앞선 행동."},
 {"시제","전화가 왔을 때 10분째 아이에게 밥을 먹이고 있었다.","I'd been feeding her for ten minutes when you called.","과거 기준까지 지속된 과정."},
 {"시제","집에 도착한 뒤 내가 아이에게 밥을 먹이겠다고 한다.","I'll feed her when we get home.","미래의 의지와 결정."},
 {"시제","저녁 6시 무렵에는 아이에게 밥을 먹이고 있을 거라고 말한다.","I'll be feeding her around six.","미래의 특정 시간 안에서 진행 중일 활동."},
 {"시제","저녁 7시까지 아이에게 밥을 먹여 놓겠다고 한다.","I'll have fed her by seven.","미래 기준점까지 완료될 사건."},
 {"시제","저녁 7시가 되면 아이에게 밥을 먹인 지 30분이 된다고 한다.","By seven, I'll have been feeding her for thirty minutes.","미래 기준까지 이어진 활동의 길이. 일상에서는 간단히 It's going to take half an hour 등 문맥에 맞는 표현도 쓴다."},
 {"시제","어제 아이에게 밥을 먹였는지 물어본다.","Did you feed her yesterday?","did에 과거가 있으므로 feed 원형을 쓴다."},
 {"시제","지금까지 아이가 식사를 했는지 확인한다.","Has she eaten yet?","현재까지의 식사 여부에 초점. Did she eat yet?도 미국 일상에서 자연스럽다."},
 {"시제","오늘 아침에는 커피를 마시지 않았다고 말한다.","I didn't drink coffee this morning.","didn't 뒤에는 drank가 아닌 drink."},
 {"조동사","가족에게 문을 닫아 달라고 부탁한다.","Can you close the door?","친근한 부탁. 억양과 관계에 따라 정중함이 달라진다."},
 {"조동사","낯선 사람에게 잠시 기다려 달라고 조심스럽게 부탁한다.","Could you wait a moment?","과거 능력이 아니라 심리적 거리를 이용한 부탁."},
 {"조동사","지금 아이가 잠들었을지도 모른다고 추측한다.","She might be asleep.","가능성을 열어 둔다."},
 {"조동사","불이 꺼지고 조용한 집을 보며 가족이 잠들었을 거라고 강하게 추측한다.","They must be asleep.","관찰에 근거한 강한 추론. 여기서는 의무가 아니다."},
 {"조동사","물건을 사기 전에 확인했어야 했다고 후회한다.","I should've checked before buying it.","이전 행동에 대한 현재의 후회·평가."},
 {"조동사","지금 외출할 필요는 없다고 안심시킨다.","You don't have to go out now.","의무가 없음. You mustn't go out은 금지라는 다른 의미."},
 {"조동사","이제 출발할 시간이라 상대방에게 권한다.","We should get going.","해야 한다는 강한 명령보다 바람직한 선택을 제안."},
 {"조동사","날씨가 좋으면 밖에 나가겠다는 의도를 말한다.","We might go out if the weather's nice.","미래 계획을 확정하지 않고 가능성을 남긴다."},
 {"문법","처음 본 강아지가 계속 따라왔다고 이야기한다.","I saw a dog, and the dog followed me.","처음 등장하는 대상 a에서 알려진 대상 the로 이동."},
 {"문법","어제 산 유모차를 가리켜 알려준다.","That's the stroller we bought yesterday.","기본 명사 뒤에서 대상의 범위를 좁힌다."},
 {"문법","아이의 현재 수면 여부를 모른다고 한다.","I don't know if she's asleep.","질문의 내용 전체가 know의 대상."},
 {"문법","커피를 사려고 잠깐 멈췄다고 말한다.","I stopped to get some coffee.","부정사는 멈춘 목적."},
 {"문법","커피 마시는 습관을 그만뒀다고 말한다.","I stopped drinking coffee.","동명사는 중단한 활동."},
 {"문법","배송이 완료됐다는 사실만 전달한다.","My order was delivered this morning.","행위자보다 결과에 초점."},
 {"문법","시간이 더 있으면 같이 가겠다는 아쉬움을 말한다.","If I had more time, I'd go with you.","현재 사실과 떨어진 가정."},
 {"문법","미리 알았다면 전화했을 것이라고 말한다.","If I'd known, I would've called you.","과거 실제와 다른 가능성을 돌아본다."},
 {"문법","상대가 집에 도착하면 전화해 달라고 한다.","Call me when you get home.","미래라도 시간 부사절에는 현재형이 자연스럽다."},
 {"문법","가방 위치를 상대가 아는지 물어본다.","Do you know where my bag is?","간접의문문은 의문사 뒤에 주어와 동사."},
 {"문법","아이가 혼자 했다는 것을 강조한다.","She did it herself.","행동의 독립성을 강조."},
 {"어휘","설명을 듣고 이해했다고 자연스럽게 반응한다.","I get it.","이해하지 못한 상태에서 이해한 상태로 도달. 문맥에 따라 I see도 가능."},
 {"어휘","지금 피곤해지는 중이라고 한다.","I'm getting tired.","get의 상태 변화 용법."},
 {"어휘","5시에 아이를 데리러 가겠다고 한다.","I'll pick her up at five.","pick up은 물건을 줍는 것뿐 아니라 사람을 데리러 가는 상황에도 쓰인다."},
 {"어휘","실제로는 계획과 달리 결국 집에 있었다고 말한다.","We ended up staying home.","예상과 과정 끝에 도달한 결과."},
 {"어휘","힘든 상황을 함께 헤쳐 나갈 것이라고 격려한다.","We'll get through this.","through는 어려움을 통과해 나오는 이미지."},
 {"어휘","좀 더 생각한 뒤 결정하겠다고 한다.","I'll think it over.","over는 대상을 여러 측면에서 검토하는 관용적 표현."},
 {"어휘","감당해야 할 일이 많아 벅차다고 한다.","I'm feeling overwhelmed.","많은 요구나 감정에 압도된 상태."},
 {"발음","그들이 곧 도착할 거라고 말한다.","They'll be here soon.","they'll의 /ðeɪl/은 연결 발화에서 /ðəl/처럼 약해질 수 있다. 합성 예문은 실제 원어민 원본이 아니다."},
 {"발음","오늘 무엇을 할 예정인지 묻는다.","What are you going to do today?","going to는 미래 의미에서 gonna처럼 약화될 수 있다. 원문 철자는 그대로 유지한다."},
 {"발음","아까 전화했는지 묻는다.","Did you call earlier?","did you에서 /d/와 /j/가 이어져 /dʒ/에 가깝게 들릴 수 있다."}};
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setPadding(18,12,18,12);
  SharedPreferences p=a.getSharedPreferences("moa_living_practice985",0);
  VoiceSaved925.line(a,root,"상황을 보고 영어를 먼저 말하세요. 정답은 가능한 자연스러운 표현의 예시이며 유일한 정답이 아닙니다. 복습 여부는 스스로 평가합니다.",15);
  Spinner sp=new Spinner(a);String[] categories={"전체","시제","조동사","문법","어휘","발음"};sp.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,categories));root.addView(sp);
  CheckBox due=new CheckBox(a);due.setText("복습 예정만 보기");root.addView(due);
  LinearLayout list=new LinearLayout(a);list.setOrientation(1);root.addView(list);
  Runnable refresh=()->{
   list.removeAllViews();String cat=String.valueOf(sp.getSelectedItem());long now=System.currentTimeMillis();
   for(int i=0;i<ITEMS.length;i++){String[] v=ITEMS[i];if(!"전체".equals(cat)&&!cat.equals(v[0]))continue;
    final String id;try{id=HostStudy.hash(v[0]+"\n"+v[1]+"\n"+v[2]);}catch(Exception e){VoiceSaved925.line(a,list,"복습 식별자 생성 실패 · "+v[0],14);continue;}if(due.isChecked()&&p.getLong(id+"_due",0)>now)continue;
    LinearLayout card=VoiceDashboard959.section961(a,list,v[0],false);VoiceSaved925.line(a,card,v[1],16);
    LinearLayout reveal=new LinearLayout(a);reveal.setOrientation(1);card.addView(reveal);VoiceUnified969.clip(a,reveal,v[2],"예문 듣기 · 따라 말하기",speak,stop);VoiceSaved925.line(a,reveal,v[3],15);reveal.setVisibility(View.GONE);
    Button show=new Button(a);show.setText("가능한 표현과 관점 보기");card.addView(show);show.setOnClickListener(x->reveal.setVisibility(View.VISIBLE));
    for(boolean known:new boolean[]{true,false}){Button b=new Button(a);b.setText(known?"혼자 말했어요":"다시 연습");card.addView(b);b.setOnClickListener(x->{int level=known?Math.min(5,p.getInt(id+"_level",0)+1):0;long next=System.currentTimeMillis()+(known?new long[]{0,1,3,7,14,30}[level]*86400000L:600000L);if(p.edit().putInt(id+"_level",level).putLong(id+"_due",next).commit()){card.setVisibility(View.GONE);}else Toast.makeText(a,"복습 기록 저장 실패",0).show();});}
   }
   if(list.getChildCount()==0)VoiceSaved925.line(a,list,"해당 복습 자료가 없습니다.",15);
   StudyCenter973.colorTree975(a,list);
  };
  sp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int i,long id){refresh.run();}public void onNothingSelected(AdapterView<?> p){}});
  due.setOnCheckedChangeListener((b,c)->refresh.run());refresh.run();
  ScrollView sc=new ScrollView(a);sc.addView(root);StudyCenter973.colorTree975(a,root);AlertDialog d=new AlertDialog.Builder(a).setTitle("실제 상황에서 말하기 · 간격 복습").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
}
