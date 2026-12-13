import copy,hashlib,pathlib,re,struct,sys,zipfile
def candidate(m):return bump(m,957,959)
from patch_dashboard959 import dashboard
from patch_r871 import bump
a=zipfile.ZipFile(sys.argv[1]);host='classes28.dex';manifest='AndroidManifest.xml'
new=pathlib.Path(sys.argv[2]).read_bytes()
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
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in a.infolist():
  x=i.filename;q=copy.copy(i);q.extra=b''
  c.writestr(q,candidate(a.read(x)) if x==manifest else new if x==host else dashboard(x,a.read(x)) if x in {'assets/web/index.html','assets/web/app.js','assets/web/moa-r871-voice.css'} else a.read(x))
  rq=copy.copy(i);rq.extra=b''
  r.writestr(rq,bump(a.read(x),957,960) if x==manifest else a.read(x))
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None, c.testzip()
 assert r.testzip() is None, r.testzip()
 assert set(a.namelist())==set(c.namelist())==set(r.namelist())
 assert {x for x in a.namelist() if a.read(x)!=c.read(x)}=={manifest,host,'assets/web/index.html','assets/web/app.js','assets/web/moa-r871-voice.css'}
 assert {x for x in a.namelist() if a.read(x)!=r.read(x)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R959_PROTECTED_ZIP_ENTRIES_AND_R960_EXACT_RECOVERY_PASS',len(a.namelist())-5)
