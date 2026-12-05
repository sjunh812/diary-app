package org.sjhstudio.diary.core.model

import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.plus
import kotlinx.datetime.todayIn

/** 지금 기기 시간대의 오늘. 시험은 [clock]과 [zone]을 넘겨 날짜를 고정 */
fun currentDate(clock: Clock = Clock.System, zone: TimeZone = TimeZone.currentSystemDefault()): LocalDate = clock.todayIn(zone)

/**
 * [shown] 다음 자정까지. 이미 지났으면 0이라 바로 다시 읽음
 * 아직이면 시계가 조금 일러도 어제를 다시 읽지 않게 1초 더
 */
fun untilNextDay(shown: LocalDate, now: Instant, zone: TimeZone): Duration {
    val midnight = shown.plus(DatePeriod(days = 1)).atStartOfDayIn(zone)
    return if (now >= midnight) Duration.ZERO else midnight - now + 1.seconds
}
