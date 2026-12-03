package com.juhyeon.familyjournea.ai;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.webkit.WebView;
import org.json.JSONObject;
import java.lang.ref.WeakReference;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/** R8 interactive one-photo pilot. Only original app-owned WebView and native consent.
 * No auto invocation, public component, broad media grant, or provider token handling. */
final class MoaRelayHost8 implements MoaRelaySession.LocalAdapter {
 private static final Handler MAIN=new Handler(Looper.getMainLooper());
 private final WeakReference<WebView> web;
 private volatile WebView worker805;
 private final AtomicBoolean finishing805=new AtomicBoolean(false);
 private final WeakReference<Activity> activity;
 private final Context ctx;
 private final Consumer<JSONObject> emit;
 private final AtomicBoolean originalAiLock;
 private final AtomicBoolean granted=new AtomicBoolean(false), held=new AtomicBoolean(false), dialogOpen=new AtomicBoolean(false);
 private final MoaRelayCredential credential;
 private volatile MoaRelaySession session;
 private volatile String nonce="", provider="", day="", media="", pendingId="";
 private volatile CompletableFuture<JSONObject> pending;
 private volatile boolean initialized=false;
 private volatile String approvedHash="";
 private volatile MoaAutorunScope815 autoScope815;
 private volatile MoaAutorunScope815.Grant autoGrant815;
 private volatile int autoPending815=0;
 private volatile boolean autoCommitted815=false;
 private boolean batchNeedsNext825=false;
 private final java.util.LinkedHashSet<String> batchKeys825=new java.util.LinkedHashSet<>();
 private final java.util.LinkedHashSet<String> batchJobs825=new java.util.LinkedHashSet<>();
 private static final int LOCAL_BATCH_MAX825=5;
 private volatile boolean semi825=false,batchSupported825=false;
 private volatile String semiEpoch825="",semiWindow825="";
 private volatile long semiUntil825=0;
 boolean isSemi825(){return semi825;}
 boolean semiReady825(){return semi825&&batchSupported825&&ready()&&semiRemaining825()>0;}
 @Override public String semiWindow825(){return semi825?semiWindow825:"";}
 @Override public String semiProvider825(){return semi825?provider:"";}
 @Override public long semiRemaining825(){return semi825?Math.max(0L,semiUntil825-android.os.SystemClock.elapsedRealtime()):0L;}
 @Override public void batchSupport825(boolean supported){batchSupported825=supported;}
 boolean prepareSemi825(String p){
  if(!("claude".equals(p)||"chatgpt".equals(p))||busy()||!"semi".equals(MoaStudyJob785.pref(ctx).getString("externalMode825","auto"))||!p.equals(MoaStudyJob785.pref(ctx).getString("externalEngine815","")))return false;
  try{if(!keyMatches(credential.read()))return false;}catch(Exception e){return false;}
  if(!originalAiLock.compareAndSet(false,true))return false;
  held.set(true);finishing805.set(false);autoScope815=null;autoGrant815=null;semi825=true;batchSupported825=false;
  semiEpoch825=Long.toString(System.currentTimeMillis());semiWindow825=UUID.randomUUID().toString();semiUntil825=android.os.SystemClock.elapsedRealtime()+25*60*1000L;
  autoPending815=0;autoCommitted815=false;batchNeedsNext825=false;batchKeys825.clear();batchJobs825.clear();
  nonce=UUID.randomUUID().toString();provider=p;day="";media="";approvedHash="";terminalCode="";worker805=null;granted.set(true);
  MoaStudyJob785.pref(ctx).edit().putInt("autoBatchDone825",0).apply();
  if(!scopePermitted815(semiEpoch825)){finish();return false;}return true;
 }
 // Only serialized next claim after a verified commit; never automatically fire another session.
 private JSONObject advanceBatch825()throws Exception{
  if(!scopePermitted815(autorunEpoch()))return json("status","error","code",scopeReason821(autorunEpoch()));
  if(!batchSupported825)return json("status","empty");
  if(batchJobs825.size()>=LOCAL_BATCH_MAX825)return json("status","error","code","BATCH_CARD_LIMIT");
  final String oldNonce=nonce,oldDay=day,oldMedia=media,oldHash=approvedHash;
  if(!selectReadable823()){
   String reason=terminalCode;day=oldDay;media=oldMedia;approvedHash=oldHash;
   return "AUTORUN_NOTHING_PENDING".equals(reason)?json("status","empty"):json("status","error","code",safeCode(reason,"LOCAL_SCOPE_CHECK_FAILED"));
  }
  if(batchKeys825.contains(day+"|"+media))return json("status","error","code","BATCH_DUPLICATE_SELECTION");
  if(!scopePermitted815(autorunEpoch()))return json("status","error","code",scopeReason821(autorunEpoch()));
  String next=UUID.randomUUID().toString();
  JSONObject r=invoke("rotate825",json("oldNonce",oldNonce,"nonce",next,"provider",provider,"key",day+"|"+media,"autoEpoch",autorunEpoch()));
  if(!"ready".equals(r.optString("status"))||!scopePermitted815(autorunEpoch())){
   terminalCode=safeCode(r.optString("code"),"LOCAL_BATCH_ROTATE_FAILED");stopForCode819(terminalCode);return json("status","error","code",terminalCode);
  }
  nonce=next;batchNeedsNext825=false;status(semi825?"SEMI_BATCH_NEXT_READY":"AUTORUN_BATCH_NEXT_READY");return null;
 }
 private static final String ENDPOINT="wss://moa-universal-mcp-auth.yooogilly.workers.dev/device";
 // Digest only, not the raw device key. Current deployment's specific high-entropy credential.
 private static final String DEVICE_FP="9cad8f6d58a79b83097779e35166340252c2369d1015cccd1d7e566a7768ac8a";
 private volatile String terminalCode="";
 private static boolean keyMatches(String key)throws Exception{
  if(key==null||!key.matches("[A-Za-z0-9_-]{43,256}"))return false;
  byte[] hash=java.security.MessageDigest.getInstance("SHA-256").digest(key.getBytes(java.nio.charset.StandardCharsets.UTF_8));
  StringBuilder b=new StringBuilder();for(byte v:hash)b.append(String.format(java.util.Locale.ROOT,"%02x",v&255));
  return java.security.MessageDigest.isEqual(b.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII),DEVICE_FP.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
 }
 private static String safeCode(String code,String fallback){return code!=null&&code.matches("[A-Z0-9_]{1,64}")?code:fallback;}

