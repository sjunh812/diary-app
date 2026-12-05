package org.sjhstudio.diary.core.model

import kotlin.time.Instant
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

/**
 * 일기 날짜로 센 연속 기록
 * 오늘 아직 안 썼으면 [current]는 어제까지 센 값
 */
data class Streak(
    val current: Int,
    val writtenToday: Boolean,
    /** 지금 연속의 첫날. 연속이 없으면 null */
    val start: LocalDate?,
    val longest: Int,
    val daysWritten: Int,
    /** 지금 연속 밖에도 쓴 날이 있음 */
    val brokenBefore: Boolean
) {
    companion object {
        val NONE = Streak(0, writtenToday = false, start = null, longest = 0, daysWritten = 0, brokenBefore = false)

        /** [days]는 일기 날짜. 겹쳐도 되고, [today] 뒤 날짜는 그날이 와야 셈 */
        fun of(days: Collection<LocalDate>, today: LocalDate): Streak {
            val written = days.filter { it <= today }.distinct().sorted()
            if (written.isEmpty()) return NONE
            val writtenToday = written.last() == today
            val end = if (writtenToday) today else today.minus(ONE_DAY)
            val current = if (written.last() == end) trailingRun(written) else 0
            return Streak(
                current = current,
                writtenToday = writtenToday,
                start = if (current > 0) end.minus(DatePeriod(days = current - 1)) else null,
                longest = longestRun(written),
                daysWritten = written.size,
                brokenBefore = written.size > current
            )
        }
    }
}

/** 하루도 빠짐없이 이어 쓴 가장 긴 날수. [days]는 겹치지 않고 정렬된 상태 */
fun longestRun(days: List<LocalDate>): Int {
    var longest = 0
    var run = 0
    days.forEachIndexed { index, day ->
        run = if (index > 0 && days[index - 1].plus(ONE_DAY) == day) run + 1 else 1
        longest = maxOf(longest, run)
    }
    return longest
}

/** 마지막 날에서 끝나는 연속 날수. [days]는 겹치지 않고 정렬된 상태 */
private fun trailingRun(days: List<LocalDate>): Int {
    var run = 1
    while (run < days.size && days[days.size - run - 1].plus(ONE_DAY) == days[days.size - run]) run++
    return run
}

/**
 * 기념일 사다리
 * 연속: 7·30·50, 1000까지 100마다, 10000까지 500마다, 그 뒤 10000마다
 * 쓴 날: 같은 사다리에서 100부터
 */
enum class MilestoneLadder(private val firsts: List<Int>) {
    STREAK(listOf(FIRST_WEEK, FIRST_MONTH, FIRST_FIFTY)),
    DAYS_WRITTEN(emptyList());

    /** [days] 이하에서 가장 큰 기념일. 없으면 null */
    fun floor(days: Int): Int? = when {
        days >= TEN_THOUSAND -> days / TEN_THOUSAND * TEN_THOUSAND
        days >= THOUSAND -> days / FIVE_HUNDRED * FIVE_HUNDRED
        days >= HUNDRED -> days / HUNDRED * HUNDRED
        else -> firsts.lastOrNull { it <= days }
    }

    fun isMilestone(days: Int): Boolean = floor(days) == days

    /** [previous]에서 [now]로 오며 넘은 기념일 가운데 가장 큰 것 */
    fun crossed(previous: Int, now: Int): Int? = floor(now)?.takeIf { it > previous }

    private companion object {
        const val HUNDRED = 100
        const val FIVE_HUNDRED = 500
        const val THOUSAND = 1_000
        const val TEN_THOUSAND = 10_000
    }
}

/** 띄운 기념일 기록. 연속 기념일은 그 연속의 첫날과 함께 둠 */
data class ShownMilestones(val streak: Int = 0, val streakStart: LocalDate? = null, val daysWritten: Int = 0)

/** 띄울 기념일 카드 */
sealed interface Anniversary {
    val days: Int

    /**
     * 연속 기념일. 같은 때 넘은 쓴 날 기념일은 [daysWritten]에 담아 함께 본 것으로 적음
     * 같은 저장이면 연속 카드만 보임
     */
    data class StreakDays(override val days: Int, val start: LocalDate, val daysWritten: Int? = null) : Anniversary

    data class WrittenDays(override val days: Int) : Anniversary
}

/**
 * 지금 띄울 기념일
 * 같은 연속에서 띄운 기념일은 다시 띄우지 않고, 끊겼다 새로 시작하면 7일부터 다시
 * 쓴 날 기념일은 한 번이라도 끊긴 적 있을 때만
 */
