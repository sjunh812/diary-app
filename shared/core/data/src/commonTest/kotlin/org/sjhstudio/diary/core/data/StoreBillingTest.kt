package org.sjhstudio.diary.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.model.Price
import org.sjhstudio.diary.core.model.ProductId
import org.sjhstudio.diary.core.model.PurchaseResult
import org.sjhstudio.diary.core.model.StoreProduct

// 결제 뒤에 켜져야 할 것이 켜지는지, 실패·취소·대기·복원에서 돈과 요금제가 맞는지 봄
// 스토어는 가짜로 두고 우리 판단만 시험
@OptIn(ExperimentalCoroutinesApi::class)
class StoreBillingTest {
    private val stored = ArrayList<Plan>()

    private class FakeStore : StoreClient {
        var owned: Set<String> = emptySet()
        var accountOwned: Set<String> = emptySet()
        var failNext: StoreFailure.Reason? = null
        var offline = false
        var syncs = 0
        var expiresAt: Instant? = null
        var answeredAt: Instant? = null
        var entitlementCalls = 0

        /** 있으면 확인 답이 이것이 열릴 때까지 오지 않음(느린 망) */
        var entitlementGate: CompletableDeferred<Unit>? = null
        var syncFailure: StoreFailure.Reason? = null

        /** 실패까지 센 구매 가져오기 요청. iOS는 요청마다 로그인 창을 띄움 */
        var syncAsks = 0

        /** 열리기 전까지 구매 가져오기가 답하지 않음(로그인 창이 떠 있는 동안) */
        var syncGate: CompletableDeferred<Unit>? = null
        val bought = ArrayList<String>()

        /** 참이면 결제는 끝나도 권한이 켜지지 않음(상품과 권한 연결이 빠진 경우) */
        var grantsNothing = false

        /** Plus 권한을 연 상품과 결제 때 넘긴 바꿀 구독 */
        var plusFrom: String? = null
        val replacing = mutableListOf<String?>()

        fun answer() = StoreAnswer(owned, expiresAt, answeredAt, plusProduct = plusFrom.takeIf { StoreIds.PLUS_ENTITLEMENT in owned })

        private fun check() {
            if (offline) throw StoreFailure(StoreFailure.Reason.OTHER)
        }

        override suspend fun entitlements(): StoreAnswer {
            check()
            entitlementCalls++
            // 보낸 순간의 답. 늦게 와도 그때 상태
            val answer = answer()
            entitlementGate?.await()
            return answer
        }

        override suspend fun sync(): StoreAnswer {
            check()
            syncAsks++
            syncGate?.await()
            syncFailure?.let { throw StoreFailure(it) }
            syncs++
            owned = owned + accountOwned
            return answer()
        }

        override suspend fun prices(storeIds: List<String>): Map<String, Price> {
            check()
            return mapOf(
                StoreIds.AD_FREE_PRODUCT to won("3,300", 3_300),
                StoreIds.PLUS_PRODUCT to won("12,000", 12_000),
                StoreIds.PLUS_MONTHLY_PRODUCT to won("1,500", 1_500)
            ).filterKeys {
                it in
                    storeIds
            }
        }

        override suspend fun purchase(storeId: String, replacing: String?): StoreAnswer {
            check()
            failNext?.let {
                failNext = null
                throw StoreFailure(it)
            }
            bought += storeId
            this.replacing += replacing
            if (grantsNothing) return answer()
            val plus = storeId != StoreIds.AD_FREE_PRODUCT
            if (plus) plusFrom = storeId
            owned = owned + if (plus) StoreIds.PLUS_ENTITLEMENT else StoreIds.AD_FREE_ENTITLEMENT
            return answer()
        }

        override suspend fun restore(): StoreAnswer {
            failNext?.let {
                failNext = null
                throw StoreFailure(it)
            }
            return sync()
        }
    }

    private val store = FakeStore()

    /** 앱이 앞으로 옴(켤 때 포함) */
    private val foregrounds = Channel<Unit>(Channel.UNLIMITED)

    private fun TestScope.billing(saved: Plan? = Plan.FREE): StoreBilling {
        val clock =
            object : Clock {
                override fun now() = Instant.fromEpochMilliseconds(testScheduler.currentTime)
            }
        return StoreBilling(store, saved?.let(::SavedPlan), "manage", backgroundScope, clock) { stored += it.plan }
    }

