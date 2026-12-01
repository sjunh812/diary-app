package org.sjhstudio.diary.core.data

import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.sjhstudio.diary.core.model.ContextTip

/**
 * 목록 설정이 바뀌면 그 설정을 알리던 홈 팁을 끝냄
 * 팁은 설정이 있는 걸 모르는 사람에게 알리는 것
 * 설정에서 골랐거나 복원으로 바뀌었으면 이미 아는 사람이라, 처음 값으로 돌아와도 다시 띄우지 않음
 * - 목록 모양 → 목록 보기 팁
 * - 본문 길이를 직접 고름 → 전체 보기 팁(잘린 일기를 여러 번 엶, 옛 설정을 이음). 복원도 고른 것으로 침(`previewChosen`)
 */
class ListTipRule(private val settings: SettingsRepository, private val tips: ContextTips) {
    suspend fun watch() = coroutineScope {
        // 처음 값은 저장된 값이라 바뀐 것이 아님
        launch {
            settings.settings.map { it.list.listStyle }.distinctUntilChanged().drop(1).collect { tips.done(ContextTip.HOME_LIST_STYLE) }
        }
        // 본문 길이는 사람이 고른 적 있는지로 봄. 옛 설정 이음이 스스로 전체로 바꾸는 것은 고른 것이 아님
        launch {
            settings.settings.map { it.list.previewChosen }.distinctUntilChanged().filter { it }.collect {
                tips.done(ContextTip.HOME_FULL_PREVIEW)
                tips.done(ContextTip.HOME_FULL_PREVIEW_KEPT)
            }
        }
    }
}
