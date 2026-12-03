import sys,zipfile,asyncio,os
from playwright.async_api import async_playwright
with zipfile.ZipFile(sys.argv[1]) as z:
 js=z.read('assets/web/moa-r755-inline-ai.js').decode()
 mail=z.read('assets/web/moa-r711-mailbox.js').decode()
 assert 'free827LifeMeta' in mail and 'free827LifeMeta' in js
anchor='window.MoaInline755={freeResult827,'
assert js.count(anchor)==1
js=js[:js.index(anchor)]+'''window.__qa833={find:lifeFind833,pairs:lifePairs833,corpus:lifeCorpus833,mark:lifeMark833,progress:lifeProgress833,exif:lifeExifEnglish833,setup(db){studyDB771=db;storageReady771=true}};})();'''
async def main():
 async with async_playwright() as p:
  b=await p.chromium.launch(executable_path=os.environ.get('CHROME_BIN','/usr/bin/google-chrome'),args=['--no-sandbox','--disable-dev-shm-usage'])
  page=await b.new_page();errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
  await page.route('http://127.0.0.1:8765/**',lambda r:r.fulfill(status=200,content_type='text/html',body='<html><body></body></html>'))
  await page.goto('http://127.0.0.1:8765/')
  await page.evaluate("()=>{window.MoaPeerControl={request:async()=>{}};window.MoaStudyCurated783=async()=>[{day:'2026-12-01',photoIds:['1','2','3'],removedMediaIds:['3']},{day:'2026-12-02',photoIds:['4'],selectionMode:'automatic'}]}")
  await page.add_script_tag(content=js)
  r=await page.evaluate("""async()=>{
   const q=window.__qa833,db=await new Promise((yes,no)=>{const r=indexedDB.open('qa833',1);r.onupgradeneeded=()=>r.result.createObjectStore('cards');r.onsuccess=()=>yes(r.result);r.onerror=no});
   const card={summary:'사진',en:'I take a book.',ko:'책을 가져가요.',story:'I go home.',storyKo:'집에 가요.',words:[{en:'get',ko:'얻다',example:'I get water.',exampleKo:'물을 가져와요.'}],quiz:[{question:'What?',choices:['A','B','C'],answer:0}],dialogue:[{question:'Where do you go?',questionKo:'어디 가요?',answer:'I go home.',answerKo:'집에 가요.',pattern:'go',alternatives:[{en:'I go to school.',ko:'학교에 가요.'}]}]};
   await new Promise((yes,no)=>{const t=db.transaction('cards','readwrite');for(const id of ['2026-12-01|1','2026-12-01|3','2026-12-02|4'])t.objectStore('cards').put(card,id);t.oncomplete=yes;t.onerror=no});q.setup(db);
   if(q.exif('2026:12:01 14:05:06')!=='Tuesday, December first, twenty twenty-six at 2:05 PM'||q.exif('2026:02:31 14:05:06')!==null||q.exif('2026:12:01 25:05:06')!==null)throw Error('EXIF_DATE');const c=await q.corpus();if(c.registered!==2||c.learned!==1||c.rows.some(x=>x.key!=='2026-12-01|1'))throw Error('SCOPE');
   if(!c.concepts.find(x=>x.id==='verb.take'&&x.links[0].en.includes('take')))throw Error('MATCHED_EXPRESSION');
   if(q.find('집에 가요.',c.rows[0].pairs)[0].en!=='I go home.')throw Error('EXACT_FIND');
   if(q.find('없는 표현',c.rows[0].pairs).length)throw Error('FALSE_FIND');
   if(!q.mark('a',false)||q.progress().a.level!==0||!q.mark('a',true)||q.progress().a.level!==1||q.progress().a.attempts!==2)throw Error('ADAPTIVE');
   const count=await new Promise(yes=>{const t=db.transaction('cards','readonly'),r=t.objectStore('cards').count();r.onsuccess=()=>yes(r.result)});if(count!==3)throw Error('MUTATION');return {registered:c.registered,learned:c.learned,concepts:c.concepts.length,count}
  }""")
  assert not errors,errors
  print('R833_REGISTERED_CORPUS_READONLY_ADAPTIVE_PASS',r);await b.close()
asyncio.run(main())
