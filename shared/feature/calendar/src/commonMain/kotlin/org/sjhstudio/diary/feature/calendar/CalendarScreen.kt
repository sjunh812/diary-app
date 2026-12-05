package org.sjhstudio.diary.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.onDay
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.designsystem.component.DiaryCollapsingHeader
import org.sjhstudio.diary.core.designsystem.component.DiaryEmptyLine
import org.sjhstudio.diary.core.designsystem.component.DiaryIconButton
import org.sjhstudio.diary.core.designsystem.component.DiaryTabTopBar
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBarTextButton
import org.sjhstudio.diary.core.designsystem.component.diaryPress
import org.sjhstudio.diary.core.designsystem.component.rememberDiaryCollapsingHeaderState
import org.sjhstudio.diary.core.designsystem.component.titleCollapse
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiaryCalendarSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryStateAlpha
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.model.DayMood
import org.sjhstudio.diary.core.model.EntryRow
import org.sjhstudio.diary.core.ui.DiaryDateFormat
import org.sjhstudio.diary.core.ui.DiaryEntryLine
import org.sjhstudio.diary.core.ui.DiaryFirstMonth
import org.sjhstudio.diary.core.ui.DiaryMonthSheet
import org.sjhstudio.diary.core.ui.DiaryTitleButton
import org.sjhstudio.diary.core.ui.EntryMenuEvents
import org.sjhstudio.diary.core.ui.EntryMenuFor
import org.sjhstudio.diary.core.ui.LoadFailedLine
import org.sjhstudio.diary.core.ui.MoodFace
import org.sjhstudio.diary.core.ui.MoodSilhouette
import org.sjhstudio.diary.core.ui.NoMoodFace
import org.sjhstudio.diary.core.ui.OnTabReselected
import org.sjhstudio.diary.core.ui.diaryPreviewTextStyle
import org.sjhstudio.diary.core.ui.moodColor
import org.sjhstudio.diary.core.ui.moodName
import org.sjhstudio.diary.core.ui.rememberDiaryDateFormat
import org.sjhstudio.diary.core.ui.rememberFileFontFamily
import org.sjhstudio.diary.feature.calendar.resources.Res
import org.sjhstudio.diary.feature.calendar.resources.calendar_day_count
import org.sjhstudio.diary.feature.calendar.resources.calendar_day_summary
import org.sjhstudio.diary.feature.calendar.resources.calendar_empty
import org.sjhstudio.diary.feature.calendar.resources.calendar_month_sheet_title
import org.sjhstudio.diary.feature.calendar.resources.calendar_next_month
import org.sjhstudio.diary.feature.calendar.resources.calendar_previous_month
import org.sjhstudio.diary.feature.calendar.resources.calendar_today
import org.sjhstudio.diary.feature.calendar.resources.calendar_write_on_day

private const val DAYS_IN_WEEK = 7

/**
 * 달력(Figma "달력 (S4)")
 * 그날 일기는 폰에서 달력 아래, 넓은 화면에서 옆. 주는 일요일 시작
 */
