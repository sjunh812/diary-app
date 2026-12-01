package org.sjhstudio.diary.feature.backup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.source
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.designsystem.component.DiaryBadgeTone
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiaryButton
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonPair
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonSize
import org.sjhstudio.diary.core.designsystem.component.DiaryDialog
import org.sjhstudio.diary.core.designsystem.component.DiaryEmptyLine
import org.sjhstudio.diary.core.designsystem.component.DiaryNote
import org.sjhstudio.diary.core.designsystem.component.DiaryNoteBox
import org.sjhstudio.diary.core.designsystem.component.DiaryNotice
import org.sjhstudio.diary.core.designsystem.component.DiaryResultHeader
import org.sjhstudio.diary.core.designsystem.component.DiarySettingsHeader
import org.sjhstudio.diary.core.designsystem.component.DiarySettingsRow
import org.sjhstudio.diary.core.designsystem.component.DiarySettingsSwitchRow
import org.sjhstudio.diary.core.designsystem.component.DiaryStatusBox
import org.sjhstudio.diary.core.designsystem.component.DiaryToastHost
import org.sjhstudio.diary.core.designsystem.component.DiaryToastState
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBar
import org.sjhstudio.diary.core.designsystem.component.PhraseText
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.model.AccountChange
import org.sjhstudio.diary.core.model.BackupConnection
import org.sjhstudio.diary.core.model.BackupEntry
import org.sjhstudio.diary.core.model.BackupFailure
import org.sjhstudio.diary.core.model.BackupStatus
import org.sjhstudio.diary.core.model.ExpectedLeave
import org.sjhstudio.diary.core.model.PLATFORM_LEGACY
import org.sjhstudio.diary.core.model.RollbackInfo
import org.sjhstudio.diary.core.ui.KeepScreenOn
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.core.ui.loadFailedRetryLabel
import org.sjhstudio.diary.core.ui.rememberDiaryDateFormat
import org.sjhstudio.diary.core.ui.rememberNotificationAccess
import org.sjhstudio.diary.core.ui.rememberOpenWebLink
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.core.ui.workContinuesInBackground
import org.sjhstudio.diary.feature.backup.resources.Res
import org.sjhstudio.diary.feature.backup.resources.backup_account
import org.sjhstudio.diary.feature.backup.resources.backup_account_busy
import org.sjhstudio.diary.feature.backup.resources.backup_all_done
import org.sjhstudio.diary.feature.backup.resources.backup_auto
import org.sjhstudio.diary.feature.backup.resources.backup_auto_body
import org.sjhstudio.diary.feature.backup.resources.backup_connect
import org.sjhstudio.diary.feature.backup.resources.backup_connect_failed_auth
import org.sjhstudio.diary.feature.backup.resources.backup_connect_failed_close
import org.sjhstudio.diary.feature.backup.resources.backup_connect_failed_no_drive
import org.sjhstudio.diary.feature.backup.resources.backup_connect_failed_offline
import org.sjhstudio.diary.feature.backup.resources.backup_connect_failed_other
import org.sjhstudio.diary.feature.backup.resources.backup_connect_failed_title
import org.sjhstudio.diary.feature.backup.resources.backup_disconnect
import org.sjhstudio.diary.feature.backup.resources.backup_disconnect_body
import org.sjhstudio.diary.feature.backup.resources.backup_disconnect_message
import org.sjhstudio.diary.feature.backup.resources.backup_disconnect_title
import org.sjhstudio.diary.feature.backup.resources.backup_failed_drive
import org.sjhstudio.diary.feature.backup.resources.backup_failed_local
import org.sjhstudio.diary.feature.backup.resources.backup_failed_offline
import org.sjhstudio.diary.feature.backup.resources.backup_finding_body
import org.sjhstudio.diary.feature.backup.resources.backup_finding_title
import org.sjhstudio.diary.feature.backup.resources.backup_first_body
import org.sjhstudio.diary.feature.backup.resources.backup_first_title
import org.sjhstudio.diary.feature.backup.resources.backup_group_account
import org.sjhstudio.diary.feature.backup.resources.backup_group_backup
import org.sjhstudio.diary.feature.backup.resources.backup_group_connection
import org.sjhstudio.diary.feature.backup.resources.backup_group_restore
import org.sjhstudio.diary.feature.backup.resources.backup_group_upload
import org.sjhstudio.diary.feature.backup.resources.backup_interrupted_body
import org.sjhstudio.diary.feature.backup.resources.backup_intro_body
import org.sjhstudio.diary.feature.backup.resources.backup_intro_folder_body
import org.sjhstudio.diary.feature.backup.resources.backup_intro_folder_title
import org.sjhstudio.diary.feature.backup.resources.backup_intro_free_body
import org.sjhstudio.diary.feature.backup.resources.backup_intro_free_title
import org.sjhstudio.diary.feature.backup.resources.backup_intro_photos_body
import org.sjhstudio.diary.feature.backup.resources.backup_intro_photos_title
import org.sjhstudio.diary.feature.backup.resources.backup_intro_title
import org.sjhstudio.diary.feature.backup.resources.backup_last
import org.sjhstudio.diary.feature.backup.resources.backup_no_space_title
import org.sjhstudio.diary.feature.backup.resources.backup_now
import org.sjhstudio.diary.feature.backup.resources.backup_options
import org.sjhstudio.diary.feature.backup.resources.backup_photos_next
import org.sjhstudio.diary.feature.backup.resources.backup_photos_unusable
import org.sjhstudio.diary.feature.backup.resources.backup_photos_waiting
import org.sjhstudio.diary.feature.backup.resources.backup_reconnect
import org.sjhstudio.diary.feature.backup.resources.backup_reconnect_body
import org.sjhstudio.diary.feature.backup.resources.backup_reconnect_title
import org.sjhstudio.diary.feature.backup.resources.backup_restored_body
import org.sjhstudio.diary.feature.backup.resources.backup_restored_title
import org.sjhstudio.diary.feature.backup.resources.backup_running
import org.sjhstudio.diary.feature.backup.resources.backup_running_body
import org.sjhstudio.diary.feature.backup.resources.backup_running_body_open
import org.sjhstudio.diary.feature.backup.resources.backup_running_body_quiet
import org.sjhstudio.diary.feature.backup.resources.backup_running_photos
import org.sjhstudio.diary.feature.backup.resources.backup_space_manage
import org.sjhstudio.diary.feature.backup.resources.backup_space_note
import org.sjhstudio.diary.feature.backup.resources.backup_space_photos
import org.sjhstudio.diary.feature.backup.resources.backup_space_retry
import org.sjhstudio.diary.feature.backup.resources.backup_space_text
import org.sjhstudio.diary.feature.backup.resources.backup_space_trash
import org.sjhstudio.diary.feature.backup.resources.backup_status_failed
import org.sjhstudio.diary.feature.backup.resources.backup_stopped_title
import org.sjhstudio.diary.feature.backup.resources.backup_title
import org.sjhstudio.diary.feature.backup.resources.backup_upload_cellular
import org.sjhstudio.diary.feature.backup.resources.backup_wifi_only
import org.sjhstudio.diary.feature.backup.resources.backup_wifi_only_body
import org.sjhstudio.diary.feature.backup.resources.file_reading
import org.sjhstudio.diary.feature.backup.resources.file_restore
import org.sjhstudio.diary.feature.backup.resources.file_restore_body
import org.sjhstudio.diary.feature.backup.resources.file_row_body
import org.sjhstudio.diary.feature.backup.resources.file_top
import org.sjhstudio.diary.feature.backup.resources.restore_device_group
import org.sjhstudio.diary.feature.backup.resources.restore_found_action
import org.sjhstudio.diary.feature.backup.resources.restore_found_body
import org.sjhstudio.diary.feature.backup.resources.restore_found_later
import org.sjhstudio.diary.feature.backup.resources.restore_found_title
import org.sjhstudio.diary.feature.backup.resources.restore_legacy_row
import org.sjhstudio.diary.feature.backup.resources.restore_row
import org.sjhstudio.diary.feature.backup.resources.restore_row_body
import org.sjhstudio.diary.feature.backup.resources.rollback_action
import org.sjhstudio.diary.feature.backup.resources.rollback_ask_after
import org.sjhstudio.diary.feature.backup.resources.rollback_ask_body
import org.sjhstudio.diary.feature.backup.resources.rollback_ask_title
import org.sjhstudio.diary.feature.backup.resources.rollback_title
import org.sjhstudio.diary.feature.backup.resources.rollback_tomorrow
import org.sjhstudio.diary.feature.backup.resources.rollback_until

