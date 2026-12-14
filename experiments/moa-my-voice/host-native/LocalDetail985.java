package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import com.juhyeon.familyjourney.MyVoiceRecorderService;

/** Explicit local-only enrichment of existing study cards; no remote requests or silent reprocessing. */
final class LocalDetail985 {
 private static final ExecutorService WORK=Executors.newSingleThreadExecutor();
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  stop.run();LinearLayout r=new LinearLayout(a);r.setOrientation(1);
  VoiceSaved925.line(a,r,"기존 문장과 어휘를 유지한 채 부족한 표현·문법 설명을 기기 내 모델로 추가합니다. 기존 4B 로컬 모델이 필요하며, 한 번에 선택한 표현을 검증해 저장합니다. 출력 한계를 넘는 경우 기존 자료는 그대로 보존됩니다.",15);
  EditText q=new EditText(a);q.setSingleLine(true);q.setHint("기존 문장 · 영어 · 한글 검색");r.addView(q);Button filter=new Button(a);filter.setText("검색");r.addView(filter);
  LinearLayout list=new LinearLayout(a);list.setOrientation(1);r.addView(list);
  Runnable populate=()->{list.removeAllViews();try{
   JSONArray rows=HostStudy.cards(a);String query=q.getText().toString().trim().toLowerCase(Locale.ROOT);
   int count=0;
   for(int i=0;i<rows.length();i++){
    JSONObject card=rows.getJSONObject(i);String ko=card.optString("korean"),en=card.optString("spoken");
    if(!(ko+" "+en).toLowerCase(Locale.ROOT).contains(query))continue;count++;
    Button b=new Button(a);b.setAllCaps(false);b.setText((VoiceLesson957.missing(card)?"상세 보완 필요 · ":"상세 "+VoiceLesson957.valid(card).length()+"개 · ")+en);list.addView(b);b.setOnClickListener(v->choose(a,card,speak,stop));
   }if(count==0)VoiceSaved925.line(a,list,"검색 결과 없음",15);
  }catch(Exception e){VoiceSaved925.line(a,list,"기존 자료 읽기 실패",15);}StudyCenter973.colorTree975(a,list);};
  filter.setOnClickListener(v->populate.run());populate.run();StudyCenter973.colorTree975(a,r);
  ScrollView sc=new ScrollView(a);sc.addView(r);AlertDialog d=new AlertDialog.Builder(a).setTitle("기기 내 상세 학습 보완").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
 static void choose(Activity a,JSONObject card,Consumer<String> speak,Runnable stop){
  String en=card.optString("spoken"),ko=card.optString("korean");LinearLayout r=new LinearLayout(a);r.setOrientation(1);
  VoiceSaved925.line(a,r,en,17);VoiceSaved925.line(a,r,ko,15);
  TextView state=VoiceSaved925.line(a,r,"현재 상세 설명 "+VoiceLesson957.valid(card).length()+"개 · 원문에 있는 표현을 선택",14);
  LinkedHashSet<String> choices=new LinkedHashSet<>();
  for(String line:card.optString("pattern").split("\\r?\\n")){int i=line.indexOf('=');if(i>0){String candidate=line.substring(0,i).trim();if(candidate.length()<=120&&VoiceLesson957.anchor(en,candidate))choices.add(candidate);}}
  if(en.length()<=120)choices.add(en);
  EditText source=new EditText(a);source.setHint("원문 속 영어 표현을 직접 선택·입력");r.addView(source);
  for(String x:choices){Button pick=new Button(a);pick.setText(x);r.addView(pick);pick.setOnClickListener(v->source.setText(x));}
  Button gen=new Button(a);gen.setText("선택 표현의 상황·이미지·문법 보완");r.addView(gen);
  gen.setOnClickListener(v->{
   String excerpt=source.getText().toString().trim();
   if(!VoiceLesson957.anchor(en,excerpt)||excerpt.length()>120||en.length()>600){state.setText("원문 그대로인 120자 이내 표현 및 600자 이내 문장만 처리할 수 있습니다.");return;}
   if(!HostOfflineEnglish.installed(a)){state.setText("기존 고급 설정의 기기 내 영어 모델을 먼저 설치하세요.");return;}
   if(MyVoiceRecorderService.isSessionBusy941()){state.setText("녹음·음성 비서 종료 후 실행하세요.");return;}
   android.app.ActivityManager.MemoryInfo mem=new android.app.ActivityManager.MemoryInfo();a.getSystemService(android.app.ActivityManager.class).getMemoryInfo(mem);
   if(mem.lowMemory||mem.availMem<3500L*1024*1024){state.setText("기기 메모리 부족 · 기존 자료 보존");return;}
   Context c=a.getApplicationContext();gen.setEnabled(false);state.setText("기기 내 설명 생성 중 · 인터넷 전송 없음");
   WORK.execute(()->{try{JSONObject lesson=HostOfflineEnglish.detail985(c,en,excerpt);int n=HostStudy.mergeLocalDetail985(c,ko,en,lesson);
    a.runOnUiThread(()->{if(a.isDestroyed())return;gen.setEnabled(true);state.setText("검증 및 저장 완료 · 상세 "+n+"개");VoiceSaved925.line(a,r,lesson.optString("usage"),15);VoiceUnified969.clip(a,r,lesson.optString("example"),"예문 듣기",speak,stop);});
   }catch(Exception|LinkageError e){a.runOnUiThread(()->{if(a.isDestroyed())return;gen.setEnabled(true);state.setText("보완 실패 · "+LivingTutor985.safe(e)+" · 기존 자료 보존");});}});
  });
  StudyCenter973.colorTree975(a,r);ScrollView sc=new ScrollView(a);sc.addView(r);AlertDialog d=new AlertDialog.Builder(a).setTitle("원문 표현 보완").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
}
