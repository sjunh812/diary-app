# 스토어 등록 문구

두 스토어에 지금 올라가 있는 글이다. 기준은 2.3.0 (52)다. 출시 나라는 Play 116곳, App Store 95곳이다(EU 27곳은 Apple DSA 승인 뒤).
아래 코드 블록은 스토어에 넣은 글 그대로다. 고치면 스토어와 이 문서를 함께 고친다. 지난 글은 git 기록에 있다.

- 없는 기능(위젯, 동기화, 스티커)과 순위·수상·할인 표현은 쓰지 않는다(Play 메타데이터 정책).
- 한국어·영어·일본어 말고 다섯 언어(중국어 번체·스페인어·포르투갈어·독일어·프랑스어)는 맨 아래 "다른 언어"에 모았다. 원어민 검수 전이다.

## 이름

| 칸 | 한국어 | 영어(미국) | 영어(영국) | 일본어 |
| --- | --- | --- | --- | --- |
| Play 이름(30자) | 1일 1일기 - 바쁜 현대인을 위한 간편한 일기장 | 1 Day 1 Diary - Simple Journal | (영어 미국과 같음) | 1日1日記 - 忙しい人のためのかんたん日記帳 |
| App Store 이름(30자) | 1일 1일기 - 바쁜 현대인을 위한 간편한 일기장 | 1Day1Diary - Simple Journal | 1Day1Diary: Simple Journal | 1日1日記 - 忙しい人のためのかんたん日記帳 |
| App Store 부제(30자) | 하루 한 줄, 매일 쓰는 습관 | Build a daily journaling habit | Build a daily journaling habit | 1日1行、毎日つづく日記習慣 |

