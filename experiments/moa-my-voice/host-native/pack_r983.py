import copy,pathlib,re,struct,sys,zipfile
from patch_r871 import bump
base=zipfile.ZipFile(sys.argv[1]);host='classes28.dex';manifest='AndroidManifest.xml';app='assets/web/app.js';index='assets/web/index.html'
new=pathlib.Path(sys.argv[2]).read_bytes();model=pathlib.Path(sys.argv[5])
def classes(b):
 u=lambda x:struct.unpack_from('<I',b,x)[0]
 so,to,cn,co=u(60),u(68),u(96),u(100)
 def string(i):
  x=u(so+4*i)
  while b[x]&128:x+=1
  x+=1
  return b[x:b.index(b'\0',x)].decode('utf8','replace')
 return {string(u(to+4*u(co+32*i))) for i in range(cn)}
old=classes(base.read(host));now=classes(new)
assert not {x for x in old-now if '$ExternalSynthetic' not in x},old-now
assert {'Lcom/juhyeon/familyjourney/VoiceAssistant983;','Lcom/k2fsa/sherpa/onnx/KeywordSpotter;','Lcom/juhyeon/familyjournea/myvoice/LivingEnglish983;'}<=now
def once(s,a,b):
 assert s.count(a)==1,a
 return s.replace(a,b)
js=base.read(app).decode('utf8')
js=once(js,"const live=s.status==='recording';const n=", "const live=s.status==='recording'||s.status==='paused';const n=")
js=once(js,"status.textContent=live?'● 녹음 중':s.status==='stopped'?'녹음 대기':'녹음 상태 · '+s.status;","status.textContent=s.status==='paused'?'녹음 일시정지':live?'● 녹음 중':s.status==='saving'?'녹음 저장 중':'녹음 대기';\n  const va=$('#moa983-assistant-label');if(va)va.textContent=s.assistantActive983?(s.status==='voice_preparing'?'음성 비서 준비 중':s.assistantDiag983||'호출어 대기 · 모아야'):'음성 비서 꺼짐';")
js=once(js,"btn.disabled=false;btn.textContent=live?'녹음 중지':'녹음 시작';","btn.disabled=s.status==='voice_preparing'||s.status==='saving';btn.textContent=live?'녹음 중지 · 저장':'수동 녹음 시작';")
html=base.read(index).decode('utf8')
html=once(html,' <div class="moa871-stats"><button type="button" class="moa959-metric" data-voice-section="metric:pending">',' <div class="moa871-actions" style="margin-top:10px"><button type="button" data-voice-section="assistant983"><strong>MOA 음성 비서</strong><br><small id="moa983-assistant-label">상태 확인 중</small></button><button type="button" data-voice-section="living983">영어 이미지·동사 학습</button></div>\n <div class="moa871-stats"><button type="button" class="moa959-metric" data-voice-section="metric:pending">')
over={manifest:bump(base.read(manifest),981,983),host:new,app:js.encode(),index:html.encode()}
added={"assets/moa_kws983/"+p.name:p.read_bytes() for p in sorted(model.iterdir()) if p.is_file()}
assert added and all(n not in base.namelist() for n in added)
with zipfile.ZipFile(sys.argv[3],'w',allowZip64=False) as c,zipfile.ZipFile(sys.argv[4],'w',allowZip64=False) as r:
 for i in base.infolist():
  q=copy.copy(i);q.extra=b'';x=i.filename
  c.writestr(q,over.get(x,base.read(x)))
  rq=copy.copy(i);rq.extra=b'';r.writestr(rq,bump(base.read(x),981,984) if x==manifest else base.read(x))
 for n,b in added.items():c.writestr(n,b,compress_type=zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(sys.argv[3]) as c,zipfile.ZipFile(sys.argv[4]) as r:
 assert c.testzip() is None and r.testzip() is None
 assert set(c.namelist())==set(base.namelist())|set(added)
 assert set(base.namelist())==set(r.namelist())
 assert {n for n in base.namelist() if base.read(n)!=c.read(n)}==set(over)
 assert {n for n in base.namelist() if base.read(n)!=r.read(n)}=={manifest}
 seen=set()
 for x in c.namelist():
  if re.fullmatch(r'classes\d*\.dex',x):
   k=classes(c.read(x));assert not (seen&k-{'Lcom/android/tools/r8/annotations/LambdaMethod;'}),seen&k;seen|=k
 print("R983_PROTECTED_PAYLOAD_AND_EXACT_R984_RECOVERY_PASS",len(base.namelist())-len(over),len(added))
