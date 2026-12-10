import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex,recovery=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="60748444eae8c9cdfbb5f197f12174214b41c0e005b2d3d291bd60a3deac2f00"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z,zipfile.ZipFile(recovery,'w',allowZip64=False) as r:
    manifest=a.read('AndroidManifest.xml')
    changes={'AndroidManifest.xml':bump(manifest,907,909),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
        q=copy.copy(n);q.extra=b'';r.writestr(q,bump(manifest,907,910) if n.filename=='AndroidManifest.xml' else a.read(n.filename))
