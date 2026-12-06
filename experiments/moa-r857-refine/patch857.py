"""Patch exact R855, with higher-code recovery of the user-designated new R855 golden."""
from pathlib import Path
import re,sys,hashlib,zipfile
sys.path.insert(0,str(Path(__file__).parent.parent/'moa-r835-gallery-first'))
from patch835 import manifest
BASE='8e2b6672411e97d0309a174615f668c0cb2e5d8b08a9474f0d88344861bb5586'
DECK='Lcom/juhyeon/familyjourney/MoaR675PickerGalleryDeck;'
ACT='Lcom/juhyeon/familyjourney/MoaR675PickerGalleryDeck$GalleryActions;'
GLYPH='Lcom/juhyeon/familyjourney/MoaR675PickerGalleryDeck$GalleryFastSwipeGlyph;'
HELP='Lcom/juhyeon/familyjournea/ai/MoaRefine857;'
def once(s,a,b):
 assert s.count(a)==1,(a[:100],s.count(a));return s.replace(a,b)
def wrap(s,name,proto,body,locals=0):
 pattern=r'(?m)^(\.method [^\n]*?\s)'+re.escape(name+proto)+r'$'
 matches=list(re.finditer(pattern,s));assert len(matches)==1,(name,len(matches))
 prefix=matches[0].group(1);s=re.sub(pattern,lambda m:m.group(1)+name+'Original857'+proto,s,count=1)
 s+='\n'+prefix+name+proto+'\n    .locals '+str(locals)+'\n'+body+'\n.end method\n'
 return s
def edit27(root):
 p=root/'com/juhyeon/familyjournea/ai/MoaGalleryStudy769.smali';s=p.read_text()
 marker='    # R855: no automatic entry from inline calendar'
 # comments are discarded by DEX disassembly. Add only to the exact attach wrapper, never the original body.
 pat=r'(?ms)(^\.method private attach\(\)V\n.*?)(    return-void\n\.end method)'
 matches=list(re.finditer(pat,s));assert len(matches)==1
 block=matches[0].group(1);assert 'attachOriginal853()V' in block
 s=re.sub(pat,lambda m:m.group(1)+'    invoke-static {p0}, '+HELP+'->afterAttach(Ljava/lang/Object;)V\n\n'+m.group(2),s,count=1)
 p.write_text(s);print('R857_SHELF_ONLY_NATIVE_ATTACH_PASS')
def edit19(root):
 p=root/'com/juhyeon/familyjourney/MoaR675PickerGalleryDeck.smali';s=p.read_text()
 name='lambda$ensureGalleryBottomBar$20';proto='('+ACT+'Landroid/app/Activity;Landroid/widget/LinearLayout;'+GLYPH+'Landroid/view/View;)V'
 s=wrap(s,name,proto,f'''    iget-boolean v0, p0, {ACT}->fastSwipeEnabled:Z
    invoke-static {{p0, p1, p2, p3, p4}}, {DECK}->{name}Original857{proto}
    invoke-static {{p1, p0, v0}}, {HELP}->saveFast(Landroid/app/Activity;Ljava/lang/Object;Z)V
    return-void''',1)
 name='r439UpdateGalleryBar';proto='(Landroid/app/Activity;'+ACT+')V'
 s=wrap(s,name,proto,f'''    invoke-static {{p0, p1}}, {DECK}->{name}Original857{proto}
    invoke-static {{p0, p1}}, {HELP}->restoreFast(Landroid/app/Activity;Ljava/lang/Object;)V
    return-void''')
 p.write_text(s);print('R857_EXPLICIT_SWIPE_CHOICE_AND_REATTACH_HOOK_PASS')
