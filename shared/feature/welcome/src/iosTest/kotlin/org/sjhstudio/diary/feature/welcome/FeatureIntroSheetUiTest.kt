package org.sjhstudio.diary.feature.welcome

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import kotlin.test.Test
import kotlin.test.assertEquals
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.feature.welcome.resources.Res
import org.sjhstudio.diary.feature.welcome.resources.intro_close
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_open
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_point_themes

// 새 기능 안내 시트: 두 버튼이 제 일을 하고, 큰 글자에서도 버튼까지 닿음
@OptIn(ExperimentalTestApi::class)
class FeatureIntroSheetUiTest {
    @Test
    fun the_main_button_opens_the_feature_and_close_dismisses() = runComposeUiTest {
        var open = ""
        var close = ""
        var opened = 0
        var dismissed = 0
        setContent {
            open = stringResource(Res.string.intro_mood_open)
            close = stringResource(Res.string.intro_close)
            DiaryTheme(darkTheme = false) { FeatureIntroSheet(FeatureIntro.MOOD_THEMES, { opened++ }, { dismissed++ }) }
        }

        onNode(hasText(open)).performScrollTo().performClick()
        onNode(hasText(close)).performScrollTo().performClick()
        waitForIdle()

        assertEquals(1, opened)
        assertEquals(1, dismissed)
    }

    @Test
    fun the_largest_text_still_reaches_every_line_and_button() = runComposeUiTest {
        var point = ""
        var open = ""
        setContent {
            point = stringResource(Res.string.intro_mood_point_themes)
            open = stringResource(Res.string.intro_mood_open)
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                DiaryTheme(darkTheme = false) { FeatureIntroSheet(FeatureIntro.MOOD_THEMES, {}, {}) }
            }
        }

        onNode(hasText(point)).performScrollTo().assertIsDisplayed()
        onNode(hasText(open)).performScrollTo().assertIsDisplayed()
    }
}
