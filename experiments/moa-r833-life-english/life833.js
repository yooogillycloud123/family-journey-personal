// R833: local-only, read-only concept inventory and evidence-labeled practice.
const lifeRule833=[
 ['prep.place.in','in · 위치/시간 후보',/\bin\b/i],['prep.place.on','on · 위치/시간 후보',/\bon\b/i],['prep.place.at','at · 지점/시간 후보',/\bat\b/i],['prep.motion.into','into · 안으로',/\binto\b/i],['prep.motion.across','across · 가로질러',/\bacross\b/i],['prep.motion.through','through · 통과',/\bthrough\b/i],['prep.motion.out','out of · 밖으로',/\bout of\b/i],['prep.place.next','next to · 옆',/\bnext to\b/i],['prep.place.under','under · 아래',/\bunder\b/i],['prep.time.before','before · 이전',/\bbefore\b/i],['prep.time.after','after · 이후',/\bafter\b/i],['verb.get','get',/\b(?:get|gets|getting|got|gotten)\b/i],['verb.take','take',/\b(?:take|takes|taking|took|taken)\b/i],['verb.make','make',/\b(?:make|makes|making|made)\b/i],['verb.have','have',/\b(?:have|has|had|having)\b/i],['verb.go','go',/\b(?:go|goes|going|went|gone)\b/i],['verb.put','put',/\b(?:put|puts|putting)\b/i],['verb.find','find',/\b(?:find|finds|finding|found)\b/i],['modal.can','can · 가능·요청',/\b(?:can|could)\b/i],['modal.would','would · 요청·가정',/\b(?:would|should)\b/i],['time.because','because · 이유',/\bbecause\b/i],['question.do','do · 질문',/\b(?:do|does|did) (?:you|he|she|they|we|I)\b/i],['tense.progressive','진행형 후보',/\b(?:am|is|are|was|were)\s+\w+ing\b/i],['tense.perfect','완료형 후보',/\b(?:have|has|had)\s+(?:been|done|gone|seen|eaten|finished|taken|made|gotten|left)\b/i],['speech.contraction','축약 표현',/\b(?:I|you|we|they|he|she|it)['’](?:m|re|ve|d|ll|s)\b|\b(?:gonna|wanna|gotta|can't|don't|didn't)\b/i]
];
function lifeSentences833(card){
 if(!validLesson(card))return [];
 const arr=[card.en,card.story,...conversations(card).flatMap(q=>[q.question,q.answer,...q.alternatives.map(a=>a.en)]),...card.words.flatMap(w=>[w.en,w.example])];
 return [...new Set(arr.flatMap(s=>String(s||'').split(/(?<=[.!?])\s+|\n+/)).map(s=>s.trim()).filter(Boolean))];
}
function lifeIndex833(scope,cards){
 const groups=new Map(lifeRule833.map(([id,label])=>[id,{id,label,items:[]}]));
 let complete=0;
 for(const [k,card] of Object.entries(cards)){
  if(!scope.has(k)||!validLesson(card))continue;
  complete++;
  const lines=lifeSentences833(card);
  for(const [id,,rx] of lifeRule833){const line=lines.find(s=>rx.test(s));if(line)groups.get(id).items.push({key:k,example:line.slice(0,240)});}
 }
 return {registered:scope.size,available:complete,groups:[...groups.values()].filter(g=>g.items.length).map(g=>({...g,items:g.items.sort((a,b)=>b.key.localeCompare(a.key))}))};
}
async function lifeInventory833(){
 if(!storageReady771||!studyDB771||typeof window.MoaStudyCurated783!=='function')throw Error('등록·학습 저장소 준비 중');
 const scope=normalize783(await window.MoaStudyCurated783()),cards={};
 // Legacy-only cards remain visible, but primary IndexedDB is authoritative.
 try{const old=JSON.parse(localStorage.getItem(K)||'{}');for(const k of scope.keys())if(validLesson(old[k]))cards[k]=old[k]}catch{}
 const rows=await new Promise((yes,no)=>{const t=studyDB771.transaction('cards','readonly'),r=t.objectStore('cards').openCursor(),a={};r.onsuccess=()=>{const c=r.result;if(c){if(typeof c.key==='string'&&scope.has(c.key))a[c.key]=c.value;c.continue()}};t.oncomplete=()=>yes(a);t.onerror=t.onabort=()=>no(Error('학습 저장소 읽기 실패'))});
 for(const [k,c] of Object.entries(rows)){if(validLesson(c))cards[k]=c;else delete cards[k]}
 return lifeIndex833(scope,cards);
}
function lifeMap833(map,body){
 let busy=false,revision=0;
 const info=el('small'),query=el('input'),results=el('div'),refresh=button('전체 등록 카드 다시 읽기',run);
 query.type='search';query.placeholder='개념 또는 영어 표현 검색';let index=null;
 body.replaceChildren(info,refresh,query,results);
 function draw(){
  results.replaceChildren();if(!index)return;
  const q=query.value.trim().toLowerCase();
  for(const g of index.groups){const hits=g.items.filter(a=>!q||g.label.toLowerCase().includes(q)||g.id.includes(q)||a.example.toLowerCase().includes(q));if(!hits.length)continue;
   const d=el('details'),list=el('div');let shown=0;const more=button('다음 25개 보기',append);
   d.append(el('summary',g.label+' · '+hits.length+' / '+g.items.length+'개'),list,more);
   function append(){for(const a of hits.slice(shown,shown+25)){list.append(el('p',a.key.split('|')[0]+' · '+a.example));}shown=Math.min(shown+25,hits.length);more.hidden=shown>=hits.length;}
   d.addEventListener('toggle',()=>{if(d.open&&!shown)append()});results.append(d);
  }
 }
 async function run(){if(busy)return;busy=true;refresh.disabled=true;const gen=++revision;info.textContent='등록된 전체 미디어와 학습카드를 읽는 중…';results.replaceChildren();try{const next=await lifeInventory833();if(gen!==revision||!map.isConnected)return;index=next;info.textContent='등록 '+index.registered+'개 · 읽을 수 있는 학습카드 '+index.available+'개 · 표현 후보 연결 '+index.groups.length+'종 (의미 자동 확정 아님)';draw()}catch(e){index=null;info.textContent='전체 개념 지도 확인 실패 · '+String(e.message||e)}finally{busy=false;refresh.disabled=false}}
 query.oninput=draw;map.addEventListener('toggle',()=>{if(map.open)void run()});
}
function lifeOrder833(rows,progress,now=Date.now()){
 return lifeShuffle831(rows).sort((a,b)=>{const rank=x=>{const p=progress[x.id];return !p?1:p.due<=now?0:2};return rank(a)-rank(b)||(progress[a.id]?.level||0)-(progress[b.id]?.level||0)});
}
function lifePhraseSearch833(rows,q){
 const norm=s=>String(s||'').normalize('NFKC').toLowerCase().replace(/[\s.,!?~…·。]/g,'');
 const needle=norm(q);if(!needle)return [];
 return rows.map(a=>{const k=norm(a.ko);return {a,score:k===needle?3:k.includes(needle)||needle.includes(k)&&k.length>=4?2:0}}).filter(x=>x.score).sort((a,b)=>b.score-a.score).slice(0,12).map(x=>x.a);
}
function lifeMetadata833(v,meta){
 const id=key(v);if(!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(id))return;
 const storage='moa.life.english.confirmed.metadata.v1',source=v.source?.()?.lifeMediaTime||null,stamp=Number(source?.epoch)||0;
 const block=el('details'),date=el('input'),clock=el('input'),zone=el('input'),weather=el('input'),msg=el('small'),read=el('p');
 date.type='date';clock.type='time';zone.placeholder='촬영 당시 시간대 (예: Asia/Seoul)';weather.placeholder='직접 확인한 당시 날씨 (선택)';zone.maxLength=80;weather.maxLength=120;
 function records(){try{const r=JSON.parse(localStorage.getItem(storage)||'{}');return r&&typeof r==='object'&&!Array.isArray(r)?r:{}}catch{return {}}}
 function draw(){const a=records()[id];if(!a||a.stamp!==stamp){read.textContent='사용자가 확인한 촬영 정보 없음';return}const day=lifeDate831(a.day);read.textContent=(day?.en||a.day)+(a.clock?' · '+a.clock:'')+(a.zone?' · '+a.zone:'')+(a.weather?' · '+a.weather:'')+' · 사용자 확인값 (EXIF 자동 검증 아님)';date.value=a.day;clock.value=a.clock;zone.value=a.zone;weather.value=a.weather}
 block.append(el('summary','촬영 정보 직접 확인·보완'),el('small','원본 EXIF를 확인한 경우만 입력하세요. 원래 사진·영상이나 기존 카드는 수정하지 않습니다.'),date,clock,zone,weather,button('확인한 정보 저장',()=>{if(!lifeDate831(date.value)){msg.textContent='정확한 날짜를 입력해 주세요.';return}if(zone.value.trim()){try{new Intl.DateTimeFormat('en-US',{timeZone:zone.value.trim()}).format()}catch{msg.textContent='올바른 IANA 시간대를 입력해 주세요.';return}}if(!confirm('직접 확인한 촬영 정보만 별도로 저장할까요?'))return;try{const a=records();a[id]={stamp,day:date.value,clock:clock.value,zone:zone.value.trim(),weather:weather.value.trim()};localStorage.setItem(storage,JSON.stringify(a));msg.textContent='기기에 저장됨';draw()}catch{msg.textContent='저장 실패'}}),button('확인값 삭제',()=>{if(!confirm('직접 확인한 학습용 정보만 삭제할까요?'))return;try{const a=records();delete a[id];localStorage.setItem(storage,JSON.stringify(a));date.value=clock.value=zone.value=weather.value='';draw()}catch{msg.textContent='삭제 실패'}}),msg,read);
 draw();meta.append(block)
}
function lifeVideo833(phrase){
 const value=String(phrase||'').trim();if(!value||value.length>200)return;
 stopVoice();previewStop(state.view);
 if(!confirm('선택한 영어 표현을 YouGlish 공식 웹사이트에서 검색할까요? 전체 브라우저 화면을 사용하며 광고는 사이트에서 표시할 수 있습니다.'))return;
 const url='https://youglish.com/pronounce/'+encodeURIComponent(value)+'/english/us';
 try{if(typeof openExternal==='function'){openExternal(url);return}const h=window.webkit?.messageHandlers?.openUrl;if(h?.postMessage){h.postMessage({url});return}window.open(url,'_blank','noopener,noreferrer')}catch{status('외부 브라우저 열기 실패')}
}
