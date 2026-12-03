---
name: "x-promo"
description: "일본 X 계정 @sjunh812(「1日1日記」)에서 글을 찾아 답글을 단다. 일기 앱을 소개할 만한 글에는 홍보 답글, 맞팔로우하기 좋은 글에는 답글과 팔로우, 일기 앱 추천을 구하는 글에는 앱 이름과 링크를 넣은 홍보 답글. 일본 X 홍보, 답글 달 글 찾기, 맞팔 늘리기를 할 때 쓴다."
argument-hint: "홍보 | 맞팔 | 추천 (비워 두면 셋 다)"
user-invocable: true
disable-model-invocation: false
---

# 일본 X 답글 홍보

계정은 @sjunh812(「1日1日記」, 한국의 개인 개발자). 알림 확인과 맞팔로우는 `/x-inbox`가 맡는다.
기록은 `docs/marketing-posts.md` "X 답글·팔로우 기록" 표에 남긴다.

## 먼저 지키는 것

- **브라우저.** 사용자의 개인 크롬(Claude in Chrome)에서 한다. X에 @sjunh812로 로그인돼 있는지 먼저 본다. 로그인과 비밀번호는 사용자가 한다.
- **사람 속도.** 하루 답글은 열몇 개, 그중 링크 답글은 서너 개까지. 자동 반복, 무작위 간격, 예약 실행은 쓰지 않는다. 링크 답글이 많으면 X가 스팸으로 보고 노출을 줄인다.
- **빼는 글.** 광고·판매 글, 다른 회사 일기 앱 홍보, 투병·죽음 같은 무거운 이야기, 암호화폐·투자 계정, 정치, 성인물, 답글이 막힌 글, 이미 답한 글(기록 표에서 계정을 찾아본다).
- **말투.** 짧은 です・ます체. 두세 문장, 이모지는 많아야 하나. 상대 글의 구체적인 내용을 하나 집어 말한다. 판에 박힌 칭찬만 쓰지 않는다.
- **앱 이름·링크.** 아래 "3. 추천"과 "1. 홍보"의 맞는 글에만 넣는다. 그 밖의 답글에는 넣지 않는다. 링크는 언제나 `sjunh812.pages.dev/ja/1day1diary/`(일본어 미리보기 카드. 기본 주소는 카드가 한국어라 쓰지 않는다).
- **팔로우 제안.** 「つながりたい」「フォローします」「相互フォロー」 같은 말을 넣기 전에 상대 프로필에서 이미 서로 팔로우인지 본다(`-unfollow` 버튼, 「フォローされています」). 이미 서로 팔로우면 그 말은 빼고 내용에만 답한다(사용자 지적 2026-12-03).
- **우리 앱 사실.** 기분을 골라 몇 줄만 쓰는 일기, 회원가입 없음, 사진까지 내 구글 드라이브에 백업, 무료(광고 있음, 쓰기·상세 화면에는 없음), Android·iOS. 없는 기능이나 약속은 쓰지 않는다.
- **보고.** 일본어 초안과 올린 글마다 한국어 뜻을 함께 적는다.

## 찾기

검색 주소는 `https://x.com/search?q=<검색어>&f=live`(최신). 괄호·OR를 섞으면 결과가 깨지니 낱말 두세 개로 여러 번 찾는다. `lang:ja -filter:links`를 붙이면 광고가 준다.

| 목적 | 검색어 예 |
| --- | --- |
| 3. 추천 | `日記アプリ おすすめ`, `日記アプリ 教えて`, `日記アプリ 探してる`, `日記アプリ 何使ってる`, `日記 アプリ いいのない` |
| 1. 홍보 | `日記 続かない`, `日記 三日坊主`, `日記 書けない`, `日記 始めたい`, `日記 アプリ 続かない`, `気分 記録 アプリ` |
| 2. 맞팔 | `#個人開発者さんと繋がりたい`, `#個人開発 リリース`, `#手帳好きさんと繋がりたい`, `#日記 #繋がりたい`, `フォロバ 個人開発` |

결과는 아래처럼 링크를 지우고 계정·글 번호·시각·글만 뽑는다(URL이나 긴 영숫자가 그대로 나오면 도구가 막는다).

```js
await new Promise(r=>setTimeout(r,3000)); window.scrollBy(0,3000); await new Promise(r=>setTimeout(r,2500));
[...document.querySelectorAll('article[data-testid=tweet]')].map(a=>{const t=a.querySelector('time');
 const m=(t?.closest('a')?.getAttribute('href')||'').match(/^\/([^/]+)\/status\/(\d+)/);
 return [m?.[1], m?.[2], t?.getAttribute('datetime')?.slice(5,16),
  (a.querySelector('[data-testid=tweetText]')?.innerText||'').replace(/https?:\S+/g,'').replace(/\n+/g,' ').slice(0,110)].join(' | ')}).join('\n')
```

이틀이 넘은 글은 웬만하면 뺀다.

