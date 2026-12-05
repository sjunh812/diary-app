package org.sjhstudio.diary.core.data.reminder

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.WriteReminder
import org.sjhstudio.diary.core.model.upcomingWriteReminders
import org.sjhstudio.diary.core.testing.FakeSettingsRepository
import org.sjhstudio.diary.core.testing.RecordingReminderScheduler
import org.sjhstudio.diary.core.testing.TestClock

// 쓰기 알림 다음 시각과 문구
class ReminderRepositoryTest {
    private val seoul = TimeZone.of("Asia/Seoul")

    @Test
    fun today_if_not_passed_else_tomorrow() {
        val ten = 22 * 60
        assertEquals(
            Instant.parse("2026-11-02T13:00:00Z"),
            next(Instant.parse("2026-11-02T12:59:00Z"), seoul, ten)
        )
        assertEquals(
            Instant.parse("2026-11-03T13:00:00Z"),
            next(Instant.parse("2026-11-02T13:00:00Z"), seoul, ten)
        )
    }

    /** 시간대가 바뀌면 그 시간대의 같은 시각으로 맞춤 */
    @Test
    fun follows_the_current_time_zone() {
        val now = Instant.parse("2026-11-02T00:00:00Z")
        assertEquals(Instant.parse("2026-11-02T13:00:00Z"), next(now, seoul, 22 * 60))
        assertEquals(Instant.parse("2026-11-02T22:00:00Z"), next(now, TimeZone.UTC, 22 * 60))
    }

    /** 일광 절약으로 건너뛰는 시각은 그 뒤 첫 시각에 울림 */
    @Test
    fun a_missing_hour_moves_to_the_next_valid_time() {
        val newYork = TimeZone.of("America/New_York")
        val next = next(Instant.parse("2027-03-14T05:00:00Z"), newYork, 2 * 60 + 30)
        assertEquals(Instant.parse("2027-03-14T07:30:00Z"), next)
    }

    /** 같은 시각이 두 번 있는 날에도 하루 한 번만 울림 */
    @Test
    fun a_repeated_hour_rings_once() {
        val newYork = TimeZone.of("America/New_York")
        val firstPass = Instant.parse("2027-11-07T05:30:00Z")
        assertEquals(Instant.parse("2027-11-08T06:30:00Z"), next(firstPass, newYork, 90))
    }

    /** 12월 31일 밤에 지나면 다음 해 1월 1일로 넘어감 */
    @Test
    fun the_last_day_of_the_year_rolls_over() {
        val next = next(Instant.parse("2026-12-31T23:30:00Z"), TimeZone.UTC, 22 * 60)
        assertEquals(Instant.parse("2027-01-01T22:00:00Z"), next)
    }

    @Test
    fun schedules_when_on_and_cancels_when_off() = runTest {
        val scheduler = RecordingReminderScheduler()
        val settings = FakeSettingsRepository()
        val repository = ReminderRepository(settings, scheduler, clock = TestClock(Instant.parse("2026-11-02T00:00:00Z"))) { seoul }

        repository.reschedule()
        settings.setReminder(enabled = true, minuteOfDay = 7 * 60 + 30)
        repository.reschedule()

        assertEquals(1, scheduler.canceled)
        assertEquals(Instant.parse("2026-11-02T22:30:00Z"), scheduler.calls.last().first().at)
    }

    /** 오늘 썼으면 오늘 알림은 그대로 오고 문구만 바뀜(iOS는 걸 때 정함) */
    @Test
    fun today_written_keeps_the_time_and_changes_the_copy() = runTest {
        val scheduler = RecordingReminderScheduler()
        val settings = FakeSettingsRepository(AppSettings(reminderEnabled = true))
        // 서울 2026-12-05 12:00
        val clock = TestClock(Instant.parse("2026-12-05T03:00:00Z"))
        val repository = ReminderRepository(settings, scheduler, lastWritten = { LocalDate(2026, 12, 5) }, clock = clock) { seoul }

        repository.reschedule()

        val first = scheduler.calls.last().first()
        assertEquals(WriteReminder(Instant.parse("2026-12-05T13:00:00Z"), written = true), first)
        assertEquals(WriteReminder(clock.now(), written = true), repository.due())
    }

    /** Android 수신기: 꺼져 있거나 쉬는 날이면 띄우지 않음 */
    @Test
    fun due_is_null_when_off_or_on_a_rest_day() = runTest {
        val settings = FakeSettingsRepository()
        var last: LocalDate? = LocalDate(2026, 12, 4)
        val clock = TestClock(Instant.parse("2026-12-05T13:00:00Z"))
        val repository = ReminderRepository(settings, RecordingReminderScheduler(), lastWritten = { last }, clock = clock) { seoul }
        assertNull(repository.due())

        settings.setReminder(enabled = true, minuteOfDay = 22 * 60)
        assertEquals(WriteReminder(clock.now(), written = false), repository.due())

        // 마지막으로 쓴 날에서 15일째는 쉬는 날
        last = LocalDate(2026, 11, 20)
        assertNull(repository.due())
    }

    private fun next(now: Instant, zone: TimeZone, minuteOfDay: Int): Instant =
        upcomingWriteReminders(now, zone, minuteOfDay, lastWritten = null, count = 1).single().at
}
