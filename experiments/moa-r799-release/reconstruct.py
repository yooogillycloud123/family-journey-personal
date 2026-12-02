import base64,hashlib,io,json,pathlib,sys,zlib,zipfile
root=pathlib.Path(sys.argv[1])
expected={799:('1895125f8ada4697c2428ec108d4c2c9b66e8e381ecb43c369de1dbd27b2eac3',11102685,797,'5af4e2a17b11644a732e9f21d7570640a6bb28e1c75bd8a4daec177509f96cfa',{'AndroidManifest.xml','classes27.dex','assets/web/moa-r755-inline-ai.js'}),800:('d485c4ace6c5f1085556649a375e7de0efbf0a1309bc51682fbb8a7549933514',11065821,798,'c55f0ef78205eed627dd025146ac1867fda4deec84ce1068d9222dd19bc2d0ee',{'AndroidManifest.xml'})}
rows=[]
for v,(sha,size,basever,basehash,changes) in expected.items():
 base=(root/f'r{basever}.apk').read_bytes()
 assert hashlib.sha256(base).hexdigest()==basehash
 ops=json.loads(zlib.decompress(base64.b64decode(pathlib.Path(f'experiments/moa-r799-release/r{v}-delta.b64').read_text())))
 out=b''.join(base[o[0]:o[0]+o[1]] if isinstance(o,list) else base64.b64decode(o) for o in ops)
 assert len(out)==size and hashlib.sha256(out).hexdigest()==sha
 with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(out)) as b:
  assert b.testzip() is None and len(a.namelist())==len(b.namelist())==185 and set(a.namelist())==set(b.namelist())
  diff={n for n in a.namelist() if a.read(n)!=b.read(n)}
  assert diff==changes,(v,diff)
  rows.append(dict(versionCode=v,sha256=sha,bytes=size,changedEntries=sorted(diff),unchangedEntries=185-len(diff),physicalVerified=False))
 (root/f'r{v}.apk').write_bytes(out)
(root/'payload-diff.json').write_text(json.dumps(rows,indent=2)+'\n')
print(json.dumps(rows,indent=2))
