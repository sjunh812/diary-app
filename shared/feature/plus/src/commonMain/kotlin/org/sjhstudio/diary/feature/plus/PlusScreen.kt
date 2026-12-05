package org.sjhstudio.diary.feature.plus

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiaryButton
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonKind
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonSize
import org.sjhstudio.diary.core.designsystem.component.DiaryIcon
import org.sjhstudio.diary.core.designsystem.component.DiaryIconButton
import org.sjhstudio.diary.core.designsystem.component.DiaryTag
import org.sjhstudio.diary.core.designsystem.component.DiaryToastHost
import org.sjhstudio.diary.core.designsystem.component.DiaryToastState
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBar
import org.sjhstudio.diary.core.designsystem.component.PhraseText
import org.sjhstudio.diary.core.designsystem.component.diaryPress
import org.sjhstudio.diary.core.designsystem.component.diaryScrollFade
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.CenteredLineBreak
import org.sjhstudio.diary.core.designsystem.theme.DiaryArtSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryIconSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryMotion
import org.sjhstudio.diary.core.designsystem.theme.DiaryShadow
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.designsystem.theme.diaryLanguage
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.model.ProductId
import org.sjhstudio.diary.core.ui.DiarySkeleton
import org.sjhstudio.diary.core.ui.LegalLinks
import org.sjhstudio.diary.core.ui.SkeletonLine
import org.sjhstudio.diary.core.ui.rememberOpenWebLink
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.feature.plus.resources.Res
import org.sjhstudio.diary.feature.plus.resources.plus_ad_free_owned
import org.sjhstudio.diary.feature.plus.resources.plus_ads_body
import org.sjhstudio.diary.feature.plus.resources.plus_ads_only
import org.sjhstudio.diary.feature.plus.resources.plus_ads_title
import org.sjhstudio.diary.feature.plus.resources.plus_all_title
import org.sjhstudio.diary.feature.plus.resources.plus_check_ads
import org.sjhstudio.diary.feature.plus.resources.plus_check_photos
import org.sjhstudio.diary.feature.plus.resources.plus_check_stats
import org.sjhstudio.diary.feature.plus.resources.plus_check_theme
import org.sjhstudio.diary.feature.plus.resources.plus_checklist_body
import org.sjhstudio.diary.feature.plus.resources.plus_checklist_title
import org.sjhstudio.diary.feature.plus.resources.plus_close
import org.sjhstudio.diary.feature.plus.resources.plus_coming
import org.sjhstudio.diary.feature.plus.resources.plus_failed
import org.sjhstudio.diary.feature.plus.resources.plus_format_body
import org.sjhstudio.diary.feature.plus.resources.plus_format_title
import org.sjhstudio.diary.feature.plus.resources.plus_manage_note
import org.sjhstudio.diary.feature.plus.resources.plus_manage_price
import org.sjhstudio.diary.feature.plus.resources.plus_manage_store
import org.sjhstudio.diary.feature.plus.resources.plus_manage_store_body
import org.sjhstudio.diary.feature.plus.resources.plus_manage_thanks
import org.sjhstudio.diary.feature.plus.resources.plus_manage_title
import org.sjhstudio.diary.feature.plus.resources.plus_manage_top
import org.sjhstudio.diary.feature.plus.resources.plus_mood_theme_body
import org.sjhstudio.diary.feature.plus.resources.plus_mood_theme_title
import org.sjhstudio.diary.feature.plus.resources.plus_new_tag
import org.sjhstudio.diary.feature.plus.resources.plus_no_store
import org.sjhstudio.diary.feature.plus.resources.plus_notice
import org.sjhstudio.diary.feature.plus.resources.plus_notice_monthly
import org.sjhstudio.diary.feature.plus.resources.plus_pending
import org.sjhstudio.diary.feature.plus.resources.plus_photos_body
import org.sjhstudio.diary.feature.plus.resources.plus_photos_title
import org.sjhstudio.diary.feature.plus.resources.plus_plan_monthly
import org.sjhstudio.diary.feature.plus.resources.plus_plan_per_month
import org.sjhstudio.diary.feature.plus.resources.plus_plan_yearly
import org.sjhstudio.diary.feature.plus.resources.plus_price
import org.sjhstudio.diary.feature.plus.resources.plus_price_monthly
import org.sjhstudio.diary.feature.plus.resources.plus_privacy
import org.sjhstudio.diary.feature.plus.resources.plus_restore
import org.sjhstudio.diary.feature.plus.resources.plus_restore_failed
import org.sjhstudio.diary.feature.plus.resources.plus_restore_none
import org.sjhstudio.diary.feature.plus.resources.plus_restored
import org.sjhstudio.diary.feature.plus.resources.plus_retry
import org.sjhstudio.diary.feature.plus.resources.plus_save
import org.sjhstudio.diary.feature.plus.resources.plus_see_all
import org.sjhstudio.diary.feature.plus.resources.plus_start
import org.sjhstudio.diary.feature.plus.resources.plus_start_price
import org.sjhstudio.diary.feature.plus.resources.plus_start_price_monthly
import org.sjhstudio.diary.feature.plus.resources.plus_stats_body
import org.sjhstudio.diary.feature.plus.resources.plus_stats_title
import org.sjhstudio.diary.feature.plus.resources.plus_subtitle
import org.sjhstudio.diary.feature.plus.resources.plus_terms
import org.sjhstudio.diary.feature.plus.resources.plus_theme_body
import org.sjhstudio.diary.feature.plus.resources.plus_theme_title
import org.sjhstudio.diary.feature.plus.resources.plus_title
import org.sjhstudio.diary.feature.plus.resources.plus_upgrade
import org.sjhstudio.diary.feature.plus.resources.plus_upgrade_action
import org.sjhstudio.diary.feature.plus.resources.plus_upgrade_plain

