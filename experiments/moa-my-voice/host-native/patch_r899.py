import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="0541e16936e596dcfd8850f61b1a55df909fae630b67a150b0611a9e3d80fe1f"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
    changes={'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),897,899),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
