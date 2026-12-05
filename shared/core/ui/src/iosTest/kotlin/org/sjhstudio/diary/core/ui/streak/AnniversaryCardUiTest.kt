package org.sjhstudio.diary.core.ui.streak

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.ui.resources.Res
import org.sjhstudio.diary.core.ui.resources.anniversary_confirm
import org.sjhstudio.diary.core.ui.resources.anniversary_share
import org.sjhstudio.diary.core.ui.resources.anniversary_streak_title
import org.sjhstudio.diary.core.ui.resources.anniversary_week_line
import org.sjhstudio.diary.core.ui.resources.anniversary_written_line
import org.sjhstudio.diary.core.ui.resources.anniversary_written_title

// 기념일 카드: 제목·한 줄·[공유하기]·[확인]이 보이고 버튼이 각자 할 일을 부르는지
@OptIn(ExperimentalTestApi::class)
class AnniversaryCardUiTest {
    @Test
    fun week_card_shows_title_line_and_buttons() = runComposeUiTest {
        var shares = 0
        var confirms = 0
        var title = ""
        var line = ""
        var share = ""
        var confirm = ""
        setContent {
            title = pluralStringResource(Res.plurals.anniversary_streak_title, 7, "7")
            line = stringResource(Res.string.anniversary_week_line)
            share = stringResource(Res.string.anniversary_share)
            confirm = stringResource(Res.string.anniversary_confirm)
            DiaryTheme(darkTheme = false) {
                AnniversaryCardContent(
                    Anniversary.StreakDays(7, LocalDate(2026, 11, 29)),
                    StreakArt.Days(listOf(Mood.GOOD, null, Mood.SAD, Mood.GOOD, Mood.GOOD, null, Mood.CALM)),
                    onShare = { shares++ },
                    onConfirm = { confirms++ }
                )
            }
        }
        onNode(hasText(title)).assertExists()
        onNode(hasText(line)).assertExists()
        onNode(hasText(share)).performClick()
        onNode(hasText(confirm)).performClick()
        assertEquals(1, shares)
        assertEquals(1, confirms)
    }

    /** 그림을 못 읽어도 글과 버튼은 그대로 */
    @Test
    fun written_card_without_art_still_shows_words() = runComposeUiTest {
        var title = ""
        var line = ""
        setContent {
            title = pluralStringResource(Res.plurals.anniversary_written_title, 1000, "1,000")
            line = stringResource(Res.string.anniversary_written_line)
            DiaryTheme(darkTheme = false) {
                AnniversaryCardContent(Anniversary.WrittenDays(1000), art = null, onShare = {}, onConfirm = {})
            }
        }
        onNode(hasText(title)).assertExists()
        onNode(hasText(line)).assertExists()
    }
}
