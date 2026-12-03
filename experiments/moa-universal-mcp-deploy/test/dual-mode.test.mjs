// R825 server dual mode: unattended (runId) vs explicit semi-automatic window (provider/epoch/window/lease).
// Offline: fake socket + fake storage, fake /fire. No token, no network, no device data.
import test from 'node:test'; import assert from 'node:assert/strict';
import * as A from '../relay-autorun.mjs';
import worker, {MoaDeviceRelay} from '../relay-worker.mjs';

const TOKEN = 'sk-ant-oat01-' + 'x'.repeat(40), TRIG = 'trig_01TESTTESTTESTTEST';
const env = (cards = '1', runs = '24') => ({MOA_CLAUDE_AUTORUN_MODE: 'pilot', MOA_CLAUDE_ROUTINE_ID: TRIG, MOA_CLAUDE_ROUTINE_TOKEN: TOKEN,
  MOA_CLAUDE_AUTORUN_CARDS_PER_RUN: cards, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: runs});
const T0 = Date.UTC(2026, 11, 3, 7, 0);
const uid = n => `${String(n).padStart(8, '0')}-0000-4000-8000-${String(n).padStart(12, '0')}`;
const H = c => c.repeat(64);
const leased = n => ({status: 'leased', id: uid(n), revision: H('a'), lease: uid(n + 500), media: {kind: 'photo', consent: true}});
const receipt = n => ({status: 'committed', id: uid(n), revision: H('a'), localWriteVerified: true, resultHash: H('c')});
const jobArgs = n => ({id: uid(n), revision: H('a'), lease: uid(n + 500)});
const CARD = {summary: 's'}; // the relay core only checks shape/size; the Worker validates R791 before this point