/** 설정 > 백업(Figma "백업 (B1)") */
@Composable
fun BackupSettingsRoute(
    onBack: () -> Unit,
    onOptions: () -> Unit,
    onRestore: () -> Unit,
    onRestoreEntry: (String) -> Unit,
    onFileBackup: () -> Unit,
    onFilePreview: () -> Unit,
    modifier: Modifier = Modifier,
    statusBar: @Composable (pickFile: () -> Unit) -> Unit = {}
) {
    val viewModel = koinViewModel<BackupViewModel>()
    val files = koinViewModel<FileBackupViewModel>()
    val fileState by files.state.collectAsStateWithLifecycle()
    val picker =
        rememberFilePickerLauncher(type = FileKitType.File(), onError = {
            ExpectedLeave.clear()
            files.pickFailed()
        }) { file: PlatformFile? ->
            ExpectedLeave.clear()
            file?.let { picked -> files.read({ OkioSource(picked.source()) }, { picked.sizeOrNull() }) }
        }
    val preview by rememberUpdatedState(onFilePreview)
    LaunchedEffect(files) { files.ready.collect { preview() } }
    val openPicker = {
        ExpectedLeave.mark()
        picker.launch()
    }
    val loaded by viewModel.loadedStatus.collectAsStateWithLifecycle()
    val statusFailed by viewModel.statusFailed.collectAsStateWithLifecycle()
    val status = loaded ?: BackupStatus()
    val connecting by viewModel.connecting.collectAsStateWithLifecycle()
    val photoProgress by viewModel.photoProgress.collectAsStateWithLifecycle()
    val found by viewModel.found.collectAsStateWithLifecycle()
    val rollback by viewModel.rollback.collectAsStateWithLifecycle()
    val connectFailure by viewModel.connectFailure.collectAsStateWithLifecycle()
    val access = rememberNotificationAccess()
    val running = status.running != null
    val toast = remember { DiaryToastState() }
    // 백업이 시작되면 끝날 때 알릴 수 있게 한 번 물음
    // 거절해도 백업은 그대로 실행
    LaunchedEffect(running) { if (running) access.askInContext() }
    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            BackupSettingsScreen(
                status,
                connecting,
                { viewModel.connect() },
                { viewModel.backUpNow() },
                { viewModel.backUpNow(cellularOnce = true) },
                viewModel::setAuto,
                onOptions,
                onRestore,
                onBack,
                Modifier.weight(1f),
                rollback,
                viewModel::rollBack,
                onFileBackup,
                onFileRestore = openPicker,
                fileState = fileState,
                statusRead = when {
                    statusFailed -> BackupStatusRead.Failed
                    loaded == null -> BackupStatusRead.Loading
                    else -> BackupStatusRead.Loaded
                },
                onRetryStatus = viewModel::retryStatus,
                onLink = rememberOpenWebLink(toast),
                receivingPhotos = photoProgress != null
            )
            statusBar(openPicker)
        }
        DiaryToastHost(
            toast,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = DiarySpacing.x4),
            reduceMotion = rememberReduceMotion()
        )
    }
    found?.let { entry ->
        BackupFoundSheet(entry, viewModel::skipFound) {
            viewModel.takeFound()
            onRestoreEntry(entry.snapshotName)
        }
    }
    connectFailure?.let { BackupConnectFailedSheet(it, viewModel::connectFailureShown) }
}

