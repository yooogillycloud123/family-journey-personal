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
 interface Speak {void play(String text,String id);}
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
 void render(JSONArray cards,int index,boolean all)throws Exception{
  root.removeAllViews();playing.clear();translations.clear();toggles.clear();highlights.clear();serial++;
  int start=(index/8)*8,end=Math.min(start+8,cards.length());
  allVisible=all;LinearLayout header=new LinearLayout(a);header.setOrientation(LinearLayout.HORIZONTAL);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header);
  header.addView(text("내 생활영어 · "+(start+1)+"–"+end+" / "+cards.length(),15),new LinearLayout.LayoutParams(0,-2,1));
  allButton=button(all?"한글 전체 숨기기":"한글 전체 보기",()->all(!allVisible));header.addView(allButton,new LinearLayout.LayoutParams(-2,-2));
  for(int n=start;n<end;n++){final int card=n;JSONObject c=cards.getJSONObject(n);JSONArray units=VoiceReadingUnits.rows(c);
   for(int i=0;i<units.length();i++){JSONObject u=units.getJSONObject(i);String en=u.getString("en"),ko=u.getString("ko"),key=c.optString("korean")+"\n"+en+"\n"+i;
    TextView translation=text(ko,14);translation.setAlpha(.8f);root.addView(translation);
    TextView english=text("",21);english.setTextIsSelectable(false);english.setLineSpacing(dp(3),1.1f);SpannableStringBuilder rich=new SpannableStringBuilder(en);
    Matcher m=VoiceReadingUnits.TOKEN.matcher(en);Map<String,String> meanings=VoiceReadingUnits.choices(c,en);
    while(m.find()){final String w=m.group();final String meaning=meanings.getOrDefault(w.toLowerCase(Locale.ROOT),"");
     rich.setSpan(new ClickableSpan(){public void onClick(View v){select.card(card);word(w,meaning);}public void updateDrawState(TextPaint p){p.setUnderlineText(shelf.checked(w));}},m.start(),m.end(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);}
    english.setText(rich,TextView.BufferType.SPANNABLE);english.setMovementMethod(LinkMovementMethod.getInstance());root.addView(english);
    final String id="voice883-"+serial+"-"+n+"-"+i;playing.put(id,english);
    LinearLayout actions=new LinearLayout(a);actions.setOrientation(LinearLayout.HORIZONTAL);root.addView(actions);
    Button toggle=button("뜻 보기",()->{boolean show=translation.getVisibility()!=View.VISIBLE;revealed.put(key,show);translation.setVisibility(show?View.VISIBLE:View.GONE);((Button)actions.getChildAt(0)).setText(show?"뜻 숨기기":"뜻 보기");});
    actions.addView(toggle,new LinearLayout.LayoutParams(0,-2,1));
    actions.addView(button("듣기",()->{select.card(card);speak.play(en,id);}),new LinearLayout.LayoutParams(0,-2,1));
    actions.addView(button("단어·표현",()->{select.card(card);choose(c,en);}),new LinearLayout.LayoutParams(0,-2,1));
    boolean visible=revealed.containsKey(key)?Boolean.TRUE.equals(revealed.get(key)):allVisible;translation.setVisibility(visible?View.VISIBLE:View.GONE);toggle.setText(visible?"뜻 숨기기":"뜻 보기");translations.add(translation);toggles.add(toggle);
   }
   View line=new View(a);line.setBackgroundColor(0x33777777);root.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
  }
 }
 void all(boolean on){allVisible=on;if(allButton!=null)allButton.setText(on?"한글 전체 숨기기":"한글 전체 보기");revealed.clear();for(int i=0;i<translations.size();i++){translations.get(i).setVisibility(on?View.VISIBLE:View.GONE);toggles.get(i).setText(on?"뜻 숨기기":"뜻 보기");}}
 void range(String id,int start,int end){a.runOnUiThread(()->{TextView v=playing.get(id);if(v==null||!(v.getText() instanceof Spannable))return;clearHighlights();Spannable s=(Spannable)v.getText();if(start>=0&&end>start&&end<=s.length()){BackgroundColorSpan bg=new BackgroundColorSpan(0xffe4b83b);s.setSpan(bg,start,end,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);highlights.put(v,bg);}});}
 private void clearHighlights(){for(Map.Entry<TextView,BackgroundColorSpan> e:highlights.entrySet())if(e.getKey().getText() instanceof Spannable)((Spannable)e.getKey().getText()).removeSpan(e.getValue());highlights.clear();}
 void done(String id){a.runOnUiThread(()->{TextView v=playing.get(id);BackgroundColorSpan bg=highlights.remove(v);if(v!=null&&bg!=null&&v.getText() instanceof Spannable)((Spannable)v.getText()).removeSpan(bg);});}
 private void choose(JSONObject c,String en){Map<String,String> m=VoiceReadingUnits.choices(c,en);String[] words=m.keySet().toArray(new String[0]);if(words.length==0){notice("선택할 영어 표현이 없어요.");return;}
  String[] labels=new String[words.length];for(int i=0;i<words.length;i++)labels[i]=(shelf.checked(words[i])?"✓ ":"")+words[i]+(m.get(words[i]).isEmpty()?"":" — "+m.get(words[i]));
  new AlertDialog.Builder(a).setTitle("이 문장의 단어·표현").setItems(labels,(d,i)->word(words[i],m.get(words[i]))).setNegativeButton("닫기",null).show();
 }
 private void word(String w,String meaning){try{
  JSONObject old=shelf.get(w);LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(6),dp(20),dp(8));
  CheckBox check=new CheckBox(a);check.setText("모르는 단어 · 내 단어장에 저장");check.setChecked(shelf.checked(w));l.addView(check);
  EditText ko=new EditText(a);ko.setHint("뜻 입력 (기존 뜻이 없으면 직접 추가)");ko.setText(old.optString("ko",meaning));l.addView(ko);
  l.addView(button("YouGlish 원어민 발음·실제 용례",()->youglish(w)));
  new AlertDialog.Builder(a).setTitle(w).setView(l).setPositiveButton("저장",(d,i)->{try{shelf.put(w,ko.getText().toString().trim(),check.isChecked());notice(check.isChecked()?"단어장 저장":"체크 해제");}catch(Exception e){notice("단어장 저장 실패");}}).setNegativeButton("취소",null).show();
 }catch(Exception e){notice("단어장 열기 실패");}}
 private void youglish(String w){EditText q=new EditText(a);q.setSingleLine(true);q.setText(w);
  new AlertDialog.Builder(a).setTitle("YouGlish 검색").setMessage("선택한 영어 검색어만 외부 사이트로 전달합니다. 개인정보가 없는지 확인하세요.").setView(q).setNegativeButton("취소",null).setPositiveButton("검색",(d,i)->{
   String v=q.getText().toString().trim();if(v.isEmpty()||v.length()>80){notice("1–80자 영어 표현을 입력하세요.");return;}
   try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://youglish.com/pronounce/"+Uri.encode(v)+"/english/us")));}catch(Exception e){notice("브라우저 열기 실패");}
  }).show();}
 void wordbook(){try{ArrayList<JSONObject> list=shelf.list();if(list.isEmpty()){notice("영어 단어나 표현을 눌러 모르는 단어를 체크하세요.");return;}flash(list,0);}catch(Exception e){notice("단어장 읽기 실패");}}
 private void flash(ArrayList<JSONObject> list,int pos){if(pos>=list.size()){notice("이번 단어 복습 완료");return;}JSONObject o=list.get(pos);String w=o.optString("word"),ko=o.optString("ko");LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(20),dp(10),dp(20),dp(10));
  TextView answer=text(ko.isEmpty()?"저장된 뜻 없음 · 뜻을 직접 추가하세요.":ko,17);answer.setVisibility(View.GONE);l.addView(answer);
  l.addView(button("뜻 보기 / 숨기기",()->answer.setVisibility(answer.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE)));
  l.addView(button("뜻 수정 / 체크 해제",()->word(w,ko)));l.addView(button("YouGlish 검색",()->youglish(w)));l.addView(button("발음 듣기",()->speak.play(w,"word883")));
  new AlertDialog.Builder(a).setTitle(w+"  ("+(pos+1)+"/"+list.size()+")").setView(l).setPositiveButton("기억함",(d,i)->{reviewWord(w,true);flash(list,pos+1);}).setNegativeButton("아직 모름",(d,i)->{reviewWord(w,false);flash(list,pos+1);}).setNeutralButton("닫기",null).show();
 }
 private void reviewWord(String w,boolean ok){try{shelf.review(w,ok);}catch(Exception e){notice("복습 저장 실패");}}
}
