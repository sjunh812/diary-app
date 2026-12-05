package org.sjhstudio.diary.core.model

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.daysUntil
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/**
 * 기념일 카드와 공유 이미지 그림(스펙 016 FR-005)
 * 기분 null은 기분 없이 쓴 날
 */
sealed interface StreakArt {
    /** 1년까지의 연속. 하루 한 칸 */
    data class Days(val moods: List<Mood?>) : StreakArt {
        val kind: DayArtKind get() = DayArtKind.of(moods.size)
    }

    /** 1년 넘은 연속. 줄 하나가 한 해, 칸 열두 개가 달 */
    data class Months(val years: List<YearMonths>) : StreakArt

    /** 지금까지 쓴 날. 해마다 막대 하나 */
    data class Written(val years: List<YearWritten>) : StreakArt
}

/** 하루 한 칸 그림의 모양 */
enum class DayArtKind {
    /** 7일까지 큰 얼굴 한 줄 */
    Faces,

    /** 100일 전까지 작은 얼굴 7칸씩 */
    SmallFaces,

    /** 200일 전까지 작은 얼굴 10칸씩 */
    Grid,

    /** 1년까지 기분 색 점 */
    Dots;

    companion object {
        fun of(days: Int): DayArtKind = when {
            days <= WEEK -> Faces
            days < HUNDRED -> SmallFaces
            days < TWO_HUNDRED -> Grid
            else -> Dots
        }
    }
}

/** 한 해 열두 달. 연속 밖 달은 null */
data class YearMonths(val year: Int, val months: List<MonthCell?>)

/**
 * 달 칸. [from]~[to]는 그 달에서 연속이 걸친 부분(0~1)
 * [mood]는 그 달에 가장 많이 고른 기분, 한 달 내내 기분이 없으면 null
 */
data class MonthCell(val from: Float, val to: Float, val mood: Mood?)

/** 한 해 쓴 날 막대. [length]는 그해 날수 */
data class YearWritten(val year: Int, val days: Int, val length: Int)

/** [start]부터 [days]일 연속의 그림. [moods]는 그 사이 쓴 날 */
fun streakArt(start: LocalDate, days: Int, moods: Map<LocalDate, DayMood>): StreakArt {
    val end = streakRange(start, days).end
    if (days <= YEAR) return StreakArt.Days((0 until days).map { moods[start.plus(DatePeriod(days = it))]?.mood })
    val years =
        (start.year..end.year).map { year ->
            YearMonths(
                year,
                (1..MONTHS).map { month -> monthCell(YearMonth(year, month), start, end, moods) }
            )
        }
    return StreakArt.Months(years)
}

private fun monthCell(month: YearMonth, start: LocalDate, end: LocalDate, moods: Map<LocalDate, DayMood>): MonthCell? {
    val first = month.onDay(1)
    val last = month.onDay(month.numberOfDays)
    if (last < start || first > end) return null
    val from = maxOf(first, start)
    val to = minOf(last, end)
    val length = month.numberOfDays.toFloat()
    val chosen = moods.values.filter { it.date.yearMonth == month && it.date in from..to }.flatMap { it.moods }
    return MonthCell(
        from = (from.day - 1) / length,
        to = to.day / length,
        mood = chosen.mostFrequent()
    )
}

/** 지금까지 쓴 날 그림. [moods]의 날짜가 쓴 날 */
fun writtenArt(moods: Map<LocalDate, DayMood>): StreakArt.Written {
    val years =
        moods.keys.groupingBy { it.year }.eachCount().entries.sortedBy { it.key }.map { (year, days) ->
            YearWritten(year, days, LocalDate(year, 1, 1).daysUntil(LocalDate(year + 1, 1, 1)))
        }
    return StreakArt.Written(years)
}

/** [start]부터 [days]일 연속이 걸친 날짜 */
fun streakRange(start: LocalDate, days: Int): DateRange = DateRange(start, start.plus(DatePeriod(days = days - 1)))

private const val WEEK = 7
private const val HUNDRED = 100
private const val TWO_HUNDRED = 200
private const val YEAR = 365
private const val MONTHS = 12
