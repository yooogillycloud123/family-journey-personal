import base64, hashlib, json, pathlib, struct, sys, zipfile, zlib
from io import BytesIO

def reconstruct(base, recipe, sig):
    z=zipfile.ZipFile(BytesIO(base)); entries=z.infolist(); out=bytearray(); metadata=[]
    for idx,i in enumerate(entries):
        o=i.header_offset; hdr=bytearray(base[o:o+30]); nl,el=struct.unpack_from('<HH',hdr,26)
        name=base[o+30:o+30+nl]; extra=base[o+30+nl:o+30+nl+el]; start=o+30+nl+el
        data=base[start:start+i.compress_size]; crc=i.CRC; us=i.file_size
        if idx==recipe.get('manifest_index',-1):
            raw=bytearray(z.read(i)); assert i.filename=='AndroidManifest.xml'
            for pos,old,new in recipe['edits']:
                assert raw[pos]==old; raw[pos]=new
            data=zlib.compress(raw,6,wbits=-15); crc=zlib.crc32(raw); us=len(raw)
        if str(idx) in recipe['extras']:
            n=recipe['extras'][str(idx)]; extra=struct.pack('<HHH',0xd935,n-4,4)+bytes(n-6)
        struct.pack_into('<III',hdr,14,crc,len(data),us);struct.pack_into('<H',hdr,28,len(extra))
        metadata.append((crc,len(data),us,len(out)));out.extend(hdr+name+extra+data)
    assert len(out)<=recipe['block_start'];out.extend(bytes(recipe['block_start']-len(out)));out.extend(sig); central=len(out)
    pos=z.start_dir
    for crc,cs,us,off in metadata:
        n=46+sum(struct.unpack_from('<HHH',base,pos+28)); h=bytearray(base[pos:pos+n]);struct.pack_into('<III',h,16,crc,cs,us);struct.pack_into('<I',h,42,off);out.extend(h);pos+=n
    tail=bytearray(base[pos:]);assert tail[:4]==b'PK\x05\x06';struct.pack_into('<I',tail,16,central);out.extend(tail)
    return bytes(out)

if __name__=='__main__':
    root=pathlib.Path(sys.argv[1]); sigs=zlib.decompress(base64.b64decode((root/'signature-blocks.b64').read_text())); assert len(sigs)==8192
    recipes=json.loads((root/'recipes.json').read_text())
    for n,r in enumerate(recipes):
        base=(root/r['base']).read_bytes();assert hashlib.sha256(base).hexdigest()==r['base_sha']
        out=reconstruct(base,r,sigs[4096*n:4096*(n+1)]); assert hashlib.sha256(out).hexdigest()==r['sha'],(r['output'],hashlib.sha256(out).hexdigest()); (root/r['output']).write_bytes(out); print(r['output'],len(out),r['sha'])
