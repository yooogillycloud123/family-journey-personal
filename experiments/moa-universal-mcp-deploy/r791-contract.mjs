// Candidate generation contract, shared with exact original Sol instructions.
// Transport does not initiate Claude or ChatGPT. Existing legacy cards remain untouched.
import {complete779,check777} from './r791-original-validator.mjs';
import {solPrompt} from './sol-common-prompt.mjs';
const ids=['math','science','social','history','geography','korean'];
const str=max=>({type:'string',minLength:1,maxLength:max});
const obj=(properties,required=Object.keys(properties))=>({type:'object',properties,required,additionalProperties:false});
const arr=(items,minItems,maxItems)=>({type:'array',items,minItems,maxItems});
const conf={type:'string',enum:['observation','general_knowledge','needs_verification']};
const fields=()=>({title:str(1500),explanation:str(3000),question:str(1500),answer:str(1500),activity:str(1500)});
const disc=()=>({title:str(160),question:str(360),answer:str(1000),link:str(360)});
const discovery=obj({topic:{type:'string',enum:['english',...ids]},...disc(),confidence:conf,en:obj(disc())});
const subject=obj({id:{type:'string',enum:ids},...fields(),confidence:conf,en:obj(fields()),discovery:arr(discovery,3,5)});
const word=obj({en:str(150),ko:str(200),example:str(2000),exampleKo:str(2000)});
const quiz=obj({question:str(2000),questionKo:str(2000),choices:arr(str(300),3,3),choicesKo:arr(str(300),3,3),answer:{type:'integer',minimum:0,maximum:2}});
const turn=obj({question:str(500),questionKo:str(500),answer:str(500),answerKo:str(500),pattern:str(500),alternatives:arr(obj({en:str(500),ko:str(500)}),1,3)});
const baseCardSchema=obj({summary:str(2000),en:str(6000),ko:str(6000),story:str(6000),storyKo:str(6000),words:arr(word,3,5),quiz:arr(quiz,2,3),dialogue:arr(turn,4,4),subjects:arr(subject,6,6)});
const lessonKeys=['title','source','meaning','usage','example','translation','question','answer','answerKo'];
const fullLesson=obj(Object.fromEntries(lessonKeys.map(k=>[k,str(2500)])));
const compactLesson=obj({ref:{type:'string',pattern:'^[a-f0-9]{64}
export const cardUtf8Bytes=card=>{try{return new TextEncoder().encode(JSON.stringify(card)).length}catch{return Infinity}};
export function deviceAccepts(card){try{check777(card);return complete779(card)&&(!Object.hasOwn(card,'lessons')||Array.isArray(card.lessons)&&card.lessons.length<=8&&card.lessons.every(validLessonEntry))&&typeof card.storyKo==='string'&&!!card.storyKo.trim()&&cardUtf8Bytes(card)<=DEVICE_CARD_MAX_UTF8_BYTES}catch{return false}}
export const guidance='Follow the existing Sol two-phase generation contract: first compose the core privately; next create three linked bilingual discoveries per subject; merge them into one final full card and submit it. Never send a core-only card. The storyKo is required; maximum 262144 UTF-8 JSON bytes. Use the approved actual image, exact id/revision/lease. Correct validation failures and commit only after ready; do not claim saving without verified receipt. The example and quiz translations and dialogue are part of full quality, not optional omissions. If the leased result includes knowledge991 candidates, return a compact lessons entry with ref, exact source and exact meaning only for an exact contextual match. New or uncertain senses use full lessons. The device resolves references before durable canonical card validation; the committed hash is for the expanded canonical card. Never invent a reference or omit new useful detail.';
export const contract={schemaVersion:'R791',generationProfile:'Sol-original-parity',cardSchema,guidance,coreInstruction:solPrompt.coreInstruction,discoveryInstruction:solPrompt.discoveryInstruction};
export function cardIssues(card){
 const errors=[];const add=(path,rule)=>{if(errors.length<40)errors.push({path,rule})};
 function walk(s,v,p){if(errors.length>=40)return;
 if(s.anyOf){walk(s.anyOf[v&&Object.hasOwn(v,'ref')?1:0],v,p);return;}
 if(s.type==='object'){if(!v||typeof v!=='object'||Array.isArray(v)){add(p,'expected object');return}for(const k of s.required)if(!Object.hasOwn(v,k))add(p+'.'+k,'required');for(const k of Object.keys(s.properties))if(Object.hasOwn(v,k))walk(s.properties[k],v[k],p+'.'+k);if(Object.keys(v).some(k=>!Object.hasOwn(s.properties,k)))add(p,'unexpected properties')}
 else if(s.type==='array'){if(!Array.isArray(v)){add(p,'expected array');return}if(v.length<s.minItems||v.length>s.maxItems)add(p,'array length '+s.minItems+'..'+s.maxItems);v.slice(0,s.maxItems).forEach((x,i)=>walk(s.items,x,p+'['+i+']'))}
 else if(s.type==='string'){if(typeof v!=='string'||!v.trim()||s.maxLength&&v.length>s.maxLength)add(p,'nonempty string within limit');else if(s.pattern&&!new RegExp(s.pattern).test(v))add(p,'invalid reference id');else if(s.enum&&!s.enum.includes(v))add(p,'allowed: '+s.enum.join(', '))}
 else if(s.type==='integer'&&(!Number.isInteger(v)||v<s.minimum||v>s.maximum))add(p,'integer '+s.minimum+'..'+s.maximum)
 }
 walk(cardSchema,card,'card');if(Array.isArray(card?.subjects))for(const id of ids)if(card.subjects.filter(x=>x?.id===id).length!==1)add('card.subjects','require exactly one '+id);
 if(!errors.length){try{check777(card);if(!complete779(card))add('card','original R791 completeness check')}catch{add('card','original Sol generation check')}}
 const bytes=cardUtf8Bytes(card);if(bytes>DEVICE_CARD_MAX_UTF8_BYTES)add("card","UTF-8 JSON byte limit exceeded");
 return errors;
}
,minLength:64,maxLength:64},source:str(2500),meaning:str(500)});
export const cardSchema={...baseCardSchema,properties:{...baseCardSchema.properties,lessons:arr({anyOf:[fullLesson,compactLesson]},0,8)}};
function validLessonEntry(x){if(!x||typeof x!=='object'||Array.isArray(x))return false;const keys=Object.hasOwn(x,'ref')?['ref','source','meaning']:lessonKeys;if(Object.keys(x).length!==keys.length||!keys.every(k=>typeof x[k]==='string'&&x[k].trim()&&x[k].length<=2500))return false;return !Object.hasOwn(x,'ref')||/^[a-f0-9]{64}$/.test(x.ref)&&x.meaning.length<=500;}
export const DEVICE_CARD_MAX_UTF8_BYTES=262144;
export const cardUtf8Bytes=card=>{try{return new TextEncoder().encode(JSON.stringify(card)).length}catch{return Infinity}};
export function deviceAccepts(card){try{check777(card);return complete779(card)&&typeof card.storyKo==='string'&&!!card.storyKo.trim()&&cardUtf8Bytes(card)<=DEVICE_CARD_MAX_UTF8_BYTES}catch{return false}}
export const guidance='Follow the existing Sol two-phase generation contract: first compose the core privately; next create three linked bilingual discoveries per subject; merge them into one final full card and submit it. Never send a core-only card. The storyKo is required; maximum 262144 UTF-8 JSON bytes. Use the approved actual image, exact id/revision/lease. Correct validation failures and commit only after ready; do not claim saving without verified receipt. The example and quiz translations and dialogue are part of full quality, not optional omissions.';
export const contract={schemaVersion:'R791',generationProfile:'Sol-original-parity',cardSchema,guidance,coreInstruction:solPrompt.coreInstruction,discoveryInstruction:solPrompt.discoveryInstruction};
export function cardIssues(card){
 const errors=[];const add=(path,rule)=>{if(errors.length<40)errors.push({path,rule})};
 function walk(s,v,p){if(errors.length>=40)return;
 if(s.type==='object'){if(!v||typeof v!=='object'||Array.isArray(v)){add(p,'expected object');return}for(const k of s.required)if(!Object.hasOwn(v,k))add(p+'.'+k,'required');for(const k of Object.keys(s.properties))if(Object.hasOwn(v,k))walk(s.properties[k],v[k],p+'.'+k);if(Object.keys(v).some(k=>!Object.hasOwn(s.properties,k)))add(p,'unexpected properties')}
 else if(s.type==='array'){if(!Array.isArray(v)){add(p,'expected array');return}if(v.length<s.minItems||v.length>s.maxItems)add(p,'array length '+s.minItems+'..'+s.maxItems);v.slice(0,s.maxItems).forEach((x,i)=>walk(s.items,x,p+'['+i+']'))}
 else if(s.type==='string'){if(typeof v!=='string'||!v.trim()||s.maxLength&&v.length>s.maxLength)add(p,'nonempty string within limit');else if(s.enum&&!s.enum.includes(v))add(p,'allowed: '+s.enum.join(', '))}
 else if(s.type==='integer'&&(!Number.isInteger(v)||v<s.minimum||v>s.maximum))add(p,'integer '+s.minimum+'..'+s.maximum)
 }
 walk(cardSchema,card,'card');if(Array.isArray(card?.subjects))for(const id of ids)if(card.subjects.filter(x=>x?.id===id).length!==1)add('card.subjects','require exactly one '+id);
 if(!errors.length){try{check777(card);if(!complete779(card))add('card','original R791 completeness check')}catch{add('card','original Sol generation check')}}
 const bytes=cardUtf8Bytes(card);if(bytes>DEVICE_CARD_MAX_UTF8_BYTES)add("card","UTF-8 JSON byte limit exceeded");
 return errors;
}