// 파동 두 겹은 배지 보라 하나를 투명도만 달리 씀(바깥이 옅음)
// 키 작은 폰에서 그림을 줄일 수 있는 한도. 더 작으면 배지가 읽히지 않아 스크롤로 넘김
private const val PAYWALL_ART_MIN_SCALE = 0.35f
private const val HALO_OUTER_ALPHA = 0.10f
private const val HALO_INNER_ALPHA = 0.18f

/**
 * 설정 초대 카드와 뱃지, 사진 한도, 고급 통계 버튼이 여는 화면
 * 이미 Plus면 관리 화면
 */
@Composable
fun PlusRoute(onClose: () -> Unit, modifier: Modifier = Modifier, from: PlusBenefit? = null, appVersion: String = "") {
    val newBenefits = remember(appVersion) { newBenefitsIn(appVersion) }
    val viewModel = koinViewModel<PlusViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val plan by viewModel.plan.collectAsStateWithLifecycle()
    val plusProduct by viewModel.plusProduct.collectAsStateWithLifecycle()
    val toast = remember { DiaryToastState() }
    val scope = rememberCoroutineScope()
    val failed = stringResource(Res.string.plus_failed)
    val pending = stringResource(Res.string.plus_pending)
    val restored = stringResource(Res.string.plus_restored)
    val none = stringResource(Res.string.plus_restore_none)
    val restoreFailed = stringResource(Res.string.plus_restore_failed)
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        viewModel.messageShown()
        scope.launch {
            toast.show(
                when (message) {
                    PlusMessage.Failed -> failed
                    PlusMessage.Pending -> pending
                    PlusMessage.Restored -> restored
                    PlusMessage.RestoreNone -> none
                    PlusMessage.RestoreFailed -> restoreFailed
                }
            )
        }
    }
    val openWeb = rememberOpenWebLink(toast)
    // 결제 화면의 아래 결제 칸 높이
    // 토스트가 버튼과 결제액을 가리지 않게 그 위에 띄움
    var buyHeight by remember { mutableIntStateOf(0) }
    var adFreeSheet by rememberSaveable { mutableStateOf(false) }
    var allBenefits by rememberSaveable { mutableStateOf(false) }
    Box(modifier.fillMaxSize()) {
        if (plan == Plan.PLUS) {
            PlusManageScreen(
                state = state,
                plusProduct = plusProduct,
                onBack = onClose,
                onStore = { openWeb(viewModel.manageUrl) },
                onUpgrade = { viewModel.buy(ProductId.PLUS_YEARLY) },
                onRetry = viewModel::load,
                onSeeAll = { allBenefits = true }
            )
        } else {
            PaywallScreen(
                state = state,
                adFreeOwned = plan == Plan.AD_FREE,
                onClose = onClose,
                onRestore = { viewModel.restore() },
                onRetry = viewModel::load,
                onSelect = viewModel::select,
                onBuy = { viewModel.buy(state.chosen) },
                onBuyHeight = { buyHeight = it },
                onAdFree = { adFreeSheet = true },
                onLink = openWeb,
                from = from,
                newBenefits = newBenefits,
                onSeeAll = { allBenefits = true }
            )
        }
        val fixedBottom = if (plan == Plan.PLUS) Dp.Hairline else with(LocalDensity.current) { buyHeight.toDp() }
        DiaryToastHost(
            toast,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = fixedBottom + DiarySpacing.x4)
        )
    }
    if (adFreeSheet) AdFreeSheet(onDismiss = { adFreeSheet = false })
    if (allBenefits) AllBenefitsSheet(onDismiss = { allBenefits = false }, newBenefits = newBenefits)
}

/**
 * 결제 화면(Figma P1)
 * 위쪽은 배지와 혜택 체크 목록, 아래 고정 칸은 요금제 칸·결제 버튼·고지
 * 닫기는 처음부터 보이고 실제 결제액이 가장 큼
 * 작은 화면이나 큰 글자에서만 위쪽이 스크롤됨
 * 넓은 화면도 휴대폰과 같은 한 칸을 가운데에 둠
 */
