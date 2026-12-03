from pathlib import Path
import sys,re,struct,json,zipfile,hashlib
D=Path(__file__).parent
def one(s,a,b):
 assert s.count(a)==1,(a[:160],s.count(a))
 return s.replace(a,b,1)
def patch_ui(ai,mail,contract):
 s=ai.read_text()
 free=(D/'free-panel827.js').read_text().replace('__FREE_CONTRACT_827__',contract.read_text())
 s=one(s,"function makeRelayPanel8(){",free+"\nfunction makeRelayPanel8(){")
 s=one(s,"if(relay8Busy||state.job)return true;","if(relay8Busy||state.job||freeBusy827)return true;")
 s=one(s,"if(externalActionBusy815||!['approve','off','retry','semi','openChat'].includes(action))return;",
     "if(freeBusy827||externalActionBusy815||!['approve','off','retry','semi','openChat'].includes(action))return;")
 s=one(s,"panel.prepend(pilot);return {panel,info,pick,list,start,stop,pilot,pilotStatus,pilotOn,pilotOff,semiOpen,semiChat};",
     "const free=makeFreePanel827();pilot.append(free.panel);panel.prepend(pilot);return {panel,info,pick,list,start,stop,pilot,pilotStatus,pilotOn,pilotOff,semiOpen,semiChat,free};")
 s=one(s,"q.pilotStatus.textContent=externalStatusText817();}",
     "q.pilotStatus.textContent=externalStatusText817();if(p7.engine==='chatgpt'&&freeLoad827()){q.semiOpen.disabled=true;q.semiChat.disabled=true;}if(freeBusy827){q.semiOpen.disabled=true;q.semiChat.disabled=true;}freePaint827();}")
 s=one(s,"window.MoaInline755={takeExternal817,","window.MoaInline755={freeResult827,takeExternal817,")
 # Both original native mailbox allowlists, using the existing 20s deadline and foreground restrictions.
 old="'galleryStudyArm','galleryStudyDisarm','galleryStudyRefresh'].includes(op)"
 s=one(s,old,"'galleryStudyArm','galleryStudyDisarm','galleryStudyRefresh','free827Prepare','free827Share','free827Verify','free827Discard'].includes(op)")
 m=mail.read_text()
 old="'galleryStudyArm','galleryStudyDisarm','galleryStudyRefresh'].includes(j.op)"
 m=one(m,old,"'galleryStudyArm','galleryStudyDisarm','galleryStudyRefresh','free827Prepare','free827Share','free827Verify','free827Discard'].includes(j.op)")
 # The old direct route remains explicitly available for accounts that support MCP.
 s=one(s,"'반자동 학습 시작 · 문구 복사 및 ChatGPT 열기'","'MCP 지원 계정 · 직접 연결 및 ChatGPT 열기'")
 s=one(s,"if(readMode825()==='semi')requestExternal815('semi');else if(readEngine7(localStorage).engine==='claude')",
       "if(readMode825()==='semi'){if(readEngine7(localStorage).engine==='chatgpt')void freeStart827(Number(freePanel827?.count.value||'3'));else requestExternal815('semi')}else if(readEngine7(localStorage).engine==='claude')")
 ai.write_text(s);mail.write_text(m)
def patch_smali(src,out):
 s=src.read_text()
 # The original command validates request id and deadline before :cond_4b.
 a=re.search(r'(?m)^\.method private command\(Lorg/json/JSONObject;\)V\n[\s\S]*?^\.end method',s).group()
 assert '.registers 16' in a
 target='    :cond_4b\n    const-string v1, "relay"'
 insert='''    :cond_4b
    const-string v0, "free827"
    invoke-virtual {v3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z
    move-result v0
    if-eqz v0, :free827_original
    iget-object v0, p0, Lcom/juhyeon/familyjournea/ai/MoaInline755;->web:Ljava/lang/ref/WeakReference;
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Landroid/webkit/WebView;
    iget-boolean v1, p0, Lcom/juhyeon/familyjournea/ai/MoaInline755;->background785:Z
    iget-boolean v2, p0, Lcom/juhyeon/familyjournea/ai/MoaInline755;->busy:Z
    invoke-static {}, Lcom/juhyeon/familyjournea/ai/MoaInline755;->aiBusy785()Z
    move-result v4
    or-int/2addr v2, v4
    invoke-static {v0, p1, v1, v2}, Lcom/juhyeon/familyjournea/ai/MoaFree827;->handle(Landroid/webkit/WebView;Lorg/json/JSONObject;ZZ)Z
    move-result v0
    if-eqz v0, :free827_original
    return-void
    :free827_original
    const-string v0, "op"
    const-string v1, "relay"'''
 # v0 was "id" at this point, not relied on until later; restore actual original value.
 insert=insert.replace('const-string v0, "op"','const-string v0, "id"')
 t=one(a,target,insert)
 out.parent.mkdir(parents=True,exist_ok=True);out.write_text(one(s,a,t))
