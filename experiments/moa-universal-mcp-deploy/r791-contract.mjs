// Generation contract: strict, compatible subset of immutable R791 complete779.
// No real cards or personal data. Do not relax the original validator.
import {complete779} from "./r791-validator.mjs";
const ids=["math","science","social","history","geography","korean"];
const topics=["english",...ids];
const confidence={type:"string",enum:["observation","general_knowledge","needs_verification"]};
const str=(max,description)=>({type:"string",minLength:1,maxLength:max,...(description?{description}:{})});
const obj=(properties,required=Object.keys(properties))=>({type:"object",properties,required,additionalProperties:false});
const arr=(items,minItems,maxItems)=>({type:"array",items,minItems,maxItems});
const fields=()=>({title:str(1500),explanation:str(3000),question:str(1500),answer:str(1500),activity:str(1500)});
const discoveryFields=()=>({title:str(160),question:str(360),answer:str(1000),link:str(360)});
const discovery=obj({topic:{type:"string",enum:topics},...discoveryFields(),confidence,en:obj(discoveryFields())});
const subject=obj({id:{type:"string",enum:ids},...fields(),confidence,en:obj(fields()),discovery:arr(discovery,3,5)});
export const cardSchema=obj({
 summary:str(2000,"Korean summary of actual image"),
 en:str(6000,"Natural English description and language lesson"),
 ko:str(6000,"Korean counterpart"),
 story:str(6000,"English story grounded in image"),
 storyKo:str(6000,"Korean counterpart to story. Required: the device adapter (R803/R805 moa-r755-inline-ai.js submit) rejects a card without a non-empty storyKo"),
 words:arr(obj({en:str(150),ko:str(200),example:str(2000,"Natural English example sentence")}),1,12),
 quiz:arr(obj({question:str(2000),choices:arr(str(300),3,3),answer:{type:"integer",minimum:0,maximum:2,description:"Zero-based index, not the answer string"} }),1,10),
 subjects:{...arr(subject,6,6),description:"Exactly one of each math, science, social, history, geography, korean. English is the top-level lesson, not a subjects entry."}
},["summary","en","ko","story","storyKo","words","quiz","subjects"]);
// Device parity (Claude 2026-12-02): the on-device adapter submit() in R803/R805
// assets/web/moa-r755-inline-ai.js accepts a card only if
//   validate(card) && typeof card.storyKo==='string' && card.storyKo.trim()
//   && new TextEncoder().encode(JSON.stringify(card)).length<=262144
// The relay previously checked only complete779 and a UTF-16 length, so a card could
// pass the relay and still be rejected by the device without any diagnostics.
export const DEVICE_CARD_MAX_UTF8_BYTES=262144;
export const cardUtf8Bytes=card=>{try{return new TextEncoder().encode(JSON.stringify(card)).length}catch{return Infinity}};
export function deviceAccepts(card){
 return complete779(card)&&typeof card?.storyKo==="string"&&!!card.storyKo.trim()&&cardUtf8Bytes(card)<=DEVICE_CARD_MAX_UTF8_BYTES;
}
export const guidance="Use actual received image, natural English with Korean counterparts, age-appropriate questions and activities. English is top-level. storyKo (Korean story) is required by the device. Keep the whole card JSON under 262144 UTF-8 bytes. Six distinct subject IDs: math, science, social, history, geography, korean. No art or life subject IDs. Each subject has Korean fields and an en object with all five English fields, confidence enum, and 3–5 bilingual discovery objects. Quiz answer is zero-based 0–2. Do not invent location, history or observations; label general knowledge and uncertainty appropriately. Submit exact claim id/revision/lease. On schema rejection correct reported paths, then submit; commit only after status ready. Never claim saving without verified receipt.";
export const contract={schemaVersion:"R791",cardSchema,guidance};
// Error paths only, never echo card values. Generation schema deliberately restricts
// extras and counts to an unambiguous subset of the original validator.
export function cardIssues(card){
 const errors=[];
 const add=(path,rule)=>{if(errors.length<40)errors.push({path,rule})};
 function walk(s,v,p){
  if(errors.length>=40)return;
  if(s.type==="object"){
   if(!v||typeof v!=="object"||Array.isArray(v)){add(p,"expected object");return}
   for(const k of s.required)if(!Object.hasOwn(v,k))add(p+"."+k,"required");
   for(const k of Object.keys(s.properties))if(Object.hasOwn(v,k))walk(s.properties[k],v[k],p+"."+k);
   if(Object.keys(v).some(k=>!Object.hasOwn(s.properties,k)))add(p,"unexpected properties");
  }else if(s.type==="array"){
   if(!Array.isArray(v)){add(p,"expected array");return}
   if(v.length<s.minItems||v.length>s.maxItems)add(p,"array length "+s.minItems+".."+s.maxItems);
   v.slice(0,s.maxItems).forEach((a,i)=>walk(s.items,a,p+"["+i+"]"));
  }else if(s.type==="string"){
   if(typeof v!=="string"||!v.trim()||(s.maxLength&&v.length>s.maxLength))add(p,"nonempty string"+(s.maxLength?", max "+s.maxLength:""));
   else if(s.enum&&!s.enum.includes(v))add(p,"allowed: "+s.enum.join(", "));
  }else if(s.type==="integer"&&(!Number.isInteger(v)||v<s.minimum||v>s.maximum))add(p,"integer "+s.minimum+".."+s.maximum);
 }
 walk(cardSchema,card,"card");
 if(Array.isArray(card?.subjects)){
  const present=card.subjects.map(x=>x?.id);
  for(const id of ids)if(present.filter(x=>x===id).length!==1)add("card.subjects","require exactly one "+id);
 }
 const bytes=cardUtf8Bytes(card);
 if(bytes>DEVICE_CARD_MAX_UTF8_BYTES)add("card","utf8 JSON bytes "+bytes+" > "+DEVICE_CARD_MAX_UTF8_BYTES);
 if(!errors.length&&!complete779(card))add("card","original R791 validator rejected");
 return errors;
}
