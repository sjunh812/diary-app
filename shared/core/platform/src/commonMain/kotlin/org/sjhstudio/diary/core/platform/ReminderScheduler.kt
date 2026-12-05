package org.sjhstudio.diary.core.platform

import kotlin.time.Instant
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.WriteReminder

/**
 * 쓰기 알림 예약
 * Android는 첫 알림만 걸고 울릴 때 문구와 그다음을 다시 정함
 * iOS는 울릴 때 앱이 돌지 않아 [upcoming] 모두를 문구까지 정해 검
 */
interface ReminderScheduler {
    /** [upcoming]은 다가오는 순서 */
    fun schedule(upcoming: List<WriteReminder>)

    fun cancel()
}

/**
 * 연속 알림 예약. 쓰기 알림과 채널·식별자를 나눠 서로 덮지 않음
 * 다시 걸면 앞의 예약을 바꿈
 */
interface StreakReminderScheduler {
    /** Android는 울릴 때 오늘 일기를 다시 보고 문구를 정해 [text]를 쓰지 않음 */
    fun schedule(at: Instant, text: ReminderText)

    fun cancel()
}
