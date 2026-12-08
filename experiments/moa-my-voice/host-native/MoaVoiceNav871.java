package com.juhyeon.familyjournea.myvoice;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.webkit.WebView;
import android.widget.Toast;
/** Narrow command via the existing native bridge; never starts recording automatically. */
public final class MoaVoiceNav871 {
 public static boolean handle(Activity a,String op){
  if(!"moaVoiceOpen871".equals(op))return false;
  a.runOnUiThread(()->{try{
   if(a.isFinishing()||a.isDestroyed())return;
   WebView w=find(a.getWindow().getDecorView());if(w==null)return;
   Uri u=Uri.parse(w.getUrl()==null?"":w.getUrl());
   if(!"https".equals(u.getScheme())||!"familyjourney.local".equals(u.getHost())||!"/web/index.html".equals(u.getPath())||u.getUserInfo()!=null||!(u.getPort()==-1||u.getPort()==443))return;
   a.startActivity(new Intent(a,MoaVoiceHostActivity.class));
  }catch(Exception|LinkageError e){Toast.makeText(a,"녹음 화면 열기 실패",Toast.LENGTH_LONG).show();}});
  return true;
 }
 private static WebView find(View v){if(v instanceof WebView)return(WebView)v;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++){WebView w=find(g.getChildAt(i));if(w!=null)return w;}}return null;}
 private MoaVoiceNav871(){}
}
