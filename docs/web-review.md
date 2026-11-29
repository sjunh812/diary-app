# 웹 버전 검토

상태: 검토만 했고 정한 것은 없다. 조사일은 2026-11-24다. 라이브러리 지원은 같은 날 Maven 저장소에 `*-wasm-js` 산출물이 있는지로 확인했다.

목표는 셋이다.

- 웹에서도 일기를 쓴다.
- 웹에서 쓴 일기가 같은 드라이브 계정의 폰 앱에 저절로 보인다(반대도).
- 웹을 서버 비용 없이 배포한다.

## 결론

- 만들 수 있다. 다만 **웹보다 동기화가 먼저**다. 지금의 "스냅샷 백업 + 복원 합치기"로는 웹과 폰이 매끄럽게 이어지지 않는다. 기기마다 바뀐 일기를 드라이브에 올리는 동기화(`docs/backup.md` "여러 기기 동기화")가 있어야 한다. 동기화는 Android와 iOS 사이에도 그대로 쓸모가 있어 먼저 만들 만하다.
- 웹 기술은 CMP 웹(Kotlin/Wasm)으로 같은 화면 코드를 쓸 수 있다. 쓰는 라이브러리는 RevenueCat과 광고 SDK 말고 모두 wasm-js 산출물이 있다. 그러나 CMP 웹은 아직 Beta다. 일기장에는 **한글 입력(IME)**이 가장 큰 위험이라 먼저 시험해야 한다.
- 웹 v1은 광고·결제 없이, 드라이브 연결을 필수로, Cloudflare Pages에 정적 파일로 낸다.

## 헌법과 부딪히는 곳

