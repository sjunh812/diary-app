# 1일 1일기

바쁜 사람을 위한 간편한 일기장(`org.sjhstudio.diary`). Java/Kotlin View 앱 1.7.4(35, `app/`)를 Compose Multiplatform으로 다시 만들어
Play에는 2.0.0부터 업데이트로, App Store에는 2.0.1부터 새 앱으로 냈다. 지금 버전은 2.3.0(52)이다. 리뉴얼 기획은 `docs/PRD.md`에 있다.

## 문서

| 문서 | 내용 |
| --- | --- |
| `docs/PRD.md` | 리뉴얼 기획 총괄: 목표, 범위, 단계 |
| `docs/migration.md` | 기존 기록 이전. 저장 형식을 건드리기 전에 반드시 본다 |
| `docs/backup.md` | 백업·복원·동기화 설계 |
| `docs/design.md` | 디자인 시스템과 넓은 화면 규칙 |
| `docs/business.md` | 수익 모델과 무료/유료 범위 |
| `docs/release.md` | 스토어 출시 준비(출시 국가, 결제·광고 키, 개인정보처리방침, App Store 제출) |
| `docs/store/listing.md` | 스토어 문구, 키워드, 출시 노트, 스크린샷 머리말 |
| `docs/marketing-posts.md` | 홍보 글 초안 |
| `docs/web-review.md` | 웹 버전 검토(정한 것 없음) |
| `docs/DECISIONS.md` | 결정 기록과 열린 결정 |
| `.specify/memory/constitution.md` | Spec Kit 헌법. 아래 "지켜야 할 선"과 같은 내용 |

규칙이 바뀌면 그 규칙이 있는 문서, 헌법, 관련 스펙을 같은 커밋에서 고치고 `docs/DECISIONS.md`에 날짜와 까닭을 남긴다.

## 지켜야 할 선

헌법 원칙의 요약이다. 넘는 요청이 오면 멈추고 어느 원칙에 걸리는지 말한 뒤 묻는다.

1. **기록은 잃지 않는다.** 이전과 복원은 원본을 고치거나 지우지 않고, 복사하고 검증한 뒤에 바꾼다. 복원은 합치기가 기본이다. 백업에 사진이 들어간다. 사진과 DB는 캐시에 두지 않는다.
2. **일기는 사용자 것이다.** 내용, 사진, 주소, 기분은 사용자가 고른 저장소 말고는 나가지 않는다. 사용 통계, 비정상 종료 보고, 광고, 로그에 넣지 않는다. 회원 계정을 만들지 않는다. 예외는 깨진 일기를 고쳐 받으려고 사용자가 스스로 문의 메일에 첨부한 예전 일기 파일 하나이고, 고쳐 돌려준 뒤 바로 지운다(2026-11-01). 또 위치는 사용자가 [내 위치 가져오기]를 누른 때(2026-11-05)와, 설정에서 날씨·장소 자동 채우기를 켠 뒤 오늘 새 일기를 열 때(기본 꺼짐, 2026-11-27)만 읽는다. 좌표는 운영체제 주소 변환과 날씨 서비스(뭉갠 위치)에만 넘기고 남기지 않는다.
3. **지금 무료인 기능은 계속 무료다.** 1.7.4의 무료 기능과 사진 포함 백업은 무료로 둔다. 예외로 한 편 새 사진은 무료 10장·Plus 30장이고 이전된 사진은 모두 남긴다. 일기 상세·작성 화면과 저장, 잠금, 백업·복원, 이전, 편지·온보딩, 설정에는 광고가 없고(태블릿 두 칸에서 상세가 열려 있으면 옆 목록에도 없다, 2026-11-07) 저장은 광고에 묶지 않는다. 전면 광고는 하루 1번, 일기를 저장해 작성 화면이 닫힐 때만이다. 새 일기와 수정 모두 저장이다(2026-11-16).
4. **돈이 드는 서버를 두지 않는다.** 일기와 사진은 사용자 본인의 클라우드에 둔다. 작은 서버 일은 카드 없이 쓰는 무료 플랜에서만.
5. **심플하고 맛있게.** 토큰만 쓰고, 강조는 한두 곳. 꾸미기는 일기 본문 안에서만(고른 글꼴과 브랜드색 자리의 고른 테마 색만 앱 전체에 쓴다, 2026-11-04·2026-11-22). 디자인 시스템은 하나다. 개발 전에 토스·당근과 유명 앱의
   디자인 시스템에 대어보고, 고칠 것은 문서와 Figma부터 고친다.
