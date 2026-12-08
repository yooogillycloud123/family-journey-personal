> **2026-12-08 최신 My Voice 서명/V2 사전검증 재개:** [최신 재개 기록](MOA_MY_VOICE_R867_RESUME_20261208.md) 최상단 필독. 기존 R867 소스 c3078b5에서 원본 서명된 LAB R867 (84,270,210 B, SHA 4142739e18529f2823d6e7c088372097438217ce1ff61bb68fe54bba0394d739) 및 exact R855 R868 복구 (43,908,082 B, SHA b55b95f4852f3f526fae3d664760308087dc53ba25ea2efe59ff6056919656d3) 검증 성공. 서명 CI 48060686346 / artifact 16168410772, V2 publish:false dry-run CI 48060892418 / artifact 16167661590 SUCCESS, Library signed lab checkpoint 보존. 실제 채널 R865 유지. 실기기/Plus 비용/학습 DB/라이선스 검증 남음. 서명키 공개·정식 배포 금지, 기존 골든과 AA 보호. 다음 작업은 이 서명된 쌍부터 재개하고, 변경 없는 반복 빌드 금지.

> **2026-12-08 최신 My Voice R867 갱신:** [최신 재개 기록](MOA_MY_VOICE_R867_RESUME_20261208.md) 최상단 필독. 최신 host source c3078b5f463d5e9564af016b07ee9a12cbe47c4c / host CI 48055625760 SUCCESS / 내부 CI 48055625911 SUCCESS / artifact 16164323870 / 미서명 APK CI SHA256 7f033ee97e5177a55ff6cbb60fb8646c3275d30b4cda82f8fc58e88bba6fa1d5. 화자 등록 세대 무효화, 빈 후보 제외 및 UI 승인 초기화 수정. 실제 CAM++ Linux 공개 음성 CI 48055770672 SUCCESS, artifact 16164388908, 동일 화자 평균 .824, 타화자 .194/.016, 제한 표본 기준 통과. 실제 기기/한국어/중첩 발화/Plus 비용 및 학습 통합/서명/V2는 여전히 미완료. 새 ZIP 다운로드 성공이나 로컬 독립 검사는 container 오류로 미완료. R865 배포/R855 골든/R866 복구 유지, AA 무변경. 다음 재개는 최신 16164323870에서 진행.

> **2026-12-08 최신 My Voice R867 재개:** [최신 재개 기록](MOA_MY_VOICE_R867_RESUME_20261208.md) 최상단 필독. 최신 source 3c84721b13cce9cfe1aa2a1c0515b7ec71d2f93d / CI 48030192192 SUCCESS / artifact 16153836628 / 실제 미서명 APK 84,249,192 bytes SHA256 8c2d64da385584edc9a03582900379665cbf6cab326a169b84ef3ecf7fbfc299. VAD 실제 Linux 공개 음성 추론 0/4 PASS, 재부팅 예약 코드, 실제 sherpa/CAM++ 등록/암호화/발화 후보 점수/UI 통합, 기존 186개 파일·3099개 클래스 보존, 신규 123개, 16KB/payload/실제 ZIP·APK 해시 PASS. 화자 실제 정확도/갤럭시/Plus 비용/통합 학습/서명/V2 미검증. R865 배포 유지/R855·R866 보호/AA 무변경. 내부 CI 48030192119 마지막 조회 진행 중. 이전 85ac8d7 대신 최신 성공 artifact부터 이어서 진행하고 미검증 후보 배포 금지.

