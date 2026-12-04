package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import android.view.*;
import org.json.*;
import java.util.*;

/** User-owned caption catalog; private local storage, official external playback. */
public final class MoaVideoLibrary845 {
 private static final String PREF="moa.caption.index845",KEY="videos";
 private static JSONArray read(Activity a){try{return new JSONArray(a.getSharedPreferences(PREF,0).getString(KEY,"[]"));}catch(Exception e){return new JSONArray();}}
 private static void toast(Activity a,String s){Toast.makeText(a,s,Toast.LENGTH_LONG).show();}
 private static void open(Activity a,String url){try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE));}catch(Exception e){toast(a,"영상 앱 또는 브라우저를 열 수 없습니다.");}}
 public static void youtube(Activity a,String phrase){
  if(!MoaChunks839.valid(phrase))return;
  Uri url=new Uri.Builder().scheme("https").authority("www.youtube.com").appendPath("results").appendQueryParameter("search_query","\""+phrase.trim()+"\"").build();
  open(a,url.toString());
 }
 public static void search(Activity a,String phrase){
  if(a==null||a.isFinishing()||!MoaChunks839.valid(phrase))return;
  JSONArray data=read(a);ArrayList<String> labels=new ArrayList<>(),links=new ArrayList<>();
  for(int i=0;i<data.length()&&labels.size()<60;i++)try{
   JSONObject v=data.getJSONObject(i);String id=v.getString("id"),title=v.optString("title",id);
   JSONArray rows=v.getJSONArray("cues");ArrayList<MoaCaptionIndex845.Cue> cues=new ArrayList<>();
   for(int k=0;k<rows.length();k++){JSONArray row=rows.getJSONArray(k);cues.add(new MoaCaptionIndex845.Cue(row.getLong(0),row.getLong(1),row.getString(2)));}
   for(MoaCaptionIndex845.Cue c:MoaCaptionIndex845.find(cues,phrase,60-labels.size())){
    labels.add(title+" · "+(c.start/60000)+":"+String.format(Locale.US,"%02d",c.start/1000%60)+"\n"+c.text);links.add(MoaCaptionIndex845.link(id,c.start));}
  }catch(Exception ignored){}
  AlertDialog.Builder b=new AlertDialog.Builder(a).setTitle("내 자막 발화 검색 · "+phrase).setNegativeButton("닫기",null).setNeutralButton("자막 등록",(d,w)->importDialog(a,phrase));
  if(labels.isEmpty())b.setMessage("등록된 자막 "+data.length()+"개 영상에서 일치하는 표현이 없습니다. 직접 소유하거나 사용 허가받은 VTT/SRT를 등록하면 일일 검색 제한 없이 기기에서 검색합니다. 전체 YouTube 자막을 자동 수집하는 기능은 아닙니다.").setPositiveButton("YouTube 검색",(d,w)->youtube(a,phrase));
  else b.setItems(labels.toArray(new String[0]),(d,i)->open(a,links.get(i)));
  b.show();
 }
 private static void importDialog(Activity a,String phrase){
  LinearLayout l=new LinearLayout(a);l.setOrientation(1);int p=Math.round(16*a.getResources().getDisplayMetrics().density);l.setPadding(p,0,p,0);
  EditText title=new EditText(a);title.setSingleLine(true);title.setHint("영상 제목 (선택)");title.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(120)});l.addView(title);
  EditText url=new EditText(a);url.setSingleLine(true);url.setHint("공식 YouTube 영상 링크");url.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_URI);l.addView(url);
  EditText captions=new EditText(a);captions.setHint("사용 허가받은 VTT/SRT 자막 붙여넣기");captions.setMinLines(5);captions.setMaxLines(9);captions.setGravity(Gravity.TOP);captions.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(MoaCaptionIndex845.MAX_TEXT)});l.addView(captions);
  CheckBox consent=new CheckBox(a);consent.setText("이 자막을 저장하고 학습에 이용할 권한이 있습니다.");l.addView(consent);
  ScrollView sc=new ScrollView(a);sc.addView(l);
  AlertDialog d=new AlertDialog.Builder(a).setTitle("내 발화 자료 등록").setMessage("자막 텍스트만 기기에 저장하며 영상은 다운로드하지 않습니다.").setView(sc).setNegativeButton("취소",null).setPositiveButton("등록",null).create();
  d.setOnShowListener(x->d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   String id=MoaCaptionIndex845.videoId(url.getText().toString());if(id.isEmpty()){url.setError("유효한 https YouTube 영상 링크를 입력하세요.");return;}
   if(!consent.isChecked()){toast(a,"자막 이용 권한을 확인해 주세요.");return;}
   try{
    ArrayList<MoaCaptionIndex845.Cue> rows=MoaCaptionIndex845.parse(captions.getText().toString());
    JSONArray cues=new JSONArray();for(MoaCaptionIndex845.Cue c:rows)cues.put(new JSONArray().put(c.start).put(c.end).put(c.text));
    JSONArray old=read(a),next=new JSONArray();for(int i=0;i<old.length();i++){JSONObject o=old.optJSONObject(i);if(o!=null&&!id.equals(o.optString("id")))next.put(o);}
    String name=title.getText().toString().trim();next.put(new JSONObject().put("id",id).put("title",name.isEmpty()?id:name).put("cues",cues));
    String raw=next.toString();if(next.length()>50||raw.length()>2000000){toast(a,"로컬 자막 저장 한도에 도달했습니다.");return;}
    if(!a.getSharedPreferences(PREF,0).edit().putString(KEY,raw).commit())throw new IllegalStateException();
    d.dismiss();toast(a,"자막 "+rows.size()+"개 구간 등록 완료");search(a,phrase);
   }catch(Exception e){captions.setError("VTT/SRT 시간표시 및 자막 내용을 확인하세요.");}
  }));d.show();
 }
}
