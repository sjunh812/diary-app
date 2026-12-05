package org.sjhstudio.diary.feature.calendar

import androidx.lifecycle.SavedStateHandle
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth
import org.sjhstudio.diary.core.data.diary.EntryRepository
import org.sjhstudio.diary.core.model.DayMood
import org.sjhstudio.diary.core.model.Entry
import org.sjhstudio.diary.core.model.EntryDetail
import org.sjhstudio.diary.core.model.EntryRow
import org.sjhstudio.diary.core.platform.FontInstallState
import org.sjhstudio.diary.core.platform.FontInstaller
import org.sjhstudio.diary.core.testing.FakeEntryRepository
import org.sjhstudio.diary.core.testing.FakeSettingsRepository
import org.sjhstudio.diary.core.testing.fakeEntryRow
import org.sjhstudio.diary.core.ui.EntryMenuEvent

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModelTest {
    private var today = LocalDate(2026, 10, 31)

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(vararg days: LocalDate) = CalendarViewModel(
        FakeEntryRepository(
            days.associateWith {
                DayMood(it, null, 1)
            }
        ),
        FakeSettingsRepository(),
        NoFonts,
        today = { today },
        saved = SavedStateHandle()
    )

    private fun viewModel(rows: List<EntryRow> = emptyList(), slowDays: Map<LocalDate, Flow<List<EntryRow>>>): CalendarViewModel {
        val entries =
            object : EntryRepository by FakeEntryRepository(rows = rows) {
                override fun day(date: LocalDate): Flow<List<EntryRow>> = slowDays[date] ?: flowOf(rows.filter { it.date == date })
            }
        return CalendarViewModel(entries, FakeSettingsRepository(), NoFonts, today = { today }, saved = SavedStateHandle())
    }

    @Test
    fun opens_on_today() {
        assertEquals(today, viewModel().selected.value)
    }

    @Test
    fun moving_to_another_month_selects_its_first_day() {
        val model = viewModel(LocalDate(2026, 9, 20))

        model.showMonth(YearMonth(2026, 9))

        assertEquals(LocalDate(2026, 9, 1), model.selected.value)
    }

    @Test
    fun coming_back_to_this_month_selects_today_not_the_old_pick() {
        val model = viewModel()
        model.select(LocalDate(2026, 10, 5))
        model.showMonth(YearMonth(2026, 9))

        model.showMonth(YearMonth(2026, 10))

        assertEquals(today, model.selected.value)
    }

    /** 앞뒤 달 날짜를 눌러 넘어가면 누른 날을 그대로 둠 */
    @Test
    fun keeps_a_day_picked_in_the_shown_month() {
        val model = viewModel()
        model.select(LocalDate(2026, 9, 28))

        model.showMonth(YearMonth(2026, 9))

        assertEquals(LocalDate(2026, 9, 28), model.selected.value)
    }

    /** 고른 날은 하나. 새로 고르면 앞서 고른 날은 남지 않음 */
    @Test
    fun picking_a_day_replaces_the_previous_pick() {
        val model = viewModel(LocalDate(2026, 9, 3))
        model.select(LocalDate(2026, 10, 3))

        model.select(LocalDate(2026, 9, 7))

        assertEquals(LocalDate(2026, 9, 7), model.selected.value)
    }

    /** 내년 일정도 메모로 쓰게 일기가 없어도 10년 뒤 12월까지 넘김 */
    @Test
    fun the_calendar_turns_to_ten_years_ahead() {
        assertEquals(YearMonth(2036, 12), viewModel().lastMonth.value)
        assertEquals(YearMonth(2036, 12), viewModel(LocalDate(2027, 3, 1)).lastMonth.value)
    }

    @Test
    fun an_entry_past_ten_years_opens_its_month() {
        assertEquals(YearMonth(2050, 3), viewModel(LocalDate(2050, 3, 1)).lastMonth.value)
    }

    @Test
    fun a_new_year_moves_the_last_month() {
        val model = viewModel()

        today = LocalDate(2027, 1, 1)
        model.refreshToday()

        assertEquals(YearMonth(2037, 12), model.lastMonth.value)
    }

    /** 일기가 있는 날에 "이 날 쓰기"가 먼저 보이지 않게 읽는 중과 빈 날을 구분 */
    @Test
    fun before_the_rows_arrive_the_day_is_unknown_not_empty() = runTest {
        val slow = MutableSharedFlow<List<EntryRow>>()
        val model = viewModel(slowDays = mapOf(today to slow))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.day.collect() }

        assertEquals(CalendarDay(today, null), model.day.value)

        slow.emit(emptyList())

        assertEquals(CalendarDay(today, emptyList()), model.day.value)
    }

    /** 그날 일기를 읽지 못하면 읽는 중 대신 다시 시도를 보이고, 다시 시도하면 다시 읽음 */
    @Test
    fun a_failed_day_shows_retry_and_reads_again() = runTest {
        var fail = true
        val day = flow {
            if (fail) throw IllegalStateException("disk")
            emit(emptyList<EntryRow>())
        }
        val model = viewModel(slowDays = mapOf(today to day))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.day.collect() }

        assertEquals(CalendarDay(today, null, failed = true), model.day.value)

        fail = false
        model.retry()

        assertEquals(CalendarDay(today, emptyList()), model.day.value)
    }

    /** 달을 읽은 뒤 일기 없는 날을 누르면 기다리지 않고 바로 빈 날. 비었다 채워지는 깜빡임 없음 */
    @Test
    fun an_empty_day_of_a_read_month_is_empty_at_once() = runTest {
        val empty = LocalDate(today.year, today.month, 2)
        val slow = MutableSharedFlow<List<EntryRow>>()
        val model = viewModel(rows = listOf(fakeEntryRow("a", today)), slowDays = mapOf(empty to slow))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.day.collect() }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.moods(today.yearMonth).collect() }

        model.select(empty)

        assertEquals(CalendarDay(empty, emptyList()), model.day.value)
    }

    /** 새 날짜 아래에 지난 날 일기가 보이지 않음 */
    @Test
    fun picking_another_day_hides_the_rows_of_the_last_one() = runTest {
        val written = LocalDate(2026, 10, 5)
        val row = fakeEntryRow("a", today)
        val slow = MutableSharedFlow<List<EntryRow>>()
        val model = viewModel(rows = listOf(row), slowDays = mapOf(written to slow))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.day.collect() }
        assertEquals(CalendarDay(today, listOf(row)), model.day.value)

        model.select(written)

        assertEquals(CalendarDay(written, null), model.day.value)
    }

    /** 앱이 꺼졌다 돌아와도 고른 날 유지 */
    @Test
    fun the_picked_day_survives_the_app_being_killed() {
        val saved = SavedStateHandle()
        val first = CalendarViewModel(FakeEntryRepository(), FakeSettingsRepository(), NoFonts, today = { today }, saved = saved)
        first.select(LocalDate(2026, 9, 3))
        val again = CalendarViewModel(FakeEntryRepository(), FakeSettingsRepository(), NoFonts, today = { today }, saved = saved)

        assertEquals(LocalDate(2026, 9, 3), again.selected.value)
    }

    /** 달을 넘겨 다녀와도 얼굴이 사라졌다 나타나지 않게 읽은 값 유지 */
    @Test
    fun a_month_read_once_is_there_at_once_when_you_come_back() = runTest {
        val day = LocalDate(2026, 9, 3)
        val model = viewModel(day)
        val month = YearMonth(2026, 9)
        val first = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.moods(month).collect() }
        assertEquals(setOf(day), model.moods(month).value.keys)
        first.cancel()

        assertEquals(setOf(day), model.moods(month).value.keys)
    }

    /** 달 일기가 연달아 바뀌면 앞서 미리 읽던 것을 멈추고 새로 읽음. 읽기가 쌓이지 않음 */
    @Test
    fun a_month_change_cancels_the_previous_prefetch() = runTest {
        val day = LocalDate(2026, 9, 3)
        val month = YearMonth(2026, 9)
        val moods = MutableSharedFlow<Map<LocalDate, DayMood>>()
        var reading = 0
        val entries =
            object : EntryRepository by FakeEntryRepository() {
                override fun month(month: YearMonth): Flow<Map<LocalDate, DayMood>> = moods

                override fun day(date: LocalDate): Flow<List<EntryRow>> = flow {
                    reading++
                    try {
                        awaitCancellation()
                    } finally {
                        reading--
                    }
                }
            }
        val model = CalendarViewModel(entries, FakeSettingsRepository(), NoFonts, today = { today }, saved = SavedStateHandle())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { model.moods(month).collect() }

        moods.emit(mapOf(day to DayMood(day, null, 1)))
        moods.emit(mapOf(day to DayMood(day, null, 2)))
        advanceUntilIdle()

        assertEquals(1, reading)
    }

    /** 켜 둔 채 자정을 넘기면 오늘을 보던 사람은 새 오늘을 봄 */
    @Test
    fun a_new_day_moves_today_and_the_selection_that_followed_it() {
        today = LocalDate(2026, 10, 30)
        val model = viewModel()

        today = LocalDate(2026, 10, 31)

        assertEquals(false, model.refreshToday())
        assertEquals(today, model.todayState.value)
        assertEquals(today, model.selected.value)
    }

    @Test
    fun a_new_day_leaves_a_day_the_user_picked() {
        today = LocalDate(2026, 10, 30)
        val model = viewModel()
        model.select(LocalDate(2026, 10, 5))

        today = LocalDate(2026, 10, 31)
        model.refreshToday()

        assertEquals(LocalDate(2026, 10, 5), model.selected.value)
        assertEquals(today, model.todayState.value)
    }

    @Test
    fun a_new_month_asks_the_calendar_to_turn_and_opens_the_next_page() {
        val model = viewModel()

        today = LocalDate(2026, 11, 1)

        assertEquals(true, model.refreshToday())
        assertEquals(today, model.selected.value)
    }

    @Test
    fun the_same_day_changes_nothing() {
        val model = viewModel()
        model.select(LocalDate(2026, 10, 5))

        assertEquals(false, model.refreshToday())
        assertEquals(LocalDate(2026, 10, 5), model.selected.value)
    }

    @Test
    fun page_numbers_round_trip() {
        for (month in listOf(YearMonth(1900, 1), YearMonth(1999, 12), YearMonth(2100, 12))) {
            assertEquals(month, monthOfPage(month.pageIndex()))
        }
    }

    private class Menu(val detail: EntryDetail) : EntryRepository by FakeEntryRepository() {
        var favorite: Boolean? = null
        var trashed: String? = null

        override fun entry(id: String): Flow<EntryDetail?> = flowOf(detail.takeIf { it.entry.id == id })

        // DB처럼 저장된 일기만 뒤집음
        override suspend fun toggleFavorite(id: String) {
            if (id == detail.entry.id) favorite = !(favorite ?: detail.entry.isFavorite)
        }

        override suspend fun moveToTrash(id: String) {
            trashed = id
        }
    }

    private fun detail(favorite: Boolean) = EntryDetail(
        Entry(
            id = "a",
            date = today,
            time = LocalTime(21, 40),
            bodyHtml = "",
            plainText = "공유할 글",
            mood = null,
            weather = null,
            placeName = null,
            isFavorite = favorite,
            createdAt = Instant.fromEpochMilliseconds(0),
            updatedAt = Instant.fromEpochMilliseconds(0)
        ),
        emptyList()
    )

    private fun menuViewModel(entries: Menu) = CalendarViewModel(entries, FakeSettingsRepository(), NoFonts, today = {
        today
    }, saved = SavedStateHandle())

    @Test
    fun menu_flips_favorite_from_the_stored_entry() {
        val plain = Menu(detail(favorite = false))
        menuViewModel(plain).menu.toggleFavorite("a")
        assertEquals(true, plain.favorite)

        val starred = Menu(detail(favorite = true))
        menuViewModel(starred).menu.toggleFavorite("a")
        assertEquals(false, starred.favorite)
    }

    @Test
    fun menu_does_nothing_for_an_entry_that_is_gone() {
        val entries = Menu(detail(favorite = false))

        menuViewModel(entries).menu.toggleFavorite("gone")

        assertNull(entries.favorite)
    }

    /** 화면이 받기 전에 끝나도 다음에 받는 화면에 전해짐 */
    @Test
    fun menu_tells_the_screen_after_the_entry_is_in_the_trash() = runTest {
        val entries = Menu(detail(favorite = false))
        val vm = menuViewModel(entries)

        vm.menu.moveToTrash("a")
        advanceUntilIdle()

        assertEquals("a", entries.trashed)
        assertEquals(EntryMenuEvent.Trashed("a"), vm.menu.events.first())
    }

    /** 메뉴가 닫혀도 공유할 일기는 화면 모델 범위에서 끝까지 읽힘 */
    @Test
    fun sharing_survives_the_menu_closing() = runTest {
        val vm = menuViewModel(Menu(detail(favorite = false)))

        vm.menu.share("a")
        advanceUntilIdle()

        assertEquals("공유할 글", (vm.menu.events.first() as EntryMenuEvent.Share).entry.plainText)
    }

    private object NoFonts : FontInstaller {
        override fun installedPath(id: String): String? = null

        override fun install(id: String) = kotlinx.coroutines.flow.emptyFlow<FontInstallState>()
    }
}
