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
 interface Speak {boolean play(String text,String id);void stop();}
 interface Select {void card(int index);}
 private final Activity a;private final LinearLayout root;private final Speak speak;private final Select select;private final VoiceWordShelf shelf;private final VoiceLexicon lexicon;
 private final HashMap<String,TextView> playing=new HashMap<>();
 private final ArrayList<TextView> translations=new ArrayList<>();
 private final ArrayList<Button> toggles=new ArrayList<>();
 private final HashMap<String,Boolean> revealed=new HashMap<>();
 private final HashMap<TextView,BackgroundColorSpan> highlights=new HashMap<>();
 private long serial;private boolean allVisible;private Button allButton;private VoiceReaderSkin.Symbol playSymbol,translateSymbol;private Runnable modeAction=()->{};private android.content.SharedPreferences options(){return a.getSharedPreferences("myvoice_reader_ui901",0);}void setModeAction(Runnable r){modeAction=r;}
 VoiceReadingPanel(Activity a,LinearLayout root,Speak speak,Select select){this.a=a;this.root=root;this.speak=speak;this.select=select;shelf=new VoiceWordShelf(a);lexicon=new VoiceLexicon(a);}
 private int dp(int x){return (int)(x*a.getResources().getDisplayMetrics().density+.5f);}
 private Button button(String s,Runnable r){Button b=new Button(a);b.setAllCaps(false);b.setText(s);b.setTextSize(13);b.setMinHeight(dp(48));b.setMinimumHeight(dp(48));b.setOnClickListener(v->r.run());return b;}
 private TextView text(String s,int size){TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setPadding(0,dp(3),0,dp(3));return v;}
 private void notice(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
 private ArrayList<VoicePassageSource.Passage> sources=new ArrayList<>();
 private JSONArray currentCards;private int sourceIndex,page,pageCount;private int rememberedScroll;private String rememberedKey="";private int rememberedPage;private boolean firstSources=true;private ScrollView readingScroll;private LinearLayout readerBody;private FrameLayout swipeFrame;private View swipePreview;private String previewId;private boolean currentAll,libraryMode;
 private TextView passageView;private VoicePassageText passageText;private String passageId;private Button playButton;private boolean running,paused;private int cursor,baseOffset;private long playbackSerial;
 private final ArrayList<Unit> shown=new ArrayList<>();
 private static final class Unit{final int card;final String en,ko,key;final boolean paragraph,first;Unit(int c,String e,String k,String id,boolean p,boolean first){card=c;en=e;ko=k;key=id;paragraph=p;this.first=first;}}
 void setSources(ArrayList<VoicePassageSource.Passage> list){remember();resetPlayback();String key=!libraryMode&&sourceIndex<sources.size()?sources.get(sourceIndex).key:"";int oldPage=page;if(firstSources){android.content.SharedPreferences pref=a.getSharedPreferences("myvoice_reader_ui899",0);key=pref.getString("source","");oldPage=pref.getInt("page",0);rememberedKey=key;rememberedPage=oldPage;rememberedScroll=pref.getInt("scroll",0);firstSources=false;}sources=new ArrayList<>();for(VoicePassageSource.Passage item:list)if(!item.parts.isEmpty())sources.add(item);libraryMode=false;sourceIndex=0;page=0;boolean found=false;for(int i=0;i<sources.size();i++)if(sources.get(i).key.equals(key)){sourceIndex=i;page=oldPage;found=true;break;}if(!found){revealed.clear();currentAll=false;}}
 private ArrayList<VoicePassageSource.Passage> activeSources()throws Exception{return libraryMode?VoicePassageSource.library(currentCards):sources;}
 private void remember(){if(!libraryMode&&sourceIndex>=0&&sourceIndex<sources.size()&&readingScroll!=null){rememberedKey=sources.get(sourceIndex).key;rememberedPage=page;rememberedScroll=readingScroll.getScrollY();a.getSharedPreferences("myvoice_reader_ui899",0).edit().putString("source",rememberedKey).putInt("page",page).putInt("scroll",rememberedScroll).apply();}}
 void savePosition(){remember();}
 boolean playbackActive(){return running||paused;}
 private void redraw(){readingScroll=null;rememberedKey="";revealed.clear();currentAll=options().getBoolean("show_ko",false);try{render(currentCards,0,false);}catch(Exception e){notice("본문 읽기 실패");}}
 void move(int delta){try{int n=activeSources().size();if(n==0)return;sourceIndex=Math.max(0,Math.min(n-1,sourceIndex+delta));page=0;redraw();}catch(Exception e){notice("학습자료 이동 실패");}}
 private void movePage(int delta){page=Math.max(0,Math.min(pageCount-1,page+delta));redraw();}
 void library(){if(currentCards==null||currentCards.length()==0){notice("저장된 표현 없음");return;}libraryMode=true;sourceIndex=0;page=0;redraw();}
 private void recordings(){libraryMode=false;sourceIndex=0;page=0;redraw();}
 void openSourcePicker(){sourcePicker();}
 int adjacentCard(int card,int delta){try{ArrayList<VoicePassageSource.Passage> a=activeSources();if(a.isEmpty())return -1;ArrayList<Integer> ids=new ArrayList<>();for(VoicePassageSource.Part p:a.get(sourceIndex).parts)if(!ids.contains(p.card))ids.add(p.card);int i=ids.indexOf(card);if(i<0)return ids.isEmpty()?-1:ids.get(0);int n=i+delta;return n>=0&&n<ids.size()?ids.get(n):-1;}catch(Exception e){return -1;}}
 private void sourcePicker(){try{ArrayList<VoicePassageSource.Passage> active=activeSources();String[] labels=new String[active.size()];for(int i=0;i<labels.length;i++)labels[i]=active.get(i).label;
  new AlertDialog.Builder(a).setTitle(libraryMode?"개별 저장 표현":"녹음별 학습자료").setSingleChoiceItems(labels,sourceIndex,(d,i)->{sourceIndex=i;page=0;d.dismiss();redraw();}).setNegativeButton("닫기",null).show();}catch(Exception e){notice("목록 조회 실패");}}
 void render(JSONArray cards,int index,boolean all)throws Exception{
  remember();resetPlayback();swipeFrame=null;swipePreview=null;currentCards=cards;root.removeAllViews();playing.clear();highlights.clear();serial++;passageView=null;passageText=null;shown.clear();playButton=null;allButton=null;playSymbol=null;translateSymbol=null;
  ArrayList<VoicePassageSource.Passage> active=activeSources();
  if(active.isEmpty()){root.addView(text("저장된 영어 학습자료가 없습니다. 녹음 관리에서 생성 상태를 확인하세요.",16));root.addView(button("저장 표현 개별 복습",this::library));return;}
  sourceIndex=Math.max(0,Math.min(sourceIndex,active.size()-1));VoicePassageSource.Passage source=active.get(sourceIndex);
  LinearLayout titleCard=new LinearLayout(a);titleCard.setOrientation(1);titleCard.setPadding(dp(12),dp(5),dp(12),dp(5));titleCard.setBackground(VoiceReaderSkin.panel(a,VoiceReaderSkin.WHITE,18,true));root.addView(titleCard);
  TextView title=text(source.englishTitle.isEmpty()?source.title:source.englishTitle,20);title.setTextColor(VoiceReaderSkin.INK);title.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));title.setMaxLines(3);titleCard.addView(title);
  TextView subTitle=text(source.englishTitle.isEmpty()?"상황 정보":source.title,12);subTitle.setTextColor(VoiceReaderSkin.MUTED);titleCard.addView(subTitle);
  titleCard.setContentDescription(title.getText()+" · 녹음 정보");titleCard.setOnClickListener(v->new AlertDialog.Builder(a).setTitle(source.title).setMessage((source.englishTitle.isEmpty()?"":source.englishTitle+"\n\n")+source.detail+(libraryMode?"":"\n상황 제목은 발화 기반 추정")+"\n기존 저장 표현은 원문 일치 기준으로 연결됩니다.").setPositiveButton("닫기",null).setNeutralButton("학습자료 목록",(dd,ww)->sourcePicker()).show());
  ArrayList<ArrayList<Unit>> pages=pagesFor(source,cards);pageCount=pages.size();if(pages.isEmpty()){shown.clear();TextView empty=text("아직 영어 학습자료가 저장되지 않았어요.",17);empty.setGravity(Gravity.CENTER);readingScroll=createSwipeScroll();readingScroll.setFillViewport(true);readerBody=new LinearLayout(a);readerBody.setGravity(Gravity.CENTER);readerBody.addView(empty,new LinearLayout.LayoutParams(-1,-2));readingScroll.addView(readerBody);swipeFrame=new FrameLayout(a);swipeFrame.setClipChildren(true);swipeFrame.addView(readingScroll,new FrameLayout.LayoutParams(-1,-1));root.addView(swipeFrame,new LinearLayout.LayoutParams(-1,0,1));buildDock(active.size(),false);return;}
  page=Math.min(page,pages.size()-1);shown.clear();shown.addAll(pages.get(page));boolean contains=false;for(Unit u:shown)if(u.card==index)contains=true;if(!contains)select.card(shown.get(0).card);
  LinearLayout readingArea=new LinearLayout(a);readingArea.setOrientation(LinearLayout.HORIZONTAL);LinearLayout.LayoutParams readingParams=new LinearLayout.LayoutParams(-1,0,1);readingParams.setMargins(0,dp(6),0,dp(6));root.addView(readingArea,readingParams);readingArea.setBackground(VoiceReaderSkin.panel(a,VoiceReaderSkin.WHITE,18,true));readingArea.setClipToOutline(true);
  if(a.getResources().getConfiguration().screenWidthDp>=720&&!libraryMode){ListView list=new ListView(a);String[] labels=new String[active.size()];for(int i=0;i<labels.length;i++)labels[i]=active.get(i).label;list.setAdapter(new ArrayAdapter<String>(a,android.R.layout.simple_list_item_single_choice,labels));list.setChoiceMode(ListView.CHOICE_MODE_SINGLE);list.setItemChecked(sourceIndex,true);list.setSelection(sourceIndex);list.setOnItemClickListener((parent,view,pos,id)->{sourceIndex=pos;page=0;redraw();});readingArea.addView(list,new LinearLayout.LayoutParams(dp(240),-1));}
  readingScroll=createSwipeScroll();readingScroll.setFillViewport(true);swipeFrame=new FrameLayout(a);swipeFrame.setClipChildren(true);readingArea.addView(swipeFrame,new LinearLayout.LayoutParams(0,-1,1));swipeFrame.addView(readingScroll,new FrameLayout.LayoutParams(-1,-1));readerBody=new LinearLayout(a);readerBody.setOrientation(1);readerBody.setPadding(dp(12),dp(8),dp(12),dp(12));readingScroll.addView(readerBody);
  passageView=text("",options().getInt("english_sp",22));passageView.setTextColor(VoiceReaderSkin.INK);passageView.setLineSpacing(dp(3),1.18f);passageView.setTextIsSelectable(false);passageView.setMovementMethod(LinkMovementMethod.getInstance());passageView.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);passageView.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);readerBody.addView(passageView);
  currentAll=options().getBoolean("show_ko",false);rebuild();if(!libraryMode&&source.key.equals(rememberedKey)&&page==rememberedPage){int pos=rememberedScroll;readingScroll.post(()->{if(readingScroll!=null)readingScroll.scrollTo(0,pos);});}
  buildDock(active.size(),true);
 }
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
   if(pages.isEmpty())return null;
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
   TextView tv=text("",enSp);tv.setTextColor(VoiceReaderSkin.INK);tv.setLineSpacing(dp(3),1.18f);tv.setBreakStrategy(android.text.Layout.BREAK_STRATEGY_SIMPLE);tv.setHyphenationFrequency(android.text.Layout.HYPHENATION_FREQUENCY_NONE);tv.setText(rich);body.addView(tv);
   return sv;
  }catch(Exception e){return null;}
 }
 private ScrollView createSwipeScroll(){
  return new ScrollView(a){
   float x,y;int axis,previewDir;boolean locked;VelocityTracker velocity;int[] target;android.animation.ValueAnimator settling;
   private void recycleVelocity(){if(velocity!=null){velocity.recycle();velocity=null;}}
   private void clearPreview(){if(swipeFrame!=null&&swipePreview!=null)swipeFrame.removeView(swipePreview);swipePreview=null;previewDir=0;target=null;}
   private void drawOffset(float offset){if(readerBody!=null)readerBody.setTranslationX(offset);if(swipePreview!=null)swipePreview.setTranslationX(offset+previewDir*getWidth());}
   private void showNeighbor(int dir){if(dir==previewDir)return;clearPreview();previewDir=dir;try{target=adjacent(dir);}catch(Exception ignored){}if(target==null)return;swipePreview=neighbor(target);if(swipePreview!=null&&swipeFrame!=null){swipePreview.setTranslationX(dir*getWidth());swipeFrame.addView(swipePreview,new FrameLayout.LayoutParams(-1,-1));}else target=null;}
   @Override public boolean dispatchTouchEvent(MotionEvent e){
    int action=e.getActionMasked();if(locked)return true;
    if(action==MotionEvent.ACTION_DOWN){x=e.getX();y=e.getY();axis=0;recycleVelocity();velocity=VelocityTracker.obtain();velocity.addMovement(e);super.dispatchTouchEvent(e);return true;}
    if(velocity!=null)velocity.addMovement(e);
    float dx=e.getX()-x,dy=e.getY()-y;
    if(action==MotionEvent.ACTION_POINTER_DOWN&&axis==0)axis=2;
    if(action==MotionEvent.ACTION_MOVE&&axis==0&&options().getInt("swipe",1)>0){
     if(VoiceReaderGesture.direction(dx,dy,dp(12))!=0){axis=1;MotionEvent cancel=MotionEvent.obtain(e);cancel.setAction(MotionEvent.ACTION_CANCEL);super.dispatchTouchEvent(cancel);cancel.recycle();getParent().requestDisallowInterceptTouchEvent(true);}
     else if(Math.abs(dy)>dp(12)&&Math.abs(dy)>=Math.abs(dx))axis=2;
    }
    if(axis==1){
     if(action==MotionEvent.ACTION_MOVE){showNeighbor(dx<0?1:-1);drawOffset(target==null?dx*.18f:Math.max(-getWidth(),Math.min(getWidth(),dx)));return true;}
     if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
      float v=0;if(velocity!=null){velocity.computeCurrentVelocity(1000);v=velocity.getXVelocity();}recycleVelocity();
      int width=getWidth();boolean inertial=options().getBoolean("inertia",true);
      boolean accept=action==MotionEvent.ACTION_UP&&target!=null&&VoiceReaderGesture.commit(dx,dy,v,width,dp(1),inertial);
      final ScrollView gestureOwner=this;final int[] dest=accept?target.clone():null;final LinearLayout body=readerBody;final FrameLayout frame=swipeFrame;final View preview=swipePreview;final int dir=previewDir;
      axis=0;if(body==null||width<=0){clearPreview();return true;}
      float from=body.getTranslationX(),to=accept?-dir*width:0;
      locked=true;settling=android.animation.ValueAnimator.ofFloat(from,to);settling.setDuration(VoiceReaderGesture.duration(from,to,v,width,inertial));settling.setInterpolator(new android.view.animation.DecelerateInterpolator(1.6f));
      settling.addUpdateListener(anim->{if(readingScroll==this&&swipeFrame==frame)drawOffset((Float)anim.getAnimatedValue());});
      settling.addListener(new android.animation.AnimatorListenerAdapter(){boolean cancelled;@Override public void onAnimationCancel(android.animation.Animator a){cancelled=true;}@Override public void onAnimationEnd(android.animation.Animator a){locked=false;if(readingScroll!=gestureOwner||swipeFrame!=frame||cancelled)return;if(dest!=null){sourceIndex=dest[0];page=dest[1];redraw();}else{body.setTranslationX(0);clearPreview();}}});
      settling.start();return true;
     }
     return true;
    }
    boolean handled=super.dispatchTouchEvent(e);if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL)recycleVelocity();return handled||action==MotionEvent.ACTION_MOVE||action==MotionEvent.ACTION_UP;
   }
   @Override protected void onDetachedFromWindow(){recycleVelocity();if(settling!=null)settling.cancel();super.onDetachedFromWindow();}
  };
 }
 private void buildDock(int n,boolean ready){
  LinearLayout dock=new LinearLayout(a);dock.setOrientation(1);dock.setPadding(dp(4),dp(3),dp(4),dp(3));dock.setBackground(VoiceReaderSkin.panel(a,VoiceReaderSkin.WHITE,20,true));root.addView(dock);
  TextView position=text((sourceIndex+1)+" / "+n+(pageCount>1?"   ·   "+(page+1)+" / "+pageCount+" 페이지":""),12);position.setTextColor(VoiceReaderSkin.MUTED);position.setGravity(Gravity.CENTER);position.setOnClickListener(v->sourcePicker());dock.addView(position);
  LinearLayout bar=new LinearLayout(a);dock.addView(bar);
  boolean arrows=options().getInt("swipe",1)==0||options().getBoolean("arrows",false);if(arrows){VoiceReaderSkin.Symbol prev=VoiceReaderSkin.symbol(a,bar,"prev",libraryMode?"이전 표현":"이전 녹음",()->move(-1));prev.setEnabled(sourceIndex>0);}
  playSymbol=VoiceReaderSkin.symbol(a,bar,"play","영어 재생",this::togglePlayback);playSymbol.setEnabled(ready);
  translateSymbol=VoiceReaderSkin.symbol(a,bar,"translate","한글 전체 보기",()->all(!currentAll));translateSymbol.setEnabled(ready);translateSymbol.symbol("translate",currentAll?"한글 전체 숨기기":"한글 전체 보기",currentAll);
  VoiceReaderSkin.symbol(a,bar,"list","녹음별 학습자료 목록",this::sourcePicker);
  if(arrows){VoiceReaderSkin.Symbol next=VoiceReaderSkin.symbol(a,bar,"next",libraryMode?"다음 표현":"다음 녹음",()->move(1));next.setEnabled(sourceIndex+1<n);}
  VoiceReaderSkin.symbol(a,bar,"more","학습 도구",this::readerTools);
  if(pageCount>1&&(arrows||options().getInt("swipe",1)!=2)){VoiceReaderSkin.separator(a,dock);LinearLayout pages=new LinearLayout(a);dock.addView(pages);VoiceReaderSkin.Symbol b=VoiceReaderSkin.symbol(a,pages,"prev","이전 페이지",()->movePage(-1));b.setEnabled(page>0);TextView t=text("본문 페이지",12);t.setGravity(Gravity.CENTER);pages.addView(t,new LinearLayout.LayoutParams(0,dp(48),2));VoiceReaderSkin.Symbol f=VoiceReaderSkin.symbol(a,pages,"next","다음 페이지",()->movePage(1));f.setEnabled(page+1<pageCount);}
 }
 private void readerTools(){String[] labels={"학습 방식 · 읽기/표현/회상","부분 뜻 보기","내 단어장","저장 표현 개별 복습","녹음별 학습으로 돌아가기","읽기 화면 설정","현재 본문 표현·문법","원어민 표현 · 추천 및 범위 선택"};new AlertDialog.Builder(a).setTitle("학습 도구").setItems(labels,(d,i)->{switch(i){case 0:modeAction.run();break;case 1:if(!shown.isEmpty())pickMeaning();break;case 2:openWordbook();break;case 3:library();break;case 4:recordings();break;case 5:readerOptions();break;case 6:if(passageText!=null)VoiceGalleryStudy.grammar(a,passageText.speech.toString(),"",this::previewSpeech,this::stopPreview);break;case 7:if(passageText!=null)youglish(passageText.speech.toString());break;}}).show();}
 void readerOptions(){
  String[] labels={"스와이프 이동 방식","영어 글자 크기","한글 글자 크기","한글 기본 표시","관성 스와이프 "+(options().getBoolean("inertia",true)?"ON":"OFF"),"하단 좌우 버튼 "+(options().getBoolean("arrows",false)?"ON":"OFF")};new AlertDialog.Builder(a).setTitle("읽기 화면 설정").setItems(labels,(d,i)->{if(i==4||i==5){String key=i==4?"inertia":"arrows";options().edit().putBoolean(key,!options().getBoolean(key,i==4)).apply();redraw();return;}if(i==0){String[] modes={"끄기 · 하단 버튼만","좌우 스와이프 · 녹음 이동","좌우 스와이프 · 페이지 우선, 끝에서 녹음 이동"};new AlertDialog.Builder(a).setTitle(labels[i]).setSingleChoiceItems(modes,options().getInt("swipe",1),(dd,w)->{options().edit().putInt("swipe",w).apply();dd.dismiss();redraw();}).setNegativeButton("닫기",null).show();}else if(i==3){all(!options().getBoolean("show_ko",false));}else{boolean english=i==1;String key=english?"english_sp":"korean_sp";int[] sizes=english?new int[]{20,22,24,26,28}:new int[]{11,12,13,15,17};String[] sizesText=new String[sizes.length];int checked=-1;for(int j=0;j<sizes.length;j++){sizesText[j]=sizes[j]+" sp";if(sizes[j]==options().getInt(key,english?22:12))checked=j;}new AlertDialog.Builder(a).setTitle(labels[i]).setSingleChoiceItems(sizesText,checked,(dd,w)->{options().edit().putInt(key,sizes[w]).apply();dd.dismiss();if(passageView!=null){passageView.setTextSize(options().getInt("english_sp",22));rebuild();}}).setNegativeButton("닫기",null).show();}}).setNegativeButton("닫기",null).show();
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
 void resetPlayback(){if(running||paused||previewId!=null){running=false;paused=false;passageId=null;previewId=null;speak.stop();}cursor=0;baseOffset=0;clearHighlights();labelPlayback();}
 private void togglePlayback(){if(running){running=false;paused=true;passageId=null;speak.stop();labelPlayback();return;}startAt(paused?cursor:0);}
 private void startAt(int offset){previewId=null;if(passageText==null||offset<0||offset>=passageText.speech.length())return;running=false;passageId=null;speak.stop();cursor=baseOffset=offset;passageId="voice891-"+(++playbackSerial);running=true;paused=false;
  if(!speak.play(passageText.speech.substring(offset),passageId)){running=false;paused=false;passageId=null;notice("영어 음성 재생 불가");}labelPlayback();}
 private void highlight(int start,int end){if(passageText==null||passageView==null||!(passageView.getText() instanceof Spannable))return;int[] range=passageText.range(start,end);if(range==null)return;clearHighlights();Spannable s=(Spannable)passageView.getText();if(range[1]<=s.length()){BackgroundColorSpan bg=new BackgroundColorSpan(0xffe4b83b);s.setSpan(bg,range[0],range[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);highlights.put(passageView,bg);if(running&&readingScroll!=null&&passageView.getLayout()!=null){int line=passageView.getLayout().getLineForOffset(range[0]);int y=passageView.getTop()+passageView.getLayout().getLineTop(line);if(y<readingScroll.getScrollY()||y>readingScroll.getScrollY()+readingScroll.getHeight()-dp(64))readingScroll.smoothScrollTo(0,Math.max(0,y-dp(24)));}}}
 void toggleAll(){all(!currentAll);}
 void all(boolean on){currentAll=on;options().edit().putBoolean("show_ko",on).apply();revealed.clear();if(allButton!=null)allButton.setText(on?"한글 전체 숨기기":"한글 전체 보기");if(translateSymbol!=null)translateSymbol.symbol("translate",on?"한글 전체 숨기기":"한글 전체 보기",on);rebuild();}
 void range(String id,int start,int end){a.runOnUiThread(()->{if(!running||!id.equals(passageId))return;cursor=baseOffset+start;highlight(cursor,baseOffset+end);});}
 private void clearHighlights(){for(Map.Entry<TextView,BackgroundColorSpan> e:highlights.entrySet())if(e.getKey().getText() instanceof Spannable)((Spannable)e.getKey().getText()).removeSpan(e.getValue());highlights.clear();}
 void done(String id){a.runOnUiThread(()->{if(id.equals(previewId)){previewId=null;return;}if(id.equals(passageId)){running=false;paused=false;cursor=0;passageId=null;clearHighlights();labelPlayback();}});}
 void error(String id){a.runOnUiThread(()->{if(id.equals(previewId)){previewId=null;notice("발음 재생 오류");return;}if(id.equals(passageId)){running=false;paused=true;passageId=null;labelPlayback();notice("음성 재생 오류 · 이어 재생 가능");}});}
 private String wordMeaning(String w,String contextual){VoiceLexicon.Entry entry=lexicon.lookup(w);return !contextual.trim().isEmpty()?contextual:entry.meaning;}
 private String wordDescription(String w,String contextual){VoiceLexicon.Entry entry=lexicon.lookup(w);String s=entry.description();return contextual.trim().isEmpty()?s:"이 문장 표현: "+contextual+"\n"+s;}
 private void previewSpeech(String value){if(value==null||value.trim().isEmpty())return;if(running){running=false;paused=true;passageId=null;labelPlayback();}speak.stop();previewId="voice905-preview-"+(++playbackSerial);if(!speak.play(value,previewId)){previewId=null;notice("영어 음성 재생 불가");}}
 private void stopPreview(){if(previewId!=null){previewId=null;speak.stop();}}
 private void wordPopup(String w,String contextual,Unit u,JSONObject c){
  LinearLayout l=new LinearLayout(a);l.setOrientation(1);l.setPadding(dp(20),dp(4),dp(20),dp(8));
  TextView definition=text(wordDescription(w,contextual),17);l.addView(definition);
  ScrollView content=new ScrollView(a);content.addView(l);AlertDialog dlg=new AlertDialog.Builder(a).setTitle(w).setView(content).setNegativeButton("닫기",null).create();dlg.setOnDismissListener(d->stopPreview());
  LinearLayout audio=new LinearLayout(a);l.addView(audio);audio.addView(button("▶ 단어 듣기",()->previewSpeech(w)),new LinearLayout.LayoutParams(0,-2,1));audio.addView(button("▶ 문장 듣기",()->previewSpeech(u.en)),new LinearLayout.LayoutParams(0,-2,1));
  l.addView(text("현재 문장에서",12));TextView context=text(u.en,17);l.addView(context);TextView translated=text(u.ko,13);translated.setTextColor(VoiceReaderSkin.MUTED);l.addView(translated);
  l.addView(button("표현·문법 학습",()->{dlg.dismiss();VoiceGalleryStudy.grammar(a,u.en,u.ko,this::previewSpeech,this::stopPreview);}));
  l.addView(button("단어장 저장 · 뜻 확인",()->{dlg.dismiss();word(w,contextual,u.en,u.ko);}));
  l.addView(button(isRevealed(u)?"문장 번역 숨기기":"문장 번역 보기",()->{dlg.dismiss();toggle(u);}));
  l.addView(button("이 문장의 단어·표현",()->{dlg.dismiss();choose(c,u.en);}));
  l.addView(button("원어민 표현 · 추천 및 범위 선택",()->{dlg.dismiss();youglish(u.en);}));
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
  l.addView(button("▶ 단어 발음 듣기",()->previewSpeech(w)));if(!en.isEmpty()){l.addView(text(en,16));if(!translation.isEmpty())l.addView(text(translation,13));l.addView(button("▶ 원문 문장 듣기",()->previewSpeech(en)));}l.addView(button("원어민 표현 · 추천 및 범위 선택",()->youglish(en.isEmpty()?w:en)));
  AlertDialog wordDialog=new AlertDialog.Builder(a).setTitle(w).setView(l).setPositiveButton("저장",(d,i)->{try{shelf.put(w,ko.getText().toString().trim(),check.isChecked());notice(check.isChecked()?"단어장 저장":"체크 해제");rebuild();}catch(Exception e){notice("단어장 저장 실패");}}).setNegativeButton("취소",null).create();wordDialog.setOnDismissListener(d->stopPreview());wordDialog.show();lexicon.whenReady(()->{if(wordDialog.isShowing()){definition.setText(wordDescription(w,meaning));if(ko.getText().toString().isEmpty())ko.setText(wordMeaning(w,meaning));}});if(wordDialog.getWindow()!=null){wordDialog.getWindow().setGravity(Gravity.BOTTOM);wordDialog.getWindow().setLayout(-1,-2);}
 }catch(Exception e){notice("단어장 열기 실패");}}
 private void youglish(String w){stopPreview();VoiceGalleryStudy.choose(a,w,query->{resetPlayback();VoiceGalleryStudy.open(a,query);});}
 void openWordbook(){resetPlayback();try{ArrayList<JSONObject> list=shelf.list();if(list.isEmpty()){notice("영어 단어나 표현을 눌러 모르는 단어를 체크하세요.");return;}String[] labels=new String[list.size()];for(int i=0;i<list.size();i++){JSONObject o=list.get(i);labels[i]=o.optString("word")+" · "+o.optString("ko");}new AlertDialog.Builder(a).setTitle("나의 단어장 · "+list.size()+"개").setItems(labels,(d,i)->word(list.get(i).optString("word"),list.get(i).optString("ko"))).setPositiveButton("복습 시작",(d,w)->flash(list,0)).setNegativeButton("닫기",null).show();}catch(Exception e){notice("단어장 읽기 실패");}}
 void wordbook(){resetPlayback();try{ArrayList<JSONObject> list=shelf.list();if(list.isEmpty()){notice("영어 단어나 표현을 눌러 모르는 단어를 체크하세요.");return;}flash(list,0);}catch(Exception e){notice("단어장 읽기 실패");}}
 private void flash(ArrayList<JSONObject> list,int pos){if(pos>=list.size()){notice("이번 단어 복습 완료");return;}JSONObject o=list.get(pos);String w=o.optString("word"),ko=o.optString("ko");LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(10),dp(20),dp(10));
  TextView answer=text(ko.isEmpty()?"저장된 뜻 없음 · 뜻을 직접 추가하세요.":ko,17);answer.setVisibility(View.GONE);l.addView(answer);
  l.addView(button("뜻 보기 / 숨기기",()->answer.setVisibility(answer.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));
  l.addView(button("뜻 수정 / 체크 해제",()->word(w,ko)));l.addView(button("YouGlish 검색",()->youglish(w)));l.addView(button("발음 듣기",()->speak.play(w,"word883")));
  new AlertDialog.Builder(a).setTitle(w+"  ("+(pos+1)+"/"+list.size()+")").setView(l).setPositiveButton("기억함",(d,i)->{reviewWord(w,true);flash(list,pos+1);}).setNegativeButton("아직 모름",(d,i)->{reviewWord(w,false);flash(list,pos+1);}).setNeutralButton("닫기",null).show();
 }
 private void reviewWord(String w,boolean ok){try{shelf.review(w,ok);}catch(Exception e){notice("복습 저장 실패");}}
}
