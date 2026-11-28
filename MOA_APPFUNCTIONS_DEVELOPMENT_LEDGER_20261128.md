# MOA AppFunctions 영구 개발 원장 — 2026-11-28
## Golden protection
R791 user-approved Golden remains immutable: source 7753076254149895caea3eeef18f21ac70e802ea, original APK commit 7ad417bd0ca40a6e32d0d3e16ff5a6a7cb9da2ba, APK SHA256 d0c13a6e5fe73e9a0e520858a99430981c71494f8e238beb907a53af38d1815a. R794 recovery SHA256 d6c3f57d6080e5d93b161e2a1a95f1b99334ad14303d56b31db30a13801259dd is exact R791 payload except version manifest; it only updates over codes <794. Correction to earlier chat: R794 CANNOT roll back R795+ via normal install. Build exact R791 higher-code recovery before any higher-code MOA candidate. Never change Golden branches or publish recovery automatically.
## Verified success ledger
| Evidence | Result |
|---|---|
| Android SDK37 / ChatGPT 1.2026.314 / MOA-R791 read-only probe | Physical PASS; all three AppFunctions permissions false for both caller and ChatGPT, visible registry count 0; ACTION_SEND text/image/JSON handlers present |
| Native provider v1.0 (c4ed38bce0041efc4a492f58da7a91522ba754d9c38aff5b18e251b534809a8f) | Physical PASS: own registry both functions, three actual system calls return matches, PERSISTED_RECEIPT=true WRITES=1, SYSTEM_ROUNDTRIP_PASS |
| AndroidX Link Lab APK (441da5596de16ed609933c1ee8b7bb5de88b4e4ebf48376fe4762001b6f28eec) | External physical PASS: shell uid=2000; registry lists claimDemo, demoStatus, submitDemo; demoStatus queued; claimDemo returns synthetic-apple-001 + UUID lease + apple scene; next demoStatus leased; submitDemo returns READY_SYNTHETIC_ONLY |
| External duplicate receipt/restart | PENDING for AndroidX lab (own-package native duplicate PASS is a separate result) |
| ChatGPT ordinary chat model execution/result/usage | NOT TESTED; not demonstrated by ADB synthetic fixture |
## Failures and fixes
- Pairing succeeded but user remained in local shell uid=10539. Fix: use wireless-debugging main screen connection port (not pairing port), adb connect then adb shell; uid=2000 confirmed. No IP/pair codes/device GUID/lease secrets stored.
- Existing ADB client session command quota blocked claim. User reconnected and continued from existing queue; no need to repeat registry or reinstall. Free official tools available. Do not circumvent provider quotas.
- First submit was truncated/unclosed quote; clear shell input/session, check demoStatus, use one complete JSON command, then submit. User's exact READY_SYNTHETIC_ONLY is evidence of successful durable write branch, not actual model generation.
- Termux V3 package host tests pass, physical Termux not tested; Library upload failed due to storage limit. User completed relevant stage with existing mobile ADB client, no PC. Preserve available GitHub artifacts.
## Permanent next-build gates
Use append-only dated ledger entries with source/commit, artifact SHA, test scope (host/CI/physical), expected and actual, failure/remediation, unresolved gates. Do not promote test successes to broader claims. R791 canonical registered media uses MoaStudyCurated783 + normalize783, card validator complete779, IndexedDB moa.study.cards.v771/cards. Reuse these, keep original worker, never overwrite complete cards; partial merge needs explicit safe rules. No real family data in public GitHub, no private chat automation, session extraction, permission bypass, or quota circumvention. User's goal remains unattended ordinary ChatGPT maximum-thinking project learning without agentic allowance; provider must actually authorize execution, result and usage. Synthetic transport can be improved in an isolated build, never claim completion or expose real data to shell/unknown callers. All production release/UI/rollback gates remain mandatory. New chats read this ledger plus MOA_CHAT_APP_DIRECT_LINK_DEVELOPMENT_GATE_20261128.md and R791 lock before changes.

