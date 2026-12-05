"""Synthetic test of exact embedded quota check. Real provider playback is not claimed."""
import json,re,pathlib,os,sys,zipfile
from playwright.sync_api import sync_playwright
root=pathlib.Path(__file__).parent
source=(root/"MoaProviderPolicy851.java").read_text()
script=json.loads(re.search(r'public static final String QUOTA_JS=("(?:\\.|[^"\\])*");',source).group(1))
with sync_playwright() as p:
 browser=p.chromium.launch(executable_path=os.environ.get("CHROME_BIN"),args=["--no-sandbox"])
 page=browser.new_page()
 page.route("https://youglish.com/**",lambda r:r.fulfill(status=200,content_type="text/html",body="<body><div id='message'>Search ready</div></body>"))
 page.goto("https://youglish.com/pronounce/put%20away/english")
 assert page.evaluate(script) is False
 for msg in ["Daily search quota has exceeded","Daily search quota has been exceeded","Daily search limit reached","You have exceeded your daily search quota"]:
  page.locator("#message").evaluate("(e,t)=>e.textContent=t",msg);assert page.evaluate(script) is True,msg
 for msg in ["Daily search requests: 20","Login is required","No matches found","Network unavailable","Next video"]:
  page.locator("#message").evaluate("(e,t)=>e.textContent=t",msg);assert page.evaluate(script) is False,msg
 page.route("https://captionsearch.app/**",lambda r:r.fulfill(status=200,content_type="text/html",body="<body>Daily search quota has exceeded</body>"))
 page.goto("https://captionsearch.app/search/?q=put+away");assert page.evaluate(script) is False
 browser.close()
with zipfile.ZipFile(sys.argv[1]) as z:
 dex=z.read("classes27.dex")
 for needle in (b"MoaProvider851",b"MoaProviderPolicy851",b"captionsearch.app",b"quotaDetectedAt",b"MoaUtterance847",b"MoaCorpus849",b"flush",b"MoaGalleryLife835"):
  assert needle in dex,needle
 src=(root/"MoaProvider851.java").read_text()
 assert "next.equals(provider)" in src and "MoaProviderPolicy851.same(active.query,q)" in src
 assert 'switchTo("caption",true)' in src and 'response.getStatusCode()==429' in src
 assert "removeAllCookies" not in src and "removeSessionCookies" not in src
 assert 'path("/search/").appendQueryParameter("q",q)' in src
print("R851_SCOPED_QUOTA_FIXTURE_AND_PROVIDER_CONTINUITY_PASS")
