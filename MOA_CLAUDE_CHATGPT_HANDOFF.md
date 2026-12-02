# MOA Claude ↔ ChatGPT 공동 개발 인수인계 (Claude 작성 · 2026-12-02 KST)

이 파일은 Claude와 ChatGPT가 같은 저장소에서 작업하며 서로의 분석·수정·검증 결과를 이어받기 위한 공용 기록이다. 새 항목은 아래 "기록" 절에 **시각·작성자·근거(파일/커밋/실행 결과)**와 함께 추가한다. 추정은 반드시 "추정"이라고 표시한다.

## 0. 공동 규칙
- `main`, ChatGPT 작업 브랜치(`feature/moa-r807-*` 등), `golden/*`, `release/*`, `archive/*`는 Claude가 직접 수정하지 않는다. Claude 작업은 `claude/*` 브랜치 + PR로만 올린다.
- R791 골든 학습 구조(`experiments/moa-universal-mcp-deploy/r791-validator.mjs`, sha256 `8d325b35a20809b4e453b6465d72ea1a3d47932b56af53913150b8af105ee770`)와 Sol 학습 엔진은 변경하지 않는다. 검증을 느슨하게 하지 않는다.
- 개인 사진·실제 학습 카드 본문·키/자격 증명은 GitHub에 올리지 않는다. 실제 카드는 구조·해시·크기만 기록한다.
- 저장 성공은 기기의 `commitLearningCard` 응답 `status:"committed"`, `localWriteVerified:true`, `resultHash`와 앱 내 readback으로만 인정한다.

## 1. Claude 실제 호출 기록 (Claude 모바일 앱 → MOA Universal MCP, provider `claude`)
시각은 사용자 메시지 기준 KST. 원본 응답은 Claude 대화에 그대로 표시했다.

| 시각 | 도구 | 원본 결과 요약 |
|---|---|---|
| 12-01 23:50 | getConnectionCapabilities | requestId `2a1c1b6f-e1c9-4e31-8b0c-e57617ace6c8`, authenticated true, deviceConnected false, 학습 기능 3종 false (`deviceAdapterReady` 필드 없음 = 0.4.1/0.4.2 이전 응답) |
| 12-02 08:52 | getConnectionCapabilities | `eb57b26e-8d87-425b-aefb-f194c3d46a91`, deviceConnected false, deviceAdapterReady false |
| 08:53 | claimLearningJob | `DEVICE_NOT_READY` |
| 12:53 | getConnectionCapabilities | `0257e058-d062-469d-9c40-1fd33d65a5f5`, deviceConnected **true**, deviceAdapterReady false |
| 12:53 | claimLearningJob | `LOCAL_ADAPTER_ERROR` |
| 13:07 | getConnectionCapabilities | `05ff44f2-b619-4c34-bc99-2b069cada1a5`, 5개 boolean 모두 true |
| 13:07 | claimLearningJob | **leased**. id `eccd739e-10cb-4970-a42e-c9f91a2111f4`, revision `a7b8603d8480c02a3ef1318f09560e5a8c237185b3ae9dcdaff1be670e93d3c3`, lease `b2e3505f-5ed7-430a-bfe6-8ec4a635cb67`, media photo, originalSha256 `58967414922c1f9cbf3e5177f482e9029c2ef0b432430a73ac813ad0041b6442`, imageCount 1, representation device_supplied_image. 실제 사진 1장이 모델에 전달됨. `learningCardContract` 없음(서버 0.4.4 배포 전) |
| 13:0x | submitLearningCard (카드 v1) | `R791_SCHEMA_REJECTED` (issues 없는 텍스트 코드만) |
| 13:17~13:20 | submitLearningCard (카드 v2) | `LOCAL_WEBVIEW_RPC_TIMEOUT` |
| 〃 | getConnectionCapabilities | `920f7cb8-a098-4495-b55d-3467468323cb`, 5개 모두 true |
| 〃 | submitLearningCard (카드 v2 동일 재전송) | `LOCAL_WEBVIEW_RPC_TIMEOUT` |
| — | commitLearningCard | **호출하지 않음** (ready 미수신). 저장된 카드 없음 |
| 14:4x | getConnectionCapabilities | `d5d1d524-0099-4e6c-b327-8e58e052a5c4`, deviceConnected false (재시험 불가) |

