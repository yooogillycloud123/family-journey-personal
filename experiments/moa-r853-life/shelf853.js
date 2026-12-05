// Local-only favorite sidecar and repeated language analysis. No card writes.
// Injected into the existing inline-ai closure; do not change the R791 contract.
const FAV853='moa.life.favorites.v853';
function favoriteKeys853(){try{const a=JSON.parse(localStorage.getItem(FAV853)||'[]');return new Set(Array.isArray(a)?a.filter(k=>typeof k==='string'&&/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(k)):[])}catch{return new Set()}}
function galleryFavorite853(day,id,action='read'){
 const k=day+'|'+id,a=favoriteKeys853();if(!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(k))return {ok:false};
 if(action==='toggle'){
  if(a.has(k))a.delete(k);else if(validLesson(state.lessons[k]))a.add(k);else return {ok:false,saved:false};
  try{localStorage.setItem(FAV853,JSON.stringify([...a]))}catch{return {ok:false,saved:favoriteKeys853().has(k)}}
 }
 return {ok:true,saved:a.has(k),total:a.size};
}
function learnNote853(value){return String(value||'').split(/\r?\n/).map(s=>s.trim()).filter(s=>s&&!/^[\u1100-\u11ff\u3130-\u318f\s\p{P}\p{S}]+$/u.test(s)&&! /^[\s\p{P}\p{S}]+$/u.test(s)).join('\n')}
function patternRows853(t){
 const p=[
 ['I want to',/\bI want to\b/gi],['I need to',/\bI need to\b/gi],['I have to',/\bI have to\b/gi],["I'm going to",/\bI(?:'m| am) going to\b/gi],
 ['Do you want to',/\bdo you want to\b/gi],['Can you',/\bcan you\b/gi],['Could you',/\bcould you\b/gi],["Let's",/\blet's\b/gi],['Look at',/\blook at\b/gi],
 ['There is / are',/\bthere(?:'s| is| are| was| were)\b/gi],['Right in front of',/\bright in front of\b/gi],['Next to',/\bnext to\b/gi],
 ['On my way',/\bon (?:my|our|your|his|her|their) way\b/gi],['A little later',/\ba little later\b/gi],['Pick up',/\bpick(?:s|ed|ing)? up\b/gi],
 ['Put away',/\bput(?:s|ting)? away\b/gi],['Take a look',/\btak(?:e|es|ing) a look\b/gi],['Because',/\bbecause\b/gi],['When',/\bwhen\b/gi],
 ['If',/\bif\b/gi],['Before / after',/\b(?:before|after)\b/gi],['Have been',/\b(?:have|has) been\b/gi],['Have you ever',/\bhave you ever\b/gi],
 ['I think',/\bI think\b/gi],['I wonder',/\bI wonder\b/gi],['It looks like',/\bit looks like\b/gi],['Be about to',/\b(?:am|is|are|was|were) about to\b/gi],
 ['Would you like',/\bwould you like\b/gi],['Why don’t we',/\bwhy don['’]t we\b/gi],['As soon as',/\bas soon as\b/gi],['In order to',/\bin order to\b/gi]
 ];
 return p.map(([label,re])=>({label,n:(t.match(re)||[]).length})).filter(r=>r.n);
}
function ownRecord853(story){const s=String(story||'');const m=/^\s*\[My record\]\s*([\s\S]*?)(?=\n\s*\[(?:This scene|Everyday practice)\]|$)/i.exec(s);return m?m[1].trim():''}
function cardText853(x){return [x.story,x.en,...conversations(x).flatMap(q=>[q.question,q.answer,...(q.alternatives||[]).map(a=>a.en)])].filter(Boolean).join('\n').replace(/’/g,"'")}
function collectShelf853(rows,mode,favorites,limit=100){
 const words=new Map(),patterns=new Map(),sentences=new Map(),items=[],daySentences=new Set();let cardCount=0,recordCount=0;
 function bump(map,k,label,n,key,ko=''){
  if(!k||!n)return;let r=map.get(k);if(!r){r={label,ko,n:0,cards:0,last:'',key};map.set(k,r)}r.n+=n;if(r.last!==key){r.cards++;r.last=key}
 }
 for(const [key,x] of rows){
  if(!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(key)||!validLesson(x)||(mode==='favorites'&&!favorites.has(key)))continue;
  const own=ownRecord853(x.story);if(mode==='my-record'&&!own)continue;
  cardCount++;if(own)recordCount++;
  let text=(mode==='my-record'?own.replace(/’/g,"'"):cardText853(x)).replace(/^\s*\[(?:My record|This scene|Everyday practice)\]\s*$/gmi,'').replace(/^\s*(?:Day record|Media record):\s*/gmi,'');
  if(mode==='my-record'){
   // A day-level diary can appear on several cards. Count identical normalized
   // sentences once per day rather than pretending each copy is a new utterance.
   text=text.split(/(?<=[.!?])\s+|\n+/).filter(v=>{const n=v.trim().toLowerCase().replace(/[.!?]+$/,'').replace(/\s+/g,' ');if(!n)return false;const d=key.split('|')[0]+'|'+n;if(daySentences.has(d))return false;daySentences.add(d);return true}).join('\n');
  }
  const vocab=new Map(x.words.map(w=>[String(w.en||'').trim().toLowerCase().replace(/’/g,"'").replace(/\s+/g,' '),w]));
  const tokens=text.toLowerCase().match(/[a-z]+(?:'[a-z]+)?/g)||[];
  const byWord=new Map();for(const token of tokens)byWord.set(token,(byWord.get(token)||0)+1);
  for(const [token,n] of byWord)bump(words,token,token,n,key,vocab.get(token)?.ko||'');
  if(mode!=='my-record'){
   const joined=' '+tokens.join(' ')+' ';
   for(const [k,w] of vocab){if(!/^[a-z]+(?:'[a-z]+)?(?: [a-z]+(?:'[a-z]+)?)+$/.test(k))continue;let n=0,at=0;while((at=joined.indexOf(' '+k+' ',at))>=0){n++;at+=k.length+1}if(n)bump(words,k,w.en,n,key,w.ko)}
  }
  for(const p of patternRows853(text))bump(patterns,p.label,p.label,p.n,key);
  for(const s of text.split(/(?<=[.!?])\s+|\n+/).map(s=>s.trim()).filter(s=>s.length>=5&&s.length<=300&&!/^\[.+\]$/.test(s))){const k=s.toLowerCase().replace(/[.!?]+$/,'').replace(/\s+/g,' ');bump(sentences,k,s,1,key)}
  if(items.length<limit){const [day,id]=key.split('|');items.push({key,day,id,saved:favorites.has(key),summary:String(x.summary||'').slice(0,220),story:String(x.story||'').slice(0,6000),storyKo:String(x.storyKo||'').slice(0,6000),words:x.words.map(w=>({en:w.en,ko:w.ko,example:w.example,exampleKo:w.exampleKo||''}))})}
 }
 const top=m=>[...m.values()].sort((a,b)=>b.cards-a.cards||b.n-a.n||a.label.localeCompare(b.label)).slice(0,100).map(({label,ko,n,cards,key})=>({label,ko,n,cards,key}));
 return {mode,cardCount,recordCount,favoriteCount:favorites.size,items,words:top(words),patterns:top(patterns),sentences:top(sentences)};
}
async function galleryShelf853(mode='favorites'){
 if(!['favorites','all','my-record'].includes(mode))mode='favorites';
 const scope=normalize783(await window.MoaStudyCurated783());const rows=new Map();
 for(const [k,x] of Object.entries(state.lessons))if(scope.has(k)&&validLesson(x))rows.set(k,x);
 if(studyDB771){const stored=await new Promise((yes,no)=>{const tx=studyDB771.transaction('cards','readonly'),r=tx.objectStore('cards').openCursor(),a=[];r.onsuccess=()=>{const c=r.result;if(c){if(scope.has(c.key)&&validLesson(c.value))a.push([c.key,c.value]);c.continue()}};tx.oncomplete=()=>yes(a);tx.onerror=()=>no(tx.error);tx.onabort=()=>no(tx.error||Error('read aborted'))});for(const [k,x] of stored)rows.set(k,x)}
 return collectShelf853([...rows.entries()].sort((a,b)=>b[0].localeCompare(a[0])),mode,favoriteKeys853());
}
function shelfUI853(){
 if(document.getElementById('moa-shelf853'))return;
 const d=el('dialog');d.id='moa-shelf853';d.style.cssText='box-sizing:border-box;width:min(96vw,680px);max-height:88vh;border:1px solid #cad9ce;border-radius:14px;padding:14px;overflow:auto;color:#203c30;background:white';
 const head=el('div','','ma755-row'),title=el('strong','나의 학습 모음'),close=button('닫기',()=>d.close());head.append(title,close);
 const sel=el('select');for(const [k,t] of [['favorites','즐겨찾기'],['all','모든 학습 카드'],['my-record','내 기록 번역만']]){const o=el('option',t);o.value=k;sel.append(o)}
 const kind=el('select');for(const [k,t] of [['items','카드'],['words','단어 빈도'],['patterns','패턴 빈도'],['sentences','문장 빈도']]){const o=el('option',t);o.value=k;kind.append(o)}
 const search=el('input');search.type='search';search.placeholder='영어·한글 검색';const body=el('div');d.append(head,sel,kind,search,body);document.body.append(d);let data=null,seq=0;
 function draw(){
  body.replaceChildren();if(!data)return;const q=search.value.toLowerCase().trim(),mode=kind.value;
  body.append(el('p',data.cardCount+'개 카드 · 내 기록 번역 분리 확인 '+data.recordCount+'개'));
  if(mode==='items'){
   for(const item of data.items.filter(x=>!q||(x.summary+' '+x.story+' '+x.storyKo).toLowerCase().includes(q))){
    const detail=el('details');detail.append(el('summary',item.day+' · '+item.summary),el('p',item.story),el('p',item.storyKo));
    const save=button(item.saved?'★ 즐겨찾기 해제':'☆ 즐겨찾기',()=>{const r=galleryFavorite853(item.day,item.id,'toggle');if(r.ok)void reload();else save.textContent='저장 실패'});detail.append(save);
    for(const w of item.words)detail.append(el('p',w.en+' · '+w.ko+'\n'+w.example));
    body.append(detail);
   }
  }else{
   body.append(el('small','카드 수 우선 정렬 · AI 학습 문장의 실제 등장 횟수 · 전체 영어 사용 빈도가 아님'));
   for(const r of data[mode].filter(x=>!q||(x.label+' '+x.ko).toLowerCase().includes(q))){
    const row=el('div','','ma755-word');row.append(el('strong',r.label+(r.ko?' · '+r.ko:'')),el('p',r.cards+'개 카드 · '+r.n+'회'));body.append(row);
   }
  }
  if((mode==='items'?!data.items.some(x=>!q||(x.summary+' '+x.story+' '+x.storyKo).toLowerCase().includes(q)):!data[mode].some(x=>!q||(x.label+' '+x.ko).toLowerCase().includes(q))))body.append(el('p','표시할 항목이 없습니다.'));
 }
 async function reload(){const token=++seq;body.textContent='학습 모음 불러오는 중';try{const a=await galleryShelf853(sel.value);if(token===seq&&d.isConnected){data=a;draw()}}catch{if(token===seq)body.textContent='학습 저장소를 읽지 못했습니다.'}}
 sel.onchange=reload;kind.onchange=draw;search.oninput=draw;d.addEventListener('close',()=>{seq++;d.remove()},{once:true});d.showModal();void reload();
}

let studyOpen853=null;
function requestStudyOpen853(day,id){if(!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(day+'|'+id))return false;studyOpen853={key:day+'|'+id,at:Date.now()};return true}
function takeStudyOpen853(day,id){const x=studyOpen853;if(!x)return false;if(Date.now()-x.at>15000){studyOpen853=null;return false}if(x.key!==day+'|'+id)return false;studyOpen853=null;return true}
let nativeShelf853=null;
function galleryShelfNative853(mode,token){
 if(typeof token!=='string'||token.length>80)return {error:true};
 if(!nativeShelf853||nativeShelf853.token!==token){
  const job={token,result:null};nativeShelf853=job;
  void galleryShelf853(mode).then(data=>{if(nativeShelf853!==job)return;job.result={...data,items:data.items.map(({key,day,id,summary,saved})=>({key,day,id,summary,saved}))}}).catch(()=>{job.result={error:true}});
 }
 return nativeShelf853.result;
}
