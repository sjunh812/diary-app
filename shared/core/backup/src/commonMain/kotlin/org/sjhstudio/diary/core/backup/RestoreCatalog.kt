package org.sjhstudio.diary.core.backup

import kotlin.coroutines.CoroutineContext
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okio.FileSystem
import okio.Path
import org.sjhstudio.diary.core.drive.DriveApi
import org.sjhstudio.diary.core.drive.DriveFile
import org.sjhstudio.diary.core.drive.DriveNotFound
import org.sjhstudio.diary.core.drive.DriveQuery
import org.sjhstudio.diary.core.drive.listAll
import org.sjhstudio.diary.core.model.BackupEntry
import org.sjhstudio.diary.core.model.BackupEntryState
import org.sjhstudio.diary.core.model.DamageReason
import org.sjhstudio.diary.core.model.PLATFORM_LEGACY
import org.sjhstudio.diary.core.model.orElseOnFailure
import org.sjhstudio.diary.core.model.quietly

/** 목록 파일을 한꺼번에 받는 수. 드라이브 요청 한도를 넘지 않게 묶음 */
private const val MAX_DOWNLOADS = 8

/** 복원 목록의 한 줄과 받을 때 쓸 정보 */
data class RestoreCandidate(val entry: BackupEntry, val manifest: Manifest?, val snapshot: DriveFile?, val legacy: DriveFile? = null)

/**
 * 목록 파일을 모아 읽고 끝까지 된 백업인지 확인(contracts/backup-format.md)
 * 목록 파일이 없는 스냅샷은 목록에서 뺌
 */
