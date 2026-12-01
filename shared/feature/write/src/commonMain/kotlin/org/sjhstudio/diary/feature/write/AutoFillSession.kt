package org.sjhstudio.diary.feature.write

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.data.autofill.AutoFill
import org.sjhstudio.diary.core.data.autofill.AutoFillFailure
import org.sjhstudio.diary.core.data.autofill.AutoFillPreferences
import org.sjhstudio.diary.core.data.autofill.AutoFillUpdate
import org.sjhstudio.diary.core.model.AutoFillSettings
import org.sjhstudio.diary.core.platform.LocationState
import org.sjhstudio.diary.core.ui.launchSafely

/**
 * 쓰기 화면 하나의 날씨·장소 자동 입력
 * 받기, 손댄 칸, 팁을 쥐고 칸 상태는 화면 모델 상태([state])에 씀
 * 받은 값을 넣는 일은 화면 모델([fill])이 맡음. 자동 날씨 표시와 임시 저장이 화면 모델 몫이라서
 */
internal class AutoFillSession(
    private val scope: CoroutineScope,
    private val source: AutoFill?,
    private val preferences: AutoFillPreferences?,
    private val location: LocationState,
    /** 오늘(yyyy-MM-dd). 권한 꺼짐 팁을 하루 한 번 띄우는 데 씀 */
    private val today: () -> String,
    private val state: MutableStateFlow<WriteUiState>,
    private val fill: (AutoFillUpdate) -> Unit
) {
    // 받는 중인 칸과 그 칸을 맡은 일. 손대거나 멈추면 빠짐
    // 일마다 자기가 맡은 칸만 정리해, 늦게 끝난 옛 일이 새 일의 칸을 지우지 않음
    private val pending = mutableMapOf<AutoField, Job>()

    /** 사용자가 직접 바꾼 칸. 이 글에서는 다시 넣지 않음 */
    private val touched = mutableSetOf<AutoField>()

    /** 오늘 날짜의 새 빈 일기. 이때만 자동 입력 */
    private var eligible = false
    private var settings: AutoFillSettings? = null
    private var tipClosed = false

    /** 쓰기 화면이 보이는 중. 가려진 동안 설정이 바뀌어도 받지 않고, 보이면 받음 */
    var visible = true

    /** 저장, 닫기, 버리기로 화면을 떠나는 중. 떠나지 못하고 남으면 멈춘 칸을 다시 받음 */
    var leaving = false
        set(value) {
            field = value
            if (value) stop() else refresh()
        }

    // 칸을 채울 때마다 한 번. 칩이 톡 하고 들어오는 움직임
    // 날씨 칩과 장소 칩이 함께 들어 채널 대신 나눠 받는 흐름. 화면이 없을 때 놓쳐도 움직임만 빠짐
    private val _filled = MutableSharedFlow<AutoField>(extraBufferCapacity = 2)
    val filled: SharedFlow<AutoField> = _filled.asSharedFlow()

    init {
        // 편의 기능에서 켜고 돌아오면 그 칸부터 받음
        scope.launchSafely {
            preferences?.autoFill?.collect {
                settings = it
                refresh()
            }
        }
    }

    /** 새 글을 시작함. 오늘 새 빈 일기면 받기 시작 */
    fun begin(eligible: Boolean) {
        clear()
        touched.clear()
        this.eligible = eligible
        refresh()
    }

    /** 수정, 이어 쓰기, 지난 날로 바꿈. 더 받지 않고 칸 상태와 팁도 거둠 */
    fun end() {
        eligible = false
        clear()
    }

    /** 앱을 내리거나 떠남. 늦게 온 결과는 넣지 않고, 돌아오면 [refresh]가 다시 받음 */
    fun stop() {
        pending.values.toSet().forEach { it.cancel() }
        pending.clear()
        state.update {
            it.copy(
                autoWeather = if (it.autoWeather == AutoSlot.Finding) AutoSlot.Idle else it.autoWeather,
                autoPlace = if (it.autoPlace == AutoSlot.Finding) AutoSlot.Idle else it.autoPlace
            )
        }
    }

    /** 사용자가 그 칸을 직접 바꿈. 받는 중이던 값은 넣지 않음 */
    fun touched(field: AutoField) {
        touched += field
        drop(field)
    }

    /** 권한 꺼짐 팁을 닫음. 이 화면에서는 다시 띄우지 않음 */
    fun closeTip() {
        tipClosed = true
        state.update { it.copy(autoTip = null) }
    }

    /**
     * 지금 설정·권한에 맞춰 팁을 고르고, 켜져 있고 비어 있으며 손대지 않은 칸을 받음
     * 화면 복귀에서는 멈춘 칸과 설정에서 풀리는 실패만, [다시 시도]는 그 칸([retry])의 실패만 다시 받음
     */
    fun refresh(retry: AutoField? = null) {
        val now = settings
        if (now == null || !eligible || leaving) return
        val granted = location.granted()
        showTip(now, granted)
        val (on, off) = AutoField.entries.partition { now.wants(it) }
        off.forEach(::drop)
        val wanted =
            on.filter {
                val slot = state.value.slot(it)
                val again = it == retry || slot !is AutoSlot.Failed || slot.reason.fixedInSettings
                state.value.isEmpty(it) && it !in touched && it !in pending && again
            }.toSet()
        when {
            wanted.isEmpty() -> Unit

            !visible -> Unit

            granted -> fetch(wanted)

            // 권한이 없으면 묻지 않고, 시트를 열었을 때만 까닭을 보임
            else -> wanted.forEach { state.setSlot(it, AutoSlot.Failed(AutoFillFailure.PERMISSION)) }
        }
    }

    private fun showTip(now: AutoFillSettings, granted: Boolean) {
        val day = today()
        // 고칠 때까지 하루 한 번. 오늘 띄운 팁은 이 화면에서 닫을 때까지 둠
        val permissionOff = now.anyOn && !granted && (state.value.autoTip == AutoTip.PERMISSION_OFF || now.permissionTipDay != day)
        val tip =
            when {
                tipClosed -> null
                !now.anyOn && !now.everOn -> AutoTip.INTRO
                permissionOff -> AutoTip.PERMISSION_OFF
                else -> null
            }
        state.update { it.copy(autoTip = tip) }
        if (tip == AutoTip.PERMISSION_OFF && now.permissionTipDay != day) {
            scope.launchSafely { preferences?.update { it.copy(permissionTipDay = day) } }
        }
    }

    private fun fetch(fields: Set<AutoField>) {
        val fill = source ?: return
        scope.launchSafely {
            val job = coroutineContext.job
            fields.forEach { pending[it] = job }
            // 금방 끝나면 "찾는 중"을 보이지 않고, 보였으면 최소 시간은 보임
            val reveal = launch {
                delay(REVEAL_DELAY)
                fields.filter { pending[it] === job }.forEach { state.setSlot(it, AutoSlot.Finding) }
            }
            val minShow = launch { delay(REVEAL_DELAY + MIN_SHOW) }
            try {
                fill.fetch(fields).collect { update ->
                    if (reveal.isCompleted) minShow.join()
                    apply(update, job)
                }
            } finally {
                reveal.cancel()
                minShow.cancel()
                // 답이 오지 않은 칸은 빈 칩으로. 예상 밖 실패에도 찾는 중에 머물지 않게
                for (field in fields) if (pending.release(field, job)) state.setSlot(field, AutoSlot.Idle)
            }
        }
    }

    /** 받은 값은 손대지 않았고 아직 빈 칸에만 넣음 */
    private fun apply(update: AutoFillUpdate, job: Job) {
        val field =
            when (update) {
                is AutoFillUpdate.PlaceFound -> AutoField.PLACE
                is AutoFillUpdate.WeatherFound -> AutoField.WEATHER
                is AutoFillUpdate.Failed -> update.field
            }
        if (!pending.release(field, job)) return
        if (update is AutoFillUpdate.Failed) {
            state.setSlot(field, AutoSlot.Failed(update.reason))
            return
        }
        state.setSlot(field, AutoSlot.Idle)
        if (state.value.isEmpty(field)) {
            fill(update)
            _filled.tryEmit(field)
        }
    }

    /** 받는 중이던 값은 넣지 않고 칸을 비움 */
    private fun drop(field: AutoField) {
        pending -= field
        state.setSlot(field, AutoSlot.Idle)
    }

    private fun clear() {
        stop()
        state.update { it.copy(autoWeather = AutoSlot.Idle, autoPlace = AutoSlot.Idle, autoTip = null) }
    }

    private companion object {
        const val REVEAL_DELAY = 300L
        const val MIN_SHOW = 600L
    }
}

private fun AutoFillSettings.wants(field: AutoField): Boolean = if (field == AutoField.WEATHER) weather else place

private fun WriteUiState.isEmpty(field: AutoField): Boolean = if (field == AutoField.WEATHER) weather == null else placeName.isBlank()

private fun WriteUiState.slot(field: AutoField): AutoSlot = if (field == AutoField.WEATHER) autoWeather else autoPlace

private fun MutableStateFlow<WriteUiState>.setSlot(field: AutoField, slot: AutoSlot) = update {
    if (field == AutoField.WEATHER) it.copy(autoWeather = slot) else it.copy(autoPlace = slot)
}

/** [job]이 맡은 칸이면 빼고 참 */
private fun MutableMap<AutoField, Job>.release(field: AutoField, job: Job): Boolean = (get(field) === job).also { if (it) remove(field) }
