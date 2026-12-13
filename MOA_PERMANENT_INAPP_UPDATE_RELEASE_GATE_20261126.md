> **2026-12-12 최우선 사용자 지정 Golden R937:** 먼저 [MOA_R937_USER_GOLDEN_LOCK_20261212.md](MOA_R937_USER_GOLDEN_LOCK_20261212.md) 및 [새 채팅 이어가기](MOA_NEW_CHAT_RESUME_R937_GOLDEN_20261212.md)를 읽는다. R937 원본/골든 브랜치 수정 금지. R931 실기기 성공 근거와 R937 빌드·합성 fixture 검증을 분리. 녹음 1개=학습자료 1개, 기존 세로 스크롤 및 녹음 간 스와이프 유지, 강제 페이지 우선 금지, 연속 처리·실패 구간 복구와 선택적 기기 내 화자 학습 보존. V2 dry-run 48939650681 SUCCESS, 공개 R929 마지막 확인, R937 production 미확인. 기존 signed artifact 16601931817/plan 9b138222 재사용 후 actual publish gate 완료. 새 기능 >=941. Library APK 추가 저장 용량 부족, 기존 파일 삭제 금지. 아래 이전 Golden 및 역사 기록은 삭제하지 않고 보존한다.

> **2026-12-03 영구 강제 — 사용자 재요청: 변경된 인앱 업데이트 V2를 모든 신규 모아 설치본의 기본 전달 방식으로 사용한다.** 원본 서명 artifact → 고정 SHA/bytes/run/artifact → dry-run PASS → 승인 main publish → 실제 앱 exact manifest URL 및 전체 APK 다운로드 해시 검증 → production CI SUCCESS 확인 전에는 인앱 업데이트 완료 선언 금지. APK 파일만 제공하거나 사용자에게 수동 업로드·삭제·재설치 요구하지 않는다. 기존 정상 채널과 골든은 실패 시 그대로 유지한다. 반드시 [MOA_RELEASE_PIPELINE_V2_20261203.md](MOA_RELEASE_PIPELINE_V2_20261203.md)를 따른다. 실기기 결과와 배포 검증은 별도 기록한다.

## 2026-12-03 R831 actual in-app V2 publication — externally verified; owner reconfirmed mandatory gate
- Production V2 CI 47127069162 completed SUCCESS, publish job 144326560847. Log at 14:33:58 UTC: EXACT_PUBLIC_URL_AND_APK_VERIFIED 831; at 14:34:00 UTC: CHANNEL_PUBLISHED_AND_EXTERNALLY_VERIFIED 831 8885cee264715c22f28d127e7950596a9904cd7a. Verification artifact 15733691798. Actual manifest versionCode 831, published true, SHA256 f98b273754eec32df6f89c6eab8b5eb1fb975ab8bfe79b3a50267f2a4f76872b, 11241949 bytes. Exact app URL retained. R832 exact R827 recovery separately archived at ab0e198e6a16fc7c031a5edeafd91c5e07c1ac89, not active. R827 Golden unchanged. Physical device install/functional QA still pending.
- User reconfirmed the 2026-12-03 permanent artifact-first Release Pipeline V2 is mandatory for every new installable MOA release, including beta. Do not revert to manual APK-only delivery or mark completion before actual exact-public URL/full APK gate passes. Reuse signed artifact, dry-run, authorized main publish, verify exact manifest and full APK, record final CI evidence. If unfinished, explicitly label pending; resume same release plan instead of rebuilding. Direct APK link is secondary. No unnecessary user manual upload or reinstall. Next feature candidate >=833 and higher-code exact recovery; no AA changes.

# MOA 영구 필수 배포 Gate — 인앱 업데이트 누락 금지 (2026-11-26)

사용자가 2026-11-26 R727 직접 APK만 제공되어 R725에서 "현재 R725 · 최신 배포 버전입니다"라고 표시되는 오류를 지적하고 모든 후속 버전에 인앱 업데이트 배포를 의무화했다. **Golden 보존 규칙과 동일한 필수 단계**이며, 앱 제작 완료와 배포 완료는 별개다.

