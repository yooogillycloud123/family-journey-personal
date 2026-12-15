package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.widget.*;import java.util.*;import java.util.function.Consumer;import org.json.*;
final class KnowledgeUi987 {
 static boolean exact(Activity a,LinearLayout result,TextView status,String en,String ko,String source,Consumer<String> speak,Runnable stop){
  try{LivingKnowledge987.Sense hit=LivingKnowledge987.exact(a,en,ko,source);if(hit!=null){show(a,result,status,en,ko,source,hit,speak,stop);return true;}JSONObject cached=KnowledgeAuto989.cached(a,en,ko,source);if(cached!=null){LivingDetail985.render(a,result,status,en,ko,source,cached,speak,stop,true);return true;}return false;}
  catch(Exception e){status.setText("저장소 확인 실패: "+e.getMessage());return true;}
 }
 static void search(Activity a,LinearLayout result,TextView status,String en,String ko,String source,Consumer<String> speak,Runnable stop){
  if(!VoiceLesson957.anchor(en,source)){status.setText("원문 속 표현을 먼저 선택하세요.");return;}
  if(exact(a,result,status,en,ko,source,speak,stop))return;
  EditText term=new EditText(a);term.setSingleLine(true);term.setText(source);term.setHint("원형으로 검색: turn down");
  new AlertDialog.Builder(a).setTitle("표현 원형 또는 의미 검색").setView(term).setNegativeButton("취소",null).setPositiveButton("검색",(d,w)->{
   try{LivingKnowledge987.seed(a);List<LivingKnowledge987.Sense> matches=LivingKnowledge987.list(a,term.getText().toString());if(matches.isEmpty()){status.setText("일치하는 지식 없음 · 새 의미 생성 가능");return;}
    String[] labels=new String[matches.size()];for(int i=0;i<labels.length;i++)labels[i]=matches.get(i).expression+" · "+matches.get(i).meaning;
    new AlertDialog.Builder(a).setTitle("현재 문맥과 같은 의미만 선택").setItems(labels,(z,i)->{try{show(a,result,status,en,ko,source,matches.get(i),speak,stop);}catch(Exception e){status.setText("재사용 실패: "+e.getMessage());}}).setNeutralButton("맞는 의미 없음",(z,i)->status.setText("새 의미 생성 버튼을 사용하세요. 기존 의미는 보존됩니다.")).show();
   }catch(Exception e){status.setText("검색 실패: "+e.getMessage());}
  }).show();
 }
 static void show(Activity a,LinearLayout result,TextView status,String en,String ko,String source,LivingKnowledge987.Sense s,Consumer<String> speak,Runnable stop)throws Exception{
  JSONObject x=s.forSource(en,source);stop.run();result.removeAllViews();LivingKnowledge987.display(a,result,s,speak,stop);
  Button use=new Button(a);use.setText("현재 문맥과 같은 의미 확인 · 연결");result.addView(use);
  use.setOnClickListener(v->{try{LivingKnowledge987.link(a,s,en,ko,source);status.setText("기존 의미 연결 완료 · AI 호출 없음");if(!ko.isEmpty())try{HostStudy.addLesson985(a,ko,en,x);}catch(Exception e){status.setText("지식 연결 완료 · 원본 카드 직접 추가 불가: "+e.getMessage());}}catch(Exception e){status.setText("연결 실패: "+e.getMessage());}});
  status.setText("기존 지식 · 문맥에 맞는지 확인 (AI 호출 없음)");StudyCenter973.colorTree975(a,result);
 }
 static void register(Activity a,TextView status,String en,String ko,String source,JSONObject x){
  LinearLayout fields=new LinearLayout(a);fields.setOrientation(1);fields.setPadding(16,12,16,12);
  EditText term=new EditText(a);term.setSingleLine(true);term.setHint("원형 또는 구동사");term.setText(x.optString("title"));fields.addView(term);
  EditText meaning=new EditText(a);meaning.setHint("이 문맥의 구별되는 의미");meaning.setText(x.optString("meaning"));fields.addView(meaning);
  VoiceSaved925.line(a,fields,"설명·예문이 다른 상황에도 적용되는지 확인하세요. 같은 의미는 기존 검색으로 연결하세요. 개인 원문이나 개인정보는 공통 지식에 저장하지 마세요.",14);
  String[] kinds={"자동 개념 도식","비활성 → 활성","활성 → 비활성","높음 → 낮음","제안 → 거절","획득","상태 변화","목적지 도달","안 → 밖","내부 위치","표면 접촉","방향 전환"};
  String[] ids={"","off_on","on_off","high_low","offer_no","acquire","change","arrive","inside_out","inside","contact","direction"};
  Spinner spinner=new Spinner(a);spinner.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,kinds));fields.addView(spinner);
  new AlertDialog.Builder(a).setTitle("새 의미 확인 및 영구 등록").setView(fields).setNegativeButton("취소",null).setPositiveButton("등록",(d,w)->{
   try{String label=term.getText().toString().trim(),sense=meaning.getText().toString().trim();JSONObject reusable=new JSONObject(x.toString()).put("title",label).put("meaning",sense).put("source",label);
    LivingKnowledge987.Sense saved=LivingKnowledge987.save(a,label,sense,reusable,ids[spinner.getSelectedItemPosition()],"user-reviewed-local");
    LivingKnowledge987.link(a,saved,en,ko,source);status.setText("의미 저장 및 문맥 연결 완료 · 기존 의미 덮어쓰기 없음");
   }catch(Exception e){status.setText("의미 등록 실패: "+e.getMessage());}
  }).show();
 }
}
