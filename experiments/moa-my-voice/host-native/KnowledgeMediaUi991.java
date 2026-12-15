package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.database.Cursor;import android.widget.*;import java.util.function.Consumer;

/** Raw historical vocabulary is searchable without fabricating missing explanations. */
final class KnowledgeMediaUi991 {
 static void open(Activity a,Consumer<String> speak,Runnable stop){
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setPadding(16,12,16,12);
  TextView status=VoiceSaved925.line(a,root,"기존 사진·영상·일기 자료에서 추출된 실제 표현과 예문입니다. 확인된 공통 의미와 미검토 원문은 구분합니다.",15);
  EditText query=new EditText(a);query.setSingleLine(true);query.setHint("영어 표현 또는 뜻 검색");root.addView(query);
  LinearLayout rows=new LinearLayout(a);rows.setOrientation(1);root.addView(rows);
  final int[] offset={0};
  Runnable draw=()->{rows.removeAllViews();String q=query.getText().toString().trim();
   try(LivingKnowledge987 h=new LivingKnowledge987(a)){
    long count=0;try(Cursor cur=h.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM media991",null)){if(cur.moveToFirst())count=cur.getLong(0);}
    status.setText("색인 완료한 미디어 자료 "+count+"개 · 기존 예문 유지 · 상세 설명 미등록 시 검토 후 추가");
    try(Cursor cur=h.getReadableDatabase().rawQuery("SELECT DISTINCT expression,meaning,example,translation FROM media_pairs991 WHERE instr(lower(expression),lower(?))>0 OR instr(meaning,?)>0 ORDER BY expression,meaning,example LIMIT 41 OFFSET ?",new String[]{q,q,String.valueOf(offset[0])})){
     int n=0;while(cur.moveToNext()){if(n++==40){Button next=new Button(a);next.setText("다음 40개");rows.addView(next);next.setOnClickListener(v->{offset[0]+=40;root.post(()->openPage(root,query));});break;}
      String en=cur.getString(0),ko=cur.getString(1),example=cur.getString(2),translation=cur.getString(3);
      Button b=new Button(a);b.setText(en+" · "+ko);rows.addView(b);b.setOnClickListener(v->{stop.run();LivingDetail985.open(a,example,translation,en+" = "+ko,speak,stop);});
     }
    }
   }catch(Exception e){status.setText("기존 학습 색인을 읽지 못했습니다.");}
  };
  Button search=new Button(a);search.setText("검색 / 다시 읽기");root.addView(search,2);search.setOnClickListener(v->{offset[0]=0;draw.run();});
  query.setTag(draw);Button prev=new Button(a);prev.setText("이전 40개");root.addView(prev,3);prev.setOnClickListener(v->{offset[0]=Math.max(0,offset[0]-40);draw.run();});
  draw.run();ScrollView sc=new ScrollView(a);sc.addView(root);StudyCenter973.colorTree975(a,root);
  AlertDialog d=new AlertDialog.Builder(a).setTitle("기존 학습자료 의미 색인").setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
 static void openPage(LinearLayout root,EditText query){Object o=query.getTag();if(o instanceof Runnable)((Runnable)o).run();}
}
