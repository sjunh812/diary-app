package org.sjhstudio.diary.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.currentDate

private val DAYS_HEIGHT = 240.dp

@OptIn(ExperimentalTestApi::class)
class DiaryMonthPickerTest {
    @Test
    fun title_swaps_the_days_for_the_wheel_and_back() = runComposeUiTest {
        setContent {
            DiaryTheme(darkTheme = false) { DiaryMonthPicker(YearMonth(2026, 7), {}) { BasicText("days") } }
        }
        onNodeWithText("days").assertExists()
        onAllNodes(hasClickAction()).assertCountEquals(3)

        // 화살표 둘 사이의 가운데가 제목
        onAllNodes(hasClickAction())[1].performClick()
        onAllNodesWithText("days").assertCountEquals(0)
        onAllNodes(hasClickAction()).assertCountEquals(1)

        onAllNodes(hasClickAction())[0].performClick()
        onNodeWithText("days").assertExists()
    }

    @Test
    fun swiping_the_days_moves_one_month_and_stops_at_the_last() = runComposeUiTest {
        var month by mutableStateOf(YearMonth(2026, 7))
        setContent {
            DiaryTheme(darkTheme = false) {
                DiaryMonthPicker(month, { month = it }, last = YearMonth(2026, 8)) {
                    BasicText("days ${it.month.number}", Modifier.fillMaxWidth().height(DAYS_HEIGHT))
                }
            }
        }
        onRoot().performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(YearMonth(2026, 8), month)
        // 끝 달에서는 더 넘어가지 않음
        onRoot().performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(YearMonth(2026, 8), month)
        onRoot().performTouchInput { swipeRight() }
        waitForIdle()
        assertEquals(YearMonth(2026, 7), month)
    }

    /** 연 휠도 화살표·밀기와 같은 끝까지 감. 올해에서 막혀 내년으로 못 가던 문제 */
    @Test
    fun the_year_wheel_reaches_next_year() = runComposeUiTest {
        val thisYear = currentDate().year
        var month by mutableStateOf(YearMonth(thisYear, 12))
        setContent {
            DiaryTheme(darkTheme = false) { DiaryMonthPicker(month, { month = it }) { BasicText("days") } }
        }
        onAllNodes(hasClickAction())[1].performClick()

        // 기기 언어와 상관없이 올해를 보이는 열이 연 휠, 동작은 [이전, 다음] 순서
        val yearColumn =
            onNode(
                SemanticsMatcher("year column") {
                    it.config.getOrNull(SemanticsProperties.StateDescription)?.contains("$thisYear") ==
                        true
                }
            )
        val next = yearColumn.fetchSemanticsNode().config[SemanticsActions.CustomActions][1]
        runOnIdle { next.action() }
        waitForIdle()

        assertEquals(YearMonth(thisYear + 1, 12), month)
    }
}
