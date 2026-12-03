# MOA AI 개발 통합 타임라인 및 Sol 주력 운영 인수인계
기준일 2026-12-03 KST. 사용자 최종 결정: 지금부터 기존 Sol을 주력 운영·개발 엔진으로 발전시킨다. Claude 및 ChatGPT 보조 엔진의 성공·실패·미완료 기능, 소스·APK·복구·검증 자료는 삭제하지 않고 역사 자료로 보존한다. 이 문서는 현재 AI 개발 범위의 통합 색인 및 단계별 회고이며, 기존 원장 원문은 그대로 유지한다. 기록 없는 시각/실행 결과를 추측하지 않는다. 새 Sol 개발 과제는 사용자 요구를 기준으로 시작하며, Claude/ChatGPT 추가 실험을 선행 조건으로 강제하지 않는다.

## 1. 현재 실제 운영 기준 (최신)
| 대상 | 확정 상태 |
|---|---|
| Sol | 기존 정상 작동 자동학습, 사용자가 지정한 주력. 현재 앱의 기존 기능·계정·인증·기록·학습카드 유지. 이번 문서 변경은 기기의 실제 엔진 설정을 바꾸지 않는다. |
| Claude 유료 무인 | R821 및 R823 실제 1건씩 총 2회 저장 성공. 기존 공식 Code routine /fire 및 MOA Universal MCP/로컬 저장 경로 보존. 다건 및 잠금·재시작 별도 검증 미완료. |
| Claude 무료 반자동 | 서버/기기 통합 모의시험 성공, 실제 무료 계정/다건 저장 미검증. |
| ChatGPT 반자동 | R827 실기기 영상 2건 → 실제 JSON → 복붙 → 저장/읽기 검증 성공, 사용자 골든. R829 파일 선택/클립보드/전체 대기열 개선판 배포. 계정 Free 여부와 R829 신규 기능 실기기 미검증. |
| ChatGPT 일반 채팅 무인 및 Free 무인 | 공식 일반 프로젝트 실행/미디어/로컬 반환 권한 미확립. 예약 합성 시험이나 MCP 전송 성공을 무인 전체 성공으로 간주하지 않음. |
| 실제 최신 배포 | R829 published:true, SHA256 005e428b9ab91259cc356d5bc95b45e4972a7d697a66d52e7906d2b12b5edb92, 11209181 bytes. CI 47088844068 SUCCESS; job 144192471728 EXACT_PUBLIC_URL_AND_APK_VERIFIED 829 at 2026-12-03T10:44:26.5701803Z. |
| 최신 사용자 Golden | R827, SHA256 4859e31ce376ad688e9c9d27f91478d5264f986a533c381b2eb169792e564884, 11205085 bytes. 원본 소스/원본 APK 골든 브랜치 불변. R791 및 이전 골든도 역사 보존. |
| 긴급 복구 | R830 exact R827 payload, version만 변경. SHA256 de0a5bc7bf27023fcab70f5bc09522f0c8dfc014659ae0c59963d3166f20610f, 11205085 bytes. 자동 배포 금지. 이후 후보는 현재 코드보다 높은 원본서명 및 후보보다 높은 골든 복구 필요. |

