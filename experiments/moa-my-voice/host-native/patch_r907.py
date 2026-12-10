import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex,recovery=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="c9e886702c84dc2c8edc7cecc395f255a6470c8610c04d7e4939981dad6bd235"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z,zipfile.ZipFile(recovery,'w',allowZip64=False) as r:
    manifest=a.read('AndroidManifest.xml')
    changes={'AndroidManifest.xml':bump(manifest,905,907),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
        q=copy.copy(n);q.extra=b'';r.writestr(q,bump(manifest,905,908) if n.filename=='AndroidManifest.xml' else a.read(n.filename))
