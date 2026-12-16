package com.juhyeon.familyjournea.myvoice;
import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.*;

/** Recovery-only response reader. Same approved account, endpoint and model; no credential or raw-response logging. */
public final class VoiceTransport1009 {
 private static final int MAX_EVENT=2000000,MAX_OUTPUT=500000;
 private static final class State { final boolean stream; String phase="BEFORE_UPLOAD",failure=""; int http; State(boolean s){stream=s;} }
 private static final ThreadLocal<State> STATE=new ThreadLocal<>();
 public static void begin(boolean stream){STATE.set(new State(stream));}
 public static void end(){STATE.remove();}
 public static boolean active(){return STATE.get()!=null;}
 public static boolean stream(){State s=STATE.get();return s==null||s.stream;}
 public static int timeout(int normal){return active()&&!stream()?Math.max(normal,180000):normal;}
 public static void uploaded(){State s=STATE.get();if(s!=null)s.phase="UPLOADED";}
 public static void header(int code){State s=STATE.get();if(s!=null){s.http=code;s.phase="HEADERS";}}
 private static void phase(String p){State s=STATE.get();if(s!=null)s.phase=p;}
 private static IOException error(String code){return new IOException(code);}
 private static void gate(Object gate)throws Exception{
  if(Thread.currentThread().isInterrupted())throw error("INTERRUPTED");
  if(gate==null)return;
  try{Method m=gate.getClass().getMethod("check");m.setAccessible(true);m.invoke(gate);}
  catch(InvocationTargetException e){Throwable t=e.getCause();if(t instanceof Exception)throw (Exception)t;throw new IOException("GATE_FAILED",t);}
 }
 private static void progress(Object listener,int n){
  if(listener==null)return;try{Method m=listener.getClass().getMethod("chars",int.class);m.setAccessible(true);m.invoke(listener,n);}catch(Exception ignored){}
 }
 private static String line(BufferedReader r,Object g)throws Exception{
  gate(g);StringBuilder b=new StringBuilder();for(int ch;(ch=r.read())!=-1;){if(ch=='\n')return b.toString();if(ch=='\r'){r.mark(1);if(r.read()!='\n')r.reset();return b.toString();}if(b.length()>=MAX_EVENT)throw error("STREAM_SIZE_LIMIT");b.append((char)ch);if((b.length()&8191)==0)gate(g);}return b.length()==0?null:b.toString();
 }
 private static JSONObject object(String raw)throws Exception{
  try{JSONTokener t=new JSONTokener(raw);Object x=t.nextValue();if(!(x instanceof JSONObject)||t.nextClean()!=0)throw error("STREAM_FORMAT");return (JSONObject)x;}
  catch(JSONException e){throw new IOException("STREAM_FORMAT",e);}
 }
 private static String provider(JSONObject x,String fallback){
  JSONObject e=x==null?null:x.optJSONObject("error");String code=e==null?"":e.optString("code");
  if("rate_limit_exceeded".equals(code)||"insufficient_quota".equals(code)||"subscription_sharing_usage_limit_reached".equals(code))return "PLAN_LIMIT";
  if("subscription_sharing_user_not_eligible".equals(code))return "PLAN_NOT_ELIGIBLE";
  if("invalid_api_key".equals(code)||"invalid_token".equals(code))return "PLAN_AUTH_REQUIRED";
  JSONObject d=x==null?null:x.optJSONObject("incomplete_details");if(d!=null&&"max_output_tokens".equals(d.optString("reason")))return "PROVIDER_OUTPUT_LIMIT";
  return fallback;
 }
 static String completed(JSONObject x)throws Exception{
  if(x==null)throw error("STREAM_INCOMPLETE");
  JSONObject wrapped=x.optJSONObject("response");if(wrapped!=null)x=wrapped;
  if(x.optJSONObject("error")!=null)throw error(provider(x,"PROVIDER_RESPONSE_FAILED"));
  String status=x.optString("status");
  if(!"completed".equals(status))throw error(provider(x,"failed".equals(status)?"PROVIDER_RESPONSE_FAILED":"STREAM_INCOMPLETE"));
  StringBuilder out=new StringBuilder();JSONArray a=x.optJSONArray("output");
  if(a!=null)for(int i=0;i<a.length();i++){JSONObject m=a.optJSONObject(i);if(m==null||!"message".equals(m.optString("type")))continue;JSONArray c=m.optJSONArray("content");if(c==null)continue;for(int k=0;k<c.length();k++){JSONObject p=c.optJSONObject(k);if(p==null)continue;String type=p.optString("type");if("refusal".equals(type))throw error("PLAN_RESPONSE_REFUSED");if("output_text".equals(type)){out.append(p.optString("text"));if(out.length()>MAX_OUTPUT)throw error("STREAM_SIZE_LIMIT");}}}
  if(out.length()==0&&a==null&&x.opt("output_text") instanceof String)out.append(x.optString("output_text"));
  if(out.length()>MAX_OUTPUT)throw error("STREAM_SIZE_LIMIT");
  if(out.toString().trim().isEmpty())throw error("STREAM_EMPTY");
  return out.toString();
 }
 private static String event(String raw,StringBuilder delta,Object listener)throws Exception{
  if(raw.trim().isEmpty()||"[DONE]".equals(raw.trim()))return null;
  JSONObject e=object(raw);String type=e.optString("type");
  if("response.completed".equals(type))return completed(e.optJSONObject("response"));
  if("response.failed".equals(type)||"response.incomplete".equals(type)||"error".equals(type)){JSONObject response=e.optJSONObject("response");throw error(provider(response==null?e:response,"response.incomplete".equals(type)?"STREAM_INCOMPLETE":"PROVIDER_RESPONSE_FAILED"));}
  if(type.contains("refusal"))throw error("PLAN_RESPONSE_REFUSED");
  if("response.output_text.delta".equals(type)){if(!(e.opt("delta") instanceof String))throw error("STREAM_FORMAT");delta.append(e.getString("delta"));if(delta.length()>MAX_OUTPUT)throw error("STREAM_SIZE_LIMIT");progress(listener,delta.length());}
  return null;
 }
 /** Accept only authoritative completed responses. EOF with a complete terminal SSE frame is valid; partial text alone is never saved. */
 public static String read(InputStream input,String mime,Object check,Object listener)throws Exception{
  phase("BODY");
  try{
   if(input==null)throw error("STREAM_EMPTY");
   BufferedReader r=new BufferedReader(new InputStreamReader(input,StandardCharsets.UTF_8),8192);
   String first;do{first=line(r,check);if(first==null)throw error("STREAM_EMPTY");if(first.startsWith("\ufeff"))first=first.substring(1);}while(first.trim().isEmpty());
   String result;
   if(first.trim().startsWith("{")){
    StringBuilder json=new StringBuilder(first);String row;while((row=line(r,check))!=null){if(json.length()+row.length()+1>MAX_EVENT)throw error("STREAM_SIZE_LIMIT");json.append('\n').append(row);}
    result=completed(object(json.toString()));
   }else{
    StringBuilder pending=new StringBuilder(),delta=new StringBuilder();String row=first;result=null;
    while(row!=null){
     if(row.isEmpty()){if(pending.length()>0){result=event(pending.toString(),delta,listener);pending.setLength(0);if(result!=null)break;}}
     else if(row.startsWith("data:")){String value=row.substring(5);if(value.startsWith(" "))value=value.substring(1);if(pending.length()>0)pending.append('\n');if(pending.length()+value.length()>MAX_EVENT)throw error("STREAM_SIZE_LIMIT");pending.append(value);}
     else if(!(row.startsWith(":")||row.startsWith("event:")||row.startsWith("id:")||row.startsWith("retry:")))throw error("STREAM_FORMAT");
     row=line(r,check);
    }
    if(result==null&&pending.length()>0)result=event(pending.toString(),delta,listener);
    if(result==null)throw error("STREAM_INCOMPLETE");
   }
   gate(check);phase("COMPLETED");progress(listener,result.length());return result;
  }catch(Exception e){State s=STATE.get();if(s!=null)s.failure=kind(e);throw e;}
 }
 static String kind(Throwable e){
  for(Throwable t=e;t!=null;t=t.getCause()){
   String m=t.getMessage();if(m!=null&&m.matches("(STREAM_(INCOMPLETE|EMPTY|FORMAT|SIZE_LIMIT)|PROVIDER_(RESPONSE_FAILED|OUTPUT_LIMIT)|PLAN_RESPONSE_REFUSED|PLAN_LIMIT|PLAN_AUTH_REQUIRED|PLAN_NOT_ELIGIBLE|RECOVERY_[A-Z0-9_]+|INTERRUPTED)"))return m;
   if(t instanceof SocketTimeoutException)return "SOCKET_TIMEOUT";
   if(t instanceof UnknownHostException)return "DNS";
   if(t instanceof javax.net.ssl.SSLException)return "TLS";
   if(t instanceof InterruptedIOException||t instanceof InterruptedException)return "INTERRUPTED";
   if(t instanceof EOFException)return "STREAM_EOF";
   if(t instanceof SocketException)return "SOCKET";
   if(t instanceof JSONException)return "JSON_PARSE";
   if(t.getCause()==t)break;
  }
  String mapped=VoiceRepair1007.ioReason(e);return mapped.isEmpty()?"IO_ERROR":mapped;
 }
 static String diagnostic(Throwable e){State s=STATE.get();if(s==null)return "";String k=s.failure.isEmpty()?kind(e):s.failure;return (s.stream?"SSE":"JSON")+"_"+s.phase+(s.http>0?"_HTTP_"+s.http:"")+"_"+k;}
 static String safeCode(Throwable e,boolean pre){
  String legacy=GalleryPlanContract.safeError(e.getMessage(),pre);
  if(!"RESPONSE_UNKNOWN".equals(legacy)&&!"PLAN_SHARED_PREFLIGHT_FAILED".equals(legacy))return legacy;
  State s=STATE.get();if(s==null)return legacy;
  if(s.http>=400&&s.http<=599)return "HTTP_"+s.http;
  String k=s.failure.isEmpty()?kind(e):s.failure;
  if(k.startsWith("PLAN_")||"PROVIDER_OUTPUT_LIMIT".equals(k))return k;
  return legacy;
 }
}