## 2. 날짜별 개발 이력 (성공·실패·대응)
### 2026-11-27~28: 기존 Sol 보존 및 외부 학습 엔진 설계
- R759 등 역사 골든 및 기존 학습/음성/AI 배움 기능 → R791 설정 여백 수정 기준. 기존 솔 자동학습이 이미 작동하므로 새 보조 경로 추가가 목적이었음. R791 source 7753076254149895caea3eeef18f21ac70e802ea, SHA d0c13a6e5fe73e9a0e520858a99430981c71494f8e238beb907a53af38d1815a.
- Android AppFunctions 권한 검사 실기기: 설치된 ChatGPT에 cross-app 권한 없음, registry 0. Android 자체 제공자 및 ADB shell uid=2000 synthetic claim/submit 성공은 별도 증거. 로컬 shell uid=10539 혼동 → 페어링 포트가 아닌 연결 포트로 adb connect. 명령 잘림 → 완전한 JSON으로 재시도. 공개 권한 우회 금지.
- 7과목 full-card v1 SELF_TEST_ONLY (1001) 실패 → v2 private ephemeral capability, caller 진단 및 full schema 왕복 성공 (CI 46149055170). v3 격리 실제 IndexedDB 실기기 11/11 성공, 사진 byte hash/등록 범위/부분 카드/동시 쓰기/재개 보호. 실제 가족 생산 저장소 쓰기 또는 실제 AI 추론 시험 아님.
- R793 queue/lease/revoke/idempotency와 R791 complete779/completeGenerated811, MoaStudyCurated783 + normalize783, IndexedDB moa.study.cards.v771/cards를 공통 기반으로 재사용.
- R795 원본서명 및 인앱 CI 46151657859 성공, 실기기 등록 목록 174개 read-only 확인(83 사진/91 영상, 46 완료/3 부분/125 미생성, 당시 스냅샷). R796 exact R791 복구. 생산 데이터 쓰기 미검증.
- 실제 현재 ChatGPT 일반 채팅에서 비개인 텍스트 장면 7과목 생성/공식 GitHub 도구 반환 및 재조회 성공(3853c72f3e88b35cd042d14142b5a2c602893716, CI 46152682740). 실제 미디어·폰 직접 저장·무인·최고 사고 수준 증거는 아님.
### 2026-11-29: 예약 실행 및 일반 ChatGPT 직결 실험
- 최초 예약 시험 지연 및 get 404. 사용자 요청 run-now로 inline 카드 생성 성공했지만 background=false. 후속 독립 예약 1건/2차 및 5개 비개인 텍스트 작업 성공. 5건 결과 d3f78db49aae063f90b7aaa514a9b0492dad0c30, 35 subjects/90 discoveries, 표시 사용량 94%/85% 그대로이나 정밀 과금/effort/project context는 UNKNOWN. 실제 모아 데이터 접근·반환 증거가 아님. 반복 합성 실험 불필요.
- 기존 MOA Direct Learning MAX Site, USER/PRIVATE v1.0.0 플러그인, OAuth remote streamable-http 유지. 모바일 설치 표시 성공, @ 일반 채팅 도구 미노출, getConnectionCapabilities 실제 호출 불가. Site v1/v2/v3 게시 및 MCP 자체 검사 PASS(최종 10/10), plugin_id/등록 app mapping 미확인, /mcp 실제 인증 도구 호출 미증명. 1010/404/등록 미노출 원인을 단일 설정 탓으로 확정하지 않음. 동일 Site/플러그인 재생성·재설치 금지.
- ui/message active/new는 열린 UI 경로, 일반 프로젝트 무인 MAX/effort/종료 중 trigger 보장 없음. MCP Events Work/dots와 일반 채팅 별개. 외부 Sign in with ChatGPT 사용량 별도 적용 가능. 기존 Sol 자체는 직접 승인된 AI 호출/Android worker 구조임을 R795 DEX 및 R791 source에서 확인(Responses/Models API, OAuth refresh, autoModel781, backgroundTick785, pumpScoped783, existing save). 실제 모델 설정·effort·사용량은 검증 없이 단정하지 않음.
- Sol이 먼저 저장한 대기 결과 충돌 방어 7a7f1975bc3f2fb8454d9bc8e5e40987be094770, 11/11. 생성 전 등록 revision/동의/완료 카드 재검사 bfda39463395f8e1d8c62b9bb1f2f0997f35cfe0, 5/5 Node SQLite. 실제 생산 반영과 별개.
### 2026-11-30~12-02: 외부 MCP/기기 릴레이 통합과 인증·브리지 보완
- 원격 Cloudflare Worker 및 MOA Universal MCP 사용. 기존 연결/키 재사용. R799 실기기 '기기 연결 요청 실패' (178/180) 및 단일 peer 요청 슬롯 충돌 결함 → R801 relay 우선 큐, ID/만료·late ACK 검증, 오류 세분화, 저장 키 자동 재사용. 시험 8/8 +14/14. R802 exact R791. 동일 키 반복 요구 금지, Android Keystore AES/GCM, 비공개 Library 자료 및 verifier 검증만 허용.
- R807 단계 DEVICE_NOT_READY / LOCAL_ADAPTER_ERROR / R791_SCHEMA_REJECTED / LOCAL_WEBVIEW_RPC_TIMEOUT 흐름은 이전 Claude·ChatGPT 대화 기록과 feature/moa-r807-service-start-gate-20261202 보존. 각 오류 단일 원인·개별 버전 완전 성공은 이 문서에서 새로 확정하지 않음. R811 공통 엔진 source f39018f01b300bbb2d1f6ef6d3dfacc2b7c5c244, gallery 회귀 수정 branch fix/moa-r811-gallery-study-refresh-regression-20261202, R813 native DEX 동일 및 gallery 안정화, release HEAD d21b5ea8b6a65beba479046181ca3a2330a285c4. R813 외부 실제 업데이트 SHA 4865a50c8421f45781df2dac5fc3ac6b8180cc3596ae630d03d9393fa158863d. 일반 relay는 passive claim/submit/commit만, 모델 자동 트리거 아님. 1장 승인 팝업 제거만으로 무인화되지 않음.
- 12-02 Claude 공식 Code routine /fire 유료 지원 조사, 채팅 종류 routine 생성 및 실행 자체 성공이나 API 토큰 메뉴 없음; 공식 API 토큰 없는 401 음성 시험. 소유자가 웹 UI 새 작업→직접 설정(Code/API)으로 만들어야 함. 세션 시작과 실제 MCP 호출·저장은 구분.
- PR18 서버 autorun1, runId begin/end 상관·불확실 중복 fire 차단·epoch 동의·pilot cap. PR19 Android 실제 JVM 20/20, PR20 R815 후보, scope 승인 및 photo/video 지원. 운영 0.4.7 health 확인(CI 46864583717), 아직 당시 modelExecutionVerified false. 실제 실행 시 소유자 설정 사용, 토큰 원문 비기록.
### 2026-12-03: Claude 실제 무인 성공까지의 과정 (KST)
- 06시대 및 11:39: 공식 /fire + 서버 begin/end 상관 검증, probe_done. 두 번째 run 6f726ba6-ae73-41dd-8735-27eb886fbe95, 0건 lease/commit이 정상. 2회 probe 이후 반복 금지. 채팅으로 만든 routine에는 API 트리거 없음(13:21 반복 실패); 14:23 소유자 직접 설정으로 실제 학습 routine 생성/등록.
- R815 원본서명 APK 74c5972c972c0e6cf4b964c3ff4d3ec5676f0bb63b14a6988d87db8edfda90ce 및 R816 exact R791 복구. 런타임 파일 전달 ClientError → 기존 CI 산출물+공개 서명 블록 exact reconstruction, CI 46981765861, 공개 endpoint 성공. PR21 reusable release V2 main f84cea13edbe6f41f8d83d4c78a51a63f7c443a4. 기존 키 비공개, dry/publish 두 단계, 복구 별도.
- R815 실제 승인 STUDY_BRIDGE_QUEUE_TIMEOUT → R817 native foreground 별도 제어와 동의/epoch 유지. R817 배포 47029813657, 13:20 실제 승인/화면 복귀 및 LOCAL_ADAPTER_READY PASS. 서버 연결/AI 시작 미증명.
- 14:33~14:43 R817 서버 deviceConnected false, TRANSPORT_CONNECTED 잠깐/LOCAL_ADAPTER_READY 정체. R819 소켓 lifecycle, old run end 무시, 실제 pending 수, Claude 전용 retry, HTTP/WS 진단 및 hello/consent ACK. CI 47045927972, 23 checks. 15:00 AUTORUN_FIRED 실제 PASS, claim PASS, submit CONSENT_REQUIRED FAIL, commit0. 정확 거절 분기 미확정; background 전환 당시 발생.
- R821 같은 인증 소켓·유효 epoch에서 ACK 유지, 명시 철회와 일시 상태 분리, JS/native 단계 진단 및 worker 우선순위. CI 47048830050 (34 JVM/10 mock JS). **15:26~15:28 첫 실제 무인 저장 성공**: run 6fa90859-2448-4d0a-afc0-733d6e13b049, job 08a0b9e9-f69a-481b-bef0-2f3f8d91a3ca, localWriteVerified true, resultHash 0cf850fa1957b6d7180f1e1fb135b7a79583f669d6d4e9dbd146da96f2704cb9, 179/184→180/184. 14:56,15:17 실행 상세 결과 코드 미확인으로 보존.
- 15:33~15:36 등록 완료 자료 2개 정리 이후 IMAGE_UNAVAILABLE 반복(삭제가 원인인지 미증명), R821 첫 항목 실패 시 같은 항목 재시도. R823 목록 갱신·읽을 수 없는 항목 skip/단계 기록/backoff, fire 전 pre-read. CI 47052296273. **15:54~15:56 두 번째 실제 무인 저장 성공** run e11c2569-a191-4f84-984b-692b39622972, job 291f04a9-74f0-4c36-8186-573d426b45f6, localWriteVerified true, hash b7f65422ae0f53928664f121a6a5fa132c5fcf8d293c80e20171ed1d121d5e8a, 178/182→179/182, 사진 AI 배움 표시 확인. 영상 2건 IMAGE_UNAVAILABLE skip 실패 보존. R824 복구. Claude 원문 6장 및 Issue #17 참조.
- R825 Android/semi1 권한 분리 및 provider/epoch/window/lease 바인딩. Android 41/41 CI 47062893953, server mock 14/14 CI 47062915491. 정확 R823 DEX audit CI 47063338805/47064025723: MediaMetadataRetriever scaled frame→null Bitmap encode에서 IMAGE_UNAVAILABLE; null 하나가 전체 실패. fallback sync mode/제한 full frame/최소2샘플/단계 진단 R825 repair 11/11 CI 47065113022. 실제 Java + workerd cross 4 시나리오 (Claude auto 3/5, Claude semi 3, GPT semi5) 16 synthetic commits CI 47066277337. 이전 Maven429, const-string mismatch, fixture localWriteVerified:false 누락을 수정해 통과. 실제 AI/폰 미검증과 구분.
- PR23/24 병합 main 8fc83e66266700a7078e7e141c3c22231a10aec7, 29 unit/DO+11 workerd CI 47064994943. Claude 보고 운영 0.4.8, 기존 routine/토큰/설정 유지. 마지막 보고 pilot, cardsPerRun=1, attempts/confirmed=7/7, 일일 cap10 임시. 이후 실제 설정은 미확인. 과거 1/3 또는 5/5 제안은 승인·실제 계정 한도에 따라야 하고 지금은 후순위 보존. 서버를 이번 문서 작업으로 OFF했다고 주장하지 않음. R825/R826 signed CI 47067256837; 공개 47067669227 EXACT_PUBLIC_URL_AND_APK_VERIFIED 825. Claude 무료 실제 저장 및 다건·잠금·재시작은 미검증.
### 2026-12-03: ChatGPT 반자동의 실질적 해결
- 사용자 우선순위 전환: 기존 Sol 주력/ChatGPT 무료 자동·반자동 우선, Claude 보존. 공식 Free image/file 사용 가능, custom MCP full write Free 미확립. 일반 Chat 무인 자동 경로 없음으로 단정하지 않고 현재 권한 증거 미확립으로 관리. 일일 예약 지원 여부와 로컬 callback은 별개. 공식 quota/승인 준수.
- 수동 반환 kernel 7/7 CI 47071687172 (mock adapter); 단일 job lease, opaque ID/schema/consent/reconcile. 이어 R827 one-tap MCP 지원 계정 연결 승인 ACK 후 채팅 열기 5 tests CI 47077897234. MCP 권한 없는 Free fallback은 별도 native/JSON 경로로 실질 구현.
- R827 실제 앱: 1~3개 등록 미학습 photo/video, 실제 ordered frame contact sheet, Android ACTION_SEND + EXTRA_TEXT + 클립보드, 전송은 사용자. 반환 packetId/원본 SHA/범위/R791 full schema 검증 → 기존 guarded IndexedDB save 및 readback. 모의 native/AI + 실제 브라우저 16 assertions 성공, CI 47082899467 artifact 15706942047; R828 exact R791 역사 복구. 빌드 중 계약 placeholder, lambda shadowing, UTF16 string pool, Maven stall 수정. 원본서명 및 공개 CI 47083186248 성공.
- 실기기 영상 25741.mp4 및 25742.png 등: 2개 영상 각 3프레임 전달, ChatGPT 사진/문구 실제 자동 입력, 사용자가 전송, 3m48s 후 JSON 파일 응답. **기존 WebView 파일 선택 실패**, JSON 복붙 → 2건 저장 및 읽기 검증 완료, 실제 AI 배움 표출. Free 계정 여부와 프로세스 재시작 영속성은 별도. R827 사용자 골든 지정. 실제 사진·카드·packetId·토큰은 GitHub에 넣지 않음.
- R829 개선: 1/2/3/5/10/미처리 전체, 시작 시 전체 스냅샷/최대10항목+30프레임 분할/부분 결과/중복 보호/등록 해제 skip/새 등록은 다음 큐, explicit next batch. Android SAF ACTION_OPEN_DOCUMENT로 기존 파일 입력 우회, 선택된 URI만 읽기, UTF8 및 chunked transport, clipboard 사용자 버튼, 원래 paste fallback 유지. R827 성공 경로 변경 최소화, 234 non-Free DEX classes exact, 4 APK entries 변경. CI 47086987563 unsigned 15709216997; 15개 대기열/10개 첫 그룹/파일 chunk/실제 IndexedDB readback fixture PASS, CI 47088551466 signed 15708458400. R830 exact R827 recovery. V2 dry 47088714311, 공개 47088844068 SUCCESS. 실기기 신규 기능 아직 미검증.
- 사용자가 요청한 자동 Enter/download/return은 지원되는 공식 연동 없는 외부 앱 UI 자동 추출/권한 우회 대신 사용자 직접 전송/다운로드 + 로컬 파일/clipboard 연동으로 개선. 실제 무인 GPT의 완성으로 주장하지 않음.
- 현재 최종 사용자 결정: Sol 주력 개발로 복귀. 위 Claude/GPT 성과는 보조 엔진으로 보존하며, 재개 요청이 없는 한 추가 실험/계정·설정 변경·유료 실행 금지.

