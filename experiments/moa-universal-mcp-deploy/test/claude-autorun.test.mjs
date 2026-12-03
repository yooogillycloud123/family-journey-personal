// node --test experiments/moa-universal-mcp-deploy/test/*.test.mjs
// Offline: Anthropic /fire is a local fake. No token, no network, no device data.
import test from 'node:test'; import assert from 'node:assert/strict';
import * as A from '../relay-autorun.mjs';
import worker, {MoaDeviceRelay} from '../relay-worker.mjs';

const TOKEN = 'sk-ant-oat01-' + 'x'.repeat(40), TRIG = 'trig_01TESTTESTTESTTEST';
const pilotEnv = {MOA_CLAUDE_AUTORUN_MODE: 'pilot', MOA_CLAUDE_ROUTINE_ID: TRIG, MOA_CLAUDE_ROUTINE_TOKEN: TOKEN};
const cfg = A.autorunConfig(pilotEnv);
const consent = {epoch: 'e1', provider: 'claude', enabled: true};
const T0 = Date.UTC(2026, 11, 2, 7, 0);
const sig = (n = 2) => ({provider: 'claude', epoch: 'e1', pending: n});
const fired = {outcome: 'fired', code: 'AUTORUN_FIRED', sessionId: 'session_01X'};
const RID = '11111111-1111-4111-8111-111111111111';
const start = (now = T0) => { const d = A.decideLearning(null, cfg, now, sig(), consent); assert.equal(d.fire, true); return A.reserve(d.state, now, 'learning', RID, 'e1'); };

