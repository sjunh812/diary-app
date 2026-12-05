package org.sjhstudio.diary.feature.home

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.testing.FakeShareRewards
import org.sjhstudio.diary.core.testing.FakeStreakRepository
import org.sjhstudio.diary.core.ui.streak.ShareRatio

// 무료 사용자만 공유 앞에 광고. 광고 없는 사용자와 광고를 못 받은 때는 바로 공유
@OptIn(ExperimentalCoroutinesApi::class)
class StreakShareViewModelTest {
    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private val start = LocalDate(2026, 11, 29)
    private val art = StreakArt.Days(List(7) { Mood.GOOD })
    private val streaks = FakeStreakRepository(streak = Streak(7, true, start, 7, 7, false), art = art)
    private val rewards = FakeShareRewards()

    /** 화면처럼 공유 창을 연 뒤 알림. [opens]가 거짓이면 창을 여는 중에 머묾 */
    private fun TestScope.model(
        target: StreakShareTarget = StreakShareTarget(7),
        opens: Boolean = true
    ): Pair<StreakShareViewModel, MutableList<Unit>> {
        val viewModel = StreakShareViewModel(target, streaks, rewards)
        val shared = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.shares.collect {
                shared += it
                if (opens) viewModel.shareOpened()
            }
        }
        return viewModel to shared
    }

    /** 공유 창을 여는 동안 다시 눌러도 한 번. 연 뒤에는 다시 공유 */
    @Test
    fun tapping_again_while_opening_shares_once() = runTest {
        rewards.freeUser = false
        val (viewModel, shared) = model(opens = false)
        viewModel.share()
        viewModel.share()
        assertEquals(1, shared.size)
        assertTrue(viewModel.state.value.sharing)

        viewModel.shareOpened()
        viewModel.share()
        assertEquals(2, shared.size)
    }

    /** 기록 시트에서 오면 지금 연속의 첫날로 그림을 읽음 */
    @Test
    fun current_streak_reads_its_start_and_art() = runTest {
        val (viewModel, _) = model()
        assertEquals(Anniversary.StreakDays(7, start), viewModel.state.value.anniversary)
        assertEquals(art, viewModel.state.value.art)
    }

    @Test
    fun written_days_share_written_anniversary() = runTest {
        val (viewModel, _) = model(StreakShareTarget(1000, written = true))
        assertEquals(Anniversary.WrittenDays(1000), viewModel.state.value.anniversary)
    }

    @Test
    fun picks_background_and_ratio() = runTest {
        val (viewModel, _) = model()
        viewModel.pickBackground(DiaryShareBackground.Night)
        viewModel.pickRatio(ShareRatio.Square)
        assertEquals(DiaryShareBackground.Night, viewModel.state.value.background)
        assertEquals(ShareRatio.Square, viewModel.state.value.ratio)
    }

    /** 무료: 누르면 안내 시트, 끝까지 보면 공유. 다시 누르면 광고 없이 */
    @Test
    fun free_user_watches_once_then_shares_again_without_ads() = runTest {
        val (viewModel, shared) = model()
        viewModel.share()
        assertTrue(viewModel.state.value.rewardSheet)
        assertTrue(shared.isEmpty())

        viewModel.watch()
        assertFalse(viewModel.state.value.rewardSheet)
        assertEquals(1, shared.size)

        viewModel.share()
        assertEquals(2, shared.size)
        assertEquals(1, rewards.loads)
    }

    @Test
    fun closing_the_ad_early_does_not_share() = runTest {
        rewards.earns = false
        val (viewModel, shared) = model()
        viewModel.share()
        viewModel.watch()
        assertTrue(shared.isEmpty())
        assertFalse(viewModel.state.value.rewardSheet)
    }

    @Test
    fun cancel_closes_the_sheet_without_sharing() = runTest {
        val (viewModel, shared) = model()
        viewModel.share()
        viewModel.cancelReward()
        assertFalse(viewModel.state.value.rewardSheet)
        assertTrue(shared.isEmpty())
        assertEquals(0, rewards.watched)
    }

    @Test
    fun ad_free_user_shares_right_away() = runTest {
        rewards.freeUser = false
        val (viewModel, shared) = model()
        viewModel.share()
        assertFalse(viewModel.state.value.rewardSheet)
        assertEquals(1, shared.size)
    }

    /** 오프라인·채울 광고 없음 */
    @Test
    fun no_ad_shares_without_the_sheet() = runTest {
        rewards.available = false
        val (viewModel, shared) = model()
        viewModel.share()
        assertFalse(viewModel.state.value.rewardSheet)
        assertEquals(1, shared.size)
    }

    /** "광고 없애기": 안내 시트를 내리고 광고 제거 시트. 사면 바로 공유, 취소면 머묾 */
    @Test
    fun remove_ads_then_buying_shares() = runTest {
        val (viewModel, shared) = model()
        viewModel.share()
        viewModel.removeAds()
        assertFalse(viewModel.state.value.rewardSheet)
        assertTrue(viewModel.state.value.adFreeSheet)

        rewards.freeUser = false
        viewModel.adFreeClosed()
        assertFalse(viewModel.state.value.adFreeSheet)
        assertEquals(1, shared.size)
    }

    @Test
    fun remove_ads_then_cancel_stays() = runTest {
        val (viewModel, shared) = model()
        viewModel.pickBackground(DiaryShareBackground.Sage)
        viewModel.share()
        viewModel.removeAds()
        viewModel.adFreeClosed()
        assertTrue(shared.isEmpty())
        assertEquals(DiaryShareBackground.Sage, viewModel.state.value.background)
    }
}
