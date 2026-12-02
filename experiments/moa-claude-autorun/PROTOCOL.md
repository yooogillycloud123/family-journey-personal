# MOA autorun device protocol v1 (relay 0.4.7) — ChatGPT(Android) ↔ Claude(relay) 합의안

모든 메시지는 기존 `/device` WebSocket(기기 키 인증)에서만 주고받는다. JSON, `protocol:1`.

## 1. 기능 협상 (기존 기기 호환)
- 기기 hello: `{"type":"hello","protocol":1,"localAdapterReady":true,"consent":true,"features":["autorun1"]}`
- `features`가 없거나 `autorun1`이 없으면(R813 이하) 서버는 **아래 새 메시지에 응답하지 않고, 새 메시지를 보내지도 않는다**. 기존 `rpc`/`reply` 흐름은 그대로다. MoaRelaySession L32-34의 UNEXPECTED_MESSAGE 문제가 생기지 않는다.
- `autorun1`을 광고한 기기의 native 수신부는 `type:"autorunStatus"`를 처리하거나 무시해야 하고, 연결 오류로 취급하면 안 된다.

## 2. 기기 → 서버 (hello 수락 이후)
| type | 필드 | 의미 |
|---|---|---|
| `autorunConsent` | `epoch`(1-64자 `[A-Za-z0-9._:-]`), `provider`(`claude`\|`chatgpt`\|`sol`), `enabled`(bool) | 자동학습 ON/OFF, 선택 엔진, 범위 승인 세대. 앱 시작, 연결, 변경 시마다 보낸다. OFF, 엔진 변경, 범위 철회 시에는 **새 epoch** 또는 `enabled:false` |
| `learningPending` | `provider:"claude"`, `epoch`, `pending`(1~100000) | 범위 승인된 등록 미디어 중 카드가 없는 것이 있음 |
| `autorunReset` | `epoch` | 사용자가 앱에서 "다시 시도"를 눌렀을 때만 보낸다(불확실 차단 해제) |

## 3. 서버 → 기기
`{"type":"autorunStatus","protocol":1,"code":…,"runId"?,"outcome"?}`
- 동의: `AUTORUN_CONSENT_SAVED`, `AUTORUN_CONSENT_OFF`, `AUTORUN_INVALID_CONSENT`
- 실행: `AUTORUN_FIRED`(runId), `AUTORUN_INFLIGHT`, `AUTORUN_MIN_GAP`, `AUTORUN_DAILY_CAP`, `AUTORUN_BACKOFF`, `AUTORUN_RATE_LIMITED`, `AUTORUN_REJECTED_4xx`, `AUTORUN_SERVER_5xx`, `AUTORUN_FIRE_NETWORK`, `AUTORUN_FIRE_TIMEOUT`, `AUTORUN_FIRE_UNEXPECTED_BODY`, `AUTORUN_ABORTED_BEFORE_FIRE`
- 차단·거부: `AUTORUN_BLOCKED_UNCONFIRMED`, `AUTORUN_CONSENT_MISMATCH`, `AUTORUN_NOTHING_PENDING`, `AUTORUN_NOT_CONFIGURED`, `AUTORUN_MODE_PROBE_ONLY`, `AUTORUN_PROVIDER_UNSUPPORTED`
- 종료 알림(서버가 먼저 보냄): `AUTORUN_RUN_ENDED` + `runId` + `outcome`(`batch_done`, `queue_empty`, `device_not_ready`, `consent_revoked`, `error`, `probe_done`, `idle_timeout`, `user_reset`)
- 재설정: `AUTORUN_RESET`

## 4. 기기 동작 규칙
1. `AUTORUN_FIRED`/`AUTORUN_INFLIGHT`이면 최대 25분 동안 연결을 유지하고 claim/submit/commit RPC에 응답한다. 백그라운드에서는 Android가 허용하는 방식(JobScheduler 등)을 쓰고, 백그라운드에서 dataSync FGS를 무조건 시작하지 않는다.
2. `AUTORUN_RUN_ENDED`(batch_done 또는 queue_empty)를 받으면 미생성 미디어를 다시 세어 `pending>0`이면 `learningPending`을 다시 보낸다. 서버가 간격과 일일 한도를 적용한다.
3. `AUTORUN_BLOCKED_UNCONFIRMED`이면 "Claude 실행 확인 불가(사용량 한도·연결 문제일 수 있음)"를 표시하고, 사용자가 누를 때만 `autorunReset`을 보낸다. **Sol이나 다른 엔진으로 자동 전환하지 않는다.**
4. `AUTORUN_DAILY_CAP`/`BACKOFF`/`RATE_LIMITED`이면 다음 기회(다음 날 또는 백오프 이후)까지 대기한다. 자동 전환하지 않는다.
5. claim은 기기가 로컬에서도 범위·epoch·엔진을 다시 확인한다(서버 차단과 별개). OFF 이후에 도착한 claim은 기기가 거부한다.
6. `claimLearningJob` RPC의 args는 기존처럼 항상 `{}`다(runId는 서버에서 제거). R791 계약 0.4.6, 기존 DB, 검증기, readback, 덮어쓰기 금지 규칙은 그대로다.

## 5. 서버 보장
- 실행 ID(runId)는 `/fire` payload로만 전달되고, 세션이 `beginAutorunRun(runId)`를 호출해야 실행이 확인된다(상관관계가 있는 증거).
- 5xx, 네트워크 오류, 타임아웃, 형식이 다른 200, 200 이후 10분 안에 begin 없음 → 실행 불확실(unconfirmed) → 이후 실행 차단. 시간이 지나도 풀리지 않고, 늦게 도착한 begin이나 사용자 reset으로만 풀린다. 시도 횟수는 돌려주지 않는다.
- 429와 400/401/403/404는 문서상 실행이 시작되지 않은 경우라 예약을 해제하고 백오프한다(Retry-After는 초 또는 HTTP-date).
- 시범 기본값은 하루 1회 시도, 실행당 1장이다(`MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY` 1-24, `MOA_CLAUDE_AUTORUN_CARDS_PER_RUN` 1-5).
- 발사 직전에 같은 소켓, ready 상태, autorun1, 같은 epoch의 ON 동의인지 다시 확인한다. 아니면 `AUTORUN_ABORTED_BEFORE_FIRE`이고 시도 횟수에 넣지 않는다.
- 이미 시작된 클라우드 세션을 서버가 강제로 종료할 수는 없다. 대신 OFF 이후에는 begin과 runId claim을 거부하고 기기에 종료를 알린다.
