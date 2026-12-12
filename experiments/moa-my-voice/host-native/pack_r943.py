import copy,hashlib,pathlib,re,struct,sys,zipfile
from patch_context_manifest943 import candidate
from patch_r871 import bump
a=zipfile.ZipFile(sys.argv[1]);host='classes28.dex';manifest='AndroidManifest.xml'
new=pathlib.Path(sys.argv[2]).read_bytes()
web='assets/web/moa-r483-vertical-calendar.js'
js=a.read(web).decode('utf8')
needle="  const story=elem('section','moa-r469-story');".lstrip()
assert js.count(needle)==1
js=js.replace(needle,"const context943=btn('이 사진·영상으로 말하기',()=>{const m=dayMedia(ui.idx);if(!m)return;const v=isVideo(m);const id=String(m.id).replace(/^v/,'');if(/^\\d{1,19}$/.test(id)&&window.MoaVoiceNav871?.context943)window.MoaVoiceNav871.context943(id,v);else alert('이 자료는 직접 선택하여 연결하세요.');},'moa-r475-save-note');wrap.append(context943);\n "+needle)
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
assert not {x for x in old-now if '$$ExternalSynthetic' not in x},old-now
assert {'Lcom/juhyeon/familyjournea/myvoice/QuickRecord943Widget;','Lcom/juhyeon/familyjournea/myvoice/VoiceContext943Activity;','Lcom/juhyeon/familyjournea/myvoice/QuickRecord943GestureActivity;'}<=now
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in a.infolist():
  x=i.filename;q=copy.copy(i);q.extra=b''
  c.writestr(q,candidate(a.read(x)) if x==manifest else new if x==host else js.encode('utf8') if x==web else a.read(x))
  rq=copy.copy(i);rq.extra=b''
  r.writestr(rq,bump(a.read(x),941,944) if x==manifest else a.read(x))
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None, c.testzip()
 assert r.testzip() is None, r.testzip()
 assert set(a.namelist())==set(c.namelist())==set(r.namelist())
 assert {x for x in a.namelist() if a.read(x)!=c.read(x)}=={manifest,host,web}
 assert {x for x in a.namelist() if a.read(x)!=r.read(x)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R943_PROTECTED_ZIP_ENTRIES_AND_R944_EXACT_RECOVERY_PASS',len(a.namelist())-3)
