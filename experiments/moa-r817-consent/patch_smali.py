from pathlib import Path
import sys,re
p=Path(sys.argv[1]);name=sys.argv[2];s=p.read_text()
matches=[]
for m in re.finditer(r'(?ms)^\.method [^\n]*\b'+re.escape(name)+r'\(.*?^\.end method',s):
 if 'MoaPeerControl' not in m.group() or '.take(' not in m.group():continue
 for e in re.finditer(r'(?m)^(\s*)invoke-virtual(?:/range)? \{([^}]+)\}, Landroid/webkit/WebView;->evaluateJavascript\(Ljava/lang/String;Landroid/webkit/ValueCallback;\)V',m.group()):
  before=m.group()[:e.start()]
  if 'MoaPeerControl' not in before:continue
  reg=e.group(2).split(',')[0].split('..')[0].strip()
  assert re.fullmatch(r'[vp]\d+',reg),reg
  matches.append((m.start()+e.start(),reg))
assert len(matches)==1,('native hook ambiguity',matches)
pos,reg=matches[0]
s=s[:pos]+'\n    invoke-static/range {'+reg+' .. '+reg+'}, Lcom/juhyeon/familyjournea/ai/MoaConsentControl817;->poll(Landroid/webkit/WebView;)V\n'+s[pos:]
p.write_text(s)
print('EXACT_NATIVE_POLL_HOOK',p.name,name,reg)
