package org.sjhstudio.diary.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.sjhstudio.diary.core.model.StreakReminderCopy
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.feature.settings.resources.Res
import org.sjhstudio.diary.feature.settings.resources.streak_notify_first
import org.sjhstudio.diary.feature.settings.resources.streak_notify_hurdle
import org.sjhstudio.diary.feature.settings.resources.streak_notify_keep
import org.sjhstudio.diary.feature.settings.resources.streak_notify_milestone
import org.sjhstudio.diary.feature.settings.resources.streak_notify_title
import org.sjhstudio.diary.feature.settings.resources.streak_notify_week

// 연속 알림 문구가 경우마다 맞는 리소스를 고르는지. 리소스를 읽어야 해 iOS 시뮬레이터에서 돎
class StreakReminderTextTest {
    @Test
    fun title_uses_plural_with_grouped_number() = runTest {
        val text = streakReminderText(StreakReminderCopy.of(1_499))
        assertEquals(getPluralString(Res.plurals.streak_notify_title, 1_500, 1_500.grouped()), text.title)
        assertEquals(getPluralString(Res.plurals.streak_notify_milestone, 1_500, 1_500.grouped()), text.body)
    }

    @Test
    fun each_body() = runTest {
        assertEquals(getString(Res.string.streak_notify_first), streakReminderText(StreakReminderCopy.of(1)).body)
        assertEquals(getString(Res.string.streak_notify_hurdle), streakReminderText(StreakReminderCopy.of(2)).body)
        assertEquals(getString(Res.string.streak_notify_week), streakReminderText(StreakReminderCopy.of(6)).body)
        assertEquals(getString(Res.string.streak_notify_keep), streakReminderText(StreakReminderCopy.of(10)).body)
    }
}
