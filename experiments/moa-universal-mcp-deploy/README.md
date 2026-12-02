# MOA R3 independent HTTPS deployment gate — 2026-12-01
Deploy only this directory, on a user-owned Cloudflare Workers Free account. Do not change main, R795, R791/R796 or existing Sites. No family data or credentials in GitHub.
Cloudflare dashboard Workers & Pages > Create > Import a repository. Select this repository and branch, root directory experiments/moa-universal-mcp-deploy, Worker name moa-universal-mcp-auth, deployment command npx wrangler deploy. Set MOA_CLAUDE_KEY as a runtime Secret (32 random bytes, base64url/hex, at least 43 characters), not a build variable. Never paste keys in chat or GitHub. GPT key optional and separate. Free account approval is required; no paid resources.
GET /health reports running, deviceConnected:false and modelExecutionVerified:false. POST /mcp requires x-api-key. No OAuth, no personal media, no write or inference tools. Claude custom connector: No sign in, x-api-key header, Streamable HTTP. Use actual workers.dev URL plus /mcp. Call getConnectionCapabilities. Check authenticated:true, providerCredential:claude and requestId. This is transport only, not production app integration or automation. R3 pure engine selection remains separate.
Local original R3 36/36 and standalone Worker 17/17 passed; Git blob 321dae7b83d652d5c5bd49c43c5e78ec1fddbdfb. Remote deployment and Claude/ChatGPT real account calls not yet performed. No cloud account credentials or deployment tool available in current chat.


## 2026-12-02 — relay 0.4.2 deployment
Existing Worker name and /mcp endpoint retained. `wrangler.toml` now selects the runtime-tested relay worker, retains existing dashboard secrets and enables the SQLite Durable Object relay. No provider secrets or raw device credential in Git. A newly generated high-entropy device key is verified by its SHA-256 digest (an existing explicitly configured device Secret takes precedence). `GET /health` must return serverVersion 0.4.2 and relayConfigured true before starting the signed R797 lab. Existing R3 source `worker.mjs` remains untouched. Device connection and real model output still require physical testing; do not publish the app update channel prematurely.


## 2026-12-02 — R791 contract relay 0.4.4
R803 physical Claude image claim succeeded; card rejected at schema validation. The relay now publishes a compatible generation schema in tools/list, getLearningCardSchema and each leased claim, and field-path diagnostics on rejection. Existing validator, app R803 and credentials unchanged. CI 46808023705 18/18; public health must report 0.4.4 before claiming live deployment. No actual device save yet.


## 2026-12-02 — Claude unattended autorun candidate 0.4.7 (source only, NOT deployed)
Branch `claude/moa-claude-autorun-20261202`. New `relay-autorun.mjs`: on device `learningPending` (provider claude, after a fresh hello) the Durable Object fires the user's Claude Code scheduled task through the official `/fire` API, with reservation-based dedup, 2-min gap, KST daily cap, Retry-After/backoff, and an in-flight window cleared by an empty claim. Opt-in via `MOA_CLAUDE_AUTORUN_ENABLED=true`, `MOA_CLAUDE_ROUTINE_ID`, Secret `MOA_CLAUDE_ROUTINE_TOKEN`; without them nothing calls the network. Learning contract 0.4.6 files unchanged. Tests 7/7. See `experiments/moa-claude-autorun/README.md`.
