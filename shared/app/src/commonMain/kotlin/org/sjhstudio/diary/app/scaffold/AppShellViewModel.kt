package org.sjhstudio.diary.app.scaffold

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation3.runtime.NavKey
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.sjhstudio.diary.app.AppRootViewModel
import org.sjhstudio.diary.app.ads.AdRemoval
import org.sjhstudio.diary.app.ads.AdRemovalFlow
import org.sjhstudio.diary.app.ads.AdRemovalViewModel
import org.sjhstudio.diary.app.lock.LockController
import org.sjhstudio.diary.app.lock.LockState
import org.sjhstudio.diary.app.navigation.EntryDetailKey
import org.sjhstudio.diary.app.navigation.WriteKey
import org.sjhstudio.diary.core.data.AdRepository
import org.sjhstudio.diary.core.data.ListTipRule
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.PlusLookReset
import org.sjhstudio.diary.core.data.PromptRepository
import org.sjhstudio.diary.core.data.diary.EntryRepository
import org.sjhstudio.diary.core.data.reminder.Reminders
import org.sjhstudio.diary.core.data.streak.StreakReminderRepository
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.platform.Telemetry
import org.sjhstudio.diary.core.ui.WhileUiSubscribed
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.core.ui.launchWrite
import org.sjhstudio.diary.core.ui.stateInSafely

/** 첫 전면 광고 앞 안내 단계 */
enum class AdNotice {
    None,
    Showing,

    /** [광고 없애기]로 연 시트가 닫히길 기다림. 닫히면 광고 차례를 이음 */
    AwaitingRemoval
}

/** 저장 뒤 광고 차례가 끝나고 앱 틀이 띄울 연속 기록 소식 */
sealed interface StreakNews {
    /** "🔥 N일째 일기를 썼어요" */
    data class Toast(val days: Int) : StreakNews

    data class Card(val anniversary: Anniversary) : StreakNews

    /** 토스트나 카드가 닫힌 뒤 알림 허용을 한 번 물음(스펙 016 FR-008) */
    data object AskNotification : StreakNews
}

/** 저장 토스트는 2일째부터(스펙 016 FR-004) */
private const val TOAST_FROM = 2

/** 저장 뒤 전면 광고 준비·띄우기. 하루 한 번은 [org.sjhstudio.diary.core.data.AdRepository]가 봄 */
interface AfterSaveAds {
    suspend fun prepare()

    /** 전면 광고 차례였으면 참 */
    suspend fun show(): Boolean

    /** 이번 광고 앞에 첫 안내를 띄울지 */
    suspend fun noticeDue(): Boolean = false

    /** 안내에 답함. 그 뒤로 안내를 띄우지 않음 */
    suspend fun noticeAnswered() = Unit
}

/**
 * 앱 틀이 하던 업무 규칙(광고 차례, 리뷰 창, 화면 통계, 휴지통 되돌리기, 홈 쓰기 버튼)을 맡는 화면 모델
 * 돈과 관련된 규칙이라 화면 밖에서 시험
 */
