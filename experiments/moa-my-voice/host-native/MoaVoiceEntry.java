package com.juhyeon.familyjournea.myvoice;
import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.*;
import java.lang.reflect.Field;
public final class MoaVoiceEntry {
 private static Object field(Object o,String n)throws Exception {Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 public static void add(Object study){
  try{
   if(!Boolean.TRUE.equals(field(study,"opened"))||!"english".equals(field(study,"subject")))return;
   Activity a=(Activity)field(study,"a"); LinearLayout sheet=(LinearLayout)field(study,"sheet");View scroll=(View)field(study,"scroll");
   if(a==null||a.isFinishing()||a.isDestroyed()||sheet==null||scroll==null||sheet.indexOfChild(scroll)<0||sheet.findViewWithTag("moa.myvoice.host.entry")!=null)return;
   TextView b=new TextView(a);b.setTag("moa.myvoice.host.entry");b.setText("My Voice · 생활 녹음 영어");b.setTextSize(14);b.setTextColor(0xff245b46);b.setBackgroundColor(0xffeef4ef);
   b.setGravity(17);b.setMinHeight(Math.round(44*a.getResources().getDisplayMetrics().density));b.setClickable(true);b.setFocusable(true);
   b.setOnClickListener(v->{try{a.startActivity(new Intent(a,MoaVoiceHostActivity.class));}catch(Exception e){Toast.makeText(a,"생활 녹음 화면을 열 수 없습니다",Toast.LENGTH_SHORT).show();}});
   LinearLayout entry=new LinearLayout(a);entry.setTag("moa.myvoice.host.entry");b.setTag(null);entry.addView(b,new LinearLayout.LayoutParams(0,-2,1));Button all=new Button(a);all.setText("★ 내 학습 보관함");StudyCenter973.style975(a,all,false);all.setAllCaps(false);all.setTextColor(0xff245b46);all.setOnClickListener(v->StudyCenter973.open(a));entry.addView(all,new LinearLayout.LayoutParams(0,-2,1));sheet.addView(entry,sheet.indexOfChild(scroll),new LinearLayout.LayoutParams(-1,-2));
  }catch(Throwable e){android.util.Log.w("MOA_MYVOICE","Entry unavailable; existing study retained",e);}
 }
 private MoaVoiceEntry(){}
}
