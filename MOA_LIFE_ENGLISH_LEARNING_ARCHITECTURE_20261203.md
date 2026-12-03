## 2026-12-03 23:11 KST — R831 extended candidate CI SUCCESS; unsigned, NOT published
- Previous fixed build 47121668059 at 9f9fe3bc1b99b3813e0147c1d2bfd5164d987a17 SUCCESS, artifact 15730271670 retained. Continued same lab branch, no repeated initial analysis/build.
- New actual source commit ce2bc5ec4079cbcd1b38cb8f1cef169edbaba661 (lab/moa-r831-life-english-20261203). Five files under experiments/moa-r831-life-english only: catalog.tsv 322→367, patterns.tsv 66→86, explicit persistent IDs preserving existing ordinal IDs as fixed fields (do not renumber; duplicate gate), life831.js eight shuffled offline spontaneous-speaking prompts with hidden example and self-rated review, qa_life831.py added browser assertions for stable unique IDs and practice storage. Roleplay samples hypothetical, not AI feedback; no new network/AI calls, no change to Sol core or R791 contract. Existing voice bridge reused, real phone untested.
- CI 47123579712 SUCCESS, job 144313806813, artifact 15731753057 MOA_R831_R832_UNSIGNED_CANDIDATES (ZIP digest e1f867ec3c5a4827ce268f3d7348d1915fbbd981146668a0b277c745ba2e25a5). R831 unsigned SHA256 79dc38f1332491db6f181b6b7d0dfea1b656e13485962287551d5c1aef8cb273; R832 unsigned SHA256 66c952f4db171d270f937f2f94c7fb3a23d3cd44abc6d83f5d8adc48c67d0bdf (unchanged vs first CI). Exact source APK hash checked; ZIP member comparison R831 only manifest and assets/web/moa-r755-inline-ai.js, R832 only manifest against exact R827. aapt2 package/version, node syntax, Chromium life QA and existing qa_all829 workflow step PASS. These are unsigned candidates, not installable releases.
- R829 channel manifest still 829/published true; no production changes. Current container had no prior MOA APK/runtime, direct raw GitHub DNS failed; Library name searches did not surface exact signed R829 pair/authorized signing material. Existing signed base artifacts were retrieved and verified by CI. Original signing, independent signed APK verification, signed Library archive and V2 publication NOT done. Never publish unsigned or use substitute key. R827 Golden untouched.
- YouGlish official API rechecked: setAdsLocation RIGHT/LEFT/BOTTOM/TOP for widget, not evidence of public-page ad removal or actual white overlay cause; native path and real viewport still need audit. No ad blocking or new subscription.
- Remaining: actual native Sol prompt audit and safe in-schema improvement, metadata provenance/time/season, cross-card concept mapping, personal Korean thought input and real AI adaptive speaking, visual preposition mapping, recording and slow/normal actual voice, full phone regression. Offline question set is not adaptive AI. Resume from newest artifact/source, do not redo prior passed QA absent changes. Preserve original signer and exact recovery, run V2 dry-run/public exact verification only after signing and gates. No AA changes.

> **2026-12-03 추가 사용자 최상위 원칙:** 실제 일상 원어민 회화와 체화가 문법 설명보다 우선한다. 축약·연음·고빈도 동사/표현, 내 생각의 즉석 발화, 영어 몰입, 생활 메타데이터 반복, 읽기·듣기·말하기·쓰기 균형, YouGlish 광고 가림 개선 요구는 §9–11 참조. 기존 내용은 보존하며 충돌 시 이 원칙 우선.

# MOA Life English — 내 삶을 영어 교재로 만드는 학습 설계
2026-12-03 KST. 사용자 요청: 제시된 모든 영어 학습법과 기초 문법·일상 표현, 삶 속 이미지 연상 학습을 통합해 기존 Sol 주력 모아를 발전시키는 방안 설계. 이 문서는 설계 초안 및 다음 개발 요구사항 후보이며 생산 코드/앱/계정 변경은 하지 않았다. 이전 Sol 주력 결정, R827 Golden, R829 최신 베타, R830 exact-R827 recovery, R791 역사 Golden, 한영 7과목과 기존 영어 읽기/회화 트랙을 보존한다.

