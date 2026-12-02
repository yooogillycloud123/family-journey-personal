// Live check against the OFFICIAL /fire endpoint with NO real credential (no session, no usage).
// Verifies reachability, the documented error envelope, and that relay-autorun classifies a real
// rejection as "not started" (reservation released, no unconfirmed block).
// Usage: node experiments/moa-claude-autorun/live-fire-negative-check.mjs [trig_id]
import assert from 'node:assert/strict';
import {fireRoutine, settle, reserve, normalize, autorunConfig} from '../moa-universal-mcp-deploy/relay-autorun.mjs';
const id = process.argv[2] || 'trig_01Pa5qZK5hMSpCEooGfAydrP';
const url = `https://api.anthropic.com/v1/claude_code/routines/${id}/fire`;
const results = [];
const noAuth = await fetch(url, {method: 'POST', headers: {'anthropic-version': '2023-06-01', 'content-type': 'application/json'}, body: '{"text":"unauthenticated-check"}'});
const a = await noAuth.json().catch(() => null);
results.push({check: 'no Authorization header', status: noAuth.status, errorType: a?.error?.type, requestId: a?.request_id});
assert.equal(noAuth.status, 401); assert.equal(a?.type, 'error'); assert.equal(a?.error?.type, 'authentication_error');
const cfg = autorunConfig({MOA_CLAUDE_AUTORUN_MODE: 'probe', MOA_CLAUDE_ROUTINE_ID: id, MOA_CLAUDE_ROUTINE_TOKEN: 'sk-ant-oat01-' + '0'.repeat(40)});
let raw = null; const spy = async (u, i) => { const r = await fetch(u, i); raw = {status: r.status, body: await r.clone().json().catch(() => null)}; return r; };
const t = Date.now(), rid = '00000000-0000-4000-8000-000000000000';
const res = await fireRoutine(spy, cfg, JSON.stringify({kind: 'moa-autorun-v1', runKind: 'probe', runId: rid, cardsPerRun: 0}), t);
const s = settle(reserve(normalize(null, t), t, 'probe', rid), rid, res, t);
results.push({check: 'format-valid fake token through relay-autorun.fireRoutine', status: raw.status, errorType: raw.body?.error?.type, requestId: raw.body?.request_id, classified: res.code, outcome: res.outcome, runAfter: s.run, blocked: s.blocked});
assert.equal(raw.status, 401); assert.equal(res.outcome, 'not_started'); assert.equal(res.code, 'AUTORUN_REJECTED_401'); assert.equal(s.run, null); assert.equal(s.blocked, '');
console.log(JSON.stringify({endpoint: url, results}, null, 1));
