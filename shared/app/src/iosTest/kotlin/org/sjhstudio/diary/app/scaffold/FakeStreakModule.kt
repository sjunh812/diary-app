package org.sjhstudio.diary.app.scaffold

import org.koin.dsl.module
import org.sjhstudio.diary.core.data.Today
import org.sjhstudio.diary.core.data.reminder.ReminderRepository
import org.sjhstudio.diary.core.data.reminder.Reminders
import org.sjhstudio.diary.core.data.streak.StreakReminderRepository
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.platform.NotificationPermission
import org.sjhstudio.diary.core.testing.FakeSettingsRepository
import org.sjhstudio.diary.core.testing.FakeStreakReminderPreferences
import org.sjhstudio.diary.core.testing.FakeStreakRepository
import org.sjhstudio.diary.core.testing.RecordingReminderScheduler
import org.sjhstudio.diary.core.testing.RecordingStreakReminderScheduler

/** 앱 틀 화면 시험용 오늘, 연속 기록과 알림. 알림은 예약을 적기만 하고 허용된 것으로 둠 */
internal val fakeStreakModule =
    module {
        single { Today() }
        single<StreakRepository> { FakeStreakRepository() }
        single {
            StreakReminderRepository(
                preferences = FakeStreakReminderPreferences(),
                streaks = get(),
                scheduler = RecordingStreakReminderScheduler(),
                permission = object : NotificationPermission {
                    override suspend fun isGranted() = true
                },
                text = { ReminderText("", "") }
            )
        }
        single { Reminders(ReminderRepository(FakeSettingsRepository(), RecordingReminderScheduler()), get()) }
    }
