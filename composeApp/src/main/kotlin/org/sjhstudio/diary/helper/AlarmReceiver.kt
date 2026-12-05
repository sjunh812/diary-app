package org.sjhstudio.diary.helper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.sjhstudio.diary.R
import org.sjhstudio.diary.core.data.reminder.ReminderRepository
import org.sjhstudio.diary.core.model.ReminderText

/**
 * 쓰기 알림 수신기
 * 옛 앱(1.7.x)이 예약에 쓴 이름 그대로
 * 이름을 바꾸면 업데이트 직후 옛 예약이 갈 곳을 잃음
 * 부팅, 앱 업데이트, 시각·시간대 바뀜에는 다시 예약만 하고, 예약한 시각에는 알림을 띄운 뒤 다음을 예약
 * 오늘 이미 썼으면 문구만 바꿈. 알림에는 일기 내용을 넣지 않음(헌법 II)
 */
class AlarmReceiver :
    BroadcastReceiver(),
    KoinComponent {
    override fun onReceive(context: Context, intent: Intent) = afterStartup {
        val reminders = get<ReminderRepository>()
        // 옛 앱과 새 앱이 건 예약은 동작 없이 옴
        // 시스템 알림(부팅 같은)에는 동작이 있음
        // 복원이나 되돌리기로 알림이 꺼졌거나 쉬는 날이면 남아 있던 예약이 와도 띄우지 않음
        val due = if (intent.action == null) reminders.due() else null
        reminders.reschedule()
        if (due != null) showReminder(context, due.written)
    }

    internal fun showReminder(app: Context, written: Boolean) = postReminder(app, CHANNEL) { context ->
        if (written) {
            ReminderText(context.getString(R.string.reminder_written_title), context.getString(R.string.reminder_written_body))
        } else {
            ReminderText(context.getString(R.string.app_name), context.getString(R.string.reminder_body))
        }
    }

    private companion object {
        // 옛 앱과 같은 채널 ID라 사용자가 바꿔 둔 소리·진동 설정이 이어짐
        val CHANNEL = ReminderChannel("alarm_id", R.string.reminder_channel, notificationId = 1)
    }
}