@Composable
internal fun PaywallScreen(
    state: PlusUiState,
    adFreeOwned: Boolean,
    onClose: () -> Unit,
    onRestore: () -> Unit,
    onRetry: () -> Unit,
    onSelect: (ProductId) -> Unit,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier,
    onBuyHeight: (Int) -> Unit = {},
    onAdFree: () -> Unit = {},
    onLink: (String) -> Unit = {},
    from: PlusBenefit? = null,
    newBenefits: Set<PlusBenefit> = emptySet(),
    onSeeAll: () -> Unit = {}
) {
    val colors = DiaryTheme.colors
    Column(
        modifier.fillMaxSize().background(colors.canvas).statusBarsPadding().navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = DiarySpacing.x14).padding(horizontal = DiarySpacing.x1),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DiaryIconButton(DiaryIcons.Close, stringResource(Res.string.plus_close), onClose)
            Spacer(Modifier.weight(1f))
            DiaryButton(
                stringResource(Res.string.plus_restore),
                onRestore,
                Modifier.padding(end = DiarySpacing.x0_5),
                kind = DiaryButtonKind.QuietText,
                size = DiaryButtonSize.Header
            )
        }
        val column = Modifier.widthIn(max = DiaryArtSize.paywallMax).fillMaxWidth().padding(horizontal = LocalScreenGutter.current)
        val scroll = rememberScrollState()
        val top: @Composable (Dp) -> Unit = { fit -> PaywallTop(adFreeOwned, from, newBenefits, onSeeAll, fit) }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            // 글자가 커지면 결제 칸도 커지므로 기준 높이를 글자 배율만큼 늘림
            val fixedMin = DiaryArtSize.paywallFixedMin * LocalDensity.current.fontScale
            if (maxHeight < fixedMin) {
                // 가로나 큰 글자처럼 짧은 화면은 결제 칸까지 함께 스크롤. 고정하면 혜택 칸이 0까지 줄고 고지·약관이 잘림
                LaunchedEffect(Unit) { onBuyHeight(0) }
                Column(
                    column.diaryScrollFade(scroll, colors.canvas).verticalScroll(scroll),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    top(Dp.Infinity)
                    PaywallBuy(state, onRetry, onSelect, onBuy, adFreeOwned, onAdFree, onLink, Modifier.padding(bottom = DiarySpacing.x3))
                }
            } else {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                    // 남는 높이가 있으면 위쪽 묶음을 그 칸 가운데에 둠. 키 큰 폰에서 위로 쏠리고 아래만 비지 않게
                    BoxWithConstraints(column.weight(1f)) {
                        val room = maxHeight
                        Column(
                            Modifier.fillMaxWidth().diaryScrollFade(scroll, colors.canvas).verticalScroll(scroll).heightIn(min = room),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) { top(room) }
                    }
                    PaywallBuy(
                        state,
                        onRetry,
                        onSelect,
                        onBuy,
                        adFreeOwned,
                        onAdFree,
                        onLink,
                        column.onSizeChanged { onBuyHeight(it.height) }.padding(bottom = DiarySpacing.x3)
                    )
                }
            }
        }
    }
}

/**
 * 결제 화면 위쪽: 배지, 제목, 혜택 체크 목록, [모두 보기]
 * [fit] 높이에 다 들어가지 않으면 배지 그림만 남는 높이에 맞춰 줄임. 그림 위아래 여백과 글·혜택은 그대로
 */
@Composable
private fun PaywallTop(adFreeOwned: Boolean, from: PlusBenefit?, newBenefits: Set<PlusBenefit>, onSeeAll: () -> Unit, fit: Dp) {
    val art: @Composable () -> Unit = { PaywallArt() }
    val text: @Composable () -> Unit = { PaywallTopText(adFreeOwned, from, newBenefits, onSeeAll) }
    Layout(contents = listOf(art, text)) { (artItems, textItems), constraints ->
        val textPlace = textItems.first().measure(constraints.copy(minHeight = 0, maxHeight = Constraints.Infinity))
        val gaps = (PAYWALL_ART_TOP + PAYWALL_ART_BOTTOM).roundToPx()
        val full = DiaryArtSize.plusHalo.roundToPx()
        val room = if (fit != Dp.Infinity) fit.roundToPx() - textPlace.height - gaps else full
        val badge = room.coerceIn((full * PAYWALL_ART_MIN_SCALE).toInt(), full)
        val artPlace = artItems.first().measure(Constraints.fixed(textPlace.width, badge + gaps))
        layout(textPlace.width, artPlace.height + textPlace.height) {
            artPlace.place(0, 0)
            textPlace.place(0, artPlace.height)
        }
    }
}

/** 배지 그림과 위아래 여백. 여백은 그대로 두고 그림만 받은 높이에 맞춰 줄임 */
@Composable
private fun PaywallArt() {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        // 떠 있는 아이콘이 파동 위로 조금 나와 스크롤 칸 끝에 잘리지 않게
        Spacer(Modifier.height(PAYWALL_ART_TOP))
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            val scale = maxHeight / DiaryArtSize.plusHalo
            PlusBadgeArt(
                Modifier.requiredHeight(DiaryArtSize.plusHalo).graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
            )
        }
        Spacer(Modifier.height(PAYWALL_ART_BOTTOM))
    }
}

private val PAYWALL_ART_TOP = DiarySpacing.x3
private val PAYWALL_ART_BOTTOM = DiarySpacing.x5

// 체크 줄 사이 16보다 넓어 목록의 다섯째 줄로 읽히지 않음
private val SEE_ALL_TOP = DiarySpacing.x4 + DiarySpacing.x0_5

@Composable
private fun PaywallTopText(adFreeOwned: Boolean, from: PlusBenefit?, newBenefits: Set<PlusBenefit>, onSeeAll: () -> Unit) {
    val colors = DiaryTheme.colors
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        PlusHeading(stringResource(Res.string.plus_title), listOf(stringResource(Res.string.plus_subtitle)))
        Spacer(Modifier.height(DiarySpacing.x8))
        PlusChecklist(from, newBenefits)
        Spacer(Modifier.height(SEE_ALL_TOP))
        DiaryButton(stringResource(Res.string.plus_see_all), onSeeAll, kind = DiaryButtonKind.Text, size = DiaryButtonSize.Header)
        if (adFreeOwned) {
            Spacer(Modifier.height(DiarySpacing.x2))
            PhraseText(
                stringResource(Res.string.plus_ad_free_owned),
                style = DiaryTheme.typography.caption.copy(color = colors.textSecondary, textAlign = TextAlign.Center)
            )
        }
        Spacer(Modifier.height(DiarySpacing.x4))
    }
}

/** 가운데 제목과 그 아래 설명 줄들 */
@Composable
private fun PlusHeading(title: String, lines: List<String>) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        PhraseText(title, style = typography.title1.copy(color = colors.textPrimary, textAlign = TextAlign.Center))
        Spacer(Modifier.height(DiarySpacing.x1_5))
        lines.forEach { line ->
            PhraseText(
                line,
                modifier = Modifier.fillMaxWidth(),
                style = typography.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center, lineBreak = CenteredLineBreak)
            )
        }
    }
}