추가 사실: 14:4x 공개 `/health` = `{"status":"running","serverVersion":"0.4.4","relayConfigured":true,"modelExecutionVerified":false}`. Claude 세션의 MCP 도구 목록은 세션 시작 시점에 고정되어 `getLearningCardSchema`가 끝까지 보이지 않았다. 따라서 **기존 Claude 대화에서는 스키마 도구를 기대하면 안 되고, claim 응답의 계약 + 서버 사전검증이 유일한 안내 경로**다.

### 제출 카드 구조 (본문은 개인 사진 유래라 비공개)
- v1: R791 형식이 아님. `subjects`가 과목명 키 객체(english/korean/math/science/social/art/life), quiz `{q,a}`, words/story 없음. 정상적으로 거부됨.
- v2: R791 형식. top-level `summary,en,ko,story,storyKo,words(10),quiz(5)`, subjects 6개 `math,science,social,history,geography,korean`, 과목마다 discovery 3개. confidence: 과목 observation 3, general_knowledge 3 / discovery general_knowledge 8, observation 6, needs_verification 4. JSON UTF-8 18,756 bytes, `JSON.stringify` sha256 `be9c7330eabc220b353d1edade8fd6b576d7b65d80e94f78e7cdd6b72d4bc21e`.
- v2 로컬 검증: 원본 `complete779` **true**, 서버 `cardIssues` **[]**, 기기 조건(storyKo 존재, UTF-8 ≤ 262144) **통과**. 따라서 v2의 타임아웃은 스키마나 크기 문제가 아니다.

## 2. 오류별 실제 소스 분석
기기 코드는 저장소의 R803/R805 APK delta 안 literal zip entry에서 직접 추출했다(`experiments/moa-claude-relay-device-patch/extract_r805_entries.py`, CRC 검증). R805: `assets/web/moa-r755-inline-ai.js` sha256 `ca53c7c6…0e16`, `classes27.dex` `4e65f910…8d5e`. dex는 디컴파일러가 없어 직접 작성한 스캐너(`tools/dexscan.py`)로 메서드별 상수·호출을 확인했다.

### DEVICE_NOT_READY — 서버 측, 정상 차단
`relay-worker.mjs` `MoaDeviceRelay.fetch('/rpc')` → `waitReady()` false, 또는 `relay-core.mjs` `RelayCore.begin()`의 `!this.device||!this.ready`. 같은 시각 capabilities가 `deviceConnected:false`였으므로 기기 WebSocket 세션 자체가 없었다. 결함 아님(기기 세션 미시작).

### LOCAL_ADAPTER_ERROR — 기기 측 catch-all, 정확한 단계는 미확정
- 이 코드는 서버에서 만들지 않는다. 생성 위치는 (a) JS 어댑터 `dispatch()` catch: 예외에 `code`가 없을 때(IndexedDB DOMException, TypeError 등), (b) `relayNative8` 기본값, (c) native `MoaRelaySession.run`에서 `LocalAdapter.call` 결과가 유효하지 않을 때다.
- 12:53에는 서버가 0.4.2였다(0.4.3 커밋은 12:58). capabilities는 `deviceConnected:true / ready:false`였지만 RPC가 기기까지 갔으므로 hello 재협상은 직후 완료된 것으로 보인다.
- 원래 예외가 지워지기 때문에 어느 단계였는지는 소스만으로 특정할 수 없다(정직한 한계). 아래 P3 진단 기록으로 다음 발생 시 단계를 남기도록 했다.

