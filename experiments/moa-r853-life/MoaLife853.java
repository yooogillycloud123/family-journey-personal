package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.content.*;
import android.os.*;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;
import android.graphics.Color;
import java.lang.reflect.*;
import java.lang.ref.WeakReference;
import java.util.*;
import org.json.*;

/** Minimal hooks into the exact native gallery. No alternate image/video owner. */
public final class MoaLife853 {
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static final WeakHashMap<View,String> OPEN_CHECK=new WeakHashMap<>();
 private static Object field(Object o,String n)throws Exception{
  if(o==null)throw new IllegalArgumentException(n);
  for(Class<?> c=o.getClass();c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(n);f.setAccessible(true);return f.get(o);}catch(NoSuchFieldException ignored){}
  throw new NoSuchFieldException(n);
 }
 private static Object invoke(Object o,String n,Class<?>[] types,Object...args)throws Exception{
  Method m=o.getClass().getDeclaredMethod(n,types);m.setAccessible(true);return m.invoke(o,args);
 }
 private static WebView web(Object s)throws Exception{
  Object w=field(s,"web");if(!(w instanceof WeakReference))return null;
  Object v=((WeakReference<?>)w).get();if(!(v instanceof WebView))return null;
  WebView x=(WebView)v;String url=x.getUrl();return url!=null&&url.startsWith("https://familyjourney.local/")?x:null;
 }
 private static String str(Object s,String key)throws Exception{return String.valueOf(field(s,key));}
 private static Object gallery(Object s)throws Exception{
  Activity a=(Activity)field(s,"a");Object g=field(a,"unifiedGallery");
  if(g==null||!"com.juhyeon.familyjourney.MoaNativeGallery".equals(g.getClass().getName())||!Boolean.TRUE.equals(field(g,"open"))||field(s,"host")!=field(g,"host"))return null;
  return g;
 }
 private static boolean current(Object s,String day,String id)throws Exception{
  if(!Boolean.TRUE.equals(field(s,"opened"))||!day.equals(str(s,"day"))||!id.equals(str(s,"media")))return false;
  Object g=gallery(s);if(g==null)return false;List<?> ids=(List<?>)field(g,"ids");int i=((Number)field(g,"index")).intValue();
  return i>=0&&i<ids.size()&&id.equals(String.valueOf(ids.get(i)));
 }
 private static int dp(Activity a,int n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private static TextView text(Activity a,String t,int sz){TextView v=new TextView(a);v.setTextColor(0xff263b31);v.setTextSize(sz);v.setPadding(dp(a,5),dp(a,7),dp(a,5),dp(a,7));v.setText(t);return v;}
 private static Button button(Activity a,String t,Runnable r){Button b=new Button(a);b.setText(t);b.setAllCaps(false);b.setTextSize(12);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(a,40));b.setPadding(dp(a,3),0,dp(a,3),0);b.setOnClickListener(v->r.run());return b;}
 private static void equal(LinearLayout row,View v){row.addView(v,new LinearLayout.LayoutParams(0,-2,1));}
 private static void toast(Activity a,String t){Toast.makeText(a,t,Toast.LENGTH_SHORT).show();}
 public static void afterAttach(Object s){
  try{
   if(Boolean.TRUE.equals(field(s,"opened")))return;
   View entry=(View)field(s,"entry");if(entry==null||entry.getParent()==null)return;
   String day=str(s,"day"),id=str(s,"media"),key=day+"|"+id;
   if(!key.matches("\\d{4}-\\d{2}-\\d{2}\\|v?\\d{1,18}"))return;
   Object g=gallery(s);if(g==null)return;List<?> ids=(List<?>)field(g,"ids");int idx=((Number)field(g,"index")).intValue();
   if(idx<0||idx>=ids.size()||!id.equals(String.valueOf(ids.get(idx)))||key.equals(OPEN_CHECK.get(entry)))return;
   WebView w=web(s);if(w==null)return;OPEN_CHECK.put(entry,key);
   w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.takeStudyOpen853("+JSONObject.quote(day)+","+JSONObject.quote(id)+")",value->{
    try{if("true".equals(value)&&!Boolean.TRUE.equals(field(s,"opened"))&&field(s,"entry")==entry&&gallery(s)==g&&day.equals(str(s,"day"))&&id.equals(str(s,"media")))invoke(s,"openSheet",new Class<?>[0]);}catch(Exception ignored){}
   });
  }catch(Exception ignored){}
 }
 public static void afterRender(Object s){
  try{
   if(!Boolean.TRUE.equals(field(s,"opened")))return;Activity a=(Activity)field(s,"a");LinearLayout sheet=(LinearLayout)field(s,"sheet");
   if(sheet==null||sheet.findViewWithTag("moa.life853.footer")!=null)return;
   Object g=gallery(s);if(g==null)return;List<?> ids=(List<?>)field(g,"ids");int index=((Number)field(g,"index")).intValue(),size=ids.size();
   String day=str(s,"day"),id=str(s,"media");if(index<0||index>=size||!id.equals(String.valueOf(ids.get(index))))return;
   LinearLayout row=new LinearLayout(a);row.setTag("moa.life853.footer");row.setGravity(Gravity.CENTER_VERTICAL);
   Button prev=button(a,"‹ 이전",()->navigate(s,-1)),next=button(a,"다음 ›",()->navigate(s,1));prev.setEnabled(index>0);next.setEnabled(index+1<size);
   equal(row,prev);TextView count=text(a,(index+1)+"/"+size,12);count.setGravity(Gravity.CENTER);row.addView(count,new LinearLayout.LayoutParams(dp(a,48),-2));equal(row,next);
   final Button[] star={null};star[0]=button(a,"☆ 저장",()->favorite(s,day,id,star[0],true));star[0].setEnabled(false);equal(row,star[0]);equal(row,button(a,"학습 모음",()->{try{invoke(s,"stopSpeech",new Class<?>[0]);new Shelf(a,web(s),s).show();}catch(Exception e){toast(a,"학습 모음을 열 수 없습니다.");}}));
   MoaRefine857.placeHeader(sheet,row,a,count,prev,next,star[0]);favorite(s,day,id,star[0],false);
  }catch(Exception e){android.util.Log.i("MOA853","Study footer not available");}
 }
 private static void navigate(Object s,int delta){
  try{
   Object g=gallery(s);if(g==null)return;String day=str(s,"day"),id=str(s,"media");if(!current(s,day,id))return;
   List<?> ids=(List<?>)field(g,"ids");int at=((Number)field(g,"index")).intValue(),to=at+delta;if(to<0||to>=ids.size())return;
   invoke(s,"stopSpeech",new Class<?>[0]);invoke(g,"navigate",new Class<?>[]{int.class},to);
   // Original gallery tick owns media identity, loading and card epoch.
  }catch(Exception e){try{toast((Activity)field(s,"a"),"사진 이동을 완료하지 못했습니다.");}catch(Exception ignored){}}
 }
 private static void favorite(Object s,String day,String id,Button b,boolean toggle){
  try{
   if(!current(s,day,id))return;WebView w=web(s);if(w==null)return;
   b.setEnabled(false);
   w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.galleryFavorite853("+JSONObject.quote(day)+","+JSONObject.quote(id)+","+JSONObject.quote(toggle?"toggle":"read")+")",v->{
    try{if(!current(s,day,id)||b.getParent()==null)return;Object x=new JSONTokener(v).nextValue();if(!(x instanceof JSONObject))return;
     JSONObject j=(JSONObject)x;boolean saved=j.optBoolean("saved");b.setText(saved?"★":"☆");b.setContentDescription(saved?"학습 즐겨찾기 해제":"학습 즐겨찾기 저장");
     b.setEnabled(saved||field(s,"card") instanceof JSONObject);if(toggle&&!j.optBoolean("ok"))toast((Activity)field(s,"a"),"저장할 학습 카드가 없거나 저장하지 못했습니다.");
    }catch(Exception ignored){}
   });
  }catch(Exception ignored){}
 }
 private static final class Shelf {
  final Activity a;final WebView w;final Object owner;final Dialog d;final LinearLayout root,content;final Spinner mode,type;final EditText search;final TextView status;
  JSONObject data;int generation=0,openSequence=0;boolean closed;Object speech;
  Shelf(Activity a,WebView w,Object owner){
   this.a=a;this.w=w;this.owner=owner;d=new Dialog(a);root=new LinearLayout(a);root.setOrientation(1);root.setPadding(dp(a,10),dp(a,8),dp(a,10),dp(a,10));root.setBackgroundColor(Color.WHITE);
   LinearLayout top=new LinearLayout(a);TextView title=text(a,"나의 학습 모음",19);top.addView(title,new LinearLayout.LayoutParams(0,-2,1));top.addView(button(a,"닫기",()->d.dismiss()));root.addView(top);
   mode=spinner("즐겨찾기","전체 학습자료","내 기록 번역만");type=spinner("카드","단어 빈도","패턴 빈도","문장 빈도");LinearLayout choices=new LinearLayout(a);equal(choices,mode);equal(choices,type);root.addView(choices);
   search=new EditText(a);search.setSingleLine(true);search.setTextSize(14);search.setHint("영어·한글 검색");root.addView(search);
   status=text(a,"",12);root.addView(status);ScrollView sc=new ScrollView(a);content=new LinearLayout(a);content.setOrientation(1);sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));d.setContentView(root);
   mode.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){reload();}public void onNothingSelected(AdapterView<?> p){}});
   type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){draw();}public void onNothingSelected(AdapterView<?> p){}});
   search.addTextChangedListener(new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int b,int c){draw();}public void afterTextChanged(android.text.Editable e){}});
   d.setOnDismissListener(x->{closed=true;generation++;if(speech!=null){closeVoice();speech=null;}});
  }
  Spinner spinner(String... values){Spinner s=new Spinner(a);ArrayAdapter<String> ad=new ArrayAdapter<>(a,android.R.layout.simple_spinner_item,values);ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(ad);return s;}
  void show(){if(w==null){toast(a,"학습 저장소 연결 없음");return;}d.show();if(d.getWindow()!=null){d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.WHITE));d.getWindow().setLayout(-1,-1);}reload();}
  void reload(){if(closed||w==null||!d.isShowing())return;int seq=++generation;String m=new String[]{"favorites","all","my-record"}[Math.max(0,mode.getSelectedItemPosition())];data=null;content.removeAllViews();status.setText("학습자료 불러오는 중");poll(seq,m,UUID.randomUUID().toString(),0);}
  void poll(int seq,String m,String token,int n){
   if(closed||seq!=generation)return;
   if(n>=30){status.setText("학습자료 읽기 시간 초과");return;}
   w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.galleryShelfNative853("+JSONObject.quote(m)+","+JSONObject.quote(token)+")",v->{
    if(closed||seq!=generation)return;
    try{Object x=new JSONTokener(v).nextValue();if(x instanceof JSONObject){data=(JSONObject)x;if(data.optBoolean("error")){status.setText("학습 저장소 읽기 실패");return;}draw();return;}}catch(Exception ignored){}
    MAIN.postDelayed(()->poll(seq,m,token,n+1),350);
   });
  }
  void draw(){
   if(closed||data==null)return;content.removeAllViews();status.setText(data.optInt("cardCount")+"개 카드 · 내 기록 분리 확인 "+data.optInt("recordCount")+"개");
   String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);String k=new String[]{"items","words","patterns","sentences"}[Math.max(0,type.getSelectedItemPosition())];JSONArray rows=data.optJSONArray(k);if(rows==null)return;
   if(!"items".equals(k))content.addView(text(a,"카드 수 기준 정렬 · 생성된 학습 문장 내 빈도",12));
   int shown=0;
   for(int i=0;i<rows.length();i++){
    JSONObject item=rows.optJSONObject(i);if(item==null)continue;String label="items".equals(k)?item.optString("day")+" · "+item.optString("summary"):item.optString("label")+(item.optString("ko").isEmpty()?"":" · "+item.optString("ko"));
    if(!q.isEmpty()&&!label.toLowerCase(Locale.ROOT).contains(q))continue;shown++;
    if("items".equals(k)){
     String day=item.optString("day"),id=item.optString("id");LinearLayout cardRow=new LinearLayout(a);cardRow.setGravity(Gravity.CENTER_VERTICAL);cardRow.setPadding(0,dp(a,6),0,dp(a,6));
     cardRow.addView(MoaRefine857.thumbnail(a,id,72),new LinearLayout.LayoutParams(dp(a,72),dp(a,72)));
     LinearLayout desc=new LinearLayout(a);desc.setOrientation(1);TextView date=text(a,(item.optBoolean("saved")?"★ ":"")+day+" · "+(id.startsWith("v")?"영상":"사진"),13);desc.addView(date);
     TextView summary=text(a,item.optString("summary"),13);summary.setMaxLines(3);summary.setEllipsize(android.text.TextUtils.TruncateAt.END);desc.addView(summary);desc.addView(button(a,"원본 학습 열기 ›",()->openOriginal(day,id)));cardRow.addView(desc,new LinearLayout.LayoutParams(0,-2,1));
     content.addView(cardRow);cardRow.setClickable(true);cardRow.setOnClickListener(v->openOriginal(day,id));TextView preview=button(a,"내용 미리보기",()->detail(day,id));content.addView(preview);
    }
    else{TextView t=text(a,label+"\n"+item.optInt("cards")+"개 카드 · "+item.optInt("n")+"회",14);content.addView(t);}
   }
   if(shown==0)content.addView(text(a,"표시할 항목이 없습니다.",14));else if("items".equals(k)&&data.optInt("cardCount")>rows.length())content.addView(text(a,"최근 "+rows.length()+"개 카드 표시 · 빈도는 전체 선택 범위 기준",12));
  }
  void openOriginal(String day,String id){
   if(closed||!day.matches("\\d{4}-\\d{2}-\\d{2}")||!id.matches("v?\\d{1,18}"))return;
   final int seq=++openSequence;
   if(MoaRefine857.openSaved(owner,w,day,id,()->!closed&&seq==openSequence,()->{d.dismiss();}))return;
   toast(a,"원본 학습을 열 수 없습니다. 사진·영상 접근 권한을 확인해 주세요.");
  }
  void detail(String day,String id){
   if(!day.matches("\\d{4}-\\d{2}-\\d{2}")||!id.matches("v?\\d{1,18}"))return;
   w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.galleryCard("+JSONObject.quote(day)+","+JSONObject.quote(id)+")",v->{
    if(closed)return;try{Object x=new JSONTokener(v).nextValue();if(!(x instanceof JSONObject))return;JSONObject j=(JSONObject)x;
     LinearLayout b=new LinearLayout(a);b.setOrientation(1);ScrollView sc=new ScrollView(a);sc.addView(b);
     b.addView(MoaRefine857.thumbnail(a,id,160),new LinearLayout.LayoutParams(-1,dp(a,160)));final AlertDialog[] preview={null};b.addView(button(a,"원본 사진·영상 + 기존 학습 화면 열기 ›",()->{if(preview[0]!=null)preview[0].dismiss();openOriginal(day,id);}));String en=j.optString("story");b.addView(text(a,en,17));b.addView(text(a,j.optString("storyKo"),15));
     b.addView(button(a,"▶ 기기 음성으로 듣기",()->listen(en)));
     b.addView(text(a,"독해",16));b.addView(text(a,j.optString("en")+"\n"+j.optString("ko"),15));
     JSONArray dialogue=j.optJSONArray("dialogue");if(dialogue!=null){b.addView(text(a,"회화",16));for(int i=0;i<dialogue.length();i++){JSONObject xq=dialogue.optJSONObject(i);if(xq!=null)b.addView(text(a,xq.optString("question")+"\n"+xq.optString("questionKo")+"\n"+xq.optString("answer")+"\n"+xq.optString("answerKo")+"\n"+xq.optString("pattern"),14));}}
     JSONArray words=j.optJSONArray("words");if(words!=null)for(int i=0;i<words.length();i++){JSONObject word=words.optJSONObject(i);if(word!=null)b.addView(text(a,word.optString("en")+" · "+word.optString("ko")+"\n"+word.optString("example")+"\n"+word.optString("exampleKo"),14));}
     JSONArray quizzes=j.optJSONArray("quiz");if(quizzes!=null){b.addView(text(a,"퀴즈",16));for(int i=0;i<quizzes.length();i++){JSONObject quiz=quizzes.optJSONObject(i);if(quiz==null)continue;b.addView(text(a,quiz.optString("question")+"\n"+quiz.optString("questionKo"),14));JSONArray ch=quiz.optJSONArray("choices");if(ch!=null){int correct=quiz.optInt("answer",-1);for(int k=0;k<ch.length();k++){final int choice=k;b.addView(button(a,ch.optString(k),()->toast(a,choice==correct?"정답입니다.":"다시 생각해 보세요.")));}}}}
     b.addView(button(a,"즐겨찾기 추가·해제",()->w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.galleryFavorite853("+JSONObject.quote(day)+","+JSONObject.quote(id)+",'toggle')",result->{toast(a,"학습 모음 갱신");reload();})));
     AlertDialog ad=new AlertDialog.Builder(a).setTitle(day+" · 학습자료").setView(sc).setNegativeButton("닫기",null).create();ad.setOnDismissListener(z->{stopVoice();});preview[0]=ad;ad.show();
    }catch(Exception e){toast(a,"학습자료 읽기 실패");}
   });
  }
  void stopVoice(){if(speech!=null)try{invoke(speech,"stop",new Class<?>[]{String.class},(Object)null);}catch(Exception ignored){}}
  void closeVoice(){if(speech!=null)try{invoke(speech,"close",new Class<?>[0]);}catch(Exception ignored){}finally{speech=null;}}
  void listen(String en){if(en.trim().isEmpty())return;try{
   closeVoice();Class<?> cls=Class.forName("com.juhyeon.familyjournea.ai.MoaSpeech761");Constructor<?> ctor=cls.getDeclaredConstructor(Activity.class,java.util.function.Consumer.class);ctor.setAccessible(true);java.util.function.Consumer<JSONObject> sink=e->{if("error".equals(e.optString("kind")))toast(a,e.optString("message"));};speech=ctor.newInstance(a,sink);
   JSONArray q=new JSONArray();for(int i=0;i<en.length();){int end=Math.min(en.length(),i+1800);if(end<en.length()&&Character.isHighSurrogate(en.charAt(end-1)))end--;q.put(new JSONObject().put("text",en.substring(i,end)).put("lang","en-US"));i=end;}
   invoke(speech,"start",new Class<?>[]{String.class,JSONArray.class,double.class,int.class,int.class,int.class},UUID.randomUUID().toString(),q,1d,1,0,0);
  }catch(Exception e){toast(a,"기기 음성을 재생할 수 없습니다.");}}
 }
}
