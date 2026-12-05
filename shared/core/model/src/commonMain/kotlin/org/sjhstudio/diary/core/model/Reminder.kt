package org.sjhstudio.diary.core.model

import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

/** 알림 제목과 본문. 정해 둔 문구만, 일기 내용 없음(헌법 II) */
data class ReminderText(val title: String, val body: String)

/** 쓰기 알림 한 번. [written]이면 그날 이미 쓴 날 문구 */
data class WriteReminder(val at: Instant, val written: Boolean)

/**
 * 쓰기 알림을 보낼 날
 * 마지막으로 쓴 날에서 14일까지는 매일, 그 뒤로는 사흘마다. 쓴 적이 없으면 매일
 */
fun isWriteReminderDay(day: LocalDate, lastWritten: LocalDate?): Boolean {
    val gap = lastWritten?.daysUntil(day) ?: return true
    return gap <= DAILY_REMINDER_DAYS || (gap - DAILY_REMINDER_DAYS) % SPARSE_REMINDER_EVERY == 0
}

/**
 * 다가오는 쓰기 알림 [count]개
 * 오늘 그 시각이 지났으면 내일부터. 그 시각이 없는 날(일광 절약 시간)은 그 뒤 첫 시각
 */
fun upcomingWriteReminders(now: Instant, zone: TimeZone, minuteOfDay: Int, lastWritten: LocalDate?, count: Int): List<WriteReminder> {
    val time = LocalTime(minuteOfDay / MINUTES_PER_HOUR, minuteOfDay % MINUTES_PER_HOUR)
    val today = now.toLocalDateTime(zone).date
    return generateSequence(today) { it.plus(ONE_DAY) }
        .map { day -> day to LocalDateTime(day, time).toInstant(zone) }
        .filter { (day, at) -> at > now && isWriteReminderDay(day, lastWritten) }
        .take(count)
        .map { (day, at) -> WriteReminder(at, written = day == lastWritten) }
        .toList()
}

/** 연속 알림 본문 */
sealed interface StreakReminderBody {
    /** 어제까지 1일 */
    data object FirstDay : StreakReminderBody

    /** 어제까지 2일. 작심삼일 고비 */
    data object Hurdle : StreakReminderBody

    /** 오늘 쓰면 [days]일 기념일. 7일은 "일주일"로 부름 */
    data class BeforeMilestone(val days: Int) : StreakReminderBody {
        val isWeek: Boolean get() = days == WEEK_DAYS
    }

    data object KeepGoing : StreakReminderBody
}

/** 연속 알림 문구. [days]는 오늘 쓰면 되는 연속 날수 */
data class StreakReminderCopy(val days: Int, val body: StreakReminderBody) {
    companion object {
        /** [throughYesterday]는 어제까지 이은 날수(1 이상) */
        fun of(throughYesterday: Int): StreakReminderCopy {
            val days = throughYesterday + 1
            val body =
                when {
                    throughYesterday == 1 -> StreakReminderBody.FirstDay
                    throughYesterday == 2 -> StreakReminderBody.Hurdle
                    MilestoneLadder.STREAK.isMilestone(days) -> StreakReminderBody.BeforeMilestone(days)
                    else -> StreakReminderBody.KeepGoing
                }
            return StreakReminderCopy(days, body)
        }
    }
}

/** 걸어 둘 연속 알림 */
data class StreakReminderPlan(val at: Instant, val copy: StreakReminderCopy)

/**
 * 연속 알림을 걸 때와 문구. 걸 것이 없으면 null
 * 오늘 썼으면 내일 [hour]시, 어제까지 이었고 오늘 아직이면 오늘 [hour]시(지났으면 없음), 연속이 없으면 없음
 */
fun streakReminderPlan(streak: Streak, hour: Int, now: Instant, zone: TimeZone): StreakReminderPlan? {
    if (streak.current <= 0) return null
    val today = now.toLocalDateTime(zone).date
    val day = if (streak.writtenToday) today.plus(ONE_DAY) else today
    val at = LocalDateTime(day, LocalTime(hour, 0)).toInstant(zone)
    return if (at > now) StreakReminderPlan(at, StreakReminderCopy.of(streak.current)) else null
}

/** 지금 보낼 연속 알림 문구. 오늘 이미 썼거나 연속이 없으면 null */
fun dueStreakReminder(streak: Streak): StreakReminderCopy? =
    StreakReminderCopy.of(streak.current).takeIf { streak.current > 0 && !streak.writtenToday }

private const val WEEK_DAYS = 7
private const val DAILY_REMINDER_DAYS = 14
private const val SPARSE_REMINDER_EVERY = 3
private const val MINUTES_PER_HOUR = 60
private val ONE_DAY = DatePeriod(days = 1)
