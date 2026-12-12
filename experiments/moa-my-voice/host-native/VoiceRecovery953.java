package com.juhyeon.familyjournea.myvoice;
import android.content.*;import org.json.*;
final class VoiceRecovery953{
 static final int MAX_SAFE=6;
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("myvoice_recovery953",0);}
 static boolean safeCode(String code){return "PLAN_SHARED_ENGINE_UNAVAILABLE".equals(code)||"PLAN_SHARED_PREFLIGHT_FAILED".equals(code)||"PLAN_ENGINE_BUSY".equals(code);}
 static boolean preSend(JSONObject j){return j.has("sendStarted933")&&!j.optBoolean("sendStarted933");}
 static long delay(int n){return new long[]{5000L,15000L,45000L,120000L,300000L,900000L}[Math.max(0,Math.min(5,n-1))];}
 static boolean authorized(Context c,JSONObject j,String a){return !a.isEmpty()&&a.equals(j.optString("account"))&&j.optBoolean("auto")&&HostGptInbox.authorized(c,j);}
 static boolean opted(Context c,String a){SharedPreferences p=prefs(c);return !a.isEmpty()&&a.equals(new HostPlan(c).readyAccount())&&a.equals(p.getString("account",""))&&HostGptInbox.automatic(c)&&p.getLong("epoch",-1)==HostGptInbox.prefs(c).getLong("since",0)&&p.getBoolean("ambiguous",false);}
 static boolean setOpted(Context c,String a,boolean on){if(!on)return prefs(c).edit().remove("account").remove("epoch").remove("ambiguous").commit();return !a.isEmpty()&&a.equals(new HostPlan(c).readyAccount())&&HostGptInbox.automatic(c)&&prefs(c).edit().putString("account",a).putLong("epoch",HostGptInbox.prefs(c).getLong("since",0)).putBoolean("ambiguous",true).commit();}
 static boolean mayRecover(Context c,JSONObject j,String a){if(!authorized(c,j,a))return false;String stage=j.optString("stage"),code=j.optString("error");if("blocked".equals(stage)&&safeCode(code)&&preSend(j)&&!j.has("safeFailures953"))return true;return "uncertain".equals(stage)&&"RESPONSE_UNKNOWN".equals(code)&&!j.optBoolean("replayUsed953")&&opted(c,a);}
 static long accountDue(Context c,String a){SharedPreferences p=prefs(c);return a.equals(p.getString("waitAccount",""))?p.getLong("waitUntil",0):0;}
 static void accountFailed(Context c,String a){SharedPreferences p=prefs(c);int n=a.equals(p.getString("waitAccount",""))?Math.min(MAX_SAFE,p.getInt("waitCount",0)+1):1;p.edit().putString("waitAccount",a).putInt("waitCount",n).putLong("waitUntil",System.currentTimeMillis()+delay(n)).apply();}
 static void accountReady(Context c){prefs(c).edit().remove("waitAccount").remove("waitCount").remove("waitUntil").apply();}
}
