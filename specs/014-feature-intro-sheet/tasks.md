# 작업: 새 기능 안내 시트

**스펙**: [spec.md](spec.md) · **계획**: [plan.md](plan.md)

## 준비

- [ ] T001 Figma "프로토타입 · 시안" 페이지 "프로토타입 · 새 기능 안내 시트" 섹션: 홈 → 시트 → 기분 테마, 닫기, 태블릿, 다크, 큰 글자. `prototype.md`에 흐름. 사용자 확정
- [ ] T002 Figma "화면" 페이지 "1 시작" 묶음에 "새 기능 안내 (S?)" 줄과 상태 줄. `docs/design.md`에 시트 규칙 한 줄
- [ ] T003 디자인 점검 `design-review.md`

## US1·US3 한 번만, 겹치지 않게 (P1)

- [ ] T010 `shared/core/model/.../Welcome.kt` `FeatureIntro`
- [ ] T011 `shared/core/datastore/.../WelcomeStore.kt` `INTROS_SEEN`, `introsSeen`
- [ ] T012 `shared/core/data/.../FeatureIntroRepository.kt`와 `commonTest` `FeatureIntroRepositoryTest`
- [ ] T013 `shared/feature/welcome/.../WelcomeViewModel.kt` 온보딩을 마칠 때 `skipAll()`, 시험
- [ ] T014 `shared/app/.../scaffold/FeatureIntroViewModel.kt`와 `FeatureIntroViewModelTest`

## US2 시트와 이동 (P1)

- [ ] T020 `shared/feature/welcome/.../FeatureIntroSheet.kt`, `FeatureIntroArt.kt`, 문자열 여덟 언어
- [ ] T021 `shared/feature/welcome/.../preview/FeatureIntroSheetPreviews.kt`
- [ ] T022 `shared/app/.../scaffold/AppScaffold.kt` 시트 그리기, [기분 테마 보기] → 설정 `MoodThemeSettingsKey`
- [ ] T023 `iosTest` `FeatureIntroSheetUiTest`

## 마무리

- [ ] T030 `docs/DECISIONS.md`(스펙 004 US3 결정 바뀜), 스펙 004 US3에 한 줄
- [ ] T031 에뮬레이터·시뮬레이터 확인(업데이트, 새 설치, 1.7.4 이전, 잠금, 태블릿, 다크, 큰 글자)
- [ ] T032 셀프 리뷰, PR
