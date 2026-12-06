"""Patch only R857 learning helpers, keep all web assets and original gesture engine.
Recovery is the user-approved R855, not a newer beta."""
from pathlib import Path
import sys,zipfile,hashlib
sys.path.insert(0,str(Path(__file__).parent.parent/'moa-r835-gallery-first'))
from patch835 import manifest
BASE='29874b4dfcdd50abe3da270680c3197398fd0479541a0b68ad920006f272993e'
GOLD='8e2b6672411e97d0309a174615f668c0cb2e5d8b08a9474f0d88344861bb5586'
def patch(base,out,dex=None,recovery=False):
 assert hashlib.sha256(base.read_bytes()).hexdigest()==(GOLD if recovery else BASE)
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),855 if recovery else 857,860 if recovery else 859,False)}
  if not recovery:changes['classes27.dex']=dex.read_bytes()
  for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
 print('R860_EXACT_R855_RECOVERY_PASS' if recovery else 'R859_EXACT_R857_OTHER_PAYLOAD_PASS',list(changes))
if __name__=='__main__':
 patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,sys.argv[1]=='recovery')