test('config: opt-in mode, pilot defaults 1 run/day and 1 card/run', () => {
  assert.equal(A.autorunConfig({}).mode, 'off');
  assert.equal(A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MODE: 'on'}).mode, 'off');
  assert.equal(A.autorunConfig({...pilotEnv, MOA_CLAUDE_ROUTINE_TOKEN: 'nope'}).ok, false);
  assert.deepEqual([cfg.mode, cfg.maxRunsPerDay, cfg.cardsPerRun], ['pilot', 1, 1]);
  const c = A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: '6', MOA_CLAUDE_AUTORUN_CARDS_PER_RUN: '3'});
  assert.deepEqual([c.maxRunsPerDay, c.cardsPerRun], [6, 3]);
});
test('learning signal requires pilot mode, claude, matching consent epoch and pending work', () => {
  assert.equal(A.decideLearning(null, A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MODE: 'probe'}), T0, sig(), consent).code, 'AUTORUN_MODE_PROBE_ONLY');
  assert.equal(A.decideLearning(null, cfg, T0, {...sig(), provider: 'chatgpt'}, consent).code, 'AUTORUN_PROVIDER_UNSUPPORTED');
  assert.equal(A.decideLearning(null, cfg, T0, {...sig(), epoch: 'e0'}, consent).code, 'AUTORUN_CONSENT_MISMATCH');
  assert.equal(A.decideLearning(null, cfg, T0, sig(), {...consent, enabled: false}).code, 'AUTORUN_CONSENT_MISMATCH');
  assert.equal(A.decideLearning(null, cfg, T0, sig(), {...consent, provider: 'sol'}).code, 'AUTORUN_CONSENT_MISMATCH');
  assert.equal(A.decideLearning(null, cfg, T0, sig(0), consent).code, 'AUTORUN_NOTHING_PENDING');
});
test('fire request matches the documented endpoint, headers and body; bounded deadline', async () => {
  const calls = [];
  const r = await A.fireRoutine(async (u, i) => { calls.push([u, i]); return new Response(JSON.stringify({type: 'routine_fire', claude_code_session_id: 'session_01ABC', claude_code_session_url: 'u'}), {status: 200}); }, cfg, 'payload');
  assert.deepEqual(r, {outcome: 'fired', code: 'AUTORUN_FIRED', sessionId: 'session_01ABC'});
  assert.equal(calls[0][0], `https://api.anthropic.com/v1/claude_code/routines/${TRIG}/fire`);
  assert.equal(calls[0][1].headers.authorization, 'Bearer ' + TOKEN); assert.ok(calls[0][1].headers['anthropic-version']);
  assert.equal(JSON.parse(calls[0][1].body).text, 'payload'); assert.ok(calls[0][1].signal);
  const hang = await A.fireRoutine((u, i) => new Promise((_, rej) => i.signal.addEventListener('abort', () => rej(new Error('aborted')))), cfg, 'p', T0, 30);
  assert.deepEqual(hang, {outcome: 'uncertain', code: 'AUTORUN_FIRE_TIMEOUT'});
});
test('5xx, network, timeout and odd 200 are UNCERTAIN: no refund, no relaunch by time, block until evidence or user reset', async () => {
  for (const res of [{outcome: 'uncertain', code: 'AUTORUN_SERVER_500'}, {outcome: 'uncertain', code: 'AUTORUN_FIRE_NETWORK'}]) {
    let s = A.settle(start(), RID, res, T0 + 1);
    assert.equal(s.run.phase, 'unknown'); assert.equal(s.attemptsToday, 1, 'attempt not refunded');
    assert.equal(A.decideLearning(s, A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: '24'}), T0 + 3 * 60_000, sig(), consent).code, 'AUTORUN_INFLIGHT');
    const later = T0 + A.AUTORUN.confirmWindowMs + 60_000;
    const blocked = A.reconcile(s, later); assert.equal(blocked.blocked, 'AUTORUN_UNCONFIRMED');
    const c24 = A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: '24'});
    assert.equal(A.decideLearning(s, c24, later + 10 * 3_600_000, sig(), consent).code, 'AUTORUN_BLOCKED_UNCONFIRMED', 'time alone never unblocks');
    const late = A.begin(blocked, RID, later + 1, consent); assert.equal(late.ok, true); assert.equal(late.state.blocked, '', 'correlated late begin reconciles');
    const reset = A.userReset(blocked, later, consent, 'e1'); assert.equal(reset.state.blocked, ''); assert.equal(reset.state.run.outcome, 'user_reset');
    assert.equal(A.userReset(blocked, later, consent, 'e0').error, 'AUTORUN_CONSENT_MISMATCH');
  }
});
test('a 200 whose session never begins (e.g. usage limit) also blocks instead of re-firing', () => {
  const s = A.settle(start(), RID, fired, T0 + 1);
  const later = A.reconcile(s, T0 + A.AUTORUN.confirmWindowMs + 2);
  assert.equal(later.blocked, 'AUTORUN_UNCONFIRMED'); assert.equal(later.run.phase, 'unconfirmed');
});
test('429 and 4xx are documented as not started: reservation released, Retry-After delta and HTTP-date honoured', async () => {
  const mk = (st, h) => async () => new Response('{}', {status: st, headers: h || {}});
  const d = await A.fireRoutine(mk(429, {'retry-after': '120'}), cfg, 'x', T0); assert.equal(d.backoffMs, 120_000);
  const date = new Date(T0 + 300_000).toUTCString();
  const h = await A.fireRoutine(mk(429, {'retry-after': date}), cfg, 'x', T0); assert.ok(Math.abs(h.backoffMs - 300_000) <= 1000);
  const s = A.settle(start(), RID, d, T0); assert.equal(s.run, null); assert.equal(s.backoffUntil, T0 + 120_000); assert.equal(s.attemptsToday, 1);
  const rej = await A.fireRoutine(mk(401), cfg, 'x'); assert.equal(rej.code, 'AUTORUN_REJECTED_401'); assert.equal(rej.outcome, 'not_started');
});
test('stale settle never overwrites a newer run', () => {
  const s = start();
  const other = {...s, run: {...s.run, id: '22222222-2222-4222-8222-222222222222'}};
  assert.deepEqual(A.settle(other, RID, fired, T0 + 1).run, other.run);
});
test('run lifecycle: begin → claim gate (1 card) → commit attribution → end; empty claim ends run', () => {
  let s = A.settle(start(), RID, fired, T0 + 1);
  assert.equal(A.claimGate(s, RID, T0 + 2, consent, cfg).error, 'AUTORUN_RUN_NOT_STARTED');
  const b = A.begin(s, RID, T0 + 2, consent); assert.equal(b.ok, true); s = b.state;
  assert.equal(s.confirmedToday, 1); assert.equal(s.run.phase, 'confirmed');
  assert.equal(A.claimGate(s, RID, T0 + 3, consent, cfg).ok, true);
  s = A.recordClaim(s, RID, {status: 'leased', id: 'job-1'}, T0 + 3);
  assert.equal(A.claimGate(s, RID, T0 + 4, consent, cfg).error, 'AUTORUN_RUN_CARD_LIMIT');
  s = A.recordCommit(s, {status: 'committed', id: 'job-1', localWriteVerified: true, resultHash: 'b'.repeat(64)}, T0 + 5);
  s = A.recordCommit(s, {status: 'committed', id: 'job-x', localWriteVerified: true, resultHash: 'b'.repeat(64)}, T0 + 5);
  assert.equal(s.run.cardsCommitted, 1, 'only jobs leased in this run are attributed');
  const e = A.end(s, RID, 'batch_done', T0 + 6); assert.equal(e.state.run.phase, 'ended');
  assert.equal(A.decideLearning(e.state, A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: '5'}), T0 + A.AUTORUN.minGapMs + 10, sig(), consent).fire, true, 'next batch allowed after a terminal run');
  assert.equal(A.decideLearning(e.state, cfg, T0 + A.AUTORUN.minGapMs + 10, sig(), consent).code, 'AUTORUN_DAILY_CAP', 'pilot: 1 run/day');
  const s2 = A.begin(A.settle(start(), RID, fired, T0 + 1), RID, T0 + 2, consent).state;
  assert.equal(A.recordClaim(s2, RID, {status: 'empty'}, T0 + 3).run.outcome, 'queue_empty');
});
test('OFF, engine change or new consent epoch revokes the run; begin and claims are refused', () => {
  const s = A.begin(A.settle(start(), RID, fired, T0 + 1), RID, T0 + 2, consent).state;
  for (const c of [{...consent, enabled: false}, {...consent, provider: 'chatgpt'}, {...consent, epoch: 'e2'}]) {
    const r = A.applyConsent(s, c, T0 + 3); assert.equal(r.run.phase, 'revoked');
    assert.equal(A.claimGate(r, RID, T0 + 4, c, cfg).error, 'AUTORUN_CONSENT_REVOKED');
    assert.equal(A.begin(r, RID, T0 + 4, c).error, 'AUTORUN_CONSENT_REVOKED');
  }
  const pre = A.settle(start(), RID, fired, T0 + 1);
  assert.equal(A.begin(pre, RID, T0 + 2, {...consent, enabled: false}).error, 'AUTORUN_CONSENT_REVOKED');
});
test('probe runs: probe mode only, no claim allowed, begin/end evidence', () => {
  const pc = A.autorunConfig({...pilotEnv, MOA_CLAUDE_AUTORUN_MODE: 'probe'});
  assert.equal(A.decideProbe(null, cfg, T0).code, 'AUTORUN_PROBE_DISABLED');
  const d = A.decideProbe(null, pc, T0); assert.equal(d.fire, true);
  let s = A.settle(A.reserve(d.state, T0, 'probe', RID), RID, fired, T0 + 1);
  s = A.begin(s, RID, T0 + 2, null).state; assert.equal(s.run.phase, 'confirmed');
  assert.equal(A.claimGate(s, RID, T0 + 3, consent, pc).error, 'AUTORUN_PROBE_NO_CLAIM');
  assert.equal(A.end(s, RID, 'probe_done', T0 + 4).state.run.outcome, 'probe_done');
  assert.ok(!JSON.stringify(A.publicStatus(s, pc, T0 + 4)).includes('sk-ant'));
});

