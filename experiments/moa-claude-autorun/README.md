# MOA Claude 무인 자동 학습 — Claude 담당 (Issue #17, PR #18)

| 파일 | 내용 |
|---|---|
| `PROTOCOL.md` | 기기 ↔ 릴레이 autorun v1 프로토콜(ChatGPT와 합의할 계약) |
| `SETUP_KO.md` | 사용자 1회 설정: 화면별 안내, 토큰과 비용 주의, 끄는 방법 |
| `ROUTINE_PROMPT.txt` | 학습용 예약 작업 프롬프트(runId → begin → claim(runId) → submit → commit → end) |
| `PROBE_PROMPT.txt` | 검증용 예약 작업 프롬프트(사진·카드 없음) |
| `../moa-universal-mcp-deploy/relay-autorun.mjs` | 서버 상태 기계(실행 ID, 불확실 차단, 동의 epoch, 일일 한도, Retry-After) |
| `../moa-universal-mcp-deploy/test/claude-autorun.test.mjs` | 단위 테스트 + DO 테스트(가짜 소켓과 storage) |
| `../moa-universal-mcp-deploy/test/workerd-autorun-integration.mjs` | 실제 workerd(Miniflare) 통합 테스트, CI `.github/workflows/moa-claude-autorun-workerd.yml` |

## 공식 경로
Claude Code 예약 작업 API 트리거 `POST https://api.anthropic.com/v1/claude_code/routines/{trig}/fire`. Pro 이상 플랜 전용이고 구독 사용량에서 차감된다. 멱등 키가 없다. 무료 플랜은 지원 경로가 없다.

## 이 계정에서 실증한 것
- 2026-12-02 프로브 작업 `trig_01Pa5qZK5hMSpCEooGfAydrP` 생성(MOA_Universal_MCP 포함, permission auto)과 즉시 실행 SUCCEEDED(session `cse_01TKjfDPXoSc2su7TrJFDGFe`). 세션 내부의 도구 호출 원문은 이 대화에서 읽을 수 없다. 그래서 0.4.7에서는 begin/end를 서버가 기록하는 방식으로 증거를 남긴다.
- 프로브 프롬프트는 runId 상관관계 방식으로 갱신했다(`PROBE_PROMPT.txt`).
- 무인 세션의 Issue 댓글, 저장소 커밋, 학습용 운영 작업 대리 생성은 자동 승인 정책이 거부했다. 학습용 작업과 토큰은 사용자가 공식 UI에서 만든다.
- **영구 규칙(2026-12-03):** Claude가 채팅에서 만든 예약 작업("채팅" 배지)에는 API 트리거를 붙일 수 없다(편집 화면 트리거에 "스케줄"만 있음). API 트리거 작업은 소유자가 `새 작업 ⌄ → 직접 설정`으로 만들고, 목록에 "Code" 배지와 "API를 통해"가 보이는 작업의 `trig_…`만 Cloudflare에 넣는다. Claude는 create_trigger로 대신 만들지 않는다. 자세한 절차는 `SETUP_KO.md` B단계.

## 단계
A(probe 모드): 사용자가 프로브 작업에 토큰을 발급하고 Cloudflare `MODE=probe`로 설정한다 → Claude 채팅에서 `requestAutorunProbe` 호출 → 실제 `/fire` 호출과 무인 MCP 호출을 서버 기록으로 확인한다.
B(pilot 모드): Android autorun1(ChatGPT) 준비 후 학습용 작업과 토큰을 만들고 `MODE=pilot`, 하루 1회·1장으로 실제 사진과 영상을 시험한다.
