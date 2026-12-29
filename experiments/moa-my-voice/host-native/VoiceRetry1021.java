package com.juhyeon.familyjournea.myvoice;
import org.json.*;
import java.util.*;

/** Explicit, account-authorized recovery for a failed child job only. */
final class VoiceRetry1021 {
 private static final Set<String> REASONS=new HashSet<>(Arrays.asList("CARD_JSON","CARD_COUNT","CARD_KEYS","CARD_FIELD","CARD_LANGUAGE","CARD_SOURCE","CARD_TRANSLATION","RECOVERY_DETAIL_FORMAT","RECOVERY_DETAIL_INVALID","RECOVERY_CORE_INVALID","INVALID_CARD","INVALID_CARD_LANGUAGE","INVALID_CARD_TRANSLATION"));
 static String reason(Throwable e){
  String found="";
  for(Throwable t=e;t!=null;t=t.getCause()){
   String s=t.getMessage();
   if(REASONS.contains(s))found=s;
   else if(t instanceof JSONException)found="CARD_JSON";
   if(t.getCause()==t)break;
  }return found;
 }
 static boolean validationError(String e){return REASONS.contains(e);}
 static void prepare(JSONObject job)throws JSONException{
  String error=job.optString("error");
  if(!validationError(error))return;
  String diag=job.optString("diagnostic949"),detail=error;
  String kind=diag.replaceFirst("^(AFTER_SEND_GATE_|PREFLIGHT_)","").replaceFirst("_(UNLOCKED|LOCKED)$","");
  if(REASONS.contains(kind))detail=kind;
  job.put("repair1007",true).put("approvedRetry1021",true).put("validationReason1021",detail);
 }
 static String instruction(JSONObject job,boolean detail){
  if(!job.optBoolean("approvedRetry1021"))return "";
  String reason=job.optString("validationReason1021");
  String base=" This is an explicitly approved retry of one failed recording segment, not a new recording. Keep the full existing teaching contract and exact target; never add, omit, or alter the quoted Korean. ";
  if(detail)return base+"Return one JSON object with lessons only; all lesson sources must be exact contiguous excerpts of the supplied spoken text. Do not replace the accepted body.";
  String specific="";
  if("CARD_COUNT".equals(reason)||"CARD_SOURCE".equals(reason))specific=" Exactly one card with the verbatim target as korean; context is not another target.";
  else if("CARD_LANGUAGE".equals(reason)||"INVALID_CARD_LANGUAGE".equals(reason))specific=" For number-only or code-like utterances, express the actually spoken numbers or characters using English words without adding facts, units or currency. No Hangul in spoken or written.";
  else if("CARD_TRANSLATION".equals(reason)||"INVALID_CARD_TRANSLATION".equals(reason))specific=" Include both questionKo and answerKo as nonempty Korean practice translations.";
  else if("CARD_KEYS".equals(reason)||"CARD_FIELD".equals(reason))specific=" Include all required named nonempty string fields, no extra fields, and no field longer than 3000 characters.";
  else if("CARD_JSON".equals(reason))specific=" Return strict JSON without fences, comments, or prose.";
  return base+"Return exactly one JSON array item with all required fields. For number-only utterances use English number words, preserving the actual value or digit sequence. No invented currency, labels or context."+specific;
 }
}
