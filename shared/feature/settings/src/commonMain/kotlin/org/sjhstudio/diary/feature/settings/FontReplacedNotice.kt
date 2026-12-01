package org.sjhstudio.diary.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import org.jetbrains.compose.resources.getString
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.designsystem.component.DiaryToastResult
import org.sjhstudio.diary.core.designsystem.component.DiaryToastState
import org.sjhstudio.diary.core.model.DiaryFont
import org.sjhstudio.diary.core.model.orElseOnFailure
import org.sjhstudio.diary.core.model.quietly
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.feature.settings.resources.Res
import org.sjhstudio.diary.feature.settings.resources.font_replaced_change
import org.sjhstudio.diary.feature.settings.resources.font_replaced_notice

/**
 * 옛 글꼴이 새 앱에 없어 다른 글꼴로 옮겼으면 그 글꼴을 한 번만 내줌
 * 읽기·지우기가 실패해도 앱이 꺼지지 않음. 화면 모델이 살아 있는 동안 한 번만 읽음
 */
class FontReplacedNoticeViewModel(private val settings: SettingsRepository) : ViewModel() {
    private val _notice = Channel<DiaryFont>(Channel.BUFFERED)

    /** 알릴 글꼴. 화면을 돌려도 한 번만 옴 */
    val notice: Flow<DiaryFont> = _notice.receiveAsFlow()

    init {
        viewModelScope.launchSafely {
            val current = orElseOnFailure(null) { settings.settings.first() } ?: return@launchSafely
            if (current.fontReplacedFrom == null) return@launchSafely
            _notice.send(current.font)
            quietly { settings.clearFontReplacedNotice() }
        }
    }
}

/**
 * "쓰던 글꼴 대신 ○○ 글꼴로 보여 드려요" 토스트(Figma 프로토타입 "H1 홈 · 글꼴이 바뀌었어요", `docs/design.md` 일기 본문 글꼴)
 * 이전 뒤 앱 틀이 처음 뜰 때 한 번만 띄우고, "바꾸기"를 누르면 [onChange]로 글꼴 화면에 감
 * 띄운 뒤에는 누르지 않아도 다시 띄우지 않음
 */
@Composable
fun FontReplacedNotice(toast: DiaryToastState, onChange: () -> Unit) {
    val viewModel = koinViewModel<FontReplacedNoticeViewModel>()
    val change by rememberUpdatedState(onChange)
    LaunchedEffect(viewModel) {
        viewModel.notice.collect { font ->
            val message = getString(Res.string.font_replaced_notice, getString(font.label()))
            if (toast.show(message, getString(Res.string.font_replaced_change)) == DiaryToastResult.ActionPerformed) change()
        }
    }
}
