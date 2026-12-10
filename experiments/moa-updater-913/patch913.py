import pathlib,re,zipfile,copy,hashlib,sys
sys.path.insert(0,'experiments/moa-my-voice/host-native')
from patch_r871 import bump
D=pathlib.Path('/tmp/r913'); A=pathlib.Path('/tmp/base/MOA_R909_READER_QUALITY_UNSIGNED.apk')
assert hashlib.sha256(A.read_bytes()).hexdigest()=='78f81d9aaed92becc3f2c002cbf32a120295609698443088e103e853b0390823'
with zipfile.ZipFile(A) as a,zipfile.ZipFile(D/'candidate.apk','w',allowZip64=False) as z,zipfile.ZipFile(D/'recovery.apk','w',allowZip64=False) as r:
 m=a.read('AndroidManifest.xml');nums=[1 if n=='classes.dex' else int(re.fullmatch(r'classes(\d+)\.dex',n).group(1)) for n in a.namelist() if re.fullmatch(r'classes(?:\d+)?\.dex',n)]
 for n in a.infolist():
  q=copy.copy(n);q.extra=b'';z.writestr(q,bump(m,909,913) if n.filename=='AndroidManifest.xml' else (D/'patched.dex').read_bytes() if n.filename=='classes24.dex' else a.read(n.filename))
  q=copy.copy(n);q.extra=b'';r.writestr(q,bump(m,909,914) if n.filename=='AndroidManifest.xml' else a.read(n.filename))
 name=f'classes{max(nums)+1}.dex';assert name not in a.namelist();z.write(D/'dex/classes.dex',name,compress_type=zipfile.ZIP_DEFLATED)
