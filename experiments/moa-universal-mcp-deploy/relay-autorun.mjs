// MOA unattended Claude learning — official Claude Code scheduled-task API trigger (state machine).
// Docs: https://platform.claude.com/docs/en/api/claude-code/routines-fire
//   POST https://api.anthropic.com/v1/claude_code/routines/{trig_...}/fire
//   Authorization: Bearer <per-task token>, anthropic-version required, body {text}.
//   200 {type:"routine_fire",claude_code_session_id,...}; 400/401/403/404 not started; 429 Retry-After;
//   NO idempotency key: every accepted request creates a new session.
// Safety model (agreed with ChatGPT review of PR #18):
//  * A run is identified by a random runId delivered only inside the fire payload. The started session
//    proves itself by calling beginAutorunRun(runId) through the MOA MCP connector (correlated evidence).
//  * A fire whose start is not confirmed (5xx, transport error, timeout, odd 200 body, or a 200 whose
//    session never calls begin) becomes UNCONFIRMED and BLOCKS further fires. It is only cleared by a
//    late correlated begin or an explicit user reset from the app. Never by elapsed time alone.
//  * Attempts and confirmed starts are counted separately; the daily cap applies to attempts.
//  * Pilot defaults: 1 run per KST day, 1 card per run. Opt-in: MOA_CLAUDE_AUTORUN_MODE=probe|pilot.
//  * Learning runs are bound to the device consent epoch; OFF / engine change / revoke ends them.
//  * The token is never stored, logged, returned or sent to the device.

export const AUTORUN = Object.freeze({
  fireTimeoutMs: 10_000,
  confirmWindowMs: 10 * 60_000,
  runIdleMs: 25 * 60_000,
  minGapMs: 2 * 60_000,
  errorBackoffMs: 5 * 60_000,
  configBackoffMs: 60 * 60_000,
  maxRetryAfterMs: 6 * 3_600_000,
});
export const END_OUTCOMES = ['batch_done', 'queue_empty', 'device_not_ready', 'consent_revoked', 'error', 'probe_done'];
const UUID = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const EPOCH = /^[A-Za-z0-9._:-]{1,64}$/;
export const validRunId = v => typeof v === 'string' && UUID.test(v);
export const validEpoch = v => typeof v === 'string' && EPOCH.test(v);

const int = (v, d, lo, hi) => { const n = Number.parseInt(v ?? '', 10); return Number.isInteger(n) && n >= lo && n <= hi ? n : d; };
export function autorunConfig(env) {
  const id = env?.MOA_CLAUDE_ROUTINE_ID, token = env?.MOA_CLAUDE_ROUTINE_TOKEN;
  const wanted = ['probe', 'pilot'].includes(env?.MOA_CLAUDE_AUTORUN_MODE) ? env.MOA_CLAUDE_AUTORUN_MODE : 'off';
  const ok = wanted !== 'off'
    && typeof id === 'string' && /^trig_[A-Za-z0-9]{8,64}$/.test(id)
    && typeof token === 'string' && token.startsWith('sk-ant-oat01-') && token.length >= 30 && token.length <= 512;
  return {
    ok, mode: ok ? wanted : 'off', id, token,
    maxRunsPerDay: int(env?.MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY, 1, 1, 24),
    cardsPerRun: int(env?.MOA_CLAUDE_AUTORUN_CARDS_PER_RUN, 1, 1, 5),
  };
}

const kstDay = t => new Date(t + 9 * 3_600_000).toISOString().slice(0, 10);
export function normalize(st, now) {
  const day = kstDay(now);
  const s = { day, attemptsToday: 0, confirmedToday: 0, lastFireAt: 0, backoffUntil: 0, blocked: '', lastCode: '', run: null, ...(st || {}) };
  if (s.day !== day) { s.day = day; s.attemptsToday = 0; s.confirmedToday = 0; }
  return s;
}