/**
 * 구글 드라이브 연결 실패 안내
 * 까닭에 맞는 할 일을 말함
 * 사용자가 취소한 때는 띄우지 않음
 */
@Composable
fun BackupConnectFailedSheet(failure: BackupFailure, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val body =
        when (failure) {
            BackupFailure.OFFLINE -> Res.string.backup_connect_failed_offline
            BackupFailure.AUTH -> Res.string.backup_connect_failed_auth
            BackupFailure.NO_DRIVE_ACCESS -> Res.string.backup_connect_failed_no_drive
            else -> Res.string.backup_connect_failed_other
        }
    DiaryBottomSheet(
        onDismiss,
        modifier,
        title = stringResource(Res.string.backup_connect_failed_title),
        description = stringResource(body)
    ) {
        DiaryButton(
            stringResource(Res.string.backup_connect_failed_close),
            onDismiss,
            Modifier.fillMaxWidth(),
            size = DiaryButtonSize.XLarge
        )
    }
}

/**
 * Figma "B2 · 드라이브에 백업이 있어요"
 * 연결한 뒤 드라이브에서 찾은 백업을 권함
 * 예전 앱 백업은 기기와 편수를 몰라 날짜와 사진이 없다는 것만 말함
 */
@Composable
fun BackupFoundSheet(entry: BackupEntry, onLater: () -> Unit, onRestore: () -> Unit) {
    DiaryBottomSheet(onDismiss = onLater, title = stringResource(Res.string.restore_found_title)) {
        Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)) {
            if (entry.platform == PLATFORM_LEGACY) {
                DiaryStatusBox(
                    DiaryIcons.ShieldCheck,
                    rememberDiaryDateFormat().fullDate(entry.createdAt.toLocalDateTime(TimeZone.currentSystemDefault()).date),
                    stringResource(Res.string.restore_legacy_row)
                )
            } else {
                DiaryStatusBox(
                    DiaryIcons.ShieldCheck,
                    stringResource(Res.string.restore_device_group, deviceName(entry), whenText(entry)),
                    countsText(entry)
                )
            }
            PhraseText(
                stringResource(Res.string.restore_found_body),
                style = DiaryTheme.typography.body.copy(color = DiaryTheme.colors.textSecondary)
            )
            DiaryButtonPair(
                stringResource(Res.string.restore_found_later),
                onLater,
                stringResource(Res.string.restore_found_action),
                onRestore,
                size = DiaryButtonSize.XLarge
            )
        }
    }
}

