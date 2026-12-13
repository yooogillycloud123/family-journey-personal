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
    if("attention".equals(bucket))b.setPositiveButton("휴지통 · 복원",(d,w)->trashList965(a,mode,speak,stop,route));if(list.length()==0)b.setMessage("현재 해당 상태의 자료가 없습니다. 처리 상태가 변하면 새로고침으로 확인할 수 있습니다.");else{final AlertDialog[] holder965=new AlertDialog[1];ListView lv=listView961(a,list,labels,bucket,(item,action)->{if(holder965[0]!=null)holder965[0].dismiss();attentionAction965(a,mode,item.optString("id"),action,speak,stop,route);});AlertDialog dialog=b.setView(lv).create();holder965[0]=dialog;lv.setOnItemClickListener((parent,v,i,id)->{dialog.dismiss();JSONObject item=list.optJSONObject(i);if(item==null){open(a,mode,speak,stop,route);return;}if(study(bucket))card(a,mode,item,speak,stop,route);else recording(a,mode,item,speak,stop,route);});dialog.show();return;}b.show();});
  }catch(Exception|LinkageError e){a.runOnUiThread(()->{if(!alive(a))return;loading.dismiss();new AlertDialog.Builder(a).setTitle("자료 조회 실패").setMessage("기존 자료는 변경하지 않았습니다. 다시 확인해 주세요.").setNegativeButton("닫기",(d,w)->a.finish()).setPositiveButton("다시 조회",(d,w)->open(a,mode,speak,stop,route)).setOnCancelListener(d->a.finish()).show();});}});
 }
 static int dp961(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 static android.graphics.drawable.GradientDrawable border961(Activity a,boolean warning){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(warning?0xfffffaf1:0xfff4f7f5);d.setCornerRadius(dp961(a,12));d.setStroke(dp961(a,1),warning?0xffc6ad83:0xffb4c7bc);return d;}
 static LinearLayout section961(Activity a,LinearLayout parent,String title,boolean warning){LinearLayout p=new LinearLayout(a);p.setOrientation(1);int pad=dp961(a,12);p.setPadding(pad,pad,pad,pad);p.setBackground(border961(a,warning));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp961(a,10);parent.addView(p,lp);if(!title.isEmpty()){TextView t=new TextView(a);t.setText(title);t.setTextSize(13);t.setTextColor(0xff245645);t.setTypeface(null,1);t.setPadding(0,0,0,dp961(a,6));p.addView(t);}return p;}
 static ListView listView961(Activity a,JSONArray list,String[] labels,String bucket){return listView961(a,list,labels,bucket,(item,action)->{});}
 static ListView listView961(Activity a,JSONArray list,String[] labels,String bucket,java.util.function.BiConsumer<JSONObject,String> onAction){ListView v=new ListView(a);v.setDivider(null);v.setPadding(dp961(a,12),dp961(a,4),dp961(a,12),dp961(a,8));v.setClipToPadding(false);v.setAdapter(new BaseAdapter(){
  public int getCount(){return list.length();} public Object getItem(int i){return list.optJSONObject(i);} public long getItemId(int i){return i;}
  public View getView(int i,View convert,ViewGroup parent){LinearLayout wrap=new LinearLayout(a);wrap.setOrientation(1);JSONObject item=list.optJSONObject(i);LinearLayout row=section961(a,wrap,(i+1)+". "+(study(bucket)?"생활영어":stamp(item.optLong("time"))+" · 생활 녹음"),"attention".equals(bucket));
   if(study(bucket)){TextView en=new TextView(a);en.setText(shortText(item.optString("spoken"),160));en.setTextSize(17);en.setTextColor(0xff202a24);row.addView(en);TextView ko=new TextView(a);ko.setText(shortText(item.optString("korean"),110));ko.setTextSize(14);ko.setPadding(0,dp961(a,5),0,0);row.addView(ko);}else{String label=labels[i];int at=label.indexOf('\n');TextView detail=new TextView(a);detail.setText(at<0?title(bucket):label.substring(at+1));detail.setTextSize(15);row.addView(detail);}
   if("attention".equals(bucket)){LinearLayout controls=new LinearLayout(a);Button retry=new Button(a);retry.setText("다시 생성");retry.setAllCaps(false);retry.setFocusable(false);retry.setOnClickListener(x->onAction.accept(item,"retry"));controls.addView(retry,new LinearLayout.LayoutParams(0,-2,1));Button trash=new Button(a);trash.setText("삭제");trash.setAllCaps(false);trash.setFocusable(false);trash.setOnClickListener(x->onAction.accept(item,"trash"));controls.addView(trash,new LinearLayout.LayoutParams(0,-2,1));row.addView(controls);}
   row.setFocusable(false);return wrap;}
 });return v;}
 private static LinearLayout body(Activity a){LinearLayout l=new LinearLayout(a);l.setOrientation(1);int p=Math.round(16*a.getResources().getDisplayMetrics().density);l.setPadding(p,p,p,p);return l;}
 private static void line(Activity a,LinearLayout l,String value,int size){TextView t=new TextView(a);t.setText(value);t.setTextSize(size);t.setTextIsSelectable(true);l.addView(t);}
 private static void action(Activity a,LinearLayout l,String text,Runnable r){Button b=new Button(a);b.setAllCaps(false);b.setText(text);b.setOnClickListener(v->r.run());l.addView(b);}
 private static void recordBody(Activity a,String mode,String id,String when,String state,String text,Consumer<String> speak,Runnable stop,Supplier<String> route){
  LinearLayout l=body(a);LinearLayout info=section961(a,l,"녹음 정보",false);line(a,info,when,14);LinearLayout status=section961(a,l,"현재 처리 상태","attention".equals(mode.substring(7)));line(a,status,state,17);LinearLayout transcript=section961(a,l,"한국어 전사",false);line(a,transcript,text.isEmpty()?"아직 한국어 전사가 저장되지 않았습니다.":text,16);ScrollView sc=new ScrollView(a);sc.addView(l);AlertDialog detail=new AlertDialog.Builder(a).setTitle("녹음 처리 상세").setView(sc).setNegativeButton("목록",(d,w)->open(a,mode,speak,stop,route)).setNeutralButton("상태 새로고침",(d,w)->recording(a,mode,newItem(id,when),speak,stop,route)).setOnCancelListener(d->open(a,mode,speak,stop,route)).create();if("attention".equals(mode.substring(7))){action(a,status,"이 녹음만 다시 생성",()->{detail.dismiss();attentionAction965(a,mode,id,"retry",speak,stop,route);});action(a,status,"삭제 · 휴지통",()->{detail.dismiss();attentionAction965(a,mode,id,"trash",speak,stop,route);});}detail.show();
 }

 private static void attentionAction965(Activity a,String mode,String id,String action,Consumer<String> speak,Runnable stop,Supplier<String> route){
  if(!id.matches("[a-f0-9]{64}")){open(a,mode,speak,stop,route);return;}
  Runnable back=()->open(a,mode,speak,stop,route);boolean trash="trash".equals(action);
  new AlertDialog.Builder(a).setTitle(trash?"이 녹음의 학습자료 삭제":"이 녹음만 다시 생성").setMessage(trash?"확인 목록과 학습 목록에서 제외합니다. 원본 녹음·전사·공유 표현은 보존하며 휴지통에서 복원할 수 있습니다. 이미 전송된 요청은 취소되지 않을 수 있습니다.":"기존 저장 구간은 유지하고 실패 구간만 재등록합니다. 이전 응답이 처리되었거나 잘못된 응답이었다면 재요청 시 구독 사용량이 중복될 수 있습니다. 현재 계정 및 동의를 확인합니다.").setNegativeButton("취소",(d,w)->back.run()).setOnCancelListener(d->back.run()).setPositiveButton(trash?"휴지통으로 이동":"재시도 승인",(d,w)->IO.execute(()->{
   String message;
   try{JSONObject found=null;JSONArray rows=HostGptInbox.pipelineRows959(a).getJSONArray("attention");for(int i=0;i<rows.length();i++)if(id.equals(rows.getJSONObject(i).optString("id")))found=rows.getJSONObject(i);
    if(found==null)message="이미 처리 상태가 바뀌었습니다. 새로고침합니다.";
    else if(trash){HostStudy.trashStudy(a,"recording:"+id,"생활 녹음 · "+stamp(found.optLong("time")));message="휴지통으로 이동 · 원본 보존";}
    else{Set<String> jobs=HostGptInbox.failedRecordingJobs935(a,id);if(jobs.isEmpty())message="재시도할 실패 구간이 없습니다. 자동 학습·계정 설정을 확인하세요.";else{HostPlan p=new HostPlan(a);HostPlan.require(HostAiJob.automaticAllowed(a),"PLUS_COST_VERIFICATION_REQUIRED");String account=p.account();HostPlan.require(p.verified(account),"PLAN_ACCOUNT_CHANGED");int n=HostStudy.retryRecording935(a,account,jobs);if(n>0)HostAiJob.schedule(a);message=n>0?"재등록 "+n+"개 · 기존 전사 및 저장 구간 유지":"재등록되지 않았습니다. 계정·동의·상태 확인 필요";}}
   }catch(Exception e){message="처리되지 않았습니다. 현재 계정·동의·저장 상태를 확인하세요.";}
   final String result=message;a.runOnUiThread(()->{if(alive(a)){Toast.makeText(a,result,Toast.LENGTH_LONG).show();back.run();}});
  })).show();
 }
 private static void trashList965(Activity a,String mode,Consumer<String> speak,Runnable stop,Supplier<String> route){
  Runnable back=()->open(a,mode,speak,stop,route);
  IO.execute(()->{try{JSONObject t=HostStudy.trashed(a);ArrayList<String> keys=new ArrayList<>(),labels=new ArrayList<>();for(Iterator<String> it=t.keys();it.hasNext();){String k=it.next();if(k.startsWith("recording:")){keys.add(k);labels.add(t.optString(k));}}a.runOnUiThread(()->{if(!alive(a))return;AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle("녹음 학습자료 휴지통").setNegativeButton("목록",(d,w)->back.run()).setOnCancelListener(d->back.run());if(keys.isEmpty())b.setMessage("휴지통이 비어 있습니다.");else b.setItems(labels.toArray(new String[0]),(d,i)->new AlertDialog.Builder(a).setTitle("복원하시겠습니까?").setMessage(labels.get(i)).setNegativeButton("취소",(x,y)->back.run()).setPositiveButton("복원",(x,y)->IO.execute(()->{try{HostStudy.restoreStudy(a,keys.get(i));HostAiJob.schedule(a);}catch(Exception e){a.runOnUiThread(()->Toast.makeText(a,"복원 실패",Toast.LENGTH_SHORT).show());}a.runOnUiThread(()->{if(alive(a))back.run();});})).setOnCancelListener(x->back.run()).show());b.show();});}catch(Exception e){a.runOnUiThread(()->{if(alive(a)){Toast.makeText(a,"휴지통 조회 실패",Toast.LENGTH_SHORT).show();back.run();}});}});
 }
 private static JSONObject newItem(String id,String when){JSONObject o=new JSONObject();try{o.put("id",id).put("when",when);}catch(JSONException ignored){}return o;}
 private static void recording(Activity a,String mode,JSONObject item,Consumer<String> speak,Runnable stop,Supplier<String> route){
  String id=item.optString("id"),when=item.optString("when",stamp(item.optLong("time")));if(!id.matches("[a-f0-9]{64}")){open(a,mode,speak,stop,route);return;}
  IO.execute(()->{try{String state=HostGptInbox.pipelineState931(a,id);File draft=new File(HostLocalJob.dir(a),id+".json");String text=draft.isFile()?HostLocalJob.draft(draft):"";if(draft.isFile()&&text.trim().isEmpty())text="인식된 발화 없음";String result=text;a.runOnUiThread(()->{if(alive(a))recordBody(a,mode,id,when,state,result,speak,stop,route);});}catch(Exception e){a.runOnUiThread(()->{if(alive(a))recordBody(a,mode,id,when,"상태 확인 실패","",speak,stop,route);});}});
 }
 private static void card(Activity a,String mode,JSONObject item,Consumer<String> speak,Runnable stop,Supplier<String> route){
  LinearLayout l=body(a);line(a,l,route.get(),13);studyBody961(a,l,item,speak,stop,true);
  ScrollView sc=new ScrollView(a);sc.addView(l);AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle("due".equals(mode.substring(7))?"복습 표현":"오늘의 표현").setView(sc).setNegativeButton("목록",(d,w)->open(a,mode,speak,stop,route)).setOnCancelListener(d->open(a,mode,speak,stop,route));if("due".equals(mode.substring(7)))b.setPositiveButton("기억함",(d,w)->review(a,mode,item,true,speak,stop,route)).setNeutralButton("어려움",(d,w)->review(a,mode,item,false,speak,stop,route));AlertDialog dlg=b.create();dlg.setOnDismissListener(d->stop.run());dlg.show();
 }
 static void studyBody961(Activity a,LinearLayout l,JSONObject item,Consumer<String> speak,Runnable stop,boolean save){
  String en=item.optString("spoken"),ko=item.optString("korean");LinearLayout spoken=section961(a,l,"생활영어 · 원어민 표현",false);TextView enText=VoiceSaved925.line(a,spoken,en,20);line(a,spoken,ko,16);Button enPlay=new Button(a);VoiceReadingPanel.bindClip965(a,enText,en,enPlay,"영어 듣기",()->{},speak);spoken.addView(enPlay);spoken.addView(VoiceGalleryStudy.searchButton965(a,en,stop));if(save)spoken.addView(VoiceSaved925.cardButton961(a,item));
  String written=item.optString("written");if(!written.isEmpty()&&!written.equals(en)){LinearLayout formal=section961(a,l,"문어체",false);TextView writtenText=VoiceSaved925.line(a,formal,written,16);Button writtenPlay=new Button(a);VoiceReadingPanel.bindClip965(a,writtenText,written,writtenPlay,"문어체 듣기",()->{},speak);formal.addView(writtenPlay);formal.addView(VoiceGalleryStudy.searchButton965(a,written,stop));}
  LinearLayout grammar=section961(a,l,"표현·문법",false);action(a,grammar,"표현·문법 학습",()->{stop.run();VoiceGalleryStudy.grammar(a,en,ko,item.optString("pattern"),VoiceLesson957.valid(item),speak,stop);});
  String question=item.optString("questionKo",item.optString("question")),answer=item.optString("answer");if(!question.isEmpty()&&!answer.isEmpty()){LinearLayout practice=section961(a,l,"영어로 말해 보기",false);line(a,practice,question,16);LinearLayout solution=new LinearLayout(a);solution.setOrientation(1);TextView answerText=VoiceSaved925.line(a,solution,answer,17);line(a,solution,item.optString("answerKo"),16);solution.addView(VoiceGalleryStudy.searchButton965(a,answer,stop));solution.setVisibility(View.GONE);practice.addView(solution);action(a,practice,"정답 보기 / 숨기기",()->{boolean show=solution.getVisibility()!=View.VISIBLE;if(!show)VoiceReadingPanel.stopClip965(a,answerText);solution.setVisibility(show?View.VISIBLE:View.GONE);});Button answerPlay=new Button(a);VoiceReadingPanel.bindClip965(a,answerText,answer,answerPlay,"정답 듣기",()->solution.setVisibility(View.VISIBLE),speak);practice.addView(answerPlay);}
 }
 private static void review(Activity a,String mode,JSONObject item,boolean ok,Consumer<String> speak,Runnable stop,Supplier<String> route){IO.execute(()->{try{HostStudy.review(a,item.getString("korean"),ok);a.runOnUiThread(()->{if(alive(a))open(a,mode,speak,stop,route);});}catch(Exception e){a.runOnUiThread(()->{if(alive(a)){Toast.makeText(a,"복습 저장 실패",Toast.LENGTH_SHORT).show();open(a,mode,speak,stop,route);}});}});}
}
