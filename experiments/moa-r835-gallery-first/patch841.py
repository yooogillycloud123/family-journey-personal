from pathlib import Path
import sys,zipfile,hashlib
from patch835 import manifest
base,out=map(Path,sys.argv[2:4]);recovery=sys.argv[1]=='recovery'
expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else 'c9af4462ff5bc7a506cca6b30cbbd63d2361864edfd83cc66985d354645fce20'
assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
 changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),827 if recovery else 839,842 if recovery else 841,False)}
 if not recovery:changes['classes27.dex']=Path(sys.argv[4]).read_bytes()
 for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
 assert z.testzip() is None and a.namelist()==z.namelist()
 assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
print('R842_EXACT_R827_RECOVERY_PASS' if recovery else 'R841_EXACT_R839_OTHER_PAYLOAD_PASS',list(changes))
