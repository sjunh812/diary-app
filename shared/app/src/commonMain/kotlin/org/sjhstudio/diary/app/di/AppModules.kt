package org.sjhstudio.diary.app.di

import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import okio.FileSystem
import okio.Path.Companion.toPath
import okio.SYSTEM
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.core.scope.Scope
import org.koin.dsl.bind
import org.koin.dsl.module
import org.sjhstudio.diary.app.Startup
import org.sjhstudio.diary.app.StartupWork
import org.sjhstudio.diary.app.ads.AdRemoval
import org.sjhstudio.diary.app.backup.BackupSettingsBridge
import org.sjhstudio.diary.app.font.ChosenFontDownload
import org.sjhstudio.diary.app.lock.LockController
import org.sjhstudio.diary.app.maintenance.DiaryCleanup
import org.sjhstudio.diary.app.navigation.AppLaunch
import org.sjhstudio.diary.app.scaffold.HomeTopState
import org.sjhstudio.diary.app.scaffold.appLocked
import org.sjhstudio.diary.app.scaffold.appShellModule
import org.sjhstudio.diary.core.backup.AutoBackupNotifier
import org.sjhstudio.diary.core.backup.BackupAlerts
import org.sjhstudio.diary.core.backup.BackupAppInfo
import org.sjhstudio.diary.core.backup.BackupController
import org.sjhstudio.diary.core.backup.BackupFailureLog
import org.sjhstudio.diary.core.backup.BackupGate
import org.sjhstudio.diary.core.backup.BackupRunner
import org.sjhstudio.diary.core.backup.BundleExporter
import org.sjhstudio.diary.core.backup.ConnectedAccountAuthorizer
import org.sjhstudio.diary.core.backup.LegacyBackupImporter
import org.sjhstudio.diary.core.backup.LegacyPhotoCopier
import org.sjhstudio.diary.core.backup.LongWork
import org.sjhstudio.diary.core.backup.ManifestSettings
import org.sjhstudio.diary.core.backup.MergeApplier
import org.sjhstudio.diary.core.backup.PhotoFetcher
import org.sjhstudio.diary.core.backup.RestoreCatalog
import org.sjhstudio.diary.core.backup.RestoreController
import org.sjhstudio.diary.core.backup.RestorePlanner
import org.sjhstudio.diary.core.backup.RollbackManager
import org.sjhstudio.diary.core.backup.findBackupToOffer
import org.sjhstudio.diary.core.data.AdRepository
import org.sjhstudio.diary.core.data.AppUpdateRepository
import org.sjhstudio.diary.core.data.BackupRepository
import org.sjhstudio.diary.core.data.ContextTips
import org.sjhstudio.diary.core.data.DefaultSettingsRepository
import org.sjhstudio.diary.core.data.DefaultWelcomeRepository
import org.sjhstudio.diary.core.data.FeatureIntros
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.PromptRepository
import org.sjhstudio.diary.core.data.RestoreRepository
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.data.ShareRewardAds
import org.sjhstudio.diary.core.data.ShareRewards
import org.sjhstudio.diary.core.data.Today
import org.sjhstudio.diary.core.data.WelcomeRepository
import org.sjhstudio.diary.core.data.autofill.AutoFill
import org.sjhstudio.diary.core.data.autofill.AutoFillPreferences
import org.sjhstudio.diary.core.data.autofill.DefaultAutoFillPreferences
import org.sjhstudio.diary.core.data.diary.DefaultDraftRepository
import org.sjhstudio.diary.core.data.diary.DefaultEntryRepository
import org.sjhstudio.diary.core.data.diary.DefaultStatsRepository
import org.sjhstudio.diary.core.data.diary.DefaultTrashRepository
import org.sjhstudio.diary.core.data.diary.DraftRepository
import org.sjhstudio.diary.core.data.diary.EntryRepository
import org.sjhstudio.diary.core.data.diary.MediaRepository
import org.sjhstudio.diary.core.data.diary.StatsRepository
import org.sjhstudio.diary.core.data.diary.TrashRepository
import org.sjhstudio.diary.core.data.lock.DefaultLockRepository
import org.sjhstudio.diary.core.data.lock.LockRepository
import org.sjhstudio.diary.core.data.photo.DefaultMediaRepository
import org.sjhstudio.diary.core.data.photo.PhotoStore
import org.sjhstudio.diary.core.data.photo.ThumbnailEncoder
import org.sjhstudio.diary.core.data.photo.ThumbnailRepository
import org.sjhstudio.diary.core.data.reminder.NotificationAllowance
import org.sjhstudio.diary.core.data.reminder.ReminderRepository
import org.sjhstudio.diary.core.data.reminder.Reminders
import org.sjhstudio.diary.core.data.streak.DefaultStreakReminderPreferences
import org.sjhstudio.diary.core.data.streak.DefaultStreakRepository
import org.sjhstudio.diary.core.data.streak.StreakReminderPreferences
import org.sjhstudio.diary.core.data.streak.StreakReminderRepository
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.database.DatabaseFactory
import org.sjhstudio.diary.core.database.DiaryDatabase
import org.sjhstudio.diary.core.datastore.AdStore
import org.sjhstudio.diary.core.datastore.BackupStore
import org.sjhstudio.diary.core.datastore.DataStoreFactory
import org.sjhstudio.diary.core.datastore.LockStore
import org.sjhstudio.diary.core.datastore.PromptStore
import org.sjhstudio.diary.core.datastore.SettingsStore
import org.sjhstudio.diary.core.datastore.StreakStore
import org.sjhstudio.diary.core.datastore.WelcomeStore
import org.sjhstudio.diary.core.drive.DriveApi
import org.sjhstudio.diary.core.drive.createDriveApi
import org.sjhstudio.diary.core.migration.LegacyListPreview
import org.sjhstudio.diary.core.migration.LegacyLockBootstrap
import org.sjhstudio.diary.core.migration.LegacyMigration
import org.sjhstudio.diary.core.migration.LegacySettingsBootstrap
import org.sjhstudio.diary.core.migration.MigrationFollowUp
import org.sjhstudio.diary.core.model.DiaryFont
import org.sjhstudio.diary.core.platform.AppFiles
import org.sjhstudio.diary.core.platform.DeviceName
import org.sjhstudio.diary.core.platform.DriveAuthorizer
import org.sjhstudio.diary.core.platform.FontInstaller
import org.sjhstudio.diary.core.platform.FreeSpace
import org.sjhstudio.diary.core.platform.ImageDecoder
import org.sjhstudio.diary.core.platform.Telemetry
import org.sjhstudio.diary.core.platform.devicePinKeyStore
import org.sjhstudio.diary.core.ui.FontWarmup
import org.sjhstudio.diary.core.ui.SafetyNet
import org.sjhstudio.diary.core.weather.WeatherSource
import org.sjhstudio.diary.core.weather.createWeatherSource
import org.sjhstudio.diary.feature.backup.backupAlertText
import org.sjhstudio.diary.feature.backup.backupFeatureModule
import org.sjhstudio.diary.feature.backup.backupFolderText
import org.sjhstudio.diary.feature.backup.backupReadme
import org.sjhstudio.diary.feature.calendar.calendarFeatureModule
import org.sjhstudio.diary.feature.home.HomeMonths
import org.sjhstudio.diary.feature.home.homeFeatureModule
import org.sjhstudio.diary.feature.insight.insightFeatureModule
import org.sjhstudio.diary.feature.lock.lockFeatureModule
import org.sjhstudio.diary.feature.migration.migrationFeatureModule
import org.sjhstudio.diary.feature.plus.plusFeatureModule
import org.sjhstudio.diary.feature.search.searchFeatureModule
import org.sjhstudio.diary.feature.settings.settingsFeatureModule
import org.sjhstudio.diary.feature.settings.streakReminderText
import org.sjhstudio.diary.feature.trash.trashFeatureModule
import org.sjhstudio.diary.feature.welcome.welcomeFeatureModule
import org.sjhstudio.diary.feature.write.WriteMediaPath
import org.sjhstudio.diary.feature.write.writeFeatureModule

