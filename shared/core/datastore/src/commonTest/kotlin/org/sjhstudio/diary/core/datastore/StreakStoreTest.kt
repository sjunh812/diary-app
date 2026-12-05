package org.sjhstudio.diary.core.datastore

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import okio.FileSystem
import okio.SYSTEM
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.ShownMilestones

class StreakStoreTest {
    private val start = LocalDate(2026, 11, 27)

    @Test
    fun empty_file_has_shown_nothing() = runTest {
        TestDataStores().use { stores ->
            assertEquals(StreakPrefs(), StreakStore(stores.factory.streak()).current())
        }
    }

    @Test
    fun streak_card_keeps_its_run_start_and_days_written_shown_with_it() = runTest {
        TestDataStores().use { stores ->
            val store = StreakStore(stores.factory.streak())
            store.shown(Anniversary.WrittenDays(100))
            store.shown(Anniversary.StreakDays(7, start))
            assertEquals(ShownMilestones(streak = 7, streakStart = start, daysWritten = 100), store.current().shown)

            store.shown(Anniversary.StreakDays(30, start, daysWritten = 200))
            assertEquals(ShownMilestones(streak = 30, streakStart = start, daysWritten = 200), store.prefs.first().shown)
        }
    }

    @Test
    fun notification_asked_is_kept_apart_from_milestones() = runTest {
        TestDataStores().use { stores ->
            val store = StreakStore(stores.factory.streak())
            store.notificationAsked()
            store.shown(Anniversary.StreakDays(50, start))
            assertTrue(store.current().notificationAsked)
            assertEquals(ShownMilestones(streak = 50, streakStart = start), store.current().shown)
        }
    }

    @Test
    fun broken_file_starts_empty() = runTest {
        TestDataStores().use { stores ->
            FileSystem.SYSTEM.write(stores.directory / DataStoreFactory.STREAK_FILE) { writeUtf8("not a protobuf") }
            assertEquals(StreakPrefs(), StreakStore(stores.factory.streak()).current())
        }
    }
}