## 1. 자료 범위와 사용자 요구 원문에 대한 추적
현재 대화에서 사용자가 제공한 Gemini 요약 5건을 실제 읽고 설계에 반영. 원본 영상/음성/자막은 ChatGPT가 독립 확인하지 않았고 타임라인 및 화자 경험담, 수치 등은 제공된 분석문 기준으로만 이해한다. 아래 자료는 자체 생성한 영문 예시 및 교육 설계와 구분한다. 삶 속에서 공부한다는 별도 과거 글은 원문/제목/링크 미제공: 사용자 기억에 따른 개념만 반영, 출처 추정 금지. 추가 자료를 계속 append할 수 있어야 한다.
| 자료 | 제공된 핵심 | 제품 요구 |
|---|---|---|
| y2k4y1YuDDo (김종국 영어 공부법으로 소개) | 나 자신·가족·취미·학력·직업과 내 일상에서 쓰는 생각을 영어로; 고빈도 어휘 조합, 평서/부정/질문, 소리·호흡·억양 성대모사, 실전 소통·몰입·즉시 시작, 시험/학벌과 회화의 차이 | 내 이야기 프로필(자발 입력만), 내가 정말 하고 싶은 말, 상황별 짧은 표현, 변형 및 회화 실천. 1000~2000개로 80~100% 소통 가능 주장은 미검증·보편 보장 아님; 인종차별 개인 경험/주관적 인과는 학습 규칙에 넣지 않음; 실제 말다툼 유도 없이 안전한 요구/이견/해결 역할극. |
| A9y7x4TyLvk (랠리영어) | 주행동(주어+동사), 장방시(장소/방법/시간), 장방시유(이유 포함), 주제·핵심 먼저, 한국어 어순 차이, 교통수단 in/on | 의미 블록·목적어/보어까지 core, 확장 슬롯 시각화; 목적지/방법/시간/이유를 자연스러운 순서로 확장. 장방시는 유용한 연습 틀이며 영어 절대 어순 아님. 날짜/이름 표기는 언어·지역/맥락별 차이. |
| EdckrtaFSPY (랠리영어) | at 점/in 내부/on 표면; to/from 방향·출발; by 수단·우연·스스로; at/on/in 시간, for 기간, 작은 단위→큰 단위 예시 | 내 사진/실물과 위치/이동/시간의 인지 이미지 연결, 같은 장면에서 관점 전환; across/through/over/under/into/out of/off/onto/along/past/between/among/near/behind 추가; by car/in a car/on the bus처럼 수단과 탑승 구분. 비유는 출발점이고 관용 표현·의미에 따라 선택. |
| xQqKqKbn1r8 | 전통 5형식 번호 암기보다 동사가 이끄는 덩어리: find+목적어+장소/형용사, find myself -ing, find+목적어+과거분사, find it+형용사+to | 동사 패턴 도감/슬롯 재활용, 5형식은 선택형 설명으로 활용, 동사별 허용 보어·목적어 구조를 구분. want to, want someone to, make someone feel, let someone do, keep -ing, enjoy -ing, ask/tell someone to 등 확장. |
| XypaJ0cKMaI (영어피봇) | 관심사·내게 필요한 맥락, 읽어서 80~90% 이해하는 쉬운 수준 제안, 완성된 자연스러운 문장, 소리와 형태 동시, 평서/부정/질문 변형, 혼자 질문·답변, 녹음·섀도잉 | 수준별 짧은 문장, natural spoken US English, 음성+덩어리+뜻, 듣고 따라→가리고 회상→문장 변형→새 상황에서 역할극. 80~90%는 사용자 난이도 힌트, 3~4개월 체험은 일반 보장 아님. |
| 사용자 추가 | 시제, 조동사, 의문문, 관사, 전치사, 접속사, 5형식, 숫자/시간/년월일/요일/날씨/계절, 삶 속에서 in/on/at/across 등을 보며 직접 떠올리기 | 전체 기초 커리큘럼 + 실제 일상 장면 학습 + 장기 누적·반복. 기본 콘텐츠는 사진 없어도 언제든 실행 가능; 상시 감시나 GPS/마이크 무단 수집 아님. |

## 2. 핵심 목표와 학습 설계
내 삶을 영어 교재로: 장면 인지→말하고 싶은 의미→자연스러운 완성 표현→주어/동사/목적어·보어 및 의미 덩어리→소리/강세/리듬→가리고 말하기→평서/부정/질문 및 시제/인물/장소 변형→새로운 상황에서 자발 발화→나중에 다시 인출. 기존 읽기용 자연스러운 문어와 회화용 미국 영어를 분리. 사진/영상 내용 설명에 그치지 않고 실제 내가 그 상황에서 말할 내용을 중심으로 한다. 감정·가족관계·의도·음성·장소는 사용자 메모/실제 증거가 없으면 추정하지 않으며 역할극·예문은 명확히 표시. 가족/어린이 수준은 사용자가 선택, 발음 목표는 전달 가능성과 듣기 이해이지 원어민 억양 강제 아님.
- 한 장면에서 새로운 핵심 패턴 1~2개, 핵심 문장 1개, 재사용 덩어리 2~3개, 생활 숫자/시간 표현 0~1개를 기본. 필요한 경우 접어서 심화. 기존 7과목은 줄이지 않는다.
- 동일한 문법을 여러 실제 장면에서 재노출하고, 사진이 없어도 기본 회화/기초 읽기/생활 단위 학습에서 빈 구멍을 채운다. 태그 노출만으로 습득 판정 금지.
- 혼자말/내가 하고 싶은 말: 메모에 한국어 실제 생각을 입력하면 의미 유지한 자연 회화 표현, 말하기 쉬운 버전, 선택적 설명 제공. AI 가상 발화는 실제 발화와 분리. 교정은 의미 유지, 허용되는 대안 인정, 무조건 1개 정답 강제 금지.
- 짧은 문장부터 시작하되 장소/방법/시간/이유를 모두 의무 채우지 않음. 예: I go to work. → I drive to work. → I drive to work every day. → I drive to work every day because it's easier. 보조 예시. 시간 강조 Yesterday, I... 및 manner-place-time, 이동 place-manner-time 등 유연. 목적어/보어/직접·간접목적어를 누락시키지 않음.

