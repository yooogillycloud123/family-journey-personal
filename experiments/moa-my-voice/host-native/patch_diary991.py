import pathlib,re,sys
ai=pathlib.Path(sys.argv[1])/'com/juhyeon/familyjournea/ai'
bridge='Lcom/juhyeon/familyjournea/myvoice/KnowledgeUniversal991;'
def edit(name,signature,fn):
 p=ai/(name+'.smali')
 n=0
 def transform(m):
  nonlocal n
  s=m.group()
  if not s.splitlines()[0].endswith(' '+signature):return s
  n+=1
  return fn(s)
 s=re.sub(r'(?ms)^\.method [^\n]+\n.*?^\.end method',transform,p.read_text())
 assert n==1,(name,signature,n)
 p.write_text(s)
def entry(t,code):
 m=re.search(r'(?m)^    \.(?:locals|registers) \d+[ \t]*$',t)
 assert m
 return t[:m.end()]+'\n'+code+'\n'+t[m.end():]
def wrap_return(t,name,args,result):
 pattern=r'(?m)^    return-object ([vp]\d+)$'
 assert re.search(pattern,t)
 # Both original methods have at least two dedicated local registers.
 def repl(m):
  r=m.group(1)
  return f'    move-object/from16 v1, {r}\n    move-object/from16 v0, p0\n    invoke-static {{v0, v1}}, {bridge}->{name}({args}){result}\n    move-result-object v0\n    return-object v0'
 return re.sub(pattern,repl,t)
edit('MoaInline755','command(Lorg/json/JSONObject;)V',lambda t:entry(t,
 f'    invoke-static/range {{p0 .. p1}}, {bridge}->command(Ljava/lang/Object;Lorg/json/JSONObject;)Z\n    move-result v0\n    if-eqz v0, :moa991_original\n    return-void\n    :moa991_original'))
edit('MoaInline755','infer(Lorg/json/JSONObject;)Ljava/lang/String;',lambda t:entry(wrap_return(t,'afterInfer','Ljava/lang/Object;Ljava/lang/String;','Ljava/lang/String;'),
 f'    invoke-static/range {{p0 .. p1}}, {bridge}->beforeInfer(Ljava/lang/Object;Lorg/json/JSONObject;)V'))
def relay(t):
 t=wrap_return(t,'afterRelay','Ljava/lang/Object;Lorg/json/JSONObject;','Lorg/json/JSONObject;')
 return entry(t,f'    invoke-static/range {{p0 .. p3}}, {bridge}->beforeRelay(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;)Lorg/json/JSONObject;\n    move-result-object v0\n    if-eqz v0, :moa991_original\n    return-object v0\n    :moa991_original')
edit('MoaRelayHost8','call(Ljava/lang/String;Ljava/lang/String;Lorg/json/JSONObject;)Lorg/json/JSONObject;',relay)
print('R991_EXACT_INFERENCE_AND_RELAY_HOOKS_PASS')
