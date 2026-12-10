import json,pathlib,re,sys,zipfile,collections
src,credits,wn,out,notice=sys.argv[1:]
data=json.loads(pathlib.Path(src).read_text(encoding='utf8'))
assert isinstance(data,dict) and 40000<=len(data)<=100000
def clean(x):
    return re.sub(r'[\t\r\n]+',' ',str(x or '')).strip()
pos_index=collections.defaultdict(set)
with zipfile.ZipFile(wn) as z:
    for file,pos in [('noun','noun'),('verb','verb'),('adj','adjective'),('adv','adverb')]:
        for line in z.read('wordnet/index.'+file).decode('ascii').splitlines():
            if not line or line[0].isspace():continue
            word=line.split()[0].replace('_',' ')
            pos_index[word].add(pos)
        for line in z.read('wordnet/'+file+'.exc').decode('ascii').splitlines():
            words=line.split()
            if len(words)>1:pos_index[words[0].replace('_',' ')].add(pos)
    wnlicense=z.read('wordnet/LICENSE').decode('utf8')
# Original independent corrections for ordinary speech and function words.
# POS means possible dictionary categories; no unverified sentence-level tagging.
curated={
 'spouse':('배우자; 남편 또는 아내','noun'),
 'a':('하나의; 어떤 (뒤의 단수 가산명사를 특정하지 않음)','article determiner'),
 'an':('하나의; 어떤 (모음 소리 앞)','article determiner'),
 'the':('그; 해당하는 (이미 알거나 특정할 수 있는 대상)','article determiner'),
 'i':('나; 내가','pronoun'),'me':('나를; 나에게','pronoun'),
 'my':('나의','determiner'),'mine':('나의 것','pronoun'),
 'you':('너; 당신; 너희','pronoun'),'your':('너의; 당신의','determiner'),
 'he':('그; 그가','pronoun'),'she':('그녀; 그녀가','pronoun'),
 'it':('그것; 그것이 (비인칭 주어로도 사용)','pronoun'),
 'we':('우리; 우리가','pronoun'),'they':('그들; 그들이','pronoun'),
 'our':('우리의','determiner'),'their':('그들의','determiner'),
 'his':('그의; 그의 것','determiner pronoun'),'her':('그녀의; 그녀를; 그녀에게','determiner pronoun'),
 'them':('그들을; 그들에게','pronoun'),'us':('우리를; 우리에게','pronoun'),
 'who':('누구; ~하는 사람 (관계대명사)','pronoun'),
 'what':('무엇; 무슨; ~하는 것','pronoun determiner'),
 'where':('어디; ~하는 곳','adverb'),
 'when':('언제; ~할 때','adverb conjunction'),
 'which':('어느; 어느 것','pronoun determiner'),
 'that':('저것; 그; ~라는; ~하는','pronoun determiner conjunction'),
 'this':('이것; 이','pronoun determiner'),
 'these':('이것들; 이 ~들','pronoun determiner'),
 'those':('저것들; 저 ~들','pronoun determiner'),
 'in':('~안에; ~에서; ~에','preposition adverb adjective noun'),
 'on':('~위에; ~에; 계속하여; 켜진','preposition adverb adjective'),
 'at':('~에; ~에서 (지점이나 시간)','preposition'),
 'to':('~로; ~에게; ~까지; 동사원형 앞의 표지','preposition particle'),
 'for':('~을 위해; ~에 대해; ~동안; 왜냐하면','preposition conjunction'),
 'of':('~의; ~중의; ~로 이루어진','preposition'),
 'from':('~에서; ~부터; ~로부터','preposition'),
 'with':('~와 함께; ~을 가진; ~을 써서','preposition'),
 'without':('~없이','preposition adverb'),
 'by':('~옆에; ~에 의해; ~까지; ~을 통해','preposition adverb'),
 'about':('~에 관하여; 약; 주변에','preposition adverb adjective'),
 'as':('~처럼; ~로서; ~할 때; ~이므로','preposition conjunction adverb'),
 'and':('그리고; ~와','conjunction'),'or':('또는; 아니면','conjunction'),
 'but':('그러나; ~이외에는','conjunction preposition adverb'),
 'because':('~때문에; 왜냐하면','conjunction'),
 'if':('만약 ~라면; ~인지','conjunction'),
 'not':('~아니다; ~하지 않다','adverb'),
 'no':('아니; 하나도 없는','determiner adverb interjection noun'),
 'yes':('네; 그렇다','interjection noun'),
 'am':('~이다; ~에 있다 (be의 1인칭 현재형)','verb auxiliary'),
 'is':('~이다; ~에 있다 (be의 3인칭 단수 현재형)','verb auxiliary'),
 'are':('~이다; ~에 있다 (be의 현재형)','verb auxiliary'),
 'was':('~이었다; ~에 있었다 (be의 과거형)','verb auxiliary'),
 'were':('~이었다; ~에 있었다 (be의 과거형)','verb auxiliary'),
 'be':('~이다; ~에 있다','verb auxiliary'),
 'been':('be의 과거분사','verb auxiliary'),
 'being':('존재; ~인 상태; be의 현재분사','noun verb'),
 'do':('하다; 수행하다; 의문·부정의 조동사','verb auxiliary noun'),
 'does':('하다 (do의 3인칭 단수 현재형)','verb auxiliary'),
 'did':('했다 (do의 과거형)','verb auxiliary'),
 'done':('끝난; do의 과거분사','verb adjective'),
 'have':('가지다; 먹다; 경험하다; 완료시제를 만들다','verb auxiliary'),
 'has':('가지다 (have의 3인칭 단수 현재형)','verb auxiliary'),
 'had':('가지고 있었다; have의 과거·과거분사','verb auxiliary'),
 'can':('~할 수 있다; 통조림; 깡통','auxiliary noun verb'),
 'could':('~할 수 있었다; ~할 수도 있다; 정중한 요청','auxiliary'),
 'would':('~하곤 했다; ~할 것이다; 정중한 요청','auxiliary'),
 'should':('~해야 한다; ~하는 게 좋다','auxiliary'),
 'will':('~할 것이다; 의지; 유언','auxiliary noun verb'),
 'may':('~일 수도 있다; ~해도 된다','auxiliary'),
 'might':('~일 수도 있다; 힘','auxiliary noun'),
 'must':('~해야 한다; ~임에 틀림없다','auxiliary noun'),
 'get':('얻다; 받다; 도착하다; ~하게 되다','verb noun'),
 'take':('가져가다; 데려가다; 걸리다; 취하다','verb noun'),
 'make':('만들다; ~하게 하다','verb noun'),
 'go':('가다; 진행되다','verb noun adjective'),
 'went':('갔다 (go의 과거형)','verb'),
 'gone':('떠난; 가 버린 (go의 과거분사)','verb adjective'),
 'come':('오다; 도착하다','verb'),
 'came':('왔다 (come의 과거형)','verb'),
 'say':('말하다','verb noun'),'said':('말했다 (say의 과거·과거분사)','verb adjective'),
 'see':('보다; 이해하다; 만나 보다','verb noun'),
 'saw':('보았다 (see의 과거형); 톱; 톱질하다','verb noun'),
 'seen':('보았다/보인 (see의 과거분사)','verb'),
 'know':('알다; 알고 있다','verb'),'knew':('알았다 (know의 과거형)','verb'),
 'known':('알려진; know의 과거분사','verb adjective'),
 'like':('좋아하다; ~와 같은; ~처럼','verb preposition conjunction adjective noun'),
 'right':('옳은; 오른쪽; 권리; 바로','adjective noun adverb verb'),
 'light':('빛; 밝은; 가벼운; 불을 켜다','noun adjective verb adverb'),
 'ready':('준비된; 준비시키다','adjective verb noun'),
 'asleep':('잠든','adjective adverb'),
 'hurt':('아프다; 다치게 하다; 아픔','verb adjective noun'),
 'please':('부디; 제발; 기쁘게 하다','adverb verb'),
 'ahead':('앞으로; 앞에','adverb adjective'),
 'actually':('실제로; 사실은','adverb'),
 'something':('무언가; 어떤 것','pronoun noun'),
 'rather':('오히려; 다소; 차라리','adverb'),
 'than':('~보다; ~와 비교하여','conjunction preposition'),
 'spouses':('배우자들 (spouse의 복수형)','noun'),
}
def pos_for(w,p):
    raw=p.lower()
    allowed={'noun','verb','adjective','adverb','preposition','pronoun','conjunction','determiner','interjection','article','auxiliary','phrase','particle','numeral'}
    found={x for x in re.findall(r'[a-z]+',raw) if x in allowed}
    found |= pos_index.get(w,set())
    return ' '.join(sorted(found))
