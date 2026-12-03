from pathlib import Path
import sys,zipfile,hashlib,re
D=Path(__file__).resolve().parent
sys.path.insert(0,str(D.parent/'moa-r827-one-tap'))
from patch_free import manifest
def one(s,a,b):
 assert s.count(a)==1,(a[:120],s.count(a));return s.replace(a,b,1)
def ui(s):
 s=one(s,'function lifeSupplement831(v,x,sec){',(D/'life833.js').read_text()+'\nfunction lifeSupplement831(v,x,sec){')
 start=s.index(' const current=lifeConcepts831(x),all=new Map();',s.index('function lifeSupplement831('))
 end=s.index(' const visual=el(',start)
 s=s[:start]+" lifeMap833(v,mapBody,key(v));\n"+s[end:]
 # The map is a details container, not the child body, so attach loader to actual details.
 s=one(s,'lifeMap833(v,mapBody,key(v));','lifeMap833(v,map,key(v));mapBody.remove();')
 start=s.index("button('관련 영어 찾아보기',()=>{",s.index('function lifeSupplement831('))
 end=s.index(",button('개인 표현 저장'",start)
 s=s[:start]+"""button('관련 영어 찾아보기',async()=>{results.replaceChildren();const q=ko.value.trim();if(!q)return;results.append(el('p','등록 학습카드 검색 중…'));try{const rows=await lifeFindAll833(q);if(!results.isConnected||ko.value.trim()!==q)return;results.replaceChildren();for(const a of rows){const d=el('div');d.append(button(a.en,()=>{en.value=a.en}),el('small',a.ko+' · '+(a.key?a.key.split('|')[0]+' 저장 학습카드':a.kind||'도감')));results.append(d)}if(!rows.length)results.append(el('p','관련 기존 표현 없음 · 자유 AI 번역 결과가 아닙니다. 직접 영어를 기록할 수 있습니다.'))}catch(e){results.replaceChildren(el('p','표현 검색 실패 · '+e.message))}})"""+s[end:]
 s=one(s,'기존 도감 검색과 직접 기록 · 새 AI 번역 호출 없음','등록된 전체 Sol 카드와 도감에서 유사 표현 검색 · 새로운 문장 AI 번역은 아님')
 s=one(s,' sec.append(map,visual,note,meta)',' lifeMeta833(v,meta);sec.append(map,visual,note,meta);lifeAdaptive833(v,sec)')
 a=s.index('function realLink(text){');b=s.index('\nfunction previewStop',a)
 s=s[:a]+"function realLink(text){return button('원어민 영상',()=>lifeVideoChoice833(text))}"+s[b:]
 s=one(s,"'free827Pick','free827Clipboard'].includes(op)","'free827Pick','free827Clipboard','free827LifeMeta'].includes(op)")
 return s
def patch(base,out,dex=None,recovery=False):
 expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else 'f98b273754eec32df6f89c6eab8b5eb1fb975ab8bfe79b3a50267f2a4f76872b'
 assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
 with zipfile.ZipFile(base) as z,zipfile.ZipFile(out,'w') as w:
  changes={'AndroidManifest.xml':manifest(z.read('AndroidManifest.xml'),827 if recovery else 831,834 if recovery else 833,False)}
  if not recovery:
   ai='assets/web/moa-r755-inline-ai.js';mail='assets/web/moa-r711-mailbox.js'
   changes[ai]=ui(z.read(ai).decode()).encode()
   changes[mail]=one(z.read(mail).decode(),"'free827Pick','free827Clipboard'].includes(j.op)","'free827Pick','free827Clipboard','free827LifeMeta'].includes(j.op)").encode()
   changes['classes27.dex']=dex.read_bytes()
  for i in z.infolist():w.writestr(i,changes.get(i.filename,z.read(i.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as b:
  assert b.testzip() is None and a.namelist()==b.namelist()
  assert {k for k in a.namelist() if a.read(k)!=b.read(k)}==set(changes)
 print('R834_EXACT_R827_RECOVERY_PASS' if recovery else 'R833_EXACT_PATCH_SCOPE_PASS',list(changes))
if __name__=='__main__':patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,sys.argv[1]=='recovery')
