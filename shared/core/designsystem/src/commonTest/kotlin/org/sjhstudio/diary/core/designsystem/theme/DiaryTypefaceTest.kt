package org.sjhstudio.diary.core.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DiaryTypefaceTest {
    private val reading = TextStyle(fontSize = 17.sp, lineHeight = 28.sp)
    private val busan = DiaryFontMetrics(1.130f, 0.385f, 0.789f, -0.161f)
    private val cheer = DiaryFontMetrics(0.920f, 0.230f, 0.528f, -0.075f)
    private val wiseelist = DiaryFontMetrics(0.800f, 0.200f, 0.664f, -0.060f)

    // 줄 맨 위에서 잉크 가운데까지(글자 크기 1 기준)
    private fun DiaryFontMetrics.inkCenterFromTop(line: Float): Float {
        val baseline = (line - ascent - descent) * topRatio(line) + ascent
        return baseline - (inkTop + inkBottom) / 2
    }

    private fun TextStyle.inkHeight(metrics: DiaryFontMetrics) = fontSize.value * (metrics.inkTop - metrics.inkBottom)

    @Test
    fun pretendard_is_left_at_token_size_and_centered() {
        val pretendard = DiaryFontMetrics.Pretendard
        val fitted = reading.fittedTo(pretendard)
        assertEquals(17f, fitted.fontSize.value, 0.01f)
        assertEquals(0.5f, pretendard.topRatio(28f / 17), 0.02f)
    }

    @Test
    fun hangul_is_drawn_as_tall_as_pretendard() {
        val target = reading.inkHeight(DiaryFontMetrics.Pretendard)
        for (metrics in listOf(busan, wiseelist)) {
            assertEquals(target, reading.fittedTo(metrics).inkHeight(metrics), 0.01f, "$metrics")
        }
    }

    @Test
    fun tiny_low_ink_grows_only_while_it_can_stay_centered() {
        val fitted = reading.fittedTo(cheer)
        assertTrue(fitted.inkHeight(cheer) < reading.inkHeight(DiaryFontMetrics.Pretendard))
        assertTrue(fitted.fontSize.value > 17f * 1.15f)
        val line = 28f / fitted.fontSize.value
        assertTrue(abs(cheer.inkCenterFromTop(line) - line / 2) < 0.001f)
    }

    @Test
    fun line_height_stays_the_token() {
        for (metrics in listOf(busan, cheer, wiseelist)) assertEquals(28f, reading.fittedTo(metrics).lineHeight.value, 0.01f)
    }

    @Test
    fun ink_center_sits_on_line_center_for_every_font() {
        for (metrics in listOf(busan, cheer, wiseelist)) {
            val line = 28f / reading.fittedTo(metrics).fontSize.value
            assertTrue(abs(metrics.inkCenterFromTop(line) - line / 2) < 0.001f, "$metrics")
        }
    }

    @Test
    fun fitted_style_uses_the_computed_position() {
        val fitted = reading.fittedTo(busan)
        val expected = LineHeightStyle(LineHeightStyle.Alignment(busan.topRatio(28f / fitted.fontSize.value)), LineHeightStyle.Trim.None)
        assertEquals(expected, fitted.lineHeightStyle)
    }

    @Test
    fun system_font_without_metrics_is_left_as_is() {
        assertEquals(reading, reading.fittedTo(null))
    }
}
