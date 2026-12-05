"""Exact R853 patch; restore R851 photo-calendar byte-for-byte. No card changes."""
from pathlib import Path
import sys,hashlib,zipfile,re
sys.path.insert(0,str(Path(__file__).parent.parent/'moa-r835-gallery-first'))
from patch835 import manifest
BASE='ca9286f05a25b1b1d296c2948ea046daf419f1dfafa4c31ee5fc0b67c38e7605'
REF='be500ff2630a436ae9312733ccce974c3e18dc2653027ae473735167c74579e7'
GOLD='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def edit(root):
 p=root/'com/juhyeon/familyjournea/ai/MoaGalleryStudy769.smali';s=p.read_text()
 a='    invoke-static {p0}, Lcom/juhyeon/familyjournea/ai/MoaLife853;->afterAttach(Ljava/lang/Object;)V'
 assert s.count(a)==1;s=s.replace(a,'    # R855: no automatic entry from inline calendar')
 a='    invoke-static {p0}, Lcom/juhyeon/familyjournea/ai/MoaLife853;->afterRender(Ljava/lang/Object;)V'
 assert s.count(a)==1;s=s.replace(a,a+'\n\n    invoke-static {p0}, Lcom/juhyeon/familyjournea/ai/MoaToolbar855;->apply(Ljava/lang/Object;)V')
 p.write_text(s);print('R855_NATIVE_TOOLBAR_HOOK_AND_NO_INLINE_AUTO_ENTRY_PASS')
def patch(base,out,dex=None,ref=None,recovery=False):
 assert sha(base)==(GOLD if recovery else BASE)
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),827 if recovery else 853,856 if recovery else 855,False)}
  if not recovery:
   assert sha(ref)==REF
   n='assets/web/moa-r697-vertical-calendar.js'
   with zipfile.ZipFile(ref) as r:
    prior=r.read(n);assert b'moa-r853-study' not in prior;assert b'moa-r853-study' in a.read(n);changes[n]=prior
   changes['classes27.dex']=dex.read_bytes()
  for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
 print('R856_EXACT_R827_RECOVERY_PASS' if recovery else 'R855_EXACT_R853_OTHER_PAYLOAD_PASS',list(changes))
if __name__=='__main__':
 if sys.argv[1]=='smali':edit(Path(sys.argv[2]))
 else:patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,Path(sys.argv[5]) if len(sys.argv)>5 else None,sys.argv[1]=='recovery')
