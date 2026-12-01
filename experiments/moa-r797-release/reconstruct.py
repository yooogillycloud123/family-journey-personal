import base64,hashlib,io,json,pathlib,sys,zlib,zipfile
root=pathlib.Path(sys.argv[1])
base=(root/'r795.apk').read_bytes()
assert hashlib.sha256(base).hexdigest()=='a2825fe69f0a1e15c4ecd86106fcd91bc390d1e2dc89f28ea9ccdb031fe26486'
gold=(root/'r791.apk').read_bytes()
assert hashlib.sha256(gold).hexdigest()=='d0c13a6e5fe73e9a0e520858a99430981c71494f8e238beb907a53af38d1815a'
expected={797:('5af4e2a17b11644a732e9f21d7570640a6bb28e1c75bd8a4daec177509f96cfa',11102685,base,{'AndroidManifest.xml','classes27.dex','assets/web/moa-r755-inline-ai.js'}),798:('c55f0ef78205eed627dd025146ac1867fda4deec84ce1068d9222dd19bc2d0ee',11065821,gold,{'AndroidManifest.xml'})}
rows=[]
for v,(sha,size,orig,changes) in expected.items():
 ops=json.loads(zlib.decompress(base64.b64decode(pathlib.Path(f'experiments/moa-r797-release/r{v}-delta.b64').read_text())))
 out=b''.join(base[o[0]:o[0]+o[1]] if isinstance(o,list) else base64.b64decode(o) for o in ops)
 assert len(out)==size and hashlib.sha256(out).hexdigest()==sha
 with zipfile.ZipFile(io.BytesIO(orig)) as a,zipfile.ZipFile(io.BytesIO(out)) as b:
  assert b.testzip() is None
  assert len(a.namelist())==len(b.namelist())==185 and set(a.namelist())==set(b.namelist())
  diff={n for n in a.namelist() if a.read(n)!=b.read(n)}
  assert diff==changes,(v,diff)
  rows.append(dict(versionCode=v,sha256=sha,bytes=size,changedEntries=sorted(diff),unchangedEntries=185-len(diff),physicalVerified=False))
 (root/f'r{v}.apk').write_bytes(out)
(root/'payload-diff.json').write_text(json.dumps(rows,indent=2)+'\n')
print(json.dumps(rows,indent=2))
