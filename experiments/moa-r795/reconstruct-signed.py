# Reconstruct already locally signed public APKs; never sign in CI or expose private key.
import pathlib,zipfile,copy,struct,hashlib,zlib,io,base64,json,sys
p=pathlib.Path(sys.argv[1]); base=p/'r791.apk'; sha=lambda b:hashlib.sha256(b).hexdigest()
assert sha(base.read_bytes())=='d0c13a6e5fe73e9a0e520858a99430981c71494f8e238beb907a53af38d1815a'
pins={795:('19c5db5947d0941c005331d82e8817c8d8a2144a0006edc6ebffb159a208fa8f','a2825fe69f0a1e15c4ecd86106fcd91bc390d1e2dc89f28ea9ccdb031fe26486',11070225,'bfd29460407d567ea7cba277c8cc5023f0955b69'),796:('2d02d3de014ab13695f3b1cfd77056adf40648ada4e46c24013b91eb1f4a25a3','ac531c7c420880c3bad6a72a14e72b2076ad071619029561ffaf56010cc64db2',11066134,'f147af88375f2871a4db4c36de5923df5c60c7a4')}
blocks={"795":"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","796":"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"}
records=[]
for v in (795,796):
 u=io.BytesIO()
 with zipfile.ZipFile(base) as z,zipfile.ZipFile(u,'w') as out:
  for a in z.infolist():
   i=copy.copy(a);i.extra=b'';d=z.read(a)
   if a.filename=='AndroidManifest.xml':
    d=bytearray(d);assert d[8160]==49 and d[9860]==23;d[8160]=48+v%10;d[9860]=v%256;d=bytes(d)
   if v==795 and a.filename=='assets/web/moa-r755-inline-ai.js':
    d=(p/'moa-r755-inline-ai.js').read_bytes();assert sha(d)=='98bd8803aa0aca086db49826662239c9b91b37fbabb3802b0dfc76ce3ecbadfc'
   if i.compress_type==0:
    pad=(-(out.fp.tell()+30+len(i.filename.encode())))%4
    if pad:i.extra=struct.pack('<HH',0xd935,pad)+bytes(pad)
   out.writestr(i,d)
 b=u.getvalue();assert sha(b)==pins[v][0],(v,'unsigned',sha(b))
 uz=zipfile.ZipFile(io.BytesIO(b));prefix=bytearray();cdb=bytearray(b[uz.start_dir:]);cdpos=0
 for i in uz.infolist():
  o=i.header_offset;h=bytearray(b[o:o+30]);n,e=struct.unpack_from('<HH',h,26);name=b[o+30:o+30+n];extra=b[o+30+n:o+30+n+e];data=b[o+30+n+e:o+30+n+e+i.compress_size]
  if i.compress_type==0 and len(extra)<6:
   pad=(-(len(prefix)+30+n+6))%4;extra=struct.pack('<HHH',0xd935,pad+2,4)+bytes(pad)
  struct.pack_into('<H',h,28,len(extra));assert cdb[cdpos:cdpos+4]==b'PK\x01\x02';struct.pack_into('<I',cdb,cdpos+42,len(prefix));ln,le,lc=struct.unpack_from('<HHH',cdb,cdpos+28);cdpos+=46+ln+le+lc;prefix.extend(h+name+extra+data)
 block=zlib.decompress(base64.b64decode(blocks[str(v)],validate=True))
 assert cdb[cdpos:cdpos+4]==b'PK\x05\x06';struct.pack_into('<I',cdb,cdpos+16,len(prefix)+len(block))
 signed=bytes(prefix)+block+cdb
 assert len(signed)==pins[v][2] and sha(signed)==pins[v][1],(v,'signed',sha(signed))
 assert hashlib.sha1(b'blob '+str(len(signed)).encode()+b'\0'+signed).hexdigest()==pins[v][3]
 dest=p/f'MOA_R{v}_ORIGINAL_SIGNED.apk';dest.write_bytes(signed)
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(dest) as y:
  assert y.testzip() is None and y.namelist()==a.namelist() and len(y.namelist())==185
  changed={n for n in a.namelist() if a.read(n)!=y.read(n)}
  assert changed==({'AndroidManifest.xml','assets/web/moa-r755-inline-ai.js'} if v==795 else {'AndroidManifest.xml'})
  dex=[n for n in y.namelist() if n.endswith('.dex')];assert len(dex)==27
  for n in dex:
   d=y.read(n);assert d==a.read(n) and d.startswith(b'dex\n') and hashlib.sha1(d[32:]).digest()==d[12:32] and zlib.adler32(d[12:])&0xffffffff==struct.unpack_from('<I',d,8)[0]
  assert b'https://raw.githubusercontent.com/yooogillycloud123/family-journey-personal/moa-update-channel/android/latest.json' in y.read('classes24.dex')
  records.append(dict(version=v,base=791,bytes=len(signed),sha256=sha(signed),blob=pins[v][3],entries=185,dex=27,changed=sorted(changed),physical='PENDING'))
(p/'payload-diff.json').write_text(json.dumps(records,indent=2)+'\n')
print(json.dumps(records,indent=2))