// ---------------- pure state machine ----------------
for (const cards of [3, 5]) test(`auto run: ${cards} cards per run, idempotent lease/commit counters, budget enforced`, () => {
  const cfg = A.autorunConfig(env(String(cards))); assert.equal(cfg.cardsPerRun, cards);
  const consent = {epoch: 'e1', provider: 'claude', enabled: true}, RID = uid(9000);
  const d = A.decideLearning(null, cfg, T0, {provider: 'claude', epoch: 'e1', pending: 9}, consent); assert.equal(d.fire, true);
  let s = A.begin(A.settle(A.reserve(d.state, T0, 'learning', RID, 'e1'), RID, {outcome: 'fired', code: 'AUTORUN_FIRED'}, T0 + 1), RID, T0 + 2, consent).state;
  for (let i = 1; i <= cards; i++) {
    assert.equal(A.claimGate(s, RID, T0 + 3, consent, cfg).ok, true, `claim ${i} allowed`);
    s = A.recordClaim(s, RID, leased(i), T0 + 3);
    s = A.recordClaim(s, RID, leased(i), T0 + 3); // replayed reply
    assert.equal(A.autoOwnsJob(s, uid(i), T0 + 4), RID);
    s = A.recordCommit(s, {...receipt(i), localWriteVerified: false}, T0 + 4); // unverified receipt never counts
    s = A.recordCommit(s, {...receipt(i), resultHash: 'nothex'}, T0 + 4);
    s = A.recordCommit(s, receipt(i), T0 + 5); s = A.recordCommit(s, receipt(i), T0 + 5); // duplicate commit reply
  }
  s = A.recordCommit(s, receipt(777), T0 + 6); // job not leased by this run
  assert.deepEqual([s.run.cardsLeased, s.run.cardsCommitted], [cards, cards]);
  assert.equal(A.claimGate(s, RID, T0 + 7, consent, cfg).error, 'AUTORUN_RUN_CARD_LIMIT');
  assert.equal(A.autoOwnsJob(s, uid(777), T0 + 7), '');
  assert.equal(A.autoOwnsJob(A.end(s, RID, 'batch_done', T0 + 8).state, uid(1), T0 + 9), '', 'ended run owns nothing');
});
test('config caps: cardsPerRun stays within 1..5 and defaults to 1 (server limit unchanged unless the owner edits it)', () => {
  assert.equal(A.autorunConfig(env('6')).cardsPerRun, 1); assert.equal(A.autorunConfig(env('0')).cardsPerRun, 1);
  assert.equal(A.autorunConfig({...env(), MOA_CLAUDE_AUTORUN_CARDS_PER_RUN: undefined}).cardsPerRun, 1);
});
test('semi window: explicit open validation, provider/epoch/window binding, single lease, verified receipts only', () => {
  const c = {epoch: 'e2', provider: 'chatgpt', enabled: true}, W = uid(1), msg = {provider: 'chatgpt', epoch: 'e2', windowId: W, limit: 3};
  for (const bad of [{provider: 'sol'}, {limit: 0}, {limit: 6}, {limit: 2.5}, {windowId: 'x'}, {epoch: ''}])
    assert.equal(A.semiOpen(null, {...msg, ...bad}, c, T0, false).code, 'SEMI_INVALID_REQUEST', JSON.stringify(bad));
  assert.equal(A.semiOpen(null, msg, {...c, provider: 'claude'}, T0, false).code, 'SEMI_CONSENT_MISMATCH');
  assert.equal(A.semiOpen(null, msg, {...c, epoch: 'e1'}, T0, false).code, 'SEMI_CONSENT_MISMATCH');
  assert.equal(A.semiOpen(null, msg, {...c, enabled: false}, T0, false).code, 'SEMI_CONSENT_MISMATCH');
  assert.equal(A.semiOpen(null, msg, c, T0, true).code, 'SEMI_AUTO_RUN_ACTIVE');
  let w = A.semiOpen(null, msg, c, T0, false); assert.equal(w.code, 'SEMI_WINDOW_OPEN'); w = w.state;
  assert.equal(A.semiOpen(w, msg, c, T0 + 1, false).state, w, 'same window re-open is idempotent');
  assert.equal(A.semiOpen(w, {...msg, windowId: uid(2)}, c, T0 + 1, false).code, 'SEMI_WINDOW_BUSY');
  const g = (m, a, at = T0 + 10, cc = c, p = 'chatgpt') => A.semiGate(w, {provider: p, method: m, args: a}, cc, at);
  assert.equal(g('claimLearningJob', {}, T0 + 10, c, 'claude').error, 'SEMI_PROVIDER_MISMATCH');
  assert.equal(g('submitLearningCard', jobArgs(1)).error, 'SEMI_LEASE_MISMATCH', 'no lease yet');
  for (let i = 1; i <= 3; i++) {
    assert.equal(g('claimLearningJob', {}).ok, true);
    w = A.semiRecord(w, 'claimLearningJob', {}, leased(i), T0 + 10);
    assert.equal(g('claimLearningJob', {}).error, 'SEMI_LEASE_INFLIGHT');
    assert.equal(g('submitLearningCard', {...jobArgs(i), lease: uid(999)}).error, 'SEMI_LEASE_MISMATCH');
    assert.equal(g('commitLearningCard', {...jobArgs(i), revision: H('d')}).error, 'SEMI_LEASE_MISMATCH');
    assert.equal(g('commitLearningCard', jobArgs(i + 1)).error, 'SEMI_LEASE_MISMATCH');
    assert.equal(g('submitLearningCard', jobArgs(i)).ok, true);
    w = A.semiRecord(w, 'commitLearningCard', jobArgs(i), {...receipt(i), resultHash: 'x'}, T0 + 11);
    assert.equal(w.committed.length, i - 1, 'receipt without a valid resultHash does not count');
    w = A.semiRecord(w, 'claimLearningJob', {}, leased(i), T0 + 12); // a failed commit released the slot: lease again
    w = A.semiRecord(w, 'commitLearningCard', jobArgs(i), receipt(i), T0 + 12);
  }
  assert.equal(w.committed.length, 3); assert.equal(w.closed, true); assert.equal(w.closeReason, 'batch_done');
  assert.equal(g('claimLearningJob', {}).error, 'SEMI_WINDOW_CLOSED');
  assert.deepEqual(A.semiPublic(w, T0 + 13).receipts.map(r => r.id), [uid(1), uid(2), uid(3)]);
});
test('semi window: expiry, consent change, idle lease release, queue empty', () => {
  const c = {epoch: 'e1', provider: 'claude', enabled: true}, msg = {provider: 'claude', epoch: 'e1', windowId: uid(5), limit: 5};
  let w = A.semiOpen(null, msg, c, T0, false).state;
  assert.equal(A.semiGate(w, {provider: 'claude', method: 'claimLearningJob', args: {}}, c, T0 + A.SEMI.maxWindowMs).error, 'SEMI_WINDOW_CLOSED');
  assert.equal(A.semiGate(w, {provider: 'claude', method: 'claimLearningJob', args: {}}, {...c, enabled: false}, T0 + 1).error, 'SEMI_WINDOW_CLOSED');
  assert.equal(A.semiApplyConsent(w, {...c, provider: 'chatgpt'}, T0 + 1).closeReason, 'consent_changed');
  assert.equal(A.semiApplyConsent(w, c, T0 + 1), w, 'unchanged consent keeps the window');
  w = A.semiRecord(w, 'claimLearningJob', {}, leased(1), T0 + 1);
  assert.equal(A.semiGate(w, {provider: 'claude', method: 'claimLearningJob', args: {}}, c, T0 + 2).error, 'SEMI_LEASE_INFLIGHT');
  assert.equal(A.semiGate(w, {provider: 'claude', method: 'claimLearningJob', args: {}}, c, T0 + 2 + A.SEMI.leaseIdleMs).ok, true, 'idle lease released');
  assert.equal(A.semiRecord(w, 'claimLearningJob', {}, {status: 'empty'}, T0 + 3).closeReason, 'queue_empty');
  assert.equal(A.semiClose(w, 'user_closed', T0 + 4, uid(6)), w, 'closing another window id is ignored');
  assert.equal(A.semiClose(w, 'user_closed', T0 + 4, uid(5)).closed, true);
});

