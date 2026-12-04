"""R837: preserve original method frames; invoke optional hooks only in fresh wrappers."""
from pathlib import Path
import sys,re,zipfile,hashlib
import patch835 as old
G,H,I=old.G,old.H,old.I
W='Lcom/juhyeon/familyjournea/ai/MoaStudyWeb769;'

def wrap(s, sig, owner, regs, hook, *, static=False, returns='V', mode='after'):
    pattern=r'(?m)^\.method ([^\n]*?)'+re.escape(sig)+r'\n[\s\S]*?^\.end method$'
    ms=list(re.finditer(pattern,s)); assert len(ms)==1,(sig,len(ms))
    m=ms[0]; flags=m.group(1); assert ('static ' in flags)==static,(sig,flags)
    assert static or 'private ' in flags,(sig,flags)
    name,tail=sig.split('(',1); renamed=name+'Original837('+tail
    original=m.group().replace(name+'(',name+'Original837(',1)
    op='invoke-static/range' if static else 'invoke-direct/range'
    invoke=f'    {op} {{p0 .. p{regs-1}}}, {owner}->{renamed}\n'
    result='    move-result-object v0\n    return-object v0\n' if returns=='L' else '    return-void\n'
    # Original parameters are untouched by the original method's register allocation.
    # Never inject a call into an original return path, where a parameter may be reused.
    if mode=='after':
        assert returns=='V'
        body=invoke+'    :try_start\n'+hook+'\n    :try_end\n    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :optional_failed\n    return-void\n    :optional_failed\n    move-exception v0\n    return-void\n'
    elif mode=='replace':
        body='    :try_start\n'+hook+'\n    :try_end\n    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :optional_failed\n    return-void\n    :optional_failed\n    move-exception v0\n'+invoke+result
    else:
        body='    :try_start\n'+hook+'\n    :try_end\n    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :optional_failed\n    goto :original\n    :optional_failed\n    move-exception v0\n    :original\n'+invoke+result
    wrapper='.method '+flags+sig+'\n    .locals 1\n\n'+body+'.end method'
    return s[:m.start()]+original+'\n\n'+wrapper+s[m.end():]

def hook(regs,method): return f'    invoke-static/range {{{regs}}}, {H}->{method}'

def edit(root):
    a=root/'com/juhyeon/familyjournea/ai/MoaGalleryStudy769.smali'
    s=a.read_text()
    # The only replaced call already used a verified instance register for render().
    def load(m):
        pat=r'(?m)^    invoke-direct(?:/range)? \{p0(?: \.\. p0)?\}, '+re.escape(G)+r'->render\(\)V$'
        assert len(list(re.finditer(pat,m)))==1
        return re.sub(pat,'    invoke-direct/range {p0 .. p0}, '+G+'->renderLife837()V',m)
    s=old.method(s,r'lambda\$load\$3\$com-juhyeon-familyjournea-ai-MoaGalleryStudy769\([^\n]*',load)
    s+='\n.method private renderLife837()V\n    .locals 1\n    invoke-direct/range {p0 .. p0}, '+G+'->render()V\n    :try_start\n'+hook('p0 .. p0','afterRender(Ljava/lang/Object;)V')+'\n    :try_end\n    .catch Ljava/lang/Throwable; {:try_start .. :try_end} :optional_failed\n    return-void\n    :optional_failed\n    move-exception v0\n    return-void\n.end method\n'
    s=wrap(s,'addPair(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)V',G,5,hook('p1 .. p4','explain(Landroid/widget/LinearLayout;Lorg/json/JSONObject;Ljava/lang/String;Ljava/lang/String;)V'))
    s=wrap(s,'pairText(Landroid/widget/LinearLayout;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V',G,5,hook('p0 .. p2','video(Ljava/lang/Object;Landroid/widget/LinearLayout;Ljava/lang/String;)V'))
    s=wrap(s,'dialogue()V',G,1,hook('p0 .. p0','cleanDialogue(Ljava/lang/Object;)V'))
    s=wrap(s,'attach()V',G,1,hook('p0 .. p0','retainEntry(Ljava/lang/Object;)V'))
    a.write_text(s)
    b=root/'com/juhyeon/familyjournea/ai/MoaInline755.smali'
    s=b.read_text()
    s=wrap(s,'appendMedia(Lorg/json/JSONArray;Ljava/lang/String;)V',I,3,hook('p0 .. p2','addCaptureContext(Ljava/lang/Object;Lorg/json/JSONArray;Ljava/lang/String;)V'),mode='before')
    # Keep the proven original location wait; speed changes are separated from recovery.
    b.write_text(s)
    w=root/'com/juhyeon/familyjournea/ai/MoaStudyWeb769.smali'
    s=w.read_text()
    s=wrap(s,'open(Landroid/app/Activity;Ljava/lang/String;)V',W,2,hook('p0 .. p1','openFocus(Landroid/app/Activity;Ljava/lang/String;)V'),static=True,mode='replace')
    w.write_text(s)
    print('R837_ORIGINAL_METHOD_FRAMES_AND_OPTIONAL_HOOKS_PASS')

def patch(base,out,dex=None,recovery=False):
    expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else 'a57ebd9f69cff74cd6ac167acbcfc2369169b54f26698943e7280bb634b482ec'
    assert hashlib.sha256(base.read_bytes()).hexdigest()==expected
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(out,'w') as z:
        changes={'AndroidManifest.xml':old.manifest(a.read('AndroidManifest.xml'),827 if recovery else 833,840 if recovery else 839,False)}
        if not recovery:changes.update({'assets/web/moa-r755-inline-ai.js':old.ui(a.read('assets/web/moa-r755-inline-ai.js').decode()).encode(),'classes27.dex':dex.read_bytes()})
        for n in a.infolist():z.writestr(n,changes.get(n.filename,a.read(n.filename)))
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as z:
        assert z.testzip() is None and a.namelist()==z.namelist()
        assert {n for n in a.namelist() if a.read(n)!=z.read(n)}==set(changes)
    print('R840_EXACT_R827_RECOVERY_PASS' if recovery else 'R839_PATCH_SCOPE_PASS',list(changes))

if __name__=='__main__':
    if sys.argv[1]=='prompt':Path(sys.argv[3]).write_bytes(old.prompt(Path(sys.argv[2]).read_bytes()))
    elif sys.argv[1]=='smali':edit(Path(sys.argv[2]))
    else:patch(Path(sys.argv[2]),Path(sys.argv[3]),Path(sys.argv[4]) if len(sys.argv)>4 else None,sys.argv[1]=='recovery')
