package org.sjhstudio.diary.feature.welcome.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.feature.welcome.FeatureIntroSheet

@Preview(name = "새 기능 안내 · 기분 테마", locale = "ko")
@Composable
private fun MoodThemesLight() = DiaryTheme(darkTheme = false) { FeatureIntroSheet(FeatureIntro.MOOD_THEMES, {}, {}) }

@Preview(name = "새 기능 안내 · 기분 테마 · 다크", locale = "ko")
@Composable
private fun MoodThemesDark() = DiaryTheme(darkTheme = true) { FeatureIntroSheet(FeatureIntro.MOOD_THEMES, {}, {}) }

@Preview(name = "새 기능 안내 · 큰 글자", locale = "ko", fontScale = 2f)
@Composable
private fun MoodThemesLargeText() = DiaryTheme(darkTheme = false) { FeatureIntroSheet(FeatureIntro.MOOD_THEMES, {}, {}) }

@Preview(name = "새 기능 안내 · 태블릿", locale = "ko", widthDp = 1194, heightDp = 834)
@Composable
private fun MoodThemesTablet() = DiaryTheme(darkTheme = false) { FeatureIntroSheet(FeatureIntro.MOOD_THEMES, {}, {}) }
