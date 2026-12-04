from pathlib import Path
import sys,zipfile,hashlib
sys.path.insert(0,str(Path(__file__).resolve().parent.parent/'moa-r835-gallery-first'))
from patch835 import manifest
base,out=map(Path,sys.argv[2:4]);recovery=sys.argv[1]=='recovery'
expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else '465d43b5704891eaea6e3f4ad91ae64086369421c8bfbd3a1bf90b04dc7774cc'
assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
 changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),827 if recovery else 845,848 if recovery else 847,False)}
 adds={}
 if not recovery:
  changes['classes27.dex']=Path(sys.argv[4]).read_bytes()
  for name in ('moa-utterance847.sqlite','moa-utterance847.json','moa-utterance847.html'):
   path=(Path(sys.argv[5])/name) if not name.endswith('.html') else Path(__file__).with_name(name)
   adds['assets/'+name]=path.read_bytes()
 for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
 for n,body in adds.items():
  assert n not in a.namelist();z.writestr(n,body,compress_type=zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
 assert z.testzip() is None
 assert set(z.namelist())==set(a.namelist())|set(adds)
 assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
print('R848_EXACT_R827_RECOVERY_PASS' if recovery else 'R847_EXACT_R845_OTHER_PAYLOAD_PASS',list(changes),list(adds))