// Apply time-based transitions that never create new fires.
export function reconcile(st, now) {
  const s = normalize(st, now), r = s.run;
  if (!r) return s;
  if (['reserved', 'fired', 'unknown'].includes(r.phase)) {
    const since = r.phase === 'reserved' ? r.reservedAt : r.firedAt;
    const limit = r.phase === 'reserved' ? AUTORUN.fireTimeoutMs * 3 : AUTORUN.confirmWindowMs;
    if (now - since > limit) return { ...s, blocked: 'AUTORUN_UNCONFIRMED', lastCode: 'AUTORUN_UNCONFIRMED', run: { ...r, phase: 'unconfirmed' } };
  }
  if (r.phase === 'confirmed' && now - r.lastActivityAt > AUTORUN.runIdleMs)
    return { ...s, run: { ...r, phase: 'ended', outcome: 'idle_timeout', endedAt: now } };
  return s;
}
const busy = r => r && ['reserved', 'fired', 'unknown', 'confirmed'].includes(r.phase);
export const consentOK = (c, epoch) => c?.enabled === true && c.provider === 'claude' && validEpoch(c.epoch) && (epoch === undefined || c.epoch === epoch);

function gate(s, cfg, now) {
  if (s.blocked) return s.blocked === 'AUTORUN_UNCONFIRMED' ? 'AUTORUN_BLOCKED_UNCONFIRMED' : s.blocked;
  if (now < s.backoffUntil) return 'AUTORUN_BACKOFF';
  if (busy(s.run)) return 'AUTORUN_INFLIGHT';
  if (now - s.lastFireAt < AUTORUN.minGapMs) return 'AUTORUN_MIN_GAP';
  if (s.attemptsToday >= cfg.maxRunsPerDay) return 'AUTORUN_DAILY_CAP';
  return '';
}
// Device signal: {provider, epoch, pending}
export function decideLearning(st, cfg, now, signal, consent) {
  if (!cfg.ok) return { code: 'AUTORUN_NOT_CONFIGURED' };
  if (cfg.mode !== 'pilot') return { code: 'AUTORUN_MODE_PROBE_ONLY' };
  if (signal?.provider !== 'claude') return { code: 'AUTORUN_PROVIDER_UNSUPPORTED' };
  if (!validEpoch(signal.epoch) || !consentOK(consent, signal.epoch)) return { code: 'AUTORUN_CONSENT_MISMATCH' };
  if (!(Number.isInteger(signal.pending) && signal.pending > 0 && signal.pending <= 100000)) return { code: 'AUTORUN_NOTHING_PENDING' };
  const s = reconcile(st, now), g = gate(s, cfg, now);
  return g ? { code: g, state: s } : { fire: true, state: s };
}
export function decideProbe(st, cfg, now) {
  if (!cfg.ok) return { code: 'AUTORUN_NOT_CONFIGURED' };
  if (cfg.mode !== 'probe') return { code: 'AUTORUN_PROBE_DISABLED' };
  const s = reconcile(st, now), g = gate(s, cfg, now);
  return g ? { code: g, state: s } : { fire: true, state: s };
}
export function reserve(s, now, kind, runId, consentEpoch = '') {
  return { ...s, attemptsToday: s.attemptsToday + 1, lastFireAt: now, lastCode: 'AUTORUN_FIRING',
    run: { id: runId, kind, phase: 'reserved', consentEpoch, reservedAt: now, firedAt: 0, confirmedAt: 0, lastActivityAt: 0, endedAt: 0,
      outcome: '', sessionId: '', cardsLeased: 0, cardsCommitted: 0, jobIds: [], committedJobIds: [] } };
}

