package org.sjhstudio.diary.core.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.DayMood
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.model.streakArt
import org.sjhstudio.diary.core.model.writtenArt
import org.sjhstudio.diary.core.ui.streak.AnniversaryCardContent
import org.sjhstudio.diary.core.ui.streak.ShareRatio
import org.sjhstudio.diary.core.ui.streak.StreakShareImage

private val moods = listOf(Mood.GOOD, Mood.LAUGH, Mood.MEH, Mood.TIRED, Mood.GOOD, Mood.COOL, Mood.LAUGH, Mood.SAD, Mood.CALM)

/** [days]일 연속. 다섯째 날마다 기분 없이 씀 */
private fun run(start: LocalDate, days: Int): Map<LocalDate, DayMood> = (0 until days).associate {
    val date = start.plus(DatePeriod(days = it))
    val mood = if (it % 5 == 1) null else moods[it % moods.size]
    date to DayMood(date, mood, count = 1)
}

private val weekStart = LocalDate(2026, 11, 29)
private val week = Anniversary.StreakDays(7, weekStart)
private val weekArt = streakArt(weekStart, 7, run(weekStart, 7))
private val fiftyStart = LocalDate(2026, 10, 17)
private val fifty = Anniversary.StreakDays(50, fiftyStart)
private val hundredStart = LocalDate(2026, 8, 28)
private val hundred = Anniversary.StreakDays(100, hundredStart)
private val dotsStart = LocalDate(2026, 2, 18)
private val dots = Anniversary.StreakDays(300, dotsStart)
private val yearsStart = LocalDate(2018, 8, 15)
private val years = Anniversary.StreakDays(3000, yearsStart)
private val written = Anniversary.WrittenDays(1000)
private val writtenSample = writtenArt(run(LocalDate(2022, 3, 1), 1720).filterKeys { it.dayOfYear % 3 != 0 })

@Composable
private fun Card(anniversary: Anniversary, art: StreakArt?, dark: Boolean = false) = DiaryTheme(darkTheme = dark) {
    Box(Modifier.background(DiaryTheme.colors.scrim).padding(24.dp)) {
        Box(Modifier.width(342.dp).background(DiaryTheme.colors.surface)) {
            AnniversaryCardContent(anniversary, art, onShare = {}, onConfirm = {})
        }
    }
}

private fun artOf(anniversary: Anniversary.StreakDays) =
    streakArt(anniversary.start, anniversary.days, run(anniversary.start, anniversary.days))

@Preview(name = "기념일 카드 · 7일 · 라이트", locale = "ko")
@Composable
private fun WeekLight() = Card(week, weekArt)

@Preview(name = "기념일 카드 · 7일 · 다크", locale = "ko")
@Composable
private fun WeekDark() = Card(week, weekArt, dark = true)

@Preview(name = "기념일 카드 · 50일 · 작은 얼굴", locale = "ko")
@Composable
private fun Fifty() = Card(fifty, artOf(fifty))

@Preview(name = "기념일 카드 · 100일 · 얼굴 10×10", locale = "ko")
@Composable
private fun Hundred() = Card(hundred, artOf(hundred))

@Preview(name = "기념일 카드 · 300일 · 기분 색 점", locale = "ko")
@Composable
private fun Dots() = Card(dots, artOf(dots))

@Preview(name = "기념일 카드 · 3,000일 · 달 칸 · 다크", locale = "ko")
@Composable
private fun Years() = Card(years, artOf(years), dark = true)

@Preview(name = "기념일 카드 · 지금까지 쓴 날 1,000일", locale = "ko")
@Composable
private fun Written() = Card(written, writtenSample)

@Preview(name = "기념일 카드 · 그림 못 읽음", locale = "ko")
@Composable
private fun NoArt() = Card(week, null)

@Preview(name = "기념일 카드 · 7일 · 영어", locale = "en")
@Composable
private fun WeekEnglish() = Card(week, weekArt)

@Composable
private fun Share(anniversary: Anniversary, art: StreakArt?, background: DiaryShareBackground, ratio: ShareRatio = ShareRatio.Story) =
    DiaryTheme(darkTheme = false) { StreakShareImage(anniversary, art, background, ratio) }

@Preview(name = "공유 이미지 · 7일 · 라벤더", locale = "ko")
@Composable
private fun ShareLavender() = Share(week, weekArt, DiaryShareBackground.Lavender)

@Preview(name = "공유 이미지 · 7일 · 밤", locale = "ko")
@Composable
private fun ShareNight() = Share(week, weekArt, DiaryShareBackground.Night)

@Preview(name = "공유 이미지 · 100일 · 1:1 · 세이지", locale = "ko")
@Composable
private fun ShareSquare() = Share(hundred, artOf(hundred), DiaryShareBackground.Sage, ShareRatio.Square)

@Preview(name = "공유 이미지 · 3,000일 · 종이", locale = "ko")
@Composable
private fun ShareYears() = Share(years, artOf(years), DiaryShareBackground.Paper)

@Preview(name = "공유 이미지 · 지금까지 쓴 날 · 밤 · 1:1", locale = "ko")
@Composable
private fun ShareWritten() = Share(written, writtenSample, DiaryShareBackground.Night, ShareRatio.Square)
