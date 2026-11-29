package org.sjhstudio.diary.core.model

import kotlin.math.roundToLong

/**
 * 위경도. 메모리에서만 쓰고 파일·DB·로그에 남기지 않음(헌법 II)
 * 로그에 섞여도 값이 보이지 않게 [toString]을 가림
 */
data class GeoPoint(val latitude: Double, val longitude: Double) {
    /** 소수 둘째 자리(약 1km)로 뭉갬. 밖으로 보낼 때만 씀 */
    fun rounded(): GeoPoint = GeoPoint(latitude.round2(), longitude.round2())

    override fun toString(): String = "GeoPoint"

    private fun Double.round2(): Double = (this * HUNDREDTHS).roundToLong() / HUNDREDTHS

    private companion object {
        const val HUNDREDTHS = 100.0
    }
}
