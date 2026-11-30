# 작업: Plus 월 구독과 요금제 고르기

**스펙**: [spec.md](spec.md) · **계획**: [plan.md](plan.md)

## 준비

- [x] T001 Figma "프로토타입 · 시안" "프로토타입 · 월 구독": 결제 화면(연 고름·월 고름·요금제 하나만·다크·태블릿), 관리 화면(월·연). 요금제 줄 배치 시안. `prototype.md`. 사용자 확정
- [x] T002 Figma "화면" "3 Plus와 광고"의 P1 결제 화면·P4 Plus 관리(라이트·다크·태블릿)와 상태 "P1 상태 · 1개월 고름", "P4 상태 · 월 구독", `docs/design.md` 결제 화면 규칙
- [x] T003 디자인 점검 `design-review.md`

## US1·US3 결제 화면과 결제 (P1)

- [x] T010 `ProductId.PLUS_MONTHLY`, `StoreIds.PLUS_MONTHLY_PRODUCT`
- [x] T011 `StoreAnswer.plusProduct`, `StoreClient.purchase(storeId, replacing)`와 Android·iOS 구현
- [x] T012 결제 화면 모델: 두 가격, 고른 요금제, 절약 비율, 시험
- [x] T013 `PlusScreen.kt` 배지 묶음(떠다니는 아이콘 Compose 애니메이션, 동작 줄이기), 체크 목록, 요금제 가로 두 칸, 버튼·고지 문구, 문자열 여덟 언어, 프리뷰, iOS 화면 시험

## US2 관리 화면 (P2)

- [x] T020 요금 줄을 이용 중인 요금제로, 월 구독자에게 연으로 바꾸기, 시험

## 마무리

- [x] T030 `docs/business.md`(월 구독 지금 판매), `docs/release.md`(상품 등록 순서), `docs/DECISIONS.md`
- [ ] T031 샌드박스 결제 확인(사용자 확인), 셀프 리뷰, PR
