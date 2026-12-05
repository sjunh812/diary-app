package org.sjhstudio.diary.core.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone

// 쓰기 알림 날·문구, 연속 알림 문구·때(스펙 016 FR-008, FR-009)
class ReminderTest {
    private val seoul = TimeZone.of("Asia/Seoul")
    private val today = LocalDate(2026, 12, 5)

    // 서울 2026-12-05 12:00
    private val noon = Instant.parse("2026-12-05T03:00:00Z")

    private fun streak(current: Int, writtenToday: Boolean) =
        Streak(current, writtenToday, start = today, longest = current, daysWritten = current, brokenBefore = false)

    @Test
    fun streak_copy_picks_each_body() {
        assertEquals(StreakReminderCopy(2, StreakReminderBody.FirstDay), StreakReminderCopy.of(1))
        assertEquals(StreakReminderCopy(3, StreakReminderBody.Hurdle), StreakReminderCopy.of(2))
        assertEquals(StreakReminderCopy(4, StreakReminderBody.KeepGoing), StreakReminderCopy.of(3))
        assertEquals(StreakReminderCopy(7, StreakReminderBody.BeforeMilestone(7)), StreakReminderCopy.of(6))
        assertEquals(StreakReminderCopy(30, StreakReminderBody.BeforeMilestone(30)), StreakReminderCopy.of(29))
        assertEquals(StreakReminderCopy(50, StreakReminderBody.BeforeMilestone(50)), StreakReminderCopy.of(49))
        assertEquals(StreakReminderCopy(100, StreakReminderBody.BeforeMilestone(100)), StreakReminderCopy.of(99))
        assertEquals(StreakReminderCopy(1_500, StreakReminderBody.BeforeMilestone(1_500)), StreakReminderCopy.of(1_499))
        assertEquals(StreakReminderCopy(8, StreakReminderBody.KeepGoing), StreakReminderCopy.of(7))
    }

    @Test
    fun only_seven_is_called_a_week() {
        assertTrue(StreakReminderBody.BeforeMilestone(7).isWeek)
        assertFalse(StreakReminderBody.BeforeMilestone(30).isWeek)
    }

    @Test
    fun yesterday_written_today_not_schedules_today_at_hour() {
        val plan = streakReminderPlan(streak(current = 2, writtenToday = false), hour = 22, now = noon, zone = seoul)
        assertEquals(StreakReminderPlan(Instant.parse("2026-12-05T13:00:00Z"), StreakReminderCopy.of(2)), plan)
    }

    @Test
    fun hour_already_passed_today_schedules_nothing() {
        val late = Instant.parse("2026-12-05T13:30:00Z")
        assertNull(streakReminderPlan(streak(current = 2, writtenToday = false), hour = 22, now = late, zone = seoul))
    }

    /** 오늘 쓰면 오늘 것은 지우고 내일 하나. 내일 문구는 오늘까지 센 날수로 */
    @Test
    fun today_written_schedules_tomorrow() {
        val plan = streakReminderPlan(streak(current = 3, writtenToday = true), hour = 21, now = noon, zone = seoul)
        assertEquals(StreakReminderPlan(Instant.parse("2026-12-06T12:00:00Z"), StreakReminderCopy(4, StreakReminderBody.KeepGoing)), plan)
    }

    @Test
    fun no_streak_schedules_nothing() {
        assertNull(streakReminderPlan(Streak.NONE, hour = 22, now = noon, zone = seoul))
    }

    @Test
    fun due_only_when_streak_and_not_written_today() {
        assertEquals(StreakReminderCopy.of(5), dueStreakReminder(streak(current = 5, writtenToday = false)))
        assertNull(dueStreakReminder(streak(current = 5, writtenToday = true)))
        assertNull(dueStreakReminder(Streak.NONE))
    }

    /** 14일까지 매일, 그 뒤 사흘마다 */
    @Test
    fun write_reminder_thins_out_after_two_weeks() {
        val last = LocalDate(2026, 11, 1)
        val days = (0..23).filter { isWriteReminderDay(LocalDate(2026, 11, 1 + it), last) }
        assertEquals((0..14).toList() + listOf(17, 20, 23), days)
        assertTrue(isWriteReminderDay(today, null))
    }

    /** 오늘 쓴 날은 문구만 바뀌고 시각은 그대로 */
    @Test
    fun upcoming_marks_today_written() {
        val upcoming = upcomingWriteReminders(noon, seoul, 22 * 60, lastWritten = today, count = 3)
        assertEquals(
            listOf(
                WriteReminder(Instant.parse("2026-12-05T13:00:00Z"), written = true),
                WriteReminder(Instant.parse("2026-12-06T13:00:00Z"), written = false),
                WriteReminder(Instant.parse("2026-12-07T13:00:00Z"), written = false)
            ),
            upcoming
        )
    }

    @Test
    fun upcoming_skips_rest_days_after_two_weeks() {
        val last = LocalDate(2026, 11, 20)
        val upcoming = upcomingWriteReminders(noon, seoul, 22 * 60, lastWritten = last, count = 3)
        // 11-20에서 15일째(12-05)는 쉬는 날, 17일째(12-07)부터 사흘마다
        assertEquals(
            listOf("2026-12-07T13:00:00Z", "2026-12-10T13:00:00Z", "2026-12-13T13:00:00Z").map(Instant::parse),
            upcoming.map { it.at }
        )
        assertTrue(upcoming.none { it.written })
    }
}
