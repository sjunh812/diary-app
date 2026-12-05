package org.sjhstudio.diary.core.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.model.StreakArt

/** 화면 시험용 연속 기록. 값을 바로 바꿔 끼움 */
class FakeStreakRepository(
    streak: Streak = Streak.NONE,
    recent: List<RecentDay> = emptyList(),
    var nextAnniversary: Anniversary? = null,
    var hour: Int = DEFAULT_HOUR,
    var last: LocalDate? = null,
    var art: StreakArt? = null
) : StreakRepository {
    override val streak = MutableStateFlow(streak)
    override val recentDays = MutableStateFlow(recent)
    val shown = mutableListOf<Anniversary>()
    var notificationAsked = false

    override suspend fun anniversary(): Anniversary? = nextAnniversary

    override suspend fun markShown(anniversary: Anniversary) {
        shown += anniversary
        nextAnniversary = null
    }

    var restoredCount = 0

    override suspend fun restored() {
        restoredCount++
    }

    override suspend fun art(anniversary: Anniversary): StreakArt? = art

    override suspend fun reminderHour(): Int = hour

    override suspend fun lastWritten(): LocalDate? = last

    override suspend fun wasNotificationAsked(): Boolean = notificationAsked

    override suspend fun markNotificationAsked() {
        notificationAsked = true
    }

    private companion object {
        const val DEFAULT_HOUR = 22
    }
}