 MoaRelayHost8(WebView w,Activity a,Consumer<JSONObject> emit,AtomicBoolean lock){web=new WeakReference<>(w);activity=new WeakReference<>(a);ctx=a.getApplicationContext();this.emit=emit;originalAiLock=lock;credential=new MoaRelayCredential(ctx);}
 // Candidate for a scheduler-owned worker, not called by the original manual UI.
 MoaRelayHost8(Context c,Consumer<JSONObject> emit,AtomicBoolean lock){
  web=new WeakReference<>(null);activity=new WeakReference<>(null);ctx=c.getApplicationContext();this.emit=emit;originalAiLock=lock;credential=new MoaRelayCredential(ctx);
 }
 boolean prepareAuto815(MoaAutorunScope815 scope,MoaAutorunScope815.Grant grant){
  if(scope==null||!scope.permits(grant,"claude")||busy())return false;
  try{if(!keyMatches(credential.read()))return false;}catch(Exception e){return false;}
  if(!originalAiLock.compareAndSet(false,true))return false;
  held.set(true);finishing805.set(false);semi825=false;batchSupported825=false;autoScope815=scope;autoGrant815=grant;autoPending815=0;autoCommitted815=false;batchNeedsNext825=false;batchKeys825.clear();batchJobs825.clear();
  nonce=UUID.randomUUID().toString();provider="claude";day="";media="";approvedHash="";terminalCode="";worker805=null;granted.set(true);
  MoaStudyJob785.pref(ctx).edit().putInt("autoBatchDone825",0).apply();
  if(!scope.permits(grant,"claude")){finish();return false;}return true;
 }
 private String scopeReason821(String epoch){
  MoaAutorunScope815 s=autoScope815;MoaAutorunScope815.Grant g=autoGrant815;
  if(!granted.get()||!held.get())return "CONSENT_REQUIRED_SESSION";
  if(semi825){if(!semiEpoch825.equals(epoch)||semiRemaining825()<=0)return "CONSENT_REQUIRED_WINDOW";return provider.equals(MoaStudyJob785.pref(ctx).getString("externalEngine815",""))&&"semi".equals(MoaStudyJob785.pref(ctx).getString("externalMode825","auto"))?"":"CONSENT_REQUIRED_ENGINE";}
  if(s==null||g==null)return "CONSENT_REQUIRED_SCOPE";
  if(!Long.toString(g.epoch).equals(epoch))return "CONSENT_REQUIRED_EPOCH";
  MoaAutorunScope815.Grant now=s.snapshot();
  if(!now.enabled)return "CONSENT_REQUIRED_SCOPE";
  if(now.epoch!=g.epoch)return "CONSENT_REQUIRED_EPOCH";
  if(!"auto".equals(MoaStudyJob785.pref(ctx).getString("externalMode825","auto"))||!"claude".equals(now.provider)||!"claude".equals(MoaStudyJob785.pref(ctx).getString("externalEngine815","")))return "CONSENT_REQUIRED_ENGINE";
  return s.permits(g,"claude")?"":"CONSENT_REQUIRED_SCOPE";
 }
 boolean scopePermitted815(String epoch){
  String reason=scopeReason821(epoch);
  if(!reason.isEmpty())diag821("SCOPE",reason);
  return reason.isEmpty();
 }
 @Override public String consentDiagnostic821(String p){
  if(!provider.equals(p))return "CONSENT_REQUIRED_PROVIDER";
  if(isAuto819()){String reason=scopeReason821(autorunEpoch());if(!reason.isEmpty())return reason;}
  if(!initialized||!granted.get()||!held.get())return "CONSENT_REQUIRED_SESSION";
  if(worker805==null||!MoaStudyJob785.ownsRelay805(this))return "CONSENT_REQUIRED_WORKER";
  return "CONSENT_REQUIRED_SESSION";
 }
 private void diag821(String phase,String code){
  if(isAuto819()&&phase.matches("[A-Z_]{1,40}")&&code.matches("[A-Z0-9_]{1,64}")){
   if("STOP".equals(phase)&&("AUTORUN_RUN_ENDED".equals(code)||"SEMI_WINDOW_CLOSED".equals(code))&&autoCommitted815)return;
   android.content.SharedPreferences.Editor e=MoaStudyJob785.pref(ctx).edit().putString("autoRpc821",phase+" "+code).putLong("autoRpcAt821",System.currentTimeMillis());
   if(code.startsWith("CONSENT_REQUIRED")||code.startsWith("LOCAL_")||code.startsWith("FAIL_"))e.putString("autoLastError819",code).putLong("autoLastErrorAt825",System.currentTimeMillis());
   e.apply();
  }
 }
 @Override public boolean allowsAutorun(){return !semi825&&scopePermitted815(autorunEpoch());}
 @Override public String autorunEpoch(){MoaAutorunScope815.Grant g=autoGrant815;return semi825?semiEpoch825:g==null?"":Long.toString(g.epoch);}
 @Override public int authorizedPendingCount(){return allowsAutorun()&&!autoCommitted815?autoPending815:0;}
 private static JSONObject json(Object...kv){try{JSONObject q=new JSONObject();for(int i=0;i<kv.length;i+=2)q.put((String)kv[i],kv[i+1]);return q;}catch(Exception e){throw new IllegalArgumentException(e);}}
 boolean isAuto819(){return autoGrant815!=null||semi825;}
 boolean finishing819(){return finishing805.get();}
 String terminal819(){return terminalCode;}
 private void status(String code){
   if(isAuto819()){
    android.content.SharedPreferences.Editor e=MoaStudyJob785.pref(ctx).edit().putString("autoRelayStatus815",code).putLong("autoStatusAt819",System.currentTimeMillis());
    if(code.startsWith("FAIL_")||code.startsWith("LOCAL_")&&!code.equals("LOCAL_ADAPTER_READY")&&!code.equals("LOCAL_ADAPTER_CONNECTED")||code.startsWith("CONSENT_REQUIRED"))e.putString("autoLastError819",code).putLong("autoLastErrorAt825",System.currentTimeMillis());
    if(code.startsWith("AUTORUN_")&&!code.equals("AUTORUN_HISTORICAL_END_IGNORED"))e.putString("autoLastServer819",code);
    e.apply();
   }
   emit.accept(json("type","relayStatus8","code",code));
 }
 private boolean alive(){Activity a=activity.get();return a!=null&&!a.isDestroyed()&&!a.isFinishing()&&web.get()!=null;}
 boolean granted805(){return held.get()&&granted.get()&&(!isAuto819()||scopePermitted815(autorunEpoch()));}
 boolean workerStarted805(){return worker805!=null;}
 void workerReady805(WebView w){if(!granted805()||worker805!=null)return;worker805=w;new Thread(()->begin(ENDPOINT),"moa-relay805-init").start();}
 void serviceLost805(){terminalCode="LOCAL_WORKER_STOPPED";revoke();MoaRelaySession s=session;if(s!=null)s.close();else finish();}
 void serviceFailed807(String code){if(!held.get()||finishing805.get())return;terminalCode=code;stopWithReason805();}
 private static boolean workerTrusted805(WebView w){return w!=null&&"https://familyjourney.local/__moa_relay805/index.html".equals(w.getUrl());}
 private static boolean trusted(WebView w){try{java.net.URI u=new java.net.URI(w.getUrl());return "https".equals(u.getScheme())&&"familyjourney.local".equals(u.getHost())&&u.getPort()==-1&&u.getUserInfo()==null;}catch(Exception e){return false;}}
 boolean busy(){return held.get();}
 void configure(JSONObject q){
  Activity a=activity.get(); if(!alive()||a==null||!a.hasWindowFocus()){status("RELAY_ACTIVITY_NOT_READY");return;} if(busy()){status("LOCAL_SESSION_ACTIVE");return;}
  final String p=q.optString("provider"),d=q.optString("day"),m=q.optString("media");
  if(!("claude".equals(p)||"chatgpt".equals(p))||!d.matches("\\d{4}-\\d{2}-\\d{2}")||!m.matches("[0-9]{1,18}")){status("INVALID_REQUEST");return;}
  if(!dialogOpen.compareAndSet(false,true)){status("RELAY_ALREADY_OPEN");return;}
  status("RELAY_CONSENT_PENDING");
  boolean validSaved=false;try{validSaved=keyMatches(credential.read());}catch(Exception ignored){}
  final boolean reuseSaved=validSaved;
  LinearLayout form=new LinearLayout(a);form.setOrientation(LinearLayout.VERTICAL);int pad=(int)(20*a.getResources().getDisplayMetrics().density);form.setPadding(pad,pad,pad,0);
  TextView explanation=new TextView(a);explanation.setText("선택 AI: "+p+"\n등록 사진 1장: "+d+" / "+m+"\n이 사진만 연결된 AI로 전송할 수 있습니다. 원본 영상·전체 갤러리·일기 글은 전송하지 않습니다. 자동 실행 시험이 아닙니다.");form.addView(explanation);
  EditText url=new EditText(a);url.setSingleLine(true);url.setHint("wss://…workers.dev/device");url.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);url.setText(ENDPOINT);url.setFocusable(false);url.setCursorVisible(false);form.addView(url);
  EditText key=new EditText(a);key.setSingleLine(true);key.setHint("최초 등록 또는 복구 시 기기 전용 키");key.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  if(reuseSaved){TextView saved=new TextView(a);saved.setText("기기 인증 등록됨 · 자동 재사용 (입력 불필요)");form.addView(saved);key.setVisibility(android.view.View.GONE);}else{TextView missing=new TextView(a);missing.setText("저장된 유효 인증키가 없습니다. 최초 1회 등록 시에만 입력하며 이후 자동 재사용합니다.");form.addView(missing);form.addView(key);}
  AlertDialog dialog=new AlertDialog.Builder(a).setTitle("외부 AI 사진 1장 연결 승인").setView(form).setNegativeButton("취소",(x,y)->status("CANCELLED")).setPositiveButton("이 사진 전송 허용",null).create();
  dialog.setOnDismissListener(x->dialogOpen.set(false));dialog.setOnCancelListener(x->status("CANCELLED"));dialog.setOnShowListener(x->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
   try{
    String endpoint=ENDPOINT,secret=reuseSaved?credential.read():key.getText().toString().trim();java.net.URI u=new java.net.URI(endpoint);
    if(!"wss".equals(u.getScheme())||u.getHost()==null||!u.getHost().endsWith(".workers.dev")||!"/device".equals(u.getRawPath())||u.getPort()!=-1||u.getUserInfo()!=null||u.getRawQuery()!=null||u.getRawFragment()!=null)throw new IllegalArgumentException();
    if(!ENDPOINT.equals(endpoint)){url.setError("기존 모아 서버 주소만 사용");return;}
    if(secret.isEmpty()){try{secret=credential.read();}catch(Exception missing){key.setError("기기 전용 인증키를 처음 한 번 입력해 주세요.");return;}}
    if(!keyMatches(secret)){key.setError("기기 전용 키 불일치 · Claude 커넥터 키가 아닌 모아 기기 키를 입력");return;}
    if(!reuseSaved)credential.save(secret);
    if(!ctx.getSharedPreferences("moa_relay8_private",0).edit().putString("endpoint",endpoint).commit())throw new IllegalStateException();
    key.setText("");if(MoaStudyJob785.ownsWorker()||!originalAiLock.compareAndSet(false,true)){status("SOL_WRITER_BUSY");dialog.dismiss();return;}
    held.set(true);finishing805.set(false);worker805=null;terminalCode="";nonce=UUID.randomUUID().toString();provider=p;day=d;media=m;granted.set(true);dialog.dismiss();status(reuseSaved?"RELAY_CREDENTIAL_SAVED":"LOCAL_ADAPTER_PREPARING");
    if(!MoaStudyJob785.startRelay805(a,this)){terminalCode="LOCAL_WORKER_START_FAILED";finish();}else MAIN.postDelayed(()->{if(granted805()&&worker805==null){terminalCode="LOCAL_WORKER_READY_TIMEOUT";stopWithReason805();}},30000);
   }catch(Exception e){if(reuseSaved){status("RELAY_CREDENTIAL_UNAVAILABLE");dialog.dismiss();}else key.setError("기기 전용 키 확인 필요");}
  }));dialog.show();
 }
 private static final int SCAN_LIMIT823=32;
 private void mediaDiag823(String stage,String key,String code){
  if(!isAuto819()||!key.matches("\\d{4}-\\d{2}-\\d{2}\\|v?[0-9]{1,18}"))return;
  String kind=key.split("\\|")[1].startsWith("v")?"video":"photo";
  MoaStudyJob785.pref(ctx).edit().putString("autoMedia823",stage+" "+key+" "+kind+" "+safeCode(code,"UNKNOWN")).putLong("autoMediaAt823",System.currentTimeMillis()).apply();
 }
 static boolean skippable823(String code){
  return java.util.Arrays.asList("IMAGE_UNAVAILABLE","IMAGE_DECODE_FAILED","IMAGE_ENCODE_FAILED","IMAGE_SIZE_LIMIT","MEDIA_FILE_UNAVAILABLE","MEDIA_PERMISSION_DENIED","MEDIA_UNAVAILABLE","MEDIA_SIZE_LIMIT","EMPTY_MEDIA","MEDIA_CHANGED","MEDIA_IO_FAILED").contains(code);
 }
 private boolean selectReadable823()throws Exception{
  org.json.JSONArray excluded=new org.json.JSONArray(),skipped=new org.json.JSONArray();
   for(String k:batchKeys825)excluded.put(k);
  MoaStudyJob785.pref(ctx).edit().putString("autoSkipped823","[]").apply();
  for(int i=0;i<=SCAN_LIMIT823;i++){
   if(!scopePermitted815(autorunEpoch())){terminalCode=scopeReason821(autorunEpoch());return false;}
   JSONObject inv=invoke("inventory815",json("epoch",autorunEpoch(),"provider",provider,"exclude823",excluded));
   if(!"inventory".equals(inv.optString("status"))||!scopePermitted815(autorunEpoch())){terminalCode=safeCode(inv.optString("code"),"LOCAL_SCOPE_CHECK_FAILED");return false;}
   autoPending815=Math.min(100000,inv.optInt("pending"));
   android.content.SharedPreferences.Editor edit=MoaStudyJob785.pref(ctx).edit().putInt("autoPending819",autoPending815);
   JSONObject previous=inv.optJSONObject("lastCommit823");if(previous!=null)edit.putString("autoJournal823",previous.toString());else edit.remove("autoJournal823");
   edit.apply();
   if(autoPending815<=0){terminalCode="AUTORUN_NOTHING_PENDING";return false;}
   String key=inv.optString("selected","");
   if(key.isEmpty()||"null".equals(key)||i==SCAN_LIMIT823){terminalCode="AUTORUN_MEDIA_SKIPPED_ALL";return false;}
   if(!key.matches("\\d{4}-\\d{2}-\\d{2}\\|v?[0-9]{1,18}")){terminalCode="LOCAL_SCOPE_CHECK_FAILED";return false;}
   String[] parts=key.split("\\|");day=parts[0];media=parts[1];
   mediaDiag823("PRE_READ",key,"STARTED");
   try{
    MoaRelayMedia pre=new MoaRelayMedia(ctx.getContentResolver(),(d,m)->scopePermitted815(autorunEpoch())&&day.equals(d)&&media.equals(m));
    approvedHash=pre.read(day,media,false).getString("originalSha256");
    if(!scopePermitted815(autorunEpoch())){terminalCode=scopeReason821(autorunEpoch());return false;}
    mediaDiag823("PRE_READ",key,"READABLE");return true;
   }catch(Exception e){
    if(!scopePermitted815(autorunEpoch())){terminalCode=scopeReason821(autorunEpoch());return false;}
    String code=MoaRelaySession.adapterFailure(e);mediaDiag823("PRE_READ",key,code);
    if(!skippable823(code)){terminalCode=code;return false;}
    excluded.put(key);skipped.put(json("key",key,"kind",media.startsWith("v")?"video":"photo","stage","PRE_READ","code",code,"at",System.currentTimeMillis()));
    MoaStudyJob785.pref(ctx).edit().putString("autoSkipped823",skipped.toString()).apply();
   }
  }
  terminalCode="AUTORUN_MEDIA_SKIPPED_ALL";return false;
 }
 private void begin(String endpoint){try{
  if(isAuto819()&&!selectReadable823()){finish();return;}
  JSONObject r=invoke("init",json("nonce",nonce,"provider",provider,"key",day+"|"+media,"autoEpoch",autorunEpoch()));
  if(!"ready".equals(r.optString("status"))||!granted.get()){terminalCode=safeCode(r.optString("code"),"LOCAL_ADAPTER_NOT_READY");finish();return;}
  // Read only the approved photo before advertising readiness; no payload leaves the phone.
  if(!isAuto819())try{MoaRelayMedia pre=new MoaRelayMedia(ctx.getContentResolver(),(d,m)->granted.get()&&day.equals(d)&&media.equals(m));approvedHash=pre.read(day,media,false).getString("originalSha256");}catch(Exception e){terminalCode=MoaRelaySession.adapterFailure(e);finish();return;}
  if(!granted.get()){finish();return;}
  status("LOCAL_ADAPTER_READY");initialized=true;
  MoaRelaySession s=new MoaRelaySession(this,code->{if("SESSION_STOPPED".equals(code))finish();else if(code.equals("SEMI_WINDOW_CLOSED")||code.startsWith("SEMI_")&&!code.equals("SEMI_WINDOW_OPEN")&&!code.equals("SEMI_PROGRESS")&&!code.equals("SEMI_WINDOW_REQUESTED")&&!code.equals("SEMI_CONSENT_SENT")&&!code.equals("SEMI_BATCH_NEXT_READY")||code.startsWith("FAIL_")||code.startsWith("LOCAL_JS_DEADLINE_")||"LOCAL_SESSION_LOST".equals(code)||"LOCAL_WEBVIEW_RPC_TIMEOUT".equals(code)||"LOCAL_WEBVIEW_RPC_FAILED".equals(code)){terminalCode=code;status(code);}else status(code);});session=s;
  if(!granted.get())throw new IllegalStateException();s.start(endpoint,credential);
  MAIN.postDelayed(this::monitor,2000);MAIN.postDelayed(()->{if(session==s)stopForCode819("SESSION_WINDOW_ENDED");},isSemi825()?Math.max(1L,semiRemaining825()):(autoGrant815==null?20:25)*60*1000L);
 }catch(Exception e){terminalCode=e instanceof java.util.concurrent.TimeoutException?"LOCAL_ADAPTER_TIMEOUT":"LOCAL_ADAPTER_NOT_READY";finish();}}
 private void monitor(){if(!held.get())return;if(isAuto819()&&!scopePermitted815(autorunEpoch())){terminalCode=scopeReason821(autorunEpoch());diag821("MONITOR",terminalCode);stopWithReason805();return;}if(!MoaStudyJob785.ownsRelay805(this)||!workerTrusted805(worker805)){serviceLost805();return;}MAIN.postDelayed(this::monitor,2000);}
 private JSONObject invoke(String operation,JSONObject payload)throws Exception{
  final CompletableFuture<JSONObject> f=new CompletableFuture<>();final String rid=UUID.randomUUID().toString();pendingId=rid;pending=f;
  MAIN.post(()->{WebView w=worker805;if(!granted.get()||!MoaStudyJob785.ownsRelay805(this)||!workerTrusted805(w)){f.completeExceptionally(new IllegalStateException("WEBVIEW_NOT_READY"));return;}
   if(isAuto819())w.onResume();
   w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.relayNative8("+JSONObject.quote(operation)+","+JSONObject.quote(rid)+",JSON.parse("+JSONObject.quote(payload.toString())+"))",null);
   // No UI timer/mailbox polling: service worker sends one correlated native callback.
  });try{return f.get(12,TimeUnit.SECONDS);}finally{if(pending==f){pending=null;pendingId="";}MAIN.post(()->{WebView w=worker805;if(workerTrusted805(w))w.evaluateJavascript("window.MoaInline755&&window.MoaInline755.relayClear803("+JSONObject.quote(rid)+")",null);});}
 }
 void reply805(String rid,String raw){if(!granted.get()||!MoaStudyJob785.ownsRelay805(this))return;try{reply(json("rid",rid,"result",new JSONObject(raw)));}catch(Exception ignored){}}
 void reply(JSONObject q){CompletableFuture<JSONObject> f=pending;JSONObject r=q.optJSONObject("result");if(f!=null&&r!=null&&pendingId.equals(q.optString("rid"))&&r.toString().length()<=8192)f.complete(r);}
 @Override public boolean ready(){return initialized&&granted805()&&worker805!=null&&MoaStudyJob785.ownsRelay805(this);}
 @Override public boolean allows(String p){return ready()&&provider.equals(p);}
 @Override public JSONObject call(String p,String method,JSONObject args)throws Exception{
  String phase="claimLearningJob".equals(method)?"CLAIM":"submitLearningCard".equals(method)?"SUBMIT":"COMMIT";
  diag821(phase,"RPC_STARTED");
  if(!allows(p)){String d=consentDiagnostic821(p);diag821(phase,d);return json("status","error","code",d);}
  boolean claim="claimLearningJob".equals(method);
   if(claim&&isAuto819()&&batchNeedsNext825){JSONObject next=advanceBatch825();if(next!=null)return next;}
   MoaRelayMedia reader=new MoaRelayMedia(ctx.getContentResolver(),(d,m)->allows(p)&&day.equals(d)&&media.equals(m));
  JSONObject input;try{input=reader.read(day,media,!claim);}catch(Exception e){mediaDiag823(phase,day+"|"+media,MoaRelaySession.adapterFailure(e));throw e;}String hash=input.getString("originalSha256");if(!hash.equals(approvedHash))return json("status","error","code","REVISION_CHANGED");
  JSONObject result=invoke("call",json("nonce",nonce,"provider",p,"method",method,"args",args,"snapshot",json("kind",media.startsWith("v")?"video":"photo","originalSha256",hash)));
  if(!allows(p)){String d=consentDiagnostic821(p);diag821(phase,d);return json("status","error","code",d);}
  String resultCode=result.optString("code","");if(resultCode.isEmpty())resultCode="RPC_"+result.optString("status","unknown").toUpperCase(java.util.Locale.ROOT);diag821(phase,safeCode(resultCode,"RPC_UNKNOWN"));
  if(claim&&"leased".equals(result.optString("status"))){JSONObject metadata=result.optJSONObject("media");if(metadata==null||!input.optString("kind").equals(metadata.optString("kind"))||!hash.equals(metadata.optString("originalSha256")))return json("status","error","code","REVISION_CHANGED");
   if(!hash.equals(reader.read(day,media,true).getString("originalSha256")))return json("status","error","code","REVISION_CHANGED");
   result.put("media",input.put("consent",true));}
  if(isAuto819()&&"commitLearningCard".equals(method)&&"committed".equals(result.optString("status"))&&result.optBoolean("localWriteVerified")){
    autoCommitted815=true;
     String job=result.optString("id","");String key=day+"|"+media;
     if(!job.isEmpty()&&batchJobs825.add(job)){batchKeys825.add(key);batchNeedsNext825=true;}
     MoaStudyJob785.pref(ctx).edit().putInt("autoBatchDone825",batchJobs825.size()).apply();
    MoaStudyJob785.pref(ctx).edit().remove("autoLastError819").putString("autoRpc821","COMMIT RPC_COMMITTED").putString("autoLastSuccessProvider825",provider).putString("autoSavedKey823",day+"|"+media).putLong("autoSavedAt823",System.currentTimeMillis()).putString("autoSavedJob823",result.optString("id","")).apply();
   }
  return result;
 }
 @Override public void revoke(){granted.set(false);initialized=false;CompletableFuture<JSONObject> f=pending;if(f!=null)f.completeExceptionally(new IllegalStateException());}
 void stop(){stopForCode819("SESSION_STOPPED");}
 void stopForCode819(String code){if(terminalCode.isEmpty())terminalCode=code;diag821("STOP",code);stopWithReason805();}
 private void stopWithReason805(){revoke();MoaRelaySession s=session;if(s!=null)s.close();else if(held.get())finish();else status("SESSION_STOPPED");}
 private void finish(){if(!finishing805.compareAndSet(false,true))return;revoke();final String n=nonce;final String last=terminalCode.isEmpty()?"SESSION_STOPPED":terminalCode;session=null;MAIN.post(()->{worker805=null;status(last);try{MoaStudyJob785.releaseRelay805(this);}finally{if(held.compareAndSet(true,false))originalAiLock.set(false);}});}
}
