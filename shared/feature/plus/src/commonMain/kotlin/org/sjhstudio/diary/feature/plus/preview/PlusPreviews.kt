package org.sjhstudio.diary.feature.plus.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Price
import org.sjhstudio.diary.core.model.ProductId
import org.sjhstudio.diary.core.model.StoreProduct
import org.sjhstudio.diary.feature.plus.AdFreeSheetContent
import org.sjhstudio.diary.feature.plus.AllBenefitsSheet
import org.sjhstudio.diary.feature.plus.PaywallScreen
import org.sjhstudio.diary.feature.plus.PlusBenefit
import org.sjhstudio.diary.feature.plus.PlusManageScreen
import org.sjhstudio.diary.feature.plus.PlusMessage
import org.sjhstudio.diary.feature.plus.PlusUiState

/** 스토어가 1년·1개월을 모두 준 결제 화면 */
private val Priced = PlusUiState(
    products = listOf(
        StoreProduct(ProductId.AD_FREE, won("9,900", 9_900)),
        StoreProduct(ProductId.PLUS_YEARLY, won("14,900", 14_900).copy(perMonth = Price("₩1,242", 1_241_666_666, "KRW"))),
        StoreProduct(ProductId.PLUS_MONTHLY, won("1,900", 1_900))
    ),
    loading = false
)

@Composable
private fun Paywall(state: PlusUiState, from: PlusBenefit? = null, newBenefits: Set<PlusBenefit> = emptySet()) =
    PaywallScreen(state, adFreeOwned = false, onClose = {
    }, onRestore = {}, onRetry = {}, onSelect = {}, onBuy = {}, from = from, newBenefits = newBenefits)

@Preview(name = "결제 화면 · 1년 고름", locale = "ko")
@Composable
private fun PaywallLight() = DiaryTheme(darkTheme = false) { Paywall(Priced) }

@Preview(name = "결제 화면 · 다크", locale = "ko")
@Composable
private fun PaywallDark() = DiaryTheme(darkTheme = true) { Paywall(Priced) }

@Preview(name = "결제 화면 · 1개월 고름", locale = "ko")
@Composable
private fun PaywallMonthly() = DiaryTheme(darkTheme = false) { Paywall(Priced.copy(selected = ProductId.PLUS_MONTHLY)) }

@Preview(name = "결제 화면 · 1년만 옴", locale = "ko")
@Composable
private fun PaywallYearlyOnly() = DiaryTheme(darkTheme = false) {
    Paywall(Priced.copy(products = Priced.products.filter { it.id != ProductId.PLUS_MONTHLY }))
}

@Preview(name = "결제 화면 · 가격 없음", locale = "ko")
@Composable
private fun PaywallNoStoreLight() = DiaryTheme(darkTheme = false) { Paywall(PlusUiState(loading = false)) }

@Preview(name = "결제 화면 · 가격 읽는 중", locale = "ko")
@Composable
private fun PaywallLoadingLight() = DiaryTheme(darkTheme = false) { Paywall(PlusUiState()) }

@Preview(name = "결제 화면 · 넓은 화면", locale = "ko", widthDp = 1194, heightDp = 834)
@Composable
private fun PaywallWide() = DiaryTheme(darkTheme = false) { Paywall(Priced) }

@Preview(name = "결제 화면 · 서식 그대로 보기에서 옴", locale = "ko")
@Composable
private fun PaywallFromFormatting() = DiaryTheme(darkTheme = false) { Paywall(Priced, from = PlusBenefit.LIST_FORMATTING) }

@Preview(name = "결제 화면 · 새 기능 기분 테마에서 옴", locale = "ko")
@Composable
private fun PaywallFromNewMoodTheme() = DiaryTheme(darkTheme = false) {
    Paywall(Priced, from = PlusBenefit.MOOD_THEME, newBenefits = setOf(PlusBenefit.MOOD_THEME))
}

@Preview(name = "구독 관리 · 1년", locale = "ko")
@Composable
private fun ManageLight() = DiaryTheme(darkTheme = false) { PlusManageScreen(Priced, ProductId.PLUS_YEARLY, {}, {}) }

@Preview(name = "구독 관리 · 1년 · 다크", locale = "ko")
@Composable
private fun ManageDark() = DiaryTheme(darkTheme = true) { PlusManageScreen(Priced, ProductId.PLUS_YEARLY, {}, {}) }

@Preview(name = "구독 관리 · 월 구독", locale = "ko")
@Composable
private fun ManageMonthly() = DiaryTheme(darkTheme = false) { PlusManageScreen(Priced, ProductId.PLUS_MONTHLY, {}, {}) }

@Preview(name = "구독 관리 · 월 구독 · 다크", locale = "ko")
@Composable
private fun ManageMonthlyDark() = DiaryTheme(darkTheme = true) { PlusManageScreen(Priced, ProductId.PLUS_MONTHLY, {}, {}) }

@Preview(name = "구독 관리 · 넓은 화면", locale = "ko", widthDp = 1194, heightDp = 834)
@Composable
private fun ManageWide() = DiaryTheme(darkTheme = false) { PlusManageScreen(Priced, ProductId.PLUS_YEARLY, {}, {}) }

private val AdFreePriced = PlusUiState(products = listOf(StoreProduct(ProductId.AD_FREE, won("9,900", 9_900))), loading = false)

@Preview(name = "모든 혜택 시트", locale = "ko")
@Composable
private fun AllBenefitsLight() = DiaryTheme(darkTheme = false) {
    AllBenefitsSheet(onDismiss = {}, newBenefits = setOf(PlusBenefit.MOOD_THEME))
}

@Preview(name = "모든 혜택 시트 · 다크", locale = "ko")
@Composable
private fun AllBenefitsDark() = DiaryTheme(darkTheme = true) {
    AllBenefitsSheet(onDismiss = {}, newBenefits = setOf(PlusBenefit.MOOD_THEME))
}

@Preview(name = "광고 제거 시트", locale = "ko")
@Composable
private fun AdFreeLight() = DiaryTheme(darkTheme = false) { AdFreeSheetContent(AdFreePriced, {}, {}, {}, {}) }

@Preview(name = "광고 제거 시트 · 다크", locale = "ko")
@Composable
private fun AdFreeDark() = DiaryTheme(darkTheme = true) { AdFreeSheetContent(AdFreePriced, {}, {}, {}, {}) }

@Preview(name = "광고 제거 시트 · 가격 없음", locale = "ko")
@Composable
private fun AdFreeNoPrice() = DiaryTheme(darkTheme = false) { AdFreeSheetContent(PlusUiState(loading = false), {}, {}, {}, {}) }

@Preview(name = "광고 제거 시트 · 결제 실패", locale = "ko")
@Composable
private fun AdFreeFailed() = DiaryTheme(darkTheme = false) {
    AdFreeSheetContent(AdFreePriced.copy(adFreeNotice = PlusMessage.Failed), {}, {}, {})
}

@Preview(name = "광고 제거 시트 · 결제 승인 기다림", locale = "ko")
@Composable
private fun AdFreePending() = DiaryTheme(darkTheme = false) {
    AdFreeSheetContent(AdFreePriced.copy(adFreeNotice = PlusMessage.Pending), {}, {}, {})
}

/** 스토어가 주는 원화 가격 */
private fun won(text: String, value: Long) = Price("₩$text", value * 1_000_000, "KRW")
