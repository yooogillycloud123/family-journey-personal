import pathlib,re,sys
ai=pathlib.Path(sys.argv[1])/'com/juhyeon/familyjournea/ai'
bridge='Lcom/juhyeon/familyjournea/myvoice/VoiceUnified969;'
def edit(file, selector, fn, count=1):
 p=ai/file
 n=0
 def transform(m):
  nonlocal n
  t=m.group()
  if not selector(t.splitlines()[0]):return t
  n+=1
  return fn(t)
 out=re.sub(r'(?ms)^\.method [^\n]+\n.*?^\.end method',transform,p.read_text())
 assert n==count,(file,n,count)
 p.write_text(out)
def entry(t,code):
 m=re.search(r'(?m)^    \.(?:locals|registers) \d+[ \t]*$',t)
 assert m
 return t[:m.end()]+'\n'+code+'\n'+t[m.end():]
def guard(name,args,regs):
 return f'    invoke-static {{{regs}}}, {bridge}->{name}({args})Z\n    move-result v0\n    if-eqz v0, :moa969_legacy\n    return-void\n    :moa969_legacy\n'
edit('MoaSpeech761.smali',lambda h:h.endswith(' play()V'),lambda t:entry(t,guard('nativePlay','Ljava/lang/Object;','p0')))
def cancel(t):
 m=re.search(r'(?m)^    iput [^\n]+Lcom/juhyeon/familyjournea/ai/MoaSpeech761;->epoch:I$',t)
 assert m,t[:200]
 return t[:m.end()]+f'\n    invoke-static {{p0}}, {bridge}->nativeCancel(Ljava/lang/Object;)V\n'+t[m.end():]
edit('MoaSpeech761.smali',lambda h:h.endswith(' stopInternal()V') or any('lambda$'+x in h for x in ['pause$5','restart$7','seek$4']),cancel,4)
edit('MoaVoice845.smali',lambda h:h.endswith(' configure(Landroid/app/Activity;)V'),lambda t:entry(t,guard('configure','Landroid/app/Activity;','p0')))
edit('MoaToolbar855.smali',lambda h:' guidePopup(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/String;Landroid/view/View;Landroid/widget/ScrollView;)V' in h,lambda t:entry(t,guard('diaryGuide','Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/String;Landroid/view/View;Landroid/widget/ScrollView;','p0, p1, p2, p3, p4')))
edit('MoaGalleryLife835.smali',lambda h:h.endswith(' grammar(Landroid/widget/LinearLayout;Landroid/app/Activity;Ljava/lang/String;)V'),lambda t:t.replace('    return-void',f'    invoke-static/range {{p0 .. p2}}, {bridge}->legacy(Landroid/widget/LinearLayout;Landroid/app/Activity;Ljava/lang/String;)V\n    return-void'))
print('R969_DIARY_NATIVE_HOOKS_PASS')

# Additive AI lesson contract in both pinned native prompt strings; do not touch other strings.
contract=" Add a top-level lessons array (1-8 items; preserve all existing core fields). Each item has exactly title, source, meaning, usage, example, translation, question, answer, answerKo, all nonempty strings. Source must be an exact contiguous English excerpt from en, story, dialogue question or answer, or words en/example. Meaning and usage are Korean: explain contextual meaning, source-order chunks, main finite verb and expected complement, clause/question frame and nuance as relevant. Example and answer are new natural American English practice, translation/question/answerKo are Korean; separate hypothetical practice from observations. Include useful structures beyond fixed rules. Keep all four existing tagged dialogue.pattern guides unchanged in structure and limits. Never fabricate facts."
hits=[]
for path in ai.rglob('*.smali'):
 s=path.read_text()
 before=s
 for needle in ['Follow the additional integrated lesson instructions.','Exact existing JSON keys; translations complete; no extra requests.']:
  if needle in s:
   hits.append((str(path.relative_to(ai)),needle,s.count(needle)))
   s=s.replace(needle,('Follow the additional integrated lesson instructions.' if needle.startswith('Follow') else 'Retain existing JSON keys and add only the specified lessons field; translations complete.')+contract)
 if s!=before:path.write_text(s)
assert {x[1] for x in hits}=={'Follow the additional integrated lesson instructions.','Exact existing JSON keys; translations complete; no extra requests.'},hits
assert sum(x[2] for x in hits)<=12,hits
print('R971_NATIVE_PROMPT_ADDITIVE_LESSONS',hits)
