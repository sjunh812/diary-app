package org.sjhstudio.diary.core.ui

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

// 기분 칸: 얼굴 사이와 바깥(시트 가장자리 → 얼굴)이 같고, 24보다 좁아지지 않음
class MoodCellWidthTest {
    private val face = 44.dp
    private val edge = 24.dp

    // 시트 가장자리에서 첫 얼굴까지와 얼굴 사이
    private fun spacing(content: Dp): Pair<Dp, Dp> {
        val cell = moodCellWidth(content, edge)
        val gap = cell - face
        val firstFace = (content - cell * 5) / 2 + gap / 2 + edge
        return firstFace to gap
    }

    private fun near(a: Dp, b: Dp) = abs(a.value - b.value) < 0.01f

    @Test
    fun outerEqualsInnerOnCommonPhones() {
        // 390·411·440 폰의 시트 내용 폭(시트 폭 − 10×2 − 24×2)
        for (content in listOf(322.dp, 343.dp, 372.dp)) {
            val (outer, inner) = spacing(content)
            assertTrue(near(outer, inner), "$content: 바깥 $outer, 사이 $inner")
            assertTrue(outer >= edge)
        }
    }

    @Test
    fun narrowPhoneKeepsEdgeAndShrinksInnerGap() {
        val (outer, inner) = spacing(292.dp)
        assertTrue(near(outer, edge), "바깥 $outer")
        assertTrue(inner < edge)
    }
}
