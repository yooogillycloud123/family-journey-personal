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
base=pathlib.Path('/tmp/base/MOA_R887_MYVOICE_TRANSLATION_BELOW_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='fd31c042e7997bd05df608bea300436495c05f8a48866df510f9c72211444b3e'
raw=pathlib.Path('/tmp/candidate/MOA_R889_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='826890e3f41a5e2014454d62d90acc7c3aab3efd5edff6b73a928d9ced3a5ec0'
candidate=attach(raw,"eNrrYWcAgxwoLdXOWZgCZCcAsRILA4MOUEwDiJkZGRgUgLTHeRdrB6YLk1vqXjY1GhtuOrn83HvOVYZSvl3RdVPCvFhfMTMwPANigybmRwZNTF4LmJkYmZhEEiJ/hbWpsU/lW7LGXYtf7GTw3dM3DHjZOLXaPNq+8zIycrMyGGgbahqoszGHsjDzKPj6OyoEGVsqeOalpBakAom8EgWPTOecxOJiBSfXEEcDOXFeIzNDQwNDAwtDQyOLKHFeYzNDA2MDKJc0w5oYFyE7hpGVgbmJsR/oB8YupibGRobDQiu8n19/Me2E45fp32XfyL2MsjjSl8Ww0HhThPCeeQ6Rmn6Cyq7+yQ0fX79618ZpvOrq9+PxZqqPHM1Nws6J3FH3vS7No3S7+Fmt/I4PoUe6NtXwRtS8XeQo7niV57xd+qmYZZWSERO6rr3jkA40Vlt11LXkZFH2+xOHZyyIOfZywuMDsW7dHVej+hKDX1RciP87+d9D+x28C5nMFdoOqz1oLFg03f//oaoo7ysXZBdcm1ZgFfLLZNKOFT4zHM9F7Npum6uzTPYmyxSLqxsXsN8QKW5X47VrCN85O/fJxeM8S+z2W5ox7+avOWwfqsd6oNdMLmqnSWJtzvGsScEPGr4oRjtOtgsXspVI3RW5Tdd6Uc/SqUfbLYJ8l91c3akfosduEZsQylra9Mry37Yfyy+YTNGZ9LjDzvuOUXy13u9US87L/sfFdHpqYx8G6Z3PllyfcWZ29Ya+xmUn9NVEHEIfFEi+urSzU4wnvnnP3yUZUVONZ9zfUdl5+XyObIff0r0+7z7N5bZOSl+XVDJlnqh3NhMw9TGiJRdmUMTEejszSN5m5991UFlp7UVRr/SyA+4K/Ssdb+UZ1JlwV16rYCv5N2ndq4XXk5+Kvaw7m7iZvSBnSzLH5x1KVvwdUau6/XO7Lym4TlNYP//pAvHSs2tm741hv9QuYrv9qvLTroTdZaoK22R//OOSO3b6+O/eZpVFp9e1vDzR1slrtN2kWshi65HlRon7/7ucvLdkd/S6tU7fuJj4hJY6XbY+q8b8VKExKebT1ilvF1iILAww2sh3X2uapYRsQ5auy4YdvYL33KQ42efkMkfUGR++uDwrQFx165oXoonbJvE9ciq5s9A065eI6Y998n5+lwUS22v5Cq5Jqhp1LbWW5TCzWvvvtPtljxmzZwl4976ccuC9252v22Lf37mgku+V0q/7bnkWY46Mk4rSwqaXtyLWy5v+kkxU2Pa5MeV55pU7F9qjZFncl86V2lqdfZbVfc4v9qff75p6HQ//ptDS+VLd8FBDp/KtJ68jDipZSHZUrZpZvtZv2YFaxgr1vtSrK3LSdaZbFP7lK32dxfGjwPVD/5V7HKASowdYMnQwQkqIBiDmmvpYtOFoxCKBPRItkvHrrB0Tpiz78unDpam/XlozOb05WRsi8+LXp62xx0uPPyz5ab9t4SNNBd0IN6UbYRZruWV9eXtmzWbpfhG7UmiZ586zhzv6X1WFezIdq7y5PlMznS24YusH458tQpMXqH2ckHfNLC3yo5fDuVRdmQX6TUnbDUxWvtw1S13Ubs9DLqbjXyt2Pl+31F+Vq4FnhWWHzILwE06+vh5fmj23Girc/6ey4ljoLvO/TpPFXvN8LTU7XixxrfeA3eK321XL1txbU7OUK/jn84byt2FR63jPsLL1NsmuLtomwvwt9PQxk1MKJvFdDz6Wb/XN9pwVpMWtdYixJcEr1nhVeNTMu5Purqq4FZBkaORyw+dTKufFfyY5+/+FCUpsM34T+CZDI3XiQbtHNvc71uRvSj+Uvth0lbmM/441p6cdmHJS0fSwVt6sxqaao1K74zue+z57JvDMY1cG18qga8U2hU2f3q0MzfwWXRX3+CXvp2MJjEHOTy6/ub7irMB5DlcH+YVm/80+Bx050um9jBFU+o6WaIO/ROuB1rmOAd4KwZnpCk45+cnZCiZGAN7NSDU=")
assert len(candidate)==87706757 and sha(candidate)=='2ab42ce72e6aea0b7eb2087b09752299e2cca79fba70f71344462b95a99d4bf6'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),887,890)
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
assert sha(recovery_raw)=='ccd411c45b028d207f4375ea65f231929c7808c81cdbe3157ea61cde93fad5b3',sha(recovery_raw)
recovery=attach(recovery_raw,"eNrrYWcAgxwoLdXOWZgCZCcAsRILA4MOUEwDiJkZGRgUgLTZndecj7OmuCVl8T3zbQg8UWAtv0Xr3JTa2SVNAidqCrVfMTMwPANigybmRwZNTF4LmJkYmZhEEiJ/hbWpsU/lW7LGXYtf7GTw3dM3DHjZOLXaPNq+8zIycrMyGGgbahqoszGHsjDzKPj6OyoEGVsqeOalpBakAom8EgWPTOecxOJiBSfXEEcDOXFeIzNDQwNDAwtDQyOLKHFeYzNDA2MDKJc0w5oYFyE7hpGVgbmJsR/oB8YupibGRobDQiu8n19/Me2E45fp32XfyL2MsjjSl8Ww0HhThPCeeQ6Rmn6Cyq7+yQ0fX79618ZpvOrq9+PxZqqPHM1Nws6J3FH3vS7No3S7+Fmt/I4PoUe6NtXwRtS8XeQo7niV57xd+qmYZZWSERO6rr3jkA40Vlt11LXkZFH2+xOHZyyIOfZywuMDsW7dHVej+hKDX1RciP87+d9D+x28C5nMFdoOqz1oLFg03f//oaoo7ysXZBdcm1ZgFfLLZNKOFT4zHM9F7Npum6uzTPYmyxSLqxsXsN8QKW5X47VrCN85O/fJxeM8S+z2W5ox7+avOWwfqsd6oNdMLmqnSWJtzvGsScEPGr4oRjtOtgsXspVI3RW5Tdd6Uc/SqUfbLYJ8l91c3akfosduEZsQylra9Mry37Yfyy+YTNGZ9LjDzvuOUXy13u9US87L/sfFdHpqYx8G6Z3PllyfcWZ29Ya+xmUn9NVEHEIfFEi+urSzU4wnvnnP3yUZUVONZ9zfUdl5+XyObIff0r0+7z7N5bZOSl+XVDJlnqh3NhMw9TGiJRdmUMTEejszSN5m5991UFlp7UVRr/SyA+4K/Ssdb+UZ1JlwV16rYCv5N2ndq4XXk5+Kvaw7m7iZvSBnSzLH5x1KVvwdUau6/XO7Lym4TlNYP//pAvHSs2tm741hv9QuYrv9qvLTroTdZaoK22R//OOSO3b6+O/eZpVFp9e1vDzR1slrtN2kWshi65HlRon7/7ucvLdkd/S6tU7fuJj4hJY6XbY+q8b8VKExKebT1ilvF1iILAww2sh3X2uapYRsQ5auy4YdvYL33KQ42efkMkfUGR++uDwrQFx165oXoonbJvE9ciq5s9A065eI6Y998n5+lwUS22v5Cq5Jqhp1LbWW5TCzWvvvtPtljxmzZwl4976ccuC9252v22Lf37mgku+V0q/7bnkWY46Mk4rSwqaXtyLWy5v+kkxU2Pa5MeV55pU7F9qjZFncl86V2lqdfZbVfc4v9qff75p6HQ//ptDS+VLd8FBDp/KtJ68jDipZSHZUrZpZvtZv2YFaxgr1vtSrK3LSdaZbFP7lK32dxfGjwPVD/5V7HKASowdYMnQwQkqIBiAWWeiUYHm1/DEnL69ywnb+cPe6+b5tbZWCIWXfNFwWrHdi7912bd2i0DeFLuqHWtVeqrLOO2l61PlAs9dG/9NZPdumTDE708J/6CSbWtfRizpqRl92F7BPSTzZs1djq8l0C7X0lQoc8WZuT2cwLxcqj7y6eGP7raPl8efEAv1L+QxYa4xZ2tcwvYmVTU0J+CVQll4u37RST6Runmpp14uIDY46rnNbGwQ+BkyaxLFwyhwz31sqThINue/T3spX7n+u5jqlKjrBJN28ynlv9kPro4/cHn3fmlJTUerVcujzev6mGV6rbZzeBGwx4umckOJxgGOlp9DSrU9DrvNI1zAlq5zjM16980vP2qsTf/3xzXU2zC3UYuu6GtAoH5ffdpG7N601gPHJBjn/Xw9lT/De6vPocD3av/C5The33ZKznqtvGnZPEGR+XaDup/eAM2m68ec93lkxN0IdIh33m5Qb7Y0KO9sb6hJlwRiw5+0pZtFu048XZ/aqVNxNZfWbbNnQfc3+XlRFz4f8kPt/gmqKHy1jBJW+oyXa4C/ReqB1rmOAt0JwZrqCU05+craCiREAP8A4wQ==")
assert len(recovery)==87712944 and sha(recovery)=='7ff1e0380db4b1e51af09b33a425dff066110ebc8549008278a4ccdc63a7e6f4'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R889_SHARED_GALLERY_VOICE_ORIGINAL_SIGNED.apk',candidate),('MOA_R890_EXACT_R887_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
