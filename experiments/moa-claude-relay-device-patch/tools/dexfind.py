import sys; import os;sys.path.insert(0,os.path.dirname(os.path.abspath(__file__))); from dexscan import Dex
d=Dex(open(sys.argv[1],'rb').read()); keys=sys.argv[2:]
for mi,code in d.methods():
    ins=d.scan(code)
    if any(k=='call' and any(x in v for x in keys) for k,v in ins):
        print('='*8,d.m(mi))
        for k,v in ins:
            if k=='field' or (k=='int4' and v in(0,1)):continue
            print('  ',k,v)
