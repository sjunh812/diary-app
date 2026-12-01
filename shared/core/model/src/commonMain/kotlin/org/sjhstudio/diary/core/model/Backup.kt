package org.sjhstudio.diary.core.model

import kotlin.time.Instant

/** 백업 실패 까닭(contracts/backup-flow.md "실패의 종류"). 이름이 `last_failure`에 그대로 저장됨 */
enum class BackupFailure {
    AUTH,

    /** 연결할 때 구글 동의 화면에서 드라이브 항목을 뺌 */
    NO_DRIVE_ACCESS,
    NO_SPACE,
    OFFLINE,
    DRIVE_ERROR,
    LOCAL_IO,
    UNKNOWN
    ;

    companion object {
        fun fromName(name: String?): BackupFailure? = entries.firstOrNull { it.name == name }
    }
}

/** 백업 계정 변경의 결과. 실패 까닭은 연결 실패 안내가 따로 알림 */
enum class AccountChange {
    /** 다른 계정으로 바뀜 */
    CHANGED,

    /** 같은 계정을 골랐거나 취소·실패해 앞 계정 그대로 */
    KEPT,

    /** 백업·복원이 도는 중이라 묻지 않음 */
    BUSY
}

/** 지금 백업을 눌렀는데 올리지 않고 끝난 까닭 */
enum class BackupSkip {
    /** 백업할 일기 없음 */
    NO_ENTRIES,

    /** 복원이나 기록 이전이 도는 중 */
    BUSY,

    /** 드라이브의 백업을 까닭을 모르게 확인하지 못함. 아는 까닭은 상태 상자가 말함 */
    NOT_CHECKED
}

/** 드라이브 연결 상태 */
sealed interface BackupConnection {
    data object NotConnected : BackupConnection

    data class Connected(val accountLabel: String) : BackupConnection

    /** [accountLabel]은 끊기기 전 계정. 백업 설정이 그대로 보임 */
    data class NeedsReconnect(val accountLabel: String) : BackupConnection
}

/** 백업 상태 기계의 단계(data-model.md). 이름이 `backup/state.json`에 그대로 저장됨 */
enum class BackupStep {
    Preparing,
    Snapshotting,
    UploadingPhotos,
    UploadingSnapshot,
    UploadingManifest,
    Verifying,
    Pruning,
    Done,
    Failed
}

data class BackupProgress(
    val step: BackupStep,
    val photosDone: Int = 0,
    val photosTotal: Int = 0,
    val bytesDone: Long = 0,
    val bytesTotal: Long = 0
)

/** 홈과 설정이 같이 보는 백업 상태. 보이는 시각은 목록 파일까지 확인한 마지막 성공 */
data class BackupStatus(
    val connection: BackupConnection = BackupConnection.NotConnected,
    val lastSuccessAt: Instant? = null,
    val photosNotBackedUp: Int = 0,
    /** 기기에서 깨지거나 없어져 올릴 수 없는 사진. [photosNotBackedUp]에 들지 않음 */
    val photosUnusable: Int = 0,
    val running: BackupProgress? = null,
    val failingSince: Instant? = null,
    val lastFailure: BackupFailure? = null,
    val autoEnabled: Boolean = false,
    val photosOnCellular: Boolean = false,
    /** 마지막 백업이 Wi-Fi를 기다리느라 사진을 남김. 그 뒤 새로 넣은 사진은 다음 백업이 올림 */
    val photosHeldForWifi: Boolean = false,
    /** 공간이 부족해 못 올린 사진의 양 */
    val bytesShort: Long = 0,
    /** 드라이브 백업을 복원했으면 그 백업을 만든 시각 */
    val restoredBackupAt: Instant? = null,
    /** 연결한 뒤 드라이브의 백업을 찾는 중 */
    val findingBackup: Boolean = false
)

/** 복원 목록 한 줄의 상태 */
sealed interface BackupEntryState {
    data object Ready : BackupEntryState

    data class Damaged(val reason: DamageReason) : BackupEntryState

    data object NeedsNewerApp : BackupEntryState
}

enum class DamageReason { MANIFEST, SNAPSHOT_MISSING, SNAPSHOT_MISMATCH }

/** 예전 앱 백업 줄의 [BackupEntry.platform] 값 */
const val PLATFORM_LEGACY = "legacy"

/** 복원 목록 한 줄. 일기 내용은 없음 */
data class BackupEntry(
    val snapshotName: String,
    val deviceId: String,
    val deviceName: String,
    val platform: String,
    val createdAt: Instant,
    val entryCount: Int,
    val photoCount: Int,
    val photosNotInBackup: Int,
    val appVersion: String,
    val state: BackupEntryState
)

/** 합치기 전에 보이는 숫자 */
data class RestorePreview(
    val entriesAdded: Int,
    val entriesUpdated: Int,
    val entriesKeptBoth: Int,
    val entriesUnchanged: Int,
    val photosToDownload: Int,
    val bytesToDownload: Long,
    val photosNotInBackup: Int,
    val settingsChange: Boolean,
    val deviceBytesFree: Long,
    /** 지금 이 기기에 보이는 일기 수. 바꾸기 확인에 씀 */
    val entriesHere: Int = 0,
    /** 예전 앱 백업 파일이 깨져 읽지 못한 일기 수(추정) */
    val entriesUnreadable: Int = 0,
    /** 휴지통 안에서만 더해지거나 바뀌는 일기. 위 숫자는 홈에 보이는 변화만 셈 */
    val entriesToTrash: Int = 0
) {
    /** 합치면 이 기기에 무언가 더해지거나 바뀜 */
    fun bringsSomething(): Boolean = entriesAdded + entriesUpdated + entriesKeptBoth + entriesToTrash + photosToDownload > 0
}

