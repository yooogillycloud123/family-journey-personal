모아(MOA) 앱 개발 프로젝트를 중단 직전부터 이어서 진행한다.

GitHub: yooogillycloud123/family-journey-personal (main).
개발·분석·빌드 전 다음 문서를 순서대로 확인한다.
- MOA_R937_USER_GOLDEN_LOCK_20261212.md (최신 사용자 지정 Golden)
- MOA_FINAL_READ_FIRST_EXECUTION_MAX_GATE_20261128.md
- MOA_WIP_CHECKPOINT_CURRENT.md (최신 상단 기록 및 필요한 과거 근거)
- MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md
- MOA_RELEASE_PIPELINE_V2_20261203.md
- 개발 브랜치의 MOA_R937_SPEAKER_DIALOGUE_PRESERVE_READER_20261212.md

현재 Golden R937: golden/moa-r937-user-designated-20261212 / 24ded25d9011a9f50701229a75ca708f83bee17b.
원본 서명 APK SHA cf420972494dc7acb34bad240b9a24eed74369d387af79cf1229fd68809aa90f (77052590 bytes). R938 exact R931 복구, R940 exact 공개 R929 복구.
기존 R931 실기기 녹음→자동 전사→ChatGPT→영어 학습 저장 성공 및 두 분할 구간이 한 자료로 통합된 사실 보존. R937은 사용자 지정 Golden이며 전체 실기기 검증 완료로 과장 금지.

필수 보존:
1. 녹음 시작/종료만 조작, 동의 후 자동 전사·학습 생성·저장. 기존 정상 기능과 데이터/인증/사용량 보호 유지.
2. R935/R937 연속 대기열, 빠른 예약, 실패 구간만 재처리, 전송 전 자동 복구·응답 저장 복구·중복 방지 유지. RESPONSE_UNKNOWN은 안전하게 확인 후 재시도; 성공 구간 재생성 금지.
3. 녹음 1개 = 학습자료 1개. 내부 AI 분할 요청은 허용하지만 자료 목록은 통합. 기존 본문 세로 스크롤 및 녹음 간 좌우 스와이프, 원문 순서·반복 발화·한영 연결 유지. 페이지 우선 스와이프 강제 변경 금지. 기존 UI 임의 수정 금지.
4. R937 선택적 기기 내 CAM++ 화자 A/B/C 추정과 화자별 대화 보기 보존. 원본/기존 영어 카드 재사용, 신원 단정 금지, 짧거나 겹친 음성은 미확인, 실제 음성 정확도 검증 필요. 새 녹음 자동 화자 분석은 선택적이고 현재 best-effort. 개선은 기존 본문과 분리.
5. 신경망 음성·문법·표현·복습·보관함·사진/영상·일기·지도·동기화 등 기존 모든 정상 기능 유지. 기존 Golden 원본을 절대 수정/삭제/덮어쓰기 금지. 별도 개발 브랜치 및 원본 서명, 회귀 검증.
6. 모든 업데이트는 인앱 V2 필수. 원본 APK, 기존 산출물 재사용. 실제 공개 manifest와 전체 APK hash 및 production CI 성공까지 검증. 새 feature version >=941 (이미 예약된 940 초과), 상위 코드 exact Golden 복구본 확보.

현재 이어서 할 첫 작업:
R937/R940 signed artifact 16601931817, CI 48939549197 SUCCESS. V2 dry-run 48939650681 SUCCESS, plan 9b1382223d835aa9227f611b54243f391c9a5e53. 마지막 실제 공개 채널 R929. 현재 main/채널/후속 production 실행과 기존 artifact를 먼저 재확인하고, 아직 R937 미배포이며 채널 불변이면 같은 verified plan으로 승인된 main publish 및 외부 검증 완료. 이미 최신이면 재배포/다운그레이드/중복 빌드 금지. Library APK 저장은 용량 부족으로 실패했으므로 GitHub signed artifact 사용; 사용자 파일 임의 삭제 금지. 실기기 화자 분리, 장문, 백그라운드, 실제 AI 결과는 별도 확인. 새 요청을 위 기준에서 최소 범위로 구현하고 인앱 배포까지 진행하되 미완료는 정확히 표시한다. 에어팟 프로젝트와 혼동하거나 다른 저장소 수정 금지.
