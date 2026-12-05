package org.sjhstudio.diary.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.sjhstudio.diary.core.data.ReadyReward
import org.sjhstudio.diary.core.data.ShareRewards
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.model.currentDate
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.core.ui.streak.ShareRatio

/**
 * 무엇을 공유할지. 기록 시트는 지금 연속 일수만 알아 [start]가 없음
 * [written]이면 지금까지 쓴 날
 */
data class StreakShareTarget(val days: Int, val start: LocalDate? = null, val written: Boolean = false)

/**
 * 공유 화면 상태
 * [anniversary]는 읽기 전 null. [art]는 못 읽으면 null이고 그림 없이 공유
 * [preparing]은 광고를 받는 중, [sharing]은 그림을 담아 공유 창을 여는 중
 * [rewardSheet]는 광고 안내 시트, [watching]은 광고를 보는 중
 * [adFreeSheet]는 광고 안내 시트의 "광고 없애기"로 연 광고 제거 시트
 */
data class StreakShareUiState(
    val anniversary: Anniversary? = null,
    val art: StreakArt? = null,
    val background: DiaryShareBackground = DiaryShareBackground.Lavender,
    val ratio: ShareRatio = ShareRatio.Story,
    val preparing: Boolean = false,
    val sharing: Boolean = false,
    val rewardSheet: Boolean = false,
    val watching: Boolean = false,
    val adFreeSheet: Boolean = false
)

/**
 * 연속 기록 공유(스펙 016 FR-007, US3-6·7)
 * 무료 사용자는 [share]에서 광고를 받아 안내 시트를 띄우고, 끝까지 보면 공유
 * 광고 없는 사용자이거나 광고를 못 받으면 바로 공유
 * 본 광고는 이 화면의 공유에만. 공유 창을 닫고 다시 눌러도 광고 없이
 */
class StreakShareViewModel(
    private val target: StreakShareTarget,
    private val streaks: StreakRepository,
    private val rewards: ShareRewards
) : ViewModel() {
    private val _state = MutableStateFlow(StreakShareUiState())
    val state: StateFlow<StreakShareUiState> = _state.asStateFlow()

    private val _shares = Channel<Unit>(Channel.CONFLATED)

    /** 화면이 그림을 담아 운영체제 공유 창을 열 때. 연 뒤 [shareOpened] */
    val shares: Flow<Unit> = _shares.receiveAsFlow()

    /** 받아 둔 광고. 안내 시트가 떠 있는 동안만 */
    private var ready: ReadyReward? = null
    private var preparing: Job? = null

    /** 이 화면에서 광고를 끝까지 봄 */
    private var unlocked = false

    init {
        viewModelScope.launchSafely {
            // 그림까지 읽은 뒤 한 번에 보여 미리보기에 그림이 늦게 끼어들지 않음
            val anniversary = resolve()
            val art = streaks.art(anniversary)
            _state.update { it.copy(anniversary = anniversary, art = art) }
        }
    }

    // 기록 시트에서 오면 지금 연속의 첫날. 그새 숫자가 바뀌었으면 오늘로 끝나는 연속으로 봄
    private suspend fun resolve(): Anniversary {
        if (target.written) return Anniversary.WrittenDays(target.days)
        val start = target.start ?: streaks.streak.first().takeIf { it.current == target.days }?.start
        return Anniversary.StreakDays(target.days, start ?: currentDate().minus(DatePeriod(days = target.days - 1)))
    }

    fun pickBackground(background: DiaryShareBackground) = _state.update { it.copy(background = background) }

    fun pickRatio(ratio: ShareRatio) = _state.update { it.copy(ratio = ratio) }

    // 공유 창을 여는 동안 다시 누르면 무시. 창이 두 번 뜨지 않게
    private fun requestShare() {
        _state.update { it.copy(sharing = true) }
        _shares.trySend(Unit)
    }

    /** 공유 창을 열었거나 열지 못함 */
    fun shareOpened() = _state.update { it.copy(sharing = false) }

    /** 마지막 [공유하기]. 광고는 이때만 받음 */
    fun share() {
        val busy = _state.value.sharing || _state.value.rewardSheet || preparing?.isActive == true
        when {
            busy -> Unit
            unlocked -> requestShare()
            else -> prepareReward()
        }
    }

    private fun prepareReward() {
        _state.update { it.copy(preparing = true) }
        preparing =
            viewModelScope.launchSafely(onFailure = { requestShare() }) {
                val reward = rewards.load()
                if (reward == null) {
                    requestShare()
                } else {
                    ready = reward
                    _state.update { it.copy(rewardSheet = true) }
                }
            }.also { job -> job.invokeOnCompletion { _state.update { it.copy(preparing = false) } } }
    }

    fun cancelReward() {
        ready = null
        _state.update { it.copy(rewardSheet = false) }
    }

    /** 끝까지 보면 공유, 일찍 닫으면 공유하지 않음 */
    fun watch() {
        val reward = ready ?: return
        if (_state.value.watching) return
        _state.update { it.copy(watching = true) }
        viewModelScope.launchSafely {
            val earned = rewards.watch(reward)
            ready = null
            _state.update { it.copy(rewardSheet = false) }
            if (earned) {
                unlocked = true
                requestShare()
            }
        }.invokeOnCompletion { _state.update { it.copy(watching = false) } }
    }

    /** 안내 시트를 내린 뒤 광고 제거 시트 */
    fun removeAds() {
        ready = null
        _state.update { it.copy(rewardSheet = false, adFreeSheet = true) }
    }

    /** 광고 제거 시트가 닫힘. 샀으면 바로 공유, 취소면 고른 배경·비율 그대로 이 화면 */
    fun adFreeClosed() {
        _state.update { it.copy(adFreeSheet = false) }
        viewModelScope.launchSafely {
            if (rewards.adFree()) {
                unlocked = true
                requestShare()
            }
        }
    }
}
