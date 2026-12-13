import sys,pathlib
root=pathlib.Path(sys.argv[1])
p=root/'index.html';s=p.read_text()
a='<button type="button" class="btn primary" data-voice-section="unified973">통합 영어 학습센터 · 일기 + 녹음 + 저장 표현</button><button type="button" class="btn" data-voice-section="quick973">빠른 녹음 아이콘 · 잠금화면 설정</button>'
assert s.count(a)==1
s=s.replace(a,'<div class="moa871-actions"><button type="button" data-voice-section="kept975">★ 내 학습 보관함</button><button type="button" data-voice-section="unified973">전체 영어 학습자료</button></div>')
p.write_text(s)
p=root/'inline.js';s=p.read_text()
def once(a,b):
 global s
 assert s.count(a)==1,(a[:100],s.count(a))
 s=s.replace(a,b)
once('async function unified973(token){',r'''function setUnifiedFav975(k,keep){
 if(!/^\\d{4}-\\d{2}-\\d{2}\\|v?\\d{1,18}$/.test(k)||typeof keep!=='boolean')return false;
 const a=favoriteKeys853();if(keep)a.add(k);else a.delete(k);try{localStorage.setItem(FAV853,JSON.stringify([...a]));return favoriteKeys853().has(k)===keep}catch{return false}
}
function removeUnifiedWord975(encoded){try{const k=decodeURIComponent(encoded);if(!Object.hasOwn(vault,k))return false;const next={...vault};delete next[k];return saveVault(next)}catch{return false}}
async function unified973(token,overrides={}){'''.replace('\\\\','\\'))
once("const send=(items,end=false,error=false)=>window.MoaVoiceNav871.diaryPage973(token,JSON.stringify(error?{error:true}:{items}),end);","const send=(items,end=false,error=false,migrated=[])=>window.MoaVoiceNav871.diaryPage973(token,JSON.stringify(error?{error:true}:{items,migrated}),end);")
once('const favorite=favoriteKeys853();let page=[],size=0;','const migrated=[];for(const [k,v] of Object.entries(overrides||{}))if(rows.has(k)&&typeof v===\'boolean\'&&setUnifiedFav975(k,v))migrated.push(k);const favorite=favoriteKeys853();let page=[],size=0;')
once('}send(page,true);', '''}
  for(const [k,w] of Object.entries(vault)){if(!w||typeof w.en!=='string'||!w.en.trim())continue;const item={key:'diaryword:'+encodeURIComponent(k),type:'저장 표현',subtype:'일기 단어장',title:w.en,date:'',en:w.en,ko:w.ko||'',story:w.example||'',storyKo:w.exampleKo||'',lessons:[],guides:[],favorite:true};const n=JSON.stringify(item).length;if(page.length&&(size+n>200000||page.length>=15)){send(page);page=[];size=0;}page.push(item);size+=n;}
  send(page,true,false,migrated);''')
once('window.MoaInline755={unified973,','window.MoaInline755={setUnifiedFav975,removeUnifiedWord975,unified973,')
p.write_text(s)
print('R975_CURATED_SHELF_WEB_PATCH_PASS')
