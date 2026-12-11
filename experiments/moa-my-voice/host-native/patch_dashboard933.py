"""Patch exact R931 dashboard only. Share existing toggle style and real native switch."""
def once(s,a,b):
    assert s.count(a)==1,a
    return s.replace(a,b,1)
def dashboard(name,data):
    s=data.decode('utf-8')
    if name=='assets/web/index.html':
        s=once(s,'<button type="button" data-voice-section="settings" aria-label="자동 학습 설정"><span id="moa931-ai-toggle">—</span></button>', '<button type="button" id="moa933-toggle-gpt" aria-label="ChatGPT 자동 학습" aria-pressed="false"><span id="moa931-ai-toggle">—</span></button>')
    elif name=='assets/web/app.js':
        s=once(s,"$('#moa931-ai-toggle').textContent=typeof s.fullAuto931==='boolean'?(s.fullAuto931?'ON':'OFF'):'—';", """$('#moa931-ai-toggle').textContent=typeof s.fullAuto931==='boolean'?(s.fullAuto931?'ON':'OFF'):'—';
  $('#moa933-toggle-gpt').setAttribute('aria-pressed',String(s.fullAuto931===true));
  $('#moa933-toggle-gpt').disabled=typeof s.fullAuto931!=='boolean';""")
        anchor="$('#moa873-toggle-auto').addEventListener('click',()=>{try{window.MoaVoiceNav871.toggleAuto();}catch(e){voice871Open('auto');}});"
        s=once(s,anchor,anchor+"\n$('#moa933-toggle-gpt').addEventListener('click',()=>{try{window.MoaVoiceNav871.toggleGpt();}catch(e){voice871Open('settings');}});")
    elif name=='assets/web/moa-r871-voice.css':
        s=once(s,'#moa873-toggle-auto{','#moa873-toggle-auto,#moa933-toggle-gpt{')
        s=once(s,'#moa873-toggle-auto[aria-pressed=true]{','#moa873-toggle-auto[aria-pressed=true],#moa933-toggle-gpt[aria-pressed=true]{')
    else:raise ValueError(name)
    return s.encode('utf-8')
