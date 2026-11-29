package org.sjhstudio.diary.core.weather

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.sjhstudio.diary.core.model.Weather

class MetSymbolsTest {
    @Test
    fun mapsEveryKindAndDropsDayNightTail() {
        val table =
            mapOf(
                "clearsky_day" to Weather.SUNNY,
                "clearsky_polartwilight" to Weather.SUNNY,
                "fair_night" to Weather.PARTLY_CLOUDY,
                "partlycloudy_day" to Weather.MOSTLY_CLOUDY,
                "cloudy" to Weather.CLOUDY,
                "fog" to Weather.CLOUDY,
                "lightrain" to Weather.RAIN,
                "heavyrainshowersandthunder_night" to Weather.RAIN,
                "sleetshowers_day" to Weather.SLEET,
                "lightsleetandthunder" to Weather.SLEET,
                "snow" to Weather.SNOW,
                "heavysnowshowersandthunder_day" to Weather.SNOW
            )
        table.forEach { (symbol, weather) -> assertEquals(weather, MetSymbols.weather(symbol), symbol) }
    }

    @Test
    fun unknownSymbolLeavesChipEmpty() {
        assertNull(MetSymbols.weather("tornado_day"))
        assertNull(MetSymbols.weather(""))
    }
}
