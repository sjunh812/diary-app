package org.sjhstudio.diary.app.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.sjhstudio.diary.app.resources.Res
import org.sjhstudio.diary.app.resources.streak_toast
import org.sjhstudio.diary.app.resources.streak_toast_action
import org.sjhstudio.diary.app.resources.streak_toast_three
import org.sjhstudio.diary.app.resources.streak_toast_two
import org.sjhstudio.diary.core.designsystem.component.DiaryToastResult
import org.sjhstudio.diary.core.designsystem.component.DiaryToastState
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.core.ui.rememberNotificationAccess

/**
 * 저장 뒤 연속 기록 소식(스펙 016 FR-004)
 * 토스트의 [기록 보기]는 기록 시트를 엶. 소식이 끝나면 알림 허용을 한 번 물음
 */
@Composable
internal fun StreakNewsHost(shell: AppShellViewModel, toast: DiaryToastState, onOpenSheet: () -> Unit) {
    val notifications = rememberNotificationAccess()
    val openSheet by rememberUpdatedState(onOpenSheet)
    LaunchedEffect(shell, toast, notifications) {
        shell.streakNews.collect { news ->
            when (news) {
                is StreakNews.Toast -> {
                    val text =
                        when (news.days) {
                            2 -> getString(Res.string.streak_toast_two)
                            3 -> getString(Res.string.streak_toast_three)
                            else -> getPluralString(Res.plurals.streak_toast, news.days, news.days.grouped())
                        }
                    if (toast.show(text, getString(Res.string.streak_toast_action)) == DiaryToastResult.ActionPerformed) openSheet()
                }

                StreakNews.AskNotification -> notifications.askInContext()
            }
        }
    }
}
