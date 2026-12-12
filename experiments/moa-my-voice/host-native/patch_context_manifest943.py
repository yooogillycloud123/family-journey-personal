"""Append R943 context and quick controls to exact R941."""
import struct
from patch_gpu_manifest927 import chunks,strings,U16,U32,P,NONE
from patch_r871 import bump
def candidate(m):
 m=bump(m,941,943)
 items=list(chunks(m));assert items[0][0]==1 and items[1][0]==0x180
 vals=strings(items[0][1]);original=list(vals)
 res=list(struct.unpack_from('<'+'I'*((len(items[1][1])-8)//4),items[1][1],8))
 def idx(s):
  if s not in vals:vals.append(s)
  return vals.index(s)
 def aid(s,i):
  n=idx(s)
  while len(res)<=n:res.append(0)
  assert res[n] in (0,i)
  res[n]=i
  return n
 ns=idx('http://schemas.android.com/apk/res/android')
 name=aid('name',0x01010003);exported=aid('exported',0x01010010);permission=aid('permission',0x01010006);label=aid('label',0x01010001)
 resource=aid("resource",0x01010025);enabled=aid("enabled",0x0101000e)
 def attr(n,v):
  if isinstance(v,bool):return P(ns,n,NONE)+struct.pack('<HBBI',8,0,0x12,int(v))
  if isinstance(v,int):return P(ns,n,NONE)+struct.pack("<HBBI",8,0,1,v)
  j=idx(v);return P(ns,n,j)+struct.pack('<HBBI',8,0,3,j)
 def node(tag,attrs=(),child=b''):
  n=idx(tag);a=b''.join(sorted(attrs,key=lambda v:res[U32(v,4)]))
  return struct.pack('<HHIII',0x102,16,36+len(a),0,NONE)+P(NONE,n)+struct.pack('<HHHHHH',20,20,len(attrs),0,0,0)+a+child+struct.pack('<HHIII',0x103,16,24,0,NONE)+P(NONE,n)
 p='com.juhyeon.familyjournea.myvoice.'
 ac=p+'VoiceContext943Activity';widget=p+'QuickRecord943Widget';gesture=p+'QuickRecord943GestureActivity'
 assert all(x not in original for x in (ac,widget,gesture))
 extra=node('activity',[attr(name,ac),attr(exported,False),attr(label,'생활 경험 연결')])
 extra+=node('receiver',[attr(name,widget),attr(exported,True),attr(label,'모아 · 빠른 녹음 2×2')],node('intent-filter',child=node('action',[attr(name,'android.appwidget.action.APPWIDGET_UPDATE')]))+node('meta-data',[attr(name,'android.appwidget.provider'),attr(resource,0x7f060000)]))
 extra+=node('activity',[attr(name,gesture),attr(exported,True),attr(enabled,False),attr(label,'모아 빠른 녹음')],node('intent-filter',child=node('action',[attr(name,'android.intent.action.MAIN')])+node('category',[attr(name,'android.intent.category.LAUNCHER')])))
 data=bytearray();offsets=[]
 for v in vals:
  b=v.encode('utf-16le');assert len(b)//2<0x8000
  offsets.append(len(data));data+=struct.pack('<H',len(b)//2)+b+b'\0\0'
 data+=b'\0'*((-len(data))%4)
 start=28+4*len(vals);pool=struct.pack('<HHIIIIII',1,28,start+len(data),len(vals),0,0,start,0)+P(*offsets)+data
 rmap=struct.pack('<HHI',0x180,8,8+4*len(res))+P(*res)
 out=[pool,rmap];count=0
 for typ,c in items[2:]:
  if typ==0x103 and original[U32(c,20)]=='application':out.append(extra);count+=1
  out.append(c)
 assert count==1
 body=b''.join(out);return struct.pack('<HHI',3,8,len(body)+8)+body
