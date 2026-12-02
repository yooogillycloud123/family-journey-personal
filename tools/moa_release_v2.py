"""MOA release gate: no signing secrets, no chat-local full-APK upload."""
import datetime, hashlib, json, os, pathlib, re, shutil, subprocess, sys, time, urllib.request, zipfile, zlib, struct
REPO = 'yooogillycloud123/family-journey-personal'
CHANNEL = 'moa-update-channel'
REF = 'refs/remotes/origin/'+CHANNEL
PKG = 'com.juhyeon.familyjournea'
CERT = '5a86862beacac780a83729f3c01584d6d0ea5be88cf51827cb0b257d9caa0f15'
ROOT = 'https://raw.githubusercontent.com/'+REPO+'/'
TMP = pathlib.Path('/tmp/moa-release-v2')
VERIFIED = TMP/'verified'
def require(ok, message):
    if not ok: raise RuntimeError(message)
def run(*args, cwd=None, binary=False):
    return subprocess.check_output(list(map(str,args)), cwd=cwd, text=not binary)
def sha(data): return hashlib.sha256(data).hexdigest()
def digest(path): return sha(path.read_bytes())
def load(path): return json.loads(path.read_text())
def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2)+'\n')
def git(*args,cwd=None,binary=False): return run('git',*args,cwd=cwd,binary=binary)
def gh(path): return json.loads(run('gh','api','repos/'+REPO+'/'+path))
def remote_head(branch):
    out=git('ls-remote','--heads','origin','refs/heads/'+branch).strip()
    return out.split()[0] if out else None
def fetch(branch):
    ref='refs/remotes/origin/'+branch
    git('fetch','--no-tags','--depth=1','origin','refs/heads/'+branch+':'+ref)
    return git('rev-parse',ref).strip()
def apk_path(code): return 'android/releases/moa-r'+str(code)+'.apk'
def recovery_path(code): return 'android/recovery/r'+str(code)+'/moa-r'+str(code)+'-recovery.apk'
def valid_digest(x): return isinstance(x,str) and re.fullmatch('[0-9a-f]{64}',x) is not None
def plan(path):
    p=load(path)
    require(type(p['publish']) is bool,'publish must be boolean')
    for k in ('candidate','recovery'):
        x=p[k]; require(type(x['version']) is int and x['version']>0,k+' version')
        require(type(x['bytes']) is int and x['bytes']>0 and valid_digest(x['sha256']),k+' digest/size')
        require(re.fullmatch(r'[A-Za-z0-9_.-]+\.apk',x['file']) is not None,k+' filename')
    require(p['recovery']['version']>p['candidate']['version']>p['previous']['version'],'nonmonotonic version')
    require(valid_digest(p['previous']['sha256']) and valid_digest(p['recovery_base']['sha256']),'baseline digest')
    require(type(p['recovery_base']['version']) is int and p['recovery_base']['version']>0,'recovery base version')
    for k in ('run_id','id'): require(type(p['artifact'][k]) is int and p['artifact'][k]>0,'artifact '+k)
    require(re.fullmatch('[0-9a-f]{40}',p['artifact']['head_sha']) is not None,'source SHA')
    require(re.fullmatch(r'[A-Za-z0-9_.-]+',p['artifact']['name']) is not None,'artifact name')
    require(p['candidate']['file']!=p['recovery']['file'],'duplicate filenames')
    require(isinstance(p['notes'],str) and len(p['notes'])<2000,'notes')
    return p
def tools():
    dirs=sorted(pathlib.Path(os.environ['ANDROID_HOME']).joinpath('build-tools').iterdir(),key=lambda x:tuple(map(int,re.findall(r'\d+',x.name))))
    return next(d for d in reversed(dirs) if all((d/n).exists() for n in ('apksigner','aapt2','zipalign')))
def verify_apk(path,x,bt):
    require(path.is_file() and path.stat().st_size==x['bytes'] and digest(path)==x['sha256'],'APK bytes/hash '+str(path))
    cert=run(bt/'apksigner','verify','--verbose','--print-certs','--min-sdk-version','29',path)
    require('Verified using v2 scheme (APK Signature Scheme v2): true' in cert,'APK v2')
    require(re.findall(r'certificate SHA-256 digest: ([0-9a-f]+)',cert)==[CERT],'original signer')
    bad=run(bt/'aapt2','dump','badging',path)
    require("package: name='"+PKG+"' versionCode='"+str(x['version'])+"'" in bad,'package/version')
    run(bt/'zipalign','-c','-P','16','4',path)
    with zipfile.ZipFile(path) as z:
        require(len(z.namelist())==len(set(z.namelist())) and z.testzip() is None,'ZIP integrity')
        for n in z.namelist():
            if re.fullmatch(r'classes\d*\.dex',n):
                b=z.read(n); require(b[:4]==b'dex\n' and len(b)>=112,'DEX header '+n)
                require(hashlib.sha1(b[32:]).digest()==b[12:32] and zlib.adler32(b[12:])==struct.unpack_from('<I',b,8)[0],'DEX digest '+n)
    print('APK_VERIFIED',x['version'],x['sha256'],flush=True)
