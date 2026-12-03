package com.juhyeon.familyjournea.ai;
import org.json.JSONObject;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

/** Native owner-scoped session. Activity/worker wiring and trusted local WebView adapter are mandatory.
 * No public Android component, no provider API credentials, no automatic AI trigger. */
public final class MoaRelaySession implements AutoCloseable {
 public interface LocalAdapter {
  boolean ready(); // true only after canonical scope, actual media grants, database and Sol coordination verified
  boolean allows(String provider);
  JSONObject call(String provider,String method,JSONObject args)throws Exception;
  // Disabled by default: original manual adapters never emit an automatic trigger.
  default int authorizedPendingCount(){return 0;}
  default boolean allowsAutorun(){return false;}
  // Immutable grant generation captured by the trusted scope adapter for this connection.
  default String autorunEpoch(){return "";}
  // Only a native user-confirmed reset may return true, once per explicit request.
  default boolean consumeAutorunReset(){return false;}
  default String semiWindow825(){return "";}
  default String semiProvider825(){return "";}
  default long semiRemaining825(){return 0;}
  default void batchSupport825(boolean supported){}
  default String consentDiagnostic821(String provider){return !ready()?"CONSENT_REQUIRED_SESSION":!allows(provider)?"CONSENT_REQUIRED_PROVIDER":!allowsAutorun()?"CONSENT_REQUIRED_SCOPE":"";}
  void revoke(); // invalidate consent and grants before any further data can leave the device
 }
 public interface Status {void changed(String code);}
 private final LocalAdapter adapter; private final Status status;
 private final AtomicBoolean stopped=new AtomicBoolean(true);private volatile MoaRelaySocket socket;private volatile Thread worker;
 private volatile String wireEpoch="";
 public MoaRelaySession(LocalAdapter a,Status s){adapter=a;status=s;}
 public synchronized void start(String endpoint,MoaRelayCredential credential){
  if(!stopped.get()||worker!=null&&worker.isAlive())throw new IllegalStateException("SESSION_BUSY");
  if(!adapter.ready()||!(adapter.allows("claude")||adapter.allows("chatgpt")))throw new IllegalStateException("LOCAL_ADAPTER_NOT_READY");
  stopped.set(false);worker=new Thread(()->run(endpoint,credential),"moa-relay-r6");worker.start();
 }
 private void run(String endpoint,MoaRelayCredential credential){
  try(MoaRelaySocket s=MoaRelaySocket.connect(endpoint,credential.read())){
   socket=s;if(stopped.get())return;s.setReadTimeout819(20000);status.changed("TRANSPORT_CONNECTED");boolean greeted=false,autoAdvertised=false,consentAck=false;
   final String semiWindow=adapter.semiWindow825();final boolean semi=!semiWindow.isEmpty();
   final String semiEpoch=semi?adapter.autorunEpoch():"",semiProvider=semi?adapter.semiProvider825():"";
   boolean semiAck=false,semiRequested=false;
   String activeRun819="";boolean strict825=false;JSONObject lease825=null;java.util.LinkedHashSet<String> earlyEnds819=new java.util.LinkedHashSet<>();
   while(!stopped.get()){
    String raw=s.readText();if(raw==null){if(!stopped.get())status.changed("FAIL_REMOTE_CLOSED");break;}JSONObject q=new JSONObject(raw);String type=q.optString("type","");
    if("helloRequired".equals(type)){
     if(q.optInt("protocol")!=1||!adapter.ready()||!(adapter.allows("claude")||adapter.allows("chatgpt")))throw new IOException("LOCAL_ADAPTER_NOT_READY");
     String epoch=adapter.autorunEpoch();
     boolean retainAck=consentAck&&autoAdvertised&&epoch.equals(wireEpoch)&&autoLive(epoch);
     autoAdvertised=!semi&&adapter.allowsAutorun()&&adapter.allows("claude")&&validEpoch(epoch);
     wireEpoch=autoAdvertised?epoch:"";
     JSONObject hello=new JSONObject().put("type","hello").put("protocol",1).put("localAdapterReady",true).put("consent",true);
     if(autoAdvertised)hello.put("features",new org.json.JSONArray().put("autorun1").put("semi1"));
     if(semi){if(!validRun819(semiWindow)||!validEpoch(semiEpoch)||!semiEpoch.equals(epoch)||!semiProvider.equals(adapter.semiProvider825())||adapter.semiRemaining825()<=0)throw new IOException("LOCAL_ADAPTER_NOT_READY");semiAck=false;semiRequested=false;hello.put("features",new org.json.JSONArray().put("autorun1").put("semi1"));}
     s.sendText(hello.toString());if(autoAdvertised)status.changed("AUTORUN_HELLO_SENT");greeted=false;consentAck=retainAck&&autoAdvertised;continue;
    }
    if("helloAccepted".equals(type)){
     if(q.optInt("protocol")!=1)throw new IOException("PROTOCOL_MISMATCH");
     greeted=true;s.setReadTimeout819(semi||autoAdvertised&&!consentAck?30000:1560000);status.changed("LOCAL_ADAPTER_CONNECTED");
     strict825=false;org.json.JSONArray features=q.optJSONArray("features");
     if(features!=null)for(int i=0;i<features.length();i++)if("semi1".equals(features.optString(i)))strict825=true;
     if(autoAdvertised)adapter.batchSupport825(strict825);
     if(semi){if(!strict825){status.changed("SEMI_SERVER_UNSUPPORTED");break;}sendConsent(s,semiEpoch,semiProvider,true);status.changed("SEMI_CONSENT_SENT");}
     if(autoAdvertised&&autoLive(wireEpoch)){sendConsent(s,wireEpoch,true);status.changed("AUTORUN_CONSENT_SENT");}
     continue;
    }
    if(greeted&&semi&&"autorunStatus".equals(type)){
     if(q.optInt("protocol")!=1)throw new IOException("PROTOCOL_MISMATCH");
     String code=q.optString("code","");
     // A denied/OFF ACK is never treated as consent. Require the new server contract.
     if("AUTORUN_CONSENT_SAVED".equals(code)){
      if(semiRequested)continue;
      if(adapter.semiRemaining825()<=0||!semiEpoch.equals(adapter.autorunEpoch())||!semiProvider.equals(adapter.semiProvider825())||!adapter.allows(semiProvider))break;
      s.sendText(new JSONObject().put("type","semiWindowOpen").put("protocol",1).put("windowId",semiWindow).put("provider",semiProvider).put("epoch",semiEpoch).put("limit",5).toString());
      semiRequested=true;status.changed("SEMI_WINDOW_REQUESTED");
     }else if("AUTORUN_INVALID_CONSENT".equals(code)||"AUTORUN_CONSENT_OFF".equals(code)){status.changed("SEMI_CONSENT_DENIED");break;}
     continue;
    }
    if(greeted&&semi&&"semiStatus".equals(type)){
     if(q.optInt("protocol")!=1)throw new IOException("PROTOCOL_MISMATCH");
     if(!semiWindow.equals(q.optString("windowId")))continue; // old window notice
     String code=q.optString("code","");
     if(!code.matches("SEMI_[A-Z0-9_]{1,40}"))throw new IOException("PROTOCOL_MISMATCH");
     status.changed(code);
     if("SEMI_WINDOW_OPEN".equals(code)){if(!semiRequested||!strict825||!semiEpoch.equals(adapter.autorunEpoch())||!semiProvider.equals(adapter.semiProvider825())||!adapter.allows(semiProvider)){status.changed("SEMI_CONSENT_DENIED");break;}semiAck=true;adapter.batchSupport825(true);s.setReadTimeout819(1560000);}
     else if(!"SEMI_PROGRESS".equals(code))break;
     continue;
    }
    if(greeted&&"autorunStatus".equals(type)&&autoAdvertised){
     if(q.optInt("protocol")!=1)throw new IOException("PROTOCOL_MISMATCH");
     String code=q.optString("code","");
     if(!code.matches("AUTORUN_[A-Z0-9_]{1,64}"))throw new IOException("INVALID_REQUEST");
     if(!autoLive(wireEpoch)){sendConsent(s,wireEpoch,false);break;}
     // The relay may replay a previous probe's terminal event when consent is saved.
     // Never stop a new connection for an unrelated run, including before the fire response.
     String run=q.optString("runId","");
     if("AUTORUN_RUN_ENDED".equals(code)){
      if(validRun819(run)&&run.equals(activeRun819)){status.changed(code);break;}
      if(activeRun819.isEmpty()&&validRun819(run)){if(earlyEnds819.size()>=4)earlyEnds819.remove(earlyEnds819.iterator().next());earlyEnds819.add(run);}
      status.changed("AUTORUN_HISTORICAL_END_IGNORED");continue;
     }
     if("AUTORUN_FIRED".equals(code)||"AUTORUN_FIRING".equals(code)){
      if(!validRun819(run))throw new IOException("INVALID_RUN_ID");
      if(!activeRun819.isEmpty()&&!activeRun819.equals(run))throw new IOException("INVALID_RUN_ID");
      activeRun819=run;status.changed(code);
      if(earlyEnds819.contains(run)){status.changed("AUTORUN_RUN_ENDED");break;}
      continue;
     }
     status.changed(code);
     if("AUTORUN_CONSENT_SAVED".equals(code)){
      if(!consentAck){consentAck=true;s.setReadTimeout819(1560000);if(adapter.consumeAutorunReset()&&autoLive(wireEpoch)){
       s.sendText(new JSONObject().put("type","autorunReset").put("protocol",1).put("epoch",wireEpoch).toString());
      }else if(activeRun819.isEmpty())sendPending(s,wireEpoch);}
     }else if(consentAck&&"AUTORUN_RESET".equals(code)&&activeRun819.isEmpty()){sendPending(s,wireEpoch);}
     // Unknown status is informational. A fired status never means a saved learning card.
     continue;
    }
    if(!greeted||!"rpc".equals(type))throw new IOException("UNEXPECTED_MESSAGE");
    String id=q.optString("id",""),provider=q.optString("provider",""),method=q.optString("method","");
    if(!id.matches("[0-9a-fA-F-]{36}")||!("claude".equals(provider)||"chatgpt".equals(provider)))throw new IOException("INVALID_REQUEST");
    JSONObject args=q.optJSONObject("args"),result;
    JSONObject rpcCtx=q.optJSONObject("ctx");
    if(autoAdvertised&&rpcCtx!=null){strict825=true;adapter.batchSupport825(true);}
    String denied=(semi&&(!semiAck||adapter.semiRemaining825()<=0||!semiEpoch.equals(adapter.autorunEpoch())||!semiProvider.equals(provider))?"CONSENT_REQUIRED_WINDOW":rpcDenial821(provider,autoAdvertised,consentAck,wireEpoch));
    boolean bound=semi||autoAdvertised&&strict825;
    if(denied.isEmpty()&&bound)denied=contextDenial825(rpcCtx,semi,semiWindow,activeRun819,provider,method,args,lease825);
    if(!denied.isEmpty())result=error(denied);
    else if(args==null||!("claimLearningJob".equals(method)||"submitLearningCard".equals(method)||"commitLearningCard".equals(method)))result=error("INVALID_REQUEST");
    else{try{result=adapter.call(provider,method,args);if(result==null)result=error("LOCAL_ADAPTER_ERROR");}catch(Exception e){result=error(adapterFailure(e));}}
    String finalDenial=(semi&&(!semiAck||adapter.semiRemaining825()<=0||!semiEpoch.equals(adapter.autorunEpoch())||!semiProvider.equals(provider))?"CONSENT_REQUIRED_WINDOW":rpcDenial821(provider,autoAdvertised,consentAck,wireEpoch));
    // Never transmit media or a successful receipt after a grant has ceased to be valid.
    // A diagnostic-only denial can be returned if the socket is still usable.
    if(!finalDenial.isEmpty()){status.changed(finalDenial);if(stopped.get())break;result=error(finalDenial);}
    if("error".equals(result.optString("status")))status.changed(result.optString("code","LOCAL_ADAPTER_ERROR"));
    if(bound&&"claimLearningJob".equals(method)&&"leased".equals(result.optString("status"))){
     String job=result.optString("id"),lease=result.optString("lease"),revision=result.optString("revision");
     if(!validRun819(job)||!validRun819(lease)||!revision.matches("[0-9a-fA-F]{64}"))result=error("LOCAL_REPLY_INVALID");
     else lease825=new JSONObject().put("id",job).put("lease",lease).put("revision",revision);
    }
    if(bound&&"commitLearningCard".equals(method)&&"committed".equals(result.optString("status"))&&result.optBoolean("localWriteVerified")&&result.optString("resultHash").matches("[0-9a-fA-F]{64}"))lease825=null;
    s.sendText(new JSONObject().put("type","reply").put("id",id).put("provider",provider).put("result",result).toString());
    String terminal=result.optString("code", "");
    if("LOCAL_SESSION_LOST".equals(terminal)||terminal.startsWith("LOCAL_JS_DEADLINE_")||"LOCAL_WEBVIEW_RPC_TIMEOUT".equals(terminal)||"LOCAL_WEBVIEW_RPC_FAILED".equals(terminal)){status.changed(terminal);break;}
   }
  }catch(Exception e){if(!stopped.get())status.changed(failure(e));}finally{socket=null;wireEpoch="";stopped.set(true);status.changed("SESSION_STOPPED");}
 }
 static IOException closeFailure819(byte[] payload){
  int n=payload!=null&&payload.length>=2?((payload[0]&255)<<8)|(payload[1]&255):1005;
  return new IOException(n>=1000&&n<=4999?"WS_CLOSE_"+n:"INVALID_CLOSE");
 }
 private String rpcDenial821(String provider,boolean auto,boolean ack,String epoch){
  if(stopped.get())return "CONSENT_REQUIRED_SESSION";
  if(auto&&!"claude".equals(provider))return "CONSENT_REQUIRED_PROVIDER";
  if(auto&&(!validEpoch(epoch)||!epoch.equals(adapter.autorunEpoch())))return "CONSENT_REQUIRED_EPOCH";
  if(auto&&!ack)return "CONSENT_REQUIRED_ACK";
  if(!adapter.ready()||!adapter.allows(provider)||auto&&!adapter.allowsAutorun()){
   String d=adapter.consentDiagnostic821(provider);return d!=null&&d.matches("CONSENT_REQUIRED_[A-Z0-9_]{1,40}")?d:"CONSENT_REQUIRED_SESSION";
  }
  return "";
 }
 private static String contextDenial825(JSONObject c,boolean semi,String window,String run,String provider,String method,JSONObject args,JSONObject lease){
  if(c==null)return "CONSENT_REQUIRED_CONTEXT";
  if(semi){if(!"semi".equals(c.optString("mode"))||!window.equals(c.optString("windowId")))return "CONSENT_REQUIRED_WINDOW";}
  else if(!"claude".equals(provider)||!"auto".equals(c.optString("mode"))||!validRun819(run)||!run.equals(c.optString("runId")))return "CONSENT_REQUIRED_RUN";
  if("claimLearningJob".equals(method))return lease==null?"":"LEASE_INFLIGHT";
  if(!"submitLearningCard".equals(method)&&!"commitLearningCard".equals(method))return "INVALID_REQUEST";
  if(args==null||lease==null)return "LEASE_MISMATCH";
  for(String k:new String[]{"id","lease","revision"})if(!lease.optString(k).equals(args.optString(k)))return "LEASE_MISMATCH";
  return "";
 }
 private static boolean validRun819(String s){return s!=null&&s.matches("(?i)[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");}
 private static boolean validEpoch(String e){return e!=null&&e.matches("[A-Za-z0-9._:-]{1,64}");}
 private boolean autoLive(String epoch){return !stopped.get()&&validEpoch(epoch)&&epoch.equals(adapter.autorunEpoch())&&adapter.ready()&&adapter.allowsAutorun()&&adapter.allows("claude");}
 private static void sendConsent(MoaRelaySocket s,String epoch,boolean enabled)throws Exception{sendConsent(s,epoch,"claude",enabled);}
 private static void sendConsent(MoaRelaySocket s,String epoch,String provider,boolean enabled)throws Exception{
  s.sendText(new JSONObject().put("type","autorunConsent").put("protocol",1).put("provider",provider).put("epoch",epoch).put("enabled",enabled).toString());
 }
 private void sendPending(MoaRelaySocket s,String epoch)throws Exception{
  if(!autoLive(epoch))return;
  int n=adapter.authorizedPendingCount();
  if(n>0&&n<=100000&&autoLive(epoch)){
   s.sendText(new JSONObject().put("type","learningPending").put("protocol",1).put("provider","claude").put("epoch",epoch).put("pending",n).toString());
   status.changed("AUTORUN_PENDING_SENT");
  }
 }
 static String adapterFailure(Exception e){
  if(e instanceof java.util.concurrent.TimeoutException)return "LOCAL_WEBVIEW_RPC_TIMEOUT";
  if(e instanceof SecurityException)return "MEDIA_PERMISSION_DENIED";
  if(e instanceof java.io.FileNotFoundException)return "MEDIA_FILE_UNAVAILABLE";
  if(e instanceof android.graphics.ImageDecoder.DecodeException)return "IMAGE_DECODE_FAILED";
  String m=e.getMessage();if(m!=null&&m.matches("(?:MEDIA_NOT_AUTHORIZED|MEDIA_UNAVAILABLE|MEDIA_SIZE_LIMIT|EMPTY_MEDIA|IMAGE_UNAVAILABLE|IMAGE_ENCODE_FAILED|IMAGE_SIZE_LIMIT|MEDIA_CHANGED|WEBVIEW_NOT_READY|LOCAL_REPLY_INVALID|LOCAL_REPLY_TOO_LARGE)"))return m;
  if(e instanceof java.io.IOException)return "MEDIA_IO_FAILED";
  if(e instanceof org.json.JSONException)return "LOCAL_JSON_INVALID";
  if(e instanceof java.util.concurrent.ExecutionException)return "LOCAL_WEBVIEW_RPC_FAILED";
  return "LOCAL_NATIVE_ADAPTER_FAILED";
 }
 static String failure(Exception e){
  String m=e.getMessage();
  if("HTTP_401".equals(m)||"HTTP_403".equals(m))return "FAIL_"+m;
  if("HTTP_409".equals(m))return "FAIL_HTTP_409";
  if("HTTP_503".equals(m))return "FAIL_HTTP_503";
  if(e instanceof java.net.UnknownHostException)return "FAIL_DNS";
  if(e instanceof javax.net.ssl.SSLException)return "FAIL_TLS";
  if(e instanceof java.net.SocketTimeoutException)return "FAIL_NETWORK_TIMEOUT";
  if(m!=null&&m.matches("(?:HTTP_[0-9]{3}|WS_CLOSE_[0-9]{4})"))return "FAIL_"+m;
  if("INVALID_RUN_ID".equals(m)||"PROTOCOL_MISMATCH".equals(m)||"UNEXPECTED_MESSAGE".equals(m))return "FAIL_"+m;
  if(e instanceof java.io.EOFException)return "FAIL_REMOTE_CLOSED";
  if("LOCAL_ADAPTER_NOT_READY".equals(m))return "FAIL_LOCAL_ADAPTER";
  if("INVALID_DEVICE_KEY".equals(m))return "FAIL_DEVICE_AUTH";
  if("BAD_WEBSOCKET_HANDSHAKE".equals(m)||"DUPLICATE_HANDSHAKE_HEADER".equals(m)||"WEBSOCKET_UPGRADE_FAILED".equals(m))return "FAIL_WEBSOCKET_HANDSHAKE";
  return "FAIL_NETWORK";
 }
 private static JSONObject error(String code)throws Exception{return new JSONObject().put("status","error").put("code",code);}
 @Override public synchronized void close(){stopped.set(true);try{adapter.revoke();}finally{MoaRelaySocket s=socket;if(s!=null)s.close();Thread t=worker;if(t!=null)t.interrupt();}}
}
