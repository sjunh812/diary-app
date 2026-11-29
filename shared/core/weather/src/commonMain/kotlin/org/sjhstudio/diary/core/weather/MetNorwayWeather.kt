package org.sjhstudio.diary.core.weather

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.datetime.format.DateTimeComponents
import kotlinx.io.IOException
import org.sjhstudio.diary.core.model.GeoPoint

/**
 * MET Norway Locationforecast 2.0(research R1)
 * 좌표는 소수 둘째 자리로 뭉개 보내고, 응답은 `Expires`까지 메모리에만 둠
 */
class MetNorwayWeather(private val client: HttpClient, private val clock: Clock = Clock.System) : WeatherSource {
    private class Cached(val slots: List<MetSlot>, val expires: Instant)

    private val cache = mutableMapOf<GeoPoint, Cached>()
    private val lock = Mutex()

    override suspend fun current(point: GeoPoint): WeatherResult = lock.withLock {
        val place = point.rounded()
        val now = clock.now()
        val slots = cache[place]?.takeIf { now < it.expires }?.slots ?: when (val fetched = fetch(place, now)) {
            is Fetched.Slots -> fetched.slots
            Fetched.Offline -> return WeatherResult.Offline
            Fetched.Failed -> return WeatherResult.Failed
        }
        val weather = MetForecast.symbolAt(slots, now)?.let(MetSymbols::weather)
        if (weather == null) WeatherResult.Failed else WeatherResult.Found(weather)
    }

    private sealed interface Fetched {
        class Slots(val slots: List<MetSlot>) : Fetched

        data object Offline : Fetched

        data object Failed : Fetched
    }

    private suspend fun fetch(place: GeoPoint, now: Instant): Fetched = try {
        withTimeoutOrNull(TIMEOUT) {
            val response =
                client.get("$API?lat=${place.latitude}&lon=${place.longitude}") {
                    // 약관이 앱 이름과 연락처를 요구함
                    header(HttpHeaders.UserAgent, USER_AGENT)
                }
            if (!response.status.isSuccess()) return@withTimeoutOrNull Fetched.Failed
            val slots = MetForecast.slots(response.bodyAsText())
            if (slots.isEmpty()) return@withTimeoutOrNull Fetched.Failed
            val expires = response.headers[HttpHeaders.Expires]?.let(::httpDate) ?: (now + DEFAULT_TTL)
            cache[place] = Cached(slots, expires)
            Fetched.Slots(slots)
        } ?: Fetched.Failed
    } catch (error: CancellationException) {
        throw error
    } catch (_: IOException) {
        Fetched.Offline
    } catch (_: Exception) {
        // 응답 해석 실패 등. 예외 글에 요청 주소(뭉갠 좌표)가 담길 수 있어 밖으로 내보내지 않음
        Fetched.Failed
    }

    private fun httpDate(value: String): Instant? =
        runCatching { DateTimeComponents.Formats.RFC_1123.parse(value).toInstantUsingOffset() }.getOrNull()

    private companion object {
        const val API = "https://api.met.no/weatherapi/locationforecast/2.0/compact"
        const val USER_AGENT = "OneDayDiary https://sjunh812.pages.dev"

        // 연결과 응답을 합친 시간 제한(research R4)
        val TIMEOUT = 8.seconds
        val DEFAULT_TTL = 30.minutes
    }
}
