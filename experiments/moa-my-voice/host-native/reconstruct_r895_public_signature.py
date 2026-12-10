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
base=pathlib.Path('/tmp/base/MOA_R893_MYVOICE_PIPELINE_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='59e9fb387b70d9fc1d21eaba7b842204c9deb841dbf867118fa666be220f19f1'
old,dg,sig=public_block(base)
def attach(data,newdg,newsig):
 e,c=eocd(data);assert c+u32(data,e+12)==e
 block=old.replace(dg,bytes.fromhex(newdg)).replace(sig,base64.b64decode(newsig));assert len(block)==len(old)
 tail=bytearray(data[e:]);struct.pack_into('<I',tail,16,c+len(block))
 return data[:c]+block+data[c:e]+tail
raw=pathlib.Path('/tmp/candidate/MOA_R895_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='f1d34198c8c8bdc1c6cc4e7d179834b8828be5676b52fe00a30c0a261d2f2f78'
candidate=attach(raw,'2e4c6228708054f6c5d8083bf27573b890d5e1ace25f3d8e385af59c5d0c6d22','TGlK++FH1itsyOXera/PsDcL0TzGQjpEeSTC18+Nyv/+opFWI6UR6zgDNKJBOyxrf9uqphzIsSgRMQudVymDepN9kliOaOgapG9CjZFNUtewcDkioW/vbUyru/Fms1x8ogBEFG2Tb+e/diOrCbqhCYJXsD+11EuBV0NfppS+q9z/rse7Ee0r92mYmVZQsnyGagS/bSgIay5Lj79gUIxGAur3Bx5O4SxEM+GMd1c+A83C+wjTaUXYXSP5C8tB8xGKPsfmLXEsMiRUdzVI2p1HPWKYJcxLWv9p9aAEBoF118w5+ezbYn7ijUtQ0ggqYKajpxfxRgNlV5LX+iZ4Of2950xw39lb30lu7sz49q6TNsm9nBBbZF7tFjhP+qXUCFzwVOvlxlO9ZC4whCfGbicJbbD+2aiPNlvyU4yUq6rLaatfyazfBSBw4kjyUykI9nnOo1Xnb9jwTyKYvJd4uwwaaRnhM/eGOwSslIphDfS2pf56u/w26PVnrXNdEDN0peFZ')
assert len(candidate)==87741681 and sha(candidate)=='26e5dc6db55bd8ab37c2647af78e64a976ac0e572705a22b1f58e022a2221349'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),893,896)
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
assert sha(recovery_raw)=='8d40b9930b46976b0ec08c777c13e0a7d60a893bff971677b8659278a9cb4703',sha(recovery_raw)
recovery=attach(recovery_raw,'55f45c2274003f1609b0847c92e2e7d301d0c2b6620330016133be3f4af8fe59','DhLGH7p+91tPKqcVZe1OtjeS41wB5bGk9+6ysc5S3eSi+Qgfsz6giR0t5SDdzONxvNRrgjpQnSfY6bpq70+zmav8uV7pSsc0JHz+hQpXkt3rD5clPZKLkLFdy5ie1vFiqSxlsRiBG76MLzCOcRo+9ScmoAx8XaQyLCBi99+n3yBcbT199Z5b4a98azPYLQCUlS8l58yu1N265ULhiUGbVOuoPpOat07kiutRLtD1L2UFtYr/syF5/obJ72c+yfVJ0T2qE4EG6spg/kwpC9e4s7K5wO0O0kk14oPI3zS09HQv1DwpQI6C6/JYmlz+7HSAPE0MNE+KsGBli/u1vi0xsJA0PPbS8/PB0fOkMYu2+PsLL3cLJr9lnAsdaffTlvMhTSt6LoaOUzKg6CVZ8Fl0nwrOw2haYPtgt3xdYvhpO2HlnXcqHpxabb595KcuVeJHs2iIu9cg4lUVM7Y4wUbGSRw3hjtYaD7t5AW5SJBgOC2dlLKLsH253NsIWb2CUzaF')
assert len(recovery)==87773863 and sha(recovery)=='38d617a8e977fc2d46cbc2cd2ef21ff18ae9c8ee4f751e7ea2dcb9e018cc000c'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R895_FULL_TRANSCRIPT_AUTO_ORIGINAL_SIGNED.apk',candidate),('MOA_R896_EXACT_R893_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