@Composable
fun CalendarRoute(
    twoPane: Boolean,
    onOpen: (String) -> Unit,
    onWriteOn: (LocalDate) -> Unit,
    onEdit: (String) -> Unit,
    onTrash: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewModel = koinViewModel<CalendarViewModel>()
    val day by viewModel.day.collectAsStateWithLifecycle()
    val selected = day.date
    val last by viewModel.lastMonth.collectAsStateWithLifecycle()
    val look by viewModel.look.collectAsStateWithLifecycle()
    val family = rememberFileFontFamily(look.fontPath)
    val pager = rememberPagerState(initialPage = viewModel.thisMonth().pageIndex()) { last.pageIndex() + 1 }
    val scope = rememberCoroutineScope()
    val dates = rememberDiaryDateFormat()
    var picking by rememberSaveable { mutableStateOf(false) }
    var menuFor by rememberSaveable { mutableStateOf<String?>(null) }
    // 넘김이 멈춘 달의 날을 고름. 지나가는 달마다 고르면 [오늘]로 여러 달을 건널 때 아래 목록이 여러 번 바뀜
    LaunchedEffect(pager) { snapshotFlow { pager.settledPage }.collect { viewModel.showMonth(monthOfPage(it)) } }
    val shown = monthOfPage(pager.currentPage)
    val today by viewModel.todayState.collectAsStateWithLifecycle()
    // 오늘이 아닌 날을 골랐거나 다른 달을 보면 오늘로 돌아가는 버튼
    val awayFromToday = selected != today || shown != today.yearMonth
    LifecycleResumeEffect(viewModel) {
        if (viewModel.refreshToday()) {
            scope.launch {
                val page = viewModel.thisMonth().pageIndex()
                snapshotFlow { pager.pageCount }.first { it > page }
                pager.scrollToPage(page)
            }
        }
        onPauseOrDispose {}
    }
    // 날을 고르고 다른 달이면 그 달로 넘김. 오늘 버튼과 앞뒤 달 날짜가 같이 씀
    val pick: (LocalDate) -> Unit = { date ->
        viewModel.select(date)
        scope.launch { pager.animateScrollToPage(date.yearMonth.pageIndex()) }
    }
    val onToday = { pick(today) }
    var titleHeight by remember { mutableIntStateOf(0) }
    val onMove: (Int) -> Unit = { step -> scope.launch { pager.animateScrollToPage(pager.currentPage + step) } }
    val calendar: @Composable () -> Unit = {
        CalendarPanel(
            shown = shown,
            pager = pager,
            twoPane = twoPane,
            today = today,
            selected = selected,
            lastMonth = last,
            showToday = awayFromToday,
            dates = dates,
            moods = viewModel::moods,
            onSelect = pick,
            onToday = onToday,
            onPick = { picking = true },
            onMove = onMove
        )
    }
    val dayPanel: @Composable () -> Unit = {
        // 그날 일기를 읽는 동안은 비워 두고 날짜와 목록을 한 번에 바꿈. 움직임 없이
        // 날짜만 먼저 나왔다가 목록이 붙으면 두 번 바뀌어 보임
        val ready = day.takeIf { it.rows != null || it.failed } ?: PendingDay
        ready.date?.let { date ->
            key(date) {
                DayPanel(
                    date = date,
                    rows = ready.rows,
                    failed = ready.failed,
                    onRetry = viewModel::retry,
                    dates = dates,
                    previewStyle = diaryPreviewTextStyle(look.font, look.size) { family },
                    twoPane = twoPane,
                    onOpen = onOpen,
                    onMenu = { menuFor = it },
                    onWrite = { onWriteOn(date) }
                )
            }
        }
    }
    val canvas = Modifier.fillMaxSize().background(DiaryTheme.colors.canvas).statusBarsPadding()
    val scroll = rememberScrollState()
    val header = rememberDiaryCollapsingHeaderState()
    OnTabReselected {
        // 올리기와 머리 펼치기를 함께. 차례로 하면 올라간 뒤 머리가 펼쳐지며 한 번 멈칫함(홈과 같은 방식)
        coroutineScope {
            launch { header.expand() }
            scroll.animateScrollTo(0)
        }
    }
    if (twoPane) {
        Row(modifier.then(canvas)) {
            // 창이 넓어지면 왼쪽 칸만 늘고 달력은 그 칸 가운데. 왼쪽으로 치우치지 않게
            Column(
                Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(Modifier.widthIn(max = DiaryCalendarSize.pane).fillMaxWidth()) { calendar() }
            }
            Box(Modifier.width(DiarySpacing.hairline).fillMaxHeight().background(DiaryTheme.colors.line))
            Column(
                Modifier
                    .width(DiaryWriteSize.sidePanel)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(top = DiarySpacing.x6)
            ) {
                dayPanel()
            }
        }
    } else {
        Column(modifier.then(canvas), horizontalAlignment = Alignment.CenterHorizontally) {
            // 큰 달 제목이 바 밑으로 스크롤된 만큼 바에 작은 제목이 나타남(`docs/design.md` 탭 상단 바)
            // 오늘·달 넘기기 단추는 늘 바 오른쪽. 작은 제목은 남는 폭만 써 단추와 겹치지 않음
            DiaryTabTopBar(
                title = dates.yearMonth(shown.onDay(1)),
                collapsed = { titleCollapse((-header.offset).toInt(), titleHeight) },
                contentMaxWidth = DiaryCalendarSize.pane,
                onTitleClick = { picking = true },
                actions = { MonthNav(shown < last, awayFromToday, onToday, onMove) }
            )
            // 큰 제목은 스크롤 밖 머리에 둠(홈과 같음). 스크롤 안에 두면 넓힌 누름 면이 위에서 잘림
            DiaryCollapsingHeader(header, Modifier.widthIn(max = DiaryCalendarSize.pane)) {
                Column(Modifier.padding(horizontal = LocalScreenGutter.current)) {
                    DiaryTitleButton(dates.yearMonth(shown.onDay(1)), {
                        picking = true
                    }, Modifier.onSizeChanged { titleHeight = it.height })
                    Spacer(Modifier.height(DiarySpacing.x4))
                }
            }
            // 그날 마지막 줄이 쓰기 버튼에 가리지 않게 아래 여백
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .nestedScroll(header.connection)
                    .verticalScroll(scroll)
                    .padding(bottom = DiarySpacing.x14 + DiarySpacing.x6),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(Modifier.widthIn(max = DiaryCalendarSize.pane).fillMaxWidth()) {
                    calendar()
                    Spacer(Modifier.height(DiarySpacing.x3))
                    dayPanel()
                }
            }
        }
    }
    menuFor?.let { id ->
        EntryMenuFor(
            id,
            favorite = day.rows?.firstOrNull { it.id == id }?.isFavorite == true,
            work = viewModel.menu,
            onDismiss = { menuFor = null },
            onEdit = onEdit
        )
    }
    EntryMenuEvents(viewModel.menu, onTrash)
    if (picking) {
        DiaryMonthSheet(
            title = stringResource(Res.string.calendar_month_sheet_title),
            initialYear = shown.year,
            shown = shown,
            years = remember(last.year) { (DiaryFirstMonth.year..last.year).toList() },
            enabled = { it <= last },
            onPick = { month ->
                picking = false
                scope.launch { pager.scrollToPage(month.pageIndex()) }
            },
            onDismiss = { picking = false }
        )
    }
}