## 1. 홍보: 앱을 소개할 만한 글

- **링크 넣는 글.** 일기·기분 기록이 안 이어진다면서 휴대폰·앱·메모를 말한 글, 앱을 써 봤는데 안 맞았다는 글, 짧게라도 쓰고 싶다는 글.
- **링크 없이 공감만.** 종이 수첩·5년 일기를 좋아하는 사람, 육아 수첩처럼 종이가 핵심인 글, 옛 일기를 다시 읽은 이야기, 일기를 시작하기로 한 사람. 우리가 일기 앱을 만든다고 말하는 것까지는 괜찮다.
- 꼴(링크 답글): 공감 한 줄 → "저도 작심삼일이라 기분을 골라 몇 줄만 쓰는 일기 앱을 만들었다" → 그 사람 상황에 맞는 한 줄 → `よかったら🙏` → 줄 바꿔 `「1日1日記」sjunh812.pages.dev/ja/1day1diary/`.
- 라디오·방송의 질문 글에는 앱 이름·링크 없이 방송 태그를 달아 답한다.

## 2. 맞팔: 답글 달고 팔로우

- **고르는 계정.** 최근 글이 있는 개인 개발자, 수첩·일기 좋아하는 사람, 맞팔을 밝힌 사람. 팔로워가 수만인 계정, 기업, 봇처럼 같은 글만 올리는 계정, 암호화폐·부업 홍보 계정은 뺀다.
- **답글.** 그 글의 내용(새 앱, 업데이트, 수첩 사진 등)에 맞춰 축하나 공감을 한다. "저도 한국에서 개인으로 앱을 만들고 있어요" 정도의 자기소개는 괜찮다. 앱 이름·링크는 넣지 않는다.
- 공개·업데이트 글이면 리포스트도 해도 된다. 그 밖은 하지 않는다.
- 답글을 올린 뒤 프로필에서 팔로우를 누르고 `-unfollow`로 바뀌었는지 본다. 반영이 안 되면 몇 시간 뒤 다시 누른다(2026-12-01에 있었다).

## 3. 추천: 일기 앱 추천을 구하는 글

일기 앱을 찾거나 추천해 달라는 글에는 **대놓고** 앱을 소개한다. 매번 찾고, 찾으면 링크 답글 한도보다 먼저 쓴다.

- 그 사람이 말한 조건(간단한 것, 귀여운 것, 사진, 잠금, 무료, 기분 기록 등)에 우리 앱이 맞는 것만 짚는다. 맞지 않는 조건은 맞는 척하지 않는다.
- 꼴: `個人で日記アプリを作っています！` → 조건에 맞는 점 한두 줄 → `よかったら試してみてください🙏` → 줄 바꿔 `「1日1日記」sjunh812.pages.dev/ja/1day1diary/`.
- 그 글에 이미 우리가 답했으면 다시 달지 않는다. 답글이 막혔으면 기록에만 남긴다.
- 찾지 못했으면 "추천을 구하는 글은 없었다"고 그대로 알린다.

## 올리기

글자 수는 가나·한자 2, 링크 23으로 세어 280 안에 든다. 글 화면으로 가서 아래로 붙여 넣고, 넣은 글이 초안과 같을 때만 올린다.

```js
const text = "<초안>";
const w = ms => new Promise(r => setTimeout(r, ms));
await w(2000);
const box = document.querySelector('[data-testid=tweetTextarea_0]');
box.focus(); box.click(); await w(500);
const dt = new DataTransfer(); dt.setData('text/plain', text);
box.dispatchEvent(new ClipboardEvent('paste', {clipboardData: dt, bubbles: true, cancelable: true}));
await w(800);
const got = box.innerText.trim();
let out = {same: got.replace(/\s/g,'') === text.replace(/\s/g,'')};
if (out.same) {
  document.querySelector('[data-testid=tweetButtonInline]').click(); await w(4500);
  out.replied = [...document.querySelectorAll('article[data-testid=tweet]')].some(a => a.innerText.includes(text.slice(0, 12)));
}
out
```

- `same`이 거짓이면 올리지 않고 상자를 비운 뒤 다시 한다.
- 팔로우는 프로필에서 `[data-testid=placementTracking] [data-testid$="-follow"]`를 누른다.
- 여러 글은 `browser_batch`로 navigate와 위 스크립트를 짝지어 한 번에 보낸다.

## 마무리

1. 표로 알린다: 계정, 원래 글 뜻, 쓴 답글 뜻, 링크 여부, 팔로우 여부. 뺀 글과 까닭도 한 줄씩.
2. `docs/marketing-posts.md` "X 답글·팔로우 기록" 표(날짜 | 답글 | 리포스트 | 팔로우)에 한 줄을 더한다.
3. `docs(release): 일본 X …` 커밋을 최신 `develop` 위로 rebase해 origin과 gitlab에 푸시하고 `gh run watch`로 CI를 본다. 이미 푸시한 커밋은 amend하지 않는다.
