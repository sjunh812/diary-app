package org.sjhstudio.diary.core.platform

/**
 * 앱이 띄운 시스템 권한 창(위치, 알림, 추적)이 떠 있는 동안
 * 이때 앱이 비활성이 되는 것은 사용자가 앱 안에서 답하는 중이라 가림막을 띄우지 않음. 화면 스레드에서만 다룸
 */
object SystemPrompt {
    private var open = 0

    val showing: Boolean get() = open > 0

    fun started() {
        open++
    }

    fun ended() {
        if (open > 0) open--
    }
}