// ---------- Durable Object with a fake socket and storage ----------
function relay(env) {
  const store = new Map();
  const state = {getWebSockets: () => [], storage: {get: async k => structuredClone(store.get(k)), put: async (k, v) => { store.set(k, structuredClone(v)); }}};
  const r = new MoaDeviceRelay(state, {MOA_DEVICE_KEY_SHA256: '0'.repeat(64), ...env});
  const sent = []; const ws = {send: m => sent.push(JSON.parse(m)), close() {}, deserializeAttachment: () => ({fingerprint: '0'.repeat(64)})};
  r.core.attach(ws); let t = T0; r.now = () => t;
  const fires = []; let fireResponse = () => new Response(JSON.stringify({type: 'routine_fire', claude_code_session_id: 'session_01X', claude_code_session_url: 'u'}), {status: 200});
  r.fetchImpl = async (u, i) => { fires.push({u, body: JSON.parse(i.body)}); return fireResponse(); };
  const msg = m => r.webSocketMessage(ws, JSON.stringify({protocol: 1, ...m}));
  const op = async (o, b) => (await r.fetch(new Request('https://moa.internal/autorun/' + o, {method: 'POST', body: JSON.stringify({provider: 'claude', ...b})}))).json();
  return {r, ws, sent, store, fires, msg, op, tick: ms => { t += ms; }, setFire: f => { fireResponse = f; }};
}
const last = h => h.sent.at(-1);

