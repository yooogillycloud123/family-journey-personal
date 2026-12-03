from pathlib import Path
import sys
p=Path(sys.argv[1]);s=p.read_text()
def rep(a,b):
 global s
 assert s.count(a)==1,('anchor',a[:120],s.count(a))
 s=s.replace(a,b,1)
rep("async function autorunInventory815({readScope,readKeys,readLegacy,stillAllowed,limit=100000}){","async function autorunInventory815({readScope,readKeys,readLegacy,stillAllowed,limit=100000,exclude823=[],readJournal823=async()=>null}){")
rep("let pending=0,videoPending=0,selected=null;","const excluded=new Set(Array.isArray(exclude823)?exclude823.filter(k=>typeof k==='string'&&/^\\d{4}-\\d{2}-\\d{2}\\|v?\\d{1,18}$/.test(k)).slice(0,32):[]);\n let pending=0,videoPending=0,selected=null;")
rep("pending++;if(!selected||key.localeCompare(selected)<0)selected=key;","pending++;if(!excluded.has(key)&&(!selected||key.localeCompare(selected)<0))selected=key;")
rep("return {status:'inventory',pending:Math.min(pending,limit),videoPending,selected};","""let lastCommit823=null;
 try{const x=await readJournal823();if(x?.status==='committed'&&typeof x.key==='string'&&/^\\d{4}-\\d{2}-\\d{2}\\|v?\\d{1,18}$/.test(x.key)&&typeof x.id==='string'&&/^[0-9a-f-]{36}$/i.test(x.id))lastCommit823={key:x.key,id:x.id,registered:latest.has(x.key),cardPresent:keys.has(x.key)||Object.hasOwn(legacyB,x.key)};}catch{}
 permitted();
 return {status:'inventory',pending:Math.min(pending,limit),videoPending,selected,lastCommit823};""")
rep("return autorunInventory815({stillAllowed:allowed,readScope:", """return autorunInventory815({stillAllowed:allowed,exclude823:data.exclude823,readJournal823:async()=>{let db;try{db=await new Promise((yes,no)=>{const r=indexedDB.open('moa.relay.r5.journal',1);r.onupgradeneeded=()=>{r.transaction.abort()};r.onsuccess=()=>yes(r.result);r.onerror=()=>no(r.error)});return await new Promise((yes,no)=>{const t=db.transaction('jobs','readonly'),r=t.objectStore('jobs').get('current');r.onsuccess=()=>yes(r.result);r.onerror=()=>no(r.error)})}finally{db?.close()}},readScope:""")
rep("const labels={AUTORUN_MODE_PROBE_ONLY:", "const labels={AUTORUN_MEDIA_SKIPPED_ALL:'읽을 수 있는 미생성 항목 없음 · 재확인 대기',AUTORUN_MODE_PROBE_ONLY:")
rep("+(x.externalRpc821?' · RPC '+x.externalRpc821:'')+ctl;", "+(x.externalRpc821?' · RPC '+x.externalRpc821:'')+ctl+mediaStatus823(x);")
rep("function externalStatusText817(){", """function mediaStatus823(x){
 let out='';try{const list=JSON.parse(x.externalSkipped823||'[]');if(Array.isArray(list)&&list.length)out+=' · 건너뜀 '+list.length+'건: '+list.map(z=>z.key+' '+z.kind+' '+z.code).join(', ');}catch{}
 if(x.externalMedia823)out+=' · 미디어 '+x.externalMedia823;
 if(x.externalSavedKey823)out+=' · 최근 저장 '+x.externalSavedKey823;
 try{const j=JSON.parse(x.externalJournal823||'null');if(j?.key&&!x.externalSavedKey823)out+=' · 이전 저장 '+j.key+(j.registered?' · 등록 유지':' · 등록 목록 없음')+(j.cardPresent?' · 카드 있음':' · 카드 없음');}catch{}
 return out;
}
function externalStatusText817(){""")
p.write_text(s)
