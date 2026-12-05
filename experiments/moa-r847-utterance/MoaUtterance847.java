package com.juhyeon.familyjournea.ai;

import android.app.*;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import org.json.*;

/** Independent timed-caption search on a pinned, creator-licensed local corpus.
 * Uses official YouTube playback; no player interception or third-party quota bypass. */
public final class MoaUtterance847 {
 private static final String ASSET="moa-utterance847";
 private static final String ORIGIN="https://com.juhyeon.familyjournea/";
 private static final Object INSTALL=new Object();
 private static final int LIMIT=3000;
 private static String read(InputStream raw,int max)throws Exception{
  try(InputStream in=raw;ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] b=new byte[16384];int n;
   while((n=in.read(b))!=-1){if(out.size()+n>max)throw new IOException("asset size");out.write(b,0,n);}
   return out.toString("UTF-8");
  }
 }
 private static String norm(String t){return t.toLowerCase(Locale.US).replace('’','\'').replaceAll("[^a-z0-9']+"," ").trim();}
 private static boolean contains(String t,String q){return (" "+norm(t)+" ").contains(" "+q+" ");}
 private static String hex(byte[] b){StringBuilder s=new StringBuilder();for(byte x:b)s.append(String.format(Locale.US,"%02x",x&255));return s.toString();}
 private static File ensure(Context ctx,JSONObject meta)throws Exception{
  synchronized(INSTALL){
   String sha=meta.getString("sha256");long bytes=meta.getLong("bytes");
   if(!sha.matches("[a-f0-9]{64}")||bytes<=0||bytes>240000000L)throw new IOException("index metadata");
   File dir=new File(ctx.getNoBackupFilesDir(),"moa-utterance847");if(!dir.isDirectory()&&!dir.mkdirs())throw new IOException("index directory");
   File db=new File(dir,sha+".sqlite"),tmp=new File(dir,sha+".tmp");
   if(db.isFile()&&db.length()==bytes)return db;
   MessageDigest digest=MessageDigest.getInstance("SHA-256");long total=0;
   try(InputStream in=ctx.getAssets().open(ASSET+".sqlite");FileOutputStream out=new FileOutputStream(tmp)){
    byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1){total+=n;if(total>bytes)throw new IOException("index size");digest.update(b,0,n);out.write(b,0,n);}out.getFD().sync();
   }catch(Exception e){tmp.delete();throw e;}
   if(total!=bytes||!sha.equals(hex(digest.digest()))){tmp.delete();throw new IOException("index checksum");}
   if(!tmp.renameTo(db)){tmp.delete();throw new IOException("index install");}
   File[] old=dir.listFiles();if(old!=null)for(File f:old)if(!f.equals(db)&&f.getName().matches("[a-f0-9]{64}\\.(sqlite|tmp)"))f.delete();
   return db;
  }
 }
 private static JSONObject search(Context ctx,String phrase,AtomicBoolean closed)throws Exception{
  JSONObject meta=new JSONObject(read(ctx.getAssets().open(ASSET+".json"),16000));
  JSONObject base=meta;meta=MoaCorpus849.active(ctx,base);MoaCorpus849.check(ctx,base);
  File db=meta==base?ensure(ctx,base):MoaCorpus849.file(ctx,meta);String q=norm(phrase);if(q.isEmpty())throw new IOException("empty phrase");
  LinkedHashMap<String,JSONObject> diverse=new LinkedHashMap<>();ArrayList<JSONObject> extra=new ArrayList<>();
  int count=0;String lastVideo="";long lastStart=-1;HashSet<String> videos=new HashSet<>();
  try(SQLiteDatabase sql=SQLiteDatabase.openDatabase(db.getAbsolutePath(),null,SQLiteDatabase.OPEN_READONLY|SQLiteDatabase.NO_LOCALIZED_COLLATORS);
      Cursor cur=sql.rawQuery("SELECT c.video,c.title,c.start_ms,c.end_ms,c.text,c.next_text,c.next_end FROM phrase JOIN cues c ON c.id=phrase.docid WHERE phrase MATCH ? ORDER BY c.video,c.start_ms,c.id",new String[]{"\""+q+"\""})){
   while(cur.moveToNext()){
    if(closed.get())throw new InterruptedIOException();
    String id=cur.getString(0),title=cur.getString(1),t=cur.getString(4),nt=cur.getString(5);long start=cur.getLong(2),end=cur.getLong(3);
    if(!id.matches("[A-Za-z0-9_-]{11}")||start<0||end<=start)continue;
    if(!contains(t,q)){
     if(nt.isEmpty()||contains(nt,q)||!contains(t+" "+nt,q))continue;
     t=t+" "+nt;end=cur.getLong(6);
    }
    if(id.equals(lastVideo)&&start==lastStart)continue;lastVideo=id;lastStart=start;count++;videos.add(id);
    if(diverse.size()<LIMIT&&!diverse.containsKey(id))diverse.put(id,new JSONObject().put("id",id).put("title",title).put("start",start).put("end",end).put("caption",t));
    else if(extra.size()<LIMIT)extra.add(new JSONObject().put("id",id).put("title",title).put("start",start).put("end",end).put("caption",t));
   }
  }
  JSONArray results=new JSONArray();for(JSONObject row:diverse.values())results.put(row);for(JSONObject row:extra){if(results.length()>=LIMIT)break;results.put(row);}
  return new JSONObject().put("query",phrase).put("count",count).put("videoCount",videos.size()).put("results",results).put("source",meta.getString("source")).put("corpusVideos",meta.getInt("videos")).put("corpusCues",meta.getInt("cues"));
 }
 private static Button button(Activity a,String text){Button b=new Button(a);b.setText(text);b.setAllCaps(false);return b;}
 private static void external(Activity a,String url){
  try{Uri u=Uri.parse(url);String h=u.getHost();if(!"https".equals(u.getScheme())||!("www.youtube.com".equals(h)||"youtube.com".equals(h)||"youtu.be".equals(h)||"doi.org".equals(h)||"creativecommons.org".equals(h)||"www.youtube.com".equals(h)||"policies.google.com".equals(h)))return;
   a.startActivity(new Intent(Intent.ACTION_VIEW,u).addCategory(Intent.CATEGORY_BROWSABLE));
  }catch(Exception ignored){}
 }
 public static void open(Activity a,String phrase){
  if(a==null||a.isFinishing()||a.isDestroyed()||!MoaChunks839.valid(phrase))return;
  String query=phrase.trim();Dialog d=new Dialog(a);
  LinearLayout root=new LinearLayout(a);root.setOrientation(1);root.setBackgroundColor(0xffffffff);
  LinearLayout bar=new LinearLayout(a);bar.setGravity(Gravity.CENTER_VERTICAL);
  TextView heading=new TextView(a);heading.setText("모아 원어민 발화");heading.setTextColor(0xff244d36);heading.setTextSize(16);int p=Math.round(12*a.getResources().getDisplayMetrics().density);heading.setPadding(p,0,0,0);
  bar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
  Button yg=button(a,"YouGlish"),close=button(a,"닫기");bar.addView(yg);bar.addView(close);root.addView(bar);
  TextView status=new TextView(a);status.setText("“"+query+"” 실제 자막 검색 중 · 최초 1회 색인 준비");status.setTextSize(13);status.setPadding(p,p,p,p);root.addView(status);
  WebView w=new WebView(a);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setSupportMultipleWindows(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);
  root.addView(w,new LinearLayout.LayoutParams(-1,0,1));d.setContentView(root);AtomicBoolean closed=new AtomicBoolean(false),gone=new AtomicBoolean(false);
  w.setWebChromeClient(new WebChromeClient(){@Override public boolean onCreateWindow(WebView v,boolean dialog,boolean gesture,android.os.Message m){return false;}});
  w.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return !"https".equalsIgnoreCase(r.getUrl().getScheme());if(r.hasGesture())external(a,r.getUrl().toString());return true;}
   @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){gone.set(true);if(d.isShowing())d.dismiss();return true;}
  });
  close.setOnClickListener(v->d.dismiss());yg.setOnClickListener(v->{d.dismiss();MoaGalleryLife835.openYouGlish847(a,query);});
  d.setOnDismissListener(x->{closed.set(true);try{root.removeView(w);if(!gone.get()){w.stopLoading();w.loadUrl("about:blank");}w.destroy();}catch(Exception ignored){}});
  d.show();if(d.getWindow()!=null){d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xffffffff));d.getWindow().getDecorView().setPadding(0,0,0,0);d.getWindow().setLayout(-1,-1);}
  Context ctx=a.getApplicationContext();
  new Thread(()->{
   try{
    JSONObject data=search(ctx,query,closed);
    String template=read(ctx.getAssets().open(ASSET+".html"),100000);
    String payload=data.toString().replace("<","\\u003c").replace(">","\\u003e").replace("&","\\u0026").replace("\u2028","\\u2028").replace("\u2029","\\u2029");
    String html=template.replace("/*MOA_DATA847*/null",payload);
    a.runOnUiThread(()->{if(closed.get()||a.isFinishing()||a.isDestroyed())return;status.setVisibility(View.GONE);w.loadDataWithBaseURL("https://"+a.getPackageName()+"/",html,"text/html","UTF-8",null);});
   }catch(Exception|LinkageError e){a.runOnUiThread(()->{if(!closed.get())status.setText("모아 발화 검색을 준비하지 못했습니다. YouGlish를 선택하거나 다시 시도하세요.");});}
  },"MOA-utterance847").start();
 }
}
