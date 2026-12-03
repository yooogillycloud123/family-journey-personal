package com.moa.video;
import android.app.Activity;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.webkit.*;
import android.print.PrintManager;
import org.json.JSONObject;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
 private WebView web; private boolean ready=false; private String pending,export;
 @Override public void onCreate(Bundle b){super.onCreate(b);web=new WebView(this);setContentView(web);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);web.addJavascriptInterface(new Bridge(),"MoaNative");web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("https".equals(u.getScheme())&&"moa.local".equals(u.getHost())){try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(Exception e){return null;}}return null;}
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return true;Uri u=r.getUrl();if("moa.local".equals(u.getHost())&&"https".equals(u.getScheme()))return false;external(u.toString());return true;}
 @Override public void onPageFinished(WebView v,String url){if(url.startsWith("https://moa.local/")){ready=true;deliver();}}
 });receive(getIntent());web.loadUrl("https://moa.local/index.html");}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);receive(i);}
 private void receive(Intent i){if(Intent.ACTION_SEND.equals(i.getAction())){pending=i.getStringExtra(Intent.EXTRA_TEXT);deliver();}}
 private void deliver(){if(ready&&pending!=null){web.evaluateJavascript("receiveShared("+JSONObject.quote(pending)+")",null);pending=null;}}
 private void external(String url){try{Uri u=Uri.parse(url);if("https".equals(u.getScheme()))startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){android.widget.Toast.makeText(this,"링크 열기 실패",0).show();}}
 public class Bridge {
 @JavascriptInterface public void open(String url){runOnUiThread(()->external(url));}
 @JavascriptInterface public void copy(String text){runOnUiThread(()->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("MOA 분석 지시문",text)));}
 @JavascriptInterface public void paste(){runOnUiThread(()->{android.content.ClipboardManager c=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);ClipData clip=c.getPrimaryClip();CharSequence s=(clip!=null&&clip.getItemCount()>0)?clip.getItemAt(0).coerceToText(MainActivity.this):"";web.evaluateJavascript("receiveClipboard("+JSONObject.quote(s==null?"":s.toString())+")",null);});}
 @JavascriptInterface public void exportText(String text){runOnUiThread(()->{export=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/markdown").putExtra(Intent.EXTRA_TITLE,"MOA-video-note.md");startActivityForResult(i,11);});}
 @JavascriptInterface public void printPage(){runOnUiThread(()->((PrintManager)getSystemService(PRINT_SERVICE)).print("MOA Video Note",web.createPrintDocumentAdapter("MOA Video Note"),null));}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==11&&result==RESULT_OK&&data!=null&&data.getData()!=null&&export!=null){try(OutputStream o=getContentResolver().openOutputStream(data.getData())){o.write(export.getBytes(StandardCharsets.UTF_8));}catch(Exception e){android.widget.Toast.makeText(this,"저장 실패",0).show();}finally{export=null;}}}
}