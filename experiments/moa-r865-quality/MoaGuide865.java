package com.juhyeon.familyjournea.ai;
public final class MoaGuide865 {
 public final String kind,source,explanation;
 private MoaGuide865(String k,String s,String e){kind=k;source=s;explanation=e;}
 public static MoaGuide865 parse(String pattern,String reading,String story,String question){
  if(pattern==null||pattern.length()>500)return null;
  String[] a=pattern.trim().split("\\r?\\n",3);if(a.length!=3)return null;
  String k=a[0].trim(),src=a[1].trim(),exp=a[2].trim(),text;
  switch(k){case "[R865:READ]":text=reading;break;case "[R865:STORY]":text=story;break;case "[R865:ASK]":text=question;break;default:return null;}
  if(src.length()<6||exp.length()<10||text==null||!text.contains(src))return null;
  int from=text.indexOf(src),end=from+src.length();
  if(from>0&&!Character.isWhitespace(text.charAt(from-1)))return null;
  if(end<text.length()&&!Character.isWhitespace(text.charAt(end)))return null;
  return new MoaGuide865(k.substring(6,k.length()-1),src,exp);
 }
 public boolean forTab(String tab){return "ASK".equals(kind)||("독해".equals(tab)&&"READ".equals(kind))||("이야기".equals(tab)&&"STORY".equals(kind));}
}
