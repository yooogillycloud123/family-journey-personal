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
  void revoke(); // invalidate consent and grants before any further data can leave the device
 }
 public interface Status {void changed(String code);}
 private final LocalAdapter adapter; private final Status status;
 private final AtomicBoolean stopped=new AtomicBoolean(true);private volatile MoaRelaySocket socket;private volatile Thread worker;
 public MoaRelaySession(LocalAdapter a,Status s){adapter=a;status=s;}
 public synchronized void start(String endpoint,MoaRelayCredential credential){
  if(!stopped.get()||worker!=null&&worker.isAlive())throw new IllegalStateException("SESSION_BUSY");
  if(!adapter.ready()||!(adapter.allows("claude")||adapter.allows("chatgpt")))throw new IllegalStateException("LOCAL_ADAPTER_NOT_READY");
  stopped.set(false);worker=new Thread(()->run(endpoint,credential),"moa-relay-r6");worker.start();
 }
 private void run(String endpoint,MoaRelayCredential credential){
  try(MoaRelaySocket s=MoaRelaySocket.connect(endpoint,credential.read())){
   socket=s;if(stopped.get())return;status.changed("TRANSPORT_CONNECTED");boolean greeted=false;
   while(!stopped.get()){
    String raw=s.readText();if(raw==null){if(!stopped.get())status.changed("FAIL_REMOTE_CLOSED");break;}JSONObject q=new JSONObject(raw);String type=q.optString("type","");
    if("helloRequired".equals(type)){
     if(q.optInt("protocol")!=1||!adapter.ready()||!(adapter.allows("claude")||adapter.allows("chatgpt")))throw new IOException("LOCAL_ADAPTER_NOT_READY");
     s.sendText(new JSONObject().put("type","hello").put("protocol",1).put("localAdapterReady",true).put("consent",true).toString());greeted=false;continue;
    }
    if("helloAccepted".equals(type)){if(q.optInt("protocol")!=1)throw new IOException("PROTOCOL_MISMATCH");greeted=true;status.changed("LOCAL_ADAPTER_CONNECTED");
     // Opt-in auto adapters only. A fresh canonical count and consent check are required.
     if(adapter.allowsAutorun()&&adapter.allows("claude")){
      int pending=adapter.authorizedPendingCount();
      if(pending>0&&pending<=100000&&!stopped.get()&&adapter.ready()&&adapter.allowsAutorun()&&adapter.allows("claude")){
       s.sendText(new JSONObject().put("type","learningPending").put("protocol",1).put("provider","claude").put("pending",pending).toString());
      }
     }
     continue;}
    if(greeted&&"autorunStatus".equals(type)&&adapter.allowsAutorun()){
     if(q.optInt("protocol")!=1)throw new IOException("PROTOCOL_MISMATCH");
     String code=q.optString("code","");
     if(!code.matches("AUTORUN_[A-Z0-9_]{1,64}"))throw new IOException("INVALID_REQUEST");
     status.changed(code);continue;
    }
    if(!greeted||!"rpc".equals(type))throw new IOException("UNEXPECTED_MESSAGE");
    String id=q.optString("id",""),provider=q.optString("provider",""),method=q.optString("method","");
    if(!id.matches("[0-9a-fA-F-]{36}")||!("claude".equals(provider)||"chatgpt".equals(provider)))throw new IOException("INVALID_REQUEST");
    JSONObject args=q.optJSONObject("args"),result;
    if(stopped.get()||!adapter.ready()||!adapter.allows(provider))result=error("CONSENT_REQUIRED");
    else if(args==null||!("claimLearningJob".equals(method)||"submitLearningCard".equals(method)||"commitLearningCard".equals(method)))result=error("INVALID_REQUEST");
    else{try{result=adapter.call(provider,method,args);if(result==null)result=error("LOCAL_ADAPTER_ERROR");}catch(Exception e){result=error(adapterFailure(e));}}
    if(stopped.get()||!adapter.allows(provider))break; // no post-revocation media/result transmission
    s.sendText(new JSONObject().put("type","reply").put("id",id).put("provider",provider).put("result",result).toString());
    String terminal=result.optString("code", "");
    if("LOCAL_SESSION_LOST".equals(terminal)||terminal.startsWith("LOCAL_JS_DEADLINE_")||"LOCAL_WEBVIEW_RPC_TIMEOUT".equals(terminal)||"LOCAL_WEBVIEW_RPC_FAILED".equals(terminal)){status.changed(terminal);break;}
   }
  }catch(Exception e){if(!stopped.get())status.changed(failure(e));}finally{socket=null;stopped.set(true);status.changed("SESSION_STOPPED");}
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
  if("HTTP_401".equals(m)||"HTTP_403".equals(m))return "FAIL_DEVICE_AUTH";
  if("HTTP_409".equals(m))return "FAIL_DEVICE_ALREADY_CONNECTED";
  if("HTTP_503".equals(m))return "FAIL_RELAY_UNAVAILABLE";
  if(e instanceof java.net.UnknownHostException)return "FAIL_DNS";
  if(e instanceof javax.net.ssl.SSLException)return "FAIL_TLS";
  if(e instanceof java.net.SocketTimeoutException)return "FAIL_NETWORK_TIMEOUT";
  if(m!=null&&m.matches("HTTP_[0-9]{3}"))return "FAIL_"+m;
  if(e instanceof java.io.EOFException)return "FAIL_REMOTE_CLOSED";
  if("LOCAL_ADAPTER_NOT_READY".equals(m))return "FAIL_LOCAL_ADAPTER";
  if("INVALID_DEVICE_KEY".equals(m))return "FAIL_DEVICE_AUTH";
  if("BAD_WEBSOCKET_HANDSHAKE".equals(m)||"DUPLICATE_HANDSHAKE_HEADER".equals(m)||"WEBSOCKET_UPGRADE_FAILED".equals(m))return "FAIL_WEBSOCKET_HANDSHAKE";
  return "FAIL_NETWORK";
 }
 private static JSONObject error(String code)throws Exception{return new JSONObject().put("status","error").put("code",code);}
 @Override public synchronized void close(){stopped.set(true);try{adapter.revoke();}finally{MoaRelaySocket s=socket;if(s!=null)s.close();Thread t=worker;if(t!=null)t.interrupt();}}
}
