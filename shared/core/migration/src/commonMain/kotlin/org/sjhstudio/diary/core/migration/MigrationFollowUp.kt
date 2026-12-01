package org.sjhstudio.diary.core.migration

import kotlin.concurrent.Volatile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.sjhstudio.diary.core.database.DiaryDatabase
import org.sjhstudio.diary.core.model.MigrationStep

/**
 * 이전이 끝난 기기에서 앱을 열 때 하는 후속 작업(contracts/migration-flow.md)
 * 일부만 옮겨진 기기는 앱 업데이트 뒤 처음 한 번 못 읽은 일기를 다시 읽고,
 * 찾을 수 없는 사진은 하루 한 번 원래 자리를 다시 봄
 * 하루 지난 복구 문의 묶음도 이때 지움
 * 일기 DB는 이전이 끝난 뒤에만 열기
 * 이전 전에 열면 빈 DB가 먼저 생겨 옮긴 DB와 부딪힘
 */
class MigrationFollowUp(
    private val migration: LegacyMigration,
    /** 화면을 떠나도 끝까지 도는 앱 범위 */
    private val scope: CoroutineScope,
    private val database: () -> DiaryDatabase
) {
    suspend fun run(): FollowUpResult {
        migration.cleanUpSupportFiles()
        val step = migration.state().step
        if (step == MigrationStep.DEFERRED) {
            val result = deferredRetry(onlyAfterUpdate = true).job.await()
            return FollowUpResult(entriesRecovered = (result as? MigrationResult.Finished)?.report?.entriesMigrated ?: 0)
        }
        if (step != MigrationStep.DONE && step != MigrationStep.PARTIAL) return FollowUpResult()
        val db = database()
        return FollowUpResult(
            entriesRecovered = migration.retryPartial(db) ?: 0,
            photosFound = migration.recheckMissingPhotos(db) ?: 0
        )
    }

    private val retryLock = Mutex()

    @Volatile
    private var retry: RunningRetry? = null

    /** 미룬 이전을 다시 옮기는 중인지. 앱을 열 때 시작한 것도 포함 */
    val retryingDeferred: Boolean get() = retry?.job?.isActive == true

    /**
     * 설정에서 미뤄 둔 이전을 다시 시도할 때
     * 화면을 떠나도 앱 범위에서 끝까지 돌고, 화면은 결과만 기다림
     * 업데이트 직후가 아니라 건너뛴 앱 열기 작업을 기다렸으면 한 번 더 돎. 실패는 그대로 돌려줌
     */
    suspend fun retryDeferredNow(): MigrationResult = scope.async {
        val joined = deferredRetry(onlyAfterUpdate = false)
        val result = joined.job.await()
        val skipped = joined.onlyAfterUpdate && result is MigrationResult.AlreadyFinished && result.state.step == MigrationStep.DEFERRED
        if (skipped) deferredRetry(onlyAfterUpdate = false).job.await() else result
    }.await()

    // 앱을 열 때와 설정의 다시 시도가 같은 임시 DB를 쓰므로 한 번에 하나만 돎. 도는 중이면 그 결과를 같이 기다림
    private suspend fun deferredRetry(onlyAfterUpdate: Boolean): RunningRetry = retryLock.withLock {
        retry?.takeIf { it.job.isActive }
            ?: RunningRetry(scope.async { migration.retryDeferred(database(), onlyAfterUpdate) }, onlyAfterUpdate).also { retry = it }
    }

    private class RunningRetry(val job: Deferred<MigrationResult>, val onlyAfterUpdate: Boolean)
}

/**
 * 다시 읽어 더한 일기 수와 다시 찾은 사진 수
 * 0이면 알리지 않음
 */
data class FollowUpResult(val entriesRecovered: Int = 0, val photosFound: Int = 0)
