package com.juhyeon.familyjourney;
import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.provider.MediaStore;
import java.util.*;

/** Call from a bounded worker; select exact Samsung shared relative folder explicitly.
 * Two snapshots are required, and active/pending files are skipped. */
public final class MyVoiceMediaScan {
  public static final class Entry {
    public final Uri uri;public final long size,modified;
    Entry(Uri uri,long size,long modified){this.uri=uri;this.size=size;this.modified=modified;}
  }
  public static Map<String,Entry> snapshot(Context c,String folder,long sinceSeconds){
    if(android.os.Build.VERSION.SDK_INT<30)throw new IllegalStateException("API30_REQUIRED");
    if(folder==null||folder.isEmpty()||!folder.endsWith("/")||folder.toLowerCase(Locale.ROOT).contains("call"))
      throw new IllegalArgumentException("EXACT_NON_CALL_FOLDER_REQUIRED");
    Map<String,Entry> result=new LinkedHashMap<>();
    Uri root=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI;
    try(Cursor q=c.getContentResolver().query(root,new String[]{"_id","_size","date_modified"},
      "relative_path=? AND is_pending=0 AND date_added>=? AND _size>0",new String[]{folder,Long.toString(sinceSeconds)},"date_added ASC")){
      if(q==null)throw new IllegalStateException("QUERY_FAILED");
      while(q.moveToNext()){
        Uri u=ContentUris.withAppendedId(root,q.getLong(0));result.put(u.toString(),new Entry(u,q.getLong(1),q.getLong(2)));
      }
    }return result;
  }
  public static List<Entry> stable(Map<String,Entry> before,Map<String,Entry> after,long elapsedMs,long nowSeconds){
    if(elapsedMs<30000)throw new IllegalArgumentException("WAIT_FOR_FINALIZATION");
    List<Entry> result=new ArrayList<>();
    for(Entry e:after.values()){Entry p=before.get(e.uri.toString());if(p!=null&&p.size==e.size&&p.modified==e.modified&&nowSeconds-e.modified>=60)result.add(e);}
    return result;
  }
}
