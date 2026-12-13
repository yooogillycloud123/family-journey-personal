"""Exact R955 dashboard anchors only."""
def once(s,a,b):
    assert s.count(a)==1,a
    return s.replace(a,b,1)
def dashboard(name,data):
    s=data.decode('utf-8')
    if name=='assets/web/index.html':
        anchor='<div class="moa871-actions">'
        s=once(s,anchor,'''<div class="moa871-stats" style="grid-template-columns:repeat(3,minmax(0,1fr));margin-top:4px" aria-label="영어 학습 처리 중 녹음 건수">
        <div><b id="moa957-wait">—</b><small>AI 대기</small></div>
        <div><b id="moa957-active">—</b><small>AI 생성·저장 중</small></div>
        <div><b id="moa957-check">—</b><small>확인 필요</small></div>
        </div><p class="caption" id="moa957-detail" style="margin:0 0 8px">녹음별 처리 상태 확인 중</p>
        '''+anchor)
    elif name=='assets/web/app.js':
        anchor="$('#moa931-pipeline').textContent=typeof s.latestPipeline931==='string'?s.latestPipeline931:'최근 녹음 상태 확인 중';"
        s=once(s,anchor,anchor+"""
  const p957=s.pipelineCounts957;
  for(const [id,k] of [['moa957-wait','waiting'],['moa957-active','active'],['moa957-check','attention']]){
    $('#'+id).textContent=p957&&Number.isInteger(p957[k])?String(p957[k]):'—';
  }
  $('#moa957-detail').textContent=p957&&Number.isInteger(p957.done)?'영어 저장 완료 녹음 '+p957.done+'건'+(p957.detail?' · 상세 표현·문법 보완 '+p957.detail+'건':''):'녹음별 처리 상태 확인 중';
""")
    else:raise ValueError(name)
    return s.encode('utf-8')
