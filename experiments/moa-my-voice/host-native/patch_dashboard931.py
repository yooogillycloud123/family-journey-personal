"""Patch the exact R929 recording dashboard only, no personal transcript in WebView."""
def replace_once(text,old,new):
    assert text.count(old)==1, old
    return text.replace(old,new,1)
def dashboard(name,data):
    s=data.decode('utf-8')
    if name=='assets/web/index.html':
        s=replace_once(s,'<b>충전 중 자동 분석</b>','<b>기기 내 자동 전사</b>')
        s=replace_once(s,'<p class="caption">업무·통화 제외. 음성은 기기 내부에서 처리합니다. AI 자동 생성은 추가 과금 검증 전 보류합니다.</p>', '''<div class="moa873-auto"><div><b>ChatGPT 자동 학습</b><small id="moa931-ai-ready">연결 상태 확인 중</small></div><button type="button" data-voice-section="settings" aria-label="자동 학습 설정"><span id="moa931-ai-toggle">—</span></button></div>
 <div class="moa871-rec-card" style="background:#f4f6f4;color:#253e34;margin-top:12px" role="status">
  <b>최근 녹음 처리 상태</b><p id="moa931-pipeline" style="white-space:pre-wrap;overflow-wrap:anywhere">확인 중</p>
  <button type="button" class="btn" data-voice-section="record">최근 녹음 한국어 전사 보기</button>
 </div>
 <p class="caption">업무·통화 제외. 녹음 음성은 기기에 보관합니다. 동의 및 연결이 확인된 경우만 한국어 텍스트로 학습자료를 생성합니다.</p>''')
    elif name=='assets/web/app.js':
        s=replace_once(s,"$('#moa873-detail').textContent='분석 완료 '+num('complete')+' · 검토 가능 '+num('review')+' · 저장 표현 '+num('saved');", """$('#moa873-detail').textContent='한국어 전사 완료 '+num('complete')+' · 영어 저장 표현 '+num('saved');
  $('#moa931-ai-toggle').textContent=typeof s.fullAuto931==='boolean'?(s.fullAuto931?'ON':'OFF'):'—';
  $('#moa931-ai-ready').textContent=s.fullAuto931?(s.aiReady931?'연결 시험 확인 · 자동 요청 가능':'계정·사용량 설정·연결 시험 확인 필요'):'전체 발화 자동 학습 설정 필요';
  $('#moa931-pipeline').textContent=typeof s.latestPipeline931==='string'?s.latestPipeline931:'최근 녹음 상태 확인 중';""")
    else:raise ValueError(name)
    return s.encode('utf-8')
