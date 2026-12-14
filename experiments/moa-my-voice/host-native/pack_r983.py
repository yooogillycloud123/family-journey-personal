import copy,hashlib,pathlib,re,struct,sys,zipfile
def candidate(m):return bump(m,981,983)
from patch_r871 import bump
a=zipfile.ZipFile(sys.argv[1]);host='classes28.dex';manifest='AndroidManifest.xml'
new=pathlib.Path(sys.argv[2]).read_bytes()
prior=a
assets=pathlib.Path(sys.argv[5]); additions={f'assets/moa_kws983/{p.name}':p.read_bytes() for p in assets.iterdir() if p.is_file()}
assert {'assets/moa_kws983/'+x for x in ('encoder.int8.onnx','decoder.int8.onnx','joiner.int8.onnx','tokens.txt','keywords.txt','bpe.model','checks.properties')}<=set(additions)
assert not set(additions)&set(a.namelist())
web='assets/web/moa-r483-vertical-calendar.js'
js=a.read(web).decode('utf8')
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
def web983(x,b):
 s=b.decode('utf8')
 if x=='assets/web/index.html':
  old='<div class="moa871-stats"><button type="button" class="moa959-metric" data-voice-section="metric:pending">'
  assert s.count(old)==1
  new='<div class="moa873-auto" style="margin:8px 0 12px"><div><b>모아 음성 비서</b><small id="moa983-assistant-state">상태 확인 중</small></div><button type="button" data-voice-section="assistant983" aria-label="모아 음성 비서 설정"><span id="moa983-assistant-toggle">—</span></button></div>'
  s=s.replace(old,new+old,1)
  old='<button type="button" data-voice-section="learn">영어 학습</button>'
  assert s.count(old)==1
  s=s.replace(old,old+'<button type="button" data-voice-section="living983">Living English · 개념·어휘</button>',1)
 elif x=='assets/web/app.js':
  old="const live=s.status==='recording';"
  assert s.count(old)==1
  s=s.replace(old,"const live=s.status==='recording'||s.status==='paused';",1)
  old="status.textContent=live?'● 녹음 중':s.status==='stopped'?'녹음 대기':'녹음 상태 · '+s.status;"
  assert s.count(old)==1
  s=s.replace(old,"status.textContent=s.status==='paused'?'● 일시정지':live?'● 녹음 중':s.status==='saving'?'녹음 저장 중':'녹음 대기'; $('#moa983-assistant-toggle').textContent=s.assistantActive983?'ON':'OFF'; $('#moa983-assistant-state').textContent=s.assistantIdle983?'호출 대기 · 일반 음성 미저장':s.assistantActive983?(live?'음성 명령 사용 가능':'준비·저장 중'):'꺼짐 · 눌러서 활성화';",1)
  s=s.replace("btn.disabled=false;btn.textContent=live?", "btn.disabled=s.status==='saving'||s.status==='voice_preparing';btn.textContent=live?",1)
 else:raise ValueError(x)
 return s.encode('utf8')
webs={'assets/web/index.html','assets/web/app.js'}
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in a.infolist():
  x=i.filename;q=copy.copy(i);q.extra=b''
  c.writestr(q,candidate(a.read(x)) if x==manifest else new if x==host else web983(x,a.read(x)) if x in webs else a.read(x))
 for name,data in sorted(additions.items()):c.writestr(name,data,compress_type=zipfile.ZIP_DEFLATED)
 for i in prior.infolist():
  x=i.filename;rq=copy.copy(i);rq.extra=b''
  r.writestr(rq,bump(prior.read(x),981,984) if x==manifest else prior.read(x))
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None, c.testzip()
 assert r.testzip() is None, r.testzip()
 assert set(a.namelist())==set(r.namelist()) and set(c.namelist())==set(a.namelist())|set(additions)
 assert {x for x in a.namelist() if a.read(x)!=c.read(x)}=={manifest,host}|webs
 assert {x for x in prior.namelist() if prior.read(x)!=r.read(x)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R983_PROTECTED_ZIP_ENTRIES_AND_R984_EXACT_RECOVERY_PASS',len(a.namelist())-4)
