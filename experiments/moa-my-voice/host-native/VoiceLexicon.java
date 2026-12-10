package com.juhyeon.familyjournea.myvoice;
import android.app.Activity;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
/** Read-only packaged dictionary, no network, no private data, no AI requests. */
final class VoiceLexicon {
 static final class Entry {
  final String meaning,pos,ipa;
  Entry(String m,String p,String i){meaning=m;pos=p;ipa=i;}
  String description(){return (pos.isEmpty()?"품사 미확인":pos)+(ipa.isEmpty()?"":" · "+ipa)+"\n"+(meaning.isEmpty()?"사전 뜻 미확인":meaning);}
 }
 private static volatile Map<String,Entry> entries=Collections.emptyMap();
 private static volatile boolean finished;private static boolean loading;
 private static final List<Runnable> waiting=new ArrayList<>();
 private final Activity a;
 VoiceLexicon(Activity a){this.a=a;synchronized(VoiceLexicon.class){if(!loading){loading=true;android.content.Context context=a.getApplicationContext();new Thread(()->{Map<String,Entry> next=new HashMap<>();try(BufferedReader r=new BufferedReader(new InputStreamReader(context.getAssets().open("moa-voice-dictionary.tsv"),java.nio.charset.StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null){String[] p=line.split("\t",-1);if(p.length==4&&!p[0].isEmpty()&&!p[1].isEmpty())next.put(p[0],new Entry(p[1],koreanPos(p[2]),p[3]));}}catch(Exception ignored){next.clear();}entries=Collections.unmodifiableMap(next);List<Runnable> callbacks;synchronized(VoiceLexicon.class){finished=true;callbacks=new ArrayList<>(waiting);waiting.clear();}for(Runnable cb:callbacks)cb.run();},"moa-dictionary").start();}}}
 void whenReady(Runnable r){Runnable ui=()->a.runOnUiThread(()->{if(!a.isFinishing()&&!a.isDestroyed())r.run();});synchronized(VoiceLexicon.class){if(!finished){waiting.add(ui);return;}}ui.run();}
 private static String koreanPos(String p){String s=p.toLowerCase(Locale.ROOT);StringBuilder b=new StringBuilder();String[][] map={{"noun","명사"},{"verb","동사"},{"adjective","형용사"},{"adverb","부사"},{"preposition","전치사"},{"pronoun","대명사"},{"conjunction","접속사"},{"determiner","한정사"},{"interjection","감탄사"},{"article","관사"},{"auxiliary","조동사"},{"phrase","표현"}};for(String[] item:map){if(java.util.regex.Pattern.compile("(?<![a-z])"+item[0]+"(?![a-z])").matcher(s).find()){if(b.length()>0)b.append(" · ");b.append(item[1]);}}return b.length()>0?b.toString():p;}
 Entry lookup(String word){String w=word.toLowerCase(Locale.ROOT).trim().replace('’','\'');Entry hit=entries.get(w);if(hit!=null)return hit;for(String suffix:new String[]{"ies","ing","ed","es","s"}){if(w.length()<=suffix.length()+2||!w.endsWith(suffix))continue;String stem=w.substring(0,w.length()-suffix.length());String[] forms=suffix.equals("ies")?new String[]{stem+"y"}:new String[]{stem,stem+"e",stem.length()>1&&stem.charAt(stem.length()-1)==stem.charAt(stem.length()-2)?stem.substring(0,stem.length()-1):stem};for(String candidate:forms){hit=entries.get(candidate);if(hit!=null)return new Entry(hit.meaning+" (기본형 후보: "+candidate+")",hit.pos,hit.ipa);}}return new Entry("",finished?"":"사전 준비 중","");}
}
