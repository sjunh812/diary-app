package org.sjhstudio.diary.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.data.autofill.AutoFillPreferences
import org.sjhstudio.diary.core.model.AutoFillSettings
import org.sjhstudio.diary.core.platform.AnalyticsEvents
import org.sjhstudio.diary.core.platform.LocationState
import org.sjhstudio.diary.core.platform.Telemetry
import org.sjhstudio.diary.core.ui.WhileUiSubscribed
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.core.ui.launchWrite
import org.sjhstudio.diary.core.ui.stateInSafely

/** 줄 아래 안내. 켜려다 막힘(B4·B6)과 켜 둔 뒤 안 됨(C2·기기 위치 꺼짐) */
enum class AutoNotice { DENIED, CANNOT_ASK, PERMISSION_OFF, LOCATION_OFF }

/** 위치 상태. 화면에 돌아올 때마다 다시 읽음 */
data class LocationNow(val granted: Boolean, val servicesOn: Boolean)

data class ConvenienceUiState(
    val autoFill: AutoFillSettings = AutoFillSettings(),
    /** 아직 읽지 않았으면 null. 읽기 전에는 안내를 띄우지 않음 */
    val location: LocationNow? = null,
    private val blocked: Pair<AutoField, AutoNotice>? = null
) {
    /**
     * 어느 줄 아래 무슨 안내를 둘지. 한 번에 하나
     * 켜 둔 기능이 안 되는 안내는 켜 둔 첫 줄 아래에 둠(둘 다 켜도 한 번만)
     */
    val notice: Pair<AutoField, AutoNotice>?
        get() {
            blocked?.let { return it }
            val first = if (autoFill.weather) {
                AutoField.WEATHER
            } else if (autoFill.place) {
                AutoField.PLACE
            } else {
                return null
            }
            return when {
                location == null -> null
                !location.granted -> first to AutoNotice.PERMISSION_OFF
                !location.servicesOn -> first to AutoNotice.LOCATION_OFF
                else -> null
            }
        }

    fun isOn(field: AutoField): Boolean = if (field == AutoField.WEATHER) autoFill.weather else autoFill.place

    /** 미리보기용. 켜려다 막힌 상태 */
    internal fun blocked(field: AutoField, deniedNow: Boolean) =
        copy(blocked = field to if (deniedNow) AutoNotice.DENIED else AutoNotice.CANNOT_ASK)
}

/**
 * 설정 > 편의 기능(G6)
 * 켜고 끄는 값은 설정 저장소, 권한은 운영체제가 가짐. 켜짐 값은 권한이 바뀌어도 몰래 바꾸지 않음
 * 권한을 묻는 시스템 창은 화면이 띄우고, 결과만 여기로 알림
 */
class ConvenienceViewModel(
    private val preferences: AutoFillPreferences,
    private val locationState: LocationState,
    private val telemetry: Telemetry
) : ViewModel() {
    private val location = MutableStateFlow<LocationNow?>(null)
    private val blocked = MutableStateFlow<Pair<AutoField, AutoNotice>?>(null)

    // 권한 창을 띄운 칸. 창의 결과가 회전 등으로 오지 않아도 화면에 돌아올 때 위치 상태로 마무리
    private var awaiting: AutoField? = null

    val state: StateFlow<ConvenienceUiState> =
        combine(preferences.autoFill, location, blocked) { autoFill, now, stop -> ConvenienceUiState(autoFill, now, stop) }
            .stateInSafely(viewModelScope, WhileUiSubscribed, ConvenienceUiState())

    fun refreshLocation() {
        viewModelScope.launchSafely {
            val now = LocationNow(locationState.granted(), locationState.servicesOn())
            location.value = now
            // 시스템 설정에서 허용하고 돌아오면 막힘 안내는 할 일이 끝남
            if (now.granted) blocked.value = null
            val field = awaiting ?: return@launchSafely
            awaiting = null
            if (now.granted) setEnabled(field, true) else blocked.value = field to AutoNotice.DENIED
        }
    }

    /** 위치 권한 창을 띄우기 전에 부름. 창이 닫히면 [refreshLocation]이 결과에 따라 켜거나 안내함 */
    fun askingLocation(field: AutoField) {
        awaiting = field
        // Android에서 다시 묻지 못하는 상태를 가르는 데 씀
        viewModelScope.launchWrite { preferences.update { it.copy(locationAsked = true) } }
    }

    fun setEnabled(field: AutoField, enabled: Boolean) {
        blocked.value = null
        viewModelScope.launchWrite {
            preferences.update { now ->
                val next = if (field == AutoField.WEATHER) now.copy(weather = enabled) else now.copy(place = enabled)
                next.copy(everOn = now.everOn || enabled)
            }
        }
        telemetry.log(AnalyticsEvents.SETTINGS_CHANGED, mapOf("name" to field.settingName, "value" to enabled.toString()))
    }

    /** 켜려 했지만 권한이 없어 꺼진 채 둠 */
    fun blocked(field: AutoField, notice: AutoNotice) {
        blocked.update { field to notice }
        refreshLocation()
    }

    private val AutoField.settingName: String
        get() = if (this == AutoField.WEATHER) "auto_weather" else "auto_place"
}
