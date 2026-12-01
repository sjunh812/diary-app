package org.sjhstudio.diary.app

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.sjhstudio.diary.core.datastore.LockStore
import org.sjhstudio.diary.core.datastore.SettingsStore
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.LockSettings

/**
 * 앱이 처음 그리기 전에 끝내야 하는 일(contracts/app-shell.md 시작 순서 1)
 * 설정과 잠금 파일을 읽어 첫 화면의 테마와 잠금 여부를 정함. 일기 DB(Room)는 열지 않음
 * 목표는 300ms 안
 * 옛 앱의 잠금과 설정 잇기는 읽기 전에 끝냄. 잠금이 먼저
 */
class Startup(
    /** 파일 폴더 만들기(`AppFiles.ensureDirectories`) */
    private val prepareStorage: () -> Unit,
    private val settingsStore: SettingsStore,
    private val lockStore: LockStore,
    private val scope: CoroutineScope,
    /** 옛 앱(1.7.x) 잠금 잇기(`LegacyLockBootstrap`). 옛 앱이 없는 iOS는 아무것도 하지 않음 */
    private val bootstrapLegacyLock: suspend () -> Unit = {},
    /** 옛 앱 설정 잇기(`LegacySettingsBootstrap`). 실패해도 기본 설정으로 열기 */
    private val bootstrapLegacySettings: suspend () -> Unit = {},
    /** 옛 앱 "일기 3줄 보기" 잇기(`LegacyListPreview`). 이전을 마친 기기도 한 번 */
    private val bootstrapLegacyPreview: suspend () -> Unit = {},
    /** 준비가 끝난 뒤 화면 없이 깬 때도 할 일(매일 알림 다시 예약). 하나가 실패해도 나머지는 함 */
    private val afterReady: List<suspend () -> Unit> = emptyList(),
    /** 화면을 열 때 시작 화면 동안 뒤에서 할 일(결제 준비). 화면 스레드를 막지 않게 */
    private val platformWork: suspend () -> Unit = {},
    /** 고른 글꼴 파일이 있는지 확인해 둠. 첫 화면이 화면 스레드에서 파일을 보지 않게 */
    private val knowFont: suspend (AppSettings) -> Unit = {},
    /** 고른 글꼴을 뒤에서 미리 읽기(`FontWarmup`). 시작 화면을 더 붙잡지 않고 나란히 실행 */
    private val warmFont: suspend (AppSettings) -> Unit = {},
    /** 화면을 연 뒤에만 할 일(팁, 글꼴 받기, 광고 준비, 리뷰 기준일). 하나가 실패해도 나머지는 함 */
    private val afterOpen: List<suspend () -> Unit> = emptyList()
) {
    private val _state = MutableStateFlow<StartupState>(StartupState.Loading)
    val state: StateFlow<StartupState> = _state.asStateFlow()

    /** 스플래시를 닫을 때를 정함(Android `setKeepOnScreenCondition`). 화면 준비(결제, 글꼴 확인)까지 기다림 */
    val ready: Boolean
        get() = _state.value is StartupState.Ready && screenPrepared.value

    /**
     * 첫 화면(앱 틀, 잠금, 이전, 편지·온보딩)이 그려졌는지
     * 그 전 관문은 바탕뿐이라 Android 시작 화면이 이때까지 덮어 빈 화면이 스치지 않음
     * 앱 화면을 새로 만들면(뒤로 가기로 나갔다 다시 켬) 다시 거짓. 앱 프로세스는 살아 있어도 새 화면은 관문부터 그림
     */
    var screenShown: Boolean = false
        private set

    fun screenShown() {
        screenShown = true
    }

    fun screenGone() {
        screenShown = false
    }

    // 시작했는지는 끝나야 바뀌는 상태로 알 수 없음. 앱과 알림 수신기가 다른 스레드에서 거의 함께 불러도 한 번만 들어오게 따로 둠
    private val started = MutableStateFlow(false)

    // 화면 없이 깬 프로세스(부팅, 알림, 자동 백업)는 화면 일을 하지 않음
    private val opened = MutableStateFlow(false)
    private val screenPreparing = MutableStateFlow(false)
    private val screenPrepared = MutableStateFlow(false)

    /** 프로세스 시작. 뒤 작업에도 필요한 설정·잠금 읽기와 알림 다시 예약만 */
    fun start() {
        if (!started.compareAndSet(expect = false, update = true)) return
        scope.launch {
            attempt { prepareStorage() }
            val bootstrapped = attempt { bootstrapLegacyLock() } != null
            attempt { bootstrapLegacySettings() }
            attempt { bootstrapLegacyPreview() }
            val lock = attempt { lockStore.lock.first() }
            val settings = attempt { settingsStore.settings.first() } ?: AppSettings()
            // 화면이 먼저 열렸으면 첫 화면 준비를 시작 화면 동안 끝냄
            if (opened.value) prepareScreen(settings)
            // 잇기나 읽기에 실패하면 잠금이 있었는지 모름
            // 풀어 두는 대신 잠근 채 새 비밀번호를 정하게 함(헌법 II)
            _state.value =
                StartupState.Ready(
                    settings = settings,
                    lock =
                        lock?.takeIf { bootstrapped || it.enabled }
                            ?: (lock ?: LockSettings()).copy(enabled = true, pinMac = null, pinSalt = null)
                )
            afterReady.forEach { attempt { it() } }
        }
    }

    /** 앱 화면이 열림(Android 액티비티, iOS 화면). 화면에만 필요한 일을 이때 시작 */
    fun open() {
        start()
        if (!opened.compareAndSet(expect = false, update = true)) return
        scope.launch {
            val ready = state.first { it is StartupState.Ready } as StartupState.Ready
            prepareScreen(ready.settings)
            afterOpen.forEach { attempt { it() } }
        }
    }

    private suspend fun prepareScreen(settings: AppSettings) {
        if (!screenPreparing.compareAndSet(expect = false, update = true)) return
        attempt { knowFont(settings) }
        attempt { platformWork() }
        scope.launch { attempt { warmFont(settings) } }
        screenPrepared.value = true
    }

    /** 시작을 멈추지 않음. 멈추면 스플래시가 사라지지 않아 앱을 쓸 수 없음 */
    private suspend fun <T> attempt(step: suspend () -> T): T? = try {
        step()
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        null
    }
}

sealed interface StartupState {
    data object Loading : StartupState

    data class Ready(val settings: AppSettings, val lock: LockSettings) : StartupState
}

/** 플랫폼이 앱 시작 때 뒤에서 해 둘 일 */
fun interface StartupWork {
    suspend fun run()
}
