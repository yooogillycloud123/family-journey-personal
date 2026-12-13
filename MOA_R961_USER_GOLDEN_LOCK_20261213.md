# MOA R961 사용자 지정 Golden — 2026-12-13 KST
## 사용자 지정 및 불변 기준
2026-12-13 16:31 KST 사용자 명시: "오케이 이 버전을 골든으로 기록하고 기존 지핌들 누락하거나 하지말고 정리해놓자". R961을 최신 사용자 지정 Golden으로 고정한다. R951, R937, R827, R791 및 모든 역사적 Golden/원본 APK/지침/검증 이력은 수정·삭제·덮어쓰기 금지. 사용자 지정은 모든 실기기 시나리오 및 실제 GPU/AI 응답 검증 완료를 의미하지 않는다.
- Golden branch: golden/moa-r961-user-designated-20261213
- Golden commit: f02d728788a898943c473ec3c4ab8ddfb1ccb4bf (원본 서명 검증 및 QA 포함)
- 정확한 APK 빌드 소스: b62d20c68531646067b72e05a8faec6a667390e2
- 원본 APK: MOA_R961_QUIET_VOICE_SHELF_CARDS_ORIGINAL_SIGNED.apk
- bytes: 77201598
- SHA256: 18df7e153a41aa66e60bd07bdfbd050c964bebaadda98d4faa532fd688b8d047
- 원본 인증서 SHA256: 5a86862beacac780a83729f3c01584d6d0ea5be88cf51827cb0b257d9caa0f15
- Build 49055947371 SUCCESS, exact DEX 49056012514 SUCCESS (artifact 16652210028), original signature 49056171655 SUCCESS (artifact 16651378495), V2 dry-run 49056256109 SUCCESS, production 49069983285 validate/publish SUCCESS.
- production plan a526c45e48750cd5aa0255fd02446cf19670b989. Active channel final commit cd96a96c4f3fcee8c975b95c6a4b5e126f0e6c2c. Exact/nonce/immutable public manifest HTTP 200 version 961, full public APK HTTP 200 exact bytes/SHA confirmed 2026-12-13 14:15:42 KST. Evidence: moa-update-channel:android/verification/r961-public-endpoint-v2.json, APK content commit 6f5c3a4280d1026734d8cd9cb5d4b0a052365415 path android/releases/moa-r961.apk. CI artifact expires 2027-03-13; exact Git APK commit retained as enduring source; never substitute rebuilt/re-signed bytes.
- R962 exact R959 recovery only, not R961 recovery: MOA_R962_EXACT_R959_RECOVERY_ORIGINAL_SIGNED.apk, 77197402 bytes, SHA256 e27cbb2ec184523ba81f28d637b81d7873646117b222bd585660cc837d37d604. archive/moa-r962-verified-recovery commit 7d09fbf56f2135029f29ecc1201fcd383846953d. Not active. Next candidate >=963, its higher-code exact recovery must restore R961 Golden payload, not R959. No new build/release for Golden designation alone.
## 영구 보존 기능 및 지침 (누적 적용, 기존 원문 우선)
- R951: 잠금화면/Good Lock/빠른 설정/알림/위젯/바로가기 녹음, 기존 카메라 바로기록, 연속 저장/자동 한국어 전사/ChatGPT 학습, 1녹음=1학습자료, 전체 발화 순서와 반복 유지, 내부 요청 분할과 실제 자료 분리 구분, 세로 학습 및 녹음간 좌우 관성 스와이프, 기기내 화자 분리, 대화 학습, 녹음 전체/개별 발화 사진영상 연결/시간 추천/연결 갤러리, 일기/네이티브 갤러리 녹음 심볼 및 기존 AI 책 심볼, deck 자식 1개 및 row 자식 8개 계약, 신규 심볼 독립 영역, 기존 일기/지도/동기화/미디어/7과목/음성/단어장/학습 보관함 전 기능.
- R953: 전송 전 5초/15초/45초/2분/5분/15분 최대 6회 안전 자동 재시도, 동일 작업 ID·기존 전사 재사용, 초기화 대기 20초, 실패 WebView 정리, 앱 재실행/백그라운드 복구. 전송 후 응답 미확인 별도 사전 동의 시 2분 후 최대 1회만, 계정/동의 재검증·철회 즉시 차단, 기존 성공/저장 건 재전송 금지, 확보된 응답 로컬 저장 복구, 무한 재시도/중복 방지. 실제 provider 장애 해결 단정 금지.
- R955/R957: 기존 관성 엔진 유지, 헤더/버튼/본문 레이아웃 일치, 제목 영역 일정, 인접 화면 준비, 하단 위치·음성 상태 높이 고정, 관성 이동 중 중앙 자료 기준 페이지 번호 갱신, 앱 내부 종료 후 기존 메인 복귀, 외부 잠금/제스처 경로 및 앱 미실행 시 강제 실행 금지. 실제 물리 프레임/잠금화면은 별도 확인.
- 표현·문법: 반드시 MOA_LIFE_ENGLISH_EXPRESSION_GRAMMAR_PERMANENT_GATE_20261213.md 전체 준수. 실제 발화 기반 새 표현/문법을 의미 있는 녹음 전체에서 충분히 선별, 정확한 source anchor/영어 패턴/한국어 문맥 뜻/사용법/구조/뉘앙스/새 예문과 번역/말하기 연습/정답과 번역. 기존 초록 카드, 원문·예문·정답 듣기 및 개별 저장 유지. 기존 17개+6개 오프라인 보조 규칙만으로 완전하다고 하지 말 것. 상세 누락을 정상 전체 완료로 숨기지 말고 본문은 보존. 신규 CLOUD 구조화 lessons 생성/검증/저장 연결 유지. 과거 전체 AI 상세 보완, 누락 자동 복구, LOCAL/SHARE 동등 계약은 미완료.
- R957/R959: 분석 대기/오늘 표현/복습 대기/AI 대기/AI 생성·저장 중/확인 필요 6개 통계, 완료/상세보완 2개 요약, 실제 목록 및 개별 녹음 오류/전사/표현·문법/복습 연결. 숫자와 동일 조회 기준, 녹음당 한 건, 내부 조각 중복 금지, 조회만으로 자동 재전송/데이터 변경 금지, 빈 목록/새로고침 유지.
- R959/R961: 본문·원문·예문·정답·단어·복습·보관함 기존 공유 Kokoro 음성 경로와 선택 발화자/설정 보존. 일반 모델 토스트 기본 OFF, 음성 선택 메뉴 ON/OFF 저장, 상단 모델/발화자 표시 및 실제 오류/CPU 전환 알림 유지. 선택된 GPU 모델 표시와 실제 GPU 가속 검증 구분. 실제 합성/발화자 일치 확인 필요.
- R961: 오늘 표현/복습 상세에서 기존 내 학습 보관함→회화 표현에 직접 저장, 영어+한국어 동일 자료 중복 방지, 원문/번역/문어체/패턴/상세 lessons/연습/정답 구조 보존, 기존 리뷰 일정과 원자료 변경 금지, 보관함에서 동일 음성 및 상세 다시보기. 모든 통계 목록의 독립 둥근 테두리·여백 및 상세 파트 구분, 확인 필요 시 구분 스타일, 개별 클릭/새로고침 유지.
- 기존 Sol/ChatGPT/Claude 및 사진·영상 학습 범위·계정/인증·데이터/설정·사용량 관련 모든 기존 영구 지침 유지. 임의 추가 API 과금, 계정 변경, 승인 없는 재전송, 키 노출, 자료 삭제 금지. MOA와 AA 프로젝트 혼동 금지.
## 재개 전 필독 (이 목록은 기존 지침을 삭제하거나 대체하지 않음)
1. 본 문서 및 MOA_R961_QUIET_VOICE_SHELF_CARDS_CHECKPOINT_20261213.md
2. MOA_FINAL_READ_FIRST_EXECUTION_MAX_GATE_20261128.md 및 MOA_WIP_CHECKPOINT_CURRENT.md 최신 머리말과 해당 참조 원문 전체
3. MOA_MYVOICE_PERMANENT_PIPELINE_20261210.md, MOA_LIFE_ENGLISH_EXPRESSION_GRAMMAR_PERMANENT_GATE_20261213.md
4. MOA_R951_USER_GOLDEN_LOCK_20261212.md, MOA_R951_GALLERY_OWNER_SAFE_CHECKPOINT_20261212.md, MOA_R953_AUTO_RECOVERY_CHECKPOINT_20261212.md, MOA_R955_STABLE_READER_SWIPE_CHECKPOINT_20261213.md, MOA_R957_DETAIL_DASHBOARD_SWIPE_CHECKPOINT_20261213.md, MOA_R959_DASHBOARD_NEURAL_CHECKPOINT_20261213.md
5. MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md, MOA_RELEASE_PIPELINE_V2_20261203.md, 기존 UI/인증/설정/학습 설계 지침 및 역사적 Golden.
## 다음 개발 및 검증
R963 이상 별도 lab 브랜치, R961 원본/Golden 브랜치 수정 금지. 실제 최신 main/channel/Library/runtime/APK/DEX/CI 먼저 확인, 완료 작업 반복 금지. 우선 신규 요청, 상세 표현·문법 실제 생성 품질과 누락 안전 보완, 기존 자료 선택적 AI 상세 보완(원문 보존/동의/중복/사용량), LOCAL/SHARE 계약 동등화, 삼성 실제 GPU 합성·팝업·보관함·목록/스와이프/녹음 백그라운드 회귀. 실제 DEX/원본 인증서/상위 exact R961 recovery/V2 dry-run/production CI/정확 공개 manifest 및 전체 APK 다운로드 SHA 일치 전 인앱 배포 완료 선언 금지. 기존 사용자에게 재설치/수동 업로드/불필요한 반복 작업 요구 금지. Library 용량 부족 시 Git 검증 원본 활용, 기존 자료 임의 삭제 금지. 실기기/실제 provider/합성 fixture 구분, 미완료 기록 유지.

## 원본 APK 별도 보존 브랜치
archive/moa-r961-original-signed-golden-20261213 → 6f5c3a4280d1026734d8cd9cb5d4b0a052365415, android/releases/moa-r961.apk. 공개 검증된 동일 커밋을 별도 참조하여 CI artifact 보관 기간 만료 및 추후 운영 채널 변경과 분리한다. Golden/보존 브랜치 이동·삭제 금지 개발 지침이며 GitHub 서버 측 branch protection 설정은 이 작업에서 변경하거나 검증하지 않았다.