/**
 * Plus 배지와 멈춘 파동 두 겹, 둘레에 떠 있는 기능 아이콘 넷(Figma "Plus 배지 묶음")
 * 아이콘만 위아래로 오가고 파동은 멈춤. 동작 줄이기에서는 멈춘 그림
 * 꾸밈 그림이라 읽어 주지 않음
 */
@Composable
private fun PlusBadgeArt(modifier: Modifier = Modifier) {
    val colors = DiaryTheme.colors
    val reduceMotion = rememberReduceMotion()
    Box(modifier.fillMaxWidth().height(DiaryArtSize.plusHalo), contentAlignment = Alignment.Center) {
        Box(Modifier.size(DiaryArtSize.plusHalo).alpha(HALO_OUTER_ALPHA).clip(DiaryShapes.full).background(colors.accentIcon))
        Box(Modifier.size(DiaryArtSize.plusHaloInner).alpha(HALO_INNER_ALPHA).clip(DiaryShapes.full).background(colors.accentIcon))
        Box(Modifier.size(DiaryArtSize.plusBadge).clip(DiaryShapes.r20).background(colors.accent), contentAlignment = Alignment.Center) {
            DiaryIcon(DiaryIcons.SparklesSolid, contentDescription = null, tint = colors.onAccent, size = DiaryArtSize.plusBadgeIcon)
        }
        coreBenefits.zip(orbitSpots).forEach { (benefit, spot) -> FloatingBenefitIcon(benefit.icon, spot, animate = !reduceMotion) }
    }
}

/** 떠 있는 기능 아이콘 하나의 자리. 좌우 무게는 맞추고 거리·각도만 조금씩 엇갈려 반듯하지 않게 */
private data class OrbitSpot(val angleDegrees: Float, val distance: Float, val large: Boolean, val periodMillis: Int, val delayMillis: Int)

// 핵심 혜택 차례(광고 → 사진 → 통계 → 테마 색)대로 왼쪽 위, 오른쪽 위, 왼쪽 아래, 오른쪽 아래
// 오가는 주기와 시작 엇갈림은 디자인 시스템 움직임 토큰
private val orbitSpots = listOf(
    OrbitSpot(
        angleDegrees = -146f,
        distance = 1.02f,
        large = true,
        periodMillis = DiaryMotion.floatPeriodsMillis[0],
        delayMillis = DiaryMotion.floatDelaysMillis[0]
    ),
    OrbitSpot(
        angleDegrees = -32f,
        distance = 0.96f,
        large = false,
        periodMillis = DiaryMotion.floatPeriodsMillis[1],
        delayMillis = DiaryMotion.floatDelaysMillis[1]
    ),
    OrbitSpot(
        angleDegrees = 154f,
        distance = 0.98f,
        large = false,
        periodMillis = DiaryMotion.floatPeriodsMillis[2],
        delayMillis = DiaryMotion.floatDelaysMillis[2]
    ),
    OrbitSpot(
        angleDegrees = 28f,
        distance = 1.04f,
        large = true,
        periodMillis = DiaryMotion.floatPeriodsMillis[3],
        delayMillis = DiaryMotion.floatDelaysMillis[3]
    )
)

@Composable
private fun FloatingBenefitIcon(icon: ImageVector, orbit: OrbitSpot, animate: Boolean) {
    val colors = DiaryTheme.colors
    val radians = orbit.angleDegrees * PI.toFloat() / HALF_TURN
    val distance = DiaryArtSize.plusOrbit * orbit.distance
    val size = if (orbit.large) DiaryArtSize.plusOrbitLarge else DiaryArtSize.plusOrbitSmall
    val swing =
        if (animate) {
            val transition = rememberInfiniteTransition(label = "orbit")
            transition.animateFloat(
                initialValue = -1f,
                targetValue = 1f,
                animationSpec =
                    infiniteRepeatable(
                        tween(orbit.periodMillis / 2, easing = FastOutSlowInEasing),
                        RepeatMode.Reverse,
                        StartOffset(orbit.delayMillis)
                    ),
                label = "swing"
            )
        } else {
            null
        }
    val half = with(LocalDensity.current) { DiaryArtSize.plusFloat.toPx() / 2 }
    Box(
        Modifier
            .offset(distance * cos(radians), distance * sin(radians))
            .graphicsLayer { translationY = (swing?.value ?: 0f) * half }
            .size(size)
            .dropShadow(
                DiaryShapes.full,
                Shadow(radius = DiaryShadow.blur, color = colors.shadow, offset = DpOffset(Dp.Hairline, DiaryShadow.y))
            )
            .clip(DiaryShapes.full)
            .background(colors.raised),
        contentAlignment = Alignment.Center
    ) {
        DiaryIcon(
            icon,
            contentDescription = null,
            tint = colors.accentText,
            size = if (orbit.large) DiaryIconSize.i20 else DiaryArtSize.plusOrbitIconSmall
        )
    }
}

private const val HALF_TURN = 180f

/**
 * 혜택 체크 목록. 할 수 있는 일을 한 문장씩
 * 목록 묶음은 가운데에 두고 줄은 왼쪽 맞춤
 * 다른 혜택을 누르고 들어왔으면 그 혜택 한 줄을 끝에 더함
 */
@Composable
private fun PlusChecklist(from: PlusBenefit? = null, newBenefits: Set<PlusBenefit> = emptySet()) {
    val colors = DiaryTheme.colors
    val style = DiaryTheme.typography.body.copy(color = colors.textPrimary)
    Column(Modifier.width(IntrinsicSize.Max), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x4)) {
        coreBenefits.forEach { CheckLine { PhraseText(stringResource(it.check), style = style) } }
        enteredOther(from)?.let { other ->
            CheckLine { BenefitName(other, style, new = other in newBenefits) }
        }
    }
}

