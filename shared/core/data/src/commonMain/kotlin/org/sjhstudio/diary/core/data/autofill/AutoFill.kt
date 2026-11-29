package org.sjhstudio.diary.core.data.autofill

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.sjhstudio.diary.core.model.Weather
import org.sjhstudio.diary.core.platform.PlaceFinder
import org.sjhstudio.diary.core.platform.PlaceLookup
import org.sjhstudio.diary.core.weather.WeatherResult
import org.sjhstudio.diary.core.weather.WeatherSource

/** 자동으로 채우는 칸 */
enum class AutoField { WEATHER, PLACE }

/** 못 받은 까닭. 가릴 수 있을 때만 원인을 씀(prototype.md "못 가져올 때 문구") */
enum class AutoFillFailure(
    /** 시스템 설정에서 풀리는 까닭. 화면에 돌아오면 다시 받음 */
    val fixedInSettings: Boolean = false
) {
    OFFLINE,
    LOCATION_OFF(fixedInSettings = true),
    PERMISSION(fixedInSettings = true),
    NOT_FOUND,
    FAILED
}

/** 받은 것 하나 */
sealed interface AutoFillUpdate {
    data class PlaceFound(val name: String) : AutoFillUpdate

    data class WeatherFound(val weather: Weather) : AutoFillUpdate

    data class Failed(val field: AutoField, val reason: AutoFillFailure) : AutoFillUpdate
}

/**
 * 위치를 한 번 읽어 장소와 날씨를 받음
 * 좌표는 이 함수 안에서만 쓰고 내보내지 않음(헌법 II)
 * 장소 이름이 먼저 나오고 날씨가 뒤따름
 */
class AutoFill(private val places: PlaceFinder, private val weather: WeatherSource) {
    fun fetch(fields: Set<AutoField>): Flow<AutoFillUpdate> = flow {
        if (fields.isEmpty()) return@flow
        val located = when (val lookup = places.find()) {
            is PlaceLookup.Found -> lookup

            PlaceLookup.Denied -> return@flow fields.forEach { emit(AutoFillUpdate.Failed(it, AutoFillFailure.PERMISSION)) }

            PlaceLookup.LocationOff -> return@flow fields.forEach { emit(AutoFillUpdate.Failed(it, AutoFillFailure.LOCATION_OFF)) }

            PlaceLookup.NotFound -> return@flow fields.forEach { field ->
                // 위치를 못 찾으면 날씨는 까닭을 가릴 수 없음
                emit(AutoFillUpdate.Failed(field, if (field == AutoField.PLACE) AutoFillFailure.NOT_FOUND else AutoFillFailure.FAILED))
            }
        }
        val wantPlace = AutoField.PLACE in fields
        if (wantPlace) located.name?.let { emit(AutoFillUpdate.PlaceFound(it)) }
        val answer = if (AutoField.WEATHER in fields) weather.current(located.point) else null
        when (answer) {
            is WeatherResult.Found -> emit(AutoFillUpdate.WeatherFound(answer.weather))
            WeatherResult.Offline -> emit(AutoFillUpdate.Failed(AutoField.WEATHER, AutoFillFailure.OFFLINE))
            WeatherResult.Failed -> emit(AutoFillUpdate.Failed(AutoField.WEATHER, AutoFillFailure.FAILED))
            null -> Unit
        }
        // 주소 변환은 인터넷이 없을 때도 실패함. 날씨가 오프라인이라 알려 주면 그 까닭을 씀
        if (wantPlace && located.name == null) {
            emit(
                AutoFillUpdate.Failed(
                    AutoField.PLACE,
                    if (answer ==
                        WeatherResult.Offline
                    ) {
                        AutoFillFailure.OFFLINE
                    } else {
                        AutoFillFailure.NOT_FOUND
                    }
                )
            )
        }
    }
}
