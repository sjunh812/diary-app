package org.sjhstudio.diary.core.data.streak

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.model.StreakReminderCopy
import org.sjhstudio.diary.core.platform.NotificationPermission
import org.sjhstudio.diary.core.testing.FakeStreakReminderPreferences
import org.sjhstudio.diary.core.testing.FakeStreakRepository
import org.sjhstudio.diary.core.testing.RecordingStreakReminderScheduler
import org.sjhstudio.diary.core.testing.TestClock

// 연속 알림 예약과 울릴 때 확인, 저장 뒤 권한 묻기(스펙 016 FR-008)
class StreakReminderRepositoryTest {
    private val seoul = TimeZone.of("Asia/Seoul")
    private val today = LocalDate(2026, 12, 5)
    private val preferences = FakeStreakReminderPreferences()
    private val streaks = FakeStreakRepository(hour = 22)
    private val scheduler = RecordingStreakReminderScheduler()
    private var granted = false
    private var ready = true

    // 서울 2026-12-05 12:00
    private val repository =
        StreakReminderRepository(
            preferences = preferences,
            streaks = streaks,
            scheduler = scheduler,
            permission = object : NotificationPermission {
                override suspend fun isGranted() = granted
            },
            text = { ReminderText("${it.days}", it.body.toString()) },
            dataReady = { ready },
            clock = TestClock(Instant.parse("2026-12-05T03:00:00Z"))
        ) { seoul }

    private fun streak(current: Int, writtenToday: Boolean) =
        Streak(current, writtenToday, start = today, longest = current, daysWritten = current, brokenBefore = false)

    @Test
    fun yesterday_written_today_not_schedules_today_at_hour() = runTest {
        streaks.streak.value = streak(current = 2, writtenToday = false)
        repository.refresh()
        val copy = StreakReminderCopy.of(2)
        assertEquals(Instant.parse("2026-12-05T13:00:00Z") to ReminderText("3", copy.body.toString()), scheduler.last)
    }

    /** 오늘 저장하면 오늘 것을 바꿔 내일 하나만 */
    @Test
    fun saving_today_moves_it_to_tomorrow() = runTest {
        streaks.streak.value = streak(current = 2, writtenToday = false)
        repository.refresh()
        streaks.streak.value = streak(current = 3, writtenToday = true)
        repository.refresh()
        assertEquals(Instant.parse("2026-12-06T13:00:00Z"), scheduler.last?.first)
        assertEquals("4", scheduler.last?.second?.title)
    }

    @Test
    fun no_streak_cancels() = runTest {
        repository.refresh()
        assertEquals(listOf<Any?>(null), scheduler.calls)
    }

    @Test
    fun turned_off_cancels_and_stays_silent() = runTest {
        streaks.streak.value = streak(current = 4, writtenToday = false)
        repository.setEnabled(false)
        assertEquals(listOf<Any?>(null), scheduler.calls)
        assertNull(repository.due())
    }

    /** Android가 울릴 때 오늘 일기를 다시 봄 */
    @Test
    fun due_checks_today_again() = runTest {
        streaks.streak.value = streak(current = 4, writtenToday = false)
        assertEquals("5", repository.due()?.title)
        streaks.streak.value = streak(current = 5, writtenToday = true)
        assertNull(repository.due())
        streaks.streak.value = Streak.NONE
        assertNull(repository.due())
    }

    /** 기록 이전 전에는 일기 DB를 열지 않아 아무것도 하지 않음 */
    @Test
    fun before_migration_touches_nothing() = runTest {
        ready = false
        streaks.streak.value = streak(current = 4, writtenToday = false)
        repository.refresh()
        assertTrue(scheduler.calls.isEmpty())
        assertNull(repository.due())
    }

    @Test
    fun asks_permission_after_save_once() = runTest {
        assertTrue(repository.shouldAskNotificationAfterSave())
        repository.markNotificationAsked()
        assertFalse(repository.shouldAskNotificationAfterSave())
    }

    @Test
    fun does_not_ask_when_granted_or_off() = runTest {
        granted = true
        assertFalse(repository.shouldAskNotificationAfterSave())
        granted = false
        preferences.setEnabled(false)
        assertFalse(repository.shouldAskNotificationAfterSave())
    }

    @Test
    fun default_setting_is_on() {
        assertTrue(AppSettings().streakReminderEnabled)
    }
}
