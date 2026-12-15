package com.juhyeon.familyjournea.myvoice;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;
import org.json.*;

/** Explicit, local-only recall attempts; no automatic proficiency or pronunciation claim. */
final class ConversationPractice997 {
 static String key(String source,String question,String answer)throws Exception{
  return LivingKnowledge987.digest("v1\n"+source+"\n"+question+"\n"+answer);
 }
 static String normalize(String s){return s.trim().replace('’','\'').replaceAll("\\s+"," ").toLowerCase(Locale.ROOT);}
 static String[] forms(String subject){
  boolean third=Arrays.asList("He","She","It").contains(subject);
  String lower=subject.equals("I")?"I":subject.toLowerCase(Locale.ROOT);
  String be=subject.equals("I")?"am":third?"is":"are",doer=third?"does":"do",have=third?"has":"have";
  return new String[]{subject+" "+be+" ready.",subject+" "+(third?"feels":"feel")+" better.",subject+" "+doer+" not feel better.",cap(doer)+" "+lower+" feel better?",subject+" "+have+" been busy.",cap(have)+" "+lower+" been busy?",subject+" can go."};
 }
 static String cap(String s){return s.substring(0,1).toUpperCase(Locale.ROOT)+s.substring(1);}
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("moa_conversation997_attempts",0);}
 static JSONObject read(Context c,String id){try{return new JSONObject(prefs(c).getString(id,"{}"));}catch(Exception e){return new JSONObject();}}
 static boolean record(Context c,String id,String text,String missing,String result){
  if(text.trim().isEmpty()||!Arrays.asList("self_recall","needs_review").contains(result))return false;
  synchronized(ConversationPractice997.class){try{JSONObject old=read(c,id);
   JSONObject next=new JSONObject().put("attempt",text).put("missing",missing).put("status",result).put("count",old.optLong("count")+1).put("lastAt",System.currentTimeMillis());
   return prefs(c).edit().putString(id,next.toString()).commit();
  }catch(Exception e){return false;}}
 }
 static void drill(Activity a,LinearLayout p,String source,String prompt,String question,String answer,String ko,Consumer<String> speak,Runnable stop){
  if(answer.trim().isEmpty())return;
  final String id;try{id=key(source,question.isEmpty()?prompt:question,answer);}catch(Exception e){return;}
  VoiceSaved925.line(a,p,"먼저 듣고 답하기 · 가상 학습 예시",16);
  if(!question.trim().isEmpty()){Button listen=KnowledgeTree993.button(a,p,"질문 듣기 (합성 음성)",()->{stop.run();speak.accept(question);});listen.setEnabled(true);}
  if(!prompt.trim().isEmpty()){TextView hint=VoiceSaved925.line(a,p,prompt,14);hint.setVisibility(question.isEmpty()?View.VISIBLE:View.GONE);if(!question.isEmpty())KnowledgeTree993.button(a,p,"질문 뜻 확인 / 숨기기",()->hint.setVisibility(hint.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));}
  EditText input=new EditText(a);input.setHint("말한 내용 또는 영어 답변 직접 입력");input.setMinLines(2);p.addView(input);ConversationTutor1001.speakInput(a,p,input,stop);
  EditText missing=new EditText(a);missing.setHint("떠오르지 않은 단어 (선택, 한국어 가능)");p.addView(missing);
  JSONObject old=read(a,id);TextView status=VoiceSaved925.line(a,p,old.has("count")?"이전 자기평가 "+old.optLong("count")+"회 · "+("needs_review".equals(old.optString("status"))?"복습 필요":"회상 기록"):"아직 시도 기록 없음",14);
  if(old.has("attempt"))KnowledgeTree993.button(a,p,"이전 내 답변 불러오기",()->{input.setText(old.optString("attempt"));missing.setText(old.optString("missing"));});
  LinearLayout result=KnowledgeTree993.panel(a);result.setVisibility(View.GONE);p.addView(result);
  VoiceUnified969.clip(a,result,answer,"답변 예시 듣기",speak,stop);VoiceSaved925.line(a,result,ko,14);
  VoiceSaved925.line(a,result,"다른 자연스러운 답도 가능합니다. 직접 비교한 후 자기평가하세요. 음성·발음은 평가하지 않습니다.",13);
  KnowledgeTree993.button(a,p,"답변 예시 확인 / 숨기기",()->{stop.run();result.setVisibility(result.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);});
  for(String state:new String[]{"self_recall","needs_review"}){
   KnowledgeTree993.button(a,result,state.equals("self_recall")?"내가 떠올렸어요 · 기록":"다시 연습할래요 · 기록",()->{
    String typed=input.getText().toString(),gap=missing.getText().toString();
    if(typed.trim().isEmpty()){status.setText("실제 말한 내용이나 답변을 입력한 뒤 기록하세요.");return;}
    if(ConversationReview1001.save(a,id,source,prompt,question,answer,ko,typed,gap,state)){status.setText("기기에 자기평가 기록 저장 · "+(state.equals("needs_review")?"복습 필요":"회상 기록")+" · "+read(a,id).optLong("count")+"회 · "+ConversationReview1001.when(read(a,id).optLong("due")));}else status.setText("기록 저장 실패");
   });
  }
 }
 static void morphology(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout p=KnowledgeTree993.panel(a);VoiceSaved925.line(a,p,"같은 생각을 주어와 질문·부정에 따라 바꾸기",18);
  VoiceSaved925.line(a,p,"먼저 직접 말하고 예문을 확인하세요. be / do / have / 핵심 조동사의 차이를 반복합니다.",14);
  Spinner spinner=new Spinner(a);String[] subjects={"I","You","He","She","It","We","They"};spinner.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,subjects));p.addView(spinner);
  Spinner mode=new Spinner(a);String[] labels={"상태: 준비됐어","느낌: 좀 나아졌어","부정: 좀 나아진 것은 아니야","질문: 좀 나아졌어?","완료: 요즘 바빴어","완료 질문: 요즘 바빴어?","가능: 갈 수 있어"};mode.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,labels));p.addView(mode);
  VoiceSaved925.line(a,p,"It은 상황 또는 이미 언급된 대상에 따라 선택하세요. 모든 예문에서 사람이 아닌 it이 적절한 것은 아닙니다.",13);
  KnowledgeTree993.button(a,p,"선택한 상황 연습",()->{stop.run();String subject=subjects[spinner.getSelectedItemPosition()];int n=mode.getSelectedItemPosition();LinearLayout exercise=KnowledgeTree993.panel(a);drill(a,exercise,"morphology:"+subject+":"+n,subject+" · "+labels[n],"",forms(subject)[n],"",speak,stop);KnowledgeTree993.dialog(a,exercise,"인칭·동사 변화 연습",stop);});
  KnowledgeTree993.dialog(a,p,"기초 기능어 자동화",stop);
 }
 static void open(Activity a,String source,JSONArray data,Consumer<String> speak,Runnable stop){
  ArrayList<JSONObject> items=new ArrayList<>();for(int i=0;i<data.length();i++){JSONObject x=data.optJSONObject(i);if(x!=null&&!x.optString("question").trim().isEmpty()&&!x.optString("answer").trim().isEmpty())items.add(x);}
  if(items.isEmpty()){Toast.makeText(a,"저장된 질문·답변이 아직 없습니다.",Toast.LENGTH_SHORT).show();return;}
  LinearLayout p=KnowledgeTree993.panel(a),body=KnowledgeTree993.panel(a);TextView status=VoiceSaved925.line(a,p,"",16);p.addView(body);
  int[] index={0};Runnable render=()->{stop.run();body.removeAllViews();JSONObject x=items.get(index[0]);status.setText("질문 "+(index[0]+1)+" / "+items.size()+" · 기존 학습자료 기반");drill(a,body,source,x.optString("questionKo"),x.optString("question"),x.optString("answer"),x.optString("answerKo"),speak,stop);StudyCenter973.colorTree975(a,body);};
  KnowledgeTree993.button(a,p,"이전 질문",()->{if(index[0]>0){index[0]--;render.run();}});KnowledgeTree993.button(a,p,"다음 질문",()->{if(index[0]+1<items.size()){index[0]++;render.run();}});
  render.run();KnowledgeTree993.dialog(a,p,"질문 듣기 · 답변 · 회상 기록",stop);
 }
}
