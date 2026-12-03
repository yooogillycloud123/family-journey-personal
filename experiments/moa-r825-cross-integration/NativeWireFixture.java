package com.juhyeon.familyjournea.ai;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;
public final class NativeWireFixture {
 static final String PNG="iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jhB8AAAAASUVORK5CYII=";
 static class Adapter implements MoaRelaySession.LocalAdapter {
  final boolean auto;final String provider;final int limit;final String window=UUID.randomUUID().toString();final String epoch="82542";
  volatile boolean on=true;int count;JSONObject lease;boolean submitted;
  Adapter(String mode,String p,int n){auto=mode.equals("auto");provider=p;limit=n;}
  public boolean ready(){return on;}
  public boolean allows(String p){return on&&provider.equals(p);}
  public boolean allowsAutorun(){return auto&&on;}
  public String autorunEpoch(){return epoch;}
  public String semiWindow825(){return auto?"":window;}
  public String semiProvider825(){return auto?"":provider;}
  public long semiRemaining825(){return on?120000:0;}
  public int authorizedPendingCount(){return limit;}
  public void revoke(){on=false;}
  static JSONObject error(String c){return new JSONObject().put("status","error").put("code",c);}
  public JSONObject call(String p,String m,JSONObject a)throws Exception{
   if(!allows(p))return error("CONSENT_REQUIRED_PROVIDER");
   if(m.equals("claimLearningJob")){
    if(lease!=null)return error("LEASE_INFLIGHT");
    if(count>=limit)return new JSONObject().put("status","empty");
    lease=new JSONObject().put("id",UUID.randomUUID().toString()).put("revision","a".repeat(64)).put("lease",UUID.randomUUID().toString());
    String hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Base64.getDecoder().decode(PNG)));
    JSONObject img=new JSONObject().put("mimeType","image/png").put("data",PNG);
    JSONObject media=new JSONObject().put("kind","photo").put("consent",true).put("originalSha256",hash).put("images",new JSONArray().put(img));
    return new JSONObject(lease.toString()).put("status","leased").put("media",media);
   }
   if(lease==null)return error("LEASE_MISMATCH");
   for(String k:new String[]{"id","revision","lease"})if(!lease.getString(k).equals(a.optString(k)))return error("LEASE_MISMATCH");
   if(m.equals("submitLearningCard")){submitted=true;return new JSONObject().put("status","ready").put("id",lease.getString("id")).put("revision",lease.getString("revision")).put("localWriteVerified",false);}
   if(!m.equals("commitLearningCard")||!submitted)return error("NOT_READY");
   JSONObject result=new JSONObject().put("status","committed").put("id",lease.getString("id")).put("revision",lease.getString("revision")).put("localWriteVerified",true).put("resultHash","c".repeat(64));
   count++;lease=null;submitted=false;return result;
  }
 }
 public static void main(String[] args)throws Exception{
  Adapter a=new Adapter(args[0],args[1],Integer.parseInt(args[2]));
  CountDownLatch done=new CountDownLatch(1);
  MoaRelaySession s=new MoaRelaySession(a,code->{System.err.println("NATIVE_STATUS "+code);if("SESSION_STOPPED".equals(code))done.countDown();});
  s.start("fixture",new MoaRelayCredential());
  if(!done.await(70,TimeUnit.SECONDS))throw new AssertionError("fixture timeout");
  System.err.println("NATIVE_FIXTURE_COMMITS "+a.count);
 }
}
