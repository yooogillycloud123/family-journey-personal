from pathlib import Path
import sys,re,struct,hashlib,zlib,zipfile
D=Path(__file__).resolve().parent
sys.path.insert(0,str(D.parent/'moa-r827-one-tap'))
from patch_free import manifest
G='Lcom/juhyeon/familyjournea/ai/MoaGalleryStudy769;'
H='Lcom/juhyeon/familyjournea/ai/MoaGalleryLife835;'
I='Lcom/juhyeon/familyjournea/ai/MoaInline755;'
def once(s,a,b):
 assert s.count(a)==1,(a[:100],s.count(a));return s.replace(a,b,1)
def method(s,pat,change):
 m=list(re.finditer(r'(?m)^\.method [^\n]*'+pat+r'\n[\s\S]*?^\.end method$',s));assert len(m)==1,(pat,len(m))
 return s[:m[0].start()]+change(m[0].group())+s[m[0].end():]
def edit_smali(root):
 a=root/'com/juhyeon/familyjournea/ai/MoaGalleryStudy769.smali';b=root/'com/juhyeon/familyjournea/ai/MoaInline755.smali'
 def load(m):
  pat=r'(?m)^    invoke-direct(?:/range)? \{p0(?: \.\. p0)?\}, '+re.escape(G)+r'->render\(\)V$'
  found=list(re.finditer(pat,m));assert len(found)==1,('gallery final render',len(found))
  return re.sub(pat,'    invoke-static/range {p0 .. p0}, '+H+'->loaded(Ljava/lang/Object;)V',m)
 def pair(m):
  return once(m,'    return-void','    invoke-static/range {p1 .. p4}, '+H+'->explain(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)V\n\n    return-void')
 s=a.read_text();s=method(s,r'lambda\$load\$3\$com-juhyeon-familyjournea-ai-MoaGalleryStudy769\([^\n]*',load);s=method(s,r'addPair\(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;\)V',pair);
 def videos(m):
  assert '    return-void' in m
  return m.replace('    return-void','    invoke-static/range {p0 .. p2}, '+H+'->video(Ljava/lang/Object;Landroid/widget/LinearLayout;Ljava/lang/String;)V\n\n    return-void')
 def clean(m):
  return m.replace('    return-void','    invoke-static/range {p0 .. p0}, '+H+'->cleanDialogue(Ljava/lang/Object;)V\n\n    return-void')
 s=method(s,r'pairText\(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;\)V',videos)
 s=method(s,r'dialogue\(\)V',clean);a.write_text(s)
 w=root/'com/juhyeon/familyjournea/ai/MoaStudyWeb769.smali'
 def open_focus(m):
  return m.split('\n',1)[0]+'\n    .locals 0\n\n    invoke-static/range {p0 .. p1}, '+H+'->openFocus(Landroid/app/Activity;Ljava/lang/String;)V\n\n    return-void\n.end method'
 w.write_text(method(w.read_text(),r'open\(Landroid/app/Activity;Ljava/lang/String;\)V',open_focus))
 def media(m):
  pat=r'(?m)^    \.(?:registers|locals) \d+$'
  r=re.search(pat,m);assert r
  return m[:r.end()]+'\n\n    invoke-static/range {p0 .. p2}, '+H+'->addCaptureContext(Ljava/lang/Object;Lorg/json/JSONArray;Ljava/lang/String;)V'+m[r.end():]
 def fast_place(m):
  r=re.search(r'(?m)^    \.(?:registers|locals) \d+
 print('R835_NATIVE_GALLERY_AND_SOL_HOOKS_PASS')
PROMPT=(" MOA teaches my life in natural spoken US English, not pixel narration or word lists. Every scene has a single meaningful learning thread: useful real-life intent, natural core sentence, short chunks, optional place/manner/time/reason expansion, then variations and recall. Use the actual scene and diary note. Self-interpret my Korean thought: say it first, then natural English and an easier option. Reuse the same chunk. Do not invent identities, speech, feelings, events, time, location or weather. Distinguish written reading from spoken story and hypothetical role-play. Dialogue: four short authentic questions/answers around the SAME scene. First a practical core expression; then change tense, question, negative or person; then useful contrasting chunk or a related practical request; then transfer to another plausible situation, or source-labelled actual capture date/time if available. Put an actionable concise Korean explanation of the specific construction in pattern, not a lecture; alternatives are natural complete bilingual examples, with changed facts marked hypothetical in pattern. Use common contractions and a useful stress/linking hint when relevant. Teach real chunks with high-frequency verbs get, have, be, do, make, take, go, put, find and phrasal verbs only where relevant. Teach actual visible object names, action, and position/direction relations in that scene; do not give generic color or grammar catalogs. Do not require every sentence to have every slot. If original metadata is supplied, integrate one date/weekday/month/year/time or known season expression with its source. Do not call a UTC/container or registration timestamp a verified local capture time. Unknown weather stays unknown. Quiz self-translation, recall and transfer, not terms. Preserve the exact JSON core keys and schema: natural distinct reading and short first-person story, full Korean equivalents, 3 to 5 words/chunks with useful scene examples, 2 or 3 quizzes, 4 dialogues. Preserve exactly six auxiliary subjects rooted in scene/activity/object/diary. GPS city/region is optional and only relevant when supported by landmark, travel, local food or environment. Never invent local history, population, exact dates or citations. Each subject: 2 short explanation sentences, 1 question, short answer and activity. Complete Korean and English equivalents. Return core only, no discovery arrays or new keys, no padding.")
def prompt(b):
 assert hashlib.sha256(b).hexdigest()=='dd39387177f62753e5196c49ffe6d481ff69ce14938abf78d3a7c3a4a6af3080'
 b=bytearray(b);count,off=struct.unpack_from('<II',b,56)
 def loc(i):
  p=struct.unpack_from('<I',b,off+i*4)[0]
  while b[p]&128:p+=1
  p+=1;return p,b.index(0,p)
 hits=[i for i in range(count) if bytes(b[slice(*loc(i))]).startswith(b' MOA primary goal is speaking about my own actual life')]
 assert len(hits)==1,hits
 i=hits[0];p,q=loc(i);new=PROMPT.encode('ascii');assert len(new)<=q-p,(len(new),q-p);new=new.ljust(q-p,b' ')
 assert bytes(b[slice(*loc(i-1))])<new<bytes(b[slice(*loc(i+1))])
 b[p:q]=new;b[12:32]=hashlib.sha1(b[32:]).digest();struct.pack_into('<I',b,8,zlib.adler32(b[12:])&0xffffffff);return b
def ui(s):
 s=once(s,"if(!validLesson(x)){life831(v,null);archive(v);return}","if(!validLesson(x)){archive(v);return}")
 s=once(s,"dialogueRender(v,x);life831(v,x);","dialogueRender(v,x);")
 s=once(s,"function realLink(text){const row=el('span','','ma769-actions');row.append(button('원어민 영상 · 전체 화면',()=>lifeVideo833(text)),lifeEmbedded833(text));return row}","function realLink(text){return button('원어민 영상',()=>{stopVoice();previewStop(state.view);if(!confirm('선택한 영어 표현만 모아 내부 YouGlish 웹 화면에서 검색합니다. 가족 사진·영상은 전송하지 않습니다. 계속할까요?'))return;command('openStudyExample',{phrase:text.trim()}).catch(e=>status('원어민 영상 열기 실패 · '+e.message))})}")
 s=once(s,"document.head.append(r775style);","document.head.append(r775style);const lifeStyle835=el('style');lifeStyle835.textContent='.ma755-panel .ma755-words{grid-template-columns:minmax(0,1fr)}.ma755-panel .ma775-nav{flex-wrap:wrap}.ma755-panel .ma775-nav button{flex:1 1 100px;white-space:normal;word-break:keep-all;overflow-wrap:normal}.ma755-panel .ma769-tools button{min-width:0;word-break:keep-all}';document.head.append(lifeStyle835);")
 return s
def patch(base,out,dex=None,recovery=False):
 expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else 'a57ebd9f69cff74cd6ac167acbcfc2369169b54f26698943e7280bb634b482ec'
 assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),827 if recovery else 833,836 if recovery else 835,False)}
  if not recovery:changes.update({'assets/web/moa-r755-inline-ai.js':ui(a.read('assets/web/moa-r755-inline-ai.js').decode()).encode(),'classes27.dex':dex.read_bytes()})
  for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
 print('R836_EXACT_R827_RECOVERY_PASS' if recovery else 'R835_GALLERY_FIRST_PATCH_SCOPE_PASS',list(changes))