6. **어떤 기기에서도 편하다.** 폰, 폴더블, 태블릿, iPad. 안드로이드와 iOS 기능은 같다.
7. **근거를 갖고 만든다.** 레퍼런스를 실제로 찾아 출처와 함께. 기능은 `/diary-flow` 순서로.

## 만드는 순서

기능은 `/diary-flow`(기획 → Figma 프로토타입 → Figma 디자인 → 디자인 점검 → 개발 → 마무리)로 만든다. 마무리는 커밋, 푸시, PR까지다. 출시 뒤로는 개발이 끝나면 묻지 않고 PR을 올리고, 머지는 묻는다(2026-11-15). Spec Kit 스킬(`/speckit-*`)은 이 흐름 안에서 부른다.

디자인 점검은 화면을 개발로 넘기기 전에 Figma 디자인을 토스 TDS, 당근 SEED, Apple HIG, Material 3와 유명 앱에 대어보는 단계다(UI/UX, 여백,
글자 크기·굵기 같은 것). 고칠 것이 나오면 `docs/design.md`와 Figma를 먼저 고치고 개발한다. 결과는 `specs/<번호>/design-review.md`에 남긴다
(사용자 요청 2026-11-01, `docs/design.md` "개발 전 디자인 점검").

## 프로젝트 스킬

| 스킬 | 쓰는 때 |
| --- | --- |
| `/diary-flow` | 기능 하나를 기획부터 마무리까지 |
| `/emulator-check` | 에뮬레이터에 깔고 화면과 동작 확인, 업그레이드 시험 |
| `/figma-audit` | Figma를 수정한 뒤 규격을 재고 메인 컴포넌트부터 수정 |
| `/backup-roundtrip` | 백업·복원·드라이브·저장 형식을 건드린 뒤 왕복 확인 |
| `/pr-review` | 출시 이후 PR 올리기, CI, 리뷰봇 지적 처리, 머지 묻기 |
| `/release-prep` | 버전 올리기, Baseline Profile, 글꼴 모듈 시험, 태그 |
| `/cmp-architecture` | 코드를 쓰거나 리뷰할 때 구조·기술 기준(모듈 자리, 주입, 화면 모델, 시험, 성능, iOS) |
| `/self-review` | PR 전 셀프 코드 리뷰 양식(사용자가 겪을 일, Android·CMP 필수 확인, 코드 관례, 정렬·import, 주석)과 등급 표 |
| `/release-check` | 배포 전 6단계 점검(데이터 보존 → 테스트 → 디자인 → 코드 리뷰 → 문구 → 출시 점검). 지난 출시 뒤 바뀐 것 중심, 고칠 것이 없을 때까지 1번부터 반복 |
| `/full-check` | 같은 6단계를 앱 전체(모든 코드, Figma 전체, 모든 문서·문구)로. 진행 방식은 `/release-check`를 따름 |
| `/x-promo` | 일본 X에서 홍보 답글, 맞팔 답글·팔로우, 일기 앱 추천 글에 앱 소개 답글 |
| `/x-inbox` | 일본 X 새 팔로워 맞팔, 받은 답글에 하트나 답글 |

## 레퍼런스

기능을 만들거나 고칠 때는 말하지 않아도 레퍼런스를 찾아 근거로 삼는다. 화면과 흐름은 토스, 당근, 배민과 해외 앱(Apple, Material,
Day One 등), 일기 기능은 국내외 일기 앱이다. 공식 문서, 스토어, 지원 페이지, 디자인 시스템 문서에서 확인한 것만 출처와 함께 적는다.

