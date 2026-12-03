from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
def rep(a,b):
 global s
 assert s.count(a)==1,('anchor',a[:100],s.count(a))
 s=s.replace(a,b,1)
rep("  const enabled=s=>active===s&&s.epoch===epoch&&selected(s.provider)&&!legacyBusy()&&(!s.autoEpoch||window.MoaRelayNative805?.scopePermitted815?.(s.autoEpoch)===true);", """  function denial821(s,nonce,provider){
   if(!s||active!==s)return 'CONSENT_REQUIRED_JS_SESSION';
   if(nonce!==s.nonce)return 'CONSENT_REQUIRED_JS_NONCE';
   if(provider!==s.provider)return 'CONSENT_REQUIRED_PROVIDER';
   if(s.epoch!==epoch)return 'CONSENT_REQUIRED_JS_EPOCH';
   if(!selected(s.provider))return 'CONSENT_REQUIRED_ENGINE';
   if(legacyBusy())return 'CONSENT_REQUIRED_SOL_BUSY';
   if(s.autoEpoch){try{if(window.MoaRelayNative805?.scopePermitted815?.(s.autoEpoch)!==true)return 'CONSENT_REQUIRED_SCOPE';}catch{return 'CONSENT_REQUIRED_SCOPE_BRIDGE';}}
   return '';
  }
  const enabled=s=>!denial821(s,s?.nonce,s?.provider);""")
rep("const s=active;if(!s||s.nonce!==nonce||s.provider!==provider||!enabled(s))return fail('CONSENT_REQUIRED');","const s=active;const denial=denial821(s,nonce,provider);if(denial){relayDiag8({method,code:denial,ms:0});return fail(denial)}")
rep("relayDiag8({method,code:String(result?.code||result?.status||''),ms:Date.now()-t0});return enabled(s)?result:fail('CONSENT_REQUIRED');","const denied=denial821(s,nonce,provider);const checked=denied?fail(denied):result?.code==='CONSENT_REQUIRED'?fail('CONSENT_REQUIRED_JS_ADAPTER'):result;relayDiag8({method,code:String(checked?.code||checked?.status||''),ms:Date.now()-t0});return checked;")
rep("return {engine:readEngine7(localStorage).engine||'',request:externalRequest817};","let explicit=false;try{explicit=localStorage.getItem(ENGINE7_KEY)!==null&&readEngine7(localStorage).valid;}catch{}return {engine:readEngine7(localStorage).engine||'',engineExplicit821:explicit,request:externalRequest817};")
rep("+' · 최근 오류 '+x.externalError819","+' · 최근 오류 '+x.externalError819") if False else None
rep("+(x.externalError819?' · 최근 오류 '+x.externalError819:'')+ctl;","+(x.externalError819?' · 최근 오류 '+x.externalError819:'')+(x.externalRpc821?' · RPC '+x.externalRpc821:'')+ctl;")
p.write_text(s)
