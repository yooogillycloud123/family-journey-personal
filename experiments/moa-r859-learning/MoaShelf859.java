package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.graphics.Color;
import android.text.*;
import android.text.method.LinkMovementMethod;
import android.text.style.*;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import org.json.*;

/** Read-only saved card reader; use the original engine's real start/seek/pause/resume API. */
public final class MoaShelf859{
 private final Activity a;private final JSONObject card;private final String id,day;
 private final Runnable openOriginal,favorite;private final Dialog dialog;private final LinearLayout root,body;
 private final TextView status;private final Button play;private final ArrayList<Block> blocks=new ArrayList<>();
 private Object voice;private String voiceId="";private Block active;private int state=0;private boolean closed=false;
 private static final class Block{
  final String text;final TextView view;final ArrayList<Integer> offsets=new ArrayList<>();final JSONArray queue=new JSONArray();
  Block(String text,TextView view){this.text=text;this.view=view;int start=0;while(start<text.length()){
    int end=Math.min(start+1800,text.length());if(end<text.length()){int breakAt=text.lastIndexOf(' ',end);if(breakAt>start+100)end=breakAt;if(Character.isHighSurrogate(text.charAt(end-1)))end--;}
    String part=text.substring(start,end);if(!part.trim().isEmpty()){offsets.add(start);try{queue.put(new JSONObject().put("text",part).put("lang","en-US"));}catch(Exception ignored){}}
    start=end;
   }}
 }
 private int dp(int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private TextView text(String v,int size){TextView t=new TextView(a);t.setText(v);t.setTextSize(size);t.setTextColor(0xff263b31);t.setPadding(dp(8),dp(6),dp(8),dp(6));return t;}
 private Button button(String label,Runnable r){Button b=new Button(a);b.setText(label);b.setAllCaps(false);b.setTextSize(12);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(3),0,dp(3),0);b.setOnClickListener(v->r.run());return b;}
 private void equal(LinearLayout row,View v){row.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
 public static void show(Activity a,JSONObject card,String day,String id,Runnable open,Runnable favorite){
  if(a==null||a.isFinishing()||a.isDestroyed()||card==null)return;new MoaShelf859(a,card,day,id,open,favorite).show();
 }
 private MoaShelf859(Activity a,JSONObject c,String d,String i,Runnable o,Runnable f){
  this.a=a;card=c;day=d;id=i;openOriginal=o;favorite=f;dialog=new Dialog(a);root=new LinearLayout(a);root.setOrientation(1);root.setBackgroundColor(Color.WHITE);root.setPadding(dp(8),dp(8),dp(8),dp(8));
  LinearLayout top=new LinearLayout(a);top.addView(text(day+" · 저장한 학습",17),new LinearLayout.LayoutParams(0,-2,1));top.addView(button("닫기",()->dialog.dismiss()));root.addView(top);
  LinearLayout links=new LinearLayout(a);equal(links,button("원본 학습 열기",()->{dialog.dismiss();openOriginal.run();}));equal(links,button("표현·문법",()->grammar()));equal(links,button("즐겨찾기 변경",()->favorite.run()));root.addView(links);
  LinearLayout control=new LinearLayout(a);
  play=button("▶ 듣기",()->toggle());equal(control,play);equal(control,button("↺ 처음",()->restart()));equal(control,button("■ 정지",()->stop()));equal(control,button("원어민 표현",()->recommend()));root.addView(control);
  status=text("영어 문장 안의 단어를 누르면 해당 위치부터 듣습니다.",11);root.addView(status);
  ScrollView scroll=new ScrollView(a);body=new LinearLayout(a);body.setOrientation(1);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));dialog.setContentView(root);
  body.addView(MoaRefine857.thumbnail(a,id,180),new LinearLayout.LayoutParams(-1,dp(180)));
  add("이야기",c.optString("story"),c.optString("storyKo"));add("독해",c.optString("en"),c.optString("ko"));
  JSONArray dialogue=c.optJSONArray("dialogue");if(dialogue!=null){body.addView(text("회화",17));for(int j=0;j<dialogue.length();j++){JSONObject x=dialogue.optJSONObject(j);if(x==null)continue;add("",x.optString("question"),x.optString("questionKo"));add("",x.optString("answer"),x.optString("answerKo"));JSONArray alt=x.optJSONArray("alternatives");if(alt!=null)for(int k=0;k<alt.length();k++){JSONObject q=alt.optJSONObject(k);if(q!=null)add("",q.optString("en"),q.optString("ko"));}}}
  JSONArray words=c.optJSONArray("words");if(words!=null){body.addView(text("단어",17));for(int j=0;j<words.length();j++){JSONObject x=words.optJSONObject(j);if(x==null)continue;add("",x.optString("en"),x.optString("ko"));add("",x.optString("example"),x.optString("exampleKo"));}}
  JSONArray quiz=c.optJSONArray("quiz");if(quiz!=null){body.addView(text("퀴즈",17));for(int j=0;j<quiz.length();j++){JSONObject x=quiz.optJSONObject(j);if(x==null)continue;add("",x.optString("question"),x.optString("questionKo"));JSONArray choices=x.optJSONArray("choices");if(choices!=null)for(int k=0;k<choices.length();k++){final int choice=k;body.addView(button(choices.optString(k),()->Toast.makeText(a,choice==x.optInt("answer",-1)?"정답입니다.":"다시 생각해 보세요.",Toast.LENGTH_SHORT).show()));}}}
  dialog.setOnDismissListener(v->{closed=true;closeVoice();});
 }
 private void show(){dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.WHITE));dialog.getWindow().setLayout(-1,-1);}}
 private void add(String title,String en,String ko){
  if(!title.isEmpty())body.addView(text(title,17));
  if(!en.trim().isEmpty()){
   TextView view=text(en,16);view.setMovementMethod(LinkMovementMethod.getInstance());Block b=new Block(en,view);blocks.add(b);paint(b,-1,-1);body.addView(view);
  }
  if(!ko.trim().isEmpty())body.addView(text(ko,14));
 }
 private void paint(Block block,int start,int end){
  SpannableString sp=new SpannableString(block.text);
  for(MoaPhrase857.Word w:MoaPhrase857.words(block.text)){
   final int position=w.start;sp.setSpan(new ClickableSpan(){public void onClick(View v){listen(block,position);}public void updateDrawState(TextPaint p){p.setColor(0xff263b31);p.setUnderlineText(false);}},w.start,w.end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  }
  if(start>=0&&end>start&&end<=block.text.length())sp.setSpan(new BackgroundColorSpan(0xffc9e6d8),start,end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  block.view.setText(sp);
 }
 private Object call(String name,Class<?>[] types,Object...args)throws Exception{
  Method m=voice.getClass().getDeclaredMethod(name,types);m.setAccessible(true);return m.invoke(voice,args);
 }
 private void init()throws Exception{
  if(voice!=null)return;Class<?> cls=Class.forName("com.juhyeon.familyjournea.ai.MoaSpeech761");Constructor<?> c=cls.getDeclaredConstructor(Activity.class,java.util.function.Consumer.class);c.setAccessible(true);
  java.util.function.Consumer<JSONObject> sink=e->event(e);voice=c.newInstance(a,sink);
 }
 private void event(JSONObject e){
  if(closed||!voiceId.equals(e.optString("voiceId")))return;
  String kind=e.optString("kind");status.setText(e.optString("message"));
  if("paused".equals(kind)){state=2;play.setText("▶ 이어 듣기");}
  else if("preparing".equals(kind)||"start".equals(kind)||"range".equals(kind)){state=1;play.setText("Ⅱ 일시정지");if(active!=null){int i=e.optInt("index",-1);if(i>=0&&i<active.offsets.size()){int base=active.offsets.get(i);int s=e.optInt("start",-1),t=e.optInt("end",-1);if(s>=0&&t>s)paint(active,base+s,Math.min(active.text.length(),base+t));}}}
  else if("done".equals(kind)||"stopped".equals(kind)||"error".equals(kind)){state=0;play.setText("▶ 듣기");if(active!=null)paint(active,-1,-1);}
 }
 private void listen(Block b,int position){
  try{
   init();if(b.queue.length()==0||b.queue.length()>60)return;int i=0;for(int j=0;j<b.offsets.size();j++)if(b.offsets.get(j)<=position)i=j;
   int offset=position-b.offsets.get(i);offset=Math.max(0,Math.min(b.queue.getJSONObject(i).getString("text").length()-1,offset));
   if(active==b&&state!=0){call("seek",new Class<?>[]{String.class,int.class,int.class},voiceId,i,offset);return;}
   if(active!=null)paint(active,-1,-1);active=b;voiceId=UUID.randomUUID().toString();state=1;play.setText("Ⅱ 일시정지");
   call("start",new Class<?>[]{String.class,JSONArray.class,double.class,int.class,int.class,int.class},voiceId,b.queue,1d,1,i,offset);
  }catch(Exception e){state=0;play.setText("▶ 듣기");status.setText("음성 재생을 시작하지 못했습니다.");}
 }
 private void toggle(){try{
  if(state==1){call("pause",new Class<?>[]{String.class},voiceId);return;}
  if(state==2){call("resume",new Class<?>[]{String.class},voiceId);return;}
  if(active!=null)listen(active,0);else if(!blocks.isEmpty())listen(blocks.get(0),0);
 }catch(Exception e){status.setText("음성 재생 상태를 확인해 주세요.");}}
 private void restart(){if(active!=null)listen(active,0);else if(!blocks.isEmpty())listen(blocks.get(0),0);}
 private void stop(){try{if(voice!=null)call("stop",new Class<?>[]{String.class},voiceId);}catch(Exception ignored){}state=0;play.setText("▶ 듣기");if(active!=null)paint(active,-1,-1);}
 private void closeVoice(){try{if(voice!=null)call("close",new Class<?>[0]);}catch(Exception ignored){}voice=null;}
 private String English(){StringBuilder b=new StringBuilder();for(Block block:blocks)b.append(block.text).append('\n');return b.toString();}
 private void grammar(){
  stop();LinearLayout inner=new LinearLayout(a);inner.setOrientation(1);
  for(MoaRecommend859.Hit h:MoaRecommend859.recommend(English()))if(h.priority>=3)inner.addView(text(h.query+" · "+h.type+"\n"+h.meaning+"\n원문: "+h.source,14));
  JSONArray dialogue=card.optJSONArray("dialogue");if(dialogue!=null)for(int i=0;i<dialogue.length();i++){JSONObject x=dialogue.optJSONObject(i);if(x==null||x.optString("pattern").trim().isEmpty())continue;inner.addView(text(x.optString("answer")+"\n"+x.optString("pattern"),14));}
  for(MoaPatterns843.Rule r:MoaPatterns843.relevant(English(),16)){inner.addView(text(r.query+" · "+r.type+"\n"+r.meaning+"\n"+r.example+"\n"+r.ko,14));TextView answer=text(r.variation,15);answer.setVisibility(View.GONE);inner.addView(text("변형 연습: "+r.variationKo,13));inner.addView(button("정답 보기",()->answer.setVisibility(answer.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));inner.addView(answer);}
  if(inner.getChildCount()==0)inner.addView(text("현재 카드의 확인된 표현·문법이 없습니다.",14));
  ScrollView sc=new ScrollView(a);sc.addView(inner);new AlertDialog.Builder(a).setTitle("표현·문법 · 저장한 학습").setView(sc).setPositiveButton("닫기",null).show();
 }
 private void recommend(){stop();MoaRecommendView859.show(a,active==null?English():active.text,q->MoaGalleryLife835.searchRecommended859(a,q),()->{
  EditText f=new EditText(a);f.setSingleLine(true);f.setHint("영어 1~5단어");new AlertDialog.Builder(a).setTitle("직접 검색").setView(f).setPositiveButton("검색",(d,w)->MoaGalleryLife835.searchRecommended859(a,f.getText().toString().trim())).setNegativeButton("닫기",null).show();
 });}
}