/**
 * 앱 프로세스와 함께 사는 코루틴 범위
 * DataStore와 시작 작업이 씀
 */
internal val APP_SCOPE = named("appScope")

/**
 * 앱 범위의 일 하나가 실패해도 앱이 꺼지지 않음
 * 예외 메시지에는 일기 내용이 섞일 수 있어 [report]에는 종류만 넘김
 */
internal fun appCoroutineScope(
    context: CoroutineContext = Dispatchers.IO,
    report: (kind: String) -> Unit = { println("앱 범위 작업 실패: $it") }
): CoroutineScope {
    val handler = CoroutineExceptionHandler { _, error -> report(error::class.simpleName.orEmpty()) }
    return CoroutineScope(SupervisorJob() + context + handler)
}

/** 플랫폼마다 다른 것: 파일 자리([AppFiles])와 DB 만들기([DatabaseFactory]) */
internal expect val platformModule: Module

internal fun appModules(isDebug: Boolean): List<Module> = listOf(
    platformModule,
    lockFeatureModule,
    migrationFeatureModule,
    settingsFeatureModule,
    writeFeatureModule,
    homeFeatureModule,
    calendarFeatureModule,
    searchFeatureModule,
    insightFeatureModule,
    trashFeatureModule,
    backupFeatureModule,
    welcomeFeatureModule,
    plusFeatureModule,
    appShellModule,
    coreModule(isDebug),
    diaryDataModule,
    streakModule,
    backupModule,
    autoFillModule
)

