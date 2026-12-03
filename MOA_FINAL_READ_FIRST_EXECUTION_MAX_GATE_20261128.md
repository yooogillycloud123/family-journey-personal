> **2026-12-03 영구 강제 — 사용자 재요청: 변경된 인앱 업데이트 V2를 모든 신규 모아 설치본의 기본 전달 방식으로 사용한다.** 원본 서명 artifact → 고정 SHA/bytes/run/artifact → dry-run PASS → 승인 main publish → 실제 앱 exact manifest URL 및 전체 APK 다운로드 해시 검증 → production CI SUCCESS 확인 전에는 인앱 업데이트 완료 선언 금지. APK 파일만 제공하거나 사용자에게 수동 업로드·삭제·재설치 요구하지 않는다. 기존 정상 채널과 골든은 실패 시 그대로 유지한다. 반드시 [MOA_RELEASE_PIPELINE_V2_20261203.md](MOA_RELEASE_PIPELINE_V2_20261203.md)를 따른다. 실기기 결과와 배포 검증은 별도 기록한다.

> **R833 Life English 재개 지점 (2026-12-03):** R831 production V2 verified 47127069162, current R831 until new V2 publish. R833 branch `lab/moa-r833-life-english-20261203`, source commit `6f86e28fe25dd070f1ff203f8ea139c4e74289af`; R834 exact R827 recovery planned. Registered full IDB corpus read-only concepts and evidence pagination, corpus phrase lookup, independent self-rated adaptive recall, native original metadata with explicit foreground confirmation, full external/internal YouGlish choice. No free-text Sol API or semantic AI feedback verified; no weather fabrication, ad suppression, card regeneration or provider changes. Initial build 47131109440 failed Maven 429; dependency mirror retry 47131413271. Check latest actual CI, sign exact successful artifact, dry-run/publish V2 and external gate; no publication claim until success. No AA changes. 

> **2026-12-03 사용자 재확인 — 모든 MOA 설치본은 변경된 Artifact-first Release Pipeline V2 인앱 업데이트만 기본 전달 경로로 사용:** 반드시 [MOA_RELEASE_PIPELINE_V2_20261203.md](MOA_RELEASE_PIPELINE_V2_20261203.md)와 [MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md](MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md)를 먼저 읽는다. 기존 원본 서명 CI artifact 재사용 → 고정 artifact ID/run/SHA/bytes → publish:false dry-run PASS → 승인된 main publish:true → 실제 기존 앱의 exact public manifest URL과 전체 APK 다운로드 hash 검사 → CI SUCCESS 및 EXACT_PUBLIC_URL_AND_APK_VERIFIED 확인 후에만 인앱 배포 완료 선언. APK 링크만 전달하거나 수동 업로드 요청 금지, 동일 artifact 재개 우선. R831은 production CI 47127069162 SUCCESS 및 외부 검증 831 완료, R832 복구 별도, R827 Golden 불변. 다음 개발 R833+ 및 상위 코드 exact-R827 복구. Sol 주력 Life English의 실제 자유 번역/적응형 회화, 전 등록 미디어 개념 지도, 메타데이터 출처, YouGlish 가림 개선을 계속한다. 원본 카드/키/계정/7과목 보존, 미검증 기능 완료 주장 금지. AA 변경 없음.

> **2026-12-03 Sol 주력 학습 발전 설계:** [MOA Life English — 내 삶을 영어 교재로](MOA_LIFE_ENGLISH_LEARNING_ARCHITECTURE_20261203.md). 사용자가 제공한 5개 영어 학습법·기초 문법·생활 숫자/날짜/시간·이미지 연상 요구를 통합 정리. 기존 Sol/한영 7과목 및 R827 Golden 보존, R829 최신 베타. 별도 영어 학습 레이어와 누적 개념 지도·회상·실전 말하기 설계 제안. 아직 APK/기존 프롬프트/저장소 변경 없음. 다음 요구 시 이 설계를 먼저 읽고 실제 R829 런타임 감사부터 진행. 추가 학습법은 원문 출처와 검증 범위를 구분해 계속 추가.