export function parseRetryAfter(v, now) {
  if (typeof v !== 'string' || !v.trim()) return 600_000;
  const t = v.trim();
  const ms = /^\d+$/.test(t) ? Number(t) * 1000 : Date.parse(t) - now;
  return Number.isFinite(ms) ? Math.min(Math.max(ms, 1000), AUTORUN.maxRetryAfterMs) : 600_000;
}
export async function fireRoutine(fetchFn, cfg, text, now = Date.now(), timeoutMs = AUTORUN.fireTimeoutMs) {
  const ctl = new AbortController(); const timer = setTimeout(() => ctl.abort(), timeoutMs);
  let r;
  try {
    r = await fetchFn(`https://api.anthropic.com/v1/claude_code/routines/${cfg.id}/fire`, {
      method: 'POST', signal: ctl.signal,
      headers: { authorization: `Bearer ${cfg.token}`, 'anthropic-version': '2023-06-01', 'anthropic-beta': 'experimental-cc-routine-2026-04-01', 'content-type': 'application/json' },
      body: JSON.stringify({ text }),
    });
  } catch (e) { clearTimeout(timer); return { outcome: 'uncertain', code: ctl.signal.aborted ? 'AUTORUN_FIRE_TIMEOUT' : 'AUTORUN_FIRE_NETWORK' }; }
  clearTimeout(timer);
  if (r.status === 200) {
    let j = null; try { j = await r.json(); } catch {}
    return j?.type === 'routine_fire' && typeof j.claude_code_session_id === 'string'
      ? { outcome: 'fired', code: 'AUTORUN_FIRED', sessionId: j.claude_code_session_id.slice(0, 80) }
      : { outcome: 'uncertain', code: 'AUTORUN_FIRE_UNEXPECTED_BODY' };
  }
  if (r.status === 429) return { outcome: 'not_started', code: 'AUTORUN_RATE_LIMITED', backoffMs: parseRetryAfter(r.headers?.get?.('retry-after'), now) };
  if ([400, 401, 403, 404].includes(r.status)) return { outcome: 'not_started', code: 'AUTORUN_REJECTED_' + r.status, backoffMs: AUTORUN.configBackoffMs };
  return { outcome: 'uncertain', code: 'AUTORUN_SERVER_' + r.status }; // 5xx may still have created a session
}
// Only the run that was reserved may be settled (stale callbacks are ignored).
export function settle(st, runId, res, now) {
  const s = normalize(st, now);
  if (!s.run || s.run.id !== runId) return s;
  const r = { ...s.run };
  if (res.code === 'AUTORUN_ABORTED_BEFORE_FIRE') return { ...s, run: null, attemptsToday: Math.max(0, s.attemptsToday - 1), lastCode: res.code }; // no request was sent
  if (res.outcome === 'not_started') return { ...s, run: null, backoffUntil: now + res.backoffMs, lastCode: res.code };
  if (r.phase === 'reserved') { r.phase = res.outcome === 'fired' ? 'fired' : 'unknown'; r.firedAt = now; }
  if (res.sessionId) r.sessionId = res.sessionId;
  return { ...s, run: r, lastCode: res.code };
}

