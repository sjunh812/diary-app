package org.sjhstudio.diary.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/** 움직임과 상태 오버레이(`docs/design.md` 상태, 움직임, M3 motion·state layer) */
object DiaryMotion {
    /** 누름, 켜고 끄기 같은 반응 */
    const val QUICK_MILLIS = 200

    /** 화면 전환, 시트 */
    const val STANDARD_MILLIS = 300

    /** 사라짐. 나타날 때보다 짧게(M3 motion: 나갈 때가 더 빠름) */
    const val EXIT_MILLIS = 150

    /** 감속 곡선 */
    val decelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /**
     * Plus 배지 둘레 떠 있는 아이콘이 한 번 오가는 주기와 시작 엇갈림(`docs/design.md` 결제 화면)
     * 넷이 함께 출렁이지 않게 주기와 시작을 조금씩 다르게 둠
     */
    val floatPeriodsMillis: List<Int> = listOf(2600, 3000, 2800, 3200)
    val floatDelaysMillis: List<Int> = listOf(0, 600, 1100, 300)
}

/** 내용 위에 `textPrimary`를 덮는 비율 */
object DiaryStateAlpha {
    const val PRESSED = 0.10f
    const val HOVERED = 0.08f
    const val DRAGGED = 0.16f
    const val DISABLED_CONTENT = 0.38f
    const val DISABLED_CONTAINER = 0.12f
}
