package org.sjhstudio.diary.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant

class StreakTest {
    private val today = LocalDate(2026, 12, 5)

    private fun day(back: Int) = today.minus(DatePeriod(days = back))

    private fun days(vararg back: Int) = back.map(::day)

    private fun span(from: Int, to: Int) = (from downTo to).map(::day)

    @Test
    fun written_today_counts_through_today() {
        val streak = Streak.of(span(6, 0), today)
        assertEquals(7, streak.current)
        assertTrue(streak.writtenToday)
        assertEquals(day(6), streak.start)
    }

    /** 오늘 아직이면 어제까지 센 값을 그대로 보임 */
    @Test
    fun not_yet_today_counts_through_yesterday() {
        val streak = Streak.of(span(6, 1), today)
        assertEquals(6, streak.current)
        assertFalse(streak.writtenToday)
        assertEquals(day(6), streak.start)
    }

    @Test
    fun yesterday_empty_means_no_streak() {
        val streak = Streak.of(span(9, 2), today)
        assertEquals(0, streak.current)
        assertNull(streak.start)
        assertEquals(8, streak.longest)
        assertEquals(8, streak.daysWritten)
        assertTrue(streak.brokenBefore)
    }

    /** 자정을 넘기면 같은 기록이 새 날 기준으로 다시 세어짐 */
    @Test
    fun midnight_turns_today_into_yesterday() {
        val written = span(4, 0)
        assertTrue(Streak.of(written, today).writtenToday)
        val tomorrow = today.plus(DatePeriod(days = 1))
        assertEquals(5, Streak.of(written, tomorrow).current)
        assertFalse(Streak.of(written, tomorrow).writtenToday)
        assertEquals(0, Streak.of(written, tomorrow.plus(DatePeriod(days = 1))).current)
    }

    /** 앞날짜 일기는 그날이 와야 셈 */
    @Test
    fun future_entries_wait_for_their_day() {
        val written = span(5, 1) + today.plus(DatePeriod(days = 1))
        val streak = Streak.of(written, today)
        assertEquals(5, streak.current)
        assertFalse(streak.writtenToday)
        assertEquals(5, streak.daysWritten)
        assertEquals(5, streak.longest)
        assertFalse(streak.brokenBefore)

        assertEquals(7, Streak.of(written + today, today.plus(DatePeriod(days = 1))).current)
    }

    /** 빈 날을 지난 날짜로 메우면 두 연속이 하나로 이어짐 */
    @Test
    fun back_filling_a_gap_joins_two_runs() {
        val written = span(10, 4) + span(2, 0)
        val before = Streak.of(written, today)
        assertEquals(3, before.current)
        assertTrue(before.brokenBefore)

        val after = Streak.of(written + day(3), today)
        assertEquals(11, after.current)
        assertEquals(day(10), after.start)
        assertFalse(after.brokenBefore)
    }

    @Test
    fun longest_run_and_days_written_ignore_duplicates() {
        val written = span(30, 21) + span(15, 13) + days(0, 0, 15)
        val streak = Streak.of(written, today)
        assertEquals(10, streak.longest)
        assertEquals(14, streak.daysWritten)
        assertEquals(1, streak.current)
    }

    @Test
    fun broken_before_only_with_days_outside_the_run() {
        assertFalse(Streak.of(span(3, 0), today).brokenBefore)
        assertTrue(Streak.of(span(3, 0) + day(5), today).brokenBefore)
        assertFalse(Streak.of(emptyList(), today).brokenBefore)
        assertEquals(Streak.NONE, Streak.of(listOf(today.plus(DatePeriod(days = 3))), today))
    }

    /** 고급 통계 습관 칸도 같은 함수 */
    @Test
    fun advanced_stats_uses_the_same_longest_run() {
        val written = span(30, 21) + span(15, 13)
        val rows = written.map { StatsEntry(it, 21, null, null, null) }
        assertEquals(Streak.of(written, today).longest, advancedStats(rows).habit.longestRun)
    }

    @Test
    fun streak_ladder() {
        val ladder = (1..12_000).filter(MilestoneLadder.STREAK::isMilestone)
        assertEquals(listOf(7, 30, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000, 1500, 2000), ladder.take(15))
        assertFalse(MilestoneLadder.STREAK.isMilestone(14))
        assertFalse(MilestoneLadder.STREAK.isMilestone(365))
        assertFalse(MilestoneLadder.STREAK.isMilestone(1100))
        assertEquals(listOf(9000, 9500, 10_000), ladder.takeLast(3))
        assertTrue(MilestoneLadder.STREAK.isMilestone(20_000))
        assertFalse(MilestoneLadder.STREAK.isMilestone(10_500))
        assertFalse(MilestoneLadder.STREAK.isMilestone(15_000))
    }

