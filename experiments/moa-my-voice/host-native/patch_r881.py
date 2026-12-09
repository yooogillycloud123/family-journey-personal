"""Exact R875, additive bilingual display; no migration or regeneration of stored cards."""
import pathlib,hashlib,zipfile,copy,sys
from patch_r871 import bump
base,out,dex=sys.argv[1:]
assert hashlib.sha256(pathlib.Path(base).read_bytes()).hexdigest()=="19a64bbbdebb02b8772f4084de92945c590b99296c6c9f520782eaeff91bbc86"
JS='assets/web/moa-r755-inline-ai.js'
def patch(s):
    begin=s.index("function languagePair773(")
    end=s.index("\nfunction renderSubjects(",begin)
    old=s[begin:end]
    assert "speechText(" in old and "listen(" in old and "ma775-alt" in old
    s=s[:begin]+"""// R877: render-time bilingual projection; immutable existing card text.
function pairedUnits877(en,ko){
 const segment=(t,lang)=>{
  if(!t||typeof t!=='string')return [];
  try{if(typeof Intl.Segmenter==='function')return [...new Intl.Segmenter(lang,{granularity:'sentence'}).segment(t)].map(x=>x.segment).filter(x=>x.trim())}catch{}
  return [t]
 };
 const a=segment(en,'en'),b=segment(ko,'ko');
 // A legacy card has no sentence alignment IDs: only offer conservative ordinal grouping;
 // never zip mismatched counts, truncate text, or invent translations.
 if(a.length===b.length&&a.length>1&&a.length<=30&&a.join('')===en&&b.join('')===ko)return {rows:a.map((x,i)=>[x,b[i]]),approx:true};
 return {rows:[[en,ko]],approx:false};
}
function languagePair773(v,parent,english,korean,initial='en-US'){
 const host=el('div','','ma775-pair ma877-pair'),primary=initial==='ko-KR'?korean:english,secondary=initial==='ko-KR'?english:korean,other=initial==='ko-KR'?'en-US':'ko-KR';parent.append(host);
 if(!safeText(primary,6000)||!safeText(secondary,6000)){
  host.append(el('small','이전 카드 번역 없음 · 기존 원문 보존'));
  if(safeText(primary,6000)){const p=speechText(host,'p',primary,initial);listen(v,host,'듣기',[p])}
  else if(safeText(secondary,6000)){const p=speechText(host,'p',secondary,other);listen(v,host,'듣기',[p])}return;
 }
 const pairs=pairedUnits877(english,korean),mainParts=[],altParts=[],alts=[],buttons=[];
 let opened=false;
 const all=button(initial==='ko-KR'?'EN 전체 보기':'한글 전체 보기',()=>setAll(!opened));all.className='ma775-translate';all.setAttribute('aria-expanded','false');host.append(all);
 function sync(){opened=alts.every(a=>!a.hidden);all.textContent=opened?'번역 전체 숨기기':initial==='ko-KR'?'EN 전체 보기':'한글 전체 보기';all.setAttribute('aria-expanded',String(opened))}
 function setOne(i,show){const a=alts[i];if(!show&&state.voice?.targets.some(t=>a.contains(t.node)))stopVoice();a.hidden=!show;buttons[i].textContent=show?'뜻 숨기기':initial==='ko-KR'?'EN 보기':'뜻 보기';buttons[i].setAttribute('aria-expanded',String(show))}
 function setAll(show){for(let i=0;i<alts.length;i++)setOne(i,show);sync()}
 if(pairs.approx)host.append(el('small','기존 카드 · 문장 순서 기준 연결 (정확한 대응은 원문 확인)'));
 for(const [en,ko] of pairs.rows){
  const row=el('div','','ma877-row'),alt=el('div','','ma775-alt ma877-translation');const i=alts.length;
  const p=speechText(row,'p',initial==='ko-KR'?ko:en,initial);mainParts.push(p);
  const toggle=button(initial==='ko-KR'?'EN 보기':'뜻 보기',()=>{setOne(i,alt.hidden);sync()});toggle.className='ma775-translate';toggle.setAttribute('aria-expanded','false');row.append(toggle);
  const q=speechText(alt,'p',initial==='ko-KR'?en:ko,other);altParts.push(q);alt.hidden=true;row.append(alt);alts.push(alt);buttons.push(toggle);host.append(row);
 }
 listen(v,host,'듣기',mainParts);
 // Keep native English/Korean TTS and word seek; expose translation audio only on reveal.
 const audio=el('div','','ma775-alt ma877-translation-audio');audio.hidden=true;host.append(audio);listen(v,audio,'번역 듣기',altParts);
 const priorSync=sync;sync=function(){priorSync();audio.hidden=alts.every(a=>a.hidden);if(audio.hidden&&state.voice?.targets.some(t=>alts.some(a=>a.contains(t.node))))stopVoice()};
 // Translation transport plays only currently revealed rows.
 const ag=v.groups[v.groups.length-1];if(ag)ag.parts=()=>altParts.filter((_,i)=>!alts[i].hidden);
}
"""+s[end:]
    # Allow a token tap to seek within the original multi-part transport.
    before="const group=(v.groups||[]).find(g=>{const a=g.parts();return a.length===1&&a[0]===x});if(group)begin(group,[x],{part:x,offset})"
    after="const group=(v.groups||[]).find(g=>g.parts().includes(x));if(group)begin(group,group.parts(),{part:x,offset})"
    assert before in s
    s=s.replace(before,after,1)
    # Styling stays inside existing panel styles, no global changes.
    key="const r775style=el('style');r775style.textContent="+chr(96)
    assert key in s
    s=s.replace(key,key+".ma755-panel .ma877-row{border-bottom:1px solid #dce6df;padding:7px 0}.ma755-panel .ma877-row>p{margin:2px 0;font-size:16px;line-height:1.65}.ma755-panel .ma877-row .ma877-translation{margin:2px 0 6px;padding:4px 8px}.ma755-panel .ma877-row .ma877-translation p{margin:2px 0;font-size:13px;color:#426452;line-height:1.55}",1)
    return s
with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w',allowZip64=False) as z:
    changes={'AndroidManifest.xml':bump(a.read('AndroidManifest.xml'),875,881),'classes28.dex':pathlib.Path(dex).read_bytes(),JS:patch(a.read(JS).decode()).encode()}
    for n in a.infolist():
        q=copy.copy(n);q.extra=b'';z.writestr(q,changes.get(n.filename,a.read(n.filename)))