| 항목 | 걸리는 원칙 | 내용 | 제안 |
| --- | --- | --- | --- |
| 브라우저 저장소는 지워질 수 있다 | I(사진과 DB는 캐시에 두지 않는다) | OPFS·IndexedDB는 브라우저가 스스로 지울 수 있다([sqlite.org](https://sqlite.org/wasm/doc/trunk/persistence.md)). Safari는 7일 동안 사이트와 상호작용이 없으면 스크립트가 쓴 저장소를 지우고, 홈 화면 웹 앱은 따로 센다([WebKit](https://webkit.org/blog/14403/updates-to-storage-policy/)). `persist()`도 Safari 17에서 늘 false라는 보고가 있다([WebKit 버그](https://bugs.webkit.org/show_bug.cgi?id=271401)) | 웹은 드라이브 연결 없이는 쓰지 못하게 하고, 저장하면 몇 초 안에 드라이브로 올린다. 올리지 못한 일기가 있으면 화면에 남기고 창을 닫을 때 묻는다. 웹 기기 저장소는 "원본"이 아니라고 문서에 적는다(사용자 결정 필요) |
| 여러 기기 동기화는 Plus 후보 | III는 아님, `docs/business.md`·`docs/PRD.md` R3 | 동기화는 새 기능이라 유료로 해도 헌법 위반은 아니다. 하지만 동기화가 Plus면 무료 사용자의 웹은 드라이브와 이어지지 않는 섬이 되고, 위 저장소 문제로 기록을 잃을 수 있다 | 동기화를 무료로 할지, 웹 자체를 Plus로 할지 정해야 한다 |
| 플랫폼 간 구매 공유 | II(회원 계정 없음) | 지금은 계정이 없어 Plus를 스토어마다 따로 판다(`docs/business.md`). 웹에서 Plus를 알아보거나 팔려면 기기를 잇는 사용자 식별이 필요하다 | v1은 웹에서 팔지 않는다. 나중 안: 사용자 드라이브의 동기화 폴더에 둔 무작위 ID를 RevenueCat 사용자 ID로 쓴다. 이메일·비밀번호가 없는 ID지만, 기기를 잇는 식별이라 회원 계정에 가까운 회색 지대다 |
| 웹 광고 | II(광고에 일기 내용 금지), III(행동 화면 광고 금지) | AdSense는 평가할 수 없는 콘텐츠(로그인 뒤 콘텐츠)에서 광고를 끌 수 있다. 내용 없는 화면과 행동 목적 화면에도 금지다([게시자 정책](https://support.google.com/publisherpolicies/answer/11112688), [AdSense 정책](https://support.google.com/adsense/answer/48182)). 페이지 내용을 읽어 광고를 고르는 방식이라 원칙 II와 부딪힐 수 있다 | 웹에는 광고를 넣지 않는다 |
| 위치 [내 위치 가져오기] | II(운영체제 주소 변환만 예외) | 브라우저에는 운영체제 주소 변환이 없다. 좌표를 다른 API로 보내야 한다 | 웹에서는 위치 단추를 빼고 직접 입력만 둔다 |
| 도메인 비용 | IV(피할 수 없는 비용은 Apple 연 99달러뿐) | 무료 `*.pages.dev`로 충분하다. 다만 구글 동의 화면 브랜드 검증은 제3자 하위 주소라 반려됐다(`docs/release.md`). 웹에서도 동의 화면에 앱 이름 대신 개발자 정보가 보인다 | 무료 주소로 낸다. 자기 도메인을 살지는 사용자 결정 |
| Android·iOS와 기능이 같아야 한다 | VI | 웹은 플랫폼 기능(위젯, 알림, 생체 인증, 이전, 글꼴 받기)이 빠진다. VI는 Android·iOS 사이의 원칙이라 웹은 범위 밖이다 | 웹은 "기능을 줄인 제3의 플랫폼"이라고 헌법에 한 줄 더할지 정한다 |

## A. 기술

### CMP 웹의 상태

| 항목 | 상태 | 출처 |
| --- | --- | --- |
| CMP 웹(Kotlin/Wasm) | Beta. 1.9.0(2025-09)에서 Beta가 됐고, 2026년에 Stable 발표는 찾지 못했다 | [안정성 표](https://kotlinlang.org/docs/multiplatform/supported-platforms.html), [1.9.0 발표](https://blog.jetbrains.com/kotlin/2025/09/compose-multiplatform-1-9-0-compose-for-web-beta/) |
| 1.12 웹 변경 | 글자가 없으면 Noto 글꼴을 내려받는 자동 대체 | [1.12](https://kotlinlang.org/docs/multiplatform/whats-new-compose-112.html) |
| 1.13(EAP) 웹 변경 | 창 인셋, 대체 글꼴 주소 바꾸기·끄기, WebGL 연동 | [1.13](https://kotlinlang.org/docs/multiplatform/whats-new-compose-113.html) |
| 브라우저 | Wasm GC가 필요하다. Safari·WebKit은 18.2부터 된다 | [Wasm 설정](https://kotlinlang.org/docs/wasm-configuration.html) |
| 한글 입력 | 캔버스에 그리는 방식이라 브라우저 입력기와 이어지는 부분이 약하다. 모바일 웹 입력기 연동이 덜 됐다는 JetBrains 쪽 답(CMP-6816)과 일본어 입력 창이 안 뜬다는 보고가 있다. 한글 조합 버그를 직접 다룬 공식 자료는 찾지 못했다 | [Slack](https://slack-chats.kotlinlang.org/t/26768040/hi-i-used-compose-multiplatform-with-kotlin-js-and-kotlin-wa) |
| 내려받는 크기 | 공식 수치는 찾지 못했다. 커뮤니티 보고로 skiko.wasm 약 8MB(Brotli 약 2.5MB), 작은 앱 전체 8~13MB | [Slack](https://slack-chats.kotlinlang.org/t/16406831/question-wasmjs-compose-what-is-the-typical-size-of-wasm-fil) |
| 화면 읽기 프로그램, 검색 노출 | 확인하지 못했다 | - |

### 라이브러리

| 라이브러리 | 웹 | 근거와 할 일 |
| --- | --- | --- |
| Room 3.0.3 | 된다 | 3.0부터 JS·WasmJs 타깃. `androidx.sqlite:sqlite-web`의 `WebWorkerSQLiteDriver`가 웹 워커에서 SQLite WASM을 돌리고 OPFS에 둔다. 기본 워커는 들어 있지 않아 예제 워커를 가져와야 한다. 웹은 연결 하나만 쓴다(3.0.0-alpha04)([Room 3](https://developer.android.com/jetpack/androidx/releases/room3)) |
| `BundledSQLiteDriver` | 안 된다 | `sqlite-bundled-wasm-js` 산출물이 없다. 지금 `DatabaseFactory`, `SnapshotWriter`, `RollbackManager`가 commonMain에서 직접 부른다. 동기 API(`open`, `prepare`, `step`)를 쓰는 commonMain 파일이 10개라, 웹이 아닌 소스 세트로 옮기거나 suspend 확장 함수로 바꾼다 |
| OPFS VFS 고르기 | 조건부 | `opfs`는 COOP/COEP 헤더가 필요하다. `opfs-sahpool`은 필요 없지만 탭 두 개에서 동시에 열 수 없다([sqlite.org](https://sqlite.org/wasm/doc/trunk/persistence.md)). COOP `same-origin`은 구글 로그인 팝업을 깨뜨릴 수 있어([GIS](https://developers.google.com/identity/gsi/web/guides/get-google-api-clientid)) `opfs-sahpool`과 탭 하나만 쓰기(Web Locks)를 권한다. FTS5와 `VACUUM INTO`가 이 워커에서 되는지는 확인하지 못했다 |
| DataStore 1.3.0 | 된다 | wasm-js 산출물이 있고 localStorage·OPFS 저장을 고른다. 지금 `createWithPath`(okio 경로)라 웹 actual이 필요하다 |
| Koin 4.2.2, Navigation 3 1.2.0, lifecycle 2.11, material3 1.9.0, paging 3.5.3 | 된다 | 모두 wasm-js 산출물이 있다. 다만 Navigation 3는 브라우저 뒤로 가기·주소창 연동이 아직 없다(CMP-8924)([Navigation 3](https://kotlinlang.org/docs/multiplatform/compose-navigation-3.html)) |
| Coil 3.6.3, FileKit 0.17.0, compose-rich-editor 1.2.1, Compottie 2.3.3, Ktor 3.6.1 | 된다 | wasm-js 산출물이 있다. FileKit은 웹에서 폴더 고르기가 안 된다. 편집기는 웹 커서 버그 보고가 있어 시험한다 |
| okio | 일부 | 산출물은 있지만 브라우저에는 파일 시스템이 없다. 사진·썸네일·백업이 동기 `FileSystem`을 주입받아 쓰는데(commonMain 39곳), 브라우저 화면 스레드에서는 동기 파일 입출력을 할 수 없다. 사진 저장을 비동기 저장소 인터페이스로 바꾸는 것이 웹 작업에서 가장 크다 |
| `Dispatchers.IO` | 안 된다 | wasm에 없다. commonMain 21곳을 주입한 디스패처로 바꾼다 |
| RevenueCat | 안 된다 | KMP SDK에 wasm-js가 없다. 웹 결제는 따로(E절). 지금도 "키가 없는 빌드는 구매가 없는 무료 앱"이라 웹은 그 길을 쓰면 된다 |
| AdMob | 안 된다 | 모바일 전용. 웹은 광고 없음 |
| 생체 인증, 위젯, 알림, Play 글꼴 받기, 레거시 이전 | 웹에 없다 | 잠금은 PIN만(Web Crypto로 해시), 글꼴은 정적 파일로 둔다(글꼴마다 웹 배포 허락을 다시 본다). 알림은 Web Push가 보내는 서버를 요구해 뺀다 |

### 모듈별 어림

`expect` 선언은 commonMain에 약 30개다. 웹은 모두 actual이 필요하다.

| 모듈 | 웹에서 그대로 | 할 일 |
| --- | --- | --- |
| `core/model`, `feature/*` 대부분(home, calendar, search, insight, trash, settings, plus, welcome, backup) | 거의 그대로 | 새 타깃을 켜고 컴파일 확인. 디자인 토큰·문자열 리소스는 공통이다 |
| `core/designsystem`(expect 2), `core/ui`(9), `feature/write`(4), `feature/lock`(1), `shared/app`(4) | actual 필요 | 날짜 형식, 링크 열기, 공유, 화면 켜 두기, 줄바꿈, 테마, 카메라·위치 접근(웹은 없음), 클립보드, 광고 자리(빈 칸) |
| `core/platform`(5) | actual 필요 | 앱 파일, 이미지 줄이기(`createImageBitmap`), 포그라운드(`visibilitychange`), PIN 저장소, 기기 정보 |
| `core/database`(2) | 고침 | 드라이버를 플랫폼별로 나누고 웹 워커를 붙인다 |
| `core/drive`(1) | 고침 | Ktor JS 엔진. 인증은 새 GIS 다리 |
| `core/data`, `core/backup` | 고침이 큼 | 동기 SQLite·okio 파일 → 비동기. 묶음 파일(zip) 내보내기는 웹 v1에서 뺄 수 있다 |
| `core/migration`, `feature/migration` | 뺀다 | 1.7.4 이전은 Android 전용 |
| 새 `webApp` | 새로 | `ComposeViewport`, Koin 웹 모듈, PWA 파일, 배포 스크립트 |

## B. 동기화 설계

### 레퍼런스

| 앱 | 방식 | 계정 | 출처 |
| --- | --- | --- | --- |
| Day One | 자기 서버, 종단 간 암호화, 웹 앱 있음. 한 기기 백업만 무료라 여러 기기는 유료로 보인다 | 필요 | [Day One Sync](https://dayoneapp.com/guides/day-one-sync/) |
| Journey | 사용자 구글 드라이브의 숨은 앱 데이터 영역. 웹 앱 있음 | Journey 계정 필요 | [Journey 도움말](https://support.journey.cloud/en/categories/synchronization-cloud/articles/how-to-add-a-cloud-sync) |
| Joplin | 항목마다 파일 하나, 몇 분마다 받아 오기, 지우면 모든 기기에서 지움. 충돌이면 내 쪽을 "충돌" 노트북에 복사하고 상대 쪽으로 바꾼다 | 없음(저장소만) | [동기화 명세](https://joplinapp.org/help/dev/spec/sync/), [충돌](https://joplinapp.org/help/apps/conflict/) |
| Obsidian Sync, Standard Notes | 자기 서버 | 필요 | (조사 생략, 서버형이라 우리 원칙과 다르다) |
| Diarium | 사용자 클라우드 동기화를 유료로 판다(`docs/business.md`). 동작 방식의 공식 문서는 찾지 못했다 | 없음 | - |

계정 없이 사용자 클라우드만으로 동기화하는 앱은 Joplin 꼴(항목·변경을 파일로)이 가장 가깝다.

### 제안: 기기별 변경 기록

`docs/backup.md`에 이미 적은 방향(`changes/<기기>/<순번>.jsonl`)을 구체화한다. 데이터 모델은 준비돼 있다. 일기는 UUID, `updated_at`, `deleted_at`을 갖고, `sync_base.base_updated_at`(3자 비교 기준)과 `merge_mark`(둘 다 남김 표시), 사진의 `pending` 상태가 있다.

```text
1일 1일기 백업/
  snapshots/ media/            지금 그대로(백업 v2)
  sync/
    devices/<기기ID>.json      기기 이름, 플랫폼, 마지막 순번, 마지막으로 본 때
    log/<기기ID>/<순번>.json   저장 한 번에 파일 하나, 바뀐 일기 전체 값
```

| 항목 | 규칙 |
| --- | --- |
| 쓰기 | 기기마다 자기 폴더에만 새 파일을 더한다. 드라이브 v3에서 조건부 쓰기(If-Match)를 확인하지 못해, 두 기기가 같은 파일을 고치지 않는 꼴로 둔다 |
| 기록 내용 | 바뀐 칸만이 아니라 일기 한 편 전체 값(본문, 기분, 날씨, 장소, 즐겨찾기, 사진 해시와 순서, `updated_at`, `deleted_at`). 같은 기록을 두 번 받아도 결과가 같다 |
| 올리는 순서 | 사진 → 기록 파일. 지금 백업의 "사진 → 스냅샷 → 매니페스트"와 같은 생각이다 |
| 받기 | 다른 기기 폴더에서 내 커서보다 뒤의 파일만 읽어 순서대로 적용한다 |
| 충돌 | 지금 합치기 규칙 그대로. 내 쪽이 `sync_base` 뒤로 안 바뀌었으면 받은 값을 쓰고, 받은 `updated_at`이 기준보다 옛것이면 버린다. 양쪽 다 바뀌었으면 둘 다 남기고 `merge_mark(kept_both)`로 알린다. 같은 시각이면 기기 ID로 순서를 정한다 |
| 삭제 | 휴지통 이동은 `deleted_at`으로 퍼진다. 한쪽이 지우고 다른 쪽이 수정했으면 수정한 쪽을 살린다(원칙 I). 30일 뒤 영구 삭제는 "영구 삭제 표시"로 남겨, 오래 쉬던 기기가 되살리지 않게 한다 |
| 사진 | 받는 기기는 사진 줄을 `pending`으로 만들고 해시로 내려받는다. 웹은 볼 때 먼저 받고 나머지는 뒤에서 채운다 |
| 오프라인 | 못 올린 기록은 로컬 표(보낼 목록)에 순번대로 두고 연결되면 올린다 |
| 새 기기·오래 쉰 기기 | 최신 스냅샷을 지금 복원(합치기)으로 받고, 그 뒤의 기록만 적용한다. 매니페스트에 "이 스냅샷이 담은 기기별 순번"을 더한다(더하기만 하는 형식 변경) |
| 정리 | 모든 스냅샷이 담았고 30일 지난 기록은 휴지통에 넣는다. 그보다 오래 쉰 기기는 기록 대신 스냅샷 합치기로 따라잡는다 |
| 넣지 않는 것 | 임시 저장본, 잠금, 요금제, 기기 설정(지금 백업 규칙과 같다) |
| 시계 | `updated_at`은 기기 시계다. 시계가 틀린 기기는 지금 합치기와 같은 위험을 갖는다. 하이브리드 논리 시계로 바꿀지는 스펙에서 정한다 |

### 언제 받나

드라이브 변경 알림(`changes.watch`)은 알림을 받을 웹훅 서버가 필요해 쓰지 않는다([변경 관리](https://developers.google.com/drive/api/guides/manage-changes)). `changes.list`는 `drive.file`로 부를 수 있어([참조](https://developers.google.com/workspace/drive/api/reference/rest/v3/changes/list)) 호출 한 번으로 바뀐 것이 있는지 본다.

| 때 | Android | iOS | 웹 |
| --- | --- | --- | --- |
| 앱 열 때, 앞으로 돌아올 때 | 받기 | 받기 | 받기(`visibilitychange`) |
| 저장 뒤 | 몇 초 모아 올리기 | 같음 | 같음 |
| 앞에 떠 있는 동안 | 1~2분마다 | 같음 | 같음 |
| 뒤에 있을 때 | WorkManager 주기 작업(최소 15분) | 보장 없음, 다음에 열 때 | 없음 |

이렇게 하면 웹에서 쓰고 폰을 열었을 때 일기가 이미 와 있다. 두 화면을 함께 열어 두면 1~2분 늦을 수 있다.

## C. 브라우저에서 구글 드라이브

| 항목 | 내용 |
| --- | --- |
| 인증 | Google Identity Services 토큰 모델(`initTokenClient`). 서버에 refresh token을 둘 필요가 없고, 토큰은 짧게 살며 만료되면 다시 받는다. 화면은 팝업 창만 지원한다([토큰 모델](https://developers.google.com/identity/oauth2/web/guides/use-token-model)). 토큰은 메모리에만 두고 저장하지 않는다 |
| 클라이언트 | 같은 Cloud 프로젝트(`diary-app`)에 "웹 애플리케이션" OAuth 클라이언트를 더하고 승인된 JavaScript 원본에 웹 주소를 넣는다 |
| `drive.file`이 다른 클라이언트 파일을 보나 | 공식 문서에는 "앱이 만든 파일"이라고만 있고 같은 프로젝트의 다른 클라이언트를 다룬 문장은 없다([스코프](https://developers.google.com/workspace/drive/api/guides/api-specific-auth)). 같은 프로젝트의 Android가 올린 파일을 iOS 클라이언트가 보는 것은 2026-11-01 직접 확인했다(`docs/backup.md` "인증"). 웹 클라이언트도 같을 것으로 보지만 **확인하지 못했다**. 개발 전에 확인용 웹 페이지를 만들어 본다 |
| `drive.appdata` | 레거시 `drive.file` 백업을 못 읽고 사용자에게 안 보여 쓰지 않는다(지금 결정 그대로) |
| 검증 | `drive.file`은 비민감 스코프라 기본 검증만 필요하다(같은 문서). 브랜드 검증은 반려된 채라 동의 화면에 앱 이름이 안 뜬다 |
| CORS | 드라이브 REST는 브라우저에서 토큰으로 바로 부를 수 있다(구글 JS 빠른 시작이 브라우저에서 부른다, [빠른 시작](https://developers.google.com/workspace/drive/api/quickstart/js)). 이어 올리기(resumable)와 `alt=media` 받기가 브라우저에서 되는지는 시험한다 |
| 계정 | 동기화는 같은 구글 계정 안에서만. 웹 첫 화면에 연결한 계정 이메일을 보인다. 공용 PC를 위해 "이 브라우저에서 기록 지우기"를 둔다 |

## D. 배포

| 선택지 | 무료 한도 | 판단 |
| --- | --- | --- |
| Cloudflare Pages(추천) | 월 빌드 500회, 사이트당 파일 2만 개, 파일 하나 25MiB, `_headers` 규칙 100개, 사용자 도메인 100개. 정적 파일 대역폭 한도는 한도 페이지에 적혀 있지 않다([한도](https://developers.cloudflare.com/pages/platform/limits/)) | 이미 `sjunh812.pages.dev`를 카드 없이 쓴다. wasm 파일(약 8MB)이 25MiB 안이다. 앱은 소개 사이트와 **다른 Pages 프로젝트(다른 원본)**에 둬서 저장소와 쿠키를 나눈다 |
| Firebase Hosting(Spark) | 저장 10GB, 하루 전송 360MB([가격](https://firebase.google.com/pricing)) | 첫 방문 수 MB씩이면 하루 백 명 남짓에서 막힌다 |
| GitLab Pages | 프로젝트별 헤더를 정할 수 없다([이슈](https://gitlab.com/gitlab-org/gitlab-pages/-/issues/50)) | 예비로만 |
| GitHub Pages | 2026-11-17 계정 정지로 소개 사이트를 Cloudflare Pages로 옮겼다. 계정은 2026-11-24에 풀렸다 | 예비로만 |

- 배포는 `site/build.sh`처럼 `wrangler pages deploy`로 올린다. 소개 사이트처럼 처음에는 손으로 올린다.
- PWA: 매니페스트와 서비스 워커로 wasm·글꼴을 캐시해 두 번째부터 빨리 연다. 홈 화면에 추가하면 Safari 7일 카운터를 따로 센다.
- 처리방침·약관: 웹 항목을 더한다. 브라우저 저장소(OPFS)에 일기를 둔다는 것, 구글 로그인은 드라이브 권한만 받는다는 것, 호스팅(Cloudflare) 접속 기록, 대체 글꼴을 구글 글꼴 서버에서 받는다는 것(1.13의 `fontFallbackUrl`로 직접 올리거나 끌 수 있다). 웹에는 분석·비정상 종료 보고를 넣지 않는다. 세 곳(`docs/legal/`, Notion, Pages)을 함께 고친다.

## E. 제품

| 항목 | 제안 | 근거 |
| --- | --- | --- |
| 무료 범위 | 1.7.4 무료 기능 중 웹에서 되는 것 전부: 쓰기, 사진(한 편 10장), 기분·날씨, 달력, 검색, 통계, 휴지통, 다크 모드, PIN 잠금 | 헌법 III |
| 광고 | 없음 | 앞 표 |
| 웹 결제 | v1은 없음 | Stripe는 한국 사업자를 받지 않는다([Stripe 국가](https://stripe.com/global)). RevenueCat 웹 결제의 RevenueCat Billing·Stripe Billing은 Stripe가 필요하다([RevenueCat Web](https://www.revenuecat.com/docs/web/overview)). 남는 길은 Paddle(판매자 대행, 5% + 50센트, 한국 지원 국가)([가격](https://www.paddle.com/pricing), [국가](https://developer.paddle.com/concepts/sell/supported-countries-locales)). 어느 쪽이든 사용자 식별이 필요하다(II) |
| 모바일에서 산 Plus를 웹·다른 플랫폼에서 | 나중 | Apple은 다른 플랫폼에서 산 것을 앱 안에서도 인앱 결제로 팔면 쓰게 해 준다(3.1.3(b), [가이드라인](https://developer.apple.com/app-store/review/guidelines/)). Play 결제 정책에서 같은 내용을 찾지 못했다([정책](https://support.google.com/googleplay/android-developer/answer/9858738)) |
| 웹 v1에서 빼는 것 | 위젯, 알림, 생체 인증, 위치 가져오기, 카메라 촬영, 레거시 이전, 묶음 파일 내보내기·불러오기, 글꼴 받기(정적 글꼴 몇 종만), Plus 결제 화면, 개발자 모드 | A절, 앞 표 |

## 추천 경로

| 단계 | 내용 | 끝났다고 보는 기준 |
| --- | --- | --- |
| 0. 확인 시험 (1주) | ① 웹 OAuth 클라이언트가 Android·iOS가 만든 `drive.file` 파일을 보는지 확인 ② 작은 CMP 웹 앱으로 한글 입력(크롬·사파리, 맥·윈도우, 안드로이드·아이폰 브라우저)과 compose-rich-editor ③ Room 웹 워커 + `opfs-sahpool`에서 FTS5·`VACUUM INTO` | 셋 다 통과. ②가 실패하면 웹 계획을 멈추고 다시 본다 |
| 1. 동기화 (Android·iOS, 5~7주) | `/diary-flow`로 스펙을 쓴다. B절 기록 형식, 받기 시점, 동기화 상태 줄. 지금 백업·복원과 같은 깊이로 왕복·끊김·충돌을 시험한다 | 두 휴대폰에서 쓰고 지우고 수정한 것이 모두 맞고 사진 해시가 100% 같음 |
| 2. 웹 기반 (5~7주) | `wasmJs` 타깃, 비동기 파일 저장소, DB 드라이버 분리, `Dispatchers.IO` 정리, actual 30개, GIS 다리, 탭 하나만 쓰기 | 웹에서 쓰고 폰에서 보이고 그 반대도 됨 |
| 3. 웹 v1 출시 (2~3주) | PWA, Pages 새 프로젝트, 처리방침·약관, 웹 화면 점검(넓은 화면 두 칸, 큰 글자, 다크), 안내 문구 | 실기기 세 대와 데스크톱 브라우저 둘에서 확인 |
| 4. 나중 | 웹에서 Plus 알아보기·팔기, 웹 생체 인증(WebAuthn), Navigation 3 브라우저 뒤로 가기 | 사용자 결정 뒤 |

## 공수와 위험

공수는 혼자 개발하는 기준의 어림(판단)이다.

| 일 | 공수 | 위험 | 까닭 |
| --- | --- | --- | --- |
| 확인 시험 | 1주 | 낮음 | 작고, 실패하면 일찍 멈출 수 있다 |
| 동기화 | 5~7주 | 높음 | 기록 유실과 바로 닿는다(원칙 I). 시계, 삭제, 오래 쉰 기기, 사진 pending |
| 비동기 파일 저장소 | 2~3주 | 중간 | 사진·썸네일·백업이 모두 지나간다. 모바일 회귀 시험이 많다 |
| DB 드라이버·동기 SQLite 정리 | 1~2주 | 중간 | 스냅샷·되돌리기 코드가 동기 API에 기대고 있다 |
| actual·GIS·웹 앱 뼈대 | 2주 | 중간 | 한 번만 하면 되는 일이다 |
| 한글 입력·편집기 | 알 수 없음 | 높음 | 우리가 고칠 수 없는 프레임워크 영역이다 |
| 브라우저 저장소 지워짐 | - | 높음 | 드라이브 즉시 올리기로 줄이지만 0이 되지 않는다 |
| CMP 웹 Beta | - | 중간 | API가 바뀔 수 있다. 1.13에서 몇 기능이 Stable이 됐다 |
| 배포·문서 | 1주 | 낮음 | 이미 Pages를 쓴다 |

## 사용자가 정할 것

1. 여러 기기 동기화를 무료로 할지, Plus로 둘지(Plus면 무료 사용자의 웹을 어떻게 할지)
2. 웹은 드라이브 연결을 필수로 하고, 웹 기기 저장소를 원본으로 보지 않는다는 규칙을 헌법 I에 더할지
3. 웹에 광고를 넣지 않는 것
4. 웹 v1에서 결제를 빼는 것과, 나중에 드라이브의 무작위 ID로 플랫폼 간 Plus를 잇는 안을 검토할지(헌법 II 회색 지대)
5. 웹을 헌법 VI(기능 같음) 밖의 "줄인 플랫폼"으로 적을지
6. 무료 `*.pages.dev` 주소로 낼지, 도메인을 살지
7. 동기화를 웹보다 먼저 Android·iOS에 내는 순서
