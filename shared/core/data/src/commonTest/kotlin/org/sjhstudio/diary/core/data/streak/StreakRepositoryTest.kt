package org.sjhstudio.diary.core.data.streak

import androidx.datastore.preferences.core.emptyPreferences
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import org.sjhstudio.diary.core.data.Today
import org.sjhstudio.diary.core.data.diary.entry
import org.sjhstudio.diary.core.data.diary.memoryDatabase
import org.sjhstudio.diary.core.data.diary.seed
import org.sjhstudio.diary.core.datastore.StreakStore
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.testing.InMemoryDataStore
import org.sjhstudio.diary.core.testing.TestClock

// 연속 숫자는 일기 DB에서 다시 세고, 띄운 기념일만 설정에 둠
class StreakRepositoryTest {
    private val today = LocalDate(2026, 12, 5)
    private val clock = TestClock(today.atStartOfDayIn(TimeZone.UTC) + 12.hours)
    private val db = memoryDatabase()
    private val dataStore = InMemoryDataStore(emptyPreferences())
    private val midnight = Channel<Unit>()

    private fun repo(waitForTomorrow: suspend (LocalDate) -> Unit = { midnight.receive() }) = DefaultStreakRepository(
        db = lazy { db },
        store = StreakStore(dataStore),
        clock = clock,
        timeZone = { TimeZone.UTC },
        today = Today(clock, { TimeZone.UTC }, waitForTomorrow)
    )

    @AfterTest
    fun tearDown() {
        db.close()
    }

    private fun day(back: Int) = today.minus(DatePeriod(days = back))

    private suspend fun write(vararg back: Int, mood: Mood? = null) = db.seed(
        *back.map { entry("d$it-${mood?.id}", date = day(it).toString(), mood = mood) }.toTypedArray()
    )

    private suspend fun trash(id: String) = db.entryDao().setDeletedAt(id, deletedAt = 1L, now = 1L)

    /** 켜 둔 채 자정이 지나면 오늘 쓴 것이 어제가 되고, 어제를 비웠으면 연속이 사라짐 */
    @Test
    fun streak_recounts_at_local_midnight() = runTest {
        write(4, 3, 2, 1, 0)
        val seen = Channel<Streak>(Channel.UNLIMITED)
        val job = backgroundScope.launch { repo().streak.collect { seen.send(it) } }

        val first = seen.receive()
        assertEquals(5, first.current)
        assertTrue(first.writtenToday)

        clock.advance(1.days)
        midnight.send(Unit)
        val nextDay = seen.receive()
        assertEquals(5, nextDay.current)
        assertFalse(nextDay.writtenToday)

        clock.advance(1.days)
        midnight.send(Unit)
        assertEquals(0, seen.receive().current)
        job.cancel()
    }

    /** 휴지통 일기는 세지 않고, 꺼내면 다시 셈 */
    @Test
    fun trashed_entries_are_not_counted() = runTest {
        write(2, 1, 0)
        trash("d1-null")
        val streak = repo().streak.first()
        assertEquals(1, streak.current)
        assertEquals(3 - 1, streak.daysWritten)
        assertTrue(streak.brokenBefore)

        db.entryDao().setDeletedAt("d1-null", deletedAt = null, now = 2L)
        assertEquals(3, repo().streak.first { it.current == 3 }.current)
    }

    /** 앞날짜 일기는 그날이 와야 셈. 오늘 아직이면 어제까지 */
    @Test
    fun future_entries_count_only_when_their_day_comes() = runTest {
        write(3, 2, 1)
        db.seed(entry("tomorrow", date = today.plus(1).toString()))
        val streak = repo().streak.first()
        assertEquals(3, streak.current)
        assertFalse(streak.writtenToday)
        assertEquals(3, streak.daysWritten)
    }

    /** 지난 날짜로 빈 날을 메우면 바로 늘어난 숫자로 */
    @Test
    fun back_filling_updates_the_running_count() = runTest {
        write(5, 4, 2, 1, 0)
        val repo = repo()
        assertEquals(3, repo.streak.first().current)
        write(3)
        val joined = repo.streak.first { it.current == 6 }
        assertEquals(day(5), joined.start)
        assertFalse(joined.brokenBefore)
    }

    @Test
    fun recent_days_show_the_last_mood_and_unwritten_days() = runTest {
        db.seed(
            entry("a", date = day(0).toString(), time = "08:00", mood = Mood.SAD),
            entry("b", date = day(0).toString(), time = "22:00", mood = Mood.GOOD),
            entry("c", date = day(3).toString()),
            entry("old", date = day(7).toString(), mood = Mood.BAD),
            entry("gone", date = day(1).toString(), mood = Mood.TIRED, deletedAt = Instant.fromEpochMilliseconds(1))
        )
        val recent = repo().recentDays.first()
        assertEquals((6 downTo 0).map(::day), recent.map { it.date })
        assertEquals(RecentDay(day(0), written = true, mood = Mood.GOOD), recent[6])
        assertEquals(RecentDay(day(1), written = false, mood = null), recent[5])
        assertEquals(RecentDay(day(3), written = true, mood = null), recent[3])
    }

