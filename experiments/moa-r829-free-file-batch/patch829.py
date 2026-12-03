from pathlib import Path
import sys,zipfile,re,struct
sys.path.insert(0,str(Path(__file__).resolve().parent.parent/'moa-r827-one-tap'))
from patch_free import manifest as version_manifest
def one(s,a,b):
 assert s.count(a)==1,(a[:150],s.count(a))
 return s.replace(a,b,1)
def patch_ui(ai,mail):
 s=ai.read_text()
 s=one(s,'x.rows.length<=3','x.rows.length<=10')
 s=one(s,"if(freeBusy827)return;\n if(freeLoad827())", "if(freeBusy827)return;if(![1,2,3,5,10].includes(count))return;\n if(freeLoad827())")
 s=one(s,"Labels ITEM 1, ITEM 2, ITEM 3 are separate learning jobs.","Each distinct ITEM number in the supplied media list is a separate learning job.")
 s=one(s,"810000","2700000") if s.count("810000")==1 else s.replace("810000","2700000")
 s=one(s,"const t=raw.trim().replace(","const t=raw.replace(/^\\uFEFF/,'').trim().replace(")
 s=one(s,"'free827Verify','free827Discard'].includes(op)","'free827Verify','free827Discard','free827Pick','free827Clipboard'].includes(op)")
 s=one(s,"function freeResult827(id,data){const w=freeWait827.get(id);if(!w)return;freeWait827.delete(id);clearTimeout(w.timer);data&&data.status!=='error'?w.yes(data):w.no(Error(data?.code||'NATIVE_ERROR'))}",'''function freeResult827(id,data){
 const w=freeWait827.get(id);if(!w)return;
 const finish=(ok,value)=>{freeWait827.delete(id);clearTimeout(w.timer);ok?w.yes(value):w.no(Error(value))};
 if(data?.status==='fileChunk'||data?.status==='fileComplete'){
  if(!['free827Pick','free827Clipboard'].includes(w.op)){finish(false,'INVALID_FILE_RESPONSE');return}
  if(!Number.isInteger(data.total)||data.total<1||data.total>120){finish(false,'INVALID_FILE_CHUNKS');return}
  if(data.status==='fileChunk'){
   if(!Number.isInteger(data.index)||data.index!==w.parts.length||data.index>=data.total||typeof data.text!=='string'||data.text.length>24000||(w.total!==null&&w.total!==data.total)){finish(false,'INVALID_FILE_CHUNKS');return}
   w.total=data.total;w.parts.push(data.text);w.size+=data.text.length;
   if(w.size>2700000)finish(false,'FILE_TOO_LARGE');
   return
  }
  if(w.total!==data.total||w.parts.length!==data.total){finish(false,'FILE_INCOMPLETE');return}
  const text=w.parts.join('');
  if(new TextEncoder().encode(text).length>2700000){finish(false,'FILE_TOO_LARGE');return}
  finish(true,{status:'fileReady',text});return
 }
 if(data?.status==='error')finish(false,data.code||'NATIVE_ERROR');else if(['free827Pick','free827Clipboard'].includes(w.op))finish(false,'INVALID_FILE_RESPONSE');else if(data)finish(true,data);else finish(false,'NATIVE_ERROR')
}''')
 s=one(s,"},150000);\n freeWait827.set(id,{yes,no,timer});","},310000);\n freeWait827.set(id,{yes,no,timer,op,parts:[],total:null,size:0});")
 s=one(s,"function freePaint827(){",'''async function freePick829(clipboard){
 if(freeBusy827)return;const batch=freeLoad827();if(!batch)return;
 freeBusy827=true;freePaint827();
 try{
  freeRequire827();
  const res=await freeCall827(clipboard?'free827Clipboard':'free827Pick',{});
  if(res.status!=='fileReady')throw Error('파일 읽기 응답 오류');
  if(freeLoad827()?.packetId!==batch.packetId)throw Error('학습 요청이 변경되었습니다.');
  const cards=freeParse827(res.text,batch);
  freePanel827.input.value=res.text;
  freeStatus827='가져오기 완료 · '+cards.length+'건 검증됨 · 결과 검증 · 모아에 저장을 누르세요.';
 }catch(e){freeStatus827=e.message==='CANCELLED'?'파일 선택 취소 · 기존 작업 유지':String(e.message||e)}finally{freeBusy827=false;freePaint827()}
}
function freePaint827(){''')
 s=one(s,"q.file.disabled=!enabled||!batch;","q.file.disabled=!enabled||!batch;q.clipboard.disabled=!enabled||!batch;")
 s=one(s,"[['1','1건'],['2','2건'],['3','3건']]","[['1','1건'],['2','2건'],['3','3건'],['5','5건'],['10','10건 (부분 결과 허용)']]")
 start=s.index(" const file=el('input');file.type='file';file.accept='.json,application/json,text/plain';")
 end=s.index(" const importBtn=",start)
 s=s[:start]+""" const file=button('JSON 파일 선택 · 다운로드 파일 가져오기',()=>void freePick829(false));
 const clipboard=button('복사된 JSON 바로 가져오기',()=>void freePick829(true));
"""+s[end:]
 s=one(s,"count,start,reopen,info,input,file,importBtn,cancel);","count,start,reopen,info,file,clipboard,input,importBtn,cancel);")
 s=one(s,"{panel,info,count,start,reopen,input,file,importBtn,cancel}","{panel,info,count,start,reopen,input,file,clipboard,importBtn,cancel}")
 s=one(s,"이미지 공유 확인 → ChatGPT에 붙여넣고 전송 → 응답 JSON 복사/파일 가져오기 → 저장. 영상은 실제 샘플 프레임만 전달.","이미지 및 문구 확인 후 전송 → JSON 다운로드 → 시스템 파일 선택 또는 복사된 JSON 가져오기 → 저장. 문구가 이미 입력됐으면 다시 붙여넣지 마세요. 5·10건은 응답 길이 제한 시 일부 결과부터 저장할 수 있습니다. 영상은 실제 샘플 프레임만 전달.")
 ai.write_text(s)
 m=mail.read_text();m=one(m,"'free827Verify','free827Discard'].includes(j.op)","'free827Verify','free827Discard','free827Pick','free827Clipboard'].includes(j.op)");mail.write_text(m)
