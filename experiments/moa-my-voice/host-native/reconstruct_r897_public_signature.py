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
base=pathlib.Path('/tmp/base/MOA_R895_FULL_TRANSCRIPT_AUTO_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='26e5dc6db55bd8ab37c2647af78e64a976ac0e572705a22b1f58e022a2221349'
old,dg,sig=public_block(base)
def attach(data,newdg,newsig):
 e,c=eocd(data);assert c+u32(data,e+12)==e
 block=old.replace(dg,bytes.fromhex(newdg)).replace(sig,base64.b64decode(newsig));assert len(block)==len(old)
 tail=bytearray(data[e:]);struct.pack_into('<I',tail,16,c+len(block))
 return data[:c]+block+data[c:e]+tail
raw=pathlib.Path('/tmp/candidate/MOA_R897_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='0541e16936e596dcfd8850f61b1a55df909fae630b67a150b0611a9e3d80fe1f'
candidate=attach(raw,'2342bed6e2c191244f59f2960a69d400fcedac05e3ea33c3ac213f169af15666','b9hVqx7LOut03gmD3/Uac/ewNiTSFN5bKr1ShxueWAOi+TiXNJzKvBryP/sz9M29TXzwEd7/r5gHG3QmelY/xcVaRpKwi/wYaUERGKTioIQogHMSH8A5tj6EEdyXq8tZZyQm40X07AXr0xasqay00BZJ1PKnIe/JbFf/cflNZgs8Q5UfP7QHKLR1BVIRVuYCjcno+ciKC2IJ2OhP7Gs4PtfuuIEkGI8LqSFf+MZ8ImWanY7L6HAa4JUrPBFQKrGrGuF5CA/gBbTKYaQ5sdAAi+T2Vaq8pu8E66QU7JLaWAyVmCB+ZCwbWQpAq9HAlYlGgorzh692QYhNs4MgS0mnNbipRQhmcBu3HwJbBOcrJXCK/aJXNzkmZL/y3Zi45DSzKpQFJtpYoUMLnGtqf4v9zNA0289sawaGGYi9/uNXi/LAlvmcqLZeMG1XKkyRKaysTp/Hsm6rZ+GBXbf5ioBIUYzQU2gF3GzxHQ2oJm3mg4+PzhOXWQ4lMUy59x4BKybP')
assert len(candidate)==87741681 and sha(candidate)=='c805e8b463fc739bca5786a3d8a795e6d348c410de897600949b7fe7472d54e2'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),895,898)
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
assert sha(recovery_raw)=='ec25fabee79f12ca8c0bf8716764664ad96d02920c591f966067f38ccbd70770',sha(recovery_raw)
recovery=attach(recovery_raw,'76e23efc84a1f5747d0061b37608d2327ac97daf44ef8a64c68cd98ff2cba572','D77+rFmlPDKw2HKhg+rqBJKTjOHa37TJOgJG9IjMR2jB0lPekh2JfNF8kYynMmrDUb27oBSibdKrYX5KzVE9+HTKK6yA4QmdwFHJEERxBaH9FddibT/PS0YoYNGe/zdYvaHPXJlUP+mmnN/3F619qxKj6hEnP+AHc8/SC4vAULeqOhW340bBNLkOk9yHwziDHEfO2X8HcYym/fO1kieTgtcwHwg+WOjFQzdJ5upaRltvkT/O5Jfdv7eYCniqlyAE2mni80DKH8eMuQmzXinv95tERS0Gv0KbArRmhnRNxbJt3F1YFnn3HCBayY63AFmClnGAWvIoLNtNLaTxt3DSEVs18iZrj2E2L1dyvySbQ46Up0jsrU2HMTOjIbNYJ6NMkbgAo1Hfh/M8+3JhUn5KPP0eQulzF+QBeJvyi+EWF7S6vJbFJ2j3oRKj5gsWCVXPOabS2DIEJpI3fRICYpTc254kRGJDjyGay6vai/GquZRN50uln2QW3V4Xf2KuOpuo')
assert len(recovery)==87769904 and sha(recovery)=='977fd89c84f05c2ceebb925357823a2b2c7d3a6cab0d1c4b66502a692508b8c5'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R897_RECORDING_STUDY_UI_ORIGINAL_SIGNED.apk',candidate),('MOA_R898_EXACT_R895_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
