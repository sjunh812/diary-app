package org.sjhstudio.diary.feature.home.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.feature.home.StreakSheet
import org.sjhstudio.diary.feature.home.StreakSheetState

private val Today = LocalDate(2026, 12, 5)
private val Moods = listOf(Mood.GOOD, Mood.CALM, null, Mood.TIRED, Mood.LAUGH, Mood.PROUD, Mood.GOOD)

private fun recent(writtenToday: Boolean) = Moods.mapIndexed { index, mood ->
    val date = Today.minus(DatePeriod(days = Moods.lastIndex - index))
    val written = writtenToday || index < Moods.lastIndex
    RecentDay(date, written, mood.takeIf { written })
}

private fun state(writtenToday: Boolean): StreakSheetState {
    val current = if (writtenToday) 12 else 11
    val streak =
        Streak(
            current = current,
            writtenToday = writtenToday,
            start = LocalDate(2026, 11, 24),
            longest = 31,
            daysWritten = 184,
            brokenBefore = true
        )
    return StreakSheetState(streak, recent(writtenToday))
}

@Composable
private fun Sheet(dark: Boolean, writtenToday: Boolean = true) = DiaryTheme(darkTheme = dark) {
    StreakSheet(state(writtenToday), Today, onShare = {}, onDismiss = {})
}

@Preview(name = "기록 시트 · 라이트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun StreakSheetLight() = Sheet(dark = false)

@Preview(name = "기록 시트 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun StreakSheetDark() = Sheet(dark = true)

@Preview(name = "기록 시트 · 오늘 아직", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun StreakSheetNotYet() = Sheet(dark = false, writtenToday = false)

@Preview(name = "기록 시트 · 오늘 아직 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun StreakSheetNotYetDark() = Sheet(dark = true, writtenToday = false)

@Preview(name = "기록 시트 · 영어", locale = "en", widthDp = 390, heightDp = 844)
@Composable
private fun StreakSheetEnglish() = Sheet(dark = false)

@Preview(name = "기록 시트 · 큰 글자", locale = "ko", widthDp = 390, heightDp = 844, fontScale = 2f)
@Composable
private fun StreakSheetLargeText() = Sheet(dark = false)
