package com.juhyeon.familyjournea.myvoice;
import java.util.Locale;
final class GalleryModelChoice889 {
 static boolean sol(String s){return s!=null&&s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","").equals("gpt62sol");}
 static String choose(String mode,String selected,String[] slugs,String[] labels){
  if(slugs==null||labels==null||slugs.length!=labels.length)return "";
  for(int i=0;i<slugs.length;i++){
   if(slugs[i]==null||slugs[i].isEmpty())continue;
   if("selected".equals(mode)?slugs[i].equals(selected):(sol(slugs[i])||sol(labels[i])))return slugs[i];
  }return "";
 }
}