@Composable
internal fun CalendarPanel(
    shown: YearMonth,
    pager: PagerState,
    twoPane: Boolean,
    today: LocalDate,
    selected: LocalDate?,
    lastMonth: YearMonth,
    showToday: Boolean,
    dates: DiaryDateFormat,
    moods: (YearMonth) -> StateFlow<Map<LocalDate, DayMood>>,
    onSelect: (LocalDate) -> Unit,
    onToday: () -> Unit,
    onPick: () -> Unit,
    onMove: (Int) -> Unit
) {
    val nav: @Composable () -> Unit = { MonthNav(shown < lastMonth, showToday, onToday, onMove) }
    Column(Modifier.padding(horizontal = LocalScreenGutter.current)) {
        if (twoPane) {
            Row(Modifier.fillMaxWidth().padding(top = DiarySpacing.x4), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { DiaryTitleButton(dates.yearMonth(shown.onDay(1)), onPick) }
                nav()
            }
            Spacer(Modifier.height(DiarySpacing.x4))
        }
        // 폰에서는 큰 제목이 머리에, 오늘·달 넘기기 단추가 위 바에 있음
        Weekdays(dates)
        Spacer(Modifier.height(DiarySpacing.x1_5))
        // 탭을 열 때는 이번 달만 그리고, 첫 화면이 뜬 뒤 손대기 전에 양옆 달을 미리 그림
        // 세 달을 한꺼번에 그리면 첫 프레임이 무겁고, 미리 그리지 않으면 천천히 끌 때 다음 달이 늦게 채워짐
        var neighbors by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            withFrameNanos {}
            neighbors = true
        }
        HorizontalPager(
            pager,
            Modifier.fillMaxWidth(),
            beyondViewportPageCount = if (neighbors) 1 else 0,
            verticalAlignment = Alignment.Top
        ) { page ->
            val month = monthOfPage(page)
            val cells = remember(month) { monthCells(month) }
            MonthGrid(month, cells, gridMoods(month, cells, moods), today, selected, lastMonth, twoPane, dates, onSelect)
        }
    }
}

