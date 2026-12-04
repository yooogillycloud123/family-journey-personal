"""Synthetic browser regression for the exact Java-embedded focus script. No live site scraping."""
import json,re,pathlib,os,sys,zipfile
from playwright.sync_api import sync_playwright
source=pathlib.Path(__file__).with_name("MoaGalleryLife835.java").read_text()
focus=json.loads(re.search(r'private static final String FOCUS=("(?:\\.|[^"\\])*");',source).group(1))
clear=json.loads(re.search(r'private static final String CLEAR=("(?:\\.|[^"\\])*");',source).group(1))
fixture='''<html><head></head><body><main><form><input value="put away"></form><section id="player"><iframe id="yt" src="about:blank"></iframe><button id="next">Next</button></section><div id="caption">Put away whatever comes next.</div></main><aside id="known"><ins class="adsbygoogle">banner</ins></aside><div id="promos"></div></body></html>'''
promo='''<aside id="promo"><p>Hey there! I'm Stacy, your AI English tutor</p><p>Wanna check your real English level?</p><button>Free English Accent Test</button><a href="https://fluently.ai">Fluently: AI English Coach</a></aside>'''
with sync_playwright() as p:
 browser=p.chromium.launch(executable_path=os.environ.get("CHROME_BIN"),args=["--no-sandbox"])
 page=browser.new_page()
 page.route("https://youglish.com/**",lambda r:r.fulfill(status=200,content_type="text/html",body=fixture))
 page.goto("https://youglish.com/pronounce/put%20away/english")
 page.evaluate(focus)
 assert page.locator("ins").is_hidden()
 assert page.locator("#yt").is_visible() and page.locator("#next").is_visible() and page.locator("#caption").is_visible()
 page.locator("#promos").evaluate("(el,html)=>{el.innerHTML=html}",promo)
 page.wait_for_function("document.getElementById('promo').closest('[data-moa-focus841]')!==null")
 assert page.locator("#promo").is_hidden()
 assert page.locator("#caption").is_visible() and page.locator("form").is_visible()
 page.evaluate(focus)
 assert page.locator("#moa-study-focus-841").count()==1
 page.evaluate(clear)
 assert page.locator("#promo").is_visible() and page.locator("ins").is_visible()
 assert page.locator("[data-moa-focus841]").count()==0
 page.evaluate(focus)
 assert page.locator("#promo").is_hidden()
 page.evaluate(clear)
 page.route("https://example.com/**",lambda r:r.fulfill(status=200,content_type="text/html",body=fixture))
 page.goto("https://example.com/")
 page.evaluate(focus)
 assert page.locator("ins").is_visible()
 browser.close()
with zipfile.ZipFile(sys.argv[1]) as z:
 d=z.read("classes27.dex")
 for key in (b"data-moa-focus841",b"onCreateWindow",b"moa-study-focus-841",b"free english accent test",b"MoaChunks839",b"retainEntry"):
  assert key in d,key
print("R841_SYNTHETIC_DYNAMIC_PROMO_REVERSAL_AND_PLAYER_PRESERVATION_PASS")
