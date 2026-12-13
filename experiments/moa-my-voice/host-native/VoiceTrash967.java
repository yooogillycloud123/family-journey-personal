package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.view.*;import android.widget.*;import java.util.*;import java.util.concurrent.*;import java.util.function.*;import org.json.*;
final class VoiceTrash967 {
 private static final ExecutorService IO=Executors.newSingleThreadExecutor();
 static Button button(Activity a,String label,boolean danger,Runnable run){Button b=new Button(a);b.setText(label);b.setAllCaps(false);b.setTextColor(danger?0xff943a35:0xff245645);b.setFocusable(false);b.setOnClickListener(v->run.run());return b;}
 static void pair(LinearLayout row,Button a,Button b){row.addView(a,new LinearLayout.LayoutParams(0,-2,1));row.addView(b,new LinearLayout.LayoutParams(0,-2,1));}
 static ArrayList<String> keys(JSONArray rows){ArrayList<String> keys=new ArrayList<>();for(int i=0;i<rows.length();i++)keys.add(rows.optJSONObject(i).optString("key"));return keys;}
 static ListView list(Activity a,JSONArray rows,BiConsumer<JSONObject,Boolean> action){
  ListView list=new ListView(a);list.setDivider(null);list.setClipToPadding(false);list.setPadding(VoiceDashboard959.dp961(a,12),VoiceDashboard959.dp961(a,4),VoiceDashboard959.dp961(a,12),VoiceDashboard959.dp961(a,8));
  list.setAdapter(new BaseAdapter(){public int getCount(){return rows.length();}public Object getItem(int i){return rows.optJSONObject(i);}public long getItemId(int i){return i;}
   public View getView(int i,View convert,ViewGroup parent){JSONObject item=rows.optJSONObject(i);LinearLayout wrap=new LinearLayout(a);wrap.setOrientation(1);String type=item.optString("key").startsWith("recording:")?"녹음 학습자료":"개별 표현";
    LinearLayout card=VoiceDashboard959.section961(a,wrap,(i+1)+". "+type,false);TextView label=new TextView(a);label.setText(item.optString("label","제목 없음"));label.setTextSize(16);label.setTextColor(0xff202a24);card.addView(label);
    long time=item.optLong("deletedAt");if(time>0){TextView stamp=new TextView(a);stamp.setText("휴지통 이동 · "+VoiceDashboard959.stamp(time));stamp.setTextSize(12);card.addView(stamp);}
    LinearLayout controls=new LinearLayout(a);pair(controls,button(a,"복원",false,()->action.accept(item,false)),button(a,"영구 삭제",true,()->action.accept(item,true)));card.addView(controls);return wrap;
   }});return list;
 }
 static void open(Activity a,boolean only,Runnable changed,Runnable close){
  IO.execute(()->{try{JSONArray rows=HostStudy.trashRows967(a,only);a.runOnUiThread(()->{if(VoiceDashboard959.alive(a))display(a,only,rows,changed,close);});}catch(Exception e){a.runOnUiThread(()->{if(VoiceDashboard959.alive(a)){Toast.makeText(a,"휴지통 조회 실패",Toast.LENGTH_LONG).show();close.run();}});}});
 }
 private static void display(Activity a,boolean only,JSONArray rows,Runnable changed,Runnable close){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);LinearLayout top=new LinearLayout(a);top.setPadding(VoiceDashboard959.dp961(a,12),0,VoiceDashboard959.dp961(a,12),0);root.addView(top);
  final AlertDialog[] dialog=new AlertDialog[1];ArrayList<String> snapshot=keys(rows);
  BiConsumer<Collection<String>,Boolean> execute=(selected,permanent)->{
   String title=permanent?(selected.size()>1?"휴지통 비우기":"영구 삭제"):(selected.size()>1?"전체 복원":"복원");
   String msg=permanent?selected.size()+"건을 휴지통에서 영구 제거합니다. 복원할 수 없습니다. 녹음 원본·한국어 전사·다른 녹음의 공용 표현 및 독립 보관함은 보존합니다. 선택한 개별 표현은 학습 카드에서 제거됩니다. 이미 전송된 요청 및 외부 서버 기록은 삭제하지 않습니다.":selected.size()+"건의 기존 학습자료를 복원합니다.";
   new AlertDialog.Builder(a).setTitle(title).setMessage(msg).setNegativeButton("취소",null).setPositiveButton(permanent?"영구 삭제":"복원",(d,w)->{
    if(dialog[0]!=null)dialog[0].dismiss();
    IO.execute(()->{int count=0;String error=null;try{count=HostStudy.changeTrash967(a,selected,permanent);if(count>0&&!permanent)HostAiJob.schedule(a);}catch(Exception e){error="처리 실패 · 다시 조회해 주세요.";}final int n=count;final String result=error;
     a.runOnUiThread(()->{if(!VoiceDashboard959.alive(a))return;Toast.makeText(a,result!=null?result:n+"건 "+(permanent?"영구 삭제":"복원")+" 완료",Toast.LENGTH_SHORT).show();if(n>0)changed.run();open(a,only,changed,close);});
    });
   }).show();
  };
  Button all=button(a,"전체 복원",false,()->execute.accept(snapshot,false)),empty=button(a,"휴지통 비우기",true,()->execute.accept(snapshot,true));all.setEnabled(!snapshot.isEmpty());empty.setEnabled(!snapshot.isEmpty());pair(top,all,empty);
  if(rows.length()==0){TextView t=new TextView(a);t.setText("휴지통이 비어 있습니다.");t.setGravity(Gravity.CENTER);t.setPadding(0,VoiceDashboard959.dp961(a,28),0,VoiceDashboard959.dp961(a,28));root.addView(t);}else{
   ListView list=list(a,rows,(item,permanent)->execute.accept(Collections.singletonList(item.optString("key")),permanent));root.addView(list,new LinearLayout.LayoutParams(-1,Math.min(VoiceDashboard959.dp961(a,600),Math.round(a.getResources().getDisplayMetrics().heightPixels*.62f))));
  }
  dialog[0]=new AlertDialog.Builder(a).setTitle((only?"녹음 학습자료 휴지통":"학습자료 휴지통")+" · "+rows.length()+"건").setView(root).setNegativeButton(only?"목록":"닫기",(d,w)->close.run()).setNeutralButton("새로고침",(d,w)->open(a,only,changed,close)).setOnCancelListener(d->close.run()).create();dialog[0].show();
 }
}
