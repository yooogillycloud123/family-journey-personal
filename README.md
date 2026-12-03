# MOA Video MAX R001
독립 Android 앱 (com.moa.video). 기존 가족 모아 main 및 골든 APK를 변경하지 않는다. 독립 브랜치의 트리는 영상 앱 파일만 포함한다.
- 유튜브 공유 수신, 주소 정규화, 18종 분석 지시문, 결과 수동 가져오기, 로컬 보관, Markdown/PDF.
- ChatGPT 구독 사용은 수동 복사/붙여넣기 방식이며 자동 API 연결이 아니다.
- Gemini 직접 분석은 사용자 키 및 지원 모델 ID 필요. 실제 영상 분석 호출 미검증. API 비용/한도는 별개.
- Readray 코드/서버/인증 미사용. 원본 접근 불가 시 요약을 추측하지 않는다.
- 개인 링크, 키, 노트는 공개 저장소에 저장하지 않는다.
- APK는 CI debug 빌드. 실기기 설치/공유/저장/직접 분석 검증 전 릴리스로 간주하지 않는다.

## R002
- 읽기용 안전한 Markdown 소제목·목록·표 렌더링, 노트 검색, 결과 클립보드 가져오기, 한 번에 지시문 복사 후 ChatGPT 열기, Android 확인창 지원.
- 자동 채팅 전송 아님. 실제 영상 분석/API/실기기 검증은 별개. 디버그 서명은 빌드별 다를 수 있으므로 업데이트 호환성 보장 없음. 기존 노트를 먼저 내보낸다.

## R003
Gemini 채팅 수동 전달, API 모델 목록 조회, 복습 카드(Q/A), 선택 자료 비교 프롬프트, JSON 클립보드 백업/병합 복원, 미저장 입력 확인. 모델 목록은 영상 지원을 보증하지 않음. 실기기/실제 API 미검증. CI debug 서명은 빌드 간 동일성을 보증하지 않으므로 기존 설치 삭제 전에 백업하고 정식 업데이트 서명 체계 확보 필요.

## R004
Native verified UI channel uses HTTPS raw GitHub fixed branch, manifest schema 1, SHA-256, size limit, minNative, no redirects, atomic private storage, explicit approval and packaged rollback. Web asset updates preserve same origin and localStorage. This is integrity checking with trusted repository, not publisher cryptographic signature. Native APK updates still need stable signing; CI debug keys differ. R003 users must back up before reinstall. Added draft autosave, cleanup, section visuals, source timestamps, optional API autosave. API-free browser handoff remains manual; actual live API/Android device update not verified.

## R005 verified UI channel
UI-only update, staged in 2cb64c44c23bf61d3d1d80d01f8a05aeb6c7d891 and CI 47102709923 passed. Publish manifest and payload atomically; device checks SHA-256 before applying. R004 native APK required. Not verified on physical Android yet.

## SDK-only build fallback
Direct javac/d8/aapt2/zipalign/apksigner build avoids Gradle Maven HTTP 429. Optional GitHub Actions Secrets MOA_VIDEO_KEYSTORE_B64, MOA_VIDEO_KEYSTORE_PASSWORD, MOA_VIDEO_KEY_ALIAS, MOA_VIDEO_KEY_PASSWORD permit stable owner signing; no credentials committed. Without all configured this produces a test certificate, not a permanent APK signing channel.
