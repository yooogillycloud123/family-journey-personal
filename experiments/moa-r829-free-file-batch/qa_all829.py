import sys,zipfile,json,re,asyncio,pathlib,os
from playwright.async_api import async_playwright
apk=pathlib.Path(sys.argv[1]);js=zipfile.ZipFile(apk).read('assets/web/moa-r755-inline-ai.js').decode()
# Run the exact patched full app asset with only the surrounding host/AI calls mocked.
# Actual Chromium IndexedDB, canonical normalize, schema validator, writeStudy811, save/readback.
anchor='window.MoaInline755={freeResult827,'
assert js.count(anchor)==1
# Expose test-only state/adapter controls within the closure. Stop before unrelated timers/migrations/styles.
js=js[:js.index(anchor)]+'''window.__freeQA={
 setNative(x){externalNative817=x;externalSeen817=Date.now()},
 setCommand(fn){command=fn},
 setRows(fn){window.MoaStudyCurated783=fn},
 setScopeClock(){externalSeen817=Date.now()},
 setBusy(x){freeBusy827=x},
 start:freeStart827,reopen:freeReopen827,importCard:freeImport827,parse:freeParse827,
 loaded:freeLoad827,existing:freeExisting827,valid:freeValidCard827,hash:freeHash827,
 getStatus:()=>freeStatus827,readiness:()=>storageReady771&&!!studyDB771,allowed:freeAllowed827,
 mount(){const f=makeFreePanel827();document.body.append(f.panel);freePaint827();return f.panel.id},
 result:freeResult827,scope:freeScope827,contract:freeContract827,
 setMode(v){localStorage.setItem(modeKey825,v)},setEngine(v){setEngine7(localStorage,v)},
 pending:()=>freeLoad827(),queue:freeQueue829,group:freeGroup829,read:freeRead829,writeStudy811,
};})();'''
async def main():
 async with async_playwright() as p:
  browser=await p.chromium.launch(executable_path=os.environ.get('CHROME_BIN','/usr/bin/google-chrome'),args=['--no-sandbox','--disable-dev-shm-usage'])
  page=await browser.new_page(viewport={'width':384,'height':832})
  errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
  await page.route('http://127.0.0.1:8765/**',lambda route:route.fulfill(status=200,content_type='text/html',body='<html><head></head><body></body></html>'))
  await page.goto('http://127.0.0.1:8765/')
  await page.evaluate('''()=>{localStorage.setItem('moa.study.engine.v7',JSON.stringify({version:1,engine:'chatgpt'}));localStorage.setItem('moa.external.mode825','semi');window.MoaStudyCurated783=async()=>[];window.MoaPeerControl={request:async()=>{}};window.MoaRelayWorker805=false;window.MoaBackground785=false;}''')
  await page.add_script_tag(content=js)
  await page.wait_for_function('window.__freeQA?.readiness()')
  result=await page.evaluate('''async()=>{
    const q=window.__freeQA; const assertions=[];const assert=(v,n)=>{if(!v)throw Error(n);assertions.push(n)};
    const rows=[{day:'2026-12-01',photoIds:['111','v222','333'],updatedAt:123456,moments:[],body:''}];
    q.setRows(async()=>rows);q.setNative({externalAuto815:false,externalRunning815:false,externalSemi825:false,dialog817:false});
    q.mount();assert(document.getElementById('moa-free827').style.display==='grid','free panel visible for ChatGPT semi');
    assert(q.allowed(),'free ready without MCP');
    const calls=[];let rejectHash=false;let prepKeys=[];const hashes={'2026-12-01|111':'a'.repeat(64),'2026-12-01|v222':'b'.repeat(64),'2026-12-01|333':'c'.repeat(64)};
    q.setCommand(async(op,body,id)=>{
     calls.push(op);
     setTimeout(()=>{
      q.setScopeClock();
      if(op==='free827Prepare'){prepKeys=body.keys;q.result(id,{status:'prepared',token:crypto.randomUUID(),rows:body.keys.map(key=>({key,sha:hashes[key],kind:key.includes('|v')?'video':'photo',frames:key.includes('|v')?3:1}))})}
      else if(op==='free827Share'){window.__prompt=body.prompt;q.result(id,{status:'opened',route:'chatgpt'})}
      else if(op==='free827Verify')q.result(id,{status:'verified',rows:body.keys.map(key=>({key,sha:rejectHash?'d'.repeat(64):hashes[key]}))});
      else q.result(id,{status:'discarded'});
     },10);return id;
    });
    await q.start(3);const batch=q.loaded();assert(batch?.rows.length===3,'three real scope entries prepared (mock media)');
    assert(calls.join(',')==='free827Prepare,free827Share','one action prepares and opens native share');
    assert(window.__prompt.includes(batch.packetId)&&!prepKeys.some(k=>window.__prompt.includes(k)),'prompt bound to packet, no private registered keys');
    const f={title:'fixture',explanation:'fixture',question:'fixture',answer:'fixture',activity:'fixture'},d={title:'fixture',question:'fixture',answer:'fixture',link:'fixture'};
    const card={summary:'fixture',en:'fixture',ko:'fixture',story:'fixture',storyKo:'fixture',words:Array.from({length:3},()=>({en:'word',ko:'단어',example:'fixture',exampleKo:'예제'})),quiz:Array.from({length:2},()=>({question:'fixture',questionKo:'예제',choices:['a','b','c'],choicesKo:['가','나','다'],answer:0})),dialogue:Array.from({length:4},()=>({question:'fixture',questionKo:'예제',answer:'fixture',answerKo:'예제',pattern:'fixture',alternatives:[{en:'fixture',ko:'예제'}]})),subjects:['math','science','social','history','geography','korean'].map(id=>({id,...f,confidence:'needs_verification',en:f,discovery:Array.from({length:3},()=>({topic:id,...d,confidence:'needs_verification',en:d}))}))};
    assert(q.valid(card),'exact R791 validator accepted fixture');
    const make=(ids,packetId=batch.packetId)=>JSON.stringify({format:'MOA_FREE_BATCH_R791_V1',packetId,cards:ids.map(item=>({item,card}))});
    await q.importCard(make([1],crypto.randomUUID()));assert(!(await q.existing(batch.rows[0].key)).exists,'wrong packet rejected without write');
    rejectHash=true;await q.importCard(make([1]));assert(!(await q.existing(batch.rows[0].key)).exists,'changed source hash rejected without write');rejectHash=false;
    await q.importCard(make([1]));assert((await q.existing(batch.rows[0].key)).marker?.job===batch.packetId+':1','first card durable original store marker');assert(q.loaded()?.packetId===batch.packetId,'partial batch preserved');
    await q.importCard(make([1]));assert(q.loaded()?.packetId===batch.packetId,'retry exact first card idempotent');
    await q.importCard(make([2,3]));assert(!q.loaded(),'three cards all committed and batch closed: '+q.getStatus());
    for(const r of batch.rows){const stored=await q.existing(r.key);assert(stored.exists&&await q.hash(stored.value)===await q.hash(card),'actual IDB readback item '+r.item)}
    // New queue: 13 pending photos plus 2 videos; one existing card and one unregistered item are excluded.
    const extra=['444','555','666','777','888','999','1001','1002','1003','1004','1005','1006','1007','v1008','v1009'];
    rows[0].photoIds=['111','v222','333',...extra];
    for(const id of extra)hashes['2026-12-01|'+id]='e'.repeat(64);
    q.setRows(async()=>rows);
    assert(Array.from(document.querySelectorAll('#moa-free827 select option')).some(o=>o.value==='all'),'all option visible');
    assert(q.group(Array.from({length:12},(_,i)=>'2026-12-01|v'+(2000+i))).length===5,'video budget splits at 30 frames');
    await q.start('all');const b1=q.loaded(),queue=q.queue();
    assert(queue?.keys.length===15&&b1?.rows.length===10,'all captures all 15 pending, first group 10');
    assert(!queue.keys.some(k=>['2026-12-01|111','2026-12-01|v222','2026-12-01|333'].includes(k)),'already saved excluded');
    const makeBatch=(batch,ids)=>JSON.stringify({format:'MOA_FREE_BATCH_R791_V1',packetId:batch.packetId,cards:ids.map(item=>({item,card}))});
    await q.importCard(makeBatch(b1,[1,2,3,4,5,6,7,8,9,10]));
    assert(!q.loaded()&&q.queue()?.id===queue.id,'whole first group saved, queue preserved: '+q.getStatus());
    assert(q.queue().keys.length===15,'snapshot retained in storage');
    // A newly registered item after queue creation is not silently included; removed item skipped.
    rows[0].photoIds=rows[0].photoIds.filter(id=>id!=='1007');rows[0].photoIds.push('1010');hashes['2026-12-01|1010']='f'.repeat(64);
    await q.start('all');const b2=q.loaded();
    assert(b2?.rows.length===4&&!b2.rows.some(r=>r.key.endsWith('|1010')||r.key.endsWith('|1007')),'next group resumes, skips removed, excludes new item');
    const response=makeBatch(b2,[1,2,3,4]);
    q.setCommand(async(op,body,id)=>{
     if(op==='free827Pick'||op==='free827Clipboard'){
      setTimeout(()=>{q.setScopeClock();const chunks=response.match(/[\\s\\S]{1,24000}/g);chunks.forEach((text,index)=>q.result(id,{status:'fileChunk',index,total:chunks.length,text}));q.result(id,{status:'fileComplete',total:chunks.length})},10);return id;
     }
     setTimeout(()=>{q.setScopeClock();if(op==='free827Verify')q.result(id,{status:'verified',rows:body.keys.map(key=>({key,sha:hashes[key]}))});else q.result(id,{status:'discarded'})},10);return id
    });
    await q.read('free827Pick');
    assert(document.querySelector('#moa-free827 textarea').value===response,'native file chunks assembled and validated');
    await q.importCard(response);
    assert(!q.loaded()&&!q.queue(),'all snapshot complete and cleared');
    assert(!(await q.existing('2026-12-01|1010')).exists,'new registration not processed without consent');
    q.setEngine('sol');q.mount();assert(document.querySelectorAll('#moa-free827')[1].style.display==='none','Sol hides Free panel');
    return {assertions,calls,final:q.getStatus()};
  }''')
  print(json.dumps({'result':result,'pageErrors':errors},ensure_ascii=False,indent=2))
  assert not errors,errors
  await browser.close()
asyncio.run(main())