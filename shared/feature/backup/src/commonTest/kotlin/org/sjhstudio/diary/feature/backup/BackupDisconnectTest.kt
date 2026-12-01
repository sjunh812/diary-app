package org.sjhstudio.diary.feature.backup

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.sjhstudio.diary.core.data.BackupRepository
import org.sjhstudio.diary.core.testing.FakeBackupRepository
import org.sjhstudio.diary.core.testing.FakeRestoreRepository

// 백업 설정의 [연결 해제]: 저장된 뒤에 화면을 닫음
@OptIn(ExperimentalCoroutinesApi::class)
class BackupDisconnectTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun the_screen_closes_once_after_disconnecting() = runTest(dispatcher) {
        val done = CompletableDeferred<Unit>()
        var calls = 0
        val fake = FakeBackupRepository()
        val backup =
            object : BackupRepository by fake {
                override suspend fun disconnect() {
                    calls++
                    done.await()
                }
            }
        val viewModel = BackupViewModel(backup, FakeRestoreRepository())
        var closed = 0
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.disconnected.collect { closed++ } }

        viewModel.disconnect()
        advanceUntilIdle()
        assertEquals(true, viewModel.disconnecting.value)
        // 도는 동안 다시 확인해도 한 번만 끊고 한 번만 닫음
        viewModel.disconnect()
        advanceUntilIdle()
        assertEquals(0, closed)
        done.complete(Unit)
        advanceUntilIdle()

        assertEquals(1, calls)
        assertEquals(1, closed)
    }

    @Test
    fun a_failed_disconnect_keeps_the_screen_and_can_be_tried_again() = runTest(dispatcher) {
        val fake = FakeBackupRepository()
        var calls = 0
        val backup =
            object : BackupRepository by fake {
                override suspend fun disconnect() {
                    calls++
                    throw IllegalStateException("저장 실패")
                }
            }
        val viewModel = BackupViewModel(backup, FakeRestoreRepository())
        var closed = 0
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.disconnected.collect { closed++ } }

        viewModel.disconnect()
        advanceUntilIdle()
        assertEquals(false, viewModel.disconnecting.value)
        viewModel.disconnect()
        advanceUntilIdle()

        assertEquals(0, closed)
        assertEquals(2, calls)
    }
}
