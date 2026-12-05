package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;

/** Keep story/reading tools outside the original ScrollView. Reuse original
 * translation speech blocks, grammar exercises and provider/voice listeners. */
public final class MoaToolbar855 {
 private static Object f(Object s,String k)throws Exception{Field x=s.getClass().getDeclaredField(k);x.setAccessible(true);return x.get(s);}
 private static int dp(Activity a,int n){return Math.round(a.getResources().getDisplayMetrics().density*n);}
 private static void stop(Object s){try{Method m=s.getClass().getDeclaredMethod("stopSpeech");m.setAccessible(true);m.invoke(s);}catch(Exception ignored){}}
 private static TextView label(Activity a,String name,Runnable click){
  TextView t=new TextView(a);t.setText(name);t.setTextColor(0xff245b46);t.setTextSize(12);t.setGravity(Gravity.CENTER);t.setMinHeight(dp(a,38));t.setPadding(dp(a,2),0,dp(a,2),0);
  t.setBackgroundColor(0xffeef4ef);t.setClickable(true);t.setFocusable(true);t.setOnClickListener(v->click.run());return t;
 }
 private static void add(LinearLayout row,TextView t){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1);p.setMargins(1,1,1,1);row.addView(t,p);}
 private static String text(View v){return v instanceof TextView?((TextView)v).getText().toString():"";}
 private static View find(View v,String exact){
  if(exact.equals(text(v)))return v;
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){View x=find(g.getChildAt(i),exact);if(x!=null)return x;}}
  return null;
 }
 private static View sibling(View v){
  if(!(v.getParent() instanceof ViewGroup))return null;ViewGroup p=(ViewGroup)v.getParent();int i=p.indexOfChild(v);return i>=0&&i+1<p.getChildCount()?p.getChildAt(i+1):null;
 }
 private static void popup(Object s,Activity a,View content,String title,ScrollView original){
  if(a.isDestroyed()||a.isFinishing()||!(content.getParent() instanceof LinearLayout)||!original.isAttachedToWindow())return;
  final LinearLayout parent=(LinearLayout)content.getParent();final int index=parent.indexOfChild(content),y=original.getScrollY();
  final ViewGroup.LayoutParams params=content.getLayoutParams();stop(s);
  parent.removeView(content);content.setVisibility(View.VISIBLE);
  ScrollView reader=new ScrollView(a);reader.setFillViewport(false);LinearLayout inner=new LinearLayout(a);inner.setOrientation(1);inner.setPadding(dp(a,16),dp(a,10),dp(a,16),dp(a,10));reader.addView(inner,new ScrollView.LayoutParams(-1,-2));inner.addView(content,new LinearLayout.LayoutParams(-1,-2));
  AlertDialog dialog=new AlertDialog.Builder(a).setTitle(title).setView(reader).setPositiveButton("닫기",null).create();
  dialog.setOnDismissListener(d->{stop(s);inner.removeView(content);content.setVisibility(View.GONE);if(parent.isAttachedToWindow()&&content.getParent()==null){parent.addView(content,Math.min(index,parent.getChildCount()),params);original.post(()->original.scrollTo(0,y));}});
  try{dialog.show();}catch(Exception e){inner.removeView(content);content.setVisibility(View.GONE);if(content.getParent()==null)parent.addView(content,Math.min(index,parent.getChildCount()),params);}
 }
 public static void apply(Object s){
  try{
   if(!Boolean.TRUE.equals(f(s,"opened"))||!"english".equals(f(s,"subject")))return;
   String tab=String.valueOf(f(s,"tab"));if(!"이야기".equals(tab)&&!"독해".equals(tab))return;
   Activity a=(Activity)f(s,"a");LinearLayout sheet=(LinearLayout)f(s,"sheet"),body=(LinearLayout)f(s,"body");ScrollView scroll=(ScrollView)f(s,"scroll");
   if(a==null||sheet==null||body==null||scroll==null||sheet.findViewWithTag("moa.toolbar855")!=null||sheet.indexOfChild(scroll)<0||body.getChildCount()!=1)return;
   View card=body.getChildAt(0);if(!(card instanceof LinearLayout))return;
   View translate=find(card,"뜻 보기");if(translate==null)translate=find(card,"EN 보기");
   View grammar=find(card,"표현·문법 ▾"),voice=find(card,"음성 설정"),video=card.findViewWithTag("moa835-context-video");
   View translationRow=translate!=null&&translate.getParent() instanceof View?(View)translate.getParent():null;
   View translation=translationRow==null?null:sibling(translationRow),rules=grammar==null?null:sibling(grammar);
   // Fail closed on changed render shape: leave all original buttons in place.
   if(translation!=null&&(!(translation instanceof LinearLayout)||translation.getParent()!=card||translation.getVisibility()!=View.GONE))return;
   if(rules!=null&&(!(rules instanceof LinearLayout)||rules.getParent()!=card||rules.getVisibility()!=View.GONE))return;
   if(video==null||voice==null||video.getParent()!=voice.getParent()||!(video.getParent() instanceof View)||((View)video.getParent()).getParent()!=card)return;
   LinearLayout row=new LinearLayout(a);row.setTag("moa.toolbar855");row.setGravity(Gravity.CENTER_VERTICAL);
   if(translation!=null){final View v=translation;final String title=text(translate);add(row,label(a,title,()->popup(s,a,v,title,scroll)));translationRow.setVisibility(View.GONE);}
   if(rules!=null){final View v=rules;add(row,label(a,"표현·문법",()->popup(s,a,v,"표현·문법",scroll)));grammar.setVisibility(View.GONE);}
   final View v=video,vo=voice;add(row,label(a,"원어민 표현",()->v.performClick()));add(row,label(a,"음성 설정",()->vo.performClick()));((View)video.getParent()).setVisibility(View.GONE);
   sheet.addView(row,sheet.indexOfChild(scroll),new LinearLayout.LayoutParams(-1,-2));
  }catch(Exception e){android.util.Log.i("MOA855","Study toolbar unavailable; original layout retained");}
 }
}