/** 체크 목록의 한 문장. 핵심 혜택만 있음 */
private val PlusBenefit.check: StringResource
    get() = when (this) {
        PlusBenefit.AD_FREE -> Res.string.plus_check_ads
        PlusBenefit.PHOTOS -> Res.string.plus_check_photos
        PlusBenefit.STATS -> Res.string.plus_check_stats
        PlusBenefit.THEME -> Res.string.plus_check_theme
        else -> title
    }

@Composable
private fun CheckLine(content: @Composable () -> Unit) {
    val colors = DiaryTheme.colors
    Row(horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2_5), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(DiaryArtSize.planMark).clip(DiaryShapes.full).background(colors.selected), contentAlignment = Alignment.Center) {
            DiaryIcon(DiaryIcons.CheckSmall, contentDescription = null, tint = colors.accentText, size = DiaryArtSize.planCheck)
        }
        content()
    }
}

@Composable
private fun PaywallLegal(onLink: (String) -> Unit) {
    val language = diaryLanguage()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        DiaryButton(
            stringResource(Res.string.plus_terms),
            { onLink(LegalLinks.terms(language)) },
            kind = DiaryButtonKind.QuietText,
            size = DiaryButtonSize.Small
        )
        DiaryButton(
            stringResource(Res.string.plus_privacy),
            { onLink(LegalLinks.privacy(language)) },
            kind = DiaryButtonKind.QuietText,
            size = DiaryButtonSize.Small
        )
    }
}

/** 혜택 이름. 새로 나온 혜택은 옆에 회색 "새 기능" 꼬리표 */
@Composable
private fun BenefitName(benefit: PlusBenefit, style: TextStyle, new: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x1_5), verticalAlignment = Alignment.CenterVertically) {
        PhraseText(stringResource(benefit.title), style = style)
        if (new) DiaryTag(stringResource(Res.string.plus_new_tag))
    }
}

/**
 * 요금제 칸, 결제 버튼, 자동 갱신 고지
 * 가격을 못 받으면 지어내지 않고 다시 시도를 보임
 * 읽는 동안에는 버튼을 비활성으로 둠
 * 요금제가 하나만 오면 고르는 칸 없이 그 요금제의 버튼만
 */
@Composable
private fun PaywallBuy(
    state: PlusUiState,
    onRetry: () -> Unit,
    onSelect: (ProductId) -> Unit,
    onBuy: () -> Unit,
    adFreeOwned: Boolean,
    onAdFree: () -> Unit,
    onLink: (String) -> Unit,
    modifier: Modifier
) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    val chosen = state.chosen
    val price = state.price(chosen)?.label()
    Column(modifier) {
        if (price != null || state.loading) {
            when {
                state.plusPlans.size > 1 -> PlanCards(state, onSelect)

                // 가격을 받는 동안 같은 크기의 칸 자리를 둠. 칸이 늦게 덜컥 나타나 버튼이 밀리지 않게
                state.loading -> PlanCardsSkeleton()
            }
            if (state.plusPlans.size > 1 || state.loading) Spacer(Modifier.height(DiarySpacing.x4))
            val monthly = chosen == ProductId.PLUS_MONTHLY
            DiaryButton(
                when {
                    price == null -> stringResource(Res.string.plus_start)
                    monthly -> stringResource(Res.string.plus_start_price_monthly, price)
                    else -> stringResource(Res.string.plus_start_price, price)
                },
                onBuy,
                Modifier.fillMaxWidth(),
                size = DiaryButtonSize.XLarge,
                enabled = price != null && !state.busy
            )
            Spacer(Modifier.height(DiarySpacing.x1))
            // 광고의 ×를 찾지 않아도 살 수 있게 둠. 이미 산 사람에게는 보이지 않음
            if (!adFreeOwned) {
                DiaryButton(
                    stringResource(Res.string.plus_ads_only),
                    onAdFree,
                    Modifier.align(Alignment.CenterHorizontally),
                    size = DiaryButtonSize.Medium,
                    kind = DiaryButtonKind.Text
                )
                Spacer(Modifier.height(DiarySpacing.x1))
            }
            PhraseText(
                stringResource(if (monthly) Res.string.plus_notice_monthly else Res.string.plus_notice),
                modifier = Modifier.fillMaxWidth(),
                style = typography.micro.copy(color = colors.textSecondary, textAlign = TextAlign.Center, lineBreak = CenteredLineBreak)
            )
        } else {
            PhraseText(stringResource(Res.string.plus_no_store), style = typography.body.copy(color = colors.textSecondary))
            Spacer(Modifier.height(DiarySpacing.x2))
            DiaryButton(stringResource(Res.string.plus_retry), onRetry, Modifier.fillMaxWidth(), size = DiaryButtonSize.XLarge)
        }
        // 가격을 못 받아도 약관과 개인정보처리방침은 늘 보임
        PaywallLegal(onLink)
    }
}

/**
 * 1년·1개월 요금제 칸 둘(Figma "요금제 칸")
 * 칸마다 실제 결제 금액이 가장 크고, 1년 칸 위 가장자리에 절약 꼬리표
 * 고른 칸은 보라 테두리와 고름 표시로만 알리고 바탕은 칠하지 않음
 */
