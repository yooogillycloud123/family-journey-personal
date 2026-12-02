import base64,hashlib,io,json,pathlib,sys,zlib,zipfile
root=pathlib.Path(sys.argv[1])
expected={813:('4865a50c8421f45781df2dac5fc3ac6b8180cc3596ae630d03d9393fa158863d',11123165,811,'a9377cf7ccd66499bf309c2021ed31c60f55616c64f22b48ae6c2842c767ef3b',{'AndroidManifest.xml','assets/web/moa-r755-inline-ai.js','assets/web/moa-r711-mailbox.js'}),814:('1406028f854fa6524c3b8d254314becdcc0be7f4ab370bc955551f91c4ef51e3',11065821,812,'f1b62f2fffb24e3d9d071f1b9108fd174a676921fac8d057dfde66c0b3649ac2',{'AndroidManifest.xml'})}
rows=[]
for v,(sha,size,basever,basehash,changes) in expected.items():
 base=(root/f'r{basever}.apk').read_bytes()
 assert hashlib.sha256(base).hexdigest()==basehash
 ops=json.loads(zlib.decompress(base64.b64decode(pathlib.Path(f'experiments/moa-r813-release/r{v}-delta.b64').read_text())))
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
