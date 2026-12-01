package org.sjhstudio.diary.core.weather

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.io.IOException
import org.sjhstudio.diary.core.model.GeoPoint
import org.sjhstudio.diary.core.model.Weather

class MetNorwayWeatherTest {
    private var now = Instant.parse("2026-11-29T13:20:00Z")
    private val clock = object : Clock {
        override fun now(): Instant = now
    }
    private val requests = mutableListOf<String>()
    private var answer: () -> Pair<HttpStatusCode, String> = { HttpStatusCode.OK to FORECAST }
    private var expires = "Sun, 29 Nov 2026 13:50:00 GMT"
    private var throwOffline = false

    private val weather =
        MetNorwayWeather(
            HttpClient(
                MockEngine { request ->
                    requests += request.url.toString()
                    if (throwOffline) throw IOException("offline")
                    val (status, body) = answer()
                    respond(body, status, headersOf(HttpHeaders.Expires, expires))
                }
            ) { expectSuccess = false },
            clock
        )

    private val seoul = GeoPoint(37.56661, 126.97831)

    // 시간 제한이 가상 시계로 바로 지나가지 않게 실제 스레드에서 돎
    private fun realTime(block: suspend () -> Unit): TestResult = runTest { withContext(Dispatchers.Default) { block() } }

    @Test
    fun sendsOnlyRoundedPointAndPicksSlotCoveringNow() = realTime {
        assertEquals(WeatherResult.Found(Weather.PARTLY_CLOUDY), weather.current(seoul))
        assertEquals(1, requests.size)
        assertTrue(requests.single().endsWith("?lat=37.57&lon=126.98"), requests.single())
    }

    @Test
    fun reusesAnswerUntilExpires() = realTime {
        weather.current(seoul)
        // 같은 동네(뭉갠 좌표가 같음)는 다시 부르지 않음
        weather.current(GeoPoint(37.5702, 126.9799))
        assertEquals(1, requests.size)
        now += 31.minutes
        weather.current(seoul)
        assertEquals(2, requests.size)
    }

    @Test
    fun keepsOnlyLastPlace() = realTime {
        val busan = GeoPoint(35.18, 129.08)
        weather.current(seoul)
        weather.current(busan)
        assertEquals(2, requests.size)
        // 마지막 위치만 기억해 서울로 돌아오면 다시 받음
        weather.current(seoul)
        assertEquals(3, requests.size)
        assertTrue(requests.last().endsWith("?lat=37.57&lon=126.98"), requests.last())
    }

    @Test
    fun laterSlotWhenNowIsPastLastHourlySlot() = realTime {
        now = Instant.parse("2026-11-29T14:30:00Z")
        assertEquals(WeatherResult.Found(Weather.RAIN), weather.current(seoul))
    }

    @Test
    fun farSlotFallsBackToSixHours() {
        val slots = MetForecast.slots(FORECAST)
        assertEquals("snow", MetForecast.symbolAt(slots, Instant.parse("2026-12-02T05:00:00Z")))
    }

    @Test
    fun failuresAreValues() = realTime {
        throwOffline = true
        assertEquals(WeatherResult.Offline, weather.current(seoul))
        throwOffline = false
        answer = { HttpStatusCode.TooManyRequests to "" }
        assertEquals(WeatherResult.Failed, weather.current(seoul))
        answer = { HttpStatusCode.OK to "{\"nope\":1}" }
        assertEquals(WeatherResult.Failed, weather.current(seoul))
        answer = { HttpStatusCode.OK to FORECAST.replace("fair_night", "tornado_night") }
        assertEquals(WeatherResult.Failed, weather.current(seoul))
    }

    @Test
    fun missingExpiresKeepsThirtyMinutes() = realTime {
        expires = "not a date"
        weather.current(seoul)
        now += 29.minutes
        weather.current(seoul)
        assertEquals(1, requests.size)
    }

    private companion object {
        val FORECAST =
            """
            {"properties":{"timeseries":[
              {"time":"2026-11-29T13:00:00Z","data":{"next_1_hours":{"summary":{"symbol_code":"fair_night"}}}},
              {"time":"2026-11-29T14:00:00Z","data":{"next_1_hours":{"summary":{"symbol_code":"lightrain"}}}},
              {"time":"2026-12-02T06:00:00Z","data":{"next_6_hours":{"summary":{"symbol_code":"snow"}}}}
            ]}}
            """.trimIndent()
    }
}