/** 날씨·장소 자동 입력. 날씨는 기기에서 MET Norway를 바로 부름 */
private val autoFillModule = module {
    single<WeatherSource> { createWeatherSource() }
    single { AutoFill(get(), get()) }
    single<AutoFillPreferences> { DefaultAutoFillPreferences(get()) }
}

/** 시작, 설정, 잠금, 알림, 통계, 광고 */
private fun coreModule(isDebug: Boolean) = module {
    single(APP_SCOPE) { appCoroutineScope() }
    single { DataStoreFactory(get<AppFiles>().dataStoreDirectory, get(APP_SCOPE)) }
    single { SettingsStore(get<DataStoreFactory>().settings()) }
    single { LockStore(get<DataStoreFactory>().lock()) }
    single<SettingsRepository> { DefaultSettingsRepository(get()) }
    // 잠금 확인값은 기기 키로 만듦
    single<LockRepository> { DefaultLockRepository(get(), devicePinKeyStore()) }
    single { LockController(get(), get(APP_SCOPE)) }
    // 쓰기 알림
    // 앱을 열 때와 알림 수신기가 다시 예약
    // 쉬어 간 날을 셀 일기 DB는 이전을 마친 뒤에만 엶
    single { ReminderRepository(get(), get(), lastWritten = { readyLastWritten() }) }
    single { NotificationAllowance(get()) }
    single { ChosenFontDownload(get(), get(), get(APP_SCOPE)) }
    single { AppLaunch() }
    // 앱을 열 때 만들어 화면 모델 안전망이 받은 예외를 처음부터 보고함
    single(createdAtStart = true) { Telemetry(get(), strict = isDebug).also { telemetry -> SafetyNet.report = telemetry::caught } }
    single {
        // 옛 앱이 없는 iOS에는 잠금·설정 잇기 없음
        val legacyLock = getOrNull<LegacyLockBootstrap>()
        val legacySettings = getOrNull<LegacySettingsBootstrap>()
        val legacyPreview = getOrNull<LegacyListPreview>()
        Startup(
            get<AppFiles>()::ensureDirectories,
            get(),
            get(),
            get(APP_SCOPE),
            bootstrapLegacyLock = { legacyLock?.run() },
            bootstrapLegacySettings = { legacySettings?.run() },
            bootstrapLegacyPreview = { legacyPreview?.run() },
            afterReady = listOf({ get<ReminderRepository>().reschedule() }),
            platformWork = { getOrNull<StartupWork>()?.run() },
            knowFont = { getOrNull<FontInstaller>()?.installedPath(it.font.id) },
            warmFont = { getOrNull<FontWarmup>()?.warm(it.font) },
            afterOpen =
                listOf(
                    // 탭을 처음 열 때 팁 자리가 늦게 생기지 않게 맨 먼저 읽음
                    { get<ContextTips>().load() },
                    // 고른 글꼴이 받는 글꼴인데 없으면 받기 시작(이전 직후 포함)
                    // 따로 돌아 다른 일을 막지 않음
                    { get<ChosenFontDownload>().start() },
                    // 글꼴 설정 화면이 받아 둔 글꼴을 처음부터 맞게 그리게 파일 확인을 미리 해 둠
                    { getOrNull<FontInstaller>()?.let { installer -> DiaryFont.entries.forEach { installer.installedPath(it.id) } } },
                    { get<AdRepository>().warmUp() },
                    // 의견 카드·리뷰 창 기준일
                    { get<PromptRepository>().start() }
                )
        )
    }
    // 시작 흐름과 새 기능 안내가 같은 파일을 씀. 한 파일에 DataStore는 하나
    single { WelcomeStore(get<DataStoreFactory>().welcome()) }
    single<WelcomeRepository> { DefaultWelcomeRepository(get(), get(APP_SCOPE)) { get<LegacyMigration>().report()?.entriesMigrated } }
    single { featureIntros() }
    single<ContextTips> { get<WelcomeRepository>() }
    single { AdStore(get<DataStoreFactory>().ads()) }
    single { AdRepository(get(), get(), get(), get()) }
    // 의견 카드·리뷰 창과 새 버전 안내가 같은 파일을 씀. 한 파일에 DataStore는 하나
    single { PromptStore(get<DataStoreFactory>().prompt()) }
    // 일기 DB는 편 수를 셀 때 처음 엶
    single {
        PromptRepository(
            get(),
            writtenSince = { get<DiaryDatabase>().entryDao().countWrittenSince(it.toEpochMilliseconds()) },
            review = get()
        )
    }
    single { AppUpdateRepository(get(), get(), get(), get<BackupAppInfo>().versionName, get(APP_SCOPE)) }
    single { HomeTopState(get(), get(), get(), get(APP_SCOPE), get<RestoreRepository>().photoProgress.map { it != null }) }
    single { HomeMonths(get(), get(APP_SCOPE)) }
    single { AdRemoval(get(APP_SCOPE), get<LockController>().appLocked, get<AdRepository>()::watchReward) }
}

