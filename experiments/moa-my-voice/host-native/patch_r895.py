import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="e8258ce12912a2d0c17597bd741ba4e059b20bb461d66cac4d2420db4c5c21c5"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
    changes={'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),893,895),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
