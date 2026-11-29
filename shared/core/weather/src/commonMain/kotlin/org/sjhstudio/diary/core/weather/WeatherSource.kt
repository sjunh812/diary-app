package org.sjhstudio.diary.core.weather

import org.sjhstudio.diary.core.model.GeoPoint
import org.sjhstudio.diary.core.model.Weather

/** 지금 날씨 출처. 나라마다 출처를 바꿔도 화면은 그대로(FR-012) */
interface WeatherSource {
    suspend fun current(point: GeoPoint): WeatherResult
}

/** 받은 결과. 실패도 값이라 쓰기를 막지 않음 */
sealed interface WeatherResult {
    data class Found(val weather: Weather) : WeatherResult

    /** 인터넷에 닿지 못함 */
    data object Offline : WeatherResult

    /** 시간 초과, 서버 오류, 모르는 날씨 */
    data object Failed : WeatherResult
}

/** 날씨를 받을 수 없는 자리(미리보기, 시험) */
object NoWeatherSource : WeatherSource {
    override suspend fun current(point: GeoPoint): WeatherResult = WeatherResult.Failed
}