## 아키텍처

- Compose Multiplatform, Android + iOS. 오발있 저장소와 같은 축(Kotlin 2.4, CMP 1.12, AGP 9.3, Koin 4, Navigation 3,
  `build-logic` convention plugin)을 써서 두 프로젝트의 지식을 나눠 쓴다.
- 모듈: `composeApp`(안드로이드 앱), `iosApp`(Xcode 프로젝트), `shared/app`(화면 전환 뼈대),
  `shared/core/{model,database,datastore,data,backup,drive,migration,weather,designsystem,ui,platform,testing}`, `shared/feature/*`, `benchmarks`.
  위젯(Glance, WidgetKit 확장)은 아직 없다(R2 예정)
  (스펙 001 plan.md, 구조 비교는 research.md).
- 라이브러리(2026-10-31 조사, 버전은 스펙 001 research R2 표로 고정): DB는 Room 3 + `BundledSQLiteDriver`(FTS5, `VACUUM INTO`),
  설정은 DataStore, 에디터는 compose-rich-editor, 이미지는 Coil 3, 사진 선택은 FileKit, 움직이는 그림은 Compottie(Lottie),
  결제는 RevenueCat(Android는 Android SDK, iOS는 KMP SDK `purchases-kmp-core`), 위젯은 Glance(Android)와 SwiftUI WidgetKit(iOS, App Group의 JSON 스냅샷을 읽음, R2 예정), 날씨 요청은 Ktor(`shared/core/weather`),
  생체 인증은 expect/actual(BiometricPrompt, LAContext). 레거시 DB는 Room이 아니라 날 SQL로 읽는다(`docs/migration.md`).
- `applicationId`는 `org.sjhstudio.diary` 그대로, Play 앱 서명 키 그대로, `versionCode`는 37부터(36은 만들고 내지 않은 1.7.5가 썼다), `minSdk`는 24 그대로(D4). 구글 드라이브 OAuth는 지금과
  같은 Google Cloud 프로젝트를 쓴다(이전 백업이 보이려면 필요, `docs/migration.md`).
- 레거시 `app/` 모듈은 이전 코드가 레거시 형식을 다 다룰 때까지 참고용으로 남긴다.
- 구조와 코드는 Now in Android(Google)와 널리 쓰이는 CMP 오픈소스 프로젝트(JetBrains KotlinConf 앱 등)를 실제로 열어보고 근거로
  정한다: 모듈 나누기, convention plugin, 데이터 계층과 오프라인 우선, 화면 상태와 단방향 흐름, 시험 구성, 성능(Baseline Profile,
  안정적인 Compose 상태, 지연 목록 키). 유지보수와 성능을 먼저 본다(사용자 요청 2026-10-31). 스펙 001 계획에서 비교표를 남긴다.

## 빌드와 시험

JDK는 Gradle이 고른다(`gradle/gradle-daemon-jvm.properties`가 JDK 17을 받아 쓴다). 설치는 에뮬레이터에만 한다(`ANDROID_SERIAL` 지정).

```bash
./gradlew spotlessCheck designTokenCheck coroutineSafetyCheck stringResourceCheck unusedImportCheck detekt :composeApp:lint allTests assembleDebug   # CI와 같은 검사·린트·시험·빌드(iOS 시뮬레이터 시험 포함)
./gradlew spotlessApply                                           # 코드 형식 맞추기(ktlint)
./gradlew detekt                                                  # 코드 냄새와 Compose 규칙(설정은 config/detekt)
./gradlew :composeApp:lint                                        # Android Lint. 공유 모듈까지 본다
./gradlew -p build-logic :convention:test                         # 빌드 규칙 시험(디자인 토큰 검사가 막을 것을 막는지)
sh scripts/test-commit-msg.sh                                     # 커밋 형식 검사 훅 시험
ANDROID_SERIAL=emulator-5554 ./gradlew :composeApp:installDebug   # 에뮬레이터에 설치
./gradlew :composeApp:exportLibraryDefinitions                    # 의존성을 바꾸면 오픈소스 라이선스 목록(aboutlibraries.json)을 다시 만든다
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 17' -derivedDataPath iosApp/build build
```

