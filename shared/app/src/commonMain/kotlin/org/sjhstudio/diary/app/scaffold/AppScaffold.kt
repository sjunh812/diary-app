package org.sjhstudio.diary.app.scaffold

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.LocalNavAnimatedContentScope
import androidx.navigation3.ui.NavDisplay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.app.ads.AdRemovalSheets
import org.sjhstudio.diary.app.ads.AdRemovalViewModel
import org.sjhstudio.diary.app.ads.AdShape
import org.sjhstudio.diary.app.ads.AdSlot
import org.sjhstudio.diary.app.ads.RewardNotSavedNotice
import org.sjhstudio.diary.app.navigation.AdvancedStatsKey
import org.sjhstudio.diary.app.navigation.BackupSettingsKey
import org.sjhstudio.diary.app.navigation.CalendarKey
import org.sjhstudio.diary.app.navigation.DetailPane
import org.sjhstudio.diary.app.navigation.EntryDetailKey
import org.sjhstudio.diary.app.navigation.FULL_SCREEN
import org.sjhstudio.diary.app.navigation.FileBackupKey
import org.sjhstudio.diary.app.navigation.FontSettingsKey
import org.sjhstudio.diary.app.navigation.FullScreenEntry
import org.sjhstudio.diary.app.navigation.HomeKey
import org.sjhstudio.diary.app.navigation.InsightKey
import org.sjhstudio.diary.app.navigation.ListDetailSceneStrategy
import org.sjhstudio.diary.app.navigation.ListPane
import org.sjhstudio.diary.app.navigation.ListStyleSettingsKey
import org.sjhstudio.diary.app.navigation.LocalInListDetail
import org.sjhstudio.diary.app.navigation.LocalRailWidth
import org.sjhstudio.diary.app.navigation.MoodThemeSettingsKey
import org.sjhstudio.diary.app.navigation.NoMotion
import org.sjhstudio.diary.app.navigation.OpenRequestedScreens
import org.sjhstudio.diary.app.navigation.PhotoViewerKey
import org.sjhstudio.diary.app.navigation.PlusKey
import org.sjhstudio.diary.app.navigation.ROOT_OF
import org.sjhstudio.diary.app.navigation.RestorePreviewKey
import org.sjhstudio.diary.app.navigation.RestoreProgressKey
import org.sjhstudio.diary.app.navigation.SETTINGS_LIST
import org.sjhstudio.diary.app.navigation.SearchKey
import org.sjhstudio.diary.app.navigation.SettingsKey
import org.sjhstudio.diary.app.navigation.StreakShareKey
import org.sjhstudio.diary.app.navigation.TABS
import org.sjhstudio.diary.app.navigation.TAB_ROOT
import org.sjhstudio.diary.app.navigation.TabNavigation
import org.sjhstudio.diary.app.navigation.TabScreen
import org.sjhstudio.diary.app.navigation.WriteConvenienceKey
import org.sjhstudio.diary.app.navigation.WriteKey
import org.sjhstudio.diary.app.navigation.coverTransition
import org.sjhstudio.diary.app.navigation.coversAll
import org.sjhstudio.diary.app.navigation.decoratedEntries
import org.sjhstudio.diary.app.navigation.dimmedAlpha
import org.sjhstudio.diary.app.navigation.isSwipe
import org.sjhstudio.diary.app.navigation.popTransition
import org.sjhstudio.diary.app.navigation.predictivePopTransition
import org.sjhstudio.diary.app.navigation.pushTransition
import org.sjhstudio.diary.app.navigation.rememberTabNavigation
import org.sjhstudio.diary.app.navigation.tabRoot
import org.sjhstudio.diary.app.navigation.uncoverTransition
import org.sjhstudio.diary.app.resources.Res
import org.sjhstudio.diary.app.resources.ad_close
import org.sjhstudio.diary.app.resources.ad_notice_body
import org.sjhstudio.diary.app.resources.ad_notice_ok
import org.sjhstudio.diary.app.resources.ad_notice_title
import org.sjhstudio.diary.app.resources.detail_pick_body
import org.sjhstudio.diary.app.resources.detail_pick_hint
import org.sjhstudio.diary.app.resources.detail_trashed
import org.sjhstudio.diary.app.resources.detail_trashed_undo
import org.sjhstudio.diary.app.resources.settings_pick_body
import org.sjhstudio.diary.app.resources.settings_pick_hint
import org.sjhstudio.diary.app.resources.tab_calendar
import org.sjhstudio.diary.app.resources.tab_home
import org.sjhstudio.diary.app.resources.tab_insight
import org.sjhstudio.diary.app.resources.tab_settings
import org.sjhstudio.diary.app.resources.write_draft_kept
import org.sjhstudio.diary.app.resources.write_failed
import org.sjhstudio.diary.app.resources.write_new
import org.sjhstudio.diary.app.resources.write_saved
import org.sjhstudio.diary.app.settings.settingsEntries
import org.sjhstudio.diary.core.designsystem.component.DiaryDialog
import org.sjhstudio.diary.core.designsystem.component.DiaryEmptyArea
import org.sjhstudio.diary.core.designsystem.component.DiaryEmptyState
import org.sjhstudio.diary.core.designsystem.component.DiaryNavItem
import org.sjhstudio.diary.core.designsystem.component.DiaryNavigationBar
import org.sjhstudio.diary.core.designsystem.component.DiaryNavigationRail
import org.sjhstudio.diary.core.designsystem.component.DiaryRailMinWidth
import org.sjhstudio.diary.core.designsystem.component.DiaryToastHost
import org.sjhstudio.diary.core.designsystem.component.DiaryToastResult
import org.sjhstudio.diary.core.designsystem.component.DiaryToastState
import org.sjhstudio.diary.core.designsystem.component.DiaryWriteButton
import org.sjhstudio.diary.core.designsystem.component.LocalTopBarBackHidden
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiaryMotion
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.model.DateRange
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.model.SearchFilter
import org.sjhstudio.diary.core.ui.DiaryDismissSlot
import org.sjhstudio.diary.core.ui.LocalTabReselect
import org.sjhstudio.diary.core.ui.WriteFailures
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.core.ui.streak.AnniversaryCard
import org.sjhstudio.diary.feature.backup.BackupAlertButton
import org.sjhstudio.diary.feature.backup.BackupFoundPrompt
import org.sjhstudio.diary.feature.backup.BackupNudgeCard
import org.sjhstudio.diary.feature.backup.BackupSkipNotice
import org.sjhstudio.diary.feature.backup.BackupStatusLine
import org.sjhstudio.diary.feature.backup.BundleStoppedNotice
import org.sjhstudio.diary.feature.backup.RestoreResultNotice
import org.sjhstudio.diary.feature.calendar.CalendarRoute
import org.sjhstudio.diary.feature.home.EntryDetailRoute
import org.sjhstudio.diary.feature.home.HomeRoute
import org.sjhstudio.diary.feature.home.PhotoViewerRoute
import org.sjhstudio.diary.feature.home.StreakShareRoute
import org.sjhstudio.diary.feature.home.StreakSheetRoute
import org.sjhstudio.diary.feature.insight.AdvancedStatsRoute
import org.sjhstudio.diary.feature.insight.InsightRoute
import org.sjhstudio.diary.feature.plus.AdFreeSheet
import org.sjhstudio.diary.feature.search.SearchRoute
import org.sjhstudio.diary.feature.settings.FontReplacedNotice
import org.sjhstudio.diary.feature.welcome.FeatureIntroSheet
import org.sjhstudio.diary.feature.write.WriteRoute
import org.sjhstudio.diary.feature.write.WriteTarget