def manifest(p):
    x=p['candidate'];return dict(packageName=PKG,signerSha256=CERT,versionCode=x['version'],bytes=x['bytes'],sha256=x['sha256'],apkUrl=ROOT+CHANNEL+'/'+apk_path(x['version']),published=True,notes=p['notes'])
def channel_state(p,head):
    m=json.loads(git('show',head+':android/latest.json'))
    require(m.get('published') is True and m.get('packageName')==PKG and m.get('signerSha256')==CERT,'invalid active manifest')
    x=p['candidate']
    if m.get('versionCode')==x['version']:
        require(all(m.get(k)==v for k,v in manifest(p).items() if k!='notes'),'same version different bytes or URL')
        require(sha(git('show',head+':'+apk_path(x['version']),binary=True))==x['sha256'],'active APK mismatch')
        return 'already_published',m
    require(m.get('versionCode')==p['previous']['version'] and m.get('sha256')==p['previous']['sha256'],'active release changed; no downgrade/overwrite')
    require(sha(git('show',head+':'+apk_path(m['versionCode']),binary=True))==m['sha256'],'previous APK mismatch')
    return 'ready',m
def verify_recovery(p,head,bt):
    base=TMP/'base-recovery.apk'; base.write_bytes(git('show',head+':'+apk_path(p['recovery_base']['version']),binary=True))
    require(digest(base)==p['recovery_base']['sha256'],'recovery baseline SHA')
    rec=VERIFIED/p['recovery']['file']
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(rec) as b:
        require(set(a.namelist())==set(b.namelist()),'recovery entry set')
        require(all(a.read(n)==b.read(n) for n in a.namelist() if n!='AndroidManifest.xml'),'recovery payload changed outside manifest')
    def xml(x):
        s=run(bt/'aapt2','dump','xmltree',x,'--file','AndroidManifest.xml')
        return [l for l in s.splitlines() if not re.search(r'^\s*A:\s+(?:android:|http://schemas\.android\.com/apk/res/android:)version(?:Code|Name)\b',l)]
    x,y=xml(base),xml(rec)
    if x!=y:
        import difflib
        print('\n'.join(list(difflib.unified_diff(x,y,n=0))[:20]),flush=True)
    require(x==y,'recovery manifest changed beyond version')
    print('EXACT_RECOVERY_PAYLOAD_VERIFIED',flush=True)
def download(url,limit):
    req=urllib.request.Request(url,headers={'Accept':'*/*','User-Agent':'MOA-release-gate-v2'})
    with urllib.request.urlopen(req,timeout=25) as r:
        b=r.read(limit+1);require(r.status==200 and len(b)<=limit,'external response size/status')
        return b,{k:v for k,v in r.headers.items() if k.lower() in ('age','cache-control','etag','date','x-cache')}
def external(p,head,m):
    url=ROOT+CHANNEL+'/android/latest.json'; last={}
    for _ in range(24):
        try:
            out={}
            for k,u in [('exact',url),('nonce',url+'?check='+str(time.time_ns())),('immutable',ROOT+head+'/android/latest.json')]:
                b,h=download(u,65536); require(json.loads(b)==m,k+' manifest stale/mismatch'); out[k]={'status':200,'versionCode':m['versionCode'],'headers':h}
            b,h=download(m['apkUrl'],m['bytes'])
            require(len(b)==m['bytes'] and sha(b)==m['sha256'],'external full APK hash/size')
            out['apk']={'status':200,'bytes':len(b),'sha256':sha(b),'headers':h};out['commit']=head
            out['verifiedAtUTC']=datetime.datetime.now(datetime.timezone.utc).isoformat()
            write(TMP/'public-verification.json',out); print('EXACT_PUBLIC_URL_AND_APK_VERIFIED',m['versionCode'],flush=True); return out
        except Exception as e:
            last={'error':str(e),'commit':head};write(TMP/'public-verification.json',last);time.sleep(15)
    raise RuntimeError('Public gate pending/failed; retry same plan without re-publishing: '+str(last))
