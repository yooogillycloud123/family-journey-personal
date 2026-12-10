import pathlib,sys,zipfile,struct,hashlib,shutil,re
base,root=map(pathlib.Path,sys.argv[1:]);(root/'lib').mkdir(exist_ok=True);(root/'jars').mkdir(exist_ok=True)
def descriptors(d):
 u=lambda x:struct.unpack_from('<I',d,x)[0]
 so,to,cn,co=u(60),u(68),u(96),u(100)
 def string(i):
  x=u(so+4*i)
  while d[x]&128:x+=1
  x+=1
  return d[x:d.index(b'\0',x)].decode('utf8','replace')
 return {string(u(to+4*u(co+32*i))) for i in range(cn)}
with zipfile.ZipFile(base) as z:
 existing=set().union(*(descriptors(z.read(n)) for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)))
 libs={n.rsplit('/',1)[-1] for n in z.namelist() if n.startswith('lib/arm64-v8a/')}
seen=set(existing)
for a in sorted((root/'deps').glob('*')):
 if a.suffix=='.aar':
  with zipfile.ZipFile(a) as z:
   for n in z.namelist():
    if n.startswith('jni/arm64-v8a/') and n.endswith('.so'):
     dest=root/'lib'/n.rsplit('/',1)[-1];assert dest.name not in libs and not dest.exists(),n;dest.write_bytes(z.read(n))
   if 'classes.jar' not in z.namelist():continue
   jar=root/'jars'/(a.stem+'.jar');jar.write_bytes(z.read('classes.jar'))
 elif a.suffix=='.jar':
  jar=root/'jars'/a.name;shutil.copyfile(a,jar)
 else:continue
 duplicates=[]
 with zipfile.ZipFile(jar) as z:
  output=jar.with_suffix('.filtered.jar')
  with zipfile.ZipFile(output,'w') as o:
   for n in z.namelist():
    if not n.endswith('.class') or n.startswith('META-INF/') or n=='module-info.class':continue
    d='L'+n[:-6]+';'
    if d in seen:duplicates.append(d);continue
    seen.add(d);o.writestr(n,z.read(n))
 print('DEPENDENCY',a.name,hashlib.sha256(a.read_bytes()).hexdigest(),output.stat().st_size,'duplicates',len(duplicates),duplicates[:8])
assert 'Lcom/google/mediapipe/tasks/audio/texttospeech/TextToSpeech;' in seen
assert 'Lcom/google/mediapipe/tasks/core/BaseOptions;' in seen
print('BASE_CLASS_COUNT',len(existing),'ADDED_CLASS_COUNT',len(seen-existing))
