// MOA R831 original offline life English. Existing card data, generator, and speech transport untouched.
// Catalog is generated at build from original reviewed TSV files; no third-party list copied.
const lifeData831=__LIFE_DATA_831__;
const lifeProgressKey831='moa.life.english.progress.v1';
const lifeMonths831=['January','February','March','April','May','June','July','August','September','October','November','December'];
const lifeDays831=['Sunday','Monday','Tuesday','Wednesday','Thursday','Friday','Saturday'];
const lifeSmall831=['zero','one','two','three','four','five','six','seven','eight','nine','ten','eleven','twelve','thirteen','fourteen','fifteen','sixteen','seventeen','eighteen','nineteen'];
const lifeTens831=['','','twenty','thirty','forty','fifty','sixty','seventy','eighty','ninety'];
function lifeNum831(n){if(n<20)return lifeSmall831[n];if(n<100)return lifeTens831[Math.floor(n/10)]+(n%10?'-'+lifeSmall831[n%10]:'');if(n<1000)return lifeSmall831[Math.floor(n/100)]+' hundred'+(n%100?' '+lifeNum831(n%100):'');if(n<1000000)return lifeNum831(Math.floor(n/1000))+' thousand'+(n%1000?' '+lifeNum831(n%1000):'');return String(n)}
function lifeOrd831(n){const special={1:'first',2:'second',3:'third',4:'fourth',5:'fifth',8:'eighth',9:'ninth',12:'twelfth',20:'twentieth',30:'thirtieth'};return special[n]|| (n>20&&n<30?'twenty-'+lifeOrd831(n-20):n===31?'thirty-first':lifeNum831(n)+'th')}
function lifeYear831(y){return y>=2000&&y<=2009?'two thousand'+(y%100?' '+lifeNum831(y%100):''):y>=2010&&y<=2099?'twenty '+lifeNum831(y%100):y>=1900&&y<2000?'nineteen '+(y%100===0?'hundred':y%100<10?'oh '+lifeNum831(y%100):lifeNum831(y%100)):lifeNum831(y)}
function lifeDate831(day){if(!/^\d{4}-\d{2}-\d{2}$/.test(day))return null;const d=new Date(day+'T12:00:00Z');if(!Number.isFinite(d.getTime())||d.toISOString().slice(0,10)!==day)return null;return {en:lifeDays831[d.getUTCDay()]+', '+lifeMonths831[d.getUTCMonth()]+' '+lifeOrd831(d.getUTCDate())+', '+lifeYear831(d.getUTCFullYear()),ko:day+' · '+['일','월','화','수','목','금','토'][d.getUTCDay()]+'요일'}}
function lifeBasics831(){const rows=[];const add=(key,en,ko,example,translation)=>rows.push({id:'basic:'+key,category:'숫자·시간·달력',en,ko,example,translation});
 for(const [i,m]of lifeMonths831.entries())add('month'+i,m,(i+1)+'월','See you in '+m+'.',(i+1)+'월에 봐.');
 for(const [i,d]of lifeDays831.entries())add('day'+i,d,['일','월','화','수','목','금','토'][i]+'요일','See you on '+d+'.',['일','월','화','수','목','금','토'][i]+'요일에 봐.');
 for(const n of [...Array(21).keys(),25,30,40,50,60,70,80,90,100,125,500,1000,1500,10000,100000])add('num'+n,lifeNum831(n),String(n),'The number is '+lifeNum831(n)+'.','숫자는 '+n+'이야.');
 for(const n of [1,2,3,4,5,6,7,8,9,10,11,12,20,21,22,23,30,31])add('ord'+n,lifeOrd831(n),n+'번째',"It's the "+lifeOrd831(n)+'.',n+'번째야.');
 for(const [k,en,ko,ex,tr]of [
 ['clock705','seven oh five','7:05',"It's seven oh five.",'7시 5분이야.'],['clock730','seven thirty','7:30',"It's half past seven.",'7시 반이야.'],['clock745','seven forty-five','7:45',"It's a quarter to eight.",'8시 15분 전이야.'],['noon','noon','정오',"Let's meet at noon.",'정오에 만나자.'],['midnight','midnight','자정',"I got home around midnight.",'자정쯤 집에 왔어.'],['pm','ten thirty p.m.','오후 10시 30분',"It's ten thirty at night.",'밤 열 시 반이야.'],['year2026','twenty twenty-six','2026년',"It's twenty twenty-six.",'2026년이야.'],['date','December third','12월 3일',"See you on December third.",'12월 3일에 봐.'],['decimal','three point five','3.5',"It's three point five.",'3.5야.'],['fraction','one half','1/2',"Give me half, please.",'반만 주세요.'],['percent','twenty-five percent','25%',"It's twenty-five percent off.",'25% 할인 중이야.'],['money','three dollars and fifty cents','$3.50',"That'll be three dollars and fifty cents.",'3달러 50센트입니다.'],['won','ten thousand won','10,000원',"It's ten thousand won.",'만 원이야.'],['temp','five degrees Celsius','섭씨 5도',"It's five degrees Celsius outside.",'밖이 섭씨 5도야.'],['length','two meters','2미터',"It's about two meters long.",'길이가 약 2미터야.'],['mass','three kilograms','3킬로그램',"It weighs three kilograms.",'무게가 3킬로그램이야.'],['phone','five five five, oh one two three','555-0123 (예시 번호)',"The number is five five five, oh one two three.",'번호는 555-0123이야.'],['room','room two oh five','205호',"We're in room two oh five.",'우리는 205호에 있어.']
 ])add(k,en,ko,ex,tr);return rows}
