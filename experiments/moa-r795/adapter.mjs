// R791 production data preflight. Never write cards or call an AI here.
export function makeReadOnlyAdapter({readScope,readRecords,readLegacy,validate,isComplete}) {
 const own=(o,k)=>Object.prototype.hasOwnProperty.call(o,k);
 const normalize=map=>[...map.entries()].map(([k,v])=>[k,v.day,v.id,v.note,v.updated]).sort((a,b)=>a[0].localeCompare(b[0]));
 function mirror(){const x=readLegacy();if(x===null)return Object.create(null);if(!x||typeof x!=='object'||Array.isArray(x))throw Error('LEGACY_STORAGE_INVALID');return x;}
 const sig=x=>JSON.stringify(x);
 const classify=(scope,records,legacy)=>{
  const counts={registered:scope.size,photos:0,videos:0,complete:0,partial:0,unrecognized:0,missing:0,legacyOnly:0,conflict:0};
  for(const [key,v] of scope){
   if(v.id.startsWith('v'))counts.videos++;else counts.photos++;
   const hasPrimary=records.has(key),hasLegacy=own(legacy,key);
   const primary=records.get(key),old=legacy[key];
   if(!hasPrimary&&hasLegacy)counts.legacyOnly++;
   if(hasPrimary&&hasLegacy&&sig(primary)!==sig(old))counts.conflict++;
   const values=[...(hasPrimary?[primary]:[]),...(hasLegacy?[old]:[])];
   if(values.length===0)counts.missing++;
   else if(values.some(isComplete))counts.complete++;
   else if(values.some(validate))counts.partial++;
   else counts.unrecognized++;
  }
  return counts;
 };
 return async function audit(){
  const scopeA=await readScope();if(!(scopeA instanceof Map))throw Error('SCOPE_NOT_READY');
  const initialMirror=mirror(),records=await readRecords();
  if(!(records instanceof Map))throw Error('CARD_DB_NOT_READY');
  const scopeB=await readScope(),finalMirror=mirror();
  if(sig(normalize(scopeA))!==sig(normalize(scopeB))||sig(initialMirror)!==sig(finalMirror))throw Error('DATA_CHANGED_RETRY');
  const counts=classify(scopeB,records,finalMirror);
  if(counts.complete+counts.partial+counts.unrecognized+counts.missing!==counts.registered)throw Error('COUNT_MISMATCH');
  // Missing is merely read-only inventory, not an authorized job or a write permission.
  return Object.freeze({...counts,readOnly:true,providerAuthorized:false,aiExecuted:false});
 };
}
