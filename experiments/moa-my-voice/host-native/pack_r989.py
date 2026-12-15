import copy,hashlib,pathlib,re,struct,sys,zipfile
from patch_r871 import bump
def sha(p):return hashlib.sha256(pathlib.Path(p).read_bytes()).hexdigest()
assert sha(sys.argv[1])=='58b45e217831f30f35be1c377d8c5e98bb7523c59128427706565854c2584072'
assert sha(sys.argv[5])=='17f944ccd6fba74447149a50953025c6ec1b2de6543582137621fe50dc5d1437'
a=zipfile.ZipFile(sys.argv[1]);prior=zipfile.ZipFile(sys.argv[5]);host='classes28.dex';manifest='AndroidManifest.xml'
new=pathlib.Path(sys.argv[2]).read_bytes()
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
assert {'Lcom/juhyeon/familyjournea/myvoice/KnowledgeAuto989;','Lcom/juhyeon/familyjournea/myvoice/KnowledgeBackup989;','Lcom/juhyeon/familyjournea/myvoice/LivingKnowledge987;'}<=now
over={manifest:bump(a.read(manifest),987,989),host:new}
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in a.infolist():
  q=copy.copy(i);q.extra=b'';x=i.filename;c.writestr(q,over.get(x,a.read(x)))
 for i in prior.infolist():
  q=copy.copy(i);q.extra=b'';x=i.filename;r.writestr(q,bump(prior.read(x),977,990) if x==manifest else prior.read(x))
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None and r.testzip() is None
 assert set(a.namelist())==set(c.namelist()) and set(prior.namelist())==set(r.namelist())
 assert {x for x in a.namelist() if a.read(x)!=c.read(x)}==set(over)
 assert {x for x in prior.namelist() if prior.read(x)!=r.read(x)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R989_PROTECTED_PAYLOAD_R990_EXACT_R977_RECOVERY_PASS')
