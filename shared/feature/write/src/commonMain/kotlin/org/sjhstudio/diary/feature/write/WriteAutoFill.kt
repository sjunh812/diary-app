package org.sjhstudio.diary.feature.write

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import kotlinx.coroutines.flow.Flow
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.data.autofill.AutoFillFailure
import org.sjhstudio.diary.core.designsystem.component.DiaryLoadingDots
import org.sjhstudio.diary.core.designsystem.component.DiaryNoteLine
import org.sjhstudio.diary.core.designsystem.component.DiaryTip
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.ContextTip
import org.sjhstudio.diary.core.ui.ContextTipBar
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.feature.write.resources.Res
import org.sjhstudio.diary.feature.write.resources.tip_auto_fill
import org.sjhstudio.diary.feature.write.resources.tip_auto_fill_on
import org.sjhstudio.diary.feature.write.resources.tip_location_off
import org.sjhstudio.diary.feature.write.resources.write_auto_finding
import org.sjhstudio.diary.feature.write.resources.write_auto_location_off
import org.sjhstudio.diary.feature.write.resources.write_auto_offline
import org.sjhstudio.diary.feature.write.resources.write_auto_permission_off
import org.sjhstudio.diary.feature.write.resources.write_auto_retry
import org.sjhstudio.diary.feature.write.resources.write_close
import org.sjhstudio.diary.feature.write.resources.write_place_settings
import org.sjhstudio.diary.feature.write.resources.write_weather_auto
import org.sjhstudio.diary.feature.write.resources.write_weather_failed
import org.sjhstudio.diary.feature.write.resources.write_weather_fetching

// 채우는 순간 칩이 0.94배에서 1.05배를 거쳐 1배로(0.42초)
private const val POP_MILLIS = 420
private const val POP_PEAK_MILLIS = 252
private const val POP_FROM = 0.94f
private const val POP_PEAK = 1.05f

/** 찾는 중인 칩 뒤의 점 세 개. 화면 읽기에는 "가져오는 중" */
@Composable
internal fun AutoFindingDots() {
    val finding = stringResource(Res.string.write_auto_finding)
    DiaryLoadingDots(
        DiaryTheme.colors.textSecondary,
        Modifier.semantics { stateDescription = finding },
        animated = !rememberReduceMotion()
    )
}

/**
 * 자동으로 [field]를 채울 때 칩이 톡 하고 들어오게 하는 크기 값
 * 동작 줄이기에서는 움직임 없이 바뀜
 */
@Composable
internal fun rememberAutoPop(field: AutoField, autoFilled: Flow<AutoField>): Animatable<Float, AnimationVector1D> {
    val scale = remember { Animatable(1f) }
    val reduceMotion = rememberReduceMotion()
    LaunchedEffect(autoFilled, reduceMotion) {
        autoFilled.collect { filled ->
            if (filled != field || reduceMotion) return@collect
            scale.snapTo(POP_FROM)
            scale.animateTo(
                1f,
                keyframes {
                    durationMillis = POP_MILLIS
                    POP_PEAK at POP_PEAK_MILLIS
                }
            )
        }
    }
    return scale
}

/** [rememberAutoPop] 값으로 칩 크기를 바꿈. 그리기 단계에서만 읽어 칩을 다시 구성하지 않음 */
internal fun Modifier.popScale(scale: Animatable<Float, AnimationVector1D>): Modifier = graphicsLayer {
    scaleX = scale.value
    scaleY = scale.value
}

/**
 * 칩 줄 아래 자동 입력 팁
 * 처음 알리기는 앱의 맥락 팁 규칙(한 번, 하루 하나)을 따르고, 권한 꺼짐은 고칠 때까지 하루 한 번 먼저 띄움
 */
@Composable
internal fun AutoTipRow(
    tip: AutoTip?,
    onTurnOn: () -> Unit,
    onOpenSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (tip) {
        AutoTip.INTRO ->
            ContextTipBar(
                ContextTip.AUTO_FILL,
                stringResource(Res.string.tip_auto_fill),
                modifier,
                action = stringResource(Res.string.tip_auto_fill_on),
                onAction = onTurnOn
            )

        AutoTip.PERMISSION_OFF ->
            DiaryTip(
                stringResource(Res.string.tip_location_off),
                stringResource(Res.string.write_close),
                onClose = onClose,
                modifier = modifier,
                action = stringResource(Res.string.write_place_settings),
                onAction = {
                    onClose()
                    onOpenSettings()
                }
            )

        null -> Unit
    }
}

/**
 * 날씨 시트·옆 칸의 자동 입력 한 줄
 * 가져오는 중, 자동으로 넣은 값, 못 가져온 까닭 가운데 하나
 */
@Composable
internal fun WeatherAutoLine(
    slot: AutoSlot,
    weatherAuto: Boolean,
    onRetry: () -> Unit,
    onOpenSettings: (locationOff: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    when (slot) {
        AutoSlot.Finding ->
            DiaryNoteLine(stringResource(Res.string.write_weather_fetching), modifier, loading = true, animated = !rememberReduceMotion())

        is AutoSlot.Failed -> {
            val (text, settings) =
                when (slot.reason) {
                    AutoFillFailure.OFFLINE -> Res.string.write_auto_offline to null
                    AutoFillFailure.LOCATION_OFF -> Res.string.write_auto_location_off to true
                    AutoFillFailure.PERMISSION -> Res.string.write_auto_permission_off to false
                    AutoFillFailure.NOT_FOUND, AutoFillFailure.FAILED -> Res.string.write_weather_failed to null
                }
            DiaryNoteLine(
                stringResource(text),
                modifier,
                action = stringResource(if (settings == null) Res.string.write_auto_retry else Res.string.write_place_settings),
                onAction = { if (settings == null) onRetry() else onOpenSettings(settings) }
            )
        }

        AutoSlot.Idle -> if (weatherAuto) DiaryNoteLine(stringResource(Res.string.write_weather_auto), modifier)
    }
}
