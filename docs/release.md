# 스토어 출시 준비

Play는 1.7.4를 쓰던 앱을 2.0.0(2026-11-15)부터 리뉴얼 앱으로 업데이트했고, App Store에는 2.0.1로 새로 냈다. 지금은 2.3.0 (52)이 두 스토어에 있다. 2.1.0부터 두 스토어의 버전과 빌드 번호를 맞추고, 다음 빌드 번호는 53이다.
규격과 정책은 바뀌니 제출 직전에 출처를 다시 본다.

## 업데이트가 이어지려면 (Play)

- `applicationId = "org.sjhstudio.diary"`를 `composeApp`에 **명시**한다. 안 쓰면 namespace를 따라가 다른 앱이 된다([configure-app-module](https://developer.android.com/build/configure-app-module)).
- 같은 앱 서명 키를 쓰고 `versionCode`는 앞 판보다 크게 둔다(36은 내지 않은 1.7.5가 썼다). 직접 관리하는 앱 서명 키는 잃으면 다시 만들 수 없다([앱 서명](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)).
- targetSdk 36 이상(2026-08-31부터 신규·업데이트 앱)([target-sdk](https://developer.android.com/google/play/requirements/target-sdk)).
- Play 결제 라이브러리 8 이상.
- 단계적 출시와 이전 실패 시 멈춤은 `docs/migration.md` "출시와 업데이트"를 따른다.

## CD 비밀값

`v*` 태그를 올리면 `.github/workflows/release.yml`이 돈다. 태그와 앱 버전이 다르면 멈춘다(`scripts/release/check-version.sh`). 변경 기록은 `feat`·`fix` 커밋 제목에서 뽑아 GitHub Release 초안으로 남긴다(`scripts/release/changelog.sh`).
비밀값이 없으면 그 단계만 건너뛰고 경고를 남긴다. 값은 Settings > Environments > `release`의 Environment secrets에 넣는다.
넣은 값이 맞는지는 Actions > Release > Run workflow(develop)로 미리 본다. 태그 없이 돌리면 서명된 AAB를 만들어 검증만 하고 Play 업로드와 릴리스 초안은 건너뛴다. 비밀번호나 별칭이 틀리면 "AAB 만들기" 단계가 실패한다.
Android 값은 `sh scripts/release/set-secrets.sh <업로드 키 .jks> [Play 서비스 계정 .json]`으로 한 번에 넣는다. 광고 ID와 RevenueCat 키는 `local.properties`에서 읽고, 비밀번호는 실행 중에 묻는다. 값은 화면에 나오지 않는다. 사람이 직접 돌린다. 여기에 사용자 본인을 Required reviewers로 걸면 태그마다 승인 뒤에 돈다.

| 비밀값 | 무엇 | 없으면 |
| --- | --- | --- |
| `ANDROID_KEYSTORE_BASE64` | 업로드 키 파일을 `base64 -i upload.jks`로 바꾼 값 | AAB를 건너뛴다 |
| `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD` | 키 파일 비밀번호, 별칭, 키 비밀번호 | AAB를 건너뛴다 |
| `PLAY_SERVICE_ACCOUNT_JSON` | Play Console에서 권한을 준 서비스 계정 키(JSON 원문) | 내부 트랙 업로드를 건너뛴다 |
| `GOOGLE_SERVICES_JSON_BASE64` | `composeApp/google-services.json`의 base64 | 빌드를 멈춘다. 비정상 종료 보고, 이전 실패 통계, 전면 광고 원격 스위치가 빠진 앱은 내보내지 않는다 |
| `ADMOB_APP_ID`, `ADMOB_NATIVE`, `ADMOB_INTERSTITIAL`, `ADMOB_REWARDED` | 아래 "광고와 결제 키"의 값 | 빌드를 멈춘다. 광고나 구매가 빠진 앱은 내보내지 않는다 |
| `REVENUECAT_ANDROID` | RevenueCat Google 공개 키(`local.properties`의 `revenuecat.android`) | 빌드를 멈춘다 |
| `IOS_CERTIFICATE_P12_BASE64`, `IOS_CERTIFICATE_PASSWORD` | Apple Distribution 인증서(.p12)의 base64와 비밀번호 | 아카이브를 건너뛴다 |
| `IOS_PROVISIONING_PROFILE_BASE64` | App Store 배포 프로필의 base64 | 아카이브를 건너뛴다 |
| `IOS_TEAM_ID` | Apple 개발자 팀 ID | 아카이브를 건너뛴다 |
| `GOOGLE_SERVICE_INFO_PLIST_BASE64` | `iosApp/iosApp/GoogleService-Info.plist`의 base64 | iOS 빌드를 멈춘다. 비정상 종료 보고와 전면 광고 원격 스위치가 빠진 앱은 내보내지 않는다 |
| `IOS_LOCAL_XCCONFIG_BASE64` | `iosApp/iosApp/Local.xcconfig`의 base64. 구글 클라이언트 ID, 광고 ID, RevenueCat Apple 키가 다 들어 있어야 한다 | iOS 빌드를 멈춘다. 값이 하나라도 비어도 멈춘다(`scripts/release/check-ios-config.sh`) |

- 지금 넣은 것은 Android 서명 값뿐이다. Play 서비스 계정과 iOS 서명 값은 없어서, v2.3.0 태그 때 내부 트랙 업로드와 iOS 아카이브를 건너뛰었다(2026-11-28 Actions 기록). 그래서 AAB는 산출물에서 받아 Play Console에 직접 올리고, iOS는 Mac에서 Xcode로 아카이브해 올린다.
- iOS 서명 값을 넣으면 처음 돌릴 때 `ios` 작업 로그를 끝까지 본다. 이 경로는 아직 한 번도 돌지 않았다.
- Play 업로드는 내부 트랙만 간다. 워크플로에 프로덕션으로 가는 길이 없고 승격은 Play Console에서 사람이 한다.
- Play 앱 서명을 쓰므로 CI에는 업로드 키만 둔다. 앱 서명 키는 CI에 넣지 않는다.
- 서비스 계정은 이 앱 하나에 "내부 테스트 트랙에 출시" 권한만 준다.
- iOS는 IPA까지 만들어 산출물로 남기고 App Store Connect에 올리지 않는다.
- 공개 저장소의 Actions 산출물은 로그인한 누구나 받을 수 있다. AAB와 IPA는 사흘만 두고, 난독화 매핑은 산출물에 담지 않는다.
- 네이티브 디버그 기호: NDK 판을 `androidNdk`로 고정하고, 출시 워크플로가 그 판을 설치한다. AAB 안에 `BUNDLE-METADATA/com.android.tools.build.debugsymbols/`가 없으면 실패한다. AGP가 기본으로 찾는 NDK가 CI에 없으면 기호 추출을 조용히 건너뛰기 때문이다.

## 스크린샷과 그래픽

| 스토어 | 무엇을 | 규격 | 출처 |
| --- | --- | --- | --- |
| App Store | iPhone(Dynamic Island, medium) 필수 | 1179×2556 또는 1206×2622, 1~10장, 알파 채널 없음 | [규격](https://developer.apple.com/help/app-store-connect/reference/app-information/screenshot-specifications) |
| App Store | iPhone large | 1320×2868 등. medium과 함께 올리면 어느 기준이든 맞는다 | 같음 |
| App Store | iPad 13" (iPad 지원 시 필수) | 2064×2752 또는 2048×2732 | 같음 |
| App Store | 미리보기 영상(선택) | 15~30초, iPhone 886×1920, iPad 1200×1600 | [영상](https://developer.apple.com/help/app-store-connect/reference/app-information/app-preview-specifications) |
| Play | 아이콘, 피처 그래픽 | 512×512 PNG, 1024×500 | [Play 에셋](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en) |
| Play | 폰 스크린샷 | 최소 2장, 추천 노출 자격은 1080px 이상 4장 이상(9:16) | 같음 |
| Play | 7"·10" 태블릿 | 각 최소 4장 추가 가능, 1,080~7,680px | 같음 |

만드는 법: 실제 앱 화면(시뮬레이터 캡처, 상태바는 잘라냄)에 두 줄 제목과 설명 한 줄을 얹은 세로 틀이다. 제목의 낱말 하나만 브랜드 글자색이다. 여덟 언어로 만들고 앱 화면도 그 언어로 찍는다. 2.3.0 판은 목록, 기분 고르기, 달력, 기분 테마, 사진 일기, 돌아보기, 테마 색, 백업 여덟 장이고, iPad·Play 태블릿은 기분 고르기를 뺀 일곱 장이다. 문구와 만드는 법은 `docs/store/listing.md` "스크린샷"에 있다.

| 파일 | 크기 | 쓰는 칸 |
| --- | --- | --- |
| `docs/store/screens/phone-1~8`, `<언어>/phone-1~8` | 1620×2880 | Play 휴대폰 |
| `docs/store/screens/tablet-1~7`, `<언어>/tablet-1~7` | 3840×2160 가로 | Play 7"·10" 태블릿 |
| `docs/store/screens/feature.png`, `<언어>/feature.png` | 1024×500 | Play 그래픽 이미지 |
| `docs/store/screens/ios/<언어>/iphone-1~8` | 1206×2622 | App Store iPhone 6.3" |
| `docs/store/screens/ios/<언어>/iphone-large-1~8` | 1320×2868 | App Store iPhone 6.9"(다음 iOS 제출 때 넣음) |
| `docs/store/screens/ios/<언어>/ipad-1~7` | 2064×2752 세로 | App Store iPad 13" |
| `docs/store/screens/ios/<언어>/header.png`, `search.png` | 3840×1646, 3840×2560 | App Store 헤더, 검색 결과 |

`<언어>`는 `ko`, `en`, `ja`, `zh-Hant`, `es`, `pt`, `de`, `fr`이다. Play 한국어는 언어 폴더 없이 `screens/` 바로 아래에 둔다. 2.3.0 스크린샷은 여덟 언어 모두 두 스토어에 넣었다.

견본 일기는 `scripts/store/seed_ios.py`(30편, 언어마다 새로 씀)와 `make_photos.swift`(직접 그린 풍경 그림)로 넣는다. 한국어·영어는 창원단감둥근체, 일본어·번체 중국어는 시스템 글꼴, 스페인어·포르투갈어·독일어·프랑스어는 Pretendard(창원단감둥근체에 악센트 글자가 없음)이고, 구글 드라이브 백업을 켠 상태로 찍는다. 다시 만들 때는 `scripts/store/store_shots.sh`를 쓴다. 사이트(`site/assets/screens/`)도 같은 캡처를 상태바만 잘라 쓴다.
기준은 심플, 미감, 가독성이다. 앱 전용 색(`selected`) 바탕 하나, 큰 제목, 곧게 놓은 실제 화면만 둔다. 강조는 낱말 하나다. 도형, 스티커, 기울인 카드는 넣지 않는다.

## 소개 문구

- 짧은 설명(Play 80자, App Store 부제 30자)과 긴 설명은 `docs/store/listing.md`에 있다. 사진 포함 백업과 회원가입 없음을 앞에 둔다.
- 리뷰 답글 양식은 `docs/store/review-replies.md`에 있다.
- 긴 설명 구성: 한 줄 소개 → 이런 분께 → 주요 기능(무료) → Plus → 백업과 개인정보 → 문의.
- 문구는 `korean-humanizer`로 번역투를 걷어내고 `korean-spell-check`로 맞춤법을 본다.
- 다른 언어 설명은 한국어를 옮기지 않고 그 언어로 새로 쓴다. 원어민 검수는 받지 않는다. 대신 그 언어의 일기 앱과 운영체제가 쓰는 말을 찾아 맞춘다(D12 닫음). 앱 이름은 언어마다 따로 쓸 수 있다.
- 출시 노트는 판마다 `docs/store/listing.md` "새로운 기능"에 남긴다. 넣기 전에 여덟 언어 문구를 사용자에게 확인받는다.
- 스토어 화면에 나라별 법적 표시가 필요한지는 아래 "나라마다 걸리는 일"에 적는다.

## 개인정보

### 처리방침

모든 앱이 스토어와 앱 안 양쪽에 공개 URL로 둬야 한다(PDF 불가)([Play](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en), App Store 5.1.1(i)).

- 원문은 한국어 `docs/legal/`이고 영어 번역본은 `docs/legal/en/`이다. 번역본에는 한국어 원문이 우선한다고 적는다.
- 약관과 처리방침은 세 곳에 있다. 원문 `docs/legal/`, 앱이 거는 Notion, 소개 사이트 Cloudflare Pages(`https://sjunh812.pages.dev/1day1diary/`)다. 사이트는 원본 `site/`에서 `site/build.sh deploy`로 `docs/legal/`을 다시 만들어 올린다. 고치면 세 곳을 함께 고친다.
- 앱(`LegalLinks`)은 한국어 화면이면 한국어 Notion을, 그 밖의 언어면 사이트의 영어 번역본을 연다. App Store 처리방침 주소와 AdMob 동의 메시지도 같은 기준이다.

개인정보보호법 제30조와 시행령 제31조의 필수 항목을 넣는다: 처리 목적, 항목, 보유 기간, 제3자 제공, 위탁, 국외 이전(Firebase·AdMob),
파기, 정보주체 권리와 행사 방법, 안전성 확보 조치, 보호책임자 연락처, 자동 수집 장치와 거부 방법([제30조](https://www.law.go.kr/법령/개인정보보호법/제30조),
[시행령 제31조](https://www.law.go.kr/법령/개인정보보호법시행령/제31조)). 작성지침은 2026.4. 개정판을 따르고, 일기·사진이 기기와 사용자 본인
드라이브에만 있다는 사실과 지우는 법을 쓴다([개인정보보호위원회](https://pipc.go.kr/np/cop/bbs/selectBoardArticle.do?bbsId=BS217&mCode=D010030000&nttId=12018)).

처리방침에 들어 있는 것:

- 복구 문의: 사용자가 스스로 첨부한 예전 일기 파일만 받고, 복구에만 쓰며, 복구한 파일을 돌려준 뒤 바로 지운다(헌법 II 예외, 스펙 001 FR-010a). 받는 곳(메일 계정)과 지우는 방법도 적는다.
- iOS의 추적 끄는 곳(3번).
- 유럽 사용자 항목(동의, 바꾸는 곳, 처리 근거, 권리). 2026-11-28 시행.
- 처리방침을 바꾸면 앱이나 사이트로 알린다(10조). 기간은 정하지 않는다(2026-11-30).

### 스토어 신고

| 항목 | Play 데이터 보안 | App Store 개인정보 라벨 | 근거 |
| --- | --- | --- | --- |
| 일기, 사진, 기분, 주소 | 수집 아님(기기와 사용자 드라이브) | 수집 아님 | 기기 밖으로 나가 개발자가 접근할 수 있어야 "수집"이다([Apple](https://developer.apple.com/app-store/app-privacy-details/), [Play](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)) |
| Crashlytics | 진단(크래시 로그, 기기 정보, 설치 ID) | 크래시 데이터 | [Firebase Android](https://firebase.google.com/docs/android/play-data-disclosure), [iOS](https://firebase.google.com/docs/ios/app-store-data-collection) |
| Analytics | 앱 활동, 기기 ID | 사용 데이터 | 바꿀 때 Google Analytics 공개 문서로 다시 본다 |
| AdMob | 대략 위치(IP), 상호작용, 진단, 광고 ID | 기기 ID, 광고 데이터 등("추적에 사용") + ATT, `SKAdNetworkItems` | [AdMob Android](https://developers.google.com/admob/android/privacy/play-data-disclosure), [iOS](https://developers.google.com/admob/ios/privacy/data-disclosure) |
| AppLovin(AdMob 입찰) | AdMob 줄과 같은 종류(광고 ID, 대략 위치, 상호작용, 진단). 공유 대상에 AppLovin을 더한다 | AdMob 줄과 같은 종류, "추적에 사용". `SKAdNetworkItems`에 AppLovin ID(`ludvb6z3bs`)가 이미 있다 | 붙이는 판을 낼 때 AppLovin의 Play·App Store 데이터 안내를 열어 콘솔 값을 다시 본다(`docs/DECISIONS.md` 2026-12-01) |
| 구매 기록(RevenueCat) | 금융 정보 > 구매 기록, 앱 기능 | 구매 > 구매 기록, 앱 기능 | `PrivacyInfo.xcprivacy`와 처리방침에 있다. 콘솔 신고 값은 바꿀 때 다시 본다 |
| 현재 위치 | 정확한 위치: 수집, 공유 아님, 임시 처리, 선택, 앱 기능. 앱은 좌표를 저장하거나 우리 쪽으로 보내지 않지만 운영체제 주소 변환이 구글 서버로 보낼 수 있고 정확한 위치 권한을 요청해서 신고한다 | 같은 기준으로 다시 본다 | 아래 위치정보법 |
| 날씨 자동 입력 | 대략적인 위치: 수집, 공유 아님, 임시 처리, 선택, 앱 기능. 켠 사람만 약 1km로 뭉갠 위치를 MET Norway에 보낸다. 자동 입력이 든 업데이트를 낼 때 더한다 | 대략적인 위치: 앱 기능, 연결 안 됨, 추적 안 함. 같은 때 더한다 | 처리방침 1·4항(2026-11-30 시행) |

- Play 데이터 보안에는 1.7.4에만 있던 사진, 연락처가 없다.
- Play 앱 콘텐츠에 "앱에 광고가 있음", "광고 ID 사용"을 선언했다. 포그라운드 서비스는 백업·복원이 쓰는 `dataSync` 한 종류만 신고했다(`FOREGROUND_SERVICE_DATA_SYNC`). 종류를 늘리면 다시 신고한다.
- iOS `PrivacyInfo.xcprivacy`에 추적 여부, 수집 데이터, Required Reason API(UserDefaults, 파일 시각 등)를 적는다. Firebase Core·Crashlytics·GoogleSignIn은 서명된 매니페스트가 필요한 SDK 목록에 있다([Apple](https://developer.apple.com/support/third-party-SDK-requirements/)).
- Sign in with Apple(4.8): 구글 로그인으로 사용자 계정을 만들지 않고 드라이브 권한만 받으면 문언상 해당하지 않는다(해석). 심사 메모에 "계정 없음, 백업 권한용"이라고 적었다.
- 계정 삭제(5.1.1(v)): 계정을 만들지 않으니 해당하지 않는다. 대신 설정에 "구글 드라이브 연결 해제"를 둔다.
- 결제 화면: 상품 이름, 가격, 제공 내용, 구매 복원, 약관·처리방침 링크(App Store 3.1.1, 3.1.2, Play 정기결제 정책).

### 위치정보법

기기 안에서만 위치를 쓰고 사업자의 위치정보시스템으로 보내지 않으면 위치기반서비스 신고 대상에서 빠진다([위치정보지원센터](https://www.lbsc.kr/front/content/contentViewer.do?contentId=CONTENT_0000081)).
2.3.0까지 이 앱은 사용자가 [내 위치 가져오기]를 누른 때만 좌표를 운영체제의 주소 변환(Android Geocoder, iOS CLGeocoder)에 넘긴다. 운영체제가 Google·Apple 서버를 쓰는 경우가 여기에 해당하는지는 확인하지 못했다. 센터에 문의하지 않기로 했다(2026-11-11 사용자 결정). 문제가 생기면 위치정보지원센터(02-588-0185)에 묻는다. 개인정보처리방침에는 누를 때만 위치를 쓰고 좌표는 남기지 않으며 주소 변환에 운영체제 기능을 쓴다고 적는다.
1인 창조기업은 신고 없이 시작하고 1개월 안에 신고할 수 있다(제9조의2).

날씨·장소 자동 입력(스펙 012)이 나가는 업데이트부터는 켠 사람에 한해 소수 둘째 자리(약 1km)로 뭉갠 좌표를 해외(노르웨이) 날씨 서비스 MET Norway에 보낸다. 우리 위치정보시스템은 아니지만 사업자 앱이 위치를 밖으로 보내는 일이라, 센터에는 문의하지 않기로 했다(2026-11-30 사용자 결정, `docs/DECISIONS.md`). 같은 업데이트에서 처리방침(사이트·노션·영어판), Play 데이터 보안의 위치 줄, App Store 개인정보 라벨을 함께 고친다. 문구는 사용자 확인을 받는다.

## 글꼴 라이선스

- 설정 > 정보 > "오픈소스 라이선스"에 글꼴 11종 고지를 둔다. 순서와 갈래는 `LicenseNotices.kt`, 받은 원문 그대로의 전문은 `shared/core/designsystem/src/commonMain/composeResources/files/licenses/`에 있다.
  - OFL 전문: Pretendard, 학교안심 받아쓰기, 고운바탕
  - 네이버 글꼴 저작권 안내: 점꼴체(OFL 전문도 함께), 힘내라는 말보단
  - 그 밖의 안내문: 창원단감둥근체, 부산시 전용서체, 수박양체, 온글잎 위씨리스트, 교보손글씨 2019, 세종글꽃체
- 글꼴을 새로 넣거나 바꾸면 고지도 같은 커밋에서 넣는다(`LicenseNoticesTest`).
- 창원단감둥근체는 [창원시 공식 안내](https://www.changwon.go.kr/cwportal/depart/11071/11079/13531.web)대로 따로 묻지 않고 쓴다(누구나 무료, 모바일 등 별도 허가 없이 사용). 앱에 파일을 넣는 경우를 따로 적은 문구는 없지만 문의하지 않기로 했다(2026-11-11 사용자 결정).
- 1.7.4 글꼴 가운데 777미니콩다방·777꼬마나비는 2.0.0에서 뺐다. 고르던 사람은 다른 글꼴로 옮기고 처음 열 때 한 번 알린다(`docs/migration.md` 글꼴 대응).
- 교보손글씨 2019는 2.0.0에서 뺐다가 다시 넣었다. 사용 범위표가 디바이스 탑재·임베딩을 허용하지만 "재배포 금지"가 함께 있어 교보문고 1:1 상담에 물었다(2026-11-30 답변: 전달한 방식으로 사용 가능). 물은 방식: 받은 파일을 수정 없이 앱에 넣어 일기 본문 표시에만 씀, 사용자가 파일을 꺼낼 수 없음, 판매하거나 유료 기능으로 묶지 않음, 앱 안에 서체명과 저작권자 표시. 이 조건을 벗어나면(유료 묶음, 파일 내보내기, 변형) 다시 묻는다. 답변 캡처는 사용자가 따로 보관한다. 파일은 1.7.4에 넣었던 교보 배포 파일을 바이트 그대로 쓴다.
- 화면 아이콘과 날씨 아이콘은 Lucide(ISC) 경로이고, 기분 얼굴은 직접 그렸다(`DiaryMoodFace`). Lucide와 iOS에만 들어가는 SDK(GoogleSignIn, Firebase, Google Mobile Ads, RevenueCat KMP)의 고지는 `config/aboutlibraries/`에 있다.

## 광고와 결제 키

저장소에 두지 않고 `local.properties`에 넣는다. 값이 없으면 출시 빌드는 광고를 부르지 않는다.

```properties
admob.app.id=ca-app-pub-...~...
admob.native=ca-app-pub-.../...
admob.interstitial=ca-app-pub-.../...
admob.rewarded=ca-app-pub-.../...
```

iOS는 `iosApp/iosApp/Local.xcconfig`에 넣는다(예시는 `Local.xcconfig.example`). xcconfig는 `//`를 주석으로 읽어 광고 단위의 슬래시를 `/$()`로 끊는다. CD는 이 파일을 `IOS_LOCAL_XCCONFIG_BASE64`로 받는다.

```xcconfig
ADMOB_APP_ID = ca-app-pub-...~...
ADMOB_NATIVE = ca-app-pub-.../$()...
ADMOB_INTERSTITIAL = ca-app-pub-.../$()...
ADMOB_REWARDED = ca-app-pub-.../$()...
REVENUECAT_IOS = appl_...
```

`REVENUECAT_IOS`는 RevenueCat 프로젝트에 만든 App Store 앱의 공개 키다. 비면 iOS는 구매가 없는 무료 앱으로 뜨고, CD는 그런 빌드를 만들지 않는다.

개발 빌드는 늘 Google 시험 광고를 받는다. 실제 광고를 눌러 시험하지 않는다. iOS 앱 ID가 비면 SDK가 앱을 끝내서 `Config.xcconfig`에 구글 공개 시험 앱 ID를 기본으로 둔다.

`app-ads.txt`는 `https://sjunh812.pages.dev/app-ads.txt`에 있다. Play 개발자 웹사이트와 App Store 지원·마케팅 URL은 `https://sjunh812.pages.dev`다. AdMob은 이 주소의 `app-ads.txt`로 앱을 인증한다.

## 사업자 준비

처음 판매하는 개인 개발자 기준 순서다(2026-11-05 공식 자료 확인). `[세무]`는 세무사에게 확인할 것이다. 번호는 저장소에 적지 않는다.

**0. 시작 전**

- [ ] 회사 취업규칙과 근로계약의 겸업 조항을 본다. 근로기준법에는 규정이 없고 회사 규칙에 달렸다([고용부](https://www.moel.go.kr/minwon/fastcounsel/fastcounselView.do?inetDcssMngId=202403041548097201000)).

**1. 사업자등록**

- [x] 홈택스 > 신청/제출 > 사업자등록신청/정정(2026-11-05 처리 완료). 시작 전이나 시작 뒤 20일 안에 한다([국세청](https://www.nts.go.kr/nts/cm/cntnts/cntntsView.do?mi=2444&cntntsId=7777)).
- [ ] 사업장이 따로 없으면 집 주소로 한다([부가세법 6조](https://www.law.go.kr/LSW/lsLawLinkInfo.do?lsJoLnkSeq=900314560&chrClsCd=010202)). 임차했다면 계약서 사본이 필요하다.
- [ ] 업종 후보는 722000(응용 소프트웨어 개발 및 공급업)이다. 스토어 직접 판매 성격이면 525101도 후보다. 공식 코드표 원문은 확인하지 못했다 `[세무]`.
- [ ] 과세 유형을 정한다. 간이과세는 연 매출 1억 400만 원 미만이고, 4,800만 원 미만이면 납부 면제이며, 환급은 없다([국세청](https://www.nts.go.kr/nts/cm/cntnts/cntntsView.do?cntntsId=7806)) `[세무]`.

**2. 통신판매업 신고**

- [x] 2026-11-06 신고 접수, 2026-11-12 신고번호를 받았다. Play는 유료 앱이나 인앱 구매가 있으면 라이선스 번호를 요구하고 면제자용 방법을 안내하지 않아, 면제 고시 대상이어도 신고했다.
- 등록면허세는 신고가 수리되면 내고(40,500원 냈다) 그 뒤 매년 1월 기준으로 다시 낸다. 서울 구와 인구 50만 이상 시 40,500원, 그 밖의 시 22,500원, 군 12,000원이다(광진구 [안내](https://www.gwangjin.go.kr/portal/main/contents.do?menuNo=200744), 금액 구분은 [2차 자료](https://hometax-go.kr/mailorder-costs/)라 고지서로 확인한다). 폐업 신고를 해야 부과가 멈춘다.

**3. Play Console**

- [ ] 개발자 계정 > 내 정보에 사업자등록번호, 전자상거래 라이선스 번호, 발급 기관을 넣는다. 한국 사용자에게 보인다([요구사항](https://support.google.com/googleplay/android-developer/answer/6223646?hl=ko)).
- [x] 판매 계정은 결제 프로필 주소가 공개된다. 집 주소가 공개되어도 그대로 간다(2026-11-06 사용자 결정).
- [x] 결제 프로필 > 대한민국 세금 정보는 "개인" 그대로 둔다. 법인이 아닌 개인사업자는 개인 개발자 계정과 개인 결제 프로필을 쓰고, 연결된 결제 프로필은 바꿀 수 없다(2026-11-18 Play Console 지원팀 답). 그래서 수수료에 부가세 10%가 붙는다([세율](https://support.google.com/googleplay/android-developer/answer/138000?hl=ko)). 대한민국 양식에서 "세금 정보 업데이트"를 누르면 기존 양식이 지워지니 누르지 않는다.
- [x] 결제 프로필 > 미국 세금 정보에 W-8BEN을 냈다(2026-11-18 승인, 기타 저작권 10%, 서비스 0% 조약 세율). **만료 2029-12-31 전에 새로 낸다.**
- [x] 15% 수수료 프로그램 등록(2026-11-12). 첫 100만 달러 15%, 초과분 30%, 구독 갱신 15%다([수수료](https://support.google.com/googleplay/android-developer/answer/112622?hl=ko), [등록](https://support.google.com/googleplay/android-developer/answer/10632485?hl=ko)).
- [x] 정산 계좌 인증(2026-11-13). 지급은 다음 달 15일쯤이다([인증](https://support.google.com/googleplay/android-developer/answer/7161378?hl=ko)).
- [x] 판매자(trader) 상태 선언(2026-11-13 승인). 모든 계정이 2027-02-01까지 해야 한다.

**4. App Store**

- [x] Business > Agreements > Compliance > Korean Law에 사업자등록번호를 넣었다(2026-11-16 활성화). 개인도 사업자등록번호가 필요하다([Apple](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-korea-compliance-information)).

**5. 직장인이 알아둘 것**

- 근로소득과 사업소득을 합쳐 5월에 종합소득세를 신고한다.
- 보수 외 소득이 연 2,000만 원을 넘으면 초과분에 건강보험료가 붙는다([공단](https://www.nhis.or.kr/nhis/policy/wbhada01900m01.do)).

**6. 해마다**

- 부가세 신고: 일반과세자 1월·7월 25일, 간이과세자 1월 25일([기한](https://www.nts.go.kr/nts/cm/cntnts/cntntsView.do?mi=2273&cntntsId=7694)).
- Play 수수료 인보이스를 매달 초 받아 모은다. 결제 센터 > 구독 및 서비스 > 관리 > 거래 보기에서 해당 달 오른쪽 다운로드. 이 인보이스로 수수료 부가세를 매입세액 공제받을 수 있는지는 부가세 신고 전에 세무사에게 묻는다 `[세무]`.
- 한국 고객 부가세, 해외 매출 영세율, AdMob 수익 처리, 현금영수증 의무는 공식 답을 다 찾지 못했다 `[세무]`. AdMob 계정 유형은 바꿀 수 없으니 사업자로 만든다([AdMob](https://support.google.com/admob/answer/12835021?hl=ko)).

## 출시 국가

D11은 닫혔다. 2026-11-27에 중국 본토와 러시아·벨라루스를 뺀 모든 나라로 넓히기로 했고(사용자 결정), 지금까지 아래 묶음을 더했다. 두 스토어 모두 새 빌드 없이 나라를 더하고 뺄 수 있다.

### 지금 나라 (2026-11-29)

| 묶음 | Play | App Store |
| --- | --- | --- |
| 처음 나라 | 한국, 일본, 미국, 캐나다, 오스트레일리아, 뉴질랜드, 그리고 1.7.4 때부터 있던 아르헨티나, 인도 | 한국, 일본, 미국, 캐나다, 호주, 뉴질랜드 |
| 영어를 널리 쓰는 아시아 | 싱가포르, 홍콩 | 같음 |
| 영어를 널리 쓰는 나라 | 아랍에미리트, 말레이시아, 이스라엘, 필리핀, 남아프리카공화국, 나이지리아, 케냐, 파키스탄 | 같음 + 인도 |
| 영어권과 베트남·튀르키예 | 38곳: 가나, 감비아, 그레나다, 나미비아, 도미니카, 라이베리아, 르완다, 모리셔스, 미크로네시아, 바누아투, 바하마, 방글라데시, 버뮤다, 벨리즈, 보츠와나, 사모아, 세이셸, 세인트루시아, 세인트키츠 네비스, 솔로몬 제도, 스리랑카, 시에라리온, 앤티가 바부다, 영국령 버진아일랜드, 우간다, 자메이카, 잠비아, 짐바브웨, 카메룬, 케이맨 제도, 탄자니아, 터크스 케이커스 제도, 통가, 트리니다드 토바고, 파푸아뉴기니, 피지, 베트남, 튀르키예 | 47곳: 왼쪽에서 방글라데시·사모아를 빼고 말라위, 에스와티니, 바베이도스, 세인트 빈센트 그레나딘, 가이아나, 몬트세랫, 앵귈라, 나우루, 팔라우, 브루나이, 아르헨티나를 더함 |
| 대만·중남미 | 21곳: 대만, 멕시코, 브라질, 콜롬비아, 칠레, 페루, 에콰도르, 볼리비아, 파라과이, 우루과이, 베네수엘라, 과테말라, 온두라스, 엘살바도르, 니카라과, 코스타리카, 파나마, 도미니카 공화국, 수리남, 아루바, 아이티 | 19곳: 왼쪽에서 Apple 목록에 없는 아루바·아이티를 뺌 |
| 유럽 | 39곳: EEA 30곳, 영국, 스위스, 알바니아, 보스니아 헤르체고비나, 북마케도니아, 세르비아, 몰도바, 우크라이나, 조지아 | 12곳: 영국, 노르웨이, 아이슬란드, 스위스, 알바니아, 보스니아 헤르체고비나, 북마케도니아, 세르비아, 몬테네그로, 몰도바, 우크라이나, 코소보 |
| 합계 | **116곳** | **95곳** |

두 스토어의 나라 목록이 서로 달라 같은 묶음이라도 수가 다르다.

### 남은 일

- **App Store EU 27곳**: Apple DSA 판매자 정보(2026-11-27 제출, 사업자등록증으로 이름·주소 확인)가 승인되면 가격 및 사용 가능 여부에서 더한다.
- **인도네시아**: 보류. 해외 서비스도 전자 시스템 운영자(PSE) 등록을 하라는 규정(Permenkominfo 5/2020)이 있고 규모 예외를 찾지 못했다.
- **그 밖의 나라**: 위 표에 없는 나라는 아직 더하지 않았다. 더할 때는 아래 규칙과 "나라마다 걸리는 일"을 본다.

### 나라를 더할 때

- 빼는 나라: 중국 본토(구글 드라이브 백업을 쓸 수 없고 사업자 식별번호를 따로 내야 한다), 러시아·벨라루스(스토어 결제와 광고가 막혀 있다고 알려져 있다, 공식 문서로 확인 못 함), 쿠바.
- 가격: Plus 연 구독은 175곳, 광고 제거는 174곳에 Play 가격이 이미 있다. App Store 두 상품은 "선택한 모든 국가 또는 지역"이라 따로 바꾸지 않는다. 가격은 두 스토어 모두 자동 환산이다.
- 화면 언어: 여덟 언어가 없는 나라는 영어로 보인다. 중국어는 번체만 있어 간체 기기에는 영어가 나온다.
- Play 기본 스토어 등록정보 언어는 영어(미국)다. 등록정보가 없는 언어 사용자에게 한국어 대신 영어가 보인다.
- EEA·영국·스위스: 2.3.0부터 광고 동의 창(UMP)이 있어 열 수 있다. Apple EU 판매자 정보와 Play 판매자 선언이 필요하다(아래 표).
- 유료 기능(Plus)을 팔려면 나라와 상관없이 사업자등록번호가 필요하고, Play는 통신판매업 신고번호도 받는다(한국 개발자). 둘 다 마쳤다.
- 국가 바꾸기: App Store는 언제든 바꾸고 24시간 안에 반영되며, 뺀 나라의 기존 사용자도 업데이트를 받는다
  ([Apple](https://developer.apple.com/help/app-store-connect/manage-your-apps-availability/manage-availability-for-your-app-on-the-app-store/)).
  Play는 Production의 국가 목록에서 더하고 빼고, 구독은 새 나라의 가격을 정해야 한다([Play](https://support.google.com/googleplay/android-developer/answer/7550024)).
- 미국 주 개인정보 메시지는 선택이다([AdMob](https://developers.google.com/admob/android/privacy/us-states)).
- 시장: 모바일 OS 중 iOS 비율은 일본 53.8%, 미국 52.0%, 영국 50.1%, 한국 39.3%다(StatCounter 2026년 10월,
  [일본](https://gs.statcounter.com/os-market-share/mobile/japan/)). 일본과 영어권은 iOS가 절반을 넘는다.
  대만 60.2%, 홍콩 47.6%다(2026년 8월, [대만](https://gs.statcounter.com/os-market-share/mobile/taiwan), [홍콩](https://gs.statcounter.com/os-market-share/mobile/hong-kong)).

### 나라마다 걸리는 일

| 나라 | 걸리는 일 | 근거 |
| --- | --- | --- |
| 한국 | 유료 기능: 사업자등록번호·통신판매업 신고번호(Play), 사업자등록번호(Apple, 제품 페이지에 보임). Play 판매자 상태 선언은 모든 계정이 2027-02-01까지 한다(2026-11-13 승인) | [Play 개발자 정보](https://support.google.com/googleplay/android-developer/answer/6223646), [Apple 한국](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-korea-compliance-information/), [Play 판매자 선언](https://support.google.com/googleplay/android-developer/answer/17594752) |
| 일본 | 유료 기능: 특정상거래법 표시(이름·전화·주소, 청구하면 바로 알린다고 적으면 생략할 수 있는 경우가 있음), 정기 결제 최종 확인 화면 항목(가격, 기간, 자동 갱신, 해지 방법), Google 결제 프로필의 자금결제법 동의(2026-12-01까지)와 할부판매법 공시. Play는 특정상거래법 표시를 결제 프로필 정보로 보여주고, 자금결제법·할부판매법 확인은 Google 결제 센터가 요청할 때 답한다. 개발자가 따로 켜는 설정은 없다 | [Play 개발자 정보](https://support.google.com/googleplay/android-developer/answer/6223646), [소비자청 Q&A](https://www.no-trouble.caa.go.jp/qa/advertising.html), [최종 확인 화면 지침](https://www.no-trouble.caa.go.jp/pdf/20241119la02_09.pdf), [Google 결제](https://support.google.com/paymentscenter/answer/17595997) |
| 미국 | 텍사스(2026-06-04)·유타(2026-05-06)·루이지애나(2026-07-01)의 새 Apple 계정에 연령 확인과 보호자 동의가 걸린다. 앱은 Declared Age Range API와 중대한 변경 동의를 다룰 수 있어야 한다. 이 앱에 걸리는지는 iOS를 낼 때마다 다시 본다. Play는 주 단위로 빼주지 않는다 | [Apple](https://developer.apple.com/news/?id=sg176nne), [Apple 연령 확인](https://developer.apple.com/support/age-assurance/), [Play](https://support.google.com/googleplay/android-developer/answer/16569691) |
| 호주 | Apple이 성인 확인이 안 된 사용자에게 18+ 앱만 막는다. 우리 앱은 해당하지 않는다 | [Apple](https://developer.apple.com/news/?id=f5zj08ey) |
| 영국 | 맞춤 광고에 인증 CMP(2024-01-16부터). Play 판매자 선언 대상이고, 개인 판매자는 전화·주소가 모든 나라에 보인다(2027-03-01부터) | [Google CMP](https://support.google.com/adsense/answer/13554116), [Play 판매자 선언](https://support.google.com/googleplay/android-developer/answer/17594752) |
| EEA·스위스 | 인증 CMP(EEA 2024-01-16, 스위스 2024-07-31). Apple 판매자 정보(주소·전화·이메일, 주소 증빙)가 없으면 EU에서 내려간다(2025-02-17부터). Play 판매자 선언 | [Apple DSA](https://developer.apple.com/help/app-store-connect/manage-compliance-information/manage-european-union-digital-services-act-trader-requirements/), [Apple 공지](https://developer.apple.com/news/?id=einwn76m), [Google CMP](https://support.google.com/adsense/answer/13554116) |
| 베트남·튀르키예 | 새 규정(Decree 147/2024, Law 7578)은 앱 스토어와 게임 플랫폼 대상이라 일기 앱이 따로 할 일은 찾지 못했다 | - |
| 인도네시아 | 전자 시스템 운영자(PSE) 등록. 그래서 보류 | Permenkominfo 5/2020 |
| 중국 본토 | 사업자 식별번호(USCI) 등 추가 정보를 낸다. 구글 드라이브 백업을 쓸 수 없어 내지 않는다 | [Apple](https://developer.apple.com/cn/help/app-store-connect/manage-compliance-information/manage-information-for-state-council-decree-no-810) |
| 그 밖에 더한 나라 | 나라별 요구를 따로 찾아보지 않았다(확인 못 함) | - |

## 출시 전 확인

판마다 위에서부터 본다. 체크 칸이 있는 줄은 아직 끝나지 않은 일이라 사용자에게 보여주고 이번 판에 필요한지 묻는다. 체크 칸이 없는 줄은 판마다 하는 일이고, 업그레이드 시험이 마지막이다.

**남은 일**

- [ ] App Store EU 27곳 더하기(위 "출시 국가" 남은 일).
- [ ] App Store iPhone 6.9" 칸에 `iphone-large-1~8` 넣기(다음 iOS 제출 때).
- [ ] AdMob iOS 앱에 App Store를 연결한다. AdMob의 "검토 필요·게재 제한"은 App Store에 올라간 앱을 연결하면 풀린다.
- [x] Play "새로운 기능" 란과 App Store 설명에 광고와 광고 제거를 적는다(Play 문구와 App Store 설명 끝 약관 줄은 `docs/store/listing.md`에 있다).
- [ ] 영어·일본어 화면 문구와 스토어 설명을 그 언어 앱·운영체제 용어로 검색해 맞춘다. 일본어 화면 글꼴(D13)도 이때 정한다.
- [ ] 2026-11-14 화면 확인에서 남은 것: 1.3배 글자에서 홈의 백업 상태 줄이 영어·일본어로 말줄임되고, 일본어 백업 화면 설명이 어절 중간에서 줄이 나뉜다. 태블릿은 보지 못했다.
- [ ] 새 버전 안내의 실제 Play 유연 업데이트는 내부 앱 공유 빌드로, iOS App Store 화면은 실기기로 확인한다(개발 빌드에서는 개발자 모드 "새 버전"으로만 봤다).
- [ ] 디시 일기장 갤러리 소개 글(`docs/marketing-posts.md`).

**판마다**

- 화면이 바뀌었으면 스토어 스크린샷을 다시 만든다(위 "스크린샷과 그래픽").
- 출시 노트와 Remote Config 업데이트 요약을 여덟 언어로 쓰고 사용자에게 확인받는다(`docs/store/listing.md` "새로운 기능").
- 화면 언어 확인: 한국어를 먼저 보고, 글이 긴 언어에서 잘리거나 겹치는 곳이 없는지, 날짜·시각이 그 언어 형식인지 본다. 기본·큰 글자 둘 다 본다.
- Play에서 받은 앱으로만 되는 것(글꼴 받기, Play 결제, 리뷰 창)은 내부 테스트 트랙으로 본다. 리뷰 창은 테스터 목록에 있는 Gmail 계정이 기기 기본 계정이고, 그 계정으로 Play에서 앱을 받은 적이 있고, 이 앱에 리뷰를 남긴 적이 없어야 뜬다. 내부 앱 공유로 받으면 제출 버튼이 꺼져 있다([Play](https://developer.android.com/guide/playcore/in-app-review/test)). iOS는 개발 빌드에서 늘 뜨고 TestFlight에서는 뜨지 않는다.
- Play 관리형 게시는 꺼져 있다. 검토를 지나면 바로 나가므로, 스토어 등록정보에 저장해 둔 새 기능 그림은 그 기능이 든 판과 함께 검토에 보낸다.
- 출시 뒤 며칠 동안 Crashlytics 비정상 종료, 기록 이전 실패 수, Play 비정상 종료·ANR을 본다. 이전 실패가 하나라도 있으면 원인을 고쳐 다음 빌드로 낸다.
- Play 경고는 [더보기]의 API 목록을 아래 "Play 경고 중 고칠 것이 없는 것"과 견준다. 새 라이브러리가 나오면 그 판의 릴리스 노트를 본다.
- 업그레이드 시험: 이전 업그레이드 계측 시험을 돌린다(`docs/migration.md` 시험, `/emulator-check`). 원본 해시 그대로, 일기·사진 수 일치를 본다.

## Play 경고 중 고칠 것이 없는 것

2.0.0 (43)에서 확인했다(2026-11-15).

- "비트맵 다운샘플링으로 앱 성능을 개선하세요": 매핑으로 풀면 `mzb`는 `com.google.android.gms.internal.ads.zzemc`(Google 광고 SDK 내부), `n2c`는 `com.android.billingclient.api.zzet`(Play 결제 라이브러리 내부)다. 우리 코드가 아니다. 두 SDK를 올릴 때 경고가 사라지는지만 본다.
- "일부 사용자에게는 더 넓은 화면이 표시되지 않을 수 있습니다", "앱에서 더 넓은 화면용으로 지원 중단된 API 또는 파라미터를 사용합니다": 우리 코드 문제가 아니다.
  - 앱의 모든 화면(`MainActivity`, 개발 빌드의 `DevModeActivity`·`ScreenCatalogActivity`)은 `enableEdgeToEdge()`를 부르고, 테마 XML에 `statusBarColor`·`windowLayoutInDisplayCutoutMode`가 없으며, 우리 코드는 지원 중단 창 API를 부르지 않는다.
  - 출시 APK의 dex를 R8 매핑으로 풀면 `Window.setStatusBarColor`·`setNavigationBarColor`·`setDecorFitsSystemWindows`와 `layoutInDisplayCutoutMode`를 쓰는 곳은 모두 androidx다. `androidx.activity`의 `EdgeToEdgeApi23/26/28/29/30/35`(곧 `enableEdgeToEdge()` 자체), `androidx.core`의 `WindowCompat`, `androidx.core:core-splashscreen`의 `SplashScreen$Impl31`이다. 광고 SDK와 결제 SDK에서는 나오지 않았다.
  - 이 호출은 Android 14 이하에서 넓은 화면을 켜려고 SDK 판을 보고 부르는 하위 호환 코드라 지울 수 없다. Play는 이 호출을 정적으로 찾아 경고하므로 이 라이브러리를 쓰는 동안은 경고가 남는다.

## App Store

### 계정과 앱

- Apple Developer Program 개인 가입(2026-11-15 승인, 연 99달러). 스토어 판매자 이름에 법적 실명이 나온다. 같은 Apple 계정이 회사 팀에도 들어가 있지만 그 팀은 쓰지 않는다.
- 개인 팀 ID는 `iosApp/project.yml`의 `DEVELOPMENT_TEAM`과 CD 비밀값 `IOS_TEAM_ID`에 있다. 서명된 앱에 그대로 드러나는 값이라 비밀값이 아니다.
- 앱 ID `org.sjhstudio.diary`는 Xcode 자동 서명이 만들었다. 켤 기능은 인앱 결제뿐이다(푸시, iCloud, App Group은 쓰지 않는다). 인앱 결제는 모든 앱 ID에 기본으로 켜져 끌 수 없다.
- App Store Connect 앱: Apple ID 6835116731, 기본 언어 한국어. 이름·부제·홍보 문구·키워드·설명은 `docs/store/listing.md`에 있다. 영국 영어 현지화도 있다. 카테고리는 라이프스타일(보조 생산성), 연령 등급 4+(광고 있음만 예), 콘텐츠 권한은 "제3자 콘텐츠 사용", 가격은 무료다.
- 구독 앱은 설명에 이용약관 링크가 있어야 한다(3.1.2). 설명 끝에 우리 약관과 처리방침 주소를 적고 EULA 칸은 비워 Apple 표준을 쓴다(2026-11-13 사용자 결정).
- 출시 방식은 자동 출시다. 날짜를 맞춰야 하면 '수동 출시'로 바꾼다.
- 업로드: CD는 iOS 서명 값이 없어 IPA를 만들지 않는다. Mac에서 Xcode로 아카이브해 App Store Connect에 올린다. 올리기 전에 Archive > Generate Privacy Report를 본다. 표준 HTTPS만 써서 암호화 면제다.
- 비즈니스: 유료 앱 계약, 은행, 미국 세금(W-8BEN과 "Certificate of Foreign Status of Beneficial Owner"를 따로 냄), Korean Law가 활성화됐다(2026-11-16).
- 추천 노미네이션(앱 > 피처링 > 피처링 요청): 비용이 없고 선정은 보장되지 않는다. 뽑힌 경우에만 Apple이 연락한다. 출시는 노미네이션 때문에 미루지 않는다. 지금 낸 것은 "iOS 출시"(앱 출시, 게시일 2026-12-07)와 "새해 일기 · 테마 색과 새 나라"(앱 개선, 2026-11-26~2027-01-15)다. Play 추천 후보 양식은 2022년부터 있던 기존 앱이라 대상이 아니다.
- 맞춤형 제품 페이지 세 개(감정 일기, 사진 일기, 비밀 일기)에 여덟 언어 키워드를 잇고 심사에 냈다(2026-11-29). 같은 키워드 조합은 한 페이지에만 이을 수 있다. 구성은 `docs/store/listing.md` "맞춤 페이지"에 있다.

### 심사 메모

영어로 넣고 연락처를 함께 적는다.

- 회원 계정이 없다. 구글 로그인은 백업을 사용자 본인의 구글 드라이브에 두는 권한만 받는다(4.8 Sign in with Apple, 5.1.1(v) 계정 삭제에 해당하지 않음). 백업을 시험할 구글 계정이 필요하면 심사용 계정을 따로 적는다.
- 구매 복원은 설정 > Plus 화면에 있다.
- 추적 허용 창 띄우는 순서: "The App Tracking Transparency prompt appears right before the first full-screen ad: write and save one entry, then tap OK on the ad notice." 광고를 받지 못했어도 이 순간에 뜬다(`docs/DECISIONS.md` 2026-11-16).
- 첫 구독 상품은 구독 그룹으로 넣어야 제출된다.

### 앱에 들어 있는 것

| 항목 | 상태 | 자리 |
| --- | --- | --- |
| 권한 문구(Face ID, 카메라, 위치, 추적) 여덟 언어 | 있음 | `iosApp/project.yml`, `*.lproj/InfoPlist.strings` |
| 사진 고르기 | 권한 문구가 필요 없다. 시스템 사진 고르기는 앱에 보관함 권한을 주지 않는다 | FileKit |
| 알림 | 매일 알림과 백업 알림 모두 기기 안 알림이다. 푸시 권한(APNs)과 인증서는 쓰지 않는다 | `IosReminderScheduler`, `IosBackupNotifier` |
| 추적 동의(ATT) | 첫 광고(목록·보상형·전면)를 받기 직전에 한 번 묻는다. 전면 광고 차례에는 광고를 받았는지와 상관없이 묻는다. 거절해도 광고는 나온다 | `GoogleAdsBridge` |
| 광고 동의 창(UMP) | EEA·영국·스위스에서만 첫 목록 광고 직전에 뜨고, 그다음 추적 허용을 묻는다(`docs/business.md` 광고 동의) | `GoogleAdsBridge` |
| 개인정보 매니페스트 | 앱이 직접 쓰는 필수 사유 API 네 가지(남은 공간, 파일 시각, 부팅 시각, UserDefaults)를 적었다. 수집 데이터는 SDK(Firebase, Google 광고, GoogleSignIn)가 각자 매니페스트로 알린다. RevenueCat은 KMP SDK 안에 정적으로 묶여 와서 자체 매니페스트가 따라오지 않으므로, 그 매니페스트의 구매 기록(앱 기능, 연결 안 됨)을 우리 매니페스트에 옮겨 적었다 | `iosApp/iosApp/PrivacyInfo.xcprivacy` |
| 수출 규정 | 표준 HTTPS만 써서 `ITSAppUsesNonExemptEncryption`을 false로 뒀다. TestFlight가 빌드마다 묻지 않는다 | `iosApp/project.yml` |
| 구글 드라이브 | iOS OAuth 클라이언트 ID를 `Local.xcconfig`에서 읽는다. 로그인은 드라이브 권한만 받고 계정을 만들지 않는다 | `GoogleDriveBridge` |
| 자동 백업 | 백그라운드 작업 하나(`org.sjhstudio.diary.backup.daily`)와 앱이 뒤로 갈 때 확인. 실행 시각은 시스템이 정한다 | `DailyBackupTask` |
| 구매 | RevenueCat KMP SDK. 광고 제거, Plus 연·월 구독, 구매 복원, 구독 관리 링크. 복원은 Apple 계정 로그인 창을 띄울 수 있다 | `IosBilling.kt` |
| 전면 광고 원격 스위치 | Firebase Remote Config `interstitial_enabled`. Android와 같은 값을 본다 | `FirebaseReporter` |

설정의 "리뷰 남기기"는 App Store 리뷰 쓰기 주소(앱 Apple ID 6835116731)로 보낸다. iOS에는 아직 개발자 모드가 없다. 실행 인자 `-diaryPlan PLUS`로 요금제만 바꾼다.

### 남은 일

- [ ] Apple Distribution 인증서와 App Store 배포 프로필을 만들어 CD 비밀값(`IOS_CERTIFICATE_P12_BASE64`, `IOS_CERTIFICATE_PASSWORD`, `IOS_PROVISIONING_PROFILE_BASE64`, `GOOGLE_SERVICE_INFO_PLIST_BASE64`, `IOS_LOCAL_XCCONFIG_BASE64`)에 넣는다.
- [ ] App Store 소규모 사업자 프로그램(Small Business Program, 수수료 15%): 2026-11-16 신청했고 Apple 메일로 결과가 온다. 승인되면 RevenueCat App Store 앱 설정의 "Apple Small Business Program"에 승인 메일의 시작일(Start date)을 넣는다. 넣어야 RevenueCat 매출이 15% 수수료로 계산된다. 그 전까지는 비워둔다.
- [ ] App Store Connect 한국 세금 양식(2026-11-16 대기 중).
- [ ] TestFlight 실기기: 샌드박스 계정으로 구매, 취소, 승인 대기(구입 요청), 복원, 재설치 뒤 자동 복원, 구독 만료. 함께 첫 실행 Apple 계정 로그인 창, 구글 드라이브 백업·복원, 카메라 촬영, 약관 링크, 잠금 가림 화면, 기기 글자 크기 반영, 추적 허용 창, Face ID 잠금을 본다. 시뮬레이터에서는 보지 못했다. 실기기 화면 시험은 `iosApp/DiaryUITests`(`PurchaseFlow`, `DriveFlow`)에 있다.

## Firebase

Spark 무료 요금제. 설정 파일은 저장소에 두지 않는다.
프로젝트는 드라이브 OAuth와 같은 `diary-app`(`stone-rhythm-310608`)이다. Firebase 프로젝트를 지우면 Cloud 프로젝트도 지워져 드라이브 백업 연결이 끊긴다. 지우지 않는다.
비정상 종료 시험: `adb shell am start -n org.sjhstudio.diary/.debug.DevModeActivity --ez crash true` 뒤 앱을 다시 연다.

- Android: `composeApp/google-services.json`
- iOS: `iosApp/iosApp/GoogleService-Info.plist`

파일이 있으면 빌드가 켜고, 없으면 아무것도 보내지 않는다. 개발 빌드는 보내지 않는다. 확인할 때는 `local.properties`에 `firebase.debug=true`를 넣고 `adb shell setprop debug.firebase.analytics.app org.sjhstudio.diary`로 DebugView를 켠다.
출시 빌드는 Android 난독화 매핑과 iOS dSYM을 자동으로 올린다.

Google Cloud `diary-app`의 iOS OAuth 클라이언트는 번들 ID `org.sjhstudio.diary`, App Store ID, 팀 ID를 넣어두었다. 구글 동의 화면 브랜드 검증은 하지 않는다(2026-11-17 사용자 결정). 홈페이지·처리방침이 제3자 호스팅의 하위 주소에 있어 소유 도메인으로 인정받지 못했고, 무료로 믿고 쓸 도메인이 없다. 범위가 민감하지 않고(`drive.file`) 게시 상태가 프로덕션이라 로그인·백업은 그대로 되고, 로그인 창에 앱 이름·로고가 나오지 않을 뿐이다. 브랜딩 링크와 승인된 도메인은 `sjunh812.pages.dev`이고, 로고는 스토어 아이콘(`docs/store/play-512.png`)이라 아이콘을 바꾸면 함께 바꾼다. 도메인이 생기면 DNS로 소유를 확인한 뒤 다시 낸다.

### 새 버전 안내 원격 값(스펙 009)

앱은 12시간에 한 번 값을 받는다. 키를 늘려도 받는 횟수는 같다. 받지 못하면 빈 값이라 기본 문구 카드가 되고 강제는 걸리지 않는다.
Android와 iOS는 버전 번호를 맞추므로 값은 기본값 하나로 둔다. 카드는 그 기기의 스토어가 업데이트할 수 있다고 답할 때만 떠서, 한쪽 출시가 늦어도 먼저 뜨지 않는다. 고침이 한쪽에만 들어간 버전(예: Android 결제만 고침)일 때만 조건 "플랫폼 iOS"(또는 Android)를 더해 그쪽 요약을 비우거나 따로 쓴다(2026-11-21 사용자 결정).

매개변수는 콘솔에 "인앱 기본값"(빈 값)으로 만들어두었다. 쓸 때는 값만 넣고 [변경사항 게시]를 누른다. 지금 값은 2.3.0 두 줄이다(2026-11-29 게시, 구성 버전 5, 값은 `docs/store/listing.md` "Remote Config 업데이트 요약").

| 키 | 값 | 언제 고치나 |
| --- | --- | --- |
| `update_note_version` | 업데이트 요약이 가리키는 버전 이름(예: `2.3.0`). 지금 앱보다 높을 때만 보인다. 2.3.0부터 요약이 없으면 홈 카드가 뜨지 않으니, 사용자에게 알릴 판에서만 넣는다(꼭 필요한 업데이트는 요약 없이도 뜬다) | 새 버전이 두 스토어에 열린 뒤 |
| `update_note_ko`·`_en`·`_ja`·`_zh_Hant`·`_es`·`_pt`·`_de`·`_fr` | 그 버전에서 가장 좋아진 점. 한 문장이나, 줄마다 한 가지씩 두 줄(콘솔 값에 실제 줄바꿈. 옛 앱이 읽으니 `\n` 글자는 안 됨). 원격 설정 키에 하이픈을 쓸 수 없어 중국어는 `zh_Hant`. 비어 있는 언어는 영어 문장이 나온다. 카드 제목 "새 버전이 나왔어요" 아래 줄이라 새 기능은 "이제 ~할 수 있어요"처럼 새로 생긴 것이 드러나게 쓴다. 홈 카드 설명 첫 줄이라 태블릿 목록 칸에서도 두 줄을 넘지 않게(한국어 30자, 영어 60자, 일본어 25자 안팎) | 같은 때. 한국어는 `korean-humanizer`·맞춤법 검사 |
| `update_min_version` | 강제 업데이트 기준 버전. 이보다 낮은 앱에는 닫을 수 없는 카드가 뜬다. 강제 업데이트가 없으면 빈 값(지금 빈 값) | 기록을 지키는 고침처럼 꼭 받아야 할 때만 |

새 버전은 단계적 출시로 아직 열리지 않은 기기에는 알리지 않는다. Play가 업데이트할 수 있다고 답할 때, iOS는 App Store 조회가 새 버전을 돌려줄 때만 카드가 뜬다.

## 결제 콘솔 설정

앱은 아래 이름을 쓴다(`StoreIds`).

- 상품: 인앱 `ad_free`(광고 제거, ₩9,900), 구독 `plus_yearly`(1년, ₩14,900)와 `plus_monthly`(1개월, ₩1,900, 스펙 015), 체험 없음. Play는 구독 상품마다 기본 요금제 `yearly`·`monthly`, App Store는 비소모품 `ad_free`와 구독 그룹 "Plus"의 `plus_yearly`·`plus_monthly`다. App Store 구독 그룹 안 순서는 `plus_yearly`를 위(높은 단계)로 둔다(`plus_yearly` 1단계, `plus_monthly` 2단계). 그래야 월 → 1년 바꾸기가 다음 갱신일을 기다리지 않고 바로 된다(Apple: 높은 단계로 바꾸면 업그레이드, [Apple 구독 단계](https://developer.apple.com/app-store/subscriptions/#ranking)). Play는 앱이 기존 월 구독을 넘겨 남은 기간을 시간으로 쳐 주며 바로 바꾼다(`WITH_TIME_PRORATION`, [Play 구독 바꾸기](https://developer.android.com/google/play/billing/subscriptions#change)). 앱은 지금 상품(월·1년)을 모르면 1년을 사지 않는다. 바꾸기 없이 사면 두 구독이 함께 결제될 수 있어서다. 가격은 기준 국가 한국으로 정하고 다른 나라는 자동 환산이다. 상품 이름과 설명은 `docs/store/listing.md` "인앱 상품 이름"에 있다. `plus_monthly`는 2026-11-30 두 스토어에 등록했다. Play는 기본 요금제를 활성으로 켰고(175개 나라), App Store는 175개 나라·세 언어·₩1,900으로 넣었다. App Store는 다음 앱 버전과 함께 심사에 낸다.
- 결제 유예: Play `plus_yearly` 기본 요금제 `yearly`는 유예 기간 14일(Google 권장값), 계정 보류 자동 계산 46일이다. `plus_monthly` 기본 요금제 `monthly`는 유예 기간 7일(월 구독의 Google 권장값), 계정 보류 자동 계산 53일이다. App Store "청구 유예 기간"은 16일, 모든 갱신, 프로덕션 및 샌드박스로 켰다. 16일은 Play 14일에 가장 가까운 선택지다(2026-11-21 확인).
- RevenueCat 권한: `ad_free`는 `ad_free` 상품, `plus`는 `plus_yearly`·`plus_monthly` 상품에 잇는다. Play 앱과 App Store 앱이 같은 프로젝트에 있고 두 스토어 상품을 같은 권한에 잇는다. 구매는 스토어마다 따로다(`docs/business.md` 결제 구현 원칙). 앱은 오퍼링 없이 상품 ID로 부른다.
- Google 실시간 개발자 알림(RTDN)은 켜져 있다: Play Console 수익 창출 설정의 주제 `projects/stone-rhythm-310608/topics/Play-Store-Notifications`, 알림 범위 "정기 결제, 무효화된 구매, 모든 일회성 제품", 그 주제에 RevenueCat 구독이 붙어 있다. Pub/Sub은 결제 계정 없이 쓴다. 환불하면 1분쯤 뒤 RevenueCat 권한이 빠지고, 앱은 다음 포그라운드 때 광고를 다시 보인다(2026-11-14 시험, 구매 복원을 누르지 않아도 됨).
- App Store: 인앱 구입 키(.p8, 사용자 및 액세스 > 통합 > 인앱 구입)는 팀 전체가 쓰는 키이고 RevenueCat에 올렸다. 저장소에 두지 않는다. Apple 서버 알림 URL(운영·샌드박스)은 App Store Connect 앱 정보에 RevenueCat 주소로 들어가 있다. RevenueCat 상품 상태가 "Could not check"인 것은 선택 기능인 App Store Connect API 키를 넣지 않아서이고 구매와는 상관없다.
- 키: RevenueCat Google 공개 키는 `local.properties`의 `revenuecat.android`와 CD 비밀값 `REVENUECAT_ANDROID`에, Apple 공개 키는 `iosApp/iosApp/Local.xcconfig`의 `REVENUECAT_IOS`에 넣는다. 이 값이나 광고 ID가 없으면 CD가 멈춘다.
