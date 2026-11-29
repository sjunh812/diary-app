# 조사: 날씨·장소 자동 입력

**스펙**: [spec.md](spec.md) | **작성**: 2026-11-29

## R1. 날씨 받는 법(MET Norway Locationforecast 2.0)

- **결정**: `GET https://api.met.no/weatherapi/locationforecast/2.0/compact?lat=<둘째 자리>&lon=<둘째 자리>`. 키 없음. `User-Agent`에 앱 이름·버전과 사이트 주소(`OneDayDiary/<버전> https://sjunh812.pages.dev`)를 넣는다. 개인 메일은 넣지 않는다.
- **근거**: 약관은 고유한 User-Agent와 연락처, 좌표 소수 넷째 자리 이하, `Expires` 전 재요청 금지를 요구한다([약관](https://api.met.no/doc/TermsOfService)). 둘째 자리(약 1km)는 약관보다 거칠어 개인 위치가 덜 드러나고(헌법 II), 같은 동네끼리 캐시를 나눠 쓴다.
- **확인(2026-11-29)**: 서울(37.57, 126.98)로 불러 200, `Expires` 약 30분, 시간 칸 88개. 앞쪽 칸에 `next_1_hours.symbol_code`가 있고 사흘 뒤부터는 `next_6_hours`만 있다.
- **캐시**: 뭉갠 좌표를 열쇠로 응답을 메모리에 두고 `Expires`까지 다시 부르지 않는다. 파일에 쓰지 않는다. 앱이 꺼지면 사라진다.
- **뺀 것**: Open-Meteo(광고 있는 앱은 유료), WeatherKit(Android에 서명 서버 필요), 기상청(키·한도·출처 두 벌, spec 근거).

## R2. 날씨 기호를 우리 7종으로

`symbol_code`의 `_day`·`_night`·`_polartwilight` 꼬리를 떼고 아래 순서로 맞춘다. 먼저 맞는 줄이 이긴다.

| MET 기호(꼬리 뗀 것) | 우리 날씨 | 까닭 |
| --- | --- | --- |
| `*sleet*` | 진눈깨비 | 눈비 섞임 |
| `*snow*` | 눈 | |
| `*rain*`(소나기·뇌우 포함) | 비 | 일기에는 비 여부가 중요 |
| `clearsky` | 맑음 | |
| `fair` | 구름 조금 | MET "대체로 맑음" |
| `partlycloudy` | 구름 많음 | 기상청 "구름많음"과 같은 뜻 |
| `cloudy`, `fog` | 흐림 | 안개는 흐림으로 |
| 그 밖(모르는 기호) | 넣지 않음 | 틀린 값보다 빈 칩 |

`*thunder*`만 있는 기호는 MET 목록에 없다(뇌우는 늘 비·눈·진눈깨비와 함께 온다, [기호 목록](https://api.met.no/weatherapi/weathericon/2.0/documentation)).

## R3. 어느 시간 칸을 쓰나

- **결정**: 지금 시각을 품는 칸(`time ≤ 지금 < time+1시간`)의 `next_1_hours`. 없으면 지금 이후 첫 칸의 `next_1_hours`, 그것도 없으면 `next_6_hours`.
- **근거**: spec Edge Cases "일기를 연 시각에 가장 가까운 예보 한 칸".

## R4. 시간 제한과 깜빡임

| 값 | 정한 값 | 근거 |
| --- | --- | --- |
| 위치 읽기 | 지금 `PlaceFinder` 그대로(Android 8초·전체 10초, iOS 15초+주소 8초) | 이미 출시해 쓰는 값 |
| 날씨 요청 | 연결·응답 합쳐 8초 | 위치까지 합쳐 SC-001 5초 목표를 대부분 지키고 실패도 20초 안에 끝남 |
| "찾는 중" 늦게 보이기 | 300ms 안에 끝나면 찾는 중 없이 바로 채움 | Material 진행 표시 `showDelay` 꼴 |
| 최소 보이기 | 보였으면 600ms는 보임 | Material `minHideDelay` 꼴 |

## R5. 위치 권한 판정

| 상태 | Android | iOS | 켤 때 |
| --- | --- | --- | --- |
| 허용 | 정확·대략 둘 중 하나 | WhenInUse·Always | 바로 켬 |
| 묻지 않음 | 허용 아님 + 묻은 적 없음 | NotDetermined | 시스템 창(B3) |
| 다시 물을 수 있음 | 거부 + `shouldShowRequestPermissionRationale` | 없음 | 시스템 창 |
| 다시 묻지 못함 | 거부 + 묻은 적 있음 + rationale 거짓 | Denied·Restricted | 창 없이 B6 |

- 묻은 적 있는지는 기기 설정 저장소에 남긴다(Android가 첫 거부 전과 영구 거부를 같은 값으로 주기 때문, [권한 요청](https://developer.android.com/training/permissions/requesting)).
- 시스템 창에서 거부하면 켜지 않고 B4 문구. 대략 위치만 받아도 켠다.

## R6. 코드 자리

- **결정**: 날씨는 새 모듈 `shared/core/weather`(Ktor·직렬화, 드라이브 모듈과 같은 꼴). 위치는 `shared/core/platform`의 `PlaceFinder`를 넓혀 좌표도 돌려준다(메모리에서만). 둘을 잇는 "지금 날씨·장소 받기"는 `shared/core/data`의 `AutoFill`. 설정 화면은 `shared/feature/settings`, 쓰기 화면은 `shared/feature/write`.
- **근거**: Now in Android는 네트워크를 `core/network`로 따로 둔다. `core/data`가 Ktor를 끌어오지 않게 하고, 날씨 출처를 한 인터페이스(`WeatherSource`) 뒤에 둔다(FR-012).

## R7. 하루 한 번 권한 꺼짐 팁

- **결정**: 처음 알리기 팁은 앱의 `ContextTip`(한 번 보면 끝)에 `AUTO_FILL`로 더한다. 권한 꺼짐 팁은 고칠 때까지 날마다 다시 떠야 해 `ContextTip`에 넣지 않고, 마지막으로 보인 날을 기기 설정 저장소에 둔다. 그날 다른 팁이 떴어도 띄운다(`docs/design.md` 쓰기 화면 팁 규칙).

## 열린 결정

| # | 무엇 | 권장 | 정하는 때 |
| --- | --- | --- | --- |
| 1 | 날씨 서비스로 좌표를 보내는 것이 위치기반서비스 신고 대상인지 | 출시 전에 위치정보지원센터 안내를 다시 읽고 사용자에게 묻는다. 2026-11-11에는 기기 안 주소 변환만이라 문의하지 않기로 했다 | 출시 전 |
| 2 | MET Norway 한국 날씨가 기상청과 맞는지 | 서울·부산을 며칠 견준다. 크게 다르면 한국만 기상청(FR-012) | 출시 전 |
| 3 | 처리방침·Play 데이터 보안·App Store 라벨 문구 | 닫음(2026-11-30 사용자 확인). 처리방침 1·4항에 적고 12월 7일 시행. 스토어 신고는 업데이트를 낼 때 | 닫음 |
