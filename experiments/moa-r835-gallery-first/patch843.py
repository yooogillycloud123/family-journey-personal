from pathlib import Path
import sys,zipfile,hashlib
from patch835 import manifest
base,out=map(Path,sys.argv[2:4]);recovery=sys.argv[1]=='recovery'
expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else '09431981e972e5fca1540e1971f99f50609cf792bf967b0f5042e84ced134f26'
assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
 changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),827 if recovery else 841,844 if recovery else 843,False)}
 if not recovery:changes['classes27.dex']=Path(sys.argv[4]).read_bytes()
 for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
 assert z.testzip() is None and a.namelist()==z.namelist()
 assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
print('R844_EXACT_R827_RECOVERY_PASS' if recovery else 'R843_EXACT_R841_OTHER_PAYLOAD_PASS',list(changes))
