#!/usr/bin/env python3
"""Reviewed creator-owned sources -> unified, deduplicated timed caption index.
No YouTube caption scraping. New revisions from these two reviewed repositories
can be checked with --refresh; license bytes and published digests must match.
"""
import gzip,hashlib,json,re,sqlite3,sys,pathlib,urllib.request,os
SOURCES=[
 dict(repo="samuelandaudreymedianetwork/samuel-and-audrey-youtube-transcripts-en",rev="a84ca0e1fbf0904418e581c7fa797c23e895e780",file="samuel-and-audrey-youtube-transcripts-en_segments.jsonl.gz",sha="5815f9b85194cc5d6d628310d3b7dd13a41c05ebc90d21a3c95020bc615be3e6",kind="segment",doi="10.5281/zenodo.18665704",minimum=233285),
 dict(repo="samuelandaudreymedianetwork/nomadic-samuel-youtube-transcripts-corpus",rev="a502fccaecf0eda03a60e5127d2ddb60c5a89959",file="nomadic-samuel-youtube-transcripts.jsonl.gz",sha="b572c014b4e8827a345120d16954214e8e0f77b3a4ad33bb6fd327ed7aabd9d6",kind="srt",doi="10.5281/zenodo.18665640",minimum=143)]
LICENSE_SHA="2cbdc48c2204869175a999956b8be6d3fbf1b0f00397da43c85ee072e7a8f841"
ATTR="Samuel & Audrey Media Network — Samuel & Audrey and Nomadic Samuel English transcript corpora, CC BY-NC 4.0. Adapted into a searchable timed index; source captions may contain errors. Personal noncommercial use. Sources: https://doi.org/10.5281/zenodo.18665704 and https://doi.org/10.5281/zenodo.18665640."
def sha(b):return hashlib.sha256(b).hexdigest()
def get(url,limit):
 req=urllib.request.Request(url,headers={"User-Agent":"MOA-Caption-Index/1.0","Accept":"*/*"})
 with urllib.request.urlopen(req,timeout=60) as r:
  b=r.read(limit+1)
 assert len(b)<=limit,url
 return b
def norm(s):return re.sub(r"[^a-z0-9']+"," ",s.lower().replace("’","'")).strip()
def timed(srt):
 pat=re.compile(r"(?m)^(\d{1,3}):(\d{2}):(\d{2})[,.](\d{3})\s*-->\s*(\d{1,3}):(\d{2}):(\d{2})[,.](\d{3})[^\n]*\n")
 def ms(t):h,m,s,f=map(int,t);return ((h*60+m)*60+s)*1000+f
 for block in re.split(r"\n\s*\n",srt.replace("\r","").strip()):
  m=pat.search(block)
  if m:yield ms(m.groups()[:4]),ms(m.groups()[4:])," ".join(block[m.end():].split())