class AppShellViewModel(
    private val entries: EntryRepository,
    plans: PlanRepository,
    private val ads: AfterSaveAds,
    private val removal: AdRemovalFlow,
    locked: Flow<Boolean>,
    showAds: Flow<Boolean> = flowOf(false),
    private val streaks: StreakRepository,
    private val askTracking: () -> Unit = {},
    private val askReview: suspend () -> Unit,
    /** 쓰기 알림·연속 알림 다시 맞추기 */
    private val refreshReminders: suspend () -> Unit = {},
    /** 알림 허용을 물을 차례면 참. 한 번 참이면 다음부터 거짓 */
    private val notificationAskDue: suspend () -> Boolean = { false },
    private val screen: (String) -> Unit
) : ViewModel() {
    /** 일기가 있는지. 읽기 전에는 null(그동안 홈 쓰기 버튼을 숨김) */
    val hasEntries: StateFlow<Boolean?> =
        entries.months().map { it.isNotEmpty() }.stateInSafely(viewModelScope, WhileUiSubscribed, null)

    /** 확정된 요금제. 재설치 직후 스토어 답이 오기 전에는 null */
    val plan: StateFlow<Plan?> = plans.confirmed.stateInSafely(viewModelScope, SharingStarted.Eagerly, plans.confirmedNow)

    /** 광고를 보일지. 광고 자리가 새로 그려질 때 마지막 값으로 바로 그려 비었다 생기지 않게 함 */
    val showAds: StateFlow<Boolean> = showAds.stateInSafely(viewModelScope, SharingStarted.Eagerly, false)

    private val _adNotice = MutableStateFlow(AdNotice.None)

    init {
        // 잠기면 저장 뒤 차례를 끝냄. 잠금을 풀자마자 안내나 광고가 뜨지 않게 함
        viewModelScope.launchSafely {
            locked.filter { it }.collect {
                adTurn?.cancel()
                removalWait?.cancel()
                review?.cancel()
                _adNotice.value = AdNotice.None
            }
        }
        // 기록 이전을 지난 뒤에만 만들어지는 화면 모델이라 여기서 일기를 봄
        // 첫 값으로 앱을 열 때, 그 뒤로 저장·삭제·복원마다 알림 문구와 시각을 맞춤
        viewModelScope.launchSafely {
            streaks.streak.distinctUntilChanged().collectLatest { refreshReminders() }
        }
    }

    /** 광고를 볼 사람이 홈에 처음 옴. 앱 추적 허용(iOS)을 아직 묻지 않았으면 물음 */
    fun homeReady() = askTracking()

    /** 저장 뒤 광고 차례. 화면을 옮겨도 이어지고 잠기면 거둠 */
    private var adTurn: Job? = null

    /** [광고 없애기]로 연 시트가 끝나길 기다리는 광고 차례. 화면을 옮겨도 이어지고 잠기면 거둠 */
    private var removalWait: Job? = null

    /** 광고 차례가 아니었을 때의 리뷰 요청. 저장한 일기 상세를 떠나거나 잠기면 거둠 */
    private var review: Job? = null

    /** 방금 저장한 일기 상세. 그 화면을 떠나면 null */
    private var savedEntry: NavKey? = null

    /** 첫 전면 광고 앞 안내(`docs/business.md` 광고 자리) */
    val adNotice: StateFlow<AdNotice> = _adNotice.asStateFlow()

    private val _streakNews = Channel<StreakNews>(Channel.BUFFERED)

    /** 저장 뒤 광고 차례가 끝나고 띄울 연속 기록 토스트·기념일 카드 */
    val streakNews: Flow<StreakNews> = _streakNews.receiveAsFlow()

    /** 보는 화면이 바뀜. 통계에는 화면 키 이름만 */
    fun screenShown(top: NavKey) {
        screen(top.toString())
        // 쓰는 동안 받아 둠. 저장한 순간 바로 띄워야 하고, 받아 둔 광고는 1시간이 지나면 버려짐
        if (top is WriteKey) viewModelScope.launchSafely { ads.prepare() }
        // 저장한 일기 상세를 떠나면 리뷰를 묻지 않음
        if (top != savedEntry) {
            savedEntry = null
            review?.cancel()
        }
    }

    /**
     * 일기를 저장해 작성 화면이 닫히고 [entryId] 상세가 열림. 새 일기와 수정 모두
     * 오늘 차례면 전면 광고. 그 뒤 연속 기록 카드나 토스트, 광고가 없었으면 리뷰 창
     */
    fun saved(entryId: String) {
        savedEntry = EntryDetailKey(entryId)
        adTurn =
            viewModelScope.launchSafely {
                // 안내를 띄울지 읽는 동안 잠기면 띄우지 않음. 답하지 않았으니 다음 저장에 다시 뜸
                // 안내가 뜨면 답한 뒤 광고와 그 뒤 차례를 이음(confirmAdNotice, removeAdsFirst)
                if (ads.noticeDue()) {
                    _adNotice.value = AdNotice.Showing
                    return@launchSafely
                }
                // 띄우기 시작한 광고는 저장소가 끝까지 감(AdRepository.showAfterSave)
                afterAdTurn(hadAdTurn = ads.show())
            }
    }

    /**
     * 광고 차례가 끝난 뒤(광고가 없었거나 닫힘). 기념일이면 카드, 아니면 2일째부터 토스트
     * 카드를 띄우면 리뷰 창은 다음으로 미룸. 광고 차례였던 저장([hadAdTurn])도 리뷰를 묻지 않음
     */
    private suspend fun afterAdTurn(hadAdTurn: Boolean) {
        val anniversary = streaks.anniversary()
        if (anniversary != null) {
            streaks.markShown(anniversary)
            _streakNews.send(StreakNews.Card(anniversary))
            askNotificationAfterNews()
            return
        }
        val streak = streaks.streak.first()
        if (streak.writtenToday && streak.current >= TOAST_FROM) {
            _streakNews.send(StreakNews.Toast(streak.current))
            askNotificationAfterNews()
        }
        // 잠기거나 저장한 일기를 떠나면 거둠
        if (!hadAdTurn && savedEntry != null) review = viewModelScope.launchSafely { askReview() }
    }

    // 소식은 차례로 띄우므로 앞 토스트·카드가 닫힌 뒤에 물음
    private suspend fun askNotificationAfterNews() {
        if (notificationAskDue()) _streakNews.send(StreakNews.AskNotification)
    }

    /** 휴지통으로 옮긴 일기 되돌리기 */
    fun restoreTrashed(id: String) {
        viewModelScope.launchWrite { entries.restore(id) }
    }

    /** 안내에서 [확인]이나 바깥. 광고를 띄움 */
    fun confirmAdNotice() {
        if (!answerNotice(next = AdNotice.None)) return
        adTurn =
            viewModelScope.launchSafely {
                ads.show()
                afterAdTurn(hadAdTurn = true)
            }
    }

    /**
     * 안내에서 [광고 없애기]. 시트를 열고 시트와 보상 영상이 끝나면 광고 차례를 이음
     * 사거나 영상을 봤으면 광고 차례가 없어 뜨지 않음
     */
    fun removeAdsFirst() {
        if (!answerNotice(next = AdNotice.AwaitingRemoval)) return
        removal.open()
        removalWait =
            viewModelScope.launchSafely {
                removal.state.first { it.idle }
                _adNotice.value = AdNotice.None
                ads.show()
                afterAdTurn(hadAdTurn = true)
            }
    }

    // 버튼을 눌렀을 때만 안내를 본 것으로 적음
    // 답하기 전에 잠기면 다음 저장에 다시 띄움
    private fun answerNotice(next: AdNotice): Boolean {
        if (_adNotice.value != AdNotice.Showing) return false
        _adNotice.value = next
        viewModelScope.launchSafely { ads.noticeAnswered() }
        return true
    }
}

