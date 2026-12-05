package org.sjhstudio.diary.core.testing

import kotlinx.coroutines.flow.MutableStateFlow
import org.sjhstudio.diary.core.data.streak.StreakReminderPreferences

/** 시험용 연속 알림 켬·끔. 기본 켬 */
class FakeStreakReminderPreferences(enabled: Boolean = true) : StreakReminderPreferences {
    override val enabled = MutableStateFlow(enabled)

    override suspend fun setEnabled(enabled: Boolean) {
        this.enabled.value = enabled
    }
}
