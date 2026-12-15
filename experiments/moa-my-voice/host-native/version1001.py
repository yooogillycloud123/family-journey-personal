"""Version-only AXML patch, including transition to four-digit codes."""
import struct
def bump(m,old,new):
 m=bytearray(m)
 def u16(o):return struct.unpack_from('<H',m,o)[0]
 def u32(o):return struct.unpack_from('<I',m,o)[0]
 off=8;assert u16(0)==3 and u32(4)==len(m) and u16(off)==1
 hdr=u16(off+2);size=u32(off+4);count=u32(off+8);assert u32(off+12)==0 and u32(off+16)&0x100==0 and u32(off+24)==0
 st=u32(off+20);vals=[];offsets=[]
 for i in range(count):
  offset=u32(off+hdr+4*i);q=off+st+offset;n=u16(q);assert n<0x8000
  vals.append(m[q+2:q+2+2*n].decode('utf-16-le'));offsets.append(offset)
 oldname='MOA-R'+str(old);newname='MOA-R'+str(new);assert vals.count(oldname)==1
 idx=vals.index(oldname);q=off+st+offsets[idx];n=u16(q);assert u16(q+2+2*n)==0
 rec=struct.pack('<H',len(newname))+newname.encode('utf-16-le')+b'\0\0'
 oldlen=2+2*n+2;delta=len(rec)-oldlen
 pool=bytearray(m[off:off+size]);pos=q-off;pool[pos:pos+oldlen]=rec
 for i,o in enumerate(offsets):
  if o>offsets[idx]:struct.pack_into('<I',pool,hdr+4*i,o+delta)
 while len(pool)%4:pool.append(0)
 struct.pack_into('<I',pool,4,len(pool));m[off:off+size]=pool
 struct.pack_into('<I',m,4,len(m))
 k=8;found=0
 while k<len(m):
  n=u32(k+4);assert n>=8
  if u16(k)==0x102 and vals[u32(k+20)]=='manifest':
   for j in range(u16(k+28)):
    x=k+16+u16(k+24)+20*j
    if vals[u32(x+4)]=='versionCode':
     assert u32(x+16)==old;struct.pack_into('<I',m,x+16,new);found+=1
  k+=n
 assert found==1 and k==len(m)
 return bytes(m)
