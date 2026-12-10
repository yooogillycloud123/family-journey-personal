"""R927: append only the two optional vendor native libraries documented by LiteRT-LM.
No DEX, resources or existing manifest element/attribute changes (except version).
"""
import struct
U16=lambda b,o:struct.unpack_from('<H',b,o)[0]
U32=lambda b,o:struct.unpack_from('<I',b,o)[0]
P=lambda *x:struct.pack('<'+'I'*len(x),*x)
NONE=0xffffffff
def chunks(m):
    assert U16(m,0)==3 and U32(m,4)==len(m)
    k=8
    while k<len(m):
        n=U32(m,k+4);assert n>=8 and k+n<=len(m)
        yield U16(m,k),m[k:k+n]
        k+=n
    assert k==len(m)
def strings(c):
    assert U16(c,0)==1 and U32(c,12)==0 and not U32(c,16)&0x100
    hdr=U16(c,2);start=U32(c,20);out=[]
    for i in range(U32(c,8)):
        q=start+U32(c,hdr+4*i);n=U16(c,q);assert n<0x8000
        out.append(c[q+2:q+2+n*2].decode('utf-16le'))
    return out
def add_libraries(m):
    items=list(chunks(m));assert items[0][0]==1 and items[1][0]==0x180
    vals=strings(items[0][1]);old=list(vals)
    for v in ('required','uses-native-library','libvndksupport.so','libOpenCL.so'):
        assert v not in vals;vals.append(v)
    data=bytearray();offsets=[]
    for v in vals:
        b=v.encode('utf-16le');assert len(b)//2<0x8000
        offsets.append(len(data));data+=struct.pack('<H',len(b)//2)+b+b'\0\0'
    data+=b'\0'*((-len(data))%4)
    start=28+4*len(vals);pool=struct.pack('<HHIIIIII',1,28,start+len(data),len(vals),0,0,start,0)+P(*offsets)+data
    res=list(struct.unpack_from('<'+'I'*((len(items[1][1])-8)//4),items[1][1],8))
    assert res[vals.index('name')]==0x01010003
    while len(res)<=vals.index('required'):res.append(0)
    res[vals.index('required')]=0x0101028e
    rmap=struct.pack('<HHI',0x180,8,8+4*len(res))+P(*res)
    ns=vals.index('http://schemas.android.com/apk/res/android');tag=vals.index('uses-native-library')
    def elem(lib,line):
        a=P(ns,vals.index('name'),vals.index(lib))+struct.pack('<HBBI',8,0,3,vals.index(lib))
        b=P(ns,vals.index('required'),NONE)+struct.pack('<HBBI',8,0,0x12,0)
        return struct.pack('<HHIII',0x102,16,76,line,NONE)+P(NONE,tag)+struct.pack('<HHHHHH',20,20,2,0,0,0)+a+b+struct.pack('<HHIII',0x103,16,24,line,NONE)+P(NONE,tag)
    out=[pool,rmap];count=0
    for typ,c in items[2:]:
        if typ==0x103 and old[U32(c,20)]=='application':
            for name in ('libvndksupport.so','libOpenCL.so'):out.append(elem(name,U32(c,8)))
            count+=1
        out.append(c)
    assert count==1
    body=b''.join(out)
    return struct.pack('<HHI',3,8,len(body)+8)+body