@Composable
fun BackupSettingsScreen(
    status: BackupStatus,
    connecting: Boolean,
    onConnect: () -> Unit,
    onBackUp: () -> Unit,
    onCellular: () -> Unit,
    onAuto: (Boolean) -> Unit,
    onOptions: () -> Unit,
    onRestore: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    rollback: RollbackInfo? = null,
    onRollBack: () -> Unit = {},
    onFile: () -> Unit = {},
    onFileRestore: () -> Unit = {},
    fileState: FileBackupUi = FileBackupUi.Idle,
    statusRead: BackupStatusRead = BackupStatusRead.Loaded,
    onRetryStatus: () -> Unit = {},
    onLink: (String) -> Unit = {},
    receivingPhotos: Boolean = false
) {
    val colors = DiaryTheme.colors
    Column(modifier.fillMaxSize().background(colors.canvas).statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        DiaryTopBar(stringResource(Res.string.backup_title), onBack = onBack)
        Column(Modifier.widthIn(max = DiaryWriteSize.settingsMax).fillMaxWidth().verticalScroll(rememberScrollState())) {
            // 파일로 바꾼 사람은 연결이 없어도 되돌릴 수 있어야 함
            rollback?.let {
                Box(Modifier.padding(start = LocalScreenGutter.current, end = LocalScreenGutter.current, top = DiarySpacing.x4)) {
                    Rollback(it, onRollBack)
                }
            }
            if (statusRead == BackupStatusRead.Failed) {
                // 연결을 모르니 드라이브 줄은 두지 않음
                // 파일로 백업하기와 불러오기는 드라이브 없이 되므로 그대로 둠
                DiaryEmptyLine(
                    stringResource(Res.string.backup_status_failed),
                    loadFailedRetryLabel(),
                    onRetryStatus,
                    Modifier.padding(horizontal = LocalScreenGutter.current)
                )
                FileRestoreNotice(fileState)
                DiarySettingsRow(
                    stringResource(Res.string.file_top),
                    onClick = onFile,
                    description = stringResource(Res.string.file_row_body)
                )
                FileRestoreRow(onFileRestore)
            } else if (statusRead == BackupStatusRead.Loading) {
                // 읽기 전에 기본값으로 그리면 켜 둔 백업이 잠깐 꺼짐으로 보임
                // 읽는 데 한 순간이라 아무것도 그리지 않음
            } else if (status.connection == BackupConnection.NotConnected) {
                NotConnected(connecting, receivingPhotos, onConnect)
                FileRestoreNotice(fileState)
                DiarySettingsRow(
                    stringResource(Res.string.file_top),
                    onClick = onFile,
                    description = stringResource(Res.string.file_row_body)
                )
                FileRestoreRow(onFileRestore)
            } else {
                // 공간 안내는 상태 자리만 대신함
                // 공간이 없어도 복원, 자동 백업, 백업 설정 길은 그대로 있어야 함
                if (status.lastFailure == BackupFailure.NO_SPACE && status.running == null) {
                    NoSpace(status, onBackUp, onFile, onLink)
                } else {
                    Column(
                        Modifier.padding(horizontal = LocalScreenGutter.current, vertical = DiarySpacing.x4),
                        verticalArrangement = Arrangement.spacedBy(DiarySpacing.x4)
                    ) {
                        Status(status, onCellular)
                        if (status.running == null && status.connection !is BackupConnection.NeedsReconnect) {
                            // 다른 기기의 백업을 고르기 전에 이 기기 것을 올리지 않게 찾는 동안 막음
                            DiaryButton(
                                stringResource(Res.string.backup_now),
                                onBackUp,
                                Modifier.fillMaxWidth(),
                                size = DiaryButtonSize.XLarge,
                                enabled = !status.findingBackup
                            )
                        }
                        if (status.connection is BackupConnection.NeedsReconnect) {
                            DiaryButton(
                                stringResource(Res.string.backup_reconnect),
                                onConnect,
                                Modifier.fillMaxWidth(),
                                size = DiaryButtonSize.XLarge
                            )
                        }
                    }
                }
                // 백업과 복원을 두 묶음으로 나눠 복원을 찾으러 다른 화면을 뒤지지 않게 함
                DiarySettingsHeader(stringResource(Res.string.backup_group_backup))
                DiarySettingsSwitchRow(
                    stringResource(Res.string.backup_auto),
                    status.autoEnabled,
                    onAuto,
                    description = stringResource(Res.string.backup_auto_body)
                )
                DiarySettingsRow(
                    stringResource(Res.string.file_top),
                    onClick = onFile,
                    description = stringResource(Res.string.file_row_body)
                )
                DiarySettingsRow(stringResource(Res.string.backup_options), onClick = onOptions)
                DiarySettingsHeader(stringResource(Res.string.backup_group_restore), gapAbove = true)
                FileRestoreNotice(fileState)
                DiarySettingsRow(
                    stringResource(Res.string.restore_row),
                    onClick = onRestore,
                    description = stringResource(Res.string.restore_row_body)
                )
                FileRestoreRow(onFileRestore)
            }
            Spacer(Modifier.height(DiarySpacing.x8))
        }
    }
}

