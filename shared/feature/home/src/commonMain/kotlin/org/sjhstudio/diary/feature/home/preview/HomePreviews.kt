package org.sjhstudio.diary.feature.home.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.YearMonth
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.EntryRow
import org.sjhstudio.diary.core.model.ListStyle
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.Weather
import org.sjhstudio.diary.core.model.richtext.PreviewText
import org.sjhstudio.diary.core.ui.DiaryMonthSheet
import org.sjhstudio.diary.feature.home.HomeScreen
import org.sjhstudio.diary.feature.home.toHomeItems

private val Today = LocalDate(2026, 10, 31)
private val Done = LoadState.NotLoading(endOfPaginationReached = true)
private val Failed = LoadStates(refresh = LoadState.Error(IllegalStateException()), prepend = Done, append = Done)

private val Rows =
    listOf(
        EntryRow("1", Today, LocalTime(21, 40), "퇴근길에 한강까지 걸었다. 바람이 차가웠는데 그래서 더 좋았다.", Mood.GOOD, Weather.SUNNY, "망원동", true, listOf(null)),
        EntryRow("2", Today, LocalTime(8, 10), "아침 회의가 길었다. 커피 두 잔째인데도 눈이 감긴다.", Mood.TIRED, Weather.CLOUDY, null, false, emptyList()),
        EntryRow("3", LocalDate(2026, 9, 30), LocalTime(20, 30), "제주 마지막 날.", Mood.COOL, Weather.SUNNY, "제주 애월", false, emptyList())
    )

/** 줄마다 쓴 일정. 3줄과 전체 */
private const val SCHEDULE = "09:00 병원 예약\n11:00 은행 들르기\n14:00 팀 회의\n16:30 택배 보내기\n18:00 장보기"

private val ScheduleRows =
    listOf(
        EntryRow("s1", Today, LocalTime(9, 0), SCHEDULE, Mood.GOOD, Weather.SUNNY, "우리 집", false, emptyList()),
        EntryRow(
            "s2", Today,
            LocalTime(
                9,
                0
            ),
            SCHEDULE, Mood.GOOD, Weather.SUNNY, "우리 집", false, emptyList(), previewLines = PreviewText.UNLIMITED
        )
    )

@Composable
private fun Home(
    dark: Boolean,
    rows: List<EntryRow> = Rows,
    favoritesOnly: Boolean = false,
    style: ListStyle = ListStyle.FEED,
    failed: Boolean = false
) = DiaryTheme(darkTheme = dark) {
    val data = (if (failed) PagingData.empty(Failed) else PagingData.from(rows)).toHomeItems(favoritesOnly)
    HomeScreen(
        title = "2026년 10월",
        rows = flowOf(data).collectAsLazyPagingItems(),
        list = rememberLazyListState(),
        grid = rememberLazyGridState(),
        style = style,
        favoritesOnly = favoritesOnly,
        selectedId = null,
        today = Today,
        previewStyle = DiaryTheme.typography.body,
        onToggleFavorites = {},
        onPickMonth = {},
        onOpen = {},
        onMenu = {},
        onWrite = {},
        onSearch = {}
    )
}

@Preview(name = "홈 · 라이트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeLight() = Home(dark = false)

@Preview(name = "홈 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeDark() = Home(dark = true)

@Preview(name = "홈 · 카드", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeCard() = Home(dark = false, style = ListStyle.CARD)

@Preview(name = "홈 · 사진 격자", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomePhotoGrid() = Home(dark = true, style = ListStyle.PHOTO_GRID)

@Preview(name = "홈 · 빈 상태", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeEmpty() = Home(dark = false, rows = emptyList())

@Preview(name = "홈 · 즐겨찾기 없음", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeNoFavorites() = Home(dark = true, rows = emptyList(), favoritesOnly = true)

@Preview(name = "홈 · 읽기 실패 · 라이트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeFailedLight() = Home(dark = false, failed = true)

@Preview(name = "홈 · 읽기 실패 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeFailedDark() = Home(dark = true, failed = true)

@Preview(name = "연·월 고르기", locale = "ko", widthDp = 390, heightDp = 500)
@Composable
private fun MonthPicker() = DiaryTheme(darkTheme = false) {
    Box {
        DiaryMonthSheet(
            title = "날짜로 가기",
            initialYear = 2026,
            shown = YearMonth(2026, 10),
            years = listOf(2026),
            enabled = { it == YearMonth(2026, 9) || it == YearMonth(2026, 10) },
            onPick = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "홈 · 줄마다 쓴 일정 3줄·전체 · 라이트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeScheduleLight() = Home(dark = false, rows = ScheduleRows)

@Preview(name = "홈 · 줄마다 쓴 일정 3줄·전체 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun HomeScheduleDark() = Home(dark = true, rows = ScheduleRows)
