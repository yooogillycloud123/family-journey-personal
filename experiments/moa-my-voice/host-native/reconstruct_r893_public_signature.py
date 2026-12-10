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
base=pathlib.Path('/tmp/base/MOA_R891_MYVOICE_USABILITY_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='4ab872967ccc2623ab4d840ca0cae65e200b1a17a2f9d6261b6f7e4007103357'
raw=pathlib.Path('/tmp/candidate/MOA_R893_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='e8258ce12912a2d0c17597bd741ba4e059b20bb461d66cac4d2420db4c5c21c5'
candidate=attach(raw,"eJz7wc8ABjnsEFqqnbMwBchOAGIlFgYGHaCYBhAzMzIwKADpbz7SffssnLYJS12KUVj+LPh67r5Zz6R/WOts1LyRf9dw6ytmBoZnQGzQxPzIoInJawEzEyMTk0hC5K+wNjX2qXxL1rhr8YudDL57+oYBLxunVptH23deRkZuVgYDbUNNA3U25lAWZh4FX39HhSBjSwXPvJTUglQgkVei4JHpnJNYXKzg5BriaCAnzmtkZmhoYGhgYWhoZBElzmtsZmhgbADlkmZYE+MiZMcwsjIwNzH2A/3A2MXUxNjIcFhohffz6y+mnXD8Mv277Bu5l1EWR/qyGBYab4oQ3jPPIVLTT1DZ1T+54ePrV+/aOI1XXf1+PN5M9ZGjuUnYOZE76r7XpXmUbhc/q5Xf8SH0SNemGt6ImreLHMUdr/Kct0s/FbOsUjJiQte1dxzSgcZqq466lpwsyn5/4vCMBTHHXk54fCDWrbvjalRfYvCLigvxfyf/e2i/g3chk7lC22G1B40Fi6b7/z9UFeV95YLsgmvTCqxCfplM2rHCZ4bjuYhd221zdZbJ3mSZYnF14wL2GyLF7Wq8dg3hO2fnPrl4nGeJ3X5LM+bd/DWH7UP1WA/0mslF7TRJrM05njUp+EHDF8Vox8l24UK2Eqm7IrfpWi/qWTr1aLtFkO+ym6s79UP02C1iE0JZS5teWf7b9mP5BZMpOpMed9h53zGKr9b7nWrJedn/uJhOT23swyC989mS6zPOzK7e0Ne47IS+mohD6IMCyVeXdnaK8cQ37/m7JCNqqvGM+zsqOy+fz5Ht8Fu61+fdp7nc1knp65JKpswT9c5mAqY+RrTkwgyKmFhvZwbJ2+z8uw4qK629KOqVXnbAXaF/peOtPIM6E+7KaxVsJf8mrXu18HryU7GXdWcTN7MX5GxJ5vi8Q8mKvyNqVbd/bvclBddpCuvnP10gXnp2zey9MeyX2kVst19VftqVsLtMVWGb7I9/XHLHTh//3dussuj0upaXJ9o6eY22m1QLWWw9stwocf9/l5P3luyOXrfW6RsXE5/QUqfL1mfVmJ8qNCbFfNo65e0CC5GFAUYb+e5rTbOUkG3I0nXZsKNX8J6bFCf7nFzmiDrjwxeXZwWIq25d80I0cdskvkdOJXcWmmb9EjH9sU/ez++yQGJ7LV/BNUlVo66l1rIcZlZr/512v+wxY/YsAe/el1MOvHe783Vb7Ps7F1TyvVL6dd8tz2LMkXFSUVrY9PJWxHp501+SiQrbPjemPM+8cudCe5Qsi/vSuVJbq7PPsrrP+cX+9PtdU6/j4d8UWjpfqhseauhUvvXkdcRBJQvJjqpVM8vX+i07UMtYod6XenVFTrrOdIvCv3ylr7M4fhS4fui/co8DVGL0AEuGDkZICdEAxHaB81IvPdgXkZM3weW/wPH/x9y/qHPnJ9o23lyuxm60+8nt4zd5a39VvXn0lf2Wi8mLRew1VZuVCpKST0z4Otmysr74xDdjqSPW81YIqQqFhXkJv+vonLTn84zeSCaeS0x6T8Wf8P1VUAk6vVDUaUnu199nZRSzK5y8gv8pPDnidsU1Mpp33WvdD4fNXmfKTCu03JMdkTIxQtG1uPu08RaO6D+iT31/5010nHPKOESzTuGYUtqHFf8Tuiy+d9u+/Wk16532zh/851eJ9/35f/L7942XJpksejevLi9I8Zph7mre8DPVf4wPuN07k7b49M4G46Ub4sWvcb2fvS806ENp4G6j04zMSu9kJjpLSH5v3OQkM0N28ed6AVf7OWLLHk6OvbTJaX234peo4EXusQH7eBbs5fe2j5BeIKWzYid7ZHTEtpbWl/8P3rTf8PON7H4N5ejqeiv3xZb+Tsuttt9nnX+x6FG6ZJDoOh7pitcv/02QTXJWFe0xuhy1tJ1hzvb5Exa4xXipbWaInxTb43P7VYq8wzJGUOk7WqIN/hIthQNS55anFjkxjIJRMApGwSgYBaNgFFAZ/ID28x0DvBWCM9MVnHLyk7MVTIwASABI3g==")
assert len(candidate)==87741681 and sha(candidate)=='59e9fb387b70d9fc1d21eaba7b842204c9deb841dbf867118fa666be220f19f1'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),891,894)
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
assert sha(recovery_raw)=='c00a1d6223e933d98c1f2964184afd84b3048cd4ec8c673ba35f841c7e038ea2',sha(recovery_raw)
recovery=attach(recovery_raw,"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")
assert len(recovery)==87760711 and sha(recovery)=='9a060a4133fb3dff96f1dd934d44d91495e9af89f8a2ede461f15816fdf5b7a0'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R893_MYVOICE_PIPELINE_ORIGINAL_SIGNED.apk',candidate),('MOA_R894_EXACT_R891_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
