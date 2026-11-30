# 계획: 새 기능 안내 시트

**스펙**: [spec.md](spec.md) · **브랜치**: `feat/feature-intro-sheet` · **작성**: 2026-11-30

## 요약

업데이트 뒤 홈에서 주요 기능을 한 번 알리는 시트를 만든다. 첫 안내는 기분 테마다. 새 기술은 쓰지 않고 스펙 004의 맥락 팁 구조(본 id를 시작 흐름 설정에 남김)를 넓힌다. 안내 하나는 "id, 건너뛰기 조건, 그림, 문구, 이동할 곳"이고, 다음 기능은 안내 하나만 더한다.

## 기술 맥락

CLAUDE.md 아키텍처 그대로다. Compose Multiplatform, Koin, Navigation 3, DataStore(시작 흐름 상태 `WelcomeStore`). 새 라이브러리 없음.

## 코드 자리

| 자리 | 무엇 |
| --- | --- |
| `shared/core/model/.../Welcome.kt` | `enum class FeatureIntro(val id: String)`. 순서는 나온 순서, 첫 값 `MOOD_THEMES("mood_themes")` |
| `shared/core/datastore/.../WelcomeStore.kt` | `INTROS_SEEN` 문자열 집합, `introsSeen(ids)`. 백업에 넣지 않는 기기 설정 |
| `shared/core/data/.../WelcomeRepository.kt` | `dueIntro(): FeatureIntro?` 안 본 안내 중 가장 새것 하나, 이번 실행에 편지·온보딩을 지났으면 null, 건너뛰기 조건은 `introKnown`. `introShown(intro)`(뜨는 순간, 더 옛 안내도 함께) |
| `shared/core/data/.../FeatureIntroRules.kt`(새) | `FeatureIntro.isKnown(settings)` 기분 테마: 기본이 아닌 테마 |
| `shared/feature/welcome/.../FeatureIntroSheet.kt`(새) | 시트 화면. 그림 칸, 제목, 설명 줄, 주 버튼, [닫기]. 안내별 내용은 `FeatureIntroContent`(그림, 문자열 리소스, 버튼 이름) |
| `shared/app/.../scaffold/FeatureIntroViewModel.kt`(새) | 실행마다 한 번 `due()`를 묻고, 홈 탭이 앞이고 다른 시트·잠금·꼭 필요한 업데이트가 없을 때 띄울 안내를 상태로 냄. 띄우기 전까지 설정을 지켜보다 그 기능을 쓰기 시작하면 거두고, 뜨면 `shown()`, 통계 `feature_intro`(id, `shown`·`open`·`dismiss`) |
| `shared/app/.../scaffold/AppScaffold.kt` | 홈 위에 시트를 그림. [기분 테마 보기]는 설정 탭으로 가서 `MoodThemeSettingsKey`를 엶 |
| 문자열 | `shared/feature/welcome/.../composeResources/values*/strings.xml` 여덟 언어 |
| 프리뷰 | `shared/feature/welcome/.../preview/FeatureIntroPreviews.kt` 한국어 라이트·다크·태블릿·큰 글자 |

## 띄우는 순서

1. 잠금 → 기록 이전 → 편지·온보딩 → 홈. 편지·온보딩을 이번 실행에 지났으면 이번 실행에는 띄우지 않는다. 저장 값 없이 이번 실행의 시작 단계(`WelcomeStep`이 `DONE`이 아니었음)로 안다. 다음 실행에 뜬다.
2. 홈 탭이 앞이고 다른 시트(평점 요청, 쓰던 글 이어 쓰기, 광고 안내, Plus 시트)와 꼭 필요한 업데이트 안내가 없을 때만 띄운다. 그동안은 기다렸다가 이번 실행 안에서 홈이 비면 띄우고, 그대로 끝나면 다음 실행으로 넘긴다. 조건은 `introCanShow`(홈이 맨 앞, 다른 시트·광고 안내 없음, 홈 맨 위 카드를 다 읽었고 꼭 필요한 업데이트 안내가 아님) 한 곳에서 정한다.
3. 시트가 뜨는 순간 `seen`을 기록한다. 끄거나 회전해도 다시 뜨지 않는다.
4. 새 버전 홈 카드와 맥락 팁 줄은 홈 안의 줄이라 그대로 두고 시트가 그 위에 뜬다.

## Constitution Check

| 원칙 | 이 계획에서 지키는 자리 |
| --- | --- |
| I 기록 | 일기·사진·백업 형식 그대로. `WelcomeStore`에 집합 하나 |
| II 개인정보 | 통계는 안내 id와 결과만 |
| III 무료·광고 | 시트에 광고·가격·결제 없음. 전면 광고 규칙 그대로 |
| IV 서버 | 원격 설정 없이 앱에 담음 |
| V 심플 | 시트 규격·토큰만, 강조 두 곳 |
| VI 기기 | 폰 시트, 넓은 화면은 가운데 대화상자 폭. 두 플랫폼 공통 코드 |
| VII 근거 | spec.md "근거" |

## 시험

- `commonTest`: `FeatureIntroTest`(안 본 것 중 새것 하나, 테마를 바꾼 사람은 건너뜀, 본 뒤 다시 없음, 옛 안내 함께 기록), `FeatureIntroViewModelTest`(한 실행 한 번, 뜰 때 기록·통계, 띄우기 전에 기능을 쓰기 시작하면 거둠, 다른 화면이 앞에 와 접은 뒤 다시 띄워도 한 번만 셈), `IntroCanShowTest`(홈이 아니면, 다른 시트·광고 안내가 있으면, 맨 위 카드를 읽는 중이면, 꼭 필요한 업데이트면 안 띄움).
- `iosTest`: `FeatureIntroSheetUiTest`(버튼 두 개 동작, 큰 글자에서 버튼 보임).
- 에뮬레이터: 2.3.0(52) 위에 덮어 설치해 홈에서 한 번 뜨는지, 새 설치에는 안 뜨는지, 1.7.4 이전 뒤 안 뜨는지(`/emulator-check`).

## 열린 결정

- 안내의 유효기간: 지금은 새로 설치한 사람도 다음 실행에 가장 새 안내를 본다(기분 테마는 온보딩에 장이 없어 의도). 다음 안내를 더하기 전에, 안내마다 나온 버전을 적고 그 판 이후 설치한 사람이나 온보딩이 이미 다룬 기능은 건너뛰는 방식을 정한다(PR #28 리뷰).

- 시트가 뜨는 때: 앱을 열고 홈이 뜬 직후(Apple 앱들) 또는 홈에서 잠깐 머문 뒤. 프로토타입에서 고른다.
- Plus 사용자 문구를 따로 둘지. 프로토타입에서 고른다.
