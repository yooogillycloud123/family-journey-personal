# Reconstruct exact previously locally signed APKs from immutable artifact bytes + public signature blocks.
# No private key, credential or inference in this workflow.
import struct,hashlib,zipfile,zlib,pathlib,base64,json,sys,io
def u16(b,i):return struct.unpack_from('<H',b,i)[0]
def u32(b,i):return struct.unpack_from('<I',b,i)[0]
def sha(b):return hashlib.sha256(b).hexdigest()
def eocd(b):
 i=b.rfind(b'PK\x05\x06');assert i>=0 and i+22+u16(b,i+20)==len(b)
 assert u16(b,i+4)==u16(b,i+6)==0 and u16(b,i+8)==u16(b,i+10)
 cd=u32(b,i+16);assert cd+u32(b,i+12)==i
 return i,cd
def align_raw(b,manifest_patch=None):
 ei,cd=eocd(b);p=cd;parts=[];central=[];pos=0;num=0
 while p<ei:
  assert b[p:p+4]==b'PK\x01\x02'
  nl,el,cl=struct.unpack_from('<HHH',b,p+28);n=46+nl+el+cl
  c=bytearray(b[p:p+n]);name=bytes(c[46:46+nl]);off=u32(c,42);flags=u16(c,8);comp=u16(c,10);size=u32(c,20)
  assert flags==0 and comp in (0,8) and b[off:off+4]==b'PK\x03\x04'
  assert u16(b,off+6)==flags and u16(b,off+8)==comp
  ln,le=struct.unpack_from('<HH',b,off+26);assert b[off+30:off+30+ln]==name
  raw=b[off+30+ln+le:off+30+ln+le+size];assert len(raw)==size
  h=bytearray(b[off:off+30]);assert u32(h,18)==size
  if manifest_patch is not None and name==b'AndroidManifest.xml':
   raw=base64.b64decode(manifest_patch['compressed']);new=zlib.decompress(raw,-15) if comp==8 else raw
   assert sha(new)==manifest_patch['rawSha256'];crc=zlib.crc32(new)&0xffffffff
   struct.pack_into('<III',h,14,crc,len(raw),len(new));struct.pack_into('<III',c,16,crc,len(raw),len(new))
  extra=b'';alignment=16384 if name.endswith(b'.so') else 4
  if comp==0:
   k=(-pos-30-nl-6)%alignment;extra=struct.pack('<HHH',0xd935,k+2,alignment)+b'\0'*k
  struct.pack_into('<H',h,28,len(extra));struct.pack_into('<I',c,42,pos)
  item=bytes(h)+name+extra+raw
  if comp==0:assert (pos+30+nl+len(extra))%alignment==0
  parts.append(item);central.append(bytes(c));pos+=len(item);p+=n;num+=1
 assert p==ei and num==u16(b,ei+10)
 c=b''.join(central);eo=bytearray(b[ei:]);gap=b'\0'*((-pos)%4096);struct.pack_into('<II',eo,12,len(c),pos+len(gap))
 return b''.join(parts)+gap+c+eo

def lp(b):return struct.pack('<I',len(b))+b
def unpack(b,p=0):
 n=u32(b,p);assert p+4+n<=len(b);return b[p+4:p+4+n],p+4+n
def pair(id,data):return struct.pack('<QI',len(data)+4,id)+data
def digest_sections(sections):
 chunks=[]
 for s in sections:
  for i in range(0,len(s),1048576):
   c=s[i:i+1048576];chunks.append(hashlib.sha256(b'\xa5'+struct.pack('<I',len(c))+c).digest())
 return hashlib.sha256(b'\x5a'+struct.pack('<I',len(chunks))+b''.join(chunks)).digest()
# Extract public cert and SPKI from previously verified public v2 signing block.
previous=json.loads(pathlib.Path(sys.argv[2]).read_text())
block=zlib.decompress(base64.b64decode(previous['835']['signingBlockZlib']))
p=8
while p<len(block)-24:
 n=struct.unpack_from('<Q',block,p)[0];id=u32(block,p+8)
 if id==0x7109871a:
  v=block[p+12:p+8+n];break
 p+=8+n
else:raise AssertionError('missing v2')
seq,_=unpack(v);signer,_=unpack(seq)
sd,p=unpack(signer);_,p=unpack(signer,p);pub,_=unpack(signer,p)
_,p=unpack(sd);certs,_=unpack(sd,p);cert,_=unpack(certs)
assert sha(cert)=='5a86862beacac780a83729f3c01584d6d0ea5be88cf51827cb0b257d9caa0f15'
d=json.loads(pathlib.Path(sys.argv[1]).read_text());out=pathlib.Path(sys.argv[5]);out.mkdir(parents=True,exist_ok=True)
for ver,src in [('861',pathlib.Path(sys.argv[3])),('862',pathlib.Path(sys.argv[4]))]:
 a=src.read_bytes();j=d[ver];assert sha(a)==j['baseSha256']
 b=align_raw(a);assert sha(b)==j['alignedSha256'];ei,cd=eocd(b)
 dg=digest_sections([b[:cd],b[cd:ei],b[ei:]]);assert dg.hex()==j['digest']
 alg=struct.pack('<I',0x103)
 sd=lp(lp(alg+lp(dg)))+lp(lp(cert))+lp(b'')
 sig=base64.b64decode(j['signature'])
 signer=lp(sd)+lp(lp(alg+lp(sig)))+lp(pub)
 pairs=pair(0x7109871a,lp(lp(signer)))
 pad=4096-32-len(pairs)-12;assert pad>=0
 pairs+=pair(0x42726577,b'\0'*pad)
 size=len(pairs)+24
 block=struct.pack('<Q',size)+pairs+struct.pack('<Q',size)+b'APK Sig Block 42'
 assert len(block)==4096
 eo=bytearray(b[ei:]);struct.pack_into('<I',eo,16,cd+len(block))
 signed=b[:cd]+block+b[cd:ei]+bytes(eo)
 r=j['signed'];assert sha(signed)==r['sha256'] and len(signed)==r['bytes']
 with zipfile.ZipFile(io.BytesIO(a)) as x,zipfile.ZipFile(io.BytesIO(signed)) as y:
  assert y.testzip() is None and x.namelist()==y.namelist()
  assert all(x.read(n)==y.read(n) for n in x.namelist())
 (out/r['filename']).write_bytes(signed);print('EXACT_SIGNED_RECONSTRUCTION_PASS',ver,r['sha256'],r['bytes'])
(out/'verification.json').write_text(json.dumps({k:v['signed'] for k,v in d.items()},indent=2)+'\n')
