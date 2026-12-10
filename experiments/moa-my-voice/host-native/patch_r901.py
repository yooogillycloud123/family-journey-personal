import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="821c7cde8a09b1e1a0807b3f55c4411cdd167bba15ad726d50051ee9189b1ef1"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
    changes={'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),899,901),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
