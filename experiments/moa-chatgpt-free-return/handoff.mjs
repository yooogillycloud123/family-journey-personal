// Offline, user-initiated handoff kernel. NOT a provider execution trigger or Android UI.
import {cardIssues,deviceAccepts,contract} from '../moa-universal-mcp-deploy/r791-contract.mjs';
import {encodeModelReply} from '../moa-universal-mcp-deploy/relay-media.mjs';
const hex=/^[0-9a-f]{64}$/i,uuid=/^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const fail=code=>({status:'error',code});
const exact=(o,ks)=>o&&typeof o==='object'&&!Array.isArray(o)&&Object.keys(o).length===ks.length&&ks.every(k=>Object.hasOwn(o,k));
export const FORMAT='MOA_FREE_RETURN_R791_V1';
export const MAX_RETURN_BYTES=270000;
// The original R825 adapter has a single active lease. Never fabricate simultaneous leases.
// Caller must bind consent to the real device epoch and provide a CSPRNG-generated local ID.
export function makeHandoff(claim,{handoffId,epoch,expiresAt,now=Date.now()}={}){
 if(!uuid.test(handoffId||'')||!uuid.test(claim?.id||'')||!uuid.test(claim?.lease||'')||!hex.test(claim?.revision||'')||claim?.status!=='leased'||typeof epoch!=='string'||!epoch||!Number.isSafeInteger(expiresAt)||expiresAt<=now||expiresAt>now+25*60000)return fail('INVALID_HANDOFF');
 const encoded=encodeModelReply('claimLearningJob',claim);
 if(encoded.isError||encoded.structuredContent?.status!=='leased')return fail('INVALID_MEDIA');
 const m=encoded.structuredContent.media;
 const instruction=[
 'Analyze only the explicitly attached image(s), in their supplied order. If a video, these are sampled frames, not the original video. Do not infer audio or unobserved events.',
 contract.coreInstruction,contract.discoveryInstruction,contract.guidance,
 'This is a manual ChatGPT Free handoff, not an MCP invocation. Do not call tools or claim storage. Return one JSON object, no markdown or commentary. Use EXACT schema bounds below even when earlier prose differs.',
 'Return envelope: '+JSON.stringify({format:FORMAT,handoffId,card:'REPLACE_WITH_FULL_CARD_OBJECT'}),
 'Full card schema: '+JSON.stringify(contract.cardSchema),
 'Media representation: '+JSON.stringify({kind:m.kind,frameTimesMs:m.frameTimesMs,imageCount:m.imageCount})
 ].join('\n\n');
 // Private binding is never included in shared prompt, filenames or public logs.
 return {status:'prepared',local:{handoffId,epoch,expiresAt,id:claim.id,revision:claim.revision,lease:claim.lease,phase:'prepared'},outbound:{instruction,images:encoded.content.filter(x=>x.type==='image')}};
}
export function parseReturn(local,input,{now=Date.now()}={}){
 if(!local||local.phase!=='prepared')return fail('HANDOFF_NOT_OPEN');
 if(now>=local.expiresAt)return fail('HANDOFF_EXPIRED');
 if(typeof input!=='string'||new TextEncoder().encode(input).length>MAX_RETURN_BYTES)return fail('INVALID_RETURN_SIZE');
 let p;try{p=JSON.parse(input)}catch{return fail('INVALID_RETURN_JSON')}
 if(!exact(p,['format','handoffId','card'])||p.format!==FORMAT||p.handoffId!==local.handoffId)return fail('HANDOFF_MISMATCH');
 const issues=cardIssues(p.card);
 if(issues.length||!deviceAccepts(p.card))return {status:'error',code:'R791_SCHEMA_REJECTED',issues};
 return {status:'validated',card:p.card};
}
const match=(r,l,status)=>r?.status===status&&r.id===l.id&&r.revision===l.revision;
export async function importReturn(local,input,{adapter,approved=false,now=Date.now}={}){
 if(approved!==true)return fail('USER_CONFIRMATION_REQUIRED');
 const parsed=parseReturn(local,input,{now:now()});
 if(parsed.status!=='validated')return parsed;
 if(!adapter||typeof adapter.authorize!=='function'||typeof adapter.call!=='function')return fail('ADAPTER_UNAVAILABLE');
 const args={id:local.id,revision:local.revision,lease:local.lease};
 // Synchronous state transition before first await prevents two concurrent commits.
 local.phase='checking';
 const authorized=async()=>now()<local.expiresAt&&await adapter.authorize({provider:'chatgpt',epoch:local.epoch,...args})===true;
 try{
  if(!await authorized()){local.phase='closed';return fail('CONSENT_OR_LEASE_CHANGED')}
  local.phase='submitting';
  const staged=await adapter.call('submitLearningCard',{...args,card:parsed.card});
  if(!match(staged,local,'ready')||staged.localWriteVerified!==false){local.phase='reconcile';return fail('STAGE_NOT_VERIFIED')}
  if(!await authorized()){local.phase='closed';return fail('CONSENT_OR_LEASE_CHANGED')}
  local.phase='committing';
  const receipt=await adapter.call('commitLearningCard',args);
  if(!match(receipt,local,'committed')||receipt.localWriteVerified!==true||!hex.test(receipt.resultHash||'')){local.phase='reconcile';return fail('COMMIT_NOT_VERIFIED')}
  local.phase='committed';return {status:'committed',id:local.id,revision:local.revision,localWriteVerified:true,resultHash:receipt.resultHash};
 }catch{local.phase='reconcile';return fail('RECONCILE_REQUIRED')}
}