## Full-card experiment v1 — 2026-11-28, next build completed
- Isolated source branch feature/moa-chat-appfunctions-probe-20261128, commit d22f1adeabc4030e4ccbaa377a505525f2061e4c, workflow .github/workflows/moa-appfunctions-schema.yml. CI 46148093698 completed SUCCESS; artifact 15264078443, ZIP SHA256 60defc72f4d04fd571d85ef3b892d93032cb5dca1af3564a33dfca4c6d3263e4. Standalone app probe.moa.schema versionCode1, display MOA 7과목 왕복 실험, SDK37, size 21101 bytes, APK SHA256 70e7906d4398b5ab76e3d1812859148860d1446b9dd72dc0779d73f0a5cae567, independent lab v3 signer SHA256 1d47eeca98fdb3ce143121b4c3053b2c3f7c726d7216b4bef7ef64cfd96d6487. CI apksigner/zipalign and local apksigner/ZIP integrity/hash PASS. Not a production R795 release.
- Actual R791 original asset SHA256 458e87b79595a9e4023d064d8b4eef3aeaa92c7cb44d3e8285b2a13e60135a4b. Verified SUBJECTS, safeText, validLesson, subjectOK, subjectCards, subjectEn773, discovery773, complete779 definitions all exact matches against original signed R791 APK; packaged validator bytes match verified extracted source. CI 6 schema fixture assertions PASS. Semantic quality not tested.
- New provider methods claimSchemaDemo, submitSchemaDemo, schemaStatus accept full synthetic R791 card JSON, reject incomplete cards in offline network-blocked WebView using exact JS validator, store only valid card, block conflicting overwrite, duplicate receipt, verify write count. Scope explicitly restricted to same-package caller in this lab, no Internet permission or real user data. This extends earlier native physical provider and external AndroidX string-result successes; full-card physical runtime is PENDING. No external full-card invocation or AI execution claim.
- Mobile test: install MOA 7과목 왕복 실험; tap 7과목 전체 카드 왕복 시험, copy result. Expected FULL_SCHEMA_ROUNDTRIP_PASS and EXACT_STORED_CARD=true WRITES=1. Close/reopen and verify PREVIOUS_STATE=ready WRITES=1 CARD_STORED=true. No PC/ADB needed for this same-package experiment. If fails, record actual error and repair, do not repeat already passed two-function native lab.
- Host adapter: exact R791 normalize783 extracted from verified original asset; use opaque hashed registered key, snapshot/revision recheck, consent gating, protect any existing partial/complete card, store then ACK, exact receipt recovery. Existing R793 queue 4 tests + new adapter 6 tests PASS, Node 22 SQLite mock destination only. Source/evidence ZIP MOA_APPFUNCTIONS_SCHEMA_EXPERIMENT_EVIDENCE.zip SHA256 abeef9d3c2c897aa429469c7e8711c73225409a27317668dcdff09809b3cf9c8. Library saved ZIP libfile_2b0b7de28df88191ae670d2cece70b24 and APK libfile_fdf5a3377ed081918d726e7b121a82b8 at /에어팟안드로이드/. Source, build evidence, host adapter and instructions archived. No actual IndexedDB or media bytes read/written; Chromium file navigation returned ERR_BLOCKED_BY_ADMINISTRATOR; recorded as blocked, not pass. Actual production integration requires verified caller, durable transaction/invalidation across actual storage and media-byte revision, safe partial-card merge, consent and full release gate.
- R791/R794 runtime SHA256 independently rechecked unchanged; no production channel update, no rollback required for separate package. Goal unchanged. ChatGPT provider execution/return, max thinking, usage and physical lock-screen AI generation remain unverified. Do not publish placebo. For any actual version >=795 create exact R791 higher-version recovery first.

## Full-card experiment v1 physical failure and v2 source repair — 2026-11-28 KST
- User exact physical report: `CALL_FAIL claimSchemaDemo SELF_TEST_ONLY (code 1001)`, `CHATGPT_EXECUTION_NOT_TESTED`. Mark v1 full-schema device gate FAIL at first CLAIM, before schema validation/storage. Earlier native provider and external AndroidX synthetic results remain PASS in their original scope.
- Exact v1 workflow source d22f1adeabc4030e4ccbaa377a505525f2061e4c rejects whenever callback caller string differs from getPackageName(). Earlier physically PASS native provider d6985298797d7fe0e3e36795ae0092a034966f30 did not use that equality guard. Actual callback identity unknown (do not infer system package or null).
- v2 source-only repair on feature/moa-chat-appfunctions-probe-20261128, final commit e5ccce73502d0f8d9cab060b2b24a2e332081dc4, workflow .github/workflows/moa-appfunctions-schema.yml. Independent package probe.moa.schema2, version 2, separate from v1 because prior CI generated an ephemeral lab signer. No uninstall or app-data clear. Same synthetic R791 validator and card fixture retained. Android platform AppFunctions permissions/service binding unchanged. Local UI arms random in-memory session capability with monotonic expiry, private to the test app process, checked before any operation and again before asynchronous commit; finish/destroy revokes. Adds deliberately wrong capability rejection before claim and OBSERVED_CALLER diagnostic without printing capability/lease. No production authorization claims; no real media, network or ChatGPT execution.
- Build verification NOT ESTABLISHED in this session: commit status API returned no statuses, workflow run lookup returned empty (connector filters to PR runs), no Android SDK or device attached locally. Do not offer unverified APK or instruct install until CI SUCCESS + artifact signer/integrity and exact code confirmed. Build artifact name moa-appfunctions-schema-lab-v2. Expected physical log EXPECTED_REJECTION SELF_TEST_ONLY, OBSERVED_CALLER, EXACT_STORED_CARD=true WRITES=1, FULL_SCHEMA_ROUNDTRIP_PASS, CHATGPT_EXECUTION_NOT_TESTED; on reopen check PREVIOUS_STATE without starting another run. Do not repeat v1.
- R791/R794 branches and production update channel not touched. Prior hash records retained, not independently rehashed in this session. Pending: v2 build/device verification, actual registered media/IndexedDB, provider-authorized ChatGPT ordinary chat execution/result and usage. No production publish.

