package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.function.Consumer;

/** One tap on a recommended meaning chunk searches the existing provider.
 * No external request until a user taps a specific query. */
public final class MoaRecommendView859 {
 public static void show(Activity a,String english,Consumer<String> send,Runnable manual){
  if(a==null||a.isFinishing()||a.isDestroyed())return;
  List<MoaRecommend859.Hit> hits=MoaRecommend859.recommend(english);
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);
  int p=Math.round(10*a.getResources().getDisplayMetrics().density);root.setPadding(p,p,p,p);
  TextView note=new TextView(a);note.setText("구동사·생활 표현·의미 덩어리 우선 추천. 누르면 바로 검색합니다. 실제 영상 일치 여부는 검색 서비스에서 확인합니다.");note.setTextSize(12);root.addView(note);
  Button other=new Button(a);other.setText("전체 원문 · 직접 선택");root.addView(other);
  ScrollView sc=new ScrollView(a);LinearLayout list=new LinearLayout(a);list.setOrientation(1);sc.addView(list);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  final AlertDialog[] dialog={null};
  for(MoaRecommend859.Hit h:hits){
   LinearLayout row=new LinearLayout(a);row.setOrientation(1);row.setPadding(p,p,p,p);row.setBackgroundColor(0xfff0f5f1);
   TextView word=new TextView(a);word.setText(h.query+"  ›");word.setTextSize(18);word.setTypeface(null,1);word.setTextColor(0xff245b46);row.addView(word);
   TextView ko=new TextView(a);ko.setText(h.type+" · "+h.meaning);ko.setTextSize(13);row.addView(ko);
   if(!h.source.equalsIgnoreCase(h.query)){TextView origin=new TextView(a);origin.setText("원문: "+h.source);origin.setTextSize(12);row.addView(origin);}
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=p/2;list.addView(row,lp);
   row.setClickable(true);row.setFocusable(true);row.setOnClickListener(v->{dialog[0].dismiss();send.accept(h.query);});
  }
  if(hits.isEmpty()){TextView empty=new TextView(a);empty.setText("이 문장에서 자동 확인된 추천 구절이 없습니다. 전체 원문에서 원하는 부분을 선택할 수 있습니다.");list.addView(empty);}
  other.setOnClickListener(v->{dialog[0].dismiss();manual.run();});
  dialog[0]=new AlertDialog.Builder(a).setTitle("원어민 표현 · 추천 학습").setView(root).setNegativeButton("닫기",null).create();dialog[0].show();
  dialog[0].getWindow().setLayout(-1,Math.min(a.getResources().getDisplayMetrics().heightPixels-p*5,p*76));
 }
}