/**
 * 앱 틀(contracts/app-shell.md, `docs/design.md` 넓은 화면)
 * 폭 600dp 미만은 하단 탭, 이상은 레일
 * 탭은 홈·달력·돌아보기·설정, 하단 탭은 탭의 맨 위 화면에서만 보임(Figma S6·G2)
 * 탭마다 화면을 따로 쌓아 옮겼다 와도 보던 자리 그대로
 * 쓰기 버튼은 홈·달력·돌아보기에 뜨고 레일에는 늘 있음. 일기가 없는 홈은 빈 상태의 버튼 하나만
 * 쓰기 화면은 탭과 레일 없이 전체 화면
 * 잠금·이전 관문은 이 바깥에 있어 뒤로 가기로 벗어날 수 없음
 */
@Composable
fun AppScaffold(startTab: TabScreen = HomeKey) {
    val nav = rememberTabNavigation(startTab)
    OpenRequestedScreens(koinInject(), nav)
    val items =
        listOf(
            DiaryNavItem(stringResource(Res.string.tab_home), DiaryIcons.TabHome, DiaryIcons.TabHomeSelected),
            DiaryNavItem(stringResource(Res.string.tab_calendar), DiaryIcons.TabCalendar, DiaryIcons.TabCalendarSelected),
            DiaryNavItem(stringResource(Res.string.tab_insight), DiaryIcons.TabInsight, DiaryIcons.TabInsightSelected),
            DiaryNavItem(stringResource(Res.string.tab_settings), DiaryIcons.TabSettings, DiaryIcons.TabSettingsSelected)
        )
    val selected = TABS.indexOf(nav.tab)
    val onSelect = { index: Int -> nav.selectTab(TABS[index]) }
    val onWrite: () -> Unit = { nav.push(WriteKey()) }
    val writeLabel = stringResource(Res.string.write_new)
    // 앱 틀 전체에 하나 두는 토스트. 글꼴 바뀜, 복원·백업 소식처럼 화면을 넘나드는 알림
    val toast = remember { DiaryToastState() }
    FontReplacedNotice(toast) { nav.openInTab(SettingsKey, FontSettingsKey) }
    // 쓰기, 쓰기 위 편의 기능, 사진 크게 보기, 결제는 전체 화면이라 탭과 레일을 덮음
    val writing = nav.top is WriteKey
    val fullScreen =
        writing || nav.top is WriteConvenienceKey || nav.top is PhotoViewerKey || nav.top is PlusKey || nav.top is StreakShareKey
    // 파일 불러오기는 일기를 지우지 않으니 다른 탭에 쌓인 화면(쓰던 일기 포함)을 비울 까닭 없음
    BundleStoppedNotice(toast) { nav.openInTab(SettingsKey, FileBackupKey) }
    BackupSkipNotice(toast)
    // 복원 중에 화면을 떠나도 결과를 다시 열 수 있게
    RestoreResultNotice(toast, onResultScreen = nav.top is RestoreProgressKey, quiet = fullScreen) {
        nav.push(RestoreProgressKey)
    }
    val shell = koinViewModel<AppShellViewModel>()
    val adRemoval = koinViewModel<AdRemovalViewModel>()
    RewardNotSavedNotice(adRemoval, toast)
    // 홈 칩과 저장 토스트가 함께 엶. 상세가 앞에 있어도 열려 앱 틀에 둠
    var streakSheet by rememberSaveable { mutableStateOf(false) }
    val actions = remember(shell, adRemoval) {
        ShellActions(shell.plan, shell.showAds, shell::screenShown, shell::saved, shell::restoreTrashed, adRemoval::open) {
            streakSheet = true
        }
    }
    AdRemovalSheets(adRemoval)
    FirstAdNotice(shell)
    StreakNewsHost(shell, toast) { streakSheet = true }
    if (streakSheet) {
        StreakSheetRoute(
            onShare = { days ->
                streakSheet = false
                nav.push(StreakShareKey(days))
            },
            onDismiss = { streakSheet = false }
        )
    }
    val card by shell.card.collectAsStateWithLifecycle()
    card?.let { shown ->
        AnniversaryCard(
            shown.anniversary,
            shown.art,
            onShare = {
                shell.cardClosed()
                nav.push(StreakShareKey.of(shown.anniversary))
            },
            onDismiss = shell::cardClosed
        )
    }
    val adNotice by shell.adNotice.collectAsStateWithLifecycle()
    val removalState by adRemoval.state.collectAsStateWithLifecycle()
    val homeTop by koinInject<HomeTopState>().top.collectAsStateWithLifecycle()
    // 새 기능 시트가 뜰 차례이거나 떠 있는 동안 홈 팁을 띄우지 않음. 시트 아래에서 팁이 "오늘 본 팁"으로 적히지 않게
    val introState by koinViewModel<FeatureIntroViewModel>().state.collectAsStateWithLifecycle()
    val introPending = introState != null
    val homeInFront = !fullScreen && nav.tab == HomeKey && nav.current.size <= 1
    val otherSheet = adNotice != AdNotice.None || !removalState.idle || card != null || streakSheet
    // 위젯·알림으로 쓰기부터 열었으면 홈으로 돌아올 때 뜸
    FeatureIntroHost(
        canShow =
            introCanShow(
                homeInFront = homeInFront,
                otherSheet = otherSheet,
                top = homeTop
            )
    ) { intro ->
        when (intro) {
            FeatureIntro.MOOD_THEMES -> nav.openInTab(SettingsKey, MoodThemeSettingsKey)
        }
    }
    // 광고를 볼 사람이 홈에 처음 오면 앱 추적 허용(iOS)을 물음. 새 기능 시트·광고 안내가 떠 있지 않을 때만
    val showAds by shell.showAds.collectAsStateWithLifecycle()
    val homeClear = homeInFront && !introPending && !otherSheet
    if (showAds && homeClear) LaunchedEffect(shell) { shell.homeReady() }
    // 저장 없이 닿은 기념일(미래 일기, 복원)은 홈을 열 때 카드
    if (homeClear) LaunchedEffect(shell) { shell.homeShown() }
    // 홈 쓰기 버튼은 일기 유무를 읽은 뒤 표시. 미리 두면 빈 홈에서 보였다 사라짐
    val hasEntries by shell.hasEntries.collectAsStateWithLifecycle()

    BoxWithConstraints(Modifier.fillMaxSize().background(DiaryTheme.colors.canvas)) {
        val wide = maxWidth >= DiaryRailMinWidth
        val twoPane = maxWidth >= DiaryWriteSize.twoPaneMin
        // 키 입력은 포커스가 있는 곳으로만 감. 앱을 막 열면 포커스가 없어 틀이 받아 둠
        val keyTarget = remember { FocusRequester() }
        val top = nav.top
        LaunchedEffect(top) {
            if (!writing && top !is SearchKey) keyTarget.requestFocus()
        }
        val shortcuts =
            Modifier.diaryShortcuts(
                onNewEntry = onWrite,
                onSearch = { if (!fullScreen && nav.current.none { it is SearchKey }) nav.push(SearchKey()) }
            ).focusRequester(keyTarget).focusTarget()
        // 화면 칸은 폭이 바뀌어도 같은 자리에 둠. 갈라 두면 접거나 돌릴 때 쓰던 화면이 새로 만들어짐
        // 레일과 탭 바는 위에 얹음. 쓰기로 넘어갈 때 사라져도 지난 화면이 밀리지 않음
        val density = LocalDensity.current
        var railWidth by remember { mutableStateOf(Dp.Hairline) }
        var barHeight by remember { mutableStateOf(Dp.Hairline) }
        val tabsShown = !wide && nav.current.size <= 1
        val barInset = if (tabsShown) barHeight else Dp.Hairline
        // 토스트가 떠 있는 동안 쓰기 버튼을 그 위로 올림. 토스트는 제자리에 뜨고 버튼은 가리지 않음
        var toastHeight by remember { mutableStateOf(Dp.Hairline) }
        val reduceMotion = rememberReduceMotion()
        // 탭을 바꾸면 화면을 새로 그려 탭 바도 새로 생김. 옮겨 그려 누름 효과가 도중에 끊기지 않게 함
        val barItems by rememberUpdatedState(items)
        val barSelect by rememberUpdatedState(onSelect)
        val bar = remember {
            movableContentOf { selected: Int ->
                val barDensity = LocalDensity.current
                Box(Modifier.onSizeChanged { barHeight = with(barDensity) { it.height.toDp() } }) {
                    DiaryNavigationBar(barItems, selected, barSelect)
                }
            }
        }
        // 토스트와 같은 때, 같은 곡선으로 움직임. 토스트가 사라질 때는 같이 짧게 내려옴
        val toastShown = toast.current != null
        val writeLift by animateDpAsState(
            if (toastShown) toastHeight + DiarySpacing.x2 else Dp.Hairline,
            when {
                reduceMotion -> tween(0)
                toastShown -> tween(DiaryMotion.QUICK_MILLIS, easing = DiaryMotion.decelerate)
                else -> tween(DiaryMotion.EXIT_MILLIS)
            }
        )
        Box(Modifier.fillMaxSize().then(shortcuts)) {
            CompositionLocalProvider(
                LocalRailWidth provides if (wide) railWidth else Dp.Hairline,
                LocalTabBarHeight provides if (wide) Dp.Hairline else barHeight,
                LocalTabReselect provides nav.reselected,
                LocalRootChrome provides
                    if (wide) {
                        null
                    } else {
                        { root ->
                            if (root != SettingsKey) {
                                // 홈은 일기가 있을 때만. 빈 홈은 가운데 [쓰기]가 맡음
                                // 앱을 켠 뒤 읽는 사이 생기면 튀어나오지 않고 커지며 나타남. 처음부터 알면 움직이지 않음
                                AnimatedVisibility(
                                    root != HomeKey || hasEntries == true,
                                    Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(end = LocalScreenGutter.current, bottom = DiarySpacing.x4 + barHeight)
                                        .offset { IntOffset(0, -writeLift.roundToPx()) },
                                    enter = writeButtonEnter,
                                    exit = writeButtonExit
                                ) {
                                    DiaryWriteButton(writeLabel, onWrite)
                                }
                            }
                            Box(Modifier.align(Alignment.BottomCenter)) {
                                bar(TABS.indexOf(root))
                            }
                        }
                    }
            ) {
                ContentWithToast(
                    nav,
                    toast,
                    twoPane,
                    onWrite,
                    actions,
                    Modifier.fillMaxSize(),
                    bottomInset = barInset,
                    onToastHeight = { toastHeight = it },
                    introPending = introPending,
                    rail =
                        if (wide) {
                            {
                                // 전체 화면이 덮은 동안은 화면 읽기와 키 이동에서 뺌
                                val covered =
                                    if (fullScreen) {
                                        Modifier.clearAndSetSemantics {}.focusProperties { canFocus = false }
                                    } else {
                                        Modifier
                                    }
                                Box(covered.onSizeChanged { railWidth = with(density) { it.width.toDp() } }) {
                                    DiaryNavigationRail(items, selected, onSelect, header = {
                                        DiaryWriteButton(writeLabel, onWrite, Modifier.padding(bottom = DiarySpacing.x8 + DiarySpacing.x1))
                                    })
                                }
                            }
                        } else {
                            null
                        }
                )
            }
        }
    }
}

