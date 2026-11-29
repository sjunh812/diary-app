package org.sjhstudio.diary.core.weather

import org.sjhstudio.diary.core.model.Weather

/**
 * MET Norway 날씨 기호를 우리 7종으로(research R2)
 * 뇌우는 늘 비·눈·진눈깨비와 함께 와서 따로 두지 않음
 */
internal object MetSymbols {
    fun weather(symbol: String): Weather? {
        val name = symbol.substringBefore('_')
        return when {
            "sleet" in name -> Weather.SLEET

            "snow" in name -> Weather.SNOW

            "rain" in name -> Weather.RAIN

            name == "clearsky" -> Weather.SUNNY

            name == "fair" -> Weather.PARTLY_CLOUDY

            name == "partlycloudy" -> Weather.MOSTLY_CLOUDY

            name == "cloudy" || name == "fog" -> Weather.CLOUDY

            // 틀린 값보다 빈 칩
            else -> null
        }
    }
}
