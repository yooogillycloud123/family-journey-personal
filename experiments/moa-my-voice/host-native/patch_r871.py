"""R871: minimal map navigation + recording dashboard on exact R869 assets."""
import pathlib,re,sys,struct,zipfile,hashlib,copy
BASE="4c15eca5f9cb8929adb8c6be0d1cce092d9736b041c5a41be2d99b5a384985ab"
def replace(s,a,b):
 assert s.count(a)==1,a
 return s.replace(a,b)
def bump(m,old,new):
 m=bytearray(m);u16=lambda o:struct.unpack_from('<H',m,o)[0];u32=lambda o:struct.unpack_from('<I',m,o)[0]
 off=8;assert u16(off)==1 and not u32(off+16)&0x100
 hdr=u16(off+2);st=u32(off+20);vals=[];positions=[]
 for i in range(u32(off+8)):
  q=off+st+u32(off+hdr+4*i);n=u16(q);assert n<0x8000
  vals.append(m[q+2:q+2+2*n].decode('utf-16-le'));positions.append((q+2,2*n))
 q,n=positions[vals.index('MOA-R'+str(old))];v=('MOA-R'+str(new)).encode('utf-16-le');assert n==len(v);m[q:q+n]=v
 k=8;found=0
 while k<len(m):
  size=u32(k+4);assert size>=8
  if u16(k)==0x102 and vals[u32(k+20)]=='manifest':
   for j in range(u16(k+28)):
    x=k+16+u16(k+24)+20*j
    if vals[u32(x+4)]=='versionCode':
     assert u32(x+16)==old;struct.pack_into('<I',m,x+16,new);found+=1
  k+=size
 assert found==1 and k==len(m)
 return bytes(m)
