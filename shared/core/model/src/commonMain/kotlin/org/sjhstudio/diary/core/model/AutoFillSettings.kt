package org.sjhstudio.diary.core.model

/**
 * 날씨·장소 자동 입력. 둘 다 기본 꺼짐
 * 권한은 기기마다 달라 백업하지 않음
 */
data class AutoFillSettings(
    val weather: Boolean = false,
    val place: Boolean = false,
    /** 한 번이라도 켰는지. 처음 알리기 팁은 켠 적 없는 사람에게만 */
    val everOn: Boolean = false,
    /** 위치 권한을 물은 적 있는지. Android에서 다시 묻지 못하는 상태를 가르는 데 씀 */
    val locationAsked: Boolean = false,
    /** 권한 꺼짐 팁을 마지막으로 보인 날(yyyy-MM-dd). 하루 한 번 */
    val permissionTipDay: String? = null
) {
    val anyOn: Boolean get() = weather || place
}