1. 모든 사용자 설치용 새 MOA APK(버그 수정/베타 포함)는 기존 원본 패키지 com.juhyeon.familyjournea, 원본 signer SHA256 5a86862beacac780a83729f3c01584d6d0ea5be88cf51827cb0b257d9caa0f15, 증가한 versionCode, 실제 설정 버전 표시를 확인한다. 기존 데이터/Golden 원본/서명키 보존. 서명 개인키 GitHub 금지.
2. 기존 실제 인앱 배포 채널 **moa-update-channel** 의 **android/latest.json** 과 **android/releases/moa-r<code>.apk** 를 사용한다. 새로운 배포 URL을 임의로 발명하지 않는다.
3. 로컬 서명한 정확한 APK를 staging으로 전달하고 GitHub Actions에서 SHA-256, byte length, git blob SHA, APK v2, signer, package, versionCode, ZIP integrity 검증 후 APK와 latest.json을 같은 커밋으로 원자적 활성화한다. 최신 활성 버전보다 낮거나 같은 code로 덮어쓰지 않는다. 실패하면 기존 정상 manifest 유지.
4. 실제 branch HEAD를 다시 읽어 latest.json의 published:true, versionCode, apkUrl, sha256, bytes, signer와 배포 APK tree blob을 확인하고 workflow SUCCESS 확인. APK만 전달하거나 staging commit만 완료한 상태에서 인앱 업데이트 완료라고 말하지 않는다. 사용자에게 설정의 기존 '모아 업데이트' 버튼으로 설치할 수 있게 해야 한다. 자동 설치/OS 확인 강제 우회는 요구가 아니며 Android 설치 승인 유지.
5. 긴급 복구 APK는 높은 code로 별도 보관하되 기본 인앱 최신 채널로 자동 활성화하지 않는다. 명시적 복구 요청 시에만 활성화한다. 베타는 실기기 PASS로 오인하지 않는다. Golden은 사용자가 승인하기 전 승격하지 않는다.
6. 결과 답변에는 인앱 배포 검증 상태, 실제 최신 버전, CI/커밋 근거, 직접 APK 대체 링크(가능할 때), 실기기 미검증을 명시한다. 배포 불가 시 정확한 실패 지점과 아직 Rxxx가 최신임을 공개한다. 새 채팅에서 이 파일을 읽기 전 신규 APK를 배포하지 않는다.
7. R725 실제 오류: 스마트폰 허브 시작 직후 TLS 보안 연결 실패/지문 검증·핸드셰이크 오류. R727 원본 서명 수정 후보 SHA256 133e53c10a6009518349d4dde79467e195444166e8ec9c462e78338415ac80bc, 10697156B, 19 host tests PASS, 실기기 PENDING. R728 exact-R725 recovery SHA256 671ef592285db6b22faf45ffb41f0c77aabcd2136a86cd54589c0c74ecaa50da, 자동 배포 금지. Library /에어팟안드로이드/MOA_R727_R728_20261126/. R727 배포 staging commit 50171f583320f94aa6804c7560cb56d16d8eb0f6; 실제 활성화는 branch/CI 재검증 필요.

## R727 실제 활성화 검증 완료 (2026-11-26)
- CI 45765680087 completed / success: https://github.com/yooogillycloud123/family-journey-personal/actions/runs/45765680087
- 배포 브랜치 HEAD bba3729f9f92366d2d2b9ace62047c2f428de75b, latest.json 실제 versionCode 727 / published true / SHA256 및 bytes 일치.
- 실제 android/releases/moa-r727.apk tree blob 8649d4c37e3536db3f368999db9d0cac1c356cb9, 10697156 bytes 일치. staging 제거 완료. R728 자동 활성화 없음. 기기 내 업데이트 UI 및 동기화 물리 검증은 아직 PENDING.

