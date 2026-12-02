#!/usr/bin/env python3
"""Minimal DEX scanner: for methods that reference given strings, print every
string/method/field/numeric constant they use, in instruction order."""
import struct, sys

SIZES = {}
def rng(a, b, n):
    for i in range(a, b + 1): SIZES[i] = n
rng(0x00,0x01,1); SIZES[0x02]=2; SIZES[0x03]=3; SIZES[0x04]=1; SIZES[0x05]=2; SIZES[0x06]=3
SIZES[0x07]=1; SIZES[0x08]=2; SIZES[0x09]=3; rng(0x0a,0x11,1); SIZES[0x12]=1; SIZES[0x13]=2
SIZES[0x14]=3; SIZES[0x15]=2; SIZES[0x16]=2; SIZES[0x17]=3; SIZES[0x18]=5; SIZES[0x19]=2
SIZES[0x1a]=2; SIZES[0x1b]=3; SIZES[0x1c]=2; rng(0x1d,0x1e,1); SIZES[0x1f]=2; SIZES[0x20]=2
SIZES[0x21]=1; SIZES[0x22]=2; SIZES[0x23]=2; SIZES[0x24]=3; SIZES[0x25]=3; SIZES[0x26]=3
SIZES[0x27]=1; SIZES[0x28]=1; SIZES[0x29]=2; SIZES[0x2a]=3; SIZES[0x2b]=3; SIZES[0x2c]=3
rng(0x2d,0x31,2); rng(0x32,0x3d,2); rng(0x3e,0x43,1); rng(0x44,0x6d,2); rng(0x6e,0x72,3)
SIZES[0x73]=1; rng(0x74,0x78,3); rng(0x79,0x7a,1); rng(0x7b,0x8f,1); rng(0x90,0xaf,2)
rng(0xb0,0xcf,1); rng(0xd0,0xe2,2); rng(0xe3,0xf9,1); rng(0xfa,0xfb,4); rng(0xfc,0xfd,3); rng(0xfe,0xff,2)

def uleb(b, o):
    r = s = 0
    while True:
        x = b[o]; o += 1; r |= (x & 0x7f) << s; s += 7
        if x < 0x80: return r, o

class Dex:
    def __init__(self, data):
        self.b = b = data
        h = struct.unpack_from('<8s4s20sIIIIIIIIIIIIIIIIIIII', b, 0)
        (_, _, _, _, _, _, _, _, _, self.sid_n, self.sid_o, self.tid_n, self.tid_o,
         self.pid_n, self.pid_o, self.fid_n, self.fid_o, self.mid_n, self.mid_o,
         self.cd_n, self.cd_o) = h[:21]
        self._s = {}
    def s(self, i):
        if i not in self._s:
            o = struct.unpack_from('<I', self.b, self.sid_o + 4 * i)[0]
            _, o = uleb(self.b, o)
            e = self.b.index(b'\0', o)
            self._s[i] = self.b[o:e].decode('utf-8', 'replace')
        return self._s[i]
    def t(self, i): return self.s(struct.unpack_from('<I', self.b, self.tid_o + 4 * i)[0])
    def m(self, i):
        c, p, n = struct.unpack_from('<HHI', self.b, self.mid_o + 8 * i)
        return f'{self.t(c)}->{self.s(n)}'
    def f(self, i):
        c, ty, n = struct.unpack_from('<HHI', self.b, self.fid_o + 8 * i)
        return f'{self.t(c)}->{self.s(n)}:{self.t(ty)}'
    def methods(self):
        b = self.b
        for c in range(self.cd_n):
            (cls, _, sup, _, _, _, cdata, _) = struct.unpack_from('<8I', b, self.cd_o + 32 * c)
            if not cdata: continue
            o = cdata
            sf, o = uleb(b, o); inf, o = uleb(b, o); dm, o = uleb(b, o); vm, o = uleb(b, o)
            for _ in range(sf + inf): _, o = uleb(b, o); _, o = uleb(b, o)
            for cnt in (dm, vm):
                idx = 0
                for _ in range(cnt):
                    d, o = uleb(b, o); _, o = uleb(b, o); code, o = uleb(b, o); idx += d
                    if code: yield idx, code
    def scan(self, code):
        b = self.b
        regs, ins, outs, tries, dbg, n = struct.unpack_from('<HHHHII', b, code)
        base = code + 16; pc = 0; out = []
        while pc < n:
            w = struct.unpack_from('<H', b, base + 2 * pc)[0]; op = w & 0xff
            if op == 0 and w != 0:  # payloads
                if w == 0x100: size = struct.unpack_from('<H', b, base + 2*pc + 2)[0]; pc += size * 2 + 4
                elif w == 0x200: size = struct.unpack_from('<H', b, base + 2*pc + 2)[0]; pc += size * 4 + 2
                elif w == 0x300:
                    ew, size = struct.unpack_from('<HI', b, base + 2*pc + 2); pc += (size * ew + 1) // 2 + 4
                else: pc += 1
                continue
            a = base + 2 * pc
            if op == 0x1a: out.append(('str', self.s(struct.unpack_from('<H', b, a + 2)[0])))
            elif op == 0x1b: out.append(('str', self.s(struct.unpack_from('<I', b, a + 2)[0])))
            elif 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78: out.append(('call', self.m(struct.unpack_from('<H', b, a + 2)[0])))
            elif 0x52 <= op <= 0x6d: out.append(('field', self.f(struct.unpack_from('<H', b, a + 2)[0])))
            elif op == 0x13: out.append(('int', struct.unpack_from('<h', b, a + 2)[0]))
            elif op == 0x14: out.append(('int', struct.unpack_from('<i', b, a + 2)[0]))
            elif op == 0x16: out.append(('long', struct.unpack_from('<h', b, a + 2)[0]))
            elif op == 0x17: out.append(('long', struct.unpack_from('<i', b, a + 2)[0]))
            elif op == 0x18: out.append(('long', struct.unpack_from('<q', b, a + 2)[0]))
            elif op == 0x12: v = (w >> 12); out.append(('int4', v - 16 if v > 7 else v))
            elif 0xd0 <= op <= 0xd7: out.append(('lit16', struct.unpack_from('<h', b, a + 2)[0]))
            elif 0xd8 <= op <= 0xe2: out.append(('lit8', struct.unpack_from('<b', b, a + 3)[0]))
            pc += SIZES[op]
        return out

if __name__ == '__main__':
    d = Dex(open(sys.argv[1], 'rb').read())
    keys = sys.argv[2:]
    for mi, code in d.methods():
        ins = d.scan(code)
        strs = [v for k, v in ins if k == 'str']
        if any(any(k in s for k in keys) for s in strs) or any(k in d.m(mi) for k in keys):
            print('=' * 8, d.m(mi))
            for k, v in ins:
                if k in ('int4',) and v in (0, 1): continue
                print('  ', k, v)
