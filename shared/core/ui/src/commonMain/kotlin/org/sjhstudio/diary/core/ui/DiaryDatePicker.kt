package org.sjhstudio.diary.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.component.DiaryIcon
import org.sjhstudio.diary.core.designsystem.component.DiaryMonthWheel
import org.sjhstudio.diary.core.designsystem.component.diaryPress
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiaryIconSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.model.currentDate
import org.sjhstudio.diary.core.ui.resources.Res
import org.sjhstudio.diary.core.ui.resources.ui_next_month
import org.sjhstudio.diary.core.ui.resources.ui_previous_month

/**
 * 시트 안의 달력
 * 날짜 칸을 좌우로 밀거나 화살표로 한 달씩 넘기고, 연월 제목을 누르면 날짜 칸 자리에 연·월 휠이 나와 먼 달로 바로 감
 * 제목을 다시 누르면 고른 달의 날짜 칸으로 돌아옴
 * [days]는 그 달의 날짜 칸. [first]~[last] 밖으로는 넘기지 않고 끝 쪽 화살표를 흐리게
 */
@Composable
fun DiaryMonthPicker(
    month: YearMonth,
    onChange: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    first: YearMonth = YearMonth(FIRST_YEAR, 1),
    last: YearMonth = YearMonth(currentDate().year + FUTURE_YEARS, MONTHS),
    days: @Composable (YearMonth) -> Unit
) {
    val dates = rememberDiaryDateFormat()
    var wheel by rememberSaveable { mutableStateOf(false) }
    val hasPrevious = month > first
    val hasNext = month < last
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // 휠을 여는 동안 화살표는 쓸 일 없음
            // 자리는 그대로 둬서 제목이 움직이지 않게 함
            if (wheel) {
                Spacer(Modifier.size(DiarySpacing.minTouchTarget))
            } else {
                MonthArrow(DiaryIcons.ChevronLeft, stringResource(Res.string.ui_previous_month), hasPrevious) {
                    onChange(month.shifted(-1))
                }
            }
            MonthTitle(dates.yearMonth(month.onDay(1)), wheel, Modifier.weight(1f)) { wheel = !wheel }
            if (wheel) {
                Spacer(Modifier.size(DiarySpacing.minTouchTarget))
            } else {
                MonthArrow(DiaryIcons.ChevronRight, stringResource(Res.string.ui_next_month), hasNext) {
                    onChange(month.shifted(1))
                }
            }
        }
        if (wheel) {
            val thisYear = currentDate().year
            DiaryMonthWheel(
                year = month.year,
                month = month.month.number,
                years = minOf(FIRST_YEAR, month.year)..maxOf(thisYear, month.year),
                yearLabel = { dates.year(LocalDate(it, 1, 1)) },
                monthLabel = { dates.month(LocalDate(2026, it, 1)) },
                onChange = { year, number -> onChange(YearMonth(year, number)) }
            )
        } else {
            MonthPages(month, first, last, onChange, days)
        }
    }
}

/**
 * 날짜 칸을 좌우로 넘기는 칸(달력 탭과 같은 넘기기)
 * 화살표·휠로 바뀐 달은 그 쪽으로 넘기고, 손으로 넘겨 멈춘 달은 [onChange]로 알림
 */
@Composable
private fun MonthPages(
    month: YearMonth,
    first: YearMonth,
    last: YearMonth,
    onChange: (YearMonth) -> Unit,
    days: @Composable (YearMonth) -> Unit
) {
    val pager = rememberPagerState(initialPage = first.monthsUntil(month)) { first.monthsUntil(last) + 1 }
    val target = first.monthsUntil(month)
    LaunchedEffect(target) { if (pager.currentPage != target) pager.animateScrollToPage(target) }
    val shown by rememberUpdatedState(month)
    val change by rememberUpdatedState(onChange)
    LaunchedEffect(pager, first) {
        snapshotFlow { pager.settledPage }.collect { page -> first.shifted(page).takeIf { it != shown }?.let(change) }
    }
    // 6주인 달과 5주인 달이 섞여도 위에 맞춰 날짜 칸 첫 줄이 흔들리지 않게
    HorizontalPager(pager, Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) { page -> days(first.shifted(page)) }
}

private fun YearMonth.monthsUntil(other: YearMonth): Int = (other.year - year) * MONTHS + (other.month.number - month.number)

@Composable
private fun MonthTitle(text: String, open: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = DiaryTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(modifier, contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .heightIn(min = DiarySpacing.minTouchTarget)
                .diaryPress(interaction, colors.textPrimary, DiaryShapes.r12)
                .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
                .padding(horizontal = DiarySpacing.x2),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x1)
        ) {
            BasicText(text, style = DiaryTheme.typography.headline.copy(color = colors.textPrimary))
            DiaryIcon(
                DiaryIcons.ChevronDown,
                contentDescription = null,
                tint = colors.textSecondary,
                size = DiaryIconSize.i16,
                modifier = Modifier.rotate(if (open) HALF_TURN else 0f)
            )
        }
    }
}

