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
 private final Activity a;private final LinearLayout root;private final Speak speak;private final Select select;private final VoiceWordShelf shelf;
 private final HashMap<String,TextView> playing=new HashMap<>();
 private final ArrayList<TextView> translations=new ArrayList<>();
 private final ArrayList<Button> toggles=new ArrayList<>();
 private final HashMap<String,Boolean> revealed=new HashMap<>();
 private final HashMap<TextView,BackgroundColorSpan> highlights=new HashMap<>();
 private long serial;private boolean allVisible;private Button allButton;
 VoiceReadingPanel(Activity a,LinearLayout root,Speak speak,Select select){this.a=a;this.root=root;this.speak=speak;this.select=select;shelf=new VoiceWordShelf(a);}
 private int dp(int x){return (int)(x*a.getResources().getDisplayMetrics().density+.5f);}
 private Button button(String s,Runnable r){Button b=new Button(a);b.setAllCaps(false);b.setText(s);b.setTextSize(13);b.setOnClickListener(v->r.run());return b;}
 private TextView text(String s,int size){TextView v=new TextView(a);v.setText(s);v.setTextSize(size);v.setPadding(0,dp(3),0,dp(3));return v;}
 private void notice(String s){Toast.makeText(a,s,Toast.LENGTH_SHORT).show();}
 private ArrayList<VoicePassageSource.Passage> sources=new ArrayList<>();
 private JSONArray currentCards;private int sourceIndex,page;private boolean currentAll;
 private TextView passageView;private VoicePassageText passageText;private String passageId;private Button playButton;private boolean running,paused;private int cursor,baseOffset;private long playbackSerial;
 private final ArrayList<Unit> shown=new ArrayList<>();
 private static final class Unit{final int card;final String en,ko,key;final boolean paragraph,first;Unit(int c,String e,String k,String id,boolean p,boolean first){card=c;en=e;ko=k;key=id;paragraph=p;this.first=first;}}
 void setSources(ArrayList<VoicePassageSource.Passage> list){resetPlayback();sources=list;sourceIndex=0;page=0;revealed.clear();currentAll=false;}
 void move(int delta){if(sources.isEmpty())return;page=Math.max(0,page+delta);revealed.clear();currentAll=false;try{render(currentCards,0,false);}catch(Exception e){notice("본문 읽기 실패");}}
 private void sourcePicker(){String[] labels=new String[sources.size()];for(int i=0;i<labels.length;i++)labels[i]=sources.get(i).label;
  new AlertDialog.Builder(a).setTitle("녹음별 생활영어").setSingleChoiceItems(labels,sourceIndex,(d,i)->{sourceIndex=i;page=0;revealed.clear();currentAll=false;d.dismiss();try{render(currentCards,0,false);}catch(Exception e){notice("본문 읽기 실패");}}).setNegativeButton("닫기",null).show();}
 void render(JSONArray cards,int index,boolean all)throws Exception{
  resetPlayback();currentCards=cards;root.removeAllViews();playing.clear();highlights.clear();serial++;
  if(sources.isEmpty()){ArrayList<VoicePassageSource.Part> p=new ArrayList<>();for(int i=0;i<cards.length();i++)p.add(new VoicePassageSource.Part(i,true));sources.add(new VoicePassageSource.Passage("전체 저장 표현 · 녹음 연결 미확인",p));}
  sourceIndex=Math.min(sourceIndex,sources.size()-1);VoicePassageSource.Passage source=sources.get(sourceIndex);
  ArrayList<ArrayList<Unit>> pages=new ArrayList<>();ArrayList<Unit> batch=new ArrayList<>();int size=0,sequence=0;
  for(VoicePassageSource.Part part:source.parts){if(part.card<0||part.card>=cards.length())continue;JSONObject c=cards.getJSONObject(part.card);JSONArray units=VoiceReadingUnits.rows(c);
   for(int i=0;i<units.length();i++){JSONObject u=units.getJSONObject(i);String en=u.getString("en"),ko=u.getString("ko");if(en.isEmpty())continue;
    if(!batch.isEmpty()&&size+en.length()>1800){pages.add(batch);batch=new ArrayList<>();size=0;}
    batch.add(new Unit(part.card,en,ko,sourceIndex+":"+sequence++,i==0&&part.gap,i==0));size+=en.length()+1;
   }
  }
  if(!batch.isEmpty())pages.add(batch);if(pages.isEmpty()){root.addView(text("표시할 영어 표현 없음",16));return;}
  page=Math.min(page,pages.size()-1);shown.clear();shown.addAll(pages.get(page));boolean contains=false;for(Unit u:shown)if(u.card==index)contains=true;if(!contains)select.card(shown.get(0).card);
  LinearLayout header=new LinearLayout(a);header.setOrientation(LinearLayout.HORIZONTAL);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header);
  header.addView(text("내 생활영어 · "+(page+1)+"/"+pages.size(),16),new LinearLayout.LayoutParams(0,-2,1));
  allButton=button(currentAll?"한글 전체 숨기기":"한글 전체 보기",()->all(!currentAll));header.addView(allButton);
  root.addView(button(source.label,this::sourcePicker));
  root.addView(text(sourceIndex==sources.size()-1?"별도 저장된 표현 · 서로 다른 녹음을 하나의 이야기로 합치지 않음":"녹음 순서대로 일치하는 저장 표현 · 미생성/미확인 발화 제외 · 생성 출처는 미확인",12));
  LinearLayout bar=new LinearLayout(a);root.addView(bar);
  playButton=button("▶ 재생",this::togglePlayback);bar.addView(playButton,new LinearLayout.LayoutParams(0,-2,1));
  bar.addView(button("부분 뜻 보기",this::pickMeaning),new LinearLayout.LayoutParams(0,-2,1));
  bar.addView(button("단어장",this::wordbook),new LinearLayout.LayoutParams(0,-2,1));
  passageView=text("",20);passageView.setLineSpacing(dp(2),1.08f);passageView.setTextIsSelectable(false);passageView.setMovementMethod(LinkMovementMethod.getInstance());root.addView(passageView);
  root.addView(text("재생 중 영어 단어를 누르면 해당 위치부터 듣습니다. 정지 상태에서는 단어 학습 메뉴가 열립니다.",12));
  rebuild();
  LinearLayout nav=new LinearLayout(a);root.addView(nav);
  Button prev=button("이전 본문",()->move(-1)),next=button("다음 본문",()->move(1));prev.setEnabled(page>0);next.setEnabled(page+1<pages.size());nav.addView(prev,new LinearLayout.LayoutParams(0,-2,1));nav.addView(next,new LinearLayout.LayoutParams(0,-2,1));
 }
 private void pickMeaning(){String[] labels=new String[shown.size()];for(int i=0;i<labels.length;i++){Unit u=shown.get(i);labels[i]=(isRevealed(u)?"✓ ":"")+u.en;}
  new AlertDialog.Builder(a).setTitle("뜻을 펼칠 부분").setItems(labels,(d,i)->toggle(shown.get(i))).setNegativeButton("닫기",null).show();}
 private boolean isRevealed(Unit u){return revealed.containsKey(u.key)?Boolean.TRUE.equals(revealed.get(u.key)):currentAll;}
 private void toggle(Unit u){revealed.put(u.key,!isRevealed(u));rebuild();}
 private void rebuild(){if(passageView==null||currentCards==null)return;VoicePassageText p=new VoicePassageText();ArrayList<int[]> bounds=new ArrayList<>();ArrayList<int[]> koBounds=new ArrayList<>();
  for(int i=0;i<shown.size();){int j=i+1;while(j<shown.size()&&!shown.get(j).first)j++;
   StringBuilder en=new StringBuilder(),ko=new StringBuilder();ArrayList<Integer> local=new ArrayList<>();
   for(int k=i;k<j;k++){Unit u=shown.get(k);if(en.length()>0)en.append(' ');local.add(en.length());en.append(u.en);if(isRevealed(u)){if(ko.length()>0)ko.append(' ');ko.append(u.ko);}}
   int start=p.add(en.toString(),ko.toString(),ko.length()>0,shown.get(i).paragraph);
   for(int k=i;k<j;k++){int off=start+local.get(k-i);bounds.add(new int[]{off,off+shown.get(k).en.length()});}
   if(ko.length()>0)koBounds.add(new int[]{start+en.length()+1,p.display.length()});i=j;
  }
  SpannableStringBuilder rich=new SpannableStringBuilder(p.display.toString());
  for(int[] k:koBounds){rich.setSpan(new RelativeSizeSpan(.76f),k[0],k[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);rich.setSpan(new ForegroundColorSpan(0xff638575),k[0],k[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
  for(int i=0;i<shown.size();i++){Unit u=shown.get(i);int[] b=bounds.get(i);JSONObject c=currentCards.optJSONObject(u.card);if(c==null)continue;Map<String,String> meanings=VoiceReadingUnits.choices(c,u.en);
   Matcher m=VoiceReadingUnits.TOKEN.matcher(u.en);while(m.find()){String w=m.group(),meaning=meanings.getOrDefault(w.toLowerCase(Locale.ROOT),"");int offset=p.speechOffset(b[0]+m.start());rich.setSpan(new ClickableSpan(){
    public void onClick(View v){select.card(u.card);if(running&&offset>=0){startAt(offset);return;}new AlertDialog.Builder(a).setTitle(w).setItems(new String[]{isRevealed(u)?"이 부분 뜻 숨기기":"이 부분 뜻 보기","단어 체크·암기","이 부분 단어·표현","YouGlish 검색"},(d,k)->{if(k==0)toggle(u);else if(k==1)word(w,meaning);else if(k==2)choose(c,u.en);else youglish(w);}).show();}
    public void updateDrawState(TextPaint tp){tp.setUnderlineText(shelf.checked(w));}
   },b[0]+m.start(),b[0]+m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
  }
  clearHighlights();passageView.setText(rich,TextView.BufferType.SPANNABLE);passageText=p;
  if(running||paused)highlight(cursor,Math.min(cursor+1,p.speech.length()));
 }
 private void labelPlayback(){if(playButton!=null)playButton.setText(running?"Ⅱ 일시정지":paused?"▶ 이어 재생":"▶ 재생");}
 void resetPlayback(){if(running||paused){running=false;paused=false;passageId=null;speak.stop();}cursor=0;baseOffset=0;clearHighlights();labelPlayback();}
 private void togglePlayback(){if(running){running=false;paused=true;passageId=null;speak.stop();labelPlayback();return;}startAt(paused?cursor:0);}
 private void startAt(int offset){if(passageText==null||offset<0||offset>=passageText.speech.length())return;running=false;passageId=null;speak.stop();cursor=baseOffset=offset;passageId="voice891-"+(++playbackSerial);running=true;paused=false;
  if(!speak.play(passageText.speech.substring(offset),passageId)){running=false;paused=false;passageId=null;notice("영어 음성 재생 불가");}labelPlayback();}
 private void highlight(int start,int end){if(passageText==null||passageView==null||!(passageView.getText() instanceof Spannable))return;int[] range=passageText.range(start,end);if(range==null)return;clearHighlights();Spannable s=(Spannable)passageView.getText();if(range[1]<=s.length()){BackgroundColorSpan bg=new BackgroundColorSpan(0xffe4b83b);s.setSpan(bg,range[0],range[1],Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);highlights.put(passageView,bg);}}
 void toggleAll(){all(!currentAll);}
 void all(boolean on){currentAll=on;revealed.clear();if(allButton!=null)allButton.setText(on?"한글 전체 숨기기":"한글 전체 보기");rebuild();}
 void range(String id,int start,int end){a.runOnUiThread(()->{if(!running||!id.equals(passageId))return;cursor=baseOffset+start;highlight(cursor,baseOffset+end);});}
 private void clearHighlights(){for(Map.Entry<TextView,BackgroundColorSpan> e:highlights.entrySet())if(e.getKey().getText() instanceof Spannable)((Spannable)e.getKey().getText()).removeSpan(e.getValue());highlights.clear();}
 void done(String id){a.runOnUiThread(()->{if(id.equals(passageId)){running=false;paused=false;cursor=0;passageId=null;clearHighlights();labelPlayback();}});}
 void error(String id){a.runOnUiThread(()->{if(id.equals(passageId)){running=false;paused=true;passageId=null;labelPlayback();notice("음성 재생 오류 · 이어 재생 가능");}});}
 private void choose(JSONObject c,String en){Map<String,String> m=VoiceReadingUnits.choices(c,en);String[] words=m.keySet().toArray(new String[0]);if(words.length==0){notice("선택할 영어 표현이 없어요.");return;}
  String[] labels=new String[words.length];for(int i=0;i<words.length;i++)labels[i]=(shelf.checked(words[i])?"✓ ":"")+words[i]+(m.get(words[i]).isEmpty()?"":" — "+m.get(words[i]));
  new AlertDialog.Builder(a).setTitle("이 문장의 단어·표현").setItems(labels,(d,i)->word(words[i],m.get(words[i]))).setNegativeButton("닫기",null).show();
 }
 private void word(String w,String meaning){try{
  JSONObject old=shelf.get(w);LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(6),dp(20),dp(8));
  CheckBox check=new CheckBox(a);check.setText("모르는 단어 · 내 단어장에 저장");check.setChecked(shelf.checked(w));l.addView(check);
  EditText ko=new EditText(a);ko.setHint("뜻 입력 (기존 뜻이 없으면 직접 추가)");ko.setText(old.optString("ko",meaning));l.addView(ko);
  l.addView(button("YouGlish 원어민 발음·실제 용례",()->youglish(w)));
  new AlertDialog.Builder(a).setTitle(w).setView(l).setPositiveButton("저장",(d,i)->{try{shelf.put(w,ko.getText().toString().trim(),check.isChecked());notice(check.isChecked()?"단어장 저장":"체크 해제");rebuild();}catch(Exception e){notice("단어장 저장 실패");}}).setNegativeButton("취소",null).show();
 }catch(Exception e){notice("단어장 열기 실패");}}
 private void youglish(String w){EditText q=new EditText(a);q.setSingleLine(true);q.setText(w);
  new AlertDialog.Builder(a).setTitle("YouGlish 검색").setMessage("선택한 영어 검색어만 외부 사이트로 전달합니다. 개인정보가 없는지 확인하세요.").setView(q).setNegativeButton("취소",null).setPositiveButton("검색",(d,i)->{
   String v=q.getText().toString().trim();if(v.isEmpty()||v.length()>80){notice("1–80자 영어 표현을 입력하세요.");return;}
   try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://youglish.com/pronounce/"+Uri.encode(v)+"/english/us")));}catch(Exception e){notice("브라우저 열기 실패");}
  }).show();}
 void wordbook(){resetPlayback();try{ArrayList<JSONObject> list=shelf.list();if(list.isEmpty()){notice("영어 단어나 표현을 눌러 모르는 단어를 체크하세요.");return;}flash(list,0);}catch(Exception e){notice("단어장 읽기 실패");}}
 private void flash(ArrayList<JSONObject> list,int pos){if(pos>=list.size()){notice("이번 단어 복습 완료");return;}JSONObject o=list.get(pos);String w=o.optString("word"),ko=o.optString("ko");LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(10),dp(20),dp(10));
  TextView answer=text(ko.isEmpty()?"저장된 뜻 없음 · 뜻을 직접 추가하세요.":ko,17);answer.setVisibility(View.GONE);l.addView(answer);
  l.addView(button("뜻 보기 / 숨기기",()->answer.setVisibility(answer.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));
  l.addView(button("뜻 수정 / 체크 해제",()->word(w,ko)));l.addView(button("YouGlish 검색",()->youglish(w)));l.addView(button("발음 듣기",()->speak.play(w,"word883")));
  new AlertDialog.Builder(a).setTitle(w+"  ("+(pos+1)+"/"+list.size()+")").setView(l).setPositiveButton("기억함",(d,i)->{reviewWord(w,true);flash(list,pos+1);}).setNegativeButton("아직 모름",(d,i)->{reviewWord(w,false);flash(list,pos+1);}).setNeutralButton("닫기",null).show();
 }
 private void reviewWord(String w,boolean ok){try{shelf.review(w,ok);}catch(Exception e){notice("복습 저장 실패");}}
}
