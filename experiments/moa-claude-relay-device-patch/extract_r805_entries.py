#!/usr/bin/env python3
"""Extract complete zip entries embedded as literals in an APK delta (no base APK needed).
Usage:
  git show origin/release/moa-r805-background-return-20261202:experiments/moa-r805-release/r805-delta.b64 > /tmp/r805-delta.b64
  python3 extract_r805_entries.py /tmp/r805-delta.b64 OUTDIR
Expected R805 outputs (sha256):
  assets/web/moa-r755-inline-ai.js ca53c7c6d0cc6ecb0a7d7746a0adc0ec4ae3bdad68b0f148eaadae5ab71d0e16
"""
import base64, hashlib, json, pathlib, struct, sys, zlib
src, out = pathlib.Path(sys.argv[1]), pathlib.Path(sys.argv[2])
ops = json.loads(zlib.decompress(base64.b64decode(src.read_text())))
for lit in (base64.b64decode(o) for o in ops if not isinstance(o, list)):
    i = 0
    while (i := lit.find(b'PK\x03\x04', i)) >= 0:
        _, _, flag, meth, _, _, crc, csz, usz, nl, el = struct.unpack('<IHHHHHIIIHH', lit[i:i + 30])
        name = lit[i + 30:i + 30 + nl].decode('utf-8', 'replace'); start = i + 30 + nl + el
        data = lit[start:start + csz]; i += 4
        if len(data) != csz or meth not in (0, 8): continue
        raw = zlib.decompressobj(-15).decompress(data) if meth == 8 else data
        if len(raw) != usz or zlib.crc32(raw) != crc: continue
        p = out / name; p.parent.mkdir(parents=True, exist_ok=True); p.write_bytes(raw)
        print(hashlib.sha256(raw).hexdigest(), usz, name)
