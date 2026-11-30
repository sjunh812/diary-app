package org.sjhstudio.diary.feature.plus

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Price
import org.sjhstudio.diary.core.model.ProductId
import org.sjhstudio.diary.core.model.StoreProduct
import org.sjhstudio.diary.feature.plus.resources.Res
import org.sjhstudio.diary.feature.plus.resources.plus_check_ads
import org.sjhstudio.diary.feature.plus.resources.plus_checklist_title
import org.sjhstudio.diary.feature.plus.resources.plus_coming
import org.sjhstudio.diary.feature.plus.resources.plus_format_title
import org.sjhstudio.diary.feature.plus.resources.plus_mood_theme_title
import org.sjhstudio.diary.feature.plus.resources.plus_new_tag
import org.sjhstudio.diary.feature.plus.resources.plus_notice_monthly
import org.sjhstudio.diary.feature.plus.resources.plus_plan_monthly
import org.sjhstudio.diary.feature.plus.resources.plus_plan_yearly
import org.sjhstudio.diary.feature.plus.resources.plus_save
import org.sjhstudio.diary.feature.plus.resources.plus_see_all
import org.sjhstudio.diary.feature.plus.resources.plus_start_price
import org.sjhstudio.diary.feature.plus.resources.plus_start_price_monthly
import org.sjhstudio.diary.feature.plus.resources.price_krw

// 결제 화면: 혜택 체크 목록, 누르고 들어온 혜택 한 줄, 1년·1개월 고르기
@OptIn(ExperimentalTestApi::class)
class PaywallBenefitsUiTest {
    private fun text(res: StringResource, vararg args: Any) = runBlocking { getString(res, *args) }

    private fun won(value: Long) = Price("₩$value", value * 1_000_000, "KRW")

    private val both = listOf(StoreProduct(ProductId.PLUS_YEARLY, won(14_900)), StoreProduct(ProductId.PLUS_MONTHLY, won(1_900)))

    private fun run(
        from: PlusBenefit? = null,
        newBenefits: Set<PlusBenefit> = emptySet(),
        products: List<StoreProduct> = both,
        check: ComposeUiTest.(MutableList<Unit>) -> Unit
    ) = runComposeUiTest {
        val seeAll = mutableListOf<Unit>()
        setContent {
            var selected by remember { mutableStateOf(PlusUiState().selected) }
            DiaryTheme(darkTheme = false) {
                PaywallScreen(
                    PlusUiState(products = products, loading = false, selected = selected),
                    adFreeOwned = false,
                    onClose = {},
                    onRestore = {},
                    onRetry = {},
                    onSelect = { selected = it },
                    onBuy = {},
                    from = from,
                    newBenefits = newBenefits,
                    onSeeAll = { seeAll += Unit }
                )
            }
        }
        waitForIdle()
        check(seeAll)
    }

    @Test
    fun core_benefits_are_a_checklist_without_other_benefits() = run {
        onNodeWithText(text(Res.string.plus_check_ads)).assertIsDisplayed()
        // 업데이트 안내는 결제 화면에 두지 않음(관리 화면에만)
        onNodeWithText(text(Res.string.plus_coming)).assertDoesNotExist()
        onNodeWithText(text(Res.string.plus_checklist_title)).assertDoesNotExist()
        onNodeWithText(text(Res.string.plus_format_title)).assertDoesNotExist()
    }

    @Test
    fun formatting_entry_shows_only_that_benefit() = run(from = PlusBenefit.LIST_FORMATTING) {
        onNodeWithText(text(Res.string.plus_format_title)).assertIsDisplayed()
        onNodeWithText(text(Res.string.plus_checklist_title)).assertDoesNotExist()
    }

    @Test
    fun see_all_opens_the_sheet() = run { seeAll ->
        onNodeWithText(text(Res.string.plus_see_all)).performClick()
        waitForIdle()
        assertEquals(1, seeAll.size)
    }

    @Test
    fun a_new_benefit_entry_shows_the_new_tag() = run(from = PlusBenefit.MOOD_THEME, newBenefits = setOf(PlusBenefit.MOOD_THEME)) {
        onNodeWithText(text(Res.string.plus_mood_theme_title)).assertIsDisplayed()
        onNodeWithText(text(Res.string.plus_new_tag)).assertIsDisplayed()
    }

    @Test
    fun an_older_benefit_has_no_new_tag() = run(from = PlusBenefit.LIST_FORMATTING, newBenefits = setOf(PlusBenefit.MOOD_THEME)) {
        onNodeWithText(text(Res.string.plus_new_tag)).assertDoesNotExist()
    }

    @Test
    fun yearly_is_chosen_first_with_the_savings_tag() = run {
        onNodeWithText(text(Res.string.plus_save, 34)).assertIsDisplayed()
        onNodeWithText(text(Res.string.plus_start_price, text(Res.string.price_krw, "14,900"))).assertIsDisplayed()
    }

    @Test
    fun picking_monthly_changes_the_button_and_the_renewal_notice() = run {
        onNodeWithText(text(Res.string.plus_plan_monthly)).performClick()
        waitForIdle()
        onNodeWithText(text(Res.string.plus_start_price_monthly, text(Res.string.price_krw, "1,900"))).assertIsDisplayed()
        onNodeWithText(text(Res.string.plus_notice_monthly)).assertIsDisplayed()
    }

    @Test
    fun only_yearly_from_the_store_shows_no_plan_cards() = run(products = both.take(1)) {
        onNodeWithText(text(Res.string.plus_plan_monthly)).assertDoesNotExist()
        onNodeWithText(text(Res.string.plus_plan_yearly)).assertDoesNotExist()
        onNodeWithText(text(Res.string.plus_start_price, text(Res.string.price_krw, "14,900"))).assertIsDisplayed()
    }
}
