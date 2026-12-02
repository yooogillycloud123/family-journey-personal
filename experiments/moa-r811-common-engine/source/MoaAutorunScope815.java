package com.juhyeon.familyjournea.ai;

import android.content.Context;
import android.content.SharedPreferences;

/** Isolated scope persistence candidate. No media access, no network and no automatic activation.
 * Only a future trusted native consent UI may call approve; scope must be checked against
 * the existing canonical registered-media store separately on every lease and write.
 */
final class MoaAutorunScope815 {
 private static final String PREF="moa_external_autorun815_private";
 private final SharedPreferences p;
 MoaAutorunScope815(Context c){p=c.getApplicationContext().getSharedPreferences(PREF,Context.MODE_PRIVATE);}
 static final class Grant {
  final long epoch; final String provider; final boolean enabled;
  Grant(long e,String v,boolean on){epoch=e;provider=v;enabled=on;}
 }
 private static boolean known(String v){return "claude".equals(v)||"chatgpt".equals(v);}
 synchronized Grant snapshot(){return new Grant(p.getLong("epoch",0L),p.getString("provider",""),p.getBoolean("enabled",false));}
 synchronized Grant approve(String provider,boolean explicitScopeConsent,boolean acceptedUsage,boolean verifiedExecution){
  if(!known(provider)||!explicitScopeConsent||!acceptedUsage||!verifiedExecution)throw new SecurityException("AUTORUN_APPROVAL_REQUIRED");
  Grant old=snapshot();long epoch=Math.addExact(old.epoch,1L);
  if(!p.edit().putLong("epoch",epoch).putString("provider",provider).putBoolean("enabled",true).commit())throw new IllegalStateException("AUTORUN_SCOPE_WRITE_FAILED");
  return snapshot();
 }
 synchronized void revoke(){
  Grant old=snapshot();long epoch=Math.addExact(old.epoch,1L);
  if(!p.edit().putLong("epoch",epoch).putString("provider","").putBoolean("enabled",false).commit())throw new IllegalStateException("AUTORUN_SCOPE_WRITE_FAILED");
 }
 synchronized boolean permits(Grant g,String provider){
  Grant now=snapshot();return g!=null&&g.enabled&&now.enabled&&known(provider)&&provider.equals(g.provider)&&provider.equals(now.provider)&&g.epoch==now.epoch;
 }
}