- 한국어 이름은 1.7.4부터 쓰던 것이다. "브랜드 - 한 줄 소개" 꼴이라 무엇을 하는 앱인지 읽히고, 기존 사용자와 검색 노출이 이어진다(`docs/DECISIONS.md` 2026-11-12).
- App Store도 2.2.1부터 Play와 같은 이름이다. 가장 센 검색 칸인 이름에 "일기장"을 두려는 것이다. 부제는 이름과 겹치지 않는 낱말(습관, 매일, 한 줄)로 일기 습관을 말한다.
- App Store에서는 영어 "1 Day 1 Diary"와 일본어 「1日1日記」를 다른 앱이 이미 써서 그 이름만으로는 넣을 수 없다. 그래서 "브랜드 - 한 줄 소개" 꼴로 늘렸고, 영어 브랜드는 붙여 쓴 "1Day1Diary"다(`docs/DECISIONS.md` 2026-11-16).
- App Store는 한 앱 안에서도 현지화마다 이름이 달라야 한다. 영국 영어는 미국 영어와 같은 이름을 넣으면 "이미 사용 중"으로 거절돼 쌍점 꼴로 썼다. 호주·캐나다 영어 현지화도 같은 까닭으로 두지 않는다. 호주·뉴질랜드는 영국 영어를, 캐나다는 미국 영어를 보여준다.
- 영국 영어는 싱가포르·홍콩·말레이시아·인도·필리핀·남아공·UAE·이스라엘·나이지리아·케냐·파키스탄의 기본 언어이고, 호주·뉴질랜드·한국의 추가 언어다([App Store 현지화 표](https://developer.apple.com/help/app-store-connect/reference/app-store-localizations)). 설명·홍보 문구·URL은 미국 영어와 같고, 스크린샷은 미국 영어 그림을 이어받는다.

## 간단한 설명

Play 80자 칸이다.

- 한국어: 한 줄이면 오늘 일기 끝. 짧게 써도 매일 쌓이면 나만의 기록이 돼요.
- 영어: Today's diary entry in one line. Short entries add up to a record of your own.
- 일본어: 1行で今日の日記は完了。短くても、毎日つづければ自分だけの記録になります。

정한 까닭:

- 짧은 칸에는 앱을 쓰는 까닭만 둔다. 드라이브 백업은 줄여 쓰면 무엇이 어디로 가는지 흐려져 자세한 설명에서 다룬다.
- 이름의 "바쁜 현대인을 위한 간편한 일기장"을 되풀이하지 않고, App Store 홍보 문구 앞 두 줄과 같은 말을 쓴다.
- 기분은 고르지 않아도 되므로 첫머리에 기분을 앞세우지 않는다(소개 사이트와 같은 말).
- 영어는 이름 밖에서 "diary"를 한 번 더 쓰려고 "diary entry"라고 썼다.

## 자세한 설명

Play는 목록 태그를 받지 않아 줄머리표(•)로 쓰고 묶음 제목만 `<b>`로 굵게 한다. 광고 위치는 Play의 "광고 포함" 표시가 알려주므로 빼고 Plus 혜택만 짧게 둔다. 복원 합치기, 개인정보, 예전 버전 안내도 넣지 않는다.

기분 15가지·기분 테마·Plus 혜택을 반영한 여덟 언어 설명을 2026-11-29 검토에 보냈다. 설명을 물려받는 맞춤 등록정보 8개도 함께 바뀐다.

### 한국어

```text
바쁜 날에도 쓰기 쉽게 꼭 필요한 것만 담은 일기장이에요.
매일 한 편씩 쓰는 습관을 만들어보세요.

<b>일기 쓰기</b>
• 사진, 날씨, 장소를 함께 담아 사진 일기로 남겨요. 사진은 한 편에 10장까지 넣을 수 있어요.
• 그날 기분을 15가지 중에서 골라 감정 일기로 남겨요.
• 글자 색과 형광펜으로 중요한 부분을 표시해요.
• 쓰는 동안 자동으로 임시 저장돼요.

<b>지난 일기 보기</b>
• 목록과 달력으로 지난 일기를 한눈에 봐요.
• 검색과 즐겨찾기로 원하는 일기를 바로 찾아요.
• 어떤 기분이 많았는지 주별·월별·연별로 돌아봐요.
• 실수로 삭제한 일기도 30일 동안 휴지통에서 복원할 수 있어요.

<b>백업과 잠금</b>
• 일기와 사진을 내 구글 드라이브에 백업해요. 드라이브 없이 파일 하나로 보관할 수도 있어요.
• 비밀번호나 생체인증으로 잠그면 나만 보는 비밀 일기가 돼요.

<b>테마와 화면</b>
• 기분 테마 9가지 중에서 마음에 드는 그림을 골라요. 4가지는 Plus 전용이에요.
• 테마 색은 7가지, 글꼴은 11종 중에서 골라요.
• 글자 크기와 다크 모드도 원하는 대로 바꿀 수 있어요.
• 목록은 피드, 카드, 사진 격자 세 가지로 볼 수 있어요.
• 태블릿에서는 목록과 일기가 나란히 보여요.

<b>Plus(연·월 구독)</b>
• 광고 없이 써요.
• 한 편에 사진을 30장까지 넣어요.
• 기분 테마를 4가지 더 고를 수 있어요.
• 테마 색을 원하는 색으로 직접 골라요.
• 체크리스트와 고급 통계를 써요.
• 목록에서도 글자 서식이 그대로 보여요.
• 광고만 없애고 싶다면 일회성 구매인 광고 제거도 있어요.

문의: sjunh812@naver.com
```

### 영어

```text
A diary with just what you need, so it's easy to write even on busy days.
Build a habit of writing one entry a day.

<b>Write</b>
• Add photos, weather, and place to keep a photo diary. Up to 10 photos per entry.
• Pick from 15 moods to keep a simple mood journal.
• Mark what matters with text color and highlights.
• Your draft is saved automatically as you write.

<b>Look back</b>
• See past entries at a glance in a list or on a calendar.
• Find any entry quickly with search and favorites.
• See which moods came up most by week, month, and year.
• Deleted an entry by mistake? Restore it from Trash within 30 days.

<b>Backup and lock</b>
• Back up entries and photos to your own Google Drive, or keep them in a single file without Drive.
• Lock it with a passcode or biometrics and keep a private diary only you can read.

<b>Themes and display</b>
• Choose a look you like from 9 mood themes. 4 of them come with Plus.
• Pick from 7 theme colors and 11 fonts.
• Adjust text size and dark mode to suit you.
• View your list as a feed, cards, or a photo grid.
• On tablets, the list and entry appear side by side.

<b>Plus (yearly or monthly subscription)</b>
• Write without ads.
• Add up to 30 photos per entry.
• Choose from 4 more mood themes.
• Pick any theme color you like.
• Use checklists and advanced stats.
• See text formatting in the list too.
• Just want to remove ads? There's a one-time purchase too.

Contact: sjunh812@naver.com
```

### 일본어

```text
忙しい日でも書きやすいように、必要なものだけを入れた日記帳です。
毎日1つずつ書く習慣をつくってみましょう。

<b>日記を書く</b>
• 写真、天気、場所を一緒に残して、写真日記にできます。写真は1件に10枚までです。
• その日の気分を15種類から選んで、気分日記として残せます。
• 文字色やマーカーで、大事なところを目立たせられます。
• 書いている間は自動で下書き保存されます。

<b>過去の日記を見る</b>
• 一覧とカレンダーで過去の日記をひと目で見られます。
• 検索とお気に入りで、読みたい日記をすぐに探せます。
• 週・月・年ごとに、どんな気分が多かったかをふりかえれます。
• 間違えて削除した日記も、30日間はゴミ箱から復元できます。

<b>バックアップとロック</b>
• 日記と写真を自分のGoogleドライブにバックアップできます。ドライブを使わずに1つのファイルで保管することもできます。
• パスコードと生体認証でロックして、自分だけの鍵付き日記にできます。

<b>テーマと画面</b>
• 9種類の気分テーマから好きな絵柄を選べます。そのうち4種類はPlus専用です。
• テーマカラーは7色、フォントは11種類から選べます。
• 文字サイズやダークモードも好みに合わせて変えられます。
• 一覧はフィード、カード、写真グリッドの3種類で表示できます。
• タブレットでは一覧と日記が並んで表示されます。

<b>Plus（年額・月額サブスクリプション）</b>
• 広告なしで使えます。
• 1件に写真を30枚まで追加できます。
• 気分テーマをさらに4種類選べます。
• テーマカラーを好きな色に自由に選べます。
• チェックリストと詳しい統計を使えます。
• 一覧でも文字の書式がそのまま表示されます。
• 広告だけを消せる1回の購入もあります。

お問い合わせ: sjunh812@naver.com
```

## App Store 홍보 문구

170자 칸이다. 심사 없이 바꿀 수 있다. 설명 첫 줄과 화면에 이어 보이므로 같은 말이 두 번 나오지 않게 한다.

```text
한 줄이면 오늘 일기 끝.
짧게 써도 매일 쌓이면 나만의 기록이 돼요.
일기와 사진은 내 기기와 내 구글 드라이브에만 남아요.
```

```text
Today's entry, in one line.
Short entries add up to a record of your own.
Your entries and photos stay on your device and your own Google Drive.
```

```text
1行で今日の日記は完了。
短くても、毎日つづければ自分だけの記録になります。
日記と写真は、自分の端末と自分のGoogleドライブだけに残ります。
```

## App Store 설명

Play 자세한 설명에서 `<b>`를 빼 묶음 제목을 그대로 두고, "태블릿"을 "iPad"로 바꿨다. 본문 다음 줄에 문의 주소, 그 아래에 구독 안내와 약관 줄을 붙여 한 칸에 넣는다.

- 구독 앱은 설명에 이용약관 링크가 있어야 한다(App Store 심사 지침 3.1.2). Day One, Daylio, Journey, Diarium, 꼬박일기처럼 설명 끝에 이용약관과 처리방침 주소를 적고, 사용권 계약(EULA) 칸은 비워 Apple 표준 사용권 계약을 쓴다.
- 기분 15가지·기분 테마·Plus 혜택을 반영한 설명(2026-11-29)은 다음 iOS 버전을 낼 때 넣는다. 그때까지 App Store에는 옛 설명이 남아 있다.
- 약관·처리방침 주소는 한국어만 한국어 페이지이고, 나머지 언어는 모두 영어 번역본(`/en/1day1diary/terms/`, `/en/1day1diary/privacy/`)이다.

### 한국어

```text
바쁜 날에도 쓰기 쉽게 꼭 필요한 것만 담은 일기장이에요.
매일 한 편씩 쓰는 습관을 만들어보세요.

일기 쓰기
• 사진, 날씨, 장소를 함께 담아 사진 일기로 남겨요. 사진은 한 편에 10장까지 넣을 수 있어요.
• 그날 기분을 15가지 중에서 골라 감정 일기로 남겨요.
• 글자 색과 형광펜으로 중요한 부분을 표시해요.
• 쓰는 동안 자동으로 임시 저장돼요.

지난 일기 보기
• 목록과 달력으로 지난 일기를 한눈에 봐요.
• 검색과 즐겨찾기로 원하는 일기를 바로 찾아요.
• 어떤 기분이 많았는지 주별·월별·연별로 돌아봐요.
• 실수로 삭제한 일기도 30일 동안 휴지통에서 복원할 수 있어요.

백업과 잠금
• 일기와 사진을 내 구글 드라이브에 백업해요. 드라이브 없이 파일 하나로 보관할 수도 있어요.
• 비밀번호나 생체인증으로 잠그면 나만 보는 비밀 일기가 돼요.

테마와 화면
• 기분 테마 9가지 중에서 마음에 드는 그림을 골라요. 4가지는 Plus 전용이에요.
• 테마 색은 7가지, 글꼴은 11종 중에서 골라요.
• 글자 크기와 다크 모드도 원하는 대로 바꿀 수 있어요.
• 목록은 피드, 카드, 사진 격자 세 가지로 볼 수 있어요.
• iPad에서는 목록과 일기가 나란히 보여요.

Plus(연·월 구독)
• 광고 없이 써요.
• 한 편에 사진을 30장까지 넣어요.
• 기분 테마를 4가지 더 고를 수 있어요.
• 테마 색을 원하는 색으로 직접 골라요.
• 체크리스트와 고급 통계를 써요.
• 목록에서도 글자 서식이 그대로 보여요.
• 광고만 없애고 싶다면 일회성 구매인 광고 제거도 있어요.

문의: sjunh812@naver.com

Plus 구독 안내
• 고른 기간(1년 또는 1개월)마다 자동으로 갱신돼요. 갱신 24시간 전까지 해지하지 않으면 다음 기간 요금이 결제돼요.
• 구독 관리와 해지는 설정 > Apple 계정 > 구독에서 할 수 있어요.

이용약관: https://sjunh812.pages.dev/1day1diary/terms/
개인정보처리방침: https://sjunh812.pages.dev/1day1diary/privacy/
```

### 영어

```text
A diary with just what you need, so it's easy to write even on busy days.
Build a habit of writing one entry a day.

Write
• Add photos, weather, and place to keep a photo diary. Up to 10 photos per entry.
• Pick from 15 moods to keep a simple mood journal.
• Mark what matters with text color and highlights.
• Your draft is saved automatically as you write.

Look back
• See past entries at a glance in a list or on a calendar.
• Find any entry quickly with search and favorites.
• See which moods came up most by week, month, and year.
• Deleted an entry by mistake? Restore it from Trash within 30 days.

Backup and lock
• Back up entries and photos to your own Google Drive, or keep them in a single file without Drive.
• Lock it with a passcode or biometrics and keep a private diary only you can read.

Themes and display
• Choose a look you like from 9 mood themes. 4 of them come with Plus.
• Pick from 7 theme colors and 11 fonts.
• Adjust text size and dark mode to suit you.
• View your list as a feed, cards, or a photo grid.
• On iPad, the list and entry appear side by side.

Plus (yearly or monthly subscription)
• Write without ads.
• Add up to 30 photos per entry.
• Choose from 4 more mood themes.
• Pick any theme color you like.
• Use checklists and advanced stats.
• See text formatting in the list too.
• Just want to remove ads? There's a one-time purchase too.

Contact: sjunh812@naver.com

About Plus
• Renews automatically every year or month, depending on your plan, unless canceled at least 24 hours before the renewal date.
• Manage or cancel in Settings > Apple Account > Subscriptions.

Terms of Use: https://sjunh812.pages.dev/en/1day1diary/terms/
Privacy Policy: https://sjunh812.pages.dev/en/1day1diary/privacy/
```

### 일본어

```text
忙しい日でも書きやすいように、必要なものだけを入れた日記帳です。
毎日1つずつ書く習慣をつくってみましょう。

日記を書く
• 写真、天気、場所を一緒に残して、写真日記にできます。写真は1件に10枚までです。
• その日の気分を15種類から選んで、気分日記として残せます。
• 文字色やマーカーで、大事なところを目立たせられます。
• 書いている間は自動で下書き保存されます。

過去の日記を見る
• 一覧とカレンダーで過去の日記をひと目で見られます。
• 検索とお気に入りで、読みたい日記をすぐに探せます。
• 週・月・年ごとに、どんな気分が多かったかをふりかえれます。
• 間違えて削除した日記も、30日間はゴミ箱から復元できます。

バックアップとロック
• 日記と写真を自分のGoogleドライブにバックアップできます。ドライブを使わずに1つのファイルで保管することもできます。
• パスコードと生体認証でロックして、自分だけの鍵付き日記にできます。

テーマと画面
• 9種類の気分テーマから好きな絵柄を選べます。そのうち4種類はPlus専用です。
• テーマカラーは7色、フォントは11種類から選べます。
• 文字サイズやダークモードも好みに合わせて変えられます。
• 一覧はフィード、カード、写真グリッドの3種類で表示できます。
• iPadでは一覧と日記が並んで表示されます。

Plus（年額・月額サブスクリプション）
• 広告なしで使えます。
• 1件に写真を30枚まで追加できます。
• 気分テーマをさらに4種類選べます。
• テーマカラーを好きな色に自由に選べます。
• チェックリストと詳しい統計を使えます。
• 一覧でも文字の書式がそのまま表示されます。
• 広告だけを消せる1回の購入もあります。

お問い合わせ: sjunh812@naver.com

Plusについて
• 更新日の24時間前までに解約しない限り、選んだ期間（1年または1か月）ごとに自動更新されます。
• 管理と解約は「設定」>「Apple アカウント」>「サブスクリプション」から行えます。

利用規約: https://sjunh812.pages.dev/en/1day1diary/terms/
プライバシーポリシー: https://sjunh812.pages.dev/en/1day1diary/privacy/
```

## App Store 키워드

100자 칸이다. 띄어쓰기 없이 쉼표로만 나눈다([Apple 검색 안내](https://developer.apple.com/app-store/search/)). 2.3.0에서 여덟 언어를 다시 넣었다.

- App Store는 이름·부제·키워드 낱말을 합쳐 검색하므로 이름·부제에 있는 낱말은 되풀이하지 않는다. "일기장"은 이름에서 잡힌다.
- 이름의 "1일기"와 "1Day1Diary"는 한 덩어리라 "일기"와 "diary"는 키워드에 둔다.
- 붙여 쓴 검색어(한줄일기, 비밀일기장 등)는 낱말을 합쳐 잡아준다는 보장이 없어 따로 넣는다.
- 캘린더·백업처럼 일기를 찾는 사람이 잘 치지 않는 말은 뺐다.
- 글자 수는 글자로 센다. 한국어 215바이트, 일본어 175바이트가 통과했다.

한국어:

```text
일기,다이어리,일기앱,한줄일기,감정일기,기분일기,사진일기,비밀일기,감사일기,하루일기,일기쓰기,감정기록,기분기록,잠금일기,비밀일기장,감정,기분,기록,사진,한줄,잠금,비밀,메모,감사
```

영어(미국):

```text
diary,mood,tracker,log,feelings,emotions,photo,private,secret,lock,gratitude,notes,memories,reflect
```

영어(영국). 한국·대만·홍콩·멕시코·브라질·독일·프랑스·호주에서 그 나라 언어와 함께 검색되는 유일한 영어 칸이라 핵심 낱말을 넣는다. 미국 영어와 영국 영어를 함께 검색하는 나라는 없어 겹쳐도 손해가 없다.

```text
diary,mood,tracker,log,feelings,emotions,photo,private,secret,lock,gratitude,notes,memories,writing
```

일본어:

```text
ダイアリー,日記アプリ,気分日記,感情日記,一行日記,写真日記,鍵付き日記,感謝日記,絵日記,気分,感情,記録,写真,一行,メモ,ロック,感謝,振り返り,日常,手帳,ライフログ,バックアップ
```

2.2.1 출시 뒤 한국 순위(iTunes 검색 API, 2026-11-28): 일기장 57, 한줄일기 52, 비밀일기 112, 감정일기 139, 사진일기 157, 일기·다이어리·기분일기·일기앱·감정기록은 200위 밖. 2.3.0 뒤 순위와 다음 판 안은 아래 "다음 판 검색어 안".

## 다음 판 검색어 안

다음 업데이트 때 바꿀 안이다(2026-12-03). 아직 스토어에 넣지 않았다. 넣기 전에 사용자가 이름 안을 고르고 문구를 확인한다. App Store 이름·부제·키워드는 새 버전을 제출할 때만 바뀐다. Play 제목·간단한 설명은 바로 바뀌므로 App Store와 같은 날 맞춘다.

### 무엇이 문제인가

App Store 순위(iTunes 검색 API, limit=200, 2026-12-03):

| 나라 | 검색어와 우리 순위 |
| --- | --- |
| 한국 | 1일 1일기 1, 비밀일기장 41, 일기쓰기 53, 일기장 68, 기분일기 68, 하루일기 82, 비밀일기 96, 한줄일기 145, 감정 일기(띄움) 162, 사진일기 184 |
| 한국 | 일기, 다이어리, 일기앱, 감정일기(붙임), 감사일기, 저널: 200위 밖 |
| 미국·영국 | diary, journal, diary with lock, mood tracker 등 12개: 200위 밖 |
| 일본 | 日記, 日記帳, 日記アプリ, 一行日記 등 11개: 200위 밖 |
| 대만·멕시코·브라질·독일·프랑스 | 그 나라 대표 검색어(日記, diario, diário, tagebuch, journal intime 등): 200위 밖 |

Play(웹 검색 결과 앞 30개, 2026-12-03): 여덟 언어 대표 검색어 모두 30위 안에 없다. "1일 1일기"만 1위다.

- API 순서는 받는 개수에 따라 달라서 실제 앱 화면과 같지 않다. 큰 흐름만 본다.
- 한국 "일기"는 키워드 칸에 이미 있는데도 200위 밖이다. 이름의 "1일기"는 한 덩어리라 "일기"로 잡히지 않는다.
- "일기" 상위 앱은 이름에 "일기"가 띄어 쓴 한 낱말로 있다. 평가가 적은 새 앱도 같다(토끼의 일기, 멜로그 - 대화로 완성하는 AI 일기).
- 다른 나라 상위 앱도 이름에 그 나라 대표 낱말을 한 낱말로 둔다: Diary With Password, Daily Journal: Diary with Lock, シンプル日記 - 写真を貼れる日記帳ダイアリー, Diario Personal con Contraseña, Meu Diário com Senha, Tagebuch und Stimmungstagebuch, Journal Intime - Carnet Secret.
- Play 상위 앱도 제목에 검색어를 한두 개 둔다: 꼬박일기 - 일기, 일기장, 기분일기장, 다이어리 / My Diary - Daily Diary Journal / Mi Diario - Diario Personal.
- 순위는 이름·키워드가 검색어와 맞는지와 다운로드·평가 같은 사용자 반응을 함께 본다([Apple 검색 안내](https://developer.apple.com/app-store/search/)). 우리 평가는 한국 7개다. 이름을 고쳐도 평가와 다운로드가 쌓여야 위로 오른다.

### "일기장"을 키워드 칸에 넣을까

넣지 않는다. 대신 이름에 그대로 둔다.

- Apple은 이름·부제·카테고리에 있는 낱말을 키워드에 되풀이하지 말라고 한다. 같은 낱말은 하나로 센다([Apple 검색 안내](https://developer.apple.com/app-store/search/) "Don't repeat any words … included in your app name, subtitle, or category").
- "일기장"은 지금도 이름에 한 낱말로 있어 검색에 잡힌다(68위). 키워드 칸에 또 넣어도 더해지는 것이 없고 4자만 쓴다.
- 빠진 것은 "일기장"이 아니라 "일기"다. 키워드 칸의 "일기"는 200위 밖이라 이름이나 부제에 띄어 쓴 "일기"를 둬야 한다.

### 고칠 원칙

- 그 나라 대표 검색어는 이름에, 그다음 검색어는 부제에 띄어 쓴 한 낱말로 둔다. 키워드 칸은 그 밖의 낱말과 붙여 쓴 검색어에 쓴다.
- 이름·부제에 있는 낱말은 키워드에서 뺀다. 붙여 쓴 검색어(감정일기, 비밀일기장, Fototagebuch)는 따로 잡힌다는 보장이 없어 남긴다. 한국 "감정 일기"(띄움)는 162위, "감정일기"(붙임)는 200위 밖이라 두 꼴이 다르게 잡힌다.
- 없는 기능은 쓰지 않는다. 그림을 그리는 기능이 없어 일본어 「絵日記」를 뺀다. 일기를 찾는 사람이 거의 치지 않는 「バックアップ」도 뺀다.
- Apple이 넣지 말라는 낱말은 뺀다: 다른 앱 이름, 복수형, "app"처럼 너무 넓은 말. 일기앱·日記アプリ는 사람들이 실제로 치는 붙임 검색어라 남긴다.
- 브랜드 "1일 1일기"·"1Day1Diary"·「1日1日記」는 그대로 둔다. App Store 이름은 다른 앱과도, 우리 현지화끼리도 달라야 한다(영국 영어는 쌍점 꼴). 제출 때 "이미 사용 중"이 나오면 쌍점과 줄표를 바꿔 본다.

### 쓰지 않는 현지화 칸

새로 열지 않는다.

- Apple 현지화 표에서 한국 스토어의 추가 언어는 영국 영어 하나다. 이미 핵심 영어 낱말을 넣어 쓰고 있다. 대만·멕시코·브라질·독일·프랑스도 추가 언어가 영국 영어뿐이다([App Store 현지화 표](https://developer.apple.com/help/app-store-connect/reference/app-store-localizations)).
- 미국 스토어 추가 언어 가운데 아랍어·중국어 간체·러시아어·베트남어는 우리가 쓰지 않는다. 열면 그 언어 사용자에게 그 칸의 이름과 설명이 보이므로 키워드만 채우는 칸으로 쓸 수 없다.
- 추가 언어의 키워드가 그 스토어 검색에 쓰인다는 말은 Apple 공식 문서에 없다. 표는 보여줄 수 있는 언어만 말한다. 그래서 영국 영어 칸에 다른 나라 말(diario, tagebuch)을 섞는 안은 근거가 없어서 하지 않는다.

### App Store 한국어 이름 안

셋 가운데 사용자가 고른다. 브랜드 "1일 1일기"는 모두 그대로다. Play 제목도 고른 이름과 같게 둔다.

| 안 | 이름 | 부제 | 이름·부제에서 잡히는 낱말 | 좋은 점 | 아쉬운 점 |
| --- | --- | --- | --- | --- | --- |
| 지금 | 1일 1일기 - 바쁜 현대인을 위한 간편한 일기장 (27자) | 하루 한 줄, 매일 쓰는 습관 (15자) | 일기장 | | 일기, 다이어리가 없음 |
| A | 그대로 | 하루 한 줄 일기, 매일 쓰는 습관 (19자) | 일기장, 일기 | 이름이 1.7.4부터 같아 바꾸는 것이 적다 | 다이어리가 키워드 칸에만 있음 |
| B(추천) | 1일 1일기 - 하루 한 줄 일기장, 다이어리 (25자) | 감정 일기, 사진 일기, 비밀 일기 (19자) | 일기장, 다이어리, 일기, 감정, 사진, 비밀 | 대표 검색어 셋과 기능 셋이 모두 이름·부제에 있다 | "바쁜 현대인을 위한"이 빠진다 |
| C | 1일 1일기 - 일기장 & 다이어리 (19자) | 하루 한 줄, 감정 일기, 사진 일기 (20자) | 일기장, 다이어리, 일기, 감정, 사진 | 이름이 가장 짧아 목록에서 잘리지 않는다 | 비밀 일기가 키워드 칸에만 있음 |

B를 추천한다. 한국에서 많이 찾는 일기·일기장·다이어리와 우리 앱의 세 기능(감정, 사진, 잠금)이 가장 센 두 칸에 모두 들어간다. 경쟁 앱(꼬박일기 - 일기, 일기장, 기분일기장, 다이어리 / 일기: 감정일기・사진일기・비밀일기)과 같은 꼴이다.

한국어 키워드(안마다 이름·부제 낱말을 뺐다):

A (90자):

```text
다이어리,일기앱,한줄일기,감정일기,기분일기,사진일기,비밀일기,하루일기,감사일기,일기쓰기,비밀일기장,감정,기분,사진,비밀,잠금,기록,메모,감사,저널,무드트래커,일상
```

B (90자):

```text
일기앱,한줄일기,감정일기,기분일기,사진일기,비밀일기,하루일기,감사일기,일기쓰기,비밀일기장,감정기록,기분,기록,잠금,메모,감사,무드트래커,저널,습관,일상,매일,간편
```

C (85자):

```text
일기앱,한줄일기,감정일기,기분일기,사진일기,비밀일기,하루일기,감사일기,일기쓰기,비밀일기장,비밀,잠금,기분,기록,메모,감사,무드트래커,저널,습관,일상,매일
```

지금 키워드에서 바뀌는 것: 이름·부제로 옮긴 낱말(일기, 다이어리 등)을 빼고, 일기쓰기(53위)·비밀일기장(41위)처럼 이미 잡히는 붙임 검색어는 남겼다. 무드트래커·저널·습관·일상을 더했다.

### App Store 다른 언어

| 현지화 | 칸 | 지금 | 바꿀 값 | 까닭 |
| --- | --- | --- | --- | --- |
| 영어(미국) | 이름 | 1Day1Diary - Simple Journal | 1Day1Diary - Diary with Lock (28자) | diary가 이름에 한 낱말로 없다. 미국 diary 상위가 Diary With Password, Daily Journal: Diary with Lock 꼴 |
| 영어(미국) | 부제 | Build a daily journaling habit | Daily journal & mood tracker (28자) | journal, daily, mood, tracker를 부제로 |
| 영어(미국) | 키워드 | diary,mood,tracker,log,… (14개) | 아래 | 이름·부제 낱말을 빼고 password, writing, simple을 더함 |
| 영어(영국) | 이름 | 1Day1Diary: Simple Journal | 1Day1Diary: Diary with Lock (27자) | 미국 영어와 같은 이름은 거절돼 쌍점 꼴 |
| 영어(영국) | 부제 | Build a daily journaling habit | Daily journal & mood tracker | 미국 영어와 같음 |
| 일본어 | 이름 | 1日1日記 - 忙しい人のためのかんたん日記帳 | 1日1日記 - かんたん日記・日記帳 (18자) | 日記를 한 낱말로 둔다. 상위가 シンプル日記, 日記帳 꼴 |
| 일본어 | 부제 | 1日1行、毎日つづく日記習慣 | 1行から続く写真日記・鍵付き日記 (16자) | 写真日記·鍵付き日記를 부제로 |
| 중국어(번체) | 이름 | 1日1日記 - 簡單日記本 | 1日1日記 - 心情日記・日記本 (16자) | 대만 日記 상위가 我的日記-心情日記，日記本 꼴 |
| 중국어(번체) | 부제 | 每天一句，養成寫日記的習慣 | 每天一句，有密碼的私密照片日記 (15자) | 私密·密碼·照片을 부제로 |
| 스페인어(멕시코) | 이름 | 1Day1Diary - Diario simple | 1Day1Diary: Diario personal (27자) | 상위가 Mi Diario : Diario Personal, Diario Personal con Contraseña |
| 스페인어(멕시코) | 부제 | Crea el hábito de escribir | Diario íntimo con contraseña (28자) | íntimo·contraseña를 부제로 |
| 포르투갈어(브라질) | 이름 | 1Day1Diary - Diário simples | 1Day1Diary: Diário pessoal (26자) | 상위가 Meu Diário com Senha, Diarium: Diário pessoal |
| 포르투갈어(브라질) | 부제 | Crie o hábito de escrever | Diário secreto com senha (24자) | secreto·senha를 부제로 |
| 독일어 | 이름 | 1Day1Diary: Einfaches Tagebuch | 그대로 (30자) | 이미 Tagebuch가 한 낱말로 있다 |
| 독일어 | 부제 | Jeden Tag eine Zeile schreiben | Geheimes Tagebuch mit Passwort (30자) | 상위가 Tagebuch mit Passwort, Geheimes Tagebuch 꼴 |
| 프랑스어 | 이름 | 1Day1Diary - Journal simple | 1Day1Diary: Journal intime (26자) | 프랑스 대표 검색어가 journal intime. 상위가 Journal Intime - Carnet Secret |
| 프랑스어 | 부제 | Prenez l’habitude d’écrire | Carnet secret avec code (23자) | carnet·secret·code를 부제로 |

키워드:

영어(미국)·영어(영국) (99자):

```text
private,secret,photo,gratitude,feelings,emotions,notes,memories,password,log,reflect,writing,simple
```

일본어 (85자):

```text
ダイアリー,日記アプリ,一行日記,気分日記,感情日記,感謝日記,気分,感情,記録,写真,メモ,ロック,感謝,振り返り,日常,手帳,ライフログ,ジャーナル,習慣,パスワード
```

중국어(번체) (65자):

```text
寫日記,情緒日記,感恩日記,一行日記,每日日記,日誌,手帳,記事本,心情,情緒,紀錄,照片,上鎖,感恩,回顧,生活紀錄,習慣,每天
```

스페인어(멕시코) (94자):

```text
journal,ánimo,emociones,notas,fotos,privado,secreto,gratitud,recuerdos,candado,escribir,hábito
```

포르투갈어(브라질) (98자):

```text
journal,humor,emoções,notas,fotos,privado,gratidão,memórias,rotina,cadeado,simples,escrever,hábito
```

독일어 (98자):

```text
journal,stimmung,stimmungstagebuch,gefühle,notizen,fotos,fototagebuch,privat,dankbarkeit,schreiben
```

프랑스어 (91자):

```text
humeur,émotions,notes,photos,privé,verrou,gratitude,personnel,souvenirs,mot de passe,écrire
```

- 영국 영어 칸은 한국·대만·멕시코·브라질·독일·프랑스에서도 보이는 유일한 영어 칸이라 미국 영어와 같은 핵심 낱말을 둔다. 두 칸을 함께 보는 나라는 없다.
- 중국어는 「心情日記」를 이름에 두면서 心情·照片을 키워드에도 남겼다. 중국어를 어디서 끊어 읽는지 Apple이 밝히지 않아서다. 자리는 넉넉하다.
- 다섯 언어(중국어 번체·스페인어·포르투갈어·독일어·프랑스어)는 원어민 검수 전이다.

### Play

Play에는 키워드 칸이 없다. 제목, 간단한 설명, 자세한 설명이 검색에 쓰이고, 검색어별로 맞춤 등록정보를 보여줄 수 있다. 키워드를 나열하거나 같은 낱말을 되풀이하면 메타데이터 정책 위반이다([Play 메타데이터 정책](https://support.google.com/googleplay/android-developer/answer/9898842), [등록정보 권장사항](https://support.google.com/googleplay/android-developer/answer/13393723) "not a list of keywords"). 그래서 제목에는 검색어를 한두 개만, 설명에는 문장 안에 한 번씩만 둔다.

| 언어 | 칸 | 지금 | 바꿀 값 | 까닭 |
| --- | --- | --- | --- | --- |
| 한국어 | 제목 | 1일 1일기 - 바쁜 현대인을 위한 간편한 일기장 | App Store에서 고른 이름(B면 1일 1일기 - 하루 한 줄 일기장, 다이어리) | 상위 앱 제목에 일기·일기장·다이어리가 있다 |
| 한국어 | 간단한 설명 | 한 줄이면 오늘 일기 끝. 짧게 써도 매일 쌓이면 나만의 기록이 돼요. | 한 줄이면 오늘 일기 끝. 감정 일기, 사진 일기, 비밀 일기를 간편하게 써요. (44자) | 많이 찾는 세 검색어를 문장 안에 |
| 영어 | 제목 | 1 Day 1 Diary - Simple Journal | 1 Day 1 Diary: Private Journal (30자) | 상위가 Diary with Lock, Journal with Lock 꼴. 브랜드에 diary가 있어 journal을 둔다 |
| 영어 | 간단한 설명 | Today's diary entry in one line. … | Write today's diary in one line. A simple journal with moods, photos and a lock. (80자) | diary·journal·mood·photo·lock |
| 일본어 | 제목 | 1日1日記 - 忙しい人のためのかんたん日記帳 | 그대로 | 이미 日記帳이 있고 30자 안에 다른 낱말을 넣으면 나열이 된다 |
| 일본어 | 간단한 설명 | 1行で今日の日記は完了。短くても、… | 1行で今日の日記は完了。気分や写真も残せる、鍵付きのかんたん日記帳です。 (36자) | 写真·鍵付き·日記帳 |
| 중국어(번체) | 제목 | 1日1日記 - 給忙碌的人的簡單日記本 | 1日1日記 - 心情日記・私密日記本 (18자) | 心情日記·私密日記 |
| 중국어(번체) | 간단한 설명 | 一行就寫完今天的日記。… | 一行就寫完今天的日記。可記錄心情、照片，還能上鎖的私密日記本。 (31자) | 心情·照片·上鎖 |
| 스페인어 | 제목 | 1 Day 1 Diary - Diario simple | 1 Day 1 Diary: Diario personal (30자) | 상위가 Mi Diario - Diario Personal |
| 스페인어 | 간단한 설명 | Tu entrada de hoy en una línea. … | Tu diario de hoy en una línea. Un diario personal con fotos, ánimo y contraseña. (80자) | |
| 포르투갈어 | 제목 | 1 Day 1 Diary - Diário simples | 1 Day 1 Diary: Diário pessoal (29자) | 상위가 Diarium: Diário pessoal, Meu Diário |
| 포르투갈어 | 간단한 설명 | A entrada de hoje em uma linha. … | Seu diário de hoje em uma linha. Um diário pessoal com fotos, humor e senha. (76자) | |
| 독일어 | 제목 | 1 Day 1 Diary - Tagebuch | 그대로 | Tagebuch가 있다. Geheimes Tagebuch는 30자를 넘는다 |
| 독일어 | 간단한 설명 | Dein Eintrag für heute in einer Zeile. … | Dein Tagebuch für heute in einer Zeile. Mit Stimmung, Fotos und Passwortschutz. (79자) | |
| 프랑스어 | 제목 | 1 Day 1 Diary - Journal intime | 그대로 | 대표 검색어 journal intime이 이미 있다 |
| 프랑스어 | 간단한 설명 | L’entrée du jour en une ligne. … | Le journal du jour en une ligne. Un journal intime avec photos, humeur et code. (79자) | |

자세한 설명은 이미 사진 일기, 감정 일기, 비밀 일기, 일기장 같은 낱말이 문장 안에 있다. 첫 줄만 이렇게 바꾼다. 다른 줄은 그대로다.

| 언어 | 지금 첫 줄 | 바꿀 첫 줄 |
| --- | --- | --- |
| 한국어 | 그대로 | (일기장이 이미 있음) |
| 영어 | A diary with just what you need, so it's easy to write even on busy days. | A simple diary and journal with just what you need, so it's easy to write even on busy days. |
| 중국어(번체) | 一本只放必要功能的日記，忙碌的日子也能輕鬆寫。 | 一本只放必要功能的日記本，忙碌的日子也能輕鬆寫。 |
| 스페인어 | Un diario con solo lo que necesitas, … | Un diario personal con solo lo que necesitas, … |
| 포르투갈어 | Um diário só com o que você precisa, … | Um diário pessoal só com o que você precisa, … |
| 프랑스어 | Un journal avec l’essentiel, … | Un journal intime avec l’essentiel, … |

일본어·독일어 첫 줄은 이미 日記帳·Tagebuch가 있어 그대로 둔다.

맞춤 등록정보 검색 키워드는 일본어가 10개로 가장 적다. 다음 검색어를 더한다: シンプル 日記, 日記 パスワード, 毎日 日記, ジャーナル, 気分 記録, ライフログ. 다른 언어는 그대로 둔다.

### 넣은 뒤 잴 것

- 바꾼 판이 열리고 한두 주 뒤 같은 검색어로 다시 잰다. App Store Connect 분석의 "App Store 검색" 노출·다운로드도 같이 본다.
- Play는 Play Console 획득 보고서의 검색어별 방문자로 본다.

## 맞춤 페이지

### App Store 맞춤형 제품 페이지

검색어에 맞는 화면을 먼저 보여주는 페이지다. 그 키워드로 검색한 사람에게 기본 페이지 대신 뜨므로, 페이지끼리 같은 장이 겹쳐도 된다.

- Apple 규칙([Apple](https://developer.apple.com/app-store/custom-product-pages/)): 앱마다 70개까지 만든다. 바꿀 수 있는 것은 스크린샷, 앱 미리보기, 홍보 문구이고 설명은 기본 페이지를 쓴다. 키워드는 승인된 최신 버전의 키워드 칸에서 고르고, 같은 키워드 조합은 한 페이지에만 이을 수 있다. 앱 업데이트와 따로 심사받는다.
- 세 페이지를 여덟 언어(한국어·영어 미국·일본어·중국어 번체·스페인어 멕시코·포르투갈어 브라질·독일어·프랑스어), iPhone·iPad로 채웠다. 영국 영어는 기본 페이지를 쓴다.
- 2026-11-29 세 페이지에 여덟 언어 키워드를 잇고 심사에 냈다. 아래 표는 한국어이고, 다른 언어는 같은 뜻의 낱말이다(감정 일기 mood·tracker·feelings·emotions 등, 사진 일기 photo, 비밀 일기 private·secret·lock 등).
- 첫 장은 어느 페이지든 기본 페이지 1장("한 줄이면 오늘 일기 끝" 목록)으로 둔다.
- iPad는 기분 고르기 장을 뺀다. iPad 쓰기 화면은 기분이 옆 칸에 작게 놓여 빈 화면처럼 보인다.
- 그림은 `docs/store/screens/ios/<언어>/{mood,photo,secret}`, 문구 표는 `scripts/store/copy/<언어>-{mood,photo,secret}[-tab].txt`다.

| 페이지 | 이을 키워드(한국어) | iPhone 장 | iPad 장 |
| --- | --- | --- | --- |
| 감정 일기(예전 "기분 일기") | 감정일기, 기분일기, 감정기록, 기분기록, 감정, 기분 | 7 | 6 |
| 사진 일기 | 사진일기, 사진 | 4 | 4 |
| 비밀 일기 | 비밀일기, 잠금일기, 비밀일기장, 잠금, 비밀 | 3 | 3 |

감정 일기 장:
1. 한 줄 목록
2. 기분 고르기: "그날의 기분도 함께 남겨요". 기분은 고르지 않아도 써지므로 고르는 것이 조건처럼 읽히는 말은 쓰지 않는다.
3. 달력
4. 돌아보기
5. 기분 테마 목록: "기분 테마를 취향대로 바꿔요"
6. Plus 테마 달력 세 장(비눗방울·채소·과일·클레이 얼굴): "Plus 테마로 더 다채롭게". 설명 줄에 말랑 낙서 친구까지 네 가지를 적는다.
7. 클레이 꾸미기: "나를 닮은 얼굴로 꾸며보세요"

사진 일기는 한 줄 목록 → 사진 상세 → 사진 격자 → 백업이다. 비밀 일기는 한 줄 목록 → 잠금 화면("비밀번호 잠금으로 나만 안전하게 봐요") → 백업("회원가입 없이 내 드라이브에 백업해요")이다.

홍보 문구. 한국어 말고는 원어민 검수 전이다. 다섯 언어는 중국어 번체·스페인어·포르투갈어·독일어·프랑스어 차례다.

#### 감정 일기

```text
그날의 기분도 함께 남겨요. 기분은 15가지 중에서 골라요.
한 달 치 기분을 달력으로 보고, 어떤 기분이 많았는지 돌아봐요.
기분 테마 9가지로 취향대로 바꿔요.
```

```text
Save how you felt that day, from 15 moods.
See your month on a calendar and look back on which moods came up most.
Make it your own with 9 mood themes.
```

```text
その日の気分も一緒に残せます。気分は15種類から選べます。
1か月分の気分をカレンダーで見て、どんな気分が多かったかふり返れます。
9つの気分テーマで好みに変えられます。
```

```text
也能留下當天的心情，從15種心情中挑選。
用月曆看一整個月的心情，回顧哪種心情最多。
用9種心情主題換成喜歡的樣子。
```

```text
Guarda también cómo te sentiste, entre 15 estados de ánimo.
Mira tu mes en el calendario y repasa qué ánimos se repitieron más.
Personalízalo con 9 temas de ánimo.
```

```text
Guarde também como você se sentiu, entre 15 humores.
Veja seu mês no calendário e reveja quais humores apareceram mais.
Deixe do seu jeito com 9 temas de humor.
```

```text
Halte auch deine Stimmung fest, aus 15 Stimmungen.
Sieh deinen Monat im Kalender und blick zurück, welche Stimmung am häufigsten war.
Mach es mit 9 Stimmungsthemen zu deinem.
```

```text
Notez aussi votre humeur, parmi 15 humeurs.
Voyez votre mois sur le calendrier et revoyez les humeurs qui reviennent le plus.
Personnalisez-le avec 9 thèmes d’humeur.
```

#### 사진 일기

```text
한 편에 사진을 여러 장 담아요.
사진으로 지난 일기를 봐요.
일기와 사진은 내 기기와 내 구글 드라이브에만 남아요.
```

```text
一篇日記可以放好幾張照片。
用照片回顧過去的日記。
日記和照片只會留在自己的裝置和自己的Google雲端硬碟。
```

```text
Agrega varias fotos a una entrada.
Repasa tus entradas por foto.
Tus entradas y fotos quedan en tu dispositivo y en tu propio Google Drive.
```

```text
Coloque várias fotos em um registro.
Reveja seus registros pelas fotos.
Seus registros e fotos ficam no seu aparelho e no seu próprio Google Drive.
```

```text
Füge mehrere Fotos zu einem Eintrag hinzu.
Blick über Fotos auf frühere Einträge zurück.
Einträge und Fotos bleiben auf deinem Gerät und in deinem eigenen Google Drive.
```

```text
Ajoutez plusieurs photos à une entrée.
Revoyez vos entrées en photos.
Vos entrées et photos restent sur votre appareil et dans votre propre Google Drive.
```

#### 비밀 일기

```text
비밀번호 잠금으로 나만 안전하게 봐요.
회원가입이 없어요.
일기와 사진은 내 기기와 내 구글 드라이브에만 남아요.
```

```text
Lock your diary with a passcode and keep it safe.
No sign-up.
Your entries and photos stay on your device and your own Google Drive.
```

```text
パスコードでロックして、安心して使えます。
会員登録は不要です。
日記と写真は、自分の端末と自分のGoogleドライブだけに残ります。
```

```text
用密碼鎖定，安心使用。
不需要註冊。
日記和照片只會留在自己的裝置和自己的Google雲端硬碟。
```

```text
Protege tu diario con contraseña.
Sin registro.
Tus entradas y fotos quedan en tu dispositivo y en tu propio Google Drive.
```

```text
Proteja seu diário com senha.
Sem cadastro.
Seus registros e fotos ficam no seu aparelho e no seu próprio Google Drive.
```

```text
Sperre dein Tagebuch sicher mit einem Code.
Ohne Konto.
Einträge und Fotos bleiben auf deinem Gerät und in deinem eigenen Google Drive.
```

```text
Protégez votre journal par un code.
Sans inscription.
Vos entrées et photos restent sur votre appareil et dans votre propre Google Drive.
```

### Play 맞춤 스토어 등록정보

검색어로 고른 사람에게 보이는 등록정보다. 모두 기본 등록정보 그룹 안에 있고, 문구와 그림은 그룹 애셋을 물려받는다. 출시 100%, 종료일 없음이다. 2.3.0 검토와 함께 냈다(2026-11-28).

- 언어마다 하나씩 둔다. 한 등록정보에 다른 언어 검색어를 넣으면 그 언어 사용자에게 그 등록정보의 기본 언어 글이 보인다.
- 새로 만들 때: 참조 이름 `1Day1Diary <언어 코드>`, 출시 100%, 기간 종료일 없음, 잠재고객 검색 키워드(일괄 추가), 문구·그림은 그룹 애셋 상속. 기본 등록정보에 그 언어가 게시된 뒤라야 그룹에서 그 언어를 물려받는다.
- 기본 등록정보의 문구나 그림을 바꾸면 맞춤 등록정보도 함께 바뀐다.

| 참조 이름 | 검색 키워드 |
| --- | --- |
| 1일 1일기 | 한국어 38개. 일기, 일기장, 다이어리, 일기 앱, 감정 일기, 기분 일기, 하루 일기, 사진 일기, 비밀 일기, 한줄 일기, 잠금 일기, 무드 트래커, 비밀 일기장, 감정 일기장 등(전체는 Play Console) |
| 1Day1Diary en | 14개 |
| 1Day1Diary ja | 10개 |
| 1Day1Diary zh-TW | 17개 |
| 1Day1Diary es-419 | 16개 |
| 1Day1Diary pt-BR | 15개 |
| 1Day1Diary de-DE | 15개 |
| 1Day1Diary fr-FR | 15개 |

"1일 1일기"는 이름을 바꿀 수 없어 참조 이름 꼴이 다르다.

- en: diary, journal, diary app, journal app, daily journal, simple diary, private diary, secret diary, diary with lock, mood journal, mood tracker, mood diary, photo diary, gratitude journal
- ja: 日記, 日記帳, 日記アプリ, ダイアリー, 一行日記, 感謝日記, 気分 日記, 感情 日記, 写真 日記, 鍵付き 日記
- zh-TW: 日記, 日記本, 日記app, 寫日記, 心情日記, 情緒日記, 日誌, 手帳, 每日日記, 私密日記, 照片日記, 心情紀錄, 感恩日記, 記事本, 一行日記, 日記軟體, 生活紀錄
- es-419: diario, diario personal, diario íntimo, mi diario, diario secreto, diario con fotos, diario de emociones, diario de ánimo, diario de gratitud, diario con contraseña, app de diario, journal, notas personales, escribir diario, bitácora personal, diario simple
- pt-BR: diário, diário pessoal, meu diário, diário secreto, diário com fotos, diário de emoções, diário de humor, diário de gratidão, diário com senha, app de diário, journal, anotações pessoais, escrever diário, diário simples, agenda pessoal
- de-DE: Tagebuch, Tagebuch App, persönliches Tagebuch, geheimes Tagebuch, Tagebuch mit Passwort, Fototagebuch, Stimmungstagebuch, Gefühlstagebuch, Dankbarkeitstagebuch, Journal, Journal App, Notizen, Tagebuch schreiben, einfaches Tagebuch, Stimmung Tracker
- fr-FR: journal intime, journal, journal personnel, mon journal, journal secret, journal avec photos, journal d'humeur, journal des émotions, journal de gratitude, journal avec mot de passe, carnet, carnet intime, notes personnelles, écrire un journal, journal simple

日記·一行日記는 ja와 zh-TW 두 곳에 있다. 콘솔이 막지 않았고, 어느 쪽에 걸려도 사용자는 자기 언어 글과 그림을 본다.

## App Store 앱 내 이벤트

아직 올린 것이 없다. 정말 기간이 정해진 일만 올린다. 늘 있는 기능을 이벤트로 포장하면 반려된다([Apple 배지](https://developer.apple.com/help/app-store-connect/reference/in-app-events/in-app-event-badges), [Phiture](https://phiture.com/mobilegrowthstack/in-app-events-how-to-get-approved/)). 기간은 31일까지, 공개는 시작 14일 전부터다. 카드 그림은 16:9(1920×1080 이상), 상세 그림은 9:16(1080×1920 이상)이다.

- 후보: 12월 "올해 기분 돌아보기"(돌아보기 년 탭). 이벤트에서 그 화면으로 바로 여는 딥 링크가 없어 `/diary-flow`로 먼저 만든다.
- 리텐션 메시지(구독 해지 화면 안내)는 구독자가 생긴 뒤에 본다. 할인 없이 파는 지금 판매안과 겹친다.

## 인앱 상품 이름

앱 안 문구와 같은 말을 쓴다. Play:

| 상품 | 한국어 | 영어 | 일본어 |
| --- | --- | --- | --- |
| `ad_free` 이름 | 광고 제거 | Remove ads | 広告削除 |
| `ad_free` 설명 | 구독이 아니에요. 한 번만 결제하면 앞으로 계속 광고 없이 쓸 수 있어요. | It's not a subscription. Pay once and stay ad-free from now on. | サブスクリプションではありません。1回のお支払いで、ずっと広告なしで使えます。 |
| `plus_yearly` 이름 | 1일 1일기 Plus | 1 Day 1 Diary Plus | 1日1日記 Plus |
| `plus_yearly` 혜택 | 광고 없이 쓰기 · 한 편에 사진 30장 · 체크리스트 · 고급 통계 | Write without ads · 30 photos per entry · Checklists · Advanced stats | 広告なしで書く · 1件に写真30枚 · チェックリスト · 詳しい統計 |
| `plus_monthly` 이름·혜택 | `plus_yearly`와 같음(같은 Plus 권한) | 같음 | 같음 |

App Store는 상품 설명 칸이 짧아(비소모품 45자, 구독 55자 안팎) 줄여 넣었다. 이름은 위와 같다. 구독 그룹 표시 이름은 세 언어 모두 "Plus"이고, 앱 이름은 한국어 1일 1일기, 영어 1 Day 1 Diary, 일본어 1日1日記로 직접 적었다.

| 상품 | 한국어 | 영어 | 일본어 |
| --- | --- | --- | --- |
| `ad_free` 설명 | 구독이 아니에요. 한 번 결제로 계속 광고 없이 써요. | Not a subscription. Pay once, no more ads. | サブスクリプションではありません。1回のお支払いで、ずっと広告なしで使えます。 |
| `plus_yearly` 설명 | 광고 없이 쓰기 · 한 편에 사진 30장 · 체크리스트 · 고급 통계 | No ads · 30 photos/entry · Checklists · Advanced stats | 広告なしで書く · 1件に写真30枚 · チェックリスト · 詳しい統計 |
| `plus_monthly` 설명 | `plus_yearly`와 같음 | 같음 | 같음 |

### 다른 언어 상품 이름(2026-12-01)

Play는 세 상품에 아래 다섯 언어를 넣었다(1개월·1년 같은 내용). App Store는 같은 문구를 줄인 꼴로 넣는다.

| 언어 | Plus 이름 | Plus 혜택 | 광고 제거 이름 | 광고 제거 설명 |
| --- | --- | --- | --- | --- |
| zh-TW | 1日1日記 Plus | 無廣告書寫 · 每篇最多30張照片 · 檢查清單 · 進階統計 | 移除廣告 | 這不是訂閱。只要付款一次，之後都沒有廣告。 |
| es-419 | 1 Day 1 Diary Plus | Escribe sin anuncios · Hasta 30 fotos por entrada · Listas de tareas · Estadísticas avanzadas | Quitar anuncios | No es una suscripción. Paga una vez y sin anuncios para siempre. |
| pt-BR | 1 Day 1 Diary Plus | Escreva sem anúncios · Até 30 fotos por entrada · Checklists · Estatísticas avançadas | Remover anúncios | Não é uma assinatura. Pague uma vez e fique sem anúncios para sempre. |
| de-DE | 1 Day 1 Diary Plus | Ohne Werbung schreiben · Bis zu 30 Fotos pro Eintrag · Checklisten · Erweiterte Statistiken | Werbung entfernen | Kein Abo. Einmal zahlen und dauerhaft ohne Werbung. |
| fr-FR | 1 Day 1 Diary Plus | Écrire sans pub · Jusqu’à 30 photos par entrée · Listes de contrôle · Statistiques avancées | Supprimer les pubs | Ce n’est pas un abonnement. Payez une fois, sans pub pour toujours. |

App Store 줄인 설명(구독 55자, 비소모품 45자 안): Plus는 zh 無廣告書寫 · 每篇30張照片 · 檢查清單 · 進階統計, es Sin anuncios · 30 fotos · Listas · Estadísticas, pt Sem anúncios · 30 fotos · Checklists · Estatísticas, de Ohne Werbung · 30 Fotos · Checklisten · Statistiken, fr Sans pub · 30 photos · Listes · Statistiques. 광고 제거는 zh 不是訂閱。付款一次，從此沒有廣告。, es No es suscripción. Un pago, sin anuncios., pt Não é assinatura. Um pagamento, sem anúncios., de Kein Abo. Einmal zahlen, keine Werbung., fr Pas un abonnement. Un paiement, sans pub.

## 새로운 기능

두 스토어가 같은 노트를 쓰고, 두 스토어의 버전과 빌드 번호를 맞춘다(`docs/DECISIONS.md` 2026-11-21).

- 버전 줄 아래 세 줄 안으로 쓴다. 해요체로 쓰고 줄 끝에 마침표를 찍는다.
- 사용자가 느끼는 변화 가운데 중요한 것만 체감 위주로 쓴다("스크롤 성능을 개선했어요"). 길면 헷갈린다.
- 버전 표기와 한 줄에 한 가지는 카카오톡 Play "새로운 기능"을, 버전을 먼저 쓰는 것은 Day One을 따랐다.
- 리뷰 창은 적지 않는다. 스토어가 띄울지 정하므로 약속이 될 수 있다.
- Play 출시 노트 칸에는 언어 태그째 붙여 넣는다. `<b>`는 글자로 보일 수 있어 쓰지 않는다.

### 2.4.0 (53)

사용자 확정(2026-12-02). 업데이트 안내 세 줄 앞에 버전 줄을 붙이고, 교보손글씨 줄은 "글꼴이 돌아왔어요"로 바꿨다.

```text
<ko-KR>
[버전 2.4.0]
• 날씨와 장소를 자동으로 넣을 수 있어요.
• Plus를 한 달씩 구독할 수 있어요.
• 교보손글씨 2019 글꼴이 돌아왔어요.
</ko-KR>
<en-US>
[Version 2.4.0]
• You can now add weather and location automatically.
• Plus is now available as a monthly plan.
• The Kyobo Handwriting 2019 font is back.
</en-US>
<ja-JP>
[バージョン 2.4.0]
• 天気と場所を自動で入れられます。
• Plusを月額でも利用できます。
• Kyobo Handwriting 2019 フォントが戻ってきました。
</ja-JP>
<zh-TW>
[版本 2.4.0]
• 現在可以自動加入天氣和地點。
• Plus 現在也有月訂方案。
• Kyobo Handwriting 2019 字型回來了。
</zh-TW>
<es-419>
[Versión 2.4.0]
• Ahora puedes añadir el tiempo y el lugar automáticamente.
• Plus ya está disponible con plan mensual.
• Vuelve la fuente Kyobo Handwriting 2019.
</es-419>
<pt-BR>
[Versão 2.4.0]
• Agora você pode adicionar o clima e o local automaticamente.
• O Plus agora tem plano mensal.
• A fonte Kyobo Handwriting 2019 está de volta.
</pt-BR>
<de-DE>
[Version 2.4.0]
• Wetter und Ort lassen sich jetzt automatisch eintragen.
• Plus gibt es jetzt auch im Monatsabo.
• Die Schrift Kyobo Handwriting 2019 ist zurück.
</de-DE>
<fr-FR>
[Version 2.4.0]
• Vous pouvez maintenant ajouter la météo et le lieu automatiquement.
• Plus est désormais disponible en abonnement mensuel.
• La police Kyobo Handwriting 2019 est de retour.
</fr-FR>
```

### 2.3.0 (52)

Play 프로덕션(8개 언어)과 App Store 9개 현지화(영국 영어는 미국 영어와 같은 글)에 넣었다. 기분 테마는 무료 테마(도형·과슈 붓·테두리·도트)가 있어 Plus를 따로 적지 않는다. 다섯 언어는 원어민 검수 전이고, 낱말은 앱 화면 문구(`write_mood`, `settings_mood_theme`)에 맞췄다.

```text
<ko-KR>
[버전 2.3.0]
• 고를 수 있는 기분이 15가지로 늘어났어요.
• 기분 테마로 기분 얼굴을 바꿀 수 있어요.
• 앱 안정성을 개선했어요.
</ko-KR>
<en-US>
[Version 2.3.0]
• You can now choose from 15 moods.
• Change your mood faces with mood themes.
• Improved app stability.
</en-US>
<ja-JP>
[バージョン 2.3.0]
• 選べる気分が15種類に増えました。
• 気分テーマで気分の顔を変えられます。
• アプリの安定性を改善しました。
</ja-JP>
<zh-TW>
[版本 2.3.0]
• 可選的心情增加到 15 種。
• 可用心情主題更換心情表情。
• 改善了 App 的穩定性。
</zh-TW>
<es-419>
[Versión 2.3.0]
• Ahora puedes elegir entre 15 estados de ánimo.
• Cambia las caritas de ánimo con los temas de ánimo.
• Mejoramos la estabilidad de la app.
</es-419>
<pt-BR>
[Versão 2.3.0]
• Agora você pode escolher entre 15 humores.
• Mude as carinhas de humor com os temas de humor.
• Melhoramos a estabilidade do app.
</pt-BR>
<de-DE>
[Version 2.3.0]
• Jetzt kannst du aus 15 Stimmungen wählen.
• Ändere die Stimmungsgesichter mit Stimmungsthemen.
• Die Stabilität der App wurde verbessert.
</de-DE>
<fr-FR>
[Version 2.3.0]
• Vous pouvez désormais choisir parmi 15 humeurs.
• Changez les visages d’humeur avec les thèmes d’humeur.
• Amélioration de la stabilité de l’app.
</fr-FR>
```

### Remote Config 업데이트 요약

홈 카드 "새 버전이 나왔어요" 아래 두 줄이다. 첫 줄은 출시 노트 첫 줄과 같은 뜻이다. 2.3.0 값을 게시했다(config v5).

이 값은 이미 설치된 2.1.0·2.2.0 앱도 읽으므로, 콘솔 값에 **실제 줄바꿈**을 넣는다. `\n`을 글자로 적으면 옛 앱에 "\n"이 그대로 보인다. 아래 표의 ⏎ 자리가 줄바꿈이다.

| 키 | 값 |
| --- | --- |
| `update_note_version` | 2.3.0 |
| `update_note_ko` | 고를 수 있는 기분이 15가지로 늘었어요. ⏎ 개성 넘치는 기분 테마를 고를 수 있어요. |
| `update_note_en` | You can now choose from 15 moods. ⏎ Pick a mood theme full of character. |
| `update_note_ja` | 選べる気分が15種類に増えました。 ⏎ 個性あふれる気分テーマを選べます。 |
| `update_note_zh_Hant` | 可選的心情增加到 15 種。 ⏎ 可以挑選個性十足的心情主題。 |
| `update_note_es` | Ahora hay 15 estados de ánimo. ⏎ Elige un tema de ánimo con personalidad. |
| `update_note_pt` | Agora são 15 humores para escolher. ⏎ Escolha um tema de humor cheio de personalidade. |
| `update_note_de` | Jetzt gibt es 15 Stimmungen. ⏎ Wähle ein Stimmungsthema mit Charakter. |
| `update_note_fr` | Choisissez parmi 15 humeurs. ⏎ Optez pour un thème d’humeur plein de caractère. |

## 스크린샷

### 세로 스크린샷(2.3.0)

- 틀: 옅은 라벤더 바탕, 두 줄 제목과 설명 한 줄, 흰 몸체에 옅은 테두리 틀이다. 상태바를 잘라 같은 그림을 App Store와 Play에 함께 쓴다. 꾸밈 그림, 띄운 패널, 기울인 카드는 넣지 않는다. 레퍼런스는 Toss, Day One, Things의 스토어 화면이다.
- 제목의 낱말 하나만 브랜드 글자색 #6550B9로 강조한다. 문구 표에서 `[ ]`로 감싼 곳이다.
- 장 수: 폰 8장(Play 폰 최대), iPad·Play 태블릿은 기분 고르기를 뺀 7장이다. 한국 App Store 상위 9개 앱(토스·당근·배민·하루콩·몽글하루·Day One·꼬박일기·DAILY NOTE·MOODA)은 평균 7.6장이고, 기분 일기 상위권은 2장 안에 기분 고르기나 기분 달력을 보여준다.
- 글꼴: 한국어·영어는 창원단감둥근체이고 앱 설정 글꼴도 같게 해 제목과 앱 화면을 한 벌로 찍는다. 창원단감둥근체에 가나·한자·악센트 글자가 없어 일본어는 히라기노, 중국어는 PingFang TC, 유럽 네 언어는 앱 기본 글꼴 Pretendard다.
- 크기는 허용 범위에서 가장 크게 만든다. 작으면 큰 화면에서 늘어나 흐려보인다.

| 스토어 | 칸 | 크기 | 파일 |
| --- | --- | --- | --- |
| App Store | iPhone 6.3" | 1206×2622 | `docs/store/screens/ios/<언어>/iphone-1~8` |
| App Store | iPad 13" | 2064×2752 세로 | `docs/store/screens/ios/<언어>/ipad-1~7` |
| Play | 휴대폰 | 1620×2880 | `docs/store/screens/phone-1~8`, `<언어>/phone-1~8` |
| Play | 7·10인치 태블릿 | 3840×2160 가로 | `docs/store/screens/tablet-1~7`, `<언어>/tablet-1~7` |

- 한국어 Play 그림은 언어 폴더 없이 `docs/store/screens/` 바로 아래에 있다.
- App Store는 아홉 현지화 모두 6.9" 칸을 비워 6.3" 그림이 큰 iPhone에도 쓰인다. 한국어·영어·일본어 `iphone-large-1~8`(1320×2868)은 만들어두었지만 올리지 않았다.
- Play 태블릿은 가로다. iPad 세로 캡처를 9:16 틀에 넣으면 화면이 작고 어색하다. App Store iPad는 세로다.
- Play 맞춤 등록정보는 모두 그룹 애셋을 물려받아 따로 올리지 않는다.
- 2번 기분 고르기 장은 기분 칸을 고르게 나눈 배치로 다시 찍었다(2026-11-30). Play 휴대폰은 바로 바꿨고, App Store `iphone-2`(아홉 언어)는 다음 iOS 배포 때 넣는다. 원본 `mood-sheet.png`도 새 배치다.

| # | 화면 | 한국어 | 영어 | 일본어 |
| --- | --- | --- | --- | --- |
| 1 | 목록 | **한 줄**이면 / 오늘 일기 끝 — 바쁜 날에도 쓰기 쉬운 일기장 | One line, and today is done | 1行で今日の日記は完了 |
| 2 | 기분 고르기(iPad 없음) | 오늘 **기분**을 / 골라보세요 — 15가지 기분 중에서 골라요 | Pick today's mood | 今日の気分を選べます |
| 3 | 달력 | 그날의 기분이 / **달력**에 남아요 — 한 달 치 기분을 한눈에 봐요 | Your moods on a calendar | その日の気分がカレンダーに |
| 4 | 달력 세 장(도형 / 클레이 얼굴 · Plus / 채소·과일 · Plus) | **기분 테마**를 / 취향대로 바꿔요 — 개성 넘치는 테마 9가지를 만나보세요 | Make your mood theme your own | 気分テーマを好みに変えられます |
| 5 | 사진 일기 | **사진**과 함께 / 남겨요 — 한 편에 사진 10장까지 넣을 수 있어요 | Keep your day with photos | 写真と一緒に残せます |
| 6 | 돌아보기 | 어떤 기분이 많았는지 / **돌아봐요** — 주별·월별·연별로 나눠볼 수 있어요 | Look back on your moods | どんな気分が多かったかふり返れます |
| 7 | 테마 색 | 좋아하는 **색**으로 / 바꿔보세요 — 테마 색 7가지 중에서 골라요 | Make it your color | 好きな色に変えられます |
| 8 | 백업 | 사진까지 / 내 **드라이브**에 백업해요 — 회원가입 없이 하루 한 번 자동으로 올려요 | Back up photos to your own Drive | 写真まで自分のドライブに |

- Plus 테마에는 이름표에 "· Plus"를 붙인다. 따로 결제해야 하는 것을 스크린샷에서 알리라는 App Store 심사 지침 2.3.2 때문이다.
- 4장 카드는 이름표와 카드 사이를 카드끼리 사이보다 좁게 둔다(사용자 지적). Play 가로 태블릿은 세 장을 나란히 놓는다.
- 다섯 언어 문구는 `scripts/store/copy/{zh-Hant,es,pt,de,fr}-main[-tab].txt`에 있다.

만드는 법:
1. 캡처: `sh scripts/store/store_shots.sh phone|ipad <UDID> <언어> [land] <결과 폴더>`. develop 개발 빌드를 견본 전용 시뮬레이터(iPhone 17 Pro Max, iPad Pro 13")에 깔고 찍는다. 스크립트가 `seed_ios.py … mood`, `seed_extra.py`로 견본을 넣고 `seed_backup_prefs.py`로 백업을 켠다. Plus 테마는 실행 인자 `-diaryPlan PLUS`로 연다. 원본은 `docs/store/source/ios/<언어>/2.3.0/{phone,ipad,ipad-land}`에 둔다.
2. 합성: `swift scripts/store/compose_screens.swift <캡처> <결과> <언어> <폭> <높이> <앞이름> scripts/store/copy/<언어>-main.txt`. iPad와 Play 태블릿은 `TABLET=port|land`와 `-tab.txt` 표를 쓴다.

### 가로 그림(그래픽 이미지·헤더·검색 결과)

Play 그래픽 이미지(1024×500), App Store 상품 페이지 맨 위 헤더(21:9, 3840×1646), 검색 결과 그림(3:2, 3840×2560)이다. 2.2.0 때 만든 그림 그대로이고, 2.3.0에서는 바꾸지 않았다.

- 1번 스크린샷 제목과 설명에 목록 화면을 둔다. 제목의 낱말 하나("한 줄", "One line", "1行", "一行", "Una línea", "Uma linha", "Eine Zeile", "Une ligne")만 브랜드색 #6550B9로 강조하고, 글자는 화면보다 무겁지 않게 줄였다.
- 헤더는 Apple 안전 영역(가운데 1646×661)에 글만 두고, 넓은 화면에서만 보이는 양옆에 화면을 둔다. iPhone은 헤더를 화면 폭에 맞춰 줄여 보여주므로 작은 그림은 쌀알처럼 보인다. 바꾼 뒤에는 App Store Connect [미리보기]로 iPhone·iPad를 본다.
- 그래픽 이미지와 검색 결과 그림은 글과 화면을 한 묶음으로 가로 가운데에 두고, 둘 다 세로 가운데에 맞춘다. 글 폭은 언어마다 재서 사이 간격만 바꾼다.
- App Store 검색 결과 그림은 한국어·영어·일본어에서 뺐다(2026-11-26). 검색 결과에 미리보기가 안 보인다는 말이 있었고, 빼면 스크린샷이 뜬다.
- 만드는 법: `swift scripts/store/make_banner.swift <캡처> <결과> <언어> feature|header|search`. 캡처는 `docs/store/source/ios/<언어>/`의 `home.png`, `detail.png`(iPhone 17 Pro, 2.2.0 화면)다.

## 소개 영상

X·Threads·릴스에 올릴 세로 영상이다(1080×1920, 60fps, 5.8Mbps, 20.5초, 효과음과 배경음 포함). `docs/store/promo/promo-ko.mp4`, `promo-en.mp4`, `promo-ja.mp4`이고 2.3.0 화면 기준이다.

휴대폰 화면 녹화를 틀에 넣지 않고 앱 부품을 꺼내 움직인다. 녹화를 그대로 틀면 스크린샷을 틀어준 느낌이 난다. 레퍼런스는 How We Feel(색 점과 화면 전체 색 덮기), Granola(떠 있는 입력 카드), Bevel(숫자 하나 크게), Superlist(낱말 하나씩 뜨는 자막)다. 쓰기 카드는 앱에 없는 한 줄 입력창이 아니라 실제 쓰기 화면을 잘라 쓴다.

0. 첫 제목 카드(2.3초): 앱 이름, "하루 한 줄로 / 꾸준히 쓰는 / 일기장"(형광펜 "꾸준히"), 아래에서 올라오는 웃음·좋음 얼굴과 오른쪽 가장자리에서 빼꼼 내미는 쿨 얼굴. 요미네코 소개 영상처럼 기능 전에 앱부터 알린다
1. 바쁜 날엔 / 한 줄이면 충분해요: 실제 쓰기 화면 카드에 "퇴근길에 본 노을이 너무 예뻤다 🌇"가 쳐진다
2. 15가지 기분 중에 / 골라봐요: 앱 기분 시트 묶음처럼 5·5·2·3개 네 줄로 얼굴이 뜨고, 웃음을 고르면 칩이 "웃음"으로 바뀐다
3. 이번 달엔 웃음이 / 가장 많았어요: 고른 웃음 얼굴이 그대로 날아가 36% 옆에 앉고 기분 막대가 자란다
4. 기분 테마를 / 취향대로 바꿔요(작은 줄 "테마 9가지 · 4가지는 Plus"): 기분 테마 화면의 테마 줄 9개가 하나씩 올라온다
5. 사진도 / 함께 남겨요: 사진 세 장이 일기 카드 위로 날아온다
6. 회원가입 없이 · 잠금으로 나만 보기 · 사진까지 내 드라이브에 백업: 밝은 바탕에 다크 홈 화면과 흰 칩
7. 아이콘, 이름, App Store · Google Play(밝은 바탕)

영어: Busy day? / One line is enough, Pick from / 15 moods, Top mood this month: / Laughing, Make your mood theme / your own, Add photos / to your day, No sign-up · Lock it, keep it private · Photos back up to your Drive.

일본어: 忙しい日は / 1行で十分, 15種類の気分から / 選べます, 今月いちばん多かったのは / 笑顔, 気分テーマを / 好みに変えられます, 写真も / 一緒に残せます, 会員登録なし · ロックで自分だけの日記 · 写真ごとドライブにバックアップ. 글꼴은 히라기노 둥근 고딕(ヒラギノ丸ゴ)이다.

장면마다 자막을 다 읽을 시간을 둔다. 자막은 모두 1.5초 넘게 머문다. 통계 숫자는 시연용이다. 소리는 남의 음원 없이 스크립트에서 합성하고, 첫 제목 카드는 배경음만 둔다. 저장소는 파일 하나를 15MB까지만 받아(저장소 위생 검사) 5.8Mbps로 뽑는다. 올릴 때는 `BITRATE=20000000`으로 따로 뽑은 고화질판을 쓴다.

- 배경음: 둥근 펠트 피아노가 가운데 음역에서 반 박마다 움직이는 장조 아르페지오(Cadd9-G6-Fmaj9-G7, 한 마디 2초)이고 박마다 낮은 뿌리음이 받친다. 높은 칼림바와 너무 처지는 후보 사이로 골랐다.
- 효과음: 방울 소리와 나무 실로폰(마림바) 소리다. 귀엽고 높지 않게, 배경음보다 조금 위 음역이다. 기분이 뜰 때 방울 셋, 웃음을 고르면 "뿅"과 시-레-솔, 착지, 퍼센트가 오르는 만큼 음계를 따라 오르는 톡, 사진 세 번, 칩 세 음, 로고가 뜰 때 미-솔-도다.
- 어울림: 효과음 음은 스크립트가 그 순간 배경음 화음의 가장 가까운 음으로 옮긴다(`fit`). 장면 시각을 바꿔도 화음이 어긋나지 않는다. 고르기와 로고 소리에만 배경음을 0.4초 낮추고, 작은 소리는 낮추지 않는다.

만드는 법: 문구와 시간은 `docs/store/promo/<언어>.json`, 재료는 `docs/store/promo/assets/`다. 저장소 맨 위에서 `swiftc -O scripts/store/promo/make_promo.swift -o /tmp/make_promo` 뒤 `/tmp/make_promo docs/store/promo/ko.json`. 기분 얼굴은 앱의 벡터 경로(`DiaryMoodFace`)와 기분 색을 그대로 옮겨 그려 크게 키워도 선명하다. 쓰기 카드와 다크 홈은 견본 시뮬레이터에서 찍는다. 일본어 쓰기 화면은 `TESTS="StoreShots/testPromo" sh scripts/store/store_shots.sh phone <UDID> ja <폴더>`, 다크 홈은 `xcrun simctl ui <UDID> appearance dark` 뒤 `TESTS="StoreShots/testPromoHome"`로 찍는다(라벤더 테마 색, 기본 기분 테마). 한국어·영어 쓰기 카드는 예전 녹화에서 `scripts/store/promo/grab_frame.swift`로 뽑은 것이다. 기분 테마 줄은 `docs/store/source/ios/<언어>/2.3.0/phone/theme-list.png`를 잘라 쓴다.

## 다른 언어

중국어 번체·스페인어·포르투갈어·독일어·프랑스어다. 두 스토어에 이름, 간단한 설명·부제, 설명, 홍보 문구, 키워드, 스크린샷, 가로 그림을 모두 넣었다. 원어민 검수 전이다.

- 기능 범위는 영어 원문과 같다. 화면 낱말은 앱 문자열(`values-{b+zh+Hant,es,pt,de,fr}`)을 따른다. 예: 돌아보기 回顧·Resumen·Insights·Rückblick·Bilan, 휴지통 垃圾桶·papelera·lixeira·Papierkorb·corbeille.
- App Store 이름은 다섯 언어끼리, 그리고 다른 현지화 이름과 2.2.0까지 쓴 "1Day1Diary - Everyday Diary"와도 모두 다르다. 브랜드는 "1Day1Diary", 중국어는 「1日1日記」다.
- 키워드는 이름·부제 낱말을 되풀이하지 않는다. 프랑스어 "journal intime"은 이름의 journal과 키워드의 intime으로 잡히고, 중국어 「心情日記」는 붙여 쓴 검색어로 남긴다(한국어 기분일기와 같은 꼴). 바이트로 세도 100 안에 맞췄다.
- 언어 코드: Play는 zh-TW, es-419, pt-BR, de-DE, fr-FR. App Store는 중국어(번체), 스페인어(멕시코), 포르투갈어(브라질), 독일어, 프랑스어(프랑스).

### 한눈에 보기

| 언어 | Play 이름 | App Store 이름 | App Store 부제 |
| --- | --- | --- | --- |
| 번체 중국어(대만, zh-TW) | 1日1日記 - 給忙碌的人的簡單日記本 (19자) | 1日1日記 - 簡單日記本 (13자) | 每天一句，養成寫日記的習慣 (13자) |
| 스페인어(중남미 중립, es-MX·es-419, tú) | 1 Day 1 Diary - Diario simple (29자) | 1Day1Diary - Diario simple (26자) | Crea el hábito de escribir (26자) |
| 브라질 포르투갈어(pt-BR, você) | 1 Day 1 Diary - Diário simples (30자) | 1Day1Diary - Diário simples (27자) | Crie o hábito de escrever (25자) |
| 독일어(de-DE, du) | 1 Day 1 Diary - Tagebuch (24자) | 1Day1Diary: Einfaches Tagebuch (30자) | Jeden Tag eine Zeile schreiben (30자) |
| 프랑스어(fr-FR, vous) | 1 Day 1 Diary - Journal intime (30자) | 1Day1Diary - Journal simple (27자) | Prenez l’habitude d’écrire (26자) |

- 독일어 Play 이름은 30자에 맞추려고 "1 Day 1 Diary - Tagebuch"로 줄였다. App Store 이름 "1Day1Diary: Einfaches Tagebuch"는 30자가 꽉 찬다.

### 번체 중국어(대만, zh-TW)

- Play 이름: 1日1日記 - 給忙碌的人的簡單日記本 (19자)
- Play 간단한 설명: 一行就寫完今天的日記。短短幾句，每天累積，就是屬於你的紀錄。 (30자)
- App Store 이름: 1日1日記 - 簡單日記本 (13자)
- App Store 부제: 每天一句，養成寫日記的習慣 (13자)
- App Store 키워드 (83자):

```text
寫日記,心情日記,情緒日記,照片日記,私密日記,感恩日記,一行日記,每日日記,日誌,手帳,記事本,心情,情緒,紀錄,照片,私密,密碼,上鎖,備份,感恩,回顧,生活紀錄
```

App Store 홍보 문구 (63자)

```text
一行就寫完今天的日記。
短短幾句，每天累積，就是屬於你的紀錄。
日記和照片只會留在你的裝置和你自己的 Google 雲端硬碟。
```

Play 자세한 설명 (572자)

```text
一本只放必要功能的日記，忙碌的日子也能輕鬆寫。
養成每天寫一篇的習慣吧。

<b>寫日記</b>
• 加入照片、天氣和地點。每篇最多10張照片。
• 從15種心情中選一種，記下這一天。
• 用文字顏色和螢光筆標出重點。
• 書寫時會自動儲存草稿。

<b>回顧過去</b>
• 用列表或月曆，一眼看到過去的日記。
• 用搜尋和收藏，快速找到想看的日記。
• 看看每週、每月、每年哪種心情最多。
• 不小心刪除了日記？30天內都能從垃圾桶還原。

<b>備份與鎖定</b>
• 把日記和照片備份到你自己的 Google 雲端硬碟，也可以不用雲端硬碟，存成一個檔案。
• 用密碼或生物辨識鎖定，只有你能看。

<b>主題與畫面</b>
• 從9種心情主題中選喜歡的圖案，其中4種為 Plus 專屬。
• 可選擇7種主題顏色和11種字型。
• 文字大小和深色模式也能依喜好調整。
• 列表可用動態、卡片、照片格狀三種方式檢視。
• 在平板上，列表和日記會並排顯示。

<b>Plus（年或月訂閱）</b>
• 無廣告寫日記。
• 每篇最多加入30張照片。
• 可再選4種心情主題。
• 主題顏色可自由挑選。
• 可使用核取清單和進階統計。
• 列表中也會保留文字格式。
• 只想移除廣告？也有一次性購買。

聯絡我們：sjunh812@naver.com
```

App Store 설명 (722자)

```text
一本只放必要功能的日記，忙碌的日子也能輕鬆寫。
養成每天寫一篇的習慣吧。

寫日記
• 加入照片、天氣和地點。每篇最多10張照片。
• 從15種心情中選一種，記下這一天。
• 用文字顏色和螢光筆標出重點。
• 書寫時會自動儲存草稿。

回顧過去
• 用列表或月曆，一眼看到過去的日記。
• 用搜尋和收藏，快速找到想看的日記。
• 看看每週、每月、每年哪種心情最多。
• 不小心刪除了日記？30天內都能從垃圾桶還原。

備份與鎖定
• 把日記和照片備份到你自己的 Google 雲端硬碟，也可以不用雲端硬碟，存成一個檔案。
• 用密碼或生物辨識鎖定，只有你能看。

主題與畫面
• 從9種心情主題中選喜歡的圖案，其中4種為 Plus 專屬。
• 可選擇7種主題顏色和11種字型。
• 文字大小和深色模式也能依喜好調整。
• 列表可用動態、卡片、照片格狀三種方式檢視。
• 在 iPad 上，列表和日記會並排顯示。

Plus（年或月訂閱）
• 無廣告寫日記。
• 每篇最多加入30張照片。
• 可再選4種心情主題。
• 主題顏色可自由挑選。
• 可使用核取清單和進階統計。
• 列表中也會保留文字格式。
• 只想移除廣告？也有一次性購買。

聯絡我們：sjunh812@naver.com

關於 Plus
• 除非在續訂日至少24小時前取消，否則會依所選方案每年或每月自動續訂。
• 可在「設定」>「Apple 帳號」>「訂閱項目」管理或取消。

使用條款：https://sjunh812.pages.dev/en/1day1diary/terms/
隱私權政策：https://sjunh812.pages.dev/en/1day1diary/privacy/
```

### 스페인어(중남미 중립, es-MX·es-419, tú)

- Play 이름: 1 Day 1 Diary - Diario simple (29자)
- Play 간단한 설명: Tu entrada de hoy en una línea. Las entradas cortas se vuelven tu registro. (75자)
- App Store 이름: 1Day1Diary - Diario simple (26자)
- App Store 부제: Crea el hábito de escribir (26자)
- App Store 키워드 (97자):

```text
personal,íntimo,journal,ánimo,emociones,notas,fotos,privado,secreto,contraseña,gratitud,recuerdos
```

App Store 홍보 문구 (161자)

```text
Tu entrada de hoy, en una línea.
Las entradas cortas se vuelven tu propio registro.
Tus entradas y fotos se quedan en tu dispositivo y en tu propio Google Drive.
```

Play 자세한 설명 (1625자)

```text
Un diario con solo lo que necesitas, para que escribir sea fácil incluso en los días ocupados.
Crea el hábito de escribir una entrada al día.

<b>Escribe</b>
• Agrega fotos, clima y lugar. Hasta 10 fotos por entrada.
• Marca el día con uno de 15 estados de ánimo.
• Destaca lo importante con color del texto y resaltado.
• Tu borrador se guarda automáticamente mientras escribes.

<b>Mira atrás</b>
• Ve tus entradas pasadas de un vistazo, en una lista o en un calendario.
• Encuentra cualquier entrada rápido con la búsqueda y los favoritos.
• Descubre qué estados de ánimo predominaron cada semana, mes y año.
• ¿Borraste una entrada por error? Restáurala desde la papelera en un plazo de 30 días.

<b>Copia de seguridad y bloqueo</b>
• Haz una copia de seguridad de tus entradas y fotos en tu propio Google Drive, o guárdalas en un solo archivo sin Drive.
• Bloquea la app con un código o biometría para que solo tú puedas leerla.

<b>Temas y pantalla</b>
• Elige entre 9 temas de ánimo el que más te guste. 4 son exclusivos de Plus.
• Elige entre 7 colores de tema y 11 fuentes.
• Ajusta el tamaño del texto y el modo oscuro a tu gusto.
• Ve tu lista como feed, tarjetas o cuadrícula de fotos.
• En tablets, la lista y la entrada se muestran lado a lado.

<b>Plus (suscripción anual o mensual)</b>
• Escribe sin anuncios.
• Agrega hasta 30 fotos por entrada.
• Elige entre 4 temas de ánimo más.
• Elige el color de tema que quieras.
• Usa listas de tareas y estadísticas avanzadas.
• Conserva el formato del texto también en la lista.
• ¿Solo quieres quitar los anuncios? También hay una compra única.

Contacto: sjunh812@naver.com
```

App Store 설명 (1934자)

```text
Un diario con solo lo que necesitas, para que escribir sea fácil incluso en los días ocupados.
Crea el hábito de escribir una entrada al día.

Escribe
• Agrega fotos, clima y lugar. Hasta 10 fotos por entrada.
• Marca el día con uno de 15 estados de ánimo.
• Destaca lo importante con color del texto y resaltado.
• Tu borrador se guarda automáticamente mientras escribes.

Mira atrás
• Ve tus entradas pasadas de un vistazo, en una lista o en un calendario.
• Encuentra cualquier entrada rápido con la búsqueda y los favoritos.
• Descubre qué estados de ánimo predominaron cada semana, mes y año.
• ¿Borraste una entrada por error? Restáurala desde la papelera en un plazo de 30 días.

Copia de seguridad y bloqueo
• Haz una copia de seguridad de tus entradas y fotos en tu propio Google Drive, o guárdalas en un solo archivo sin Drive.
• Bloquea la app con un código o biometría para que solo tú puedas leerla.

Temas y pantalla
• Elige entre 9 temas de ánimo el que más te guste. 4 son exclusivos de Plus.
• Elige entre 7 colores de tema y 11 fuentes.
• Ajusta el tamaño del texto y el modo oscuro a tu gusto.
• Ve tu lista como feed, tarjetas o cuadrícula de fotos.
• En iPad, la lista y la entrada se muestran lado a lado.

Plus (suscripción anual o mensual)
• Escribe sin anuncios.
• Agrega hasta 30 fotos por entrada.
• Elige entre 4 temas de ánimo más.
• Elige el color de tema que quieras.
• Usa listas de tareas y estadísticas avanzadas.
• Conserva el formato del texto también en la lista.
• ¿Solo quieres quitar los anuncios? También hay una compra única.

Contacto: sjunh812@naver.com

Acerca de Plus
• Se renueva automáticamente cada año o cada mes, según tu plan, salvo que la canceles al menos 24 horas antes de la fecha de renovación.
• Adminístrala o cancélala en Configuración > Cuenta de Apple > Suscripciones.

Términos de uso: https://sjunh812.pages.dev/en/1day1diary/terms/
Política de privacidad: https://sjunh812.pages.dev/en/1day1diary/privacy/
```

### 브라질 포르투갈어(pt-BR, você)

- Play 이름: 1 Day 1 Diary - Diário simples (30자)
- Play 간단한 설명: A entrada de hoje em uma linha. Entradas curtas viram um registro só seu. (73자)
- App Store 이름: 1Day1Diary - Diário simples (27자)
- App Store 부제: Crie o hábito de escrever (25자)
- App Store 키워드 (88자):

```text
pessoal,journal,humor,emoções,notas,fotos,privado,secreto,senha,gratidão,memórias,rotina
```

App Store 홍보 문구 (160자)

```text
A entrada de hoje, em uma linha.
Entradas curtas se somam e viram um registro só seu.
Suas entradas e fotos ficam no seu aparelho e no seu próprio Google Drive.
```

Play 자세한 설명 (1512자)

```text
Um diário só com o que você precisa, para escrever com facilidade até nos dias corridos.
Crie o hábito de escrever uma entrada por dia.

<b>Escreva</b>
• Adicione fotos, clima e local. Até 10 fotos por entrada.
• Marque o dia com um dos 15 humores.
• Realce o que importa com cor do texto e destaque.
• Seu rascunho é salvo automaticamente enquanto você escreve.

<b>Relembre</b>
• Veja entradas antigas num relance, em lista ou no calendário.
• Encontre qualquer entrada rápido com a busca e os favoritos.
• Veja quais humores mais apareceram em cada semana, mês e ano.
• Apagou uma entrada sem querer? Restaure da lixeira em até 30 dias.

<b>Backup e bloqueio</b>
• Faça backup das entradas e fotos no seu próprio Google Drive, ou guarde tudo em um único arquivo, sem o Drive.
• Bloqueie o app com senha ou biometria para que só você possa ler.

<b>Temas e tela</b>
• Escolha entre 9 temas de humor o que mais combina com você. 4 são exclusivos do Plus.
• Escolha entre 7 cores de tema e 11 fontes.
• Ajuste o tamanho do texto e o modo escuro do seu jeito.
• Veja a lista como feed, cartões ou grade de fotos.
• Em tablets, a lista e a entrada aparecem lado a lado.

<b>Plus (assinatura anual ou mensal)</b>
• Escreva sem anúncios.
• Adicione até 30 fotos por entrada.
• Escolha entre mais 4 temas de humor.
• Escolha a cor do tema que quiser.
• Use checklists e estatísticas avançadas.
• Veja a formatação do texto também na lista.
• Só quer remover os anúncios? Também há uma compra única.

Contato: sjunh812@naver.com
```

App Store 설명 (1816자)

```text
Um diário só com o que você precisa, para escrever com facilidade até nos dias corridos.
Crie o hábito de escrever uma entrada por dia.

Escreva
• Adicione fotos, clima e local. Até 10 fotos por entrada.
• Marque o dia com um dos 15 humores.
• Realce o que importa com cor do texto e destaque.
• Seu rascunho é salvo automaticamente enquanto você escreve.

Relembre
• Veja entradas antigas num relance, em lista ou no calendário.
• Encontre qualquer entrada rápido com a busca e os favoritos.
• Veja quais humores mais apareceram em cada semana, mês e ano.
• Apagou uma entrada sem querer? Restaure da lixeira em até 30 dias.

Backup e bloqueio
• Faça backup das entradas e fotos no seu próprio Google Drive, ou guarde tudo em um único arquivo, sem o Drive.
• Bloqueie o app com senha ou biometria para que só você possa ler.

Temas e tela
• Escolha entre 9 temas de humor o que mais combina com você. 4 são exclusivos do Plus.
• Escolha entre 7 cores de tema e 11 fontes.
• Ajuste o tamanho do texto e o modo escuro do seu jeito.
• Veja a lista como feed, cartões ou grade de fotos.
• No iPad, a lista e a entrada aparecem lado a lado.

Plus (assinatura anual ou mensal)
• Escreva sem anúncios.
• Adicione até 30 fotos por entrada.
• Escolha entre mais 4 temas de humor.
• Escolha a cor do tema que quiser.
• Use checklists e estatísticas avançadas.
• Veja a formatação do texto também na lista.
• Só quer remover os anúncios? Também há uma compra única.

Contato: sjunh812@naver.com

Sobre o Plus
• A assinatura é renovada automaticamente todo ano ou todo mês, conforme o plano, a menos que seja cancelada pelo menos 24 horas antes da data de renovação.
• Gerencie ou cancele em Ajustes > Conta Apple > Assinaturas.

Termos de Uso: https://sjunh812.pages.dev/en/1day1diary/terms/
Política de Privacidade: https://sjunh812.pages.dev/en/1day1diary/privacy/
```

### 독일어(de-DE, du)

- Play 이름: 1 Day 1 Diary - Tagebuch (24자)
- Play 간단한 설명: Dein Eintrag für heute in einer Zeile. Kurze Einträge werden zu deiner Chronik. (79자)
- App Store 이름: 1Day1Diary: Einfaches Tagebuch (30자)
- App Store 부제: Jeden Tag eine Zeile schreiben (30자)
- App Store 키워드 (92자):

```text
journal,stimmung,gefühle,notizen,fotos,privat,geheim,passwort,dankbarkeit,tracker,persönlich
```

App Store 홍보 문구 (160자)

```text
Dein Eintrag für heute, in einer Zeile.
Kurze Einträge werden zu deiner eigenen Chronik.
Einträge und Fotos bleiben auf deinem Gerät und in deinem Google Drive.
```

Play 자세한 설명 (1616자)

```text
Ein Tagebuch mit genau dem, was du brauchst, damit das Schreiben auch an vollen Tagen leichtfällt.
Gewöhn dir an, jeden Tag einen Eintrag zu schreiben.

<b>Schreiben</b>
• Füge Fotos, Wetter und Ort hinzu. Bis zu 10 Fotos pro Eintrag.
• Halte den Tag mit einer von 15 Stimmungen fest.
• Hebe Wichtiges mit Textfarbe und Markierung hervor.
• Dein Entwurf wird beim Schreiben automatisch gespeichert.

<b>Zurückblicken</b>
• Sieh frühere Einträge auf einen Blick, als Liste oder im Kalender.
• Finde jeden Eintrag schnell über die Suche und deine Favoriten.
• Sieh, welche Stimmungen pro Woche, Monat und Jahr am häufigsten waren.
• Aus Versehen gelöscht? Hol den Eintrag innerhalb von 30 Tagen aus dem Papierkorb zurück.

<b>Backup und Sperre</b>
• Sichere Einträge und Fotos in deinem eigenen Google Drive oder bewahre sie ohne Drive in einer einzigen Datei auf.
• Sperre die App mit Code oder Biometrie, damit nur du sie lesen kannst.

<b>Designs und Anzeige</b>
• Wähle aus 9 Stimmungsthemen das, das dir gefällt. 4 davon gibt es mit Plus.
• Wähle aus 7 Designfarben und 11 Schriften.
• Passe Textgröße und dunklen Modus nach deinem Geschmack an.
• Zeige deine Liste als Feed, Karten oder Fotoraster an.
• Auf Tablets stehen Liste und Eintrag nebeneinander.

<b>Plus (Jahres- oder Monatsabo)</b>
• Schreib ohne Werbung.
• Füge bis zu 30 Fotos pro Eintrag hinzu.
• Wähle aus 4 weiteren Stimmungsthemen.
• Wähle deine eigene Designfarbe.
• Nutze Checklisten und die erweiterte Statistik.
• Sieh die Textformatierung auch in der Liste.
• Nur die Werbung loswerden? Dafür gibt es auch einen Einmalkauf.

Kontakt: sjunh812@naver.com
```

App Store 설명 (1948자)

```text
Ein Tagebuch mit genau dem, was du brauchst, damit das Schreiben auch an vollen Tagen leichtfällt.
Gewöhn dir an, jeden Tag einen Eintrag zu schreiben.

Schreiben
• Füge Fotos, Wetter und Ort hinzu. Bis zu 10 Fotos pro Eintrag.
• Halte den Tag mit einer von 15 Stimmungen fest.
• Hebe Wichtiges mit Textfarbe und Markierung hervor.
• Dein Entwurf wird beim Schreiben automatisch gespeichert.

Zurückblicken
• Sieh frühere Einträge auf einen Blick, als Liste oder im Kalender.
• Finde jeden Eintrag schnell über die Suche und deine Favoriten.
• Sieh, welche Stimmungen pro Woche, Monat und Jahr am häufigsten waren.
• Aus Versehen gelöscht? Hol den Eintrag innerhalb von 30 Tagen aus dem Papierkorb zurück.

Backup und Sperre
• Sichere Einträge und Fotos in deinem eigenen Google Drive oder bewahre sie ohne Drive in einer einzigen Datei auf.
• Sperre die App mit Code oder Biometrie, damit nur du sie lesen kannst.

Designs und Anzeige
• Wähle aus 9 Stimmungsthemen das, das dir gefällt. 4 davon gibt es mit Plus.
• Wähle aus 7 Designfarben und 11 Schriften.
• Passe Textgröße und dunklen Modus nach deinem Geschmack an.
• Zeige deine Liste als Feed, Karten oder Fotoraster an.
• Auf dem iPad stehen Liste und Eintrag nebeneinander.

Plus (Jahres- oder Monatsabo)
• Schreib ohne Werbung.
• Füge bis zu 30 Fotos pro Eintrag hinzu.
• Wähle aus 4 weiteren Stimmungsthemen.
• Wähle deine eigene Designfarbe.
• Nutze Checklisten und die erweiterte Statistik.
• Sieh die Textformatierung auch in der Liste.
• Nur die Werbung loswerden? Dafür gibt es auch einen Einmalkauf.

Kontakt: sjunh812@naver.com

Über Plus
• Das Abo verlängert sich je nach Tarif jährlich oder monatlich automatisch, wenn du nicht mindestens 24 Stunden vor dem Verlängerungsdatum kündigst.
• Verwalten oder kündigen kannst du es unter Einstellungen > Apple Account > Abonnements.

Nutzungsbedingungen: https://sjunh812.pages.dev/en/1day1diary/terms/
Datenschutzerklärung: https://sjunh812.pages.dev/en/1day1diary/privacy/
```

### 프랑스어(fr-FR, vous)

- Play 이름: 1 Day 1 Diary - Journal intime (30자)
- Play 간단한 설명: L’entrée du jour en une ligne. Peu à peu, vos entrées forment votre journal. (76자)
- App Store 이름: 1Day1Diary - Journal simple (27자)
- App Store 부제: Prenez l’habitude d’écrire (26자)
- App Store 키워드 (92자):

```text
intime,carnet,humeur,émotions,notes,photos,privé,secret,verrou,gratitude,personnel,souvenirs
```

App Store 홍보 문구 (164자)

```text
L’entrée du jour, en une ligne.
Peu à peu, vos courtes entrées forment votre journal.
Vos entrées et photos restent sur votre appareil et votre propre Google Drive.
```

Play 자세한 설명 (1715자)

```text
Un journal avec l’essentiel, pour écrire facilement même les jours chargés.
Prenez l’habitude d’écrire une entrée par jour.

<b>Écrire</b>
• Ajoutez photos, météo et lieu. Jusqu’à 10 photos par entrée.
• Notez votre journée avec l’une des 15 humeurs.
• Faites ressortir ce qui compte avec la couleur du texte et le surlignage.
• Votre brouillon est enregistré automatiquement pendant que vous écrivez.

<b>Revoir</b>
• Retrouvez vos entrées passées d’un coup d’œil, en liste ou dans le calendrier.
• Trouvez vite une entrée grâce à la recherche et aux favoris.
• Voyez quelles humeurs reviennent le plus chaque semaine, mois et année.
• Une entrée supprimée par erreur ? Restaurez-la depuis la corbeille pendant 30 jours.

<b>Sauvegarde et verrouillage</b>
• Sauvegardez vos entrées et photos sur votre propre Google Drive, ou gardez-les dans un seul fichier, sans Drive.
• Verrouillez l’app avec un code ou la biométrie pour qu’elle reste rien qu’à vous.

<b>Thèmes et affichage</b>
• Choisissez parmi 9 thèmes d’humeur celui qui vous plaît. 4 sont réservés à Plus.
• Choisissez parmi 7 couleurs de thème et 11 polices.
• Réglez la taille du texte et le mode sombre à votre goût.
• Affichez votre liste en fil, en cartes ou en grille de photos.
• Sur tablette, la liste et l’entrée s’affichent côte à côte.

<b>Plus (abonnement annuel ou mensuel)</b>
• Écrivez sans pub.
• Ajoutez jusqu’à 30 photos par entrée.
• Choisissez parmi 4 thèmes d’humeur en plus.
• Choisissez la couleur de thème de votre choix.
• Utilisez les listes à cocher et les statistiques avancées.
• Gardez la mise en forme du texte dans la liste aussi.
• Vous voulez seulement retirer les pubs ? Un achat unique existe aussi.

Contact : sjunh812@naver.com
```

App Store 설명 (2049자)

```text
Un journal avec l’essentiel, pour écrire facilement même les jours chargés.
Prenez l’habitude d’écrire une entrée par jour.

Écrire
• Ajoutez photos, météo et lieu. Jusqu’à 10 photos par entrée.
• Notez votre journée avec l’une des 15 humeurs.
• Faites ressortir ce qui compte avec la couleur du texte et le surlignage.
• Votre brouillon est enregistré automatiquement pendant que vous écrivez.

Revoir
• Retrouvez vos entrées passées d’un coup d’œil, en liste ou dans le calendrier.
• Trouvez vite une entrée grâce à la recherche et aux favoris.
• Voyez quelles humeurs reviennent le plus chaque semaine, mois et année.
• Une entrée supprimée par erreur ? Restaurez-la depuis la corbeille pendant 30 jours.

Sauvegarde et verrouillage
• Sauvegardez vos entrées et photos sur votre propre Google Drive, ou gardez-les dans un seul fichier, sans Drive.
• Verrouillez l’app avec un code ou la biométrie pour qu’elle reste rien qu’à vous.

Thèmes et affichage
• Choisissez parmi 9 thèmes d’humeur celui qui vous plaît. 4 sont réservés à Plus.
• Choisissez parmi 7 couleurs de thème et 11 polices.
• Réglez la taille du texte et le mode sombre à votre goût.
• Affichez votre liste en fil, en cartes ou en grille de photos.
• Sur iPad, la liste et l’entrée s’affichent côte à côte.

Plus (abonnement annuel ou mensuel)
• Écrivez sans pub.
• Ajoutez jusqu’à 30 photos par entrée.
• Choisissez parmi 4 thèmes d’humeur en plus.
• Choisissez la couleur de thème de votre choix.
• Utilisez les listes à cocher et les statistiques avancées.
• Gardez la mise en forme du texte dans la liste aussi.
• Vous voulez seulement retirer les pubs ? Un achat unique existe aussi.

Contact : sjunh812@naver.com

À propos de Plus
• L’abonnement se renouvelle automatiquement chaque année ou chaque mois, selon votre formule, sauf résiliation au moins 24 heures avant la date de renouvellement.
• Gérez-le ou résiliez-le dans Réglages > Compte Apple > Abonnements.

Conditions d’utilisation : https://sjunh812.pages.dev/en/1day1diary/terms/
Politique de confidentialité : https://sjunh812.pages.dev/en/1day1diary/privacy/
```

### 검수 때 볼 것

- 스페인어는 중남미 기준이라 iOS 설정 앱 이름을 "Configuración"으로 썼다. 스페인 iOS는 "Ajustes"다.
- 독일어 iOS의 "Apple Account"가 그대로 영어인지, 프랑스어 "Compte Apple"·포르투갈어 "Conta Apple"·중국어 「Apple 帳號」「訂閱項目」이 지금 iOS 표기와 같은지 기기에서 본다.
