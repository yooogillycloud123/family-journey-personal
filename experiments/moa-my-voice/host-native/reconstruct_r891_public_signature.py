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
base=pathlib.Path('/tmp/base/MOA_R889_SHARED_GALLERY_VOICE_ORIGINAL_SIGNED.apk').read_bytes()
assert sha(base)=='2ab42ce72e6aea0b7eb2087b09752299e2cca79fba70f71344462b95a99d4bf6'
raw=pathlib.Path('/tmp/candidate/MOA_R891_CHATGPT_BILINGUAL_UNSIGNED.apk').read_bytes()
assert sha(raw)=='5cd0f431a2a7cbb7c9878a77c3c1e3df49ec8cd122db9c593720f269ee930b23'
candidate=attach(raw,"eJzrYWcAgxwoLdXOWZgCZCcAsRILA4MOUEwDiJkZGRgUgPTm246v5l0P/PLyCMdOtUf6xUdWuB6M5Y9+vkhil+IMjfm1r5gZGJ4BsUET8yODJiavBcxMjExMIgmRv8La1Nin8i1Z467FL3Yy+O7pGwa8bJxabR5t33kZGblZGQy0DTUN1NmYQ1mYeRR8/R0VgowtFTzzUlILUoFEXomCR6ZzTmJxsYKTa4ijgZw4r5GZoaGBoYGFoaGRRZQ4r7GZoYGxAZRLmmFNjIuQHcPIysDcxNgP9ANjF1MTYyPDYaEV3s+vv5h2wvHL9O+yb+ReRlkc6ctiWGi8KUJ4zzyHSE0/QWVX/+SGj69fvWvjNF519fvxeDPVR47mJmHnRO6o+16X5lG6XfysVn7Hh9AjXZtqeCNq3i5yFHe8ynPeLv1UzLJKyYgJXdfecUgHGqutOupacrIo+/2JwzMWxBx7OeHxgVi37o6rUX2JwS8qLsT/nfzvof0O3oVM5gpth9UeNBYsmu7//1BVlPeVC7ILrk0rsAr5ZTJpxwqfGY7nInZtt83VWSZ7k2WKxdWNC9hviBS3q/HaNYTvnJ375OJxniV2+y3NmHfz1xy2D9VjPdBrJhe10ySxNud41qTgBw1fFKMdJ9uFC9lKpO6K3KZrvahn6dSj7RZBvsturu7UD9Fjt4hNCGUtbXpl+W/bj+UXTKboTHrcYed9xyi+Wu93qiXnZf/jYjo9tbEPg/TOZ0uuzzgzu3pDX+OyE/pqIg6hDwokX13a2SnGE9+85++SjKipxjPu76jsvHw+R7bDb+len3ef5nJbJ6WvSyqZMk/UO5sJmPoY0ZILMyhiYr2dGSRvs/PvOqistPaiqFd62QF3hf6VjrfyDOpMuCuvVbCV/Ju07tXC68lPxV7WnU3czF6QsyWZ4/MOJSv+jqhV3f653ZcUXKcprJ//dIF46dk1s/fGsF9qF7HdflX5aVfC7jJVhW2yP/5xyR07ffx3b7PKotPrWl6eaOvkNdpuUi1ksfXIcqPE/f9dTt5bsjt63Vqnb1xMfEJLnS5bn1VjfqrQmBTzaeuUtwssRBYGGG3ku681zVJCtiFL12XDjl7Be25SnOxzcpkj6owPX1yeFSCuunXNC9HEbZP4HjmV3FlomvVLxPTHPnk/v8sCie21fAXXJFWNupZay3KYWa39d9r9sseM2bMEvHtfTjnw3u3O122x7+9cUMn3SunXfbc8izFHxklFaWHTy1sR6+VNf0kmKmz73JjyPPPKnQvtUbIs7kvnSm2tzj7L6j7nF/vT73dNvY6Hf1No6XypbniooVP51pPXEQeVLCQ7qlbNLF/rt+xALWOFel/q1RU56TrTLQr/8pW+zuL4UeD6of/KPQ5QidEDLBk6GCElRAMQTxB7GTNPvORCU0Pm9OSG5PaoVb+jFG7s0aquVt7MwSvUvMs5zEloU0eL9b+VbaxWBxs+bVn3JkU6VvbCzkvXz+e5HBR8Om2mY2fI9VLVoNONj8sPsu2fcpEz9cfrAvNkR50/CQ3qbzZN93i28HLz0qrWlxIHvL/apJz6W7jjkkLytQn2r9p5eHorbi3j8V7yYJuCtBOn0aX7SyLuRy9Z85Rjc4nllXjbyPAiR5ZFma2dKbJdcTf3P7+XWMbR7+EUyDFxUUyMa2rTTbe97ltnrHg/e27z9lluOY01YdkpgQV/ktNmNytVLDht18shf0OoL7XZ89H7KQUsAabvu64Kfvzc4yx3/OCq1AyT2zp596daCemtvP13O/tEvuclDvdEzrv7JAZ9DT386Xu+kUDmQWcTHU6mhHaGolrpq5l7S+VP6tTJNVuFnWjrl71nskfg7YmKBfInPXJazwswP3NYI755XsaJnuqglXbX3ey360RLKs9WaVnmsDH+eOWpiTFXpwc1K4c9q4k5lHSjNG3NErUHh5Yxgkrf0RJt8JdoPdA61zHAWyE4M13BKSc/OVvBxAgAicRGWA==")
assert len(candidate)==87723141 and sha(candidate)=='4ab872967ccc2623ab4d840ca0cae65e200b1a17a2f9d6261b6f7e4007103357'
buf=io.BytesIO()
with zipfile.ZipFile(io.BytesIO(base)) as zr:
 m=bump(zr.read('AndroidManifest.xml'),889,892)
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
assert sha(recovery_raw)=='e8bf36a53e7673b0416bf3dcf2402863dd6c6e9d70f50c772bfac3b543b9fc2e',sha(recovery_raw)
recovery=attach(recovery_raw,"eJzrYWcAgxwoLdXOWZgCZCcAsRILA4MOUEwDiJkZGRgUgDSPY/zF/d/lTt6c/H7N5jWeTIsnR0cWTjL9vOzonJ/XNS40vmJmYHgGxAZNzI8Mmpi8FjAzMTIxiSRE/gprU2OfyrdkjbsWv9jJ4LunbxjwsnFqtXm0fedlZORmZTDQNtQ0UGdjDmVh5lHw9XdUCDK2VPDMS0ktSAUSeSUKHpnOOYnFxQpOriGOBnLivEZmhoYGhgYWhoZGFlHivMZmhgbGBlAuaYY1MS5CdgwjKwNzE2M/0A+MXUxNjI0Mh4VWeD+//mLaCccv07/LvpF7GWVxpC+LYaHxpgjhPfMcIjX9BJVd/ZMbPr5+9a6N03jV1e/H481UHzmam4SdE7mj7ntdmkfpdvGzWvkdH0KPdG2q4Y2oebvIUdzxKs95u/RTMcsqJSMmdF17xyEdaKy26qhrycmi7PcnDs9YEHPs5YTHB2LdujuuRvUlBr+ouBD/d/K/h/Y7eBcymSu0HVZ70FiwaLr//0NVUd5XLsguuDatwCrkl8mkHSt8Zjiei9i13TZXZ5nsTZYpFlc3LmC/IVLcrsZr1xC+c3buk4vHeZbY7bc0Y97NX3PYPlSP9UCvmVzUTpPE2pzjWZOCHzR8UYx2nGwXLmQrkborcpuu9aKepVOPtlsE+S67ubpTP0SP3SI2IZS1tOmV5b9tP5ZfMJmiM+lxh533HaP4ar3fqZacl/2Pi+n01MY+DNI7ny25PuPM7OoNfY3LTuiriTiEPiiQfHVpZ6cYT3zznr9LMqKmGs+4v6Oy8/L5HNkOv6V7fd59msttnZS+LqlkyjxR72wmYOpjREsuzKCIifV2ZpC8zc6/66Cy0tqLol7pZQfcFfpXOt7KM6gz4a68VsFW8m/SulcLryc/FXtZdzZxM3tBzpZkjs87lKz4O6JWdfvndl9ScJ2msH7+0wXipWfXzN4bw36pXcR2+1Xlp10Ju8tUFbbJ/vjHJXfs9PHfvc0qi06va3l5oq2T12i7SbWQxdYjy40S9/93OXlvye7odWudvnEx8QktdbpsfVaN+alCY1LMp61T3i6wEFkYYLSR777WNEsJ2YYsXZcNO3oF77lJcbLPyWWOqDM+fHF5VoC46tY1L0QTt03ie+RUcmehadYvEdMf++T9/C4LJLbX8hVck1Q16lpqLcthZrX232n3yx4zZs8S8O59OeXAe7c7X7fFvr9zQSXfK6Vf993yLMYcGScVpYVNL29FrJc3/SWZqLDtc2PK88wrdy60R8myuC+dK7W1Ovssq/ucX+xPv9819Toe/k2hpfOluuGhhk7lW09eRxxUspDsqFo1s3yt37IDtYwV6n2pV1fkpOtMtyj8y1f6OovjR4Hrh/4r9zhAJUYPsGToYISUEA1ArKci05M+WY61yI77ynahcI1fadlq3RWup+pb+TbGrvR/8iWrIjhn59W/Yh8zrEou3XPPW/j52mQf585fYa7XxZiuTvJPOl+Q4Oa4Q/JHwafVgteT7EUPSvw0ODbvvPmBR/uLxU6Lq1QJrXuwZmX9m8VLNM+ZzWA9c1xBQzFJm3s7d9KRGbePlHSzBZjlOkb5ZvVIe6v6PHeXuCPPvODf3eTFsbqCrlxzzxu51bf+YrFk+n0svKhY+6zGnCeNwg8765+18PoqcVnlaS5l+PIlkXP79upg3WDP9adEJud33/NQUPKxZfygV7tgv56oy/aU27HOEoUBFQYTnbqitGZYbvp+WyD8t6vvOberQvYS9xXsjyxqUZqbG7kjNEhMOi3gg2i5/J8185beCBJ7k/z6+5cdLX8Za5lsck1v6hsu+cb99fP0Sw+v+q07/tp32ZZS/6ZzkwVvL2YK4xZUuRsvev7vVL+EqUf3ecZ67pCq43b4+mLNoawrurFuk7IruVyY9yXefCW10SjpuXr6hK6SSSuXci9jBJW+oyXa4C/ReqB1rmOAt0JwZrqCU05+craCiREAeYM/Ew==")
assert len(recovery)==87731312 and sha(recovery)=='f0fef962086a620296b67c0d6e2c26191970630ea3da3e26a631a58ca8cc05bf'
dst=pathlib.Path('/tmp/signed-pair');dst.mkdir(exist_ok=True)
for name,data in [('MOA_R891_MYVOICE_USABILITY_ORIGINAL_SIGNED.apk',candidate),('MOA_R892_EXACT_R889_RECOVERY_ORIGINAL_SIGNED.apk',recovery)]:
 (dst/name).write_bytes(data)
 with zipfile.ZipFile(io.BytesIO(data)) as z:assert z.testzip() is None
with zipfile.ZipFile(io.BytesIO(base)) as a,zipfile.ZipFile(io.BytesIO(recovery)) as b:
 assert a.namelist()==b.namelist() and [n for n in a.namelist() if a.read(n)!=b.read(n)]==['AndroidManifest.xml']
print('EXACT_SIGNED_PAIR_RECONSTRUCTED')
