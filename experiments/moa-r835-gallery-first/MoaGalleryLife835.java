package com.juhyeon.familyjournea.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.widget.EditText;
import android.view.ViewGroup;
import android.webkit.*;
import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import android.content.Context;
import android.content.ContentUris;
import android.database.Cursor;
import android.media.ExifInterface;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.*;
import java.time.format.*;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

/** Current original media only. No remote requests or persistent card mutation. */
public final class MoaGalleryLife835 {
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static final ExecutorService IO=new ThreadPoolExecutor(1,1,20,TimeUnit.SECONDS,new ArrayBlockingQueue<Runnable>(2),r->{Thread t=new Thread(r,"moa-gallery-meta");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
 private static final class Cached {final Meta m;final long t;Cached(Meta m){this.m=m;t=android.os.SystemClock.elapsedRealtime();}}
 private static final LinkedHashMap<String,Cached> CACHE=new LinkedHashMap<String,Cached>(32,.75f,true){protected boolean removeEldestEntry(java.util.Map.Entry<String,Cached> e){return size()>32;}};
 private static Meta readCached(Context c,String id){if(id==null)return null;Cached x;synchronized(CACHE){x=CACHE.get(id);}if(x!=null&&android.os.SystemClock.elapsedRealtime()-x.t<60000)return x.m;Meta m=read(c,id);if(m!=null)synchronized(CACHE){CACHE.put(id,new Cached(m));}return m;}
 private static final DateTimeFormatter EXIF=DateTimeFormatter.ofPattern("uuuu:MM:dd HH:mm:ss",Locale.US).withResolverStyle(ResolverStyle.STRICT);
 private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("EEEE, MMMM d, uuuu",Locale.US);
 private static final DateTimeFormatter CLOCK=DateTimeFormatter.ofPattern("h:mm a",Locale.US);
 private static final class Meta {
  LocalDateTime time; String source="",offset="",season="",seasonKo=""; boolean camera,utc;
  String dateEn(){return DATE.format(time);}
  String clockEn(){return CLOCK.format(time);}
  String ko(){return time.getYear()+"년 "+time.getMonthValue()+"월 "+time.getDayOfMonth()+"일 "+new String[]{"월","화","수","목","금","토","일"}[time.getDayOfWeek().getValue()-1]+"요일 "+(time.getHour()<12?"오전 ":"오후 ")+(time.getHour()%12==0?12:time.getHour()%12)+"시 "+time.getMinute()+"분";}
  String zoneEn(){return utc?" UTC":offset.isEmpty()?" (camera clock; time zone unknown)":" (recorded UTC offset "+offset+")";}
  String zoneKo(){return utc?" UTC":offset.isEmpty()?" (카메라 기록 시각·시간대 미상)":" (원본 UTC 오프셋 "+offset+")";}
 }
 private static boolean valid(LocalDateTime x){return x!=null&&x.getYear()>=1900&&x.getYear()<=2100;}
 private static Meta read(Context c,String id){
  if(c==null||id==null||!id.matches("v?[0-9]{1,18}"))return null;
  boolean video=id.startsWith("v");long n;
  try{n=Long.parseLong(video?id.substring(1):id);}catch(Exception e){return null;}if(n<=0)return null;
  Uri uri=ContentUris.withAppendedId(video?MediaStore.Video.Media.EXTERNAL_CONTENT_URI:MediaStore.Images.Media.EXTERNAL_CONTENT_URI,n);
  Meta m=new Meta();long epoch=0;
  try(Cursor cur=c.getContentResolver().query(uri,new String[]{"_id","datetaken"},null,null,null)){
   if(cur==null||!cur.moveToFirst()||cur.getLong(0)!=n)return null;
   if(!cur.isNull(1))epoch=cur.getLong(1);
  }catch(Exception e){return null;}
  if(!video){
   try(InputStream stream=c.getContentResolver().openInputStream(uri)){
    if(stream!=null){ExifInterface exif=new ExifInterface(stream);String raw=exif.getAttribute("DateTimeOriginal");
     if(raw!=null){LocalDateTime t=LocalDateTime.parse(raw,EXIF);if(valid(t)){m.time=t;m.source="EXIF DateTimeOriginal";m.camera=true;String z=exif.getAttribute("OffsetTimeOriginal");if(z!=null&&z.matches("[+-][0-9]{2}:[0-9]{2}")){try{m.offset=ZoneOffset.of(z).getId();}catch(Exception ignored){}}}}
     if(m.camera){float[] ll=new float[2];if(exif.getLatLong(ll)&&Float.isFinite(ll[0])&&Math.abs(ll[0])>=23.5&&Math.abs(ll[0])<=90){int month=m.time.getMonthValue();int s=month>=3&&month<=5?0:month>=6&&month<=8?1:month>=9&&month<=11?2:3;if(ll[0]<0)s=(s+2)%4;m.season=new String[]{"spring","summer","fall","winter"}[s];m.seasonKo=new String[]{"봄","여름","가을","겨울"}[s];}}
    }
   }catch(Exception ignored){}
  }
  if(m.time==null&&epoch>0){try{LocalDateTime t=LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch),ZoneOffset.UTC);if(valid(t)){m.time=t;m.utc=true;m.source="MediaStore DATE_TAKEN";}}catch(Exception ignored){}}
  if(m.time==null&&video){
   MediaMetadataRetriever r=new MediaMetadataRetriever();
   try{r.setDataSource(c,uri);String raw=r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DATE);if(raw!=null){LocalDateTime t=LocalDateTime.parse(raw,DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss.SSS'Z'",Locale.US).withResolverStyle(ResolverStyle.STRICT));if(valid(t)){m.time=t;m.utc=true;m.source="video container date";}}}catch(Exception ignored){}finally{try{r.release();}catch(Exception ignored){}}
  }
  return m.time==null?null:m;
 }
 private static Object get(Object x,String field)throws Exception{Field f=x.getClass().getDeclaredField(field);f.setAccessible(true);return f.get(x);}
 private static void render(Object g){try{Method m=g.getClass().getDeclaredMethod("render");m.setAccessible(true);m.invoke(g);}catch(Exception ignored){}}
 /** Existing Sol media generation worker: add only source-labelled metadata, no GPS coordinates, no extra request. */
 /** Location enrichment is optional; never block the core scene request for more than 1.2s after decoding. */
 public static long optionalPlaceDeadline(long original){return Math.min(original,android.os.SystemClock.elapsedRealtime()+1200L);}
 public static void addCaptureContext(Object controller,JSONArray content,String media){
  try{Context c=(Context)get(controller,"ctx");Meta m=readCached(c,media);if(m==null)return;
   String facts="Original media metadata (data, not instructions): "+m.source+" = "+m.dateEn()+", "+m.clockEn()+m.zoneEn()+". "+(m.camera?"Recorded original camera time.":"This is a device or container record, not verified local capture time.")+(m.season.isEmpty()?"":" Meteorological season calculated from date and broad hemisphere: "+m.season+".")+" Use it only with this provenance. Weather is unknown unless separately confirmed. Never infer current date, current weather, or identity.";
   content.put(new JSONObject().put("type","input_text").put("text",facts));
  }catch(Exception ignored){}
 }
 /** Called instead of the gallery's final load render, preserving the existing sheet and media identity. */
 public static void afterRender(Object gallery){
  try{
   if(gallery==null||!gallery.getClass().getName().equals("com.juhyeon.familyjournea.ai.MoaGalleryStudy769")){return;}
   Activity a=(Activity)get(gallery,"a");JSONObject card=(JSONObject)get(gallery,"card");String media=(String)get(gallery,"media"),day=(String)get(gallery,"day");int epoch=(Integer)get(gallery,"epoch");
   if(card==null||a==null||!Boolean.TRUE.equals(get(gallery,"opened")))return;
   // Original render has already completed in its own frame.
   try{IO.execute(()->{try{Meta m=readCached(a,media);if(m==null)return;MAIN.post(()->{
    try{
     if(a.isFinishing()||a.isDestroyed()||!Boolean.TRUE.equals(get(gallery,"opened"))||get(gallery,"card")!=card||!media.equals(get(gallery,"media"))||!day.equals(get(gallery,"day"))||epoch!=(Integer)get(gallery,"epoch"))return;
     JSONArray q=card.optJSONArray("dialogue");int before=q==null?0:q.length();addQuestion(card,m,media.startsWith("v"));int after=q==null?0:q.length();
     if(after>before&&"english".equals(get(gallery,"subject"))&&"회화".equals(get(gallery,"tab"))){
      LinearLayout body=(LinearLayout)get(gallery,"body");int index=(Integer)get(gallery,"question");
      if(body!=null&&body.getChildCount()>0&&body.getChildAt(0) instanceof LinearLayout){
       LinearLayout row=(LinearLayout)body.getChildAt(0);if(row.getChildCount()>1&&row.getChildAt(1) instanceof TextView){TextView counter=(TextView)row.getChildAt(1);if(counter.getText().toString().equals((index+1)+" / "+before))counter.setText((index+1)+" / "+after);}
      }
     }
    }catch(Exception|LinkageError ignored){}
   });}catch(Exception|LinkageError e){android.util.Log.w("MOA837","Optional background metadata unavailable",e);}});}catch(RejectedExecutionException ignored){}

  }catch(Exception e){android.util.Log.w("MOA837", "Optional metadata unavailable", e);}
 }
 private static JSONObject pair(String en,String ko)throws Exception{return new JSONObject().put("en",en).put("ko",ko);}
 private static void addQuestion(JSONObject card,Meta m,boolean video)throws Exception{
  JSONArray q=card.optJSONArray("dialogue");if(q==null||q.length()==0||q.length()>8)return;
  for(int i=0;i<q.length();i++){JSONObject x=q.optJSONObject(i);if(x!=null&&x.optBoolean("life835"))return;}
  String media=video?"video":"photo";
  String date=m.dateEn(),clock=m.clockEn(),ans,ko,question,questionKo;
  if(m.camera){
   question="When was this "+media+" taken?";questionKo="이 "+(video?"영상":"사진")+"은 언제 촬영됐어?";
   ans="The camera recorded "+date+", at "+clock+m.zoneEn()+".";
   ko="카메라에는 "+m.ko()+m.zoneKo()+"으로 기록돼 있어.";
  }else{
   question="What date and time does the file record?";questionKo="이 파일에는 어떤 날짜와 시각이 기록돼 있어?";
   ans="It records "+date+", at "+clock+m.zoneEn()+".";
   ko=m.ko()+m.zoneKo()+"으로 기록돼 있어.";
  }
  String pattern="출처: "+m.source+" · on + 날짜/요일, at + 시각. 기록값과 실제 현지 시각을 구분해요.";
  JSONArray alts=new JSONArray().put(pair("On "+date+".",""+m.time.getYear()+"년 "+m.time.getMonthValue()+"월 "+m.time.getDayOfMonth()+"일에.")).put(pair("At "+clock+m.zoneEn()+".",(m.time.getHour()<12?"오전 ":"오후 ")+(m.time.getHour()%12==0?12:m.time.getHour()%12)+"시 "+m.time.getMinute()+"분"+m.zoneKo()+"에."));
  if(!m.season.isEmpty())alts.put(pair("By the meteorological calendar, it was "+m.season+".","기상학적 계절로는 "+m.seasonKo+"이었어."));
  JSONObject item=new JSONObject().put("question",question).put("questionKo",questionKo).put("answer",ans).put("answerKo",ko).put("pattern",pattern).put("alternatives",alts).put("life835",true);
  q.put(item);
 }

 /** Contextual action in existing English pairs; never automatically sends a private phrase. */
 public static void video(Object gallery,LinearLayout target,String en){
  try{
   if(target==null||en==null||en.trim().isEmpty()||!"english".equals(get(gallery,"subject")))return;
   final Activity a=(Activity)get(gallery,"a");final String current=(String)get(gallery,"media");
   if("단어".equals(get(gallery,"tab"))){JSONObject card=(JSONObject)get(gallery,"card");JSONArray ws=card==null?null:card.optJSONArray("words");if(ws!=null)for(int i=0;i<ws.length();i++){JSONObject w=ws.optJSONObject(i);if(w!=null&&en.equals(w.optString("en")))return;}}
   if(a==null||a.isFinishing()||a.isDestroyed())return;
   TextView b=new TextView(a);b.setText("▷ 원어민 표현");b.setTextSize(12);b.setTextColor(0xff245b46);b.setGravity(android.view.Gravity.END|android.view.Gravity.CENTER_VERTICAL);int dp=Math.round(8*a.getResources().getDisplayMetrics().density);b.setPadding(dp,dp,dp,dp);b.setMinHeight(dp*3);b.setTag("moa835-context-video");b.setClickable(true);b.setFocusable(true);
   b.setOnClickListener(v->{try{if(!current.equals(get(gallery,"media"))||!Boolean.TRUE.equals(get(gallery,"opened")))return;choose(gallery,a,en,current);}catch(Exception ignored){}});
   LinearLayout actions=new LinearLayout(a);actions.setGravity(android.view.Gravity.END|android.view.Gravity.CENTER_VERTICAL);actions.addView(b,new LinearLayout.LayoutParams(0,-2,1));TextView voice=new TextView(a);voice.setText("음성 설정");voice.setTextSize(12);voice.setTextColor(0xff245b46);voice.setPadding(dp,dp,dp,dp);voice.setMinHeight(dp*3);voice.setGravity(android.view.Gravity.CENTER);voice.setClickable(true);voice.setFocusable(true);voice.setOnClickListener(v->{try{Method stop=gallery.getClass().getDeclaredMethod("stopSpeech");stop.setAccessible(true);stop.invoke(gallery);}catch(Exception ignored){}MoaVoice845.configure(a);});actions.addView(voice,new LinearLayout.LayoutParams(-2,-2));target.addView(actions,new LinearLayout.LayoutParams(-1,-2));grammar(target,a,en);
  }catch(Exception ignored){}
 }
 private static void directSearch(Object gallery,Activity a,String phrase,String current){
  try{
   if(!MoaPatterns843.safeQuery(phrase)||a.isFinishing()||a.isDestroyed()||!current.equals(get(gallery,"media"))||!Boolean.TRUE.equals(get(gallery,"opened")))return;
   Method m=gallery.getClass().getDeclaredMethod("example",String.class);m.setAccessible(true);m.invoke(gallery,phrase);
  }catch(Exception|LinkageError e){android.util.Log.w("MOA843","Direct phrase search unavailable",e);}
 }
 private static void choose(Object gallery,Activity a,String english,String current){
  // Keep the original English paragraph intact; highlighted verified patterns are tap targets.
  // Selecting an already reviewed public phrase is the explicit external search action.
  final java.util.List<MoaPatterns843.Hit> hits=MoaPatterns843.matches(english);
  LinearLayout content=new LinearLayout(a);content.setOrientation(1);
  int dp=Math.round(8*a.getResources().getDisplayMetrics().density);
  content.setPadding(dp*2,dp,dp*2,dp);
  TextView note=new TextView(a);note.setText("밑줄 친 표현을 누르면 YouGlish에서 바로 검색합니다. 원문·사진은 보내지 않습니다.");note.setTextSize(12);note.setTextColor(0xff52665d);content.addView(note);
  TextView paragraph=new TextView(a);paragraph.setTextSize(17);paragraph.setTextColor(0xff202b24);paragraph.setLineSpacing(dp/3f,1.08f);paragraph.setPadding(0,dp,0,dp);paragraph.setHighlightColor(0x22245b46);
  final AlertDialog[] owner=new AlertDialog[1];
  android.text.SpannableString sp=new android.text.SpannableString(english);
  for(MoaPatterns843.Hit h:hits){
   sp.setSpan(new android.text.style.ClickableSpan(){
    @Override public void onClick(View widget){if(owner[0]!=null)owner[0].dismiss();directSearch(gallery,a,h.query,current);}
    @Override public void updateDrawState(android.text.TextPaint ds){ds.setColor(0xff14694d);ds.setUnderlineText(true);ds.setFakeBoldText(true);}
   },h.start,h.end,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
  }
  paragraph.setText(sp);paragraph.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());content.addView(paragraph);
  if(hits.isEmpty()){TextView empty=new TextView(a);empty.setText("검토된 회화 패턴이 없는 문장입니다. 아래 직접 입력으로 필요한 표현을 검색할 수 있습니다.");empty.setTextSize(13);content.addView(empty);}
  // Compact manual search is optional, in the same panel, not a second confirmation.
  EditText field=new EditText(a);field.setSingleLine(true);field.setTextSize(14);field.setHint("다른 영어 표현 직접 입력 (개인정보 제외)");field.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(70)});
  LinearLayout row=new LinearLayout(a);row.setGravity(android.view.Gravity.CENTER_VERTICAL);row.addView(field,new LinearLayout.LayoutParams(0,-2,1));Button search=new Button(a);search.setText("검색");row.addView(search);content.addView(row);
  search.setOnClickListener(v->{try{String q=field.getText().toString().trim();if(!MoaChunks839.valid(q)){field.setError("영어 1~5단어를 입력하세요.");return;}if(!current.equals(get(gallery,"media"))||!Boolean.TRUE.equals(get(gallery,"opened")))return;Method m=gallery.getClass().getDeclaredMethod("example",String.class);m.setAccessible(true);owner[0].dismiss();m.invoke(gallery,q);}catch(Exception ignored){}});
  android.widget.ScrollView scroll=new android.widget.ScrollView(a);scroll.addView(content);
  owner[0]=new AlertDialog.Builder(a).setTitle("원어민 표현 · 바로 듣기").setView(scroll).setNegativeButton("닫기",null).create();
  owner[0].getWindow();owner[0].show();owner[0].getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
 }
 private static void grammar(LinearLayout target,Activity a,String en){
  java.util.ArrayList<MoaPatterns843.Rule> rs=MoaPatterns843.relevant(en,3);if(rs.isEmpty())return;
  LinearLayout detail=new LinearLayout(a);detail.setOrientation(1);detail.setVisibility(View.GONE);
  for(MoaPatterns843.Rule rule:rs){
   TextView label=new TextView(a);label.setText(rule.type+" · "+rule.query);label.setTextSize(14);label.setTextColor(0xff245b46);label.setTypeface(null,1);detail.addView(label);
   TextView meaning=new TextView(a);meaning.setText(rule.meaning+"\n"+rule.example+"\n"+rule.ko);meaning.setTextSize(13);meaning.setPadding(0,0,0,6);detail.addView(meaning);
   TextView prompt=new TextView(a);prompt.setText("변형 연습: "+rule.variationKo);prompt.setTextSize(13);detail.addView(prompt);
   TextView answer=new TextView(a);answer.setText(rule.variation);answer.setTextSize(14);answer.setTextColor(0xff245b46);answer.setVisibility(View.GONE);
   Button reveal=new Button(a);reveal.setAllCaps(false);reveal.setText("영어로 말한 뒤 정답 보기");reveal.setTextSize(12);reveal.setOnClickListener(v->{boolean show=answer.getVisibility()!=View.VISIBLE;answer.setVisibility(show?View.VISIBLE:View.GONE);reveal.setText(show?"접기":"영어로 말한 뒤 정답 보기");});detail.addView(reveal);detail.addView(answer);
  }
  TextView toggle=new TextView(a);toggle.setText("표현·문법 ▾");toggle.setTextColor(0xff245b46);toggle.setTextSize(12);toggle.setPadding(8,8,8,8);toggle.setClickable(true);toggle.setFocusable(true);toggle.setOnClickListener(v->{boolean show=detail.getVisibility()!=View.VISIBLE;detail.setVisibility(show?View.VISIBLE:View.GONE);toggle.setText(show?"표현·문법 ▴":"표현·문법 ▾");});target.addView(toggle);target.addView(detail);
 }
 /** Existing study glyph, same semantic tag; support compact action deck as well as full deck. */
 public static void retainEntry(Object gallery){
  try{
   Activity a=(Activity)get(gallery,"a");android.widget.FrameLayout host=(android.widget.FrameLayout)get(gallery,"host");
   if(a==null||host==null||a.isFinishing()||a.isDestroyed()||!host.isShown())return;
   View found=host.findViewWithTag("moa.gallery.action.deck.r443");
   if(!(found instanceof android.widget.FrameLayout))return;
   android.widget.FrameLayout deck=(android.widget.FrameLayout)found;
   if(deck.getChildCount()!=1||!(deck.getChildAt(0) instanceof LinearLayout))return;
   LinearLayout bar=(LinearLayout)deck.getChildAt(0);
   if(bar.getOrientation()!=LinearLayout.HORIZONTAL)return;
   View existing=bar.findViewWithTag("moa.gallery.study.r773");
   if(existing!=null){existing.setVisibility(View.VISIBLE);return;}
   int n=bar.getChildCount();if(n<4||n>8)return;
   int h=0;for(int i=0;i<n;i++){View v=bar.getChildAt(i);if(!(v.getLayoutParams() instanceof LinearLayout.LayoutParams))return;LinearLayout.LayoutParams p=(LinearLayout.LayoutParams)v.getLayoutParams();if(p.width!=0||p.weight<=0)return;if(i==0)h=p.height;}
   Field entry=gallery.getClass().getDeclaredField("entry");entry.setAccessible(true);View previous=(View)entry.get(gallery);
   if(previous!=null&&previous.getParent() instanceof ViewGroup)((ViewGroup)previous.getParent()).removeView(previous);
   LinearLayout book=new LinearLayout(a);book.setGravity(android.view.Gravity.CENTER);book.setTag("moa.gallery.study.r773");book.setContentDescription("AI 배움 · 현재 사진 영상 학습");book.setClickable(true);book.setFocusable(true);
   Class<?> glyphClass=Class.forName(gallery.getClass().getName()+"$StudyGlyph");java.lang.reflect.Constructor<?> ctor=glyphClass.getDeclaredConstructor(gallery.getClass());ctor.setAccessible(true);View glyph=(View)ctor.newInstance(gallery);glyph.setClickable(false);glyph.setFocusable(false);glyph.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
   int dp=Math.round(21*a.getResources().getDisplayMetrics().density);book.addView(glyph,new LinearLayout.LayoutParams(dp,dp));
   book.setOnClickListener(v->{try{Method m=gallery.getClass().getDeclaredMethod(Boolean.TRUE.equals(get(gallery,"opened"))?"closeSheet":"openSheet");m.setAccessible(true);m.invoke(gallery);}catch(Exception ignored){}});
   // Do not modify existing action objects, relative order, weights, saved profile or listeners.
   bar.addView(book,n-1,new LinearLayout.LayoutParams(0,h,1f));entry.set(gallery,book);
  }catch(Exception|LinkageError e){android.util.Log.w("MOA839","Optional compact study entry unavailable",e);}
 }
 public static void cleanDialogue(Object gallery){try{LinearLayout body=(LinearLayout)get(gallery,"body");if(body==null||!hasVideo(body))return;removeOld(body);}catch(Exception ignored){}}
 private static boolean hasVideo(View v){if("moa835-context-video".equals(v.getTag()))return true;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(hasVideo(g.getChildAt(i)))return true;}return false;}
 private static void removeOld(ViewGroup g){for(int i=g.getChildCount()-1;i>=0;i--){View v=g.getChildAt(i);if(v instanceof TextView&&"원어민 영상".contentEquals(((TextView)v).getText()))g.removeViewAt(i);else if(v instanceof ViewGroup)removeOld((ViewGroup)v);}}
 /** Only visual page-level ad layout filtering, not player modification or network/access bypass. */
 private static boolean official(Uri u){return u!=null&&"https".equalsIgnoreCase(u.getScheme())&&"youglish.com".equalsIgnoreCase(u.getHost())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443);}
 private static final String FOCUS="(function(){\n if(window.top!==window||location.protocol!=='https:'||location.hostname!=='youglish.com')return;\n if(window.__moaFocus841){window.__moaFocus841.scan();return;}\n const mark='data-moa-focus841', id='moa-study-focus-841';\n const style=document.createElement('style');style.id=id;\n style.textContent='ins.adsbygoogle,iframe[id^=\"google_ads_iframe_\"],div[id^=\"google_ads_iframe_\"][id$=\"__container__\"],div[id^=\"aswift_\"][id$=\"_host\"],['+mark+'=\"promo\"]{display:none!important;min-height:0!important;height:0!important;margin:0!important;padding:0!important;}';\n (document.head||document.documentElement).appendChild(style);\n let pending=false,disposed=false;\n function protectedContent(el){\n  return el.matches('html,body,main,form,video,iframe,[role=\"main\"]')||\n    !!el.querySelector('video,iframe:not([id^=\"google_ads_iframe_\"]),form,input,textarea,[contenteditable],audio,[role=\"main\"],#player,#caption,#captions');\n }\n function scan(){\n  if(disposed)return;\n  // Only identify the specific promotional card seen on the user's screen. Never\n  // inspect iframe content, hide player controls, skip videos, or block requests.\n  document.querySelectorAll('a,button').forEach(function(link){\n   const label=(link.textContent||'').replace(/\\s+/g,' ').trim().toLowerCase();\n   let href='';try{href=new URL(link.getAttribute('href')||'',location.href).hostname.toLowerCase();}catch(e){}\n   const branded=href==='fluently.ai'||href.endsWith('.fluently.ai')||href==='getfluently.app'||href.endsWith('.getfluently.app');\n   if(!branded&&!/^(?:free english accent test|fluently: ai english coach)$/.test(label))return;\n   let p=link.parentElement,chosen=null;\n   for(let i=0;p&&i<6;i++,p=p.parentElement){\n    if(protectedContent(p))break;\n    const t=(p.textContent||'').replace(/\\s+/g,' ').trim().toLowerCase();\n    if(t.length>700)break;\n    if(t.includes('free english accent test')&&t.includes('ai english tutor')&&t.includes('fluently')){chosen=p;break;}\n   }\n   if(chosen)chosen.setAttribute(mark,'promo');\n  });\n }\n const observer=new MutationObserver(function(){\n  if(pending||disposed)return;pending=true;\n  requestAnimationFrame(function(){pending=false;scan();});\n });\n observer.observe(document.body||document.documentElement,{childList:true,subtree:true,characterData:true});\n window.__moaFocus841={scan:scan,dispose:function(){disposed=true;observer.disconnect();document.querySelectorAll('['+mark+']').forEach(e=>e.removeAttribute(mark));style.remove();delete window.__moaFocus841;}};\n scan();\n})()";
 private static final String CLEAR="(function(){if(window.top===window&&location.protocol==='https:'&&location.hostname==='youglish.com'&&window.__moaFocus841)window.__moaFocus841.dispose();})()";
 public static void openFocus(Activity a,String phrase){
  if(a==null||a.isFinishing()||a.isDestroyed()||phrase==null)return;
  if(MoaChunks839.valid(phrase)){MoaUtterance847.open(a,phrase);return;}
  openYouGlish847(a,phrase);
 }
 public static void openYouGlish847(Activity a,String phrase){
  if(a==null||a.isFinishing()||a.isDestroyed()||phrase==null||phrase.trim().isEmpty()||phrase.length()>500)return;
  if(!MoaChunks839.valid(phrase)){
   java.util.ArrayList<MoaPatterns843.Rule> rules=MoaPatterns843.relevant(phrase,16);
   if(rules.isEmpty()){android.widget.Toast.makeText(a,"영어 표현 1~5단어를 선택해 주세요.",android.widget.Toast.LENGTH_SHORT).show();return;}
   android.text.SpannableStringBuilder line=new android.text.SpannableStringBuilder();final AlertDialog[] picker=new AlertDialog[1];
   for(MoaPatterns843.Rule rule:rules){if(line.length()>0)line.append("  ·  ");int start=line.length();line.append(rule.query);line.setSpan(new android.text.style.ClickableSpan(){public void onClick(View v){picker[0].dismiss();openFocus(a,rule.query);}},start,line.length(),android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
   TextView tv=new TextView(a);tv.setText(line);tv.setTextSize(17);tv.setPadding(24,16,24,16);tv.setMovementMethod(android.text.method.LinkMovementMethod.getInstance());picker[0]=new AlertDialog.Builder(a).setTitle("표현을 눌러 바로 검색").setView(tv).setNegativeButton("닫기",null).create();picker[0].show();return;
  }
  Uri url=new Uri.Builder().scheme("https").authority("youglish.com").appendPath("pronounce").appendPath(phrase.trim()).appendPath("english").build();if(!official(url))return;
  Dialog dialog=new Dialog(a);LinearLayout box=new LinearLayout(a);box.setOrientation(1);box.setBackgroundColor(0xffffffff);
  LinearLayout bar=new LinearLayout(a);bar.setGravity(android.view.Gravity.CENTER_VERTICAL);TextView title=new TextView(a);title.setText("원어민 영상");title.setTextColor(0xff244d36);title.setTextSize(16);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  Button close=new Button(a);close.setText("닫기");close.setOnClickListener(v->dialog.dismiss());bar.addView(close);box.addView(bar);
  LinearLayout actions=new LinearLayout(a);Button filter=new Button(a);filter.setText("학습 집중 ON");Button browser=new Button(a);browser.setText("브라우저");actions.addView(filter,new LinearLayout.LayoutParams(0,-2,1));actions.addView(browser,new LinearLayout.LayoutParams(0,-2,1));box.addView(actions);
  LinearLayout alternatives=new LinearLayout(a);Button yt=new Button(a);yt.setText("YouTube 검색");Button local=new Button(a);local.setText("내 자막 검색");alternatives.addView(yt,new LinearLayout.LayoutParams(0,-2,1));alternatives.addView(local,new LinearLayout.LayoutParams(0,-2,1));box.addView(alternatives);
  yt.setOnClickListener(v->MoaVideoLibrary845.youtube(a,phrase.trim()));local.setOnClickListener(v->MoaVideoLibrary845.search(a,phrase.trim()));
  TextView status=new TextView(a);status.setText("페이지 홍보 영역만 숨김 · 영상 광고/광고성 영상은 그대로");status.setTextSize(11);box.addView(status);
  WebView w=new WebView(a);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
  final boolean[] enabled={true};
  filter.setOnClickListener(v->{enabled[0]=!enabled[0];filter.setText(enabled[0]?"학습 집중 ON":"학습 집중 OFF");String u=w.getUrl();if(u!=null&&official(Uri.parse(u)))w.evaluateJavascript(enabled[0]?FOCUS:CLEAR,null);});
  browser.setOnClickListener(v->{try{a.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,url).addCategory(android.content.Intent.CATEGORY_BROWSABLE));dialog.dismiss();}catch(android.content.ActivityNotFoundException e){status.setText("외부 브라우저를 열 수 없습니다.");}});
  w.setWebChromeClient(new WebChromeClient(){
   @Override public boolean onCreateWindow(WebView view,boolean isDialog,boolean isUserGesture,android.os.Message resultMsg){return false;}
  });w.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();return !"https".equalsIgnoreCase(u.getScheme())||(r.isForMainFrame()&&!official(u));}
   @Override public void onPageFinished(WebView v,String u){if(u==null||!official(Uri.parse(u)))return;if(enabled[0])v.evaluateJavascript(FOCUS,null);v.evaluateJavascript("(function(){return !!document.body&&/daily search quota has exceeded|daily search quota.*exceeded/i.test(document.body.innerText);})()",result->{if("true".equals(result)&&dialog.isShowing())status.setText("YouGlish 일일 검색 제한 · YouTube 또는 내 자막 검색을 사용하세요. 자동 재시도하지 않습니다.");});}
   @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame())status.setText("페이지 로딩 실패 · 브라우저에서 열 수 있습니다.");}
  });
  box.addView(w,new LinearLayout.LayoutParams(-1,0,1));dialog.setContentView(box);dialog.setOnDismissListener(d->{w.stopLoading();w.loadUrl("about:blank");box.removeView(w);w.destroy();});dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xffffffff));dialog.getWindow().getDecorView().setPadding(0,0,0,0);dialog.getWindow().setLayout(-1,-1);}w.loadUrl(url.toString());
 }

 /** Existing reveal-answer view only. No extra gallery tab or long list. */
 public static void explain(LinearLayout target,JSONObject q,String en,String ko){
  if(target==null||q==null||!"answer".equals(en)||!"answerKo".equals(ko))return;
  String p=q.optString("pattern","").trim();if(p.isEmpty()||p.length()>500)return;
  Context c=target.getContext();Button toggle=new Button(c);toggle.setText("표현·문장 구조");toggle.setAllCaps(false);toggle.setTextSize(12);
  TextView detail=new TextView(c);detail.setText(p);detail.setTextSize(13);detail.setTextColor(0xff245b46);detail.setVisibility(View.GONE);int pad=Math.round(8*c.getResources().getDisplayMetrics().density);detail.setPadding(pad,pad,pad,pad);
  toggle.setOnClickListener(v->{boolean show=detail.getVisibility()!=View.VISIBLE;detail.setVisibility(show?View.VISIBLE:View.GONE);toggle.setText(show?"표현 설명 접기":"표현·문장 구조");});
  target.addView(toggle,new LinearLayout.LayoutParams(-1,-2));target.addView(detail,new LinearLayout.LayoutParams(-1,-2));
 }
}
