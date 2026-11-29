package org.sjhstudio.diary.core.weather

import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** 시간 칸 하나. 1시간 예보가 없는 먼 칸은 6시간 예보 */
internal data class MetSlot(val time: Instant, val nextHour: String?, val nextSixHours: String?)

internal object MetForecast {
    private val json = Json { ignoreUnknownKeys = true }

    /** 응답 본문에서 시간 칸만 꺼냄. 모양이 다르면 빈 목록 */
    fun slots(body: String): List<MetSlot> = runCatching {
        json.parseToJsonElement(body).jsonObject
            .getValue("properties").jsonObject
            .getValue("timeseries").jsonArray
            .mapNotNull { item ->
                val slot = item.jsonObject
                val time = slot["time"]?.jsonPrimitive?.contentOrNull?.let(Instant::parse) ?: return@mapNotNull null
                val data = slot["data"]?.jsonObject
                MetSlot(time, data.symbol("next_1_hours"), data.symbol("next_6_hours"))
            }
    }.getOrDefault(emptyList())

    /** 지금을 품는 칸의 1시간 예보, 없으면 지금 뒤 첫 칸(research R3) */
    fun symbolAt(slots: List<MetSlot>, now: Instant): String? {
        val covering = slots.lastOrNull { it.time <= now && now < it.time + 1.hours }
        val next = slots.firstOrNull { it.time >= now } ?: covering
        return covering?.nextHour ?: next?.nextHour ?: next?.nextSixHours
    }

    private fun JsonObject?.symbol(key: String): String? =
        this?.get(key)?.jsonObject?.get("summary")?.jsonObject?.get("symbol_code")?.jsonPrimitive?.contentOrNull
}
