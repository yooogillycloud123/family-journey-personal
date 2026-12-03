from pathlib import Path
import sys,zipfile,hashlib
D=Path(__file__).resolve().parent
sys.path.insert(0,str(D.parent/'moa-r827-one-tap'))
from patch_free import manifest
def exact(s,a,b):
 assert s.count(a)==1,(a[:120],s.count(a))
 return s.replace(a,b,1)
def apply(s):
 s=exact(s,'function lifeSupplement831(v,x,sec){',(D/'life833.js').read_text()+'\nfunction lifeSupplement831(v,x,sec){')
 a=s.index(' const current=lifeConcepts831(x),all=new Map();',s.index('function lifeSupplement831(v,x,sec){'))
 b=s.index(" const visual=el('details');",a)
 s=s[:a]+' lifeMap833(map,mapBody);\n'+s[b:]
 s=exact(s,"const arr=[...lifeRows831,...lifeData831.patterns].filter(a=>a.ko.includes(q)||q.includes(a.ko)).slice(0,8);","const arr=lifePhraseSearch833([...lifeRows831,...lifeData831.patterns,...lifeNotebookRead831()],q);")
 s=exact(s," sec.append(map,visual,note,meta)"," lifeMetadata833(v,meta);sec.append(map,visual,note,meta)")
 s=exact(s,"let practiceOrder=lifeShuffle831(lifePractice831);","let practiceOrder=lifeOrder833(lifePractice831,lifeReadProgress831());")
 s=exact(s,"if(id==='practice')practiceOrder=lifeShuffle831(lifePractice831);","if(id==='practice')practiceOrder=lifeOrder833(lifePractice831,lifeReadProgress831());")
 # retain existing embedded viewer as opt-in alternative; external uses existing native openUrl route.
 a=s.index('function realLink(text){');b=s.index('\n',a)
 original=s[a:b].replace("function realLink(text)","function lifeEmbedded833(text)").replace("button('원어민 영상'","button('앱 내부 영상'")
 s=s[:a]+original+"\nfunction realLink(text){const row=el('span','','ma769-actions');row.append(button('원어민 영상 · 전체 화면',()=>lifeVideo833(text)),lifeEmbedded833(text));return row}"+s[b:]
 s=exact(s,"host.append(realLink(a.en),button('외부 브라우저로 원어민 영상',()=>lifeExternal831(a.en)))","host.append(realLink(a.en))")
 return s
def patch(base,out,recovery=False):
 expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else 'f98b273754eec32df6f89c6eab8b5eb1fb975ab8bfe79b3a50267f2a4f76872b'
 assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
 with zipfile.ZipFile(base) as z,zipfile.ZipFile(out,'w') as w:
  c={'AndroidManifest.xml':manifest(z.read('AndroidManifest.xml'),827 if recovery else 831,834 if recovery else 833,False)}
  if not recovery:
   k='assets/web/moa-r755-inline-ai.js';c[k]=apply(z.read(k).decode()).encode()
  for i in z.infolist():w.writestr(i,c.get(i.filename,z.read(i.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as b:
  assert b.testzip() is None and a.namelist()==b.namelist()
  assert {k for k in a.namelist() if a.read(k)!=b.read(k)}==set(c)
 print('EXACT_PATCH_SCOPE_PASS',list(c))
if __name__=='__main__':patch(Path(sys.argv[2]),Path(sys.argv[3]),sys.argv[1]=='recovery')
