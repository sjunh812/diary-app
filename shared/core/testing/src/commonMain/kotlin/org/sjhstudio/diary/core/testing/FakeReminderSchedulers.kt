package org.sjhstudio.diary.core.testing

import kotlin.time.Instant
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.WriteReminder
import org.sjhstudio.diary.core.platform.ReminderScheduler
import org.sjhstudio.diary.core.platform.StreakReminderScheduler

/** 쓰기 알림 예약 기록. 취소는 빈 목록 */
class RecordingReminderScheduler : ReminderScheduler {
    val calls = mutableListOf<List<WriteReminder>>()
    val canceled get() = calls.count { it.isEmpty() }

    override fun schedule(upcoming: List<WriteReminder>) {
        calls += upcoming
    }

    override fun cancel() {
        calls += emptyList<WriteReminder>()
    }
}

/** 연속 알림 예약 기록. 취소는 null */
class RecordingStreakReminderScheduler : StreakReminderScheduler {
    val calls = mutableListOf<Pair<Instant, ReminderText>?>()
    val last get() = calls.lastOrNull()

    override fun schedule(at: Instant, text: ReminderText) {
        calls += at to text
    }

    override fun cancel() {
        calls += null
    }
}