- iOS 실기기 화면 시험은 `iosApp/DiaryUITests`(기능 `FeatureFlow`, 샌드박스 구매 `PurchaseFlow`, 드라이브 왕복 `DriveFlow` 등)에 있다. 만들고 돌리는 법은 `iosApp/uitest.yml` 머리에 있다. 로그인·결제 확인은 사람이 누르고, 시험은 기다린다.
- 실기기 빌드도 `-derivedDataPath iosApp/build`를 쓴다. 다른 폴더를 쓰면 Xcode가 받은 라이브러리의 git 저장소를 안드로이드 스튜디오가 이 프로젝트의 저장소로 잡는다(2026-11-14).

- 첫 안드로이드 빌드가 `installGitHooks`로 `.githooks`를 켠다. 그 뒤로는 제목이 커밋 규칙에 맞지 않으면 커밋이 막힌다.
- `detekt`와 `:composeApp:lint`는 기존 지적을 baseline(`config/detekt/baseline.xml`, `composeApp/lint-baseline.xml`)에 묶고 새 코드만 막는다. 새 지적은 고친다. baseline을 다시 만들어 넘기지 않는다(detekt baseline은 주석 변경에도 흔들려서, 코드가 그대로일 때만 `./gradlew detektBaseline`).
- `designTokenCheck`는 `shared/feature`와 `shared/app`의 Kotlin에서 원시 색, 숫자 `.dp`·`.sp`, 숫자 모서리, `MaterialTheme` 색·글자,
  `Text("`를 찾으면 실패한다. 디자인 시스템 모듈, 미리보기 파일, 시험(`src/*Test`)은 뺀다.
- `coroutineSafetyCheck`는 `shared/feature`, `shared/app`, `shared/core/ui`에서 맨 `viewModelScope.launch`와 `stateIn(viewModelScope, …)`을 찾으면 실패한다. 화면 모델은 `launchSafely`(읽기·곁일), `launchWrite`(사용자가 누른 쓰기, 실패하면 알림), `stateInSafely`만 쓴다. 예상되는 실패(저장 공간, 네트워크, DB 읽기)는 저장소가 받아 결과로 돌려주고, 이 함수들은 빠뜨린 예외에도 앱이 꺼지지 않게 하는 마지막 안전망이다(사용자 결정 2026-11-08: 앱 꺼짐은 절대 없어야 한다).
- Compose 화면 시험(`runComposeUiTest`)은 모듈의 `src/iosTest`에 두고 iOS 시뮬레이터에서 돈다(`allTests`에 들어 있다). Android 호스트 JVM에서는
  Robolectric 없이 그릴 수 없어서다(오발있과 같다). 화면 상태·저장소 시험은 `commonTest`에 두어 두 플랫폼에서 돈다.