    /** 앱처럼 앞으로 옴을 듣는 결제 */
    private fun TestScope.following(saved: Plan? = Plan.FREE): StoreBilling = billing(saved).also { billing ->
        backgroundScope.launch { billing.follow(foregrounds.receiveAsFlow()) }
    }

    private fun TestScope.cameForward() {
        foregrounds.trySend(Unit)
        runCurrent()
    }

    @Test
    fun buying_ad_free_turns_it_on_and_remembers_it() = runTest {
        val billing = billing()
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.AD_FREE))
        assertEquals(Plan.AD_FREE, billing.plan.value)
        assertEquals(listOf(StoreIds.AD_FREE_PRODUCT), store.bought)
        assertEquals(Plan.AD_FREE, stored.last())
    }

    @Test
    fun buying_plus_asks_the_store_for_the_plus_product() = runTest {
        val billing = billing()
        billing.buy(ProductId.PLUS_YEARLY)
        assertEquals(listOf(StoreIds.PLUS_PRODUCT), store.bought)
        assertEquals(Plan.PLUS, billing.plan.value)
    }

    /** 결제가 끝나도 혜택이 켜지지 않으면 성공으로 닫지 않고 실패 안내로 [구매 복원]을 알림 */
    @Test
    fun a_purchase_that_turns_nothing_on_is_not_called_done() = runTest {
        val billing = billing()
        store.grantsNothing = true
        assertEquals(PurchaseResult.FAILED, billing.buy(ProductId.AD_FREE))
        assertEquals(Plan.FREE, billing.plan.value)
    }

    @Test
    fun cancelling_changes_nothing() = runTest {
        val billing = billing()
        store.failNext = StoreFailure.Reason.CANCELLED
        assertEquals(PurchaseResult.CANCELLED, billing.buy(ProductId.AD_FREE))
        assertEquals(Plan.FREE, billing.plan.value)
        assertTrue(stored.isEmpty())
    }

    @Test
    fun a_pending_payment_does_not_turn_anything_on_yet() = runTest {
        val billing = billing()
        store.failNext = StoreFailure.Reason.PENDING
        assertEquals(PurchaseResult.PENDING, billing.buy(ProductId.PLUS_YEARLY))
        assertEquals(Plan.FREE, billing.plan.value)
    }

    @Test
    fun a_failed_payment_says_failed_and_keeps_the_plan() = runTest {
        val billing = billing(Plan.AD_FREE)
        store.failNext = StoreFailure.Reason.OTHER
        assertEquals(PurchaseResult.FAILED, billing.buy(ProductId.PLUS_YEARLY))
        assertEquals(Plan.AD_FREE, billing.plan.value)
    }

    @Test
    fun buying_again_after_reinstall_restores_instead_of_charging_twice() = runTest {
        val billing = billing(null)
        store.accountOwned = setOf(StoreIds.AD_FREE_ENTITLEMENT)
        store.failNext = StoreFailure.Reason.ALREADY_OWNED
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.AD_FREE))
        assertTrue(store.bought.isEmpty())
        assertEquals(Plan.AD_FREE, billing.plan.value)
    }

    @Test
    fun already_owned_but_nothing_to_restore_is_a_failure() = runTest {
        val billing = billing()
        store.failNext = StoreFailure.Reason.ALREADY_OWNED
        assertEquals(PurchaseResult.FAILED, billing.buy(ProductId.AD_FREE))
        assertEquals(Plan.FREE, billing.plan.value)
    }

    @Test
    fun restore_with_nothing_bought_says_nothing() = runTest {
        val billing = billing()
        assertEquals(PurchaseResult.NOTHING, billing.restore())
        assertEquals(Plan.FREE, billing.plan.value)
    }

    @Test
    fun restore_brings_back_plus_bought_on_another_phone() = runTest {
        val billing = billing()
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        assertEquals(PurchaseResult.DONE, billing.restore())
        assertEquals(Plan.PLUS, billing.plan.value)
    }

    /** iOS 복원은 Apple 계정 로그인 창을 띄울 수 있음. 닫으면 실패가 아니라 취소 */
    @Test
    fun closing_the_sign_in_during_restore_is_a_cancel() = runTest {
        val billing = billing(Plan.AD_FREE)
        store.failNext = StoreFailure.Reason.CANCELLED
        assertEquals(PurchaseResult.CANCELLED, billing.restore())
        assertEquals(Plan.AD_FREE, billing.plan.value)
    }

    @Test
    fun restore_offline_fails_and_keeps_the_plan() = runTest {
        val billing = billing(Plan.PLUS)
        store.offline = true
        assertEquals(PurchaseResult.FAILED, billing.restore())
        assertEquals(Plan.PLUS, billing.plan.value)
    }

    @Test
    fun a_reinstalled_buyer_is_unknown_until_the_sync_then_gets_plus() = runTest {
        val billing = following(null)
        assertFalse(billing.known.value)
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        cameForward()
        assertEquals(1, store.syncs)
        assertTrue(billing.known.value)
        assertEquals(Plan.PLUS, billing.plan.value)
    }

    @Test
    fun an_offline_launch_keeps_the_saved_plan() = runTest {
        val billing = billing(Plan.AD_FREE)
        store.offline = true
        billing.refresh()
        assertTrue(billing.known.value)
        assertEquals(Plan.AD_FREE, billing.plan.value)
    }

    @Test
    fun a_known_user_does_not_sync_on_every_launch() = runTest {
        following(Plan.FREE)
        cameForward()
        cameForward()
        assertEquals(0, store.syncAsks)
        assertEquals(2, store.entitlementCalls)
    }

    @Test
    fun a_refund_turns_the_plan_back_to_free() = runTest {
        val billing = billing(Plan.PLUS)
        billing.onUpdate(StoreAnswer(emptySet()))
        assertEquals(Plan.FREE, billing.plan.value)
        assertEquals(Plan.FREE, stored.last())
    }

    /** 앱을 켜 둔 채 구독이 끝나도 만료 시각에 다시 물어 무료로 돌아감 */
    @Test
    fun a_subscription_that_ends_while_the_app_is_open_turns_free() = runTest {
        val billing = billing(Plan.FREE)
        store.owned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.expiresAt = Instant.fromEpochMilliseconds(testScheduler.currentTime) + 60.seconds
        billing.refresh()
        assertEquals(Plan.PLUS, billing.plan.value)

        store.owned = emptySet()
        store.expiresAt = null
        advanceTimeBy(59.seconds)
        assertEquals(Plan.PLUS, billing.plan.value)
        advanceTimeBy(10.seconds)
        assertEquals(Plan.FREE, billing.plan.value)
    }

    /** 구매를 가져오지 못한 재설치 사용자는 무료로 정하지 않음. 광고가 산 사람에게 스치지 않게 */
    @Test
    fun a_reinstalled_buyer_whose_sync_fails_stays_unknown_and_tries_again_on_the_next_foreground() = runTest {
        val billing = following(null)
        store.syncFailure = StoreFailure.Reason.OTHER
        cameForward()
        assertFalse(billing.known.value)
        assertTrue(stored.isEmpty())

        store.syncFailure = null
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        cameForward()
        assertEquals(Plan.PLUS, billing.plan.value)
        assertTrue(billing.known.value)
    }

    /** iOS는 영수증이 없으면 로그인 창을 띄움. 닫으면 계정이 없다는 답이라 다시 묻지 않음 */
    @Test
    fun closing_the_sign_in_on_first_launch_settles_free_and_does_not_ask_again() = runTest {
        val billing = following(null)
        store.syncFailure = StoreFailure.Reason.CANCELLED
        cameForward()
        assertTrue(billing.known.value)
        assertEquals(Plan.FREE, billing.plan.value)
        assertEquals(Plan.FREE, stored.last())

        store.syncFailure = null
        cameForward()
        cameForward()
        assertEquals(1, store.syncAsks)
    }

    /** 로그인 창이 떠 있는 동안 앞으로 옴과 스토어 알림이 더 와도 창은 한 번 */
    @Test
    fun foregrounds_and_store_updates_while_signing_in_ask_the_store_account_once() = runTest {
        val billing = following(null)
        val gate = CompletableDeferred<Unit>()
        store.syncGate = gate
        store.syncFailure = StoreFailure.Reason.CANCELLED
        cameForward()
        cameForward()
        cameForward()
        billing.onUpdate(StoreAnswer(emptySet()))
        gate.complete(Unit)
        runCurrent()
        assertEquals(1, store.syncAsks)
        assertTrue(billing.known.value)
        assertEquals(Plan.FREE, billing.plan.value)
    }

    /** 가져오는 동안 온 빈 답은 가져오기 전 답이라 가져온 Plus를 덮지 않음 */
    @Test
    fun a_reinstalled_buyer_keeps_plus_when_empty_answers_arrive_while_signing_in() = runTest {
        val billing = following(null)
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        val gate = CompletableDeferred<Unit>()
        store.syncGate = gate
        cameForward()
        billing.onUpdate(StoreAnswer(emptySet()))
        cameForward()
        gate.complete(Unit)
        runCurrent()
        assertEquals(1, store.syncAsks)
        assertEquals(Plan.PLUS, billing.plan.value)
        assertEquals(Plan.PLUS, stored.last())
    }

    /** 스토어 알림은 요금제만 바꿈. 계정의 구매를 가져오지 않아 로그인 창을 띄우지 않음 */
    @Test
    fun a_store_update_alone_never_asks_the_store_account() = runTest {
        val billing = billing(null)
        billing.onUpdate(StoreAnswer(emptySet()))
        assertEquals(0, store.syncAsks)
        assertFalse(billing.known.value)
    }

    /** 켤 때 보낸 확인이 늦게 와도 그사이 산 광고 제거를 덮지 않음. 서버가 답한 시각으로 가림 */
    @Test
    fun a_late_answer_sent_before_a_purchase_does_not_undo_it() = runTest {
        val billing = billing(Plan.FREE)
        val gate = CompletableDeferred<Unit>()
        store.entitlementGate = gate
        store.answeredAt = Instant.parse("2026-11-21T00:00:00Z")
        val slow = launch { billing.refresh() }
        runCurrent()
        store.entitlementGate = null
        store.answeredAt = Instant.parse("2026-11-21T00:00:01Z")
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.AD_FREE))
        gate.complete(Unit)
        slow.join()
        assertEquals(Plan.AD_FREE, billing.plan.value)
        assertEquals(Plan.AD_FREE, stored.last())
    }

    /** 기기 시계가 빨라 만료 시각이 지난 것처럼 보여도 스토어를 거듭 부르지 않고 서버 시계로 잼 */
    @Test
    fun a_fast_device_clock_does_not_loop_and_waits_by_the_server_clock() = runTest {
        val billing = billing(Plan.FREE)
        val now = Instant.fromEpochMilliseconds(testScheduler.currentTime)
        store.owned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.answeredAt = now - 10.minutes
        store.expiresAt = now - 5.minutes
        billing.refresh()
        advanceTimeBy(4.minutes)
        assertEquals(1, store.entitlementCalls)
        store.owned = emptySet()
        advanceTimeBy(2.minutes)
        assertEquals(2, store.entitlementCalls)
        assertEquals(Plan.FREE, billing.plan.value)
    }

    /** 이미 지난 만료 시각을 서버가 아직 켜 두면 바로 다시 묻지 않고 앱이 앞으로 올 때 물음 */
    @Test
    fun an_expiry_already_past_waits_for_the_next_foreground() = runTest {
        val billing = billing(Plan.FREE)
        val now = Instant.fromEpochMilliseconds(testScheduler.currentTime)
        store.owned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.answeredAt = now
        store.expiresAt = now - 1.seconds
        billing.refresh()
        advanceTimeBy(1.days)
        assertEquals(1, store.entitlementCalls)
    }

    /** 평생 상품만 있으면 다시 물을 때가 없음 */
    @Test
    fun ad_free_alone_never_schedules_a_check() = runTest {
        val billing = billing(Plan.FREE)
        store.owned = setOf(StoreIds.AD_FREE_ENTITLEMENT)
        billing.refresh()
        store.owned = emptySet()
        advanceTimeBy(365.days)
        assertEquals(Plan.AD_FREE, billing.plan.value)
    }

    @Test
    fun products_keep_store_prices_and_offline_shows_none() = runTest {
        val billing = billing()
        assertEquals(
            listOf(
                StoreProduct(ProductId.AD_FREE, won("3,300", 3_300)),
                StoreProduct(ProductId.PLUS_YEARLY, won("12,000", 12_000)),
                StoreProduct(ProductId.PLUS_MONTHLY, won("1,500", 1_500))
            ),
            billing.products()
        )
        store.offline = true
        assertTrue(billing.products().isEmpty())
    }

    @Test
    fun subscription_ids_lose_their_base_plan_suffix() {
        assertEquals("plus_yearly", StoreIds.baseOf("plus_yearly:yearly"))
        assertEquals("ad_free", StoreIds.baseOf("ad_free"))
    }

    @Test
    fun monthly_opens_plus_and_remembers_it_was_monthly() = runTest {
        val billing = billing()
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.PLUS_MONTHLY))
        assertEquals(Plan.PLUS, billing.plan.value)
        assertEquals(ProductId.PLUS_MONTHLY, billing.plusProduct.value)
        assertEquals(listOf<String?>(null), store.replacing)
    }

    @Test
    fun yearly_from_monthly_replaces_the_subscription_instead_of_buying_twice() = runTest {
        val billing = billing()
        billing.buy(ProductId.PLUS_MONTHLY)
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.PLUS_YEARLY))
        assertEquals(listOf(null, StoreIds.PLUS_MONTHLY_PRODUCT), store.replacing)
        assertEquals(ProductId.PLUS_YEARLY, billing.plusProduct.value)
    }

    @Test
    fun yearly_without_a_monthly_subscription_replaces_nothing() = runTest {
        val billing = billing()
        billing.buy(ProductId.PLUS_YEARLY)
        assertEquals(listOf<String?>(null), store.replacing)
        assertEquals(ProductId.PLUS_YEARLY, billing.plusProduct.value)
    }

    @Test
    fun ad_free_has_no_plus_product() = runTest {
        val billing = billing()
        billing.buy(ProductId.AD_FREE)
        assertEquals(null, billing.plusProduct.value)
    }

    @Test
    fun monthly_base_plan_suffix_maps_to_the_monthly_product() {
        assertEquals(ProductId.PLUS_MONTHLY, StoreIds.productIdOf("plus_monthly:monthly"))
        assertEquals(null, StoreIds.productIdOf("unknown"))
    }

    @Test
    fun saved_plus_learns_its_product_before_switching_to_yearly() = runTest {
        // 앱을 켠 직후. 요금제는 기기에 남은 Plus지만 월인지 1년인지는 아직 모름
        store.owned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.plusFrom = StoreIds.PLUS_MONTHLY_PRODUCT
        val billing = billing(saved = Plan.PLUS)
        assertEquals(null, billing.plusProduct.value)
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.PLUS_YEARLY))
        assertEquals(listOf<String?>(StoreIds.PLUS_MONTHLY_PRODUCT), store.replacing)
    }

    @Test
    fun yearly_is_not_bought_while_the_current_plus_product_stays_unknown() = runTest {
        val billing = billing(saved = Plan.PLUS)
        store.offline = true
        assertEquals(PurchaseResult.FAILED, billing.buy(ProductId.PLUS_YEARLY))
        assertTrue(store.replacing.isEmpty())
    }

    @Test
    fun fresh_install_finds_the_monthly_subscription_before_buying_yearly() = runTest {
        // 재설치 직후. 기기에 남은 요금제가 없고 계정에는 월 구독이 있음
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.plusFrom = StoreIds.PLUS_MONTHLY_PRODUCT
        val billing = billing(saved = null)
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.PLUS_YEARLY))
        assertEquals(listOf<String?>(StoreIds.PLUS_MONTHLY_PRODUCT), store.replacing)
    }

    @Test
    fun fresh_install_does_not_buy_plus_while_the_account_stays_unknown() = runTest {
        val billing = billing(saved = null)
        store.syncFailure = StoreFailure.Reason.OTHER
        assertEquals(PurchaseResult.FAILED, billing.buy(ProductId.PLUS_YEARLY))
        assertTrue(store.bought.isEmpty())
    }

    @Test
    fun fresh_install_yearly_subscriber_is_not_charged_again_for_monthly() = runTest {
        // 재설치 직후 요금제를 모르는 채 결제 화면에서 1개월을 고름. 계정에는 1년 구독이 있음
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.plusFrom = StoreIds.PLUS_PRODUCT
        val billing = billing(saved = null)
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.PLUS_MONTHLY))
        assertTrue(store.bought.isEmpty())
    }

    @Test
    fun plus_subscriber_is_not_charged_for_ad_free() = runTest {
        store.accountOwned = setOf(StoreIds.PLUS_ENTITLEMENT)
        store.plusFrom = StoreIds.PLUS_PRODUCT
        val billing = billing(saved = null)
        assertEquals(PurchaseResult.DONE, billing.buy(ProductId.AD_FREE))
        assertTrue(store.bought.isEmpty())
    }

    @Test
    fun switching_counts_as_done_only_when_the_store_shows_yearly() = runTest {
        val billing = billing()
        billing.buy(ProductId.PLUS_MONTHLY)
        store.grantsNothing = true
        assertEquals(PurchaseResult.FAILED, billing.buy(ProductId.PLUS_YEARLY))
        assertEquals(ProductId.PLUS_MONTHLY, billing.plusProduct.value)
    }
}

/** 스토어가 주는 원화 가격 */
private fun won(text: String, value: Long) = Price("₩$text", value * 1_000_000, "KRW")