fun anniversaryToShow(streak: Streak, shown: ShownMilestones): Anniversary? {
    // 끊긴 적 없어도 넘은 쓴 날은 연속 카드와 함께 적음. 나중에 끊겼을 때 지난 카드가 뜨지 않게
    val writtenDays = MilestoneLadder.DAYS_WRITTEN.crossed(shown.daysWritten, streak.daysWritten)
    val start = streak.start
    val streakDays = start?.let { MilestoneLadder.STREAK.crossed(if (sameRun(it, shown)) shown.streak else 0, streak.current) }
    return when {
        start != null && streakDays != null -> Anniversary.StreakDays(streakDays, start, writtenDays)
        writtenDays != null && streak.brokenBefore -> Anniversary.WrittenDays(writtenDays)
        else -> null
    }
}

/**
 * 복원 뒤 이미 지난 기념일([passed])을 더함
 * 같은 연속이면 큰 쪽, 다른 연속이면 지난 쪽. 쓴 날은 큰 쪽
 */
fun ShownMilestones.withPassed(passed: ShownMilestones): ShownMilestones {
    val start = passed.streakStart
    val run = when {
        start == null || passed.streak == 0 -> this
        sameRun(start, this) && streak >= passed.streak -> this
        else -> passed
    }
    return ShownMilestones(run.streak, run.streakStart, maxOf(daysWritten, passed.daysWritten))
}

// 띄운 기념일을 채운 날과 지금 연속이 겹치면 같은 연속. 빈 날을 메워 첫날이 앞당겨져도 같음
private fun sameRun(start: LocalDate, shown: ShownMilestones): Boolean {
    val shownStart = shown.streakStart ?: return false
    return shown.streak > 0 && start <= shownStart.plus(DatePeriod(days = shown.streak - 1))
}

/**
 * 오늘 전까지 이미 지난 기념일. 처음 셀 때 본 것으로 적어 지난 카드를 띄우지 않음
 * 오늘 넘은 기념일은 빼서 업데이트 뒤 첫 저장에도 카드가 뜸
 */
fun passedMilestones(days: Collection<LocalDate>, today: LocalDate): ShownMilestones {
    val before = Streak.of(days.filter { it < today }, today)
    val streak = MilestoneLadder.STREAK.floor(before.current)
    return ShownMilestones(
        streak = streak ?: 0,
        streakStart = before.start.takeIf { streak != null },
        daysWritten = MilestoneLadder.DAYS_WRITTEN.floor(before.daysWritten) ?: 0
    )
}

/** 기록 시트 최근 7일 한 칸. 쓴 날인데 [mood]가 null이면 기분을 고르지 않은 날 */
data class RecentDay(val date: LocalDate, val written: Boolean, val mood: Mood?)

/** [today]로 끝나는 최근 7일 */
fun recentDaysRange(today: LocalDate): DateRange = DateRange(today.minus(DatePeriod(days = RECENT_DAYS - 1)), today)

/** [today]로 끝나는 최근 7일. [moods]는 쓴 날과 그날의 기분 */
fun recentDays(today: LocalDate, moods: Map<LocalDate, Mood?>): List<RecentDay> = (RECENT_DAYS - 1 downTo 0).map { back ->
    val date = today.minus(DatePeriod(days = back))
    RecentDay(date, written = date in moods, mood = moods[date])
}

/** 평소 쓰는 시각을 셀 일기 한 편. 일기 날짜와 저장 시각만 */
data class WrittenAt(val date: LocalDate, val createdAt: Instant)

/**
 * 평소 쓰는 시(0~23)
 * [latest]는 최근에 저장한 일기부터. 그중 그날 날짜로 쓴 일기의 저장 시각에서 가장 많은 1시간 구간
 * 그런 일기가 부족하면 21시, 같은 수면 늦은 시각
 */
fun usualHour(latest: List<WrittenAt>, zone: TimeZone): Int {
    val hours =
        latest.take(USUAL_HOUR_ENTRIES).mapNotNull { written ->
            val local = written.createdAt.toLocalDateTime(zone)
            local.hour.takeIf { local.date == written.date }
        }
    if (hours.size < USUAL_HOUR_MIN) return DEFAULT_USUAL_HOUR
    return hours.groupingBy { it }.eachCount().entries.maxWith(compareBy({ it.value }, { it.key })).key
}

/** 연속 알림 시: 평소 시각에서 1시간 뒤, 늦어도 23시 */
fun streakReminderHour(usualHour: Int): Int = minOf(usualHour + 1, LAST_HOUR)

const val USUAL_HOUR_ENTRIES = 30
private const val USUAL_HOUR_MIN = 5
private const val FIRST_WEEK = 7
private const val FIRST_MONTH = 30
private const val FIRST_FIFTY = 50
private const val DEFAULT_USUAL_HOUR = 21
private const val LAST_HOUR = 23
private const val RECENT_DAYS = 7
private val ONE_DAY = DatePeriod(days = 1)
