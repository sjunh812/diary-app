package org.sjhstudio.diary.core.data

import androidx.datastore.preferences.core.emptyPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.datastore.WelcomeStore
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.MoodLook
import org.sjhstudio.diary.core.model.MoodTheme
import org.sjhstudio.diary.core.testing.InMemoryDataStore

// 업데이트 뒤 한 번 띄우는 새 기능 안내(스펙 014)
class FeatureIntroTest {
    private val store = WelcomeStore(InMemoryDataStore(emptyPreferences()))

    private fun TestScope.welcome() = DefaultWelcomeRepository(store, this) { null }

    /** 실행 하나. [welcome]은 그 실행의 시작 흐름 */
    private fun TestScope.repository(known: Boolean = false, welcome: WelcomeRepository = welcome()) = FeatureIntros(store, {
        welcome.walkedThrough
    }, flowOf(AppSettings(moodLook = MoodLook(themeId = if (known) MoodTheme.DOT.id else null))))

    /** 전부터 쓰던 사람: 온보딩을 지난 실행에 마침 */
    private suspend fun TestScope.existingUser() = welcome().onboardingFinished()

    @Test
    fun an_existing_user_gets_the_newest_intro_once() = runTest {
        existingUser()
        val run = repository()

        assertEquals(FeatureIntro.MOOD_THEMES, run.due())
        run.shown(FeatureIntro.MOOD_THEMES)

        assertNull(repository().due())
    }

    @Test
    fun the_run_that_walked_through_the_onboarding_waits_for_the_next_run() = runTest {
        val first = welcome()
        first.onboardingFinished()

        assertNull(repository(welcome = first).due())
        assertEquals(FeatureIntro.MOOD_THEMES, repository().due())
    }

    @Test
    fun the_letter_alone_also_holds_the_intro_until_the_next_run() = runTest {
        val first = welcome()
        first.letterRead()

        assertNull(repository(welcome = first).due())
    }

    @Test
    fun someone_already_using_the_feature_never_gets_it() = runTest {
        existingUser()

        assertNull(repository(known = true).due())
        // 나중에 기본 테마로 돌아가도 다시 알리지 않음
        assertNull(repository(known = false).due())
    }

    @Test
    fun showing_an_intro_also_marks_older_ones_seen() = runTest {
        existingUser()
        repository().shown(FeatureIntro.entries.last())

        assertEquals(FeatureIntro.entries.map { it.id }.toSet(), store.current().introsSeen)
    }

    @Test
    fun only_a_changed_mood_theme_counts_as_known() {
        assertFalse(FeatureIntro.MOOD_THEMES.isKnown(AppSettings()))
        assertTrue(FeatureIntro.MOOD_THEMES.isKnown(AppSettings(moodLook = MoodLook(themeId = MoodTheme.DOT.id))))
    }
}
