package org.sjhstudio.diary.feature.settings

import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.sjhstudio.diary.core.data.AdPrivacy
import org.sjhstudio.diary.core.data.BackupRepository
import org.sjhstudio.diary.core.data.diary.TrashRepository
import org.sjhstudio.diary.core.migration.MigrationFollowUp
import org.sjhstudio.diary.core.model.BackupConnection

val settingsFeatureModule =
    module {
        viewModel {
            // MigrationFollowUp은 앱 모듈이 일기 DB와 함께 만듦
            val followUp = get<MigrationFollowUp>()
            MigrationReportViewModel(
                get(),
                TimeZone.currentSystemDefault(),
                retryDeferred = followUp::retryDeferredNow,
                retryingDeferred = { followUp.retryingDeferred }
            )
        }
        viewModel {
            SettingsViewModel(
                get(),
                get(),
                trashCount = get<TrashRepository>().count(),
                plans = get(),
                showsMigrationReport = { showsMigrationReport(get()) },
                fonts = get(),
                notifications = get(),
                backup = get<BackupRepository>().status
                    .map { SettingsBackup(it.connection != BackupConnection.NotConnected, it.lastSuccessAt) }
                    .distinctUntilChanged(),
                adPrivacyRequired = get<AdPrivacy>().choicesRequired,
                telemetry = get()
            )
        }
        viewModel { MoodThemeViewModel(get(), get(), telemetry = get()) }
        viewModel { ReminderSettingsViewModel(get(), get(), get(), get(), get(), get()) }
        viewModel { ConvenienceViewModel(get(), get(), get()) }
        viewModel { FontSettingsViewModel(get(), get(), get()) }
        viewModel { LicensesViewModel() }
        viewModel { FontReplacedNoticeViewModel(get()) }
    }
