"""Exact R865 binary manifest and payload additions. Laboratory only."""
import sys,struct,zipfile,hashlib,pathlib
BASE="17677fd3a8a430abc051e58f0a03a0816fcf1c5b1f0ba91314789c10bfca2185"
def u16(b,i):return struct.unpack_from("<H",b,i)[0]
def u32(b,i):return struct.unpack_from("<I",b,i)[0]
def manifest(b):
 assert u16(b,0)==3 and u32(b,4)==len(b)
 chunks=[];i=8
 while i<len(b):
  typ=u16(b,i);n=u32(b,i+4);assert n>=8 and i+n<=len(b)
  chunks.append((typ,bytearray(b[i:i+n])));i+=n
 assert i==len(b) and chunks[0][0]==1 and chunks[1][0]==0x180
 p=chunks[0][1];cnt,style,flags,start,styles=struct.unpack_from("<IIIII",p,8)
 assert u16(p,2)==28 and style==flags==styles==0 and start==28+cnt*4
 vals=[]
 for j in range(cnt):
  q=start+u32(p,28+j*4);n=u16(p,q);assert n<0x8000 and u16(p,q+2+n*2)==0
  vals.append(bytes(p[q+2:q+2+n*2]).decode("utf-16-le"))
 rmap=[u32(chunks[1][1],i) for i in range(8,len(chunks[1][1]),4)]
 def idx(s):
  if s not in vals:vals.append(s)
  return vals.index(s)
 ns=idx("http://schemas.android.com/apk/res/android");name=idx("name");exported=idx("exported");fg=idx("foregroundServiceType")
 assert rmap[name]==0x01010003 and rmap[exported]==0x01010010 and rmap[fg]==0x01010599
 permission=idx("permission")
 while len(rmap)<=permission:rmap.append(0)
 assert rmap[permission] in (0,0x01010006)
 rmap[permission]=0x01010006
 def attr(n,t,v,raw=0xffffffff):return struct.pack("<IIIHBBI",ns,n,raw,8,0,t,v)
 def node(tag,attrs):
  attrs=sorted(attrs,key=lambda x:rmap[u32(x,4)]);n=idx(tag);raw=b"".join(attrs)
  return struct.pack("<HHIII",0x102,16,36+len(raw),0,0xffffffff)+struct.pack("<IIHHHHHH",0xffffffff,n,20,20,len(attrs),0,0,0)+raw+struct.pack("<HHIIIII",0x103,16,24,0,0xffffffff,0xffffffff,n)
 def named(s):
  v=idx(s);return attr(name,3,v,v)
 perm=node("uses-permission",[named("android.permission.FOREGROUND_SERVICE_MICROPHONE")])
 act=node("activity",[named("com.juhyeon.familyjournea.myvoice.MoaVoiceHostActivity"),attr(exported,0x12,0)])
 svc=node("service",[named("com.juhyeon.familyjourney.MyVoiceRecorderService"),attr(exported,0x12,0),attr(fg,0x11,0x80)])
 jobperm=idx("android.permission.BIND_JOB_SERVICE")
 job=node("service",[named("com.juhyeon.familyjournea.myvoice.HostAiJob"),attr(exported,0x12,0),attr(permission,3,jobperm,jobperm)])
 localjob=node("service",[named("com.juhyeon.familyjournea.myvoice.HostLocalJob"),attr(exported,0x12,0),attr(permission,3,jobperm,jobperm)])
 # Candidate version only; never published.
 old=vals.index("MOA-R865");vals[old]="MOA-R867"
 out=[];a_count=0;p_count=0;ver=0
 for typ,c in chunks[2:]:
  tag=vals[u32(c,20)] if typ in (0x102,0x103) else ""
  if typ==0x102 and tag=="manifest":
   for j in range(u16(c,28)):
    o=16+u16(c,24)+20*j
    if vals[u32(c,o+4)]=="versionCode":
     assert u32(c,o+16)==865;struct.pack_into("<I",c,o+16,867);ver+=1
  if typ==0x102 and tag=="application":out.append(perm);p_count+=1
  if typ==0x103 and tag=="application":out.extend([act,svc,job,localjob]);a_count+=1
  out.append(bytes(c))
 assert a_count==p_count==ver==1
 raw=b"";offsets=[]
 for s in vals:
  d=s.encode("utf-16-le");offsets.append(len(raw));raw+=struct.pack("<H",len(d)//2)+d+b"\0\0"
 raw+=b"\0"*((-len(raw))%4);start=28+4*len(offsets)
 pool=struct.pack("<HHIIIIII",1,28,start+len(raw),len(offsets),0,0,start,0)+b"".join(struct.pack("<I",x) for x in offsets)+raw
 resmap=struct.pack("<HHI",0x180,8,8+4*len(rmap))+b"".join(struct.pack("<I",v) for v in rmap)
 body=pool+resmap+b"".join(out)
 return struct.pack("<HHI",3,8,len(body)+8)+body
def hook(p):
 p=pathlib.Path(p);s=p.read_text();old=".method public static apply(Ljava/lang/Object;)V\n"
 assert s.count(old)==1
 start=s.index(old)+len(old);end=s.index(".end method",start);body=s[start:end]
 import re
 m=re.search(r"(?m)^    \.(?:registers|locals) \d+\s*$",body);assert m
 # static hook has its own fail-closed try/catch. No old register or branch changes.
 body=body[:m.end()]+"\n\n    invoke-static/range {p0 .. p0}, Lcom/juhyeon/familyjournea/myvoice/MoaVoiceEntry;->add(Ljava/lang/Object;)V\n"+body[m.end():]
 p.write_text(s[:start]+body+s[end:])
def build(base,out,old_dex,new_dex,lib,license):
 assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()==BASE
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,"w") as z:
  changes={"AndroidManifest.xml":manifest(a.read("AndroidManifest.xml")),"classes27.dex":pathlib.Path(old_dex).read_bytes()}
  for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
  for name,path in [("classes28.dex",new_dex),("lib/arm64-v8a/libmoa_whisper.so",lib),("assets/myvoice/WHISPER_LICENSE.txt",license)]:
   assert name not in a.namelist()
   z.writestr(name,pathlib.Path(path).read_bytes(),compress_type=zipfile.ZIP_STORED)
if __name__=="__main__":
 if sys.argv[1]=="hook":hook(sys.argv[2])
 else:build(*sys.argv[2:])