test('DO: old R813 hello (no features) never receives autorun messages and never fires', async () => {
  const h = relay(pilotEnv);
  await h.msg({type: 'hello', localAdapterReady: true, consent: true}); assert.equal(last(h).type, 'helloAccepted');
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: true});
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 3});
  assert.equal(h.sent.length, 1, 'nothing but helloAccepted'); assert.equal(h.fires.length, 0);
});
test('DO: full pilot run with correlated evidence, card budget, terminal notification, no duplicate fire', async () => {
  const h = relay(pilotEnv);
  await h.msg({type: 'hello', localAdapterReady: true, consent: true, features: ['autorun1']});
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 3});
  assert.equal(last(h).code, 'AUTORUN_CONSENT_MISMATCH', 'no consent yet');
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: true}); assert.equal(last(h).code, 'AUTORUN_CONSENT_SAVED');
  await Promise.all([h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 3}), h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 3})]);
  assert.equal(h.fires.length, 1, 'concurrent signals fire once');
  const runId = h.fires[0].body.text && JSON.parse(h.fires[0].body.text).runId;
  assert.ok(A.validRunId(runId)); assert.equal(JSON.parse(h.fires[0].body.text).cardsPerRun, 1);
  assert.ok(h.sent.some(m => m.code === 'AUTORUN_FIRED' && m.runId === runId)); assert.ok(h.sent.some(m => m.code === 'AUTORUN_INFLIGHT'));
  assert.equal((await h.op('begin', {runId: '22222222-2222-4222-8222-222222222222'})).code, 'AUTORUN_RUN_UNKNOWN');
  h.tick(20_000);
  const b = await h.op('begin', {runId}); assert.deepEqual([b.status, b.phase, b.cardsPerRun], ['ok', 'confirmed', 1]);
  // claim with runId: device receives exactly {} ; second claim exceeds the pilot budget
  const claim = () => h.r.fetch(new Request('https://moa.internal/rpc', {method: 'POST', body: JSON.stringify({provider: 'claude', method: 'claimLearningJob', args: {}, runId})}));
  h.r.core.hello(h.ws, {type: 'hello', protocol: 1, localAdapterReady: true, consent: true});
  const p = claim(); await new Promise(r => setTimeout(r, 5));
  const rpc = h.sent.find(m => m.type === 'rpc'); assert.deepEqual(rpc.args, {});
  await h.r.webSocketMessage(h.ws, JSON.stringify({type: 'reply', id: rpc.id, provider: 'claude', result: {status: 'leased', id: '33333333-3333-4333-8333-333333333333', revision: 'a'.repeat(64), lease: '44444444-4444-4444-8444-444444444444', media: {kind: 'photo', consent: true}}}));
  assert.equal((await (await p).json()).status, 'leased');
  assert.equal((await (await claim()).json()).code, 'AUTORUN_RUN_CARD_LIMIT');
  const e = await h.op('end', {runId, outcome: 'batch_done'}); assert.equal(e.status, 'ok');
  await new Promise(r => setTimeout(r, 5));
  assert.ok(h.sent.some(m => m.code === 'AUTORUN_RUN_ENDED' && m.runId === runId && m.outcome === 'batch_done'));
  const st = await h.op('status', {}); assert.equal(st.autorun.run.cardsLeased, 1); assert.equal(st.autorun.confirmedToday, 1);
  h.tick(5 * 60_000); await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 2});
  assert.equal(last(h).code, 'AUTORUN_DAILY_CAP'); assert.equal(h.fires.length, 1);
  assert.ok(!JSON.stringify([...h.sent, ...h.store.values()]).includes('sk-ant-oat01'), 'token never leaves the Worker');
});
test('DO: 503 from /fire blocks further launches until the app user resets', async () => {
  const h = relay({...pilotEnv, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: '24'}); h.setFire(() => new Response('{}', {status: 503}));
  await h.msg({type: 'hello', localAdapterReady: true, consent: true, features: ['autorun1']});
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: true});
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 1}); assert.equal(last(h).code, 'AUTORUN_SERVER_503');
  h.tick(A.AUTORUN.confirmWindowMs + 1000);
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 1}); assert.equal(last(h).code, 'AUTORUN_BLOCKED_UNCONFIRMED');
  h.tick(12 * 3_600_000); await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 1}); assert.equal(last(h).code, 'AUTORUN_BLOCKED_UNCONFIRMED');
  assert.equal(h.fires.length, 1);
  await h.msg({type: 'autorunReset', epoch: 'e1'}); assert.equal(last(h).code, 'AUTORUN_RESET');
  h.setFire(() => new Response(JSON.stringify({type: 'routine_fire', claude_code_session_id: 'session_02', claude_code_session_url: 'u'}), {status: 200}));
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 1}); assert.equal(last(h).code, 'AUTORUN_FIRED'); assert.equal(h.fires.length, 2);
});
test('DO: OFF during a run revokes it and ends with a device notification; reconnect-free stale socket cannot fire', async () => {
  const h = relay(pilotEnv);
  await h.msg({type: 'hello', localAdapterReady: true, consent: true, features: ['autorun1']});
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: true});
  await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 1});
  const runId = JSON.parse(h.fires[0].body.text).runId; await h.op('begin', {runId});
  await h.msg({type: 'autorunConsent', epoch: 'e1', provider: 'claude', enabled: false}); assert.ok(h.sent.some(m => m.code === 'AUTORUN_CONSENT_OFF'));
  await new Promise(r => setTimeout(r, 5));
  assert.ok(h.sent.some(m => m.code === 'AUTORUN_RUN_ENDED' && m.outcome === 'consent_revoked'));
  assert.equal((await h.op('begin', {runId})).code, 'AUTORUN_CONSENT_REVOKED');
  h.r.webSocketClose(h.ws); await h.msg({type: 'learningPending', provider: 'claude', epoch: 'e1', pending: 1});
  assert.equal(h.fires.length, 1, 'disconnected socket is ignored');
});
test('Worker: tools/list unchanged when autorun is off; autorun tools and runId only in probe/pilot; capabilities never expose the token', async () => {
  const KEY = 'k'.repeat(48); const dev = {fetch: async u => new Response(JSON.stringify(new URL(u).pathname === '/status' ? {connected: true, ready: true} : {status: 'ok', autorun: {mode: 'pilot'}}))};
  const env = e => ({MOA_RELAY_ENABLED: 'true', MOA_CLAUDE_KEY: KEY, MOA_RELAY: {idFromName: () => 'id', get: () => dev}, ...e});
  const call = (e, method, params) => worker.fetch(new Request('https://x/mcp', {method: 'POST', headers: {'content-type': 'application/json', 'x-api-key': KEY}, body: JSON.stringify({jsonrpc: '2.0', id: 1, method, params})}), env(e)).then(r => r.json());
  const off = (await call({}, 'tools/list', {})).result.tools;
  assert.deepEqual(off.map(t => t.name), ['getConnectionCapabilities', 'claimLearningJob', 'submitLearningCard', 'commitLearningCard', 'getLearningCardSchema']);
  assert.deepEqual(off[1].inputSchema.properties, {});
  const on = (await call(pilotEnv, 'tools/list', {})).result.tools;
  assert.deepEqual(on.map(t => t.name), ['getConnectionCapabilities', 'claimLearningJob', 'submitLearningCard', 'commitLearningCard', 'getLearningCardSchema', 'beginAutorunRun', 'endAutorunRun', 'getAutorunStatus', 'requestAutorunProbe']);
  assert.ok(on[1].inputSchema.properties.runId); assert.deepEqual(on[2], off[2]); assert.deepEqual(on[3], off[3]);
  assert.equal((await call({}, 'tools/call', {name: 'getAutorunStatus', arguments: {}})).error.code, -32602, 'not callable when off');
  assert.equal((await call({}, 'tools/call', {name: 'claimLearningJob', arguments: {runId: RID}})).result.structuredContent.code, 'INVALID_REQUEST', 'runId rejected when off');
  const caps = (await call(pilotEnv, 'tools/call', {name: 'getConnectionCapabilities', arguments: {}})).result.structuredContent;
  assert.equal(caps.claudeAutorunMode, 'pilot'); assert.equal(caps.automaticExecution, false); assert.ok(!JSON.stringify(caps).includes('sk-ant'));
});
