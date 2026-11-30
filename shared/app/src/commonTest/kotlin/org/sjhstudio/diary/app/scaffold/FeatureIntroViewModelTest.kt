package org.sjhstudio.diary.app.scaffold

import androidx.datastore.preferences.core.emptyPreferences
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.sjhstudio.diary.core.data.DefaultWelcomeRepository
import org.sjhstudio.diary.core.data.FeatureIntros
import org.sjhstudio.diary.core.datastore.WelcomeStore
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.MoodLook
import org.sjhstudio.diary.core.model.MoodTheme
import org.sjhstudio.diary.core.testing.InMemoryDataStore

// 새 기능 안내: 실행마다 한 번, 띄우는 순간 본 것으로 적고 통계는 id와 결과만
@OptIn(ExperimentalCoroutinesApi::class)
class FeatureIntroViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val store = WelcomeStore(InMemoryDataStore(emptyPreferences()))
    private val logged = mutableListOf<Pair<String, Map<String, String>>>()
    private val settings = MutableStateFlow(AppSettings())

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.welcome() = DefaultWelcomeRepository(store, backgroundScope) { null }

    private suspend fun TestScope.model(): FeatureIntroViewModel {
        val welcome = welcome()
        val intros = FeatureIntros(store, { welcome.walkedThrough }, settings)
        val model = FeatureIntroViewModel(intros) { event, params -> logged += event to params }
        advanceUntilIdle()
        return model
    }

    private suspend fun TestScope.existingUser() = welcome().onboardingFinished()

    @Test
    fun showing_records_it_once_even_if_asked_again() = runTest(dispatcher) {
        existingUser()
        val model = model()
        assertEquals(IntroState.Due(FeatureIntro.MOOD_THEMES), model.state.value)

        model.show()
        model.show()
        advanceUntilIdle()

        assertEquals(IntroState.Showing(FeatureIntro.MOOD_THEMES), model.state.value)
        assertEquals(setOf("mood_themes"), store.current().introsSeen)
        assertEquals(listOf("feature_intro" to mapOf("intro" to "mood_themes", "action" to "shown")), logged)
    }

    /** 안내를 고른 뒤 홈에 오기 전에 설정에서 테마를 바꿈 */
    @Test
    fun someone_who_starts_using_the_feature_before_it_shows_never_sees_it() = runTest(dispatcher) {
        existingUser()
        val model = model()
        settings.value = AppSettings(moodLook = MoodLook(themeId = MoodTheme.CLAY.id))
        advanceUntilIdle()

        model.show()

        assertNull(model.state.value)
        assertEquals(emptyList(), logged)
        assertNull(model().state.value)
    }

    @Test
    fun opening_closes_the_sheet_and_reports_it() = runTest(dispatcher) {
        existingUser()
        val model = model()
        model.show()
        advanceUntilIdle()

        model.opened()

        assertNull(model.state.value)
        assertEquals(mapOf("intro" to "mood_themes", "action" to "open"), logged.last().second)
    }

    @Test
    fun dismissing_before_it_shows_does_nothing() = runTest(dispatcher) {
        existingUser()
        val model = model()

        model.dismissed()

        assertEquals(IntroState.Due(FeatureIntro.MOOD_THEMES), model.state.value)
        assertEquals(emptyList(), logged)
    }

    /** 시트가 뜬 채 알림으로 쓰기 화면이 앞에 옴 */
    @Test
    fun hiding_for_another_screen_shows_it_again_without_counting_twice() = runTest(dispatcher) {
        existingUser()
        val model = model()
        model.show()
        advanceUntilIdle()

        model.hide()
        assertEquals(IntroState.Due(FeatureIntro.MOOD_THEMES, counted = true), model.state.value)
        model.show()
        advanceUntilIdle()

        assertEquals(IntroState.Showing(FeatureIntro.MOOD_THEMES), model.state.value)
        assertEquals(1, logged.count { it.second["action"] == "shown" })
        assertEquals(0, logged.count { it.second["action"] == "dismiss" })
    }

    @Test
    fun the_next_run_has_nothing_after_it_was_shown() = runTest(dispatcher) {
        existingUser()
        model().apply {
            show()
            advanceUntilIdle()
            dismissed()
        }
        advanceUntilIdle()

        assertNull(model().state.value)
    }
}
