package com.moa.video;
import android.app.Activity;
import android.os.Bundle;
import android.content.*;
import android.net.Uri;
import android.webkit.*;
import android.print.PrintManager;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import android.util.AtomicFile;
import android.app.AlertDialog;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
 private WebView web; private boolean ready=false; private String pending,export; private volatile boolean checking=false; private volatile String activeHtml=null; private volatile int activeVersion=13;
 private static final String CHANNEL="https://raw.githubusercontent.com/yooogillycloud123/family-journey-personal/feature/moa-video-max-r004/updates/"; private static final int NATIVE_VERSION=5, MAX_HTML=1024*1024;
 @Override public void onCreate(Bundle b){super.onCreate(b);loadUi();web=new WebView(this);setContentView(web);WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);web.addJavascriptInterface(new Bridge(),"MoaNative");web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){
 @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if("https".equals(u.getScheme())&&"moa.local".equals(u.getHost())){try{return new WebResourceResponse("text/html","UTF-8",activeHtml==null?getAssets().open("index.html"):new ByteArrayInputStream(activeHtml.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){return null;}}return null;}
 @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){if(!r.isForMainFrame())return true;Uri u=r.getUrl();if("moa.local".equals(u.getHost())&&"https".equals(u.getScheme()))return false;external(u.toString());return true;}
 @Override public void onPageFinished(WebView v,String url){if(url.startsWith("https://moa.local/")){ready=true;deliver();}}
 });receive(getIntent());web.loadUrl("https://moa.local/index.html");}
 @Override protected void onNewIntent(Intent i){super.onNewIntent(i);receive(i);}
 private void receive(Intent i){if(Intent.ACTION_SEND.equals(i.getAction())){pending=i.getStringExtra(Intent.EXTRA_TEXT);deliver();}}
 private void deliver(){if(ready&&pending!=null){web.evaluateJavascript("receiveShared("+JSONObject.quote(pending)+")",null);pending=null;}}
 private void external(String url){try{Uri u=Uri.parse(url);if("https".equals(u.getScheme()))startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){android.widget.Toast.makeText(this,"링크 열기 실패",0).show();}}
 private AtomicFile uiFile(){return new AtomicFile(new File(getFilesDir(),"verified-ui.json"));}
 private static String sha(byte[] data)throws Exception{byte[] digest=MessageDigest.getInstance("SHA-256").digest(data);StringBuilder s=new StringBuilder();for(byte b:digest)s.append(String.format(java.util.Locale.US,"%02x",b&255));return s.toString();}
 private static byte[] readLimit(InputStream in,int max)throws IOException{try(InputStream src=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=src.read(buf))!=-1){if(out.size()+n>max)throw new IOException("파일 크기 제한 초과");out.write(buf,0,n);}return out.toByteArray();}}
 private void loadUi(){try{JSONObject o=new JSONObject(new String(readLimit(uiFile().openRead(),MAX_HTML*3),StandardCharsets.UTF_8));int v=o.getInt("version");String html=o.getString("html");if(v>13&&sha(html.getBytes(StandardCharsets.UTF_8)).equals(o.getString("sha256"))){activeHtml=html;activeVersion=v;}}catch(Exception ignored){activeHtml=null;activeVersion=13;}}
 private byte[] fetchUpdate(String name,int max)throws Exception{if(!name.matches("manifest[.]json|ui-r[0-9]{1,7}[.]html"))throw new IOException("허용되지 않은 업데이트 경로");HttpURLConnection c=(HttpURLConnection)new URL(CHANNEL+name).openConnection();try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(10000);c.setReadTimeout(15000);c.setRequestProperty("Cache-Control","no-cache");if(c.getResponseCode()!=200)throw new IOException("업데이트 서버 HTTP "+c.getResponseCode());return readLimit(c.getInputStream(),max);}finally{c.disconnect();}}
 private void notice(String msg){runOnUiThread(()->{if(web!=null)web.evaluateJavascript("if(typeof updateNotice==='function')updateNotice("+JSONObject.quote(msg)+")",null);});}
 private void checkUi(boolean silent){if(VideoBatchService.active()){notice("분석 종료 후 업데이트할 수 있습니다.");return;}if(checking)return;checking=true;new Thread(()->{try{JSONObject m=new JSONObject(new String(fetchUpdate("manifest.json",8192),StandardCharsets.UTF_8));if(m.getInt("schema")!=1)throw new IOException("지원되지 않는 매니페스트");int v=m.getInt("version");if(v<=activeVersion){notice("최신 화면 R"+activeVersion);return;}if(v>9999999||m.getInt("minNative")>NATIVE_VERSION){notice("새 Android APK가 필요합니다.");return;}String expected=m.getString("sha256");if(!expected.matches("[0-9a-f]{64}"))throw new IOException("무결성 정보 오류");byte[] bytes=fetchUpdate("ui-r"+v+".html",MAX_HTML);if(!sha(bytes).equals(expected))throw new IOException("SHA-256 불일치");String html=new String(bytes,StandardCharsets.UTF_8);if(!html.startsWith("<!doctype html>")||!html.contains("Content-Security-Policy")||!html.contains("MOA Video MAX"))throw new IOException("화면 형식 오류");runOnUiThread(()->{if(isFinishing()||isDestroyed())return;new AlertDialog.Builder(this).setTitle("화면 업데이트 R"+v).setMessage("검증된 새 화면을 적용합니다. 저장된 노트는 그대로 유지됩니다.").setNegativeButton("나중에",(d,w)->notice("R"+v+" 업데이트 가능")).setPositiveButton("적용",(d,w)->web.evaluateJavascript("typeof saveDraft==='function'&&saveDraft()",value->{if(!"true".equals(value)){notice("임시 저장 실패: 먼저 백업하세요.");return;}try{JSONObject o=new JSONObject().put("version",v).put("sha256",expected).put("html",html);AtomicFile f=uiFile();FileOutputStream out=f.startWrite();try{out.write(o.toString().getBytes(StandardCharsets.UTF_8));f.finishWrite(out);}catch(Exception e){f.failWrite(out);throw e;}activeHtml=html;activeVersion=v;ready=false;web.reload();}catch(Exception e){notice("업데이트 저장 실패: "+e.getMessage());}})).show();});}catch(Exception e){notice((silent?"업데이트 연결 확인 필요: ":"업데이트 실패: ")+e.getMessage());}finally{checking=false;}},"moa-update").start();}
 public class Bridge {
 @JavascriptInterface public String readNativeVault(){return LocalKeyVault.read(MainActivity.this);}
 @JavascriptInterface public boolean saveNativeVault(String raw){return LocalKeyVault.save(MainActivity.this,raw);}
 @JavascriptInterface public boolean deleteNativeVault(){return LocalKeyVault.delete(MainActivity.this);}
 @JavascriptInterface public String startNativeBatch(String raw){return VideoBatchService.begin(MainActivity.this,raw);}
 @JavascriptInterface public boolean nativeBatchActive(){return VideoBatchService.active();}
 @JavascriptInterface public String nativeBatchStatus(){return VideoBatchService.message();}
 @JavascriptInterface public String nativeBatchIds(){return VideoBatchService.ids(MainActivity.this);}
 @JavascriptInterface public String nativeBatchResult(String id){return VideoBatchService.result(MainActivity.this,id);}
 @JavascriptInterface public boolean nativeBatchAck(String id,String token){return VideoBatchService.ack(MainActivity.this,id,token);}
 @JavascriptInterface public void stopNativeBatch(){VideoBatchService.cancel();}
 @JavascriptInterface public void requestBatchNotification(){runOnUiThread(()->{if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=android.content.pm.PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},1313);});}
 @JavascriptInterface public void checkUpdate(boolean silent){checkUi(silent);}
 @JavascriptInterface public void rollbackUi(){runOnUiThread(()->{if(VideoBatchService.active()){notice("분석 종료 후 복구할 수 있습니다.");return;}uiFile().delete();activeHtml=null;activeVersion=NATIVE_VERSION;ready=false;web.reload();});}
 @JavascriptInterface public void open(String url){runOnUiThread(()->external(url));}
 @JavascriptInterface public void copy(String text){runOnUiThread(()->((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("MOA 분석 지시문",text)));}
 @JavascriptInterface public void paste(){runOnUiThread(()->{android.content.ClipboardManager c=(android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE);ClipData clip=c.getPrimaryClip();CharSequence s=(clip!=null&&clip.getItemCount()>0)?clip.getItemAt(0).coerceToText(MainActivity.this):"";web.evaluateJavascript("receiveClipboard("+JSONObject.quote(s==null?"":s.toString())+")",null);});}
 @JavascriptInterface public void exportText(String text){runOnUiThread(()->{export=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("text/markdown").putExtra(Intent.EXTRA_TITLE,"MOA-video-note.md");startActivityForResult(i,11);});}
 @JavascriptInterface public void printPage(){runOnUiThread(()->((PrintManager)getSystemService(PRINT_SERVICE)).print("MOA Video Note",web.createPrintDocumentAdapter("MOA Video Note"),null));}
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==11&&result==RESULT_OK&&data!=null&&data.getData()!=null&&export!=null){try(OutputStream o=getContentResolver().openOutputStream(data.getData())){o.write(export.getBytes(StandardCharsets.UTF_8));}catch(Exception e){android.widget.Toast.makeText(this,"저장 실패",0).show();}finally{export=null;}}}
}