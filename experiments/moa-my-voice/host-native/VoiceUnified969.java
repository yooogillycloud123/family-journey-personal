package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.os.*;import android.speech.tts.*;import android.view.*;import android.widget.*;import java.lang.reflect.*;import java.lang.ref.*;import java.util.*;import java.util.function.*;import org.json.*;
/** Native diary adapter. Existing speech queue/callbacks, Kokoro model/cache/settings, and reader controls are reused. */
public final class VoiceUnified969 {
 private static final WeakHashMap<Activity,Session> sessions=new WeakHashMap<>();
 private static final Set<Application> apps=Collections.newSetFromMap(new WeakHashMap<>());
 private static final String AI="com.juhyeon.familyjournea.ai.";
 private static Field field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f;}
 private static Object get(Object o,String n)throws Exception{return field(o,n).get(o);}
 private static void set(Object o,String n,Object v)throws Exception{field(o,n).set(o,v);}
 private static Object call(Object o,String n,Class<?>[] sig,Object... args)throws Exception{Method m=o.getClass().getDeclaredMethod(n,sig);m.setAccessible(true);return m.invoke(o,args);}
 private static Object staticCall(String cls,String n,Class<?>[] sig,Object... args)throws Exception{Method m=Class.forName(AI+cls).getDeclaredMethod(n,sig);m.setAccessible(true);return m.invoke(null,args);}
 private static String str(Object o,String n)throws Exception{return String.valueOf(get(o,n));}
 private static boolean yes(Object o,String n)throws Exception{return Boolean.TRUE.equals(get(o,n));}
 private static int integer(Object o,String n)throws Exception{return ((Number)get(o,n)).intValue();}
 private static Activity activity(Object nativeSpeech)throws Exception{Object x=get(nativeSpeech,"activity");return x instanceof WeakReference?(Activity)((WeakReference<?>)x).get():null;}
 private static boolean alive(Activity a){return a!=null&&!a.isFinishing()&&!a.isDestroyed();}
 private static void note(Activity a,String s){if(alive(a))Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
 private static void register(Activity a){Application app=a.getApplication();if(!apps.add(app))return;app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
  public void onActivityCreated(Activity a,Bundle b){} public void onActivityStarted(Activity a){} public void onActivityResumed(Activity a){}
  public void onActivityPaused(Activity a){Session s=sessions.get(a);if(s!=null)s.reset();}
  public void onActivityStopped(Activity a){} public void onActivitySaveInstanceState(Activity a,Bundle b){}
  public void onActivityDestroyed(Activity a){Session s=sessions.remove(a);if(s!=null)s.close();}
 });}
 private static Session session(Activity a){Session s=sessions.get(a);if(s==null){register(a);s=new Session(a);sessions.put(a,s);}return s;}
 static VoiceReadingPanel panel(Activity a){VoiceReadingPanel p=VoiceReadingPanel.panel965(a);return p!=null?p:session(a).reader();}
 private static final class Session implements VoiceNeural911.Listener,VoiceReadingPanel.Speak {
  final Activity a;final VoiceNeural911 neural;VoiceReadingPanel panel;Object owner;UtteranceProgressListener nativeCb;String nativeId;int nativeBase;boolean nativeStarted;
  Session(Activity a){this.a=a;neural=new VoiceNeural911(a,this);}
  VoiceReadingPanel reader(){if(panel==null)panel=new VoiceReadingPanel(a,new LinearLayout(a),this,i->{});return panel;}
  public boolean play(String text,String id){return playFrom(text,0,id);}
  public boolean playFrom(String text,int offset,String id){stop();return neural.playMode(text,offset,id,1f,true);}
  public String route959(){return VoiceNeural911.routeLabel959(a);}
  public String status(){return neural.status();}
  public void prepare(String text){neural.prepare(text);}
  public void prepareNearby(String text,java.util.List<String> nearby){neural.prepareNearby(text,nearby);}

  public void choose(){neural.settings();}
  public void stop(){nativeCb=null;nativeId=null;owner=null;nativeStarted=false;neural.stop();}
  public void reset(){if(panel!=null)panel.resetPlayback();stop();}
  void close(){reset();neural.close();}
  public boolean fallback(String text,String id){note(a,"신경망 음성을 선택해 주세요.");return false;}
  public void stopLegacy(){}
  public void chooseLegacy(){try{a.startActivity(new Intent("com.android.settings.TTS_SETTINGS"));}catch(Exception e){note(a,"기기 음성 설정을 확인하세요.");}}
  public void range(String id,int start,int end){if(id.equals(nativeId)&&nativeCb!=null){if(!nativeStarted){nativeStarted=true;nativeCb.onStart(id);}if(end>nativeBase)nativeCb.onRangeStart(id,Math.max(0,start-nativeBase),end-nativeBase,0);}else if(panel!=null)panel.range(id,start,end);}
  public void done(String id){if(id.equals(nativeId)&&nativeCb!=null){UtteranceProgressListener c=nativeCb;nativeCb=null;nativeId=null;owner=null;nativeStarted=false;c.onDone(id);}else if(panel!=null)panel.done(id);}
  public void error(String id){if(id.equals(nativeId)&&nativeCb!=null){UtteranceProgressListener c=nativeCb;nativeCb=null;nativeId=null;owner=null;nativeStarted=false;c.onError(id);}else if(panel!=null)panel.error(id);}
 }
 /** Entry guard only for an active English queue with the already selected neural settings. Korean and explicit legacy mode retain the original path. */
 public static boolean nativePlay(Object speech){
  Activity a=null;boolean selected=false;
  try{
   if(speech==null||!speech.getClass().getName().equals(AI+"MoaSpeech761"))return false;
   a=activity(speech);if(!alive(a)||yes(speech,"closed")||!yes(speech,"active")||yes(speech,"paused")||!yes(speech,"visible"))return false;
   JSONArray q=(JSONArray)get(speech,"queue");int i=integer(speech,"index");if(q==null||i<0||i>=q.length())return false;
   JSONObject row=q.getJSONObject(i);String lang=row.getString("lang"),text=row.getString("text");
   if(!lang.startsWith("en")||!a.getSharedPreferences("moa_neural911",0).getBoolean("enabled",false)){nativeCancel(speech);return false;}
   selected=true;Session s=session(a);s.reset();
   TextToSpeech old=(TextToSpeech)get(speech,"tts");if(old!=null)old.stop();
   int offset=Math.max(0,Math.min(text.length()-1,integer(speech,"offset")));if(offset>0&&Character.isLowSurrogate(text.charAt(offset)))offset--;
   int epoch=integer(speech,"epoch")+1;set(speech,"epoch",epoch);set(speech,"attemptOffset",offset);
   String id="moa761:"+epoch;Class<?> cb=Class.forName(AI+"MoaSpeech761$1");Constructor<?> c=cb.getDeclaredConstructor(speech.getClass(),int.class,String.class,int.class,int.class);c.setAccessible(true);
   s.owner=speech;s.nativeId=id;s.nativeBase=offset;s.nativeCb=(UtteranceProgressListener)c.newInstance(speech,epoch,id,offset,text.length());s.nativeStarted=false;
   if(!s.neural.playMode(text,offset,id,((Number)get(speech,"rate")).floatValue(),true)){s.error(id);}
   return true;
  }catch(Throwable e){if(selected){try{nativeCancel(speech);call(speech,"fail",new Class[]{String.class},"신경망 음성 재생 실패 · 음성 설정 확인");}catch(Exception ignored){}return true;}return false;}
 }
 public static void nativeCancel(Object speech){try{Activity a=activity(speech);Session s=sessions.get(a);if(s!=null&&s.owner==speech)s.stop();}catch(Exception ignored){}}
 public static boolean configure(Activity a){if(!alive(a))return false;try{Session s=session(a);s.reset();s.neural.settings();return true;}catch(Throwable e){note(a,"공통 음성 설정 열기 실패");return false;}}
 static JSONArray recordingGuides(JSONObject card){
  JSONArray rows=new JSONArray();try{
   String spoken=card.optString("spoken");if(!spoken.isEmpty()){
    JSONArray pairs=card.optJSONArray("pairs");StringBuilder exp=new StringBuilder();
    if(VoiceReadingUnits.valid(spoken,pairs)){for(int j=0;j<pairs.length();j++){JSONObject p=pairs.getJSONObject(j);if(j>0)exp.append(" → ");exp.append(p.getString("en")).append(" (").append(p.getString("ko")).append(")");}}
    if(exp.length()>0)exp.append("\n");
    JSONArray ls=VoiceLesson957.valid(card);for(int j=0;j<ls.length();j++){JSONObject x=ls.getJSONObject(j);if(j>0)exp.append("\n");exp.append(x.optString("source")).append(" · ").append(x.optString("usage"));}
    if(exp.length()==0)exp.append("저장된 뜻: ").append(card.optString("korean")).append("\n문장별 상세 순차 해설은 추가 보완 필요.");
    rows.put(new JSONObject().put("kind","STORY").put("source",spoken).put("explanation",exp.toString()));
   }
   String written=card.optString("written");if(!written.isEmpty()&&!written.equals(spoken))rows.put(new JSONObject().put("kind","READ").put("source",written).put("explanation","문어체 원문 · "+card.optString("korean")+"\n문장 구조별 추가 해설은 보완 필요."));
   String question=card.optString("question");if(!question.isEmpty())rows.put(new JSONObject().put("kind","ASK").put("source",question).put("explanation",card.optString("questionKo")).put("answer",card.optString("answer")).put("answerKo",card.optString("answerKo")));
  }catch(Exception ignored){}return rows;
 }
 static void addGuides(Activity a,LinearLayout root,JSONArray rows,Consumer<String> speak,Runnable stop){
  if(rows==null||rows.length()==0)return;VoiceSaved925.line(a,root,"순차 의미 누적 · 문장 구조 · 질문하기",16);
  Set<String> seen=new HashSet<>();
  for(int i=0;i<rows.length();i++){JSONObject g=rows.optJSONObject(i);if(g==null)continue;String en=g.optString("source"),exp=g.optString("explanation"),kind=g.optString("kind");if(en.isEmpty()||!seen.add(kind+"\n"+en))continue;
   LinearLayout c=VoiceDashboard959.section961(a,root,"ASK".equals(kind)?"질문하기 · 실제 회화 패턴":"READ".equals(kind)?"독해 · 순차 의미 누적":"이야기 · 생활 표현",false);
   clip(a,c,en,"원문 듣기",speak,stop);if(!exp.isEmpty()){VoiceSaved925.line(a,c,exp,15);java.util.regex.Matcher quoted=java.util.regex.Pattern.compile("[A-Za-z][A-Za-z ’\\x27,?!.:-]{9,}").matcher(exp);Set<String> parts=new LinkedHashSet<>();while(quoted.find()&&parts.size()<8){String part=quoted.group().trim();if(part.split("\\s+").length>=3&&!part.equalsIgnoreCase(en)&&VoiceReadingUnits.english(part))parts.add(part);}for(String part:parts)clip(a,c,part,"해설 속 영어 듣기",speak,stop);}
   String ans=g.optString("answer");if(!ans.isEmpty()){LinearLayout hidden=new LinearLayout(a);hidden.setOrientation(1);clip(a,hidden,ans,"정답 듣기",speak,stop);VoiceSaved925.line(a,hidden,g.optString("answerKo"),14);hidden.setVisibility(View.GONE);Button reveal=new Button(a);reveal.setText("영어로 말한 뒤 정답 보기");reveal.setOnClickListener(v->{boolean show=hidden.getVisibility()!=View.VISIBLE;if(!show)stop.run();hidden.setVisibility(show?View.VISIBLE:View.GONE);reveal.setText(show?"정답 숨기기":"영어로 말한 뒤 정답 보기");});c.addView(reveal);c.addView(hidden);}
   Button save=new Button(a);save.setText("＋ 문장 해설 저장");save.setOnClickListener(v->{try{new VoiceSaved925(a).save("문법",en,en,exp);save.setText("저장됨");}catch(Exception e){note(a,"저장 실패");}});c.addView(save);
  }
 }
 static void clip(Activity a,LinearLayout root,String en,String title,Consumer<String> speak,Runnable stop){if(en==null||en.trim().isEmpty())return;TextView t=VoiceSaved925.line(a,root,en,17);t.setTextColor(0xff20342a);t.setLineSpacing(VoiceDashboard959.dp961(a,4),1f);Button b=new Button(a);VoiceReadingPanel.bindClip965(a,t,en,b,title,()->{},speak);StudyCenter973.style975(a,b,false);root.addView(b);root.addView(VoiceGalleryStudy.searchButton965(a,en,stop));}
 static void open(Activity a,String en,String patterns,JSONArray dynamic,JSONArray guides){
  VoiceReadingPanel p=panel(a);VoiceGalleryStudy.grammar(a,en,"",patterns,dynamic,guides,p::preview959,()->VoiceReadingPanel.stopLesson965(a));
 }
 /** Keep exact R865 guide contents and the original dictionary, add the R965 detailed lesson view. */
 public static boolean diaryGuide(Object gallery,Activity a,String tab,View legacy,ScrollView original){
  try{if(!alive(a)||!yes(gallery,"opened")||!tab.equals(str(gallery,"tab")))return false;
   JSONObject card=(JSONObject)get(gallery,"card");if(card==null)return false;
   String en="이야기".equals(tab)?card.optString("story"):card.optString("en");JSONArray rows=card.optJSONArray("dialogue"),guides=new JSONArray(),lessons=new JSONArray();
   if("회화".equals(tab)&&rows!=null){StringBuilder context=new StringBuilder();for(int i=0;i<rows.length();i++){JSONObject q=rows.optJSONObject(i);if(q!=null){if(context.length()>0)context.append("\n");context.append(q.optString("question")).append("\n").append(q.optString("answer"));}}if(context.length()>0)en=context.toString();}
   if("단어".equals(tab)){JSONArray words=card.optJSONArray("words");StringBuilder context=new StringBuilder();if(words!=null)for(int i=0;i<words.length();i++){JSONObject w=words.optJSONObject(i);if(w!=null)context.append(w.optString("en")).append("\n").append(w.optString("example")).append("\n");}if(context.length()>0)en=context.toString();}
   if(rows!=null)for(int i=0;i<rows.length();i++){JSONObject q=rows.optJSONObject(i);if(q==null)continue;
    Object guide=staticCall("MoaGuide865","parse",new Class[]{String.class,String.class,String.class,String.class},q.optString("pattern"),card.optString("en"),card.optString("story"),q.optString("question"));
    if(guide!=null&&(Boolean.TRUE.equals(call(guide,"forTab",new Class[]{String.class},tab))||"회화".equals(tab))){JSONObject g=new JSONObject().put("kind",str(guide,"kind")).put("source",str(guide,"source")).put("explanation",str(guide,"explanation"));if("ASK".equals(str(guide,"kind")))g.put("answer",q.optString("answer")).put("answerKo",q.optString("answerKo"));guides.put(g);}
   }
   JSONArray stored=card.optJSONArray("lessons");if(stored!=null){JSONObject source=new JSONObject().put("spoken",en).put("lessons",stored);lessons=VoiceLesson957.valid(source);} // Preserve existing source; invalid or unrelated details are never presented.
   if(en.isEmpty())return false;call(gallery,"stopSpeech",new Class[0]);open(a,en,"",lessons,guides);return true;
  }catch(Throwable e){android.util.Log.w("MOA969","diary guide unavailable",e);return false;}
 }
 /** Add real controls to existing exact dictionary entries. Do not replace unknown layouts. */
 public static void legacy(LinearLayout target,Activity a,String en){
  try{if(!alive(a)||en==null||en.trim().isEmpty())return;boolean reference="moa.unified969.reference".equals(target.getTag());
   LinearLayout detail=null;TextView toggle=null;for(int i=0;i+1<target.getChildCount();i++){View v=target.getChildAt(i);if(v instanceof TextView&&((TextView)v).getText().toString().startsWith("표현·문법")&&target.getChildAt(i+1) instanceof LinearLayout){toggle=(TextView)v;detail=(LinearLayout)target.getChildAt(i+1);}}
   if(detail!=null&&detail.findViewWithTag("moa.unified969.legacy") ==null){
    VoiceReadingPanel p=panel(a);Consumer<String> speak=p::preview959;Runnable stop=()->VoiceReadingPanel.stopLesson965(a);
    Object list=staticCall("MoaPatterns843","relevant",new Class[]{String.class,int.class},en,12);
    for(Object rule:(Iterable<?>)list){String label=str(rule,"type")+" · "+str(rule,"query"),meaning=str(rule,"meaning"),example=str(rule,"example"),ko=str(rule,"ko"),answer=str(rule,"variation");
     int k=-1;for(int i=0;i+4<detail.getChildCount();i++)if(detail.getChildAt(i) instanceof TextView&&label.contentEquals(((TextView)detail.getChildAt(i)).getText())){k=i;break;}
     if(k<0||!(detail.getChildAt(k+1) instanceof TextView)||!(detail.getChildAt(k+3) instanceof Button)||!(detail.getChildAt(k+4) instanceof TextView))continue;
     TextView h=(TextView)detail.getChildAt(k),m=(TextView)detail.getChildAt(k+1),ans=(TextView)detail.getChildAt(k+4);Button reveal=(Button)detail.getChildAt(k+3);
     if(!(meaning+"\n"+example+"\n"+ko).contentEquals(m.getText())||!answer.contentEquals(ans.getText()))continue;
     m.setText(meaning);String query=str(rule,"query");h.setOnClickListener(v->VoiceGalleryStudy.expression965(a,query,"",en,stop));
     LinearLayout audio=new LinearLayout(a);audio.setOrientation(1);clip(a,audio,example,"예문 듣기",speak,stop);VoiceSaved925.line(a,audio,ko,14);detail.addView(audio,k+2);
     LinearLayout parent=detail;int pos=parent.indexOfChild(ans);parent.removeView(ans);LinearLayout hidden=new LinearLayout(a);hidden.setOrientation(1);ans.setVisibility(View.VISIBLE);hidden.addView(ans);Button answerButton=new Button(a);VoiceReadingPanel.bindClip965(a,ans,answer,answerButton,"정답 듣기",()->{},speak);hidden.addView(answerButton);hidden.addView(VoiceGalleryStudy.searchButton965(a,answer,stop));hidden.setVisibility(View.GONE);parent.addView(hidden,pos);
     reveal.setOnClickListener(v->{boolean show=hidden.getVisibility()!=View.VISIBLE;if(!show)stop.run();hidden.setVisibility(show?View.VISIBLE:View.GONE);reveal.setText(show?"정답 숨기기":"영어로 말한 뒤 정답 보기");});
    }
    View marker=new View(a);marker.setTag("moa.unified969.legacy");marker.setVisibility(View.GONE);detail.addView(marker);
   }
   if(!reference){if(toggle==null){toggle=new TextView(a);toggle.setText("표현·문법 ▾");toggle.setTextColor(0xff245b46);toggle.setPadding(8,8,8,8);target.addView(toggle);}toggle.setOnClickListener(v->open(a,en,"",new JSONArray(),new JSONArray()));}
  }catch(Throwable e){android.util.Log.w("MOA969","legacy controls unavailable",e);}
 }
}
