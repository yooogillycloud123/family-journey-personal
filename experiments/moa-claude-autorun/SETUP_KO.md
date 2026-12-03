# 사용자 1회 설정 안내 (화면별) — Claude 자동 학습

새로 결제하는 단계는 없습니다. 실행 1회마다 **기존 Claude 구독 사용량**이 차감되고, 시범 기간에는 하루 최대 1회, 1회당 카드 1장입니다. 토큰은 **채팅이나 GitHub에 절대 붙여넣지 마세요.** Cloudflare Secret에만 넣습니다.

## 0단계 — 추가 과금 차단 확인 (claude.ai)
1. 브라우저에서 `claude.ai/settings/usage`를 엽니다.
2. **사용량 크레딧(usage credits / extra usage)** 항목이 **꺼짐**인지 확인합니다. 꺼져 있으면 구독 한도를 넘었을 때 실행이 거부될 뿐 추가 요금은 생기지 않습니다. 켜져 있으면 끕니다.

## A단계 — 공식 실행 경로 실증 (검증용 작업, 사진·카드 없음)
### A-1. 검증용 작업 열기
1. `claude.ai/code/routines`(화면 이름: 예약 작업)를 엽니다.
2. 목록에서 **"MOA Claude 자동학습 연결 검증 (읽기 전용 프로브)"**를 누릅니다. Claude가 이미 만들어 두었고, 프롬프트는 `PROBE_PROMPT.txt`와 같습니다.
3. 이름 옆 메뉴(⋯) → **Edit**를 누릅니다.
4. **Advanced settings → Connectors** 탭에서 **MOA Universal MCP만 남기고** 나머지(Claude Docs, Claude Code Remote)는 휴지통으로 뺀 뒤 **Save changes**를 누릅니다.

### A-2. API 토큰 발급
1. 같은 Edit 화면의 **Trigger** 줄에서 **+** → **API**를 고릅니다.
2. 패널에 **Fire URL**(`…/routines/trig_01Pa5qZK5hMSpCEooGfAydrP/fire`)과 **Generate token** 버튼이 보입니다.
3. **Generate token**을 누르면 **Token generated** 창에 `sk-ant-oat01-…` 토큰이 **한 번만** 표시됩니다. 복사해서 바로 다음 단계(Cloudflare)에 붙여넣고, 메모장이나 채팅에는 남기지 않습니다. 잃어버리면 **Regenerate**로 새로 발급하면 됩니다(이전 토큰은 즉시 무효).
4. 토큰은 발급 즉시 적용되므로 Save는 필요 없습니다. 창을 닫습니다.

### A-3. Cloudflare에 넣기
1. `dash.cloudflare.com` → **Workers & Pages** → **moa-universal-mcp-auth**를 엽니다.
2. **Settings → Variables and Secrets → + Add**를 누릅니다.
   - Type **Secret**, Name `MOA_CLAUDE_ROUTINE_TOKEN`, Value: 방금 복사한 토큰
   - Type **Text**, Name `MOA_CLAUDE_ROUTINE_ID`, Value `trig_01Pa5qZK5hMSpCEooGfAydrP`
   - Type **Text**, Name `MOA_CLAUDE_AUTORUN_MODE`, Value `probe`
   - Type **Text**, Name `MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY`, Value `3` (검증 단계에서만. 토큰을 잘못 넣어 401이 나도 그날 다시 시도할 수 있도록)
3. **Deploy**(저장)를 누릅니다. `wrangler.toml`의 `keep_vars=true` 덕분에 이후 코드 배포에서도 이 값은 유지됩니다.
4. 릴레이 0.4.7이 배포되면(ChatGPT 검토 후) `https://moa-universal-mcp-auth.yooogilly.workers.dev/health`가 `"serverVersion":"0.4.7"`인지 확인합니다.

### A-4. 실증 실행 (Claude 채팅에서)
Claude에게 "MOA requestAutorunProbe 실행하고 getAutorunStatus 확인해"라고 요청합니다. 그러면 Worker가 공식 `/fire`를 실제로 호출하고, 무인 세션이 `getConnectionCapabilities`, `beginAutorunRun`, `getAutorunStatus`, `endAutorunRun`을 호출합니다. 서버 기록에 `confirmedAt`, `outcome:"probe_done"`, `sessionId`가 남으면 **실제 /fire 호출과 무인 세션의 MOA MCP 호출이 함께 증명**됩니다. 실행 기록 화면(예약 작업 → 실행 목록 → 세션)에서도 도구 호출 원문을 볼 수 있습니다.

