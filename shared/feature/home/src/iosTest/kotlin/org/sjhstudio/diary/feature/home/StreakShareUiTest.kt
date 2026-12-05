package org.sjhstudio.diary.feature.home

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.testing.FakeShareRewards
import org.sjhstudio.diary.core.testing.FakeStreakRepository
import org.sjhstudio.diary.feature.home.resources.Res
import org.sjhstudio.diary.feature.home.resources.streak_share_button
import org.sjhstudio.diary.feature.home.resources.streak_share_remove_ads
import org.sjhstudio.diary.feature.home.resources.streak_share_reward_title
import org.sjhstudio.diary.feature.home.resources.streak_share_reward_watch

// 공유 화면 [공유하기]: 무료는 광고 안내 시트, 광고 없는 사용자는 바로 공유
@OptIn(ExperimentalTestApi::class)
class StreakShareUiTest {
    private val streaks = FakeStreakRepository(streak = Streak(7, true, LocalDate(2026, 11, 29), 7, 7, false))

    private class Words {
        var button = ""
        var title = ""
        var watch = ""
        var remove = ""
    }

    private fun ComposeUiTest.show(rewards: FakeShareRewards, onShared: () -> Unit): Words {
        val words = Words()
        val viewModel = StreakShareViewModel(StreakShareTarget(7), streaks, rewards)
        setContent {
            words.button = stringResource(Res.string.streak_share_button)
            words.title = stringResource(Res.string.streak_share_reward_title)
            words.watch = stringResource(Res.string.streak_share_reward_watch)
            words.remove = stringResource(Res.string.streak_share_remove_ads)
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(viewModel) { viewModel.shares.collect { onShared() } }
            DiaryTheme(darkTheme = false) {
                StreakShareScreen(
                    state = state,
                    layer = rememberGraphicsLayer(),
                    onBack = {},
                    onBackground = viewModel::pickBackground,
                    onRatio = viewModel::pickRatio,
                    onShare = viewModel::share,
                    onCancelReward = viewModel::cancelReward,
                    onWatch = viewModel::watch,
                    onRemoveAds = viewModel::removeAds
                )
            }
        }
        waitForIdle()
        return words
    }

    @Test
    fun free_user_sees_the_reward_sheet_then_shares_after_the_ad() = runComposeUiTest {
        var shared = 0
        val words = show(FakeShareRewards()) { shared++ }
        onNode(hasText(words.button) and hasClickAction()).performClick()
        waitForIdle()
        onNode(hasText(words.title)).assertExists()
        onNode(hasText(words.remove)).assertExists()
        assertEquals(0, shared)
        onNode(hasText(words.watch)).performClick()
        waitForIdle()
        assertEquals(1, shared)
    }

    @Test
    fun ad_free_user_shares_directly() = runComposeUiTest {
        var shared = 0
        val words = show(FakeShareRewards(freeUser = false)) { shared++ }
        onNode(hasText(words.button) and hasClickAction()).performClick()
        waitForIdle()
        onNode(hasText(words.title)).assertDoesNotExist()
        assertEquals(1, shared)
    }
}
