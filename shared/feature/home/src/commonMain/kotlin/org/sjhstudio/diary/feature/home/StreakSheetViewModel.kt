package org.sjhstudio.diary.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.ui.WhileUiSubscribed
import org.sjhstudio.diary.core.ui.rememberToday
import org.sjhstudio.diary.core.ui.stateInSafely

/**
 * 기록 시트에 보일 것
 * 연 사이 자정·지우기로 끊기면 공유할 연속이 없어 [공유하기]를 뺌
 */
@Immutable
data class StreakSheetState(val streak: Streak, val recent: List<RecentDay>) {
    val shareable: Boolean get() = streak.current >= SHARE_FROM
}

/** 시트를 여는 저장 토스트가 2일째부터 */
private const val SHARE_FROM = 2

/** 기록 시트 숫자와 최근 7일 */
class StreakSheetViewModel(streaks: StreakRepository) : ViewModel() {
    val state: StateFlow<StreakSheetState?> =
        combine(streaks.streak, streaks.recentDays, ::StreakSheetState)
            .stateInSafely(viewModelScope, WhileUiSubscribed, null)
}

/**
 * 기록 시트. 홈 칩과 저장 토스트의 [기록 보기]가 엶
 * 읽기 전에는 그리지 않아 빈 숫자가 보였다 바뀌지 않음
 */
@Composable
fun StreakSheetRoute(onShare: (days: Int) -> Unit, onDismiss: () -> Unit) {
    val viewModel = koinViewModel<StreakSheetViewModel>()
    val loaded by viewModel.state.collectAsStateWithLifecycle()
    val state = loaded ?: return
    StreakSheet(state, rememberToday(), onShare = { onShare(state.streak.current) }, onDismiss = onDismiss)
}
