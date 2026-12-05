package org.sjhstudio.diary.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

class StreakArtTest {
    private fun run(start: LocalDate, days: Int, mood: (Int) -> Mood?): Map<LocalDate, DayMood> = (0 until days).associate {
        val date = start.plus(DatePeriod(days = it))
        val chosen = mood(it)
        date to DayMood(date, chosen, count = 1)
    }

    @Test
    fun drawing_kind_follows_the_ladder() {
        assertEquals(DayArtKind.Faces, DayArtKind.of(7))
        assertEquals(DayArtKind.SmallFaces, DayArtKind.of(30))
        assertEquals(DayArtKind.SmallFaces, DayArtKind.of(50))
        assertEquals(DayArtKind.Grid, DayArtKind.of(100))
        assertEquals(DayArtKind.Dots, DayArtKind.of(200))
        assertEquals(DayArtKind.Dots, DayArtKind.of(365))
    }

    /** 하루 한 칸, 기분 없이 쓴 날은 null */
    @Test
    fun a_week_keeps_each_day_and_days_without_mood() {
        val start = LocalDate(2026, 11, 29)
        val art = streakArt(start, 7, run(start, 7) { if (it == 2) null else Mood.GOOD })
        assertIs<StreakArt.Days>(art)
        assertEquals(7, art.moods.size)
        assertNull(art.moods[2])
        assertEquals(Mood.GOOD, art.moods[6])
    }

    /** 일기 날짜가 빠진 칸(읽지 못한 줄)도 자리는 지킴 */
    @Test
    fun a_missing_day_keeps_its_place() {
        val start = LocalDate(2026, 11, 29)
        val art = streakArt(start, 7, run(start, 7) { Mood.SAD } - start.plus(DatePeriod(days = 3)))
        assertIs<StreakArt.Days>(art)
        assertEquals(7, art.moods.size)
        assertNull(art.moods[3])
    }

    /** 1년 넘으면 한 해 한 줄, 걸친 달은 쓴 날만큼, 연속 밖 달은 빈 칸 */
    @Test
    fun over_a_year_draws_months_by_year() {
        val start = LocalDate(2025, 8, 16)
        val days = 400
        val art = streakArt(start, days, run(start, days) { Mood.COOL })
        assertIs<StreakArt.Months>(art)
        assertEquals(listOf(2025, 2026), art.years.map { it.year })
        val first = art.years[0].months
        assertNull(first[6])
        val august = first[7]!!
        assertEquals(15f / 31f, august.from)
        assertEquals(1f, august.to)
        assertEquals(Mood.COOL, august.mood)
        // 2026-09-19에 끝남
        val last = art.years[1].months
        assertEquals(0f, last[8]!!.from)
        assertEquals(19f / 30f, last[8]!!.to)
        assertNull(last[9])
    }

    /** 칸 색은 그 달에 가장 많이 고른 기분, 한 달 내내 없으면 null */
    @Test
    fun month_color_is_the_most_chosen_mood() {
        val start = LocalDate(2025, 1, 1)
        val days = 400
        val moods =
            run(start, days) { if (it < 31) null else Mood.GOOD }.mapValues { (date, day) ->
                if (date.month.ordinal == 1 && date.day <= 20) day.copy(mood = Mood.SAD, moods = listOf(Mood.SAD, Mood.SAD)) else day
            }
        val art = streakArt(start, days, moods) as StreakArt.Months
        assertNull(art.years[0].months[0]!!.mood)
        assertEquals(Mood.SAD, art.years[0].months[1]!!.mood)
        assertEquals(Mood.GOOD, art.years[0].months[2]!!.mood)
    }

    /** 쓴 날은 해마다 날수 하나 */
    @Test
    fun written_days_are_grouped_by_year() {
        val moods =
            run(LocalDate(2023, 12, 30), 4) { listOf(Mood.GOOD, null, Mood.SAD, Mood.SAD)[it] } +
                run(LocalDate(2024, 6, 1), 2) { Mood.GOOD }
        val art = writtenArt(moods)
        assertEquals(listOf(2023, 2024), art.years.map { it.year })
        assertEquals(YearWritten(2023, 2, 365), art.years[0])
        assertEquals(YearWritten(2024, 4, 366), art.years[1])
    }

    @Test
    fun streak_range_ends_on_the_last_day() {
        assertEquals(DateRange(LocalDate(2026, 11, 29), LocalDate(2026, 12, 5)), streakRange(LocalDate(2026, 11, 29), 7))
    }
}
