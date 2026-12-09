package com.juhyeon.familyjournea.myvoice;
/** Shared by Android and real-model host QA, with transcript treated strictly as quoted data. */
public final class OfflineEnglishPrompt {
 private OfflineEnglishPrompt(){}
 static String quote(String s){
  StringBuilder b=new StringBuilder("\"");
  for(int i=0;i<s.length();i++){
   char ch=s.charAt(i);
   if(ch=='"'||ch=='\\')b.append('\\').append(ch);
   else if(ch<32||ch=='<'||ch=='>')b.append(String.format(java.util.Locale.ROOT,"\\u%04x",(int)ch));
   else b.append(ch);
  }
  return b.append('"').toString();
 }
 public static String build(String target,String context){
  return "<|im_start|>system\n"+VoiceExpressionPrompt.LOCAL+"\n<|im_end|>\n<|im_start|>user\nCONTEXT (do not translate): "+quote(context)+"\nTARGET (translate this only): "+quote(target)+"\n<|im_end|>\n<|im_start|>assistant\n";
 }
}
