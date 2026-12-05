package com.juhyeon.familyjournea.ai;
import java.util.Locale;
/** Public site continuity only; never resets provider quota or cookies. */
public final class MoaProviderPolicy851 {
 public static final long HOLD_MS=86400000L;
 public static String key(String p){return p==null?"":p.trim().replace('’','\'').replaceAll("\\s+"," ").toLowerCase(Locale.US);}
 public static boolean held(long now,long detected){return detected>0&&(now<detected||now-detected<HOLD_MS);}
 public static boolean same(String first,String second){return key(first).equals(key(second));}
 public static String preferred(long now,long detected){return held(now,detected)?"caption":"youglish";}
 public static final String QUOTA_JS="(function(){if(window.top!==window||location.protocol!=='https:'||location.hostname!=='youglish.com'||!document.body)return false;var t=document.body.innerText||'';return /(?:daily\\s+search\\s+quota\\s+(?:has\\s+been\\s+|has\\s+)?exceeded|daily\\s+search\\s+limit\\s+(?:has\\s+been\\s+|has\\s+)?(?:reached|exceeded)|you\\s+have\\s+(?:reached|exceeded)\\s+(?:your\\s+)?daily\\s+search\\s+(?:quota|limit))/i.test(t);})()";
}