/** 위에 얹은 탭 바의 높이. 탭 화면은 전환 중에도 이 높이만큼 비워 둠 */
private val LocalTabBarHeight = compositionLocalOf { Dp.Hairline }

/**
 * 탭 맨 위 화면은 탭 바 자리를, 전체 화면이 아니면 레일 자리를 비움
 * 쓰기처럼 전체를 쓰는 화면은 그대로 둠
 * 탭 바가 시스템 내비게이션 높이까지 맡으니 그만큼 다 쓴 것으로 알림
 * 안쪽 화면은 탭 바가 없는 넓은 화면에서만 시스템 내비게이션 높이를 비움
 */
private fun tabBarSpace(covers: MutableSet<Any>) = NavEntryDecorator<NavKey>(decorate = { entry ->
    val bottom = if (entry.metadata[TAB_ROOT] == true) LocalTabBarHeight.current else Dp.Hairline
    val fullScreen = entry.metadata[FULL_SCREEN] == true
    val start = if (fullScreen || LocalInListDetail.current) Dp.Hairline else LocalRailWidth.current
    if (fullScreen) {
        DisposableEffect(entry.contentKey) {
            covers += entry.contentKey
            onDispose { covers -= entry.contentKey }
        }
    }
    val chrome = LocalRootChrome.current
    val root = entry.metadata[ROOT_OF] as? TabScreen
    val colors = DiaryTheme.colors
    // 사라지는 화면은 터치 막음
    // 전환이 도는지가 아니라 이 화면이 나가는 쪽인지로 판단
    // 뒤로 밀다 되돌리면 전환 값이 끝나지 않고 남는 기기가 있음
    val moving = LocalNavAnimatedContentScope.current.transition.targetState != EnterExitState.Visible
    // 레일 자리는 비워 밑에 깐 레일이 보이게 함
    // 전체 화면은 레일까지 덮으니 그 자리를 누르거나 읽어도 레일에 닿지 않게 받아 둠
    Box(
        Modifier
            .fillMaxSize()
            .padding(start = start)
            .then(
                if (fullScreen) {
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope { while (true) awaitPointerEvent() }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        // 바탕이 빈 화면은 전환 중 뒤의 검은 바탕이 비쳐 바탕을 깖
        // 양옆 바깥 선은 전환 중에만 두 화면 사이에 보임(다크에서 두 화면 구분)
        Box(
            Modifier
                .fillMaxSize()
                .drawBehind {
                    val edge = Dp.Hairline.toPx().coerceAtLeast(1f)
                    drawRect(colors.line, topLeft = Offset(-edge, 0f), size = Size(edge, size.height))
                    drawRect(colors.line, topLeft = Offset(size.width, 0f), size = Size(edge, size.height))
                }.background(colors.canvas)
        ) {
            Box(Modifier.fillMaxSize().padding(bottom = bottom).consumeWindowInsets(PaddingValues(bottom = bottom))) {
                entry.Content()
            }
            if (root != null) chrome?.invoke(this, root)
            if (moving) {
                Box(
                    Modifier.matchParentSize().pointerInput(Unit) {
                        awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
                    }
                )
            }
        }
    }
})

/**
 * 탭 첫 화면이 함께 그리는 탭 바와 쓰기 버튼(폰)
 * 화면 위에 따로 얹으면 상세로 넘어갈 때 먼저 사라지거나 새 화면 위에 남음. 넓은 화면은 레일이라 null
 */
private val LocalRootChrome = compositionLocalOf<(@Composable BoxScope.(TabScreen) -> Unit)?> { null }

/** 앱 틀 화면 모델([AppShellViewModel], [AdRemovalViewModel])에서 화면에 넘기는 상태와 동작 */
@Immutable
private class ShellActions(
    val plan: StateFlow<Plan?>,
    val showAds: StateFlow<Boolean>,
    val onScreen: (NavKey) -> Unit,
    val onSaved: (entryId: String) -> Unit,
    val onRestore: (String) -> Unit,
    val onAdClose: () -> Unit,
    val onStreak: () -> Unit
)

/** 화면을 닫고 나서 앱 틀이 띄우는 알림 */
private enum class Message { Saved, DraftKept }

/** 토스트는 탭과 레일 위, 화면 아래쪽에 뜸(`docs/design.md` 토스트) */
@Composable
private fun ContentWithToast(
    nav: TabNavigation,
    toast: DiaryToastState,
    twoPane: Boolean,
    onWrite: () -> Unit,
    shell: ShellActions,
    modifier: Modifier,
    bottomInset: Dp = Dp.Hairline,
    onToastHeight: (Dp) -> Unit = {},
    introPending: Boolean = false,
    rail: (@Composable () -> Unit)? = null
) {
    Box(modifier) {
        val saved = stringResource(Res.string.write_saved)
        val draftKept = stringResource(Res.string.write_draft_kept)
        val trashed = stringResource(Res.string.detail_trashed)
        val undo = stringResource(Res.string.detail_trashed_undo)
        val scope = rememberCoroutineScope()
        val writeFailed = stringResource(Res.string.write_failed)
        LaunchedEffect(toast) { WriteFailures.events.collect { toast.show(writeFailed) } }
        Content(
            shell,
            nav,
            twoPane,
            onWrite,
            rail = rail,
            notify = { message -> scope.launch { toast.show(if (message == Message.Saved) saved else draftKept) } },
            showText = { text -> scope.launch { toast.show(text) } },
            modifier = Modifier.fillMaxSize(),
            introPending = introPending,
            onTrashed = { id ->
                // 알림이 사라진 뒤에도 앱 틀은 그대로라 화면이 닫혀도 되돌릴 수 있음
                scope.launch { if (toast.show(trashed, undo) == DiaryToastResult.ActionPerformed) shell.onRestore(id) }
            }
        )
        val density = LocalDensity.current
        // 탭 바 높이에 시스템 내비게이션 높이가 이미 들어 있어 또 더하면 그만큼 높이 뜸
        DiaryToastHost(
            toast,
            Modifier
                .align(Alignment.BottomCenter)
                .then(if (bottomInset > Dp.Hairline) Modifier else Modifier.navigationBarsPadding())
                .padding(start = LocalRailWidth.current, bottom = DiarySpacing.x4 + bottomInset)
                .onSizeChanged { size ->
                    if (size.height > 0) onToastHeight(with(density) { size.height.toDp() })
                },
            reduceMotion = rememberReduceMotion()
        )
    }
}

private fun SearchKey.toFilter() = SearchFilter(
    moods = moods.mapNotNullTo(HashSet()) { Mood.fromId(it) },
    period = if (from != null && to != null) DateRange(LocalDate.parse(from), LocalDate.parse(to)) else null
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun Content(
    shell: ShellActions,
    nav: TabNavigation,
    twoPane: Boolean,
    onWrite: () -> Unit,
    rail: (@Composable () -> Unit)?,
    notify: (Message) -> Unit,
    showText: (String) -> Unit,
    modifier: Modifier,
    /** 새 기능 시트가 뜰 차례이거나 떠 있음. 그동안 홈 팁을 띄우지 않음 */
    introPending: Boolean,
    onTrashed: (String) -> Unit
) {
    val pop: () -> Unit = nav::back
    // 두 칸에서 그 일기가 열려 있으면 닫음
    val closeTrashed: (String) -> Unit = { id ->
        nav.closeEntry(id)
        onTrashed(id)
    }
    // 화면 목록은 쌓임이 바뀔 때만 다시 만들어짐
    // 창 폭은 그 사이에도 바뀌니 값을 잡아 두지 않고 읽음
    val splitWindow by rememberUpdatedState(twoPane)
    // 화면이 바뀌면 통계(화면 키 이름만)를 화면 모델에 알림
    val top = nav.top
    LaunchedEffect(top) { if (top != null) shell.onScreen(top) }
    val listDetail = remember(twoPane) { ListDetailSceneStrategy(twoPane) { list -> PickHint(list) } }
    val homeStack = nav.stacks.getValue(HomeKey)
    val dimmed = dimmedAlpha(DiaryTheme.colors.canvas.luminance() < HALF)
    val pushMotion = remember(dimmed) { pushTransition<NavKey>(dimmed) }
    val popMotion = remember(dimmed) { popTransition<NavKey>(dimmed) }
    val predictivePopMotion = remember(dimmed) { predictivePopTransition<NavKey>(dimmed) }
    // 동작 줄이기를 켠 사람에게는 밀어 들어오는 전환을 쓰지 않음
    val reduceMotion = rememberReduceMotion()
    // 레일은 넓은 화면에만 있음
    val wide = rail != null
    // 뒤 바탕(밀려나는 화면을 어둡게 하는 DiaryTransitions) → 레일 → 화면 순으로 쌓음
    // 레일 자리는 화면이 비워 두어 레일이 보이고, 전체 화면은 밀려 들어오며 레일까지 덮음
    // 레일은 위에 얹지 않음. 전체 화면으로 갈 때 레일이 먼저 사라져 뒤 바탕이 비침
    // 전체 화면이 떠 있지 않으면 화면을 레일 자리 밖으로 자름
    // 밀려나는 화면이 레일을 덮지 않게 자름
    // 떠 있는 전체 화면. 닫히는 연출이 끝나 내려갈 때까지 남음
    val covers = remember { mutableStateSetOf<Any>() }
    val tabBarSpace = remember(covers) { tabBarSpace(covers) }
    val railCut = LocalRailWidth.current
    val clipRail = wide && covers.isEmpty()
    // 탭을 바꿔도 화면 상태가 남게 갈아 끼우는 화면 바깥에서 기억
    val entries =
        nav.decoratedEntries(
            tabBarSpace,
            entryProvider {
                entry<HomeKey>(metadata = ListPane + tabRoot(HomeKey)) {
                    val top by koinInject<HomeTopState>().top.collectAsStateWithLifecycle()
                    HomeRoute(
                        onStreakChip = shell.onStreak,
                        backupLine = {
                            BackupStatusLine(onOpen = {
                                nav.openTab(SettingsKey)
                                nav.push(BackupSettingsKey)
                            })
                            BackupFoundPrompt(onRestoreEntry = { nav.push(RestorePreviewKey(it)) })
                        },
                        backupAlert = {
                            BackupAlertButton(onOpen = {
                                nav.openTab(SettingsKey)
                                nav.push(BackupSettingsKey)
                            })
                        },
                        // 맨 위 카드는 한 장. 어느 카드인지는 [HomeTopState]가 정함
                        listTop = { listRead ->
                            // 백업 안내는 숫자가 바뀌어도 같은 카드. 목록을 읽는 동안 처음 정해진 카드는 바로 보임
                            // 목록이 그려진 뒤 늦게 정해지면(앱을 켜고 스토어 확인이 늦을 때) 자리를 열며 들어옴
                            DiaryDismissSlot(top, key = { it::class }, known = { it != HomeTop.Reading || listRead }) { current ->
                                when (current) {
                                    is HomeTop.Backup -> BackupNudgeCard(current.nudge)
                                    is HomeTop.Update -> HomeUpdateCard(current.notice)
                                    HomeTop.Feedback -> HomeFeedbackCard(showText)
                                    HomeTop.Reading, HomeTop.Empty, HomeTop.Waiting -> Unit
                                }
                            }
                        },
                        // 카드가 없고 새 기능 시트가 없을 때만 목록 팁이 그 자리를 씀
                        onListStyle = {
                            nav.openTab(SettingsKey)
                            nav.push(ListStyleSettingsKey)
                        }.takeIf { top == HomeTop.Empty && !introPending },
                        onOpen = nav::openEntry,
                        onWrite = onWrite,
                        onSearch = { nav.push(SearchKey()) },
                        onEdit = { nav.push(WriteKey(entryId = it)) },
                        onTrashed = closeTrashed,
                        selectedId = homeStack.filterIsInstance<EntryDetailKey>().lastOrNull()?.entryId?.takeIf { splitWindow },
                        // 첫 광고는 얇은 줄, 그 뒤는 그림 카드. 홈을 처음 열 때 큰 광고가 바로 보이지 않게 함
                        // 두 칸에서 상세가 열려 있는 동안은 옆 목록에도 광고를 두지 않음
                        // 한 칸은 상세가 목록을 덮어 따지지 않음. 따지면 일기를 누르는 순간 광고가 빠져 넘어가는 동안 목록이 들썩임
                        adSlot = { order, slot ->
                            if (!splitWindow || homeStack.none { it is EntryDetailKey }) {
                                AdSlot("home-$order", if (order == 0) AdShape.Row else AdShape.Card, shell.showAds, shell.onAdClose, slot)
                            }
                        }
                    )
                }
                entry<SearchKey>(clazzContentKey = { "search:${it.moods}:${it.from}:${it.to}" }, metadata = ListPane) { key ->
                    SearchRoute(
                        initial = key.toFilter(),
                        selectedId =
                            nav.current.filterIsInstance<EntryDetailKey>().lastOrNull()?.entryId?.takeIf { splitWindow },
                        onBack = pop,
                        onOpen = nav::openEntry
                    )
                }
                // 화면 키의 문자열에는 일기 ID를 담지 않아 저장 자리 구분은 ID로 따로 줌
                entry<EntryDetailKey>(clazzContentKey = { it.entryId }, metadata = DetailPane) { key ->
                    EntryDetailRoute(
                        entryId = key.entryId,
                        // 창이 넓어도 달력에서 연 상세는 한 칸. 목록 바로 옆 첫 화면일 때만 뒤로 버튼을 뺌
                        onBack = pop.takeUnless { LocalTopBarBackHidden.current },
                        onEdit = { nav.push(WriteKey(entryId = key.entryId)) },
                        onPhoto = { nav.push(PhotoViewerKey(key.entryId, it)) },
                        onOtherVersion = nav::openEntry,
                        onTrashed = {
                            nav.closeEntry(key.entryId)
                            onTrashed(key.entryId)
                        },
                        onTrashOther = closeTrashed
                    )
                }
                entry<PhotoViewerKey>(clazzContentKey = { "${it.entryId}/${it.index}" }, metadata = FullScreenEntry) { key ->
                    PhotoViewerRoute(key.entryId, key.index, onClose = pop)
                }
                // 기록 시트·기념일 카드의 [공유하기]. 무료 사용자의 광고 제거 시트에는 하루 광고 없음을 두지 않음
                entry<StreakShareKey>(clazzContentKey = { it.contentKey }, metadata = FullScreenEntry) { key ->
                    StreakShareRoute(
                        target = key.target,
                        onBack = pop,
                        adFreeSheet = { onDismiss -> AdFreeSheet(onDismiss = onDismiss) },
                        showText = showText
                    )
                }
                entry<CalendarKey>(metadata = tabRoot(CalendarKey)) {
                    CalendarRoute(
                        twoPane = splitWindow,
                        onOpen = nav::openEntry,
                        onWriteOn = { nav.push(WriteKey(date = it.toString())) },
                        onEdit = { nav.push(WriteKey(entryId = it)) },
                        onTrash = closeTrashed
                    )
                }
                entry<InsightKey>(metadata = tabRoot(InsightKey)) {
                    InsightRoute(
                        onMood = { mood, range ->
                            nav.push(SearchKey(listOf(mood.id), range?.start?.toString(), range?.end?.toString()))
                        },
                        onPeriod = { range -> nav.push(SearchKey(from = range.start.toString(), to = range.end.toString())) },
                        onPlus = { nav.push(PlusKey()) },
                        onAdvanced = { nav.push(AdvancedStatsKey) },
                        onWrite = onWrite,
                        adSlot = { AdSlot("insight", AdShape.Card, shell.showAds, shell.onAdClose) }
                    )
                }
                entry<AdvancedStatsKey> {
                    // 구독이 끝난 채 앱이 이 화면을 복원해도 머물지 않고 돌아보기로 돌아감
                    // 재설치 직후 요금제를 모르는 동안은 기다림. 무료로 보고 Plus 사용자를 내보내지 않게
                    val plan by shell.plan.collectAsStateWithLifecycle()
                    LaunchedEffect(plan) { if (plan?.advancedStats == false) pop() }
                    AdvancedStatsRoute(
                        onBack = pop,
                        onMood = { mood, range ->
                            nav.push(SearchKey(listOf(mood.id), range?.start?.toString(), range?.end?.toString()))
                        },
                        onWrite = onWrite
                    )
                }
                settingsEntries(
                    push = nav::push,
                    pop = pop,
                    home = { nav.startOver(HomeKey) },
                    // 설정 목록 바로 위에 엶. 두 칸에서 다른 줄을 고르면 오른쪽 화면이 쌓이지 않고 바뀜
                    open = { nav.openInTab(SettingsKey, it) },
                    // 두 칸일 때만 왼쪽 목록에서 열린 줄을 칠함
                    opened = { nav.stacks.getValue(SettingsKey).getOrNull(1)?.takeIf { splitWindow } }
                )
                entry<WriteKey>(clazzContentKey = { it.contentKey }, metadata = FullScreenEntry) { key ->
                    val target = key.entryId?.let { WriteTarget.Edit(it) } ?: WriteTarget.New(key.date?.let(LocalDate::parse))
                    WriteRoute(
                        target = target,
                        onSaved = { id ->
                            pop()
                            // 수정은 보던 상세로 돌아가고, 새 일기는 그 일기의 상세로 감
                            if ((nav.top as? EntryDetailKey)?.entryId != id) nav.openEntry(id)
                            notify(Message.Saved)
                            shell.onSaved(id)
                        },
                        onClosed = { kept ->
                            pop()
                            if (kept) notify(Message.DraftKept)
                        },
                        onPlus = { nav.push(PlusKey()) },
                        onConvenience = { nav.push(WriteConvenienceKey) }
                    )
                }
            }
        )
    // 다른 탭 첫 화면에서 뒤로 가면 홈으로
    BackHandler(enabled = nav.backGoesHome, onBack = pop)
    Box(modifier.background(DiaryTheme.colors.scrim.copy(alpha = 1f))) {
        rail?.invoke()
        // 탭마다 따로 그림. 홈으로 돌아갈 때 뒤로 가기 전환을 타지 않게
        key(nav.tab) {
            NavDisplay(
                entries = entries,
                modifier = Modifier.fillMaxSize().then(if (clipRail) Modifier.clip(StartCut(railCut)) else Modifier),
                sceneStrategies = listOf(listDetail),
                transitionSpec = {
                    when {
                        reduceMotion -> NoMotion
                        wide && coversAll(FULL_SCREEN) -> coverTransition()
                        else -> pushMotion()
                    }
                },
                popTransitionSpec = {
                    when {
                        reduceMotion -> NoMotion
                        wide && coversAll(FULL_SCREEN) -> uncoverTransition(eased = true)
                        else -> popMotion()
                    }
                },
                predictivePopTransitionSpec = {
                    when {
                        reduceMotion -> NoMotion
                        wide && coversAll(FULL_SCREEN) -> uncoverTransition(eased = !isSwipe(it))
                        else -> predictivePopMotion(it)
                    }
                },
                onBack = pop
            )
        }
    }
}

/** 왼쪽 [start]만큼을 뺀 사각형. 레일 자리에 화면이 그려지지 않게 자름 */
private class StartCut(private val start: Dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val cut = with(density) { start.toPx() }
        return if (layoutDirection == LayoutDirection.Ltr) {
            Outline.Rectangle(Rect(cut, 0f, size.width, size.height))
        } else {
            Outline.Rectangle(Rect(0f, 0f, size.width - cut, size.height))
        }
    }
}

private const val HALF = 0.5f

/**
 * 두 칸에서 고른 일기가 없을 때의 오른쪽
 * 일기가 아직 없어도 칸이 통째로 비지 않게 늘 보임
 * 아이콘은 두지 않음. 연필은 쓰기 단추와 같아 누를 것처럼 보임(Apple 메일·메모처럼 지금 상태와 할 일만 글로)
 */
@Composable
private fun PickHint(list: String?) {
    val settings = list == SETTINGS_LIST
    DiaryEmptyArea(Modifier.background(DiaryTheme.colors.canvas)) {
        DiaryEmptyState(
            icon = null,
            title = stringResource(if (settings) Res.string.settings_pick_hint else Res.string.detail_pick_hint),
            description = stringResource(if (settings) Res.string.settings_pick_body else Res.string.detail_pick_body)
        )
    }
}

/**
 * 첫 전면 광고 앞 안내(Figma "P12 첫 전면 광고 안내", `docs/business.md` 광고 자리)
 * [확인]이나 바깥을 누르면 광고, [광고 없애기]는 광고 제거 시트를 열고 시트가 닫히면 광고
 */
@Composable
private fun FirstAdNotice(shell: AppShellViewModel) {
    val notice by shell.adNotice.collectAsStateWithLifecycle()
    when (notice) {
        AdNotice.None -> Unit

        AdNotice.Showing ->
            FirstAdNoticeDialog(
                onConfirm = shell::confirmAdNotice,
                onRemoveAds = shell::removeAdsFirst
            )

        // 시트는 앱 틀이 열고 끝나길 기다림
        AdNotice.AwaitingRemoval -> Unit
    }
}

@Composable
internal fun FirstAdNoticeDialog(onConfirm: () -> Unit, onRemoveAds: () -> Unit) {
    DiaryDialog(
        title = stringResource(Res.string.ad_notice_title),
        message = stringResource(Res.string.ad_notice_body),
        confirmLabel = stringResource(Res.string.ad_notice_ok),
        onConfirm = onConfirm,
        onDismiss = onConfirm,
        secondaryLabel = stringResource(Res.string.ad_close),
        onSecondary = onRemoveAds
    )
}

/** 쓰기 단추가 생기고 사라질 때. M3 FAB처럼 커지며 나타나고 나갈 때는 짧게 */
private val writeButtonEnter =
    fadeIn(tween(DiaryMotion.QUICK_MILLIS)) + scaleIn(tween(DiaryMotion.QUICK_MILLIS, easing = DiaryMotion.decelerate), WRITE_BUTTON_FROM)
private val writeButtonExit = fadeOut(tween(DiaryMotion.EXIT_MILLIS)) + scaleOut(tween(DiaryMotion.EXIT_MILLIS), WRITE_BUTTON_FROM)

private const val WRITE_BUTTON_FROM = 0.8f

/** 업데이트 뒤 한 번 띄우는 새 기능 안내. 띄우는 순간 본 것으로 적음 */
@Composable
private fun FeatureIntroHost(canShow: Boolean, onOpen: (FeatureIntro) -> Unit) {
    val intros = koinViewModel<FeatureIntroViewModel>()
    val state by intros.state.collectAsStateWithLifecycle()
    when (val current = state) {
        is IntroState.Due -> if (canShow) LaunchedEffect(current) { intros.show() }

        // 홈 시트라 알림·위젯으로 다른 화면이 앞에 오면 접고, 홈에 돌아오면 다시 띄움
        is IntroState.Showing ->
            if (canShow) {
                FeatureIntroSheet(
                    current.intro,
                    onOpen = {
                        intros.opened()
                        onOpen(current.intro)
                    },
                    onDismiss = intros::dismissed
                )
            } else {
                LaunchedEffect(current) { intros.hide() }
            }

        null -> Unit
    }
}
