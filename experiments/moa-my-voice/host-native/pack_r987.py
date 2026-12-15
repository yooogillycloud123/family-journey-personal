import copy,hashlib,pathlib,re,struct,sys,zipfile
def candidate(m):return bump(m,985,987)
from patch_r871 import bump
assert hashlib.sha256(pathlib.Path(sys.argv[1]).read_bytes()).hexdigest()=='b6b2b95be38048feb1713da5a25b937d2c0ded555fb3427009314d3448d7016b', 'Exact final R985 unsigned base required'
a=zipfile.ZipFile(sys.argv[1]);host='classes28.dex';manifest='AndroidManifest.xml'
new=pathlib.Path(sys.argv[2]).read_bytes()
prior=a
web='assets/web/app.js'; index='assets/web/index.html'
def once(s,old,new):
 assert s.count(old)==1,old
 return s.replace(old,new)
js=a.read(web).decode('utf8')
html=a.read(index).decode('utf8')
html=once(html,'<button type="button" data-voice-section="assistant983"><strong>MOA 음성 비서</strong><br><small id="moa983-assistant-label">상태 확인 중</small></button>','')
js=once(js,"\n  const va=$('#moa983-assistant-label');if(va)va.textContent=s.assistantActive983?(s.status==='voice_preparing'?'음성 비서 준비 중':s.assistantDiag983||'호출어 대기 · 모아야'):'음성 비서 꺼짐';","")
assert 'data-voice-section="assistant983"' not in html and 'data-voice-section="living983"' in html
over={manifest:candidate(a.read(manifest)),host:new,web:js.encode(),index:html.encode()}
def classes(b):
 u=lambda x:struct.unpack_from('<I',b,x)[0]
 so,to,cn,co=u(60),u(68),u(96),u(100)
 def string(i):
  x=u(so+4*i)
  while b[x]&128:x+=1
  x+=1
  return b[x:b.index(b'\0',x)].decode('utf8','replace')
 return {string(u(to+4*u(co+32*i))) for i in range(cn)}
old=classes(a.read(host));now=classes(new)
assert not {x for x in old-now if '$ExternalSynthetic' not in x},old-now
assert {'Lcom/juhyeon/familyjournea/myvoice/VoiceContext945Viewer;','Lcom/juhyeon/familyjournea/myvoice/VoiceDiary945Hook;','Lcom/juhyeon/familyjournea/myvoice/QuickRecord945Restore;'}<=now
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in a.infolist():
  x=i.filename;q=copy.copy(i);q.extra=b''
  c.writestr(q,over.get(x,a.read(x)))
 for i in prior.infolist():
  x=i.filename;rq=copy.copy(i);rq.extra=b''
  r.writestr(rq,bump(prior.read(x),985,988) if x==manifest else prior.read(x))
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None, c.testzip()
 assert r.testzip() is None, r.testzip()
 assert set(a.namelist())==set(c.namelist())==set(r.namelist())
 assert {x for x in a.namelist() if a.read(x)!=c.read(x)}==set(over)
 assert {x for x in prior.namelist() if prior.read(x)!=r.read(x)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R987_PROTECTED_ZIP_ENTRIES_AND_R988_EXACT_RECOVERY_PASS',len(a.namelist())-len(over))
