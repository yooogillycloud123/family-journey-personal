// MOA unattended Claude learning: official Claude Code scheduled-task ("routine") API trigger.
// Docs: https://platform.claude.com/docs/en/api/claude-code/routines-fire
//   POST https://api.anthropic.com/v1/claude_code/routines/{trig_...}/fire
//   Authorization: Bearer <per-routine token sk-ant-oat01-...>, anthropic-version required.
//   200 {type:"routine_fire",claude_code_session_id,claude_code_session_url}; 429 Retry-After;
//   no idempotency key -> every accepted request creates a new session.
// Opt-in only: nothing fires unless MOA_CLAUDE_AUTORUN_ENABLED="true" and the routine id/token
// secrets are configured. The token is never logged, returned or sent to the device.
// The fired session uses the existing MOA Universal MCP connector (claim/submit/commit) and the
// unchanged 0.4.6 learning contract; this module only decides WHEN to start one.

export const AUTORUN = Object.freeze({
  inflightMs: 25 * 60_000,   // one session is assumed to be working the queue for up to 25 min
  minGapMs: 2 * 60_000,      // never fire twice within 2 min
  defaultMaxPerDay: 24,      // KST calendar day cap (bounded subscription usage)
  errorBackoffMs: 5 * 60_000,
  configBackoffMs: 60 * 60_000,
});

export function autorunConfig(env) {
  const id = env?.MOA_CLAUDE_ROUTINE_ID, token = env?.MOA_CLAUDE_ROUTINE_TOKEN;
  const max = Number.parseInt(env?.MOA_CLAUDE_AUTORUN_MAX_PER_DAY ?? '', 10);
  const ok = env?.MOA_CLAUDE_AUTORUN_ENABLED === 'true'
    && typeof id === 'string' && /^trig_[A-Za-z0-9]{8,64}$/.test(id)
    && typeof token === 'string' && token.startsWith('sk-ant-oat01-') && token.length >= 30 && token.length <= 512;
  return { ok, id, token, maxPerDay: Number.isInteger(max) && max > 0 && max <= 100 ? max : AUTORUN.defaultMaxPerDay };
}

const kstDay = t => new Date(t + 9 * 3_600_000).toISOString().slice(0, 10);

export function normalizeState(st, now) {
  const day = kstDay(now);
  const s = { lastFireAt: 0, inflightUntil: 0, backoffUntil: 0, day, dayCount: 0, lastCode: '', lastSessionId: '', ...(st || {}) };
  if (s.day !== day) { s.day = day; s.dayCount = 0; }
  return s;
}

// signal: {provider, pending} sent by the device after a successful hello.
export function decide(state, cfg, now, signal) {
  if (!cfg.ok) return { fire: false, code: 'AUTORUN_NOT_CONFIGURED' };
  if (signal?.provider !== 'claude') return { fire: false, code: 'AUTORUN_PROVIDER_UNSUPPORTED' };
  if (!(Number.isInteger(signal.pending) && signal.pending > 0 && signal.pending <= 100000)) return { fire: false, code: 'AUTORUN_NOTHING_PENDING' };
  const s = normalizeState(state, now);
  if (now < s.backoffUntil) return { fire: false, code: 'AUTORUN_BACKOFF', state: s };
  if (now < s.inflightUntil) return { fire: false, code: 'AUTORUN_INFLIGHT', state: s };
  if (now - s.lastFireAt < AUTORUN.minGapMs) return { fire: false, code: 'AUTORUN_MIN_GAP', state: s };
  if (s.dayCount >= cfg.maxPerDay) return { fire: false, code: 'AUTORUN_DAILY_CAP', state: s };
  return { fire: true, state: s };
}

// Reserve before the network call so overlapping signals see an in-flight session.
export function reserve(state, now) {
  return { ...state, lastFireAt: now, inflightUntil: now + AUTORUN.inflightMs, dayCount: state.dayCount + 1, lastCode: 'AUTORUN_FIRING' };
}

export async function fireRoutine(fetchFn, cfg, text) {
  let r;
  try {
    r = await fetchFn(`https://api.anthropic.com/v1/claude_code/routines/${cfg.id}/fire`, {
      method: 'POST',
      headers: {
        authorization: `Bearer ${cfg.token}`,
        'anthropic-version': '2023-06-01',
        'anthropic-beta': 'experimental-cc-routine-2026-04-01',
        'content-type': 'application/json',
      },
      body: JSON.stringify({ text }),
    });
  } catch { return { outcome: 'ambiguous', code: 'AUTORUN_FIRE_NETWORK' }; }
  if (r.status === 200) {
    let j = null; try { j = await r.json(); } catch {}
    return j?.type === 'routine_fire' && typeof j.claude_code_session_id === 'string'
      ? { outcome: 'fired', code: 'AUTORUN_FIRED', sessionId: j.claude_code_session_id.slice(0, 80) }
      : { outcome: 'ambiguous', code: 'AUTORUN_FIRE_UNEXPECTED_BODY' };
  }
  if (r.status === 429) {
    const ra = Number.parseInt(r.headers?.get?.('retry-after') || '', 10);
    return { outcome: 'rate_limited', code: 'AUTORUN_RATE_LIMITED', retryAfterMs: (Number.isFinite(ra) && ra > 0 ? Math.min(ra, 3600) : 600) * 1000 };
  }
  if ([400, 401, 403, 404].includes(r.status)) return { outcome: 'rejected', code: 'AUTORUN_REJECTED_' + r.status };
  return { outcome: 'retryable', code: 'AUTORUN_SERVER_' + r.status };
}

// Apply the fire result to a reserved state.
// Ambiguous outcomes keep the reservation: with no idempotency key a blind retry could start
// duplicate sessions; the reservation expires after inflightMs and the next device signal retries.
export function settle(reserved, res, now) {
  const s = { ...reserved, lastCode: res.code };
  if (res.outcome === 'fired') { s.lastSessionId = res.sessionId; return s; }
  if (res.outcome === 'ambiguous') return s;
  s.inflightUntil = 0; s.dayCount = Math.max(0, s.dayCount - 1);
  s.backoffUntil = now + (res.outcome === 'rate_limited' ? res.retryAfterMs : res.outcome === 'rejected' ? AUTORUN.configBackoffMs : AUTORUN.errorBackoffMs);
  return s;
}

// The fired session drains the queue with claimLearningJob; an empty claim ends the in-flight window.
export function observeClaim(state, provider, method, result, now) {
  if (!state || provider !== 'claude' || method !== 'claimLearningJob') return state;
  if (result?.status === 'empty') return { ...state, inflightUntil: 0, lastCode: 'AUTORUN_QUEUE_DRAINED' };
  if (result?.status === 'leased') return { ...state, inflightUntil: Math.max(state.inflightUntil || 0, now + AUTORUN.inflightMs) };
  return state;
}

export const firePayload = (pending, now) => JSON.stringify({ kind: 'moa-learning-pending', pending, signalAt: new Date(now).toISOString() });