## 3. 원문 기록/재현 색인 (삭제 금지)
- [전체 프로젝트 WIP](MOA_WIP_CHECKPOINT_CURRENT.md) — 11월 초부터 전체 앱 개발 이력, 과거 Golden 및 기능 유지.
- [AppFunctions 영구 원장](MOA_APPFUNCTIONS_DEVELOPMENT_LEDGER_20261128.md) — 11/28~29 실제 실행·합성·실기기 상세.
- [기존 일반 Chat 직결 인수인계](MOA_DIRECT_LINK_ONLY_NEW_CHAT_20261129.md) — Site v1~3, plugin 상태, 권한 실패와 대응.
- [이전 MAX 최상위 지침](MOA_FINAL_READ_FIRST_EXECUTION_MAX_GATE_20261128.md) — 역사 목표와 안전 게이트.
- [기기키 재사용](MOA_PERMANENT_DEVICE_CREDENTIAL_REUSE_20261202.md) — R799/R801, 기존 인증 유지.
- [Claude 담당 원문, 고정 커밋](https://github.com/yooogillycloud123/family-journey-personal/blob/a4d7c910c67b6272780c42596e72ef2a51536b0f/experiments/moa-claude-autorun/STATUS_20261203_KO.md) — 실제 /fire, 2회 성공, 실패 원인/남은 문제, 설정 스냅샷, 과거 제안.
- [Claude PR18](https://github.com/yooogillycloud123/family-journey-personal/pull/18), [Android PR19](https://github.com/yooogillycloud123/family-journey-personal/pull/19), [R815 PR20](https://github.com/yooogillycloud123/family-journey-personal/pull/20), [release PR21](https://github.com/yooogillycloud123/family-journey-personal/pull/21), [Claude 원문 PR22](https://github.com/yooogillycloud123/family-journey-personal/pull/22), [서버 PR23](https://github.com/yooogillycloud123/family-journey-personal/pull/23), [wire PR24](https://github.com/yooogillycloud123/family-journey-personal/pull/24).
- [R825 통합 원문](MOA_R825_WIRE_INTEGRATION_CHECKPOINT_20261203.md) — exact DEX/실제 workerd/배포 근거.
- [ChatGPT Free 이전 우선순위/개발 원장](MOA_SOL_CHATGPT_FREE_PRIORITY_20261203.md) — 반환 kernel/one-tap/R827/R829 원문 및 검증.
- [R827 골든 잠금](MOA_R827_USER_GOLDEN_LOCK_20261203.md), [R791 역사 골든](MOA_R791_USER_GOLDEN_LOCK_20261128.md).
- [영구 UI 규격](MOA_PERMANENT_SETTINGS_UI_GOLDEN_CONTRACT_20261128.md), [영구 인앱 릴리즈 게이트](MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md), [V2 파이프라인](MOA_RELEASE_PIPELINE_V2_20261203.md), [현재 릴리즈 계획](release-plans/moa-release-v2.json).
- [R827 골든 source](https://github.com/yooogillycloud123/family-journey-personal/tree/golden/moa-r827-user-approved-20261203), [R827 골든 APK](https://github.com/yooogillycloud123/family-journey-personal/tree/golden/moa-r827-original-apk-20261203), [R829 개선 source](https://github.com/yooogillycloud123/family-journey-personal/tree/d9a1ab3ad3cde9775d82471ebf41a481186c94d9), [R829/R830 signed verify](https://github.com/yooogillycloud123/family-journey-personal/actions/runs/47088551466), [공개 업데이트 manifest](https://github.com/yooogillycloud123/family-journey-personal/blob/moa-update-channel/android/latest.json).
- Library /모아_프로젝트_근거_20261103/ 의 R827 libfile_8beef42868c88191a6ebc41080da9731, R829 libfile_5f33be211338819192fdffe73cac4a78, R830 libfile_56eed734a27c8191b33926fc0187546b. 기존 R791/R823/R825/R826 및 모든 과거 증거 원문 유지.
- Issue #17 기존 33개 협업 댓글 원문 색인(조회 반환 순서, 각 댓글의 날짜·시각·내용 자체가 근거; 사용자 데이터나 비밀을 추가 복제하지 않음).
1. [Issue #17 / 7337695224](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7337695224) — 실제 소스 대조 및 병렬 개발 담당 분리 (2026-12-02)
2. [Issue #17 / 7337865444](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7337865444) — 2026-12-02 — independent execution harness candidate (offline, not deployment)
3. [Issue #17 / 7337947466](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7337947466) — Claude 담당 P0 결과 — 공식 무인 실행 경로 확인·실계정 검증·릴레이 구현 (2026-12-02 16:xx KST, Claude)
4. [Issue #17 / 7338125664](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7338125664) — Android source progress (2026-12-02)
5. [Issue #17 / 7338262548](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7338262548) — Claude 진행 기록 (2026-12-02 16:4x KST) — PR #18 리뷰 반영, 실제 workerd 검증, 실증 준비
6. [Issue #17 / 7338607996](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7338607996) — Android PR #19 native source JVM gate SUCCESS: GitHub Actions run 46835444909, job 143302611171, exact native Java compilation and
7. [Issue #17 / 7338807628](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7338807628) — Claude 진행 (2026-12-02 17:0x KST)
8. [Issue #17 / 7340567122](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7340567122) — R815 actual APK assembly checkpoint — 2026-12-02 18:13 KST
9. [Issue #17 / 7343105522](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7343105522) — R815/R816 signed checkpoint — 2026-12-02
10. [Issue #17 / 7343799386](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7343799386) — Claude 실행 기록 (2026-12-02 20:1x KST) — probe 실증 직전 상태
11. [Issue #17 / 7358852504](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7358852504) — ✅ Claude 무인 실행 실증 성공 — 실제 토큰 `/fire` + 무인 세션 MCP 호출 상관 증거 (2026-12-03 06:06 KST, Claude)
12. [Issue #17 / 7359296238](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7359296238) — R815 in-app beta publication explicitly requested by owner after successful probe. Existing release channel still R813. Local cont
13. [Issue #17 / 7359951523](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7359951523) — R815 release transfer incident — precise boundary (2026-12-03)
14. [Issue #17 / 7360075791](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7360075791) — R815 release transport incident — resume exact signed APKs, do not rebuild
15. [Issue #17 / 7360411753](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7360411753) — 2026-12-03 R815 actual in-app publication SUCCESS (recovered without user upload)
16. [Issue #17 / 7360466518](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7360466518) — Permanent release v2 implemented and merged PR21 main f84cea13edbe6f41f8d83d4c78a51a63f7c443a4. Actual R815/R816 signed artifact d
17. [Issue #17 / 7365601008](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7365601008) — R815 physical test: consent queue timeout / Claude collaboration handoff (2026-12-03)
18. [Issue #17 / 7366874391](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7366874391) — 2026-12-03 R817 candidate signed and second Claude probe verified from owner report
19. [Issue #17 / 7367587452](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7367587452) — R817 physical consent test PASS (2026-12-03, owner video/screenshot 13:20 KST)
20. [Issue #17 / 7368894735](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7368894735) — R817 source audit / learning routine handoff (owner report 14:30 KST, 2026-12-03)
21. [Issue #17 / 7369312502](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7369312502) — R819 relay lifecycle repair (2026-12-03)
22. [Issue #17 / 7369386065](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7369386065) — R819 device fire PASS — owner video/screenshot 2026-12-03 15:00 KST
23. [Issue #17 / 7369723103](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7369723103) — R821 — R819 actual claim PASS, submit consent denial repair
24. [Issue #17 / 7370236392](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7370236392) — R821 first actual commit PASS; R823 per-item unreadable media recovery (2026-12-03)
25. [Issue #17 / 7370739620](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7370739620) — 2026-12-03 Claude 정리 — 진행 기록·성공/실패 원인·유료 무인/무료 반자동 설계
26. [Issue #17 / 7371319308](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7371319308) — R825 Claude 서버 담당 — 0.4.8 후보: 무인(runId)/반자동 창 권한 분리 + 3·5장 중복 없는 집계 (2026-12-03)
27. [Issue #17 / 7371385431](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7371385431) — R825 continuation checkpoint (2026-12-03 16:44 KST)
28. [Issue #17 / 7371779692](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7371779692) — R825 continuation checkpoint (2026-12-03 17:03 KST): actual Android changes + rebuilt unsigned APK, and isolated server compatibil
29. [Issue #17 / 7371817820](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7371817820) — Additional completed step: exact published R823 hash-verified classes27.dex media reader audit CI 47063338805 SUCCESS, artifact 15
30. [Issue #17 / 7372117538](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7372117538) — R825 서버 통합 완료 보고 (Claude, 2026-12-03 17:40 KST) — PR #24를 PR #23에 통합, 실제 workerd 검증 PASS, 운영 배포 전
31. [Issue #17 / 7372337691](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7372337691) — 0.4.8 운영 배포 완료 (소유자 승인, 2026-12-03 17:20 KST)
32. [Issue #17 / 7372530351](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7372530351) — R825 one-cycle signed beta: null-frame repair CI 47065113022 PASS; actual Java/workerd cross integration CI 47066277337 PASS (16 s
33. [Issue #17 / 7372720509](https://github.com/yooogillycloud123/family-journey-personal/issues/17#issuecomment-7372720509) — 2026-12-03 마감 정리 (Claude, 17:45 KST) — 다음 대화는 여기서 시작

## 4. 앞으로 Sol 개발을 위한 규칙
1. 기존 Sol 작동 원리, 인증/로그인, 학습 저장소 및 7과목 스키마부터 확인한다. 별도 MCP/Claude 작업을 선행 조건으로 요구하지 않는다. 실제 사용자 설정을 강제로 변경하거나 다른 엔진으로 자동 fallback 하지 않는다.
2. 향후 개선은 사용자 요청에 따라 기능/학습 품질, 처리 효율·대기열, 음성/기존 UI 및 저장 안정성, 정상 한도 내 실행을 각각 검증한다. 이들은 발전 방향 후보이며 아직 새 구현 지시나 모델 변경 승인이 아님.
3. 이미 성공한 미디어 전송, 예약 프로브, 합성 저장소 시험 반복 금지. 재현이 필요한 구체적 회귀에만 최소 시험. 실제 계정/모델/비용은 evidence로 구분. 기존 승인 범위, 정상 한도 및 추가 과금 금지 유지.
4. R827 Golden/R791 등 역사 골든, R829 실제 release, R830 recovery 유지. 새 후보가 R830보다 높으면 더 높은 exact golden recovery 별도 작성. 원본 signer, 동일 package, 정확 해시, CI, V2 dry/공개 gate, 실기기 범위 명시. 기존 데이터를 삭제/초기화하지 않는다.
5. 앞으로 모든 작업은 날짜·원인(확정/가설 분리)·해결·소스 SHA·APK hash/CI·검증 종류·사용자 결과·미해결·복구 지점 추가 기록. 현재 통합 문서는 접근 가능한 원문과 협업 기록의 색인이지 모든 과거 대화의 완전한 원문 복제나 검증되지 않은 성공 보장이 아니다. 누락된 과거 실행 세부 기록이 발견되면 append-only로 추가한다.