## B단계 — 실제 자동 학습 (⛔ 현재 비활성: Android 통합 완료와 ChatGPT·Claude 합의 전에는 진행하지 않습니다)
> 지금은 학습용 예약 작업을 만들지 말고, `MOA_CLAUDE_AUTORUN_MODE`를 `pilot`으로 바꾸지 마세요. 기존 R813과 Sol은 그대로 동작합니다.
> ⚠️ **영구 규칙: API 트리거 작업은 반드시 소유자가 웹 UI의 `새 작업 ⌄ → 직접 설정`으로 만든다.**
> - Claude가 채팅에서 도구(create_trigger)로 만들거나 `새 작업 → Claude로 만들기`로 만든 작업은 목록에 **"채팅"** 배지가 붙고, 편집 화면의 트리거 선택지가 **"스케줄"뿐이라 API를 붙일 수 없다**(2026-12-02 `trig_01Pa5qZK…`, 2026-12-03 `trig_018jQ7Mh…` 두 번 확인).
> - API가 붙은 정상 작업은 목록에 **"Code"** 배지와 **"활성 · API를 통해"**가 보인다. 이것이 보이지 않으면 Cloudflare에 넣을 `trig_…`가 아니다.
> - Claude는 API 트리거용 작업을 대신 만들지 말고, 아래 항목대로 소유자에게 `직접 설정`을 안내한다. 이미 만든 "채팅" 작업은 사용하지 않는다.
1. `claude.ai/code/routines` → **새 작업 ⌄ → 직접 설정**을 누릅니다(**"Claude로 만들기"가 아님**).
   - 이름: `MOA Claude 자동 학습`
   - Instructions: `ROUTINE_PROMPT.txt` 전체를 붙여넣습니다. 모델은 **기본 모델**입니다(특정 모델 고정 금지: 플랜·모델 제공이 바뀌어도 실행이 깨지지 않도록).
   - Repositories: 선택하지 않습니다(필수로 요구되면 `family-journey-personal` 하나만).
   - Cloud environment: **Default**
   - Trigger: **API**(일정은 넣지 않습니다)
   - Advanced settings → Connectors: **MOA Universal MCP만** 남깁니다.
   - **Create** → **API token** 창의 토큰을 복사합니다(한 번만 표시).
   - 만든 뒤 목록에서 **"Code" 배지 + "활성 · API를 통해"**인지 확인하고, 그 작업의 `trig_…`를 씁니다.
   - 참고: 예약 작업 API 실행은 Pro 이상 전용입니다. 기본 모델로 두어도 무료 플랜에서는 실행되지 않으며, 그 경우 서버가 "실행 확인 불가"로 차단할 뿐 과금은 없습니다.
2. Cloudflare(A-3과 같은 화면)에서 `MOA_CLAUDE_ROUTINE_TOKEN`을 새 토큰으로 **Edit**하고, `MOA_CLAUDE_ROUTINE_ID`를 새 `trig_…`로, `MOA_CLAUDE_AUTORUN_MODE`를 `pilot`으로 바꾼 뒤 Deploy합니다.
3. 모아 앱(autorun1 버전)에서 학습 AI를 **Claude**로 고르고, 자동 학습 **ON**과 등록 미디어 범위 승인을 **한 번만** 합니다. 그다음부터는 사진별 승인이나 채팅 입력이 필요 없습니다.
4. 시범 기간에는 하루 1회, 1장입니다. 안정성이 확인되면 Cloudflare 변수 `MOA_CLAUDE_AUTORUN_MAX_RUNS_PER_DAY`(최대 24)와 `MOA_CLAUDE_AUTORUN_CARDS_PER_RUN`(최대 5)으로 늘립니다.

## 끄기와 되돌리기
- 앱에서 자동 학습 OFF를 누르면 즉시 새 실행이 차단됩니다(진행 중 실행의 claim도 거부).
- Cloudflare에서 `MOA_CLAUDE_AUTORUN_MODE`를 지우거나 `off`로 두면 서버는 `/fire`를 전혀 호출하지 않습니다.
- 예약 작업 화면에서 토큰 옆 **Delete token**을 누르면 API 실행 자체가 막힙니다.
- 구독 한도에 도달하면 실행이 시작되지 않아 서버가 "실행 확인 불가"로 차단하고, 앱에 표시합니다. **Sol로 자동 전환하지 않으며 추가 과금도 없습니다**(0단계 크레딧 꺼짐 기준).
