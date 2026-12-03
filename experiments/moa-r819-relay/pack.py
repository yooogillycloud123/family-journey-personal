from pathlib import Path
import hashlib,json,zipfile,copy,sys
r=Path(sys.argv[1]); base=r/'base.apk'
# Reuse the already-tested binary manifest version patch, without executing its assembly entry point.
src=Path('experiments/moa-r815-package/assemble.py').read_text()
code=src[src.index('def u16('):src.index('changes=')]
import struct,zlib
ns=dict(struct=struct,hashlib=hashlib,zlib=zlib)
exec(code,ns)
dest=r/'MOA_R819_UNSIGNED_NOT_INSTALLABLE.apk'
changes={'assets/web/moa-r755-inline-ai.js':(r/'merged.js').read_bytes()}
for f in r.glob('patched-classes*.dex'):changes[f.name.removeprefix('patched-')]=f.read_bytes()
with zipfile.ZipFile(base) as z,zipfile.ZipFile(dest,'w') as out:
 assert z.testzip() is None
 for info in z.infolist():
  data=z.read(info)
  if info.filename=='AndroidManifest.xml':data=ns['manifest'](data,817,819)
  elif info.filename in changes:data=changes[info.filename]
  zi=copy.copy(info);zi.extra=b'';out.writestr(zi,data)
with zipfile.ZipFile(base) as z,zipfile.ZipFile(dest) as y:
 assert y.testzip() is None and z.namelist()==y.namelist()
 diff={n for n in z.namelist() if z.read(n)!=y.read(n)}
 assert diff==set(changes)|{'AndroidManifest.xml'},diff
 for n in changes:
  if n.endswith('.dex'):assert ns['classes'](z.read(n))<=ns['classes'](y.read(n)),n
 report=dict(version=819,signed=False,physicalVerified=False,sha256=hashlib.sha256(dest.read_bytes()).hexdigest(),bytes=dest.stat().st_size,changedEntries=sorted(diff),unchangedEntries=len(z.namelist())-len(diff))
 (r/'assembly.json').write_text(json.dumps(report,indent=2)+'\n');print(report)
