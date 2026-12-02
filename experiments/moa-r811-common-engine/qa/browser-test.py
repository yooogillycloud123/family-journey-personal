import pathlib,json,hashlib,uuid
from playwright.sync_api import sync_playwright
p=pathlib.Path(__file__).resolve().parent.parent
res=[];errors=[]
def check(n,b):
 res.append({'name':n,'pass':bool(b)})
 if not b:raise AssertionError(n)
try:
 with sync_playwright() as w:
  b=w.chromium.launch(executable_path='/usr/bin/chromium',headless=True,args=['--no-sandbox','--disable-dev-shm-usage'])
  page=b.new_page(viewport={'width':390,'height':844});page.on('pageerror',lambda e:errors.append(str(e)))
  page.expose_function('__sha8',lambda a:list(hashlib.sha256(bytes(a)).digest()));page.expose_function('__uuid8',lambda:str(uuid.uuid4()))
  page.route('**/*',lambda r:r.abort());page.set_content('<!doctype html><meta charset=utf-8><section class="page" data-page="settings"><div class="section"><div class="section-title">앱</div><ul class="rows"></ul></div></section>')
  mock=(p/'qa/mock-db.js').read_text()
  mock=mock.replace('get:k=>enqueue(()=>structuredClone(work.get(k)))','get:k=>enqueue(()=>structuredClone(work.get(k))),getAllKeys:()=>enqueue(()=>[...work.keys()]),openCursor:()=>enqueue(()=>null)')
  page.evaluate('''()=>{const m=new Map;Object.defineProperty(window,'localStorage',{value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,String(v)),removeItem:k=>m.delete(k)}});localStorage.setItem('moa.study.engine.v7',JSON.stringify({version:1,engine:'claude'}));localStorage.setItem('moa.study.preferences.v771',JSON.stringify({auto:false,background785:true,model:'prior-model'}));Object.defineProperty(crypto,'subtle',{value:{digest:async(a,bytes)=>new Uint8Array(await __sha8([...bytes])).buffer}});Object.defineProperty(crypto,'randomUUID',{value:()=>{let a=crypto.getRandomValues(new Uint8Array(16));a[6]=(a[6]&15)|64;a[8]=(a[8]&63)|128;let h=[...a].map(x=>x.toString(16).padStart(2,'0')).join('');return h.slice(0,8)+'-'+h.slice(8,12)+'-'+h.slice(12,16)+'-'+h.slice(16,20)+'-'+h.slice(20)}});window.__calls=[];window.MoaPeerControl={request:async cmd=>window.__calls.push(JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(cmd.split(':').at(-1).replace(/-/g,'+').replace(/_/g,'/')),c=>c.charCodeAt(0)))))};window.MoaStudyCurated783=async()=>[{day:'2026-12-01',photoIds:['1','2','v3'],selectionMode:'manual',updatedAt:1}];}''')
  page.add_script_tag(content=mock+'''\nwindow.__db8=new Map();Object.defineProperty(window,'indexedDB',{value:{open(name){const r={};queueMicrotask(()=>{let db=__db8.get(name);if(!db){db=new DB();db.objectStoreNames={contains:()=>true};db.createObjectStore=()=>{};__db8.set(name,db)}r.result=db;r.onsuccess?.()});return r}}});''')
  mailbox=(p/'web/moa-r711-mailbox.js').read_text();a=mailbox.index("(function(){'use strict';if(window.MoaPeerControl)");end=mailbox.index('window.MoaPeerControl=api;})();',a)+len('window.MoaPeerControl=api;})();');page.evaluate('delete window.MoaPeerControl');page.add_script_tag(content=mailbox[a:end]);page.evaluate('''()=>{window.__holdPeer=false;setInterval(()=>{if(__holdPeer)return;let q=JSON.parse(MoaPeerControl.take());if(!q.id)return;if(q.cmd.startsWith('timeline731:ai753:inline755:')){let j=JSON.parse(new TextDecoder().decode(Uint8Array.from(atob(q.cmd.split(':').at(-1).replace(/-/g,'+').replace(/_/g,'/')),c=>c.charCodeAt(0))));__calls.push(j)}MoaPeerControl.done(q.id,true,'ok')},20)}''')
  src=(p/'web/moa-r755-inline-ai.js').read_text();src=src.replace('window.MoaInline755={mount,','window.__test811={save,completeGenerated811,writeStudy811,setAutomatic:v=>state.job=v?{auto:true}:null};window.MoaInline755={mount,',1);page.add_script_tag(content=src)
  page.evaluate('window.MoaInline755.mountAutoSettings()');page.wait_for_timeout(500)
  row=page.locator('#moa-r783-auto-study');row.locator('summary').click();panel=page.locator('#moa-r8-relay');sel=page.locator('#moa-r7-engine');pick=panel.locator('select')
  check('actual R8 settings contains external pilot',panel.is_visible() and sel.input_value()=='claude')
  panel.get_by_role('button',name='미생성 사진 조회').click();page.wait_for_timeout(300)
  check('only two registered photos selectable; video excluded',pick.locator('option').count()==3)
  page.evaluate("window.__holdPeer=true;void MoaPeerControl.request('updateApp').catch(()=>{})")
  pick.select_option('2026-12-01|2');panel.get_by_role('button',name='선택 사진 1장 · 외부 AI 연결').click();page.wait_for_timeout(250)
  check('real R801 UI waits behind existing native request rather than generic failure','기존 동기화 명령 이후 자동 연결' in panel.inner_text() and page.evaluate("!__calls.some(x=>x.op==='relayOpen8')"))
  page.evaluate('window.__holdPeer=false');page.wait_for_timeout(400)
  q=page.evaluate("__calls.filter(x=>x.op==='relayOpen8').at(-1)")
  check('exact existing native dispatcher command from settings',q and q['provider']=='claude' and q['day']=='2026-12-01' and q['media']=='2')
  check('engine selector locked during external session',sel.is_disabled())
  nonce='11111111-1111-4111-8111-111111111111';snap={'kind':'photo','originalSha256':'a'*64}
  def native(op,data):
   rid=str(uuid.uuid4());page.evaluate('([op,rid,data])=>{void window.MoaInline755.relayNative8(op,rid,data)}',[op,rid,data]);page.wait_for_function('(rid)=>{let r=window.MoaInline755.relayTake803(rid);if(r){window.__last803=JSON.parse(r);return true}return false}',arg=rid,timeout=3000);assert page.evaluate('(rid)=>window.MoaInline755.relayTake803(rid)===null',rid);return page.evaluate('window.__last803')
  check('native init routed to same host',native('init',{'nonce':nonce,'provider':'claude','key':'2026-12-01|2'})=={'status':'ready'})
  page.evaluate("window.MoaInline755.event({type:'relayStatus8',code:'LOCAL_ADAPTER_CONNECTED'})")
  check('connection status explicitly says manual AI request', 'AI에서 학습 요청 필요' in panel.inner_text())
  page.evaluate('window.__holdPeer=true');
  j=native('call',{'nonce':nonce,'provider':'claude','method':'claimLearningJob','args':{},'snapshot':snap})
  check('real bundled claim returns staged lease for selected photo',j and j['status']=='leased' and j['media']['images']==[{'nativeAttachmentPending':True}])
  check('direct response bypasses blocked native command polling',page.evaluate("!__calls.some(x=>x.op==='relayReply8')"))
  fields={'title':'t','explanation':'e','question':'q','answer':'a','activity':'a'};d={'topic':'science','confidence':'observation','title':'t','question':'q','answer':'a','link':'l','en':{'title':'t','question':'q','answer':'a','link':'l'}}
  card={'summary':'fixture','en':'English','ko':'한글','story':'story','storyKo':'이야기','words':[{'en':'apple','ko':'사과','example':'An apple.'}],'quiz':[{'question':'q','choices':['a','b','c'],'answer':0}],'subjects':[dict(id=i,**fields,confidence='observation',en=fields,discovery=[d,d,d]) for i in ['math','science','social','history','geography','korean']]}
  args={k:j[k] for k in ('id','revision','lease')};payload={'nonce':nonce,'provider':'claude','snapshot':snap}
  check('staging not committed',native('call',dict(**payload,method='submitLearningCard',args=dict(**args,card=card)))['localWriteVerified']==False)
  r=native('call',dict(**payload,method='commitLearningCard',args=args));check('same original bundle returns verified receipt against emulated DB',r and r['status']=='committed' and r['localWriteVerified']==True)
  saved=page.evaluate("__db8.get('moa.study.cards.v771').data.get('2026-12-01|2')");check('only approved selected key written',saved==card and page.evaluate("!__db8.get('moa.study.cards.v771').data.has('2026-12-01|1')"))
  page.evaluate('window.__holdPeer=false');panel.get_by_role('button',name='외부 AI 연결 종료').click();page.wait_for_timeout(200);check('stop routed to original dispatcher',page.evaluate("__calls.some(x=>x.op==='relayStop8')"))
  page.evaluate('(n)=>window.MoaInline755.relayRevoke8(n)',nonce);page.evaluate("window.MoaInline755.event({type:'relayStatus8',code:'SESSION_STOPPED'})");check('stop unlocks engine selector',not sel.is_disabled())
  sel.select_option('sol');check('Sol restores original model panel and hides external controls',not panel.is_visible() and page.locator('#moa-r7-legacy-options').is_visible() and page.evaluate("JSON.parse(localStorage.getItem('moa.study.preferences.v771')).model")=='prior-model')
  # New page emulates the service-owned WebView, with no foreground settings/mailbox.
  worker=b.new_page();worker.on('pageerror',lambda e:errors.append(str(e)))
  worker.expose_function('__sha8',lambda a:list(hashlib.sha256(bytes(a)).digest()))
  worker.route('**/*',lambda r:r.abort());worker.set_content('<!doctype html><meta charset=utf-8>')
  worker.evaluate('''()=>{const m=new Map;Object.defineProperty(window,'localStorage',{value:{getItem:k=>m.get(k)??null,setItem:(k,v)=>m.set(k,String(v)),removeItem:k=>m.delete(k)}});localStorage.setItem('moa.study.engine.v7',JSON.stringify({version:1,engine:'claude'}));localStorage.setItem('moa.study.preferences.v771',JSON.stringify({auto:false,background785:true,model:'prior-model'}));Object.defineProperty(crypto,'subtle',{value:{digest:async(a,bytes)=>new Uint8Array(await __sha8([...bytes])).buffer}});Object.defineProperty(crypto,'randomUUID',{value:()=>{let a=crypto.getRandomValues(new Uint8Array(16));a[6]=(a[6]&15)|64;a[8]=(a[8]&63)|128;let h=[...a].map(x=>x.toString(16).padStart(2,'0')).join('');return h.slice(0,8)+'-'+h.slice(8,12)+'-'+h.slice(12,16)+'-'+h.slice(16,20)+'-'+h.slice(20)}});window.MoaBackground785=true;window.MoaRelayWorker805=true;window.__replies805={};window.MoaRelayNative805={reply:(rid,raw)=>{window.__replies805[rid]=JSON.parse(raw)}};window.MoaStudyCurated783=async()=>[{day:'2026-12-01',photoIds:['1','2','v3'],selectionMode:'manual',updatedAt:1}];}''')
  worker.add_script_tag(content=mock+'''\nwindow.__db8=new Map();Object.defineProperty(window,'indexedDB',{value:{open(name){const r={};queueMicrotask(()=>{let db=__db8.get(name);if(!db){db=new DB();db.objectStoreNames={contains:()=>true};db.createObjectStore=()=>{};__db8.set(name,db)}r.result=db;r.onsuccess?.()});return r}}});''')
  worker.evaluate("""()=>{for (const k of ['moa.study.queue.v771','moa.study.bg.status.v785','moa.study.bg.live.v787','moa.study.bg.models.v785','moa.study.active.bg785'])localStorage.setItem(k,'{}');window.__solBefore809=Object.fromEntries(['moa.study.preferences.v771','moa.study.queue.v771','moa.study.bg.status.v785','moa.study.bg.live.v787','moa.study.bg.models.v785','moa.study.active.bg785'].map(k=>[k,localStorage.getItem(k)]));}""")
  worker.add_script_tag(content=src)
  worker.wait_for_function('window.MoaInline755.relayWorkerReady805()',timeout=5000)
  check('service worker ready without foreground settings or command mailbox',worker.evaluate('!window.MoaPeerControl&&window.MoaInline755.relayWorkerReady805()'))
  def service_native(op,data):
   rid=str(uuid.uuid4());worker.evaluate('([op,rid,data])=>{void window.MoaInline755.relayNative8(op,rid,data)}',[op,rid,data]);worker.wait_for_function('(rid)=>!!window.__replies805[rid]',arg=rid,timeout=5000);check('worker callback correlated and no foreground poll result '+op,worker.evaluate('(rid)=>window.MoaInline755.relayTake803(rid)===null',rid));return worker.evaluate('(rid)=>window.__replies805[rid]',rid)
  check('service worker init',service_native('init',{'nonce':nonce,'provider':'claude','key':'2026-12-01|2'})=={'status':'ready'})
  wj=service_native('call',dict(**payload,method='claimLearningJob',args={}))
  check('service worker selected photo claim',wj['status']=='leased')
  wa={k:wj[k] for k in ('id','revision','lease')}
  import copy
  big=copy.deepcopy(card)
  big['story']='English lesson. '*300;big['storyKo']='한글 학습 이야기. '*300
  for subject in big['subjects']:
   subject['explanation']='사진에서 관찰한 내용과 일반 지식을 구분합니다. '*90
   subject['en']['explanation']='Describe an observation and distinguish background knowledge. '*45
   for d in subject['discovery']:
    d['answer']='사진 관찰과 연계 탐구. '*50
    d['en']['answer']='Connect the observation to a learning question. '*20
  size=len(json.dumps(big,ensure_ascii=False).encode());check('large seven-subject payload > 30KiB and within transport limit',30000<size<262144)
  wr=service_native('call',dict(**payload,method='submitLearningCard',args=dict(**wa,card=big)))
  check('large card staged without saving',wr.get('status')=='ready' and wr.get('localWriteVerified') is False and worker.evaluate("!__db8.get('moa.study.cards.v771').data.has('2026-12-01|2')"))
  wr2=service_native('call',dict(**payload,method='submitLearningCard',args=dict(**wa,card=big)))
  check('identical submit retry idempotent',wr2==wr)
  wc=service_native('call',dict(**payload,method='commitLearningCard',args=wa))
  check('worker commit actual adapter readback and notification',wc.get('localWriteVerified') is True and worker.evaluate("!!localStorage.getItem('moa.study.bg.revision.v785')"))
  check('exact approved card saved once',worker.evaluate("__db8.get('moa.study.cards.v771').data.get('2026-12-01|2')")==big and worker.evaluate("!__db8.get('moa.study.cards.v771').data.has('2026-12-01|1')"))
  wc2=service_native('call',dict(**payload,method='commitLearningCard',args=wa))
  check('duplicate commit retains exact receipt',wc2==wc)
  worker.evaluate("localStorage.setItem('moa.study.engine.v7',JSON.stringify({version:1,engine:'sol'}))")
  check('engine change stops further worker requests',service_native('call',dict(**payload,method='claimLearningJob',args={}))['code']=='CONSENT_REQUIRED')
  check('relay-only worker never runs Sol background tick',worker.evaluate("window.MoaInline755.backgroundTick785()==='stop'"))
  check('relay-only worker never rewrites Sol queue, preferences or session metadata',worker.evaluate("Object.entries(window.__solBefore809).every(([k,v])=>localStorage.getItem(k)===v)"))
  # Test-only hook exposes the actual shared closure, not a separate implementation.
  import copy
  invalid=copy.deepcopy(card);invalid.pop('storyKo')
  check('original check777 rejects missing Korean story in shared full-card validator',not worker.evaluate('(c)=>__test811.completeGenerated811(c)',invalid))
  check('original validator accepts full card',worker.evaluate('(c)=>__test811.completeGenerated811(c)',card))
  check('original Sol background save calls shared persistence for another registered photo',worker.evaluate('async(c)=>{await __test811.save("2026-12-01|1",c);return __db8.get("moa.study.cards.v771").data.get("2026-12-01|1").summary===c.summary}',card))
  check('late Sol automatic save cannot overwrite verified external card',worker.evaluate('async(c)=>{try{await __test811.save("2026-12-01|2",c);return false}catch(e){return e.code==="RELAY_CARD_PROTECTED"}}',card))
  check('external committed card remains exact after Sol collision',worker.evaluate("__db8.get('moa.study.cards.v771').data.get('2026-12-01|2')")==big)
  check('shared external persistence never replaces existing Sol card',worker.evaluate('async(c)=>{try{await __test811.save("2026-12-01|1",c,{mode:"external",job:"test",hash:"a".repeat(64),guard:async()=>{},guardSync:()=>true});return false}catch(e){return e.code==="EXISTING_CARD_PROTECTED"}}',card))
  check('external strict mode rejects unregistered photo',worker.evaluate('async(c)=>{try{await __test811.save("2026-12-01|999",c,{mode:"external",job:"test",hash:"a".repeat(64),guard:async()=>{},guardSync:()=>true});return false}catch(e){return true}}',card))
  check('foreground manual Sol regeneration remains supported',page.evaluate('async(c)=>{await __test811.save("2026-12-01|2",c);return __db8.get("moa.study.cards.v771").data.get("2026-12-01|2").summary===c.summary}',dict(card,summary='manual refresh')))
  check('manual regeneration removes old external writer marker',page.evaluate("!__db8.get('moa.study.cards.v771').data.has('__moa_relay_r6__:2026-12-01|2')"))
  b.close()
except Exception as e:errors.append(str(e));print('BROWSER_FAIL',str(e)[:500])
report={'scope':'R811 exact shared save closure + existing UI + isolated service worker JavaScript callback simulation, storage emulator, synthetic large card; not physical Android or actual model','pass':sum(x['pass'] for x in res),'total':len(res),'tests':res,'errors':errors};(p/'qa/browser-result.json').write_text(json.dumps(report,ensure_ascii=False,indent=2));print(json.dumps(report,ensure_ascii=False,indent=2))
if errors:raise SystemExit(1)
