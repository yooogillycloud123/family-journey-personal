# 모아 자료 수집기 (Claude 도구 브랜치)

폰 저장공간을 폴더 안까지 전부 뒤져서, 모아 R795 소스 대조에 필요한 원본 파일을 `다운로드/moa_sources_날짜_시간.zip` 하나로 묶는 안드로이드 앱이다.

- 이 브랜치는 main과 이력을 공유하지 않는 별도 브랜치다. 모아 골든·배포 브랜치와 main은 건드리지 않는다.
- 찾는 원본: R725·R727 소스, native_sources.json, R753 native, R721 Release_And_Source, R245·R249·R251 SOURCE_ONLY, R781 두 개, PC P04 sync source.
- 이름에 source·native·소스가 들어간 파일과 .java 파일(50 MB 이하)도 같이 넣는다.
- `다운로드`와 `문서` 폴더의 파일 이름 목록(내용 없이 이름·크기·날짜)을 `_file_list.tsv`로 넣는다.
- 빌드: `.github/workflows/moa-collector-apk.yml` → `build.sh` (javac → d8 → aapt2 → zipalign → apksigner). 결과 APK는 `dist/moa-collector.apk`로 이 브랜치에 다시 커밋된다.
- 서명 키는 이 브랜치의 Actions 캐시에만 있고 저장소에는 커밋하지 않는다.
