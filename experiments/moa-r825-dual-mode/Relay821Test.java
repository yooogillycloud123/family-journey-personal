package com.juhyeon.familyjournea.ai;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;
public class Relay821Test {
 static int n;
 static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);System.out.println("PASS "+(++n)+" "+label);}
 static final String OLD="11111111-1111-4111-8111-111111111111",NEW="22222222-2222-4222-8222-222222222222";
 static JSONObject m(String t){return new JSONObject().put("type",t).put("protocol",1);}
 static JSONObject stat(String code,String run){return m("autorunStatus").put("code",code).put("runId",run);}
 static class A implements MoaRelaySession.LocalAdapter {
  volatile boolean on=true;int calls;
  public boolean ready(){return on;}
  public boolean allows(String p){return on&&"claude".equals(p);}
  public boolean allowsAutorun(){return on;}
  public String autorunEpoch(){return "42";}
  public int authorizedPendingCount(){return 5;}
  public void revoke(){on=false;}
  public JSONObject call(String p,String m,JSONObject a){calls++;return new JSONObject().put("status","empty");}
 }
 static class H {
  A a;MoaRelaySocket socket=new MoaRelaySocket();
  List<String> statuses=Collections.synchronizedList(new ArrayList<>());
  MoaRelaySession s;
  H(){this(new A());}
  H(A a){this.a=a;s=new MoaRelaySession(a,statuses::add);MoaRelaySocket.next=socket;s.start("test",new MoaRelayCredential());}
  void send(JSONObject q){socket.in.offer(q.toString());}
  JSONObject take()throws Exception{JSONObject o=socket.out.poll(2,TimeUnit.SECONDS);if(o==null)throw new AssertionError("no output");return o;}
  void await(String code)throws Exception{for(int i=0;i<200;i++){if(statuses.contains(code))return;Thread.sleep(10);}throw new AssertionError("missing "+code+" "+statuses);}
  void hello()throws Exception{send(m("helloRequired"));JSONObject o=take();check(o.getInt("protocol")==1&&o.getJSONArray("features").getString(0).equals("autorun1"),"hello autorun1 protocol 1");send(m("helloAccepted"));o=take();check(o.getString("type").equals("autorunConsent")&&o.getString("epoch").equals("42")&&o.getBoolean("enabled"),"consent epoch");}
  void ack()throws Exception{send(stat("AUTORUN_CONSENT_SAVED",""));JSONObject o=take();check(o.getString("type").equals("learningPending")&&o.getInt("pending")==5&&o.getString("epoch").equals("42"),"actual pending count");}
  void rpc()throws Exception{send(m("rpc").put("id","00000000-0000-0000-0000-000000000001").put("provider","claude").put("method","claimLearningJob").put("args",new JSONObject()));check(take().getJSONObject("result").getString("status").equals("empty"),"RPC remains connected");}
  void end()throws Exception{s.close();await("SESSION_STOPPED");}
 }
 static class SemiA extends A {
  public boolean allows(String p){return on&&"chatgpt".equals(p);}
  public boolean allowsAutorun(){return false;}
  public String semiWindow825(){return NEW;}
  public String semiProvider825(){return "chatgpt";}
  public long semiRemaining825(){return 60000L;}
 }
 static void semiHandshake(H h,boolean supported)throws Exception{
  h.send(m("helloRequired"));check(h.take().getJSONArray("features").toString().contains("semi1"),"semi1 advertised");
  JSONObject a=m("helloAccepted");if(supported)a.put("features",new JSONArray().put("semi1"));h.send(a);
 }
 public static void main(String[] args)throws Exception{
  H h=new H();h.hello();h.send(stat("AUTORUN_RUN_ENDED",OLD));h.await("AUTORUN_HISTORICAL_END_IGNORED");h.ack();h.send(stat("AUTORUN_FIRED",NEW));h.await("AUTORUN_FIRED");h.send(stat("AUTORUN_RUN_ENDED",OLD));h.rpc();
  check(!h.statuses.contains("AUTORUN_RUN_ENDED"),"historical end cannot close current run");
  check(h.socket.timeout==1560000,"read deadline exceeds bounded 25min host window");
  h.send(stat("AUTORUN_RUN_ENDED",NEW));h.await("SESSION_STOPPED");check(h.statuses.contains("AUTORUN_RUN_ENDED"),"matching run ends");
  h=new H();h.hello();h.ack();h.send(stat("AUTORUN_RUN_ENDED",NEW));h.send(stat("AUTORUN_FIRED",NEW));h.await("SESSION_STOPPED");check(h.statuses.contains("AUTORUN_RUN_ENDED"),"early end matched after fire response");
  h=new H();h.hello();h.ack();h.send(stat("AUTORUN_INFLIGHT",""));h.send(stat("AUTORUN_RUN_ENDED",OLD));h.rpc();h.end();
  h=new H();h.hello();h.ack();h.send(stat("AUTORUN_FIRED",NEW));h.await("AUTORUN_FIRED");
  h.hello(); // same authenticated socket and grant, fresh hello before consent ACK
  h.rpc();check(h.a.calls==1,"same-epoch rehello cannot drop ongoing RPC consent");h.send(stat("AUTORUN_CONSENT_SAVED",""));
  check(h.socket.out.poll(150,TimeUnit.MILLISECONDS)==null,"rehello does not request another learning run");h.end();
  h=new H();h.hello();h.send(m("rpc").put("id","00000000-0000-0000-0000-000000000001").put("provider","claude").put("method","submitLearningCard").put("args",new JSONObject()));
  check(h.take().getJSONObject("result").getString("code").equals("CONSENT_REQUIRED_ACK")&&h.a.calls==0,"new session requires first consent ACK");h.end();
  for(int c:new int[]{1000,1008,1009,1011}){byte[] b={(byte)(c>>8),(byte)c};check(MoaRelaySession.failure(MoaRelaySession.closeFailure819(b)).equals("FAIL_WS_CLOSE_"+c),"exact WS close "+c);}
  for(int c:new int[]{401,403,409,503})check(MoaRelaySession.failure(new java.io.IOException("HTTP_"+c)).equals("FAIL_HTTP_"+c),"exact HTTP "+c);
  h=new H(new SemiA());semiHandshake(h,false);h.await("SESSION_STOPPED");check(h.a.calls==0,"unsupported server fails closed");
  h=new H(new SemiA());semiHandshake(h,true);JSONObject c=h.take();check("chatgpt".equals(c.getString("provider")),"semi provider consent");h.send(stat("AUTORUN_CONSENT_OFF",""));h.await("SESSION_STOPPED");check(h.a.calls==0,"OFF is not consent");
  h=new H(new SemiA());semiHandshake(h,true);h.take();h.send(stat("AUTORUN_CONSENT_SAVED",""));JSONObject w=h.take();check("semiWindowOpen".equals(w.getString("type"))&&NEW.equals(w.getString("windowId")),"explicit window after saved ACK");h.end();
  System.out.println("RELAY821_TEST_PASS "+n);
 }
}
