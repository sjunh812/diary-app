package org.sjhstudio.diary.helper

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import org.sjhstudio.diary.MainActivity
import org.sjhstudio.diary.app.Startup
import org.sjhstudio.diary.app.StartupState
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.platform.R as PlatformR

/**
 * 알림 수신기 공통. 옛 설정 잇기가 끝난 뒤에 [block]을 돌림
 * 시스템은 수신기를 오래 기다리지 않아 시간을 넘기면 멈춤
 */
internal fun <T> T.afterStartup(block: suspend () -> Unit) where T : BroadcastReceiver, T : KoinComponent {
    val pending = goAsync()
    CoroutineScope(Dispatchers.Default).launch {
        try {
            withTimeoutOrNull(RECEIVER_MILLIS) {
                // 앱을 한 번도 열지 않았어도 옛 설정 잇기가 끝난 뒤의 설정으로 예약
                val startup = get<Startup>()
                startup.start()
                startup.state.first { it is StartupState.Ready }
                block()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 공간이 찬 기기에서 설정을 읽지 못해도 앱이 꺼지면 안 됨
            // 다음에 앱을 열면 다시 예약
        } finally {
            pending.finish()
        }
    }
}

/** 알림 채널 하나 */
internal data class ReminderChannel(val id: String, val nameRes: Int, val notificationId: Int)

/**
 * 누르면 쓰기 화면으로 가는 알림. 허용되지 않았으면 띄우지 않음
 * 앱 언어를 따로 고른 사람에게도 그 언어로. 수신기의 기본 문맥은 시스템 언어
 */
internal fun postReminder(app: Context, channel: ReminderChannel, text: (Context) -> ReminderText) {
    val context = ContextCompat.getContextForLanguage(app)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    val manager = NotificationManagerCompat.from(context)
    if (!manager.areNotificationsEnabled()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(
            NotificationChannel(channel.id, context.getString(channel.nameRes), NotificationManager.IMPORTANCE_DEFAULT)
        )
    }
    // 앱이 떠 있으면 새로 만들지 않고 그 화면이 받음
    val open =
        Intent(context, MainActivity::class.java)
            .setAction(MainActivity.ACTION_WRITE)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    val content = text(context)
    val notification =
        NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(PlatformR.drawable.ic_notification)
            .setContentTitle(content.title)
            .setContentText(content.body)
            .setAutoCancel(true)
            .setContentIntent(PendingIntent.getActivity(context, channel.notificationId, open, PendingIntent.FLAG_IMMUTABLE))
            .build()
    manager.notify(channel.notificationId, notification)
}

private const val RECEIVER_MILLIS = 8_000L
