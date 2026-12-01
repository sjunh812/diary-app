package org.sjhstudio.diary.app.billing

import com.revenuecat.purchases.kmp.Purchases
import com.revenuecat.purchases.kmp.PurchasesConfiguration
import com.revenuecat.purchases.kmp.PurchasesDelegate
import com.revenuecat.purchases.kmp.ktx.awaitCustomerInfo
import com.revenuecat.purchases.kmp.ktx.awaitGetProducts
import com.revenuecat.purchases.kmp.ktx.awaitPurchase
import com.revenuecat.purchases.kmp.ktx.awaitRestore
import com.revenuecat.purchases.kmp.ktx.awaitSyncPurchases
import com.revenuecat.purchases.kmp.models.CacheFetchPolicy
import com.revenuecat.purchases.kmp.models.CustomerInfo
import com.revenuecat.purchases.kmp.models.PurchasesError
import com.revenuecat.purchases.kmp.models.PurchasesErrorCode
import com.revenuecat.purchases.kmp.models.PurchasesException
import com.revenuecat.purchases.kmp.models.PurchasesTransactionException
import com.revenuecat.purchases.kmp.models.StoreProduct
import com.revenuecat.purchases.kmp.models.StoreTransaction
import com.revenuecat.purchases.kmp.models.VerificationResult
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import org.sjhstudio.diary.core.data.FreePlanRepository
import org.sjhstudio.diary.core.data.NoPurchases
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.PurchaseRepository
import org.sjhstudio.diary.core.data.SavedPlan
import org.sjhstudio.diary.core.data.StoreAnswer
import org.sjhstudio.diary.core.data.StoreBilling
import org.sjhstudio.diary.core.data.StoreClient
import org.sjhstudio.diary.core.data.StoreFailure
import org.sjhstudio.diary.core.data.StoreIds
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.model.Price
import platform.Foundation.NSBundle
import platform.Foundation.NSUserDefaults

private const val MANAGE_URL = "https://apps.apple.com/account/subscriptions"
private const val PLAN_KEY = "last_plan"
private const val ANSWERED_KEY = "last_answered_at"
private const val KEY_INFO = "RevenueCatKey"

/** 요금제와 구매. 화면은 나뉜 두 인터페이스만 봄 */
internal class IosBilling(val plans: PlanRepository, val purchases: PurchaseRepository)

/**
 * 키 없이 만든 빌드는 구매가 없는 무료 앱
 * [scope]는 화면 스레드. 스토어가 알려 온 권한으로 요금제를 바꿈
 */
internal fun iosBilling(scope: CoroutineScope): IosBilling {
    val key = NSBundle.mainBundle.objectForInfoDictionaryKey(KEY_INFO) as? String
    if (key.isNullOrEmpty()) return IosBilling(FreePlanRepository(), NoPurchases())
    val defaults = NSUserDefaults.standardUserDefaults
    val saved =
        defaults.stringForKey(PLAN_KEY)
            ?.let { name -> Plan.entries.firstOrNull { it.name == name } }
            ?.let { plan ->
                SavedPlan(plan, defaults.doubleForKey(ANSWERED_KEY).toLong().takeIf { it > 0 }?.let(Instant::fromEpochMilliseconds))
            }
    Purchases.configure(PurchasesConfiguration(apiKey = key))
    val store =
        StoreBilling(RevenueCatClient, saved, MANAGE_URL, scope) { saving ->
            defaults.setObject(saving.plan.name, PLAN_KEY)
            // 밀리초는 Double로도 정확히 남음
            saving.answeredAt?.let { defaults.setDouble(it.toEpochMilliseconds().toDouble(), ANSWERED_KEY) }
                ?: defaults.removeObjectForKey(ANSWERED_KEY)
        }
    Purchases.sharedInstance.delegate =
        object : PurchasesDelegate {
            override fun onCustomerInfoUpdated(customerInfo: CustomerInfo) {
                scope.launch { store.onUpdate(customerInfo.answer) }
            }

            // 앱스토어 홍보 구매는 쓰지 않음
            override fun onPurchasePromoProduct(
                product: StoreProduct,
                startPurchase: (
                    onError: (error: PurchasesError, userCancelled: Boolean) -> Unit,
                    onSuccess: (storeTransaction: StoreTransaction, customerInfo: CustomerInfo) -> Unit
                ) -> Unit
            ) = Unit
        }
    // iOS 앞으로 옴 알림은 켤 때 오지 않아 한 번 더함
    scope.launch { store.follow(appForegrounds().onStart { emit(Unit) }) }
    return IosBilling(store, store)
}