- 앱 안에서 들어갈 길이 없는 화면을 띄우는 방법과 업그레이드 시험은 `/emulator-check`, Baseline Profile과 글꼴 모듈 시험은 `/release-prep`에 있다.
- `unusedImportCheck`는 안 쓰는 import를 찾으면 실패한다. detekt `UnusedImport`는 타입 분석이 있어야 돌고, Spotless의 ktlint도 이 규칙을 잡지 못해 따로 둔다(2026-11-15).
- `stringResourceCheck`는 `values`(영어)를 기준으로 모든 언어 폴더의 문자열 이름, 개수 문구 꼴, `%1$s` 자리가 같은지 본다.
- 개발 빌드는 StrictMode로 화면 스레드의 디스크·네트워크 작업과 닫지 않은 자원을 로그에 남긴다. 화면이나 시작 순서를 바꾸면 `adb logcat -s StrictMode`로 새 위반이 없는지 본다(개발자 모드 요금제 도구의 읽기는 개발 빌드에만 있다).
- 개발자 모드(`composeApp/src/debug`의 `DevModeActivity`)는 개발 빌드의 설정 맨 아래 줄로 들어가고 출시 빌드에는 없다. iOS에는 아직 없다. 화면과 기능은 `PlanRepository`만 본다.
- 결제는 `StoreBilling`이 정한다. Android는 `Billing.kt`, iOS는 `IosBilling.kt`가 RevenueCat을 `StoreClient`로 감싼다. 키가 없는 빌드는 구매가 없는 무료 앱이다.
- 광고는 `AdRepository`가 정한다. Android는 `AdMobPlayer`, iOS는 Swift `GoogleAdsBridge`를 `IosAdPlayer`가 감싼다. 개발 빌드는 시험 광고만 받는다. 광고 ID는 Android `local.properties`, iOS `iosApp/iosApp/Local.xcconfig`(`docs/release.md`).
- 온보딩 로띠는 `python3 -I scripts/lottie/make_onboarding.py`로 만든다. 색은 `@accent` 같은 자리표시로 두고 `DiaryLottie.kt`가 토큰 값으로 바꾼다.
- iOS Xcode 프로젝트의 원본은 `iosApp/project.yml`이다. 고친 뒤 `cd iosApp && xcodegen generate`로 다시 만든다.
  빌드 단계가 `:shared:app:embedAndSignAppleFrameworkForXcode`를 불러 Shared 프레임워크를 만든다.
- 레거시 `app/`은 이 빌드에 없다. 1.7.4 APK는 `94179a4`를 따로 체크아웃해 그 시절 래퍼(Gradle 8.9)와 JBR 17로 만든다.

## 관례

- 화면은 한국어, 영어, 일본어, 번체 중국어, 스페인어, 포르투갈어, 독일어, 프랑스어(맞는 언어가 없으면 영어). 한국어 말투는 해요체, 법적 고지와 개발자의 편지만 합니다체. 다른 언어는 `docs/design.md` "여러 언어".
- 화면 문구는 문자열 리소스에 둔다. 코드에 문자열 상수를 두지 않는다. `values`(영어)와 모든 언어 폴더(`values-ko`, `-ja`, `-b+zh+Hant`, `-es`, `-pt`, `-de`, `-fr`)를 같은 커밋에서 채운다.
  날짜·시각은 문자열로 조립하지 않고 플랫폼 형식을 쓴다.
- 주석은 짧고 깔끔하게, 한 줄에 한 가지. 예: "액티비티 생명주기 문제가 있어 해당 화면 제거". 늘어지는 서술형과 경위·날짜는 문서와 커밋으로 보낸다(사용자 요청 2026-11-10, `~/.claude/CLAUDE.md` "주석").
- Composable 화면과 컴포넌트를 만들면 같은 모듈 `preview/`에 프리뷰를 함께 둔다. 한국어(`locale = "ko"`)를 먼저, 라이트·다크와 상태마다 하나씩(사용자 요청 2026-11-02).
- 커밋과 푸시는 사용자가 요청할 때만. 예외로 `/diary-flow` 개발이 끝나면 커밋, 푸시, PR까지 묻지 않고 한다. 형식은 아래 "커밋 규칙".

## 커밋 규칙

