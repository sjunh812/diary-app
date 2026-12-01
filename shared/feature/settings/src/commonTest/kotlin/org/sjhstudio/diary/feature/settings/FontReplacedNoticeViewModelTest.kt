package org.sjhstudio.diary.feature.settings

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.DiaryFont
import org.sjhstudio.diary.core.testing.FakeSettingsRepository

// 옛 글꼴이 바뀌었다는 안내는 한 번만 띄움(docs/design.md 일기 본문 글꼴)
@OptIn(ExperimentalCoroutinesApi::class)
class FontReplacedNoticeViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun kotlinx.coroutines.test.TestScope.notices(viewModel: FontReplacedNoticeViewModel): MutableList<DiaryFont> {
        val seen = mutableListOf<DiaryFont>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.notice.collect { seen += it } }
        return seen
    }

    @Test
    fun replaced_font_is_told_once() = runTest(dispatcher) {
        val settings = FakeSettingsRepository(AppSettings(font = DiaryFont.CHANGWON_ROUND, fontReplacedFrom = "교보손글씨체"))
        val viewModel = FontReplacedNoticeViewModel(settings)
        val seen = notices(viewModel)
        advanceUntilIdle()

        assertEquals(listOf(DiaryFont.CHANGWON_ROUND), seen)
        assertNull(settings.settings.value.fontReplacedFrom)
    }

    @Test
    fun nothing_to_tell_when_the_font_was_kept() = runTest(dispatcher) {
        val viewModel = FontReplacedNoticeViewModel(FakeSettingsRepository(AppSettings(font = DiaryFont.NANUM_CHEER)))
        val seen = notices(viewModel)
        advanceUntilIdle()

        assertEquals(emptyList(), seen)
    }

    /** 공간이 꽉 차 표시를 지우지 못해도 앱이 꺼지지 않고 안내는 한 번 뜸 */
    @Test
    fun a_failed_clear_does_not_crash() = runTest(dispatcher) {
        val fake = FakeSettingsRepository(AppSettings(font = DiaryFont.CHANGWON_ROUND, fontReplacedFrom = "교보손글씨체"))
        val settings =
            object : SettingsRepository by fake {
                override suspend fun clearFontReplacedNotice(): Unit = throw IllegalStateException("공간 부족")
            }
        val viewModel = FontReplacedNoticeViewModel(settings)
        val seen = notices(viewModel)
        advanceUntilIdle()

        assertEquals(listOf(DiaryFont.CHANGWON_ROUND), seen)
    }
}
