package org.sjhstudio.diary.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * 공유 이미지 배경(`docs/design.md` 색 `share/<id>`, 스펙 016 FR-007)
 * 테마와 상관없이 늘 같은 값. 앱 화면에는 쓰지 않음
 * [noMood]는 기분 없는 날 원·칸: 배경과 색상·채도가 같고 밝기만 4% 낮춤(밤은 6% 높임)
 * 체크는 그 배경의 보조 글자색
 */
@Immutable
data class DiaryShareBackground(val id: String, val background: Color, val noMood: Color, val text: Color, val textSecondary: Color) {
    companion object {
        val Lavender = light(id = "lavender", background = Color(0xFFF3F0FC), noMood = Color(0xFFE5DFF9))
        val Paper = light(id = "paper", background = Color(0xFFF7F3EA), noMood = Color(0xFFF1EBDB))
        val Apricot = light(id = "apricot", background = Color(0xFFFBEFE7), noMood = Color(0xFFF8E3D6))
        val Blossom = light(id = "blossom", background = Color(0xFFF9EEF2), noMood = Color(0xFFF4DFE6))
        val Sage = light(id = "sage", background = Color(0xFFECF2EA), noMood = Color(0xFFE1EADD))
        val Mist = light(id = "mist", background = Color(0xFFEBF0F5), noMood = Color(0xFFDDE6EE))
        val Night =
            DiaryShareBackground(
                id = "night",
                background = Color(0xFF262A31),
                noMood = Color(0xFF333942),
                text = DarkDiaryColors.textPrimary,
                textSecondary = DarkDiaryColors.textSecondary
            )

        /** 고르는 순서 */
        val entries: List<DiaryShareBackground> = listOf(Lavender, Paper, Apricot, Blossom, Sage, Mist, Night)

        // 글자는 앱 테마의 글자색(밤은 다크)
        private fun light(id: String, background: Color, noMood: Color) = DiaryShareBackground(
            id = id,
            background = background,
            noMood = noMood,
            text = LightDiaryColors.textPrimary,
            textSecondary = LightDiaryColors.textSecondary
        )
    }
}
