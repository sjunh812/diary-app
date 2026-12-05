package org.sjhstudio.diary.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.testing.TestClock

// 오늘 날짜: 자정 넘김, 앱이 앞으로 올 때 다시 읽기
class TodayTest {
    private val clock = TestClock(Instant.parse("2026-12-05T10:00:00Z"))

    /** 잠든 사이 자정을 넘겨 기다리던 시계가 멈춰 있어도 앞으로 오면 새 날 */
    @Test
    fun refresh_reads_the_date_again() = runTest {
        val today = Today(clock, { TimeZone.UTC }, waitForTomorrow = { awaitCancellation() })
        val seen = Channel<LocalDate>(Channel.UNLIMITED)
        val job = backgroundScope.launch { today.date.collect { seen.send(it) } }
        assertEquals(LocalDate(2026, 12, 5), seen.receive())

        clock.advance(1.days)
        today.refresh()
        assertEquals(LocalDate(2026, 12, 6), seen.receive())
        job.cancel()
    }

    /** 같은 날 다시 읽으면 내보내지 않음 */
    @Test
    fun same_day_refresh_is_quiet() = runTest {
        val today = Today(clock, { TimeZone.UTC }, waitForTomorrow = { awaitCancellation() })
        val seen = Channel<LocalDate>(Channel.UNLIMITED)
        val job = backgroundScope.launch { today.date.collect { seen.send(it) } }
        seen.receive()

        clock.advance(1.hours)
        today.refresh()
        testScheduler.advanceUntilIdle()
        assertEquals(null, seen.tryReceive().getOrNull())
        job.cancel()
    }

    /** 시간대가 바뀌면 그 시간대의 날짜 */
    @Test
    fun refresh_follows_a_new_time_zone() = runTest {
        var zone: TimeZone = TimeZone.UTC
        val today = Today(clock, { zone }, waitForTomorrow = { awaitCancellation() })
        val seen = Channel<LocalDate>(Channel.UNLIMITED)
        val job = backgroundScope.launch { today.date.collect { seen.send(it) } }
        seen.receive()

        clock.advance(10.hours)
        zone = TimeZone.of("Asia/Seoul")
        today.refresh()
        assertEquals(LocalDate(2026, 12, 6), seen.receive())
        job.cancel()
    }
}