def calendar(s):
 s=once(s,'let ui={','function r857ReadFast(){try{return localStorage.getItem("moa.r857.inline.fast")==="1"}catch(_){return false}}\nfunction r857SaveFast(v){try{localStorage.setItem("moa.r857.inline.fast",v?"1":"0")}catch(_){}}\nlet ui={')
 # Only known resets of this preference; no changes to the stage touch implementation.
 assert s.count('ui.fast=false;')==3;s=s.replace('ui.fast=false;','ui.fast=r857ReadFast();')
 s=once(s,'idx:0,fast:false,','idx:0,fast:r857ReadFast(),')
 s=once(s,"if(op==='fast'){ui.fast=!ui.fast;","if(op==='fast'){ui.fast=!ui.fast;r857SaveFast(ui.fast);")
 s=once(s,'let r531Advanced=false;','let r531Advanced=false,r857SavedViewerDay="";\nwindow.__moaR857SavedViewer=day=>{if(r531Advanced&&valid(day))r857SavedViewerDay=day;};')
 s=once(s,"window.__moaR539AdvancedSelection=function(index,id){","window.__moaR539AdvancedSelection=function(index,id){\n if(r857SavedViewerDay&&r857SavedViewerDay!==ui.date)return false;")
 s=once(s,'window.__moaR531AdvancedClosed=function(){','window.__moaR531AdvancedClosed=function(){\n r857SavedViewerDay="";')
 return s
def inline(s):
 js=r'''
let savedTarget857=null;
function gallerySavedTarget857(day,id,token){
 const k=day+'|'+id;
 if(!/^\d{4}-\d{2}-\d{2}\|v?\d{1,18}$/.test(k)||typeof token!=='string'||token.length>80)return false;
 if(!savedTarget857||savedTarget857.token!==token){
  const job={token,key:k,value:null};savedTarget857=job;
  void (async()=>{try{
   const scope=normalize783(await window.MoaStudyCurated783());
   if(!scope.has(k)){if(savedTarget857===job)job.value=false;return}
   let card=state.lessons[k];if(studyDB771){const stored=await readCard785(k);if(validLesson(stored))card=stored}
   if(savedTarget857!==job)return;
   if(validLesson(card)){state.lessons[k]=card;job.value=true}else job.value=false;
  }catch{if(savedTarget857===job)job.value=false}})();
 }
 return savedTarget857.key===k?savedTarget857.value:false;
}
function gallerySavedActive857(day,id){
 if(savedTarget857?.key!==day+'|'+id||savedTarget857.value!==true)return false;
 galleryDay813=day;galleryCurrent813='';galleryRead813=null;galleryReadAt813=0;return true;
}
'''
 s=once(s,'function galleryCard(day,id){',js+'\nfunction galleryCard(day,id){')
 # Keep the prior exact export anchor used by the existing IndexedDB integration tests.
 s=once(s,'window.MoaInline755={freeResult827,','window.MoaInline755={freeResult827,gallerySavedTarget857,gallerySavedActive857,')
 return s
def patch(base,out,d27=None,d19=None,recovery=False):
 assert hashlib.sha256(base.read_bytes()).hexdigest()==BASE
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),855,858 if recovery else 857,False)}
  if not recovery:
   changes['classes27.dex']=d27.read_bytes();changes['classes19.dex']=d19.read_bytes()
   for n,fn in [('assets/web/moa-r755-inline-ai.js',inline),('assets/web/moa-r697-vertical-calendar.js',calendar)]:changes[n]=fn(a.read(n).decode()).encode()
   assert b'moa-r853-study' not in changes['assets/web/moa-r697-vertical-calendar.js']
  for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
 print('R858_EXACT_R855_RECOVERY_PASS' if recovery else 'R857_EXACT_R855_OTHER_PAYLOAD_PASS',list(changes))
if __name__=='__main__':
 if sys.argv[1]=='smali27':edit27(Path(sys.argv[2]))
 elif sys.argv[1]=='smali19':edit19(Path(sys.argv[2]))
 else:patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,Path(sys.argv[5]) if len(sys.argv)>5 else None,sys.argv[1]=='recovery')
