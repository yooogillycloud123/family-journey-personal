from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
def rep(a,b):
 global s
 assert s.count(a)==1,('anchor',a[:120],s.count(a))
 s=s.replace(a,b,1)
rep("async function relayNative8(op,rid,data){","async function rotateRelayBatch825(host,data,permitted){\n const fail=code=>({status:'error',code});\n if(!data||data.provider!=='claude'||data.oldNonce===data.nonce||!permitted(data)||!host.isActive())return fail('CONSENT_REQUIRED');\n const r=await host.revoke(data.oldNonce);\n if(r?.status!=='revoked')return fail(r?.code||'LOCAL_BATCH_REVOKE_FAILED');\n if(!permitted(data))return fail('CONSENT_REQUIRED');\n const n=await host.init(data.nonce,data.provider,data.key,String(data.autoEpoch||''));\n if(n?.status==='ready'&&!permitted(data)){await host.revoke(data.nonce);return fail('CONSENT_REQUIRED')}\n return n;\n}\nasync function relayNative8(op,rid,data){")
rep("  else if(op==='call')result=await relayHost8.call(data.nonce,data.provider,data.method,data.args,data.snapshot);","  else if(op==='rotate825'){\n   const permitted=d=>RELAY805&&d.provider==='claude'&&readEngine7(localStorage).valid&&readEngine7(localStorage).engine===d.provider&&!relayLegacyBusy8()&&window.MoaRelayNative805?.scopePermitted815?.(String(d.autoEpoch||''))===true;\n   result=await rotateRelayBatch825(relayHost8,data,permitted);\n   if(result.status==='ready')relay8Key=data.key;\n  }\n  else if(op==='call')result=await relayHost8.call(data.nonce,data.provider,data.method,data.args,data.snapshot);")
p.write_text(s)
