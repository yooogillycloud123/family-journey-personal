import copy,hashlib,pathlib,re,struct,sys,zipfile
from patch_r871 import bump
def sha(p):return hashlib.sha256(pathlib.Path(p).read_bytes()).hexdigest()
assert sha(sys.argv[1])=='d02d70ea84558739cb54683d609e574da5e7ed40d8cc4db1221e1633e18e847e'
assert sha(sys.argv[5])=='17f944ccd6fba74447149a50953025c6ec1b2de6543582137621fe50dc5d1437'
a=zipfile.ZipFile(sys.argv[1]);prior=zipfile.ZipFile(sys.argv[5]);host='classes28.dex';manifest='AndroidManifest.xml'
new=pathlib.Path(sys.argv[2]).read_bytes()
diary=pathlib.Path(sys.argv[6]).read_bytes()
inline=pathlib.Path(sys.argv[7]).read_bytes()
assert hashlib.sha256(a.read('classes27.dex')).hexdigest()=='ee44664d9038d35d081647b0a5d7b5738c8e799f1d7bbdfb374eee30cda0c80d'
assert hashlib.sha256(a.read('assets/web/moa-r755-inline-ai.js')).hexdigest()=='73839a38924622ca6bceb7252a95f78704572ca5da9b52b52533b7cbad14d072'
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
assert {'Lcom/juhyeon/familyjournea/myvoice/KnowledgeUniversal991;','Lcom/juhyeon/familyjournea/myvoice/KnowledgeBackup989;','Lcom/juhyeon/familyjournea/myvoice/LivingKnowledge987;'}<=now
over={manifest:bump(a.read(manifest),989,991),host:new,'classes27.dex':diary,'assets/web/moa-r755-inline-ai.js':inline}
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in a.infolist():
  q=copy.copy(i);q.extra=b'';x=i.filename;c.writestr(q,over.get(x,a.read(x)))
 for i in prior.infolist():
  q=copy.copy(i);q.extra=b'';x=i.filename;r.writestr(q,bump(prior.read(x),977,992) if x==manifest else prior.read(x))
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None and r.testzip() is None
 assert set(a.namelist())==set(c.namelist()) and set(prior.namelist())==set(r.namelist())
 assert {x for x in a.namelist() if a.read(x)!=c.read(x)}==set(over)
 assert {x for x in prior.namelist() if prior.read(x)!=r.read(x)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R991_PROTECTED_PAYLOAD_R992_EXACT_R977_RECOVERY_PASS')
