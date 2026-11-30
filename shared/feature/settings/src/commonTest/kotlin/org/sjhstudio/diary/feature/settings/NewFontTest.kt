package org.sjhstudio.diary.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.sjhstudio.diary.core.model.DiaryFont

// "새 글꼴" 꼬리표는 그 글꼴이 들어온 기능 업데이트 동안만
class NewFontTest {
    @Test
    fun kyobo_is_new_only_during_its_feature_release() {
        assertEquals(setOf(DiaryFont.KYOBO_2019), newFontsIn("2.4.0"))
        assertEquals(setOf(DiaryFont.KYOBO_2019), newFontsIn("2.4.3"))
        assertTrue(newFontsIn("2.3.0").isEmpty())
        assertTrue(newFontsIn("2.5.0").isEmpty())
    }

    @Test
    fun the_new_font_is_in_the_list_with_a_size_and_a_name_picture() {
        assertTrue(DiaryFont.KYOBO_2019 in FONT_ORDER)
        assertEquals(7.4, FONT_DOWNLOAD_MB[DiaryFont.KYOBO_2019])
        assertTrue(DiaryFont.KYOBO_2019.namePreview(korean = true) != null)
        assertTrue(FONT_NOTICES.any { it.font == DiaryFont.KYOBO_2019 && it.file == "kyobo_2019.txt" })
    }
}
