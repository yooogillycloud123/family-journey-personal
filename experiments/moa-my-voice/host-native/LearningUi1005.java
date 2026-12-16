package com.juhyeon.familyjournea.myvoice;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** UI-only reusable navigation and source-grounded visual learning. No new storage, provider, or permissions. */
final class LearningUi1005 {
 private LearningUi1005(){}
 static int dp(Activity a,int n){return VoiceDashboard959.dp961(a,n);}
 static LinearLayout panel(Activity a){LinearLayout p=new LinearLayout(a);p.setOrientation(1);p.setPadding(dp(a,14),dp(a,10),dp(a,14),dp(a,12));return p;}
 static TextView line(Activity a,LinearLayout p,String s,int size){return VoiceSaved925.line(a,p,s,size);}
 static void card(Activity a,LinearLayout p){
  GradientDrawable bg=new GradientDrawable();bg.setColor(0xfff5f8f5);bg.setCornerRadius(dp(a,10));bg.setStroke(dp(a,1),0xffb4c8bb);p.setBackground(bg);p.setPadding(dp(a,12),dp(a,10),dp(a,12),dp(a,10));
 }
 static Button action(Activity a,LinearLayout p,String title,Runnable on){Button b=new Button(a);b.setAllCaps(false);b.setText(title);StudyCenter973.style975(a,b,false);b.setOnClickListener(v->on.run());p.addView(b);return b;}
 static void row(Activity a,LinearLayout p,String title,String description,Runnable on){
  LinearLayout item=new LinearLayout(a);item.setOrientation(1);card(a,item);
  TextView h=line(a,item,title+"  ›",17);h.setTypeface(null,1);h.setTextIsSelectable(false);
  TextView d=line(a,item,description,13);d.setTextIsSelectable(false);
  item.setFocusable(true);item.setClickable(true);item.setContentDescription(title+" "+description);item.setOnClickListener(v->on.run());
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(a,6);p.addView(item,lp);
 }
 static void dialog(Activity a,String title,LinearLayout p,Runnable stop){
  ScrollView sc=new ScrollView(a);sc.setFillViewport(false);sc.addView(p);
  StudyCenter973.colorTree975(a,p);
  AlertDialog d=new AlertDialog.Builder(a).setTitle(title).setView(sc).setPositiveButton("닫기",null).create();d.setOnDismissListener(x->stop.run());d.show();
 }
 /** All existing handlers retained; group names/descriptions are navigation, not new actions. */
 static void menu(Activity a,String title,String[] groups,String[][] items,IntConsumer on){
  LinearLayout p=panel(a);
  final AlertDialog[] outer={null};
  for(int g=0;g<groups.length;g++){
   String[] group=items[g];final int ix=g;
   StringBuilder preview=new StringBuilder();for(String s:group){String[] x=s.split("\\|",3);if(preview.length()>0)preview.append(" · ");preview.append(x[1]);}
   row(a,p,groups[g],preview.toString(),()->{
    if(outer[0]!=null)outer[0].dismiss();LinearLayout sub=panel(a);final AlertDialog[] inner={null};
    for(String s:items[ix]){String[] x=s.split("\\|",3);int n=Integer.parseInt(x[0]);row(a,sub,x[1],x.length==3?x[2]:"",()->{if(inner[0]!=null)inner[0].dismiss();on.accept(n);});}
    ScrollView sc=new ScrollView(a);sc.addView(sub);inner[0]=new AlertDialog.Builder(a).setTitle(groups[ix]).setView(sc).setNegativeButton("이전",(d,w)->menu(a,title,groups,items,on)).setPositiveButton("닫기",null).create();inner[0].show();
   });
  }
  ScrollView sc=new ScrollView(a);sc.addView(p);outer[0]=new AlertDialog.Builder(a).setTitle(title).setView(sc).setPositiveButton("닫기",null).create();outer[0].show();
 }
 static LinearLayout fold(Activity a,LinearLayout p,String title,Runnable stop){
  LinearLayout body=new LinearLayout(a);body.setOrientation(1);body.setVisibility(View.GONE);
  Button b=action(a,p,title+"  ▸",()->{});
  b.setOnClickListener(v->{boolean show=body.getVisibility()!=View.VISIBLE;if(!show)stop.run();body.setVisibility(show?View.VISIBLE:View.GONE);b.setText(title+(show?"  ▾":"  ▸"));});
  p.addView(body);return body;
 }
 /** One play action by default; search stays available under details. */
 static void clip(Activity a,LinearLayout p,String en,String ko,Consumer<String> speak,Runnable stop){
  TextView t=line(a,p,en,19);t.setTextColor(0xff20342a);
  if(ko!=null&&!ko.isEmpty())line(a,p,ko,14);
  Button listen=new Button(a);VoiceReadingPanel.bindClip965(a,t,en,listen,"듣기",()->{},speak);StudyCenter973.style975(a,listen,false);p.addView(listen);
  LinearLayout more=fold(a,p,"원어민 표현 검색",stop);more.addView(VoiceGalleryStudy.searchButton965(a,en,stop));
 }
 static String tenseGroup(int index){return index<4?"현재":index<8?"과거":"미래 표현";}
 static String aspect(int index){return new String[]{"단순","진행","완료","완료진행"}[index%4];}
 static void timeline(Activity a,LinearLayout p,int index){
  View v=new View(a){
   final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
   void text(Canvas c,String s,float x,float y,int size,int color){paint.setColor(color);paint.setTextSize(size);paint.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,paint);}
   void stroke(Canvas c,float x,float y,float xx,float yy,int color,float w){paint.setColor(color);paint.setStrokeWidth(w);paint.setStrokeCap(Paint.Cap.ROUND);c.drawLine(x,y,xx,yy,paint);}
   void dot(Canvas c,float x,float y,int color){paint.setColor(color);c.drawCircle(x,y,5,paint);}
   @Override protected void onDraw(Canvas c){super.onDraw(c);c.save();c.scale(getWidth()/320f,getHeight()/124f);
    int green=0xff27634d,grey=0xff9aa8a2,dark=0xff20342a;
    float now=160,ref=index<4?160:index<8?92:245;int a=index%4;
    c.drawColor(0xffedf4ee);
    text(c,tenseGroup(index)+" · "+aspect(index),160,19,13,dark);
    stroke(c,23,64,300,64,grey,2);stroke(c,292,59,300,64,grey,2);stroke(c,292,69,300,64,grey,2);
    stroke(c,now,34,now,92,grey,1.5f);text(c,"현재",now,110,12,dark);
    if(ref!=now){stroke(c,ref,37,ref,86,green,2);text(c,"기준",ref,96,12,green);}
    if(a==0){if(index==0){dot(c,78,64,green);dot(c,ref,64,green);dot(c,235,64,green);}else dot(c,ref,64,green);}
    if(a==1){stroke(c,ref-32,64,ref+32,64,green,10);dot(c,ref,64,dark);}
    if(a==2){dot(c,ref-48,64,green);stroke(c,ref-40,49,ref,49,green,2);stroke(c,ref-7,44,ref,49,green,2);stroke(c,ref-7,54,ref,49,green,2);}
    if(a==3){stroke(c,ref-60,64,ref,64,green,8);dot(c,ref,64,dark);}
    text(c,"과거",38,110,11,dark);text(c,"미래",284,110,11,dark);c.restore();
   }
  };
  v.setContentDescription(tenseGroup(index)+" "+aspect(index)+" 시간 개념 그림");p.addView(v,new LinearLayout.LayoutParams(-1,dp(a,124)));
 }
 /** Semantic relation cards, not a fabricated parse of arbitrary English. */
 static void relation(Activity a,LinearLayout p,String left,String link,String right){
  LinearLayout band=new LinearLayout(a);band.setGravity(Gravity.CENTER_VERTICAL);band.setPadding(0,dp(a,6),0,dp(a,6));
  TextView l=new TextView(a),mid=new TextView(a),r=new TextView(a);
  for(TextView t:new TextView[]{l,mid,r}){t.setGravity(Gravity.CENTER);t.setTextSize(14);t.setTextColor(0xff20342a);t.setPadding(dp(a,4),dp(a,9),dp(a,4),dp(a,9));}
  l.setText(left);r.setText(right);mid.setText(link);GradientDrawable bg1=new GradientDrawable();bg1.setCornerRadius(dp(a,8));bg1.setColor(0xffe3ede7);l.setBackground(bg1);GradientDrawable bg2=new GradientDrawable();bg2.setCornerRadius(dp(a,8));bg2.setColor(0xffd1e8dc);r.setBackground(bg2);
  band.addView(l,new LinearLayout.LayoutParams(0,-2,1));band.addView(mid,new LinearLayout.LayoutParams(0,-2,0.8f));band.addView(r,new LinearLayout.LayoutParams(0,-2,1));p.addView(band);
 }
 static String[] grammarParts(String name){
  switch(name){
   case "관사":return new String[]{"a dog","처음 → 다시","the dog"};
   case "관계사":return new String[]{"the stroller","어떤 것?","we bought"};
   case "관계부사":return new String[]{"장소","where","만난 사건"};
   case "명사절":return new String[]{"모르다","무엇을?","if she's asleep"};
   case "접속사":return new String[]{"I was tired","but","I kept going"};
   case "부사절":return new String[]{"전화하기","when","집에 도착"};
   case "to부정사":return new String[]{"멈추다","목적 →","커피 사기"};
   case "동명사":return new String[]{"stop","활동 중단","drinking coffee"};
   case "분사":return new String[]{"baby","어떤 모습?","sleeping"};
   case "과거분사":return new String[]{"닫는 사건","결과 →","닫힌 문"};
   case "수동태":return new String[]{"주문","받는 대상에 초점","배달 완료"};
   case "조건":return new String[]{"if it rains","조건 →","stay home"};
   case "가정법":return new String[]{"시간이 부족함","가상 조건 →","같이 가기"};
   case "과거 가정":return new String[]{"이미 지난 일","다른 과거 가정","전화했을 텐데"};
   case "비교":return new String[]{"this one","더 편함","다른 선택지"};
   case "간접의문":return new String[]{"Do you know","무엇을?","where she is"};
   case "대명사·재귀":return new String[]{"She","직접","herself"};
   case "구동사":return new String[]{"pick","결합","up"};
   case "조동사 완료":return new String[]{"지난 사건","추론 / 후회","현재 판단"};
   case "축약과 약화":return new String[]{"they will","축약 →","they'll"};
   default:return new String[]{"상황","의미 연결","실제 표현"};
  }
 }
 static void grammarImage(Activity a,LinearLayout p,String name){String[] x=grammarParts(name);relation(a,p,x[0],x[1],x[2]);}
 static void modalImage(Activity a,LinearLayout p,int i){
  String[][] frames={{"화자","직접 지시","행동"},{"화자","일상 부탁","상대"},{"화자","완곡한 부탁","상대"},{"화자","불편 여부","상대"},{"관찰","가능성","추정"},{"관찰 근거","강한 추론","판단"},{"지난 행동","되돌아봄","후회"},{"지난 사건","근거로 추론","현재 판단"}};
  String[] f=frames[i];relation(a,p,f[0],f[1],f[2]);
 }
 static String[][] usageParts(String usage){
  java.util.ArrayList<String[]> out=new java.util.ArrayList<>();
  String label="상세 해설";StringBuilder body=new StringBuilder();
  for(String s:usage.split("\\r?\\n",-1)){
   int pos=s.indexOf(':');String prefix=pos>=0?s.substring(0,pos).trim():"";
   boolean known=java.util.Arrays.asList("상황","이미지","구조","비교","확장").contains(prefix);
   if(known){if(body.length()>0)out.add(new String[]{label,body.toString().trim()});label=prefix;body.setLength(0);body.append(s.substring(pos+1).trim());}
   else{if(body.length()>0)body.append('\n');body.append(s);}
  }
  if(body.length()>0)out.add(new String[]{label,body.toString().trim()});
  return out.toArray(new String[0][]);
 }
 static void usage(Activity a,LinearLayout p,String usage,Runnable stop){
  String[][] parts=usageParts(usage);
  if(parts.length==0)return;
  for(String[] part:parts){if(part[1].isEmpty())continue;LinearLayout c=VoiceDashboard959.section961(a,p,part[0],false);line(a,c,part[1],15);}
 }

}
