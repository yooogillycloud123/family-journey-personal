"""Inspect exact built APK payload, exercise its note normalization with Node."""
import sys,zipfile,re,subprocess,json
with zipfile.ZipFile(sys.argv[1]) as z:
 s=z.read('assets/web/moa-r755-inline-ai.js').decode()
 d=z.read('classes27.dex')
 m=re.search(r'function normalize783\(rows\)\{[\s\S]*?\n\}\nfunction classify783',s);assert m
 fn=m.group().rsplit('\nfunction classify783',1)[0]
 fixture=r"""
const assert=require('node:assert/strict');
const at=new Date(2026,11,4,12,0,0).getTime(),day='2026-12-04';
const r={day,selectionMode:'manual',body:'general context',photoIds:['17','18','19'],removedMediaIds:['19'],moments:[{at,photoIds:['17'],note:'specific thought'},{at,photoIds:['18'],note:''}]};
const map=normalize783([r,{...r,day:'2026-12-05',selectionMode:'automatic'}]);
assert.equal(map.size,2);
assert.equal(map.get(day+'|17').note,'[Current media note - PRIMARY]\nspecific thought\n[General diary context - SECONDARY]\ngeneral context');
assert.equal(map.get(day+'|18').note,'[General diary context - SECONDARY]\ngeneral context');
assert(!map.has(day+'|19'));
assert.equal(normalize783([{...r,body:'',moments:[]}]).get(day+'|17').note,'');
"""
 subprocess.run(['node','-e',fn+'\n'+fixture],check=True,env={**__import__('os').environ,'TZ':'UTC'})
 assert "note:String(fresh.note||'').slice(0,12000)" in s
 assert "note:String(q.note||fresh.note||'')" not in s
 assert 'fresh845' in s and 'active845.day!==now.day' in s
 assert '300000; // bounded idle reconciliation' in s
 assert 'function galleryCard(day,id)' in s
 assert "function realLink(text){return button('원어민 영상'" in s
 for k in (b'FIRST read the user record',b'Specific media note precedes general diary context',b'relative clauses, to-infinitives or gerunds',b'stress, linking, reduction or contraction',b'MoaVoice845',b'rejectNetwork',b'MoaCaptionIndex845',b'MoaVideoLibrary845',b'MoaPatterns843',b'openFocus',b'retainEntry',b'Original media metadata'):
  assert k in d,k
print('R845_MEMO_PRIORITY_AND_NATIVE_FEATURE_STATIC_PASS')