if __name__=='__main__':
 if sys.argv[1]=='prompt':Path(sys.argv[3]).write_bytes(prompt(Path(sys.argv[2]).read_bytes()))
 elif sys.argv[1]=='smali':edit_smali(Path(sys.argv[2]))
 else:patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,sys.argv[1]=='recovery')
,m);assert r
  return m[:r.end()]+'\n\n    invoke-static/range {p2 .. p3}, '+H+'->optionalPlaceDeadline(J)J\n\n    move-result-wide p2'+m[r.end():]
 s=b.read_text();s=method(s,r'appendMedia\(Lorg/json/JSONArray;Ljava/lang/String;\)V',media);s=method(s,r'waitPlace781\(Ljava/util/concurrent/Future;J\)Ljava/lang/String;',fast_place);b.write_text(s)
 print('R835_NATIVE_GALLERY_AND_SOL_HOOKS_PASS')
PROMPT=(" MOA teaches my life in natural spoken US English, not pixel narration or word lists. Every scene has a single meaningful learning thread: useful real-life intent, natural core sentence, short chunks, optional place/manner/time/reason expansion, then variations and recall. Use the actual scene and diary note. Self-interpret my Korean thought: say it first, then natural English and an easier option. Reuse the same chunk. Do not invent identities, speech, feelings, events, time, location or weather. Distinguish written reading from spoken story and hypothetical role-play. Dialogue: four short authentic questions/answers around the SAME scene. First a practical core expression; then change tense, question, negative or person; then useful contrasting chunk or a related practical request; then transfer to another plausible situation, or source-labelled actual capture date/time if available. Put an actionable concise Korean explanation of the specific construction in pattern, not a lecture; alternatives are natural complete bilingual examples, with changed facts marked hypothetical in pattern. Use common contractions and a useful stress/linking hint when relevant. Teach real chunks with high-frequency verbs get, have, be, do, make, take, go, put, find and phrasal verbs only where relevant. Teach actual visible object names, action, and position/direction relations in that scene; do not give generic color or grammar catalogs. Do not require every sentence to have every slot. If original metadata is supplied, integrate one date/weekday/month/year/time or known season expression with its source. Do not call a UTC/container or registration timestamp a verified local capture time. Unknown weather stays unknown. Quiz self-translation, recall and transfer, not terms. Preserve the exact JSON core keys and schema: natural distinct reading and short first-person story, full Korean equivalents, 3 to 5 words/chunks with useful scene examples, 2 or 3 quizzes, 4 dialogues. Preserve exactly six auxiliary subjects rooted in scene/activity/object/diary. GPS city/region is optional and only relevant when supported by landmark, travel, local food or environment. Never invent local history, population, exact dates or citations. Each subject: 2 short explanation sentences, 1 question, short answer and activity. Complete Korean and English equivalents. Return core only, no discovery arrays or new keys, no padding.")
def prompt(b):
 assert hashlib.sha256(b).hexdigest()=='dd39387177f62753e5196c49ffe6d481ff69ce14938abf78d3a7c3a4a6af3080'
 b=bytearray(b);count,off=struct.unpack_from('<II',b,56)
 def loc(i):
  p=struct.unpack_from('<I',b,off+i*4)[0]
  while b[p]&128:p+=1
  p+=1;return p,b.index(0,p)
 hits=[i for i in range(count) if bytes(b[slice(*loc(i))]).startswith(b' MOA primary goal is speaking about my own actual life')]
 assert len(hits)==1,hits
 i=hits[0];p,q=loc(i);new=PROMPT.encode('ascii');assert len(new)<=q-p,(len(new),q-p);new=new.ljust(q-p,b' ')
 assert bytes(b[slice(*loc(i-1))])<new<bytes(b[slice(*loc(i+1))])
 b[p:q]=new;b[12:32]=hashlib.sha1(b[32:]).digest();struct.pack_into('<I',b,8,zlib.adler32(b[12:])&0xffffffff);return b