    @Test
    fun days_written_ladder_starts_at_100() {
        val ladder = (1..2000).filter(MilestoneLadder.DAYS_WRITTEN::isMilestone)
        assertEquals(listOf(100, 200, 300, 400, 500, 600, 700, 800, 900, 1000, 1500, 2000), ladder)
        assertFalse(MilestoneLadder.DAYS_WRITTEN.isMilestone(7))
        assertFalse(MilestoneLadder.DAYS_WRITTEN.isMilestone(50))
        assertTrue(MilestoneLadder.DAYS_WRITTEN.isMilestone(30_000))
    }

    @Test
    fun crossing_returns_only_the_biggest() {
        assertEquals(7, MilestoneLadder.STREAK.crossed(6, 7))
        assertEquals(30, MilestoneLadder.STREAK.crossed(5, 31))
        assertEquals(50, MilestoneLadder.STREAK.crossed(0, 99))
        assertEquals(1500, MilestoneLadder.STREAK.crossed(1000, 1500))
        assertNull(MilestoneLadder.STREAK.crossed(1000, 1499))
        assertEquals(20_000, MilestoneLadder.STREAK.crossed(10_000, 20_000))
        assertNull(MilestoneLadder.STREAK.crossed(10_000, 19_999))
        assertNull(MilestoneLadder.STREAK.crossed(7, 7))
        assertNull(MilestoneLadder.STREAK.crossed(0, 6))
        assertNull(MilestoneLadder.DAYS_WRITTEN.crossed(0, 99))
        assertEquals(1000, MilestoneLadder.DAYS_WRITTEN.crossed(850, 1200))
    }

    private fun streak(current: Int, daysWritten: Int = current, start: LocalDate = day(current - 1)) = Streak(
        current = current,
        writtenToday = true,
        start = start.takeIf { current > 0 },
        longest = current,
        daysWritten = daysWritten,
        brokenBefore = daysWritten > current
    )

    @Test
    fun first_milestone_in_a_run_shows() {
        assertEquals(Anniversary.StreakDays(7, day(6)), anniversaryToShow(streak(7), ShownMilestones()))
        assertNull(anniversaryToShow(streak(6), ShownMilestones()))
    }

    /** 빈 날을 메워 7과 30을 한 번에 넘으면 30만 */
    @Test
    fun several_milestones_at_once_show_the_biggest() {
        assertEquals(Anniversary.StreakDays(30, day(30)), anniversaryToShow(streak(31), ShownMilestones()))
    }

    /** 지웠다 다시 써 같은 숫자가 되어도 다시 띄우지 않음 */
    @Test
    fun same_run_never_shows_a_milestone_twice() {
        val shown = ShownMilestones(streak = 7, streakStart = day(6))
        assertNull(anniversaryToShow(streak(7), shown))
        assertNull(anniversaryToShow(streak(29, start = day(6)), shown.copy(streakStart = day(6))))
    }

    /** 빈 날을 메워 첫날이 앞당겨져도 같은 연속 */
    @Test
    fun joined_run_keeps_its_shown_milestone() {
        val shown = ShownMilestones(streak = 7, streakStart = day(6))
        assertNull(anniversaryToShow(streak(20, daysWritten = 20), shown))
        assertEquals(Anniversary.StreakDays(30, day(29)), anniversaryToShow(streak(30), shown))
    }

    /** 끊겼다 새로 시작하면 7일부터 다시 */
    @Test
    fun new_run_after_a_break_starts_again_from_seven() {
        val shown = ShownMilestones(streak = 30, streakStart = day(60), daysWritten = 0)
        assertEquals(Anniversary.StreakDays(7, day(6)), anniversaryToShow(streak(7, daysWritten = 37), shown))
    }

    @Test
    fun days_written_card_only_after_a_break() {
        // 끊긴 적 없으면 100일째도 연속 카드만. 쓴 날 100은 함께 본 것으로
        assertEquals(
            Anniversary.StreakDays(100, day(99), daysWritten = 100),
            anniversaryToShow(streak(100), ShownMilestones(streak = 50, streakStart = day(99)))
        )
        val broken = streak(3, daysWritten = 100)
        assertEquals(Anniversary.WrittenDays(100), anniversaryToShow(broken, ShownMilestones()))
        assertNull(anniversaryToShow(broken, ShownMilestones(daysWritten = 100)))
    }

    /** 같은 저장에 둘 다 넘으면 연속 카드만, 쓴 날 기념일은 함께 본 것으로 */
    @Test
    fun streak_card_wins_over_days_written() {
        val both = streak(7, daysWritten = 200)
        assertEquals(Anniversary.StreakDays(7, day(6), daysWritten = 200), anniversaryToShow(both, ShownMilestones(daysWritten = 100)))
    }

