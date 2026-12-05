package org.sjhstudio.diary.core.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth

/**
 * 달력·날짜 고르기가 넘길 수 있는 첫 달
 * 1.7.4 날짜 고르기(Android 기본 1900~2100)로 쓴 옛 일기까지 담음
 */
val DiaryFirstMonth: YearMonth = YearMonth(1900, 1)

/** 내년 일정도 메모로 쓰게 미래는 넉넉히 둠 */
private const val FUTURE_YEARS = 10

/** 넘길 수 있는 마지막 달. 올해+10년의 12월, 그보다 늦은 일기가 있으면 그 달 */
fun diaryLastMonth(today: LocalDate, latestEntry: YearMonth? = null): YearMonth =
    maxOf(YearMonth(today.year + FUTURE_YEARS, Month.DECEMBER), latestEntry ?: DiaryFirstMonth)
