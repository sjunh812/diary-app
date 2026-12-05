package org.sjhstudio.diary.core.data.streak

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.sjhstudio.diary.core.datastore.SettingsStore

/** 연속 알림 켬·끔. 기본 켬, 기기에만 두고 백업하지 않음 */
interface StreakReminderPreferences {
    val enabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)
}

class DefaultStreakReminderPreferences(private val store: SettingsStore) : StreakReminderPreferences {
    override val enabled: Flow<Boolean> = store.settings.map { it.streakReminderEnabled }.distinctUntilChanged()

    override suspend fun setEnabled(enabled: Boolean) = store.update { it.copy(streakReminderEnabled = enabled) }
}