// ---------------- Durable Object (fake socket + storage) ----------------
function relay(e) {
  const store = new Map();
  const state = {getWebSockets: () => [], storage: {get: async k => structuredClone(store.get(k)), put: async (k, v) => { store.set(k, structuredClone(v)); }}};
  const r = new MoaDeviceRelay(state, {MOA_DEVICE_KEY_SHA256: '0'.repeat(64), ...e});
  const sent = []; const ws = {send: m => sent.push(JSON.parse(m)), close() {}, deserializeAttachment: () => ({fingerprint: '0'.repeat(64)})};
  r.core.attach(ws); let t = T0; r.now = () => t;
  const fires = []; r.fetchImpl = async (u, i) => { fires.push(JSON.parse(JSON.parse(i.body).text)); return new Response(JSON.stringify({type: 'routine_fire', claude_code_session_id: 'session_01X'}), {status: 200}); };
  const msg = m => r.webSocketMessage(ws, JSON.stringify({protocol: 1, ...m}));
  const op = async (o, b) => (await r.fetch(new Request('https://moa.internal/autorun/' + o, {method: 'POST', body: JSON.stringify({provider: 'claude', ...b})}))).json();
  // Sends one MCP-side RPC; if it reaches the device, answers with reply(rpcMessage) and returns [result, rpcMessage].
  const rpc = async (body, reply) => {
    const before = sent.length; const p = r.fetch(new Request('https://moa.internal/rpc', {method: 'POST', body: JSON.stringify(body)}));
    await new Promise(res => setTimeout(res, 5));
    const m = sent.slice(before).find(x => x.type === 'rpc');
    if (m) await r.webSocketMessage(ws, JSON.stringify({type: 'reply', id: m.id, provider: m.provider, result: reply(m)}));
    return [await (await p).json(), m];
  };
  const tick = ms => { t += ms; };
  return {r, ws, sent, store, fires, msg, op, rpc, tick};
}
const hello = (h, f) => h.msg({type: 'hello', localAdapterReady: true, consent: true, features: f});
const lastOf = (h, type) => h.sent.filter(m => m.type === type).at(-1);

test('DO legacy (R823: autorun1 only): chat claim/submit/commit path and rpc message unchanged, no ctx', async () => {
  const h = relay(env());
  await hello(h, ['autorun1']);
  const [c, m] = await h.rpc({provider: 'claude', method: 'claimLearningJob', args: {}}, () => leased(1));
  assert.equal(c.status, 'leased'); assert.equal(m.ctx, undefined); assert.deepEqual(Object.keys(m).sort(), ['args', 'id', 'method', 'provider', 'type']);
  const [s] = await h.rpc({provider: 'claude', method: 'submitLearningCard', args: {...jobArgs(1), card: CARD}}, () => ({status: 'ready', id: uid(1), revision: H('a'), localWriteVerified: false}));
  assert.equal(s.status, 'ready');
  await h.msg({type: 'semiWindowOpen', provider: 'claude', epoch: 'e1', windowId: uid(3), limit: 3});
  assert.equal(lastOf(h, 'semiStatus'), undefined, 'devices without semi1 never receive semi messages');
});

