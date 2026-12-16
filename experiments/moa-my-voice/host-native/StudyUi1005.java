package com.juhyeon.familyjournea.myvoice;

import android.app.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import java.util.function.*;

/** Single reusable presentation layer. Existing actions, source cards and settings remain authoritative. */
final class StudyUi1005 {
 static int dp(Activity a,int n){return VoiceDashboard959.dp961(a,n);}
 static LinearLayout column(Activity a){LinearLayout l=new LinearLayout(a);l.setOrientation(1);return l;}
 static LinearLayout panel(Activity a){LinearLayout l=column(a);l.setPadding(dp(a,16),dp(a,12),dp(a,16),dp(a,16));return l;}
 static TextView label(Activity a,LinearLayout p,String s,int size){TextView t=VoiceSaved925.line(a,p,s,size);return t;}
 static Button button(Activity a,LinearLayout p,String text,Runnable action){Button b=new Button(a);b.setAllCaps(false);b.setText(text);StudyCenter973.style975(a,b,false);b.setOnClickListener(v->action.run());p.addView(b);return b;}
 static LinearLayout action(Activity a,LinearLayout p,String title,String desc,Runnable fn){
  LinearLayout row=column(a);row.setPadding(dp(a,13),dp(a,11),dp(a,13),dp(a,11));GradientDrawable bg=new GradientDrawable();bg.setColor(0xfff4f7f4);bg.setStroke(dp(a,1),0xffc0d1c7);bg.setCornerRadius(dp(a,11));row.setBackground(bg);
  TextView t=label(a,row,title+"  ›",17);t.setTypeface(null,1);t.setTextIsSelectable(false);
  TextView d=label(a,row,desc,13);d.setTextIsSelectable(false);
  row.setFocusable(true);row.setClickable(true);row.setContentDescription(title+". "+desc);row.setOnClickListener(v->fn.run());LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(a,8);p.addView(row,lp);return row;
 }
 static AlertDialog dialog(Activity a,LinearLayout root,String title,Runnable stop){
  ScrollView sc=new ScrollView(a);sc.setFillViewport(false);sc.addView(root);StudyCenter973.colorTree975(a,root);
  AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();return d;
 }
 static void menu(Activity a,String title,String subtitle,String[] names,String[] desc,Runnable[] actions){
  if(names.length!=desc.length||names.length!=actions.length)throw new IllegalArgumentException("MENU_LENGTH");
  LinearLayout l=panel(a);if(!subtitle.isEmpty())label(a,l,subtitle,14);final AlertDialog[] d={null};
  for(int i=0;i<names.length;i++){final int index=i;action(a,l,names[i],desc[i],()->{if(d[0]!=null)d[0].dismiss();actions[index].run();});}
  d[0]=dialog(a,l,title,()->{});
 }
 static LinearLayout fold(Activity a,LinearLayout parent,String title,Runnable stop){
  LinearLayout inner=column(a);Button b=button(a,parent,title+"  ▸",()->{});parent.addView(inner);inner.setVisibility(View.GONE);b.setOnClickListener(v->{boolean show=inner.getVisibility()!=View.VISIBLE;if(!show)stop.run();inner.setVisibility(show?View.VISIBLE:View.GONE);b.setText(title+(show?"  ▾":"  ▸"));});return inner;
 }
 static void clip(Activity a,LinearLayout p,String en,String ko,Consumer<String> speak,Runnable stop){
  if(en==null||en.trim().isEmpty())return;TextView t=label(a,p,en,19);if(ko!=null&&!ko.isEmpty())label(a,p,ko,14);
  LinearLayout row=new LinearLayout(a);row.setOrientation(0);Button listen=new Button(a);listen.setAllCaps(false);VoiceReadingPanel.bindClip965(a,t,en,listen,"듣기",()->{},speak);StudyCenter973.style975(a,listen,false);
  Button search=new Button(a);search.setAllCaps(false);search.setText("표현 더 보기");StudyCenter973.style975(a,search,false);search.setOnClickListener(v->{stop.run();VoiceGalleryStudy.choose(a,en,q->VoiceGalleryStudy.open(a,q));});
  row.addView(listen,new LinearLayout.LayoutParams(0,-2,1));row.addView(search,new LinearLayout.LayoutParams(0,-2,1));p.addView(row);
 }
 static void reveal(Activity a,LinearLayout p,String situation,String en,String ko,Consumer<String> speak,Runnable stop){
  label(a,p,"직접 말하기",16).setTypeface(null,1);label(a,p,situation,15);
  LinearLayout answer=fold(a,p,"가능한 표현 보기",stop);clip(a,answer,en,ko,speak,stop);label(a,answer,"다른 자연스러운 답도 가능합니다. 위 문장은 하나의 예시입니다.",12);
 }
 /** One selected learning item at a time; all items remain accessible. */
 static void focus(Activity a,LinearLayout root,String intro,String[] names,IntConsumer draw,Runnable stop){
  root.removeAllViews();label(a,root,intro,14);Spinner spinner=new Spinner(a);spinner.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_spinner_dropdown_item,names));root.addView(spinner);
  LinearLayout nav=new LinearLayout(a);Button prev=new Button(a),next=new Button(a);prev.setText("‹ 이전");next.setText("다음 ›");StudyCenter973.style975(a,prev,false);StudyCenter973.style975(a,next,false);TextView pos=new TextView(a);pos.setGravity(Gravity.CENTER);pos.setTextSize(14);nav.addView(prev,new LinearLayout.LayoutParams(0,-2,1));nav.addView(pos,new LinearLayout.LayoutParams(0,-2,1));nav.addView(next,new LinearLayout.LayoutParams(0,-2,1));root.addView(nav);
  spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){}public void onItemSelected(AdapterView<?> p,View v,int i,long id){stop.run();pos.setText((i+1)+" / "+names.length);prev.setEnabled(i>0);next.setEnabled(i+1<names.length);draw.accept(i);}});
  prev.setOnClickListener(v->spinner.setSelection(Math.max(0,spinner.getSelectedItemPosition()-1)));next.setOnClickListener(v->spinner.setSelection(Math.min(names.length-1,spinner.getSelectedItemPosition()+1)));
 }
 static int timeGroup(String name){return name.startsWith("과거")?0:name.startsWith("미래")?2:1;}
 static int aspect(String name){return name.contains("완료진행")?3:name.contains("완료")?2:name.contains("진행")?1:0;}
 static void timeline(Activity a,LinearLayout p,String title){
  final int group=timeGroup(title),aspect=aspect(title);
  View v=new View(a){final Paint paint=new Paint(3);
   void line(Canvas c,float x,float y,float xx,float yy,int color,float w){paint.setColor(color);paint.setStrokeWidth(w);paint.setStyle(Paint.Style.STROKE);c.drawLine(x,y,xx,yy,paint);paint.setStyle(Paint.Style.FILL);}
   void text(Canvas c,String s,float x,float y,int color,float size){paint.setColor(color);paint.setTextSize(size);paint.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,paint);}
   void dot(Canvas c,float x,float y,int color){paint.setColor(color);c.drawCircle(x,y,5.5f,paint);}
   protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/320f,getHeight()/112f);c.drawColor(0xffedf4ee);
    int dark=0xff28493c,gray=0xff90a29a,green=0xff1b9563,blue=0xff477caf;float ref=group==0?90:group==2?258:170;
    line(c,20,65,302,65,gray,1.5f);line(c,170,39,170,79,gray,1);text(c,"과거",45,96,dark,11);text(c,"현재",170,96,dark,11);text(c,"미래",276,96,dark,11);
    line(c,ref,32,ref,82,blue,2);text(c,"기준 시점",ref,20,blue,12);
    if(aspect==0){if(group==1){dot(c,55,65,green);dot(c,110,65,green);dot(c,170,65,green);dot(c,225,65,green);}else dot(c,ref,65,green);}
    if(aspect==1){paint.setColor(0xffb1dcc6);c.drawRoundRect(ref-30,48,ref+30,73,8,8,paint);line(c,ref-27,60,ref+27,60,green,5);text(c,"진행 과정",ref,43,dark,10);}
    if(aspect==2||aspect==3){float start=Math.max(24,ref-70);dot(c,start,65,green);line(c,start,65,ref-8,65,green,aspect==3?6:2.5f);line(c,ref-15,59,ref-7,65,green,2);line(c,ref-15,71,ref-7,65,green,2);text(c,aspect==3?"이어진 과정":"앞선 사건",Math.max(54,(start+ref)/2),43,dark,10);}
    c.restore();}
  };v.setContentDescription(title+"의 사건, 과정, 기준 시점 관계");p.addView(v,new LinearLayout.LayoutParams(-1,dp(a,118)));
 }
 static void pieces(Activity a,LinearLayout p,String[] labels,String[] examples){
  if(labels.length!=examples.length)return;LinearLayout row=column(a);
  for(int i=0;i<labels.length;i++){LinearLayout item=new LinearLayout(a);item.setGravity(Gravity.CENTER_VERTICAL);item.setPadding(dp(a,8),dp(a,6),dp(a,8),dp(a,6));GradientDrawable g=new GradientDrawable();g.setColor(i%2==0?0xffe2eee6:0xffe5edf7);g.setCornerRadius(dp(a,7));item.setBackground(g);
   TextView lab=new TextView(a);lab.setText(labels[i]);lab.setTextColor(0xff315a49);lab.setTextSize(12);item.addView(lab,new LinearLayout.LayoutParams(dp(a,90),-2));
   TextView ex=new TextView(a);ex.setText(examples[i]);ex.setTextColor(0xff20342a);ex.setTextSize(17);ex.setTextIsSelectable(true);item.addView(ex,new LinearLayout.LayoutParams(0,-2,1));row.addView(item);
   if(i+1<labels.length){TextView arrow=new TextView(a);arrow.setText("↓");arrow.setGravity(Gravity.CENTER);arrow.setTextColor(0xff507967);row.addView(arrow);}
  }p.addView(row);
 }
 static void grammarImage(Activity a,LinearLayout p,String topic){
  switch(topic){
   case "관사":pieces(a,p,new String[]{"처음 등장","이미 공유된 대상"},new String[]{"a dog","the dog"});break;
   case "관계사":pieces(a,p,new String[]{"가리키는 대상","어떤 것인지 설명"},new String[]{"the stroller","we bought yesterday"});break;
   case "관계부사":pieces(a,p,new String[]{"장소","그곳의 사건"},new String[]{"where","we met"});break;
   case "명사절":pieces(a,p,new String[]{"알지 못함","알고 싶은 내용"},new String[]{"I don't know","if she's asleep"});break;
   case "접속사":pieces(a,p,new String[]{"기존 상황","대조","이어지는 행동"},new String[]{"I was tired","but","I kept going"});break;
   case "부사절":pieces(a,p,new String[]{"요청","시점 연결"},new String[]{"Call me","when you get home"});break;
   case "to부정사":pieces(a,p,new String[]{"먼저 한 행동","향하는 목적"},new String[]{"I stopped","to get some coffee"});break;
   case "동명사":pieces(a,p,new String[]{"중단","중단한 활동"},new String[]{"I stopped","drinking coffee"});break;
   case "분사":pieces(a,p,new String[]{"진행 상태","대상의 특징"},new String[]{"The baby is sleeping.","a sleeping baby"});break;
   case "과거분사":pieces(a,p,new String[]{"결과 상태","행동 사건"},new String[]{"The door is closed.","I closed the door."});break;
   case "수동태":pieces(a,p,new String[]{"초점을 받는 대상","발생한 일","시점"},new String[]{"My order","was delivered","this morning"});break;
   case "조건":pieces(a,p,new String[]{"가능한 조건","그때의 결과"},new String[]{"If it rains","we'll stay home"});break;
   case "가정법":pieces(a,p,new String[]{"현재와 다른 가정","가상 결과"},new String[]{"If I had more time","I'd go with you"});break;
   case "과거 가정":pieces(a,p,new String[]{"실제와 다른 과거","가상 결과"},new String[]{"If I'd known","I would've called you"});break;
   case "비교":pieces(a,p,new String[]{"비교 대상","비교 기준"},new String[]{"This one","is easier to carry"});break;
   case "간접의문":pieces(a,p,new String[]{"직접 질문 틀","묻는 정보","내부 평서 어순"},new String[]{"Do you know","where","she is?"});break;
   case "대명사·재귀":pieces(a,p,new String[]{"행동 주체","행동","직접 수행 강조"},new String[]{"She","did it","herself"});break;
   case "구동사":pieces(a,p,new String[]{"사람·이동","물건·위쪽"},new String[]{"I'll pick her up.","Pick it up."});break;
   case "조동사 완료":pieces(a,p,new String[]{"과거에 대한 추론","과거에 대한 판단"},new String[]{"She must have left.","She should have left."});break;
   case "축약과 약화":pieces(a,p,new String[]{"완전한 형태","일상 축약"},new String[]{"They will be here soon.","They'll be here soon."});break;
  }
 }
}
