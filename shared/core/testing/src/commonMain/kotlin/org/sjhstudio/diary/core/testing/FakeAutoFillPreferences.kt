package org.sjhstudio.diary.core.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import org.sjhstudio.diary.core.data.autofill.AutoFillPreferences
import org.sjhstudio.diary.core.model.AutoFillSettings

class FakeAutoFillPreferences(initial: AutoFillSettings = AutoFillSettings()) : AutoFillPreferences {
    private val state = MutableStateFlow(initial)

    override val autoFill: StateFlow<AutoFillSettings> = state

    override suspend fun update(transform: (AutoFillSettings) -> AutoFillSettings) = state.update(transform)
}