    /** 띄운 기념일은 같은 연속에서 다시 띄우지 않음. 지웠다 다시 써도 */
    @Test
    fun shown_milestone_is_not_shown_again_in_the_same_run() = runTest {
        write(6, 5, 4, 3, 2, 1, 0)
        val repo = repo()
        val card = repo.anniversary()
        assertEquals(Anniversary.StreakDays(7, day(6)), card)
        repo.markShown(card!!)
        assertNull(repo.anniversary())

        trash("d0-null")
        assertNull(repo.anniversary())
        write(0, mood = Mood.GOOD)
        assertNull(repo.anniversary())
    }

    /** 미리 써 둔 일기로 오늘 기념일에 닿으면 그날 홈을 열 때 */
    @Test
    fun future_entry_reaching_a_milestone_shows_on_its_day() = runTest {
        clock.setWallClock(day(1).atStartOfDayIn(TimeZone.UTC) + 20.hours)
        write(6, 5, 4, 3, 2, 1, 0)
        val repo = repo()
        assertNull(repo.anniversary())

        clock.setWallClock(today.atStartOfDayIn(TimeZone.UTC) + 1.minutes)
        assertEquals(Anniversary.StreakDays(7, day(6)), repo.anniversary())
    }

    /** 끊긴 적 있으면 지금까지 쓴 날 기념일, 연속과 같은 때면 연속 카드만 */
    @Test
    fun days_written_card_after_a_break() = runTest {
        write(*(108 downTo 11).toList().toIntArray())
        write(1, 0)
        val repo = repo()
        val card = repo.anniversary()
        assertEquals(Anniversary.WrittenDays(100), card)
        repo.markShown(card!!)
        assertNull(repo.anniversary())
    }

    /** 업데이트·복원 뒤 처음 셀 때 이미 지난 기념일은 띄우지 않고, 오늘 넘은 기념일은 띄움 */
    @Test
    fun passed_milestones_are_not_shown_after_an_update() = runTest {
        write(*(40 downTo 1).toList().toIntArray())
        val repo = repo()
        assertNull(repo.anniversary())
        write(0)
        assertNull(repo.anniversary())

        write(*(49 downTo 41).toList().toIntArray())
        assertEquals(Anniversary.StreakDays(50, day(49)), repo.anniversary())
    }

    /** 공간이 차 못 적어도 이번 실행에서는 다시 띄우지 않음 */
    @Test
    fun shown_card_stays_shown_when_the_disk_is_full() = runTest {
        write(6, 5, 4, 3, 2, 1, 0)
        dataStore.failWrites = true
        val repo = repo()
        repo.markShown(repo.anniversary()!!)
        assertNull(repo.anniversary())
    }

    @Test
    fun unreadable_diary_shows_no_card() = runTest {
        write(6, 5, 4, 3, 2, 1, 0)
        val repo = repo()
        db.close()
        assertNull(repo.anniversary())
    }

    /** 평소 시각은 휴지통을 빼고 그날 날짜로 쓴 일기에서 */
    @Test
    fun reminder_hour_skips_trashed_entries() = runTest {
        val live = (0 until 5).map { entry("l$it", date = day(it).toString(), createdAt = day(it).atStartOfDayIn(TimeZone.UTC) + 9.hours) }
        val gone =
            (0 until 6).map {
                entry(
                    "g$it",
                    date = day(it).toString(),
                    createdAt = day(it).atStartOfDayIn(TimeZone.UTC) + 22.hours,
                    deletedAt = Instant.fromEpochMilliseconds(1)
                )
            }
        db.seed(*(live + gone).toTypedArray())
        assertEquals(10, repo().reminderHour())
    }

    @Test
    fun reminder_hour_defaults_to_22_without_enough_entries() = runTest {
        assertEquals(22, repo().reminderHour())
    }

    @Test
    fun notification_is_asked_once() = runTest {
        val repo = repo()
        assertFalse(repo.wasNotificationAsked())
        repo.markNotificationAsked()
        assertTrue(repo.wasNotificationAsked())
    }

    /** 연속 그림은 그 연속의 날만, 그날 마지막 기분으로. 휴지통 일기는 뺌 */
    @Test
    fun streak_art_reads_moods_of_the_run() = runTest {
        write(7, mood = Mood.SAD)
        write(6, 5, 4, 3, 2, 1, mood = Mood.GOOD)
        write(0)
        write(3, mood = Mood.ANGRY)
        trash("d3-angry")
        val art = repo().art(Anniversary.StreakDays(7, start = day(6)))
        assertEquals(StreakArt.Days(List(6) { Mood.GOOD } + null), art)
    }

    /** 쓴 날 그림은 오늘까지 해마다 날수. 앞날짜 일기는 뺌 */
    @Test
    fun written_art_counts_days_by_year_until_today() = runTest {
        write(400, 5, 4, mood = Mood.GOOD)
        write(-1, mood = Mood.SAD)
        val art = repo().art(Anniversary.WrittenDays(100))
        assertIs<StreakArt.Written>(art)
        assertEquals(listOf(2025 to 1, 2026 to 2), art.years.map { it.year to it.days })
    }

    private fun LocalDate.plus(days: Int) = minus(DatePeriod(days = -days))
}
