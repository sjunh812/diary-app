package org.sjhstudio.diary.core.designsystem.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.sjhstudio.diary.core.designsystem.theme.DiaryMotion
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme

/**
 * 연속 기록 칩(`docs/design.md` 연속 기록 칩, 스펙 016 FR-002)
 * 32 · 왼쪽 10, 오른쪽 12 · full · `sunken` 면에 불 이모지와 `captionStrong` `textSecondary` · 터치 높이 48
 *
 * [text]는 [number]가 든 문구("7일째"). [previousNumber]가 있으면 한 번 움직이고 [onAnimationEnd]를 부름:
 * 바탕이 `selected`로 0.2초, 바뀐 자리만 위로 밀려 0.45초, 바탕이 돌아와 1.4초에 끝. 칩과 불 크기는 그대로
 */
@Composable
fun DiaryStreakChip(
    text: String,
    number: String,
    writtenToday: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    previousNumber: String? = null,
    reduceMotion: Boolean = false,
    onAnimationEnd: () -> Unit = {}
) {
    val colors = DiaryTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val tint = remember { Animatable(0f) }
    var shownNumber by remember { mutableStateOf(previousNumber ?: number) }
    val fireAlpha = remember { Animatable(if (writtenToday && previousNumber == null) 1f else UNLIT_ALPHA) }
    val end by rememberUpdatedState(onAnimationEnd)

    LaunchedEffect(previousNumber, number, writtenToday) {
        val lit = if (writtenToday) 1f else UNLIT_ALPHA
        if (previousNumber == null || reduceMotion) {
            shownNumber = number
            fireAlpha.snapTo(lit)
            tint.snapTo(0f)
            if (previousNumber != null) end()
            return@LaunchedEffect
        }
        // 앞 숫자를 한 프레임 그린 뒤 바꿔야 그 자리에서 밀려 올라감
        shownNumber = previousNumber
        fireAlpha.snapTo(UNLIT_ALPHA)
        withFrameNanos {}
        // 숫자는 0.45초에 멈추고 바탕은 0.2초에 물든 뒤 1초부터 돌아옴
        shownNumber = number
        coroutineScope {
            launch { fireAlpha.animateTo(lit, tween(DiaryMotion.QUICK_MILLIS)) }
            tint.animateTo(1f, tween(DiaryMotion.QUICK_MILLIS))
            tint.animateTo(0f, tween(TINT_OUT_MILLIS, delayMillis = TINT_HOLD_MILLIS))
        }
        end()
    }

    val prefix = text.substringBefore(number, missingDelimiterValue = text)
    val suffix = if (text.contains(number)) text.substringAfter(number) else ""
    val style = DiaryTheme.typography.captionStrong.copy(color = colors.textSecondary)
    // 누르는 곳은 높이 48, 보이는 칩은 32. 폭은 칩 그대로(DiaryChip과 같음)
    Box(
        modifier
            .heightIn(min = DiarySpacing.minTouchTarget)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .clearAndSetSemantics {
                this.contentDescription = contentDescription
                role = Role.Button
                onClick {
                    onClick()
                    true
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            Modifier
                .heightIn(min = CHIP_HEIGHT)
                .diaryPress(interaction, colors.textPrimary, DiaryShapes.full)
                .clip(DiaryShapes.full)
                .drawBehind { drawRect(lerp(colors.sunken, colors.selected, tint.value)) }
                // 이모지 자체 여백이 있어 왼쪽은 10(DiaryChip 아이콘 쪽과 같음)
                .padding(start = 10.dp, end = DiarySpacing.x3),
            horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x1),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicText(FIRE, Modifier.alpha(fireAlpha.value), style = style.copy(fontSize = FIRE_SIZE, lineHeight = FIRE_LINE))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (prefix.isNotEmpty()) BasicText(prefix, style = style, maxLines = 1)
                RollingNumber(shownNumber, style, reduceMotion)
                if (suffix.isNotEmpty()) BasicText(suffix, style = style, maxLines = 1)
            }
        }
    }
}

/** 바뀐 자리만 위로 밀려 올라가는 숫자. 자리가 늘면 폭도 함께 늘어남 */
@Composable
private fun RollingNumber(value: String, style: TextStyle, reduceMotion: Boolean) {
    Row(Modifier.clipToBounds()) {
        // 끝자리부터 맞춰야 9 → 10에서 일의 자리끼리 견줘짐
        value.forEachIndexed { index, char ->
            val place = value.length - index
            key(place) {
                AnimatedContent(
                    targetState = char,
                    transitionSpec = {
                        if (reduceMotion) {
                            slideInVertically(tween(0)) { 0 } togetherWith slideOutVertically(tween(0)) { 0 }
                        } else {
                            slideInVertically(tween(ROLL_MILLIS, easing = DiaryMotion.decelerate)) { it } togetherWith
                                slideOutVertically(tween(ROLL_MILLIS, easing = DiaryMotion.decelerate)) { -it }
                        }
                    },
                    label = "streak-digit"
                ) { digit -> BasicText(digit.toString(), style = style) }
            }
        }
    }
}

private const val FIRE = "🔥"
private const val UNLIT_ALPHA = 0.4f
private const val TINT_HOLD_MILLIS = 800
private const val TINT_OUT_MILLIS = 400
private const val ROLL_MILLIS = 450
private val CHIP_HEIGHT = 32.dp
private val FIRE_SIZE = 14.sp
private val FIRE_LINE = 16.sp
