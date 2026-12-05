"""Exercise exact APK index and player UI with a simulated official API.
This test does not establish live YouTube playback or spoken audio accuracy."""
import json,sqlite3,sys,zipfile,hashlib,tempfile,pathlib,os,re
from playwright.sync_api import sync_playwright
with zipfile.ZipFile(sys.argv[1]) as z,tempfile.TemporaryDirectory() as tmp:
 meta=json.loads(z.read("assets/moa-utterance847.json"))
 path=pathlib.Path(tmp)/"index.sqlite";path.write_bytes(z.read("assets/moa-utterance847.sqlite"))
 assert hashlib.sha256(path.read_bytes()).hexdigest()==meta["sha256"]
 assert path.stat().st_size==meta["bytes"]
 c=sqlite3.connect(path);assert c.execute("PRAGMA integrity_check").fetchone()[0]=="ok"
 assert meta["videos"]>=1397 and meta["cues"]>=233266 and len(meta["sources"])==2
 assert sum(x["videos"] for x in meta["sources"])>=1500
 def norm(t):return re.sub(r"[^a-z0-9']+"," ",t.lower().replace("’","'")).strip()
 def has(t,q):return " "+q+" " in " "+norm(t)+" "
 def search(q):
  out=[];seen=set();q=norm(q)
  for vid,title,s,e,t,nt,ne in c.execute("SELECT c.video,c.title,c.start_ms,c.end_ms,c.text,c.next_text,c.next_end FROM phrase JOIN cues c ON c.id=phrase.docid WHERE phrase MATCH ? ORDER BY c.video,c.start_ms",('"'+q+'"',)):
   if not has(t,q):
    if not nt or has(nt,q) or not has(t+" "+nt,q):continue
    t=t+" "+nt;e=ne
   if vid in seen:continue
   seen.add(vid);out.append(dict(id=vid,title=title,start=s,end=e,caption=t))
  return out
 for q in ("put away","look at","can you","I want to","in the morning"):
  hits=search(q);print("R847_DISTINCT_VIDEO_MATCHES",q,len(hits));assert hits
 hits=search("put away");assert len(hits)>=2
 rows=hits[:3];data=dict(query="put away",results=rows,count=len(hits),videoCount=len(hits),source=meta["source"],corpusVideos=meta["videos"],corpusCues=meta["cues"])
 template=z.read("assets/moa-utterance847.html").decode();html=template.replace("/*MOA_DATA847*/null",json.dumps(data).replace("<","\\u003c"))
 dex=z.read("classes27.dex");assert b"MoaUtterance847" in dex and b"openYouGlish847" in dex and b"MoaVoice845" in dex
 with sync_playwright() as p:
  browser=p.chromium.launch(executable_path=os.environ.get("CHROME_BIN"),args=["--no-sandbox"])
  page=browser.new_page();errors=[];page.on("pageerror",lambda e:errors.append(str(e)))
  fake="""window.calls=[];window.YT={Player:class{constructor(id,o){window.events=o.events;setTimeout(()=>o.events.onReady(),0)}cueVideoById(x){calls.push(['cue',x])}loadVideoById(x){calls.push(['load',x])}getAvailablePlaybackRates(){return [0.75,1,1.25]}setPlaybackRate(x){calls.push(["speed",x])}getPlayerState(){return 2}playVideo(){calls.push(['play'])}pauseVideo(){calls.push(['pause'])}}};window.onYouTubeIframeAPIReady();"""
  page.route("https://www.youtube.com/iframe_api",lambda r:r.fulfill(status=200,content_type="application/javascript",body=fake))
  page.route("https://com.juhyeon.familyjournea/",lambda r:r.fulfill(status=200,content_type="text/html",body=html))
  page.goto("https://com.juhyeon.familyjournea/");page.wait_for_function("window.calls&&calls.length===1")
  assert page.locator("#caption mark").count()>=1
  assert page.locator("#caption").inner_text()==rows[0]["caption"]
  page.click("#play");assert page.evaluate("calls.at(-1)[1].videoId")==rows[0]["id"]
  assert page.evaluate("calls.at(-1)[1].startSeconds") == max(0,rows[0]["start"]/1000-.4)
  assert page.evaluate("calls.at(-1)[1].endSeconds")==rows[0]["end"]/1000+.3
  page.evaluate("events.onStateChange({data:1});events.onStateChange({data:0})");assert page.locator("#caption").inner_text()==rows[1]["caption"]
  page.click("#repeat");assert page.evaluate("calls.at(-1)[1].videoId")==rows[1]["id"]
  page.click("#rewind");assert page.evaluate("calls.at(-1)[1].startSeconds")==max(0,rows[1]["start"]/1000-5.4)
  page.check("#loop");page.evaluate("events.onStateChange({data:1});events.onStateChange({data:0})");assert page.locator("#caption").inner_text()==rows[1]["caption"]
  page.uncheck("#loop")
  page.click("#prev");assert page.locator("#caption").inner_text()==rows[0]["caption"]
  page.uncheck("#auto");page.evaluate("events.onStateChange({data:1});events.onStateChange({data:0})");assert page.locator("#caption").inner_text()==rows[0]["caption"]
  page.click("#next");assert page.locator("#caption").inner_text()==rows[1]["caption"]
  page.evaluate("events.onError({data:153})");assert "153" in page.locator("#state").inner_text()
  page.evaluate("events.onAutoplayBlocked()");assert "자동 재생이 제한" in page.locator("#state").inner_text()
  assert not errors,errors
  browser.close()
print("R849_MULTI_SOURCE_SEARCH_REPEAT_REWIND_SPEED_MOCK_PASS")
