package org.sjhstudio.diary.core.model

/** 요금제에 따라 달라지는 것(`docs/business.md`). 쓰던 기능은 어느 요금제든 그대로(헌법 III) */
enum class Plan(
    val showsAds: Boolean,
    val photoLimit: Int,
    val advancedStats: Boolean,
    val checklist: Boolean,
    /** 홈 목록 미리보기에 서식까지 그림 */
    val listFormatting: Boolean,
    /** 테마 색을 직접 고름 */
    val customTheme: Boolean,
    /** Plus 기분 테마 */
    val moodThemes: Boolean
) {
    FREE(
        showsAds = true,
        photoLimit = PhotoLimit.FREE,
        advancedStats = false,
        checklist = false,
        listFormatting = false,
        customTheme = false,
        moodThemes = false
    ),
    AD_FREE(
        showsAds = false,
        photoLimit = PhotoLimit.FREE,
        advancedStats = false,
        checklist = false,
        listFormatting = false,
        customTheme = false,
        moodThemes = false
    ),
    PLUS(
        showsAds = false,
        photoLimit = PhotoLimit.PLUS,
        advancedStats = true,
        checklist = true,
        listFormatting = true,
        customTheme = true,
        moodThemes = true
    );

    /** 이 요금제에 [product]의 혜택이 들어 있음. Plus는 광고 제거도 포함 */
    fun includes(product: ProductId): Boolean = when (product) {
        ProductId.AD_FREE -> this != FREE
        ProductId.PLUS_YEARLY, ProductId.PLUS_MONTHLY -> this == PLUS
    }
}

/** 파는 상품. Plus 연·월은 같은 Plus 권한을 엶 */
enum class ProductId { AD_FREE, PLUS_YEARLY, PLUS_MONTHLY }

/** 스토어에서 받은 상품 */
data class StoreProduct(val id: ProductId, val price: Price)

/**
 * 스토어 가격. [formatted]는 스토어가 기기 지역에 맞춰 준 글자
 * 금액은 스토어 값 그대로 쓰고, 원화만 화면에서 "14,900원" 꼴로 보임
 * [perMonth]는 구독을 한 달로 나눈 값(스토어 계산). 평생 상품은 null
 */
data class Price(val formatted: String, val amountMicros: Long, val currencyCode: String, val perMonth: Price? = null)

/**
 * [NOTHING]은 복원할 구매가 없음. 스토어에 닿지 못한 [FAILED]와 다름
 * [PENDING]은 결제 승인 대기 중이고, 승인되면 혜택이 저절로 켜짐
 */
enum class PurchaseResult { DONE, CANCELLED, NOTHING, FAILED, PENDING }