// MCP-side evidence from the started session.
export function begin(st, runId, now, consent) {
  const s = reconcile(st, now), r = s.run;
  if (!validRunId(runId) || !r || r.id !== runId) return { state: s, error: 'AUTORUN_RUN_UNKNOWN' };
  if (r.phase === 'ended') return { state: s, error: 'AUTORUN_RUN_ENDED' };
  if (r.phase === 'revoked') return { state: s, error: 'AUTORUN_CONSENT_REVOKED' };
  if (r.kind === 'learning' && !consentOK(consent, r.consentEpoch))
    return { state: { ...s, run: { ...r, phase: 'revoked', endedAt: now, outcome: 'consent_revoked' } }, error: 'AUTORUN_CONSENT_REVOKED' };
  if (r.phase === 'confirmed') return { state: s, ok: true };
  // reserved/fired/unknown/unconfirmed: correlated start evidence (late begin also lifts the block)
  const n = { ...s, confirmedToday: s.confirmedToday + 1, lastCode: 'AUTORUN_CONFIRMED',
    blocked: s.blocked === 'AUTORUN_UNCONFIRMED' ? '' : s.blocked,
    run: { ...r, phase: 'confirmed', confirmedAt: now, lastActivityAt: now, firedAt: r.firedAt || now } };
  return { state: n, ok: true };
}
export function claimGate(st, runId, now, consent, cfg) {
  const s = reconcile(st, now), r = s.run;
  if (!validRunId(runId) || !r || r.id !== runId) return { state: s, error: 'AUTORUN_RUN_UNKNOWN' };
  if (r.kind !== 'learning') return { state: s, error: 'AUTORUN_PROBE_NO_CLAIM' };
  if (r.phase === 'revoked' || !consentOK(consent, r.consentEpoch))
    return { state: { ...s, run: { ...r, phase: 'revoked', endedAt: r.endedAt || now, outcome: 'consent_revoked' } }, error: 'AUTORUN_CONSENT_REVOKED' };
  if (r.phase !== 'confirmed') return { state: s, error: r.phase === 'ended' ? 'AUTORUN_RUN_ENDED' : 'AUTORUN_RUN_NOT_STARTED' };
  if (r.cardsLeased >= cfg.cardsPerRun) return { state: s, error: 'AUTORUN_RUN_CARD_LIMIT' };
  return { state: s, ok: true };
}
export function recordClaim(st, runId, result, now) {
  const s = normalize(st, now), r = s.run;
  if (!r || r.id !== runId || r.phase !== 'confirmed') return s;
  if (result?.status === 'leased' && typeof result.id === 'string') {
    // Idempotent: a duplicated/replayed lease of the same job never consumes a second card of the budget.
    if (r.jobIds.includes(result.id)) return { ...s, run: { ...r, lastActivityAt: now } };
    return { ...s, run: { ...r, cardsLeased: r.cardsLeased + 1, jobIds: [...r.jobIds, result.id].slice(-10), lastActivityAt: now } };
  }
  if (result?.status === 'empty') return { ...s, lastCode: 'AUTORUN_QUEUE_DRAINED', run: { ...r, phase: 'ended', outcome: 'queue_empty', endedAt: now } };
  return { ...s, run: { ...r, lastActivityAt: now } };
}
export function recordCommit(st, result, now) {
  const s = normalize(st, now), r = s.run;
  if (!r || r.phase !== 'confirmed' || !r.jobIds.includes(result?.id)) return s;
  const done = r.committedJobIds || [];
  // Counted once per job, only on a verified durable receipt (a repeated commit reply is not a second card).
  if (result.status === 'committed' && result.localWriteVerified === true && HASH.test(result.resultHash || '') && !done.includes(result.id))
    return { ...s, run: { ...r, cardsCommitted: r.cardsCommitted + 1, committedJobIds: [...done, result.id].slice(-10), lastActivityAt: now } };
  return { ...s, run: { ...r, lastActivityAt: now } };
}
// Strict (semi1) devices: submit/commit without a runId belong to the active unattended run only if that
// run leased this exact job. Anything else must go through an explicit semi-automatic window.
export function autoOwnsJob(st, jobId, now) {
  const s = reconcile(st, now), r = s.run;
  return !!r && r.kind === 'learning' && r.phase === 'confirmed' && validRunId(jobId) && r.jobIds.includes(jobId) ? r.id : '';
}
export const autoBusy = (st, now) => busy(reconcile(st, now).run);