def assets(a):
 h=a.read('assets/web/index.html').decode()
 nav=re.compile(r'<button type="button" data-tab="record">.*?</button>')
 assert len(nav.findall(h))==1
 h=nav.sub('<button type="button" data-tab="voice"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="9" y="3" width="6" height="12" rx="3"/><path d="M5 11v1a7 7 0 0 0 14 0v-1M12 19v3M9 22h6"/></svg><span>녹음</span></button>',h)
 h=replace(h,'      <p class="caption" id="home-map-note">색이 칠해진 곳이 다녀온 시·군이에요. 지도를 누르면 확대하고, 장소를 누르면 그곳 사진이 나와요.</p>','''      <p class="caption" id="home-map-note">색이 칠해진 곳이 다녀온 시·군이에요. 지도를 누르면 확대하고, 장소를 누르면 그곳 사진이 나와요.</p>
      <div class="section" id="moa871-map-record"><div class="section-title">나의 기록</div><ul class="rows">
      <li class="row tap"><button type="button" id="moa871-passport" class="moa871-map-link"><span><b>여권 · 여행 기록</b><small>연도별 도장과 인스타 공유</small></span><span class="chev"></span></button></li>
      <li class="row tap"><button type="button" id="moa871-video" class="moa871-map-link"><span><b>여행 영상 만들기</b><small>기존 여행 지도 영상 기능</small></span><span class="chev"></span></button></li>
      </ul></div>''')
 h=replace(h,'<section class="page" data-page="record" hidden>\n      <h1 class="title">기록</h1>','<section class="page" data-page="record" hidden>\n      <button type="button" id="moa871-map-back" class="chip">‹ 나의 지도</button>\n      <h1 class="title">나의 기록</h1>')
 h=replace(h,'    <!-- 대결 탭:', '''    <section class="page" data-page="voice" hidden aria-label="생활 녹음">
      <h1 class="title">생활 녹음</h1><p class="desc">일상의 말하기를 기록하고 영어로 배워요.</p>
      <div class="moa871-rec-card">
       <div id="moa871-rec-status" role="status">녹음 상태 확인 중</div>
       <div id="moa871-rec-time">--:--:--</div>
       <button type="button" id="moa871-rec-toggle" class="btn" disabled>녹음 상태 확인 중</button>
       <small>동의받은 생활 녹음만 · 업무 및 통화 제외</small>
      </div>
      <div class="moa871-stats"><div><b id="moa871-count">—</b><small>완료 녹음 파일</small></div><div><b id="moa871-auto">—</b><small>충전 중 자동 분석</small></div></div>
      <div class="moa871-actions">
       <button type="button" data-voice-section="review">내 발화 기록 · 지금 분석 <span>›</span></button>
       <button type="button" data-voice-section="learn">영어 학습 · 복습 <span>›</span></button>
       <button type="button" data-voice-section="record">삼성 녹음 가져오기 · 녹음 파일 <span>›</span></button>
       <button type="button" data-voice-section="settings">음성 모델 · 본인 목소리 설정 <span>›</span></button>
       <button type="button" data-voice-section="auto">자동 수집 · 분석 설정 <span>›</span></button>
      </div><p class="caption">음성은 기기 내부에서 처리합니다. 외부 AI 자동 생성은 추가 과금 검증 전 보류합니다.</p>
    </section>

    <!-- 대결 탭:''')
 h=replace(h,'<link rel="stylesheet" href="style.css">','<link rel="stylesheet" href="style.css">\n<link rel="stylesheet" href="moa-r871-voice.css">')
 j=a.read('assets/web/app.js').decode()
 j=replace(j,"b.dataset.tab === name));","b.dataset.tab === (name === 'record' ? 'home' : name)));")
 j=replace(j,"else if (name === 'record') renderRecord(); else if (name === 'battle')","else if (name === 'record') renderRecord(); else if (name === 'voice') voice871Refresh(); else if (name === 'battle')")
 j=replace(j,"$$('#tabbar button').forEach(b => b.addEventListener('click', () => showTab(b.dataset.tab)));",'''$$('#tabbar button').forEach(b => b.addEventListener('click', () => showTab(b.dataset.tab)));
$('#moa871-passport').addEventListener('click',()=>showTab('record'));
$('#moa871-video').addEventListener('click',()=>{showTab('record');goStep(2);});
$('#moa871-map-back').addEventListener('click',()=>showTab('home'));
function voice871Open(mode){
 try{if(!window.MoaVoiceNav871||typeof window.MoaVoiceNav871.open!=='function')throw new Error('연결 없음');window.MoaVoiceNav871.open(mode);}
 catch(e){$('#moa871-rec-status').textContent='녹음 연결 실패 · 앱을 다시 열어 확인하세요.';}
}
function voice871Refresh(){
 if(tab!=='voice'||step!==0||document.hidden)return;
 const btn=$('#moa871-rec-toggle'),status=$('#moa871-rec-status');
 try{
  const s=JSON.parse(window.MoaVoiceNav871.status());if(typeof s.status!=='string')throw new Error('STATE');
  const live=s.status==='recording';const n=Math.max(0,Math.floor(Number(s.elapsed||0)/1000));const timer=[Math.floor(n/3600),Math.floor(n/60)%60,n%60].map(v=>String(v).padStart(2,'0')).join(':');
  status.textContent=live?'● 녹음 중':s.status==='stopped'?'녹음 대기':'녹음 상태 · '+s.status;
  $('#moa871-rec-time').textContent=live&&!s.elapsedKnown?'--:--:--':timer;
  btn.disabled=false;btn.textContent=live?'녹음 중지':'녹음 시작';btn.dataset.mode=live?'stop':'start';
  $('#moa871-count').textContent=String(s.recordings);$('#moa871-auto').textContent=s.auto?'ON':'OFF';
 }catch(e){status.textContent='녹음 상태 연결 안 됨';btn.disabled=true;$('#moa871-rec-time').textContent='--:--:--';}
}
$('#moa871-rec-toggle').addEventListener('click',()=>voice871Open($('#moa871-rec-toggle').dataset.mode));
$$('[data-voice-section]').forEach(b=>b.addEventListener('click',()=>voice871Open(b.dataset.voiceSection)));
setInterval(voice871Refresh,1200);document.addEventListener('visibilitychange',voice871Refresh);''')
 j=replace(j,"{ sel: '#tabbar [data-tab=\"record\"]', title: '기록', desc: '여권 도장을 모으고, 여행 지도 영상을 만들어 공유해요.' },","{ sel: '#tabbar [data-tab=\"voice\"]', title: '녹음', desc: '생활 녹음과 내 발화 학습을 열어요. 여권과 여행 영상은 나의 지도 안에 있어요.' },")
 j=replace(j,"  if (step > homeStep()) { goStep(prevStep(step)); return true; }\n  return false;","  if (step > homeStep()) { goStep(prevStep(step)); return true; }\n  if (tab === 'record') { showTab('home'); return true; }\n  return false;")
 cal=a.read('assets/web/moa-r697-vertical-calendar.js').decode()
 cal=replace(cal,"const diary=q('diary'),map=q('home'),record=q('record'),settings=q('settings');","const diary=q('diary'),map=q('home'),record=q('voice'),settings=q('settings');")
 css="""/* Only the R871 map shortcuts and voice page; existing styles untouched. */
.moa871-map-link{width:100%;display:flex;align-items:center;justify-content:space-between;text-align:left;background:none;border:0;color:inherit;padding:10px 0;gap:12px;font:inherit}
.moa871-map-link small,.moa871-stats small{display:block;font-size:12px;opacity:.75;margin-top:5px}
.moa871-rec-card{background:#245645;color:#fff;border-radius:22px;padding:20px;text-align:center;margin:18px 0 12px}
#moa871-rec-status{font-size:15px;font-weight:650;text-align:left}
#moa871-rec-time{font-size:clamp(32px,9vw,56px);font-variant-numeric:tabular-nums;font-weight:750;margin:20px 0;letter-spacing:.025em}
#moa871-rec-toggle{width:100%;background:#f4f5ef;color:#17372c;font-size:17px;font-weight:700;min-height:50px;border-radius:28px}
#moa871-rec-toggle:disabled{opacity:.55}
.moa871-rec-card small{display:block;margin-top:14px;line-height:1.5}
.moa871-stats{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:10px;margin:12px 0}
.moa871-stats>div{border:1px solid var(--border,#ddd);background:var(--layer,#fff);border-radius:16px;padding:15px;text-align:center}
.moa871-stats b{font-size:24px;line-height:1.2}
.moa871-actions{display:grid;gap:8px;margin:14px 0}
.moa871-actions button{display:flex;justify-content:space-between;align-items:center;min-height:50px;gap:10px;padding:12px 15px;text-align:left;background:var(--layer,#fff);color:inherit;border:1px solid var(--border,#ddd);border-radius:14px;font:inherit;font-weight:650}
.moa871-actions button span{font-size:22px;opacity:.65}
"""
 return {'assets/web/index.html':h.encode(),'assets/web/app.js':j.encode(),'assets/web/moa-r697-vertical-calendar.js':cal.encode(),'assets/web/moa-r871-voice.css':css.encode()}
