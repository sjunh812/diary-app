package org.sjhstudio.diary.core.ui.streak

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme

/**
 * 그림 색. 앱 안은 고른 테마, 공유 이미지는 배경을 따름(스펙 016 FR-007)
 * [empty]는 연속 밖 달 칸, [noMood]는 기분 없이 쓴 날
 * [bar]·[track]은 쓴 날 막대 채움과 365일 바탕, [value]는 막대 옆 일수
 */
@Immutable
data class StreakArtColors(
    val empty: Color,
    val noMood: Color,
    val check: Color,
    val label: Color,
    val count: Color,
    val bar: Color,
    val track: Color,
    val value: Color
) {
    companion object {
        @Composable
        @ReadOnlyComposable
        fun app(): StreakArtColors {
            val colors = DiaryTheme.colors
            return StreakArtColors(
                empty = colors.sunken,
                noMood = colors.selected,
                check = colors.accentText,
                label = colors.textTertiary,
                count = colors.textSecondary,
                bar = colors.toneGood,
                track = colors.toneNeutral,
                value = colors.textPrimary
            )
        }

        fun share(background: DiaryShareBackground): StreakArtColors = StreakArtColors(
            empty = background.empty,
            noMood = background.noMood,
            check = background.check,
            label = background.textSecondary,
            count = background.textSecondary,
            bar = background.check,
            track = background.noMood,
            value = background.text
        )
    }
}
