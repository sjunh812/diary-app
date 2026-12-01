package org.sjhstudio.diary.core.platform

/** 위치 권한과 기기 위치 상태. 화면에 돌아올 때마다 다시 읽음 */
interface LocationState {
    /** 정확한 위치나 대략 위치 가운데 하나라도 허용 */
    fun granted(): Boolean

    /** 기기의 위치 서비스가 켜져 있음 */
    suspend fun servicesOn(): Boolean
}

/** 위치를 쓸 수 없는 자리(미리보기, 시험) */
object NoLocationState : LocationState {
    override fun granted(): Boolean = false

    override suspend fun servicesOn(): Boolean = false
}

/** 위치를 읽을 수 없는 까닭. 두 플랫폼이 같은 순서로 권한부터 봄. 읽을 수 있으면 null */
suspend fun LocationState.unavailable(): PlaceLookup? = when {
    !granted() -> PlaceLookup.Denied
    !servicesOn() -> PlaceLookup.LocationOff
    else -> null
}
