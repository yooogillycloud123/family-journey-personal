#!/usr/bin/env python3
"""Build-only unsigned R815 integration candidate; no signing or publication."""
import hashlib, json, struct, zipfile, copy, pathlib, sys, zlib
root=pathlib.Path(sys.argv[1])
base=root/'r813.apk'
def sha(b):return hashlib.sha256(b).hexdigest()
assert sha(base.read_bytes())=='4865a50c8421f45781df2dac5fc3ac6b8180cc3596ae630d03d9393fa158863d'
def u16(b,p):return struct.unpack_from('<H',b,p)[0]
def u32(b,p):return struct.unpack_from('<I',b,p)[0]
def manifest(data,old=813,new=815):
 b=bytearray(data);assert u16(b,0)==3 and u32(b,4)==len(b)
 p=u16(b,2);names=[];ids=[];edits=0
 while p<len(b):
  typ,hs,size=struct.unpack_from('<HHI',b,p);assert hs>=8 and size>=hs and p+size<=len(b)
  if typ==1:
   count,styles,flags,start,style_start=struct.unpack_from('<IIIII',b,p+8)
   for i in range(count):
    q=p+start+u32(b,p+hs+4*i)
    if flags&0x100:
     n=b[q];q+=1
     if n&128:q+=1
     n=b[q];q+=1
     if n&128:n=((n&127)<<8)|b[q];q+=1
     names.append((bytes(b[q:q+n]).decode('utf8'),q,n,'utf8'))
    else:
     n=u16(b,q);q+=2
     if n&0x8000:n=((n&0x7fff)<<16)|u16(b,q);q+=2
     names.append((bytes(b[q:q+n*2]).decode('utf-16le'),q,n*2,'utf-16le'))
  elif typ==0x180:ids=[u32(b,i) for i in range(p+hs,p+size,4)]
  elif typ==0x102 and names:
   ext=p+hs;tag=u32(b,ext+4)
   if names[tag][0]=='manifest':
    ast,asz,ac=struct.unpack_from('<HHH',b,ext+8);assert asz>=20
    for i in range(ac):
     a=ext+ast+i*asz;name=u32(b,a+4);raw=u32(b,a+8);dt=b[a+15];v=u32(b,a+16)
     rid=ids[name] if name<len(ids) else 0
     if rid==0x0101021b:
      assert names[name][0]=='versionCode' and dt in (0x10,0x11) and v==old
      struct.pack_into('<I',b,a+16,new);edits+=1
      if raw!=0xffffffff:
       t,q,n,enc=names[raw];assert t==str(old);val=str(new).encode(enc);assert len(val)==n;b[q:q+n]=val
     elif rid==0x0101021c:
      assert names[name][0]=='versionName' and dt==3
      for idx in {v,raw}-{0xffffffff}:
       t,q,n,enc=names[idx];assert t.endswith(str(old));val=(t[:-len(str(old))]+str(new)).encode(enc);assert len(val)==n;b[q:q+n]=val
      edits+=1
  p+=size
 assert edits==2,edits
 return bytes(b)
def classes(d):
 assert d[:4]==b'dex\n' and u32(d,32)==len(d)
 assert hashlib.sha1(d[32:]).digest()==d[12:32] and zlib.adler32(d[12:])&0xffffffff==u32(d,8)
 ns,so,nt,to=struct.unpack_from('<IIII',d,56);nc,co=struct.unpack_from('<II',d,96)
 def st(i):
  p=u32(d,so+4*i)
  while d[p]&128:p+=1
  p+=1
  return d[p:d.index(b'\0',p)].decode('utf-8',errors='replace')
 return {st(u32(d,to+4*u32(d,co+32*i))) for i in range(nc)}
changes={'classes27.dex':(root/'merged.dex').read_bytes(),'assets/web/moa-r755-inline-ai.js':(root/'merged.js').read_bytes()}
dest=root/'MOA_R815_UNSIGNED_NOT_INSTALLABLE.apk'
with zipfile.ZipFile(base) as z,zipfile.ZipFile(dest,'w') as out:
 assert z.testzip() is None and len(set(z.namelist()))==len(z.namelist())
 assert not any(n.upper().startswith('META-INF/') and n.upper().endswith(('.RSA','.DSA','.EC','.SF')) for n in z.namelist())
 for info in z.infolist():
  data=z.read(info)
  if info.filename=='AndroidManifest.xml':data=manifest(data)
  elif info.filename in changes:data=changes[info.filename]
  zi=copy.copy(info);zi.extra=b'';out.writestr(zi,data)
with zipfile.ZipFile(base) as z,zipfile.ZipFile(dest) as y:
 assert y.testzip() is None and z.namelist()==y.namelist()
 diff={n for n in z.namelist() if z.read(n)!=y.read(n)}
 assert diff==set(changes)|{'AndroidManifest.xml'},diff
 old=classes(z.read('classes27.dex'));new=classes(y.read('classes27.dex'))
 assert old<=new,sorted(old-new)
 from collections import defaultdict
 a=defaultdict(list);b=defaultdict(list)
 for n in z.namelist():
  if n.endswith('.dex'):
   for k in classes(z.read(n)):a[k].append(n)
   for k in classes(y.read(n)):b[k].append(n)
 assert {k:v for k,v in a.items() if len(v)>1}=={k:v for k,v in b.items() if len(v)>1}
 assert all(k.startswith('Lcom/juhyeon/familyjournea/ai/Moa') for k in new-old)
 report={'baseSha256':sha(base.read_bytes()),'unsignedSha256':sha(dest.read_bytes()),'bytes':dest.stat().st_size,'changedEntries':sorted(diff),'unchangedEntries':len(z.namelist())-len(diff),'originalClassesPreserved':len(old),'newClasses':sorted(new-old),'signed':False,'physicalVerified':False,'providerVerified':False}
(root/'assembly.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(report,indent=2))