@Composable
private fun PlanCards(state: PlusUiState, onSelect: (ProductId) -> Unit) {
    val savings = state.savingsPercent
    val topPadding = planTopPadding()
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Max).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2)
    ) {
        state.plusPlans.forEach { id ->
            val price = state.price(id) ?: return@forEach
            val yearly = id == ProductId.PLUS_YEARLY
            PlanCard(
                name = stringResource(if (yearly) Res.string.plus_plan_yearly else Res.string.plus_plan_monthly),
                price = price.label(),
                // 1개월은 이름이 이미 기간이라 덧붙이지 않음. 1년만 한 달 값으로 견주게 둠
                detail = price.perMonth?.takeIf { yearly }?.let { stringResource(Res.string.plus_plan_per_month, it.label()) },
                tag = savings?.takeIf { yearly }?.let { stringResource(Res.string.plus_save, it) },
                selected = id == state.chosen,
                onClick = { onSelect(id) },
                topPadding = topPadding,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun PlanCard(
    name: String,
    price: String,
    detail: String?,
    tag: String?,
    selected: Boolean,
    onClick: () -> Unit,
    topPadding: Dp,
    modifier: Modifier
) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    val press = remember { MutableInteractionSource() }
    Box(modifier) {
        Column(
            Modifier
                .padding(top = DiaryArtSize.planTagLift)
                .fillMaxSize()
                .diaryPress(press, colors.textPrimary, DiaryShapes.r16)
                .clip(DiaryShapes.r16)
                .border(
                    if (selected) DiaryArtSize.planBorderSelected else DiaryArtSize.planBorder,
                    if (selected) colors.accentIcon else colors.line,
                    DiaryShapes.r16
                )
                .selectable(selected, interactionSource = press, indication = null, role = Role.RadioButton, onClick = onClick)
                .padding(start = DiarySpacing.x4, top = topPadding, end = DiarySpacing.x4, bottom = DiarySpacing.x4)
        ) {
            PlanLines(
                name = { PlanLine(name, typography.label.copy(color = colors.textSecondary)) },
                mark = { PlanMark(selected) },
                price = { PlanLine(price, typography.headline.copy(color = colors.textPrimary)) },
                // 한 달 값이 없어도 빈 줄로 자리를 지켜 칸 높이가 같음
                detail = { PlanLine(detail ?: EMPTY_LINE, typography.caption.copy(color = colors.textSecondary)) }
            )
        }
        tag?.let {
            PhraseText(
                it,
                modifier =
                    Modifier
                        .padding(start = DiarySpacing.x4)
                        .clip(DiaryShapes.r8)
                        .background(colors.accentIcon)
                        .padding(horizontal = DiarySpacing.x2, vertical = DiarySpacing.x0_5),
                style = typography.micro.copy(color = colors.onAccent),
                // 위 여백을 한 줄 높이로 셈
                maxLines = 1
            )
        }
    }
}

/**
 * 요금제 칸의 한 줄. 자리 칸과 높이가 같게 늘 한 줄
 * 큰 글자와 긴 언어에서 넘치면 접지 않고 글자를 줄임
 */
@Composable
private fun PlanLine(text: String, style: TextStyle) = PhraseText(
    text,
    style = style,
    maxLines = 1,
    autoSize = TextAutoSize.StepBased(minFontSize = DiaryTheme.typography.micro.fontSize, maxFontSize = style.fontSize)
)

/**
 * 요금제 칸 두 개의 자리(`docs/design.md` 스켈레톤)
 * 실제 칸과 같은 틀([PlanLines], [planTopPadding])이라 가격이 와도 높이가 그대로이고, 글줄만 깜빡임
 */
@Composable
private fun PlanCardsSkeleton() {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    val density = LocalDensity.current
    val topPadding = planTopPadding()
    val line: @Composable (TextStyle, Float) -> Unit = { style, width ->
        // 같은 글자 스타일의 빈 글줄로 높이를 잡음. 큰 글자에서 줄 높이 반올림까지 실제 글과 같게
        Box(contentAlignment = Alignment.CenterStart) {
            PhraseText(EMPTY_LINE, style = style)
            SkeletonLine(Modifier.fillMaxWidth(width), with(density) { style.lineHeight.toDp() } / 2)
        }
    }
    DiarySkeleton {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
            repeat(2) {
                Box(
                    Modifier
                        .weight(1f)
                        .padding(top = DiaryArtSize.planTagLift)
                        .border(DiaryArtSize.planBorder, colors.line, DiaryShapes.r16)
                        .padding(start = DiarySpacing.x4, top = topPadding, end = DiarySpacing.x4, bottom = DiarySpacing.x4)
                ) {
                    PlanLines(
                        name = { line(typography.label, SKELETON_NAME) },
                        mark = { Spacer(Modifier.size(DiaryArtSize.planMark)) },
                        price = { line(typography.headline, SKELETON_PRICE) },
                        detail = { line(typography.caption, SKELETON_DETAIL) }
                    )
                }
            }
        }
    }
}

private const val SKELETON_NAME = 0.3f
private const val SKELETON_PRICE = 0.6f
private const val SKELETON_DETAIL = 0.75f

// 빈 줄 자리. 빈 글자에는 Android가 줄 높이를 적용하지 않아 공백 하나를 씀
private const val EMPTY_LINE = " "

/** 요금제 칸 안의 세 줄(이름과 고름 표시, 가격, 한 달 값). 자리 칸과 실제 칸이 함께 씀 */
@Composable
private fun PlanLines(
    name: @Composable () -> Unit,
    mark: @Composable () -> Unit,
    price: @Composable () -> Unit,
    detail: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x1)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { name() }
            mark()
        }
        price()
        detail()
    }
}

/**
 * 칸 위 여백. 큰 글자에서 꼬리표가 칸 안으로 내려와도 이름을 덮지 않게 두 칸이 같은 값을 씀
 * 꼬리표를 그린 뒤 재지 않고 글자 크기로 셈. 첫 프레임 뒤에 칸이 다시 커지지 않게
 */