## R729 설정 기기등록 회귀 수정 배포 (2026-11-26)
- 사용자 태블릿 R727 설치 확인, 기기 동기화 메뉴 미표출로 QR 등록 진행 불가 보고. R729는 실제 R727 원본 APK에서 AndroidManifest.xml과 assets/web/moa-r711-mailbox.js만 변경, 178개 항목 및 26개 DEX 동일. 설정 DOM 늦은 생성/재생성 감시, 기존 등록 메뉴 접근, 수동/자동 선택 안내. 원본 서명 동일, APK v2 content digest/RSA, ZIP/DEX/alignment 로컬 검증 PASS. Galaxy 실기기 QR/동기화 미검증. 이번 브라우저 재검증 시 로컬 Chromium navigation policy ERR_BLOCKED_BY_ADMINISTRATOR.
- 원본 서명 APK R729 SHA256 4e9ce60ccaa4fd884729588ee5cacca945358390be7f2edcdbfeec2b7d0f1070, 10697484 bytes. GitHub 실제 활성화 commit f4cb52fec776472500b9ed2631d83d33c563938f, latest.json versionCode 729/published true, 실제 APK git blob 62cf299aa9b3bf02807a5be22194d71be5783ab5 확인. 워크플로우 성공 경로 활성화 커밋 확인, 별도 run ID/상태 미조회. R730 exact-R727 recovery SHA256 22df7194a4dec71a02c523b41ace704f6457078118649fc6c0b7120792324560, 자동 배포 제외. 두 APK Library /에어팟안드로이드/MOA_R729_R730_20261126/. 다음 설치 후보 >=731. R707 Golden immutable.

## 최우선 강제 Gate — 실제 앱 조회 경로 및 CDN 캐시까지 검증 (사용자 영구 지시, 2026-11-26)

