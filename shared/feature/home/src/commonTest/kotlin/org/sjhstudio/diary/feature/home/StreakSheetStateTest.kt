package org.sjhstudio.diary.feature.home

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.model.Streak

// 기록 시트 [공유하기]: 연 사이 끊기면 뺌
class StreakSheetStateTest {
    private fun stateOf(days: Int) = StreakSheetState(
        Streak(days, writtenToday = false, start = LocalDate(2026, 12, 1), longest = 9, daysWritten = 9, brokenBefore = true),
        emptyList()
    )

    @Test
    fun share_shows_from_two_days() {
        assertTrue(stateOf(2).shareable)
        assertFalse(stateOf(1).shareable)
        assertFalse(stateOf(0).shareable)
    }
}
