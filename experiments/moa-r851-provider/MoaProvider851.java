package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;

/** Open public provider pages without private API requests, injected credentials,
 * cookie resets or retrying a quota-limited provider. The active dialog is reused;
 * closing it destroys the player so there is no hidden audio or activity leak.
 */
public final class MoaProvider851 {
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private static final String PREF="moa.utterance.provider851", HOLD="quotaDetectedAt";
 private static Session active;
 static void open(Activity a,String q,boolean explicitYG,String focus,String clear){
  if(a==null||a.isFinishing()||a.isDestroyed()||!MoaChunks839.valid(q))return;
  q=q.trim();
  if(active!=null&&active.a==a&&active.dialog.isShowing()&&MoaProviderPolicy851.same(active.query,q)){
   // Do not reissue a search for an already open expression.
   return;
  }
  if(active!=null)active.dialog.dismiss();
  Session s=new Session(a,q,focus,clear);active=s;s.show(explicitYG);
 }
 private static boolean https(Uri u){return u!=null&&"https".equalsIgnoreCase(u.getScheme())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443);}
 private static boolean yg(Uri u){return https(u)&&"youglish.com".equalsIgnoreCase(u.getHost());}
 private static boolean cs(Uri u){return https(u)&&"captionsearch.app".equalsIgnoreCase(u.getHost());}
 private static boolean external(Uri u){
  if(!https(u))return false;
  String h=u.getHost();return yg(u)||cs(u)||"accounts.google.com".equals(h)||"subscribe.youglish.com".equals(h)||"www.youtube.com".equals(h)||"youtu.be".equals(h)||"policies.google.com".equals(h);
 }
 private static String url(String provider,String q){
  if("caption".equals(provider))return new Uri.Builder().scheme("https").authority("captionsearch.app").path("/search/").appendQueryParameter("q",q).build().toString();
  return new Uri.Builder().scheme("https").authority("youglish.com").appendPath("pronounce").appendPath(q).appendPath("english").build().toString();
 }
 private static Button button(Activity a,String t){Button b=new Button(a);b.setText(t);b.setAllCaps(false);b.setTextSize(12);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(6,0,6,0);return b;}
 private static final class Session {
  final Activity a;final String query,focusScript,clearScript;final Dialog dialog;final LinearLayout root;final WebView web;final TextView status,heading;final Button y,c,f;
  final SharedPreferences prefs;String provider="",pageQuery;boolean closed=false,focus=true,detecting=false,rendererGone=false;
  int generation=0;
  final Application.ActivityLifecycleCallbacks lifecycle=new Application.ActivityLifecycleCallbacks(){
   public void onActivityCreated(Activity x,Bundle b){} public void onActivityStarted(Activity x){} public void onActivityResumed(Activity x){} public void onActivityPaused(Activity x){} public void onActivityStopped(Activity x){} public void onActivitySaveInstanceState(Activity x,Bundle b){}
   public void onActivityDestroyed(Activity x){if(x==a&&!closed)dialog.dismiss();}
  };
  final Runnable monitor=new Runnable(){public void run(){
   if(closed||!dialog.isShowing()||a.isDestroyed()||!"youglish".equals(provider))return;
   checkQuota();MAIN.postDelayed(this,2200);
  }};
  Session(Activity activity,String q,String fs,String cl){
   a=activity;query=q;pageQuery=q;focusScript=fs;clearScript=cl;prefs=a.getSharedPreferences(PREF,0);
   dialog=new Dialog(a);root=new LinearLayout(a);root.setOrientation(1);root.setBackgroundColor(0xffffffff);
   LinearLayout bar=new LinearLayout(a);bar.setGravity(Gravity.CENTER_VERTICAL);
   heading=new TextView(a);heading.setTextSize(15);heading.setTextColor(0xff244d36);heading.setPadding(12,0,0,0);bar.addView(heading,new LinearLayout.LayoutParams(0,-2,1));
   Button close=button(a,"닫기");bar.addView(close);root.addView(bar);
   LinearLayout tabs=new LinearLayout(a);y=button(a,"YouGlish");c=button(a,"무료 발화");Button local=button(a,"모아 검색");
   for(Button b:new Button[]{y,c,local})tabs.addView(b,new LinearLayout.LayoutParams(0,-2,1));root.addView(tabs);
   LinearLayout extra=new LinearLayout(a);f=button(a,"학습 집중 ON");Button browser=button(a,"브라우저·로그인");extra.addView(f,new LinearLayout.LayoutParams(0,-2,1));extra.addView(browser,new LinearLayout.LayoutParams(0,-2,1));root.addView(extra);
   status=new TextView(a);status.setTextSize(11);status.setTextColor(0xff39483e);status.setPadding(12,3,12,6);root.addView(status);
   web=new WebView(a);WebSettings settings=web.getSettings();
   settings.setJavaScriptEnabled(true);settings.setDomStorageEnabled(true);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);settings.setJavaScriptCanOpenWindowsAutomatically(false);settings.setSupportMultipleWindows(false);settings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);settings.setMediaPlaybackRequiresUserGesture(true);settings.setBuiltInZoomControls(true);settings.setDisplayZoomControls(false);
   // Standard WebView cookie persistence. No copying, reading or clearing session tokens.
   root.addView(web,new LinearLayout.LayoutParams(-1,0,1));dialog.setContentView(root);
   close.setOnClickListener(v->dialog.dismiss());
   y.setOnClickListener(v->switchTo("youglish",false));
   c.setOnClickListener(v->switchTo("caption",false));
   local.setOnClickListener(v->{String q2=pageQuery;dialog.dismiss();MoaUtterance847.open(a,q2);});
   f.setOnClickListener(v->{if(!"youglish".equals(provider))return;focus=!focus;f.setText(focus?"학습 집중 ON":"학습 집중 OFF");if(yg(Uri.parse(web.getUrl()==null?"":web.getUrl())))web.evaluateJavascript(focus?focusScript:clearScript,null);});
   browser.setOnClickListener(v->{Uri u=Uri.parse(web.getUrl()==null?url(provider,pageQuery):web.getUrl());if(!external(u))u=Uri.parse(url(provider,pageQuery));launch(u);});
   web.setWebChromeClient(new WebChromeClient(){@Override public boolean onCreateWindow(WebView v,boolean isDialog,boolean gesture,Message result){return false;}});
   web.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
     Uri u=r.getUrl();if(!https(u))return true;if(!r.isForMainFrame())return false;
     if(("youglish".equals(provider)&&yg(u))||("caption".equals(provider)&&cs(u)))return false;
     if(r.hasGesture()&&external(u))launch(u);return true;
    }
    @Override public void onPageFinished(WebView v,String u){
     if(closed||u==null)return;Uri uri=Uri.parse(u);
     if("youglish".equals(provider)&&yg(uri)){
      java.util.List<String> parts=uri.getPathSegments();
      if(parts.size()>=3&&"pronounce".equals(parts.get(0))&&"english".equalsIgnoreCase(parts.get(2))&&MoaChunks839.valid(parts.get(1)))pageQuery=parts.get(1);
      checkQuota();if(focus)v.evaluateJavascript(focusScript,null);
     }
    }
    @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse response){
     if(!closed&&r.isForMainFrame()&&"youglish".equals(provider)&&yg(r.getUrl())&&response.getStatusCode()==429)quota();
    }
    @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(!closed&&r.isForMainFrame())status.setText("연결 실패 · 다른 검색 엔진이나 브라우저를 선택하세요.");}
    @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){rendererGone=true;dialog.dismiss();return true;}
   });
   dialog.setOnDismissListener(d->{closed=true;generation++;MAIN.removeCallbacks(monitor);a.getApplication().unregisterActivityLifecycleCallbacks(lifecycle);if(active==this)active=null;
    try{root.removeView(web);if(!rendererGone){web.stopLoading();web.loadUrl("about:blank");}web.destroy();}catch(Exception ignored){}
    try{CookieManager.getInstance().flush();}catch(Exception ignored){}
   });
  }
  void launch(Uri uri){try{a.startActivity(new Intent(Intent.ACTION_VIEW,uri).addCategory(Intent.CATEGORY_BROWSABLE));}catch(Exception e){status.setText("브라우저를 열 수 없습니다.");}}
  void show(boolean explicitYG){
   dialog.show();a.getApplication().registerActivityLifecycleCallbacks(lifecycle);if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xffffffff));dialog.getWindow().getDecorView().setPadding(0,0,0,0);dialog.getWindow().setLayout(-1,-1);}
   // Explicit YouGlish choice remains possible, but automatic routing respects the hold.
   switchTo(explicitYG?"youglish":MoaProviderPolicy851.preferred(System.currentTimeMillis(),prefs.getLong(HOLD,0)),false);
  }
  void switchTo(String next,boolean quotaFallback){
   if(closed||next.equals(provider))return;
   generation++;detecting=false;MAIN.removeCallbacks(monitor);web.stopLoading();provider=next;
   boolean isYG="youglish".equals(next);
   y.setEnabled(!isYG);c.setEnabled(isYG);f.setVisibility(isYG?View.VISIBLE:View.GONE);
   heading.setText((isYG?"YouGlish":"Caption Search")+" · "+pageQuery);
   status.setText(quotaFallback?"YouGlish 검색 제한 도달 · 같은 표현을 Caption Search에서 계속 학습합니다.":isYG?"공식 페이지 · 다음 영상/반복은 사이트에서 이용하세요.":"무료 공개 발화 검색 · 자막·다음 영상은 사이트 기능으로 이용합니다.");
   web.loadUrl(url(next,pageQuery));
   if(isYG)MAIN.postDelayed(monitor,1600);
  }
  void checkQuota(){
   if(closed||detecting||!"youglish".equals(provider)||!yg(Uri.parse(web.getUrl()==null?"":web.getUrl())))return;
   detecting=true;final int token=generation;
   web.evaluateJavascript(MoaProviderPolicy851.QUOTA_JS,result->{if(closed||token!=generation)return;detecting=false;if("true".equals(result))quota();});
  }
  void quota(){
   if(closed||!"youglish".equals(provider))return;
   prefs.edit().putLong(HOLD,System.currentTimeMillis()).apply();
   switchTo("caption",true);
  }
 }
}
