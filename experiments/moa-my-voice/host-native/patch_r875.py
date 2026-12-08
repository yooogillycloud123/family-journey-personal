"""Exact R873 payload: add isolated offline English inference, preserve other app assets."""
import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex,lib,license_path,notice=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="36cbd63a20138f8a6ce3d429e05792732ab09889b768f63b243d2d7061dcdc3d"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
    changes={'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),873,875),'classes28.dex':pathlib.Path(dex).read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
    for target,source in [('lib/arm64-v8a/libmoa_english.so',lib),('assets/myvoice/LLAMA_LICENSE.txt',license_path),('assets/myvoice/OFFLINE_ENGLISH_NOTICE.txt',notice)]:
        assert target not in a.namelist()
        z.write(source,target,compress_type=zipfile.ZIP_STORED if target.endswith('.so') else zipfile.ZIP_DEFLATED)
