import sys,pathlib
root=pathlib.Path(sys.argv[1])
p=root/'inline.js';s=p.read_text()
anchor='window.MoaInline755={freeResult827,'
assert s.count(anchor)==1
helper=r'''async function unified973(token){
 const send=(items,end=false,error=false)=>window.MoaVoiceNav871.diaryPage973(token,JSON.stringify(error?{error:true}:{items}),end);
 try{
  if(!storageReady771||!studyDB771||typeof window.MoaStudyCurated783!=='function')throw Error('not ready');
  const scope=normalize783(await window.MoaStudyCurated783()),rows=new Map();
  for(const [k,x] of Object.entries(state.lessons))if(scope.has(k)&&validLesson(x))rows.set(k,x);
  const stored=await new Promise((yes,no)=>{const t=studyDB771.transaction('cards','readonly'),r=t.objectStore('cards').openCursor(),a=[];r.onsuccess=()=>{const c=r.result;if(c){if(scope.has(c.key))a.push([c.key,c.value]);c.continue()}};t.oncomplete=()=>yes(a);t.onerror=t.onabort=()=>no(Error('read'))});
  for(const [k,x] of stored){if(validLesson(x))rows.set(k,x);else rows.delete(k)}
  const favorite=favoriteKeys853();let page=[],size=0;
  for(const [k,x] of rows){
   const dialogue=conversations(x),guides=[];
   for(const q of dialogue){const g=guide865(q.pattern,x,q);if(g)guides.push({kind:g.tag.slice(6,-1),source:g.source,explanation:g.explanation,...(g.tag==='[R865:ASK]'?{answer:q.answer,answerKo:q.answerKo}:{})})}
   const item={key:'diary:'+k,type:'일기',title:x.summary,date:k.split('|')[0],en:x.en,ko:x.ko,story:x.story,storyKo:x.storyKo||'',practice:dialogue.map(q=>q.question+'\n'+q.answer).join('\n')+'\n'+x.words.map(w=>w.en+'\n'+w.example).join('\n'),dialogue,lessons:details971(x),guides,favorite:favorite.has(k)};
   const n=JSON.stringify(item).length;if(page.length&&(size+n>200000||page.length>=15)){send(page);page=[];size=0;}page.push(item);size+=n;
  }send(page,true);
 }catch(e){send([],true,true)}
}
'''
s=s.replace(anchor,helper+'window.MoaInline755={unified973,freeResult827,')
p.write_text(s)
p=root/'index.html';s=p.read_text();a='<div class="moa871-actions"><button type="button" data-voice-section="review">'
assert s.count(a)==1
s=s.replace(a,'<button type="button" class="btn primary" data-voice-section="unified973">통합 영어 학습센터 · 일기 + 녹음 + 저장 표현</button><button type="button" class="btn" data-voice-section="quick973">빠른 녹음 아이콘 · 잠금화면 설정</button>'+a)
p.write_text(s)
print('R973_CENTER_NATIVE_WEB_ENTRY_PASS')