/** 백업 화면이 저장해 둔 상태를 어디까지 읽었는지 */
enum class BackupStatusRead { Loading, Loaded, Failed }

@Composable
private fun FileRestoreRow(onClick: () -> Unit) {
    DiarySettingsRow(stringResource(Res.string.file_restore), onClick = onClick, description = stringResource(Res.string.file_restore_body))
}

/** 고른 파일을 앱으로 옮기는 동안의 안내와 실패 까닭 */
@Composable
private fun FileRestoreNotice(state: FileBackupUi) {
    val text =
        when (state) {
            FileBackupUi.Reading -> stringResource(Res.string.file_reading)
            is FileBackupUi.ReadFailed -> readFailedText(state)
            else -> return
        }
    DiaryNotice(text, Modifier.padding(horizontal = LocalScreenGutter.current, vertical = DiarySpacing.x2))
}

/**
 * Figma "드라이브 공간이 부족해요 (B10)"
 * 공간을 팔지 않고 정리할 곳만 알려 줌
 */
@Composable
private fun NoSpace(status: BackupStatus, onRetry: () -> Unit, onFile: () -> Unit, onLink: (String) -> Unit) {
    val size = sizeText(status.bytesShort)
    DiaryResultHeader(
        DiaryIcons.CircleAlert,
        stringResource(Res.string.backup_no_space_title),
        description =
            if (status.failingSince != null) {
                stringResource(Res.string.backup_space_text, size)
            } else {
                pluralStringResource(Res.plurals.backup_space_photos, status.photosNotBackedUp, status.photosNotBackedUp.grouped(), size)
            },
        tone = DiaryBadgeTone.Danger
    )
    DiarySettingsRow(stringResource(Res.string.backup_space_manage), onClick = { onLink(STORAGE_URL) })
    DiarySettingsRow(stringResource(Res.string.backup_space_trash), onClick = { onLink(TRASH_URL) })
    DiarySettingsRow(stringResource(Res.string.file_top), onClick = onFile)
    Column(
        Modifier.padding(horizontal = LocalScreenGutter.current, vertical = DiarySpacing.x3),
        verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)
    ) {
        DiaryNotice(stringResource(Res.string.backup_space_note))
        DiaryButton(stringResource(Res.string.backup_space_retry), onRetry, Modifier.fillMaxWidth(), size = DiaryButtonSize.XLarge)
    }
}

