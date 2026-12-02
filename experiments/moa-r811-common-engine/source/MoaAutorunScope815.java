package com.juhyeon.familyjournea.ai;

import android.content.Context;
import android.content.SharedPreferences;

/** Isolated scope persistence candidate. No media access, no network and no automatic activation.
 * Only a future trusted native consent UI may call approve; scope must be checked against
 * the existing canonical registered-media store separately on every lease and write.
 */
final class MoaAutorunScope815 {
 private static final String PREF="moa_external_autorun815_media_v2_private";
 private static final Object LOCK=new Object();
 private static boolean failClosed=false;
 private final SharedPreferences p;
 MoaAutorunScope815(Context c){p=c.getApplicationContext().getSharedPreferences(PREF,Context.MODE_PRIVATE);}
 static final class Grant {
  final long epoch; final String provider; final boolean enabled;
  Grant(long e,String v,boolean on){epoch=e;provider=v;enabled=on;}
 }
 private static boolean known(String v){return "claude".equals(v)||"chatgpt".equals(v);}
 Grant snapshot(){synchronized(LOCK){return new Grant(p.getLong("epoch",0L),p.getString("provider",""),!failClosed&&p.getBoolean("enabled",false));}}
 Grant approve(String provider,boolean explicitScopeConsent,boolean acceptedUsage,boolean verifiedExecution){synchronized(LOCK){
  if(!known(provider)||!explicitScopeConsent||!acceptedUsage||!verifiedExecution)throw new SecurityException("AUTORUN_APPROVAL_REQUIRED");
  return recordPilotConsent(provider,explicitScopeConsent,acceptedUsage);
 }}
 // Records explicit user opt-in only, not provider readiness. Server must independently enforce pilot mode.
 Grant recordPilotConsent(String provider,boolean explicitScopeConsent,boolean acceptedUsage){synchronized(LOCK){
  if(!"claude".equals(provider)||!explicitScopeConsent||!acceptedUsage)throw new SecurityException("AUTORUN_APPROVAL_REQUIRED");
  Grant old=snapshot();long epoch=Math.addExact(old.epoch,1L);
  failClosed=true;
  if(!p.edit().putLong("epoch",epoch).putString("provider",provider).putBoolean("enabled",true).commit())throw new IllegalStateException("AUTORUN_SCOPE_WRITE_FAILED");
  failClosed=false;return snapshot();
 }}
 void revoke(){synchronized(LOCK){
  failClosed=true;
  Grant old=snapshot();long epoch=Math.addExact(old.epoch,1L);
  if(!p.edit().putLong("epoch",epoch).putString("provider","").putBoolean("enabled",false).commit())throw new IllegalStateException("AUTORUN_SCOPE_WRITE_FAILED");
 }}
 boolean permits(Grant g,String provider){synchronized(LOCK){
  Grant now=snapshot();return g!=null&&g.enabled&&now.enabled&&known(provider)&&provider.equals(g.provider)&&provider.equals(now.provider)&&g.epoch==now.epoch;
 }}
}