test('DO strict (semi1): no window → chat refused; ChatGPT window binds provider, epoch, lease; 3 verified commits then closed', async () => {
  const h = relay(env());
  await hello(h, ['autorun1', 'semi1']);
  const [refused] = await h.rpc({provider: 'chatgpt', method: 'claimLearningJob', args: {}}, () => leased(1));
  assert.equal(refused.code, 'SEMI_WINDOW_CLOSED'); assert.equal(h.sent.filter(m => m.type === 'rpc').length, 0, 'never reached the device');
  await h.msg({type: 'autorunConsent', epoch: 'e2', provider: 'chatgpt', enabled: true});
  const W = uid(10);
  await h.msg({type: 'semiWindowOpen', provider: 'claude', epoch: 'e2', windowId: W, limit: 3});
  assert.equal(lastOf(h, 'semiStatus').code, 'SEMI_CONSENT_MISMATCH');
  await h.msg({type: 'semiWindowOpen', provider: 'chatgpt', epoch: 'e2', windowId: W, limit: 3});
  assert.equal(lastOf(h, 'semiStatus').code, 'SEMI_WINDOW_OPEN'); assert.equal(lastOf(h, 'semiStatus').limit, 3);
  assert.equal((await h.rpc({provider: 'claude', method: 'claimLearningJob', args: {}}, () => leased(1)))[0].code, 'SEMI_PROVIDER_MISMATCH');
  for (let i = 1; i <= 3; i++) {
    const [c, m] = await h.rpc({provider: 'chatgpt', method: 'claimLearningJob', args: {}}, () => leased(i));
    assert.equal(c.status, 'leased'); assert.deepEqual(m.ctx, {mode: 'semi', windowId: W}); assert.deepEqual(m.args, {});
    assert.equal((await h.rpc({provider: 'chatgpt', method: 'claimLearningJob', args: {}}, () => leased(9)))[0].code, 'SEMI_LEASE_INFLIGHT');
    assert.equal((await h.rpc({provider: 'chatgpt', method: 'submitLearningCard', args: {...jobArgs(i), lease: uid(999), card: CARD}}, () => ({})))[0].code, 'SEMI_LEASE_MISMATCH');
    const [s] = await h.rpc({provider: 'chatgpt', method: 'submitLearningCard', args: {...jobArgs(i), card: CARD}}, () => ({status: 'ready', id: uid(i), revision: H('a'), localWriteVerified: false}));
    assert.equal(s.status, 'ready');
    const [k] = await h.rpc({provider: 'chatgpt', method: 'commitLearningCard', args: jobArgs(i)}, () => receipt(i));
    assert.equal(k.status, 'committed');
    await new Promise(res => setTimeout(res, 5));
    assert.equal(lastOf(h, 'semiStatus').committed, i);
  }
  assert.equal(lastOf(h, 'semiStatus').code, 'SEMI_WINDOW_CLOSED'); assert.equal(lastOf(h, 'semiStatus').reason, 'batch_done');
  assert.equal((await h.rpc({provider: 'chatgpt', method: 'claimLearningJob', args: {}}, () => leased(4)))[0].code, 'SEMI_WINDOW_CLOSED');
  const st = await h.op('status', {}); assert.deepEqual([st.semiWindow.committed, st.semiWindow.open, st.semiWindow.provider], [3, false, 'chatgpt']);
  assert.equal(h.fires.length, 0, 'a semi window never fires a scheduled task'); assert.equal(st.autorun.attemptsToday, 0, 'and never uses the unattended daily cap');
});

