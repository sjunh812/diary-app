# 작업 목록: 날씨·장소 자동 입력

**입력**: [spec.md](spec.md), [plan.md](plan.md), [research.md](research.md), [prototype.md](prototype.md)
**선행**: 스펙 002(쓰기 화면 칩·시트, `weatherAutoFilled`, 장소 [내 위치]), 맥락 팁(`ContextTips`)

## 1단계: 화면

- [x] T001 Figma 프로토타입 "프로토타입 · 날씨·장소 자동 입력"과 시안, 사용자 확정(2026-11-29) `prototype.md`
- [x] T002 Figma "화면" 2 일기 "쓰기 · 날씨·장소 자동 입력 (S2-a)", 6 설정 "편의 기능 (G6)" 줄과 상태 16장, 맥락 팁 옅게(앱 전체), `/figma-audit`
- [x] T003 디자인 점검 `design-review.md`(프로토타입과 견준 기록 포함)

## 2단계: 바탕

- [x] T004 새 모듈 `shared/core/weather`(빌드, `settings.gradle.kts`), `WeatherSource`·`WeatherResult`
- [x] T005 시험 먼저: 기호 바꾸기 표(R2 모든 줄, 꼬리, 모르는 기호), 시간 칸 고르기(R3), 좌표 뭉개기, 캐시와 `Expires`, 오프라인·HTTP 실패·잘못된 JSON `shared/core/weather/src/commonTest`
- [x] T006 `MetNorwayWeather`, `MetSymbols`, HTTP 클라이언트(Android OkHttp, iOS Darwin, 8초) `shared/core/weather/src`
- [x] T007 `PlaceFinder`가 좌표를 함께 돌려줌(`PlaceLookup.Found(name?, point)`, `GeoPoint`), Android·iOS, [내 위치] 쓰는 곳 맞춤 `shared/core/platform`, `shared/feature/write/.../WriteSheets.kt`
- [x] T008 설정: `AutoFillSettings(weather, place)`, 위치 물은 적 있음, 권한 꺼짐 팁 날짜. 백업하지 않음 `shared/core/model`, `shared/core/datastore`, `shared/core/data/.../autofill/AutoFillPreferences.kt`, `core/testing` 대역
- [x] T009 시험 먼저: `AutoFill`(켜진 칸만, 위치 실패·권한·기기 위치 꺼짐 원인, 날씨만 실패, 장소 이름 없음) `shared/core/data/src/commonTest`
- [x] T010 `AutoFill` `shared/core/data/.../autofill/AutoFill.kt`, Koin 연결 `shared/app/.../di`

## 3단계: US1 처음 알고 켠다 (P1)

- [x] T011 [US1] 위치 권한 묻기를 `core/ui`로 옮기고 상태(허용·묻지 않음·다시 물을 수 있음·다시 묻지 못함) 판정 `shared/core/ui/.../LocationAccess*.kt`
- [x] T012 [US1] 시험 먼저: 편의 기능 화면 모델(켜기·끄기, 거부 뒤 꺼진 채, 다시 묻지 못함, 권한 꺼짐 안내, 기기 위치 꺼짐) `shared/feature/settings/src/commonTest`
- [x] T013 [US1] `ConvenienceViewModel`, `ConvenienceSettingsScreen`(G6 B2·B4·B5·B6·C2), 프리뷰 `shared/feature/settings`
- [x] T014 [US1] 설정 일기 묶음 "편의 기능" 줄(C1), 화면 연결(폰·태블릿 오른쪽 칸) `shared/feature/settings/.../SettingsScreen.kt`, `shared/app/.../settings`
- [x] T015 [US1] 처음 알리기 팁 `ContextTip.AUTO_FILL`, 쓰기 칩 줄 아래 [켜기] → 편의 기능 `shared/core/model/.../Welcome.kt`, `shared/feature/write`, `shared/app`
- [x] T016 [US1] iOS 위치 권한 설명 여덟 언어 `iosApp/iosApp/*.lproj/InfoPlist.strings`

## 4단계: US2·US3 받고, 고친다 (P1)

- [x] T017 [US2] 시험 먼저: 오늘 새 일기만 받음(지난 날짜·수정·이어 쓰기·임시 저장 복원 안 함), 빈 칸만, 손댄 칸은 덮지 않음(날씨 고름·선택 안 함·장소 적음·최근 장소), 날짜 바꾸면 멈춤, 저장·닫기 중 멈춤, 늦게 보이기·최소 보이기, 실패 원인, 다시 시도, 같은 날씨 다시 누르면 남음 `shared/feature/write/src/commonTest/.../WriteAutoFillTest.kt`
- [x] T018 [US2] 자동 입력 상태(`AutoSlot`), 받기 시작·멈춤, 결과 넣기. 화면 모델이 커져 `AutoFillSession`으로 뗌 `shared/feature/write/.../AutoFillSession.kt`, `WriteViewModel.kt`
- [x] T019 [US2] 쓰기 칩: 찾는 중 점(L1), 채움 톡(F5), 동작 줄이기 `shared/feature/write/.../WriteScreen.kt`
- [x] T020 [US3] 날씨 시트 줄(가져오는 중·자동으로 넣은 날씨·실패와 [다시 시도]/[설정 열기]), 장소 시트 입력 칸 찾는 중·[내 위치] 숨김·실패 줄 `shared/feature/write/.../WriteSheets.kt`
- [x] T021 [US2] 화면 시험: 시트의 받는 중 줄, 실패 줄 `shared/feature/write/src/iosTest/.../WeatherAutoLineUiTest.kt`

## 5단계: US4·US5 권한, 다른 나라 (P2)

- [x] T022 [US4] 권한 꺼짐 팁(하루 한 번, 다른 팁이 떴어도), 권한 켜거나 끄면 끝 `shared/feature/write`, 시험
- [x] T023 [US5] 오픈소스 라이선스에 "날씨 정보 제공: MET Norway" `shared/feature/settings/.../LicenseNotices.kt`
- [x] T024 문자열 여덟 언어 `composeResources/values*/strings.xml`

## 6단계: 문서와 확인

- [x] T025 `docs/design.md`(편의 기능, 자동 입력 칩·시트 줄), `docs/DECISIONS.md`, `docs/release.md` 위치정보법·데이터 보안 줄(문구는 출시 때 확인)
- [ ] T026 CI 묶음(`spotlessCheck designTokenCheck coroutineSafetyCheck stringResourceCheck unusedImportCheck detekt :composeApp:lint allTests assembleDebug`)
- [ ] T027 에뮬레이터 한국어·다크·큰 글자·태블릿, 위치 서울·해외, 권한 거부·다시 묻지 못함·오프라인 `/emulator-check`. iOS 시뮬레이터 같은 순서
- [ ] T028 문구 humanizer·맞춤법, `/self-review`, 커밋·푸시·PR