private const val STORAGE_URL = "https://drive.google.com/settings/storage"
private const val TRASH_URL = "https://drive.google.com/drive/trash"

/** Figma "B9 백업 · 되돌릴 수 있어요" */
@Composable
private fun Rollback(info: RollbackInfo, onRollBack: () -> Unit) {
    var asking by remember { mutableStateOf(false) }
    val dates = rememberDiaryDateFormat()
    val zone = TimeZone.currentSystemDefault()
    val until = info.until.toLocalDateTime(zone).date
    val tomorrow = (Clock.System.now() + 1.days).toLocalDateTime(zone).date
    DiaryStatusBox(
        DiaryIcons.Restore,
        stringResource(Res.string.rollback_title),
        if (until <=
            tomorrow
        ) {
            stringResource(Res.string.rollback_tomorrow)
        } else {
            stringResource(Res.string.rollback_until, dates.monthDay(until))
        },
        actionLabel = stringResource(Res.string.rollback_action),
        onAction = { asking = true }
    )
    if (asking) {
        DiaryDialog(
            title = stringResource(Res.string.rollback_ask_title),
            confirmLabel = stringResource(Res.string.rollback_action),
            onConfirm = {
                asking = false
                onRollBack()
            },
            onDismiss = { asking = false },
            message =
                if (info.entriesAfter > 0) {
                    stringResource(Res.string.rollback_ask_after, info.entriesBefore.grouped(), info.entriesAfter.grouped())
                } else {
                    stringResource(Res.string.rollback_ask_body, info.entriesBefore.grouped())
                }
        )
    }
}

/**
 * Figma "B1 · 연결 안 함". 무엇을 어디에 올리는지 먼저 보여 줌
 * 드라이브·파일 백업·파일 복원 세 갈래로 가는 화면이라 버튼을 아래에 붙이지 않고 위에서부터 쌓음
 */
@Composable
private fun NotConnected(connecting: Boolean, receivingPhotos: Boolean, onConnect: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        DiaryResultHeader(
            DiaryIcons.CloudUpload,
            stringResource(Res.string.backup_intro_title),
            description = stringResource(Res.string.backup_intro_body)
        )
        Column(
            Modifier.padding(horizontal = LocalScreenGutter.current),
            verticalArrangement = Arrangement.spacedBy(DiarySpacing.x6)
        ) {
            DiaryNoteBox(
                listOf(
                    DiaryNote(
                        DiaryIcons.Image,
                        stringResource(Res.string.backup_intro_photos_title),
                        stringResource(Res.string.backup_intro_photos_body)
                    ),
                    DiaryNote(
                        DiaryIcons.FolderOpen,
                        stringResource(Res.string.backup_intro_folder_title),
                        stringResource(Res.string.backup_intro_folder_body)
                    ),
                    DiaryNote(
                        DiaryIcons.Gift,
                        stringResource(Res.string.backup_intro_free_title),
                        stringResource(Res.string.backup_intro_free_body)
                    )
                )
            )
            // 파일에서 사진을 꺼내는 동안은 연결이 끝날 때까지 기다려 '연결 중'만 몇 분씩 돎
            // 받는 중임은 아래 사진 받기 상자가 알림
            DiaryButton(
                stringResource(Res.string.backup_connect),
                onConnect,
                Modifier.fillMaxWidth(),
                size = DiaryButtonSize.XLarge,
                enabled = !connecting && !receivingPhotos
            )
        }
        Spacer(Modifier.height(DiarySpacing.x4))
    }
}

