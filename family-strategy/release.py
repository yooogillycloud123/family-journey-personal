import json,hashlib,pathlib,subprocess,os,tempfile,re,time,urllib.request
def run(*args,cwd=None): return subprocess.check_output(args,cwd=cwd,text=True,stderr=subprocess.STDOUT)
def sha(b): return hashlib.sha256(b).hexdigest()
def get(p): return json.loads(p.read_text())
root=pathlib.Path('family-strategy'); plan=get(root/'release-plan.json')
repo=os.environ['GITHUB_REPOSITORY']; token=os.environ['GH_TOKEN']
remote=f'https://x-access-token:{token}@github.com/{repo}.git'
channel='family-strategy-channel'
base=f'https://raw.githubusercontent.com/{repo}/{channel}/'
def fetch(url):
    with urllib.request.urlopen(url,timeout=25) as r:return r.read()
def assertbytes(p,b): assert p.read_bytes()==b,str(p)
def git(*args,cwd=None):return run('git',*args,cwd=cwd)
with tempfile.TemporaryDirectory() as tmp:
    d=pathlib.Path(tmp);stage=d/'stage'; ch=d/'channel'
    source=plan['sourceSha']; assert re.fullmatch('[0-9a-f]{40}',source)
    git('clone','--depth','1','--single-branch','--branch',f'family-strategy-build-{source}',remote,str(stage))
    bm=get(stage/'build.json');assert bm['sourceSha']==source
    u=(stage/'aligned.apk').read_bytes();assert sha(u)==bm['sha256'] and len(u)==bm['bytes']
    git('fetch','origin',source)
    html=subprocess.check_output(['git','show',source+':family-strategy/index.html'])
    policy=subprocess.check_output(['git','show',source+':family-strategy/rules.json'])
    av=int(re.search(rb'const APP_VERSION=(\d+),',html).group(1)); assert b'const PERSONAL=false' in html
    rules=json.loads(policy); assert rules['schema']==1 and rules['version']>=1
    signedref=plan['signedSha'];assert re.fullmatch('[0-9a-f]{40}',signedref)
    git('fetch','origin',signedref)
    apk=subprocess.check_output(['git','show',signedref+':Family_Strategy.apk'])
    assert len(apk)==plan['bytes'] and sha(apk)==plan['sha256']
    p=d/'Family_Strategy.apk';p.write_bytes(apk)
    bt=sorted(pathlib.Path(os.environ['ANDROID_HOME'],'build-tools').iterdir(),key=lambda p:tuple(int(x) if x.isdigit() else 0 for x in p.name.split('.')))[-1]
    verified=run(str(bt/'apksigner'),'verify','--verbose','--print-certs',str(p));print(verified)
    assert 'Verified using v2 scheme (APK Signature Scheme v2): true' in verified
    assert plan['signer'].lower() in verified.lower()
    badging=run(str(bt/'aapt'),'dump','badging',str(p)); print(badging.splitlines()[0])
    assert f"name='com.familystrategy.plan' versionCode='{plan['nativeVersion']}'" in badging
    import zipfile
    with zipfile.ZipFile(p) as z: assert z.testzip() is None and z.read('assets/index.html')==html
    with zipfile.ZipFile(stage/'aligned.apk') as z1,zipfile.ZipFile(p) as z2:
        assert set(z1.namelist())==set(z2.namelist())
        for n in z1.namelist():assert z1.read(n)==z2.read(n),n
    check=subprocess.run(['git','ls-remote','--exit-code',remote,'refs/heads/'+channel],capture_output=True,text=True)
    assert check.returncode in (0,2),'cannot determine channel'
    exists=check.returncode==0
    if exists: git('clone','--depth','1','--single-branch','--branch',channel,remote,str(ch))
    else:
        ch.mkdir();git('init','-b',channel,cwd=ch)
    nv=int(plan['nativeVersion']); name=f'releases/Family_Strategy_R{nv}.apk'
    expected=plan.get('expectedPreviousNative',0)
    if exists:
        old=get(ch/'native.json');assert old['signer']==plan['signer']
        if old['versionCode']==nv: assert old['sha256']==sha(apk),'same native version collision'
        else: assert old['versionCode']==expected and nv>old['versionCode'],'stale native release plan'
        oldapp=get(ch/'version.json')
        assert av>=oldapp['versionCode']
        if av==oldapp['versionCode']:assert oldapp['sha256']==sha(html),'same app version collision'
        oldrules=get(ch/'rules.json');assert rules['version']>=oldrules['version']
        if rules['version']==oldrules['version']:assert oldrules==rules,'same rules version collision'
    else:assert expected==0
    (ch/'releases').mkdir(exist_ok=True)
    (ch/name).write_bytes(apk)
    (ch/'app.html').write_bytes(html);(ch/'rules.json').write_bytes(policy)
    (ch/'version.json').write_text(json.dumps(dict(versionCode=av,bytes=len(html),sha256=sha(html),published=True),ensure_ascii=False))
    (ch/'native.json').write_text(json.dumps(dict(versionCode=nv,bytes=len(apk),sha256=sha(apk),apkFile=name,packageName='com.familystrategy.plan',signer=plan['signer'],published=True,sourceSha=source),ensure_ascii=False))
    print('SIGNED_ARTIFACT_AND_MONOTONIC_PREFLIGHT_PASS',sha(apk),len(apk))
    if not plan.get('publish'):raise SystemExit(0)
    git('config','user.name','family-strategy-ci',cwd=ch);git('config','user.email','actions@users.noreply.github.com',cwd=ch)
    git('add','.',cwd=ch)
    if subprocess.run(['git','diff','--cached','--quiet'],cwd=ch).returncode!=0:
        git('commit','-m',f'Family Strategy verified R{nv} app R{av}',cwd=ch)
        git('push',remote,'HEAD:refs/heads/'+channel,cwd=ch)
    for attempt in range(12):
        try:
            for n in ['version.json','native.json','rules.json','app.html',name]:assertbytes(ch/n,fetch(base+n))
            print('EXACT_FAMILY_CHANNEL_AND_FULL_APK_VERIFIED',sha(apk),len(apk));break
        except Exception as e:
            print('endpoint retry',attempt,type(e).__name__);time.sleep(10)
    else:raise RuntimeError('Exact public endpoint did not match')