/** 격자에 보이는 앞뒤 달 날짜까지의 기분 */
@Composable
private fun gridMoods(
    month: YearMonth,
    cells: List<LocalDate>,
    moods: (YearMonth) -> StateFlow<Map<LocalDate, DayMood>>
): Map<LocalDate, DayMood> {
    val before by remember(month) { moods(cells.first().yearMonth) }.collectAsStateWithLifecycle()
    val inMonth by remember(month) { moods(month) }.collectAsStateWithLifecycle()
    val after by remember(month) { moods(cells.last().yearMonth) }.collectAsStateWithLifecycle()
    return remember(before, inMonth, after) { before + inMonth + after }
}

@Composable
private fun MonthNav(hasNext: Boolean, showToday: Boolean, onToday: () -> Unit, onMove: (Int) -> Unit) {
    val colors = DiaryTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (showToday) {
            DiaryTopBarTextButton(stringResource(Res.string.calendar_today), onToday)
        }
        DiaryIconButton(DiaryIcons.ChevronLeft, stringResource(Res.string.calendar_previous_month), { onMove(-1) })
        DiaryIconButton(DiaryIcons.ChevronRight, stringResource(Res.string.calendar_next_month), { onMove(1) }, enabled = hasNext)
    }
}

@Composable
private fun Weekdays(dates: DiaryDateFormat) {
    val colors = DiaryTheme.colors
    Row(Modifier.fillMaxWidth()) {
        // 2026년 11월 1일이 일요일. 요일 이름만 언어에 맞게 빌려 옴
        for (offset in 0 until DAYS_IN_WEEK) {
            val date = LocalDate(WEEK_YEAR, WEEK_MONTH, 1 + offset)
            BasicText(
                dates.weekdayShort(date),
                modifier = Modifier.weight(1f),
                style = DiaryTheme.typography.captionStrong.copy(color = dayColor(date, colors.textSecondary), textAlign = TextAlign.Center)
            )
        }
    }
}

