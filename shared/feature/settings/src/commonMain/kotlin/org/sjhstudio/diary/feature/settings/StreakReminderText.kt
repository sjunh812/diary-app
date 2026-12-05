package org.sjhstudio.diary.feature.settings

import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.StreakReminderBody
import org.sjhstudio.diary.core.model.StreakReminderCopy
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.feature.settings.resources.Res
import org.sjhstudio.diary.feature.settings.resources.streak_notify_first
import org.sjhstudio.diary.feature.settings.resources.streak_notify_hurdle
import org.sjhstudio.diary.feature.settings.resources.streak_notify_keep
import org.sjhstudio.diary.feature.settings.resources.streak_notify_milestone
import org.sjhstudio.diary.feature.settings.resources.streak_notify_title
import org.sjhstudio.diary.feature.settings.resources.streak_notify_week

/** 연속 알림 문구(스펙 016 FR-008). 숫자만 넣고 일기 내용은 넣지 않음 */
suspend fun streakReminderText(copy: StreakReminderCopy): ReminderText {
    val title = getPluralString(Res.plurals.streak_notify_title, copy.days, copy.days.grouped())
    val body =
        when (val kind = copy.body) {
            StreakReminderBody.FirstDay -> getString(Res.string.streak_notify_first)

            StreakReminderBody.Hurdle -> getString(Res.string.streak_notify_hurdle)

            is StreakReminderBody.BeforeMilestone ->
                if (kind.isWeek) {
                    getString(Res.string.streak_notify_week)
                } else {
                    getPluralString(Res.plurals.streak_notify_milestone, kind.days, kind.days.grouped())
                }

            StreakReminderBody.KeepGoing -> getString(Res.string.streak_notify_keep)
        }
    return ReminderText(title, body)
}
