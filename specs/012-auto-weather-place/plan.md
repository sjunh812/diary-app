# 구현 계획: 날씨·장소 자동 입력

**브랜치**: `feat/auto-weather-location` | **작성**: 2026-11-29 | **명세**: [spec.md](spec.md) | **조사**: [research.md](research.md) | **프로토타입**: [prototype.md](prototype.md)

## 요약

설정 › 일기 › 편의 기능에서 날씨·장소 자동 입력을 따로 켜면, 오늘 새 일기를 열 때 위치를 한 번 읽어 빈 날씨·장소 칩만 채운다.
날씨는 MET Norway(뭉갠 좌표), 장소는 운영체제 주소 변환이다. 받는 동안 칩은 점 세 개(L1), 채우는 순간 톡(F5)이다. 사용자가 손댄 칸은 늦게 온 결과로 덮지 않는다.
저장 형식은 바뀌지 않는다(`weatherAutoFilled`는 이미 있다). 새 설정은 기기에만 두고 백업하지 않는다.

## 기술 배경

- 축은 스펙 001과 같다(Kotlin, CMP, Koin, DataStore, Room). 새 라이브러리는 없다. Ktor와 kotlinx.serialization은 드라이브 모듈이 이미 쓴다.
- 날씨: 새 모듈 `shared/core/weather`. `WeatherSource` 인터페이스와 `MetNorwayWeather`(research R1~R3).
- 위치: `PlaceFinder`가 좌표도 돌려준다(`PlaceLookup.Found.point`). 좌표는 메모리에서만 쓴다.
- 잇기: `shared/core/data`의 `AutoFill`이 설정·권한을 보고 위치 → 장소·날씨를 차례로 내보낸다(`Flow<AutoFillUpdate>`).
- 시험: `commonTest`(기호 바꾸기 표, 시간 칸 고르기, 캐시와 `Expires`, 좌표 뭉개기, 쓰기 화면 모델의 채우기·손댄 칸·날짜 바꾸기·저장 중 멈춤, 팁 조건, 설정 화면 모델), `iosTest`(편의 기능 화면, 시트의 받는 중·실패 줄), Ktor `MockEngine`.
- 성능(SC-002): 받기는 화면 모델 코루틴에서 돌고 첫 프레임을 막지 않는다. 쓰기 화면을 여는 시간은 켜기 전과 견준다.

## 헌법 점검

| 원칙 | 이 계획에서 지키는 자리 |
| --- | --- |
| I 기록은 잃지 않는다 | 저장 형식 그대로. 빈 칸만 채우고 손댄 칸은 덮지 않음(SC-004 시험). 받는 중 저장해도 저장은 그대로 끝남 |
| II 일기는 사용자 것 | 켠 사람만, 오늘 새 일기를 열 때만. 좌표는 메모리에서만, 날씨 서비스에는 둘째 자리로 뭉갬. 로그·통계에 좌표·장소·날씨 없음(통계는 켜고 끈 것만) |
| III 무료 기능·광고 | 무료. 편의 기능 화면은 설정 안이라 광고 없음 |
| IV 돈 드는 서버 없음 | 기기에서 MET Norway를 바로 부름. 키·서버 없음 |
| V 심플 | 칩·시트·맥락 팁·설정 줄 모두 있는 부품. 새 부품은 칩 안 점(`DiaryLoadingDots` 재사용) |
| VI 어떤 기기에서도 | 공통 코드 하나, 위치만 expect/actual. 태블릿 옆 칸 쓰기도 같은 화면 모델 |
| VII 근거 | spec 레퍼런스, research R1~R7 |

설계 뒤 다시 봄: 위반 없음.

## 구조

```text
shared/core/model/.../AppSettings.kt                 autoFill(weather, place)
shared/core/model/.../Welcome.kt                     ContextTip.AUTO_FILL
shared/core/datastore/.../SettingsStore.kt           auto_weather, auto_place, location_asked, location_tip_day
shared/core/data/.../SettingsRepository.kt           setAutoFill, locationAsked, locationTipShown
shared/core/data/.../autofill/AutoFill.kt            위치 → 장소·날씨 내보내기
shared/core/platform/.../PlaceFinder.kt              Found(name?, point), GeoPoint, LocationPermission
shared/core/platform/.../{Android,Ios}PlaceFinder.kt 좌표 함께
shared/core/weather/                                 새 모듈: WeatherSource, MetNorwayWeather, MetSymbols, 캐시
shared/core/ui/.../LocationAccess.kt                 write에서 옮김. 권한 상태·다시 묻기 판정
shared/feature/write/.../WriteViewModel.kt           자동 입력 상태(AutoSlot), 손댄 칸, 팁
shared/feature/write/.../WriteScreen.kt, WriteSheets.kt  찾는 중 칩, 시트 줄, 칩 줄 아래 팁
shared/feature/settings/.../ConvenienceSettingsScreen.kt, ConvenienceViewModel.kt
shared/feature/settings/.../SettingsScreen.kt        일기 묶음 "편의 기능" 줄
shared/feature/settings/.../LicenseNotices.kt        날씨 정보 제공: MET Norway
shared/app/.../navigation, settings entries          편의 기능 화면 연결, 쓰기 팁 [켜기]
composeResources values*/strings.xml                 8개 언어
iosApp/iosApp/*.lproj/InfoPlist.strings             위치 권한 설명
```

## 데이터 흐름

```text
WriteViewModel(새 오늘 일기, 빈 칸) → AutoFill.fill(want) ─┬→ PlaceFinder.find() → Place(name) / 실패 원인
                                                         └→ WeatherSource.current(point.rounded) → Weather / 실패 원인
AutoFillUpdate → WriteViewModel: 손대지 않은 칸만 채움, AutoSlot(Idle/Finding/Failed)
설정 화면 → ConvenienceViewModel → SettingsRepository.setAutoFill (launchWrite)
```

상태의 주인: 켜짐은 설정 저장소, 권한은 운영체제, 받는 중·손댄 칸은 쓰기 화면 모델이다.

## 위험과 막는 방법

- **사용자 값을 덮음**: 칸마다 "손댐" 표시를 화면 모델이 갖고, 결과를 넣기 직전에 본다. 시험으로 고정.
- **지난 날짜에 지금 날씨**: 오늘 새 일기에서만 시작하고, 날짜를 바꾸면 받기를 멈춘다(FR-017).
- **좌표가 남음**: 좌표 타입은 `toString`을 가리고 저장 타입에 없다. 임시 저장본·로그 시험(SC-003).
- **깜빡임**: R4 늦게 보이기·최소 보이기.
- **권한 창이 쓰기 화면에서 뜸**: 쓰기 화면은 묻지 않는다. 설정에서 켤 때만 묻는다.
- **MET 한도**: 캐시와 `Expires`, 하루 한 번 꼴 호출.

## 열린 결정

research.md "열린 결정" 1~3. 셋 다 출시 전 일이라 개발을 막지 않는다.
