import copy,hashlib,pathlib,re,struct,sys,zipfile
from version1001 import bump
assert len(sys.argv)==5
assert hashlib.sha256(pathlib.Path(sys.argv[1]).read_bytes()).hexdigest()=='416647ade9c94869ffa95a5e7db2d244a16807d9ff4060f73c254302a2757bf2'
a=zipfile.ZipFile(sys.argv[1]);host='classes28.dex';manifest='AndroidManifest.xml'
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
assert 'Lcom/juhyeon/familyjournea/myvoice/StudyUi1005;' in now
assert 'Lcom/juhyeon/familyjournea/myvoice/VoiceRepair1007;' in now
assert 'Lcom/juhyeon/familyjournea/myvoice/VoiceTransport1009;' in now
assert 'Lcom/juhyeon/familyjournea/myvoice/VoiceRollback1013;' in now
assert 'Lcom/juhyeon/familyjournea/myvoice/VoiceLocalRun1017;' in now
assert 'Lcom/juhyeon/familyjournea/myvoice/VoiceRetry1021;' in now
for version,target in [(1021,sys.argv[3]),(1022,sys.argv[4])]:
 over={manifest:bump(a.read(manifest),1017,version)}
 if version==1021:over[host]=new
 with zipfile.ZipFile(target,'w',allowZip64=False) as out:
  for i in a.infolist():
   q=copy.copy(i);q.extra=b'';x=i.filename;out.writestr(q,over.get(x,a.read(x)))
 with zipfile.ZipFile(target) as out:
  assert out.testzip() is None
  assert set(a.namelist())==set(out.namelist())
  assert {x for x in a.namelist() if a.read(x)!=out.read(x)}==set(over)
  seen=set()
  for x in out.namelist():
   if re.fullmatch(r'classes\d*\.dex',x):
    k=classes(out.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print('R'+str(version)+'_EXACT_R1017_PROTECTED_PAYLOAD_PASS')
