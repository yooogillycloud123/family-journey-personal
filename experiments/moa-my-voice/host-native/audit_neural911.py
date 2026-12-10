import zipfile, pathlib, hashlib, struct, sys, json, subprocess
base=pathlib.Path(sys.argv[1]);deps=pathlib.Path(sys.argv[2]);out=pathlib.Path(sys.argv[3]);out.mkdir(parents=True,exist_ok=True)
def classes(d):
 u=lambda x:struct.unpack_from('<I',d,x)[0]
 so,to,cn,co=u(60),u(68),u(96),u(100)
 def string(i):
  x=u(so+4*i)
  while d[x]&128:x+=1
  x+=1
  return d[x:d.index(b'\0',x)].decode('utf8','replace')
 return {string(u(to+4*u(co+32*i))) for i in range(cn)}
with zipfile.ZipFile(base) as z:
 old=set().union(*(classes(z.read(n)) for n in z.namelist() if n.endswith('.dex')))
 base_libs={n:hashlib.sha256(z.read(n)).hexdigest() for n in z.namelist() if n.startswith('lib/')}
print('BASE_CLASSES',len(old),'BASE_LIBS',len(base_libs),'APK_BYTES',base.stat().st_size)
jars=out/'jars';libs=out/'libs';jars.mkdir();libs.mkdir()
seen={};native={};report=[]
for f in sorted(deps.glob('*')):
 if f.suffix not in ('.aar','.jar'):continue
 report.append({'file':f.name,'sha256':hashlib.sha256(f.read_bytes()).hexdigest(),'bytes':f.stat().st_size})
 if f.suffix=='.jar': inputs=[(f.name,f.read_bytes())]
 else:
  with zipfile.ZipFile(f) as z:
   inputs=[(f.stem+'-'+n.replace('/','-'),z.read(n)) for n in z.namelist() if n=='classes.jar' or n.startswith('libs/') and n.endswith('.jar')]
   for n in z.namelist():
    if not n.startswith('jni/arm64-v8a/') or not n.endswith('.so'):continue
    target=n.replace('jni/','lib/',1);b=z.read(n);h=hashlib.sha256(b).hexdigest()
    if target in base_libs:
     if base_libs[target]!=h:raise SystemExit('NATIVE_COLLISION '+target)
     continue
    if target in native and native[target]!=h:raise SystemExit('NATIVE_DEP_COLLISION '+target)
    native[target]=h;p=libs/target;p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
 for name,data in inputs:
  import io
  with zipfile.ZipFile(io.BytesIO(data)) as src,zipfile.ZipFile(jars/name,'w',zipfile.ZIP_DEFLATED) as dst:
   for n in src.namelist():
    if not n.endswith('.class') or n.startswith('META-INF/'):continue
    descriptor='L'+n[:-6]+';';b=src.read(n);h=hashlib.sha256(b).hexdigest()
    if descriptor in old:
     # Do not overwrite original dependency. Audit names for compatibility later.
     print('REUSE_BASE_CLASS',descriptor);continue
    if descriptor in seen:
     if seen[descriptor]!=h:raise SystemExit('JAVA_DEP_COLLISION '+descriptor)
     continue
    seen[descriptor]=h;dst.writestr(n,b)
assert 'Lcom/google/mediapipe/tasks/audio/texttospeech/TextToSpeech;' in seen
assert native
(out/'dependencies.json').write_text(json.dumps(report,indent=2))
print('NEURAL_NEW_CLASSES',len(seen),'ARM64_NATIVE_BYTES',sum(p.stat().st_size for p in libs.rglob('*.so')))
