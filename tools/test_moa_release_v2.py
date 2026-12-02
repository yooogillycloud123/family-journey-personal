import json, os, pathlib, tempfile, unittest
from unittest.mock import patch
import moa_release_v2 as r

class ReleaseStateTest(unittest.TestCase):
    def test_isolated_publication_resume_conflict(self):
        with tempfile.TemporaryDirectory() as td:
            top=pathlib.Path(td); repo=top/'repo'; origin=top/'origin.git'
            r.run('git','init','--bare',origin)
            r.run('git','init','-b','moa-update-channel',repo)
            r.run('git','config','user.name','test',cwd=repo)
            r.run('git','config','user.email','test@example.invalid',cwd=repo)
            r.run('git','remote','add','origin',origin,cwd=repo)
            old=b'old test APK';new=b'new test APK';recover=b'recovery test APK'
            def entry(v,name,data): return dict(version=v,file=name,bytes=len(data),sha256=r.sha(data))
            p=dict(publish=True,candidate=entry(817,'candidate.apk',new),recovery=entry(818,'recovery.apk',recover),previous=entry(815,'old.apk',old),notes='test only')
            oldm=r.manifest(dict(candidate=p['previous'],notes='old'))
            (repo/'android/releases').mkdir(parents=True)
            (repo/r.apk_path(815)).write_bytes(old);r.write(repo/'android/latest.json',oldm)
            r.run('git','add','--all',cwd=repo);r.run('git','commit','-m','baseline',cwd=repo)
            r.run('git','push','origin','moa-update-channel',cwd=repo)
            git0=r.git
            def git(*a,cwd=None,binary=False): return git0(*a,cwd=cwd or repo,binary=binary)
            def remote_show(ref,path): return r.run('git','--git-dir='+str(origin),'show',ref+':'+path,binary=True)
            def fake_download(url,limit):
                rest=url.removeprefix(r.ROOT);ref,path=rest.split('/',1)
                b=remote_show(ref,path);assert len(b)<=limit
                return b,{}
            def fake_external(p,head,m):
                self.assertEqual(json.loads(remote_show(r.CHANNEL,'android/latest.json')),m)
                self.assertEqual(r.sha(remote_show(r.CHANNEL,r.apk_path(m['versionCode']))),m['sha256'])
                out={'commit':head,'version':m['versionCode']};r.write(r.TMP/'public-verification.json',out);return out
            with patch.object(r,'git',git),patch.object(r,'tools',return_value=None),patch.object(r,'verify_apk'),patch.object(r,'verify_recovery'),patch.object(r,'download',fake_download),patch.object(r,'external',fake_external),patch.dict(os.environ,{'TRUSTED_RELEASE_REF':'refs/heads/main'}):
                for n in (1,2):
                    tmp=top/('run'+str(n));v=tmp/'verified';v.mkdir(parents=True)
                    (v/'candidate.apk').write_bytes(new);(v/'recovery.apk').write_bytes(recover)
                    with patch.object(r,'TMP',tmp),patch.object(r,'VERIFIED',v):
                        r.publish(p)
                        self.assertEqual(json.loads(remote_show(r.CHANNEL,'android/latest.json'))['versionCode'],817)
                        self.assertEqual(remote_show('archive/moa-r818-verified-recovery',r.recovery_path(818)),recover)
                        self.assertEqual(remote_show(r.CHANNEL,r.apk_path(817)),new)
                        h=r.fetch(r.CHANNEL)
                        self.assertEqual(r.channel_state(p,h)[0],'already_published')
                        conflict=dict(p,candidate=entry(817,'candidate.apk',b'conflicting bytes'))
                        with self.assertRaisesRegex(RuntimeError,'same version'):r.channel_state(conflict,h)
                        wrong=dict(p,candidate=entry(819,'candidate.apk',b'newer bytes'))
                        with self.assertRaisesRegex(RuntimeError,'active release changed'):r.channel_state(wrong,h)
                with patch.dict(os.environ,{'TRUSTED_RELEASE_REF':'refs/heads/lab/test'}):
                    with self.assertRaisesRegex(RuntimeError,'not explicitly authorized'):r.publish(p)

if __name__=='__main__': unittest.main()
