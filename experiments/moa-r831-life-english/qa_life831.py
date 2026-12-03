import sys,zipfile,asyncio,os
from playwright.async_api import async_playwright
with zipfile.ZipFile(sys.argv[1]) as z:js=z.read('assets/web/moa-r755-inline-ai.js').decode()
anchor='window.MoaInline755={freeResult827,'
assert js.count(anchor)==1
js=js[:js.index(anchor)]+'''window.__lifeQA={
  rows:lifeRows831,patterns:lifeData831.patterns,date:lifeDate831,num:lifeNum831,ord:lifeOrd831,
  progress:lifeReadProgress831,practice:lifePractice831,concepts:lifeConcepts831,links:lifeLinks831,
  mount(day,card){const panel=el('section'),details=el('details'),result=el('div');details.open=true;details.append(result);panel.append(details);document.body.replaceChildren(panel);
  const v={panel,details,result,groups:[],ready:true,day,id:'',accent:{value:'en-US'},rate:{value:'1'},repeat:{value:'1'},source:()=>({day,id:''})};state.view=v;if(card)state.lessons[key(v)]=card;else delete state.lessons[key(v)];render();return v.result.children.length;}
};})();'''
async def main():
 async with async_playwright() as p:
  browser=await p.chromium.launch(executable_path=os.environ.get('CHROME_BIN','/usr/bin/google-chrome'),args=['--no-sandbox','--disable-dev-shm-usage'])
  page=await browser.new_page(viewport={'width':384,'height':832})
  errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
  await page.route('http://127.0.0.1:8765/**',lambda route:route.fulfill(status=200,content_type='text/html',body='<html><head></head><body></body></html>'))
  await page.goto('http://127.0.0.1:8765/')
  await page.evaluate("""()=>{window.MoaStudyCurated783=async()=>[];window.MoaPeerControl={request:async()=>{}};window.MoaRelayWorker805=false;window.MoaBackground785=false;}""")
  await page.add_script_tag(content=js)
  await page.evaluate("""()=>{const q=window.__lifeQA;if(q.rows.length<400||q.patterns.length!==86||q.date('2026-12-03').en!=='Thursday, December third, twenty twenty-six'||q.date('2026-02-31')!==null||q.num(1500)!=='one thousand five hundred'||q.ord(21)!=='twenty-first')throw Error('CATALOG_OR_DATE');if(new Set([...q.rows,...q.patterns,...q.practice].map(x=>x.id)).size!==q.rows.length+q.patterns.length+q.practice.length||q.practice.length!==8)throw Error('STABLE_IDS_OR_PRACTICE');q.mount('2026-12-03',null)}""")
  sec=page.locator('#moa-life831');assert await sec.count()==1
  await sec.locator('summary').first.click()
  await sec.get_by_role('searchbox').fill('fridge')
  await sec.get_by_role('button',name='정답·표현 보기',exact=True).click()
  assert 'Put the milk in the fridge.' in await sec.inner_text()
  await sec.get_by_role('button',name='혼자 말했어요',exact=True).click()
  assert await page.evaluate('Object.keys(window.__lifeQA.progress()).length')==1
  await sec.get_by_role('button',name='회화·문법',exact=True).click()
  await sec.get_by_role('searchbox').fill('I just got home')
  await sec.get_by_role('button',name='정답·표현 보기',exact=True).click()
  assert 'I just got home.' in await sec.inner_text()
  await sec.get_by_role('button',name='내 일상',exact=True).click()
  await sec.get_by_role('button',name='정답·표현 보기',exact=True).click()
  assert 'Thursday, December third, twenty twenty-six' in await sec.inner_text()
  await page.evaluate("window.__lifeQA.mount('2026-12-03',null)")
  assert await page.evaluate('Object.keys(window.__lifeQA.progress()).length')==1
  await sec.locator('summary').first.click()
  await sec.get_by_role('button',name='즉석 말하기',exact=True).click()
  assert 'AI 평가가 아닙니다' in await sec.inner_text()
  await sec.get_by_role('button',name='정답·표현 보기',exact=True).click()
  await sec.get_by_role('button',name='혼자 말했어요',exact=True).click()
  assert await page.evaluate('Object.keys(window.__lifeQA.progress()).some(x=>x.startsWith("practice:"))')
  await sec.get_by_text('전치사 그림 · 위치와 이동',exact=True).click()
  await sec.locator('details').filter(has_text='전치사 그림 · 위치와 이동').locator('select').select_option('into')
  assert 'Put the ball into the box.' in await sec.inner_text()
  await sec.get_by_text('생활 날짜 · 메타데이터 출처',exact=True).click()
  assert '실제 촬영 시각이 확인되지 않았습니다' in await sec.inner_text()
  await sec.get_by_text('내가 하고 싶은 말 · 개인 표현장',exact=True).click()
  await sec.get_by_placeholder('내가 자주 하는 한국어').fill('물 좀 줄래?')
  await sec.get_by_placeholder('내 영어 또는 확인한 영어 표현').fill('Could you get me some water?')
  await sec.get_by_role('button',name='개인 표현 저장',exact=True).click()
  assert await page.evaluate("JSON.parse(localStorage.getItem('moa.life.english.notebook.v1')).length===1")
  assert not errors,errors
  print('R831_BROWSER_PASS catalog, numbers, date, no-media render, search, reveal, independent recall persistence, patterns, calendar context')
  await browser.close()
asyncio.run(main())
