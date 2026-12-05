package org.sjhstudio.diary.core.data.reminder

import org.sjhstudio.diary.core.data.streak.StreakReminderRepository
import org.sjhstudio.diary.core.model.quietly

/**
 * 쓰기 알림과 연속 알림을 함께 다시 맞춤
 * 일기를 저장한 뒤와 앱을 열어 기록 이전 관문을 지난 뒤에 [refresh]
 * 곁일이라 하나가 실패해도 나머지는 하고, 다음 저장·앱 열기에 다시 맞춤
 */
class Reminders(private val write: ReminderRepository, private val streak: StreakReminderRepository) {
    suspend fun refresh() {
        quietly { write.reschedule() }
        quietly { streak.refresh() }
    }
}