def main(out,refresh=False):
 out.mkdir(parents=True,exist_ok=True);rows={};provenance=[];source_counts=[]
 for original in SOURCES:
  x=dict(original)
  if refresh:
   x["rev"]=json.loads(get("https://api.github.com/repos/"+x["repo"]+"/git/ref/heads/main",100000))["object"]["sha"]
  assert re.fullmatch(r"[a-f0-9]{40}",x["rev"])
  root="https://raw.githubusercontent.com/"+x["repo"]+"/"+x["rev"]+"/"
  assert sha(get(root+"LICENSE.txt",10000))==LICENSE_SHA,"license changed, review required"
  sums=get(root+"SHA256SUMS.txt",100000).decode()
  matches=[m.group(1) for m in re.finditer(r"(?m)^([a-f0-9]{64})  "+re.escape(x["file"])+r"$",sums)]
  assert len(matches)==1
  if not refresh:assert matches[0]==x["sha"]
  x["sha"]=matches[0];raw=out/x["file"]
  if not raw.exists() or sha(raw.read_bytes())!=x["sha"]:raw.write_bytes(get(root+x["file"],40000000))
  assert sha(raw.read_bytes())==x["sha"]
  n=0;accepted=0;ids=set()
  with gzip.open(raw,"rt",encoding="utf-8") as f:
   for line in f:
    n+=1;assert n<=500000
    obj=json.loads(line);ident=obj.get("video_id")
    if not isinstance(ident,str) or not re.fullmatch(r"[A-Za-z0-9_-]{11}",ident):continue
    if str(obj.get("language") or obj.get("lang") or "en").lower().split("-")[0] not in ("en","eng"):continue
    title=str(obj.get("title") or obj.get("youtube_title") or ident)[:400]
    candidates=[(obj.get("start_ms"),obj.get("end_ms"),obj.get("text"))] if x["kind"]=="segment" else timed(obj.get("srt") or "")
    for s,e,t in candidates:
     if not isinstance(t,str) or not t.strip() or len(t)>2000:continue
     if not isinstance(s,(int,float)) or not isinstance(e,(int,float)) or not 0<=s<e<=360000000:continue
     rows.setdefault(ident,[]).append((int(s),int(e),t.strip(),title));accepted+=1;ids.add(ident)
  assert n>=x["minimum"] and accepted>=1000,(x["repo"],n,accepted)
  provenance.append(dict(repo=x["repo"],revision=x["rev"],source_sha256=x["sha"],doi=x["doi"],videos=len(ids),cues=accepted))
  print("R849_SOURCE",x["repo"],n,len(ids),accepted);source_counts.append(accepted)
 db=out/"moa-utterance847.sqlite"
 if db.exists():db.unlink()
 conn=sqlite3.connect(db)
 conn.executescript("""PRAGMA journal_mode=OFF; PRAGMA synchronous=OFF;
 CREATE TABLE cues (id INTEGER PRIMARY KEY, video TEXT NOT NULL,title TEXT NOT NULL,start_ms INTEGER NOT NULL,end_ms INTEGER NOT NULL,text TEXT NOT NULL,next_text TEXT NOT NULL,next_end INTEGER NOT NULL);
 CREATE VIRTUAL TABLE phrase USING fts4(search,tokenize=unicode61);
 CREATE TABLE info(key TEXT PRIMARY KEY,value TEXT NOT NULL);
 CREATE INDEX cue_time ON cues(video,start_ms);
 """)
 records=0
 for ident,rr in sorted(rows.items()):
  # Dedup same video, time and text across sources, independent of title.
  unique={}
  for s,e,t,title in rr:unique.setdefault((s,e,norm(t)),(s,e,t,title))
  rr=sorted(unique.values(),key=lambda x:(x[0],x[1],x[2]))
  for i,(s,e,t,title) in enumerate(rr):
   nt="";ne=e
   if i+1<len(rr):
    ns,ee,tt,_=rr[i+1]
    if s<ns and -1000<=ns-e<=1500 and ee-s<=25000:nt=tt;ne=ee
   n=norm(t+" "+nt)
   if not n:continue
   records+=1
   conn.execute("INSERT INTO cues VALUES(?,?,?,?,?,?,?,?)",(records,ident,title,s,e,t,nt,ne))
   conn.execute("INSERT INTO phrase(docid,search) VALUES(?,?)",(records,n))
 assert records>=233266 and len(rows)>=1397,(records,len(rows))
 conn.executemany("INSERT INTO info VALUES(?,?)",[(k,str(v)) for k,v in {"source":ATTR,"videos":len(rows),"cues":records}.items()])
 conn.commit()
 for q in ("put away","look at","can you","I want to","in the morning"):
  n=conn.execute("SELECT count(*) FROM phrase WHERE phrase MATCH ?",('"'+norm(q)+'"',)).fetchone()[0]
  print("R849_QUERY",q,n);assert n>0
 assert conn.execute("PRAGMA integrity_check").fetchone()[0]=="ok";conn.execute("VACUUM");conn.close()
 digest=sha(db.read_bytes())
 meta={"schema":1,"sha256":digest,"bytes":db.stat().st_size,"videos":len(rows),"cues":records,"source":ATTR,"sources":provenance,"license":"CC BY-NC 4.0","license_url":"https://creativecommons.org/licenses/by-nc/4.0/"}
 (out/"moa-utterance847.json").write_text(json.dumps(meta,ensure_ascii=False))
 assert db.stat().st_size<=240000000
 print("R849_CORPUS_INTEGRITY_PASS",json.dumps(meta,ensure_ascii=False))
if __name__=="__main__":main(pathlib.Path(sys.argv[1]),"--refresh" in sys.argv)