@Composable
private fun dayColor(date: LocalDate, otherwise: Color): Color = when (date.dayOfWeek) {
    DayOfWeek.SUNDAY -> DiaryTheme.colors.danger
    DayOfWeek.SATURDAY -> DiaryTheme.colors.ink.blue
    else -> otherwise
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    cells: List<LocalDate>,
    days: Map<LocalDate, DayMood>,
    today: LocalDate,
    selected: LocalDate?,
    lastMonth: YearMonth,
    wide: Boolean,
    dates: DiaryDateFormat,
    onSelect: (LocalDate) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x1)) {
        for (week in cells.chunked(DAYS_IN_WEEK)) {
            // 칸마다 얼굴 자리를 늘 두어 한 줄의 칸 높이가 같음. 줄 높이를 내용에 맞추려 두 번 재지 않음
            // 기기 글자를 키우면 칸이 함께 자라 날짜가 잘리지 않음
            Row(Modifier.fillMaxWidth()) {
                for (index in 0 until DAYS_IN_WEEK) {
                    val date = week[index]
                    Box(Modifier.weight(1f)) {
                        val inMonth = date.yearMonth == month
                        // 넘길 수 없는 달(첫 달 앞, 일기가 있는 마지막 달 뒤)의 날은 누르지 않음
                        DayCell(
                            date = date,
                            day = days[date],
                            today = inMonth && date == today,
                            selected = inMonth && date == selected,
                            outside = !inMonth,
                            wide = wide,
                            dates = dates,
                            onClick = { onSelect(date) }.takeIf { date.yearMonth in monthOfPage(0)..lastMonth }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 날짜 칸. [outside]는 앞뒤 달의 날이라 숫자는 `placeholder`(달력 시트와 같음), 기분 아이콘은 흐리게
 * [onClick]이 null이면 누를 수 없음
 */
@Composable
private fun DayCell(
    date: LocalDate,
    day: DayMood?,
    today: Boolean,
    selected: Boolean,
    outside: Boolean,
    wide: Boolean,
    dates: DiaryDateFormat,
    onClick: (() -> Unit)?
) {
    val colors = DiaryTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val faceSize = if (wide) DiaryCalendarSize.faceWide else DiaryCalendarSize.face
    val description =
        listOfNotNull(
            dates.dayWithWeekday(date),
            day?.mood?.let { moodName(it) },
            day?.let { pluralStringResource(Res.plurals.calendar_day_count, it.count, it.count) }
        ).joinToString(", ")
    val press =
        if (onClick == null) {
            Modifier
        } else {
            // 모서리를 clip으로 깎지 않고 바탕을 모양대로 칠함. 칸마다 레이어가 생겨 달력을 처음 그릴 때 무거웠음
            // 고르지 않은 칸은 화면 바탕과 같아 칠하지 않음
            Modifier
                .diaryPress(interaction, colors.textPrimary, DiaryShapes.r12)
                .then(if (selected) Modifier.background(colors.selected, DiaryShapes.r12) else Modifier)
                .clickable(interactionSource = interaction, indication = null, onClick = onClick)
        }
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = if (wide) DiaryCalendarSize.cellWide else DiaryCalendarSize.cell)
            .then(press)
            .clearAndSetSemantics {
                contentDescription = description
                if (onClick != null) role = Role.Button
                this.selected = selected
            }
            .padding(top = DiarySpacing.x1),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DiarySpacing.x1)
    ) {
        Box(
            Modifier
                .defaultMinSize(DiaryCalendarSize.todayWidth, DiaryCalendarSize.todayHeight)
                .then(if (today) Modifier.background(colors.accent, DiaryShapes.full) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            BasicText(
                date.day.toString(),
                // 고른 칸은 selected 바탕이라 일요일 색 대비가 부족함(4.2:1)
                style = DiaryTheme.typography.captionStrong.copy(
                    color =
                        when {
                            outside -> colors.placeholder
                            today -> colors.onAccent
                            selected -> colors.textPrimary
                            else -> dayColor(date, colors.textPrimary)
                        }
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (day == null) {
            Spacer(Modifier.size(faceSize))
        } else {
            // 흐리게 그릴 때 옆으로 비켜 겹친 원이 잘리지 않게 칸 폭만큼 그림
            Box(Modifier.fillMaxWidth().alpha(if (outside) DiaryStateAlpha.DISABLED_CONTENT else 1f), contentAlignment = Alignment.Center) {
                DayFace(
                    day,
                    faceSize,
                    if (wide) DiaryCalendarSize.stackOffsetWide else DiaryCalendarSize.stackOffset,
                    if (selected) colors.selected else colors.canvas
                )
            }
        }
    }
}

/**
 * 그날 마지막 일기의 얼굴
 * 기분을 고른 일기가 둘 이상이면 다른 기분 색을 그 테마 얼굴 모양으로 옅게 뒤에 겹침. 편수는 고른 날 목록에서 보임
 * 앞 얼굴 둘레는 칸 바탕색으로 얼굴 모양을 따라 띄움
 */
@Composable
private fun DayFace(day: DayMood, size: Dp, stackOffset: Dp, background: Color) {
    val mood = day.mood
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        val previous = day.previousMood
        // 기분이 하나뿐이면 글만 쓴 일기가 더 있어도 얼굴 하나. 기분 없는 날은 여러 편임을 겹쳐 보임
        if (previous != null || (mood == null && day.count > 1)) {
            // 뒤 얼굴은 옅게 깔아 앞 얼굴보다 나서지 않게
            MoodSilhouette(
                previous,
                size,
                previous?.let { moodColor(it).copy(alpha = STACK_BACK_ALPHA) } ?: DiaryTheme.colors.sunken,
                Modifier.offset(x = stackOffset)
            )
            MoodSilhouette(mood, size, background, grow = DiaryCalendarSize.stackRing)
        }
        if (mood != null) MoodFace(mood, size) else NoMoodFace(size)
    }
}

/**
 * 고른 날의 일기. 없으면 그날 쓰기를 권함
 * [rows]가 null이면 읽는 중이라 날짜만 두고 아래는 비움. 곧 끝나는 일이라 스켈레톤 없음
 */
@Composable
internal fun DayPanel(
    date: LocalDate,
    rows: List<EntryRow>?,
    dates: DiaryDateFormat,
    previewStyle: TextStyle,
    twoPane: Boolean,
    onOpen: (String) -> Unit,
    onMenu: (String) -> Unit,
    onWrite: () -> Unit,
    failed: Boolean = false,
    onRetry: () -> Unit = {}
) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    val day = dates.dayWithWeekday(date)
    val title =
        if (rows.isNullOrEmpty()) {
            day
        } else {
            stringResource(Res.string.calendar_day_summary, day, pluralStringResource(Res.plurals.calendar_day_count, rows.size, rows.size))
        }
    Column {
        BasicText(
            title,
            // 폰은 격자와 떼고 첫 일기 줄에 붙임(Figma S4: 위 16, 아래 4)
            modifier =
                Modifier.padding(
                    start = LocalScreenGutter.current,
                    end = LocalScreenGutter.current,
                    top = if (twoPane) DiarySpacing.x2 else DiarySpacing.x4,
                    bottom = if (twoPane) DiarySpacing.x2 else DiarySpacing.x1
                ),
            style = (if (twoPane) typography.headline else typography.captionStrong).copy(
                color = if (twoPane) colors.textPrimary else colors.textSecondary
            )
        )
        if (rows == null) {
            if (failed) LoadFailedLine(onRetry, Modifier.padding(horizontal = LocalScreenGutter.current))
            return@Column
        }
        if (rows.isEmpty()) {
            // 달력 아래 한 칸이라 화면 전체용 빈 상태 대신 쓴 글이 없다는 것만 조용히 알림
            DiaryEmptyLine(
                stringResource(Res.string.calendar_empty),
                stringResource(Res.string.calendar_write_on_day),
                onWrite,
                Modifier.padding(horizontal = LocalScreenGutter.current)
            )
        } else {
            rows.forEachIndexed { index, row ->
                val interaction = remember(row.id) { MutableInteractionSource() }
                DiaryEntryLine(
                    row = row,
                    dates = dates,
                    showDate = false,
                    dividerAbove = index > 0,
                    dateColumn = false,
                    previewStyle = previewStyle,
                    modifier =
                        Modifier
                            .diaryPress(interaction, colors.textPrimary, DiaryShapes.r12)
                            .combinedClickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Button,
                                onLongClick = { onMenu(row.id) },
                                onClick = { onOpen(row.id) }
                            )
                )
            }
        }
    }
}

private const val WEEK_YEAR = 2026
private const val WEEK_MONTH = 11

/** 그날 일기를 읽는 중. 아무것도 그리지 않음 */
private val PendingDay = CalendarDay(null, null)

/**
 * 달력 격자의 날 42개(6주, 일요일 시작)
 * 어느 달이든 6주를 그리고 빈칸은 앞뒤 달 날로 채움. 달을 넘겨도 격자 높이가 그대로라 아래 목록이 움직이지 않음
 */
internal fun monthCells(month: YearMonth): List<LocalDate> {
    val first = month.onDay(1)
    // 일요일을 0으로 센 첫날 앞 칸 수
    val before = first.dayOfWeek.ordinal.let { (it + 1) % DAYS_IN_WEEK }
    val start = first.minus(before, DateTimeUnit.DAY)
    return List(WEEKS_SHOWN * DAYS_IN_WEEK) { start.plus(it, DateTimeUnit.DAY) }
}

/** 달력 격자의 주 수. 가장 긴 달에 맞춤 */
private const val WEEKS_SHOWN = 6

/** 하루 여러 편의 뒤 얼굴 투명도. 앞 얼굴보다 나서지 않게 옅게 */
private const val STACK_BACK_ALPHA = 0.35f
