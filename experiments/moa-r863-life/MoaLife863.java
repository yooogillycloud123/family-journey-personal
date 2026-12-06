package com.juhyeon.familyjournea.ai;
import android.view.*;
import android.widget.*;
import java.lang.reflect.*;
import java.util.*;
import org.json.*;
/** Read-only presentation of explicitly versioned cards; old cards keep their own labels. */
public final class MoaLife863 {
 private static Object field(Object o,String n)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(o);}
 private static void set(Object o,String n,Object v)throws Exception{Field f=o.getClass().getDeclaredField(n);f.setAccessible(true);f.set(o,v);}
 private static boolean current(JSONObject c){return c!=null&&c.optBoolean("life863");}
 private static Set<String> ids(JSONObject c){Set<String> out=new HashSet<>();out.add("english");JSONArray a=c==null?null:c.optJSONArray("subjects");if(a!=null)for(int i=0;i<a.length();i++){JSONObject j=a.optJSONObject(i);if(j!=null)out.add(j.optString("id"));}return out;}
 public static void before(Object owner){
  try{JSONObject c=(JSONObject)field(owner,"card");String[] names=(String[])field(owner,"labels"),ids=(String[])field(owner,"ids");
   String[] legacy={"영어","수학","과학","사회","역사","지리","국어"},life={"영어","수학","자연","인간","문명","문명·공간","자본주의"};
   if(names.length!=7||ids.length!=7)return;System.arraycopy(current(c)?life:legacy,0,names,0,7);
   if(current(c)&&!ids(c).contains(String.valueOf(field(owner,"subject"))))set(owner,"subject","english");
  }catch(Exception e){android.util.Log.w("MOA863","Life taxonomy preparation failed",e);}
 }
 public static void after(Object owner){
  try{JSONObject c=(JSONObject)field(owner,"card");if(!current(c))return;Set<String> allowed=ids(c);String[] ids=(String[])field(owner,"ids");LinearLayout sheet=(LinearLayout)field(owner,"sheet");
   for(int i=0;i<sheet.getChildCount();i++){View v=sheet.getChildAt(i);if(!(v instanceof HorizontalScrollView))continue;
    HorizontalScrollView h=(HorizontalScrollView)v;if(h.getChildCount()!=1||!(h.getChildAt(0) instanceof LinearLayout))continue;LinearLayout row=(LinearLayout)h.getChildAt(0);if(row.getChildCount()!=ids.length)continue;
    for(int j=0;j<ids.length;j++)row.getChildAt(j).setVisibility(allowed.contains(ids[j])?View.VISIBLE:View.GONE);return;
   }
  }catch(Exception e){android.util.Log.w("MOA863","Life taxonomy projection failed",e);}
 }
}