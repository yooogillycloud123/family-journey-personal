package com.juhyeon.familyjournea.myvoice;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.graphics.Color;
import android.text.*;
import android.text.style.*;
import android.text.method.LinkMovementMethod;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;
import java.util.regex.*;

final class VoiceReadingPanel {
 interface Speak {boolean play(String text,String id);default boolean playFrom(String text,int offset,String id){return play(text.substring(offset),id);}void stop();default void choose(){}default void prepare(String text){} default void prepareNearby(String text,java.util.List<String> nearby){prepare(text);}default void clearPrepared(){} default String status(){return "";} default String route959(){return "";}default void prepareAll(java.util.List<String> texts){} default void preparePractice(java.util.List<String> texts){} default boolean practiceReady(String text){return false;} default boolean practicePlay(String text,String id,float speed){return false;} }
 interface Select {void card(int index);}
 private final Activity a;private final LinearLayout root;private final Speak speak;private final Select select;private final VoiceWordShelf shelf;private final VoiceLexicon lexicon;
 private final HashMap<String,TextView> playing=new HashMap<>();
 private final ArrayList<TextView> translations=new ArrayList<>();
 private final ArrayList<Button> toggles=new ArrayList<>();
 private final HashMap<String,Boolean> revealed=new HashMap<>();
 private final HashMap<TextView,BackgroundColorSpan> highlights=new HashMap<>();
 private long serial;private boolean allVisible;private Button allButton;private VoiceReaderSkin.Symbol playSymbol,translateSymbol;private Runnable modeAction=()->{},reloadAction=()->{};void setReloadAction(Runnable r){reloadAction=r;}private android.content.SharedPreferences options(){return a.getSharedPreferences("myvoice_reader_ui901",0);}void setModeAction(Runnable r){modeAction=r;}
 VoiceReadingPanel(Activity a,LinearLayout root,Speak speak,Select select){this.a=a;this.root=root;this.speak=speak;this.select=select;shelf=new VoiceWordShelf(a);lexicon=new VoiceLexicon(a);PANELS965.put(a,new java.lang.ref.WeakReference<>(this));}
 private int dp(int x){return (int)(x*a.getResources().getDisplayMetrics().density+.5f);}
 private Button button(String s,Runnable r){Button b=new Button(a);b.setAllCaps(false);b.setText(s);b.setTextSize(13);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setOnClickListener(v->r.run());return b;}
 private TextView text(String s,int size){TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setPadding(0,dp(3),0,dp(3));return v;}
 private void notice(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
 private ArrayList<VoicePassageSource.Passage> sources=new ArrayList<>();
 private JSONArray currentCards;private int sourceIndex,page,pageCount;private int rememberedScroll;private String rememberedKey="";private int rememberedPage;private boolean firstSources=true;private ScrollView readingScroll;private LinearLayout readerBody;private FrameLayout swipeFrame;private LinearLayout currentPage;private View swipePreview;private String previewId;private TextView previewText;private String previewValue="";private int previewBase;private boolean moving;private BackgroundColorSpan previewHighlight;private boolean currentAll,libraryMode;
 private TextView position957;private TextView passageView;private VoicePassageText passageText;private String passageId;private Button playButton;private boolean running,paused;private int cursor,baseOffset;private long playbackSerial;
 private final ArrayList<Unit> shown=new ArrayList<>();
 private static final class Unit{final int card;final String en,ko,key;final boolean paragraph,first;Unit(int c,String e,String k,String id,boolean p,boolean first){card=c;en=e;ko=k;key=id;paragraph=p;this.first=first;}}
 void setSources(ArrayList<VoicePassageSource.Passage> list){remember();resetPlayback();String key=!libraryMode&&sourceIndex<sources.size()?sources.get(sourceIndex).key:"";int oldPage=page;if(firstSources){android.content.SharedPreferences pref=a.getSharedPreferences("myvoice_reader_ui899",0);key=pref.getString("source","");oldPage=pref.getInt("page",0);rememberedKey=key;rememberedPage=oldPage;rememberedScroll=pref.getInt("scroll",0);firstSources=false;}sources=new ArrayList<>();for(VoicePassageSource.Passage item:list)if(!item.parts.isEmpty())sources.add(item);libraryMode=false;sourceIndex=0;page=0;boolean found=false;for(int i=0;i<sources.size();i++)if(sources.get(i).key.equals(key)){sourceIndex=i;page=oldPage;found=true;break;}if(!found){revealed.clear();currentAll=false;}}
 private ArrayList<VoicePassageSource.Passage> activeSources()throws Exception{return libraryMode?VoicePassageSource.library(currentCards):sources;}
 private void remember(){if(!libraryMode&&sourceIndex>=0&&sourceIndex<sources.size()&&readingScroll!=null){rememberedKey=sources.get(sourceIndex).key;rememberedPage=page;rememberedScroll=readingScroll.getScrollY();a.getSharedPreferences("myvoice_reader_ui899",0).edit().putString("source",rememberedKey).putInt("page",page).putInt("scroll",rememberedScroll).apply();}}
 void savePosition(){remember();}
 boolean playbackActive(){return running||paused||moving||previewId!=null;}
 private void redraw(){readingScroll=null;rememberedKey="";revealed.clear();currentAll=options().getBoolean("show_ko",false);try{render(currentCards,0,false);}catch(Exception e){notice("본문 읽기 실패");}}
 void move(int delta){try{int n=activeSources().size();if(n==0)return;sourceIndex=Math.max(0,Math.min(n-1,sourceIndex+delta));page=0;redraw();}catch(Exception e){notice("학습자료 이동 실패");}}
 private void movePage(int delta){page=Math.max(0,Math.min(pageCount-1,page+delta));redraw();}
 void library(){if(currentCards==null||currentCards.length()==0){notice("저장된 표현 없음");return;}libraryMode=true;sourceIndex=0;page=0;redraw();}
 private void recordings(){libraryMode=false;sourceIndex=0;page=0;redraw();}
 void openSourcePicker(){sourcePicker();}
 int adjacentCard(int card,int delta){try{ArrayList<VoicePassageSource.Passage> a=activeSources();if(a.isEmpty())return -1;ArrayList<Integer> ids=new ArrayList<>();for(VoicePassageSource.Part p:a.get(sourceIndex).parts)if(!ids.contains(p.card))ids.add(p.card);int i=ids.indexOf(card);if(i<0)return ids.isEmpty()?-1:ids.get(0);int n=i+delta;return n>=0&&n<ids.size()?ids.get(n):-1;}catch(Exception e){return -1;}}
 private void sourcePicker(){try{ArrayList<VoicePassageSource.Passage> active=activeSources();String[] labels=new String[active.size()];for(int i=0;i<labels.length;i++)labels[i]=active.get(i).label;
  new AlertDialog.Builder(a).setTitle(libraryMode?"개별 저장 표현":"녹음별 학습자료").setSingleChoiceItems(labels,sourceIndex,(d,i)->{sourceIndex=i;page=0;d.dismiss();redraw();}).setNeutralButton("현재 자료 삭제",(d,w)->trashCurrent()).setNegativeButton("닫기",null).show();}catch(Exception e){notice("목록 조회 실패");}}
 private void trashCurrent(){try{ArrayList<VoicePassageSource.Passage> list=activeSources();if(list.isEmpty())return;VoicePassageSource.Passage item=list.get(sourceIndex);String key=libraryMode?"card:"+HostStudy.hash(currentCards.getJSONObject(item.parts.get(0).card).getString("korean")):"recording:"+item.key;
 new AlertDialog.Builder(a).setTitle("학습자료 삭제").setMessage(item.englishTitle+"\n"+item.title+"\n\n"+(libraryMode?"이 개별 표현은 모든 녹음 학습에서 숨겨집니다.":"이 녹음의 학습자료만 목록에서 제외합니다. 다른 녹음에 공유된 표현은 유지합니다.")+"\n녹음 원본은 삭제하지 않습니다. 휴지통에서 복원할 수 있습니다.").setNegativeButton("취소",null).setPositiveButton("삭제",(d,w)->{try{resetPlayback();speak.clearPrepared();HostStudy.trashStudy(a,key,item.title);readingScroll=null;reloadAction.run();}catch(Exception e){notice("학습자료 삭제 실패");}}).show();}catch(Exception e){notice("학습자료 조회 실패");}}
 private void prepareAllAudio(){new AlertDialog.Builder(a).setTitle("전체 학습 음성 미리 생성").setMessage("이미 준비된 음성은 다시 생성하지 않습니다. 미준비 문장은 기기에서 순차 생성하며 학습 화면이 열린 동안 진행합니다. 재생 시 현재 음성을 우선 처리합니다.").setNegativeButton("취소",null).setPositiveButton("준비 시작",(d,w)->{try{ArrayList<String> texts=new ArrayList<>();for(VoicePassageSource.Passage source:activeSources())for(ArrayList<Unit> units:pagesFor(source,currentCards)){VoicePassageText t=new VoicePassageText();for(int i=0;i<units.size();){int j=i+1;while(j<units.size()&&!units.get(j).first)j++;StringBuilder en=new StringBuilder();for(int k=i;k<j;k++){if(en.length()>0)en.append(' ');en.append(units.get(k).en);}t.add(en.toString(),"",false,true);i=j;}texts.add(VoiceQuality909.flow(t.speech.toString()));}speak.prepareAll(texts);notice("전체 음성 준비 요청");}catch(Exception e){notice("음성 준비 실패");}}).show();}
 private void trashList(){resetPlayback();stopPreview();VoiceTrash967.open(a,()->{readingScroll=null;reloadAction.run();},()->{});}
 void render(JSONArray cards,int index,boolean all)throws Exception{
  remember();resetPlayback();moving=false;swipeFrame=null;currentPage=null;swipePreview=null;currentCards=cards;root.removeAllViews();position957=null;playing.clear();highlights.clear();serial++;passageView=null;passageText=null;shown.clear();playButton=null;allButton=null;playSymbol=null;translateSymbol=null;
  ArrayList<VoicePassageSource.Passage> active=activeSources();
  if(active.isEmpty()){root.addView(text("저장된 영어 학습자료가 없습니다. 녹음 관리에서 생성 상태를 확인하세요.",16));root.addView(button("저장 표현 개별 복습",this::library));root.addView(button("학습자료 휴지통 · 복원",this::trashList));return;}
  sourceIndex=Math.max(0,Math.min(sourceIndex,active.size()-1));VoicePassageSource.Passage source=active.get(sourceIndex);
  ArrayList<ArrayList<Unit>> pages=pagesFor(source,cards);pageCount=pages.size();if(pages.isEmpty()){shown.clear();TextView empty=text("아직 영어 학습자료가 저장되지 않았어요.",17);empty.setGravity(Gravity.CENTER);readingScroll=new ScrollView(a);readingScroll.setFillViewport(true);readingScroll.setClickable(true);readerBody=new LinearLayout(a);readerBody.setGravity(Gravity.CENTER);readerBody.addView(empty,new LinearLayout.LayoutParams(-1,-2));readingScroll.addView(readerBody);swipeFrame=createKineticFrame();swipeFrame.setClipChildren(true);currentPage=pagePane(source,readingScroll,true);swipeFrame.addView(currentPage,new FrameLayout.LayoutParams(-1,-1));root.addView(swipeFrame,new LinearLayout.LayoutParams(-1,0,1));buildDock(active.size(),false);return;}
  page=Math.min(page,pages.size()-1);shown.clear();shown.addAll(pages.get(page));boolean contains=false;for(Unit u:shown)if(u.card==index)contains=true;if(!contains)select.card(shown.get(0).card);
  LinearLayout readingArea=new LinearLayout(a);readingArea.setOrientation(LinearLayout.HORIZONTAL);LinearLayout.LayoutParams readingParams=new LinearLayout.LayoutParams(-1,0,1);root.addView(readingArea,readingParams);
  if(a.getResources().getConfiguration().screenWidthDp>=720&&!libraryMode){ListView list=new ListView(a);String[] labels=new String[active.size()];for(int i=0;i<labels.length;i++)labels[i]=active.get(i).label;list.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_list_item_single_choice,labels));list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);list.setItemChecked(sourceIndex,true);list.setSelection(sourceIndex);list.setOnItemClickListener((parent,view,pos,id)->{sourceIndex=pos;page=0;redraw();});readingArea.addView(list,new LinearLayout.LayoutParams(dp(240),-1));}
  readingScroll=new ScrollView(a);readingScroll.setFillViewport(true);readingScroll.setClickable(true);swipeFrame=createKineticFrame();swipeFrame.setClipChildren(true);readingArea.addView(swipeFrame,new LinearLayout.LayoutParams(0,-1,1));currentPage=pagePane(source,readingScroll,true);swipeFrame.addView(currentPage,new FrameLayout.LayoutParams(-1,-1));readerBody=new LinearLayout(a);readerBody.setOrientation(1);readerBody.setPadding(dp(12),dp(8),dp(12),dp(12));readingScroll.addView(readerBody);
  passageView=readerText955(options().getInt("english_sp",22),true);readerBody.addView(passageView);
  currentAll=options().getBoolean("show_ko",false);rebuild();if(!libraryMode&&source.key.equals(rememberedKey)&&page==rememberedPage){int pos=rememberedScroll;readingScroll.post(()->{if(readingScroll!=null)readingScroll.scrollTo(0,pos);});}
  buildDock(active.size(),true);if(passageText!=null)prepareNearby929();
 }
 private LinearLayout titleCard(VoicePassageSource.Passage source,boolean interactive){
  LinearLayout titleCard=new LinearLayout(a);titleCard.setOrientation(1);titleCard.setPadding(dp(12),dp(5),dp(12),dp(5));titleCard.setBackground(VoiceReaderSkin.panel(a,VoiceReaderSkin.WHITE,18,true));
  TextView title=text(source.englishTitle.isEmpty()?"Everyday conversation":source.englishTitle,20);title.setTextColor(VoiceReaderSkin.INK);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));title.setLines(2);title.setEllipsize(TextUtils.TruncateAt.END);LinearLayout header=new LinearLayout(a);header.setGravity(Gravity.CENTER_VERTICAL);header.addView(title,new LinearLayout.LayoutParams(0,-2,1));TextView trash=text("삭제",12);trash.setTextColor(0xff8a3a35);trash.setGravity(Gravity.CENTER);trash.setContentDescription("현재 학습자료 삭제");if(interactive)trash.setOnClickListener(v->trashCurrent());header.addView(trash,new LinearLayout.LayoutParams(dp(48),dp(48)));titleCard.addView(header);
  TextView subTitle=text(source.title,12);subTitle.setLines(2);subTitle.setEllipsize(TextUtils.TruncateAt.END);subTitle.setTextColor(VoiceReaderSkin.MUTED);titleCard.addView(subTitle);
  titleCard.setContentDescription(title.getText()+" · 녹음 정보");if(interactive)titleCard.setOnClickListener(v->new AlertDialog.Builder(a).setTitle(source.title).setMessage((source.englishTitle.isEmpty()?"":source.englishTitle+"\n\n")+source.detail+(libraryMode?"":"\n상황 제목은 발화 기반 추정")+"\n기존 저장 표현은 원문 일치 기준으로 연결됩니다.").setPositiveButton("닫기",null).setNeutralButton("학습자료 목록",(dd,ww)->sourcePicker()).show());

  return titleCard;
 }
 private LinearLayout pagePane(VoicePassageSource.Passage source,View body,boolean interactive){
  LinearLayout pane=new LinearLayout(a);pane.setOrientation(1);pane.setClipChildren(true);
  pane.addView(titleCard(source,interactive),new LinearLayout.LayoutParams(-1,-2));
  LinearLayout shortcuts=new LinearLayout(a);Button grammar=button("표현·문법",()->{resetPlayback();stopPreview();VoiceGalleryStudy.grammar(a,fullRecordingText(),"",recordingPatterns(),recordingLessons957(),recordingGuides969(),this::previewSpeech,this::stopPreview);});Button saved=button("내 학습 보관함",this::openSaved925);if(!interactive){for(Button b:new Button[]{grammar,saved}){b.setOnClickListener(null);b.setClickable(false);b.setFocusable(false);}pane.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);}shortcuts.addView(grammar,new LinearLayout.LayoutParams(0,-2,1));shortcuts.addView(saved,new LinearLayout.LayoutParams(0,-2,1));pane.addView(shortcuts);if(interactive)pane.addView(button("영어 개념 지도 · 기본 이미지와 확장",()->{resetPlayback();stopPreview();LivingKnowledge987.open(a,this::previewSpeech,this::stopPreview);}));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,0,1);lp.topMargin=dp(6);lp.bottomMargin=dp(6);
  body.setBackground(VoiceReaderSkin.panel(a,VoiceReaderSkin.WHITE,18,true));body.setClipToOutline(true);pane.addView(body,lp);return pane;
 }
 private TextView readerText955(int enSp,boolean interactive){TextView tv=text("",enSp);tv.setTextColor(VoiceReaderSkin.INK);tv.setLineSpacing(dp(3),1.18f);tv.setTextIsSelectable(false);if(interactive)tv.setMovementMethod(LinkMovementMethod.getInstance());tv.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);tv.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);return tv;}
 private String pageAudio929(ArrayList<Unit> units){VoicePassageText t=new VoicePassageText();for(int i=0;i<units.size();){int j=i+1;while(j<units.size()&&!units.get(j).first)j++;StringBuilder en=new StringBuilder();for(int k=i;k<j;k++){if(en.length()>0)en.append(' ');en.append(units.get(k).en);}t.add(en.toString(),"",false,true);i=j;}return VoiceQuality909.flow(t.speech.toString());}
 private void prepareNearby929(){String current=VoiceQuality909.flow(passageText.speech.toString());ArrayList<String> near=new ArrayList<>();try{ArrayList<VoicePassageSource.Passage> sources=activeSources();ArrayList<ArrayList<Unit>> same=pagesFor(sources.get(sourceIndex),currentCards);if(page+1<same.size())near.add(pageAudio929(same.get(page+1)));if(sourceIndex+1<sources.size()){ArrayList<ArrayList<Unit>> n=pagesFor(sources.get(sourceIndex+1),currentCards);if(!n.isEmpty())near.add(pageAudio929(n.get(0)));}if(sourceIndex>0){ArrayList<ArrayList<Unit>> n=pagesFor(sources.get(sourceIndex-1),currentCards);if(!n.isEmpty())near.add(pageAudio929(n.get(0)));}}catch(Exception ignored){}speak.prepareNearby(current,near);}
 private ArrayList<ArrayList<Unit>> pagesFor(VoicePassageSource.Passage source,JSONArray cards)throws JSONException{
  ArrayList<ArrayList<Unit>> pages=new ArrayList<>();ArrayList<Unit> batch=new ArrayList<>();int size=0,sequence=0;
  for(VoicePassageSource.Part part:source.parts){if(part.card<0||part.card>=cards.length())continue;JSONObject c=cards.getJSONObject(part.card);JSONArray units=VoiceReadingUnits.rows(c);
   for(int i=0;i<units.length();i++){JSONObject u=units.getJSONObject(i);String en=u.getString("en"),ko=u.getString("ko");if(en.isEmpty())continue;
    if(!batch.isEmpty()&&size+en.length()>1800){pages.add(batch);batch=new ArrayList<>();size=0;}
    batch.add(new Unit(part.card,en,ko,source.key+":"+sequence++,i==0&&part.gap,i==0));size+=en.length()+1;
   }
  }
  if(!batch.isEmpty())pages.add(batch);
  return pages;
 }
 private int[] adjacent(int dir)throws Exception{
  int mode=options().getInt("swipe",1);if(mode==0)return null;
  ArrayList<VoicePassageSource.Passage> list=activeSources();
  if(mode==2&&dir>0&&page+1<pageCount)return new int[]{sourceIndex,page+1};
  if(mode==2&&dir<0&&page>0)return new int[]{sourceIndex,page-1};
  int n=sourceIndex+dir;if(n<0||n>=list.size())return null;
  return new int[]{n,mode==2&&dir<0?Math.max(0,pagesFor(list.get(n),currentCards).size()-1):0};
 }
 /** Neighbor's actual reading text, not a blank animation or multi-index jump.
     The existing renderer takes over at rest; no card/data mutation during drag. */
 private View neighbor(int[] target){
  if(target==null)return null;
  try{
   ArrayList<ArrayList<Unit>> pages=pagesFor(activeSources().get(target[0]),currentCards);
   if(pages.isEmpty()){TextView empty=text("아직 영어 학습자료가 저장되지 않았어요.",17);empty.setGravity(Gravity.CENTER);ScrollView sv=new ScrollView(a);sv.setFillViewport(true);LinearLayout body=new LinearLayout(a);body.setGravity(Gravity.CENTER);body.addView(empty,new LinearLayout.LayoutParams(-1,-2));sv.addView(body);return pagePane(activeSources().get(target[0]),sv,false);}
   ArrayList<Unit> units=pages.get(Math.min(target[1],pages.size()-1));
   VoicePassageText p=new VoicePassageText();ArrayList<int[]> koRanges=new ArrayList<>();
   boolean koOn=options().getBoolean("show_ko",false);
   for(int i=0;i<units.size();){int j=i+1;while(j<units.size()&&!units.get(j).first)j++;StringBuilder en=new StringBuilder(),ko=new StringBuilder();
    for(int k=i;k<j;k++){Unit u=units.get(k);if(en.length()>0)en.append(' ');en.append(u.en);if(koOn){if(ko.length()>0)ko.append(' ');ko.append(u.ko);}}
    int off=p.add(en.toString(),ko.toString(),ko.length()>0,true);if(ko.length()>0)koRanges.add(new int[]{off+en.length()+1,p.display.length()});i=j;
   }
   SpannableString rich=new SpannableString(p.display.toString());int enSp=options().getInt("english_sp",22);
   for(int[] k:koRanges){rich.setSpan(new RelativeSizeSpan((float)options().getInt("korean_sp",12)/enSp),k[0],k[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);rich.setSpan(new ForegroundColorSpan(0xff638575),k[0],k[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
   ScrollView sv=new ScrollView(a);sv.setFillViewport(true);sv.setBackgroundColor(VoiceReaderSkin.WHITE);sv.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
   LinearLayout body=new LinearLayout(a);body.setOrientation(1);body.setPadding(dp(12),dp(8),dp(12),dp(12));sv.addView(body);
   TextView tv=readerText955(enSp,false);tv.setText(rich);body.addView(tv);
   return pagePane(activeSources().get(target[0]),sv,false);
  }catch(Exception e){return null;}
 }
 // R203/R463 native gallery physics: same 44dp fractional stride, spline OverScroller,
 // frame-by-frame current/adjacent content, and 150ms final snap. No index-only jump.
 private FrameLayout createKineticFrame(){return new FrameLayout(a){
  final ArrayList<int[]> positions=new ArrayList<>();final HashMap<Integer,Integer> counts957=new HashMap<>();int total957;final HashMap<Integer,View> views=new HashMap<>();final LinkedHashMap<String,View> warmed955=new LinkedHashMap<>();
  String key955(int[] q){return q[0]+":"+q[1];}
  View obtain955(int[] q){View v=warmed955.remove(key955(q));return v!=null?v:neighbor(q);}
  void warm955(){if(swipeFrame!=this||moving||dragging||coasting||getWidth()<1)return;try{for(int dir:new int[]{-1,1}){int[] q=adjacent(dir);if(q==null||warmed955.containsKey(key955(q)))continue;View v=neighbor(q);if(v!=null){v.measure(View.MeasureSpec.makeMeasureSpec(getWidth(),View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(getHeight(),View.MeasureSpec.EXACTLY));warmed955.put(key955(q),v);}}}catch(Exception ignored){}}
  @Override protected void onSizeChanged(int w,int h,int oldw,int oldh){super.onSizeChanged(w,h,oldw,oldh);warmed955.clear();post(()->warm955());}
  float downX,downY,initial,fraction;int center,origin,axis;boolean dragging,coasting;VelocityTracker velocity;OverScroller scroller;Runnable runner;android.animation.ValueAnimator snap;
  int stride(){return Math.max(1,dp(44));}
  void recycle(){if(velocity!=null){velocity.recycle();velocity=null;}}
  void stopMotion(){if(runner!=null){removeCallbacks(runner);runner=null;}if(scroller!=null){scroller.forceFinished(true);scroller=null;}if(snap!=null){android.animation.ValueAnimator old=snap;snap=null;old.cancel();}coasting=false;}
  boolean prepare(){
   positions.clear();views.clear();counts957.clear();
   try{ArrayList<VoicePassageSource.Passage> list=activeSources();total957=list.size();counts957.put(sourceIndex,pageCount);int mode=options().getInt("swipe",1);for(int i=0;i<list.size();i++){
    if(mode==2){int n=pagesFor(list.get(i),currentCards).size();counts957.put(i,n);for(int j=0;j<n;j++)positions.add(new int[]{i,j});}
    else positions.add(new int[]{i,i==sourceIndex?page:0});
   }for(int i=0;i<positions.size();i++){int[] q=positions.get(i);if(q[0]==sourceIndex&&q[1]==page){origin=center=i;fraction=i;views.put(i,currentPage);return true;}}}catch(Exception ignored){}return false;
  }
  float clamp(float pos){float lo=options().getBoolean("inertia",false)?0:Math.max(0,origin-1),hi=options().getBoolean("inertia",false)?positions.size()-1f:Math.min(positions.size()-1,origin+1);return Math.max(lo,Math.min(hi,pos));}
  void present(float pos){
   if(positions.isEmpty()||getWidth()<1)return;fraction=clamp(pos);int near=Math.round(fraction);center=near;int w=getWidth(),hh=getHeight();int[] visible=positions.get(near);Integer pc=counts957.get(visible[0]);if(pc==null){try{pc=pagesFor(activeSources().get(visible[0]),currentCards).size();counts957.put(visible[0],pc);}catch(Exception ignored){pc=1;}}updatePosition957(visible[0],total957,visible[1],pc);
   Iterator<Map.Entry<Integer,View>> it=views.entrySet().iterator();while(it.hasNext()){Map.Entry<Integer,View> item=it.next();if(Math.abs(item.getKey()-near)>1){if(item.getValue()!=currentPage)removeView(item.getValue());else item.getValue().setVisibility(View.INVISIBLE);it.remove();}}
   for(int i=Math.max(0,near-1);i<=Math.min(positions.size()-1,near+1);i++){View v=views.get(i);if(v==null){v=i==origin?currentPage:obtain955(positions.get(i));if(v==null)continue;views.put(i,v);if(v.getParent()==null){addView(v,new FrameLayout.LayoutParams(-1,-1));v.measure(View.MeasureSpec.makeMeasureSpec(w,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(hh,View.MeasureSpec.EXACTLY));v.layout(0,0,w,hh);}v.setVisibility(View.VISIBLE);}v.setTranslationX((i-fraction)*w);}
  }
  void finishAt(float pos){if(swipeFrame!=this||positions.isEmpty())return;int ix=Math.round(clamp(pos));int[] dest=positions.get(ix);moving=false;coasting=false;dragging=false;
   if(dest[0]!=sourceIndex||dest[1]!=page){sourceIndex=dest[0];page=dest[1];redraw();}
   else{updatePosition957(sourceIndex,total957,page,pageCount);for(View v:new ArrayList<>(views.values()))if(v!=currentPage)removeView(v);currentPage.setVisibility(View.VISIBLE);currentPage.setTranslationX(0);views.clear();positions.clear();post(()->warm955());}
  }
  void snapNearest(float pos){snapTo(Math.round(clamp(pos)));}
  void snapTo(float dest){final float from=clamp(fraction),to=clamp(dest);if(Math.abs(from-to)<.001f){present(to);finishAt(to);return;}
   android.animation.ValueAnimator animator=android.animation.ValueAnimator.ofFloat(from,to);snap=animator;coasting=true;animator.setDuration(150);animator.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));animator.addUpdateListener(v->{if(snap==animator&&swipeFrame==this)present((Float)v.getAnimatedValue());});
   animator.addListener(new android.animation.AnimatorListenerAdapter(){@Override public void onAnimationEnd(android.animation.Animator v){if(snap!=animator)return;snap=null;present(to);finishAt(to);}});animator.start();
  }
  void release(float vx){stopMotion();if(!options().getBoolean("inertia",false)){float dest=VoiceQuality909.normalTarget(origin,fraction,vx,positions.size(),dp(1));snapTo(dest);return;}if(Math.abs(vx)<380f||positions.size()<2){snapNearest(fraction);return;}
   int stride=stride(),startPx=Math.round(fraction*stride),minPx=Math.max(0,Math.round((fraction-45f)*stride)),maxPx=Math.min(Math.round((positions.size()-1f)*stride),Math.round((fraction+45f)*stride));int speed=Math.round(Math.max(-14000f,Math.min(14000f,-vx)));
   scroller=new OverScroller(a);scroller.fling(startPx,0,speed,0,minPx,maxPx,0,0);coasting=true;
   runner=new Runnable(){public void run(){if(runner!=this||swipeFrame!=createOwner()||scroller==null)return;if(scroller.computeScrollOffset()){present(scroller.getCurrX()/(float)stride);if(!scroller.isFinished()){postOnAnimation(this);return;}}runner=null;scroller=null;snapNearest(fraction);}};postOnAnimation(runner);
  }
  FrameLayout createOwner(){return this;}
  @Override public boolean onInterceptTouchEvent(MotionEvent e){
   int action=e.getActionMasked();if(options().getInt("swipe",1)==0)return false;
   if(action==MotionEvent.ACTION_DOWN){boolean was=coasting;stopMotion();recycle();velocity=VelocityTracker.obtain();velocity.addMovement(e);downX=e.getX();downY=e.getY();axis=0;dragging=false;
    if(was&&!positions.isEmpty()){initial=fraction;axis=1;dragging=true;moving=true;return true;}if(!prepare())return false;initial=fraction;return false;}
   if(action==MotionEvent.ACTION_MOVE&&axis==0){float dx=e.getX()-downX,dy=e.getY()-downY;int slop=Math.max(dp(7),ViewConfiguration.get(a).getScaledTouchSlop());if(Math.abs(dy)>slop&&Math.abs(dy)>Math.abs(dx)*1.12f){axis=2;recycle();return false;}if(Math.abs(dx)>slop&&Math.abs(dx)>Math.abs(dy)*1.12f){axis=1;dragging=true;moving=true;resetPlayback();if(velocity!=null)velocity.addMovement(e);getParent().requestDisallowInterceptTouchEvent(true);present(initial-dx/(options().getBoolean("inertia",false)?stride():Math.max(1,getWidth())));return true;}}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)recycle();return false;
  }
  @Override public boolean onTouchEvent(MotionEvent e){if(!dragging)return super.onTouchEvent(e);if(velocity!=null)velocity.addMovement(e);
   if(e.getActionMasked()==MotionEvent.ACTION_MOVE){present(initial-(e.getX()-downX)/(options().getBoolean("inertia",false)?stride():Math.max(1,getWidth())));return true;}
   if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){float v=0;if(velocity!=null){velocity.computeCurrentVelocity(1000,12000f);v=velocity.getXVelocity();}recycle();dragging=false;release(e.getActionMasked()==MotionEvent.ACTION_CANCEL?0:v);return true;}return true;
  }
  @Override protected void onDetachedFromWindow(){stopMotion();recycle();warmed955.clear();moving=false;super.onDetachedFromWindow();}
 };}
 private void updatePosition957(int source,int total,int p,int count){if(position957==null)return;String label=(source+1)+" / "+total+(count>1?"   ·   "+(p+1)+" / "+count+" 페이지":"");if(!label.contentEquals(position957.getText()))position957.setText(label);}
 private void buildDock(int n,boolean ready){
  LinearLayout dock=new LinearLayout(a);dock.setOrientation(1);dock.setPadding(dp(4),dp(3),dp(4),dp(3));dock.setBackground(VoiceReaderSkin.panel(a,VoiceReaderSkin.WHITE,20,true));root.addView(dock);
  TextView position=text("",12);position957=position;position.setSingleLine(true);position.setEllipsize(TextUtils.TruncateAt.END);position.setTextColor(VoiceReaderSkin.MUTED);position.setGravity(Gravity.CENTER);position.setOnClickListener(v->sourcePicker());dock.addView(position);updatePosition957(sourceIndex,n,page,pageCount);TextView status=text("",11);status.setSingleLine(true);status.setEllipsize(TextUtils.TruncateAt.END);status.setGravity(Gravity.CENTER);status.setTextColor(VoiceReaderSkin.MUTED);dock.addView(status,new LinearLayout.LayoutParams(-1,Math.max(dp(21),status.getLineHeight()+dp(6))));status.setVisibility(View.INVISIBLE);status.post(new Runnable(){public void run(){if(!status.isAttachedToWindow())return;String s=speak.status();if(!s.contentEquals(status.getText()))status.setText(s);status.setVisibility(s.isEmpty()?View.INVISIBLE:View.VISIBLE);status.postDelayed(this,500);}});
  LinearLayout bar=new LinearLayout(a);dock.addView(bar);
  boolean arrows=options().getInt("swipe",1)==0||options().getBoolean("arrows",false);if(arrows){VoiceReaderSkin.Symbol prev=VoiceReaderSkin.symbol(a,bar,"prev",libraryMode?"이전 표현":"이전 녹음",()->move(-1));prev.setEnabled(sourceIndex>0);}
  playSymbol=VoiceReaderSkin.symbol(a,bar,"play","영어 재생",this::togglePlayback);playSymbol.setEnabled(ready);
  translateSymbol=VoiceReaderSkin.symbol(a,bar,"translate","한글 전체 보기",()->all(!currentAll));translateSymbol.setEnabled(ready);translateSymbol.symbol("translate",currentAll?"한글 전체 숨기기":"한글 전체 보기",currentAll);
  VoiceReaderSkin.symbol(a,bar,"list","녹음별 학습자료 목록",this::sourcePicker);
  VoiceReaderSkin.Symbol kinetic=VoiceReaderSkin.symbol(a,bar,"inertia","관성 스와이프",()->{boolean on=!options().getBoolean("inertia",false);options().edit().putBoolean("inertia",on).apply();if(options().getInt("swipe",1)==0)options().edit().putInt("swipe",1).apply();redraw();});kinetic.symbol("inertia",options().getBoolean("inertia",false)?"관성 스와이프 ON":"일반 스와이프",options().getBoolean("inertia",false));
  if(arrows){VoiceReaderSkin.Symbol next=VoiceReaderSkin.symbol(a,bar,"next",libraryMode?"다음 표현":"다음 녹음",()->move(1));next.setEnabled(sourceIndex+1<n);}
  LinearLayout contextRow=bar;if(arrows||a.getResources().getConfiguration().screenWidthDp<360){contextRow=new LinearLayout(a);dock.addView(contextRow);}
  VoiceReaderSkin.Symbol addPhoto=VoiceReaderSkin.symbol(a,contextRow,"photoadd","사진·영상 추가",()->{if(!libraryMode&&!sources.isEmpty()){resetPlayback();stopPreview();VoiceContext943.addFromReader945(a,sources.get(sourceIndex).key);}else notice("녹음별 학습자료를 먼저 선택하세요.");});addPhoto.setEnabled(!libraryMode&&!sources.isEmpty());
  VoiceReaderSkin.Symbol linkedPhotos=VoiceReaderSkin.symbol(a,contextRow,"photos","연결 사진·영상 갤러리",()->{if(!libraryMode&&!sources.isEmpty()){resetPlayback();stopPreview();VoiceContext943.gallery945(a,sources.get(sourceIndex).key);}else notice("녹음별 학습자료를 먼저 선택하세요.");});linkedPhotos.setEnabled(!libraryMode&&!sources.isEmpty());
  VoiceReaderSkin.symbol(a,bar,"more","학습 도구",this::readerTools);
  if(ready&&!libraryMode&&!sources.isEmpty()&&sourceIndex<sources.size()){String id=sources.get(sourceIndex).key;Button keep=new Button(a);keep.setAllCaps(false);keep.setText(StudyCenter973.recordingKept(a,id)?"★ 내 보관함에 저장됨":"☆ 이 녹음 학습자료 저장");StudyCenter973.style975(a,keep,false);keep.setOnClickListener(v->{boolean next=!StudyCenter973.recordingKept(a,id);if(StudyCenter973.setRecordingKept(a,id,next)){keep.setText(next?"★ 내 보관함에 저장됨":"☆ 이 녹음 학습자료 저장");notice(next?"통합 내 학습 보관함에 저장":"보관함 표시 해제 · 원본 유지");}else notice("저장 실패");});dock.addView(keep,new LinearLayout.LayoutParams(-1,dp(44)));}
  boolean reservePages=pageCount>1;if(!reservePages&&(arrows||options().getInt("swipe",1)!=2))try{for(VoicePassageSource.Passage q:activeSources())if(pagesFor(q,currentCards).size()>1){reservePages=true;break;}}catch(Exception ignored){}if(reservePages&&(arrows||options().getInt("swipe",1)!=2)){VoiceReaderSkin.separator(a,dock);LinearLayout pages=new LinearLayout(a);dock.addView(pages);VoiceReaderSkin.Symbol b=VoiceReaderSkin.symbol(a,pages,"prev","이전 페이지",()->movePage(-1));b.setEnabled(page>0);TextView t=text("본문 페이지",12);t.setGravity(Gravity.CENTER);pages.addView(t,new LinearLayout.LayoutParams(0,dp(48),2));VoiceReaderSkin.Symbol f=VoiceReaderSkin.symbol(a,pages,"next","다음 페이지",()->movePage(1));f.setEnabled(page+1<pageCount);if(pageCount<=1)pages.setVisibility(View.INVISIBLE);}
 }
 private void openDialogue937(){try{if(libraryMode||sources.isEmpty()){notice("녹음별 학습자료를 먼저 선택하세요.");return;}resetPlayback();stopPreview();VoiceDialogue937.open(a,sources.get(sourceIndex).key,currentCards,this::previewSpeech,this::stopPreview);}catch(Exception e){notice("화자별 대화 열기 실패");}}
 private void readerTools(){LearningUi1005.menu(a,"학습 도구",new String[]{"학습·회화","보관함·복습","읽기·음성 설정","자료 관리"},new String[][]{
 {"0|학습 방식|읽기·표현·회상 전환","6|본문 표현·문법|원문의 학습 카드","1|부분 뜻 보기|선택 구절 의미","7|원어민 표현 검색|원문 표현의 추가 학습","17|영어 개념 지도|단어의 기본 이미지와 확장","14|화자별 대화 학습|기기 내 화자 분석"},
 {"2|내 단어장|저장한 어휘","3|저장 표현 개별 복습|회상과 복습","13|내 학습 보관함|단어·표현·문법·발음","16|통합 내 학습 보관함|일기와 녹음 통합"},
 {"5|읽기 화면 설정|글자·표시 방식","8|영어 음성 선택|기존 음성 비교","12|발음 비교|원문과 미국식 회화 음성","11|전체 음성 미리 생성|기존 합성 음성 준비"},
 {"4|녹음별 학습 목록|다른 녹음 선택","15|사진·영상 연결|현재 녹음의 생활 경험","9|현재 자료 삭제|휴지통으로 이동","10|휴지통·복원|삭제한 자료 복원"}
 },i->{switch(i){case 0:modeAction.run();break;case 1:if(!shown.isEmpty())pickMeaning();break;case 2:openWordbook();break;case 3:library();break;case 4:recordings();break;case 5:readerOptions();break;case 6:if(passageText!=null)VoiceGalleryStudy.grammar(a,fullRecordingText(),"",recordingPatterns(),recordingLessons957(),recordingGuides969(),this::previewSpeech,this::stopPreview);break;case 7:if(passageText!=null)youglish(fullRecordingText());break;case 8:speak.choose();break;case 9:trashCurrent();break;case 10:trashList();break;case 11:prepareAllAudio();break;case 12:chooseSpeech921();break;case 13:openSaved925();break;case 14:openDialogue937();break;case 15:if(!libraryMode&&!sources.isEmpty()){resetPlayback();stopPreview();VoiceContext943.open(a,sources.get(sourceIndex).key);}else notice("녹음별 학습자료를 먼저 선택하세요.");break;case 16:resetPlayback();StudyCenter973.open(a,true);break;case 17:resetPlayback();stopPreview();LivingKnowledge987.open(a,this::previewSpeech,this::stopPreview);break;}});}
 void readerOptions(){
  String[] labels={"스와이프 이동 방식","영어 글자 크기","한글 글자 크기","한글 기본 표시","관성 스와이프 "+(options().getBoolean("inertia",false)?"ON":"OFF"),"하단 좌우 버튼 "+(options().getBoolean("arrows",false)?"ON":"OFF")};new AlertDialog.Builder(a).setTitle("읽기 화면 설정").setItems(labels,(d,i)->{if(i==4||i==5){String key=i==4?"inertia":"arrows";options().edit().putBoolean(key,!options().getBoolean(key,false)).apply();redraw();return;}if(i==0){String[] modes={"끄기 · 하단 버튼만","좌우 스와이프 · 녹음 이동","좌우 스와이프 · 페이지 우선, 끝에서 녹음 이동"};new AlertDialog.Builder(a).setTitle(labels[i]).setSingleChoiceItems(modes,options().getInt("swipe",1),(dd,w)->{options().edit().putInt("swipe",w).apply();dd.dismiss();redraw();}).setNegativeButton("닫기",null).show();}else if(i==3){all(!options().getBoolean("show_ko",false));}else{boolean english=i==1;String key=english?"english_sp":"korean_sp";int[] sizes=english?new int[]{20,22,24,26,28}:new int[]{11,12,13,15,17};String[] sizesText=new String[sizes.length];int checked=-1;for(int j=0;j<sizes.length;j++){sizesText[j]=sizes[j]+" sp";if(sizes[j]==options().getInt(key,english?22:12))checked=j;}new AlertDialog.Builder(a).setTitle(labels[i]).setSingleChoiceItems(sizesText,checked,(dd,w)->{options().edit().putInt(key,sizes[w]).apply();dd.dismiss();if(passageView!=null){passageView.setTextSize(options().getInt("english_sp",22));rebuild();}}).setNegativeButton("닫기",null).show();}}).setNegativeButton("닫기",null).show();
 }
 private void pickMeaning(){String[] labels=new String[shown.size()];for(int i=0;i<labels.length;i++){Unit u=shown.get(i);labels[i]=(isRevealed(u)?"✓ ":"")+u.en;}
  new AlertDialog.Builder(a).setTitle("뜻을 펼칠 부분").setItems(labels,(d,i)->toggle(shown.get(i))).setNegativeButton("닫기",null).show();}
 private boolean isRevealed(Unit u){return revealed.containsKey(u.key)?Boolean.TRUE.equals(revealed.get(u.key)):currentAll;}
 private void toggle(Unit u){revealed.put(u.key,!isRevealed(u));rebuild();}
 private void rebuild(){if(passageView==null||currentCards==null)return;VoicePassageText p=new VoicePassageText();ArrayList<int[]> bounds=new ArrayList<>();ArrayList<int[]> koBounds=new ArrayList<>();
  for(int i=0;i<shown.size();){int j=i+1;while(j<shown.size()&&!shown.get(j).first)j++;
   StringBuilder en=new StringBuilder(),ko=new StringBuilder();ArrayList<Integer> local=new ArrayList<>();
   for(int k=i;k<j;k++){Unit u=shown.get(k);if(en.length()>0)en.append(' ');local.add(en.length());en.append(u.en);if(isRevealed(u)){if(ko.length()>0)ko.append(' ');ko.append(u.ko);}}
   int start=p.add(en.toString(),ko.toString(),ko.length()>0,true);
   for(int k=i;k<j;k++){int off=start+local.get(k-i);bounds.add(new int[]{off,off+shown.get(k).en.length()});}
   if(ko.length()>0)koBounds.add(new int[]{start+en.length()+1,p.display.length()});i=j;
  }
  SpannableStringBuilder rich=new SpannableStringBuilder(p.display.toString());
  for(int[] k:koBounds){rich.setSpan(new RelativeSizeSpan((float)options().getInt("korean_sp",12)/options().getInt("english_sp",22)),k[0],k[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);rich.setSpan(new ForegroundColorSpan(0xff638575),k[0],k[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
  for(int i=0;i<shown.size();i++){Unit u=shown.get(i);int[] b=bounds.get(i);JSONObject c=currentCards.optJSONObject(u.card);if(c==null)continue;Map<String,String> meanings=VoiceReadingUnits.choices(c,u.en);
   Matcher m=VoiceReadingUnits.TOKEN.matcher(u.en);while(m.find()){String w=m.group(),meaning=meanings.getOrDefault(w.toLowerCase(Locale.ROOT),"");int offset=p.speechOffset(b[0]+m.start());rich.setSpan(new ClickableSpan(){
    public void onClick(View v){select.card(u.card);if(running&&offset>=0){startAt(offset);return;}wordPopup(w,meaning,u,c);}
    public void updateDrawState(TextPaint tp){tp.setUnderlineText(shelf.checked(w));}
   },b[0]+m.start(),b[0]+m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
  }
  clearHighlights();passageView.setText(rich,TextView.BufferType.SPANNABLE);passageText=p;
  if(running||paused)highlight(cursor,Math.min(cursor+1,p.speech.length()));
 }
 private void labelPlayback(){if(playButton!=null)playButton.setText(running?"Ⅱ 일시정지":paused?"▶ 이어 재생":"▶ 재생");if(playSymbol!=null)playSymbol.symbol(running?"pause":"play",running?"일시정지":paused?"이어 재생":"재생",running);}
 void resetPlayback(){if(lessonClip965!=null)stopPreview();if(running||paused||previewId!=null){running=false;paused=false;passageId=null;previewId=null;speak.stop();}cursor=0;baseOffset=0;clearHighlights();labelPlayback();}
 private void togglePlayback(){if(running){running=false;paused=true;passageId=null;speak.stop();labelPlayback();return;}startAt(paused?cursor:0);}
 private void startAt(int offset){previewId=null;if(passageText==null||offset<0||offset>=passageText.speech.length())return;running=false;passageId=null;speak.stop();cursor=baseOffset=offset;passageId="voice891-"+(++playbackSerial);running=true;paused=false;
  if(!speak.playFrom(VoiceQuality909.flow(passageText.speech.toString()),offset,passageId)){running=false;paused=false;passageId=null;notice("영어 음성 재생 불가");}labelPlayback();}
 private void highlight(int start,int end){if(passageText==null||passageView==null||!(passageView.getText() instanceof Spannable))return;int[] range=passageText.range(start,end);if(range==null)return;clearHighlights();Spannable s=(Spannable)passageView.getText();if(range[1]<=s.length()){BackgroundColorSpan bg=new BackgroundColorSpan(0xffe4b83b);s.setSpan(bg,range[0],range[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);highlights.put(passageView,bg);if(running&&readingScroll!=null&&passageView.getLayout()!=null){int line=passageView.getLayout().getLineForOffset(range[0]);int y=passageView.getTop()+passageView.getLayout().getLineTop(line);if(y<readingScroll.getScrollY()||y>readingScroll.getScrollY()+readingScroll.getHeight()-dp(64))readingScroll.smoothScrollTo(0,Math.max(0,y-dp(24)));}}}
 void toggleAll(){all(!currentAll);}
 void all(boolean on){currentAll=on;options().edit().putBoolean("show_ko",on).apply();revealed.clear();if(allButton!=null)allButton.setText(on?"한글 전체 숨기기":"한글 전체 보기");if(translateSymbol!=null)translateSymbol.symbol("translate",on?"한글 전체 숨기기":"한글 전체 보기",on);rebuild();}
 void range(String id,int start,int end){a.runOnUiThread(()->{if(id.equals(previewId)){previewRange(start,end);return;}if(!running||!id.equals(passageId))return;cursor=baseOffset+start;highlight(cursor,baseOffset+end);});}
 private void clearHighlights(){for(Map.Entry<TextView,BackgroundColorSpan> e:highlights.entrySet())if(e.getKey().getText() instanceof Spannable)((Spannable)e.getKey().getText()).removeSpan(e.getValue());highlights.clear();}
 void done(String id){a.runOnUiThread(()->{if(id.equals(previewId)){previewId=null;clearPreviewHighlight();clearClip965();return;}if(id.equals(passageId)){running=false;paused=false;cursor=0;passageId=null;clearHighlights();labelPlayback();}});}
 void error(String id){a.runOnUiThread(()->{if(id.equals(previewId)){previewId=null;if(lessonClip965!=null){lessonClip965.running=false;lessonClip965.paused=true;lessonClip965.label();}else clearPreviewHighlight();notice("발음 재생 오류 · 이어 재생 가능");return;}if(id.equals(passageId)){running=false;paused=true;passageId=null;labelPlayback();notice("음성 재생 오류 · 이어 재생 가능");}});}
 private String wordMeaning(String w,String contextual){VoiceLexicon.Entry entry=lexicon.lookup(w);return !contextual.trim().isEmpty()?contextual:entry.meaning;}
 private String wordDescription(String w,String contextual){VoiceLexicon.Entry entry=lexicon.lookup(w);String s=entry.description();return contextual.trim().isEmpty()?s:"이 문장 표현: "+contextual+"\n"+s;}
 void preview959(String value){previewSpeech(value);}
 String audioStatus975(){return speak.status();}
 void prepareFirst975(String text){String clean=VoiceQuality909.flow(text);ArrayList<int[]> ranges=VoiceAudio917.parts(clean);if(!ranges.isEmpty()){int[] f=ranges.get(0);speak.prepare(clean.substring(f[0],f[1]));}}

 void stop959(){stopPreview();}
 private void previewSpeech(String value){previewSpeechAt(value,0);}
 private void previewSpeechAt(String value,int offset){clearClip965();if(value==null||value.trim().isEmpty())return;if(running){running=false;paused=true;passageId=null;labelPlayback();}speak.stop();previewValue=value;previewBase=Math.max(0,Math.min(value.length()-1,offset));previewId="voice907-preview-"+(++playbackSerial);if(!speak.playFrom(VoiceQuality909.flow(value),previewBase,previewId)){previewId=null;notice("영어 음성 재생 불가");}else if(VoiceNeural911.routeToast961(a)){String route=speak.route959();if(!route.isEmpty())notice(route);}}
 private void stopPreview(){clearClip965();if(previewId!=null){previewId=null;speak.stop();}clearPreviewHighlight();previewText=null;previewValue="";}
 private void clearPreviewHighlight(){if(previewText!=null&&previewHighlight!=null&&previewText.getText() instanceof Spannable)((Spannable)previewText.getText()).removeSpan(previewHighlight);previewHighlight=null;}
 private TextView interactivePreview(String en){TextView v=text("",17);SpannableString sp=new SpannableString(en);Matcher m=VoiceReadingUnits.TOKEN.matcher(en);while(m.find()){final int off=m.start();sp.setSpan(new ClickableSpan(){public void onClick(View x){previewText=v;previewSpeechAt(en,off);}public void updateDrawState(TextPaint paint){paint.setUnderlineText(false);}},m.start(),m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}v.setText(sp,TextView.BufferType.SPANNABLE);v.setMovementMethod(LinkMovementMethod.getInstance());return v;}
 private void previewRange(int start,int end){if(previewText==null||!(previewText.getText() instanceof Spannable)||!previewValue.contentEquals(previewText.getText()))return;clearPreviewHighlight();Spannable v=(Spannable)previewText.getText();int lo=previewBase+start,hi=Math.min(v.length(),previewBase+end);if(lo>=0&&hi>lo){previewHighlight=new BackgroundColorSpan(0xffe4b83b);v.setSpan(previewHighlight,lo,hi,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);if(lessonClip965!=null&&lessonClip965.view==previewText){lessonClip965.cursor=lo;if(!lessonClip965.heard){lessonClip965.heard=true;lessonClip965.label();}android.text.Layout layout=previewText.getLayout();if(layout!=null){int line=layout.getLineForOffset(lo);previewText.requestRectangleOnScreen(new android.graphics.Rect(0,layout.getLineTop(line),previewText.getWidth(),layout.getLineBottom(line)),false);}}}}

 // R965: Same preview transport, real callbacks and source offsets as the existing reader.
 private static final WeakHashMap<Activity,java.lang.ref.WeakReference<VoiceReadingPanel>> PANELS965=new WeakHashMap<>();
 private Clip965 lessonClip965;
 static VoiceReadingPanel panel965(Activity a){java.lang.ref.WeakReference<VoiceReadingPanel> r=PANELS965.get(a);return r==null?null:r.get();}
 private void clearClip965(){if(lessonClip965!=null){Clip965 old=lessonClip965;lessonClip965=null;if(previewHighlight!=null&&old.view.getText() instanceof Spannable){((Spannable)old.view.getText()).removeSpan(previewHighlight);previewHighlight=null;}old.running=false;old.paused=false;old.cursor=0;old.label();}}
 static void bindClip965(Activity a,TextView view,String value,Button button,String label,Runnable before,java.util.function.Consumer<String> fallback){
  VoiceReadingPanel p=panel965(a);button.setText("▶ "+label);
  if(p==null){button.setOnClickListener(v->{before.run();fallback.accept(value);});return;}
  p.new Clip965(view,value,button,label,before).bind();
 }
 static void stopLesson965(Activity a){VoiceReadingPanel p=panel965(a);if(p!=null)p.stopPreview();}
 static void stopClip965(Activity a,TextView view){VoiceReadingPanel p=panel965(a);if(p!=null&&p.lessonClip965!=null&&p.lessonClip965.view==view)p.stopPreview();}
 static void chooseClip965(Activity a,String value,Runnable stop){stop.run();VoiceGalleryStudy.choose(a,value,q->VoiceGalleryStudy.open(a,q));}
 private final class Clip965{
  final TextView view;final String value;final Button button;final String initial;final Runnable before;
  int cursor;boolean running,paused,heard;
  Clip965(TextView v,String t,Button b,String label,Runnable pre){view=v;value=t;button=b;initial=label;before=pre;}
  void label(){button.setText(running?(heard?"Ⅱ 일시정지":"음성 준비 중 · 취소"):paused?"▶ 이어 재생":"▶ "+initial);StudyCenter973.style975(a,button,running); }
  void start(int at){if(value.isEmpty()||at<0||at>=value.length())return;before.run();stopPreview();previewText=view;previewSpeechAt(value,at);if(previewId!=null){lessonClip965=this;cursor=at;running=true;paused=false;heard=false;label();}}
  void toggle(){if(lessonClip965==this&&running){previewId=null;running=false;paused=true;speak.stop();label();return;}int at=lessonClip965==this&&paused?cursor:0;start(at);}
  void search(String word){stopPreview();AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle(word).setMessage(lexicon.lookup(word).description()).setPositiveButton("추천 · 범위 선택",(d,w)->VoiceGalleryStudy.choose(a,value,q->VoiceGalleryStudy.open(a,q))).setNegativeButton("닫기",null);if(VoiceGalleryStudy.valid(word))b.setNeutralButton("원어민 검색",(d,w)->VoiceGalleryStudy.open(a,word));b.show();}
  void bind(){SpannableString sp=new SpannableString(value);Matcher m=VoiceReadingUnits.TOKEN.matcher(value);while(m.find()){final int off=m.start();final String word=m.group();sp.setSpan(new ClickableSpan(){public void onClick(View x){if(lessonClip965==Clip965.this&&running)start(off);else search(word);}public void updateDrawState(TextPaint ds){ds.setUnderlineText(false);}},m.start(),m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}view.setTextIsSelectable(false);view.setText(sp,TextView.BufferType.SPANNABLE);view.setMovementMethod(LinkMovementMethod.getInstance());button.setOnClickListener(v->toggle());view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){}public void onViewDetachedFromWindow(View v){if(lessonClip965==Clip965.this)stopPreview();}});label();}
 }
 private void openSaved925(){resetPlayback();stopPreview();new VoiceSaved925(a).open(a,this::openWordbook,this::library,this::previewSpeech,this::stopPreview);}
 private void chooseSpeech921(){if(passageText==null)return;ArrayList<String> sentences=VoiceSpeech921.sentences(VoiceQuality909.flow(passageText.speech.toString()));if(sentences.isEmpty()){notice("학습 문장이 없습니다.");return;}new AlertDialog.Builder(a).setTitle("현재 본문 · 발음 비교할 문장").setItems(sentences.toArray(new String[0]),(d,i)->speech921(sentences.get(i))).setNegativeButton("닫기",null).show();}
 private void practice921(String value,float rate){if(running||paused)resetPlayback();stopPreview();previewValue=value;previewBase=0;previewId="voice921-practice-"+(++playbackSerial);if(!speak.practicePlay(value,previewId,rate)){previewId=null;}}
 private void speech921(String sentence){VoiceSpeech921.Lesson lesson=VoiceSpeech921.lesson(VoiceQuality909.flow(sentence));if(lesson.original.isEmpty())return;resetPlayback();stopPreview();LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(dp(18),dp(8),dp(18),dp(10));ScrollView scroll=new ScrollView(a);scroll.addView(l);l.addView(text("원문 · 정확하게 듣기",13));l.addView(text(lesson.original,21));LinearLayout original=new LinearLayout(a);l.addView(original);original.addView(button("느리게 0.8×",()->practice921(lesson.original,.8f)),new LinearLayout.LayoutParams(0,-2,1));original.addView(button("보통 1×",()->practice921(lesson.original,1f)),new LinearLayout.LayoutParams(0,-2,1));l.addView(text("일상 회화 · 연결 발음 연습",13));l.addView(text(lesson.spoken,21));l.addView(text(lesson.changed()?"비격식 회화 예시 · 원문과 별개로 재생":"같은 문장 · 보통 속도에서 이어지는 소리에 집중",12));LinearLayout natural=new LinearLayout(a);l.addView(natural);natural.addView(button("회화 듣기 1×",()->practice921(lesson.spoken,1f)),new LinearLayout.LayoutParams(0,-2,1));natural.addView(button("빠르게 1.1×",()->practice921(lesson.spoken,1.1f)),new LinearLayout.LayoutParams(0,-2,1));l.addView(text(lesson.note,14));l.addView(VoiceSaved925.button(a,"발음 학습",lesson.original,lesson.original,"회화 연습: "+lesson.spoken+"\n\n"+lesson.note));l.addView(text("원문/저장된 번역은 변경하지 않습니다. 회화 예시는 가능한 표현이지 실제 원어민 음성의 녹음이나 발음 보장은 아닙니다. 신경망 전용 비교에서는 기존 TTS로 바꾸지 않습니다.",12));
  TextView status=text("",13);l.addView(status);ArrayList<String> targets=new ArrayList<>();targets.add(lesson.original);if(lesson.changed())targets.add(lesson.spoken);
  l.addView(button("두 음성 미리 생성",()->speak.preparePractice(targets)));l.addView(button("재생 정지",this::stopPreview));
  AlertDialog d=new AlertDialog.Builder(a).setTitle("미국식 연결 발음 · 비교 학습").setView(scroll).setNegativeButton("닫기",null).create();android.os.Handler handler=new android.os.Handler(android.os.Looper.getMainLooper());Runnable update=new Runnable(){public void run(){if(!d.isShowing())return;status.setText("원문 "+(speak.practiceReady(lesson.original)?"준비 완료":"미준비")+" · 회화 "+(speak.practiceReady(lesson.spoken)?"준비 완료":"미준비")+"\n"+speak.status());handler.postDelayed(this,500);}};d.setOnDismissListener(v->{handler.removeCallbacks(update);stopPreview();});d.show();speak.preparePractice(targets);handler.post(update);
 }
 private void wordPopup(String w,String contextual,Unit u,JSONObject c){
  final String sentence=VoiceQuality909.sentence(c.optString("spoken"),u.en);
  LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(dp(20),dp(4),dp(20),dp(8));
  TextView definition=text(wordDescription(w,contextual),17);l.addView(definition);
  ScrollView content=new ScrollView(a);content.addView(l);AlertDialog dlg=new AlertDialog.Builder(a).setTitle(w).setView(content).setNegativeButton("닫기",null).create();dlg.setOnDismissListener(d->stopPreview());
  final TextView[] sentencePreview={null};LinearLayout audio=new LinearLayout(a);l.addView(audio);audio.addView(button("▶ 단어 듣기",()->previewSpeech(w)),new LinearLayout.LayoutParams(0,-2,1));audio.addView(button("▶ 문장 듣기",()->{previewText=sentencePreview[0];previewSpeech(sentence);}),new LinearLayout.LayoutParams(0,-2,1));
  l.addView(text("현재 문장에서",12));TextView context=interactivePreview(sentence);sentencePreview[0]=context;l.addView(context);TextView translated=text("선택 구절 뜻: "+u.ko,13);translated.setTextColor(VoiceReaderSkin.MUTED);l.addView(translated);
  l.addView(button("원문 · 미국식 회화 발음 비교",()->{dlg.dismiss();speech921(sentence);}));
  l.addView(button("표현·문법 학습",()->{stopPreview();VoiceGalleryStudy.grammar(a,fullRecordingText(),u.ko,recordingPatterns(),recordingLessons957(),recordingGuides969(),this::previewSpeech,this::stopPreview);}));
  l.addView(button("단어장 저장 · 뜻 확인",()->{stopPreview();word(w,contextual,sentence,u.ko);}));
  l.addView(button("이 문장의 단어·표현",()->{stopPreview();choose(c,u.en);}));
  l.addView(button("원어민 표현 · 추천 및 범위 선택",()->{stopPreview();youglish(fullRecordingText());}));
  dlg.show();lexicon.whenReady(()->{if(dlg.isShowing())definition.setText(wordDescription(w,contextual));});
 }
 private void choose(JSONObject c,String en){Map<String,String> m=VoiceReadingUnits.choices(c,en);String[] words=m.keySet().toArray(new String[0]);if(words.length==0){notice("선택할 영어 표현이 없어요.");return;}
  String[] labels=new String[words.length];for(int i=0;i<words.length;i++)labels[i]=(shelf.checked(words[i])?"✓ ":"")+words[i]+" — "+wordDescription(words[i],m.get(words[i])).replace("\n"," · ");
  new AlertDialog.Builder(a).setTitle("이 문장의 단어·표현").setItems(labels,(d,i)->word(words[i],m.get(words[i]),en,matchingTranslation(c,en))).setNegativeButton("닫기",null).show();
 }
 private String matchingTranslation(JSONObject c,String en){try{JSONArray rows=VoiceReadingUnits.rows(c);for(int i=0;i<rows.length();i++){JSONObject row=rows.getJSONObject(i);if(en.equals(row.optString("en")))return row.optString("ko");}}catch(Exception ignored){}return "";}
 private void word(String w,String meaning){word(w,meaning,"","");}
 private void word(String w,String meaning,String en,String translation){try{
  JSONObject old=shelf.get(w);LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(6),dp(20),dp(8));
  CheckBox check=new CheckBox(a);check.setText("모르는 단어 · 내 단어장에 저장");check.setChecked(true);l.addView(check);
  TextView definition=text(wordDescription(w,meaning),16);l.addView(definition);EditText ko=new EditText(a);ko.setHint("뜻 수정 (선택)");String initial=old.optString("ko","");if(initial.isEmpty())initial=wordMeaning(w,meaning);ko.setText(initial);l.addView(ko);
  l.addView(button("▶ 단어 발음 듣기",()->previewSpeech(w)));if(!en.isEmpty()){TextView sentence=interactivePreview(en);l.addView(sentence);if(!translation.isEmpty())l.addView(text("선택 구절 뜻: "+translation,13));l.addView(button("▶ 원문 문장 듣기",()->{previewText=sentence;previewSpeech(en);}));}l.addView(button("원어민 표현 · 추천 및 범위 선택",()->youglish(en.isEmpty()?w:fullRecordingText())));
  AlertDialog wordDialog=new AlertDialog.Builder(a).setTitle(w).setView(l).setPositiveButton("저장",(d,i)->{try{shelf.put(w,ko.getText().toString().trim(),check.isChecked());notice(check.isChecked()?"단어장 저장":"체크 해제");rebuild();}catch(Exception e){notice("단어장 저장 실패");}}).setNegativeButton("취소",null).create();wordDialog.setOnDismissListener(d->stopPreview());wordDialog.show();lexicon.whenReady(()->{if(wordDialog.isShowing()){definition.setText(wordDescription(w,meaning));if(ko.getText().toString().isEmpty())ko.setText(wordMeaning(w,meaning));}});if(wordDialog.getWindow()!=null){wordDialog.getWindow().setGravity(Gravity.BOTTOM);wordDialog.getWindow().setLayout(-1,-2);}
 }catch(Exception e){notice("단어장 열기 실패");}}
 private String fullRecordingText(){StringBuilder out=new StringBuilder();try{for(VoicePassageSource.Part part:activeSources().get(sourceIndex).parts){JSONObject c=currentCards.optJSONObject(part.card);if(c!=null){String en=c.optString("spoken").trim();if(!en.isEmpty()){if(out.length()>0)out.append("\n");out.append(en);}}}}catch(Exception ignored){}return out.toString();}
 private JSONArray recordingLessons957(){JSONArray result=new JSONArray();try{for(VoicePassageSource.Part part:activeSources().get(sourceIndex).parts){JSONObject c=currentCards.optJSONObject(part.card);if(c!=null){JSONArray ls=VoiceLesson957.valid(c);for(int i=0;i<ls.length();i++)result.put(ls.getJSONObject(i));}}}catch(Exception ignored){}return result;}
 private JSONArray recordingGuides969(){JSONArray out=new JSONArray();try{for(VoicePassageSource.Part part:activeSources().get(sourceIndex).parts){JSONObject c=currentCards.optJSONObject(part.card);if(c!=null){JSONArray g=VoiceUnified969.recordingGuides(c);for(int i=0;i<g.length();i++)out.put(g.getJSONObject(i));}}}catch(Exception ignored){}return out;}
 private String recordingPatterns(){LinkedHashSet<String> rows=new LinkedHashSet<>();try{for(VoicePassageSource.Part part:activeSources().get(sourceIndex).parts){JSONObject c=currentCards.optJSONObject(part.card);if(c!=null)for(String line:c.optString("pattern").split("\\r?\\n"))if(!line.trim().isEmpty())rows.add(line.trim());}}catch(Exception ignored){}return String.join("\n",rows);}
 private void youglish(String w){stopPreview();VoiceGalleryStudy.choose(a,w,query->{resetPlayback();VoiceGalleryStudy.open(a,query);});}
 void openWordbook(){resetPlayback();try{ArrayList<JSONObject> list=shelf.list();if(list.isEmpty()){notice("영어 단어나 표현을 눌러 모르는 단어를 체크하세요.");return;}String[] labels=new String[list.size()];for(int i=0;i<list.size();i++){JSONObject o=list.get(i);labels[i]=o.optString("word")+" · "+o.optString("ko");}new AlertDialog.Builder(a).setTitle("나의 단어장 · "+list.size()+"개").setItems(labels,(d,i)->word(list.get(i).optString("word"),list.get(i).optString("ko"))).setPositiveButton("복습 시작",(d,w)->flash(list,0)).setNegativeButton("닫기",null).show();}catch(Exception e){notice("단어장 읽기 실패");}}
 void wordbook(){resetPlayback();try{ArrayList<JSONObject> list=shelf.list();if(list.isEmpty()){notice("영어 단어나 표현을 눌러 모르는 단어를 체크하세요.");return;}flash(list,0);}catch(Exception e){notice("단어장 읽기 실패");}}
 private void flash(ArrayList<JSONObject> list,int pos){if(pos>=list.size()){notice("이번 단어 복습 완료");return;}JSONObject o=list.get(pos);String w=o.optString("word"),ko=o.optString("ko");LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(10),dp(20),dp(10));
  TextView answer=text(ko.isEmpty()?"저장된 뜻 없음 · 뜻을 직접 추가하세요.":ko,17);answer.setVisibility(View.GONE);l.addView(answer);
  l.addView(button("뜻 보기 / 숨기기",()->answer.setVisibility(answer.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));
  l.addView(button("뜻 수정 / 체크 해제",()->word(w,ko)));l.addView(button("YouGlish 검색",()->youglish(w)));l.addView(button("발음 듣기",()->previewSpeech(w)));
  new AlertDialog.Builder(a).setTitle(w+"  ("+(pos+1)+"/"+list.size()+")").setView(l).setPositiveButton("기억함",(d,i)->{reviewWord(w,true);flash(list,pos+1);}).setNegativeButton("아직 모름",(d,i)->{reviewWord(w,false);flash(list,pos+1);}).setNeutralButton("닫기",null).show();
 }
 private void reviewWord(String w,boolean ok){try{shelf.review(w,ok);}catch(Exception e){notice("복습 저장 실패");}}
}
