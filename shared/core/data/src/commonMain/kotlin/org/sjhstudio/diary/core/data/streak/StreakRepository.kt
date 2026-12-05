package org.sjhstudio.diary.core.data.streak

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.model.StreakArt

/** 연속 기록(스펙 016). 홈 칩·기록 시트, 기념일 카드, 알림 시각과 쉬어 간 날 */
interface StreakRepository {
    /** 홈 칩과 기록 시트. 읽지 못하면 연속 없음 */
    val streak: Flow<Streak>

    /** 기록 시트 최근 7일 */
    val recentDays: Flow<List<RecentDay>>

    /** 저장 뒤나 홈을 열 때 띄울 기념일 카드. 띄웠으면 [markShown] */
    suspend fun anniversary(): Anniversary?

    suspend fun markShown(anniversary: Anniversary)

    /** 복원으로 일기가 들어옴. 복원한 기록으로 이미 지난 기념일은 띄우지 않음 */
    suspend fun restored()

    /** 기념일 카드·공유 이미지 그림. 읽지 못하면 null */
    suspend fun art(anniversary: Anniversary): StreakArt?

    /** 연속 알림 시(0~23) */
    suspend fun reminderHour(): Int

    /** 오늘까지 마지막으로 쓴 날. 쓴 적이 없거나 읽지 못하면 null */
    suspend fun lastWritten(): LocalDate?

    /** 알림 권한을 이미 물었는지 */
    suspend fun wasNotificationAsked(): Boolean

    suspend fun markNotificationAsked()
}