@Composable
private fun Status(status: BackupStatus, onCellular: () -> Unit) {
    val running = status.running
    val last = status.lastSuccessAt?.let { lastBackupText(it) }
    when {
        status.findingBackup ->
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                stringResource(Res.string.backup_finding_title),
                stringResource(Res.string.backup_finding_body)
            )

        running != null -> {
            // 화면이 꺼지면 iOS에서는 올리기가 멈춤
            KeepScreenOn()
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                stringResource(Res.string.backup_running),
                if (running.photosTotal > 0) {
                    val done =
                        stringResource(Res.string.backup_running_photos, running.photosDone.grouped(), running.photosTotal.grouped())
                    if (workContinuesInBackground) done else done + "\n" + stringResource(Res.string.backup_running_body_open)
                } else {
                    stringResource(
                        when {
                            !workContinuesInBackground -> Res.string.backup_running_body_open
                            notificationsAllowed() -> Res.string.backup_running_body
                            else -> Res.string.backup_running_body_quiet
                        }
                    )
                },
                // 올릴 양을 세기 전에는 막대를 그리지 않음
                // 빈 막대는 멈춘 것처럼 보임
                progress = (running.bytesDone.toFloat() / running.bytesTotal).takeIf { running.bytesTotal > 0 }
            )
        }

        status.connection is BackupConnection.NeedsReconnect ->
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                stringResource(Res.string.backup_reconnect_title),
                stringResource(Res.string.backup_reconnect_body)
            )

        // 마지막 시도가 실패했으면 앞선 성공보다 그 까닭과 할 일을 먼저 말함
        // 첫 백업이 끊긴 때도 같음
        // 올린 사진은 남아 있음
        status.lastFailure != null -> FailedStatus(status.lastFailure, last)

        // 마지막 백업이 Wi-Fi를 기다리느라 남긴 사진이 아니면 다음 백업이 올림(새로 넣은 사진, 모바일 데이터 허용)
        status.photosNotBackedUp > 0 && last != null && !status.photosHeldForWifi ->
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                last,
                pluralStringResource(Res.plurals.backup_photos_next, status.photosNotBackedUp, status.photosNotBackedUp.grouped())
            )

        status.photosNotBackedUp > 0 && last != null ->
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                last,
                pluralStringResource(Res.plurals.backup_photos_waiting, status.photosNotBackedUp, status.photosNotBackedUp.grouped()),
                actionLabel = stringResource(Res.string.backup_upload_cellular),
                onAction = onCellular
            )

        status.photosUnusable > 0 && last != null ->
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                last,
                pluralStringResource(Res.plurals.backup_photos_unusable, status.photosUnusable, status.photosUnusable.grouped())
            )

        last != null -> DiaryStatusBox(DiaryIcons.ShieldCheck, last, stringResource(Res.string.backup_all_done))

        // 이 기기에서 백업한 적은 없어도 복원한 백업이 드라이브에 있음
        // 첫 백업이라고 하면 틀린 말
        else -> {
            val restored = status.restoredBackupAt
            DiaryStatusBox(
                DiaryIcons.ShieldCheck,
                if (restored != null) restoredBackupText(restored) else stringResource(Res.string.backup_first_title),
                stringResource(if (restored != null) Res.string.backup_restored_body else Res.string.backup_first_body)
            )
        }
    }
}

/**
 * 마지막 시도 실패
 * 까닭과 할 일을 말하고, 앞선 성공이 있으면 언제까지 백업됐는지 함께 보임
 */
@Composable
private fun FailedStatus(failure: BackupFailure?, last: String?) {
    val reason =
        when (failure) {
            BackupFailure.OFFLINE -> Res.string.backup_failed_offline
            BackupFailure.DRIVE_ERROR -> Res.string.backup_failed_drive
            BackupFailure.LOCAL_IO -> Res.string.backup_failed_local
            else -> Res.string.backup_interrupted_body
        }
    DiaryStatusBox(
        DiaryIcons.CircleAlert,
        stringResource(Res.string.backup_stopped_title),
        listOfNotNull(stringResource(reason), last).joinToString(separator = "\n")
    )
}

/**
 * 복원한 백업 안내
 * 홈 상태 줄과 백업 화면이 같이 씀
 */
@Composable
internal fun restoredBackupText(at: Instant): String {
    val dates = rememberDiaryDateFormat()
    return stringResource(Res.string.backup_restored_title, dates.monthDay(at.toLocalDateTime(TimeZone.currentSystemDefault()).date))
}

