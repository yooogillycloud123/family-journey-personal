import json,pathlib,re,sys
src,credits,out,notice=sys.argv[1:]
data=json.loads(pathlib.Path(src).read_text(encoding='utf8'))
assert isinstance(data,dict) and 40000<=len(data)<=100000
def clean(x):
    return re.sub(r'[\t\r\n]+',' ',str(x or '')).strip()
rows=[]
for word,item in sorted(data.items()):
    if not isinstance(item,dict):continue
    w=clean(word).lower()
    m,p,i=(clean(item.get(k)) for k in ('meaning_ko','pos','ipa'))
    if w and m and len(w)<=100:rows.append('\t'.join((w,m,p,i)))
assert len(rows)>40000
sp=[r for r in rows if r.startswith('spouse\t')]
assert len(sp)==1 and '배우자' in sp[0],sp
pathlib.Path(out).write_text('\n'.join(rows)+'\n',encoding='utf8')
pathlib.Path(notice).write_text('Open English-Korean Dictionary (LexiSnap project team), CC BY-SA 4.0.\nhttps://github.com/jhseo1211/open-english-korean-dict/tree/92cbfe63deee1ccead2c42677027d8b4a305b2c7\nhttps://creativecommons.org/licenses/by-sa/4.0/\nChanges: compact TSV of word, Korean meaning, POS, IPA; case normalization. The dictionary data remains CC BY-SA 4.0.\n\n'+pathlib.Path(credits).read_text(encoding='utf8'),encoding='utf8')
print('DICTIONARY_ROWS',len(rows),'SPOUSE',sp[0])