def add_import_activity(b):
 u16=lambda x,i:struct.unpack_from('<H',x,i)[0]
 u32=lambda x,i:struct.unpack_from('<I',x,i)[0]
 chunks=[];i=8
 while i<len(b):
  n=u32(b,i+4);assert n>=8 and i+n<=len(b);chunks.append((u16(b,i),b[i:i+n]));i+=n
 assert chunks[0][0]==1 and chunks[1][0]==0x180
 p=chunks[0][1];cnt,style,flags,start,styles=struct.unpack_from('<IIIII',p,8);assert style==flags==styles==0
 vals=[]
 for i in range(cnt):
  pos=start+u32(p,28+4*i);n=u16(p,pos);assert n<32768 and u16(p,pos+2+2*n)==0;vals.append(p[pos+2:pos+2+2*n].decode('utf-16-le'))
 def idx(x):
  if x not in vals:vals.append(x)
  return vals.index(x)
 ns=idx('http://schemas.android.com/apk/res/android');act=idx('activity');app=idx('application');name=idx('name');exported=idx('exported')
 cls=idx('com.juhyeon.familyjournea.ai.MoaFree829Import')
 rmap=chunks[1][1];assert u32(rmap,8+name*4)==0x01010003 and u32(rmap,8+exported*4)==0x01010010
 def attr(n,t,v,raw=0xffffffff):return struct.pack('<IIIHBBI',ns,n,raw,8,0,t,v)
 attrs=attr(name,3,cls,cls)+attr(exported,0x12,0)
 st=struct.pack('<HHIII',0x102,16,36+len(attrs),0,0xffffffff)+struct.pack('<IIHHHHHH',0xffffffff,act,20,20,2,0,0,0)+attrs
 en=struct.pack('<HHIIIII',0x103,16,24,0,0xffffffff,0xffffffff,act)
 raw=b'';offs=[]
 for v in vals:
  d=v.encode('utf-16-le');offs.append(len(raw));raw+=struct.pack('<H',len(d)//2)+d+b'\0\0'
 raw+=b'\0'*((-len(raw))%4);start=28+4*len(offs)
 pool=struct.pack('<HHIIIIII',1,28,start+len(raw),len(offs),0,0,start,0)+b''.join(struct.pack('<I',x) for x in offs)+raw
 out=[pool,rmap];insert=0
 for t,c in chunks[2:]:
  if t==0x103 and u32(c,20)==app:out.append(st+en);insert+=1
  out.append(c)
 assert insert==1
 body=b''.join(out);return struct.pack('<HHI',3,8,8+len(body))+body
def apk(base,out,ai=None,mail=None,dex=None):
 candidate=ai is not None
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  m=version_manifest(a.read('AndroidManifest.xml'),827,829 if candidate else 830,False)
  changed={'AndroidManifest.xml':add_import_activity(m) if candidate else m}
  if candidate:changed.update({'assets/web/moa-r755-inline-ai.js':ai.read_bytes(),'assets/web/moa-r711-mailbox.js':mail.read_bytes(),'classes27.dex':dex.read_bytes()})
  for i in a.infolist():z.writestr(i,changed.get(i.filename,a.read(i.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert set(n for n in a.namelist() if a.read(n)!=z.read(n))==set(changed)
 print('R829_PATCH_SCOPE_PASS' if candidate else 'R830_EXACT_R827_RECOVERY_PASS',list(changed))
if __name__=='__main__':
 if sys.argv[1]=='ui':patch_ui(*map(Path,sys.argv[2:]))
 elif sys.argv[1] in ('apk','recovery'):apk(*map(Path,sys.argv[2:]))