def manifest(b,oldver,newver,provider=False):
 u16=lambda a,i:struct.unpack_from('<H',a,i)[0]
 u32=lambda a,i:struct.unpack_from('<I',a,i)[0]
 assert u16(b,0)==3 and u16(b,2)==8 and u32(b,4)==len(b)
 chunks=[];i=8
 while i<len(b):
  typ=u16(b,i);sz=u32(b,i+4);assert sz>=8 and i+sz<=len(b);chunks.append((typ,bytearray(b[i:i+sz])));i+=sz
 assert i==len(b) and chunks[0][0]==1 and chunks[1][0]==0x180
 p=chunks[0][1];cnt,style,flags,start,styles=struct.unpack_from('<IIIII',p,8)
 assert u16(p,2)==28 and style==0 and flags==0 and styles==0 and start==28+4*cnt
 vals=[]
 for j in range(cnt):
  n=start+u32(p,28+4*j);l=u16(p,n);assert l<0x8000 and u16(p,n+2+2*l)==0;vals.append(bytes(p[n+2:n+2+2*l]).decode('utf-16-le'))
 assert vals.count('MOA-R'+str(oldver))==1
 vals[vals.index('MOA-R'+str(oldver))]='MOA-R'+str(newver)
 def idx(x):
  if x not in vals:vals.append(x)
  return vals.index(x)
 codeidx=idx('versionCode');nidx=idx('versionName');newidx=idx('MOA-R'+str(newver))
 rmap=[u32(chunks[1][1],i) for i in range(8,len(chunks[1][1]),4)]
 assert rmap[codeidx]==0x0101021b and rmap[nidx]==0x0101021c
 if provider:
  ns=idx('http://schemas.android.com/apk/res/android');pr=idx('provider')
  name=idx('name');auth=idx('authorities');exported=idx('exported');grant=idx('grantUriPermissions')
  cls=idx('com.juhyeon.familyjournea.ai.MoaFree827$Provider');authority=idx('com.juhyeon.familyjournea.free827')
  assert rmap[name]==0x01010003 and rmap[auth]==0x01010018 and rmap[exported]==0x01010010
  while len(rmap)<=grant:rmap.append(0)
  assert rmap[grant] in (0,0x0101001b);rmap[grant]=0x0101001b
  def att(n,typ,v,raw=0xffffffff):return struct.pack('<IIIHBBI',ns,n,raw,8,0,typ,v)
  attrs=b''.join([att(name,3,cls,cls),att(exported,0x12,0),att(auth,3,authority,authority),att(grant,0x12,0xffffffff)])
  st=struct.pack('<HHIII',0x102,16,36+len(attrs),0,0xffffffff)+struct.pack('<IIHHHHHH',0xffffffff,pr,20,20,4,0,0,0)+attrs
  en=struct.pack('<HHIIIII',0x103,16,24,0,0xffffffff,0xffffffff,pr)
  prov=st+en
 # original resource map entries untouched, new attr only; string offsets reconstructed.
 raw=b'';offs=[]
 for v in vals:
  data=v.encode('utf-16-le');offs.append(len(raw));raw+=struct.pack('<H',len(data)//2)+data+b'\0\0'
 raw+=b'\0'*((-len(raw))%4)
 start=28+len(offs)*4
 pool=struct.pack('<HHIIIIII',1,28,start+len(raw),len(offs),0,0,start,0)+b''.join(struct.pack('<I',o) for o in offs)+raw
 rm=struct.pack('<HHI',0x180,8,8+4*len(rmap))+b''.join(struct.pack('<I',v) for v in rmap)
 out=[pool,rm];found=0;added=0
 for typ,a in chunks[2:]:
  if typ==0x102 and vals[u32(a,20)]=='manifest':
   ac=u16(a,28);off=16+u16(a,24);asize=u16(a,26);assert asize==20
   for j in range(ac):
    k=off+20*j;name=u32(a,k+4)
    if name==codeidx:assert u32(a,k+16)==oldver;struct.pack_into('<I',a,k+16,newver);found+=1
    if name==nidx:assert u32(a,k+16)==newidx;found+=1
  if provider and typ==0x103 and vals[u32(a,20)]=='application':out.append(prov);added+=1
  out.append(bytes(a))
 assert found==2 and added==int(provider)
 body=b''.join(out);return struct.pack('<HHI',3,8,8+len(body))+body
if __name__=='__main__':
 op=sys.argv[1]
 if op=='ui':patch_ui(*map(Path,sys.argv[2:]))
 elif op=='smali':patch_smali(*map(Path,sys.argv[2:]))
 elif op=='apk':
  base,out,ai,mail,dex=map(Path,sys.argv[2:])
  with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
   changed={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),825,827,True),'assets/web/moa-r755-inline-ai.js':ai.read_bytes(),'assets/web/moa-r711-mailbox.js':mail.read_bytes(),'classes27.dex':dex.read_bytes()}
   for i in a.infolist():z.writestr(i,changed.get(i.filename,a.read(i.filename)))
  with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
   assert z.testzip() is None and a.namelist()==z.namelist()
   diffs=[n for n in a.namelist() if a.read(n)!=z.read(n)];assert set(diffs)==set(changed),diffs
  print('R827_PATCH_SCOPE_PASS',diffs)
 elif op=='recovery':
  base,out=map(Path,sys.argv[2:])
  with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
   for i in a.infolist():z.writestr(i,manifest(a.read(i.filename),791,828,False) if i.filename=='AndroidManifest.xml' else a.read(i.filename))
  with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
   assert z.testzip() is None and a.namelist()==z.namelist()
   assert [n for n in a.namelist() if a.read(n)!=z.read(n)]==['AndroidManifest.xml']
  print('R828_EXACT_R791_PAYLOAD_PASS')