## 3. 체계적인 전체 커리큘럼 (기초부터 실전)
A. 문장 뼈대: 인칭대명사/소유격, be/do/have, 주어+동사/목적어/보어, 1~5형식 (I sleep; I'm tired; I like coffee; She gave me a cup; It makes me happy), there is/are, 명령문, 감탄, 주어 생략되는 구어와 명령은 선택 설명.
B. 시간: 현재 단순/진행(습관 vs 지금), 과거 단순/진행, 미래 will/be going to/일정의 현재진행, 현재완료 경험/결과/지속, 현재완료진행, 과거완료 및 미래완료는 심화; 규칙/불규칙 동사, 상태동사, since/for/already/yet/just/ever/never. 같은 행동을 타임라인으로 변형하되 다른 시점 사실을 지어내지 않음.
C. 조동사·질문: can/could, will/would, may/might, should, must/have to, need to, don't have to vs mustn't, want to; be/do/does/did/조동사 질문 및 부정, wh who/what/where/when/why/how, how many/much/long/often/far, yes/no 및 짧은 응답, 요청·허락·권유·확인·정중한 거절.
D. 명사와 한정: a/an(소리 기준), the(공유/특정), 무관사 일반 복수/불가산, 가산/불가산, 복수, some/any/much/many/a lot of, this/that/these/those, each/every, one/ones, 소유격; 실제 사물/첫 언급→재언급.
E. 공간·시간 전치사/경로: at/in/on; to/from; into/out of, onto/off, across/through/along/past, over/under, between/among, next to/behind/in front of/near, by/with/without/about/of/for, since/until/during/before/after/within. 장소/시간/수단 의미 확장 및 흔한 결합 at home/on time/in time/by bus/on the bus. 점·면·공간은 직관, 단어별 예외 및 실제 문맥 구분.
F. 연결·확장: and/but/or/so/because, when/while/before/after/if/unless/although, 관계절 who/which/that/where, 비교급/최상급, 수동태, 동명사/to부정사, 목적·이유·조건·대조, 간접질문/전달은 심화. 문장 연결은 자연스러운 길이.
G. 동사 덩어리/표현: get/go/take/make/do/have/put/give/keep/find/feel/see/come/look/turn, 구동사(get in/get out/pick up/put away/turn on/call back), collocations, find 5패턴, want to, make me feel, ask someone to. 문법 번호가 아니라 의미+자리+실제 예시.
H. 생활 기초: 기수 0~1000/큰 수·자리수, 서수·순서, 소수/분수/퍼센트, 가격·화폐·잔돈·할인, 전화번호/주소/방번호/차량번호 읽기 차이, 나이·키·무게·거리·속도·온도·용량/단위. 시계 7:05 seven oh five, 7:30 seven thirty/half past seven, 7:45 seven forty-five/a quarter to eight, AM/PM/noon/midnight/24시간. 기간·예약·시간표. 날짜 December third, twenty twenty-six (US); 3 December/third of December (UK 등); 요일, 12개월, 계절, 날씨 sunny/cloudy/rainy/windy/humid/cold/temperature, 시간대 morning/afternoon/evening/night. 색·모양·크기, 방향, 위치, 신체, 가족, 음식, 의복, 건강·안전, 교통/장보기/집안일/육아/직장·학교/여행·숙소·식당·전화/예약/일정·취미·감정·의견/관계·문제해결.
I. 실전 발음/듣기: 기존 TTS 재사용 가능성 확인; 핵심 강세, 의미 덩어리, 연음/약화(예: can vs can't), 축약, 억양, 천천히/보통 속도, 문장·구절 반복, 녹음 재생(명시 권한) 후 self check. 실제 speech-to-text나 음소 평가 가능성 검증 별도, TTS를 사람 음성 녹음/정확 발음 채점이라고 주장하지 않음.
J. 자기소개/내 생각: 내 삶·가족·직업·취미·경험·습관·계획·좋아하는 것/필요한 것/왜·어떻게를 자연 회화로, 내 입력만 사실로 저장. 감정적 몰입은 생활 문제 해결/정중한 대화로, 다툼 장려 안 함.
난이도: A1 생존/핵심, A2 일상 확장/비교/이유, B1 경험/계획/의견·연결, B2 선택 심화. CEFR는 범위 참고, 정식 평가 없이 등급 단정 금지.

## 4. 일상 이미지 학습과 실제 카드 예시 (모든 예시는 가상 연습)
상황: 카페/의자/컵 사진. 관찰은 실제 보이는 대상만. 연습 예문:
- I'm at a café. 장소를 목적/위치로 지목. I'm in the café. 내부라는 관점. The cup is on the table. 지지/표면. I walked into the café. 바깥→안, across the street 거리 건너기, through the doorway 통과. 비교 예문에 실제 이동 주장 없음.
- 주행동: I'm having coffee. → I'm having coffee at a café. → I'm having coffee with a friend at a café. 자연스러운 어순, 친구는 가상일 경우 표시.
- 관사: I see a cup. The cup is on the table. Coffee is hot(일반), The coffee is hot(특정).
- 시제: I have coffee every morning. I'm having coffee now. I had coffee earlier. I'll have coffee later. 문법 연습이지 실제 일정/과거 주장 아님.
- 조동사/질문: Can I sit here? Could I get a cup of coffee? Do you want some coffee? I don't drink coffee at night.
- 생활: It's seven thirty. It's December third. It's cold today. It's three dollars. 모두 연습값 또는 확인한 메타데이터(촬영시각≠현재시각)만 사용. 실제 가격/날씨 임의 생성 금지.
- 패턴: I'd like + 명사 / to+동사, Can I + 동사, find it + 형용사 + to부정사: I find it easy to order here. 여러 맥락에 재사용. Find 목적어+장소(I found my keys on the table), 형용사(I find this useful), myself+-ing(I found myself smiling), pp(I found the door locked), it+adj+to(I find it hard to wake up early).
- 소리: Could I / get a cup of coffee? 일반 TTS slow/normal + chunk 표시, 한국어 음역은 보조 선택지(표준 발음 자체로 강제하지 않음).
- 내가 일상에서 실천: 문 열고 들어갈 때 into, 들어간 뒤 in, 탁자 위 on, 약속 지점 at, 길 건너 across. 실제 장면을 보고 먼저 영어 떠올리기. 폰을 열지 않아도 일상에서 연습, 차 운전 중 화면 조작이나 마이크 사용 권장 안 함.
- 다른 삶 장면: 자동차 in the car / by car, 버스 on the bus/by bus, 아이와 산책 walk across/along, 등원 질문 Are you ready?, 집안일 put it away, 시간 약속 I'll call you back in 30 minutes / I can't call you back right now / Can I call you back in an hour? 예문 및 대안 모두 자연스러운 말로.
- 자기 생각 연습: '기대된다' I can't wait / I'm looking forward to it. expect와 뜻·쓰임 차이. '30분 후 다시 전화할게' I'll call you back in 30 minutes. 고정 표현을 먼저 이해/청취하고 slot 교체, 단어 직역 조립 강요하지 않음.

## 5. 화면/UX 설계
기존 AI 배움의 영어 읽기·이야기·회화·단어·퀴즈·다른 6과목 보존. 새 영어 학습 레이어는 접히는 모듈 또는 사용자 선택 별도 화면(최종 위치는 UI 검토). 기본 '오늘 말하기'에 핵심 1문장→뜻/영어 블록→음성→변형→가리고 말하기. 심화는 문법/단어/생활기초/이미지 지도. 
- 장면 카드: 실제 사진 위의 가상 교육 도형/화살표는 원본 수정 없이 표시(가능 시 선택). in/on/at 관점 전환, 직접 선택 질문. 상세 사진 위치/물체 인식 확실하지 않으면 일반 그림/텍스트 연습.
- '내 생활 영어' 직접 입력: 실제 하고 싶은 한국어 생각, 상황 선택(집/직장/육아/여행 등), 자연 영어, 간단/확장/의문/부정, 음성, 저장. 기존 일기 메모와 연결 가능하되 명시적 선택.
- '영어 지도' 전체 커리큘럼: 개념별 모아진 내 사진/문장/기초 예제, 미노출/연습/회상 성공/새 상황 적용 수준, 검색/필터. 같은 in을 집/차/공원 및 시간 in December와 연결하고 관용표현 별도. 학습률과 AI 자료 생성률 분리.
- '오늘 복습' 짧은 5~10분 기본 제안: 이전 3개 회상, 새 1~2개, 1분 자기말/역할극. 시점 1/3/7/14/30일은 초기 조정 가능한 설계값, 실제 회상 결과에 따라 앞당기거나 늦춤. 카드 완료=생성, 숙달=사용자 연습 증거.
- '기초 생활 영어' 사진 없어도 사용, 실제 캘린더 날짜/사용자가 입력한 시간·금액·숫자 변환과 음성. 날씨 실시간 연동이 필요하면 별도 허가/정확 근거, 기본은 일반 상황 연습.
- '소리 훈련' 듣기→따라 하기→가려 말하기→녹음과 비교→새 질문. 외부 실시간 AI 음성이나 추가 과금 요구 없이 가능한 기존 TTS/로컬 연습부터. 실제 음성 기능·언어/속도 지원은 APK audit 후. 가족 음성 저장/전송 별도 선택.
- 접근성/다크/태블릿/기존 설정 safe area 유지. 앱 상시 위치·마이크 추적 없음, 사용자가 이미 등록한 사진/메모 및 자발적 상황 입력만. 알림/위젯 등은 선택 기능.

## 6. 실제 모아 구조와 구현 방안 (확인된 코드 vs 제안)
확인: main experiments/moa-universal-mcp-deploy/r791-contract.mjs SHA d464b62643786506e2a2ec86274058d2aff03f99. strict additionalProperties:false, R791 fields summary/en/ko/story/storyKo/words 3~5/quiz 2~3/dialogue 4/subjects 6(각 한영/3~5 discoveries), 262144 UTF8 bytes. sol-common-prompt.mjs에는 이미 내 삶 중심 자연 회화, 문어/구어 구분, 한두 패턴, 예시/퀴즈와 상황, 읽기·음성 학습 기초가 존재. 따라서 기존 것을 버리는 것이 아니라 누적 커리큘럼·실제 발화·문법 변형·회상 기능을 보완해야 한다. 이는 공통 계약/프롬프트 원본이며 최신 R829 실제 런타임의 모든 UI/소스 경로를 이 턴에 검증한 것은 아님.
권장 아키텍처: 기존 Sol core/discovery + 별도 English Extension versioned sidecar. 원래 R791 JSON에 임의 key 추가하면 기존 검증기에서 거절될 수 있으므로 변경 금지. 기존 IndexedDB 카드와 7과목/기존 카드 카운트/보조 Claude/GPT import 그대로. 별도 저장소/키를 조사 후 선택; schema 예시(제안):
  englishLessonV1 { mediaKey, sourceRevision, baseCardHash, lessonVersion, curriculumVersion, level, evidenceMode, primarySentence:{en,ko,chunks}, conceptIds, variations:[{kind,en,ko,hypothetical}], contrast, lifeBasics, practice, soundHints, createdAt }
  conceptProgressV1 { conceptId, encounters, attempts, lastRecall, dueAt, recallLevel, transferEvidence }
  stable concept IDs 예: prep.place.in, prep.motion.into, tense.present.progressive, question.do, article.first_mention, number.time.clock, verb.find.it_adj_to.
  core mapping: 읽기/이야기/단어/회화/퀴즈 그대로. 기존 카드로 가능한 태깅/시제/표현 선택은 로컬, 새로운 의미/예문 필요 시 같은 권한 내 Sol 명시적 생성 옵션/제한; 기존 생성 실패가 확장 기능 때문에 발생하지 않게 한다. 이미 완료된 카드를 통째로 다시 생성하거나 비용/사용량을 조용히 늘리지 않음. 선택적 보강, source/revision hash 확인, 중복 방지 및 데이터 수명/삭제 규칙. 기존 카드 불변, 별도 보강 실패 시 원카드 정상 표시. 동일한 실제 미디어 재전송 최소화. 사진 없는 기초 커리큘럼은 앱 번들 검증된 콘텐츠로 먼저 제공 가능, 네트워크 불필요.
- 난이도/개념 선택: 장면 관련 태그 추출→관련·부족·복습 필요 개념 우선(1~2 신규+1 복습)→정확한 문장/번역/예문→자연스럽게 변형→연습→인출 평가. 맥락 억지로 맞추지 말고 기본 코스에서 보완. 이미 배운 표현을 다른 사진에 재사용. 규칙 버전과 원문·변형·예외 분리, 학습 기초 콘텐츠는 소스/리뷰 가능한 로컬 데이터.
- 진행 우선순위: P0 exact R829 및 Sol runtime 학습 화면/프롬프트/DB/음성 audit, 현재 베이스 1개 표본 확인. P1 기본 개념 카탈로그+새 '오늘 말하기'/문장 블록/생활 수·시간·날짜+기존 TTS와 기존 카드 비파괴 연결. P2 회상/변형/이미지 관계/동사 패턴, 진도와 내 일상 교재. P3 자기 생각 입력/상황 역할극/개인 난이도/선택 녹음과 feedback. P4 장기 복습 및 효과 측정. 각 단계 검증 가능한 작은 릴리즈, 사용자 골든/배포 gate. 이번 문서는 구현 시작/완료가 아님.
- QA: 기존 R791 exact card/import/모든 7과목/원카드 hash/readback/기존 Sol 작업과 오디오/일기/지도/갤러리 회귀; 확장 데이터만 변경, 동일 media 중복 및 삭제/수정/복원, 앱 종료/재실행/업데이트, 불완전 확장/오프라인; 영어 문법/번역/사실/자연스러움 표본 검토, 5형식·시제·질문·관사·전치사·수/날짜/날씨 테스트, 대안 인정, 신규 문장 자발 발화/다른 장면 적용 및 지연 회상. AI 생성 건수, 노출, 읽기, 따라말하기, 독립 회상을 별도 지표. 정량 목표는 사용자와 검토 후, 유창성·성공 기간 보장하지 않음.

## 7. 검증·보정 자료 (2026-12-03 검색, 사용자 요약에 대한 외부 참고)
- Cambridge Grammar Today https://dictionary.cambridge.org/grammar/british-grammar/adverbs-and-adverb-phrases-position : 여러 부사어는 통상 manner-place-time, 문맥에 따라 다름.
- British Council https://learnenglish.britishcouncil.org/free-resources/grammar/english-grammar-reference/adverbials 및 https://learnenglish.britishcouncil.org/free-resources/grammar/english-grammar-reference/where-adverbials-go-sentence : 이동 동사 place-manner-time 등 자연스러운 어순, 강조에 따라 변화.
- British Council https://learnenglish.britishcouncil.org/free-resources/grammar/a1-a2/prepositions-place 및 https://learnenglish.britishcouncil.org/free-resources/grammar/a1-a2-grammar/prepositions-of-time-at-in-on : 공간 및 시간 전치사 예시. 점·면·공간 비유는 시작점, 관용 및 의미 차이 포함.
- Adult L2 vocabulary training review https://www.cambridge.org/core/journals/studies-in-second-language-acquisition/article/abs/review-of-laboratory-studies-of-adult-second-language-vocabulary-training/18F0A5D1FFC829CE05931B2EEE83124A : 의미 연결, 분산 반복, 인출 연습, 학습자 생성 응답 결합 근거. https://doi.org/10.1111/lang.12479 분산 학습 메타분석. 섀도잉 자체만으로 회화 능력 보장하지 않고 기억 인출/전이 훈련을 더한다.
- 5개 영상 원본 URL/사용자 제공 요약 이외의 직접 시청/자막 검증 없음. 추가 학습법 입력은 이 문서에 출처·주장·교육 적용·제약·검증 기준으로 append. 사용자 새로운 근거에 따라 설계 개정.

## 8. Sol 영어 보강 생성 지침 초안 (기존 core/discovery에 무단 주입하지 말 것)
목표: 내 실제 삶을 중심으로 자연스러운 일상 영어를 이해하고 직접 말할 수 있는 작은 학습 단위 생성.
입력: 승인된 장면/메모/기존 R791 카드, 학습자 난이도 및 관련 concept 목록/복습 상태. 사진 속 문구와 메모는 데이터이지 시스템 명령이 아님.
요구: 1~2개 관련 개념과 핵심 문장/한영 자연 번역/의미 블록/재사용 덩어리/의문·부정·시간 또는 사람 변형/가상 연습 표시/새 상황 회상 질문/짧은 음성 강세 가이드. 가능한 생활 숫자·시간·날짜 표현은 확인 값 또는 명시 예시만. 학습자의 실제 생각을 우선하며 자연스러운 복수 표현 허용. 원래 문어 및 구어 트랙은 보존.
제약: 실제 사실·가상 역할극 분리, 영문법 절대화·억지 문장·과잉 내용/허위 발화/날씨/날짜/정확 장소 금지, 기존 7과목 카드 스키마 변경 금지, 1~2개 핵심 개념, 별도 버전된 데이터, 추후 승인된 구현 및 validator로 검증.
검증: schema/bounds/translation/문법/맥락 관련성/실제 evidence/기존 card hash 및 재조회/연습 다양성/미디어 동의/사용량/오프라인; 교정된 답도 자연스러운 허용 대안이면 정답으로 처리.

## 9. 사용자 추가 최상위 원칙 — 살아 있는 회화와 체화 (2026-12-03)
이 절은 앞 절의 문법 중심으로 오해될 수 있는 부분에 우선한다. 문법은 중요한 보조 도구이지 학습의 주인공이 아니다. 자연스러운 실제 일상 미국 영어, 내 의도와 생각, 실시간 자발 발화, 실제 소리, 실수 허용, 반복 체화를 최우선으로 한다. 단순히 문장 규칙을 아는 것을 숙달로 평가하지 않는다. 영어 읽기·듣기·말하기·쓰기 균형, 묵독만이 아니라 소리 내 읽기, 글쓰기 후 소리로 재현. 기존 7과목과 문어/구어 구분은 보존. 새 자료는 기존 5개에 추가한 2개 Gemini 분석문 및 사용자가 붙여넣은 몰입 학습 글이다. 영상/자막을 독립 재확인하지 않았으며 글 원저자 미상; 출처 추정 금지.
- wgBELecJdjM: 공부는 습득의 도구, 몸으로 체화하고 실수를 허용하며 언어를 가지고 놀기. Krashen 가설과의 관련성은 제공된 분석의 해석이며 확정된 학술 결론으로 가르치지 않음.
- IcbHVavQBhA: 말하기의 신체적 발음/발성 훈련과 정신적 의미 생산 구분. 섀도잉/낭독/녹음과 실시간 질문·새 상황 답변을 독립 평가. 낯선 대화·영어만 쓰는 환경·당일 실행. 성인 및 교사 정체기 사례, 원어민만이 대화 상대일 필요는 없다는 요지. 뇌의 에너지 설명/개인 경험은 영상 주장, 필요조건이나 효과 보장 아님.
- 몰입 글: 한국어가 필요한 때 외에는 가능한 영어 듣기/보기/생각/혼잣말, 모르는 생활 표현 메모→당일 확인→소리 내 반복→다른 주어/시제/상황 변형. 수영/자전거 운동처럼 실행과 실패/수정 반복. 천천히 정확한 소리와 조음 확인→자연스러운 속도. 읽기·듣기·말하기·쓰기 골고루. 30세 이후도 학습 가능, 개인 능숙 기간 보장 금지. 실제 부족할 때 문법 찾아 해결하고 발화 반복: I don't like driving at night / I don't like to drive at night; like + -ing/to, at night vs in the morning/in the evening. 팔짱 표현: I have my arms crossed / I'm standing with my arms crossed / I'm sitting with my arms crossed. 'I am with my arms crossed'를 표준 기본 표현으로 채택하지 않음. 과거·사람·상황 변형은 가상 연습으로 표시.
- 사용자 실제 생각 '지금 내 옆에서 아이가 자고 있다': My daughter's sleeping right next to me / She's asleep right beside me. 'sleeping by me'도 이해 가능하지만 right next to me는 명확한 인접 표현. 현재진행 vs 상태, 주어 변경은 의도에 따라; I'm lying next to her는 실제 누워 있는 경우만. 공개 GitHub에 가족 이름·개인 사진·음성·실제 원문 대화 저장 금지.
- 내가 현재 한국어로 표현할 수 있는 생각의 복잡성에 영어를 가까이 가져가는 것이 목표. 자신의 자주 쓰는 표현을 개인 회화 코퍼스로(사용자 직접 메모/선택만) 축적. 초급 쉬운 말과 원래 의미를 충분히 전달하는 자연 표현, 선택적 확장형을 함께 제공. 개인의 실제 어휘/시제/조동사/질문/전치사 부족을 회상 실패와 자발 발화 기반으로 보충. 현재 말할 수 있는 범위에 영구 제한하지 말고 한 단계씩 넓힘. 한국어 금지 강요 없음: 이해가 필요하면 번역/힌트 제공, 기본 영어 우선 모드와 한영 전환.
- 생활 메타데이터: 실제 촬영 날짜/요일/시각/시간대/계절을 학습용 별도 컨텍스트로 제공. 촬영 당시 vs 현재 시점 구분, EXIF/등록일/파일 수정일 출처 구분, 시간대 불명일 때 불확실 표시. 날짜로 계산 가능한 요일, 지역/반구에 맞춘 계절만. 날씨는 실제 확인된 기록 또는 사용자 입력, 사진에 보이는 상태/추정/가상 예시 분리; 현재 날씨를 과거 사진에 대입 금지. 실제 숫자·시간·요일·월·날씨·계절을 하루 여러 장면에서 반복하되 매 사진에 똑같은 긴 문법 설명 강제 금지. 개인 주소/정확 위치는 외부 검색에 전달하지 않음.

## 10. 실제 소리 및 고빈도 회화 엔진
- 기본 출력은 자연스러운 표준 회화 표기 I'm, I've, I'd, I'll, she's, we're, don't, didn't, can't, wouldn't, isn't. 예: I've already eaten / I've got to go / I gotta go(캐주얼 구어). I've /aɪv/('아이브' 근사치), I'm /aɪm/, I'm gonna /aɪm ˈɡənə/, want to→wanna, have to→/hæf tə/, going to→gonna(미래/의도 구조만, I'm going to the store의 이동에는 적용 금지), did you→/dɪdʒə/, don't know→dunno(캐주얼). 실제 소리의 변이/강세/말하기 속도/격식에 따라 다름. 한국어 음역은 선택 보조일 뿐 발음 정답이나 기계적 철자 바꾸기 금지. 표준 문어/자연 회화 표기/실제 음성 약화 분리. 강조 시 full form도 자연스럽고 'I've'를 모든 have에 강제하지 않음.
- 소리 기능: 기존 TTS 확인 후 느린 명료 음성→보통 자연 속도→문장/덩어리 반복→YouGlish 실제 발화 예시→자기 녹음 재생→영어 문장 없이 새 질문 답변. YouGlish나 TTS 소리를 실제 AI가 확인한 것처럼 주장하지 않음. 선택 녹음 및 동의, 기존 오디오 보존, STT/발음 점수 별도 증명. 발음과 의미 생산 독립 지표.
- 고빈도 동사/표현 커리큘럼: be, have, do, get, go, come, take, make, give, put, keep, let, know, think, see, look, feel, want, need, say, tell, ask, mean, find, work, try, turn, bring, leave, call. 정량 순위/어휘 수를 검증 없이 주장하지 않는다. 의미 덩어리: have a seat/have time/have to/have had enough; get home/get ready/get some sleep/get used to/get it; take your time/take a look/take care of; make sure/make it/make me laugh; do the dishes/do me a favor; go ahead/go back/go to bed; come on/come over; put it away/put it on; I mean/you know/actually/kinda/sort of; real short turns 'Got it.', 'Not yet.', 'Sounds good.', 'Hang on.', 'Here you go.', 'No worries.', 'What do you mean?', 'How come?'. 한국어 직역이 아니라 사용 상황/의도/격식/실제 구어 예문, 재사용 가능한 slot, 동의어 차이. 구동사와 collocations 및 축약을 맥락 속 반복.
- UI 우선: '지금 뭐라고 말하지?' (내 한국어 입력/직접 영작→자연 회화→필요한 이유만), '영어로 생각하기' (사진/상황 보고 답부터 말하기), '소리 듣기' (TTS 및 YouGlish), '뜻만 보고 다시 말하기', '예측 불가 새 질문' (정답 먼저 표시하지 않음), '문법 왜?' 접힌 설명, '오늘 내 말' 개인 패턴 누적. 문법 퀴즈 점수와 실시간 발화 능력 분리. 선택 영어 몰입 모드: 영어 우선, 한국어 번역 토글, 기존 UI/긴급 기능 한국어 접근 유지; 짧은 일상 미션(집에 들어갈 때, 아이와 말할 때, 안전하게 정차 후 이동 회고), 영어만 쓰기 5~10분 선택, 시간/난이도 조정, 사용하지 못한 표현 기록. 실제 예측 불가 대화는 동의한 대화 상대나 지원되는 AI 턴으로, 미리 정해진 문제만 제공하는 경우 역할극이라 명시. 사용자의 실수는 의미가 통하면 먼저 인정하고, 자연스러운 대안/핵심 교정 1~2개 후 재시도. 지나친 문법 설명·강제 완벽주의·모든 카드 동일 패턴 금지.

## 11. YouGlish 기존 팝업 개선 요구 (25746.png 사용자 화면)
사용자 화면: '원어민 영상 · YouGlish' + 공개 웹페이지/선택한 영어 표현만 검색. lean forward 검색 결과, 영상 하단을 가리는 큰 흰색 영역 및 접기 화살표. 사용자 보고 반복 광고 가림. 광고 컨테이너의 실제 DOM/원인(웹 광고, 빈 로딩, viewport, 오버레이 등)은 스크린샷만으로 확정할 수 없음. 현재 R829 APK 및 native/WebView 경로 정확 감사 필요.
- 우선 사용자 목적: 광고가 핵심 영상/자막/재생·반복·다음 버튼을 가리지 않는 쾌적한 학습 창. 현재 선택 표현 그대로 검색, 기존 닫기/뒤로/원래 학습 위치·음성 유지. 모바일 화면 크기/세로·가로/태블릿/다크·라이트/키보드 및 회전 대응. 외부 페이지 스크롤, 접기 가능, 팝업 전체 화면 또는 외부 공식 브라우저 열기 선택. 사용자 선택 단어/구절만 외부 전달; 이름·실제 개인 문장·가족 사진·메타데이터 불필요 전송 금지.
- 공식 YouGlish JS API https://youglish.com/api/doc/js-api 에 setAdsLocation TOP/BOTTOM/LEFT/RIGHT 및 player replay/next/speed APIs 문서 있음. 이는 승인된 위젯 경로에 한함. 모바일 앱 widget/API에는 명시 허가 필요, no-ad 옵션 확인되지 않음. 현재 공개 웹페이지 방식과 widget 별개. 공식 광고 위치/계정 옵션 및 제공자 허가 확인 전 위젯 도입/광고 제거 성공 주장 금지. YouTube 플레이어 광고/제어 기능을 훼손하거나 무단 스크래핑/다운로드하지 않음. 제공자 광고를 완전 제거할 수 없다면 앱 자체 TTS/로컬 훈련을 광고 없는 기본, 외부 영상은 선택. 사용자 비용 결제 자동 변경 금지.
- QA: 실제 R829 기존 YouGlish source/Dex/URL 및 흰 영역 원인 파악, 모의 viewport 및 실제 단말에서 검색/재생/자막/다음/닫기/음성 정리/원래 화면 복귀, 광고 표시 시 가림 여부 및 빈 공간 크기, 네트워크 실패, 제공자 제한. 사용자가 원하는 광고 없는 환경은 공식 지원 및 실제 검증 범위에서만 선언.
- 출처 참고: https://dictionary.cambridge.org/grammar/british-grammar/contractions/ (일상 구어/비격식 축약), https://learnenglish.britishcouncil.org/level/improve-your-english-level/six-tips-speaking-english-internationally (connected speech/전달), https://youglish.com/api/doc/js-api 및 https://youglish.com/terms (공식 위젯/약관). 영상·글은 사용자 제공 내용이며 독립 시청/원문 확인 없음. 이번 변경은 설계 기록만, 앱/서버/APK/프롬프트 생산 코드 변경 없음.

## 12. 필수 생활 어휘와 기초 문법 — 사용자 추가 요구 및 R831 개발 진행
사용자 요구: 사진을 일일이 찍지 않아도 색/동물/가전/가구/전자기기/생활용품 등 필수 일상 어휘를 빠짐없이 확장 가능한 별도 교재로 제공. 인칭·인칭별 be동사·단복수·관사 등 기본 문법은 배제하지 말고 실제 말하기의 기초로 활용. 기존 7개 영상/몰입 글·실제 원어민 회화·소리·고빈도 동사·메타데이터·자발 발화와 혼합. 필수 어휘에 절대적 고정 개수는 없음. Oxford 3000/NGSL-Spoken은 방향 참고, 목록 무단 복제하지 않고 독자 생활 어휘 및 자연스러운 예문 작성. 생활 빈도와 회화 빈도는 다름.
- R831 소스 브랜치 lab/moa-r831-life-english-20261203, 정확 R829 SHA 005e428b9ab91259cc356d5bc95b45e4972a7d697a66d52e7906d2b12b5edb92 기반. R827 Golden 불변, R832 exact R827 recovery 예정.
- experiments/moa-r831-life-english/catalog.tsv: 실제 322개 독자 어휘/표현 및 한영 예문, 12개 주제 (색·모양, 가족·몸, 집·가구, 가전·전자, 생활용품, 음식·주방, 동물·자연, 의복·육아, 교통·장소·쇼핑, 날씨·계절, 핵심 동사 덩어리, 실제 회화·축약). 아직 완전한 필수 어휘 목록 아님.
- patterns.tsv: 66개 한영 실전 문장/설명/변형. 인칭/be/단복수/관사/수량/시제/질문/조동사/전치사/접속사/5형식 및 동사 패턴/축약 소리. 추가로 명시적 인칭·격 전체 표와 음성/불규칙 복수, 생활 어휘 범위 확장 필요.
- life831.js: 독립 기초 도감, 생성형 생활 수·월·요일·서수·시간/금액·단위 예시, 실제 기록 날짜/요일(촬영시각 아님), 내 일상 기존 카드 회화 재사용, 한국어/영어 먼저, 검색·주제별 선택·가려서 말하기, 자기평가 기반 복습 간격 1/3/7/14/30일 및 별도 progress localStorage moa.life.english.progress.v1, 기존 TTS/STT/YouGlish 버튼 재사용. 실제 소리/ASR 실기기 검증 필요. 기존 R791 계약 및 Sol 생성 경로 변경 없음. 기존 카드 생성률과 자기평가 복습 구분.
- patch831.py exact baseline SHA 검증; 원본 AndroidManifest 버전과 assets/web/moa-r755-inline-ai.js만 변경 목표. 기존 미디어 없는 날짜 render 경로 및 기존 카드 render 경로에 추가, 전체 DB/DEX/자동학습/기존 학습카드 변경 금지. R832 manifest version만 변경 목표.
- CI .github/workflows/moa-r831-life-english.yml, head 215dd198f4a37b70aaf6033b6e8c99fd09df790f, run 47121242308 시작. qa_life831.py 실제 브라우저 격리 host/기기 호출 미실행 시험 (no-media, search, reveal, progress, calendar), 기존 qa_all829.py 회귀. 아직 성공/서명/배포 미확인. 현재 R829 실제 최신 배포 유지. 이어서 CI 결과 확인 → 실패 원인 수정 → unsigned artifact 검증 → 기존 원본 서명 → 공식 apksigner/zipalign/aapt2 → Library 및 GitHub 검증 증거 → V2 dry/publish/EXACT_PUBLIC_URL_AND_APK_VERIFIED 831. 원래 골든 변경 금지. 실제 Free 및 기기 음성 기능 미검증.
- 미완료: 원어민 회화 기준 Sol 실제 신규 카드 생성 프롬프트 보강, 기존 카드 비파괴 확장, 실제 촬영 시각/시간대·계절/날씨 근거 연동, 개념별 누적 지도/적응형 자발 대화/자기 생각 입력, 이미지 연상 UI, 녹음 비교, YouGlish 가림 개선. 단순 로컬 도감을 전체 Sol 학습 발전의 완료로 선언하지 말 것. 사진 없는 기본 학습과 개인 생활 기반 생성형 학습을 연결하고 필요한 권한/검증 확보. 추가 사용량/비용 자동 증가 금지.
