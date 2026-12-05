package org.sjhstudio.diary.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.uikit.LocalUIViewController
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.sjhstudio.diary.core.data.diary.EntryRepository
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.EntryRow
import org.sjhstudio.diary.core.model.PreviewMode
import org.sjhstudio.diary.core.platform.FontInstallState
import org.sjhstudio.diary.core.platform.FontInstaller
import org.sjhstudio.diary.core.testing.FakeContextTips
import org.sjhstudio.diary.core.testing.FakeEntryRepository
import org.sjhstudio.diary.core.testing.FakePlanRepository
import org.sjhstudio.diary.core.testing.FakeSettingsRepository
import org.sjhstudio.diary.core.testing.FakeStreakRepository
import org.sjhstudio.diary.core.testing.fakeEntryRow
import org.sjhstudio.diary.feature.home.resources.Res
import org.sjhstudio.diary.feature.home.resources.home_empty_title
import org.sjhstudio.diary.feature.home.resources.home_favorites_empty
import org.sjhstudio.diary.feature.home.resources.home_favorites_only
import org.sjhstudio.diary.feature.home.resources.home_favorites_show_all
import platform.UIKit.UIViewController

private object NoFilterFonts : FontInstaller {
    override fun installedPath(id: String): String? = null

    override fun install(id: String) = emptyFlow<FontInstallState>()
}

/** 즐겨찾기는 없고 일기는 있음. 전체 목록은 [allOpen]이 열릴 때까지 읽기를 마치지 못함 */
private class GatedEntries(private val rows: List<EntryRow>) : EntryRepository by FakeEntryRepository(rows = rows) {
    val reads = mutableListOf<Boolean>()
    val allOpen = MutableStateFlow(true)

    override fun timeline(favoritesOnly: Boolean, modes: Flow<PreviewMode>): Flow<PagingData<EntryRow>> = flow {
        reads += favoritesOnly
        if (!favoritesOnly) allOpen.first { it }
        emit(if (favoritesOnly) PagingData.empty() else PagingData.from(rows))
    }
}

// 즐겨찾기 거르기를 바꿔도 목록과 빈 화면 문구가 같은 필터를 따름
@OptIn(ExperimentalTestApi::class)
class HomeFilterUiTest {
    private val row = "전체 목록의 일기"

    private fun text(resource: StringResource) = runBlocking { getString(resource) }

    @AfterTest
    fun tearDown() = stopKoin()

    private fun ComposeUiTest.home(): GatedEntries {
        val entries = GatedEntries(listOf(fakeEntryRow("a", LocalDate(2026, 11, 1), row)))
        startKoin {
            modules(
                module {
                    viewModel {
                        HomeViewModel(
                            entries,
                            FakeSettingsRepository(),
                            NoFilterFonts,
                            FakePlanRepository(),
                            FakeContextTips(),
                            HomeMonths(entries, MainScope()),
                            FakeStreakRepository()
                        )
                    }
                }
            )
        }
        setContent {
            CompositionLocalProvider(LocalUIViewController provides UIViewController(null, null)) {
                DiaryTheme(darkTheme = false) {
                    Box(Modifier.size(400.dp, 800.dp)) { HomeRoute({}, {}, {}, {}, {}, selectedId = null) }
                }
            }
        }
        waitForIdle()
        return entries
    }

    private fun ComposeUiTest.toggleFavorites() {
        onNode(hasContentDescription(text(Res.string.home_favorites_only))).performClick()
        waitForIdle()
    }

    @Test
    fun opening_home_reads_the_list_once() = runComposeUiTest {
        val entries = home()

        onNode(hasText(row, substring = true)).assertExists()
        assertEquals(listOf(false), entries.reads)
    }

    @Test
    fun switching_back_keeps_the_old_empty_text_until_the_new_list_is_read() = runComposeUiTest {
        val entries = home()
        toggleFavorites()
        onNode(hasText(text(Res.string.home_favorites_empty))).assertExists()

        entries.allOpen.value = false
        toggleFavorites()

        // 전체 목록을 읽기 전에는 즐겨찾기 빈 목록이 남음. 그 목록에 "아직 쓴 일기가 없어요"를 붙이지 않음
        onNode(hasText(text(Res.string.home_empty_title))).assertDoesNotExist()
        onNode(hasText(text(Res.string.home_favorites_empty))).assertExists()

        entries.allOpen.value = true
        waitForIdle()

        onNode(hasText(row, substring = true)).assertExists()
        onNode(hasText(text(Res.string.home_favorites_empty))).assertDoesNotExist()
        assertEquals(listOf(false, true, false), entries.reads)
    }

    /** 새 목록을 읽는 사이 남은 즐겨찾기 빈 안내의 [모든 일기 보기]가 즐겨찾기로 되돌리지 않음 */
    @Test
    fun show_all_on_the_old_empty_list_stays_on_all() = runComposeUiTest {
        val entries = home()
        toggleFavorites()
        entries.allOpen.value = false
        toggleFavorites()

        onNode(hasText(text(Res.string.home_favorites_show_all))).performClick()
        waitForIdle()
        entries.allOpen.value = true
        waitForIdle()

        onNode(hasText(row, substring = true)).assertExists()
    }
}