> **최신 갱신 2026-12-08:** 이전 f6abbfa 대신 lab/moa-my-voice-plus-20261207 최신 85ac8d7e361c66faec74414b7f619482e91f0b64 / host CI 48022028427 SUCCESS / 내부 CI 48022028370 SUCCESS / artifact 16149084930 / unsigned APK CI SHA e1ffa7ef55712c9a21d5d70c9d96b0e3a1ece88e7f03fa0f659d43cedc29bd58부터 재개한다. 자동 수집 승인·폴더 권한 gate 및 모델 다운로드/이어받기/SHA 개선 구현. 여전히 R865 배포 유지, R855/R866 보존, 화자 식별·실기기·Plus 비용·학습 통합·원본 서명/V2 미완료. 상세 최신 상태는 MOA_MY_VOICE_R867_RESUME_20261208.md 최상단. 이전 artifact는 보존용이며 반복 빌드 불필요.

# 새 채팅 재개 프롬프트 — MOA My Voice (2026-12-08)

기존 모아(MOA) 생활 음성 영어학습 개발을 중단 직전 단계에서 이어서 실제 구현·검증·APK·인앱 업데이트까지 진행해. 설명이나 설계만 반복하지 말고 실제 작업과 결과를 제공해.

GitHub: yooogillycloud123/family-journey-personal
main의 MOA_FINAL_READ_FIRST_EXECUTION_MAX_GATE_20261128.md, MOA_MY_VOICE_R867_RESUME_20261208.md, MOA_PERMANENT_INAPP_UPDATE_RELEASE_GATE_20261126.md, MOA_RELEASE_PIPELINE_V2_20261203.md 및 기존 Life English 학습 지침을 먼저 읽어. 최신 Library/runtime/APK/DEX/CI/배포 manifest부터 재확인. 이미 완료한 분석과 빌드를 반복하지 마.

현재 확인된 재개점: lab/moa-my-voice-plus-20261207 / f6abbfaa297a07fa7266d18d5c950b82d80f1010 / 성공 CI 48010492502 / artifact 16144223922. R867 unsigned APK 57778675 bytes SHA256 d2191cb8de398d09abf5f00d7345cb9783cf90b74e2700966d6b24940815d48e. 기존 186개 파일, 3099개 클래스 보존, 기존 진입 클래스 1개 변경, 신규 96개 클래스, 16KB ELF 및 payload PASS. 실제 기기 및 원본 서명 미검증. 현재 실제 정식 배포 R865, R855 Golden 및 R866 recovery 보존. R867은 미배포 후보이며 설치용 아님.

최종 목표: 기존 모아 안에서 생활 녹음 ON/OFF, 화면 OFF 장시간 수집, 삼성 녹음폴더 자동 수집, 무료 오프라인 한국어 음성 인식, 본인 발화 자동 식별, 개인정보 보호, 기존 ChatGPT Plus 공식 인증과 허용량 내 자동 영어 학습자료 생성, 자연스러운 미국식 회화·문어체 분리·청크/동사/문장구조·질문답변·TTS·복습·중복 방지, 기존 Life English 통합. 추가 유료 API나 구독 금지, 크레딧 자동 사용 금지. 실패 시 작업 보존, 유료 경로로 전환 금지. 동의받은 생활 대화만 녹음, 업무/민원/통화 제외. 본인 발화 검증 전 외부 전송 금지.

남은 실제 작업: 화자 등록/검증/VAD와 한국어 실제 음성 테스트, 무료 모델 다운로드 및 장시간 안정성, 자동 수집/전사/대기열/재부팅/삭제 안정화, 공식 Plus 실제 사용자 인증과 비용 설정 및 E2E 검증, 기존 학습자료 통합과 기존 기능 회귀 테스트, 원본 서명 및 상위 복구본, V2 dry-run→정식 배포→실제 앱 exact manifest/전체 APK 외부 검증. 완료하지 않은 기능이나 실기기 시험을 성공으로 표시하지 마. 키/토큰/개인자료는 공개 저장소에 절대 올리지 마. 최신 검증 산출물이 남아 있다면 그곳부터 이어서 수정해. 기존 모아의 정상 기능·자료·Sol/MAX·원본 서명·인앱 업데이트·골든을 유지하고 에어팟 안드로이드에는 변경하지 마.
