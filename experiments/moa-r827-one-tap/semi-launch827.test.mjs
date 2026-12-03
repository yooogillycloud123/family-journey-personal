import test from 'node:test';
import assert from 'node:assert/strict';
import vm from 'node:vm';
import fs from 'node:fs';
const fn=vm.runInNewContext(fs.readFileSync(new URL('./semi-launch827.js',import.meta.url),'utf8')+'\ncreateSemiLaunch827');
function setup(){let t=0;const sent=[],s={provider:'chatgpt',mode:'semi',visible:true,busy:false,active:false,fresh:true,ready:false,dialog:false,ack:''};
const q=fn({read:()=>s,clock:()=>t,send:a=>{sent.push(a);s.busy=true;return a==='semi'?'approval':'launch'}});
return {q,s,sent,advance:n=>t+=n}}
test('fresh already approved session opens directly once',()=>{const {q,s,sent}=setup();Object.assign(s,{active:true,ready:true});assert.equal(q.start(),true);assert.equal(q.update(),false);assert.deepEqual(sent,['openChat'])});
test('first explicit approval waits for matching ACK and ready',()=>{const {q,s,sent}=setup();assert.equal(q.start(),true);Object.assign(s,{ack:'wrong',ready:true,active:true});assert.equal(q.update(),false);Object.assign(s,{ack:'approval',busy:false,ready:false});assert.equal(q.update(),false);s.ready=true;assert.equal(q.update(),true);assert.equal(q.update(),false);assert.deepEqual(sent,['semi','openChat'])});
test('cancel, stale ack, and provider switch cannot open',()=>{for(const kind of ['cancel','stale','switch']){const {q,s,sent}=setup();q.start();if(kind==='cancel')q.cancel();if(kind==='switch')s.provider='claude';Object.assign(s,{ack:kind==='stale'?'wrong':'approval',active:true,ready:true,busy:false});assert.equal(q.update(),false);assert.deepEqual(sent,['semi'])}});
test('expiry or background prevents unexpected launch',()=>{for(const kind of ['expiry','background']){const {q,s,sent,advance}=setup();q.start();Object.assign(s,{ack:'approval',active:true,ready:true,busy:false});if(kind==='expiry')advance(60000);else s.visible=false;assert.equal(q.update(),false);assert.deepEqual(sent,['semi'])}});
test('Claude and auto mode untouched; busy/old session blocked',()=>{for(const [k,v] of [['provider','claude'],['mode','auto'],['busy',true],['active',true]]){const {q,s,sent}=setup();s[k]=v;assert.equal(q.start(),false);assert.deepEqual(sent,[])}});
