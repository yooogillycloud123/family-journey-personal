import pathlib,re,sys
ai=pathlib.Path(sys.argv[1])/'com/juhyeon/familyjournea/ai'
bridge='Lcom/juhyeon/familyjournea/myvoice/VoiceTransport1009;'
def edit(name,signature,fn):
 p=ai/(name+'.smali');n=0
 def sub(m):
  nonlocal n
  t=m.group()
  if not t.splitlines()[0].endswith(' '+signature):return t
  n+=1;return fn(t)
 p.write_text(re.sub(r'(?ms)^\.method [^\n]+\n.*?^\.end method',sub,p.read_text()))
 assert n==1,(name,signature,n)
def entry(t,code):
 m=re.search(r'(?m)^    \.(?:locals|registers) \d+[ \t]*$',t);assert m
 return t[:m.end()]+'\n'+code+'\n'+t[m.end():]
def reader(t):
 return entry(t,f'''    invoke-static {{}}, {bridge}->active()Z
    move-result v0
    if-eqz v0, :moa1009_original
    invoke-static/range {{p0 .. p3}}, {bridge}->read(Ljava/io/InputStream;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/String;
    move-result-object v0
    return-object v0
    :moa1009_original''')
def infer(t):
 def timeout(m):
  r=m.group(2);return f'    invoke-static {{{r}}}, {bridge}->timeout(I)I\n    move-result {r}\n'+m.group()
 t,n=re.subn(r'(?m)^    invoke-virtual \{([vp]\d+), ([vp]\d+)\}, Ljavax/net/ssl/HttpsURLConnection;->setReadTimeout\(I\)V$',timeout,t);assert n==1,('timeout',n)
 def headers(m):
  r=m.group(2);return f'    invoke-static {{}}, {bridge}->uploaded()V\n'+m.group()+f'\n    invoke-static {{{r}}}, {bridge}->header(I)V'
 t,n=re.subn(r'(?m)^    (invoke-virtual \{[vp]\d+\}, Ljavax/net/ssl/HttpsURLConnection;->getResponseCode\(\)I\s*\n    move-result ([vp]\d+))$',headers,t);assert n==1,('headers',n)
 # Exact R1007 catch: move-exception, read cancelled into a separate local, then wrap IOException.
 pattern=r'(?m)^    move-exception ([vp]\d+)\s*\n(    iget-boolean ([vp]\d+), [vp]\d+, Lcom/juhyeon/familyjournea/ai/MoaInline755;->cancelled:Z)$'
 def keep(m):
  ex,orig,tmp=m.group(1),m.group(2),m.group(3);assert ex!=tmp
  return f'    move-exception {ex}\n\n    invoke-static {{}}, {bridge}->active()Z\n    move-result {tmp}\n    if-eqz {tmp}, :moa1009_legacy_io\n    throw {ex}\n    :moa1009_legacy_io\n'+orig
 t,n=re.subn(pattern,keep,t);assert n==1,('io catch',n)
 return t
edit('MoaResponse759','read(Ljava/io/InputStream;Ljava/lang/String;Lcom/juhyeon/familyjournea/ai/MoaResponse759$Gate;Lcom/juhyeon/familyjournea/ai/MoaResponse759$Progress;)Ljava/lang/String;',reader)
edit('MoaInline755','infer(Lorg/json/JSONObject;)Ljava/lang/String;',infer)
print('R1009_EXACT_SHARED_TRANSPORT_HOOKS_PASS')