> **2026-12-03 최종 사용자 결정 — Sol 주력 운영 및 발전:** [MOA_AI_DEVELOPMENT_TIMELINE_SOL_FIRST_20261203.md](MOA_AI_DEVELOPMENT_TIMELINE_SOL_FIRST_20261203.md)를 먼저 읽는다. 기존 Sol이 주력이며 다음 개발은 사용자가 요청하는 Sol 개선을 우선한다. 기존 ChatGPT Free/MAX 및 Claude 추가 개발 우선순위는 역사적 결정으로 보존하고 현재 강제하지 않는다. Claude 유료 무인 R821/R823 실기기 2회 성공, ChatGPT 반자동 R827 영상 2건 저장 성공, R829 파일 가져오기/미처리 전체 베타 공개 완료(CI 47088844068, EXACT_PUBLIC_URL_AND_APK_VERIFIED 829). R827 사용자 골든 및 R791 역사 골든 불변, R830 exact R827 복구 별도. R829 새 기능 실기기, 무료 계정 및 GPT 무인은 아직 미검증. 보조 엔진 소스·서버·설정·원본 증거를 삭제하지 말고, 추가 실험·자동 엔진 전환·인증/한도 변경은 사용자 새 요청 전 보류. 이 머리말이 아래 과거 개발 우선순위에 우선한다. 이번 문서 수정은 실제 기기/서버 운영 설정 변경이 아니다. 다음 채팅은 기존 Sol 구조와 최신 원본 및 사용자 새 요청에서 재개한다.

> **2026-12-03 R827 사용자 지정 최신 Golden:** [MOA_R827_USER_GOLDEN_LOCK_20261203.md](MOA_R827_USER_GOLDEN_LOCK_20261203.md). 실제 ChatGPT JSON 복사/붙여넣기→영상 2건 저장 및 읽기 검증 성공. 파일선택 실패와 배치 3건 제한은 차기 별도 R829+에서 수정. R827 Golden 원본 및 R791 역사 골든 불변. 차기 복구는 R827 정확한 payload로 제작. Sol 주력 유지, Claude 후순위. 자동 UI 응답 추출 대신 공식 사용자 승인 공유/파일 경로 우선. 상세 증거 및 제한사항은 lock 문서 참조.

> **2026-12-03 사용자 최우선 순위 변경 — Sol 주력 / ChatGPT Free 자동·반자동 / Claude 후순위 보존:** [MOA_SOL_CHATGPT_FREE_PRIORITY_20261203.md](MOA_SOL_CHATGPT_FREE_PRIORITY_20261203.md)를 먼저 읽는다. 기존 Sol과 R791 Golden을 보존하며 다음 개발은 ChatGPT 무료 계정의 자동·반자동에 집중한다. 기존 유료 MAX 단일 우선순위는 이 변경과 충돌하는 범위에서 후순위로 전환한다. 무료 경로의 모델/한도는 실제 지원 범위에 따르며 기존 유료 MAX 목표의 성공으로 간주하지 않는다. Claude 전체 증거와 서버 0.4.8, R825 소스/서명/배포를 보존하고 추가 개발/시험은 보류. R825 공개 배포 최종 CI 47067669227 SUCCESS, EXACT_PUBLIC_URL_AND_APK_VERIFIED 825, 실기기 미검증. 다음 단계는 ChatGPT Free 공식 권한 검증과 별도 반자동 안전한 왕복 구현. 추가 과금, 권한·한도 우회, 기존 데이터/키 초기화, 자동 엔진 전환 금지. 상세 기록과 우선순위는 위 문서가 우선한다.

> **2026-12-02 영구 추가 지침 — 인증키 반복 요구 금지:** [MOA_PERMANENT_DEVICE_CREDENTIAL_REUSE_20261202.md](MOA_PERMANENT_DEVICE_CREDENTIAL_REUSE_20261202.md)를 함께 읽는다. 개발 중 기존 비공개 Library 기기키를 자동 복원·검증하고 사용자 재입력을 요구하지 않는다. 앱에서는 Android Keystore의 유효한 저장 키를 자동 재사용하며, 개인 키 원문을 GitHub/공개 APK/로그에 기록하지 않는다. 기존 실기기 승인 및 데이터 보호는 유지한다.

