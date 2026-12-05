package com.juhyeon.familyjournea.ai;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.time.LocalDate;
import java.util.Locale;

/** Reuse an existing foreground page, not its credentials or private API.
 * Limit detection only reads rendered status; no quota or account modification. */
public final class MoaProvider851 {
 private static Session current;
 private static final String PREF="moa.provider851";
 private static String today(){return LocalDate.now().toString();}
 private static SharedPreferences prefs(Activity a){return a.getSharedPreferences(PREF,0);}
 private static Button button(Activity a,String t){Button b=new Button(a);b.setText(t);b.setAllCaps(false);b.setTextSize(12);return b;}
 private static void caption(Activity a,String query){
  try{Uri url=new Uri.Builder().scheme("https").authority("captionsearch.app").appendPath("search").appendEncodedPath("").appendQueryParameter("q",query).build();
   a.startActivity(new Intent(Intent.ACTION_VIEW,url).addCategory(Intent.CATEGORY_BROWSABLE));
  }catch(Exception e){Toast.makeText(a,"무료 자막 검색을 열 수 없습니다. 모아 검색을 이용하세요.",Toast.LENGTH_LONG).show();}
 }
 public static void open(Activity a,String q,String focus,String clear,boolean explicit){
  if(a==null||a.isFinishing()||a.isDestroyed()||!MoaChunks839.valid(q))return;
  String query=q.trim();
  Session s=current;
  if(s!=null&&s.a==a&&!s.dead&&MoaProviderPolicy851.reuse(s.query,query,s.w==null?null:s.w.getUrl(),s.loading,s.failed)){s.show();return;}
  if(s!=null)s.dispose();
  current=new Session(a,query,focus,clear);
  current.show();
  if(MoaProviderPolicy851.blocked(today(),prefs(a).getString("quotaDay",""),explicit)){Session selected=current;selected.h.postDelayed(()->{if(current==selected&&!selected.dead)selected.limited(false);},250);}
  else current.load();
 }
 private static boolean mute(WebView w,boolean value){
  try{Class<?> f=Class.forName("androidx.webkit.WebViewFeature");
   if(!Boolean.TRUE.equals(f.getMethod("isFeatureSupported",String.class).invoke(null,"MUTE_AUDIO")))return false;
   Class.forName("androidx.webkit.WebViewCompat").getMethod("setAudioMuted",WebView.class,boolean.class).invoke(null,w,value);return true;
  }catch(Exception|LinkageError e){return false;}
 }
 private static final class Session implements Application.ActivityLifecycleCallbacks{
  final Activity a;final String query,focus,clear;final Dialog d;final LinearLayout root;
  final TextView status;final Button retry,filter;final Handler h=new Handler(Looper.getMainLooper());
  WebView w;boolean dead,loading,failed,limited,shownFallback,enabled=true;int generation;
  Session(Activity a,String q,String f,String c){
   this.a=a;query=q;focus=f;clear=c;d=new Dialog(a);root=new LinearLayout(a);root.setOrientation(1);root.setBackgroundColor(0xffffffff);
   status=new TextView(a);status.setTextSize(12);status.setPadding(12,8,12,8);status.setText("선택한 영어 표현만 외부 검색에 전달합니다.");
   LinearLayout bar=new LinearLayout(a);bar.setGravity(Gravity.CENTER_VERTICAL);TextView title=new TextView(a);title.setText(q);title.setTextColor(0xff244d36);title.setTextSize(16);title.setPadding(12,0,0,0);bar.addView(title,new LinearLayout.LayoutParams(0,-2,1));
   Button close=button(a,"닫기");close.setOnClickListener(v->park());bar.addView(close);root.addView(bar);
   LinearLayout providers=new LinearLayout(a);retry=button(a,"YouGlish");Button free=button(a,"무료 발화 검색"),local=button(a,"모아 검색");
   for(Button b:new Button[]{retry,free,local})providers.addView(b,new LinearLayout.LayoutParams(0,-2,1));root.addView(providers);
   retry.setOnClickListener(v->{if(dead)return;if(w!=null&&!failed){status.setText("현재 YouGlish 검색 결과를 그대로 사용 중");return;}load();});
   free.setOnClickListener(v->{dispose();caption(a,query);});
   local.setOnClickListener(v->{dispose();MoaUtterance847.open(a,query);});
   LinearLayout tools=new LinearLayout(a);filter=button(a,"학습 집중 ON");Button browser=button(a,"브라우저"),end=button(a,"세션 종료");
   for(Button b:new Button[]{filter,browser,end})tools.addView(b,new LinearLayout.LayoutParams(0,-2,1));root.addView(tools);
   filter.setOnClickListener(v->{enabled=!enabled;filter.setText(enabled?"학습 집중 ON":"학습 집중 OFF");if(w!=null&&MoaProviderPolicy851.official(w.getUrl()))w.evaluateJavascript(enabled?focus:clear,null);});
   browser.setOnClickListener(v->{try{Uri u=searchUri();a.startActivity(new Intent(Intent.ACTION_VIEW,u).addCategory(Intent.CATEGORY_BROWSABLE));dispose();}catch(Exception e){status.setText("브라우저를 열 수 없습니다.");}});
   end.setOnClickListener(v->dispose());
   root.addView(status);
   d.setContentView(root);d.setOnKeyListener((dialog,key,event)->{if(key==KeyEvent.KEYCODE_BACK){if(event.getAction()==KeyEvent.ACTION_UP)park();return true;}return false;});d.setOnDismissListener(x->{if(!dead)dispose();});
   d.setCancelable(false);d.setCanceledOnTouchOutside(false);
   a.getApplication().registerActivityLifecycleCallbacks(this);
  }
  Uri searchUri(){return new Uri.Builder().scheme("https").authority("youglish.com").appendPath("pronounce").appendPath(query).appendPath("english").build();}
  void show(){
   if(dead||a.isFinishing()||a.isDestroyed())return;
   if(w!=null){w.setVisibility(View.VISIBLE);w.onResume();mute(w,false);}
   if(!d.isShowing())d.show();if(d.getWindow()!=null){d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(0xffffffff));d.getWindow().getDecorView().setPadding(0,0,0,0);d.getWindow().setLayout(-1,-1);}
  }
  void park(){
   if(dead)return;
   // Only keep a live page when this installed WebView supports per-view audio mute.
   if(w==null||failed||!mute(w,true)){dispose();return;}
   w.onPause();w.setVisibility(View.INVISIBLE);CookieManager.getInstance().flush();d.hide();
  }
  void discard(){
   generation++;h.removeCallbacksAndMessages(null);
   if(w!=null){WebView old=w;w=null;root.removeView(old);try{old.stopLoading();old.destroy();}catch(Exception ignored){}}
  }
  void dispose(){
   if(dead)return;dead=true;discard();try{CookieManager.getInstance().flush();}catch(Exception ignored){}
   a.getApplication().unregisterActivityLifecycleCallbacks(this);
   if(current==this)current=null;if(d.isShowing())d.dismiss();
  }
  void limited(boolean observed){
   if(dead)return;
   if(observed)prefs(a).edit().putString("quotaDay",today()).apply();
   loading=false;failed=true;limited=true;discard();retry.setText("YouGlish 다시 확인");status.setText("YouGlish 검색 제한 · 무료 발화 검색에서 이어서 학습하세요. 자동 재검색 없음.");
   if(!shownFallback&&d.isShowing()&&d.getWindow()!=null&&d.getWindow().getDecorView().hasWindowFocus()){
    shownFallback=true;
    // The user already selected this search phrase and requested fallback.
    caption(a,query);
   }
  }
  void error(String reason){if(dead)return;loading=false;failed=true;status.setText(reason+" · 무료 발화 검색 또는 모아 검색");retry.setText("YouGlish 다시 확인");}
  void load(){
   if(dead)return;discard();failed=false;limited=false;loading=true;shownFallback=false;retry.setText("YouGlish");status.setText("YouGlish 검색 중 · 같은 결과의 반복·다음 영상은 기존 페이지에서 이용");
   w=new WebView(a);WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setJavaScriptCanOpenWindowsAutomatically(false);s.setSupportMultipleWindows(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
   CookieManager.getInstance().setAcceptCookie(true);
   final WebView view=w;final int token=generation;
   w.setWebChromeClient(new WebChromeClient(){@Override public boolean onCreateWindow(WebView v,boolean dialog,boolean gesture,Message msg){return false;}});
   w.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();return !"https".equalsIgnoreCase(u.getScheme())||(r.isForMainFrame()&&!MoaProviderPolicy851.official(u.toString()));}
    @Override public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){if(v==w)loading=true;}
    @Override public void onPageFinished(WebView v,String url){
     if(dead||v!=w||token!=generation||failed||!MoaProviderPolicy851.official(url))return;loading=false;
     if(enabled)v.evaluateJavascript(focus,null);
     CookieManager.getInstance().flush();
     status.setText("YouGlish · 페이지 내 반복 / 다음 사례 사용");
     probe(view,token,0);
    }
    @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse response){if(v!=w||!r.isForMainFrame())return;if(response.getStatusCode()==429)h.post(()->{if(v==w&&!dead)limited(true);});else if(response.getStatusCode()>=400)error("YouGlish HTTP "+response.getStatusCode());}
    @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(v==w&&r.isForMainFrame())error("YouGlish 연결 실패");}
    @Override public boolean onRenderProcessGone(WebView v,RenderProcessGoneDetail detail){if(v==w){h.post(()->{if(v==w&&!dead){discard();error("YouGlish 화면이 종료되었습니다");}});}return true;}
   });
   root.addView(w,new LinearLayout.LayoutParams(-1,0,1));w.loadUrl(searchUri().toString());
  }
  void probe(WebView view,int token,int attempt){
   if(dead||failed||w!=view||generation!=token||!MoaProviderPolicy851.official(view.getUrl())||attempt>5)return;
   view.evaluateJavascript("(function(){return document.body?document.body.innerText.slice(0,24000):'';})()",result->{
    if(dead||failed||w!=view||generation!=token)return;
    if(MoaProviderPolicy851.quota(result==null?"":result.replace("\\n"," ").replace("\\r"," "))){limited(true);return;}
    if(attempt<5)h.postDelayed(()->probe(view,token,attempt+1),1500);
   });
  }
  @Override public void onActivityCreated(Activity x,Bundle b){}
  @Override public void onActivityStarted(Activity x){}
  @Override public void onActivityResumed(Activity x){if(x==a&&w!=null&&d.isShowing()){w.onResume();mute(w,false);}}
  @Override public void onActivityPaused(Activity x){if(x==a&&w!=null){mute(w,true);w.onPause();}}
  @Override public void onActivityStopped(Activity x){if(x==a&&w!=null)dispose();}
  @Override public void onActivitySaveInstanceState(Activity x,Bundle b){}
  @Override public void onActivityDestroyed(Activity x){if(x==a)dispose();}
 }
}
