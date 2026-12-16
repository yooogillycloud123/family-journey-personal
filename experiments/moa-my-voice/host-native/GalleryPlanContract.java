package com.juhyeon.familyjournea.myvoice;
import java.util.*;
final class GalleryPlanContract {
 static String accountBinding(String client,String subject){
  if(client==null||!client.startsWith("oaiapp_")||subject==null||subject.isEmpty())throw new IllegalArgumentException("PLAN_SHARED_ACCOUNT_INVALID");
  return "moa-gallery-plan-v1\n"+client+"\n"+subject;
 }
 static String exactSol(Collection<String> models){
  for(String slug:models)if(slug.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]","").equals("gpt62sol"))return slug;
  return "";
 }
 static String safeError(String message,boolean beforeInference){
  String m=message==null?"":message;
  if(m.matches("PLAN_[A-Z0-9_]+")||m.equals("MODEL_NOT_AVAILABLE"))return m;
  if(m.contains("HTTP 429")||m.contains("사용량 한도")||m.contains("요청 제한"))return "PLAN_LIMIT";
  if(m.contains("HTTP 401")||m.contains("인증이 만료")||m.contains("계정 연결"))return "PLAN_AUTH_REQUIRED";
  if(m.contains("HTTP 403")||m.contains("권한이 없습니다")||m.contains("권한이 해제"))return "PLAN_NOT_ELIGIBLE";
  if(m.contains("HTTP 503"))return "PLAN_TEMPORARY";
  java.util.regex.Matcher h=java.util.regex.Pattern.compile("\\bHTTP[ _]([45][0-9]{2})\\b").matcher(m);if(h.find())return "HTTP_"+h.group(1);
  return beforeInference?"PLAN_SHARED_PREFLIGHT_FAILED":"RESPONSE_UNKNOWN";
 }
}
