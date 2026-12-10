import base64,copy,hashlib,io,pathlib,struct,zipfile
from patch_r871 import bump
sha=lambda b:hashlib.sha256(b).hexdigest()
def u16(b,o):return struct.unpack_from('<H',b,o)[0]
def u32(b,o):return struct.unpack_from('<I',b,o)[0]
def eocd(b):
 e=b.rfind(b'PK\x05\x06',max(0,len(b)-65557));assert e>=0 and e+22+u16(b,e+20)==len(b)
 return e,u32(b,e+16)
def lp(b,o=0):
 n=u32(b,o);return b[o+4:o+4+n],o+4+n
def public_block(b):
 e,c=eocd(b);n=struct.unpack_from('<Q',b,c-24)[0];block=b[c-n-8:c];assert block[-16:]==b'APK Sig Block 42'
 value=block[20:16+struct.unpack_from('<Q',block,8)[0]]
 ss,_=lp(value);s,_=lp(ss);sd,k=lp(s);sigs,k=lp(s,k);ds,_=lp(sd);d,_=lp(ds);sg,_=lp(sigs)
 assert d[:4]==sg[:4]==struct.pack('<I',0x103)
 dg,_=lp(d,4);sig,_=lp(sg,4);assert block.count(dg)==block.count(sig)==1
 return block,dg,sig
base=pathlib.Path('/tmp/base/MOA_R899_LEARNING_FOCUS_UI_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='166bcad42e63c51ce15ad95f225480f38afc3a706041bca34e97f321e3c79c41'
old,dg,sig=public_block(base)
def attach(data,newdg,newsig):
 e,c=eocd(data);assert c+u32(data,e+12)==e
 block=old.replace(dg,bytes.fromhex(newdg)).replace(sig,base64.b64decode(newsig));assert len(block)==len(old)
 tail=bytearray(data[e:]);struct.pack_into('<I',tail,16,c+len(block))
 return data[:c]+block+data[c:e]+tail
raw=pathlib.Path('/tmp/candidate/MOA_R901_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='bf33dce6610c2f4378ec20349351a420ca7de45c2c27a95ee6c705c18964ffe3'
candidate=attach(raw,'7b742b40ca5ba4fa91b96be7a77dc6644ef2b0c437948171f5f940b2dae4dd5c','EuvgGmrZtHwRFVV+Pl5mgso/rTWuenJN6uXUZEThkaJRMZsRqH8pMVdxy7LYJh6o/L745uDQZ9R3wfzciYxGhJ9iMm+Btmrg+pg25aKpn3eSjBQd3gEj9XusASpJ91n/DyEkR1Llb6kPd86yAcTbashq6KQwipRVfaRnOHKC/Z5PS+GZHRoCABQKGwGmkAC75FhJB9g4EoYxwr40FOIWhNsjZinxHze2tWtNqtEkNTtJ5mARr5tgTfSHK4Mb3/hjNhausQdQL+mJlK9du4Jm0DHQY8OlNvU09Pr/iii1RGS86IU59P6F+uv2dH8URiL8+2avFbL19UQzfUtnbFqITvMGfdonh2yMiUhq86U9xxvj2+7NXU0bqvT+PfSsvg8SNYFifQNUakOG2U9IiW9TGDttVHU8+mzp85XA0pjC9mUxkt4dWkMe5MZo8o4XxsYoIuv+/muYnVcydUXmYP8JqoWC09stwmzU1Zvq2tHd1pZz7GZWNFsultmwkuseZ0gd')
assert len(candidate)==87774449 and sha(candidate)=='21d48647470c373c6acbd6796302fd42dcecab1d24657051e9d7047cc8f4f036'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),899,902)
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
assert sha(recovery_raw)=='495aa6e1e9a0d74dd7127e9a10ad42503a5841f9ab9c18e425942afee50fffc6',sha(recovery_raw)
recovery=attach(recovery_raw,'9ebf07d1e54889a0fe83ee1caefd7753e21289933379f4c798d07efd99a553cd','nEYk6+uAPH79GawEbdThy2uV0SvY/rYMwckMXU7ygNGlIaJThAN9MUWvagFNtV5tOPSJUs1bNfGw8LlZmBw5dKniC4UgCd40V2GsI0fw/k9gHrwOtpiQkWZXjzRw8Bv+X5NG73pIoMST2v219Gr94sslePyqgbYX9GzNZMpevx8wLGK0Gb+WxPQ9qmD30nQDpdCiDy/6emDBIi1xS0NbFfZTPuLS43MibvMNlL/17cuSzLFKQlGC3f6WYocxSQrq8KtVRRLBcrxXFdVqrMqIpFLau6ytsru1SMpNEfeOfbVE0WTRplpVK75NxUvh3W6M+J1Qz3BF/eqnqqWIZELtT0IrrxF7ws6ahPCtvexiw55DhfGCYv7GXpmVKzFB+rUY/ukUYMyNKKGDHJFrAoC/wFLC+HeZ/HRRAQyKJHHLJtGUyXeyu/n9u0bTthL/rAdATRAqgtJRbSgpiKu6VFQihLzLONv/DXg64PZPilkY35jup54dmjfqPGXABPDFpPPQ')
assert len(recovery)==87807795 and sha(recovery)=='c01bca5b1e286f3b9caf763923d8ed0807be1e64d7a5213511d3155d11ac2432'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R901_GALLERY_READER_ORIGINAL_SIGNED.apk',candidate),('MOA_R902_EXACT_R899_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
