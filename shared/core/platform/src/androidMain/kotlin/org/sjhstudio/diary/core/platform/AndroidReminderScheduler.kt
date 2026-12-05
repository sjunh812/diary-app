package org.sjhstudio.diary.core.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import kotlin.time.Instant
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.WriteReminder

/**
 * `AlarmManager.setWindow`로 정해진 시각부터 10분 안에 알림
 * 일기 알림은 몇 분 늦어도 돼 정확한 알람 권한(`SCHEDULE_EXACT_ALARM`) 없이 씀
 * 다음 한 번만 걸고, 울리면 수신기가 문구와 그다음을 정함
 *
 * 옛 앱과 같은 수신기 이름(`helper.AlarmReceiver`)과 요청 번호 0을 써 업데이트 전에 걸어 둔 옛 예약을 덮어씀
 */
class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {
    override fun schedule(upcoming: List<WriteReminder>) {
        val next = upcoming.firstOrNull() ?: return cancel()
        setAlarm(context, next.at, pendingIntent(context, RECEIVER))
    }

    override fun cancel() = cancelAlarm(context, pendingIntent(context, RECEIVER))

    companion object {
        /** 옛 앱이 예약에 쓴 수신기. 이름을 바꾸면 업데이트 직후 옛 예약이 갈 곳을 잃음 */
        const val RECEIVER = "org.sjhstudio.diary.helper.AlarmReceiver"
    }
}

/**
 * 연속 알림. 쓰기 알림과 수신기가 달라 예약이 서로 덮이지 않음
 * 울릴 때 수신기가 오늘 일기를 다시 보고 문구를 정함
 */
class AndroidStreakReminderScheduler(private val context: Context) : StreakReminderScheduler {
    override fun schedule(at: Instant, text: ReminderText) = setAlarm(context, at, pendingIntent(context, RECEIVER))

    override fun cancel() = cancelAlarm(context, pendingIntent(context, RECEIVER))

    companion object {
        const val RECEIVER = "org.sjhstudio.diary.helper.StreakReminderReceiver"
    }
}

private fun setAlarm(context: Context, at: Instant, intent: PendingIntent) {
    context.getSystemService(AlarmManager::class.java)?.setWindow(AlarmManager.RTC_WAKEUP, at.toEpochMilliseconds(), WINDOW_MILLIS, intent)
}

private fun cancelAlarm(context: Context, intent: PendingIntent) {
    context.getSystemService(AlarmManager::class.java)?.cancel(intent)
}

private fun pendingIntent(context: Context, receiver: String): PendingIntent = PendingIntent.getBroadcast(
    context,
    0,
    Intent().setClassName(context, receiver),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

private const val WINDOW_MILLIS = 10 * 60 * 1000L
