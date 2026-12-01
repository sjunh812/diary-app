# 계획: Plus 월 구독과 요금제 고르기

**스펙**: [spec.md](spec.md) · **브랜치**: `feat/plus-monthly` · **작성**: 2026-11-30

## 요약

Plus에 월 구독(`plus_monthly`, 1,900원)을 더하고, 결제 화면에 연·월을 고르는 줄을 둔다. 연이 기본이고 절약 꼬리표를 단다. 관리 화면은 이용 중인 요금제를 보이고 월 구독자에게 연으로 바꾸기를 준다. 새 라이브러리 없이 지금 RevenueCat 감싸기(`StoreClient`)를 넓힌다.

## 기술 맥락

CLAUDE.md 아키텍처 그대로. 결제는 `StoreBilling`이 정하고, Android `Billing.kt`, iOS `IosBilling.kt`가 RevenueCat을 `StoreClient`로 감싼다. 키가 없는 빌드는 결제 없는 무료 앱(그대로).

## 코드 자리

| 자리 | 무엇 |
| --- | --- |
| `shared/core/model/...` `ProductId` | `PLUS_MONTHLY` 추가 |
| `shared/core/data/.../PlanRepository.kt` `StoreIds` | `PLUS_MONTHLY_PRODUCT = "plus_monthly"`, `productOf` |
| `shared/core/data/.../StoreBilling.kt` | `StoreAnswer.plusProduct`(지금 Plus를 연 상품 기본 ID), `purchase(storeId, replacing)` |
| `shared/app/src/androidMain/.../billing/Billing.kt`, `shared/app/src/iosMain/.../billing/IosBilling.kt` | 권한의 상품 ID를 `plusProduct`로, Android는 `replacing`이 있으면 RevenueCat 구독 바꾸기(`GoogleProductChangeInfo`), iOS는 같은 구독 그룹이라 그냥 산다 |
| `shared/feature/plus/.../PlusViewModel.kt`(지금 결제 화면 모델) | 두 요금제 가격, 고른 요금제, 절약 비율(정수로 내림) |
| `shared/feature/plus/.../PlusScreen.kt` | `PaywallBuy`에 요금제 줄 둘, 버튼·고지 문구가 고른 요금제를 따름. `PlusManageScreen` 요금 줄과 연으로 바꾸기 |
| 문자열 | `shared/feature/plus/.../values*/strings.xml` 여덟 언어 |
| 프리뷰 | `shared/feature/plus/.../preview/` 두 요금제·하나만·월 구독 관리 |

## Constitution Check

| 원칙 | 지키는 자리 |
| --- | --- |
| I 기록 | 저장 형식 그대로. 구독이 끝나도 일기·사진 그대로(지금 규칙) |
| II 개인정보 | 결제는 스토어·RevenueCat만. 통계에 금액 없음 |
| III 무료·광고 | 혜택·광고 자리 그대로. 결제 화면은 닫기 쉬움 |
| IV 서버 | 서버 없음 |
| V 심플 | 요금제 줄은 디자인 시스템 고르기 부품으로. 강조는 그림·결제 버튼·고른 표시 |
| VI 기기 | 폰·태블릿 결제 화면 같은 규칙, 두 플랫폼 같은 동작 |

## 시험

- `commonTest`: 절약 비율 계산(정수 내림, 가격을 못 받은 경우), 요금제 하나만 오는 경우, 고른 요금제에 맞는 상품으로 구매, 월 구독자의 연 바꾸기가 `replacing`을 넘김, `plusProduct`로 관리 화면 요금 줄.
- `iosTest`: 요금제 줄을 눌러 고르기, 버튼 문구 바뀜, 큰 글자.
- 기기: 샌드박스(사용자가 결제 확인) — iOS `PurchaseFlow`, Android 내부 테스트 트랙.

## 사용자가 할 일

- Play Console: 구독 `plus_monthly`(기본 요금제 `monthly`, 1,900원), App Store Connect: `plus_monthly`를 `plus_yearly`와 같은 구독 그룹에, RevenueCat: Plus 권한에 붙이고 오퍼링에 월 패키지.

## 정한 것

- 요금제 배치는 가로 두 칸(2026-11-30 프로토타입 확정, `prototype.md`). 열린 결정 없음.
