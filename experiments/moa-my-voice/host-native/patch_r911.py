import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex,extra,recovery=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="78f81d9aaed92becc3f2c002cbf32a120295609698443088e103e853b0390823"
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z,zipfile.ZipFile(recovery,'w',allowZip64=False) as r:
 m=a.read('AndroidManifest.xml')
 changes={'AndroidManifest.xml':bump(m,909,911),'classes28.dex':pathlib.Path(dex).read_bytes()}
 for n in a.infolist():
  q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
  q=copy.copy(n);q.extra=b'';r.writestr(q,bump(m,909,912) if n.filename=='AndroidManifest.xml' else a.read(n.filename))
 extra=pathlib.Path(extra)
 for i,p in enumerate(sorted((extra/'dex').glob('classes*.dex')),29):
  name=f'classes{i}.dex';assert name not in a.namelist();z.write(p,name,compress_type=zipfile.ZIP_DEFLATED)
 for p in (extra/'libs').rglob('*.so'):
  name=str(p.relative_to(extra/'libs'));assert name not in a.namelist();z.write(p,name,compress_type=zipfile.ZIP_STORED)
 z.write(extra/'dependencies.json','assets/moa-neural911-dependencies.json',compress_type=zipfile.ZIP_DEFLATED)
