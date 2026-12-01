# 작업: 새 기능 안내 시트

**스펙**: [spec.md](spec.md) · **계획**: [plan.md](plan.md)

## 준비

- [x] T001 Figma "프로토타입 · 시안" 페이지 "프로토타입 · 새 기능 안내" 섹션: 홈 → 시트 → 기분 테마, 닫기, 태블릿, 다크, 큰 글자. `prototype.md`에 흐름. 사용자 확정
- [x] T002 Figma "화면" 페이지 "1 시작" 묶음에 "새 기능 안내 (W6)" 줄과 상태 줄. `docs/design.md`에 시트 규칙 한 줄
- [x] T003 디자인 점검 `design-review.md`

## US1·US3 한 번만, 겹치지 않게 (P1)

- [x] T010 `shared/core/model/.../Welcome.kt` `FeatureIntro`
- [x] T011 `shared/core/datastore/.../WelcomeStore.kt` `INTROS_SEEN`, `introsSeen`
- [x] T012 `shared/core/data/.../WelcomeRepository.kt` `dueIntro`·`introShown`, `FeatureIntroRules.kt` `isKnown`, `commonTest` `FeatureIntroTest`
- [x] T013 편지·온보딩을 지난 실행은 건너뛰고 다음 실행에 띄우기(`DefaultWelcomeRepository`가 이번 실행에 편지·온보딩을 지났는지 기억), 시험
- [x] T014 `shared/app/.../scaffold/FeatureIntroViewModel.kt`와 `FeatureIntroViewModelTest`

## US2 시트와 이동 (P1)

- [x] T020 `shared/feature/welcome/.../FeatureIntroSheet.kt`(그림 포함), `DiaryBottomSheet` 그림 자리, 문자열 여덟 언어
- [x] T021 `shared/feature/welcome/.../preview/FeatureIntroPreviews.kt`
- [x] T022 `shared/app/.../scaffold/AppScaffold.kt` 시트 그리기, [기분 테마 보기] → 설정 `MoodThemeSettingsKey`
- [x] T023 `iosTest` `FeatureIntroSheetUiTest`

## 마무리

- [x] T030 `docs/DECISIONS.md`(스펙 004 US3 결정 바뀜), 스펙 004 US3에 한 줄
- [x] T031 에뮬레이터·시뮬레이터 확인(업데이트, 새 설치, 1.7.4 이전, 잠금, 태블릿, 다크, 큰 글자)
- [ ] T032 셀프 리뷰, PR