// ---------------- Semi-automatic window (shared by Claude and ChatGPT chats) ----------------
// Opened only by an explicit user action on the device (semiWindowOpen over the authenticated /device socket).
// Bound to provider + consent epoch + windowId; 1..5 verified cards; one lease at a time; 25 min maximum.
// It never fires a scheduled task, never counts toward the unattended daily cap and never bypasses account limits.
export const SEMI = Object.freeze({ maxWindowMs: 25 * 60_000, leaseIdleMs: 10 * 60_000, maxLimit: 5 });
export const SEMI_PROVIDERS = ['claude', 'chatgpt'];
const HASH = /^[0-9a-f]{64}$/i;
export const consentFor = (c, provider, epoch) => c?.enabled === true && c.provider === provider && validEpoch(c.epoch) && (epoch === undefined || c.epoch === epoch);
function semiLive(w, now) { return !!w && !w.closed && Number.isFinite(w.until) && now < w.until; }
function semiLeaseFresh(w, now) { return !!w?.lease && now - w.lease.at <= SEMI.leaseIdleMs; }
export function semiOpen(w, msg, consent, now, autoIsBusy) {
  const limit = msg?.limit;
  if (!SEMI_PROVIDERS.includes(msg?.provider) || !validEpoch(msg?.epoch) || !validRunId(msg?.windowId) || !Number.isInteger(limit) || limit < 1 || limit > SEMI.maxLimit)
    return { state: w, code: 'SEMI_INVALID_REQUEST' };
  if (!consentFor(consent, msg.provider, msg.epoch)) return { state: w, code: 'SEMI_CONSENT_MISMATCH' };
  if (semiLive(w, now)) {
    if (w.windowId === msg.windowId && w.provider === msg.provider && w.epoch === msg.epoch) return { state: w, code: 'SEMI_WINDOW_OPEN' };
    return { state: w, code: 'SEMI_WINDOW_BUSY' };
  }
  if (autoIsBusy) return { state: w, code: 'SEMI_AUTO_RUN_ACTIVE' };
  return { state: { windowId: msg.windowId, provider: msg.provider, epoch: msg.epoch, openedAt: now, until: now + SEMI.maxWindowMs,
    limit, lease: null, committed: [], closed: false, closeReason: '' }, code: 'SEMI_WINDOW_OPEN' };
}
export function semiClose(w, reason, now, windowId) {
  if (!w || w.closed || (windowId !== undefined && w.windowId !== windowId)) return w;
  return { ...w, closed: true, closeReason: reason, closedAt: now, lease: null };
}
// Consent change (OFF, engine change, new epoch) closes the window immediately.
export function semiApplyConsent(w, consent, now) {
  return w && !w.closed && !consentFor(consent, w.provider, w.epoch) ? semiClose(w, 'consent_changed', now) : w;
}
// Server-side authorization for a chat (no runId) call while a window is the only allowed path.
export function semiGate(w, { provider, method, args }, consent, now) {
  if (!semiLive(w, now)) return { error: 'SEMI_WINDOW_CLOSED', state: w && !w.closed && now >= w.until ? semiClose(w, 'expired', now) : w };
  if (!consentFor(consent, w.provider, w.epoch)) return { error: 'SEMI_WINDOW_CLOSED', state: semiClose(w, 'consent_changed', now) };
  if (provider !== w.provider) return { error: 'SEMI_PROVIDER_MISMATCH', state: w };
  const lease = semiLeaseFresh(w, now) ? w.lease : null, cur = lease ? w : { ...w, lease: null };
  if (method === 'claimLearningJob') {
    if (lease) return { error: 'SEMI_LEASE_INFLIGHT', state: cur };
    if (w.committed.length >= w.limit) return { error: 'SEMI_BATCH_LIMIT', state: cur };
    return { ok: true, state: cur };
  }
  if (method === 'submitLearningCard' || method === 'commitLearningCard')
    return lease && lease.id === args?.id && lease.lease === args?.lease && lease.revision === args?.revision ? { ok: true, state: cur } : { error: 'SEMI_LEASE_MISMATCH', state: cur };
  return { error: 'INVALID_REQUEST', state: cur };
}
export function semiRecord(w, method, args, result, now) {
  if (!w || w.closed) return w;
  if (method === 'claimLearningJob') {
    if (result?.status === 'leased' && validRunId(result.id) && !w.committed.some(c => c.id === result.id))
      return { ...w, lease: { id: result.id, lease: result.lease, revision: result.revision, at: now } };
    if (result?.status === 'empty') return semiClose(w, 'queue_empty', now);
    return w;
  }
  if (!w.lease || w.lease.id !== args?.id) return w;
  if (method === 'submitLearningCard') return { ...w, lease: { ...w.lease, at: now } };
  if (method === 'commitLearningCard') {
    if (result?.status === 'committed' && result.localWriteVerified === true && HASH.test(result.resultHash || '') && result.id === w.lease.id) {
      const n = { ...w, lease: null, committed: [...w.committed, { id: result.id, resultHash: result.resultHash.toLowerCase(), at: now }] };
      return n.committed.length >= n.limit ? semiClose(n, 'batch_done', now) : n;
    }
    return { ...w, lease: null }; // a failed commit releases the slot; the device keeps its own lease rules
  }
  return w;
}
export function semiPublic(w, now) {
  if (!w) return null;
  const iso = t => (t ? new Date(t).toISOString() : '');
  const open = semiLive(w, now);
  return { windowId: w.windowId, provider: w.provider, open, until: iso(w.until), limit: w.limit, committed: w.committed.length,
    leaseInFlight: open && semiLeaseFresh(w, now), closeReason: open ? '' : (w.closeReason || 'expired'),
    receipts: w.committed.map(c => ({ id: c.id, resultHash: c.resultHash })) };
}
export function end(st, runId, outcome, now) {
  const s = normalize(st, now), r = s.run;
  if (!validRunId(runId) || !r || r.id !== runId) return { state: s, error: 'AUTORUN_RUN_UNKNOWN' };
  if (r.phase === 'ended' || r.phase === 'revoked') return { state: s, ok: true };
  const o = END_OUTCOMES.includes(outcome) ? outcome : 'error';
  return { state: { ...s, lastCode: 'AUTORUN_RUN_ENDED', run: { ...r, phase: 'ended', outcome: o, endedAt: now } }, ok: true };
}
// Consent change from the device: OFF, engine change or new epoch ends a learning run.
export function applyConsent(st, consent, now) {
  const s = normalize(st, now), r = s.run;
  if (r && r.kind === 'learning' && busy(r) && !consentOK(consent, r.consentEpoch))
    return { ...s, lastCode: 'AUTORUN_CONSENT_REVOKED', run: { ...r, phase: 'revoked', outcome: 'consent_revoked', endedAt: now } };
  return s;
}
// Explicit user action in the app ("다시 시도"): clears an unconfirmed block for the current epoch.
export function userReset(st, now, consent, epoch) {
  const s = normalize(st, now);
  if (!consentOK(consent, epoch)) return { state: s, error: 'AUTORUN_CONSENT_MISMATCH' };
  const r = s.run && ['unknown', 'unconfirmed', 'fired', 'reserved'].includes(s.run.phase) ? { ...s.run, phase: 'ended', outcome: 'user_reset', endedAt: now } : s.run;
  return { state: { ...s, blocked: '', backoffUntil: 0, lastCode: 'AUTORUN_RESET', run: r }, ok: true };
}
export function publicStatus(st, cfg, now) {
  const s = reconcile(st, now), r = s.run, iso = t => (t ? new Date(t).toISOString() : '');
  return { mode: cfg.mode, configured: cfg.ok, day: s.day, attemptsToday: s.attemptsToday, confirmedToday: s.confirmedToday,
    maxRunsPerDay: cfg.maxRunsPerDay, cardsPerRun: cfg.cardsPerRun, blocked: s.blocked, backoffUntil: iso(s.backoffUntil > now ? s.backoffUntil : 0), lastCode: s.lastCode,
    lastReject: s.lastReject ? { code: s.lastReject.code, at: iso(s.lastReject.at) } : null,
    run: r ? { id: r.id, kind: r.kind, phase: r.phase, reservedAt: iso(r.reservedAt), firedAt: iso(r.firedAt), confirmedAt: iso(r.confirmedAt),
      endedAt: iso(r.endedAt), outcome: r.outcome, sessionId: r.sessionId, cardsLeased: r.cardsLeased, cardsCommitted: r.cardsCommitted } : null };
}
// Pre-fire refusals are otherwise only visible on the device; keep the latest one (code + time only).
export const noteReject = (st, code, now) => (code ? { ...normalize(st, now), lastReject: { code, at: now } } : st);
export const firePayload =(kind, runId, cardsPerRun, pending) =>
  JSON.stringify({ kind: 'moa-autorun-v1', runKind: kind, runId, cardsPerRun, ...(kind === 'learning' ? { pending } : {}) });