rows={}
for word,item in data.items():
    if not isinstance(item,dict):continue
    w=clean(word).lower()
    m,p,i=(clean(item.get(k)) for k in ('meaning_ko','pos','ipa'))
    if w and m and len(w)<=100:rows[w]=(m,pos_for(w,p),i)
for w,(m,p) in curated.items():
    i=rows.get(w,('','',''))[2]
    rows[w]=(m,p,i)
assert len(rows)>40000
assert rows['spouse'][0].startswith('배우자') and rows['spouse'][1]=='noun'
assert rows['in'][1].startswith('preposition')
assert 'verb' in rows['write'][1]
pathlib.Path(out).write_text('\n'.join('\t'.join((w,*r)) for w,r in sorted(rows.items()))+'\n',encoding='utf8')
pathlib.Path(notice).write_text('Open English-Korean Dictionary (LexiSnap project team), CC BY-SA 4.0.\nhttps://github.com/jhseo1211/open-english-korean-dict/tree/92cbfe63deee1ccead2c42677027d8b4a305b2c7\nhttps://creativecommons.org/licenses/by-sa/4.0/\nChanges: compact TSV of word, Korean meaning, POS, IPA; case normalization; POS candidates from WordNet; original everyday-language corrections. Dictionary data remains CC BY-SA 4.0. POS is dictionary categories, not contextual tagging.\n\n'+pathlib.Path(credits).read_text(encoding='utf8')+'\n\nWordNet license:\n'+wnlicense,encoding='utf8')
print('DICTIONARY_ROWS',len(rows),'WITH_POS',sum(bool(v[1]) for v in rows.values()),'SPOUSE',rows['spouse'])