R729 배포 커밋과 APK 검증 이후에도 사용자의 R727 스마트폰은 "현재 R727 · 최신 배포 버전입니다"라고 표시했다. **GitHub 저장소 내부 확인만으로 인앱 업데이트 완료라고 말하는 것을 금지한다.** R727/R729 APK의 실제 updater URL은 기존 raw.githubusercontent.com의 moa-update-channel/android/latest.json과 일치하며 요청별 URL 캐시 회피가 미구현이다. 외부 검증(2026-11-26 15:23:26 KST)은 exact URL/nonce/immutable commit URL 모두 HTTP 200, versionCode 729, APK 실제 다운로드 SHA256 일치, Cache-Control max-age=300을 확인했다. [실제 외부 응답 기록](https://github.com/yooogillycloud123/family-journey-personal/blob/moa-update-channel/android/verification/r729-public-endpoint.json). 사용자 기기 응답은 미확보이므로 CDN 캐시는 유력 원인이지 확정 원인이 아니다. R729의 사용자 실기기 인앱 설치/QR/동기화 PASS 미확인.

### 모든 후속 설치용 릴리스에 적용하는 필수 절차
1. **직전 실제 설치 APK**에서 updater 클래스/URL/JSON 스키마/버전 판정/다운로드 및 검증 경로를 추출하고 기존 성공 경로와 비교한다. 앱 내부 URL이 확인되지 않으면 배포 완료 선언 금지. 기존 URL/패키지/원본 서명/데이터/골든은 보존한다.
2. 원본 서명 신규 APK와 기존 채널 latest.json을 원자적으로 게시, CI SUCCESS 및 commit/blob/bytes/SHA256/versionCode 일치 확인. R730 등 복구본은 자동 최신 배포 금지.
3. **실제 앱이 사용하는 정확한 URL(쿼리 없는 기존 URL 포함)** 을 GitHub 인증 없이 외부 HTTPS GET으로 호출해 HTTP 200, published=true, 신규 versionCode, apkUrl, packageName, signer, sha256, bytes를 검증한다. 캐시 회피 nonce URL과 immutable commit URL도 대조한다. 앱이 읽는 응답이 이전 버전이면 FAIL; Git tree/브랜치/쿼리 우회 URL만 PASS인 것으로 완료 처리 금지.
4. manifest가 반환하는 실제 apkUrl에서 APK 전체 바이트를 외부 다운로드하여 SHA256/크기/원본 signer/APK v2/package/versionCode 검사. ETag, Date, Age, Cache-Control, X-Cache, 검사시각(UTC/KST), 응답 버전과 실패 지점을 기록한다. CDN 만료 후 재검사하거나 해당 경로의 실제 신규 응답을 확인한다. 캐시 갱신이 확인되지 않으면 배포 미완료 명시.
5. 다음 updater 수정 시 요청마다 고유 cache-busting query, URLConnection.setUseCaches(false), Cache-Control: no-cache/max-age=0 및 필요 시 재검증 요청을 적용하고, 이전 설치본의 기본 주소도 계속 지원한다. 서버 응답 버전/설치 버전/조회 시각/HTTP 오류를 구분 표시한다. 네트워크 실패·오래된 응답·JSON/무결성 오류를 "최신 배포 버전입니다"로 위장하지 않는다. 원본 서명·SHA256·패키지·증가 versionCode 검증 및 OS 설치 승인 유지. 네트워크 오류로 임의 URL/다른 서명 APK로 fallback 금지.
6. 이전 설치 버전에서 기존 설정 버튼을 통한 업데이트 검출/다운로드/설치 진입을 재현 가능한 테스트로 검증한다. 실기기 미검증 시 외부 배포 PASS와 구분한다. 설정 UI 변경 시 폰 및 태블릿 가로/세로에서 메뉴 표시와 클릭 진입(특히 기기 등록/QR), 초기화 순서 및 DOM 재생성, 동기화 OFF/수동/자동을 검사한다.
7. 사용자에게 APK 링크만 주거나 반복 새로고침/앱 삭제/데이터 초기화를 요구해 해결로 간주하지 않는다. 실제 인앱 경로 검증 완료 후 전달한다. 막힌 경우 실패 단계와 현재 실제 배포 버전을 명시한다.
8. 증거 파일을 android/verification/ 또는 기존 비공개 QA에 보존하고 새 채팅 최상위 지침/Golden lock/재개 프롬프트에서 이 Gate를 반드시 적용한다. 원본 R707 골든 바이트는 불변. R729 이후 updater 변경은 별도 신규 버전(복구 R730 고려 code>=731)에서만 수행한다. 이 지침 기록 자체는 updater 코드 수정이나 새 APK 배포가 아니다.

## GOLDEN_RELEASE_GATE_NO_FALSE_LATEST — 사용자 재확인, 차기 신규 버전부터 강제

- 차기 신규 설치 후보(code>=731)는 기존 updater의 요청별 캐시 우회, no-cache, 시간 제한, 실제 응답 버전/조회 시각/HTTP 오류 구분을 코드에 반영해야 한다. 단순 문서 기록이나 재시도 안내로 대체하지 않는다. 기존 설치본의 기본 URL도 계속 제공한다.
- 필수 회귀 테스트: 정상 신규 버전, 현재 버전과 동일, 오래된/낮은 버전, HTTP/timeout/JSON 오류, APK hash/서명/패키지 불일치, 정상 다운로드 및 OS 설치 진입. 유효한 최신 응답인지 확인하지 못하면 '최신 배포 버전'이라고 표시하지 않는다. 버전 응답의 신선도를 무조건 보장한다고 주장하지 않는다.
- UI 검증: 스마트폰 및 태블릿 가로/세로의 실제 설정 경로에서 업데이트 확인 및 기기 동기화/등록/QR 스캔 메뉴의 노출과 진입, 초기 진입/재생성/동기화 OFF·수동·자동. 테스트가 막히면 PASS 금지. PC 없이 기기 간 등록·전송의 실기기 결과는 별도로 기록한다.
- 릴리스 상태는 BUILD_SIGNED / CHANNEL_PUBLISHED / EXACT_PUBLIC_URL_VERIFIED / APK_DOWNLOAD_VERIFIED / PREVIOUS_APP_UPDATE_FLOW_VERIFIED / DEVICE_PHYSICAL_VERIFIED로 분리한다. 해당 증거 없는 단계는 PENDING 또는 FAIL. 사용자가 기존 설정 버튼에서 설치 가능한 실제 경로 확인 전 '인앱 업데이트 완료' 금지. GitHub CI run ID, 실제 manifest/다운로드 SHA256, 응답 시각/캐시 헤더, 테스트 결과 기록 필수. 현재 R729 외부 HTTP 응답·APK 무결성은 PASS, 실제 사용자 기기 설치/동기화는 미확인.
- 골든 원본 보존 및 복구용 자동 배포 제외는 계속 적용한다. 이 지침은 이후 모든 신규 설치 릴리스(베타/버그수정 포함)에 필수이며, 현재 R729 APK 코드 변경이나 새로운 APK 배포를 뜻하지 않는다.


## 2026-12-03 R815 실제 배포 장애 복구 및 공통 artifact 중심 배포 규칙
- R815/R816 original signed exact bytes reconstructed from already-existing CI artifacts, no signing key movement. CI 46981765861 SUCCESS, actual external exact/nonce/immutable manifest R815 HTTP 200 and full APK 11151837 bytes SHA256 74c5972c972c0e6cf4b964c3ff4d3ec5676f0bb63b14a6988d87db8edfda90ce. Verification HEAD 674e565221b6c601c7428d41d50aefc39807facd; signed pair artifact 15659429168; R816 archive branch archive/moa-r816-exact-r791-recovery-20261203. Next version >=817. R815 physical/learning pending; no Golden promotion.
- Read MOA_RELEASE_PIPELINE_V2_20261203.md. Use reviewed reusable .github/workflows/moa-release-v2.yml and release-plans/moa-release-v2.json for subsequent releases. Pin successful artifact ID/run/source SHA and both exact APK hashes; default publish:false, owner-approved main plan only to activate. Always archive higher recovery, preflight immutable external signed APK, atomically publish manifest+APK, verify actual existing updater URL and full APK. Resume same plan after transient failure; never manually fake manifest, lower version, overwrite Golden or request manual APK upload merely because chat-local full binary transport fails. Original signing key remains private Library until owner-approved secure signing environment established. No secret or key migration authorized by this document.


## 2026-12-10 R905 device stale response after R907 production — mandatory correction
User screenshot 27133.png at 19:12:18 KST: installed R905, server R905. Production R907 verification was already complete 19:08:36 KST. Read-only audit CI 48523046293 SUCCESS, at 19:15:20 KST exact raw URL, app UUID query, immutable commit URL, and unauthenticated GitHub contents API all returned HTTP 200 R907 and exact SHA256 e9234e663d673ada30b8430c18004a95faa59d80e4a136efbf241f29b1eb87a2. Actual original signed R905 APK DEX strings confirm classes24.dex contains MoaUpdate731, moa_check, Cache-Control no-cache/max-age=0, MoaUpdate869; prior source indicates single raw manifest dependency. No device response headers, so stale CDN/cache cause remains unproven; DEVICE_UPDATE_DISCOVERY=FAIL at 19:12:18, not resolved by CI. Keep R907 channel and R908 archive; no rebuild or same-version republish. Next updater-only change must cross-check independent official GitHub raw and contents API metadata, validate package/signer/version/size/hash/allowed exact APK host and reject same-version metadata conflicts, preserve actual APK verification and Android install approval. Do not report latest solely from one stale response. Record diagnostics (response sources, headers, timestamps, versions, mismatch/timeout) and test stale/fresh, conflicting and offline paths. Existing R905 client cannot acquire a corrected updater without an actual installation. Direct signed R907 link is temporary fallback, not evidence of repaired in-app discovery. No AA changes.


## 2026-12-13 사용자 재확인 — 인앱 업데이트 + 직접 설치 APK 동시 제공 강제
- 모든 신규 사용자 설치용 버전(베타·버그 수정 포함)은 기존 V2 인앱 배포 완료 및 동일 원본 서명 APK 직접 다운로드를 함께 제공한다. 직접 APK는 선택적 대체 경로이며 인앱 배포를 대신하지 않는다. 이미 서명 검증된 artifact를 실제 다운로드·추출하여 정확한 SHA256/bytes 대조 후 설치용 APK 단독 파일 또는 검증된 직접 APK URL을 제공한다. CI 진행 링크나 ZIP만으로 대체하지 않는다. 복구본은 별도로 명시하고 자동 활성화 금지.
- 이미 검증된 APK가 존재하면 운영 배포 지연 중에도 해당 파일을 우선 전달할 수 있다. 다만 운영 manifest 및 전체 외부 APK 검증과 production SUCCESS 전에는 인앱 완료라고 표시하지 않는다. 최종 답변에는 실제 활성 버전, 직접 APK 링크, CI 증거 및 실기기 미검증을 기록한다. 새 채팅에서도 동일한 절차를 적용한다. 기존 R961 및 역사적 Golden 원본/브랜치/서명/데이터는 변경하지 않는다.
