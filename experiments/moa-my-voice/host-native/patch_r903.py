import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex,dictionary,notice,recovery=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="bf33dce6610c2f4378ec20349351a420ca7de45c2c27a95ee6c705c18964ffe3"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z,zipfile.ZipFile(recovery,'w',allowZip64=False) as r:
    manifest=a.read('AndroidManifest.xml')
    changes={'AndroidManifest.xml':bump(manifest,901,903),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
        q=copy.copy(n);q.extra=b'';r.writestr(q,bump(manifest,901,904) if n.filename=='AndroidManifest.xml' else a.read(n.filename))
    z.write(dictionary,'assets/moa-voice-dictionary.tsv',compress_type=zipfile.ZIP_DEFLATED)
    z.write(notice,'assets/moa-voice-dictionary-NOTICE.txt',compress_type=zipfile.ZIP_DEFLATED)
