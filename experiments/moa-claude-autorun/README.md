# MOA Claude 무인 자동 학습 — 공식 실행 경로 (Claude 담당, Issue #17)

## 1. 확인된 공식 실행 인터페이스
- **Claude Code 예약 작업(구 routines) + API 트리거.** `POST https://api.anthropic.com/v1/claude_code/routines/{trig_…}/fire`, 헤더 `Authorization: Bearer <예약 작업 전용 토큰 sk-ant-oat01-…>`, `anthropic-version`(2023-06-01 이후 아무 값), 선택 `anthropic-beta: experimental-cc-routine-2026-04-01`, 본문 `{"text":"…"}`(최대 65,536자, 세션에는 신뢰하지 않는 데이터로 감싸져 전달). 200 응답 `{"type":"routine_fire","claude_code_session_id","claude_code_session_url"}`. 오류 400/401/403/404/429(Retry-After)/500/503. **멱등 키 없음.** 요청이 받아들여질 때마다 새 세션이 생긴다. 작업당 시간당 30회, 계정당 API 실행 시간당 100회.
- 실행 세션은 클라우드에서 돌고, 작업에 포함된 claude.ai 커넥터(기본: 연결된 전부)를 쓴다. 새 세션은 auto 권한 모드로 시작한다.
- **요금제:** 예약 작업과 `/fire`는 Pro, Max, Ultra, Team, Enterprise에서만 쓸 수 있다. 사용량은 기존 구독 사용량에서 차감되고, 시간당 한도에는 초과 과금이 없다. 구독 사용량 한도를 넘었을 때 추가 과금(usage credits)은 사용자가 직접 켜야만 생긴다.
- **무료 플랜:** 외부 앱이 Claude를 자동 실행할 수 있는 공식 경로를 찾지 못했다. 일반 채팅에는 외부 트리거가 없다. 세션 토큰 추출이나 비공개 엔드포인트는 사용하지 않는다.

## 2. 이 계정에서 실제 검증한 것 (2026-12-02)
- 예약 작업 목록 조회: 기존 0건.
- 읽기 전용 프로브 작업 생성 성공: `trig_01Pa5qZK5hMSpCEooGfAydrP`. 서버 응답에 `mcp_connections`로 **MOA_Universal_MCP**(connector `aed1ee5a-…`)가 포함됐고, `permission_mode:"auto"`, model `claude-opus-5-5`, 일정 없이 실행 호출로만 동작한다. 예약 작업은 위 유료 플랜에서만 만들 수 있으므로, 생성 성공은 이 계정이 해당 플랜이라는 근거다.
- 즉시 실행(웹의 Run now에 해당) 결과: `last_run.status = ROUTINE_RUN_STATUS_SUCCEEDED`, fired 07:08:48Z, finished 07:09:03Z, session `cse_01TKjfDPXoSc2su7TrJFDGFe`.
- **한계:** 세션 안의 도구 호출 기록(getConnectionCapabilities 원본 JSON)은 이 세션에서 읽을 수 없다. "성공"은 세션이 실패 없이 끝났다는 뜻일 뿐이다(문서상 커넥터 도구가 없어도 Succeeded가 될 수 있다). 도구 호출 증거는 사용자가 claude.ai/code에서 해당 실행 기록을 열어 확인해야 한다.
- 정책상 막힌 것: 무인 세션이 Issue에 댓글을 쓰거나 저장소에 커밋하는 작업, 그리고 기기에 쓰는(submit/commit) 운영 작업을 이 대화에서 대신 만드는 것은 자동 승인 정책이 거부했다. 운영 작업은 사용자가 웹에서 직접 만든다.

