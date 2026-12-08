"""Read-only release protection for My Voice integration.
Default audit reports overlaps; candidate verification fails closed on every changed old entry
not explicitly listed. This is a payload check, not proof of functional or signing parity.
"""
import argparse, hashlib, json, struct, zipfile, re
from pathlib import Path
BASE_SHA="17677fd3a8a430abc051e58f0a03a0816fcf1c5b1f0ba91314789c10bfca2185"
BASE_BYTES=43961021
def sha(b):return hashlib.sha256(b).hexdigest()
def verify_base(p):
    b=Path(p).read_bytes()
    if len(b)!=BASE_BYTES or sha(b)!=BASE_SHA:raise ValueError("BASE_R865_MISMATCH")
def u32(b,o):return struct.unpack_from("<I",b,o)[0]
def dex_classes(b):
    if not b.startswith(b"dex\n"):raise ValueError("NOT_DEX")
    ns,so,nt,to,nc,co=[u32(b,o) for o in (56,60,64,68,96,100)]
    def desc(i):
        if i>=nt:raise ValueError("TYPE_INDEX")
        j=u32(b,to+i*4)
        if j>=ns:raise ValueError("STRING_INDEX")
        p=u32(b,so+j*4)
        for _ in range(5):
            c=b[p];p+=1
            if c<128:break
        else:raise ValueError("ULEB")
        e=b.index(0,p)
        return b[p:e].decode("ascii",errors="backslashreplace")
    return {desc(u32(b,co+i*32)) for i in range(nc)}
def entries(z):
    names=z.namelist()
    if len(names)!=len(set(names)) or z.testzip() is not None:raise ValueError("BAD_ZIP")
    return set(names)
def classes(z):
    locations={}
    for n in sorted(entries(z)):
        if re.fullmatch(r"classes(?:[0-9]+)?\.dex",n):
            for descriptor in dex_classes(z.read(n)):
                locations.setdefault(descriptor,[]).append(n)
    return locations
def audit(base,other):
    verify_base(base)
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(other) as b:
        ca,cb=classes(a),classes(b)
        overlap=sorted(set(ca)&set(cb))
        return {"base_classes":len(ca),"other_classes":len(cb),"overlap_count":len(overlap),"overlap_examples":overlap[:30],"existing_base_duplicate_locations":{k:v for k,v in ca.items() if len(v)>1},"other_duplicate_locations":{k:v for k,v in cb.items() if len(v)>1},"direct_merge_safe":not overlap and not ("resources.arsc" in entries(a) and "resources.arsc" in entries(b))}
def verify_candidate(base,candidate,allow_changed,allow_added):
    verify_base(base)
    with zipfile.ZipFile(base) as a,zipfile.ZipFile(candidate) as b:
        old,new=entries(a),entries(b)
        removed=old-new;added=new-old
        changed={n for n in old&new if a.read(n)!=b.read(n)}
        if removed or changed-set(allow_changed) or added-set(allow_added):
            raise ValueError(json.dumps({"removed":sorted(removed),"unapproved_changed":sorted(changed-set(allow_changed)),"unapproved_added":sorted(added-set(allow_added))}))
        ca,cb=classes(a),classes(b)
        if set(ca)-set(cb):raise ValueError("EXISTING_CLASSES_REMOVED")
        if any(cb[k]!=v for k,v in ca.items()):raise ValueError("EXISTING_CLASS_LOCATIONS_CHANGED")
        if any(len(v)>1 and k not in ca for k,v in cb.items()):raise ValueError("NEW_DUPLICATE_CLASS")
        return {"unchanged":len(old)-len(changed),"changed":sorted(changed),"added":sorted(added),"existing_classes":len(ca),"new_classes":len(set(cb)-set(ca)),"payload_gate":"PASS","functional_gate":"NOT_TESTED","signature_gate":"NOT_TESTED"}
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("base");p.add_argument("other");p.add_argument("--candidate",action="store_true");p.add_argument("--allow-changed",action="append",default=[]);p.add_argument("--allow-added",action="append",default=[]);a=p.parse_args()
    print(json.dumps(verify_candidate(a.base,a.other,a.allow_changed,a.allow_added) if a.candidate else audit(a.base,a.other),indent=2))
