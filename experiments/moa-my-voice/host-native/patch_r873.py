"""R873, patch exact R871: only voice dashboard and isolated native module."""
import pathlib,zipfile,hashlib,copy,re,sys
from patch_r871 import bump,replace
BASE="3185ff98d3b9f33c77f5448da3da4f5984934eee3463de9961eecaf2bd9760de"
def assets(a):
 h=a.read('assets/web/index.html').decode()
 x=re.compile(r'(<section class="page" data-page="voice" hidden aria-label="생활 녹음">).*?</section>',re.S)
 assert len(x.findall(h))==1
 h=x.sub(lambda m:m.group(1)+'''
 <div class="moa873-head"><h1 class="title">생활 녹음</h1><button type="button" class="moa873-settings" data-voice-section="settings" aria-label="녹음 설정">⚙ 설정</button></div>
 <div class="moa871-rec-card">
   <div class="moa873-brand">My Voice · 생활 녹음</div>
   <div class="moa873-live"><div id="moa871-rec-status" role="status">상태 확인 중</div><div id="moa871-rec-time">--:--:--</div></div>
   <button type="button" id="moa871-rec-toggle" class="btn" disabled>녹음 상태 확인 중</button>
   <small>화면을 꺼도 녹음 유지 · 동의받은 생활 녹음만</small>
 </div>
 <div class="moa871-stats"><div><b id="moa871-count">—</b><small>분석 대기</small></div><div><b id="moa873-today">—</b><small>오늘의 표현</small></div><div><b id="moa873-due">—</b><small>복습 대기</small></div></div>
 <div class="moa871-actions"><button type="button" data-voice-section="review">내 발화 기록</button><button type="button" data-voice-section="learn">영어 학습</button></div>
 <div class="moa873-auto"><div><b>충전 중 자동 분석</b><small id="moa873-detail">상태 확인 중</small></div><button type="button" id="moa873-toggle-auto" aria-label="자동 분석 설정"><span id="moa871-auto">—</span></button></div>
 <p class="caption" id="moa873-error" role="status"></p>
 <p class="caption">업무·통화 제외. 음성은 기기 내부에서 처리합니다. AI 자동 생성은 추가 과금 검증 전 보류합니다.</p>
 </section>''',h)
 j=a.read('assets/web/app.js').decode()
 j=replace(j,"$('#moa871-count').textContent=String(s.recordings);$('#moa871-auto').textContent=s.auto?'ON':'OFF';",'''const num=k=>Number.isInteger(s[k])?String(s[k]):'—';
  $('#moa871-count').textContent=num('pending');$('#moa873-today').textContent=num('today');$('#moa873-due').textContent=num('due');
  $('#moa871-auto').textContent=s.auto?'ON':'OFF';$('#moa873-toggle-auto').setAttribute('aria-pressed',String(s.auto));
  $('#moa873-detail').textContent='분석 완료 '+num('complete')+' · 검토 가능 '+num('review')+' · 저장 표현 '+num('saved');
  $('#moa873-error').textContent=(s.failed>0?'확인 필요한 녹음 '+s.failed+'개. ':'')+(s.error?'최근 분석 상태: '+s.error:'');''')
 j=replace(j,"$('#moa871-rec-toggle').addEventListener('click',()=>voice871Open($('#moa871-rec-toggle').dataset.mode));","""$('#moa871-rec-toggle').addEventListener('click',()=>voice871Open($('#moa871-rec-toggle').dataset.mode));
$('#moa873-toggle-auto').addEventListener('click',()=>{try{window.MoaVoiceNav871.toggleAuto();}catch(e){voice871Open('auto');}});""")
 c=a.read('assets/web/moa-r871-voice.css').decode()+'''
/* R873 only voice tab, no global selectors */
.moa873-head,.moa873-live,.moa873-auto{display:flex;align-items:center;justify-content:space-between;gap:10px}
.moa873-head .title{margin:0}.moa873-settings{border:1px solid var(--border,#ddd);background:transparent;color:inherit;border-radius:12px;padding:10px 12px;font:inherit}
.moa871-rec-card{padding:16px;border-radius:18px;margin:14px 0 10px;background:#245645}
.moa873-brand{text-align:left;font-size:14px;opacity:.85}
.moa873-live{margin:14px 0;flex-wrap:wrap}
#moa871-rec-time{font-size:clamp(26px,7.5vw,42px);margin:0}
#moa871-rec-toggle{min-height:48px;border-radius:14px}
.moa871-rec-card small{margin-top:12px;font-size:11px}
.moa871-stats{grid-template-columns:repeat(3,minmax(0,1fr));gap:7px}
.moa871-stats>div{padding:12px 4px;min-width:0}
.moa871-stats small{font-size:11px}
.moa871-actions{grid-template-columns:repeat(2,minmax(0,1fr));gap:8px}
.moa871-actions button{justify-content:center;text-align:center;font-size:14px;padding:12px 6px}
.moa873-auto{border-top:1px solid var(--border,#ddd);padding:14px 0;font-size:14px}
.moa873-auto small{display:block;opacity:.7;font-size:11px;margin-top:6px}
#moa873-toggle-auto{border:1px solid var(--border,#ddd);background:transparent;color:inherit;border-radius:20px;padding:8px 15px;font-weight:700}
#moa873-toggle-auto[aria-pressed=true]{background:#245645;color:white;border-color:#245645}
'''
 return {'assets/web/index.html':h.encode(),'assets/web/app.js':j.encode(),'assets/web/moa-r871-voice.css':c.encode()}
def build(base,out,dex):
 assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()==BASE
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
  changes=assets(a);changes.update({'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),871,873),'classes28.dex':pathlib.Path(dex).read_bytes()})
  for n in a.infolist():
   q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
if __name__=='__main__':build(*sys.argv[1:])
