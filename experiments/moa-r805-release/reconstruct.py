import base64,hashlib,io,json,pathlib,sys,zlib,zipfile
root=pathlib.Path(sys.argv[1])
expected={805:('5c481c3dbdac4c86ded99106092412fe04236ed952ac4728edcb8db1cf747d12',11119069,803,'316d28b69633f58a8ecce8c00be74b2865dd612be4f27f089e074d6aef3a71ba',{'AndroidManifest.xml','classes27.dex','assets/web/moa-r755-inline-ai.js'}),806:('615bd5ada8c5bc12cb8f46eb7d3bbad22eb8428edea40269ca76faac1bcfd8ad',11065821,804,'fc607e36cb0c3aa61d1806a6e479d2841e0c0d7d1b137b251b93fa5349c63775',{'AndroidManifest.xml'})}
rows=[]
for v,(sha,size,basever,basehash,changes) in expected.items():
 base=(root/f'r{basever}.apk').read_bytes()
 assert hashlib.sha256(base).hexdigest()==basehash
 ops=json.loads(zlib.decompress(base64.b64decode(pathlib.Path(f'experiments/moa-r805-release/r{v}-delta.b64').read_text())))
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