/** 연속 기록(스펙 016): 칩·기록 시트, 기념일, 공유 보상 영상 */
private val streakModule =
    module {
        // 띄운 기념일과 알림 권한 물음. 연속 숫자는 일기 DB에서 처음 셀 때 엶
        single { StreakStore(get<DataStoreFactory>().streak()) }
        single { Today() }
        single<StreakRepository> { DefaultStreakRepository(lazy { get<DiaryDatabase>() }, get(), today = get()) }
        single { ShareRewardAds(get(), get()) } bind ShareRewards::class
        // 연속 알림. 저장 뒤·앱을 열 때 Reminders가 쓰기 알림과 함께 다시 맞춤
        single<StreakReminderPreferences> { DefaultStreakReminderPreferences(get()) }
        single {
            StreakReminderRepository(
                preferences = get(),
                streaks = get(),
                scheduler = get(),
                permission = get(),
                text = { streakReminderText(it) },
                dataReady = { !get<LegacyMigration>().needsMigration() }
            )
        }
        single { Reminders(get(), get()) }
    }

// 이전 전에는 일기 DB를 열지 않아 모름(null)
private suspend fun Scope.readyLastWritten() = if (get<LegacyMigration>().needsMigration()) null else get<StreakRepository>().lastWritten()

/** 일기 DB와 일기·사진·임시 저장·휴지통 저장소. DB는 이전 관문을 지난 뒤 처음 쓸 때 열림 */
private val diaryDataModule =
    module {
        // 처음 쓸 때 열기
        // 시작 단계에서는 열지 않음
        single { get<DatabaseFactory>().create() }
        // 썸네일
        // 사진 칸과 기록 이전이 같이 씀
        single {
            val files = get<AppFiles>()
            ThumbnailRepository(
                FileSystem.SYSTEM,
                files.mediaDirectory.toPath(),
                files.thumbnailDirectory.toPath(),
                ThumbnailEncoder(ImageDecoder::writeThumbnail)
            )
        }
        // 일기 저장소
        // 일기 DB는 이전 관문을 지난 뒤 화면이 처음 쓸 때 열림
        single {
            val files = get<AppFiles>()
            PhotoStore(FileSystem.SYSTEM, files.mediaDirectory.toPath(), ThumbnailEncoder(ImageDecoder::writeThumbnail), ImageDecoder::size)
        }
        // 개발 빌드가 요금제를 바꿔 끼울 수 있게 부를 때마다 찾음
        single<DraftRepository> {
            val koin = getKoin()
            DefaultDraftRepository(get(), get(), photoLimit = { koin.get<PlanRepository>().awaitConfirmed().photoLimit })
        }
        single<StatsRepository> { DefaultStatsRepository(get()) }
        single<TrashRepository> { DefaultTrashRepository(get(), get<AppFiles>().mediaDirectory.toPath()) }
        single<MediaRepository> {
            val files = get<AppFiles>()
            DefaultMediaRepository(
                get(),
                FileSystem.SYSTEM,
                files.mediaDirectory.toPath(),
                files.thumbnailDirectory.toPath(),
                // 되돌릴 수 있는 동안에는 바꾸기 전 일기가 가리키던 사진을 지우지 않음
                keepEverything = { get<BackupStore>().current().rollbackUntil != null }
            )
        }
        single { DiaryCleanup(get(), get(), keepPhotos = { get<LegacyMigration>().keepsPhotoCopies() }) }
        single<EntryRepository> { DefaultEntryRepository(get(), get<AppFiles>().mediaDirectory.toPath()) }
        single { WriteMediaPath { name -> (get<AppFiles>().mediaDirectory.toPath() / name).toString() } }
        // 이전이 끝난 기기의 후속 작업
        // 일기 DB는 이전이 끝난 뒤에만 꺼냄
        single { MigrationFollowUp(get(), get(APP_SCOPE)) { get<DiaryDatabase>() } }
    }

