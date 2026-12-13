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
