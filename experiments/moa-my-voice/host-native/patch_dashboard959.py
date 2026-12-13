"""Convert exact R957 dashboard statistic blocks into accessible native drill-down actions."""
def once(s,a,b):
    assert s.count(a)==1,a
    return s.replace(a,b,1)
def dashboard(name,data):
    s=data.decode('utf-8')
    if name=='assets/web/index.html':
        for id,bucket,label in [('moa871-count','pending','분석 대기'),('moa873-today','today','오늘의 표현'),('moa873-due','due','복습 대기'),('moa957-wait','waiting','AI 대기'),('moa957-active','active','AI 생성·저장 중'),('moa957-check','attention','확인 필요')]:
            old=f'<div><b id="{id}">—</b><small>{label}</small></div>'
            new=f'<button type="button" class="moa959-metric" data-voice-section="metric:{bucket}"><b id="{id}">—</b><small>{label}</small></button>'
            s=once(s,old,new)
        s=once(s,'<p class="caption" id="moa957-detail" style="margin:0 0 8px">녹음별 처리 상태 확인 중</p>','<button type="button" class="moa959-summary" data-voice-section="metric:done" id="moa957-detail">녹음별 처리 상태 확인 중</button><button type="button" class="moa959-summary" data-voice-section="metric:detail" id="moa959-detail" hidden></button>')
    elif name=='assets/web/app.js':
        old="$('#moa957-detail').textContent=p957&&Number.isInteger(p957.done)?'영어 저장 완료 녹음 '+p957.done+'건'+(p957.detail?' · 상세 표현·문법 보완 '+p957.detail+'건':''):'녹음별 처리 상태 확인 중';"
        s=once(s,old,"""$('#moa957-detail').textContent=p957&&Number.isInteger(p957.done)?'영어 저장 완료 녹음 '+p957.done+'건':'녹음별 처리 상태 확인 중';
  const detail959=$('#moa959-detail');detail959.hidden=!(p957&&p957.detail>0);detail959.textContent=p957&&p957.detail>0?'상세 표현·문법 보완 '+p957.detail+'건':'';""")
    elif name=='assets/web/moa-r871-voice.css':
        s+="""
/* R959 voice statistics: preserve the R957 grid and give all tiles a real hit target. */
.moa871-stats>.moa959-metric{font:inherit;color:inherit;min-width:0;min-height:68px;padding:12px 4px;text-align:center;border:1px solid var(--border,#ddd);background:var(--layer,#fff);border-radius:16px;cursor:pointer}
.moa871-stats>.moa959-metric:active,.moa959-summary:active{background:#e8eee8}
.moa871-stats>.moa959-metric:focus-visible,.moa959-summary:focus-visible{outline:2px solid #245645;outline-offset:2px}
.moa959-summary{display:block;width:100%;font:inherit;font-size:12px;text-align:left;color:inherit;opacity:.78;background:transparent;border:0;padding:5px 0 8px;cursor:pointer}
.moa959-summary[hidden]{display:none}
"""
    else:raise ValueError(name)
    return s.encode('utf-8')
