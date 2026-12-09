import base64,copy,hashlib,io,pathlib,struct,zipfile,zlib
from patch_r871 import bump
sha=lambda b:hashlib.sha256(b).hexdigest()
def u16(b,o):return struct.unpack_from('<H',b,o)[0]
def u32(b,o):return struct.unpack_from('<I',b,o)[0]
def attach(data,encoded):
 e=data.rfind(b'PK\x05\x06',max(0,len(data)-65557))
 assert e>=0 and e+22+u16(data,e+20)==len(data)
 c=u32(data,e+16);assert c+u32(data,e+12)==e
 block=zlib.decompress(base64.b64decode(encoded));assert block[-16:]==b'APK Sig Block 42'
 tail=bytearray(data[e:]);struct.pack_into('<I',tail,16,c+len(block))
 return data[:c]+block+data[c:e]+tail
base=pathlib.Path('/tmp/base/MOA_R875_OFFLINE_ENGLISH_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='19a64bbbdebb02b8772f4084de92945c590b99296c6c9f520782eaeff91bbc86'
raw=pathlib.Path('/tmp/candidate/MOA_R887_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='5595a64ffad00ab18cf57266511d1305a59d8e5a4cd74ccaeb82241dfaa59ee6'
candidate=attach(raw,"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")
assert len(candidate)==87692529 and sha(candidate)=='fd31c042e7997bd05df608bea300436495c05f8a48866df510f9c72211444b3e'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),875,888)
 with zipfile.ZipFile(buf,'w',allowZip64=False) as zz:
  for entry in zr.infolist():
   info=copy.copy(entry);data=m if entry.filename=='AndroidManifest.xml' else zr.read(entry.filename)
   extra=entry.extra;parts=[];pos=0
   while pos+4<=len(extra):
    tag,sz=struct.unpack_from('<HH',extra,pos)
    if pos+4+sz>len(extra):break
    if tag not in (0xd935,0):parts.append(extra[pos:pos+4+sz])
    pos+=4+sz
   info.extra=b''.join(parts)
   if info.compress_type==zipfile.ZIP_STORED and not info.is_dir():
    align=16384 if info.filename.endswith('.so') else 4
    start=zz.fp.tell()+30+len(info.filename.encode('utf-8'))+len(info.extra)
    if start%align:
     pad=(-(start+4))%align;info.extra+=struct.pack('<HH',0xd935,pad)+bytes(pad)
   zz.writestr(info,data)
recovery_raw=buf.getvalue()
assert sha(recovery_raw)=='c59cbe64d0f2d656e16b9c235ffbebce885237ea0fd6148cd56c8997e34e3368',sha(recovery_raw)
recovery=attach(recovery_raw,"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")
assert len(recovery)==87652533 and sha(recovery)=='2a187b3fd35ee08df6771dd9f4feda82a0a863b9769099ff8b372f81b3c434d9'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R887_MYVOICE_TRANSLATION_BELOW_ORIGINAL_SIGNED.apk',candidate),('MOA_R888_EXACT_R875_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
