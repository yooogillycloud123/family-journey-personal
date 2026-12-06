# R857 학습 개선 인계 — 2026-12-06

사용자 지정 R855 골든: MOA_R855_USER_GOLDEN_LOCK_20261206.md 참조. 기존 R827 역사 골든 보존. R857 소스 브랜치 lab/moa-r857-study-refinement-20261206, 빌드 head 853671551bf4fd74267bd057e36ffac9d0ba0ecd. 실제 빌드/ART 검증 run 47629288124 SUCCESS. unsigned artifact 15978763255.
- 기존 하단 이동/즐겨찾기/모음 버튼을 AI 배움 제목과 언어 전환 사이로 이동. 좁은 폭은 압축/카운트 숨김, 필요 시 제목 근처 대체행. 기존 콜백 보존.
- native 빠른 스와이프 명시적 토글 상태 SharedPrefs 저장, 새 action deck 생성시 기존 StageScrub 연결 성공 후 ON 표시. 웹 fallback localStorage 별도 저장 및 false 초기화 제거. 업데이트 후 처음 한 번 ON 설정 필요할 수 있음.
- 원어민 표현: 전체 영문 토큰 및 연속 1~5단어 선택, 기존 추천 패턴 모드 유지. 선택한 구절만 검색. 구두점/개행 넘김 제한.
- 즐겨찾기 실제 MediaStore 썸네일/영상 대표 프레임, 원본 학습 열기 버튼. 등록 scope/IDB 카드 확인, 같은 날짜 기존 갤러리 이동, 다른 날짜 원본 1개 갤러리와 기존 학습 패널 열기. 사진 접근 불가시 임의 이미지 생성 금지. 기존 카드 데이터 보존.
- R857 protected other DEX classes 367 PASS, 전체 원문 word/range PASS, explicit swipe choice and reattach hook PASS, scope recheck and web fast persistence PASS, Chromium IDB pageErrors=[].
- 실제 변경 5 entries: manifest, classes19.dex, classes27.dex, moa-r755-inline-ai.js, moa-r697-vertical-calendar.js.
- R857 original signed 43928253 bytes SHA256 29874b4dfcdd50abe3da270680c3197398fd0479541a0b68ad920006f272993e. Library libfile_fc3db6b23fec81918374f96e3815f0c6.
- R858 exact R855 recovery (manifest only) 43907773 bytes SHA256 3cfb9202782e22e39220579e2ecfd78b41ff7c411f34839f36c03d2b6f23d5c2. Library libfile_cab9b04284cc819184221c540208c1d8.
- Signed CI verification run 47629816496 head ce762a8557bc0f8878bff9fa7370ad804162c03f. V2 release only after verified SUCCESS + dry-run SUCCESS. Recovery base MUST be R855 (8e2b6672411e97d0309a174615f668c0cb2e5d8b08a9474f0d88344861bb5586).
- Actual physical phone UI, native swipe reentry, cross-date favorite and provider response remain unverified. Do not equate ART/JS tests with physical QA. No family material uploaded. No other project modified.

## Release evidence
Signed CI 47629816496 SUCCESS, artifact 15979421158. V2 dry-run 47629962879 SUCCESS. Publish commit 881eb587baa565c8390ce2fffc4f6544e83ed8e3; production workflow 47630055425 initiated. Verify completion and actual public manifest/APK SHA before claiming published.
