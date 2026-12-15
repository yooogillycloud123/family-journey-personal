package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;
import org.json.*;

/** Recall schedule based only on recorded self-assessments, not AI generation or proficiency. */
final class ConversationReview1001 {
 static final long[] DAYS={0,1,3,7,14,30,60};
 static final String OPT="include_recall_metadata1001";
 static boolean good(String state){return "self_recall".equals(state);}
 static int nextLevel(int prior,String state){return good(state)?Math.min(6,Math.max(0,prior)+1):0;}
 static long due(long now,int level){return now+(level==0?600000L:DAYS[level]*86400000L);}
 static boolean validId(String id){return id.matches("[a-f0-9]{64}");}
 static SharedPreferences prefs(Context c){return ConversationPractice997.prefs(c);}
 static boolean save(Context c,String id,String source,String prompt,String question,String answer,String ko,String typed,String missing,String state){
  if(!validId(id)||typed.trim().isEmpty()||!Arrays.asList("self_recall","needs_review").contains(state))return false;
  if(typed.length()>12000||missing.length()>12000||source.length()>4000||prompt.length()>12000||question.length()>12000||answer.length()>12000||ko.length()>12000)return false;
  synchronized(ConversationReview1001.class){try{
   JSONObject old=ConversationPractice997.read(c,id);long now=System.currentTimeMillis();int level=nextLevel(old.optInt("level",0),state);
   JSONObject row=new JSONObject(old.toString()).put("source",source).put("prompt",prompt).put("question",question).put("answer",answer).put("ko",ko).put("attempt",typed).put("missing",missing).put("status",state).put("count",Math.max(0L,old.optLong("count"))+1).put("lastAt",now).put("level",level).put("due",due(now,level));
   boolean saved=prefs(c).edit().putString(id,row.toString()).commit();if(saved&&enabled(c))KnowledgeSync989.schedule(c);return saved;
  }catch(Exception e){return false;}}
 }
 static boolean detailState(Context c,String id,String status){
  if(!validId(id)||!Arrays.asList("candidate","pending").contains(status))return false;
  synchronized(ConversationReview1001.class){try{JSONObject x=ConversationPractice997.read(c,id);if(!x.has("attempt"))return false;x.put("detailStatus",status);return prefs(c).edit().putString(id,x.toString()).commit();}catch(Exception e){return false;}}
 }
 static boolean enabled(Context c){return KnowledgeSync989.prefs(c).getBoolean(OPT,false);}
 static void settings(Activity a){boolean on=enabled(a);new AlertDialog.Builder(a).setTitle("회화 복습 기록 동기화").setMessage((on?"현재 사용 중":"현재 사용 안 함")+"\n기존 선택한 공유 문서 폴더에 질문 식별 해시·자기평가 단계·복습 예정 시각만 저장합니다. 원문, 답변, 부족 표현, 녹음, 개인 정보는 동기화하지 않습니다. 다른 기기에 같은 학습 질문이 있어야 연결됩니다.").setNegativeButton("닫기",null).setPositiveButton(on?"동기화 끄기":"동기화 켜기",(d,w)->{KnowledgeSync989.prefs(a).edit().putBoolean(OPT,!on).commit();if(!on)KnowledgeSync989.schedule(a);}).show();}
 static JSONArray exportMetadata(Context c)throws Exception{
  JSONArray out=new JSONArray();if(!enabled(c))return out;
  synchronized(ConversationReview1001.class){TreeSet<String> keys=new TreeSet<>(prefs(c).getAll().keySet());for(String id:keys){if(!validId(id))continue;JSONObject x=ConversationPractice997.read(c,id);if(!x.has("level")||!x.has("due")||!x.has("lastAt"))continue;
   out.put(new JSONObject().put("id",id).put("level",x.getInt("level")).put("due",x.getLong("due")).put("updated",x.getLong("lastAt")).put("status",x.optString("status")));}}
  return out;
 }
 static void mergeMetadata(Context c,JSONArray data)throws Exception{
  if(!enabled(c)||data==null)return;if(data.length()>50000)throw new java.io.IOException("RECALL_LIMIT");
  synchronized(ConversationReview1001.class){long now=System.currentTimeMillis();Map<String,JSONObject> checked=new LinkedHashMap<>();
   for(int i=0;i<data.length();i++){JSONObject x=data.getJSONObject(i);String id=x.getString("id"),state=x.getString("status");int level=x.getInt("level");long at=x.getLong("updated"),when=x.getLong("due");
    if(!validId(id)||level<0||level>6||at<0||at>now+86400000L||when<at||when>at+61L*86400000L||!Arrays.asList("self_recall","needs_review").contains(state))throw new java.io.IOException("RECALL_INVALID");
    JSONObject old=checked.get(id);if(old==null||at>old.getLong("updated"))checked.put(id,x);}
   SharedPreferences.Editor e=prefs(c).edit();for(Map.Entry<String,JSONObject> pair:checked.entrySet()){String id=pair.getKey();JSONObject x=pair.getValue(),old=ConversationPractice997.read(c,id);if(x.getLong("updated")<=old.optLong("lastAt",0))continue;
    old.put("level",x.getInt("level")).put("due",x.getLong("due")).put("lastAt",x.getLong("updated")).put("status",x.getString("status"));e.putString(id,old.toString());}
   if(!e.commit())throw new java.io.IOException("RECALL_SAVE");
  }
 }
 static String when(long t){return t<=System.currentTimeMillis()?"지금 복습":new java.text.SimpleDateFormat("MM/dd HH:mm",Locale.KOREA).format(new Date(t));}
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout root=KnowledgeTree993.panel(a);TextView status=VoiceSaved925.line(a,root,"",16);
  Spinner filter=new Spinner(a);filter.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,new String[]{"복습 예정","전체 기록","부족 표현 있는 기록","상세 표현 보완 필요"}));root.addView(filter);
  LinearLayout rows=KnowledgeTree993.panel(a);root.addView(rows);
  Runnable render=()->{rows.removeAllViews();ArrayList<JSONObject> data=new ArrayList<>();int remote=0;long now=System.currentTimeMillis();
   for(String id:prefs(a).getAll().keySet()){if(!validId(id))continue;JSONObject x=ConversationPractice997.read(a,id);if(x.optString("answer").isEmpty()){remote++;continue;}data.add(x);}
   data.sort(Comparator.comparingLong(x->x.optLong("due",0)));int count=0;for(JSONObject x:data){if(x.optLong("due",0)<=now)count++;}status.setText("연결된 복습 "+data.size()+"개 · 지금 "+count+"개"+(remote>0?" · 원문 연결 전 기록 "+remote+"개":""));
   int shown=0;for(JSONObject x:data){int f=filter.getSelectedItemPosition();if(f==0&&x.optLong("due",0)>now||f==2&&x.optString("missing").trim().isEmpty()||f==3&&!"pending".equals(x.optString("detailStatus")))continue;shown++;
    String label=x.optString("question",x.optString("prompt"));if(label.isEmpty())label=x.optString("prompt");String title=VoiceDashboard959.shortText(label,75)+" · "+when(x.optLong("due",0))+("pending".equals(x.optString("detailStatus"))?" · 상세 보완":"");
    KnowledgeTree993.button(a,rows,title,()->{stop.run();LinearLayout p=KnowledgeTree993.panel(a);ConversationPractice997.drill(a,p,x.optString("source"),x.optString("prompt"),x.optString("question"),x.optString("answer"),x.optString("ko"),speak,stop);KnowledgeTree993.button(a,p,"원문 표현·문법 / 새 의미 보완",()->{stop.run();LivingDetail985.open(a,x.optString("answer"),x.optString("ko"),"",speak,stop);});KnowledgeTree993.dialog(a,p,"회상 복습",stop);});
   }if(shown==0)VoiceSaved925.line(a,rows,"선택한 조건에 해당하는 실제 기록이 없습니다.",14);StudyCenter973.colorTree975(a,rows);
  };
  KnowledgeTree993.button(a,root,"복습 목록 새로 읽기",render);KnowledgeTree993.button(a,root,"복습 메타데이터 동기화 설정",()->settings(a));
  filter.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(android.widget.AdapterView<?> p,android.view.View v,int i,long id){render.run();}public void onNothingSelected(android.widget.AdapterView<?> p){}});
  render.run();KnowledgeTree993.dialog(a,root,"나의 회상·오답 복습",stop);
 }
}
