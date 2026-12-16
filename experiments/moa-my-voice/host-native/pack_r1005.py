import copy,hashlib,pathlib,re,struct,sys,zipfile
from version1001 import bump
# Exact R1003 production build, unsigned original artifact. Original signer verified separately.
assert len(sys.argv)==5
base,hostfile,candidate,recovery=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="23821e1e5d4248b5c84eb38715eab9c3eb815eb9d9e3e6536c960081b9e278da"
a=zipfile.ZipFile(base)
manifest="AndroidManifest.xml";host="classes28.dex"
def classes(b):
 u=lambda x:struct.unpack_from('<I',b,x)[0]
 so,to,cn,co=u(60),u(68),u(96),u(100)
 def string(i):
  x=u(so+4*i)
  while b[x]&128:x+=1
  x+=1
  return b[x:b.index(b'\0',x)].decode('utf8','replace')
 return {string(u(to+4*u(co+32*i))) for i in range(cn)}
new=pathlib.Path(hostfile).read_bytes()
old=classes(a.read(host));now=classes(new)
# javac/D8 may renumber synthetic anonymous helpers; every named class must survive.
assert not {x for x in old-now if '$ExternalSynthetic' not in x and not re.search(r'\$\d+;$',x)},old-now
assert 'Lcom/juhyeon/familyjournea/myvoice/LearningUi1005;' in now
for name,over in [(candidate,{manifest:bump(a.read(manifest),1003,1005),host:new}),(recovery,{manifest:bump(a.read(manifest),1003,1006)})]:
 with zipfile.ZipFile(name,'w',allowZip64=False) as out:
  for info in a.infolist():
   q=copy.copy(info);q.extra=b'';out.writestr(q,over.get(info.filename,a.read(info.filename)))
 with zipfile.ZipFile(name) as out:
  assert out.testzip() is None
  assert set(a.namelist())==set(out.namelist())
  assert {x for x in a.namelist() if a.read(x)!=out.read(x)}==set(over)
  seen=set()
  for x in out.namelist():
   if re.fullmatch(r'classes\d*\.dex',x):
    k=classes(out.read(x));assert not(seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R1005_EXACT_R1003_SCOPE_PASS',name,sorted(over))
