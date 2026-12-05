package org.sjhstudio.diary.core.platform

import kotlin.coroutines.resume
import kotlin.time.Instant
import kotlinx.coroutines.suspendCancellableCoroutine
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.WriteReminder
import platform.Foundation.NSBundle
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSince1970
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusEphemeral
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/** 알림이 허용(임시 허용 포함)되어 있는지 */
class IosNotificationPermission : NotificationPermission {
    override suspend fun isGranted(): Boolean = suspendCancellableCoroutine { continuation ->
        UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler { settings ->
            val status = settings?.authorizationStatus
            continuation.resume(
                status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional ||
                    status == UNAuthorizationStatusEphemeral
            )
        }
    }
}

/**
 * 쓰기 알림
 * 울릴 때 앱이 돌지 않아 다가오는 알림을 날짜와 문구까지 정해 칸마다 하나씩 검
 * 같은 이름으로 다시 걸면 앞의 것을 바꿈. 저장하거나 앱을 열 때 다시 채움
 * 알림 글은 iosApp의 `Localizable.strings`에 있고, 일기 내용은 넣지 않음(헌법 II)
 */
class IosReminderScheduler : ReminderScheduler {
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override fun schedule(upcoming: List<WriteReminder>) {
        upcoming.take(SLOTS).forEachIndexed { slot, reminder ->
            val content =
                UNMutableNotificationContent().apply {
                    setTitle(localized(if (reminder.written) WRITTEN_TITLE_KEY else TITLE_KEY))
                    setBody(localized(if (reminder.written) WRITTEN_BODY_KEY else BODY_KEY))
                    setSound(UNNotificationSound.defaultSound)
                }
            center.addNotificationRequest(
                UNNotificationRequest.requestWithIdentifier(slotId(slot), content, onceAt(reminder.at)),
                withCompletionHandler = null
            )
        }
        center.removePendingNotificationRequestsWithIdentifiers((upcoming.size until SLOTS).map(::slotId))
    }

    override fun cancel() {
        center.removePendingNotificationRequestsWithIdentifiers((0 until SLOTS).map(::slotId))
    }

    companion object {
        /** 첫 칸 이름. 예전 매일 반복 알림과 같아 업데이트 뒤 첫 예약이 그것을 바꿈 */
        const val REQUEST_ID = "daily-reminder"

        /** 다가오는 알림 칸 수. 앱을 오래 열지 않아도 두 달쯤 오고, 앱 알림 한도 64개 안 */
        const val SLOTS = 30
        private const val TITLE_KEY = "reminder_title"
        private const val BODY_KEY = "reminder_body"
        private const val WRITTEN_TITLE_KEY = "reminder_written_title"
        private const val WRITTEN_BODY_KEY = "reminder_written_body"

        /** 쓰기 알림 칸인지. 누르면 쓰기 화면이 열림 */
        fun isWriteReminder(identifier: String): Boolean = identifier == REQUEST_ID || identifier.startsWith("$REQUEST_ID-")

        private fun slotId(slot: Int): String = if (slot == 0) REQUEST_ID else "$REQUEST_ID-$slot"
    }
}

/**
 * 연속 알림
 * 날짜를 정한 알림 하나. 다시 걸면 앞의 것을 바꿈
 * 문구는 걸 때 정해 저장하거나 앱을 열 때 다시 검
 */
class IosStreakReminderScheduler : StreakReminderScheduler {
    private val center = UNUserNotificationCenter.currentNotificationCenter()

    override fun schedule(at: Instant, text: ReminderText) {
        val content =
            UNMutableNotificationContent().apply {
                setTitle(text.title)
                setBody(text.body)
                setSound(UNNotificationSound.defaultSound)
            }
        center.addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier(REQUEST_ID, content, onceAt(at)),
            withCompletionHandler = null
        )
    }

    override fun cancel() {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(REQUEST_ID))
    }

    companion object {
        /** 이 이름의 알림을 누르면 쓰기 화면이 열림 */
        const val REQUEST_ID = "streak-reminder"
    }
}

// 기기 시간대의 그 날짜·시각에 한 번. 시간대가 바뀌어도 그곳의 같은 시각
private fun onceAt(at: Instant): UNCalendarNotificationTrigger {
    val date = NSDate.dateWithTimeIntervalSince1970(at.epochSeconds.toDouble())
    val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay or NSCalendarUnitHour or NSCalendarUnitMinute
    val components = NSCalendar.currentCalendar.components(units, fromDate = date)
    return UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)
}

private fun localized(key: String): String = NSBundle.mainBundle.localizedStringForKey(key, value = null, table = null)