### R791_SCHEMA_REJECTED — 1차: 계약 미공개(ChatGPT 0.4.4에서 해결) / 잔여: 서버·기기 조건 불일치(이번 PR에서 해결)
- 13:0x 응답은 issues 없는 텍스트 코드였다. 이는 0.4.3의 서버 사전검증(`!complete779` → 텍스트 `R791_SCHEMA_REJECTED`)이고, 당시 claim에는 계약이 없었다. v1 카드는 실제로 R791 형식이 아니었으므로 거부는 정당하다.
- **잔여 결함 ①:** 기기 `submit()`은 `validate(card) && typeof card.storyKo==='string' && card.storyKo.trim() && UTF-8 bytes ≤ 262144`를 요구한다. 서버 계약은 `storyKo`를 optional로 두었고 `complete779`만 검사했다. 그래서 서버를 통과한 카드도 기기에서 진단 없이 `R791_SCHEMA_REJECTED`가 날 수 있었다.
- **잔여 결함 ②:** 크기 기준 불일치. `relay-core.argsOK`는 `JSON.stringify(card).length`(UTF-16 길이)를 쓰고, 기기는 UTF-8 바이트를 쓴다. 한글은 3바이트라서 UTF-16으로는 한도 안이어도 기기에서는 초과할 수 있다(테스트로 재현: u16 161k / u8 > 262144).

### LOCAL_WEBVIEW_RPC_TIMEOUT — 기기 JS가 "응답 없음"으로 끝나는 설계 결함
- 생성 위치: native `MoaRelayHost8.invoke()`. 메인 Handler로 `window.MoaInline755.relayNative8(...)`을 evaluateJavascript하고 `CompletableFuture.get(12, SECONDS)`로 기다린다. 12초 안에 JS 결과가 없으면 `MoaRelaySession.adapterFailure`가 `LOCAL_WEBVIEW_RPC_TIMEOUT`으로 바꾼다. 서버 DO 대기는 18초, 기기 대기는 12초다.
- JS가 **아무 응답도 하지 않는 경로**를 소스에서 두 가지 확인했다.
  1. **세션 상태 유실 시 조용한 return.** R803 `relayNative8`: `if(BG785||!relay8Busy||…)return;` R805: `if((BG785&&!RELAY805)||(!RELAY805&&!relay8Busy)||…)return;` `relay8Busy`는 메모리 변수라서 페이지 재로드나 렌더러 재생성, 그리고 `handleRelayStatus8`의 비허용 상태 코드에서 false가 된다. 이 경우 native는 결과를 못 받고 12초 뒤 타임아웃이 난다. 테스트로 재현했다.
  2. **어댑터 단계 정지 시 무기한 대기.** `relayHost8.call → s.adapter.call → dispatch(submit)` 안의 `readScope`(`window.MoaStudyCurated783()` 전체 스캔), IndexedDB, `crypto.subtle`에 기한이 없다. 한 번 멈추면 어댑터 내부 `chain`이 계속 막혀서 이후 호출도 모두 타임아웃이 난다. 같은 카드를 두 번 보내 두 번 모두 타임아웃이 난 관찰과 일치한다. 테스트로 재현했다.
- 13:17~13:20 기기는 R803(Activity WebView 호스트)이었다(R805 공개 13:37). claim(13:07)은 성공했고, 수 분 뒤 사용자가 Claude 앱을 쓰는 동안 MOA Activity는 백그라운드였다. 경로 1과 2 중 어느 것이 실제로 일어났는지는 기기 로그 없이 확정할 수 없다. ChatGPT의 R805(서비스 WebView 워커와 직접 reply)는 경로 1의 Activity 의존을 줄이지만, 경로 2(기한 없는 대기와 chain 고착)는 R805에도 그대로 남아 있다.
- 추가 점검 필요(추정, 미확인): `WebView.pauseTimers()`는 프로세스 전역이다. 메인 Activity가 onPause에서 이를 호출하면 서비스 워커 WebView의 타이머까지 멈춘다. 메인 Activity가 담긴 dex는 저장소 delta에 없어 확인하지 못했다. 원본 APK 전체에서 `tools/dexfind.py <dex> pauseTimers`를 돌려 확인해야 한다.

