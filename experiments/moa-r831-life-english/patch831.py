from pathlib import Path
import sys, json, zipfile, hashlib
D=Path(__file__).resolve().parent
sys.path.insert(0,str(D.parent/'moa-r827-one-tap'))
from patch_free import manifest
from native831 import patch_native
def parse(name,fields):
    rows=[];cat=None
    for line in (D/name).read_text().splitlines():
        if not line.strip():continue
        if line.startswith('# '):cat=line[2:];continue
        parts=line.split('|');assert cat and len(parts)==len(fields)+1 and all(parts),(name,line)
        rows.append(dict(id=parts[0],category=cat,**dict(zip(fields,parts[1:]))))
    assert len({r['id'] for r in rows})==len(rows), 'DUPLICATE_STABLE_ID'
    return rows
def exact(s,a,b):
    assert s.count(a)==1,(a,s.count(a))
    return s.replace(a,b,1)
def patch(base,out,recovery=False):
    data=base.read_bytes();expected='4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884' if recovery else '005e428b9ab91259cc356d5bc95b45e4972a7d697a66d52e7906d2b12b5edb92'
    assert hashlib.sha256(data).hexdigest()==expected
    with zipfile.ZipFile(base) as z,zipfile.ZipFile(out,'w') as w:
        changes={'AndroidManifest.xml':manifest(z.read('AndroidManifest.xml'),827 if recovery else 829,832 if recovery else 831,False)}
        if not recovery:
            key='assets/web/moa-r755-inline-ai.js';s=z.read(key).decode()
            words=parse('catalog.tsv',['en','ko','example','translation'])
            patterns=parse('patterns.tsv',['ko','en','note','alternatives','altKo'])
            assert len(words)==367 and len(patterns)==86
            extra=(D/'life831.js').read_text().replace('__LIFE_DATA_831__',json.dumps(dict(words=words,patterns=patterns),ensure_ascii=False,separators=(',',':')))
            s=exact(s,'function render(){',extra+'\nfunction render(){')
            s=exact(s,'if(!validLesson(x)){archive(v);return}', 'if(!validLesson(x)){life831(v,null);archive(v);return}')
            s=exact(s,'dialogueRender(v,x);\nconst h=section','dialogueRender(v,x);life831(v,x);\nconst h=section')
            changes[key]=s.encode()
            changes['classes27.dex']=patch_native(z.read('classes27.dex'))
            cal='assets/web/moa-r697-vertical-calendar.js'
            cs=z.read(cal).decode()
            cs=exact(cs,"id:m?String(m.id):'',remote:!!m?.remote,index:ui.idx,total:ui.media.length,note:area.value,openOriginal:","id:m?String(m.id):'',remote:!!m?.remote,index:ui.idx,total:ui.media.length,note:area.value,lifeMediaTime:m?{epoch:Number(m.t),approx:!!m.approx,remote:!!m.remote}:null,openOriginal:")
            changes[cal]=cs.encode()
        for i in z.infolist():w.writestr(i,changes.get(i.filename,z.read(i.filename)))
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(out) as b:
        assert b.testzip() is None and a.namelist()==b.namelist()
        assert {k for k in a.namelist() if a.read(k)!=b.read(k)}==set(changes)
    print('R832_EXACT_R827_RECOVERY_PASS' if recovery else 'R831_EXACT_PATCH_SCOPE_PASS',list(changes))
if __name__=='__main__':patch(Path(sys.argv[2]),Path(sys.argv[3]),sys.argv[1]=='recovery')
