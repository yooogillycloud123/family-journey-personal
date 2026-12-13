import json,sys,pathlib
p=pathlib.Path(sys.argv[1]);s=p.read_text()
a=s.index('const freeContract827=')+len('const freeContract827=')
c,n=json.JSONDecoder().raw_decode(s[a:])
old=c['cardSchema']
keys=['title','source','meaning','usage','example','translation','question','answer','answerKo']
lesson={'type':'object','properties':{k:{'type':'string','minLength':1,'maxLength':2500} for k in keys},'required':keys,'additionalProperties':False}
old['properties']['lessons']={'type':'array','items':lesson,'minItems':1,'maxItems':8}
old['required'].append('lessons')
c['coreInstruction']=c['coreInstruction'].replace('Exact existing JSON keys; translations complete; no extra requests.','Retain existing JSON keys and add only the specified lessons field; translations complete.')+" Add a top-level lessons array (1-8 items; preserve all existing core fields). Each item has exactly title, source, meaning, usage, example, translation, question, answer, answerKo, all nonempty strings. Source must be an exact contiguous English excerpt from en, story, dialogue question or answer, or words en/example. Meaning and usage are Korean: explain contextual meaning, source-order chunks, main finite verb and expected complement, clause/question frame and nuance as relevant. Example and answer are new natural American English practice, translation/question/answerKo are Korean; separate hypothetical practice from observations. Include useful structures beyond fixed rules. Keep all four existing tagged dialogue.pattern guides unchanged in structure and limits. Never fabricate facts."
s=s[:a]+json.dumps(c,ensure_ascii=False,separators=(',',':'))+s[a+n:]
def once(a,b):
 global s
 assert s.count(a)==1,(a[:80],s.count(a))
 s=s.replace(a,b)
helper=r'''function details971(x){
 const keys=['title','source','meaning','usage','example','translation','question','answer','answerKo'];
 const norm=t=>String(t||'').replace(/’/g,"'").trim().replace(/\s+/g,' ').toLowerCase();
 const corpus=[x?.en,x?.story,...(Array.isArray(x?.dialogue)?x.dialogue.flatMap(q=>[q?.question,q?.answer]):[]),...(Array.isArray(x?.words)?x.words.flatMap(w=>[w?.en,w?.example]):[])].filter(t=>typeof t==='string').map(norm);
 const has=src=>{src=norm(src);if(!src)return false;return corpus.some(t=>{let pos=t.indexOf(src);while(pos>=0){let end=pos+src.length;if((!pos||!/[a-z]/i.test(t[pos-1]))&&(end===t.length||!/[a-z]/i.test(t[end])))return true;pos=t.indexOf(src,pos+1)}return false})};
 const seen=new Set(),out=[];
 for(const v of (Array.isArray(x?.lessons)?x.lessons.slice(0,8):[])){
  if(!v||Object.keys(v).length!==keys.length||!keys.every(k=>typeof v[k]==='string'&&v[k].trim()&&v[k].length<=2500)||!has(v.source))continue;
  if(!['meaning','usage','translation','question','answerKo'].every(k=>/[가-힣]/.test(v[k]))||!['example','answer'].every(k=>/[A-Za-z]/.test(v[k])&&!/[가-힣]/.test(v[k])))continue;
  const id=norm(v.title)+'\n'+norm(v.source);if(!seen.has(id)){seen.add(id);out.push(v)}
 }return out;
}
function carryDetails971(prior,incoming,out){const list=[...(Array.isArray(prior?.lessons)?prior.lessons:[]),...(Array.isArray(incoming?.lessons)?incoming.lessons:[])];return {...out,lessons:details971({...out,lessons:list.slice(0,16)})}}
'''
once('function freeValidCard827(c){',helper+'function freeValidCard827(c){')
once('return freeValidate827(freeContract827.cardSchema,c)&&','const schema=freeContract827.cardSchema;const legacy=c&&!Object.hasOwn(c,"lessons");const shape=legacy?{...schema,properties:Object.fromEntries(Object.entries(schema.properties).filter(([k])=>k!=="lessons")),required:schema.required.filter(k=>k!=="lessons")}:schema;return freeValidate827(shape,c)&&(legacy||details971(c).length===c.lessons.length)&&')
once('return (coreOnly||j.auto||j.subject!==\'english\'&&j.subject!==\'all\')&&validLesson(prior)?{...prior,subjects:Object.values(merged)}:{...x,subjects:Object.values(merged)}','return carryDetails971(prior,x,(coreOnly||j.auto||j.subject!==\'english\'&&j.subject!==\'all\')&&validLesson(prior)?{...prior,subjects:Object.values(merged)}:{...x,subjects:Object.values(merged)})')
once('dialogue:conversations(x),life863:life863(x)','dialogue:conversations(x),lessons:details971(x),lessonDetails971:details971(x).length?"ready":"missing",life863:life863(x)')
p.write_text(s)
print('R971_DIARY_SCHEMA_AND_PRESERVING_MERGE_PATCH_PASS')
