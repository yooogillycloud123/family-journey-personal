package com.juhyeon.familyjournea.myvoice;
import org.json.*;
/** New/empty jobs use the Dec 15 full generation path. Already accepted
 * recovery checkpoints must keep their exact context and must not be resent. */
final class VoiceRollback1013 {
 static boolean resumeExisting(JSONObject job){
  if(!job.optBoolean("repair1007"))return false;
  if(job.optBoolean("approvedRetry1021"))return true;
  JSONArray rows=job.optJSONArray("parts1007");
  if(rows==null)return job.has("parts1007"); // malformed journal: fail closed
  for(int i=0;i<rows.length();i++){
   JSONObject row=rows.optJSONObject(i);
   if(row==null||row.has("core")||row.optBoolean("detailDone")||row.has("published1009"))return true;
  }
  return false;
 }
}