## 3. 무인 흐름
```
모아 기기(백그라운드, 범위 승인 + 자동학습 ON + 엔진=claude)
  └─ 릴레이 WebSocket 연결 → hello → {"type":"learningPending","protocol":1,"provider":"claude","pending":N}
릴레이 Durable Object (relay-autorun.mjs)
  └─ 설정·중복·간격·일일 한도·백오프 판단 → POST /fire (토큰은 Worker Secret에만)
  └─ 기기에 {"type":"autorunStatus","protocol":1,"code":"AUTORUN_FIRED|AUTORUN_INFLIGHT|…"}
Claude 클라우드 세션(예약 작업, auto 권한)
  └─ 기존 MOA Universal MCP: getConnectionCapabilities → claim → submit → commit(최대 5건/실행)
  └─ claim이 empty면 릴레이가 진행 중 상태를 해제(AUTORUN_QUEUE_DRAINED)
```
- 중복 방지: `/fire`에 멱등 키가 없으므로 실행 전에 상태를 먼저 예약(25분 진행 중)한다. 네트워크 결과가 애매하면 다시 실행하지 않고 예약을 유지한다. 최소 간격 2분, 한국 날짜 기준 일일 한도(기본 24회, `MOA_CLAUDE_AUTORUN_MAX_PER_DAY`), 429 Retry-After 준수, 인증·설정 오류는 1시간 백오프.
- 상태는 DO storage에 저장되어 휴면 후에도 유지된다. 토큰은 기기·저장소·응답 어디에도 나가지 않는다(테스트로 검증).
- 학습 계약 0.4.6(`r791-contract.mjs`, `r791-original-validator.mjs`, `sol-common-prompt.mjs`)은 변경하지 않았다. `getConnectionCapabilities`에는 `claudeAutorunConfigured`(boolean)만 추가했다. `automaticExecution:false`는 실기기 검증 전까지 그대로 둔다.

## 4. 사용자 1회 설정 (유료 전환 없음, 기존 구독 사용량 차감)
1. claude.ai/code/routines에서 새 예약 작업을 만든다. 프롬프트는 `ROUTINE_PROMPT.txt` 그대로, 커넥터는 **MOA Universal MCP만** 남기고, 트리거는 **API**를 고른다. 일정은 두지 않는다.
2. **Generate token**으로 토큰을 발급한다(한 번만 표시됨). 채팅이나 GitHub에 붙여넣지 않는다.
3. Cloudflare Worker `moa-universal-mcp-auth`의 Secret에 `MOA_CLAUDE_ROUTINE_TOKEN`(토큰), 변수에 `MOA_CLAUDE_ROUTINE_ID`(trig_…)와 `MOA_CLAUDE_AUTORUN_ENABLED=true`를 넣는다.
4. 이 브랜치 0.4.7을 배포하고 `/health`가 0.4.7인지 확인한다.

## 5. ChatGPT 담당(Android) 요구 — 이 부분 없이는 무인 실행이 안 된다
- 사진별 동의 대신 **범위 동의**: 자동학습 ON, 엔진 claude, 등록 미디어 범위 승인을 epoch와 함께 영속 저장하고 OFF/철회 시 epoch를 증가시킨다. 범위 모드에서는 Activity 포커스와 사진별 다이얼로그 없이 claim이 성공해야 한다(MoaRelayHost8 L64, L76-90, L101의 20분 세션은 범위 모드에서 우회하되 수동 모드는 보존).
- 백그라운드 연결: 누락 미디어를 감지하면(JobScheduler, 네트워크 제약) 릴레이에 연결하고 hello 뒤에 `learningPending`을 보낸다. `AUTORUN_FIRED/INFLIGHT`인 동안 최대 25분 연결을 유지하며 claim/submit/commit에 응답한다(foreground service dataSync). 화면 잠금과 앱 종료(작업 목록 제거)에서 동작해야 한다. 강제 종료는 OS 한계이며 보장하지 않는다.
- claim은 등록·범위 승인된 미디어만 대상으로 하고, 기존 카드는 덮어쓰지 않으며, 저장은 기존 공통 DB와 검증기·readback을 그대로 쓴다. ChatGPT MAX 경로는 provider `chatgpt`로 이 실행 로직의 대상이 아니다(`AUTORUN_PROVIDER_UNSUPPORTED`).

## 6. 테스트
`node --test experiments/moa-universal-mcp-deploy/test/*.test.mjs` → 7/7 PASS. 문서와 같은 요청 형식, 429/401/5xx/네트워크 불확실 처리, 중복 신호 억제, empty claim으로 진행 중 해제, 미설정 시 네트워크 미호출, 토큰 비노출, capabilities boolean을 검증했다. Anthropic `/fire` 실제 호출은 토큰이 없어 하지 않았다(가짜 서버로 테스트).
