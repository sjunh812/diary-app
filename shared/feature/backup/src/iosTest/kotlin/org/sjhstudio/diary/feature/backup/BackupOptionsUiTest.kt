package org.sjhstudio.diary.feature.backup

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.BackupConnection
import org.sjhstudio.diary.core.model.BackupStatus
import org.sjhstudio.diary.feature.backup.resources.Res
import org.sjhstudio.diary.feature.backup.resources.backup_disconnect

/** 백업 설정의 구글 계정 줄 */
@OptIn(ExperimentalTestApi::class)
class BackupOptionsUiTest {
    private fun runScreen(connection: BackupConnection, onChange: () -> Unit) = runComposeUiTest {
        setContent {
            DiaryTheme(darkTheme = false) {
                BackupOptionsScreen(BackupStatus(connection), onChangeAccount = onChange, onPhotosOnCellular = {
                }, onDisconnect = {}, onBack = {})
            }
        }
        onNodeWithText(EMAIL, useUnmergedTree = true).assertExists()
        onNodeWithText(EMAIL).assertHasClickAction().performClick()
    }

    @Test
    fun tapping_the_account_asks_for_another_account() {
        var changes = 0
        runScreen(BackupConnection.Connected(EMAIL)) { changes++ }
        assertEquals(1, changes)
    }

    /** 연결이 끊겨도 어느 계정이었는지 보이고 바꿀 수 있음 */
    @Test
    fun the_account_stays_visible_while_reconnect_is_needed() {
        var changes = 0
        runScreen(BackupConnection.NeedsReconnect(EMAIL)) { changes++ }
        assertEquals(1, changes)
    }

    /** 계정을 바꾸거나 끊는 동안에는 계정 줄을 눌러도 다시 묻지 않음 */
    @Test
    fun the_account_row_waits_while_busy() = runComposeUiTest {
        var changes = 0
        setContent {
            DiaryTheme(darkTheme = false) {
                BackupOptionsScreen(
                    BackupStatus(BackupConnection.Connected(EMAIL)),
                    onChangeAccount = { changes++ },
                    onPhotosOnCellular = {},
                    onDisconnect = {},
                    onBack = {},
                    accountBusy = true
                )
            }
        }
        onNodeWithText(EMAIL).performClick()
        assertEquals(0, changes)
    }

    /** 계정 작업 중에는 [연결 해제]를 눌러도 확인 창이 뜨지 않음 */
    @Test
    fun the_disconnect_row_waits_while_busy() = runComposeUiTest {
        var disconnects = 0
        setContent {
            DiaryTheme(darkTheme = false) {
                BackupOptionsScreen(
                    BackupStatus(BackupConnection.Connected(EMAIL)),
                    onChangeAccount = {},
                    onPhotosOnCellular = {},
                    onDisconnect = { disconnects++ },
                    onBack = {},
                    accountBusy = true
                )
            }
        }
        val disconnect = runBlocking { getString(Res.string.backup_disconnect) }
        onAllNodesWithText(disconnect)[0].performClick()
        assertEquals(1, onAllNodesWithText(disconnect).fetchSemanticsNodes().size)
        assertEquals(0, disconnects)
    }

    private companion object {
        const val EMAIL = "diary@gmail.com"
    }
}
