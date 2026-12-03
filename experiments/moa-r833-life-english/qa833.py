import sys,zipfile,asyncio,os
from playwright.async_api import async_playwright
with zipfile.ZipFile(sys.argv[1]) as z: js=z.read('assets/web/moa-r755-inline-ai.js').decode()
anchor='window.MoaInline755={freeResult827,'
assert js.count(anchor)==1
js=js[:js.index(anchor)]+'''window.__833={index:lifeIndex833,order:lifeOrder833,search:lifePhraseSearch833,rules:lifeRule833,valid:validLesson,inventory:lifeInventory833,ready:()=>storageReady771,db:()=>studyDB771};})();'''
async def main():
 async with async_playwright() as p:
  b=await p.chromium.launch(executable_path=os.environ.get('CHROME_BIN','/usr/bin/chromium'),args=['--no-sandbox','--disable-dev-shm-usage'])
  page=await b.new_page();errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
  await page.route('http://127.0.0.1:8765/**',lambda r:r.fulfill(status=200,content_type='text/html',body='<html></html>'))
  await page.goto('http://127.0.0.1:8765/')
  await page.evaluate("""()=>{window.MoaStudyCurated783=async()=>[{day:'2026-12-03',photoIds:['1','2'],selectionMode:'manual'}];window.MoaPeerControl={request:async()=>{}};window.MoaBackground785=false;window.MoaRelayWorker805=false;}""")
  await page.add_script_tag(content=js);await page.wait_for_function('window.__833.ready()')
  await page.evaluate("""async()=>{const q=window.__833;const card={summary:'공',en:'The ball is in the box. I took it out.',ko:'공은 상자 안에 있다.',story:'I put it on the table.',storyKo:'탁자에 놓았다.',words:[{en:'box',ko:'상자',example:'The ball is in the box.'}],quiz:[{question:'Where?',choices:['A','B','C'],answer:0}]};if(!q.valid(card))throw Error('FIXTURE');const db=q.db();await new Promise((yes,no)=>{const t=db.transaction('cards','readwrite'),s=t.objectStore('cards');s.put(card,'2026-12-03|1');s.put(card,'2026-12-03|9');t.oncomplete=yes;t.onerror=no});const x=await q.inventory();if(x.registered!==2||x.available!==1||x.groups.find(a=>a.id==='prep.place.in').items[0].example!=='The ball is in the box.'||x.groups.some(g=>g.items.some(i=>i.key.endsWith('|9'))))throw Error('INVENTORY_SCOPE');const a=q.order([{id:'new'},{id:'weak'},{id:'later'}],{weak:{due:1,level:0},later:{due:1000,level:4}},10);if(a.map(x=>x.id).join(',')!=='weak,new,later')throw Error('ADAPTIVE');if(q.search([{ko:'물 좀 줄래?',en:'Water, please.'}],'물 좀 줄래').length!==1)throw Error('LOOKUP');}""")
  assert not errors,errors
  print('R833_BROWSER_PASS registered full DB scope, matched excerpt, excluded unregistered, recall ranking, normalized lookup')
  await b.close()
asyncio.run(main())
