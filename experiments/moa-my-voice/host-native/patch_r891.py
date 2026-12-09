import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="826890e3f41a5e2014454d62d90acc7c3aab3efd5edff6b73a928d9ced3a5ec0"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
    changes={'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),889,891),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
