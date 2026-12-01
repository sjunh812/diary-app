package org.sjhstudio.diary.core.migration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.database.DiaryDatabase
import org.sjhstudio.diary.core.model.MigrationFailureKind
import org.sjhstudio.diary.core.model.MigrationState
import org.sjhstudio.diary.core.model.MigrationStep

class MigrationFollowUpTest {
    @Test
    fun follow_up_does_not_open_the_diary_database_before_migration() = runTest {
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            LegacyFixtures.create(env.legacy.noteDb, listOf(LegacyFixtures.Row("2024-01-01 10:00:00"))).close()
            val result = MigrationFollowUp(env.runner(), backgroundScope) { error("이전 전에는 일기 DB를 열지 않는다") }.run()
            assertEquals(FollowUpResult(), result)
            assertFalse(dir.fs.exists(env.paths.databasePath))
        }
    }

    @Test
    fun follow_up_finds_a_photo_that_came_back() = runTest {
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            val later = dir.root / "cache" / "later.jpg"
            LegacyFixtures.create(env.legacy.noteDb, listOf(LegacyFixtures.Row("2024-01-01 10:00:00", picture = "$later,"))).close()
            assertIs<MigrationResult.Finished>(env.runner().run())
            val db = env.open(env.paths.databasePath.toString())
            try {
                env.photo("later.jpg", byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 1, 2, 3))
                val followUp = MigrationFollowUp(env.runner(), backgroundScope) { db }
                assertEquals(FollowUpResult(entriesRecovered = 0, photosFound = 1), followUp.run())
            } finally {
                db.close()
            }
        }
    }

    /** 설정의 다시 시도는 화면을 떠나도 끝까지 돎. 도중에 끊기면 다시 옮길 일만 남음 */
    @Test
    fun deferred_retry_from_settings_finishes_after_leaving_the_screen() = runTest {
        val started = CompletableDeferred<Unit>()
        val release = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var runs = 0
        val migration =
            object : LegacyMigration by NoLegacyMigration {
                override suspend fun retryDeferred(db: DiaryDatabase, onlyAfterUpdate: Boolean): MigrationResult {
                    runs++
                    started.complete(Unit)
                    release.await()
                    finished.complete(Unit)
                    return MigrationResult.AlreadyFinished(MigrationState(step = MigrationStep.DONE))
                }
            }
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            val db = env.open(env.paths.databasePath.toString())
            try {
                // 앱 범위는 시험이 끝날 때까지 살아 있음
                val followUp = MigrationFollowUp(migration, backgroundScope) { db }
                val screen = launch { followUp.retryDeferredNow() }
                started.await()

                screen.cancel()
                // 화면을 다시 열면 진행 중으로 보이고, 다시 눌러도 같은 작업을 기다림
                assertTrue(followUp.retryingDeferred)
                val again = async { followUp.retryDeferredNow() }
                testScheduler.advanceUntilIdle()
                release.complete(Unit)
                finished.await()
                again.await()

                assertTrue(screen.isCancelled)
                assertEquals(1, runs)
                assertFalse(followUp.retryingDeferred)
            } finally {
                db.close()
            }
        }
    }

    /** 앱을 열 때의 자동 재시도와 설정의 다시 시도는 같은 임시 DB를 쓰므로 하나만 돎 */
    @Test
    fun app_open_and_settings_retries_share_one_run() = runTest {
        val release = CompletableDeferred<Unit>()
        var runs = 0
        var step = MigrationStep.DEFERRED
        val migration =
            object : LegacyMigration by NoLegacyMigration {
                override suspend fun state(): MigrationState = MigrationState(step = step)

                override suspend fun retryDeferred(db: DiaryDatabase, onlyAfterUpdate: Boolean): MigrationResult {
                    runs++
                    release.await()
                    step = MigrationStep.DONE
                    return MigrationResult.AlreadyFinished(MigrationState(step = step))
                }
            }
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            val db = env.open(env.paths.databasePath.toString())
            try {
                val followUp = MigrationFollowUp(migration, backgroundScope) { db }
                val opening = async { followUp.run() }
                testScheduler.advanceUntilIdle()
                assertTrue(followUp.retryingDeferred)
                val settings = async { followUp.retryDeferredNow() }
                testScheduler.advanceUntilIdle()
                release.complete(Unit)
                opening.await()
                settings.await()
                assertEquals(1, runs)
            } finally {
                db.close()
            }
        }
    }

    /** 업데이트 직후가 아니라 앱 열기 작업이 아무것도 안 옮겼으면, 기다리던 설정의 다시 시도가 한 번 더 돎 */
    @Test
    fun settings_retry_runs_again_when_the_app_open_run_skipped() = runTest {
        val release = CompletableDeferred<Unit>()
        val kinds = mutableListOf<Boolean>()
        val migration =
            object : LegacyMigration by NoLegacyMigration {
                override suspend fun state(): MigrationState = MigrationState(step = MigrationStep.DEFERRED)

                override suspend fun retryDeferred(db: DiaryDatabase, onlyAfterUpdate: Boolean): MigrationResult {
                    kinds += onlyAfterUpdate
                    if (onlyAfterUpdate) release.await()
                    return MigrationResult.AlreadyFinished(MigrationState(step = MigrationStep.DEFERRED))
                }
            }
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            val db = env.open(env.paths.databasePath.toString())
            try {
                val followUp = MigrationFollowUp(migration, backgroundScope) { db }
                val opening = async { followUp.run() }
                testScheduler.advanceUntilIdle()
                val settings = async { followUp.retryDeferredNow() }
                testScheduler.advanceUntilIdle()
                release.complete(Unit)
                opening.await()
                settings.await()
                assertEquals(listOf(true, false), kinds)
            } finally {
                db.close()
            }
        }
    }

    /** 앱 열기 작업이 실제로 옮기다 실패했으면 그 실패를 그대로 받고 다시 돌지 않음 */
    @Test
    fun settings_retry_takes_the_app_open_failure_as_is() = runTest {
        val release = CompletableDeferred<Unit>()
        val kinds = mutableListOf<Boolean>()
        val failed = MigrationResult.Failed(MigrationStep.SNAPSHOTTING, MigrationFailureKind.NO_SPACE)
        val migration =
            object : LegacyMigration by NoLegacyMigration {
                override suspend fun state(): MigrationState = MigrationState(step = MigrationStep.DEFERRED)

                override suspend fun retryDeferred(db: DiaryDatabase, onlyAfterUpdate: Boolean): MigrationResult {
                    kinds += onlyAfterUpdate
                    release.await()
                    return failed
                }
            }
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            val db = env.open(env.paths.databasePath.toString())
            try {
                val followUp = MigrationFollowUp(migration, backgroundScope) { db }
                val opening = async { followUp.run() }
                testScheduler.advanceUntilIdle()
                val settings = async { followUp.retryDeferredNow() }
                testScheduler.advanceUntilIdle()
                release.complete(Unit)
                opening.await()
                assertEquals(failed, settings.await())
                assertEquals(listOf(true), kinds)
            } finally {
                db.close()
            }
        }
    }
}
