"""Verify exact existing DEX member contract and gallery model-selection settings."""
import sys,zipfile,struct,hashlib
a=sys.argv[1]
assert hashlib.sha256(open(a,'rb').read()).hexdigest()=="fd31c042e7997bd05df608bea300436495c05f8a48866df510f9c72211444b3e"
def members(d):
 u=lambda off:struct.unpack_from('<I',d,off)[0]
 h=lambda off:struct.unpack_from('<H',d,off)[0]
 def string(i):
  x=u(u(60)+4*i)
  while d[x]&128:x+=1
  x+=1
  return d[x:d.index(b'\0',x)].decode('utf-8','replace')
 def typ(i):return string(u(u(68)+4*i))
 def proto(i):
  off=u(76)+12*i;p=u(off+8);params=[] if not p else [typ(h(p+4+2*j)) for j in range(u(p))]
  return '('+''.join(params)+')'+typ(u(off+4))
 methods=set()
 for i in range(u(88)):
  off=u(92)+8*i;methods.add((typ(h(off)),string(u(off+4)),proto(h(off+2))))
 fields=set()
 for i in range(u(80)):
  off=u(84)+8*i;fields.add((typ(h(off)),string(u(off+4)),typ(h(off+2))))
 return methods,fields
with zipfile.ZipFile(a) as z:
 m,f=members(z.read('classes27.dex'))
 c='Lcom/juhyeon/familyjournea/ai/MoaInline755;';j='Lcom/juhyeon/familyjournea/ai/MoaStudyJob785;'
 required_m={(c,'<init>','(Landroid/webkit/WebView;)V'),(c,'catalog','()V'),(c,'infer','(Lorg/json/JSONObject;)Ljava/lang/String;'),(j,'ownsWorker','()Z')}
 required_f={(c,'AI785','Ljava/util/concurrent/atomic/AtomicBoolean;'),(c,'background785','Z'),(c,'session','Lorg/json/JSONObject;'),(c,'cancelled','Z'),(c,'activeConnection','Ljavax/net/ssl/HttpsURLConnection;')}
 assert not required_m-m,required_m-m
 assert not required_f-f,required_f-f
 js=z.read('assets/web/moa-r755-inline-ai.js').decode()
 for x in ["moa.study.preferences.v771","autoModelMode781","gpt62sol","function autoModel781"]:assert x in js,x
 assert b'moa.study.scheduler.v785' in z.read('classes27.dex')
 print('EXACT_R887_GALLERY_NATIVE_AND_MODEL_CONTRACT_PASS')