> **2026-11-29 최우선 사용자 명령 — DIRECT LINK ONLY:** 다음 작업은 기존 모아의 claimLearningJob(미생성 등록 사진·영상 작업 획득), submitLearningCard(실제 ChatGPT 7과목 결과 반환), commitLearningCard(검증 후 기존 로컬 학습카드 저장소에 영구 저장)를 공식 ChatGPT 일반 프로젝트 채팅의 최고 사고 수준과 예약 없이 직접 연결하는 것에만 집중한다. 기존 Sol 엔진, R795 기능/데이터, R791 Golden 및 R796 복구본을 보존한다. 추가 예약 작업, GitHub 학습 시험, 합성 카드 반복, 별도 공개 데이터 저장소, 다른 AI 엔진으로 대체하지 않는다. GitHub/Reddit/Android/OpenAI 공식 자료 및 실제 공개 구현 사례에서 지원되는 호출 주체, 권한, 실행/반환 인터페이스의 새로운 근거를 찾아 검증한다. AppFunctions 제공자 구현 성공을 ChatGPT 호출 권한 성공과 혼동하지 않는다. 정상 계정/권한/사용 한도를 준수하고 세션 탈취, 비공개 API 재현, 권한·한도 우회 없이 구현한다. 실제 직접 연결 증거 없으면 성공 표시 또는 배포하지 않는다. 사용자가 다른 방식으로 목표를 변경하지 않는 한 이 범위를 유지한다.

> **2026-11-29 사용자 정정 — GitHub는 개발/비개인 시험용으로만 사용:** 기존 Sol 자동 학습과 같이 MOA 내부 미디어와 학습 저장소를 직접 사용하는 구조가 최종 목표다. 예약 작업의 GitHub 합성 입력/결과 시험은 자동 실행 및 도구 왕복 증거일 뿐이며, 실제 운영에 GitHub 업로드, 별도 저장소 생성 또는 가족 사진/카드 공개를 요구하지 않는다. 기존 AppFunctions 및 로컬 저장 경로를 우선 재사용한다. 예약 실행의 휴대폰 로컬 데이터 접근 및 반환 권한과 MAX 사고 수준은 아직 미검증이다. 추가 동일 합성 시험이나 신규 예약 금지; 기존 Sol/R795 유지. 실제 권한이 없는 상태를 연결 완료로 표시하지 않는다.

> **사용자 재확인 — 현재 시점의 실행 방식에 집중:** 12월 이후의 정책 변경 가능성을 현재 개발 중단 사유로 사용하지 않는다. 현행 계정의 일반 프로젝트 채팅 최고 사고 수준을 이용하고, 정상적인 일반 채팅 사용 한도는 준수하면서 기존 Sol 개발용 사용량을 보존하는 것이 목표다. 기존 Sol/학습/데이터 기능은 유지한다. 현재 실제 공식 실행 인터페이스가 있는지부터 검증하고, 있으면 기존 검증된 AppFunctions·저장 기술로 통합한다. 별도 MCP/Work/예약 작업/수동 처리 방식으로 목표를 임의 변경하지 않는다. 2026-11-29 현재 Projects 공식 문서는 채팅 내 연결 앱을 지원하나 외부 자동 실행 API를 명시하지 않고, Scheduled Tasks는 프로젝트 파일 접근 불가와 플랜 사용 한도를 명시한다. 현재 사용 가능한 예약 작업 호출에도 프로젝트 ID나 사고 수준을 지정하는 인자가 없다. 무인 MAX 경로 확인 전에는 완성 APK로 주장하지 않는다.