@Composable
private fun planTopPadding(): Dp {
    val tag = with(LocalDensity.current) { DiaryTheme.typography.micro.lineHeight.toDp() } + DiarySpacing.x0_5 * 2
    return maxOf(DiarySpacing.x4, tag - DiaryArtSize.planTagLift + DiarySpacing.x1)
}

/** 고름 표시. 고르면 보라 원에 흰 체크, 아니면 회색 테두리 */
@Composable
private fun PlanMark(selected: Boolean) {
    val colors = DiaryTheme.colors
    val shape = Modifier.size(DiaryArtSize.planMark).clip(DiaryShapes.full)
    if (selected) {
        Box(shape.background(colors.accentIcon), contentAlignment = Alignment.Center) {
            DiaryIcon(DiaryIcons.CheckSmall, contentDescription = null, tint = colors.onAccent, size = DiaryArtSize.planCheck)
        }
    } else {
        Box(shape.border(DiaryArtSize.planBorderSelected, colors.lineStrong, DiaryShapes.full))
    }
}

/** 모든 혜택. 묶음 머리 없이 핵심 → 다른 혜택 */
@Composable
internal fun AllBenefitsSheet(onDismiss: () -> Unit, newBenefits: Set<PlusBenefit> = emptySet()) {
    DiaryBottomSheet(onDismiss, title = stringResource(Res.string.plus_all_title)) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x5)) {
            PlusBenefit.entries.forEach { OwnedBenefit(it, new = it in newBenefits) }
        }
    }
}

/**
 * 이미 Plus인 사람의 화면(Figma P4)
 * 결제 화면과 같은 위쪽에 감사 인사, 아래 카드 하나에 요금과 구독 관리
 * 요금은 이용 중인 요금제를 알 때만 보이고, 월 구독자에게는 1년으로 바꾸기를 둠
 * 다음 결제일과 해지는 스토어가 맡음(HIG 인앱 구매)
 */
@Composable
internal fun PlusManageScreen(
    state: PlusUiState,
    plusProduct: ProductId?,
    onBack: () -> Unit,
    onStore: () -> Unit,
    modifier: Modifier = Modifier,
    onUpgrade: () -> Unit = {},
    onRetry: () -> Unit = {},
    onSeeAll: () -> Unit = {}
) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    Column(modifier.fillMaxSize().background(colors.canvas).statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        DiaryTopBar(stringResource(Res.string.plus_manage_top), onBack = onBack)
        // 남는 높이가 있으면 가운데에 둠. 위로 쏠리고 아래만 비지 않게
        BoxWithConstraints(Modifier.weight(1f).widthIn(max = DiaryWriteSize.bodyMax).fillMaxWidth().navigationBarsPadding()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = LocalScreenGutter.current)
                    .padding(top = DiarySpacing.x3, bottom = DiarySpacing.x6),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlusBadgeArt()
                Spacer(Modifier.height(DiarySpacing.x5))
                PlusHeading(
                    stringResource(Res.string.plus_manage_title),
                    listOf(stringResource(Res.string.plus_manage_thanks), stringResource(Res.string.plus_coming))
                )
                Spacer(Modifier.height(DiarySpacing.x8))
                PlusChecklist()
                Spacer(Modifier.height(SEE_ALL_TOP))
                DiaryButton(stringResource(Res.string.plus_see_all), onSeeAll, kind = DiaryButtonKind.Text, size = DiaryButtonSize.Header)
                Spacer(Modifier.height(DiarySpacing.x8))
                ManageCard(state, plusProduct, onStore, onUpgrade, onRetry)
                Spacer(Modifier.height(DiarySpacing.x3))
                PhraseText(
                    stringResource(Res.string.plus_manage_note),
                    modifier = Modifier.fillMaxWidth(),
                    style = typography.caption.copy(
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center,
                        lineBreak = CenteredLineBreak
                    )
                )
            }
        }
    }
}