[Conventional Commits 1.0.0](https://www.conventionalcommits.org/ko/v1.0.0/)을 따른다(2026-10-31 사용자 요청).

```text
<type>(<scope>)!: <제목>

<본문: 왜 바꿨는지>

<꼬리말>
```

- **type**: `feat`(새 기능), `fix`(버그 고침), `refactor`(동작은 그대로 구조만, 예전 `refact` 대신), `perf`, `test`, `docs`,
  `style`(포맷만), `build`(Gradle·의존성), `ci`, `chore`(그 밖, 버전 올림은 `chore(release)`), `revert`.
- **scope**(있으면): 바뀐 곳 하나를 짧게. `app`, `designsystem`, `database`, `migration`, `backup`, `home`, `write`, `calendar`,
  `search`, `insight`, `trash`, `settings`, `plus`, `ads`, `billing`, `weather`, `platform`, `ui`, `widget`, `ios`, `android`,
  `release`(출시 문서·버전), `store`(스토어 등록정보), `legal`(처리방침·약관), `site`(소개 사이트), `spec`(Spec Kit 문서), `design`(Figma·디자인 문서).
- **제목**: 한국어, 50자 안팎, 명사형으로 끝내고 마침표 없음. 무엇을 했는지만 쓰고 어떻게는 본문에 쓴다.
- **누구나 읽히게**: 이 일을 모르는 사람이 제목과 본문만 읽고 무엇이 왜 바뀌었는지 알 수 있게 쓴다. 쉬운 말로 짧게 쓰고, 작업 번호(T041),
  조사 번호(R8), 줄임말만으로 설명하지 않는다. 필요하면 근거는 꼬리말 `Refs:`로 뺀다(사용자 요청 2026-11-01).
- **본문**: 제목 다음 빈 줄, 왜 바꿨는지와 영향. 72자 안팎에서 줄을 바꾼다.
- **꼬리말**: 저장 형식(DB 스키마, 백업 형식)이나 이미 있는 동작을 바꾸면 type 뒤에 `!`를 붙이고 `BREAKING CHANGE: <무엇이 바뀌고 어떻게 옮기는지>`를
  쓴다. 근거는 `Refs: specs/002-diary-core FR-006`이나 `Refs: #12`. `Co-Authored-By` 같은 공동 작성자 줄은 넣지 않는다(사용자 요청 2026-11-01).
- 커밋 하나에 논리적 변경 하나, 빌드와 시험이 통과하는 상태로 남긴다. 포맷 정리와 기능 변경을 섞지 않는다.
- 브랜치(사용자 결정 2026-11-07): `main`은 배포·운영, `develop`은 개발이다. `master`는 옛 소스 보관용이라 건드리지 않고, PR #2도 머지하지 않는다.
- 기능은 개발할 때만 `develop`에서 `<type>/<영문-슬러그>`(예: `feat/photo-multi-pick`) 브랜치를 만들고, 끝나면 `develop`에 머지한다.
- 출시 전에는 PR 없이 머지하고 푸시했다. 2.0.0 출시(2026-11-15) 뒤로는 기능 브랜치를 PR로 올리고, 머지는 사용자에게 묻는다(순서는 `/pr-review`).
- 버전·빌드 번호 올림은 다른 변경과 섞지 않고 그 커밋 하나로 둔다(`chore(release): 2.0.0 (43)`). 특정 빌드를 깃에서 바로 찾게 하려는 것이다(사용자 요청 2026-11-14).
- 릴리스는 `develop`을 `main`에 머지한 뒤 `main`에서 `chore(release): 2.0.0 (<빌드 번호>)` 커밋과 `v2.0.0` 태그를 만든다. 변경 기록은 `feat`·`fix` 커밋에서 뽑는다(`/release-prep`, `docs/release.md` "CD 비밀값").
- 스펙 001에서 commit-msg 훅(저장소의 `.githooks/`, `git config core.hooksPath .githooks`)으로 형식을 검사한다.

```text
feat(write): 사진 여러 장 한 번에 고르기

시스템 사진 고르기에서 남은 장수만큼 여러 장을 고르게 했다.
한도(무료 10장)에 닿아도 저장은 막지 않고 한 줄 안내를 띄운다.

Refs: specs/002-diary-core FR-006
```
- 비밀값(API 키, 서명 정보)은 저장소에 올리지 않는다. 레거시 `app/.../utils/ApiKey.kt`의 네이버 지도 키는 2022년부터 공개
  저장소에 올라가 있다. 네이버 지도 API는 유료로 바뀌어 리뉴얼에서는 쓰지 않는다(사용자 확인 2026-11-01). 사용자가 콘솔에서 해제했고
  같은 날 그 키로 부른 시험이 401 "Authentication Failed"로 거절되는 것을 확인했다. 기록에 남은 키는 더 쓸 수 없다.
