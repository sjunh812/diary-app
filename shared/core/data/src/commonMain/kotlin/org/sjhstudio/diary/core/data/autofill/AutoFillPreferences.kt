package org.sjhstudio.diary.core.data.autofill

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.sjhstudio.diary.core.datastore.SettingsStore
import org.sjhstudio.diary.core.model.AutoFillSettings

/** 날씨·장소 자동 입력 설정과 그 기록. 기기에만 두고 백업하지 않음 */
interface AutoFillPreferences {
    val autoFill: Flow<AutoFillSettings>

    suspend fun update(transform: (AutoFillSettings) -> AutoFillSettings)
}

class DefaultAutoFillPreferences(private val store: SettingsStore) : AutoFillPreferences {
    override val autoFill: Flow<AutoFillSettings> = store.settings.map { it.autoFill }.distinctUntilChanged()

    override suspend fun update(transform: (AutoFillSettings) -> AutoFillSettings) = store.update {
        it.copy(autoFill = transform(it.autoFill))
    }
}
