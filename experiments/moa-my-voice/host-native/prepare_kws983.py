"""Fetch immutable public Korean KWS weights; verify upstream content and generate BPE commands."""
import hashlib,json,pathlib,sys,urllib.request
import sentencepiece as spm
import sherpa_onnx
import numpy as np
import soundfile as sf
ROOT="https://huggingface.co"
REPO="kairess/ko-kws-zipformer-tiny"
REV="c2430dd975019802a68077e0fc4dd0521ae193e9"
out=pathlib.Path(sys.argv[1]);out.mkdir(parents=True,exist_ok=True)
def read(url):
    with urllib.request.urlopen(url,timeout=90) as f:return f.read()
meta=json.loads(read(f"{ROOT}/api/models/{REPO}/revision/{REV}?blobs=true"))
assert meta["sha"]==REV and meta["cardData"]["license"]=="apache-2.0"
siblings={x["rfilename"]:x for x in meta["siblings"]}
def get(n,dest):
    x=siblings[n];b=read(f"{ROOT}/{REPO}/resolve/{REV}/{n}")
    assert len(b)==x["size"],(n,len(b),x)
    lfs=x.get("lfs")
    if lfs:assert hashlib.sha256(b).hexdigest()==lfs["sha256"],n
    else:assert hashlib.sha1(b"blob "+str(len(b)).encode()+b"\0"+b).hexdigest()==x["blobId"],n
    dest.write_bytes(b)
    return b
names=["encoder.int8.onnx","decoder.int8.onnx","joiner.int8.onnx","tokens.txt","bpe.model"]
for n in names:get(n,out/n)
assert hashlib.sha256((out/names[0]).read_bytes()).hexdigest()=="af27dc0c6513d84a310b300cd8757d95b24911e2374f8dc83af5162b4f28b331"
sp=spm.SentencePieceProcessor(model_file=str(out/"bpe.model"))
tokens={l.rsplit(maxsplit=1)[0] for l in (out/"tokens.txt").read_text().splitlines() if l.strip()}
def write(name,phrases,threshold):
    lines=[]
    for phrase,label in phrases:
        p=sp.encode(phrase,out_type=str)
        assert p and all(x in tokens and x!="<unk>" for x in p),(phrase,p)
        lines.append(" ".join(p)+f" :1.0 #{threshold} @{label}")
    (out/name).write_text("\n".join(lines)+"\n")
write("wake.txt",[("모아야","WAKE")],0.70)
write("commands.txt",[("녹음 시작","START"),("녹음 저장","SAVE"),("녹음 중지","SAVE"),("녹음 종료","SAVE"),("잠시 멈춰","PAUSE"),("녹음 일시 정지","PAUSE"),("다시 녹음해","RESUME"),("계속 녹음해","RESUME"),("녹음 재개","RESUME"),("녹음 상태","STATUS"),("새로 녹음해","RESTART"),("음성 대기 종료","EXIT"),("음성 비서 종료","EXIT")],0.65)
def spot(key,threshold):
    return sherpa_onnx.KeywordSpotter(tokens=str(out/"tokens.txt"),encoder=str(out/names[0]),decoder=str(out/names[1]),joiner=str(out/names[2]),keywords_file=str(out/key),num_threads=1,keywords_score=1.0,keywords_threshold=threshold,num_trailing_blanks=2,provider="cpu")
def run(k,x,sr=16000):
    stream=k.create_stream();hits=[]
    for i in range(0,len(x),1600):
        stream.accept_waveform(sr,x[i:i+1600])
        while k.is_ready(stream):
            k.decode_stream(stream)
            r=k.get_result(stream)
            if r:hits.append(r);k.reset_stream(stream)
    stream.accept_waveform(sr,np.zeros(8000,dtype=np.float32));stream.input_finished()
    while k.is_ready(stream):
        k.decode_stream(stream)
        r=k.get_result(stream)
        if r:hits.append(r);k.reset_stream(stream)
    return hits
# Public upstream real Korean fixtures only; never upload private user audio.
samples=[]
for n in ("test_wavs/0.wav","test_wavs/1.wav"):
    p=out.parent/pathlib.Path(n).name;get(n,p);x,sr=sf.read(p,dtype="float32");assert sr==16000 and x.ndim==1;samples.append(x)
write("test.txt",[("대부분","TEST_A"),("운전자","TEST_B")],0.35)
k=spot("test.txt",0.35)
hits=[run(k,x) for x in samples]
assert "TEST_A" in hits[0] and "TEST_B" in hits[1],hits
for name,threshold in [("wake.txt",0.70),("commands.txt",0.65)]:
    k=spot(name,threshold)
    for x in samples+[np.zeros(32000,dtype=np.float32)]:assert not run(k,x),(name,"FALSE_TRIGGER")
(out/"test.txt").unlink()
(out/"bpe.model").unlink()
(out/"LICENSE-MODEL.txt").write_text("Model: kairess/ko-kws-zipformer-tiny\nRevision: "+REV+"\nLicense: Apache-2.0\nhttps://www.apache.org/licenses/LICENSE-2.0\nSource: "+ROOT+"/"+REPO+"\n")
(out/"sha256.properties").write_text("".join(f"{n}={hashlib.sha256((out/n).read_bytes()).hexdigest()}\n" for n in names[:4]+["wake.txt","commands.txt"]))
print("R983_REAL_UPSTREAM_KOREAN_AUDIO_AND_NEGATIVE_SMOKE_PASS",hits,flush=True)
