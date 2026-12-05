package org.sjhstudio.diary.core.data.reminder

import kotlin.time.Clock
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.model.WriteReminder
import org.sjhstudio.diary.core.model.isWriteReminderDay
import org.sjhstudio.diary.core.model.upcomingWriteReminders
import org.sjhstudio.diary.core.platform.ReminderScheduler

/**
 * 설정의 쓰기 알림을 예약(스펙 016 FR-009)
 * 오늘 썼어도 정한 시각에 오고 문구만 바뀜. 14일 안 쓰면 사흘마다
 * 부팅, 앱 업데이트, 시간대 바뀜, 알림이 온 뒤, 설정을 바꾼 뒤, 저장한 뒤에 [reschedule] 호출
 */
class ReminderRepository(
    private val settings: SettingsRepository,
    private val scheduler: ReminderScheduler,
    /** 오늘까지 마지막으로 쓴 날. 모르면(이전 전) null이라 매일, 쓰지 않은 날 문구 */
    private val lastWritten: suspend () -> LocalDate? = { null },
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = TimeZone::currentSystemDefault
) {
    suspend fun reschedule() {
        val current = settings.settings.first()
        if (current.reminderEnabled) {
            scheduler.schedule(upcomingWriteReminders(clock.now(), timeZone(), current.reminderMinuteOfDay, lastWritten(), UPCOMING))
        } else {
            scheduler.cancel()
        }
    }

    /**
     * 지금 울린 알림을 보일지와 문구(Android 수신기)
     * 꺼져 있거나 오늘이 쉬는 날이면 null
     */
    suspend fun due(): WriteReminder? {
        if (!settings.settings.first().reminderEnabled) return null
        val now = clock.now()
        val today = now.toLocalDateTime(timeZone()).date
        val last = lastWritten()
        return WriteReminder(now, written = last == today).takeIf { isWriteReminderDay(today, last) }
    }

    private companion object {
        /** iOS가 미리 걸어 둘 수. Android는 첫 하나만 씀 */
        const val UPCOMING = 30
    }
}
