package org.sjhstudio.diary.core.migration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.model.MigrationStep

/**
 * 미룬 이전을 다시 하다 끊기거나 겹친 때(`docs/migration.md` "미룬 이전과 합친 일기")
 * 검증하지 않은 줄을 옮긴 일기로 치거나 같은 일기를 두 번 넣으면 안 됨
 */
class RetryInterruptTest {
    private val jpeg = byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 1, 2, 3)

    /** 사진이 든 옛 일기 [count]편을 이전하다 실패하고 "새 일기부터 쓰기"를 고른 기기 */
    private suspend fun MigrationEnv.deferredWith(count: Int) {
        val picture = photo("a.jpg", jpeg)
        LegacyFixtures.create(legacy.noteDb, LegacyFixtures.manyRows(count).map { it.copy(picture = "$picture,") }).close()
        assertIs<MigrationResult.Failed>(runner(events = failAtVerifying()).run())
        runner().defer()
    }

    /** 첫 묶음을 쓴 뒤 두 번째 묶음에서 끊김. 다음 다시 시도가 끊긴 묶음까지 다시 옮겨 검증해야 함 */
    @Test
    fun an_interrupted_deferred_retry_does_not_count_unverified_rows_as_moved() = runTest {
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            env.deferredWith(250)
            val db = env.open(env.paths.databasePath.toString())
            try {
                val secondChunk = CompletableDeferred<Unit>()
                var chunks = 0
                val stopAtSecondChunk: suspend (okio.Path) -> Boolean = {
                    if (++chunks == 2) {
                        secondChunk.complete(Unit)
                        awaitCancellation()
                    }
                    true
                }
                val job = launch { env.runner(makeThumbnail = stopAtSecondChunk).retryDeferred(db) }
                secondChunk.await()
                job.cancel()
                job.join()

                // 검증 전에 끊겼으니 일기 DB에는 아무것도 들어가지 않음
                assertEquals(0, db.entryDao().countAll())
                assertEquals(MigrationStep.DEFERRED, env.runner().state().step)

                val result = assertIs<MigrationResult.Finished>(env.runner().retryDeferred(db))
                assertEquals(250, result.report.entriesMigrated)
                assertEquals(250, db.entryDao().countAll())
            } finally {
                db.close()
            }
        }
    }

    /** 앱을 열 때의 후속 작업과 설정의 다시 시도가 겹쳐도 한 번만 넣음 */
    @Test
    fun two_deferred_retries_at_once_add_each_entry_once() = runTest {
        TempDir().use { dir ->
            val env = MigrationEnv(dir)
            env.deferredWith(40)
            val migration = OneAtATimeMigration(env.runner())
            val db = env.open(env.paths.databasePath.toString())
            try {
                val results =
                    coroutineScope {
                        listOf(async { migration.retryDeferred(db, onlyAfterUpdate = false) }, async { migration.retryDeferred(db) })
                            .awaitAll()
                    }

                assertEquals(1, results.count { it is MigrationResult.Finished })
                assertEquals(1, results.count { it is MigrationResult.AlreadyFinished })
                assertEquals(40, db.entryDao().countAll())
            } finally {
                db.close()
            }
        }
    }
}