    /** 연속 중 넘은 쓴 날을 적어 두어, 끊긴 뒤 다시 써도 지난 100일 카드가 뜨지 않음 */
    @Test
    fun days_written_passed_in_a_run_is_not_shown_after_a_break() {
        val card = anniversaryToShow(streak(100), ShownMilestones(streak = 50, streakStart = day(99)))
        val shown = ShownMilestones(streak = 100, streakStart = day(99), daysWritten = (card as Anniversary.StreakDays).daysWritten ?: 0)
        assertNull(anniversaryToShow(streak(1, daysWritten = 121), shown))
    }

    /** 복원 뒤 지난 기념일: 같은 연속은 큰 쪽, 다른 연속은 지난 쪽 */
    @Test
    fun restored_milestones_merge_with_shown() {
        val shown = ShownMilestones(streak = 30, streakStart = day(29), daysWritten = 100)
        assertEquals(shown, shown.withPassed(ShownMilestones(streak = 7, streakStart = day(40), daysWritten = 0)))
        assertEquals(
            ShownMilestones(streak = 100, streakStart = day(120), daysWritten = 200),
            shown.withPassed(ShownMilestones(streak = 100, streakStart = day(120), daysWritten = 200))
        )
        val other = ShownMilestones(streak = 7, streakStart = day(400), daysWritten = 0)
        assertEquals(ShownMilestones(streak = 30, streakStart = day(29), daysWritten = 0), other.withPassed(ShownMilestones(30, day(29))))
        assertEquals(shown, shown.withPassed(ShownMilestones()))
    }

    @Test
    fun no_streak_means_only_days_written_can_show() {
        val none = Streak.of(span(120, 2), today)
        assertEquals(Anniversary.WrittenDays(100), anniversaryToShow(none, ShownMilestones(streak = 100, streakStart = day(120))))
    }

    @Test
    fun recent_days_end_today() {
        val moods = mapOf(day(0) to Mood.GOOD, day(2) to null, day(6) to Mood.SAD, day(7) to Mood.BAD)
        val recent = recentDays(today, moods)
        assertEquals((6 downTo 0).map(::day), recent.map { it.date })
        assertEquals(RecentDay(day(6), written = true, mood = Mood.SAD), recent.first())
        assertEquals(RecentDay(day(2), written = true, mood = null), recent[4])
        assertEquals(RecentDay(day(1), written = false, mood = null), recent[5])
        assertEquals(RecentDay(today, written = true, mood = Mood.GOOD), recent.last())
        assertEquals(DateRange(day(6), today), recentDaysRange(today))
    }

    private val zone = TimeZone.of("Asia/Seoul")

    private fun at(date: LocalDate, hour: Int, minute: Int = 10, writtenOn: LocalDate = date): WrittenAt =
        WrittenAt(date, LocalDateTime(writtenOn.year, writtenOn.month, writtenOn.day, hour, minute).toInstant(zone))

    @Test
    fun usual_hour_is_the_most_common_bucket() {
        val latest = List(4) { at(day(it), 22) } + List(3) { at(day(it + 4), 8, minute = 59) }
        assertEquals(22, usualHour(latest, zone))
        assertEquals(23, streakReminderHour(usualHour(latest, zone)))
    }

    @Test
    fun fewer_than_five_same_day_entries_fall_back_to_21() {
        // 지난 날짜로 쓴 일기는 평소 시각에 넣지 않음
        val latest = List(4) { at(day(it), 7) } + List(6) { at(day(it + 10), 7, writtenOn = today) }
        assertEquals(21, usualHour(latest, zone))
        assertEquals(22, streakReminderHour(21))
    }

    /** 최근 30편만 봄 */
    @Test
    fun only_the_latest_thirty_entries_count() {
        val latest = List(30) { at(day(it), if (it < 10) 9 else 13) } + List(20) { at(day(it + 30), 9) }
        assertEquals(13, usualHour(latest, zone))
    }

    @Test
    fun reminder_hour_is_capped_at_23() {
        val late = List(5) { at(day(it), 23) }
        assertEquals(23, usualHour(late, zone))
        assertEquals(23, streakReminderHour(usualHour(late, zone)))
        assertEquals(1, streakReminderHour(0))
    }

    /** 시간대를 따라 저장 시각의 날짜와 시가 바뀜 */
    @Test
    fun usual_hour_follows_the_device_zone() {
        val utcNight = List(5) { WrittenAt(day(it), Instant.parse("${day(it)}T16:30:00Z")) }
        assertEquals(16, usualHour(utcNight, TimeZone.UTC))
        // 서울에서는 다음 날 새벽 1시 반이라 그날 날짜로 쓴 일기가 아님
        assertEquals(21, usualHour(utcNight, zone))
    }
}