const lifeRows831=lifeData831.words.concat(lifeBasics831());
function lifeReadProgress831(){try{const x=JSON.parse(localStorage.getItem(lifeProgressKey831)||'{}');return x&&typeof x==='object'&&!Array.isArray(x)?x:{}}catch{return {}}}
function lifeRemember831(id,known){const p=lifeReadProgress831(),old=p[id]||{},level=known?Math.min(5,(Number.isInteger(old.level)?old.level:0)+1):0;p[id]={level,due:Date.now()+(known?[1,3,7,14,30][level-1]:0)*86400000,attempts:(Number.isInteger(old.attempts)?old.attempts:0)+1};try{localStorage.setItem(lifeProgressKey831,JSON.stringify(p));return true}catch{return false}}
function lifeContext831(x){if(!validLesson(x))return [];return conversations(x).filter(dialogueOK).map((q,i)=>({id:'context:'+i,category:'내 사진·영상 회화',en:q.answer,ko:q.answerKo,question:q.question,questionKo:q.questionKo,note:q.pattern,alternatives:q.alternatives.map(a=>a.en+' — '+a.ko).join(' / '),context:true}));}
// Fixed offline questions are practice, not AI conversation or observed speech.
const lifePractice831=[
 ['home','What do you usually do when you get home?','집에 오면 보통 뭐 해?','I change my clothes and get dinner ready.','옷을 갈아입고 저녁 준비를 해.','Try saying why, when, or with whom. / 이유·시간·함께하는 사람을 바꿔 말해 보세요.'],
 ['work','What are you working on today?','오늘 무슨 일을 하고 있어?','I’m working on a few applications.','신청서 몇 건을 처리하고 있어.','Change the action and add a reason. / 행동과 이유를 바꿔 보세요.'],
 ['family','What do you want to do this weekend?','이번 주말에 뭐 하고 싶어?','I’d like to spend some time with my family.','가족과 시간을 보내고 싶어.','Give a different answer and ask a follow-up question. / 다른 답과 이어지는 질문을 만들어 보세요.'],
 ['shop','What do you need to pick up?','뭐 사 와야 해?','I need to pick up some milk on my way home.','집에 오는 길에 우유를 좀 사야 해.','Change the item and the place. / 물건과 장소를 바꿔 보세요.'],
 ['travel','What would you do if it started raining?','비가 내리기 시작하면 어떻게 할래?','I’d look for somewhere to stay dry.','비를 피할 곳을 찾아볼 거야.','Make your own conditional answer. / 자기 상황에 맞게 조건문을 만들어 보세요.'],
 ['past','What did you do earlier today?','오늘 아까 뭐 했어?','I ran a few errands.','볼일 몇 가지를 봤어.','Use something you really did, then add a detail. / 실제 했던 일과 세부 내용을 말해 보세요.'],
 ['request','Could you tell me how to get there?','거기 어떻게 가는지 알려줄래?','Go straight and turn left at the next intersection.','직진한 다음 다음 교차로에서 좌회전하세요.','Give directions to an imaginary place. / 가상의 장소까지 길을 설명해 보세요.'],
 ['opinion','Why do you like doing that?','왜 그거 하는 걸 좋아해?','It helps me relax after work.','퇴근 후 긴장을 푸는 데 도움이 돼.','Use your own reason, not this sample. / 예문이 아닌 자신의 이유로 말해 보세요.']
].map(([id,question,questionKo,en,ko,note])=>({id:'practice:'+id,category:'즉석 말하기 · 가상 역할극',question,questionKo,en,ko,note}));
function lifeShuffle831(rows){const a=rows.slice();for(let i=a.length-1;i>0;i--){const j=Math.floor(Math.random()*(i+1));[a[i],a[j]]=[a[j],a[i]]}return a}
function life831(v,x){
 const sec=section(v,'생활 영어 · 필수 어휘와 말하기',false);sec.id='moa-life831';
 const desc=el('small','사진 없이도 가능 · 실생활 표현 먼저, 문법은 필요할 때 · 예문은 가상 연습');sec.append(desc);
 const ctx=lifeContext831(x),date=lifeDate831(v.day),tabs=[['words','생활 어휘'],['patterns','회화·문법'],['review','복습'],['context','내 일상'],['practice','즉석 말하기']];
 let practiceOrder=lifeShuffle831(lifePractice831);let mode='words',category='',index=0,revealed=false,immersion=false,search='',items=[],shown=null,typed='',typedId='';
 const nav=el('div','','ma769-actions'),pick=el('select'),find=el('input'),head=el('small'),host=el('div','','ma769-card'),tools=el('div','','ma769-actions'),notice=el('small');find.type='search';find.placeholder='영어·한국어 검색';find.setAttribute('aria-label','생활 영어 검색');pick.setAttribute('aria-label','생활 영어 주제');notice.setAttribute('aria-live','polite');
 const immerse=button('영어 먼저: OFF',()=>{immersion=!immersion;immerse.textContent='영어 먼저: '+(immersion?'ON':'OFF');revealed=false;draw()});
 const buttons=tabs.map(([id,label])=>{const b=button(label,()=>{mode=id;if(id==='practice')practiceOrder=lifeShuffle831(lifePractice831);category='';index=0;search='';find.value='';revealed=false;draw()});b.setAttribute('aria-pressed','false');nav.append(b);return [id,b]});
 const prev=button('이전',()=>{if(index>0){index--;revealed=false;draw()}}),next=button('다음',()=>{if(index+1<items.length){index++;revealed=false;draw()}});
 const show=button('정답·표현 보기',()=>{typed=host.querySelector('textarea')?.value||'';revealed=!revealed;draw()}),again=button('다시 연습',()=>remember(false)),known=button('혼자 말했어요',()=>remember(true));
 tools.append(prev,next,show,again,known);sec.append(nav,immerse,pick,find,head,host,tools,notice);
 function remember(ok){if(!shown||shown.context)return;if(!revealed){notice.textContent='먼저 말하고 정답을 확인하세요.';return}if(!lifeRemember831(shown.id,ok)){notice.textContent='복습 기록 저장 실패';return}notice.textContent=ok?'스스로 기억한 것으로 기록했어요.':'다시 복습할 항목으로 기록했어요.';if(mode!=='review')index=Math.min(index+1,items.length-1);revealed=false;draw()}
 function draw(){
  if(!sec.isConnected)return;
  stopVoice();v.groups=v.groups.filter(g=>!host.contains(g.wrap));host.replaceChildren();
  const progress=lifeReadProgress831();const all=lifeRows831.concat(lifeData831.patterns,lifePractice831),base=mode==='words'?lifeRows831:mode==='patterns'?lifeData831.patterns:mode==='review'?all.filter(a=>progress[a.id]&&progress[a.id].due<=Date.now()):mode==='practice'?practiceOrder:[...ctx];
  if(mode==='context'&&date)base.push({id:'date',category:'기록 날짜',en:date.en,ko:date.ko,question:'What day was this?',questionKo:'이 기록의 날짜는?',note:'달력에 등록한 날짜 · 촬영시각이나 날씨를 추정하지 않음',context:true});
  if(mode==='context'&&!ctx.length&&!date){host.append(el('p','저장된 학습자료가 없어요. 생활 어휘와 회화·문법은 바로 학습할 수 있어요.'))}
  const cats=[...new Set(base.map(a=>a.category))];pick.replaceChildren();for(const k of ['전체',...cats]){const o=el('option',k);o.value=k==='전체'?'':k;pick.append(o)}if(!cats.includes(category))category='';pick.value=category;
  for(const [id,b]of buttons)b.setAttribute('aria-pressed',String(mode===id));
  items=base.filter(a=>(!category||a.category===category)&&(!search||[a.en,a.ko,a.example,a.translation,a.question,a.note].filter(Boolean).join(' ').toLowerCase().includes(search.toLowerCase())));
  index=Math.max(0,Math.min(index,items.length-1));shown=items[index]||null;head.textContent=(items.length?index+1:0)+' / '+items.length+' · 전체 기초 '+all.length+'개 · 연습 기록 '+Object.keys(progress).length+'개';
  prev.disabled=index<=0;next.disabled=index+1>=items.length;show.disabled=!shown;again.disabled=known.disabled=!shown||!!shown.context||!revealed;show.textContent=revealed?'다시 가리기':'정답·표현 보기';
  if(!shown){host.append(el('p','해당하는 학습 항목이 없습니다.'));return}
  const a=shown;if(a.category==='즉석 말하기 · 가상 역할극')host.append(el('small','먼저 나의 실제 답을 말하세요. 정답은 비교용 가상 예시이며 AI 평가가 아닙니다.'));if(typedId!==a.id){typed='';typedId=a.id}host.append(el('small',a.category));
  if(a.question){const q=speechText(host,'h3',a.question,'en-US');listen(v,host,'질문 듣기',[q]);if(!immersion)host.append(el('p',a.questionKo||''))}
  else if(immersion){const prompt=speechText(host,'h3',a.en,'en-US');listen(v,host,'영어 듣기',[prompt]);host.append(el('small','뜻을 떠올리고 이 표현으로 직접 말해 보세요.'))}
  else{host.append(el('h3',a.ko),el('small','먼저 영어로 말한 뒤 정답을 확인하세요.'))}
  const input=el('textarea');input.rows=2;input.placeholder='직접 말하거나 영어로 입력 (선택)';input.setAttribute('aria-label','나의 영어 답변');input.value=typed;input.oninput=()=>{typed=input.value};host.append(input);const mic=localAnswerControls(v,host,input);host.append(mic.b,mic.msg);
  if(revealed){
   const en=speechText(host,'h3',a.en,'en-US');host.append(el('p',a.ko));listen(v,host,'표현 듣기',[en]);if(!a.context&&a.category!=='즉석 말하기 · 가상 역할극')host.append(realLink(a.en));
   if(a.example){const ex=speechText(host,'p',a.example,'en-US');host.append(el('small',a.translation));listen(v,host,'회화 예문 듣기',[ex]);host.append(realLink(a.example))}
   if(a.note||a.alternatives){const detail=el('details');detail.append(el('summary','왜? · 문법과 다른 표현'));if(a.note)detail.append(el('p',a.note));if(a.alternatives)detail.append(el('p',a.alternatives));if(a.altKo)detail.append(el('p',a.altKo));host.append(detail)}
   host.append(el('small','뜻이 통하는 자연스러운 다른 답변도 가능해요. 정답 확인 후 내 말로 한 번 더 말해 보세요.'));
  }voiceUI()
 }
 pick.onchange=()=>{category=pick.value;index=0;revealed=false;draw()};find.oninput=()=>{search=find.value.trim();index=0;revealed=false;draw()};
 sec.addEventListener('toggle',()=>{if(sec.open)draw();else if(state.voice?.targets.some(t=>sec.contains(t.node)))stopVoice()});
}
