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
base=pathlib.Path('/tmp/base/MOA_R897_RECORDING_STUDY_UI_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='c805e8b463fc739bca5786a3d8a795e6d348c410de897600949b7fe7472d54e2'
old,dg,sig=public_block(base)
def attach(data,newdg,newsig):
 e,c=eocd(data);assert c+u32(data,e+12)==e
 block=old.replace(dg,bytes.fromhex(newdg)).replace(sig,base64.b64decode(newsig));assert len(block)==len(old)
 tail=bytearray(data[e:]);struct.pack_into('<I',tail,16,c+len(block))
 return data[:c]+block+data[c:e]+tail
raw=pathlib.Path('/tmp/candidate/MOA_R899_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='821c7cde8a09b1e1a0807b3f55c4411cdd167bba15ad726d50051ee9189b1ef1'
candidate=attach(raw,'cfcad382fda66408c72e033876c9be566019f0bf1f878f3b9f297ae61a18a44e','cFGDSKEc0wtKZtI1+N5/hJNYKj0qwCMKGt3/DNxH0ME9lOuuh8Zw/IwXSmW+mIH2HjWqtzKiEeC5ziOKIkIisoOhupozWN5eBHrS4pwsUXRnl43F5q8MiolAW0YVaJ55LlFaTWy1/1/qJxDKW4/EUDbpUkWjws+tphasqMqC6/ySWtMSQFCesJq5FgKUK+/nZYtbjfHYZGncWG/YO/IZNAQeF8Ntblaxdo+aAQhkLSjFVw3p9Aci2rbOodAmn58DWBF1dazPcWkIyawjlBZF2pSSLLnEI1jjFyNWAvhTNB/ZG8maETKzYhYFiO2iI50h0xRAQuRADpACcS2v4XreWD2HmEYOVB7+S9kIRMFZoEtiHQev+9ezWKZ+t9FWNsItMoSvpzPl57HftOmFb147hiOodT7TEJxLfLY/GucK3qrSAYrK6sJcLYxZLdutYy9QDgkawmAO2MMnYvRmgjH6yKfBAzE+75mMCaqkAlwvQWfl3Cf8AbPrUvLh1IZ6fKZM')
assert len(candidate)==87774449 and sha(candidate)=='166bcad42e63c51ce15ad95f225480f38afc3a706041bca34e97f321e3c79c41'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),897,900)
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
assert sha(recovery_raw)=='163a94884f25659d347a865315f9ead626769c29211cb74c40d015e293bf7f23',sha(recovery_raw)
recovery=attach(recovery_raw,'5b3a88f261a5dd252782875a53cc2cf492b72d9564885c3a743b879b4e9a9a27','JNy3W7Bg2gSQjd6pqhhgHSGHLVukYOeppUxIMcN2FmzJSUktPP8bgVbeXhTZdV8mpSc3k+XeRFttsEWooOmIW+IUt6fK2z7N+SnxC/Bnf395V6dRbKybKRxCSU1/Xpdso7Au6iZOUz/Z+VTMtwv560YOGFJc2yQGWH0hKWTaibXmEHOjERFktNXQwmuQQKSecD1h+LO1kBcu5SX3xSMMUb/W/RB5SCst8+FfI12BUwfC9iBhV3CRfT0OxAu7FaJ6gkt4KDYgbcAS7HBz/9Lj/iPQLPtLu7zDEYvT+AbIx+zUGk8cnwsU0kplWJKKuKBau/GA3JfjODLmgxHTja6qhsKkw5gL0LKRPqosXhdgZix89JEQBdj9bXt+iw70ZYGsq20UV+dMT4e7IHUFBR9SEtAr0xPE9ScNhuxrtsampg7+edzkMKTnBcuOOTlYpX+dyC6ZxMHvDJNQhnRF5iCn0Hl1ch94dACfk34LcJPUQjor+liRqCHkNl7DON1UX4Bu')
assert len(recovery)==87762655 and sha(recovery)=='029af7cc03d40f87f634d3a93ec84d160f63914900ef50f140ba73f03884a3fe'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R899_LEARNING_FOCUS_UI_ORIGINAL_SIGNED.apk',candidate),('MOA_R900_EXACT_R897_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