/** 서버가 매긴 시각. 서버 장애 때 기기에서 계산한 답은 기기 시계라 없음 */
private val CustomerInfo.serverTime: Instant?
    get() = Instant.fromEpochMilliseconds(requestDateMillis).takeIf { entitlements.verification != VerificationResult.VERIFIED_ON_DEVICE }

private val CustomerInfo.answer: StoreAnswer
    get() =
        StoreAnswer(
            active = entitlements.active.keys,
            expiresAt = entitlements.active.values.mapNotNull { it.expirationDateMillis }.minOrNull()?.let(Instant::fromEpochMilliseconds),
            answeredAt = serverTime,
            // 기간이 끝났어도 자동 갱신이 켜져 있으면 갱신 대기(StoreBilling이 잠깐 켬)
            renewing =
                entitlements.all.filterValues { !it.isActive && it.willRenew }
                    .mapNotNull { (name, info) -> info.expirationDateMillis?.let { name to Instant.fromEpochMilliseconds(it) } }
                    .toMap(),
            // 갱신 대기로 켠 Plus도 상품을 알아야 월→1년 바꾸기가 됨
            plusProduct =
                (entitlements.active[StoreIds.PLUS_ENTITLEMENT] ?: entitlements.all[StoreIds.PLUS_ENTITLEMENT]?.takeIf { it.willRenew })
                    ?.productIdentifier
        )

/**
 * RevenueCat에 닿는 자리
 * 라이브러리 오류를 [StoreFailure]로 바꾸기만 하고, 판단은 [StoreBilling]이 함
 */
private object RevenueCatClient : StoreClient {
    override suspend fun entitlements(): StoreAnswer = store {
        Purchases.sharedInstance.awaitCustomerInfo(CacheFetchPolicy.FETCH_CURRENT).answer
    }

    override suspend fun sync(): StoreAnswer = store { Purchases.sharedInstance.awaitSyncPurchases().answer }

    override suspend fun prices(storeIds: List<String>): Map<String, Price> = store {
        Purchases.sharedInstance.awaitGetProducts(storeIds).associate { product ->
            product.id to product.price.let { price ->
                val month = product.pricePerMonth?.let { Price(it.formatted, it.amountMicros, it.currencyCode) }
                Price(price.formatted, price.amountMicros, price.currencyCode, month)
            }
        }
    }

    // 연·월은 같은 구독 그룹이라 App Store가 바꿈. replacing은 쓰지 않음
    override suspend fun purchase(storeId: String, replacing: String?): StoreAnswer = store {
        val product =
            Purchases.sharedInstance.awaitGetProducts(listOf(storeId)).firstOrNull { it.id == storeId }
                ?: throw StoreFailure(StoreFailure.Reason.OTHER)
        Purchases.sharedInstance.awaitPurchase(product).customerInfo.answer
    }

    override suspend fun restore(): StoreAnswer = store { Purchases.sharedInstance.awaitRestore().answer }

    private inline fun <T> store(block: () -> T): T = try {
        block()
    } catch (e: PurchasesException) {
        throw storeFailureOf(e)
    }
}

/** 취소는 사용자가 닫은 것, 대기는 승인 기다림(구입 요청), 이미 가짐은 재설치 뒤 다시 산 경우 */
internal fun storeFailureOf(e: PurchasesException): StoreFailure {
    val reason = when {
        e is PurchasesTransactionException && e.userCancelled -> StoreFailure.Reason.CANCELLED
        e.code == PurchasesErrorCode.PurchaseCancelledError -> StoreFailure.Reason.CANCELLED
        e.code == PurchasesErrorCode.PaymentPendingError -> StoreFailure.Reason.PENDING
        e.code == PurchasesErrorCode.ProductAlreadyPurchasedError -> StoreFailure.Reason.ALREADY_OWNED
        else -> StoreFailure.Reason.OTHER
    }
    return StoreFailure(reason, e)
}
