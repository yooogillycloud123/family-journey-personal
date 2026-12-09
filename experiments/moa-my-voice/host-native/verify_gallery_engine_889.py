import zipfile,struct,sys
with zipfile.ZipFile(sys.argv[1]) as z: d=z.read('classes27.dex')
u=lambda o:struct.unpack_from('<I',d,o)[0]
h=lambda o:struct.unpack_from('<H',d,o)[0]
def leb(p):
    x=0;s=0
    while True:
        b=d[p];p+=1;x|=(b&127)<<s
        if b<128:return x,p
        s+=7
def string(i):
    p=u(u(60)+i*4);_,p=leb(p)
    return d[p:d.index(b'\0',p)].decode('utf8','replace')
def typ(i):return string(u(u(68)+i*4))
def proto(i):
    p=u(76)+i*12;ret=typ(u(p+4));off=u(p+8)
    return '('+(''.join(typ(h(off+4+k*2)) for k in range(u(off))) if off else '')+')'+ret
def method(i):
    p=u(92)+i*8;return typ(h(p)),string(u(p+4)),proto(h(p+2))
def field(i):
    p=u(84)+i*8;return typ(h(p)),string(u(p+4)),typ(h(p+2))
owner='Lcom/juhyeon/familyjournea/ai/MoaInline755;'
target=next(u(u(100)+32*i+24) for i in range(u(96)) if typ(u(u(100)+32*i))==owner)
p=target;counts=[]
for _ in range(4):x,p=leb(p);counts.append(x)
fields=set();methods=set()
for count in counts[:2]:
    idx=0
    for _ in range(count):
        diff,p=leb(p);idx+=diff;flags,p=leb(p);fields.add(field(idx))
for count in counts[2:]:
    idx=0
    for _ in range(count):
        diff,p=leb(p);idx+=diff;flags,p=leb(p);code,p=leb(p);methods.add(method(idx))
expected_fields={'AI785':'Ljava/util/concurrent/atomic/AtomicBoolean;','session':'Lorg/json/JSONObject;','models':'Ljava/util/Set;','closed':'Z','worker':'Ljava/util/concurrent/ExecutorService;'}
expected_methods={'<init>':'(Landroid/webkit/WebView;)V','load':'()Lorg/json/JSONObject;','authorized':'()Z','catalog':'()V','infer':'(Lorg/json/JSONObject;)Ljava/lang/String;'}
for n,t in expected_fields.items():assert (owner,n,t) in fields,(n,t)
for n,t in expected_methods.items():assert (owner,n,t) in methods,(n,t)
print('EXACT_R887_SHARED_GALLERY_ENGINE_CONTRACT_PASS',len(expected_fields)+len(expected_methods))