/** 요금 줄, 월 구독자의 1년으로 바꾸기, 구독 관리 줄을 한 테두리 카드에(Figma "Plus 관리 카드") */
@Composable
private fun ManageCard(state: PlusUiState, plusProduct: ProductId?, onStore: () -> Unit, onUpgrade: () -> Unit, onRetry: () -> Unit) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    val price = plusProduct?.let { state.price(it) }?.label()
    val monthly = plusProduct == ProductId.PLUS_MONTHLY
    val savings = state.savingsPercent
    // 월 구독자의 1년 바꾸기 줄. 1년 가격을 받았으면 바꾸기, 받지 못했으면 다시 시도
    val switchLine: (@Composable () -> Unit)? =
        when {
            !monthly -> null

            state.price(ProductId.PLUS_YEARLY) != null -> {
                {
                    ManageSwitchLine(
                        savings?.let { stringResource(Res.string.plus_upgrade, it) } ?: stringResource(Res.string.plus_upgrade_plain),
                        stringResource(Res.string.plus_upgrade_action),
                        onUpgrade,
                        enabled = !state.busy
                    )
                }
            }

            !state.loading -> {
                {
                    ManageSwitchLine(
                        stringResource(Res.string.plus_no_store),
                        stringResource(Res.string.plus_retry),
                        onRetry,
                        enabled = true
                    )
                }
            }

            else -> null
        }
    Column(
        Modifier
            .fillMaxWidth()
            .clip(DiaryShapes.r16)
            .border(DiaryArtSize.planBorder, colors.line, DiaryShapes.r16)
            .padding(vertical = DiarySpacing.x1)
    ) {
        // 가격을 받는 동안에도 요금 줄 자리를 둠. 값만 깜빡이는 자리로 두어 카드가 늦게 커지지 않게
        val priceLoading = price == null && state.loading && plusProduct != null
        if (price != null || priceLoading || switchLine != null) {
            if (price != null || priceLoading) {
                // 바꾸기 줄은 요금 줄에 붙은 한 묶음
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = DiarySpacing.x4)
                        .padding(top = DiarySpacing.x3_5, bottom = if (switchLine != null) Dp.Hairline else DiarySpacing.x3_5),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PhraseText(
                        stringResource(Res.string.plus_manage_price),
                        modifier = Modifier.weight(1f),
                        style = typography.body.copy(color = colors.textPrimary)
                    )
                    if (price != null) {
                        PhraseText(
                            stringResource(if (monthly) Res.string.plus_price_monthly else Res.string.plus_price, price),
                            style = typography.bodyStrong.copy(color = colors.textPrimary)
                        )
                    } else {
                        val line = with(LocalDensity.current) { typography.bodyStrong.lineHeight.toDp() }
                        DiarySkeleton(Modifier.width(DiarySpacing.x14 + DiarySpacing.x6)) {
                            Box(Modifier.height(line), contentAlignment = Alignment.Center) {
                                SkeletonLine(Modifier.fillMaxWidth(), line / 2)
                            }
                        }
                    }
                }
            }
            switchLine?.invoke()
            Box(Modifier.fillMaxWidth().padding(horizontal = DiarySpacing.x4).height(DiaryArtSize.planBorder).background(colors.line))
        }
        val storePress = remember { MutableInteractionSource() }
        Row(
            Modifier
                .fillMaxWidth()
                .diaryPress(storePress, colors.textPrimary)
                .clickable(interactionSource = storePress, indication = null, role = Role.Button, onClick = onStore)
                .padding(horizontal = DiarySpacing.x4, vertical = DiarySpacing.x3_5),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x0_5)) {
                PhraseText(stringResource(Res.string.plus_manage_store), style = typography.body.copy(color = colors.textPrimary))
                PhraseText(stringResource(Res.string.plus_manage_store_body), style = typography.caption.copy(color = colors.textSecondary))
            }
            DiaryIcon(DiaryIcons.ChevronRight, contentDescription = null, tint = colors.textTertiary, size = DiaryIconSize.i20)
        }
    }
}

/** 관리 카드의 한 줄 안내와 오른쪽 글자 버튼 */
@Composable
private fun ManageSwitchLine(text: String, action: String, onClick: () -> Unit, enabled: Boolean) {
    val colors = DiaryTheme.colors
    Row(Modifier.fillMaxWidth().padding(start = DiarySpacing.x4, end = DiarySpacing.x1), verticalAlignment = Alignment.CenterVertically) {
        PhraseText(text, modifier = Modifier.weight(1f), style = DiaryTheme.typography.caption.copy(color = colors.textSecondary))
        DiaryButton(action, onClick, kind = DiaryButtonKind.Text, size = DiaryButtonSize.Header, enabled = enabled)
    }
}

/**
 * 혜택 한 줄(모든 혜택 시트)
 * 무엇을 받는지 한 문장으로 덧붙임
 */
@Composable
private fun OwnedBenefit(benefit: PlusBenefit, new: Boolean = false) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    Row(horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x3), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(DiarySpacing.x10).clip(DiaryShapes.full).background(colors.selected),
            contentAlignment = Alignment.Center
        ) {
            DiaryIcon(benefit.icon, contentDescription = null, tint = colors.accentText, size = DiaryIconSize.i20)
        }
        Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x0_5)) {
            BenefitName(benefit, typography.bodyStrong.copy(color = colors.textPrimary), new)
            PhraseText(stringResource(benefit.body), style = typography.caption.copy(color = colors.textSecondary))
        }
    }
}

private val PlusBenefit.icon: ImageVector
    get() = when (this) {
        PlusBenefit.AD_FREE -> DiaryIcons.ShieldCheck
        PlusBenefit.PHOTOS -> DiaryIcons.Image
        PlusBenefit.THEME -> DiaryIcons.Palette
        PlusBenefit.STATS -> DiaryIcons.TabInsight
        PlusBenefit.CHECKLIST -> DiaryIcons.Checklist
        PlusBenefit.LIST_FORMATTING -> DiaryIcons.TextColor
        PlusBenefit.MOOD_THEME -> DiaryIcons.Smile
    }

private val PlusBenefit.title: StringResource
    get() = when (this) {
        PlusBenefit.AD_FREE -> Res.string.plus_ads_title
        PlusBenefit.PHOTOS -> Res.string.plus_photos_title
        PlusBenefit.THEME -> Res.string.plus_theme_title
        PlusBenefit.STATS -> Res.string.plus_stats_title
        PlusBenefit.CHECKLIST -> Res.string.plus_checklist_title
        PlusBenefit.LIST_FORMATTING -> Res.string.plus_format_title
        PlusBenefit.MOOD_THEME -> Res.string.plus_mood_theme_title
    }

private val PlusBenefit.body: StringResource
    get() = when (this) {
        PlusBenefit.AD_FREE -> Res.string.plus_ads_body
        PlusBenefit.PHOTOS -> Res.string.plus_photos_body
        PlusBenefit.THEME -> Res.string.plus_theme_body
        PlusBenefit.STATS -> Res.string.plus_stats_body
        PlusBenefit.CHECKLIST -> Res.string.plus_checklist_body
        PlusBenefit.LIST_FORMATTING -> Res.string.plus_format_body
        PlusBenefit.MOOD_THEME -> Res.string.plus_mood_theme_body
    }
