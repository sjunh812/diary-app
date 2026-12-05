package org.sjhstudio.diary.feature.home.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.ui.streak.ShareRatio
import org.sjhstudio.diary.feature.home.StreakShareScreen
import org.sjhstudio.diary.feature.home.StreakShareUiState

private val week =
    StreakShareUiState(
        anniversary = Anniversary.StreakDays(7, LocalDate(2026, 11, 29)),
        art = StreakArt.Days(listOf(Mood.GOOD, null, Mood.MEH, Mood.TIRED, null, Mood.COOL, Mood.LAUGH))
    )

@Composable
private fun Sample(state: StreakShareUiState, dark: Boolean = false) = DiaryTheme(darkTheme = dark) {
    StreakShareScreen(
        state = state,
        layer = rememberGraphicsLayer(),
        onBack = {},
        onBackground = {},
        onRatio = {},
        onShare = {},
        onCancelReward = {},
        onWatch = {},
        onRemoveAds = {}
    )
}

@Preview(name = "공유 화면 · 라이트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun Light() = Sample(week)

@Preview(name = "공유 화면 · 다크 · 밤 배경", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun Dark() = Sample(week.copy(background = DiaryShareBackground.Night), dark = true)

@Preview(name = "공유 화면 · 1:1", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun Square() = Sample(week.copy(ratio = ShareRatio.Square))

@Preview(name = "공유 화면 · 광고 받는 중", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun Preparing() = Sample(week.copy(preparing = true))

@Preview(name = "공유 화면 · 광고 안내 시트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun Reward() = Sample(week.copy(rewardSheet = true))
