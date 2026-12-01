package org.sjhstudio.diary.core.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.ContextTip
import org.sjhstudio.diary.core.model.ListPreferences
import org.sjhstudio.diary.core.model.ListStyle
import org.sjhstudio.diary.core.model.PreviewLength
import org.sjhstudio.diary.core.testing.FakeContextTips
import org.sjhstudio.diary.core.testing.FakeSettingsRepository

// 목록 모양·본문 길이를 직접 바꿨거나 복원으로 바뀌었으면 그 팁을 다시 띄우지 않음
class ListTipRuleTest {
    @Test
    fun starting_with_the_saved_style_keeps_the_tip() = runTest {
        val settings = FakeSettingsRepository(AppSettings(list = ListPreferences(listStyle = ListStyle.CARD)))
        val tips = FakeContextTips()
        backgroundScope.launch { ListTipRule(settings, tips).watch() }
        runCurrent()

        assertEquals(emptyList(), tips.done)
    }

    /** 복원으로 카드형이 된 뒤 설정에서 피드로 바꾼 경우. 지금 피드여도 팁이 다시 뜨지 않음 */
    @Test
    fun changing_the_style_ends_the_tip_even_back_to_feed() = runTest {
        val settings = FakeSettingsRepository()
        val tips = FakeContextTips()
        backgroundScope.launch { ListTipRule(settings, tips).watch() }
        runCurrent()

        settings.setListStyle(ListStyle.CARD)
        runCurrent()
        settings.setListStyle(ListStyle.FEED)
        runCurrent()

        assertEquals(ListStyle.FEED, settings.settings.value.list.listStyle)
        assertEquals(true, ContextTip.HOME_LIST_STYLE in tips.done)
    }

    /** 피드를 담은 백업을 피드인 기기에 복원하면 아무것도 바뀌지 않아 팁이 남음 */
    @Test
    fun restoring_the_same_style_keeps_the_tip() = runTest {
        val settings = FakeSettingsRepository()
        val tips = FakeContextTips()
        backgroundScope.launch { ListTipRule(settings, tips).watch() }
        runCurrent()

        settings.setListStyle(ListStyle.FEED)
        runCurrent()

        assertEquals(emptyList(), tips.done)
    }

    /** 전체로 바꿨다가 5줄로 돌아와도 전체 보기 팁이 다시 뜨지 않음 */
    @Test
    fun changing_the_preview_length_ends_the_full_preview_tips_even_back_to_lines() = runTest {
        val settings = FakeSettingsRepository()
        val tips = FakeContextTips()
        backgroundScope.launch { ListTipRule(settings, tips).watch() }
        runCurrent()

        settings.setPreviewLength(PreviewLength.FULL)
        runCurrent()
        settings.setPreviewLength(PreviewLength.FIVE_LINES)
        runCurrent()

        assertEquals(true, ContextTip.HOME_FULL_PREVIEW in tips.done)
        assertEquals(true, ContextTip.HOME_FULL_PREVIEW_KEPT in tips.done)
        assertEquals(false, ContextTip.HOME_LIST_STYLE in tips.done)
    }

    /** 옛 설정 이음이 스스로 전체로 바꾼 것은 고른 것이 아니라 "예전처럼 전체" 팁이 남음 */
    @Test
    fun an_automatic_full_preview_keeps_the_tips() = runTest {
        val settings = FakeSettingsRepository()
        val tips = FakeContextTips()
        backgroundScope.launch { ListTipRule(settings, tips).watch() }
        runCurrent()

        settings.setPreviewLength(PreviewLength.FULL, chosen = false)
        runCurrent()

        assertEquals(emptyList(), tips.done)
    }

    /** 이번 판 전에 길이를 골라 둔 사람도 열 때 팁을 끝냄 */
    @Test
    fun a_length_chosen_before_ends_the_tips_on_start() = runTest {
        val settings =
            FakeSettingsRepository(AppSettings(list = ListPreferences(previewLength = PreviewLength.FIVE_LINES, previewChosen = true)))
        val tips = FakeContextTips()
        backgroundScope.launch { ListTipRule(settings, tips).watch() }
        runCurrent()

        assertEquals(true, ContextTip.HOME_FULL_PREVIEW in tips.done)
    }
}
