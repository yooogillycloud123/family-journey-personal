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
 private static java.util.List<MoaGuide865> guides(Object s,String tab)throws Exception{
  java.util.ArrayList<MoaGuide865> out=new java.util.ArrayList<>();
  org.json.JSONObject card=(org.json.JSONObject)f(s,"card");
  if(card==null)return out;
  org.json.JSONArray qs=card.optJSONArray("dialogue");if(qs==null)return out;
  java.util.HashSet<String> seen=new java.util.HashSet<>();
  for(int i=0;i<qs.length();i++){
   org.json.JSONObject q=qs.optJSONObject(i);if(q==null)continue;
   MoaGuide865 g=MoaGuide865.parse(q.optString("pattern"),card.optString("en"),card.optString("story"),q.optString("question"));
   if(g!=null&&g.forTab(tab)&&seen.add(g.kind+"\n"+g.source))out.add(g);
  }
  return out;
 }
 private static void guidePopup(Object s,Activity a,String tab,View legacy,ScrollView original){
  try{
   if(a.isFinishing()||a.isDestroyed()||!Boolean.TRUE.equals(f(s,"opened"))||!tab.equals(f(s,"tab")))return;
   stop(s);
   java.util.List<MoaGuide865> gs=guides(s,tab);
   if(gs.isEmpty()&&legacy!=null){popup(s,a,legacy,"표현·문법 · 기존 표현 사전",original);return;}
   LinearLayout content=new LinearLayout(a);content.setOrientation(1);content.setPadding(dp(a,18),dp(a,12),dp(a,18),dp(a,14));
   TextView intro=new TextView(a);intro.setTextColor(0xff245b46);intro.setTextSize(14);
   intro.setText(gs.isEmpty()?"이 카드에는 문장별 생성 해설이 아직 없습니다. 기존 학습자료는 그대로 보존됩니다.":"현재 학습자료의 원문과 일치하는 AI 생성 해설 · 말하기 질문까지 함께 익히세요.");
   content.addView(intro);
   for(MoaGuide865 g:gs){
    TextView title=new TextView(a);title.setTextSize(14);title.setTextColor(0xff245b46);title.setTypeface(null,1);title.setPadding(0,dp(a,16),0,dp(a,5));
    title.setText("ASK".equals(g.kind)?"질문하기 · 실제 회화 패턴":"READ".equals(g.kind)?"독해 · 순차 의미 누적":"이야기 · 생활 표현");content.addView(title);
    TextView src=new TextView(a);src.setText(g.source);src.setTextSize(17);src.setTextColor(0xff202b24);src.setTextIsSelectable(true);content.addView(src);
    TextView exp=new TextView(a);exp.setText(g.explanation);exp.setTextSize(15);exp.setPadding(0,dp(a,7),0,dp(a,9));exp.setLineSpacing(dp(a,3),1.1f);content.addView(exp);
   }
   ScrollView reader=new ScrollView(a);reader.addView(content,new ScrollView.LayoutParams(-1,-2));
   AlertDialog.Builder builder=new AlertDialog.Builder(a).setTitle("표현·문법 · 일상 영어").setView(reader).setPositiveButton("닫기",null);
   if(legacy!=null)builder.setNeutralButton("기존 표현 사전",(d,w)->popup(s,a,legacy,"표현·문법 · 기존 표현 사전",original));
   builder.show();
  }catch(Exception e){android.util.Log.w("MOA865","Generated guide unavailable",e);if(legacy!=null)popup(s,a,legacy,"표현·문법 · 기존 표현 사전",original);}
 }
 private static void askPopup(Object s,Activity a){
  try{
   if(!Boolean.TRUE.equals(f(s,"opened"))||!"회화".equals(f(s,"tab"))||a.isFinishing()||a.isDestroyed())return;
   org.json.JSONObject c=(org.json.JSONObject)f(s,"card");org.json.JSONArray rows=c==null?null:c.optJSONArray("dialogue");if(rows==null||rows.length()==0)return;
   int idx=Math.max(0,Math.min(rows.length()-1,((Number)f(s,"question")).intValue()));org.json.JSONObject q=rows.optJSONObject(idx);
   if(q==null||q.optString("questionKo").trim().isEmpty()||q.optString("question").trim().isEmpty())return;
   stop(s);LinearLayout content=new LinearLayout(a);content.setOrientation(1);content.setPadding(dp(a,18),dp(a,12),dp(a,18),dp(a,14));
   TextView hint=new TextView(a);hint.setText("상황에 맞게 먼저 영어로 질문해 보세요. 아래 예시는 연습용 질문과 답변입니다.");hint.setTextSize(13);content.addView(hint);
   TextView ko=new TextView(a);ko.setText(q.optString("questionKo"));ko.setTextSize(18);ko.setPadding(0,dp(a,12),0,dp(a,8));content.addView(ko);
   LinearLayout result=new LinearLayout(a);result.setOrientation(1);result.setVisibility(View.GONE);
   TextView en=new TextView(a);en.setText(q.optString("question"));en.setTextSize(18);en.setTextColor(0xff245b46);en.setTextIsSelectable(true);result.addView(en);
   TextView ans=new TextView(a);ans.setText("예시 답변\n"+q.optString("answer")+"\n"+q.optString("answerKo"));ans.setTextSize(15);ans.setPadding(0,dp(a,12),0,dp(a,6));result.addView(ans);
   MoaGuide865 g=MoaGuide865.parse(q.optString("pattern"),c.optString("en"),c.optString("story"),q.optString("question"));
   if(g!=null&&"ASK".equals(g.kind)){TextView note=new TextView(a);note.setText(g.explanation);note.setTextSize(14);result.addView(note);}
   Button reveal=new Button(a);reveal.setAllCaps(false);reveal.setText("영어로 질문한 뒤 확인");reveal.setOnClickListener(v->{boolean open=result.getVisibility()!=View.VISIBLE;result.setVisibility(open?View.VISIBLE:View.GONE);reveal.setText(open?"다시 가리고 질문하기":"영어로 질문한 뒤 확인");});content.addView(reveal);content.addView(result);
   ScrollView sc=new ScrollView(a);sc.addView(content,new ScrollView.LayoutParams(-1,-2));new AlertDialog.Builder(a).setTitle("질문하기 · 셀프 통역").setView(sc).setPositiveButton("닫기",null).show();
  }catch(Exception e){android.util.Log.w("MOA865","Ask practice unavailable",e);}
 }
 private static void askToolbar(Object s)throws Exception{
  Activity a=(Activity)f(s,"a");LinearLayout sheet=(LinearLayout)f(s,"sheet");ScrollView scroll=(ScrollView)f(s,"scroll");org.json.JSONObject c=(org.json.JSONObject)f(s,"card");
  if(a==null||sheet==null||scroll==null||c==null||c.optJSONArray("dialogue")==null||c.optJSONArray("dialogue").length()==0||sheet.indexOfChild(scroll)<0||sheet.findViewWithTag("moa.toolbar865.ask")!=null)return;
  TextView t=label(a,"질문하기 · 한글 보고 영어로 말하기",()->askPopup(s,a));t.setTag("moa.toolbar865.ask");sheet.addView(t,sheet.indexOfChild(scroll),new LinearLayout.LayoutParams(-1,-2));
 }
 public static void apply(Object s){
  try{
   if(!Boolean.TRUE.equals(f(s,"opened"))||!"english".equals(f(s,"subject")))return;
   String tab=String.valueOf(f(s,"tab"));if("회화".equals(tab)){askToolbar(s);return;}if(!"이야기".equals(tab)&&!"독해".equals(tab))return;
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
   {final View v=rules;add(row,label(a,"표현·문법",()->guidePopup(s,a,tab,v,scroll)));if(grammar!=null)grammar.setVisibility(View.GONE);}
   final View v=video,vo=voice;add(row,label(a,"원어민 표현",()->v.performClick()));add(row,label(a,"음성 설정",()->vo.performClick()));((View)video.getParent()).setVisibility(View.GONE);
   sheet.addView(row,sheet.indexOfChild(scroll),new LinearLayout.LayoutParams(-1,-2));
  }catch(Exception e){android.util.Log.i("MOA855","Study toolbar unavailable; original layout retained");}
 }
}