## Full-card experiment v2 — actual signed artifact recovered and verified
- Exact source e5ccce73502d0f8d9cab060b2b24a2e332081dc4. GitHub Actions run 46149055170 completed SUCCESS, artifact 15264882774, ZIP 29714 bytes SHA256 41d885e603759b179fc81137b0a2c3442b9abfe9a873eb164b5fe20ff215db5e matched downloaded bytes. This supersedes the prior unavailable-build note.
- APK MOA_APPFUNCTIONS_SCHEMA_LAB_V2.apk, package probe.moa.schema2, versionCode 2 versionName 2.0 SDK37, 25197 bytes, SHA256 9e576ffba8dae015ca928a547c4f684ae45378cd1338cce01cd7a8e4bf4362df. CI apksigner verifies v3 (v2 false; Android 17 isolated lab), signer SHA256 22a9546fdd6c8c445bd89337ef073c220a6054be271c8f71358ee47ba129e9d5, CI zipalign success. Locally ZIP/APK CRC, SHA256SUMS, DEX header size/SHA1/Adler32, packaged fixture and validator exact artifact source bytes PASS; CI six fixture assertions PASS. No independent local apksigner binary. 
- Library exact v2 ZIP libfile_d93167c50ca08191870a1a7d8115463b and APK libfile_0c3174d30bb48191a811e92e09740a9f saved. Install v2 separately, press 7과목 전체 카드 왕복 시험 once, copy full output. Expected initial EXPECTED_REJECTION SELF_TEST_ONLY (intentional negative test), OBSERVED_CALLER, EXACT_STORED_CARD=true WRITES=1, FULL_SCHEMA_ROUNDTRIP_PASS. Reopen without pressing run again and check PREVIOUS_STATE=ready WRITES=1 CARD_STORED=true. No PC/ADB required. Physical v2 PENDING, actual AI execution NOT TESTED; no changes to production, R791/R794, or AirPods. Do not repeat v1.

## Full-card v2 physical PASS — 2026-11-28
User actual log:
```
EXPECTED_REJECTION SELF_TEST_ONLY
claimSchemaDemo RESULT_PASS
OBSERVED_CALLER=
claimSchemaDemo RESULT_PASS
EXPECTED_REJECTION R791_SCHEMA_REJECTED
submitSchemaDemo RESULT_PASS
submitSchemaDemo RESULT_PASS
EXPECTED_REJECTION COMPLETED_RESULT_DIFFERS
schemaStatus RESULT_PASS
EXACT_STORED_CARD=true WRITES=1
FULL_SCHEMA_ROUNDTRIP_PASS
CHATGPT_EXECUTION_NOT_TESTED
```
Confirms full synthetic R791 card OS roundtrip, invalid capability and incomplete card rejection, duplicate claim/result handling, conflicting overwrite rejection and exact one write on S26. Caller observed empty string; never use it as production identity. Freeze v2 source e5ccce73502d0f8d9cab060b2b24a2e332081dc4 / APK 9e576ffba8dae015ca928a547c4f684ae45378cd1338cce01cd7a8e4bf4362df. Do not repeat successful test. Reopen persistence not yet reported. Actual production IndexedDB/media, actual external full-schema caller and ChatGPT authorization/execution/usage still unverified. Next: actual storage contract on isolated WebView, user-selected media only, no synthetic cards in production. No R791 changes.

