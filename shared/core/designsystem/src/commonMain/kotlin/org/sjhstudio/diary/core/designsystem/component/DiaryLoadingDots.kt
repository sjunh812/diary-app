package org.sjhstudio.diary.core.designsystem.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing

private const val DOTS = 3
private const val DIM = 0.25f
private const val CYCLE_MILLIS = 1100
private const val PEAK_MILLIS = 330
private const val SETTLE_MILLIS = 660
private const val STEP_MILLIS = 150
private val RISE = 3.dp

/**
 * 짧은 기다림을 알리는 점 세 개(`docs/design.md` 칩)
 * 차례로 떠올랐다 가라앉음(1.1초 반복·0.15초 간격)
 * 글로 이미 알렸으니 화면 읽기에는 읽히지 않음
 * 동작 줄이기에서는 [animated]를 끄면 점이 멈춰 있음
 */
@Composable
fun DiaryLoadingDots(color: Color, modifier: Modifier = Modifier, animated: Boolean = true) {
    val transition = rememberInfiniteTransition()
    Row(modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x0_5)) {
        repeat(DOTS) { index ->
            val lift =
                transition.animateFloat(
                    0f,
                    0f,
                    infiniteRepeatable(
                        keyframes {
                            durationMillis = CYCLE_MILLIS
                            0f at 0
                            1f at PEAK_MILLIS
                            0f at SETTLE_MILLIS
                        },
                        RepeatMode.Restart,
                        StartOffset(index * STEP_MILLIS)
                    )
                )
            Box(
                Modifier
                    .size(DiarySpacing.x1)
                    .graphicsLayer {
                        val up = if (animated) lift.value else 1f
                        alpha = DIM + (1f - DIM) * up
                        translationY = if (animated) -RISE.toPx() * up else 0f
                    }
                    .background(color, DiaryShapes.full)
            )
        }
    }
}

/** 누른 일을 기다리는 버튼. 화면 읽기에서 "사용 안 함"만 들리지 않고 [progress]로 진행 중이라고 알림 */
internal fun Modifier.loadingSemantics(loading: Boolean, progress: String): Modifier =
    if (loading) semantics { stateDescription = progress } else this
