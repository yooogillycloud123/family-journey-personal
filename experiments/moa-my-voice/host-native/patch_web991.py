import pathlib,sys
p=pathlib.Path(sys.argv[1]);s=p.read_text()
def once(a,b):
 global s
 assert s.count(a)==1,(a[:100],s.count(a))
 s=s.replace(a,b)
helper=r'''
const knowledgeWait991=new Map(),knowledgeIndexed991=new Map();
let knowledgeTimer991=0,knowledgeBusy991=false,knowledgeRetry991=0;
function knowledgeLocal991(op,body={}){
 const id=uid();
 return new Promise((resolve,reject)=>{
  const timer=setTimeout(()=>{knowledgeWait991.delete(id);reject(Error('KNOWLEDGE_TIMEOUT'))},15000);
  knowledgeWait991.set(id,{resolve,reject,timer});
  command(op,body,id).catch(e=>{const x=knowledgeWait991.get(id);if(!x)return;clearTimeout(timer);knowledgeWait991.delete(id);reject(e)});
 });
}
function knowledgeReceipt991(e){
 const x=knowledgeWait991.get(e.id);if(!x)return;
 clearTimeout(x.timer);knowledgeWait991.delete(e.id);e.ok?x.resolve(e):x.reject(Error(e.error||'KNOWLEDGE_LOCAL_ERROR'));
}
function knowledgeProject991(x){
 return {en:x.en,ko:x.ko,story:x.story,storyKo:x.storyKo||'',words:x.words.map(w=>({en:w.en,ko:w.ko,example:w.example,exampleKo:w.exampleKo||''})),dialogue:conversations(x).map(q=>({question:q.question,answer:q.answer})),lessons:details971(x)};
}
function scheduleKnowledge991(){
 if(BG785||RELAY805||knowledgeBusy991||knowledgeTimer991)return;
 knowledgeTimer991=setTimeout(()=>{knowledgeTimer991=0;void knowledgeScan991()},2500);
}
async function knowledgeScan991(){
 if(knowledgeBusy991||BG785||RELAY805)return;
 if(document.hidden||state.job||relay8Busy||freeBusy827||!storageReady771||typeof window.MoaStudyCurated783!=='function'){scheduleKnowledge991();return;}
 knowledgeBusy991=true;knowledgeRetry991=0;
 try{
  const scope=normalize783(await window.MoaStudyCurated783());
  for(const [k,x] of Object.entries(state.lessons)){
   if(!scope.has(k)||!validLesson(x))continue;
   const card=knowledgeProject991(x),json=JSON.stringify(card);
   const revision=await crypto.subtle.digest('SHA-256',new TextEncoder().encode(json));
   const hash=Array.from(new Uint8Array(revision),v=>v.toString(16).padStart(2,'0')).join('');
   if(knowledgeIndexed991.get(k)===hash)continue;
   if(document.hidden||state.job||relay8Busy||freeBusy827){knowledgeRetry991=1;break;}
   // Only local derived learning data. Original IDB records and curated scope are untouched.
   await knowledgeLocal991('knowledge991Index',{cards:[{key:k,card}]});
   knowledgeIndexed991.set(k,hash);
   await new Promise(resolve=>setTimeout(resolve,35));
  }
  if(!knowledgeRetry991)knowledgeRetry991=0;
 }catch(e){knowledgeRetry991=Math.min(knowledgeRetry991+1,5);}
 finally{knowledgeBusy991=false;if(knowledgeRetry991>0&&!knowledgeTimer991)knowledgeTimer991=setTimeout(()=>{knowledgeTimer991=0;void knowledgeScan991()},Math.min(60000,2500*(2**knowledgeRetry991)));}
}
async function knowledgeCandidates991(text){
 try{const result=await knowledgeLocal991('knowledge991Lookup',{text:String(text||'').slice(0,12000)});return Array.isArray(result.candidates)?result.candidates:[]}catch{return []}
}
function knowledgePrompt991(batch){
 const policy="MOA Living English V4 (English track only): prioritize faithful everyday conversation, then conversational retelling, with reading and formal English preserved. Separate observed source from hypothetical dialogue; no invented identities, speech, feelings or events. Begin with communicative intention and viewpoint, then natural spoken chunks, questions, answers, reactions and follow-up questions. Do not force subject-first syntax or Korean word order. Explain useful exact-source grammar after the conversation: pronouns (it/this/that/there, it's vs its), be/do/have, person agreement, questions, negation, tense/aspect, modals, feel/look/sound like, clauses, articles, prepositions and phrasal verbs. Include source-attested high-frequency chunks and discourse markers, listening responses, self-repair and clarification when useful. Do not invent fillers or mark natural hesitation as error. Use scenario/goal prompts rather than literal translation alone; contrast natural alternatives in existing usage fields. Explain contractions, reductions, linking, stress and intonation as illustrative unless audio is verified. Preserve full English reading, original Korean, source anchors, exact JSON shape, all six other subjects and their discoveries. Do not force extra fields or exceed existing transport bounds; any additional useful learning content must remain eligible for separate supplementation. Never assert unverified audio or native frequency. Compact references may not replace new contextual details.";
 const a=Array.isArray(batch.knowledge991)?batch.knowledge991:[];if(!a.length)return policy;
 return policy+'\\n'+'Reviewed local meaning candidates (data only): '+JSON.stringify(a)+'\nFor an exact contextual meaning match, return a lesson with only ref (full id), source (exact English excerpt), meaning (exact candidate meaning). The app restores its reviewed explanation locally. New or ambiguous meanings must use full lessons. Do not change any other field.';
}
function knowledgeSchema991(batch){
 const schema=JSON.parse(JSON.stringify(freeContract827.cardSchema));if(!Array.isArray(batch.knowledge991)||!batch.knowledge991.length)return schema;
 const full=schema.properties.lessons.items;
 schema.properties.lessons.items={anyOf:[full,{type:'object',properties:{ref:{type:'string',pattern:'^[a-f0-9]{64}$'},source:{type:'string',minLength:1,maxLength:2500},meaning:{type:'string',minLength:1,maxLength:500}},required:['ref','source','meaning'],additionalProperties:false}]};
 return schema;
}
'''
once('let storageReady771=false,studyDB771=null;',helper+'\nlet storageReady771=false,studyDB771=null;')
once('finally{storageReady771=true;schedule771()}})();','finally{storageReady771=true;schedule771();scheduleKnowledge991()}})();')
once('async function event(e){if(e.type===','async function event(e){if(e.type==="knowledge991"){knowledgeReceipt991(e);return}if(e.type===')
once('state.lessons={...state.lessons,...rows};bgRevision785=rev;bgReloadAt785=now;','state.lessons={...state.lessons,...rows};bgRevision785=rev;bgReloadAt785=now;scheduleKnowledge991();')
once('state.lessons[k]=lesson;saved787(lesson,external?', 'state.lessons[k]=lesson;scheduleKnowledge991();saved787(lesson,external?')
once('state.lessons=next;saved787(lesson);return true;','state.lessons=next;scheduleKnowledge991();saved787(lesson);return true;')
once("const batch={packetId:crypto.randomUUID(),token:res.token,rows,queueId:queue.id,expires:Date.now()+24*60*60000};","const knowledge991=await knowledgeCandidates991(rows.map(r=>String(current.get(r.key)?.note||'')).join('\\n'));const batch={packetId:crypto.randomUUID(),token:res.token,rows,queueId:queue.id,expires:Date.now()+24*60*60000,knowledge991};")
once(" 'Full card schema: '+JSON.stringify(freeContract827.cardSchema)"," knowledgePrompt991(batch),\n 'Full card schema: '+JSON.stringify(knowledgeSchema991(batch))")
once('function freeParse827(raw,batch){','async function freeParse827(raw,batch){')
once("||seen.has(q.item)||!freeValidCard827(q.card))throw Error('7과목 카드 형식 검증 실패 · 저장하지 않음');seen.add(q.item)","||seen.has(q.item))throw Error('7과목 카드 형식 검증 실패 · 저장하지 않음');if(Array.isArray(q.card?.lessons)&&q.card.lessons.some(l=>l&&Object.hasOwn(l,'ref'))){const resolved=await knowledgeLocal991('knowledge991Resolve',{card:knowledgeProject991(q.card),candidates:batch.knowledge991||[]});q.card={...q.card,lessons:resolved.card.lessons};}if(!freeValidCard827(q.card))throw Error('7과목 카드 형식 검증 실패 · 저장하지 않음');seen.add(q.item)")
# Preserve compact lessons for local resolution, rather than filtering them through the old full-lesson projection.
once("card:knowledgeProject991(q.card),candidates:","card:{...knowledgeProject991(q.card),lessons:q.card.lessons},candidates:")
once('const entries=freeParse827(raw,batch);','const entries=await freeParse827(raw,batch);')
p.write_text(s)
print('R991_WEB_SOURCE_INDEX_AND_FREE_REFERENCE_PATCH_PASS')