@Composable
private fun lastBackupText(at: Instant): String = stringResource(Res.string.backup_last, backupWhen(at, withTime = true))

/** 백업 설정(Figma "백업 설정 (B13)") */
@Composable
fun BackupOptionsRoute(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val viewModel = koinViewModel<BackupViewModel>()
    val loaded by viewModel.loadedStatus.collectAsStateWithLifecycle()
    val connectFailure by viewModel.connectFailure.collectAsStateWithLifecycle()
    val toast = remember { DiaryToastState() }
    val busy = stringResource(Res.string.backup_account_busy)
    val back by rememberUpdatedState(onBack)
    val accountBusy by viewModel.connecting.collectAsStateWithLifecycle()
    // 바뀐 계정의 백업 찾기와 첫 백업은 백업 화면이 보여 줌
    LaunchedEffect(viewModel) {
        viewModel.accountChanges.collect { change ->
            when (change) {
                AccountChange.CHANGED -> back()
                AccountChange.BUSY -> toast.show(busy)
                AccountChange.KEPT -> Unit
            }
        }
    }
    LaunchedEffect(viewModel) { viewModel.disconnected.collect { back() } }
    Box(modifier.fillMaxSize().background(DiaryTheme.colors.canvas)) {
        // 읽기 전에 기본값을 그리면 켜 둔 모바일 데이터 사진 올리기가 잠깐 꺼짐으로 보임
        val status = loaded ?: return@Box
        BackupOptionsScreen(
            status = status,
            onChangeAccount = viewModel::changeAccount,
            onPhotosOnCellular = viewModel::setPhotosOnCellular,
            onDisconnect = viewModel::disconnect,
            onBack = onBack,
            accountBusy = accountBusy
        )
        DiaryToastHost(
            toast,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = DiarySpacing.x4),
            reduceMotion = rememberReduceMotion()
        )
    }
    connectFailure?.let { BackupConnectFailedSheet(it, viewModel::connectFailureShown) }
}

/** 상태만 받아 그림. 화면 견본에서도 씀 */
@Composable
fun BackupOptionsScreen(
    status: BackupStatus,
    onChangeAccount: () -> Unit,
    onPhotosOnCellular: (Boolean) -> Unit,
    onDisconnect: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    accountBusy: Boolean = false
) {
    var asking by rememberSaveable { mutableStateOf(false) }
    val colors = DiaryTheme.colors
    Column(modifier.fillMaxSize().background(colors.canvas).statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        DiaryTopBar(stringResource(Res.string.backup_options), onBack = onBack)
        Column(Modifier.widthIn(max = DiaryWriteSize.settingsMax).fillMaxWidth().verticalScroll(rememberScrollState())) {
            DiarySettingsHeader(stringResource(Res.string.backup_group_account))
            // 누르면 다른 계정을 고름
            DiarySettingsRow(
                stringResource(Res.string.backup_account),
                // 계정을 바꾸거나 끊는 동안에는 받지 않음
                onClick = { if (!accountBusy) onChangeAccount() },
                value =
                    when (val connection = status.connection) {
                        is BackupConnection.Connected -> connection.accountLabel
                        is BackupConnection.NeedsReconnect -> connection.accountLabel
                        BackupConnection.NotConnected -> null
                    }
            )
            DiarySettingsHeader(stringResource(Res.string.backup_group_upload), gapAbove = true)
            DiarySettingsSwitchRow(
                stringResource(Res.string.backup_wifi_only),
                !status.photosOnCellular,
                { onPhotosOnCellular(!it) },
                description = stringResource(Res.string.backup_wifi_only_body)
            )
            DiarySettingsHeader(stringResource(Res.string.backup_group_connection), gapAbove = true)
            DiarySettingsRow(
                stringResource(Res.string.backup_disconnect),
                onClick = { if (!accountBusy) asking = true },
                description = stringResource(Res.string.backup_disconnect_body)
            )
        }
    }
    if (asking) {
        DiaryDialog(
            title = stringResource(Res.string.backup_disconnect_title),
            confirmLabel = stringResource(Res.string.backup_disconnect),
            onConfirm = {
                asking = false
                onDisconnect()
            },
            onDismiss = { asking = false },
            message = stringResource(Res.string.backup_disconnect_message),
            destructive = true
        )
    }
}
