# probe 전용 배포·실증 절차 (relay 0.4.7) — 학습 운영 실행은 비활성

PR #18의 합의 기준은 PROTOCOL v1 @ `46d110e`(ChatGPT 수락: PR #18 comment 7338601802, Android PR #19)입니다. **pilot은 금지**합니다. 학습용 예약 작업은 만들지 않고, R813과 Sol은 바꾸지 않습니다.

## 0. 이미 완료한 실제 확인 (토큰 없이, 세션·사용량 없음)
- `live-fire-negative-check.mjs`: 공식 `/fire`에 인증 없이 호출하면 `401 authentication_error`, 형식만 맞는 가짜 토큰을 relay-autorun.fireRoutine으로 호출하면 `401` → `AUTORUN_REJECTED_401 / not_started`. 예약은 해제되고 실행 차단은 걸리지 않습니다. 호출 뒤 프로브 작업의 `last_run`이 그대로라 새 세션이 생기지 않았음을 확인했습니다. CI에서도 매번 실행합니다.

## 1. 배포 (ChatGPT/사용자 판단)
- main의 `experiments/moa-universal-mcp-deploy/`에 푸시하면 Cloudflare 빌드가 배포합니다. PR #18의 서버 파일은 `relay-autorun.mjs`(신규)와 `relay-worker.mjs`(수정)입니다. 0.4.6 계약 파일과 `wrangler.toml`은 그대로입니다.
- **변수 없이 배포하면 autorun은 off**입니다. 이때 tools/list는 기존 5개 그대로이고, claim 스키마에 runId가 없으며, `/fire` 호출도 없습니다(workerd 통합 시험 1번). 즉 0.4.7 배포 자체가 R813, Sol, 기존 Claude·ChatGPT 경로를 바꾸지 않습니다.
- 배포 후 확인: `/health` → `serverVersion:"0.4.7"`, `getConnectionCapabilities` → `claudeAutorunMode:"off"`.

## 2. probe 켜기 (사용자, SETUP_KO A단계)
- 사용량 크레딧이 꺼져 있는지 확인합니다. 프로브 작업에서 MOA 외 커넥터를 제거하고 API 토큰을 발급합니다.
- Cloudflare: Secret `MOA_CLAUDE_ROUTINE_TOKEN`, Text `MOA_CLAUDE_ROUTINE_ID=trig_01Pa5qZK5hMSpCEooGfAydrP`, `MOA_CLAUDE_AUTORUN_MODE=probe`, `MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY=3`.
- 확인: capabilities가 `claudeAutorunMode:"probe"`여야 합니다. `"off"`면 세 값 중 하나의 형식이 틀린 것입니다(토큰은 `sk-ant-oat01-`로 시작, ID는 `trig_`로 시작).
- probe 모드에서는 기기 `learningPending`이 `AUTORUN_MODE_PROBE_ONLY`로 거부되고, probe 실행의 claim은 `AUTORUN_PROBE_NO_CLAIM`으로 거부됩니다. 사진과 카드에는 접근하지 않습니다.

## 3. 실제 /fire 실증 (Claude, 이 대화에서)
1. MCP 도구 목록을 새로 고친 뒤 `requestAutorunProbe` 호출 → 기대 결과 `{status:"ok",code:"AUTORUN_FIRED",runId,…,autorun.run.sessionId}`
2. 1~5분 뒤 `getAutorunStatus` → `run.phase:"ended"`, `outcome:"probe_done"`, `confirmedAt` 기록 = **무인 세션이 그 runId로 MOA MCP를 호출했다는 서버 측 증거**
3. 독립 대조: 예약 작업 목록의 `last_run.session_id`가 2의 `sessionId`와 같고, `fired_at`이 같은 시각인지
4. 결과(원문 JSON, 토큰 제외)를 Issue #17과 PR #18에 기록

실패할 때의 판정:
- `AUTORUN_REJECTED_401`: 토큰이나 ID 오류(세션 없음)
- `AUTORUN_FIRED` 후 10분 안에 begin 없음 → `AUTORUN_BLOCKED_UNCONFIRMED`: 세션은 생겼지만 MCP 미호출(커넥터 누락, 사용량 한도, 승인 대기). 실행 기록을 열어 원인을 확인한 뒤 해결하고 앱 reset
- `AUTORUN_SERVER_5xx`/`FIRE_NETWORK`: 불확실 → 세션 생성 여부를 실행 목록으로 확인

## 4. 끄기와 되돌리기 (즉시)
- Cloudflare에서 `MOA_CLAUDE_AUTORUN_MODE` 삭제 → 다음 요청부터 off(재배포 불필요)
- 예약 작업의 API 토큰 **Delete token** → `/fire`가 401로 거부됨
- 코드 되돌리기: 0.4.6 커밋으로 main revert(DO storage의 `autorun` 키는 0.4.6에서 쓰지 않아 무해)
