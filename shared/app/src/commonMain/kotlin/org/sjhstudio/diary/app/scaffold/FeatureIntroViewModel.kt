package org.sjhstudio.diary.app.scaffold

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.sjhstudio.diary.core.data.FeatureIntros
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.UpdateNotice
import org.sjhstudio.diary.core.model.orElseOnFailure
import org.sjhstudio.diary.core.model.quietly
import org.sjhstudio.diary.core.platform.AnalyticsEvents
import org.sjhstudio.diary.core.ui.launchSafely

/** 새 기능 안내가 어디까지 왔는지 */
sealed interface IntroState {
    val intro: FeatureIntro

    /**
     * 띄울 안내가 있음. 홈이 비면 띄움
     * [counted]면 이미 한 번 떠서 본 것으로 적고 셌음. 다른 화면이 앞에 와 접은 뒤 다시 띄울 때 또 세지 않음
     */
    data class Due(override val intro: FeatureIntro, val counted: Boolean = false) : IntroState

    /** 시트가 떠 있음. 이미 본 것으로 적었음 */
    data class Showing(override val intro: FeatureIntro) : IntroState
}

/**
 * 업데이트 뒤 한 번 띄우는 새 기능 안내(스펙 014)
 * 실행마다 한 번 묻고, 띄우는 순간 본 것으로 적음
 */
class FeatureIntroViewModel(private val intros: FeatureIntros, private val log: (String, Map<String, String>) -> Unit) : ViewModel() {
    private val _state = MutableStateFlow<IntroState?>(null)
    val state: StateFlow<IntroState?> = _state.asStateFlow()

    init {
        viewModelScope.launchSafely {
            val intro = orElseOnFailure(null) { intros.due() } ?: return@launchSafely
            _state.value = IntroState.Due(intro)
            // 띄우기 전에 설정에서 그 기능을 쓰기 시작하면 거둠. 이미 쓰는 기능은 다시 알리지 않음
            intros.awaitKnown(intro)
            if (_state.value is IntroState.Due) {
                _state.value = null
                quietly { intros.shown(intro) }
            }
        }
    }

    /** 시트를 띄움. 처음 뜰 때만 본 것으로 적고 셈. 회전으로 다시 불려도 한 번 */
    fun show() {
        val due = _state.value as? IntroState.Due ?: return
        _state.value = IntroState.Showing(due.intro)
        if (due.counted) return
        viewModelScope.launchSafely { quietly { intros.shown(due.intro) } }
        report(due.intro, "shown")
    }

    /** 알림·위젯으로 다른 화면이 앞에 옴. 닫은 것으로 세지 않고 홈에 돌아오면 다시 띄움 */
    fun hide() {
        val showing = _state.value as? IntroState.Showing ?: return
        _state.value = IntroState.Due(showing.intro, counted = true)
    }

    /** [기능 보기]를 누름 */
    fun opened() = close("open")

    /** 닫기, 시트 밖, 아래로 내리기, 뒤로 */
    fun dismissed() = close("dismiss")

    private fun close(action: String) {
        val showing = _state.value as? IntroState.Showing ?: return
        _state.value = null
        report(showing.intro, action)
    }

    private fun report(intro: FeatureIntro, action: String) =
        log(AnalyticsEvents.FEATURE_INTRO, mapOf("intro" to intro.id, "action" to action))
}

/**
 * 새 기능 안내를 띄울 수 있는지(스펙 014 FR-003)
 * 홈이 맨 앞이고, 다른 시트·광고 안내가 없고, 홈 맨 위 카드를 다 읽었고 꼭 필요한 업데이트 안내가 아닐 때
 */
internal fun introCanShow(homeInFront: Boolean, otherSheet: Boolean, top: HomeTop): Boolean =
    homeInFront && !otherSheet && top.settled() && !top.requiresUpdate()

// 읽는 중이거나 백업 안내를 닫고 다음 카드를 기다리는 중이면 꼭 필요한 업데이트인지 모름
private fun HomeTop.settled(): Boolean = this != HomeTop.Reading && this != HomeTop.Waiting

private fun HomeTop.requiresUpdate(): Boolean = when (val notice = (this as? HomeTop.Update)?.notice) {
    is UpdateNotice.Available -> notice.required
    is UpdateNotice.Downloaded -> notice.required
    else -> false
}
