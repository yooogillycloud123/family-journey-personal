from pathlib import Path
import sys,zipfile,re,struct
sys.path.insert(0,str(Path(__file__).resolve().parent.parent/'moa-r827-one-tap'))
from patch_free import manifest as version_manifest
def one(s,a,b):
 assert s.count(a)==1,(a[:150],s.count(a))
 return s.replace(a,b,1)
def patch_ui(ai,mail):
 s=ai.read_text();m=mail.read_text()
 begin=s.index('// Ordinary ChatGPT Free manual share/return.')
 end=s.index('function makeRelayPanel8(){',begin)
 import json
 anchor='const freeContract827='
 a=s.index(anchor,begin)+len(anchor)
 _,n=json.JSONDecoder().raw_decode(s[a:])
 contract=s[a:a+n+1];assert contract.endswith('\n')
 root=Path(__file__).resolve().parent
 old=(root.parent/'moa-r827-one-tap/free-panel827.js').read_text().replace('__FREE_CONTRACT_827__',contract)
 assert s[begin:end]==old+'\n','R827 Free panel does not match exact source'
 new=(root/'free-panel829.js').read_text().replace('__FREE_CONTRACT_827__',contract)
 s=s[:begin]+new+'\n'+s[end:]
 a="'free827Prepare','free827Share','free827Verify','free827Discard'"
 n=a+",'free827Pick','free827Clipboard'"
 s=one(s,a,n);m=one(m,a,n)
 s=one(s,"void freeStart827(Number(freePanel827?.count.value||'3'))","void freeStart827(freePanel827?.count.value==='all'?'all':Number(freePanel827?.count.value||'3'))")
 ai.write_text(s);mail.write_text(m)
def add_import_activity(b):
 u16=lambda x,i:struct.unpack_from('<H',x,i)[0]
 u32=lambda x,i:struct.unpack_from('<I',x,i)[0]
 chunks=[];i=8
 while i<len(b):
  n=u32(b,i+4);assert n>=8 and i+n<=len(b);chunks.append((u16(b,i),b[i:i+n]));i+=n
 assert chunks[0][0]==1 and chunks[1][0]==0x180
 p=chunks[0][1];cnt,style,flags,start,styles=struct.unpack_from('<IIIII',p,8);assert style==flags==styles==0
 vals=[]
 for i in range(cnt):
  pos=start+u32(p,28+4*i);n=u16(p,pos);assert n<32768 and u16(p,pos+2+2*n)==0;vals.append(p[pos+2:pos+2+2*n].decode('utf-16-le'))
 def idx(x):
  if x not in vals:vals.append(x)
  return vals.index(x)
 ns=idx('http://schemas.android.com/apk/res/android');act=idx('activity');app=idx('application');name=idx('name');exported=idx('exported')
 cls=idx('com.juhyeon.familyjournea.ai.MoaFree829Import')
 rmap=chunks[1][1];assert u32(rmap,8+name*4)==0x01010003 and u32(rmap,8+exported*4)==0x01010010
 def attr(n,t,v,raw=0xffffffff):return struct.pack('<IIIHBBI',ns,n,raw,8,0,t,v)
 attrs=attr(name,3,cls,cls)+attr(exported,0x12,0)
 st=struct.pack('<HHIII',0x102,16,36+len(attrs),0,0xffffffff)+struct.pack('<IIHHHHHH',0xffffffff,act,20,20,2,0,0,0)+attrs
 en=struct.pack('<HHIIIII',0x103,16,24,0,0xffffffff,0xffffffff,act)
 raw=b'';offs=[]
 for v in vals:
  d=v.encode('utf-16-le');offs.append(len(raw));raw+=struct.pack('<H',len(d)//2)+d+b'\0\0'
 raw+=b'\0'*((-len(raw))%4);start=28+4*len(offs)
 pool=struct.pack('<HHIIIIII',1,28,start+len(raw),len(offs),0,0,start,0)+b''.join(struct.pack('<I',x) for x in offs)+raw
 out=[pool,rmap];insert=0
 for t,c in chunks[2:]:
  if t==0x103 and u32(c,20)==app:out.append(st+en);insert+=1
  out.append(c)
 assert insert==1
 body=b''.join(out);return struct.pack('<HHI',3,8,8+len(body))+body
def apk(base,out,ai=None,mail=None,dex=None):
 candidate=ai is not None
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  m=version_manifest(a.read('AndroidManifest.xml'),827,829 if candidate else 830,False)
  changed={'AndroidManifest.xml':add_import_activity(m) if candidate else m}
  if candidate:changed.update({'assets/web/moa-r755-inline-ai.js':ai.read_bytes(),'assets/web/moa-r711-mailbox.js':mail.read_bytes(),'classes27.dex':dex.read_bytes()})
  for i in a.infolist():z.writestr(i,changed.get(i.filename,a.read(i.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert set(n for n in a.namelist() if a.read(n)!=z.read(n))==set(changed)
 print('R829_PATCH_SCOPE_PASS' if candidate else 'R830_EXACT_R827_RECOVERY_PASS',list(changed))
if __name__=='__main__':
 if sys.argv[1]=='ui':patch_ui(*map(Path,sys.argv[2:]))
 elif sys.argv[1] in ('apk','recovery'):apk(*map(Path,sys.argv[2:]))