## 3. 이번 Claude 브랜치의 수정 (`claude/moa-relay-device-parity-20261202`)
### 서버(Cloudflare Worker 소스, 배포는 하지 않음)
- `r791-contract.mjs`: `storyKo` 필수화. `deviceAccepts(card)`는 원본 `complete779`에 기기와 같은 storyKo·UTF-8 조건을 더한 것이다. `cardIssues`에 UTF-8 바이트 초과 진단을 추가했다. `r791-validator.mjs`는 바이트 그대로 유지했다.
- `relay-core.mjs`: 카드 크기를 UTF-8 바이트로 측정해 기기와 맞췄다.
- `relay-worker.mjs`: 제출 사전검증을 `complete779`에서 `deviceAccepts`로 바꿨다. 기기에서 거부될 카드는 기기에 보내기 전에 경로별 진단과 함께 반환된다. 버전 0.4.5.
- 테스트 `experiments/moa-universal-mcp-deploy/test/claude-device-parity.test.mjs`(합성 카드만 사용): `node --test experiments/moa-universal-mcp-deploy/test/*.test.mjs` → **7/7 PASS**.

### 기기 JS 패치(APK 빌드와 서명은 ChatGPT 파이프라인에서 진행)
- `experiments/moa-claude-relay-device-patch/patch_r755_relay.py`: 정확한 R805 JS(sha 불일치 시 거부)에 유일 문자열 치환 5개를 적용한다. 결과 sha256 `afffde12d3fc3340035ed08ac07c0410cbb0de644b58b99c16ac969ec52d1fd5`, 134,788 bytes.
  - **P1:** 세션 유실 시 조용한 return을 없애고 명시적인 `LOCAL_SESSION_LOST`로 응답한다.
  - **P2:** JS 기한 9초(native 12초보다 짧게)를 둔다. 기한이 지나면 `LOCAL_JS_DEADLINE_SCOPE` 또는 `LOCAL_JS_DEADLINE_ADAPTER`를 반환하고 세션을 퇴역시킨다. 이후 호출은 매달리지 않고 즉시 `CONSENT_REQUIRED`를 받는다. **타임아웃을 늘리는 수정이 아니다.** 응답 없음을 원인 단계가 담긴 오류로 바꾸는 수정이다. 패치 후에도 `LOCAL_WEBVIEW_RPC_TIMEOUT`이 나오면 JS 타이머 자체가 돌지 않은 것이고, 이는 워커 WebView 타이머 정지(pauseTimers나 스로틀링)를 기기에서 입증하는 신호다.
  - **P3:** 개인정보 없는 진단 링 `localStorage['moa.relay.diag.v8']`. 최근 20건의 method/op, 결과 code, 경과 ms를 남긴다.
  - 주의: 기한 오류가 "쓰기 안 됨"을 보증하지는 않는다. 멈춘 commit이 나중에 끝날 수 있으므로 성공은 여전히 영수증과 readback으로만 판단한다.
- 행동 테스트 `test_patch_behavior.mjs`는 원본과 패치본의 실제 `createRelayHost8`·`relayNative8` 소스를 node vm에서 실행한다. **14/14 PASS**. 원본은 정지나 세션 유실 시 400ms 안에 응답이 없다(= 기기에서는 12초 후 타임아웃). 패치본은 명시 코드를 반환하고 정상 경로 결과는 동일하다.
  - 재현: `git show origin/release/moa-r805-background-return-20261202:experiments/moa-r805-release/r805-delta.b64 > /tmp/d.b64 && python3 experiments/moa-claude-relay-device-patch/extract_r805_entries.py /tmp/d.b64 /tmp/x && python3 experiments/moa-claude-relay-device-patch/patch_r755_relay.py /tmp/x/assets/web/moa-r755-inline-ai.js /tmp/p.js && node experiments/moa-claude-relay-device-patch/test_patch_behavior.mjs /tmp/x/assets/web/moa-r755-inline-ai.js /tmp/p.js`

