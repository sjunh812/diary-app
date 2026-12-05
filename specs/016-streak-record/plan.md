# 계획: 연속 기록과 연속 알림

**스펙**: [spec.md](spec.md) · **브랜치**: `feat/streak-record` · **작성**: 2026-12-03

## 요약

일기 날짜에서 연속·최장·지금까지 쓴 날을 세어 홈 상단바 칩, 기록 시트, 저장 토스트, 기념일 카드와 공유 이미지로 보인다. 알림은 쓰기 알림과 따로 연속 알림을 더한다. 새 라이브러리와 저장 형식 변경 없이 지금 모듈 안에서 만든다.

## 기술 맥락

CLAUDE.md 아키텍처 그대로(Compose Multiplatform, Room 3, DataStore, Koin, Navigation 3). 숫자는 `EntryDao`의 날짜 목록에서 순수 함수로 센다. 공유 이미지는 Compose로 그려 비트맵으로 만들고 플랫폼 공유 창으로 넘긴다(`EntryMenu.kt`의 공유 방식을 따름).

## 코드 자리

| 자리 | 무엇 |
| --- | --- |
| `shared/core/model/.../AdvancedStats.kt` | `longestRun`을 꺼내 `Streak`(지금·최장·쓴 날·끊긴 적 있음·첫날)과 기념일 사다리 순수 함수로. 고급 통계도 같은 함수 |
| `shared/core/database/.../EntryDao.kt` | 휴지통 뺀 일기 날짜 흐름(오늘 이하), 해마다 기분 수, 최근 30편 저장 시각 |
| `shared/core/data/` 새 `streak/StreakRepository.kt` | 연속 흐름, 자정 다시 셈, 띄울 기념일 고르기, 띄운 기념일 기록 |
| `shared/core/datastore/` 새 `StreakStore.kt` | 마지막 연속 기념일과 그 연속 첫날, 마지막 쓴 날 기념일, 알림 권한 물음 여부 |
| `shared/core/data/.../reminder/ReminderRepository.kt` | 쓰기 알림 문구(오늘 씀·연속 숫자), 연속 알림 시각 계산과 예약 |
| `shared/core/platform/.../ReminderScheduler.kt`, `AndroidReminderScheduler.kt`, `IosNotifications.kt` | 연속 알림 채널·식별자 따로. Android는 울릴 때 오늘 일기 확인 |
| `shared/feature/home/HomeScreen.kt`·`HomeViewModel.kt` | `TopActions`에 칩, 기록 시트 |
| `shared/app/.../scaffold/AppShellViewModel.kt` | 저장 뒤 순서: 전면 광고 → 기념일 카드 또는 토스트, 리뷰 창 미룸 |
| `shared/core/ui/` 새 `streak/` | 기념일 카드, 그림(얼굴·점·달 칸·막대), 공유 이미지 |
| `shared/core/data/AdRepository.kt` | 공유 보상형: `watchReward` 재사용, 보상은 그 공유 한 번 |
| `shared/feature/settings/ReminderSettingsScreen.kt` | 연속 알림 줄 |
| 문자열 | 각 모듈 `values*/strings.xml` 여덟 언어 |

## Constitution Check

| 원칙 | 지키는 자리 |
| --- | --- |
| I 기록 | 저장 형식 그대로. DB에서 늘 다시 셈 |
| II 개인정보 | 공유·알림에 내용·기분 이름·장소 없음. 저장 시각은 기기 안에서만 |
| III 무료·광고 | 전부 무료. 상세·작성 화면 광고 없음 그대로. 공유 보상형은 `docs/business.md` 고침 |
| IV 서버 | 없음 |
| V 심플 | 칩 중립색, 기존 시트·토스트 부품 |
| VI 기기 | 폰·태블릿·Android·iOS 같은 동작 |

## 열린 결정

- 칩 아이콘과 상태 표현: 4단계 디자인에서 레퍼런스 두세 안.
- 공유 이미지 비트맵 만드는 법(Compose `GraphicsLayer` 캡처 등): 개발 전에 두 플랫폼에서 확인.

## 시험

- `commonTest`: 연속 세기(자정·시간대·휴지통·미래 일기·메우기), 기념일 고르기(여러 개 넘김, 같은 연속 재표시 없음, 끊긴 뒤 새로, 쓴 날은 끊긴 적 있을 때만, 겹치면 연속), 평소 시각 계산, 연속 알림 보낼지, 쓰기 알림 문구.
- `iosTest`: 칩 보임·숨김, 큰 글자 상단바, 기념일 카드 동작 줄이기.
- 기기: Android Doze·재부팅 뒤 연속 알림, iOS 알림 예약 갱신.
