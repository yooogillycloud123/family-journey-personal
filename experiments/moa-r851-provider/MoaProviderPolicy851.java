package com.juhyeon.familyjournea.ai;
import java.util.Locale;
import java.net.URI;
public final class MoaProviderPolicy851 {
 public static String key(String q){return q==null?"":q.trim().replace('’','\'').replaceAll("\\s+"," ").toLowerCase(Locale.US);}
 public static boolean official(String raw){try{URI u=new URI(raw);return "https".equalsIgnoreCase(u.getScheme())&&"youglish.com".equalsIgnoreCase(u.getHost())&&u.getUserInfo()==null&&(u.getPort()==-1||u.getPort()==443);}catch(Exception e){return false;}}
 public static boolean samePage(String raw,String query){try{if(!official(raw))return false;String[] p=new URI(raw).getPath().split("/",-1);return p.length>=4&&p[1].equals("pronounce")&&key(p[2]).equals(key(query))&&p[3].equals("english");}catch(Exception e){return false;}}
 public static boolean reuse(String old,String q,String url,boolean loading,boolean failed){return !failed&&key(old).equals(key(q))&&(loading||samePage(url,q));}
 public static boolean quota(String t){if(t==null)return false;String n=t.toLowerCase(Locale.US).replaceAll("\\s+"," ");return n.contains("daily search quota has exceeded")||n.contains("daily search quota has been exceeded")||n.contains("daily search limit reached")||n.contains("daily search limit has been reached")||n.contains("daily search quota exceeded")||n.contains("daily search quota has been reached");}
 public static boolean blocked(String day,String last,boolean explicit){return !explicit&&day!=null&&day.equals(last);}
}
