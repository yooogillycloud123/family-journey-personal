import pathlib,hashlib,zipfile,copy,sys,struct,re
from patch_r871 import bump
base,out,dex,recovery,extra=map(pathlib.Path,sys.argv[1:])
assert hashlib.sha256(base.read_bytes()).hexdigest()=="78f81d9aaed92becc3f2c002cbf32a120295609698443088e103e853b0390823"
def extraction(m):
    m=bytearray(m);u16=lambda o:struct.unpack_from('<H',m,o)[0];u32=lambda o:struct.unpack_from('<I',m,o)[0]
    off=8;hdr=u16(off+2);st=u32(off+20);assert not u32(off+16)&0x100
    names=[]
    for i in range(u32(off+8)):
        q=off+st+u32(off+hdr+4*i);n=u16(q);names.append(m[q+2:q+2+2*n].decode('utf-16-le'))
    k=8;found=False
    while k<len(m):
        size=u32(k+4);assert size>=8
        if u16(k)==0x102 and names[u32(k+20)]=='application':
            for j in range(u16(k+28)):
                x=k+16+u16(k+24)+20*j
                if names[u32(x+4)]=='extractNativeLibs':
                    assert m[x+15]==0x12
                    raw=u32(x+8);assert raw==0xffffffff or names[raw] in ('true','false')
                    if raw!=0xffffffff:
                        assert 'true' in names;struct.pack_into('<I',m,x+8,names.index('true'))
                    struct.pack_into('<I',m,x+16,0xffffffff);found=True
        k+=size
    print('EXTRACT_NATIVE_LIBS', 'true' if found else 'platform default')
    return bytes(m)
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z,zipfile.ZipFile(recovery,'w',allowZip64=False) as r:
    manifest=a.read('AndroidManifest.xml')
    changes={'AndroidManifest.xml':extraction(bump(manifest,909,911)),'classes28.dex':dex.read_bytes()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b''
        if n.filename.startswith('lib/arm64-v8a/') and n.filename.endswith('.so'):q.compress_type=zipfile.ZIP_DEFLATED
        z.writestr(q,changes.get(n.filename,a.read(n.filename)),compresslevel=9)
        q=copy.copy(n);q.extra=b'';r.writestr(q,bump(manifest,909,912) if n.filename=='AndroidManifest.xml' else a.read(n.filename))
    nextdex=max(int(re.fullmatch(r'classes(\d+)\.dex',x).group(1)) for x in a.namelist() if re.fullmatch(r'classes(\d+)\.dex',x))+1
    for f in sorted((extra/'dex').glob('classes*.dex')):
        z.write(f,f'classes{nextdex}.dex',compress_type=zipfile.ZIP_DEFLATED);nextdex+=1
    for f in sorted((extra/'lib').glob('*.so')):
        n='lib/arm64-v8a/'+f.name;assert n not in a.namelist(),n
        z.write(f,n,compress_type=zipfile.ZIP_DEFLATED)
    z.writestr('assets/moa-neural911-NOTICE.txt','MediaPipe Tasks Audio 1.3.0 and Kokoro-82M, Apache 2.0. Official model downloaded separately and SHA-256 verified. https://github.com/google-ai-edge/mediapipe-samples ; https://huggingface.co/litert-community/Kokoro-82M')
