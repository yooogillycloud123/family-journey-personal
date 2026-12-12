package com.juhyeon.familyjournea.myvoice;
import android.app.*;import android.content.*;import android.database.Cursor;import android.net.Uri;
/** Private process lifecycle registration, independent of WebView attachment. */
public final class VoiceGallery947Init extends ContentProvider{
 public boolean onCreate(){Context c=getContext();if(c!=null&&c.getApplicationContext() instanceof Application)VoiceDiary945Hook.install((Application)c.getApplicationContext());return true;}
 public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;}public String getType(Uri u){return null;}public Uri insert(Uri u,ContentValues v){return null;}public int update(Uri u,ContentValues v,String s,String[] a){return 0;}public int delete(Uri u,String s,String[] a){return 0;}
}
