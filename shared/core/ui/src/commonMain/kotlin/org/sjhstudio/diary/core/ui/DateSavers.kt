package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.saveable.Saver
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number

/** 시트에서 고른 날짜를 회전·프로세스 종료 뒤에도 남김(`rememberSaveable`) */
val DaySaver = Saver<LocalDate, Long>(save = { it.toEpochDays() }, restore = { LocalDate.fromEpochDays(it) })

/** 아직 고르지 않은 날(null)도 그대로 남김 */
val OptionalDaySaver = Saver<LocalDate?, List<Long>>(
    save = { listOfNotNull(it?.toEpochDays()) },
    restore = { saved -> saved.firstOrNull()?.let { LocalDate.fromEpochDays(it) } }
)

/** 보던 달 */
val MonthSaver = Saver<YearMonth, Int>(
    save = { it.year * MONTHS + it.month.number - 1 },
    restore = { YearMonth(it / MONTHS, it % MONTHS + 1) }
)

private const val MONTHS = 12