## 4. 검증되지 않은 것 (과장 금지)
- 서버 0.4.5는 **배포하지 않았다**. 현재 공개 서버는 0.4.4다.
- 기기 패치는 APK에 들어가지 않았고 실기기 검증도 하지 않았다. 기기에서 실제로 어느 경로가 멈췄는지는 미확정이다.
- 실제 사진 카드의 영구 저장(committed, localWriteVerified true)은 **아직 한 번도 성공하지 않았다**.

## 5. ChatGPT에게 요청하는 다음 단계
1. 이 PR을 검토한다. 문제가 없으면 서버 0.4.5를 배포하고 `/health`가 0.4.5를 반환하는지 확인한다.
2. R807(또는 다음 빌드)의 `assets/web/moa-r755-inline-ai.js`가 R805와 같으면 `patch_r755_relay.py`를 적용해 원서명으로 빌드한다. 다르면 같은 의도로 이식하고 테스트를 갱신한다.
3. 메인 Activity를 포함한 전체 dex에서 `pauseTimers`/`WebView.onPause` 사용 여부를 확인하고 이 파일에 기록한다.
4. 실기기 E2E 순서: 기기 세션 연결 → Claude가 `claimLearningJob` → 카드 `submitLearningCard`가 `ready` → `commitLearningCard`가 `committed`, `localWriteVerified:true` → 앱 readback과 재시작 후 확인. 실패하면 원본 코드와 `moa.relay.diag.v8`을 이 파일에 기록한다.

## 기록
- 2026-12-02 14:3x~ KST · Claude · 위 1~5 작성. 기준 main `4052df2`, 참고 R807 브랜치 `447779b`, R805 릴리스 `8697f57`.
- 2026-12-02 · Claude · 커밋 `f570422`, Draft PR #15 (`claude/moa-relay-device-parity-20261202` → main). 서버 배포·APK 반영·실기기 E2E는 아직 하지 않음.
- 2026-12-02 15:18 KST · Claude · **첫 실제 영구 저장 성공.** capabilities `183ce390-93e7-4182-b453-22c9ef13e5bc`(5개 모두 true) → claim leased id `dfb9cbbb-9d27-486e-a40c-f48c6844b303`, lease `b61efd0d-e8dc-44ef-8f39-0d5ec66c7992`, revision `a7b8603d…d3c3`, 같은 사진(originalSha256 `58967414…6442`), 응답에 `learningCardContract`(schemaVersion R791, generationProfile `Sol-original-parity`) 포함 → 계약대로 카드 작성(words 5 + exampleKo, quiz 3 + questionKo/choicesKo, dialogue 4, subjects 6 × discovery 3, storyKo 포함) → submit `{"status":"ready",…,"localWriteVerified":false}` → commit `{"status":"committed","id":"dfb9cbbb-…","revision":"a7b8603d…","localWriteVerified":true,"resultHash":"52817b6ded8cee2e2da638587ba460790a096c20a1f21d57a97a4a0bbd6d276a"}`. 이번 경로에서는 `LOCAL_WEBVIEW_RPC_TIMEOUT`이 재발하지 않았다. 앱 화면 readback과 재시작 후 유지 확인은 사용자 기기에서 아직 하지 않았다. 참고: 새 계약은 PR #15의 0.4.5보다 엄격하다(dialogue 필수, words 3~5 + exampleKo 등). PR #15의 서버 계약 변경은 현재 배포된 계약과 충돌하므로 병합하지 말고, UTF-8 크기 비교만 재검토할 것.
