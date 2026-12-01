package org.sjhstudio.diary.core.data.autofill

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.data.autofill.AutoField.PLACE
import org.sjhstudio.diary.core.data.autofill.AutoField.WEATHER
import org.sjhstudio.diary.core.model.GeoPoint
import org.sjhstudio.diary.core.model.Weather
import org.sjhstudio.diary.core.platform.PlaceFinder
import org.sjhstudio.diary.core.platform.PlaceLookup
import org.sjhstudio.diary.core.weather.WeatherResult
import org.sjhstudio.diary.core.weather.WeatherSource

class AutoFillTest {
    private val point = GeoPoint(37.5665, 126.978)
    private var lookup: PlaceLookup = PlaceLookup.Found("마포구 망원동", point)
    private var answer: WeatherResult = WeatherResult.Found(Weather.SUNNY)
    private val asked = mutableListOf<GeoPoint>()
    private var located = 0
    private val namesAsked = mutableListOf<Boolean>()

    private val autoFill =
        AutoFill(
            object : PlaceFinder {
                override suspend fun find(withName: Boolean): PlaceLookup = lookup.also {
                    located++
                    namesAsked += withName
                }
            },
            object : WeatherSource {
                override suspend fun current(point: GeoPoint): WeatherResult = answer.also { asked += point }
            }
        )

    private suspend fun fetch(vararg fields: AutoField) = autoFill.fetch(fields.toSet()).toList()

    @Test
    fun placeComesFirstThenWeather() = runTest {
        assertEquals(listOf(AutoFillUpdate.PlaceFound("마포구 망원동"), AutoFillUpdate.WeatherFound(Weather.SUNNY)), fetch(WEATHER, PLACE))
    }

    @Test
    fun onlyAsksForWhatIsOn() = runTest {
        assertEquals(listOf(AutoFillUpdate.PlaceFound("마포구 망원동")), fetch(PLACE))
        assertTrue(asked.isEmpty())
        assertEquals(listOf(AutoFillUpdate.WeatherFound(Weather.SUNNY)), fetch(WEATHER))
        assertEquals(emptyList(), fetch())
        // 둘 다 꺼짐이면 위치도 읽지 않음
        assertEquals(2, located)
        // 날씨만 켜면 주소 변환을 하지 않음
        assertEquals(listOf(true, false), namesAsked)
    }

    @Test
    fun locationProblemsFailBothWithCause() = runTest {
        lookup = PlaceLookup.Denied
        assertEquals(
            listOf(AutoFillUpdate.Failed(WEATHER, AutoFillFailure.PERMISSION), AutoFillUpdate.Failed(PLACE, AutoFillFailure.PERMISSION)),
            fetch(WEATHER, PLACE)
        )
        lookup = PlaceLookup.LocationOff
        assertEquals(listOf(AutoFillUpdate.Failed(PLACE, AutoFillFailure.LOCATION_OFF)), fetch(PLACE))
        lookup = PlaceLookup.NotFound
        assertEquals(
            listOf(AutoFillUpdate.Failed(WEATHER, AutoFillFailure.FAILED), AutoFillUpdate.Failed(PLACE, AutoFillFailure.NOT_FOUND)),
            fetch(WEATHER, PLACE)
        )
        assertTrue(asked.isEmpty())
    }

    @Test
    fun weatherFailureKeepsPlace() = runTest {
        answer = WeatherResult.Failed
        assertEquals(
            listOf(AutoFillUpdate.PlaceFound("마포구 망원동"), AutoFillUpdate.Failed(WEATHER, AutoFillFailure.FAILED)),
            fetch(WEATHER, PLACE)
        )
    }

    @Test
    fun noAddressStillGetsWeatherAndBorrowsOfflineCause() = runTest {
        lookup = PlaceLookup.Found(null, point)
        assertEquals(
            listOf(AutoFillUpdate.WeatherFound(Weather.SUNNY), AutoFillUpdate.Failed(PLACE, AutoFillFailure.NOT_FOUND)),
            fetch(WEATHER, PLACE)
        )
        answer = WeatherResult.Offline
        assertEquals(
            listOf(AutoFillUpdate.Failed(WEATHER, AutoFillFailure.OFFLINE), AutoFillUpdate.Failed(PLACE, AutoFillFailure.OFFLINE)),
            fetch(WEATHER, PLACE)
        )
    }
}