test('DO strict: window and unattended run never overlap; OFF closes the window; lastReject is visible', async () => {
  const h = relay(env());
  await hello(h, ['autorun1', 'semi1']);
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: true});
  await h.msg({type: 'semiWindowOpen', provider: 'claude', epoch: 'e1', windowId: uid(20), limit: 2});
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 4});
  assert.equal(lastOf(h, 'autorunStatus').code, 'AUTORUN_SEMI_WINDOW_OPEN'); assert.equal(h.fires.length, 0);
  assert.equal((await h.op('status', {})).autorun.lastReject.code, 'AUTORUN_SEMI_WINDOW_OPEN');
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: false});
  await new Promise(res => setTimeout(res, 5));
  assert.equal(lastOf(h, 'semiStatus').reason, 'consent_changed');
  assert.equal((await h.rpc({provider: 'claude', method: 'claimLearningJob', args: {}}, () => leased(1)))[0].code, 'SEMI_WINDOW_CLOSED');
});

for (const cards of [3, 5]) test(`DO strict unattended: ${cards} cards in one run, submit/commit bound to the run's own leases, chat claims refused`, async () => {
  const h = relay(env(String(cards)));
  await hello(h, ['autorun1', 'semi1']);
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: true});
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 9});
  assert.equal(h.fires.length, 1); const {runId, cardsPerRun} = h.fires[0]; assert.equal(cardsPerRun, cards);
  h.tick(5000); assert.equal((await h.op('begin', {runId})).cardsPerRun, cards);
  await h.msg({type: 'semiWindowOpen', provider: 'claude', epoch: 'e1', windowId: uid(30), limit: 3});
  assert.equal(lastOf(h, 'semiStatus').code, 'SEMI_AUTO_RUN_ACTIVE');
  assert.equal((await h.rpc({provider: 'claude', method: 'claimLearningJob', args: {}}, () => leased(1)))[0].code, 'AUTORUN_RUNID_REQUIRED');
  assert.equal((await h.rpc({provider: 'claude', method: 'submitLearningCard', args: {...jobArgs(1), card: CARD}}, () => ({})))[0].code, 'SEMI_WINDOW_CLOSED', 'job not leased by the run');
  for (let i = 1; i <= cards; i++) {
    const [c, m] = await h.rpc({provider: 'claude', method: 'claimLearningJob', args: {}, runId}, () => leased(i));
    assert.equal(c.status, 'leased'); assert.deepEqual(m.ctx, {mode: 'auto', runId}); assert.deepEqual(m.args, {});
    const [s, sm] = await h.rpc({provider: 'claude', method: 'submitLearningCard', args: {...jobArgs(i), card: CARD}}, () => ({status: 'ready', id: uid(i), revision: H('a'), localWriteVerified: false}));
    assert.equal(s.status, 'ready'); assert.deepEqual(sm.ctx, {mode: 'auto', runId});
    const [k] = await h.rpc({provider: 'claude', method: 'commitLearningCard', args: jobArgs(i)}, () => receipt(i));
    assert.equal(k.status, 'committed');
    await h.rpc({provider: 'claude', method: 'commitLearningCard', args: jobArgs(i)}, () => receipt(i)); // repeated commit reply
  }
  assert.equal((await h.rpc({provider: 'chatgpt', method: 'commitLearningCard', args: jobArgs(1)}, () => receipt(1)))[0].code, 'SEMI_WINDOW_CLOSED', 'other provider cannot use the run lease');
  assert.equal((await h.rpc({provider: 'claude', method: 'claimLearningJob', args: {}, runId}, () => leased(99)))[0].code, 'AUTORUN_RUN_CARD_LIMIT');
  const st = (await h.op('status', {})).autorun.run; assert.deepEqual([st.cardsLeased, st.cardsCommitted], [cards, cards]);
  assert.equal((await h.op('end', {runId, outcome: 'batch_done'})).status, 'ok');
});

test('Worker: capabilities expose separated modes and only the caller provider\'s window; no plan claim, no token', async () => {
  const KEY = 'k'.repeat(48), GPT = 'g'.repeat(48);
  const dev = {fetch: async u => new Response(JSON.stringify(new URL(u).pathname === '/status'
    ? {connected: true, ready: true, strictModes: true, semiWindow: {open: true, provider: 'chatgpt', until: 'x', limit: 3, committed: 1}} : {}))};
  const e = {MOA_RELAY_ENABLED: 'true', MOA_CLAUDE_KEY: KEY, MOA_CHATGPT_KEY: GPT, MOA_RELAY: {idFromName: () => 'id', get: () => dev}, ...env()};
  const caps = async k => (await (await worker.fetch(new Request('https://x/mcp', {method: 'POST', headers: {'content-type': 'application/json', 'x-api-key': k},
    body: JSON.stringify({jsonrpc: '2.0', id: 1, method: 'tools/call', params: {name: 'getConnectionCapabilities', arguments: {}}})}), e)).json()).result.structuredContent;
  const g = await caps(GPT), c = await caps(KEY);
  assert.equal(g.executionModes, 'separated'); assert.equal(g.semiWindow.committed, 1); assert.equal(c.semiWindow, null);
  for (const x of [g, c]) { assert.equal(x.accountPlan, 'unknown'); assert.equal(x.accountPlanVerified, false); assert.ok(!JSON.stringify(x).includes('sk-ant')); }
});


