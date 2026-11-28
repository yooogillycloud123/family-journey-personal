import fs from 'node:fs';
import vm from 'node:vm';
import crypto from 'node:crypto';
import assert from 'node:assert/strict';
const dir=new URL('./',import.meta.url);
const raw=fs.readFileSync(new URL('request.json',dir));
const request=JSON.parse(raw),receipt=JSON.parse(fs.readFileSync(new URL('result.json',dir),'utf8'));
const validator=fs.readFileSync(new URL('validator.js',dir),'utf8');
const check=vm.runInNewContext(validator+'\ncomplete779');
const blob=crypto.createHash('sha1').update('blob '+raw.length+'\0').update(raw).digest('hex');
function validate(r){
 assert.equal(r.protocol,'moa.learning.result.v1');
 assert.equal(r.jobId,request.jobId);
 assert.equal(r.requestBlobSha,blob);
 assert.equal(r.scope,'nonpersonal_test_only');
 assert.equal(r.execution.mode,'current_interactive_chat');
 for(const k of ['automaticTriggerVerified','maximumReasoningVerified','usageVerified','productionWriteAllowed'])assert.equal(r.execution[k],false);
 assert.equal(request.productionWriteAllowed,false);
 assert.equal(request.releaseAllowed,false);
 assert.ok(check(r.card),'R791 complete779');
 assert.deepEqual(r.card.subjects.map(s=>s.id).sort(),request.requirements.subjects.filter(s=>s!=='english').sort());
 for(const s of r.card.subjects){assert.equal(s.discovery.length,3);assert.equal(new Set(s.discovery.map(d=>d.question)).size,3);assert.equal(new Set(s.discovery.map(d=>d.en.question)).size,3)}
 return true;
}
assert.ok(validate(receipt));
const bad=[
 {...receipt,requestBlobSha:'incorrect'},
 {...receipt,jobId:'another-job'},
 {...receipt,card:{...receipt.card,subjects:receipt.card.subjects.slice(0,5)}},
 {...receipt,execution:{...receipt.execution,productionWriteAllowed:true}},
 {...receipt,execution:{...receipt.execution,automaticTriggerVerified:true}},
 {...receipt,card:{...receipt.card,subjects:receipt.card.subjects.map((s,i)=>i?s:{...s,discovery:[s.discovery[0],s.discovery[0],s.discovery[0]]})}}
];
for(const b of bad)assert.throws(()=>validate(b));
console.log(JSON.stringify({requestBlob:blob,receiptSha256:crypto.createHash('sha256').update(fs.readFileSync(new URL('result.json',dir))).digest('hex'),R791_SCHEMA_PASS:true,subjects:7,discovery:18,negativeTests:bad.length,liveChatReceipt:true,unattended:false,providerUsageVerified:false,productionWrites:false},null,2));