class RestoreCatalog(
    private val drive: DriveApi,
    private val fileSystem: FileSystem,
    private val workDir: Path,
    /** 목록 파일 읽기와 풀기. 화면 스레드 밖 */
    private val io: CoroutineContext = Dispatchers.IO,
    private val legacy: suspend () -> List<DriveFile> = { emptyList() }
) {
    /** 받은 목록 파일. 파일 번호가 같으면 내용도 같음 */
    private val seen = mutableMapOf<String, Manifest>()
    private val seenLock = Mutex()
    private val keptDir = workDir / "manifests"

    suspend fun list(): List<RestoreCandidate> = withContext(io) {
        // 세 목록과 백업마다 받는 목록 파일을 차례로 읽으면 백업 수만큼 늦어짐
        // 목록 파일은 한 번 올리면 바뀌지 않아 한 번 받은 것은 기기에 두고 다시 받지 않음
        val (manifests, snapshots, oldBackups) =
            coroutineScope {
                val manifests = async { drive.listAll(DriveQuery(props = mapOf(DriveLayout.KEY_KIND to DriveLayout.KIND_MANIFEST))) }
                val snapshots = async { drive.listAll(DriveQuery(props = mapOf(DriveLayout.KEY_KIND to DriveLayout.KIND_SNAPSHOT))) }
                val old = async { legacy() }
                Triple(manifests.await(), snapshots.await().associateBy { it.name }, old.await())
            }
        fileSystem.createDirectories(keptDir)
        val slots = Semaphore(MAX_DOWNLOADS)
        val read =
            coroutineScope {
                manifests.map { file -> async { file to slots.withPermit { manifestOf(file) } } }.awaitAll()
            }
        forgetExcept(manifests)
        // 올리다 끊겨 다시 보내면 같은 백업의 목록 파일이 둘 생길 수 있음. 백업 하나는 한 줄로
        val backups =
            read.map { (file, manifest) -> candidate(file, manifest, manifest?.let { snapshots[it.snapshot.fileName] }) }
                .sortedBy { it.entry.state != BackupEntryState.Ready }
                .distinctBy { it.entry.snapshotName }
                .sortedByDescending { it.entry.createdAt }
        backups + oldBackups.map(::legacyCandidate)
    }

    private suspend fun manifestOf(file: DriveFile): Manifest? {
        val known = seenLock.withLock { seen[file.id] }
        return known ?: read(file)?.also { manifest -> seenLock.withLock { seen[file.id] = manifest } }
    }

    /** 목록을 읽는 사이에 없어진 파일 하나가 다른 백업까지 가리지 않게 깨진 파일로 봄 */
    private suspend fun read(file: DriveFile): Manifest? {
        val kept = keptDir / "${file.id}.json"
        return fromDisk(kept) ?: downloaded(file, kept)
    }

    private suspend fun downloaded(file: DriveFile, kept: Path): Manifest? {
        val temp = workDir / "manifest-${file.id}.tmp"
        try {
            drive.download(file.id, temp)
        } catch (_: DriveNotFound) {
            return null
        }
        val manifest = ManifestCodec.decode(fileSystem.read(temp) { readUtf8() })
        // 깨진 파일은 남기지 않고 다음에 다시 받아 봄
        if (manifest != null) quietly { fileSystem.atomicMove(temp, kept) }
        fileSystem.delete(temp, mustExist = false)
        return manifest
    }

    /** 기기에 둔 목록 파일이 깨졌으면 없는 셈 치고 다시 받음 */
    private fun fromDisk(path: Path): Manifest? = orElseOnFailure(null) {
        if (!fileSystem.exists(path)) return@orElseOnFailure null
        ManifestCodec.decode(fileSystem.read(path) { readUtf8() }) ?: run {
            fileSystem.delete(path, mustExist = false)
            null
        }
    }

    /** 정리되어 드라이브에서 사라진 백업의 목록 파일은 삭제 */
    private fun forgetExcept(manifests: List<DriveFile>) {
        val current = manifests.mapTo(HashSet()) { "${it.id}.json" }
        fileSystem.listOrNull(keptDir).orEmpty().filter { it.name !in current }.forEach { old ->
            quietly { fileSystem.delete(old, mustExist = false) }
        }
    }

    /** 기기에 둔 목록 파일만으로 만든 목록. 드라이브에 묻지 않아 바로 나옴 */
    suspend fun saved(): List<BackupEntry> = withContext(io) {
        fileSystem.listOrNull(keptDir).orEmpty()
            .mapNotNull { fromDisk(it) }
            .filter { ManifestCodec.check(it) != ManifestCheck.BROKEN && ManifestCodec.check(it) != ManifestCheck.NEEDS_NEWER_APP }
            .map { entryOf(it, it.snapshot.fileName, it.createdAt, BackupEntryState.Ready) }
            .distinctBy { it.snapshotName }
            .sortedByDescending { it.createdAt }
    }

    private fun legacyCandidate(file: DriveFile) = RestoreCandidate(
        BackupEntry(
            snapshotName = LEGACY_PREFIX + file.id,
            deviceId = PLATFORM_LEGACY,
            deviceName = "",
            platform = PLATFORM_LEGACY,
            createdAt = Instant.fromEpochMilliseconds(file.createdAt),
            entryCount = 0,
            photoCount = 0,
            photosNotInBackup = 0,
            appVersion = "",
            state = BackupEntryState.Ready
        ),
        null,
        null,
        file
    )

    private fun candidate(file: DriveFile, manifest: Manifest?, snapshot: DriveFile?): RestoreCandidate {
        val state =
            when {
                ManifestCodec.check(manifest) == ManifestCheck.BROKEN -> BackupEntryState.Damaged(DamageReason.MANIFEST)

                ManifestCodec.check(manifest) == ManifestCheck.NEEDS_NEWER_APP -> BackupEntryState.NeedsNewerApp

                snapshot == null -> BackupEntryState.Damaged(DamageReason.SNAPSHOT_MISSING)

                snapshot.sha256 != null && snapshot.sha256 != manifest?.snapshot?.sha256 -> BackupEntryState.Damaged(
                    DamageReason.SNAPSHOT_MISMATCH
                )

                else -> BackupEntryState.Ready
            }
        return RestoreCandidate(
            entryOf(manifest, manifest?.snapshot?.fileName ?: file.name, manifest?.createdAt?.takeIf { it > 0 } ?: file.createdAt, state),
            manifest,
            snapshot
        )
    }

    private fun entryOf(manifest: Manifest?, name: String, createdAt: Long, state: BackupEntryState): BackupEntry {
        val media = manifest?.media.orEmpty()
        return BackupEntry(
            snapshotName = name,
            deviceId = manifest?.device?.id.orEmpty(),
            deviceName = manifest?.device?.name.orEmpty(),
            platform = manifest?.app?.platform.orEmpty(),
            createdAt = Instant.fromEpochMilliseconds(createdAt),
            entryCount = manifest?.counts?.entries ?: 0,
            photoCount = media.count { it.inBackup },
            photosNotInBackup = media.count { !it.inBackup },
            appVersion = manifest?.app?.versionName.orEmpty(),
            state = state
        )
    }
}

private const val LEGACY_PREFIX = "legacy:"