def hook(p):
 p=pathlib.Path(p);s=p.read_text()
 pat=r'(?m)^(\s*)invoke-virtual \{([^,}]+), [^}]+\}, Landroid/webkit/WebView;->addJavascriptInterface\(Ljava/lang/Object;Ljava/lang/String;\)V$'
 m=list(re.finditer(pat,s));assert len(m)==1,len(m)
 x=m[0];s=s[:x.end()]+'\n'+x.group(1)+'invoke-static {'+x.group(2)+'}, Lcom/juhyeon/familyjournea/myvoice/MoaVoiceNav871;->attach(Landroid/webkit/WebView;)V'+s[x.end():]
 p.write_text(s)
def build(base,out,dex2,dex28):
 assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()==BASE
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
  changes=assets(a);changes.update({'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),869,871),'classes2.dex':pathlib.Path(dex2).read_bytes(),'classes28.dex':pathlib.Path(dex28).read_bytes()})
  for n in a.infolist():
   q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
  assert 'assets/web/moa-r871-voice.css' not in a.namelist()
  z.writestr('assets/web/moa-r871-voice.css',changes['assets/web/moa-r871-voice.css'])
if __name__=='__main__':
 if sys.argv[1]=='hook':hook(sys.argv[2])
 else:build(*sys.argv[2:])
