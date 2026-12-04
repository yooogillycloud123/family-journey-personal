#!/usr/bin/env python3
"""Build a private noncommercial timed-caption search pack from a creator-published snapshot.
No YouTube scraping, media downloads, or user data. Preserve source attribution."""
import gzip,hashlib,json,re,sqlite3,sys,pathlib,urllib.request
REV="a84ca0e1fbf0904418e581c7fa797c23e895e780"
NAME="samuel-and-audrey-youtube-transcripts-en_segments.jsonl.gz"
ROOT="https://raw.githubusercontent.com/samuelandaudreymedianetwork/samuel-and-audrey-youtube-transcripts-en/"+REV+"/"
SHA="5815f9b85194cc5d6d628310d3b7dd13a41c05ebc90d21a3c95020bc615be3e6"
LICENSE="CC BY-NC 4.0"
ATTR="Samuel & Audrey Media Network — English transcript corpus (2012–2026), CC BY-NC 4.0. Original captions may contain transcription errors. Source: https://doi.org/10.5281/zenodo.18665704"
def norm(s):return re.sub(r"[^a-z0-9']+"," ",s.lower().replace("’","'")).strip()
def main(out):
 out.mkdir(parents=True,exist_ok=True)
 raw=out/"source.jsonl.gz"
 if not raw.exists():
  with urllib.request.urlopen(ROOT+NAME,timeout=60) as r: data=r.read(25000001)
  assert len(data)<=25000000
  raw.write_bytes(data)
 assert hashlib.sha256(raw.read_bytes()).hexdigest()==SHA,"source digest mismatch"
 rows={};total=0
 with gzip.open(raw,"rt",encoding="utf-8") as f:
  for line in f:
   x=json.loads(line);total+=1
   ident=x.get("video_id");text=x.get("text");s=x.get("start_ms");e=x.get("end_ms")
   if not isinstance(ident,str) or not re.fullmatch(r"[A-Za-z0-9_-]{11}",ident):continue
   if not isinstance(text,str) or not text.strip() or len(text)>2000:continue
   if not isinstance(s,(int,float)) or not isinstance(e,(int,float)) or not 0<=s<e<=360000000:continue
   if str(x.get("language") or x.get("lang") or "en").lower().split("-")[0] not in ("en","eng"):continue
   title=str(x.get("title") or x.get("youtube_title") or ident)[:400]
   rows.setdefault(ident,[]).append((int(s),int(e),text.strip(),title))
 assert total==233285,total
 assert len(rows)>=1200,len(rows)
 db=out/"moa-utterance847.sqlite"
 if db.exists():db.unlink()
 conn=sqlite3.connect(db)
 conn.executescript("""PRAGMA journal_mode=OFF; PRAGMA synchronous=OFF;
 CREATE TABLE cues (id INTEGER PRIMARY KEY, video TEXT NOT NULL,title TEXT NOT NULL,start_ms INTEGER NOT NULL,end_ms INTEGER NOT NULL,text TEXT NOT NULL,next_text TEXT NOT NULL,next_end INTEGER NOT NULL);
 CREATE VIRTUAL TABLE phrase USING fts4(search,tokenize=unicode61);
 CREATE TABLE info(key TEXT PRIMARY KEY,value TEXT NOT NULL);
 """)
 records=0
 for ident, rr in sorted(rows.items()):
  rr=sorted(set(rr),key=lambda x:(x[0],x[1],x[2]))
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
 assert records>=200000,records
 conn.executemany("INSERT INTO info VALUES(?,?)",[(k,str(v)) for k,v in {"source":ATTR,"revision":REV,"source_sha256":SHA,"videos":len(rows),"cues":records}.items()])
 conn.commit()
 print("R847_CORPUS",len(rows),records)
 for q in ("put away","look at","can you","I want to","in the morning"):
  n=conn.execute("SELECT count(*) FROM phrase WHERE phrase MATCH ?",('"'+norm(q)+'"',)).fetchone()[0]
  print("R847_QUERY",q,n);assert n>0,q
 assert conn.execute("PRAGMA integrity_check").fetchone()[0]=="ok"
 conn.execute("VACUUM");conn.close()
 meta={"sha256":hashlib.sha256(db.read_bytes()).hexdigest(),"bytes":db.stat().st_size,"videos":len(rows),"cues":records,"source":ATTR,"revision":REV,"license":LICENSE,"license_url":"https://creativecommons.org/licenses/by-nc/4.0/","source_url":ROOT+NAME}
 (out/"moa-utterance847.json").write_text(json.dumps(meta,ensure_ascii=False))
 print("R847_CORPUS_INTEGRITY_PASS",json.dumps(meta))
if __name__=="__main__":main(pathlib.Path(sys.argv[1]))
