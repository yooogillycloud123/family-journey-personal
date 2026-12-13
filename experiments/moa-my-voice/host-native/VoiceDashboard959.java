package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import org.json.*;
/** Local read-only drill-down from the real dashboard count. No transcript crosses the WebView bridge. */
final class VoiceDashboard959 {
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 private static final String[] BUCKETS={"pending","today","due","waiting","active","attention","done","detail"};
 private static final String[] TITLES={"분석 대기","오늘의 표현","복습 대기","AI 대기","AI 생성·저장 중","확인 필요","영어 저장 완료 녹음","표현·문법 보완 필요"};
 static boolean valid(String mode){return mode!=null&&mode.startsWith("metric:")&&Arrays.asList(BUCKETS).contains(mode.substring(7));}
 static String title(String bucket){for(int i=0;i<BUCKETS.length;i++)if(BUCKETS[i].equals(bucket))return TITLES[i];return "녹음별 처리 상태";}
 static boolean study(String bucket){return "today".equals(bucket)||"due".equals(bucket);}
 static JSONArray rows(Context c,String bucket)throws Exception{
  if(!Arrays.asList(BUCKETS).contains(bucket))throw new IllegalArgumentException("METRIC");
  if("pending".equals(bucket)||study(bucket))return HostLocalJob.metricRows959(c,bucket);
  return HostGptInbox.pipelineRows959(c).getJSONArray(bucket);
 }
 static boolean alive(Activity a){return !a.isFinishing()&&!a.isDestroyed();}
 static String shortText(String text,int n){String s=text.replaceAll("\\s+"," ").trim();return s.length()<=n?s:s.substring(0,n)+"…";}
 static String stamp(long time){return time>0?new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.KOREA).format(new Date(time)):"날짜 확인 필요";}
 static String label(JSONObject item,String bucket){if(study(bucket))return shortText(item.optString("spoken"),110)+"\n"+shortText(item.optString("korean"),70);return stamp(item.optLong("time"))+" · 생활 녹음";}
 static void open(Activity a,String mode,Consumer<String> speak,Runnable stop,Supplier<String> route){
  if(!valid(mode)||!alive(a))return;String bucket=mode.substring(7);ProgressDialog loading=new ProgressDialog(a);loading.setMessage("저장된 자료 확인 중");loading.setCancelable(true);loading.setOnCancelListener(d->a.finish());loading.show();
  IO.execute(()->{try{JSONArray list=rows(a.getApplicationContext(),bucket);String[] labels=new String[list.length()];for(int i=0;i<labels.length;i++){JSONObject item=list.getJSONObject(i);labels[i]=label(item,bucket);if(!study(bucket)){String id=item.optString("id");File draft=new File(HostLocalJob.dir(a),id+".json");if(draft.isFile()){String brief=shortText(HostLocalJob.draft(draft),66);if(!brief.isEmpty())labels[i]+="\n"+brief;}if("attention".equals(bucket))labels[i]+="\n"+shortText(HostGptInbox.pipelineState931(a,id),100);}}
   a.runOnUiThread(()->{if(!alive(a))return;loading.dismiss();AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle(title(bucket)+" · "+list.length()+"건").setNegativeButton("닫기",(d,w)->a.finish()).setNeutralButton("새로고침",(d,w)->open(a,mode,speak,stop,route)).setOnCancelListener(d->a.finish());
    if(list.length()==0)b.setMessage("현재 해당 상태의 자료가 없습니다. 처리 상태가 변하면 새로고침으로 확인할 수 있습니다.");else b.setItems(labels,(d,i)->{JSONObject item=list.optJSONObject(i);if(item==null){open(a,mode,speak,stop,route);return;}if(study(bucket))card(a,mode,item,speak,stop,route);else recording(a,mode,item,speak,stop,route);});b.show();});
  }catch(Exception|LinkageError e){a.runOnUiThread(()->{if(!alive(a))return;loading.dismiss();new AlertDialog.Builder(a).setTitle("자료 조회 실패").setMessage("기존 자료는 변경하지 않았습니다. 다시 확인해 주세요.").setNegativeButton("닫기",(d,w)->a.finish()).setPositiveButton("다시 조회",(d,w)->open(a,mode,speak,stop,route)).setOnCancelListener(d->a.finish()).show();});}});
 }
 private static LinearLayout body(Activity a){LinearLayout l=new LinearLayout(a);l.setOrientation(1);int p=Math.round(16*a.getResources().getDisplayMetrics().density);l.setPadding(p,p,p,p);return l;}
 private static void line(Activity a,LinearLayout l,String value,int size){TextView t=new TextView(a);t.setText(value);t.setTextSize(size);t.setTextIsSelectable(true);l.addView(t);}
 private static void action(Activity a,LinearLayout l,String text,Runnable r){Button b=new Button(a);b.setAllCaps(false);b.setText(text);b.setOnClickListener(v->r.run());l.addView(b);}
 private static void recordBody(Activity a,String mode,String id,String when,String state,String text,Consumer<String> speak,Runnable stop,Supplier<String> route){
  LinearLayout l=body(a);line(a,l,when,14);line(a,l,state,17);line(a,l,text.isEmpty()?"아직 한국어 전사가 저장되지 않았습니다.":text,16);ScrollView sc=new ScrollView(a);sc.addView(l);new AlertDialog.Builder(a).setTitle("녹음 처리 상세").setView(sc).setNegativeButton("목록",(d,w)->open(a,mode,speak,stop,route)).setNeutralButton("상태 새로고침",(d,w)->recording(a,mode,newItem(id,when),speak,stop,route)).setOnCancelListener(d->open(a,mode,speak,stop,route)).show();
 }
 private static JSONObject newItem(String id,String when){JSONObject o=new JSONObject();try{o.put("id",id).put("when",when);}catch(JSONException ignored){}return o;}
 private static void recording(Activity a,String mode,JSONObject item,Consumer<String> speak,Runnable stop,Supplier<String> route){
  String id=item.optString("id"),when=item.optString("when",stamp(item.optLong("time")));if(!id.matches("[a-f0-9]{64}")){open(a,mode,speak,stop,route);return;}
  IO.execute(()->{try{String state=HostGptInbox.pipelineState931(a,id);File draft=new File(HostLocalJob.dir(a),id+".json");String text=draft.isFile()?HostLocalJob.draft(draft):"";if(draft.isFile()&&text.trim().isEmpty())text="인식된 발화 없음";String result=text;a.runOnUiThread(()->{if(alive(a))recordBody(a,mode,id,when,state,result,speak,stop,route);});}catch(Exception e){a.runOnUiThread(()->{if(alive(a))recordBody(a,mode,id,when,"상태 확인 실패","",speak,stop,route);});}});
 }
 private static void card(Activity a,String mode,JSONObject item,Consumer<String> speak,Runnable stop,Supplier<String> route){
  LinearLayout l=body(a);String en=item.optString("spoken"),ko=item.optString("korean");line(a,l,route.get(),13);line(a,l,"생활영어",14);line(a,l,en,20);action(a,l,"▶ 영어 듣기",()->speak.accept(en));line(a,l,ko,16);
  String written=item.optString("written");if(!written.isEmpty()&&!written.equals(en)){line(a,l,"문어체 · "+written,16);action(a,l,"▶ 문어체 듣기",()->speak.accept(written));}
  action(a,l,"표현·문법 학습",()->{stop.run();VoiceGalleryStudy.grammar(a,en,ko,item.optString("pattern"),VoiceLesson957.valid(item),speak,stop);});
  String question=item.optString("questionKo",item.optString("question")),answer=item.optString("answer");if(!question.isEmpty()&&!answer.isEmpty()){line(a,l,"영어로 말해 보기 · "+question,16);TextView solution=new TextView(a);solution.setText(answer+"\n"+item.optString("answerKo"));solution.setTextSize(17);solution.setVisibility(View.GONE);l.addView(solution);action(a,l,"정답 보기 / 숨기기",()->solution.setVisibility(solution.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));action(a,l,"▶ 정답 듣기",()->{solution.setVisibility(View.VISIBLE);speak.accept(answer);});}
  ScrollView sc=new ScrollView(a);sc.addView(l);AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle("due".equals(mode.substring(7))?"복습 표현":"오늘의 표현").setView(sc).setNegativeButton("목록",(d,w)->open(a,mode,speak,stop,route)).setOnCancelListener(d->open(a,mode,speak,stop,route));if("due".equals(mode.substring(7)))b.setPositiveButton("기억함",(d,w)->review(a,mode,item,true,speak,stop,route)).setNeutralButton("어려움",(d,w)->review(a,mode,item,false,speak,stop,route));AlertDialog dlg=b.create();dlg.setOnDismissListener(d->stop.run());dlg.show();
 }
 private static void review(Activity a,String mode,JSONObject item,boolean ok,Consumer<String> speak,Runnable stop,Supplier<String> route){IO.execute(()->{try{HostStudy.review(a,item.getString("korean"),ok);a.runOnUiThread(()->{if(alive(a))open(a,mode,speak,stop,route);});}catch(Exception e){a.runOnUiThread(()->{if(alive(a)){Toast.makeText(a,"복습 저장 실패",Toast.LENGTH_SHORT).show();open(a,mode,speak,stop,route);}});}});}
}
