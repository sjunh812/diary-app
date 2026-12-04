package org.sjhstudio.diary.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import kotlin.math.abs

/**
 * 글꼴 세로 메트릭(글자 크기 1 기준, 기준선 위가 +)
 * [ascent]·[descent]는 글꼴이 정한 줄 상자, [inkTop]·[inkBottom]은 한글 잉크 범위
 * 글꼴마다 잉크 크기와 줄 상자 안 자리가 달라 같은 글자 크기·가운데 정렬로는 크기가 제각각이고 위아래로 쏠림
 */
@Immutable
data class DiaryFontMetrics(val ascent: Float, val descent: Float, val inkTop: Float, val inkBottom: Float) {
    companion object {
        /** 기준 글꼴. 잉크가 줄 상자 가운데에 있음 */
        val Pretendard = DiaryFontMetrics(ascent = 0.952f, descent = 0.241f, inkTop = 0.777f, inkBottom = -0.064f)
    }
}

/** 글꼴과 그 메트릭. 메트릭이 없으면(시스템 글꼴) 줄 상자 가운데 정렬 그대로 */
@Immutable
data class DiaryTypeface(val family: FontFamily, val metrics: DiaryFontMetrics?)

/** [typeface]로 바꾸고 글자 크기와 세로 자리를 그 글꼴에 맞춤 */
fun TextStyle.withTypeface(typeface: DiaryTypeface): TextStyle = copy(fontFamily = typeface.family).fittedTo(typeface.metrics)

/**
 * 글꼴 메트릭에 맞춘 글자 크기와 세로 자리
 * 한글 잉크 높이가 Pretendard와 같아지게 글자 크기를 맞춤(CSS font-size-adjust와 같은 생각). 줄 높이는 토큰 그대로
 * 잉크 가운데가 줄 가운데에 오게 줄 높이 안 남는 자리를 위아래로 나눔
 */
internal fun TextStyle.fittedTo(metrics: DiaryFontMetrics?): TextStyle {
    if (metrics == null || !fontSize.isSp || !lineHeight.isSp) return this
    val size = fontSize.value * metrics.sizeScale
    return copy(
        fontSize = size.sp,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment(metrics.topRatio(lineHeight.value / size)),
            trim = LineHeightStyle.Trim.None
        )
    )
}

/**
 * 한글 잉크 높이를 Pretendard에 맞추는 글자 크기 배율
 * 본문 줄 높이 안에서 잉크를 가운데에 둘 수 있는 데까지만 키움
 * 줄 상자에 비해 잉크가 아주 작고 아래에 있는 글꼴(나눔손글씨 응원해)은 끝까지 키우면 가운데로 올릴 자리가 없음
 */
internal val DiaryFontMetrics.sizeScale: Float
    get() {
        val match = DiaryFontMetrics.Pretendard.inkHeight / inkHeight
        // 잉크 가운데를 줄 가운데에 두려면 남는 자리가 줄 상자 가운데와 잉크 가운데 차의 두 배는 있어야 함
        val offset = abs((ascent - descent) / 2 - (inkTop + inkBottom) / 2)
        val fits = READING_LINE / (ascent + descent + 2 * offset)
        return minOf(match, fits)
    }

private val DiaryFontMetrics.inkHeight: Float get() = inkTop - inkBottom

/** 줄 높이 [line](글자 크기 1 기준) 안 남는 자리 가운데 위에 둘 몫. 잉크 가운데가 줄 가운데에 옴 */
internal fun DiaryFontMetrics.topRatio(line: Float): Float {
    val spare = line - ascent - descent
    if (spare == 0f) return CENTER
    return ((line / 2 - ascent + (inkTop + inkBottom) / 2) / spare).coerceIn(0f, 1f)
}

private const val CENTER = 0.5f

/** 일기 본문 토큰 줄 높이 ÷ 글자 크기(28/17) */
private const val READING_LINE = 28f / 17f