def validate(p):
    TMP.mkdir(exist_ok=True); VERIFIED.mkdir(exist_ok=True)
    art=p['artifact']; r=gh('actions/runs/'+str(art['run_id']))
    require(r['status']=='completed' and r['conclusion']=='success' and r['head_sha']==art['head_sha'],'source CI not successful or changed')
    a=gh('actions/artifacts/'+str(art['id']))
    require(not a['expired'] and a['name']==art['name'] and a['workflow_run']['id']==art['run_id'] and a['workflow_run']['head_sha']==art['head_sha'],'artifact identity/expiration')
    raw=TMP/'artifact'; raw.mkdir(exist_ok=True)
    run('gh','run','download',art['run_id'],'--repo',REPO,'--name',art['name'],'--dir',raw)
    bt=tools()
    for k in ('candidate','recovery'):
        x=p[k]; src=raw/x['file'];verify_apk(src,x,bt);shutil.copyfile(src,VERIFIED/x['file'])
    head=fetch(CHANNEL);state,m=channel_state(p,head);verify_recovery(p,head,bt)
    # Current public release is checked even in dry-run. Never publish on lab branch.
    external(p,head,m)
    write(VERIFIED/'validation.json',{'artifact':art,'channelHead':head,'state':state,'candidate':p['candidate'],'recovery':p['recovery'],'publish':p['publish']})
    with open(os.environ['GITHUB_OUTPUT'],'a') as f: f.write('publish='+str(p['publish'] and os.environ['TRUSTED_RELEASE_REF']=='refs/heads/main').lower()+'\n')
    print('VALIDATION_PASS',state,'publish',p['publish'],flush=True)
def commit(w,msg):
    git('add','--all',cwd=w)
    if not git('status','--porcelain',cwd=w).strip(): return git('rev-parse','HEAD',cwd=w).strip()
    git('-c','user.name=github-actions[bot]','-c','user.email=41898282+github-actions[bot]@users.noreply.github.com','commit','-m',msg,cwd=w)
    return git('rev-parse','HEAD',cwd=w).strip()
def worktree(name,head):
    w=TMP/name;git('worktree','add','--detach',w,head);return w
def publish(p):
    require(p['publish'] and os.environ['TRUSTED_RELEASE_REF']=='refs/heads/main','publication not explicitly authorized by main plan')
    bt=tools()
    for k in ('candidate','recovery'): verify_apk(VERIFIED/p[k]['file'],p[k],bt)
    head=fetch(CHANNEL);state,m=channel_state(p,head);verify_recovery(p,head,bt)
    r=p['recovery'];rb='archive/moa-r'+str(r['version'])+'-verified-recovery';rp=recovery_path(r['version'])
    existing=remote_head(rb)
    if existing:
        rid=fetch(rb);require(sha(git('show',rid+':'+rp,binary=True))==r['sha256'],'recovery archive conflict')
    else:
        w=worktree('recovery',head); dest=w/rp;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(VERIFIED/r['file'],dest)
        rid=commit(w,'Archive verified MOA recovery R'+str(r['version']))
        git('push','origin',rid+':refs/heads/'+rb,cwd=w)
    if state=='ready':
        x=p['candidate'];w=worktree('candidate',head);dest=w/apk_path(x['version'])
        require(not dest.exists(),'candidate path already exists')
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(VERIFIED/x['file'],dest)
        m=manifest(p);write(w/'android/latest.json',m)
        cid=commit(w,'Publish verified MOA R'+str(x['version']))
        sb='staging/moa-r'+str(x['version'])+'-'+x['sha256'][:12];existing=remote_head(sb)
        if existing:
            sid=fetch(sb)
            require(sha(git('show',sid+':'+apk_path(x['version']),binary=True))==x['sha256'] and json.loads(git('show',sid+':android/latest.json'))==m,'staging conflict')
            # Reuse only when it has the current channel head as its parent.
            require(('parent '+head) in git('cat-file','-p',sid).splitlines(),'staging parent changed')
            cid=sid
        else: git('push','origin',cid+':refs/heads/'+sb,cwd=w)
        # Preflight the immutable signed APK before activating the old stable updater URL.
        for attempt in range(12):
            try:
                b,_=download(ROOT+cid+'/'+apk_path(x['version']),x['bytes'])
                require(len(b)==x['bytes'] and sha(b)==x['sha256'],'staged external APK mismatch')
                break
            except Exception:
                if attempt==11: raise
                time.sleep(10)
        require(remote_head(CHANNEL)==head,'channel moved during staging')
        git('push','origin',cid+':refs/heads/'+CHANNEL,cwd=w);head=cid
    proof=external(p,head,m)
    require(remote_head(CHANNEL)==head,'channel moved after external verification')
    w=worktree('proof',head);write(w/'android/verification'/('r'+str(p['candidate']['version'])+'-public-endpoint-v2.json'),proof)
    pid=commit(w,'Record exact MOA public release verification')
    git('push','origin',pid+':refs/heads/'+CHANNEL,cwd=w)
    print('CHANNEL_PUBLISHED_AND_EXTERNALLY_VERIFIED',p['candidate']['version'],pid,flush=True)
if __name__=='__main__':
    require(os.environ.get('GITHUB_REPOSITORY')==REPO,'unexpected repository')
    p=plan(pathlib.Path(sys.argv[2])); {'validate':validate,'publish':publish}[sys.argv[1]](p)