# MOA 최상위 개발 지침 — EXECUTION_MAX_GATE
사용자 재확인 2026-11-28 KST. 이 문서는 MOA 자동 학습 개발의 최상위 재개 기준이다. 기존 Golden 보존, UI 및 인앱 배포 규칙도 함께 적용한다. 과거 문서에서 Instant, Work, Dots, Sol, MCP 또는 합성 카드 실험을 최종 실행 경로로 기술한 내용은 이 문서의 조건과 충돌하는 범위에서 폐기한다.

## 1. 변경 불가 최종 요구사항
- 기존 MOA 프로젝트의 일반 ChatGPT 프로젝트 채팅과 실제 프로젝트 지침/자료를 활용한다. 일반 채팅을 Instant로 해석하거나 별도 Work 프로젝트로 바꾸지 않는다.
- 사용자 계정에서 실제 선택 가능한 '더 깊게 생각하기' 최고 사고 수준(MAX)을 사용한다. 특정 모델 이름이나 Extra High 이용 자격은 실제 확인 없이 단정하지 않는다.
- MOA에 등록한 사진·영상만 대상으로, 사용자 개입 없이 작업 수신 → 실제 AI 분석 → 영어 중심 한영 7과목 완성 카드 → 자동 검증 및 MOA 저장을 수행한다. 앱 종료/화면 잠금 및 재시작에도 정상 작동해야 한다.
- 기존 Sol 동등 이상의 품질, 기존 학습카드/데이터/기능 보존.
- 기존 구독료 외 API 추가 결제, 유료 크레딧, Work/Codex 개발 사용량 차감 없음. 일반 채팅 자체의 정상 한도는 준수. 별도 유료 실행이나 목표 변경은 사용자의 명시적 동의 없이 하지 않는다.
- 모든 조건 동시 충족이 FINAL. 단순 파일 전송, AI 응답, 저장소 시험, 수동 붙여넣기, 낮은 사고 수준, 로컬 AI, Work/외부 API만의 성공은 최종 성공이 아니다.

## 2. 재개 전 반드시 읽을 자료와 현재 실제 상태
1. 본 문서 전체.
2. MOA_APPFUNCTIONS_DEVELOPMENT_LEDGER_20261128.md 전체 (최신 항목 우선, 각 성공 범위 확인).
3. MOA_WIP_CHECKPOINT_CURRENT.md 최신 머리말 및 해당 작업의 참조 원문.
4. MOA_R791_USER_GOLDEN_LOCK_20261128.md, MOA_PERMANENT_SETTINGS_UI_GOLDEN_CONTRACT_20261128.md, MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md.
5. 최신 실제 channel manifest, GitHub/Library/runtime/CI/APK/DEX/QA 산출물 확인. 이미 완료한 단계에서 이어서 개발하며 처음부터 다시 구현하지 않는다.

### 동결된 증거 (2026-11-28)
- User Golden R791 source 7753076254149895caea3eeef18f21ac70e802ea; original APK SHA256 d0c13a6e5fe73e9a0e520858a99430981c71494f8e238beb907a53af38d1815a. Golden branch/bytes 불변.
- Active R795 beta, APK SHA256 a2825fe69f0a1e15c4ecd86106fcd91bc390d1e2dc89f28ea9ccdb031fe26486; CI 46151657859 SUCCESS, publication b188f88bcaf6f9bc5f78e9566f9be4dab302ce9c; actual exact external manifest and full APK verification PASS. Phone actual R795 read-only audit screenshot 25050.png: 174 registered (83 photo, 91 video), 46 complete, 3 partial, 125 missing, 2 legacy-only, 0 conflicts, PRODUCTION_READONLY_AUDIT_PASS. 기존 Sol 백그라운드 신호는 신규 경로 성공 증거 아님.
- R796 exact R791 recovery SHA256 ac531c7c420880c3bad6a72a14e72b2076ad071619029561ffaf56010cc64db2; archive/moa-r796-exact-r791-recovery-20261128; not auto-published. Any future candidate >796 needs a higher-version exact recovery before installation/publishing.
- AppFunctions v2: FULL_SCHEMA_ROUNDTRIP_PASS, writes=1, observed caller empty. Own-package system path only for full schema; external AndroidX synthetic shell claim/submit separately PASS. Not proof of official ChatGPT permission or trigger.
- v3: REAL_INDEXEDDB_LAB_PASS, 11 assertions, real selected local photo hash and isolated synthetic registration/cards. Not production write or actual AI media analysis.
- R795 production read-only data lookup physical PASS. No new-path production write.
- Current-chat actual AI-generated text scene card, result commit 3853c72f3e88b35cd042d14142b5a2c602893716; 7 subjects, 18 discoveries, schema/readback PASS. User-initiated GitHub connector result only, not MOA-triggered, project MAX proof, actual media, or measured usage.
- Reuse R793 queue/lease/revoke/idempotency, R791 validator and canonical scope, v3 storage and R795 read-only adapter. Do not repeat completed tests without concrete regression evidence.

