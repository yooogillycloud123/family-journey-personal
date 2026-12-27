package com.juhyeon.familyjournea.myvoice;
import org.json.*;
import java.util.*;
public final class VoiceRollback1013Test {
 static void yes(boolean b,String label){if(!b)throw new AssertionError(label);}
 public static void main(String[] args)throws Exception{
  JSONObject fresh=new JSONObject().put("text","엄마 여기 봐.\n응, 보고 있어.\n아빠도 봐.");
  yes(!VoiceRollback1013.resumeExisting(fresh),"fresh multi speaker full generation");
  JSONObject failed=new JSONObject(fresh.toString()).put("error","RESPONSE_UNKNOWN").put("repair1007",true);
  yes(!VoiceRollback1013.resumeExisting(failed),"no accepted legacy data");
  JSONObject empty=new JSONObject(failed.toString()).put("parts1007",new JSONArray().put(new JSONObject().put("coreFlip1009",true)));
  String before=empty.toString();
  yes(!VoiceRollback1013.resumeExisting(empty)&&before.equals(empty.toString()),"empty journal no mutation");
  JSONObject core=new JSONObject().put("korean","엄마 여기 봐.").put("spoken","Mom, look over here.");
  JSONObject saved=new JSONObject(failed.toString()).put("parts1007",new JSONArray().put(new JSONObject().put("core",core).put("detailDone",false)));
  before=saved.toString();
  yes(VoiceRollback1013.resumeExisting(saved)&&before.equals(saved.toString()),"accepted checkpoint preserved");
  VoiceRepair1007.Step step=VoiceRepair1007.next(saved);
  yes(step.detail&&step.index==0&&step.target.equals("엄마 여기 봐."),"resume detail not resend accepted core");
  JSONObject published=new JSONObject(saved.toString());published.getJSONArray("parts1007").getJSONObject(0).put("published1009","digest");
  yes(VoiceRollback1013.resumeExisting(published),"published checkpoint kept");
  yes(VoiceRollback1013.resumeExisting(new JSONObject(failed.toString()).put("parts1007","malformed")),"malformed journal not discarded");
  StringBuilder longText=new StringBuilder();for(int i=0;i<29;i++)longText.append("문장 ").append(i).append("\n");
  List<String> chunks=VoiceQueueChunks.split(longText.toString());
  yes(chunks.size()==3&&HostStudy.lines(String.join("\n",chunks)).size()==29,"29 source lines preserved by queue");
  yes(VoiceExpressionPrompt.CLOUD.contains("MOA Living English V4")&&VoiceExpressionPrompt.CLOUD.contains("self-repair"),"current prompt retained");
  System.out.println("R1013_PARTIAL_ROLLBACK_FIXTURE_PASS");
 }
}