test('R825 wire: capability ACK only for semi1; explicit ChatGPT ON/OFF ACKs; legacy unchanged', async () => {
  const old = relay(env()); await hello(old, ['autorun1']);
  assert.deepEqual(lastOf(old,'helloAccepted'), {type:'helloAccepted',protocol:1});
  await old.msg({type:'autorunConsent',epoch:'e1',provider:'chatgpt',enabled:true});
  assert.equal(lastOf(old,'autorunStatus').code,'AUTORUN_CONSENT_OFF');
  const h = relay(env()); await hello(h,['autorun1','semi1']);
  assert.deepEqual(lastOf(h,'helloAccepted').features,['semi1']);
  await h.msg({type:'autorunConsent',epoch:'e1',provider:'chatgpt',enabled:true});
  assert.equal(lastOf(h,'autorunStatus').code,'AUTORUN_CONSENT_SAVED');
  await h.msg({type:'autorunConsent',epoch:'e1',provider:'chatgpt',enabled:false});
  assert.equal(lastOf(h,'autorunStatus').code,'AUTORUN_CONSENT_OFF');
  assert.equal(h.fires.length,0);
});

test('R825 wire: reserved runId delivered BEFORE the first external fire, old clients unchanged',async()=>{
  for(const strict of [false,true]){
    const h=relay(env('3')); await hello(h,strict?['autorun1','semi1']:['autorun1']);
    await h.msg({type:'autorunConsent',epoch:'e1',provider:'claude',enabled:true});
    const orig=h.r.fetchImpl; let reached=0;
    h.r.fetchImpl=async(u,i)=>{
      const payload=JSON.parse(JSON.parse(i.body).text);
      const firing=h.sent.find(m=>m.type==='autorunStatus'&&m.code==='AUTORUN_FIRING');
      if(strict)assert.equal(firing?.runId,payload.runId);else assert.equal(firing,undefined);
      reached++;return orig(u,i);
    };
    await h.msg({type:'learningPending',provider:'claude',epoch:'e1',pending:3});
    assert.equal(reached,1);assert.equal(lastOf(h,'autorunStatus').code,'AUTORUN_FIRED');
    assert.equal(h.fires.length,1);
  }
});

test('R825 wire: socket close/revoke releases exact window; stale close never releases replacement',async()=>{
  const h=relay(env());await hello(h,['autorun1','semi1']);
  await h.msg({type:'autorunConsent',epoch:'e1',provider:'chatgpt',enabled:true});
  const first=uid(81),second=uid(82);
  await h.msg({type:'semiWindowOpen',provider:'chatgpt',epoch:'e1',windowId:first,limit:3});
  await h.r.webSocketClose(h.ws);
  assert.equal(h.store.get('semi').closeReason,'socket_closed');
  const ws2={send:m=>h.sent.push(JSON.parse(m)),close(){},deserializeAttachment:()=>({fingerprint:'0'.repeat(64)})};
  assert.equal(h.r.core.attach(ws2),true);
  const msg=m=>h.r.webSocketMessage(ws2,JSON.stringify({protocol:1,...m}));
  await msg({type:'hello',localAdapterReady:true,consent:true,features:['autorun1','semi1']});
  await msg({type:'autorunConsent',epoch:'e2',provider:'chatgpt',enabled:true});
  await msg({type:'semiWindowOpen',provider:'chatgpt',epoch:'e2',windowId:second,limit:3});
  await h.r.webSocketClose(h.ws);
  assert.equal(h.store.get('semi').windowId,second);
  assert.equal(h.store.get('semi').closed,false);
  await msg({type:'revoke'});
  assert.equal(h.store.get('semi').closeReason,'consent_changed');
  assert.equal(h.fires.length,0);
});