private fun YearMonth.shifted(by: Int): YearMonth {
    val total = year * MONTHS + (month.number - 1) + by
    return YearMonth(total.floorDiv(MONTHS), total.mod(MONTHS) + 1)
}

@Composable
private fun MonthArrow(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = DiaryTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Box(
        Modifier
            .size(DiarySpacing.minTouchTarget)
            .diaryPress(interaction, colors.textPrimary, DiaryShapes.full)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        DiaryIcon(
            icon,
            contentDescription = label,
            tint = if (enabled) colors.textPrimary else colors.placeholder,
            size = DiaryIconSize.i20
        )
    }
}

/**
 * 날짜 고르기 칸
 * 주는 일요일에 시작하고 앞뒤 달의 날도 흐리게 보임
 * 맨 위에 요일 머리글. 없으면 첫 칸이 일요일인지 월요일인지 알 수 없음(달력 탭과 같은 꼴)
 * 어느 달이든 6주를 그려 달을 넘길 때 시트 높이가 한 줄씩 늘었다 줄지 않음(Material 3 날짜 고르기와 같음)
 * [inRange]는 기간을 고를 때 사이의 날, [enabled]가 false인 날은 흐리게 두고 누를 수 없음
 * [isPickedWeek]는 주의 첫날(일요일)을 받아 그 줄 전체를 칠함
 */
@Composable
fun DiaryMonthDays(
    month: YearMonth,
    isPicked: (LocalDate) -> Boolean,
    onPick: (LocalDate) -> Unit,
    inRange: (LocalDate) -> Boolean = { false },
    enabled: (LocalDate) -> Boolean = { true },
    isPickedWeek: (LocalDate) -> Boolean = { false }
) {
    val first = month.onDay(1)
    val start = first.minus(DatePeriod(days = (first.dayOfWeek.ordinal + 1) % DAYS_IN_WEEK))
    val dates = rememberDiaryDateFormat()
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(bottom = DiarySpacing.x1)) {
            repeat(DAYS_IN_WEEK) { offset ->
                val weekday = start.plus(DatePeriod(days = offset))
                BasicText(
                    dates.weekdayShort(weekday),
                    modifier = Modifier.weight(1f),
                    style = DiaryTheme.typography.captionStrong.copy(color = weekdayColor(weekday), textAlign = TextAlign.Center)
                )
            }
        }
        var day = start
        repeat(WEEKS_SHOWN) {
            val week = isPickedWeek(day)
            val row = if (week) Modifier.clip(DiaryShapes.full).background(DiaryTheme.colors.selected) else Modifier
            Row(Modifier.fillMaxWidth().then(row)) {
                repeat(DAYS_IN_WEEK) {
                    val current = day
                    DayCell(
                        current,
                        isPicked(current),
                        between = week || inRange(current),
                        inMonth = current.month == first.month,
                        enabled = enabled(current),
                        modifier = Modifier.weight(1f)
                    ) {
                        onPick(current)
                    }
                    day = day.plus(DatePeriod(days = 1))
                }
            }
        }
    }
}

@Composable
private fun weekdayColor(date: LocalDate): Color = when (date.dayOfWeek) {
    DayOfWeek.SUNDAY -> DiaryTheme.colors.danger
    DayOfWeek.SATURDAY -> DiaryTheme.colors.ink.blue
    else -> DiaryTheme.colors.textSecondary
}

/** 한 달이 걸칠 수 있는 가장 많은 주 */
private const val WEEKS_SHOWN = 6

@Composable
private fun DayCell(
    date: LocalDate,
    selected: Boolean,
    between: Boolean,
    inMonth: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val colors = DiaryTheme.colors
    val color =
        when {
            selected -> colors.onAccent

            !inMonth || !enabled -> colors.placeholder

            // 기간 안의 날은 selected 바탕이라 주말 색의 대비가 모자람
            between -> colors.textPrimary

            date.dayOfWeek == DayOfWeek.SUNDAY -> colors.danger

            date.dayOfWeek == DayOfWeek.SATURDAY -> colors.ink.blue

            else -> colors.textPrimary
        }
    val background =
        when {
            selected -> colors.accent
            between -> colors.selected
            else -> colors.surface
        }
    val interaction = remember { MutableInteractionSource() }
    // 고른 원은 40, 누르는 곳은 칸 전체(높이 48)
    Box(
        modifier
            .height(DiarySpacing.minTouchTarget)
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(DiaryWriteSize.dayCell)
                .diaryPress(interaction, if (selected) colors.onAccent else colors.textPrimary, DiaryShapes.full)
                .clip(DiaryShapes.full)
                .background(background),
            contentAlignment = Alignment.Center
        ) {
            BasicText(date.day.toString(), style = DiaryTheme.typography.body.copy(color = color))
        }
    }
}

private const val DAYS_IN_WEEK = 7
private const val MONTHS = 12
private const val HALF_TURN = 180f

/**
 * 연 휠의 첫해
 * 이보다 옛 일기가 있으면 그 해부터 보임
 */
private const val FIRST_YEAR = 2010

// 미래 날짜도 고를 수 있어 넘길 수 있는 끝을 넉넉히 둠
private const val FUTURE_YEARS = 10