data class RestoreResult(
    val entriesAdded: Int,
    val entriesUpdated: Int,
    val entriesKeptBoth: Int,
    val photosRestored: Int,
    val photosMissing: Int,
    val photosPending: Int,
    val rollbackUntil: Instant? = null,
    /** 공간이 부족해 백업에 없던 사진. 원래 기기에 있음 */
    val photosOnOriginal: Int = 0,
    /** 백업한 기기가 잠금을 썼음. 비밀번호는 백업하지 않음 */
    val lockWasOn: Boolean = false,
    /** 1.7.x가 올린 `note.db`를 불러옴. 사진 자리는 찾을 수 없는 사진으로 남음 */
    val fromLegacy: Boolean = false,
    /** 합치지 않고 이 백업으로 바꿈. 지금 일기가 그대로라고 말하면 안 됨 */
    val replaced: Boolean = false,
    /** 파일에서 복원함. 파일에 없는 사진은 앱을 다시 열어도 저절로 오지 않음 */
    val fromFile: Boolean = false,
    /** 사진을 다 받기 전에 멈춘 까닭. 끝까지 돌았으면 null */
    val photosStop: PhotoStop? = null,
    /** 휴지통으로 복원한 일기 */
    val entriesToTrash: Int = 0
)

/** 사진을 더 받지 못하고 멈춘 까닭. 까닭마다 사용자가 할 일이 다름 */
enum class PhotoStop {
    /** 휴대폰 공간 부족 */
    NO_SPACE,

    /** 잠깐 끊김. 앱을 다시 열면 이어 받음 */
    INTERRUPTED,

    /** 인터넷 끊김. 연결되면 이어 받음 */
    NETWORK,

    /** 모바일 데이터라 Wi-Fi를 기다림 */
    WIFI,

    /** 드라이브 연결이 풀림 */
    ACCOUNT,

    /** 남은 사진이 든 파일을 다시 골라야 함 */
    FILE,

    /** 사진이 온 구글 계정이 아닌 계정이 연결됨. 그 계정을 연결하면 받음 */
    OTHER_ACCOUNT;

    companion object {
        fun fromName(name: String?): PhotoStop? = entries.firstOrNull { it.name == name }
    }
}

/**
 * 아직 받지 못한 복원 사진. [stop]이 null이면 지금 받는 중
 * [account]는 [PhotoStop.OTHER_ACCOUNT]일 때 사진이 온 계정 이메일
 */
data class WaitingPhotos(val count: Int, val stop: PhotoStop?, val account: String? = null)

enum class RestoreFailure {
    MISMATCH,
    NO_SPACE,
    NEEDS_UPDATE,

    /** 복원이 도는 중이라 다른 백업을 받지 않음 */
    BUSY,

    /** 고른 파일을 끝까지 읽지 못함. 파일이 깨졌다는 뜻은 아님 */
    UNREADABLE,
    OTHER
}

/** 파일로 만들 묶음의 크기. 파일 크기는 어림값 */
data class BundleEstimate(val entries: Int, val photos: Int, val bytes: Long)

/** 사용자가 고른 파일의 미리보기를 찾는 이름 */
const val RESTORE_FROM_FILE = "file"

/** 바꾸기를 되돌릴 수 있는 동안의 정보. 일기 수만 담음 */
data class RollbackInfo(val until: Instant, val entriesBefore: Int, val entriesAfter: Int)

/** 되돌리기가 어디까지 왔는지 */
enum class RollbackRun {
    IDLE,

    /** 복원이나 백업이 끝나기를 기다림 */
    WAITING,
    RUNNING,

    /** 되돌리지 못함. 일기는 지워지지 않고, 다시 하면 같은 결과로 끝남 */
    FAILED
}

/** 스냅샷을 받아 확인한 결과 */
sealed interface RestorePreparation {
    data class Ready(val entry: BackupEntry, val preview: RestorePreview) : RestorePreparation

    /** [bytesShort]는 더 있어야 하는 공간. 모르면 0 */
    data class Failed(val reason: RestoreFailure, val bytesShort: Long = 0) : RestorePreparation
}

/** 복원하기 진행. 화면을 떠나도 앱이 켜져 있으면 계속됨 */
sealed interface RestoreState {
    data object Idle : RestoreState

    /** 도는 백업이 끝나야 일기를 합칠 수 있어 기다림 */
    data object WaitingForBackup : RestoreState

    data object Merging : RestoreState

    data class FetchingPhotos(val entries: Int, val done: Int, val total: Int) : RestoreState

    data class Done(val result: RestoreResult) : RestoreState

    data class Failed(val reason: RestoreFailure) : RestoreState
}

/**
 * 끝난 사진 받기의 결과
 * [fetched]는 실제로 받은 장수, [left]는 다시 시도하면 받을 수 있는 장수,
 * [unavailable]은 깨졌거나 드라이브에 없어 받을 수 없는 장수
 */
data class PhotoRun(val fetched: Int, val left: Int, val unavailable: Int) {
    /** 받을 사진을 빠짐없이 다 받음 */
    val complete: Boolean
        get() = left == 0 && unavailable == 0
}

/** 권하기 카드 */
data class BackupNudge(val entryCount: Int, val photoCount: Int, val suggestedAccount: String? = null)

/** 사진 받기 진행. 복원 화면이 닫혀 있어도 알림으로 보임 */
data class PhotoProgress(val done: Int, val total: Int)
