package org.sjhstudio.diary.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.io.File
import kotlin.time.Instant
import kotlinx.datetime.LocalDate
import okio.Path.Companion.toPath
import org.koin.core.context.GlobalContext
import org.sjhstudio.diary.app.navigation.SettingsKey
import org.sjhstudio.diary.app.scaffold.AppScaffold
import org.sjhstudio.diary.core.data.photo.ThumbnailRepository
import org.sjhstudio.diary.core.designsystem.component.DiaryEntryRow
import org.sjhstudio.diary.core.designsystem.component.ProvideScreenGutter
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.BackupConnection
import org.sjhstudio.diary.core.model.BackupEntry
import org.sjhstudio.diary.core.model.BackupEntryState
import org.sjhstudio.diary.core.model.BackupFailure
import org.sjhstudio.diary.core.model.BackupNudge
import org.sjhstudio.diary.core.model.BackupProgress
import org.sjhstudio.diary.core.model.BackupStatus
import org.sjhstudio.diary.core.model.BackupStep
import org.sjhstudio.diary.core.model.DamageReason
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.MigrationOutcome
import org.sjhstudio.diary.core.model.MigrationReport
import org.sjhstudio.diary.core.model.PLATFORM_LEGACY
import org.sjhstudio.diary.core.model.RestoreFailure
import org.sjhstudio.diary.core.model.RestorePreparation
import org.sjhstudio.diary.core.model.RestorePreview
import org.sjhstudio.diary.core.model.RestoreResult
import org.sjhstudio.diary.core.model.RestoreState
import org.sjhstudio.diary.core.model.RollbackInfo
import org.sjhstudio.diary.core.ui.DiaryPhotoCell
import org.sjhstudio.diary.core.ui.ProvideDiaryImageLoader
import org.sjhstudio.diary.feature.backup.BackupFoundSheet
import org.sjhstudio.diary.feature.backup.BackupNudgeContent
import org.sjhstudio.diary.feature.backup.BackupOptionsScreen
import org.sjhstudio.diary.feature.backup.BackupSettingsScreen
import org.sjhstudio.diary.feature.backup.BackupStatusLine
import org.sjhstudio.diary.feature.backup.RestoreListScreen
import org.sjhstudio.diary.feature.backup.RestoreListUi
import org.sjhstudio.diary.feature.backup.RestorePreviewScreen
import org.sjhstudio.diary.feature.backup.RestoreProgressScreen
import org.sjhstudio.diary.feature.lock.ForgotPinSheet
import org.sjhstudio.diary.feature.lock.LockScreen
import org.sjhstudio.diary.feature.lock.LockSettingsRoute
import org.sjhstudio.diary.feature.lock.LockUiState
import org.sjhstudio.diary.feature.migration.SupportAttachSheet
import org.sjhstudio.diary.feature.settings.MigrationReportScreen
import org.sjhstudio.diary.feature.settings.MigrationReportUiState
import org.sjhstudio.diary.feature.welcome.FeatureIntroSheet
import org.sjhstudio.diary.feature.welcome.FullLetterScreen
import org.sjhstudio.diary.feature.welcome.LetterScreen
import org.sjhstudio.diary.feature.welcome.OnboardingScreen

/**
 * 개발 빌드에만 있는 화면 모음
 * 앱 틀에서 아직 들어갈 길이 없는 화면을 견본 상태로 띄워 Figma와 견줌
 * 일기 DB나 설정은 건드리지 않음
 *
 *   adb shell am start -n org.sjhstudio.diary/.debug.ScreenCatalogActivity --es screen migration_report
 *   화면 이름: migration_report(M5), support_sheet(M5 · 복구 문의), photo_cell(일기 줄 사진 칸, 옮긴 사진으로),
 *   lock_forgot(L3 · 비밀번호를 잊어버렸을 때), lock_settings(L4 잠금 설정), settings(앱 틀의 설정 탭: S6과 G2·G3·L4·M5),
 *   backup_connected(B1 연결됨), backup_rollback(B9 되돌리기), backup_no_space(B10), backup_options(B13), backup_lines(B11 홈 백업 줄)
 * lock_settings와 settings는 실제 설정을 바꿈
 * 에뮬레이터에서 잠금을 켜거나 설정을 바꿔 볼 때 씀
 */
class ScreenCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val screen = intent.getStringExtra(EXTRA_SCREEN)
        setContent {
            DiaryTheme(darkTheme = isSystemInDarkTheme()) {
                when (screen) {
                    MIGRATION_REPORT, SUPPORT_SHEET -> {
                        MigrationReportScreen(
                            state = MigrationReportUiState(SAMPLE_REPORT, LocalDate(2026, 11, 1)),
                            onBack = ::finish,
                            onExportOriginal = {},
                            onContact = {}
                        )
                        if (screen == SUPPORT_SHEET) SupportAttachSheet(onDismiss = ::finish, onContactWithout = {}, onContactWith = {})
                    }

                    PHOTO_CELL -> PhotoCellSample()

                    LOCK_FORGOT -> {
                        LockScreen(LockUiState(), showBiometric = false, onDigit = {}, onDelete = {}, onBiometric = {}, onForgot = {})
                        ForgotPinSheet(deviceSecure = true, onDismiss = ::finish, onConfirm = {})
                    }

                    LOCK_SETTINGS -> LockSettingsRoute(onBack = ::finish)

                    SETTINGS -> ProvideScreenGutter { AppScaffold(startTab = SettingsKey) }

                    RESTORE_LOADING -> RestoreListScreen(RestoreListUi.Loading, {}, {}, { finish() })

                    RESTORE_LIST ->
                        RestoreListScreen(
                            RestoreListUi.Loaded(
                                listOf(
                                    SAMPLE_BACKUP,
                                    SAMPLE_BACKUP.copy(snapshotName = "b", state = BackupEntryState.Damaged(DamageReason.SNAPSHOT_MISSING)),
                                    SAMPLE_BACKUP.copy(snapshotName = "c", state = BackupEntryState.NeedsNewerApp),
                                    SAMPLE_BACKUP.copy(snapshotName = "d", deviceId = "ipad", deviceName = "iPad", platform = "ios")
                                )
                            ),
                            onPick = {},
                            onRetry = {},
                            onBack = ::finish
                        )

                    RESTORE_CHECK ->
                        RestorePreviewScreen(RestorePreparation.Ready(SAMPLE_BACKUP, SAMPLE_PREVIEW), onMerge = {
                        }, onRetry = {}, onBack = ::finish)

                    RESTORE_NO_SPACE ->
                        RestorePreviewScreen(
                            RestorePreparation.Ready(SAMPLE_BACKUP, SAMPLE_PREVIEW.copy(deviceBytesFree = 200_000_000)),
                            onMerge = {},
                            onRetry = {},
                            onBack = ::finish
                        )

                    LETTER -> LetterScreen(1_204, onStart = ::finish)

                    FEATURE_INTRO -> {
                        val id = intent.getStringExtra(EXTRA_INTRO)
                        Column(Modifier.fillMaxSize().background(DiaryTheme.colors.canvas)) {}
                        FeatureIntroSheet(
                            FeatureIntro.entries.firstOrNull {
                                it.id == id
                            } ?: FeatureIntro.entries.last(),
                            ::finish,
                            ::finish
                        )
                    }

                    FULL_LETTER -> FullLetterScreen(1204, onBack = ::finish)

                    ONBOARDING_UPDATED -> OnboardingScreen(updated = true, onFinish = ::finish)

                    ONBOARDING_NEW -> OnboardingScreen(updated = false, onFinish = ::finish)

                    RESTORE_LEGACY ->
                        RestorePreviewScreen(
                            RestorePreparation.Ready(
                                SAMPLE_BACKUP.copy(platform = PLATFORM_LEGACY),
                                SAMPLE_PREVIEW.copy(entriesAdded = 85, entriesUnchanged = 1_120, entriesKeptBoth = 3)
                            ),
                            onMerge = {},
                            onRetry = {},
                            onBack = ::finish
                        )

                    RESTORE_LEGACY_RESULT ->
                        Progress(RestoreState.Done(RestoreResult(85, 0, 3, 0, 40, 0, fromLegacy = true)))

                    RESTORE_RUNNING -> Progress(RestoreState.FetchingPhotos(1_324, 120, 340))

                    RESTORE_RESULT -> Progress(
                        RestoreState.Done(RestoreResult(120, 8, 2, 328, 0, 0, photosOnOriginal = 12, lockWasOn = true))
                    )

                    RESTORE_FAILED -> Progress(RestoreState.Failed(RestoreFailure.MISMATCH))

                    RESTORE_FOUND -> BackupFoundSheet(SAMPLE_BACKUP, onLater = ::finish, onRestore = {})

                    BACKUP_CONNECTED -> BackupSample(SAMPLE_STATUS)

                    BACKUP_ROLLBACK -> BackupSample(
                        SAMPLE_STATUS,
                        RollbackInfo(Instant.fromEpochMilliseconds(SAMPLE_NOW + WEEK), 1_204, 1_324)
                    )

                    BACKUP_NO_SPACE ->
                        BackupSample(
                            SAMPLE_STATUS.copy(lastFailure = BackupFailure.NO_SPACE, bytesShort = 1_200_000_000, photosNotBackedUp = 340)
                        )

                    BACKUP_OPTIONS -> BackupOptionsScreen(SAMPLE_STATUS, onChangeAccount = {
                    }, onPhotosOnCellular = {}, onDisconnect = {}, onBack = ::finish)

                    BACKUP_LINES -> BackupLines()

                    BACKUP_NUDGE -> BackupNudgeContent(BackupNudge(10_004, 5_003), {
                    }, {}, Modifier.statusBarsPadding().padding(horizontal = DiarySpacing.x5))

                    else -> finish()
                }
            }
        }
    }

    @Composable
    private fun BackupSample(status: BackupStatus, rollback: RollbackInfo? = null) = BackupSettingsScreen(
        status = status,
        connecting = false,
        onConnect = {},
        onBackUp = {},
        onCellular = {},
        onAuto = {},
        onOptions = {},
        onRestore = {},
        onBack = ::finish,
        rollback = rollback
    )

    /** 홈 맨 위 백업 줄의 상태들(B11) */
    @Composable
    private fun BackupLines() = Column(Modifier.fillMaxSize().background(DiaryTheme.colors.canvas).statusBarsPadding()) {
        BackupStatusLine(SAMPLE_STATUS, onOpen = {})
        BackupStatusLine(SAMPLE_STATUS.copy(running = BackupProgress(BackupStep.UploadingPhotos, 120, 340)), onOpen = {})
        BackupStatusLine(
            SAMPLE_STATUS.copy(
                failingSince = Instant.fromEpochMilliseconds(SAMPLE_NOW - 8 * DAY),
                lastFailure = BackupFailure.OFFLINE,
                lastSuccessAt = Instant.fromEpochMilliseconds(SAMPLE_NOW - 8 * DAY)
            ),
            onOpen = {}
        )
        BackupStatusLine(SAMPLE_STATUS.copy(connection = BackupConnection.NeedsReconnect("diary@gmail.com")), onOpen = {})
        BackupStatusLine(BackupStatus(), onOpen = {})
    }

    @Composable
    private fun Progress(state: RestoreState) =
        RestoreProgressScreen(state, onSeeEntries = {}, onStart = {}, onLock = {}, onRetry = {}, onPickOther = {})

    companion object {
        const val EXTRA_SCREEN = "screen"
        const val EXTRA_INTRO = "intro"
        const val FEATURE_INTRO = "feature_intro"
        const val RESTORE_LIST = "restore_list"
        const val RESTORE_LOADING = "restore_loading"
        const val RESTORE_CHECK = "restore_check"
        const val RESTORE_NO_SPACE = "restore_no_space"
        const val LETTER = "letter"
        const val FULL_LETTER = "full_letter"
        const val ONBOARDING_UPDATED = "onboarding_updated"
        const val ONBOARDING_NEW = "onboarding_new"
        const val RESTORE_LEGACY = "restore_legacy"
        const val RESTORE_LEGACY_RESULT = "restore_legacy_result"
        const val RESTORE_RUNNING = "restore_running"
        const val RESTORE_RESULT = "restore_result"
        const val RESTORE_FAILED = "restore_failed"
        const val RESTORE_FOUND = "restore_found"
        const val BACKUP_CONNECTED = "backup_connected"
        const val BACKUP_ROLLBACK = "backup_rollback"
        const val BACKUP_NO_SPACE = "backup_no_space"
        const val BACKUP_OPTIONS = "backup_options"
        const val BACKUP_LINES = "backup_lines"
        const val BACKUP_NUDGE = "backup_nudge"
        private const val DAY = 24 * 60 * 60 * 1000L
        private const val WEEK = 7 * DAY
        private val SAMPLE_NOW = System.currentTimeMillis()
        val SAMPLE_STATUS =
            BackupStatus(
                connection = BackupConnection.Connected("diary@gmail.com"),
                lastSuccessAt = Instant.fromEpochMilliseconds(SAMPLE_NOW - 60 * 60 * 1000L),
                autoEnabled = true
            )

        // Figma B3·B4와 같은 숫자
        val SAMPLE_BACKUP =
            BackupEntry(
                "a",
                "phone",
                "Galaxy S24",
                "android",
                Instant.parse("2026-10-31T12:30:00Z"),
                1_204,
                860,
                0,
                "2.0.0",
                BackupEntryState.Ready
            )
        val SAMPLE_PREVIEW = RestorePreview(120, 8, 2, 1_074, 340, 1_200_000_000, 0, true, 8_000_000_000)
        const val MIGRATION_REPORT = "migration_report"
        const val SUPPORT_SHEET = "support_sheet"
        const val PHOTO_CELL = "photo_cell"
        const val LOCK_FORGOT = "lock_forgot"
        const val LOCK_SETTINGS = "lock_settings"
        const val SETTINGS = "settings"

        // Figma M5 · 일부만과 같은 숫자
        val SAMPLE_REPORT =
            MigrationReport(
                entriesTotal = 1_296,
                entriesMigrated = 1_284,
                entriesUnreadable = 12,
                photosFound = 1_998,
                photosMissing = 33,
                dateDiffers = 2,
                dateUnparsed = 0,
                thumbnailsFailed = 0,
                settingsMigrated = emptyList(),
                finishedAt = Instant.parse("2026-11-01T03:00:00Z"),
                outcome = MigrationOutcome.PARTIAL
            )
    }
}

/**
 * 옮긴 사진(`files/media`)으로 일기 줄 사진 칸을 그림
 * 사진 칸은 썸네일만 읽고, 없으면 처음 보일 때 만듦
 * 앱 틀처럼 이미지 로더를 썸네일 저장소에 이음
 */
@Composable
private fun PhotoCellSample() {
    val context = LocalContext.current
    val thumbnails = remember { GlobalContext.get().get<ThumbnailRepository>() }
    ProvideDiaryImageLoader { thumbnails.thumbnail(it.toPath())?.toString() }
    val photos = remember { File(context.filesDir, "media").listFiles().orEmpty().map { it.absolutePath }.sorted() }
    val colors = DiaryTheme.colors
    Column(Modifier.fillMaxSize().background(colors.canvas).systemBarsPadding()) {
        listOf(photos.take(1), photos, photos + null).forEachIndexed { index, cell ->
            DiaryEntryRow(
                weekday = null,
                day = (index + 1).toString(),
                preview = cell.size.toString(),
                dividerAbove = index > 0,
                photo = { DiaryPhotoCell(cell) },
                meta = {}
            )
        }
    }
}
