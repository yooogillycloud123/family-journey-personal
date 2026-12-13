package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.view.*;import android.widget.*;import java.util.*;import java.util.concurrent.*;import java.util.function.*;import java.io.*;import org.json.*;
/** Shared, explicit, snapshot-scoped trash manager. */
final class VoiceTrash967{
 static final ExecutorService IO=Executors.newSingleThreadExecutor();
 static JSONArray snapshot(Context c)throws Exception{
  JSONObject t=HostStudy.trashed(c);JSONArray result=new JSONArray();ArrayList<JSONObject> rows=new ArrayList<>();
  HashMap<String,Long> times=new HashMap<>();for(File f:HostLocalJob.recordings(c))times.put(f.getName(),f.lastModified());
  for(Iterator<String> it=t.keys();it.hasNext();){String k=it.next();if(!k.matches("(recording|card):[a-f0-9]{64}"))continue;long time=0;
   if(k.startsWith("recording:")){File d=new File(HostLocalJob.dir(c),k.substring(10)+".json");try{if(d.isFile())time=times.getOrDefault(HostLocalJob.read(d).optString("source"),0L);}catch(Exception ignored){}}
   rows.add(new JSONObject().put("key",k).put("label",t.optString(k)).put("time",time));
  }rows.sort((x,y)->Long.compare(y.optLong("time"),x.optLong("time")));for(JSONObject x:rows)result.put(x);return result;
 }
 static Button button(Activity a,String title,boolean danger,Runnable click){Button b=new Button(a);b.setAllCaps(false);b.setText(title);b.setTextSize(14);b.setTextColor(danger?0xffa33b35:0xff245645);b.setFocusable(false);b.setOnClickListener(v->click.run());return b;}
 static void pair(LinearLayout l,Button a,Button b){LinearLayout row=new LinearLayout(l.getContext());row.addView(a,new LinearLayout.LayoutParams(0,-2,1));row.addView(b,new LinearLayout.LayoutParams(0,-2,1));l.addView(row);}
 static ListView list(Activity a,JSONArray entries,BiConsumer<String,Boolean> action){ListView v=new ListView(a);v.setDivider(null);v.setPadding(VoiceDashboard959.dp961(a,12),0,VoiceDashboard959.dp961(a,12),0);v.setClipToPadding(false);v.setAdapter(new BaseAdapter(){
  public int getCount(){return entries.length();}public Object getItem(int i){return entries.optJSONObject(i);}public long getItemId(int i){return i;}
  public View getView(int i,View convert,ViewGroup parent){JSONObject item=entries.optJSONObject(i);String key=item.optString("key");LinearLayout wrap=new LinearLayout(a);wrap.setOrientation(1);LinearLayout row=VoiceDashboard959.section961(a,wrap,(i+1)+". "+(key.startsWith("recording:")?"생활 녹음":"개별 표현")+(item.optLong("time")>0?" · "+VoiceDashboard959.stamp(item.optLong("time")):""),false);
   TextView label=new TextView(a);label.setText(item.optString("label"));label.setTextSize(16);row.addView(label);
   pair(row,button(a,"복원",false,()->action.accept(key,false)),button(a,"영구 삭제",true,()->action.accept(key,true)));return wrap;}
 });return v;}
 static Set<String> keys(JSONArray rows){Set<String> k=new LinkedHashSet<>();for(int i=0;i<rows.length();i++)k.add(rows.optJSONObject(i).optString("key"));return k;}
 static void open(Activity a,Runnable changed,Runnable back){IO.execute(()->{try{JSONArray rows=snapshot(a);a.runOnUiThread(()->{if(VoiceDashboard959.alive(a))show(a,rows,changed,back);});}catch(Exception e){a.runOnUiThread(()->{if(VoiceDashboard959.alive(a)){Toast.makeText(a,"휴지통 조회 실패",Toast.LENGTH_LONG).show();back.run();}});}});}
 static void show(Activity a,JSONArray rows,Runnable changed,Runnable back){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);TextView hint=new TextView(a);hint.setPadding(VoiceDashboard959.dp961(a,16),0,VoiceDashboard959.dp961(a,16),VoiceDashboard959.dp961(a,8));hint.setText("원본 녹음과 전사, 다른 자료의 공유 표현은 보존합니다.");root.addView(hint);
  AlertDialog d=new AlertDialog.Builder(a).setTitle("학습자료 휴지통 · "+rows.length()+"건").setView(root).setNegativeButton("닫기",(x,w)->back.run()).setNeutralButton("새로고침",(x,w)->open(a,changed,back)).setOnCancelListener(x->back.run()).create();
  Runnable refresh=()->open(a,changed,back);
  if(rows.length()==0){TextView empty=new TextView(a);empty.setText("휴지통이 비어 있습니다.");empty.setPadding(VoiceDashboard959.dp961(a,16),20,16,20);root.addView(empty);}
  else {Set<String> all=keys(rows);pair(root,button(a,"전체 복원",false,()->{d.dismiss();confirm(a,all,false,changed,refresh);}),button(a,"휴지통 비우기",true,()->{d.dismiss();confirm(a,all,true,changed,refresh);}));
   ListView v=list(a,rows,(key,purge)->{d.dismiss();confirm(a,Collections.singleton(key),purge,changed,refresh);});root.addView(v,new LinearLayout.LayoutParams(-1,0,1));}
  d.show();if(rows.length()>0&&d.getWindow()!=null)d.getWindow().setLayout(-1,Math.min(a.getResources().getDisplayMetrics().heightPixels-VoiceDashboard959.dp961(a,64),VoiceDashboard959.dp961(a,700)));
 }
 static void confirm(Activity a,Set<String> selected,boolean purge,Runnable changed,Runnable refresh){
  String title=purge?(selected.size()==1?"영구 삭제":"휴지통 비우기"):(selected.size()==1?"자료 복원":"전체 복원");
  String message=selected.size()+"건을 "+(purge?"영구 삭제합니다. 이후 휴지통에서 복원할 수 없습니다. 녹음 학습 연결과 선택한 개별 학습 카드를 제거합니다. 원본 녹음·전사, 공유 표현·독립 보관함 및 기존 요청 기록은 보존됩니다.":"복원합니다. 기존 학습자료와 처리 상태를 유지합니다.");
  new AlertDialog.Builder(a).setTitle(title).setMessage(message).setNegativeButton("취소",(d,w)->refresh.run()).setOnCancelListener(d->refresh.run()).setPositiveButton(title,(d,w)->IO.execute(()->{String result;try{int n=HostStudy.trashAction967(a,selected,purge);if(n>0&&!purge)HostAiJob.schedule(a);result=n+"건 "+(purge?"영구 삭제":"복원")+" 완료";}catch(Exception e){result="처리 실패 · 다시 확인하세요.";}final String msg=result;a.runOnUiThread(()->{if(VoiceDashboard959.alive(a)){Toast.makeText(a,msg,Toast.LENGTH_LONG).show();changed.run();refresh.run();}});})).show();
 }
}