package org.sjhstudio.diary.feature.plus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.PurchaseRepository
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.model.Price
import org.sjhstudio.diary.core.model.ProductId
import org.sjhstudio.diary.core.model.PurchaseResult
import org.sjhstudio.diary.core.model.StoreProduct
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.core.ui.stateInSafely

data class PlusUiState(
    val products: List<StoreProduct> = emptyList(),
    val loading: Boolean = true,
    val busy: Boolean = false,
    /** 방금 광고 제거 결제의 결과. 실패나 보류일 때만 있음. 시트는 토스트가 없는 화면에서도 열려 직접 보임 */
    val adFreeNotice: PlusMessage? = null,
    /** 방금 구매 복원의 결과. 찾지 못했거나 실패했을 때만 있고, 시트가 직접 보임 */
    val restoreNotice: PlusMessage? = null,
    /** 결제 화면이 한 번 띄울 안내. 띄운 뒤 [PlusViewModel.messageShown]으로 지움 */
    val message: PlusMessage? = null,
    /** 결제 화면에서 고른 Plus 요금제. 처음은 1년 */
    val selected: ProductId = ProductId.PLUS_YEARLY
) {
    fun price(id: ProductId): Price? = products.firstOrNull { it.id == id }?.price

    /** 스토어가 돌려준 Plus 요금제(1년 먼저). 하나만 오면 고르는 칸 없이 그 요금제만 */
    val plusPlans: List<ProductId> get() = PLUS_PLANS.filter { price(it) != null }

    /** 실제로 결제할 요금제. 고른 요금제가 스토어에 없으면 있는 요금제 */
    val chosen: ProductId get() = selected.takeIf { it in plusPlans } ?: plusPlans.firstOrNull() ?: ProductId.PLUS_YEARLY

    /**
     * 1년이 1개월 열두 번보다 몇 퍼센트 싼지. 정수로 내림(올려 부풀리지 않게)
     * 두 가격의 통화가 다르거나 싸지 않으면 null
     */
    val savingsPercent: Int?
        get() {
            val yearly = price(ProductId.PLUS_YEARLY) ?: return null
            val monthly =
                price(ProductId.PLUS_MONTHLY)?.takeIf { it.currencyCode == yearly.currencyCode && it.amountMicros > 0 } ?: return null
            val twelve = monthly.amountMicros * MONTHS
            val percent = ((twelve - yearly.amountMicros) * PERCENT / twelve).toInt()
            return percent.takeIf { it in 1 until PERCENT }
        }
}

private val PLUS_PLANS = listOf(ProductId.PLUS_YEARLY, ProductId.PLUS_MONTHLY)
private const val PERCENT = 100L
private const val MONTHS = 12

enum class PlusMessage { Failed, Pending, Restored, RestoreNone, RestoreFailed }

/**
 * 결제 화면과 시트의 상태
 * 취소는 아무 말 없이 그대로 돌아옴
 */
class PlusViewModel(plans: PlanRepository, private val purchases: PurchaseRepository) : ViewModel() {
    val plan: StateFlow<Plan> = plans.plan.stateInSafely(viewModelScope, SharingStarted.Eagerly, plans.plan.value)
    val manageUrl: String = purchases.manageUrl

    /** 지금 Plus를 연 상품(관리 화면 요금 줄, 월 → 연 바꾸기) */
    val plusProduct: StateFlow<ProductId?> = purchases.plusProduct

    private val _state = MutableStateFlow(PlusUiState())
    val state: StateFlow<PlusUiState> = _state.asStateFlow()

    // 결제가 끝남(이미 가진 것 포함). 화면 콜백을 쥐지 않고 이벤트로 보내 화면이 다시 만들어져도 받음
    private val _purchased = Channel<ProductId>(Channel.BUFFERED)
    val purchased: Flow<ProductId> = _purchased.receiveAsFlow()

    private var loading: Job? = null

    init {
        load()
    }

    /**
     * 가격을 받음
     * 받는 중이면 스토어를 다시 부르지 않음
     * 다시 받기에 실패해도 받아 둔 가격은 그대로 둠
     */
    fun load() {
        if (loading?.isActive == true) return
        loading =
            viewModelScope.launchSafely {
                _state.update { it.copy(loading = true) }
                // 스토어가 예외를 던져도 불러오는 중에 멈추지 않고 다시 시도할 수 있게 둠
                val products =
                    try {
                        purchases.products()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                _state.update { current -> current.copy(products = products.ifEmpty { current.products }, loading = false) }
            }
    }

    fun select(id: ProductId) = _state.update { it.copy(selected = id) }

    fun buy(id: ProductId) {
        if (_state.value.busy) return
        // 이미 가진 혜택을 두 번 결제하지 않게 스토어로 보내지 않음
        // 1년은 지금 상품이 1년일 때만 막음. 월이거나 아직 모르면 스토어(StoreBilling)가 바꾸기를 정함
        val upgrade = id == ProductId.PLUS_YEARLY && plusProduct.value != ProductId.PLUS_YEARLY
        if (plan.value.includes(id) && !upgrade) {
            _purchased.trySend(id)
            return
        }
        _state.update { it.copy(adFreeNotice = null) }
        viewModelScope.launchSafely {
            val result = attempt { purchases.buy(id) }
            val notice =
                when (result) {
                    PurchaseResult.FAILED -> PlusMessage.Failed
                    PurchaseResult.PENDING -> PlusMessage.Pending
                    else -> null
                }
            // 광고 제거는 시트가, Plus는 결제 화면 토스트가 알림
            val adFree = id == ProductId.AD_FREE
            _state.update {
                it.copy(
                    adFreeNotice = notice.takeIf { adFree },
                    restoreNotice = null,
                    message = notice.takeUnless { adFree } ?: it.message
                )
            }
            if (result == PurchaseResult.DONE) _purchased.send(id)
        }
    }

    fun messageShown() = _state.update { it.copy(message = null) }

    /** 시트를 닫음. 다시 열 때 지난 안내가 남아 있지 않게 지움 */
    fun failureShown() = _state.update { it.copy(adFreeNotice = null, restoreNotice = null) }

    /** 스토어가 예외를 던져도 실패로 돌려 버튼이 눌린 채로 멈추지 않게 함 */
    private suspend fun attempt(call: suspend () -> PurchaseResult): PurchaseResult {
        _state.update { it.copy(busy = true) }
        return try {
            call()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            PurchaseResult.FAILED
        } finally {
            _state.update { it.copy(busy = false) }
        }
    }

    fun restore() {
        if (_state.value.busy) return
        viewModelScope.launchSafely {
            // 취소는 구매 취소처럼 아무 말 없이 그대로 둠
            val message =
                when (attempt { purchases.restore() }) {
                    PurchaseResult.DONE -> PlusMessage.Restored
                    PurchaseResult.FAILED -> PlusMessage.RestoreFailed
                    PurchaseResult.NOTHING, PurchaseResult.PENDING -> PlusMessage.RestoreNone
                    PurchaseResult.CANCELLED -> null
                }
            _state.update {
                it.copy(adFreeNotice = null, restoreNotice = message.takeUnless { message == PlusMessage.Restored }, message = message)
            }
        }
    }
}
