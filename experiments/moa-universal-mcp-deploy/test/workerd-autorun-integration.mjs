// Real workerd (Miniflare 4) integration for the Claude autorun relay. No account, deployment, phone,
// personal media or real token: api.anthropic.com is intercepted by outboundService.
import { Miniflare } from "miniflare";
import WebSocket from "ws";
import assert from "node:assert/strict";
import { randomUUID, randomBytes, createHash } from "node:crypto";
const hex = () => randomBytes(32).toString("hex");
const claude = hex(), device = hex(), TRIG = "trig_01WORKERDTESTONLY", FAKE = "sk-ant-oat01-" + "f".repeat(40);
const results = []; const wait = ms => new Promise(r => setTimeout(r, ms));
async function step(name, fn) { try { await fn(); results.push({ name, pass: true }); console.log("PASS", name); } catch (e) { results.push({ name, pass: false, error: String(e) }); console.error("FAIL", name, e); throw e; } }

async function instance(extra, fireMode) {
  const outbound = [];
  const mf = new Miniflare({
    modules: true, scriptPath: "relay-worker.mjs", compatibilityDate: "2025-11-25", host: "127.0.0.1", port: 0,
    bindings: { MOA_RELAY_ENABLED: "true", MOA_CLAUDE_KEY: claude, MOA_DEVICE_KEY_SHA256: createHash("sha256").update(device).digest("hex"), ...extra },
    durableObjects: { MOA_RELAY: { className: "MoaDeviceRelay", useSQLite: true } },
    outboundService: async request => {
      const body = await request.text(); outbound.push({ url: request.url, method: request.method, auth: request.headers.get("authorization"), version: request.headers.get("anthropic-version"), beta: request.headers.get("anthropic-beta"), body });
      if (new URL(request.url).hostname !== "api.anthropic.com") return new Response("blocked", { status: 599 });
      if (fireMode() === "503") return new Response('{"type":"error","error":{"type":"overloaded_error","message":"x"}}', { status: 503 });
      return new Response(JSON.stringify({ type: "routine_fire", claude_code_session_id: "session_01WORKERD" + outbound.length, claude_code_session_url: "https://claude.ai/code/session_01WORKERD" }), { status: 200, headers: { "content-type": "application/json" } });
    },
  });
  const base = await mf.ready;
  const rpc = async (method, params = {}) => (await (await fetch(new URL("/mcp", base), { method: "POST", headers: { "content-type": "application/json", "x-api-key": claude }, body: JSON.stringify({ jsonrpc: "2.0", id: randomUUID(), method, params }), signal: AbortSignal.timeout(25000) })).json());
  const tool = async (name, args = {}) => (await rpc("tools/call", { name, arguments: args })).result;
  const connect = () => new Promise((res, rej) => { const s = new WebSocket(new URL("/device", base).href.replace(/^http/, "ws"), { headers: { "x-api-key": device } }); const q = []; s.on("message", b => q.push(JSON.parse(b.toString()))); s.once("open", () => res({ s, q })); s.once("error", rej); });
  return { mf, base, rpc, tool, connect, outbound };
}
async function take(q, pred, ms = 3000) { for (let i = 0; i < ms / 25; i++) { const j = q.findIndex(pred); if (j >= 0) return q.splice(j, 1)[0]; await wait(25); } throw Error("missing message"); }
async function none(q, pred, ms = 600) { await wait(ms); assert.equal(q.findIndex(pred), -1); }
const pilot = { MOA_CLAUDE_AUTORUN_MODE: "pilot", MOA_CLAUDE_ROUTINE_ID: TRIG, MOA_CLAUDE_ROUTINE_TOKEN: FAKE };
const hello = (s, features) => s.send(JSON.stringify({ type: "hello", protocol: 1, localAdapterReady: true, consent: true, ...(features ? { features } : {}) }));
const send = (s, m) => s.send(JSON.stringify({ protocol: 1, ...m }));
const instances = [];
try {
  await step("autorun off: health 0.4.8 and the exact existing five tools (old clients unaffected)", async () => {
    const x = await instance({}, () => "200"); instances.push(x);
    assert.equal((await (await fetch(new URL("/health", x.base))).json()).serverVersion, "0.4.8");
    assert.deepEqual((await x.rpc("tools/list")).result.tools.map(t => t.name), ["getConnectionCapabilities", "claimLearningJob", "submitLearningCard", "commitLearningCard", "getLearningCardSchema"]);
    assert.equal((await x.tool("getConnectionCapabilities")).structuredContent.claudeAutorunMode, "off");
  });
  const P = await instance(pilot, () => "200"); instances.push(P);
  let dev, runId;
  await step("pilot: autorun tools listed; R813-style hello without features gets no new message types", async () => {
    assert.deepEqual((await P.rpc("tools/list")).result.tools.map(t => t.name).slice(5), ["beginAutorunRun", "endAutorunRun", "getAutorunStatus", "requestAutorunProbe"]);
    const old = await P.connect(); await take(old.q, m => m.type === "helloRequired"); hello(old.s); await take(old.q, m => m.type === "helloAccepted");
    send(old.s, { type: "autorunConsent", epoch: "e1", provider: "claude", enabled: true }); send(old.s, { type: "learningPending", provider: "claude", epoch: "e1", pending: 2 });
    await none(old.q, m => m.type === "autorunStatus"); assert.equal(P.outbound.length, 0);
    old.s.close(); await wait(300);
  });
  await step("device consent + pending -> exactly one official /fire with correct URL, headers and runId payload", async () => {
    dev = await P.connect(); await take(dev.q, m => m.type === "helloRequired"); hello(dev.s, ["autorun1"]); await take(dev.q, m => m.type === "helloAccepted");
    send(dev.s, { type: "autorunConsent", epoch: "e1", provider: "claude", enabled: true }); assert.equal((await take(dev.q, m => m.type === "autorunStatus")).code, "AUTORUN_CONSENT_SAVED");
    send(dev.s, { type: "learningPending", provider: "claude", epoch: "e1", pending: 2 }); send(dev.s, { type: "learningPending", provider: "claude", epoch: "e1", pending: 2 });
    const a = await take(dev.q, m => m.type === "autorunStatus"), b = await take(dev.q, m => m.type === "autorunStatus");
    const codes = [a.code, b.code].sort(); assert.deepEqual(codes, ["AUTORUN_FIRED", "AUTORUN_INFLIGHT"]);
    assert.equal(P.outbound.length, 1); const o = P.outbound[0];
    assert.equal(o.url, `https://api.anthropic.com/v1/claude_code/routines/${TRIG}/fire`); assert.equal(o.method, "POST");
    assert.equal(o.auth, "Bearer " + FAKE); assert.ok(o.version); assert.equal(o.beta, "experimental-cc-routine-2026-04-01");
    const text = JSON.parse(JSON.parse(o.body).text); runId = text.runId;
    assert.deepEqual([text.kind, text.runKind, text.cardsPerRun, text.pending], ["moa-autorun-v1", "learning", 1, 2]);
    assert.equal((a.code === "AUTORUN_FIRED" ? a : b).runId, runId);
  });
  await step("session evidence: beginAutorunRun(runId) confirms; claim(runId) reaches the device as {} ; budget 1 card", async () => {
    assert.equal((await P.tool("beginAutorunRun", { runId: randomUUID() })).structuredContent.code, "AUTORUN_RUN_UNKNOWN");
    const b = (await P.tool("beginAutorunRun", { runId })).structuredContent; assert.deepEqual([b.status, b.phase, b.cardsPerRun], ["ok", "confirmed", 1]);
    const pending = P.tool("claimLearningJob", { runId }); const r = await take(dev.q, m => m.type === "rpc");
    assert.equal(r.method, "claimLearningJob"); assert.deepEqual(r.args, {});
    const png = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jhB8AAAAASUVORK5CYII=";
    dev.s.send(JSON.stringify({ type: "reply", id: r.id, provider: "claude", result: { status: "leased", id: randomUUID(), revision: "a".repeat(64), lease: randomUUID(), media: { kind: "photo", consent: true, originalSha256: createHash("sha256").update(Buffer.from(png, "base64")).digest("hex"), images: [{ mimeType: "image/png", data: png }] } } }));
    const c = await pending; assert.equal(c.structuredContent.status, "leased"); assert.equal(c.structuredContent.learningCardContract.schemaVersion, "R791");
    assert.equal((await P.tool("claimLearningJob", { runId })).structuredContent.code, "AUTORUN_RUN_CARD_LIMIT");
  });
  await step("end -> device notified for the next batch; pilot daily cap stops a second fire; token never visible", async () => {
    assert.equal((await P.tool("endAutorunRun", { runId, outcome: "batch_done" })).structuredContent.status, "ok");
    const n = await take(dev.q, m => m.code === "AUTORUN_RUN_ENDED"); assert.deepEqual([n.runId, n.outcome], [runId, "batch_done"]);
    const st = (await P.tool("getAutorunStatus")).structuredContent.autorun;
    assert.deepEqual([st.attemptsToday, st.confirmedToday, st.run.cardsLeased, st.run.phase], [1, 1, 1, "ended"]);
    send(dev.s, { type: "learningPending", provider: "claude", epoch: "e1", pending: 1 });
    assert.equal((await take(dev.q, m => m.type === "autorunStatus")).code, "AUTORUN_MIN_GAP");
    assert.equal(P.outbound.length, 1);
    assert.ok(!JSON.stringify(st).includes("sk-ant") && !JSON.stringify(await P.tool("getConnectionCapabilities")).includes("sk-ant"));
  });
  await step("OFF revokes: consent off ends the next run's access; manual claim without runId keeps the existing path", async () => {
    send(dev.s, { type: "autorunConsent", epoch: "e1", provider: "claude", enabled: false }); assert.equal((await take(dev.q, m => m.code === "AUTORUN_CONSENT_OFF")).code, "AUTORUN_CONSENT_OFF");
    send(dev.s, { type: "learningPending", provider: "claude", epoch: "e1", pending: 1 }); assert.equal((await take(dev.q, m => m.type === "autorunStatus")).code, "AUTORUN_CONSENT_MISMATCH");
    const manual = P.tool("claimLearningJob"); const r = await take(dev.q, m => m.type === "rpc"); assert.deepEqual(r.args, {});
    dev.s.send(JSON.stringify({ type: "reply", id: r.id, provider: "claude", result: { status: "empty" } })); assert.equal((await manual).structuredContent.status, "empty");
    assert.equal(P.outbound.length, 1);
  });
  await step("503 from /fire is UNCERTAIN: no second launch while unconfirmed", async () => {
    let mode = "503"; const U = await instance({ ...pilot, MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: "24" }, () => mode); instances.push(U);
    const d = await U.connect(); await take(d.q, m => m.type === "helloRequired"); hello(d.s, ["autorun1"]); await take(d.q, m => m.type === "helloAccepted");
    send(d.s, { type: "autorunConsent", epoch: "e9", provider: "claude", enabled: true }); await take(d.q, m => m.type === "autorunStatus");
    send(d.s, { type: "learningPending", provider: "claude", epoch: "e9", pending: 1 }); assert.equal((await take(d.q, m => m.type === "autorunStatus")).code, "AUTORUN_SERVER_503");
    mode = "200"; send(d.s, { type: "learningPending", provider: "claude", epoch: "e9", pending: 1 }); assert.equal((await take(d.q, m => m.type === "autorunStatus")).code, "AUTORUN_INFLIGHT");
    assert.equal(U.outbound.length, 1); assert.equal((await U.tool("getAutorunStatus")).structuredContent.autorun.run.phase, "unknown");
    send(d.s, { type: "autorunReset", epoch: "e9" }); assert.equal((await take(d.q, m => m.type === "autorunStatus")).code, "AUTORUN_RESET");
  });
  await step("semi1 device: explicit semi window (2 cards, ctx semi) and a 3-card unattended run (ctx auto) never overlap", async () => {
    const S = await instance({ ...pilot, MOA_CLAUDE_AUTORUN_CARDS_PER_RUN: "3", MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY: "24" }, () => "200"); instances.push(S);
    const d = await S.connect(); await take(d.q, m => m.type === "helloRequired"); hello(d.s, ["autorun1", "semi1"]); await take(d.q, m => m.type === "helloAccepted");
    send(d.s, { type: "autorunConsent", epoch: "e5", provider: "claude", enabled: true }); await take(d.q, m => m.type === "autorunStatus");
    assert.equal((await S.tool("claimLearningJob")).structuredContent.code, "SEMI_WINDOW_CLOSED"); await none(d.q, m => m.type === "rpc", 200);
    const W = randomUUID(); send(d.s, { type: "semiWindowOpen", provider: "claude", epoch: "e5", windowId: W, limit: 2 });
    assert.equal((await take(d.q, m => m.type === "semiStatus")).code, "SEMI_WINDOW_OPEN");
    send(d.s, { type: "learningPending", provider: "claude", epoch: "e5", pending: 5 });
    assert.equal((await take(d.q, m => m.type === "autorunStatus")).code, "AUTORUN_SEMI_WINDOW_OPEN"); assert.equal(S.outbound.length, 0);
    const png = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jhB8AAAAASUVORK5CYII=";
    const media = { kind: "photo", consent: true, originalSha256: createHash("sha256").update(Buffer.from(png, "base64")).digest("hex"), images: [{ mimeType: "image/png", data: png }] };
    const cycle = async (claimArgs, expectCtx) => {
      const job = { id: randomUUID(), revision: "a".repeat(64), lease: randomUUID() };
      const c = S.tool("claimLearningJob", claimArgs); const r = await take(d.q, m => m.type === "rpc");
      assert.deepEqual(r.args, {}); assert.deepEqual(r.ctx, expectCtx(r));
      d.s.send(JSON.stringify({ type: "reply", id: r.id, provider: "claude", result: { status: "leased", ...job, media } }));
      assert.equal((await c).structuredContent.status, "leased");
      const k = S.tool("commitLearningCard", job); const kr = await take(d.q, m => m.type === "rpc");
      assert.equal(kr.method, "commitLearningCard"); assert.deepEqual(kr.ctx, expectCtx(kr));
      d.s.send(JSON.stringify({ type: "reply", id: kr.id, provider: "claude", result: { status: "committed", id: job.id, revision: job.revision, localWriteVerified: true, resultHash: "c".repeat(64) } }));
      assert.equal((await k).structuredContent.status, "committed");
    };
    for (let i = 0; i < 2; i++) await cycle({}, () => ({ mode: "semi", windowId: W }));
    const closed = await take(d.q, m => m.type === "semiStatus" && m.code === "SEMI_WINDOW_CLOSED"); assert.deepEqual([closed.reason, closed.committed], ["batch_done", 2]);
    assert.equal((await S.tool("claimLearningJob")).structuredContent.code, "SEMI_WINDOW_CLOSED");
    send(d.s, { type: "learningPending", provider: "claude", epoch: "e5", pending: 3 });
    assert.equal((await take(d.q, m => m.type === "autorunStatus" && m.code === "AUTORUN_FIRED")).code, "AUTORUN_FIRED");
    const t = JSON.parse(JSON.parse(S.outbound[0].body).text); assert.equal(t.cardsPerRun, 3);
    assert.equal((await S.tool("beginAutorunRun", { runId: t.runId })).structuredContent.cardsPerRun, 3);
    assert.equal((await S.tool("claimLearningJob")).structuredContent.code, "AUTORUN_RUNID_REQUIRED");
    for (let i = 0; i < 3; i++) await cycle({ runId: t.runId }, () => ({ mode: "auto", runId: t.runId }));
    assert.equal((await S.tool("claimLearningJob", { runId: t.runId })).structuredContent.code, "AUTORUN_RUN_CARD_LIMIT");
    const st = (await S.tool("getAutorunStatus")).structuredContent;
    assert.deepEqual([st.autorun.run.cardsLeased, st.autorun.run.cardsCommitted, st.semiWindow.committed, S.outbound.length], [3, 3, 2, 1]);
    assert.equal((await S.tool("endAutorunRun", { runId: t.runId, outcome: "batch_done" })).structuredContent.status, "ok");
  });
  await step("probe mode: requestAutorunProbe fires a read-only probe payload; device signals do not fire", async () => {
    const Q = await instance({ ...pilot, MOA_CLAUDE_AUTORUN_MODE: "probe" }, () => "200"); instances.push(Q);
    const r = (await Q.tool("requestAutorunProbe")).structuredContent; assert.equal(r.code, "AUTORUN_FIRED");
    const t = JSON.parse(JSON.parse(Q.outbound[0].body).text); assert.deepEqual([t.runKind, t.cardsPerRun], ["probe", 0]);
    assert.equal((await Q.tool("beginAutorunRun", { runId: t.runId })).structuredContent.phase, "confirmed");
    assert.equal((await Q.tool("claimLearningJob", { runId: t.runId })).structuredContent.code, "DEVICE_NOT_READY");
    assert.equal((await Q.tool("endAutorunRun", { runId: t.runId, outcome: "probe_done" })).structuredContent.status, "ok");
    assert.equal((await Q.tool("getAutorunStatus")).structuredContent.autorun.run.outcome, "probe_done");
  });
} finally {
  for (const x of instances) await x.mf.dispose().catch(() => {});
  console.log(JSON.stringify({ passed: results.filter(r => r.pass).length, total: results.length, results }, null, 1));
  if (results.some(r => !r.pass)) process.exitCode = 1;
}