/** 앱 틀 화면 모델 등록. 앱과 화면 시험이 함께 씀 */
val appShellModule =
    module {
        viewModel {
            AppRootViewModel(get(), get(), get(), get(), get(), get(), PlusLookReset(get(), get()), ListTipRule(get(), get()))
        }
        viewModel {
            val ads = get<AdRepository>()
            AppShellViewModel(
                entries = get(),
                plans = get(),
                removal = get<AdRemoval>(),
                locked = get<LockController>().appLocked,
                showAds = ads.showAds,
                streaks = get(),
                askTracking = ads::askTracking,
                ads = object : AfterSaveAds {
                    override suspend fun prepare() = ads.prepareAfterSave()

                    override suspend fun show() = ads.showAfterSave()

                    override suspend fun noticeDue() = ads.interstitialNoticeDue()

                    override suspend fun noticeAnswered() = ads.interstitialNoticeAnswered()
                },
                askReview = get<PromptRepository>()::askReviewIfDue,
                refreshReminders = get<Reminders>()::refresh,
                notificationAskDue = {
                    val reminders = get<StreakReminderRepository>()
                    reminders.shouldAskNotificationAfterSave().also { due -> if (due) reminders.markNotificationAsked() }
                },
                screen = get<Telemetry>()::screen
            )
        }
        viewModel { AdRemovalViewModel(get()) }
        viewModel { FeedbackCardViewModel(get()) }
        viewModel { UpdateCardViewModel(get()) }
        viewModel {
            val telemetry = get<Telemetry>()
            FeatureIntroViewModel(get()) { event, params -> telemetry.log(event, params) }
        }
    }

/** 잠금 화면이 앱을 덮은 동안 참 */
internal val LockController.appLocked: Flow<Boolean>
    get() = state.map { it == LockState.Locked || it == LockState.NeedsNewPin }
