package org.sjhstudio.diary.helper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.sjhstudio.diary.R
import org.sjhstudio.diary.core.data.streak.StreakReminderRepository
import org.sjhstudio.diary.core.model.ReminderText

/**
 * 연속 알림 수신기. 쓰기 알림과 채널·예약을 나눔
 * 울리면 오늘 일기를 다시 보고, 이미 썼거나 연속이 끊겼으면 띄우지 않음
 * 부팅, 앱 업데이트, 시각·시간대 바뀜에는 다시 예약만
 * 알림에는 숫자만, 일기 내용은 넣지 않음(헌법 II)
 */
class StreakReminderReceiver :
    BroadcastReceiver(),
    KoinComponent {
    override fun onReceive(context: Context, intent: Intent) = afterStartup {
        val reminders = get<StreakReminderRepository>()
        val due = if (intent.action == null) reminders.due() else null
        reminders.refresh()
        if (due != null) show(context, due)
    }

    internal fun show(app: Context, text: ReminderText) = postReminder(app, CHANNEL) { text }

    private companion object {
        val CHANNEL = ReminderChannel("streak_reminder", R.string.streak_reminder_channel, notificationId = 3)
    }
}
