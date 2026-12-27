package com.juhyeon.familyjournea.myvoice;
import android.content.*;
import android.net.Uri;
import android.security.keystore.*;
import android.util.Base64;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.RSAPublicKeySpec;
import java.math.BigInteger;
import java.util.*;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;

/** Java-only port of the existing official plan authentication. No API key fallback. */
public final class HostPlan {
 private static final String ISSUER="https://auth.openai.com",RESOURCE="https://api.openai.com/v1",ALIAS="moa_myvoice_host_plan_v1";
 private static final String SCOPE="openid profile email offline_access resource.invoke chatgpt.tokens.use.direct";
 private static final Object LOCK=new Object();
 private final Context ctx; private final SharedPreferences p;
 public HostPlan(Context c){ctx=c.getApplicationContext();p=ctx.getSharedPreferences("myvoice_host_plan_v1",0);}
 static String enc(byte[] b){return Base64.encodeToString(b,Base64.URL_SAFE|Base64.NO_WRAP|Base64.NO_PADDING);}
 static byte[] dec(String s){return Base64.decode(s,Base64.URL_SAFE|Base64.NO_WRAP|Base64.NO_PADDING);}
 static String rnd(){byte[] b=new byte[32];new SecureRandom().nextBytes(b);return enc(b);}
 static String form(String... v)throws Exception{StringBuilder b=new StringBuilder();for(int i=0;i<v.length;i+=2){if(i>0)b.append('&');b.append(URLEncoder.encode(v[i],"UTF-8")).append('=').append(URLEncoder.encode(v[i+1],"UTF-8"));}return b.toString();}
 static void require(boolean ok,String why)throws IOException{if(!ok)throw new IOException(why);}
 static String read(InputStream in,int max)throws IOException{if(in==null)return "";try(InputStream x=in;ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];for(int n;(n=x.read(b))!=-1;){if(out.size()+n>max)throw new IOException("RESPONSE_LIMIT");out.write(b,0,n);}return new String(out.toByteArray(),StandardCharsets.UTF_8);}}
 static HttpURLConnection open(String url,String token,String body,String type)throws Exception{
  URL u=new URL(url);require("https".equals(u.getProtocol())&&Arrays.asList("auth.openai.com","api.openai.com").contains(u.getHost()),"ENDPOINT_DENIED");
  HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setInstanceFollowRedirects(false);c.setConnectTimeout(15000);c.setReadTimeout(url.endsWith("/responses")?VoiceTransport1009.timeout(120000):120000);
  if(token!=null)c.setRequestProperty("Authorization","Bearer "+token);
  if(body!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type",type);try(OutputStream o=c.getOutputStream()){o.write(body.getBytes(StandardCharsets.UTF_8));}}
  return c;
 }
 static JSONObject json(String u,String token,String body,String type)throws Exception{HttpURLConnection c=open(u,token,body,type);try{int n=c.getResponseCode();require(n>=200&&n<300,"HTTP_"+n);return new JSONObject(read(c.getInputStream(),2000000));}finally{c.disconnect();}}
 SecretKey key()throws Exception{KeyStore k=KeyStore.getInstance("AndroidKeyStore");k.load(null);Key old=k.getKey(ALIAS,null);if(old instanceof SecretKey)return(SecretKey)old;KeyGenerator g=KeyGenerator.getInstance("AES","AndroidKeyStore");g.init(new KeyGenParameterSpec.Builder(ALIAS,KeyProperties.PURPOSE_ENCRYPT|KeyProperties.PURPOSE_DECRYPT).setBlockModes("GCM").setEncryptionPaddings("NoPadding").build());return g.generateKey();}
 void save(JSONObject o)throws Exception{Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.ENCRYPT_MODE,key());require(p.edit().putString("credential",enc(c.getIV())+"."+enc(c.doFinal(o.toString().getBytes(StandardCharsets.UTF_8)))).commit(),"SAVE_FAILED");}
 JSONObject load()throws Exception{String s=p.getString("credential",null);require(s!=null,"SIGN_IN_REQUIRED");String[] a=s.split("\\.");require(a.length==2,"AUTH_STORAGE");Cipher c=Cipher.getInstance("AES/GCM/NoPadding");c.init(Cipher.DECRYPT_MODE,key(),new GCMParameterSpec(128,dec(a[0])));return new JSONObject(new String(c.doFinal(dec(a[1])),StandardCharsets.UTF_8));}
 static boolean allowed(JSONObject o){Set<String>s=new HashSet<>(Arrays.asList(o.optString("scope").split(" ")));return s.contains("resource.invoke")&&s.contains("chatgpt.tokens.use.direct");}
 String verify(String jwt,String client,String nonce)throws Exception{
  String[] a=jwt.split("\\.");require(a.length==3,"ID_TOKEN");JSONObject h=new JSONObject(new String(dec(a[0]),StandardCharsets.UTF_8)),v=new JSONObject(new String(dec(a[1]),StandardCharsets.UTF_8));require("RS256".equals(h.optString("alg")),"ID_ALG");
  JSONObject config=json(ISSUER+"/.well-known/openid-configuration",null,null,null);require(ISSUER.equals(config.getString("issuer")),"ISSUER");String jwks=config.getString("jwks_uri");require("auth.openai.com".equals(new URL(jwks).getHost()),"JWKS_HOST");
  JSONArray keys=json(jwks,null,null,null).getJSONArray("keys");JSONObject k=null;for(int i=0;i<keys.length();i++){JSONObject x=keys.getJSONObject(i);if(h.optString("kid").equals(x.optString("kid"))&&"RSA".equals(x.optString("kty")))k=x;}
  require(k!=null,"KEY_MISSING");PublicKey pub=KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(new BigInteger(1,dec(k.getString("n"))),new BigInteger(1,dec(k.getString("e")))));
  Signature sig=Signature.getInstance("SHA256withRSA");sig.initVerify(pub);sig.update((a[0]+"."+a[1]).getBytes(StandardCharsets.US_ASCII));require(sig.verify(dec(a[2])),"ID_SIGNATURE");
  Object aud=v.get("aud");boolean ok=client.equals(aud);if(aud instanceof JSONArray){JSONArray ar=(JSONArray)aud;for(int i=0;i<ar.length();i++)if(client.equals(ar.getString(i)))ok=true;if(ar.length()>1)ok=ok&&client.equals(v.optString("azp"));}
  require(ok&&ISSUER.equals(v.getString("iss"))&&nonce.equals(v.getString("nonce"))&&v.getLong("exp")>System.currentTimeMillis()/1000&&!v.getString("sub").isEmpty(),"ID_CLAIMS");return v.getString("sub");
 }
 public boolean signIn()throws Exception{synchronized(LOCK){
  JSONObject old=p.contains("credential")?load():null;pause();String host=p.getString("host",null);if(host==null){host="urn:uuid:"+UUID.randomUUID();require(p.edit().putString("host",host).commit(),"SAVE_HOST");}
  String state=rnd(),nonce=rnd(),verifier=rnd(),challenge=enc(MessageDigest.getInstance("SHA-256").digest(verifier.getBytes(StandardCharsets.US_ASCII)));
  try(ServerSocket server=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"))){
   String redirect="http://127.0.0.1:"+server.getLocalPort()+"/auth/callback";
   String query=form("client_id",old==null?"dynamic_agent_client":old.getString("client_id"),"ext_agent_host_id",host,"response_type","code","redirect_uri",redirect,"scope",SCOPE,"resource",RESOURCE,"state",state,"nonce",nonce,"code_challenge_method","S256","code_challenge",challenge)+(old==null?"&agent_name_hint=MOA%20My%20Voice":"");
   ctx.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(ISSUER+"/api/accounts/authorize?"+query)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
   Uri cb=null;long deadline=android.os.SystemClock.elapsedRealtime()+180000;
   while(cb==null&&android.os.SystemClock.elapsedRealtime()<deadline){
    server.setSoTimeout((int)Math.max(1,deadline-android.os.SystemClock.elapsedRealtime()));
    try(Socket s=server.accept()){s.setSoTimeout(5000);try{
      InputStream in=s.getInputStream();ByteArrayOutputStream line=new ByteArrayOutputStream();for(int ch;(ch=in.read())!=-1&&ch!='\n';){if(line.size()>=16384)throw new IOException("CALLBACK_SIZE");line.write(ch);}
      String[] row=new String(line.toByteArray(),StandardCharsets.US_ASCII).trim().split(" ");Uri u=row.length==3&&"GET".equals(row[0])&&row[1].startsWith("/")?Uri.parse("http://127.0.0.1"+row[1]):null;
      boolean valid=u!=null&&"/auth/callback".equals(u.getPath())&&state.equals(u.getQueryParameter("state"));
      if(valid)cb=u;String body=valid?"Return to MOA. Authorization is being checked.":"Invalid callback.";
      byte[] bytes=body.getBytes(StandardCharsets.UTF_8);s.getOutputStream().write(("HTTP/1.1 "+(valid?"200 OK":"400 Bad Request")+"\r\nContent-Type: text/plain\r\nCache-Control: no-store\r\nContent-Length: "+bytes.length+"\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));s.getOutputStream().write(bytes);
    }catch(IOException ignored){}}
   }
   require(cb!=null&&cb.getQueryParameter("error")==null,"AUTH_DENIED");String client=cb.getQueryParameter("client_id");if(client==null&&old!=null)client=old.getString("client_id");require(client!=null&&client.startsWith("oaiapp_")&&(old==null||client.equals(old.getString("client_id"))),"CLIENT_ID");
   String code=cb.getQueryParameter("code");require(code!=null&&!code.isEmpty(),"AUTH_CODE");
   JSONObject o=json(ISSUER+"/api/accounts/oauth/token",null,form("grant_type","authorization_code","client_id",client,"code",code,"code_verifier",verifier,"redirect_uri",redirect,"resource",RESOURCE),"application/x-www-form-urlencoded");
   String sub=verify(o.getString("id_token"),client,nonce);require(old==null||sub.equals(old.getString("subject")),"ACCOUNT_CHANGED");
   o.put("client_id",client).put("subject",sub).put("expires_at",System.currentTimeMillis()+o.getLong("expires_in")*1000);save(o);return allowed(o);
  }
 }}
 boolean galleryRoute(){return !"legacy".equals(p.getString("voice_route889","gallery"));}
 public String reuseGallery()throws Exception{String a=GalleryPlanBridge.account(ctx);if(!galleryRoute()){pause();p.edit().putString("voice_route889","gallery").commit();}if(chosenModel().isEmpty()){JSONArray list=GalleryPlanBridge.models(ctx);ArrayList<String> slugs=new ArrayList<>();for(int i=0;i<list.length();i++)slugs.add(list.getJSONObject(i).getString("slug"));String sol=GalleryPlanContract.exactSol(slugs);if(!sol.isEmpty())chooseModel(sol);}return a;}
 public boolean legacySignIn()throws Exception{pause();p.edit().putString("voice_route889","legacy").commit();return signIn();}
 String readyAccount(){String a=p.getString("plan_only_account","");return !a.isEmpty()&&verified(a)&&!chosenModel().isEmpty()?a:"";}
 public String account()throws Exception{if(galleryRoute())return GalleryPlanBridge.account(ctx);synchronized(LOCK){JSONObject o=load();require(allowed(o),"PLAN_SCOPE_REQUIRED");return HostStudy.hash(o.getString("subject"));}}
 public boolean confirmed(String a){return a.equals(p.getString("plan_only_account",null))&&p.getBoolean("owner_confirmed_no_credits_cap_v2",false);}
 public boolean verified(String a){return confirmed(a)&&a.equals(p.getString("synthetic_probe_account_v2",null));}
 public String chosenModel(){return p.getString(galleryRoute()?"gallery_model889":"selected_model_v2","");}
 public void chooseModel(String m){p.edit().putString(galleryRoute()?"gallery_model889":"selected_model_v2",m).remove("synthetic_probe_account_v2").commit();}
 public void probe()throws Exception{String a=account(),m=chosenModel();require(confirmed(a)&&!m.isEmpty(),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");String sample="잠깐만 기다려 줘.";HostStudy.validateCloud(generate(a,m,sample),sample);require(confirmed(a),"PLAN_PAUSED");require(p.edit().putString("synthetic_probe_account_v2",a).commit(),"SAVE_FAILED");}
 public void confirm()throws Exception{synchronized(LOCK){require(p.edit().putString("plan_only_account",account()).putBoolean("owner_confirmed_no_credits_cap_v2",true).remove("synthetic_probe_account_v2").commit(),"CONFIRM_FAILED");}}
 public void pause(){p.edit().remove("plan_only_account").remove("owner_confirmed_no_credits_cap_v2").remove("synthetic_probe_account_v2").commit();}
 public void signOut(){pause();if(!galleryRoute())synchronized(LOCK){p.edit().remove("credential").commit();}}
 String token(String a)throws Exception{synchronized(LOCK){JSONObject o=load();require(allowed(o)&&a.equals(HostStudy.hash(o.getString("subject"))),"ACCOUNT_CHANGED");
  if(o.getLong("expires_at")<System.currentTimeMillis()+60000){JSONObject n=json(ISSUER+"/api/accounts/oauth/token",null,form("grant_type","refresh_token","client_id",o.getString("client_id"),"refresh_token",o.getString("refresh_token"),"resource",RESOURCE),"application/x-www-form-urlencoded");
   o.put("access_token",n.getString("access_token")).put("expires_at",System.currentTimeMillis()+n.getLong("expires_in")*1000);if(n.has("refresh_token"))o.put("refresh_token",n.getString("refresh_token"));if(n.has("scope"))o.put("scope",n.getString("scope"));save(o);require(allowed(o),"PLAN_SCOPE_REQUIRED");}
  return o.getString("access_token");
 }}
 public JSONArray models()throws Exception{return galleryRoute()?GalleryPlanBridge.models(ctx):models(token(account()));}
 JSONArray models(String t)throws Exception{JSONArray a=json(RESOURCE+"/models",t,null,null).getJSONArray("models"),r=new JSONArray();for(int i=0;i<a.length();i++){JSONObject m=a.getJSONObject(i);if("list".equals(m.optString("visibility")))r.put(m);}return r;}
 static String errorCode(int http,JSONObject e){JSONObject v=e==null?null:e.optJSONObject("error");if(v==null&&e!=null&&e.optJSONObject("response")!=null)v=e.optJSONObject("response").optJSONObject("error");String c=v==null?(e==null?"":e.optString("code")):v.optString("code");
  if("subscription_sharing_usage_limit_exceeded".equals(c)||http==429)return "PLAN_LIMIT";
  if("subscription_sharing_usage_unavailable".equals(c)||"subscription_sharing_user_unavailable".equals(c)||http==503)return "PLAN_TEMPORARY";
  if("subscription_sharing_user_not_eligible".equals(c))return "PLAN_NOT_ELIGIBLE";
  return http==0?"RESPONSE_UNKNOWN":"HTTP_"+http;
 }
 interface SendGate{void check()throws Exception;}
 public String generate(String a,String m,String text)throws Exception{return generate(a,m,text,()->{});}
 String generate(String a,String m,String text,SendGate gate)throws Exception{
  require(confirmed(a),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");require(!text.trim().isEmpty()&&text.length()<=12000,"TEXT_LIMIT");if(galleryRoute())return GalleryPlanBridge.generate(ctx,a,m,text,()->{require(confirmed(a),"PLAN_PAUSED");gate.check();});require(account().equals(a),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");String t=token(a);JSONArray models=models(t);boolean allowed=false;for(int i=0;i<models.length();i++)if(m.equals(models.getJSONObject(i).optString("slug")))allowed=true;require(allowed,"MODEL_NOT_AVAILABLE");require(confirmed(a),"PLAN_PAUSED");
  String instruction=VoiceExpressionPrompt.CLOUD;
  JSONObject body=new JSONObject().put("model",m).put("store",false).put("stream",true).put("instructions",instruction).put("input",new JSONArray().put(new JSONObject().put("role","user").put("content",text)));
  gate.check();require(confirmed(a),"PLAN_PAUSED");
  HttpURLConnection c=open(RESOURCE+"/responses",t,body.toString(),"application/json");
  try{int n=c.getResponseCode();if(n<200||n>=300){JSONObject e=null;try{e=new JSONObject(read(c.getErrorStream(),65536));}catch(Exception ignored){}String code=errorCode(n,e);if("PLAN_LIMIT".equals(code))pause();throw new IOException(code);}
   StringBuilder result=new StringBuilder(),event=new StringBuilder();boolean complete=false;
   try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8))){
    for(String line;(line=r.readLine())!=null;){if(Thread.currentThread().isInterrupted())throw new IOException("RESPONSE_UNKNOWN");if(line.startsWith("data:")){if(event.length()>0)event.append('\n');event.append(line.substring(5).trim());require(event.length()<=500000,"EVENT_LIMIT");}
     else if(line.isEmpty()&&event.length()>0){String raw=event.toString();event.setLength(0);if("[DONE]".equals(raw))continue;JSONObject e=new JSONObject(raw);String type=e.optString("type");if("response.output_text.delta".equals(type)){require(!complete,"STREAM_ORDER");result.append(e.getString("delta"));require(result.length()<=500000,"RESPONSE_LIMIT");}
      else if("response.completed".equals(type)){JSONObject response=e.optJSONObject("response");require(response!=null&&"completed".equals(response.optString("status")),"INCOMPLETE_RESPONSE");complete=true;}
      else if(Arrays.asList("response.failed","response.incomplete","error").contains(type)){String code=errorCode(0,e);if("PLAN_LIMIT".equals(code))pause();throw new IOException(code);}
     }
    }
   }require(complete,"INCOMPLETE_RESPONSE");return result.toString();
  }finally{c.disconnect();}
 }
 String generate(String a,String m,String text,String custom,SendGate gate)throws Exception{
  require(confirmed(a),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");require(!text.trim().isEmpty()&&text.length()<=(custom==null?12000:40000),"TEXT_LIMIT");if(galleryRoute())return GalleryPlanBridge.generate(ctx,a,m,text,custom,()->{require(confirmed(a),"PLAN_PAUSED");gate.check();});require(account().equals(a),"PLAN_SETTINGS_CONFIRMATION_REQUIRED");String t=token(a);JSONArray models=models(t);boolean allowed=false;for(int i=0;i<models.length();i++)if(m.equals(models.getJSONObject(i).optString("slug")))allowed=true;require(allowed,"MODEL_NOT_AVAILABLE");require(confirmed(a),"PLAN_PAUSED");
  String instruction=custom==null?VoiceExpressionPrompt.CLOUD:custom;
  JSONObject body=new JSONObject().put("model",m).put("store",false).put("stream",VoiceTransport1009.stream()).put("instructions",instruction).put("input",new JSONArray().put(new JSONObject().put("role","user").put("content",text)));
  gate.check();require(confirmed(a),"PLAN_PAUSED");
  HttpURLConnection c=open(RESOURCE+"/responses",t,body.toString(),"application/json");
  try{VoiceTransport1009.uploaded();int n=c.getResponseCode();VoiceTransport1009.header(n);if(n<200||n>=300){JSONObject e=null;try{e=new JSONObject(read(c.getErrorStream(),65536));}catch(Exception ignored){}String code=errorCode(n,e);if("PLAN_LIMIT".equals(code))pause();throw new IOException(code);}
   if(VoiceTransport1009.active()){try(InputStream in=c.getInputStream()){return VoiceTransport1009.read(in,c.getContentType(),null,null);}}
   StringBuilder result=new StringBuilder(),event=new StringBuilder();boolean complete=false;
   try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),StandardCharsets.UTF_8))){
    for(String line;(line=r.readLine())!=null;){if(Thread.currentThread().isInterrupted())throw new IOException("RESPONSE_UNKNOWN");if(line.startsWith("data:")){if(event.length()>0)event.append('\n');event.append(line.substring(5).trim());require(event.length()<=500000,"EVENT_LIMIT");}
     else if(line.isEmpty()&&event.length()>0){String raw=event.toString();event.setLength(0);if("[DONE]".equals(raw))continue;JSONObject e=new JSONObject(raw);String type=e.optString("type");if("response.output_text.delta".equals(type)){require(!complete,"STREAM_ORDER");result.append(e.getString("delta"));require(result.length()<=500000,"RESPONSE_LIMIT");}
      else if("response.completed".equals(type)){JSONObject response=e.optJSONObject("response");require(response!=null&&"completed".equals(response.optString("status")),"INCOMPLETE_RESPONSE");complete=true;}
      else if(Arrays.asList("response.failed","response.incomplete","error").contains(type)){String code=errorCode(0,e);if("PLAN_LIMIT".equals(code))pause();throw new IOException(code);}
     }
    }
   }require(complete,"INCOMPLETE_RESPONSE");return result.toString();
  }finally{c.disconnect();}
 }
}