## 3. 실행 경로 우선 개발 순서 (강제)
P0: Provider capability gate FIRST. Verify authoritative current interface explicitly permits unattended ordinary Project Chat initiation, exact project context, actual max effort selection, response callback, media handling and applicable allowance. MCP/AppFunctions alone do not grant any of these. Do not write speculative production adapters, require Plugin Creator install, or publish transport-only APK while P0 is unresolved. Record exact new evidence and blockers.
P1: Only after P0 affirmative, one controlled nonpersonal job through the real authorized route. Establish actual model/effort/project identity and timestamped before/after usage with isolated unrelated usage, no purchased credits or API bills, and distinguish display granularity/reset from measured zero. No actual charge-risk test without explicit user approval. Never infer zero from a single unchanged rounded percentage.
P2: Connect existing R795 actual registered scope to that execution path; begin with user-consented non-sensitive image, then video, validate 7 subjects and semantic quality vs Sol, result receipt with unique job ID and exact matching input revision. Preserve partial/complete and legacy cards. Recheck scope/consent/media bytes and coordinate existing writers before commit; no synthetic cards in production. Verify durable save/duplicate/restart.
P3: Background screen-lock, app closure, restart, failures/retries, user OFF/revoke, usage limits and all existing features; test real phone. No unattended/usage success claimed until evidenced.
P4: Original signer, higher-code exact recovery, CI, complete regression and in-app update gate (exact public URL and APK). Release beta only with exact scope. User approval required to promote Golden.

## 4. 현재 공식 근거와 판단 (2026-11-28)
- https://developers.openai.com/plugins/build/mcp-events — event-driven plugin callbacks documented for Work and dots, not unattended ordinary Project Chat.
- https://help.openai.com/en/articles/20001625-understanding-chatgpt-and-codex-usage-limits — December shared allowance announced; Instant expressly exempt, MAX not expressly exempt. Do not treat future policy as already active or assume max effort exempt.
- https://help.openai.com/en/articles/20001542-using-your-chatgpt-plan-in-other-apps-and-sites — eligible external app execution subject to applicable plan allowance/credits.
- https://help.openai.com/en/articles/10169521-projects-in-chatgpt — project context is supported; project itself does not create a separate usage exemption.
- https://help.openai.com/en/articles/10291617-scheduled-tasks-in-chatgpt — scheduled tasks have limitations and account/plan/model usage conditions; no verified exact unattended private project MAX path.
- https://developer.android.com/ai/appfunctions — system assistant authorization required for cross-app calls; previous actual ChatGPT permission probe negative in tested scope.
P0 currently NOT ESTABLISHED. This is not a categorical claim that future official support is impossible. When new direct evidence exists, re-evaluate P0 before any build. No private endpoints, session-token extraction, UI scraping, privileged permission or quota circumvention, public family media hosting, or fabricated success.

## 5. 모든 새 채팅의 첫 작업
Read this file and latest evidence, state last proven gate and next unresolved gate, then perform the smallest meaningful actual next action. Do not ask user to rerun successful tests. Every development outcome must distinguish source/host/CI/physical/end-to-end/usage and include failure cause, change scope, artifacts, rollback, exact next action. No claim of running work after response. If the gate remains unsupported, explain exactly what was checked and preserve the working version. Do not present a substitute as fulfillment or quietly relax the user's goal.