/** 백업·복원. 드라이브와 일기 DB는 처음 쓸 때 열림 */
private val backupModule =
    module {
        // 백업에 담는 설정과 복원할 때 적용할 설정(contracts/merge-rules.md "설정")
        single {
            BackupSettingsBridge(
                settings = get(),
                lockEnabled = { get<LockRepository>().settings.first().enabled },
                reschedule = { get<ReminderRepository>().reschedule() }
            )
        }
        // 백업
        // 드라이브와 일기 DB는 처음 쓸 때 열기
        single { BackupStore(get<DataStoreFactory>().backup()) }
        // 드라이브를 쓰는 곳은 모두 연결 계정 토큰만 받음
        single { ConnectedAccountAuthorizer(get<DriveAuthorizer>(), get()) }
        single<DriveApi> { createDriveApi(get<ConnectedAccountAuthorizer>(), FileSystem.SYSTEM) }
        single { LongWork() }
        single { BackupGate(get()) }
        single {
            val files = get<AppFiles>()
            BackupRunner(
                db = get(),
                drive = get(),
                authorizer = get<ConnectedAccountAuthorizer>(),
                store = get(),
                network = get(),
                deviceName = get(),
                fileSystem = FileSystem.SYSTEM,
                mediaDir = files.mediaDirectory.toPath(),
                workDir = files.backupDirectory.toPath(),
                app = get(),
                readme = { backupReadme() },
                settings = { get<BackupSettingsBridge>().current() },
                alerts = get(),
                gate = get(),
                dataReady = { !get<LegacyMigration>().needsMigration() }
            )
        }
        single { BackupAlerts(AutoBackupNotifier(get(), get()), { backupFolderText() }) { backupAlertText(it) } }
        single<BackupRepository> { get<BackupController>() }
        single {
            BackupController(
                store = get(),
                db = lazy { get<DiaryDatabase>() },
                runner = lazy { get<BackupRunner>() },
                authorizer = get<ConnectedAccountAuthorizer>(),
                scheduler = get(),
                notifier = get(),
                scope = get(APP_SCOPE),
                migrated = { get<LegacyMigration>().report() != null },
                legacyAccount = { get<SettingsRepository>().settings.first().legacyBackup?.account },
                findBackup = { findBackupToOffer(get(), get<LegacyMigration>().report() != null) },
                alerts = get(),
                gate = get()
            )
        }
        single<RestoreRepository> {
            val files = get<AppFiles>()
            val work = files.backupDirectory.toPath()
            val media = files.mediaDirectory.toPath()
            val system = FileSystem.SYSTEM
            // DB만 늦게 열기
            // 나머지는 여기서 꺼내 빠진 부품이 앱을 켤 때 바로 드러나게 함
            val drive = get<DriveApi>()
            val copier = get<LegacyPhotoCopier>()
            val freeSpace = get<FreeSpace>()
            val settings = get<SettingsRepository>()
            val store = get<BackupStore>()
            val deviceName = get<DeviceName>()
            val appInfo = get<BackupAppInfo>()
            val database = lazy { get<DiaryDatabase>() }
            val applier = lazy { MergeApplier(database.value, { system.exists(media / it) }) }
            val legacy = lazy { LegacyBackupImporter(database.value, drive, copier, system, work) }
            val bridge = get<BackupSettingsBridge>()
            val applyBackup: suspend (ManifestSettings) -> Unit = bridge::apply
            RestoreController(
                catalog =
                    lazy {
                        RestoreCatalog(get(), system, work) {
                            legacy.value.find(settings.settings.first().legacyBackup?.fileId)
                        }
                    },
                planner = lazy { RestorePlanner(drive, applier.value, freeSpace, system, work, store::deviceId) },
                applier = applier,
                fetcher = lazy { PhotoFetcher(database.value, drive, system, media, work, freeSpace) },
                legacy = legacy,
                exporter =
                    lazy {
                        BundleExporter(
                            db = database.value,
                            store = store,
                            deviceName = deviceName,
                            fileSystem = system,
                            mediaDir = media,
                            workDir = work,
                            app = appInfo,
                            readme = { backupReadme() },
                            settings = { bridge.current() }
                        )
                    },
                rollbackManager =
                    lazy {
                        RollbackManager(
                            db = database.value,
                            applier = applier.value,
                            store = store,
                            freeSpace = freeSpace,
                            fileSystem = system,
                            rootDir = work,
                            currentSettings = { bridge.current() },
                            applySettings = applyBackup
                        )
                    },
                scheduler = get(),
                freeSpace = freeSpace,
                errors = get<Telemetry>(),
                db = database,
                store = store,
                network = get(),
                fileSystem = system,
                workDir = work,
                applySettings = applyBackup,
                scope = get(APP_SCOPE),
                gate = get(),
                lockOnHere = { get<LockRepository>().settings.first().enabled },
                failures = BackupFailureLog(store, alerts = get())
            )
        }
    }

private fun Scope.featureIntros(): FeatureIntros {
    val welcome = get<WelcomeRepository>()
    return FeatureIntros(get(), { welcome.walkedThrough }, get<SettingsRepository>().settings)
}