def ui(s):
 s=once(s,"if(!validLesson(x)){life831(v,null);archive(v);return}","if(!validLesson(x)){archive(v);return}")
 s=once(s,"dialogueRender(v,x);life831(v,x);","dialogueRender(v,x);")
 s=once(s,"function realLink(text){const row=el('span','','ma769-actions');row.append(button('원어민 영상 · 전체 화면',()=>lifeVideo833(text)),lifeEmbedded833(text));return row}","function realLink(text){return button('원어민 영상',()=>{stopVoice();previewStop(state.view);if(!confirm('선택한 영어 표현만 모아 내부 YouGlish 웹 화면에서 검색합니다. 가족 사진·영상은 전송하지 않습니다. 계속할까요?'))return;command('openStudyExample',{phrase:text.trim()}).catch(e=>status('원어민 영상 열기 실패 · '+e.message))})}")
 s=once(s,"document.head.append(r775style);","document.head.append(r775style);const lifeStyle835=el('style');lifeStyle835.textContent='.ma755-panel .ma755-words{grid-template-columns:minmax(0,1fr)}.ma755-panel .ma775-nav{flex-wrap:wrap}.ma755-panel .ma775-nav button{flex:1 1 100px;white-space:normal;word-break:keep-all;overflow-wrap:normal}.ma755-panel .ma769-tools button{min-width:0;word-break:keep-all}';document.head.append(lifeStyle835);")
 return s
def patch(base,out,dex=None,recovery=False):
 expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else 'a57ebd9f69cff74cd6ac167acbcfc2369169b54f26698943e7280bb634b482ec'
 assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
  changes={'AndroidManifest.xml':manifest(a.read('AndroidManifest.xml'),827 if recovery else 833,836 if recovery else 835,False)}
  if not recovery:changes.update({'assets/web/moa-r755-inline-ai.js':ui(a.read('assets/web/moa-r755-inline-ai.js').decode()).encode(),'classes27.dex':dex.read_bytes()})
  for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
 with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
  assert z.testzip() is None and a.namelist()==z.namelist()
  assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
 print('R836_EXACT_R827_RECOVERY_PASS' if recovery else 'R835_GALLERY_FIRST_PATCH_SCOPE_PASS',list(changes))
if __name__=='__main__':
 if sys.argv[1]=='prompt':Path(sys.argv[3]).write_bytes(prompt(Path(sys.argv[2]).read_bytes()))
 elif sys.argv[1]=='smali':edit_smali(Path(sys.argv[2]))
 else:patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,sys.argv[1]=='recovery')