## Next distinct gate — real IndexedDB isolated storage lab v3
Original R791 signed APK recovered from artifact 15260628754; locally verified SHA256 d0c13a6e5fe73e9a0e520858a99430981c71494f8e238beb907a53af38d1815a. Actual diary DB familyjourney-diary-v1 version2 stores entries/meta/curated (day keyPath); actual card DB moa.study.cards.v771 version1 cards out-of-line day|id key. R791 native save uses put and background membership recheck; not safe to replace blindly. v3 standalone probe.moa.storage3 uses exact normalize783 extracted from pinned original APK in CI, same validator and fixture as v2, actual Android WebView IndexedDB under independent offline HTTPS origin; native user-selected photo via ACTION_OPEN_DOCUMENT, streamed SHA256 locally (max 50 MiB), no upload/copy or media permission, no production app data access. Synthetic isolated registration and card only. Tests curated-only, incomplete/removed/stale/hash change rejection, partial and complete preservation, concurrent insert-only one write, exact readback and DB close/reopen. Does not repeat AppFunctions v2. Actual photo is NOT automatically mapped to user's real MOA registrations in this lab. Cross-database atomicity against independent production writers still unresolved; production adapter must coordinate scope+revision+consent and existing R791 worker before commit. Source fc3467deeeb3e1efe5558e8b7db50074b9e219ba, CI 46149940464 pending at this note. No actual ChatGPT invocation, no release and no higher-code production APK. R791/R794 untouched.

## v3 — isolated real IndexedDB build verified (2026-11-28)
- Source fc3467deeeb3e1efe5558e8b7db50074b9e219ba; GitHub Actions 46149940464 SUCCESS, artifact 15265725266. APK 21211 bytes, SHA256 `272182e47d1a9193cc7cc04703ab6b29c9bbbc2bdf2e439dfd9e86852a2e7fc3`; ZIP SHA256 `b7ea1262c391c37afbe6b23c1ee4505def9f14b4646e2c5cdaa4373150ae6d68` exact CI digest. APK v3 signature verified, SDK37, package probe.moa.storage3, version 3.0, signer SHA256 `77294b24650f0ff18f5808f9b5d8279ced502eb11e724beb6e10f48f53d5d660`; local APK ZIP CRC, DEX checksum/signature and packaged asset exact equality PASS. Local R791 normalize783 source exact match; v2 validator exact bytes; CI schema fixture 6 assertions PASS. Device IndexedDB transaction execution and activity relaunch PENDING, not presumed PASS.
- Library APK libfile_5773afd2884c81919383dbeea22510aa; evidence ZIP libfile_61c8b0190e608191860626f8814654f7. Install isolated MOA 저장소 검증 v3, tap 사진 1장 선택 후 저장소 검증, select any local image, then 결과 복사. Expected REAL_INDEXEDDB_LAB_PASS; reopen app for REOPEN_CARD_EXACT=true. Photo bytes read only, hash local, synthetic registration/card in isolated DB. No actual MOA production database access, no real ChatGPT execution, no actual AI generation or quota claim. R791/R794 and published manifest untouched.

## v3 actual S26 physical PASS — 2026-11-28
User supplied exact output:
```
MEDIA_BYTES_HASHED_LOCALLY=true
PRODUCTION_DATA_ACCESSED=false
CURATED_ONLY=PASS
INCOMPLETE_REJECTED=PASS
REMOVED_REJECTED=PASS
REVISION_REJECTED=PASS
MEDIA_HASH_CHANGE_REJECTED=PASS
PARTIAL_PROTECTED=PASS
PARTIAL_UNCHANGED=PASS
ATOMIC_SINGLE_INSERT=PASS
COMPLETE_PROTECTED=PASS
EXACT_INDEXEDDB_CARD=PASS
DB_REOPEN_PERSISTENCE=PASS
REAL_INDEXEDDB_LAB_PASS
CHATGPT_EXECUTION_NOT_TESTED
```
Freeze v3 fc3467deeeb3e1efe5558e8b7db50074b9e219ba / APK 272182e47d1a9193cc7cc04703ab6b29c9bbbc2bdf2e439dfd9e86852a2e7fc3. Physical isolated WebView IndexedDB transaction, exact card readback, DB close/reopen, concurrent dedup, selected real file byte hash and synthetic scope gates PASS. Activity/process restart not separately reported. Changed-hash comparison used a test value, not replacement of actual photo file. Production MOA registration/DB not accessed; actual ChatGPT execution not tested. Do not repeat v2/v3 or promote fixture to real AI success. Next real integration requires original signer, in-app read-only scope/storage audit first, rollback with version above candidate, and no synthetic writes to production.
