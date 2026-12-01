package org.sjhstudio.diary.core.data.diary

import kotlin.concurrent.Volatile
import kotlin.coroutines.CoroutineContext
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.database.EntryListRow
import org.sjhstudio.diary.core.testing.TestClock

// 날짜별 목록과 휴지통
class DayAndTrashListTest {
    private val db = memoryDatabase()
    private val clock = TestClock(T0)

    @AfterTest
    fun tearDown() {
        db.close()
    }

    @Test
    fun day_and_trash_read_only_the_list_prefix() = runTest {
        db.seed(entry("a", text = LONG), entry("b", text = LONG, deletedAt = T0))

        assertTrue(db.entryDao().onDay(DAY.toString()).first().single().plainText.length < LONG.length)
        assertTrue(db.entryDao().trashed().first().single().row.plainText.length < LONG.length)
    }

    @Test
    fun day_and_trash_previews_match_the_whole_text() = runTest {
        db.seed(entry("a", text = LONG), entry("b", text = LONG, deletedAt = T0))
        val entries = DefaultEntryRepository(db, MEDIA_DIR, clock)
        val trash = DefaultTrashRepository(db, MEDIA_DIR, clock)

        assertEquals(wholeRow("a").toRow(emptyList(), MEDIA_DIR), entries.day(DAY).first().single())
        assertEquals(wholeRow("b").toRow(emptyList(), MEDIA_DIR), trash.items().first().single().row)
    }

    @Test
    fun day_and_trash_shape_rows_off_the_collector() = runTest {
        db.seed(entry("a"), entry("b", deletedAt = T0))
        val dayWork = RecordingDispatcher()
        val trashWork = RecordingDispatcher()

        DefaultEntryRepository(db, MEDIA_DIR, clock, compute = dayWork).day(DAY).first()
        DefaultTrashRepository(db, MEDIA_DIR, clock, compute = trashWork).items().first()

        assertTrue(dayWork.used)
        assertTrue(trashWork.used)
    }

    private suspend fun wholeRow(id: String): EntryListRow = db.entryDao().get(id)!!.wholeListRow()

    private class RecordingDispatcher : CoroutineDispatcher() {
        @Volatile
        var used = false

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            used = true
            Dispatchers.Default.dispatch(context, block)
        }
    }

    private companion object {
        val DAY = LocalDate(2026, 10, 31)

        // 이모지가 끊기는 자리도 봄
        val LONG = "🌊".repeat(100) + "오늘은\n\n바다에 갔다 ".repeat(200)
    }
}
