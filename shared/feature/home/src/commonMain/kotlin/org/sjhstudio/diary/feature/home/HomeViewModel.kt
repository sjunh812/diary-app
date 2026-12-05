package org.sjhstudio.diary.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.sjhstudio.diary.core.data.ContextTips
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.data.diary.EntryRepository
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.model.ListStyle
import org.sjhstudio.diary.core.model.MonthCount
import org.sjhstudio.diary.core.model.PreviewLength
import org.sjhstudio.diary.core.model.PreviewMode
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.platform.FontInstaller
import org.sjhstudio.diary.core.ui.BodyLook
import org.sjhstudio.diary.core.ui.EntryMenuWork
import org.sjhstudio.diary.core.ui.bodyLookIn
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.core.ui.launchWrite
import org.sjhstudio.diary.core.ui.stateInSafely

/**
 * 홈 목록
 * 60편씩 읽어 1만 편이어도 첫 화면이 빠름
 */
class HomeViewModel(
    private val entries: EntryRepository,
    private val settings: SettingsRepository,
    fonts: FontInstaller,
    plans: PlanRepository,
    private val tips: ContextTips,
    months: HomeMonths,
    streaks: StreakRepository
) : ViewModel() {
    /** 일기 줄 길게 누르기 메뉴(달력과 같음) */
    val menu = EntryMenuWork(viewModelScope, entries)

    val style: StateFlow<ListStyle> =
        settings.settings
            .map { it.list.listStyle }
            .distinctUntilChanged()
            .stateInSafely(viewModelScope, SharingStarted.Eagerly, ListStyle.FEED)

    // 앱을 다시 열면 풀림. 켠 채로 남으면 쓴 일기가 사라진 것처럼 보임
    private val favorites = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = favorites.asStateFlow()

    /**
     * 미리보기 방식. 서식은 확정된 요금제가 Plus일 때만
     * 바뀌면 저장소가 같은 목록을 보던 자리 근처에서 다시 읽음
     */
    private val modes: Flow<PreviewMode> =
        combine(settings.settings.map { it.list }, plans.confirmed) { list, plan -> PreviewMode.of(list, plan) }.distinctUntilChanged()

    /** 목록 위 팁을 고르고, 팁의 [켜기]·[3줄로 보기]가 바꿈 */
    val previewLength: StateFlow<PreviewLength?> =
        settings.settings
            .map { it.list.previewLength }
            .distinctUntilChanged()
            // 읽기 전에는 null. 기본값 3줄로 팁을 고르거나 횟수를 세지 않음
            .stateInSafely(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * 옛 설정에서 이어 온 전체 보기가 그대로인지. 그 뒤 길이를 직접 고른 적이 있으면 이어 왔다고 알리지 않음
     * 읽기 전에는 null. 다른 팁이 먼저 그날의 팁으로 적히지 않게 팁을 고르지 않음
     */
    val fullPreviewKept: StateFlow<Boolean?> =
        settings.settings
            .map { it.list.previewLength == PreviewLength.FULL && !it.list.previewChosen }
            .distinctUntilChanged()
            .stateInSafely(viewModelScope, SharingStarted.Eagerly, null)

    fun setPreviewLength(length: PreviewLength) {
        viewModelScope.launchWrite { settings.setPreviewLength(length) }
    }

    /** 3줄에서 잘린 일기를 상세로 엶. 전체 보기면 셀 까닭이 없음 */
    fun clippedOpened() {
        if (previewLength.value != PreviewLength.FULL) tips.clippedOpened()
    }

    /**
     * 지금 거르기의 목록. 거르기를 바꾸면 새 목록을 읽을 때까지 앞 목록이 남음
     * 빈 목록은 읽은 거르기를 담아 그동안 새 거르기 문구로 보이지 않음
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val rows: Flow<PagingData<HomeItem>> =
        favorites
            .flatMapLatest { only -> entries.timeline(only, modes).map { it.toHomeItems(only) } }
            .cachedIn(viewModelScope)

    val look: StateFlow<BodyLook> =
        settings.bodyLookIn(viewModelScope, fonts)

    /** 달별 일기 수([HomeMonths]). 앱이 미리 읽어 두어 홈을 처음 그릴 때 이미 앎 */
    val allMonths: StateFlow<List<MonthCount>?> = months.all
    val favoriteMonths: StateFlow<List<MonthCount>?> = months.favorites

    init {
        months.start()
    }

    /** 칩이 움직임을 마친 숫자. 이보다 오르면 칩이 보일 때 한 번 움직임 */
    private val seen = MutableStateFlow<Int?>(null)

    /** 기록 시트 숫자. 읽기 전에는 연속 없음 */
    val streak: StateFlow<Streak> = streaks.streak.stateInSafely(viewModelScope, SharingStarted.Eagerly, Streak.NONE)

    val recentDays: StateFlow<List<RecentDay>> =
        streaks.recentDays.stateInSafely(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), emptyList())

    /**
     * 홈 칩. 3일째부터
     * 처음 읽은 숫자는 움직이지 않고, 켜 둔 동안 오른 숫자만 [StreakChip.previous]로 움직임
     */
    val chip: StateFlow<StreakChip?> =
        combine(streak, seen) { now, before ->
            StreakChip(now.current, now.writtenToday, previous = before?.takeIf { it < now.current }).takeIf { now.current >= CHIP_FROM }
        }.distinctUntilChanged()
            .stateInSafely(viewModelScope, SharingStarted.Eagerly, null)

    init {
        // 처음 센 숫자, 그리고 줄었을 때(지우기·자정)는 움직이지 않고 그 숫자를 본 것으로 둠
        viewModelScope.launchSafely {
            streaks.streak.collect { now -> seen.update { before -> if (before == null || now.current < before) now.current else before } }
        }
    }

    /** 칩 움직임이 끝남 */
    fun chipShown(count: Int) {
        seen.update { before -> maxOf(before ?: 0, count) }
    }

    fun toggleFavoritesOnly() {
        favorites.update { !it }
    }

    /** 즐겨찾기 빈 안내의 [모든 일기 보기]. 새 목록을 읽는 사이 눌러도 즐겨찾기로 되돌아가지 않음 */
    fun showAll() {
        favorites.value = false
    }

    private val _jumps = Channel<Int>(Channel.CONFLATED)

    /** 고른 달 첫 일기의 목록 위치. 화면이 받아 그 자리로 스크롤 */
    val jumps: Flow<Int> = _jumps.receiveAsFlow()

    /** 읽지 못하면 목록을 그대로 둠 */
    fun jumpTo(month: YearMonth) {
        viewModelScope.launchSafely { _jumps.send(entries.positionOf(month, favoritesOnly.value)) }
    }
}

/** 기록 시트에 보일 것 */
data class StreakSheetState(val streak: Streak, val recent: List<RecentDay>, val today: LocalDate)

/** 홈 칩. [previous]가 있으면 그 숫자에서 [count]로 한 번 움직임 */
data class StreakChip(val count: Int, val writtenToday: Boolean, val previous: Int? = null)

/** 칩은 3일째부터(스펙 016 FR-002) */
private const val CHIP_FROM = 3
private const val STOP_MILLIS = 5_000L
