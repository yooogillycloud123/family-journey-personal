# MOA R1005 — 시각 학습 및 설정 구조 통합 (2026-12-16 KST)
## 재개 및 사용자 확정 방향
R1003 실제 배포 기준(51d5368cf5ce6abeb68b6364529e66455760c4b4f043a90eacea775e56659755, 84631256 bytes)에서 재개. R961 등 사용자가 확정한 Golden 및 모든 역사적 Golden, R1003 회화/상세 오류 분리, 기존 7과목, 원본 데이터, AA는 불변. 기존 V4 및 V2 계약 전부 유지. 영상 28067.mp4 사용자 실사용 피드백: 독립 이미지 학습은 긴 텍스트와 버튼 나열, 녹음 설정/학습 도구 중복, 설명 없는 옵션, 개념 검색 결과 갱신 불편. 영상의 개념 216/등록 의미 12/미검토 자료 203은 각각 다른 지표이며 자동 검증/숙달 성과가 아니다. 이번에 첨부된 47p 영어학습.pdf의 인칭 변화, 점·선·공간, 시제 기준점, 질문 및 조각 문장 확장을 UI 개선의 참조로 사용. 기존 두 번째 76p 참고자료의 원문 재검토는 이번 작업에서 완료하지 못함.
## 실제 소스와 변경 범위
- 정확한 branch lab/moa-r1005-visual-study-settings-20261216, build commit 7c1533087b88d65126c565472943c26da87dfc17, CI 49761430288 SUCCESS.
- StudyUi1005.java 재사용 UI 및 patch_r1005_settings.py / patch_r1005_learning.py: 빌드에서 R1003 정확한 원본 Java에 적용. 녹음 설정 상위 5개 영역 및 하위 설명, 중복 진입점 정리, 상위 복귀, 학습 도구 기존 18개 동작을 4개 영역으로 분류. QuickRecord943Controls의 불필요한 음성 비서 시험 설정 메뉴 노출 제거(기존 서비스 코드/녹음 유지).
- 독립 학습의 실전 회화, 개념 지도, 문장·문법, 어휘·복습, 외부 튜터 구분. 전체 사전/기존 항목 유지. 시제 실제 Canvas 시간선, 문법 조각 도식, 동사 변화/관점, 한 항목 선택/이전·다음, 직접 말하기→정답 공개. 개념 지도 실시간 검색 및 상단 제어·접힌 관리 기능. 생성된 표현·문법은 한 표현씩 이미지/예문 듣기/회상/필요시 상세 설명. 원문, 저장/검색/음성 콜백 유지.
- 이번 개선은 기존 생성 계약과 데이터를 실제로 학습하는 UI 구조 변경이다. 프롬프트만 추가한 작업이 아니지만, 새로운 모델이나 공급자 생성 품질이 개선됐다는 시험은 수행하지 않았다. 독립 학습의 예제/기존 자동 의미 처리 범위는 그대로이며, 모든 임의 개념의 신규 맞춤 도식과 전체 문법·어휘를 완성한 것이 아니다.
- pack_r1005.py: exact signed R1003 기반 candidate의 변경 ZIP entries는 AndroidManifest.xml과 classes28.dex만. 다른 모든 entry byte 일치 검증; R1006 recovery는 AndroidManifest.xml만 변경한 exact R1003. 원본 signer 동일. 비공개 signer 이전 없음.
## 증거
- Build 49761430288 SUCCESS / unsigned artifact 16980224286. 원본 서명 Android official verify 49762030159 SUCCESS / artifact 16981287984 / source 4bac0cbf4ff6600e1e7a5a4f15140d8e77f86671.
- R1005 MOA_R1005_VISUAL_STUDY_SETTINGS_ORIGINAL_SIGNED.apk / 84662744 bytes / SHA256 e6d817e62b7c6562f5886e98061cf22d4bcea7c9067a46d539baf40ad1f30897.
- R1006 MOA_R1006_EXACT_R1003_RECOVERY_ORIGINAL_SIGNED.apk / 84631252 bytes / SHA256 fecd7730e279b0652cd2a504abe57b6651962be2cafb4937f5e72ad21d6b5683. 자동 활성화 금지.
- Exact DEX isolated Android API 35 fixture 49762164670 SUCCESS: 기존 저장·간격 복습·메타데이터 privacy/merge·상세 오류 격리, 설정 parent, Canvas draw, 접기/펼치기, 항목 이동. 실제 전체 앱/갤럭시 조작 시험과 동일하지 않음.
- V2 dry-run 49762239608 실행 중. production 최종 성공 확인 전까지 운영 R1003 유지로 보고. 
## 남은 검증과 영구 UI 계약
- 새 설정/기능을 상위 목적별 기존 진입점으로 통합하고 설명·상태 제공. 동일 기능을 새 버튼으로 중복 추가하지 않음. 기본 화면에는 주요 행동과 현재 학습 한 개만, 상세 설명은 접기. 모든 기존 자료/의미/기능을 삭제 또는 인위적인 개수 제한하지 않음. 사용자의 원본, AI 예문, 가상 대화, 합성 음성 분리.
- 실제 Galaxy 폰/태블릿 전체 메뉴 탐색·권한·음성·혼용 발화·음향 평가, 전체 공급자 생성/회수/저장/학습 품질 및 모든 기존 7과목 회귀, 범용 신규 의미 확장/맞춤 도식/전체 어휘 문법/장기 숙달과 V4 전체 28개 검증표는 미완료. R1003 실제 모델 검증 증거는 그대로 보존하며 R1005 신규 실제 공급자 시험으로 간주 금지.
- 실제 최신 manifest 및 V2 production SUCCESS 확인 후 정확한 증거를 이 문서에 추가. 다음 작업은 실제 운영 및 사용자 승인 Golden 재확인 후 monotonic version. APK 데이터 초기화나 삭제 금지.

## 배포 재개 및 동일 versionCode 충돌 방지
- 선행 exact R1005 artifact 16981287984와 dry-run 49762239608 SUCCESS를 재사용한다. 사용자의 실제 인앱 배포 요청에 따라 main promotion plan commit 93c2525fdc20984accb1b5392d0b43c3a1491005, production run 49763687749 실행. 완료 전 운영 R1003이라고 보고하며 최종 manifest, 전체 APK 검증 및 production SUCCESS로 확정한다.
- 별도 동일 코드 R1005 structured 후보 branch lab/moa-r1005-structured-learning-ui-20261216 / build 5b417bbcbf853170c2b5434d514a24fdd761439d / CI 49762861351, 서명 49763334676, fixture 49763483080은 독립 후보로 보존하되 운영 publish 금지. 선행 검증된 exact R1005와 바이트가 다르므로 교체·혼용하지 않는다. 차기 새 기능은 실제 최신 채널 및 예약 코드를 확인하고 최소 R1007부터 진행.
- 실제 배포 대상으로 선택한 R1005는 시각/선택/접기 UI 및 설정 구조 개선이다. 별도 structured 후보의 프롬프트/연습 구현은 이 APK에 포함되지 않는다. 전체 공급자 생성 품질 신규 검증 및 신규 의미 맞춤 도식은 미완료.
