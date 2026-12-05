package org.sjhstudio.diary.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiaryButton
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonPair
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonSize
import org.sjhstudio.diary.core.designsystem.component.DiaryChip
import org.sjhstudio.diary.core.designsystem.component.DiarySheetTextButton
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBar
import org.sjhstudio.diary.core.designsystem.component.diaryPress
import org.sjhstudio.diary.core.designsystem.component.diaryTouchOutset
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryStreakSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.ui.launchSafely
import org.sjhstudio.diary.core.ui.rememberShareImage
import org.sjhstudio.diary.core.ui.streak.ShareRatio
import org.sjhstudio.diary.core.ui.streak.StreakShareCanvas
import org.sjhstudio.diary.feature.home.resources.Res
import org.sjhstudio.diary.feature.home.resources.streak_share_apricot
import org.sjhstudio.diary.feature.home.resources.streak_share_background
import org.sjhstudio.diary.feature.home.resources.streak_share_blossom
import org.sjhstudio.diary.feature.home.resources.streak_share_button
import org.sjhstudio.diary.feature.home.resources.streak_share_failed
import org.sjhstudio.diary.feature.home.resources.streak_share_lavender
import org.sjhstudio.diary.feature.home.resources.streak_share_mist
import org.sjhstudio.diary.feature.home.resources.streak_share_night
import org.sjhstudio.diary.feature.home.resources.streak_share_paper
import org.sjhstudio.diary.feature.home.resources.streak_share_ratio
import org.sjhstudio.diary.feature.home.resources.streak_share_remove_ads
import org.sjhstudio.diary.feature.home.resources.streak_share_reward_body
import org.sjhstudio.diary.feature.home.resources.streak_share_reward_cancel
import org.sjhstudio.diary.feature.home.resources.streak_share_reward_title
import org.sjhstudio.diary.feature.home.resources.streak_share_reward_watch
import org.sjhstudio.diary.feature.home.resources.streak_share_sage
import org.sjhstudio.diary.feature.home.resources.streak_share_square
import org.sjhstudio.diary.feature.home.resources.streak_share_story
import org.sjhstudio.diary.feature.home.resources.streak_share_title

/**
 * 연속 기록 공유 화면(Figma "S1-e · 공유 화면", 스펙 016 US3-6·7)
 * [adFreeSheet]는 앱 틀이 넘기는 광고 제거 시트("영상 보고 하루만 없애기" 없이). 닫히면 받은 함수를 부름
 * 이미지를 못 만들면 [showText]로 알림
 */
@Composable
fun StreakShareRoute(
    target: StreakShareTarget,
    onBack: () -> Unit,
    adFreeSheet: @Composable (onDismiss: () -> Unit) -> Unit,
    showText: (String) -> Unit
) {
    val viewModel = koinViewModel<StreakShareViewModel>(key = target.toString(), parameters = { parametersOf(target) })
    val state by viewModel.state.collectAsStateWithLifecycle()
    val layer = rememberGraphicsLayer()
    val shareImage = rememberShareImage()
    val notify by rememberUpdatedState(showText)
    val failed = stringResource(Res.string.streak_share_failed)
    LaunchedEffect(viewModel, layer) {
        viewModel.shares.collect {
            // 그림을 담지 못해도(메모리 부족 등) 앱을 끄지 않고 알림. 하나씩 차례로
            launchSafely(onFailure = { notify(failed) }) {
                if (!shareImage(layer.toImageBitmap())) notify(failed)
            }.join()
            viewModel.shareOpened()
        }
    }
    StreakShareScreen(
        state = state,
        layer = layer,
        onBack = onBack,
        onBackground = viewModel::pickBackground,
        onRatio = viewModel::pickRatio,
        onShare = viewModel::share,
        onCancelReward = viewModel::cancelReward,
        onWatch = viewModel::watch,
        onRemoveAds = viewModel::removeAds
    )
    if (state.adFreeSheet) adFreeSheet(viewModel::adFreeClosed)
}

@Composable
internal fun StreakShareScreen(
    state: StreakShareUiState,
    layer: GraphicsLayer,
    onBack: () -> Unit,
    onBackground: (DiaryShareBackground) -> Unit,
    onRatio: (ShareRatio) -> Unit,
    onShare: () -> Unit,
    onCancelReward: () -> Unit,
    onWatch: () -> Unit,
    onRemoveAds: () -> Unit
) {
    val gutter = LocalScreenGutter.current
    Column(
        Modifier.fillMaxSize().background(DiaryTheme.colors.canvas).systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DiaryTopBar(title = stringResource(Res.string.streak_share_title), onBack = onBack)
        PreviewAndOptions(
            modifier = Modifier.weight(1f),
            preview = {
                Box(Modifier.fillMaxSize().padding(horizontal = gutter, vertical = DiarySpacing.x4), contentAlignment = Alignment.Center) {
                    val anniversary = state.anniversary
                    if (anniversary != null) StreakShareCanvas(anniversary, state.art, state.background, state.ratio, layer)
                }
            },
            options = {
                Column(Modifier.widthIn(max = DiaryWriteSize.settingsMax).fillMaxWidth().padding(horizontal = gutter)) {
                    OptionGroup(stringResource(Res.string.streak_share_background)) {
                        // 아래 칩처럼 왼쪽부터. 좁은 폰은 다음 줄로
                        FlowRow(
                            Modifier.selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2),
                            verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)
                        ) {
                            DiaryShareBackground.entries.forEach { background ->
                                Swatch(background, selected = background == state.background, onClick = { onBackground(background) })
                            }
                        }
                    }
                    OptionGroup(stringResource(Res.string.streak_share_ratio)) {
                        Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
                            ShareRatio.entries.forEach { ratio ->
                                DiaryChip(stringResource(ratio.label()), selected = ratio == state.ratio, onClick = {
                                    onRatio(ratio)
                                }, role = Role.RadioButton)
                            }
                        }
                    }
                }
            }
        )
        DiaryButton(
            stringResource(Res.string.streak_share_button),
            onShare,
            Modifier
                .widthIn(max = DiaryWriteSize.settingsMax)
                .fillMaxWidth()
                .padding(start = gutter, end = gutter, top = DiarySpacing.x8, bottom = DiarySpacing.x6),
            size = DiaryButtonSize.XLarge,
            enabled = state.anniversary != null,
            loading = state.preparing || state.sharing
        )
    }
    if (state.rewardSheet) RewardSheet(state.watching, onCancelReward, onWatch, onRemoveAds)
}

/**
 * 미리보기는 남는 높이를 채우되 [DiaryStreakSize.sharePreviewMin]보다 작아지지 않음
 * 가로 폰처럼 모자라면 고르기와 함께 스크롤
 */
@Composable
private fun PreviewAndOptions(preview: @Composable () -> Unit, options: @Composable () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val viewport = constraints.maxHeight
        Layout(
            content = {
                Box { preview() }
                Box(contentAlignment = Alignment.Center) { options() }
            },
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
        ) { measurables, outer ->
            val width = outer.maxWidth
            val optionsPlaced = measurables[1].measure(Constraints(minWidth = width, maxWidth = width))
            val previewHeight = maxOf(DiaryStreakSize.sharePreviewMin.roundToPx(), viewport - optionsPlaced.height)
            val previewPlaced = measurables[0].measure(Constraints.fixed(width, previewHeight))
            layout(width, previewHeight + optionsPlaced.height) {
                previewPlaced.place(0, 0)
                optionsPlaced.place(0, previewHeight)
            }
        }
    }
}

/** 이름 줄과 그 아래 고르기. 긴 언어와 큰 글자에서도 이름이 견본을 밀지 않음 */
@Composable
private fun OptionGroup(label: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = DiarySpacing.x2), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
        BasicText(label, style = DiaryTheme.typography.label.copy(color = DiaryTheme.colors.textPrimary))
        content()
    }
}

/**
 * 배경 견본. 원 32에 고리 자리까지 40, 누르는 곳은 바깥으로 넓혀 48
 * 옅은 색은 바탕과 갈리게 가는 테두리. 고르면 2 띄운 브랜드색 고리(쓰기 화면 글자색 견본과 같음)
 */
@Composable
private fun Swatch(background: DiaryShareBackground, selected: Boolean, onClick: () -> Unit) {
    val colors = DiaryTheme.colors
    val name = stringResource(background.label())
    val interaction = remember { MutableInteractionSource() }
    val outset = (DiarySpacing.minTouchTarget - SWATCH_SLOT) / 2
    Box(
        Modifier
            .diaryTouchOutset(horizontal = outset, vertical = outset)
            .selectable(selected, interactionSource = interaction, indication = null, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = name }
            .padding(outset)
    ) {
        Box(
            Modifier
                .size(SWATCH_SLOT)
                .diaryPress(interaction, colors.textPrimary, DiaryShapes.full)
                .then(if (selected) Modifier.border(DiaryStreakSize.shareSwatchRing, colors.accent, DiaryShapes.full) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                Modifier
                    .size(DiaryStreakSize.shareSwatch)
                    .clip(DiaryShapes.full)
                    .background(background.background)
                    .border(DiarySpacing.hairline, colors.line, DiaryShapes.full)
            )
        }
    }
}

/** 고리와 원 사이 2를 띄운 고리 자리 */
private val SWATCH_SLOT = DiaryStreakSize.shareSwatch + (DiaryStreakSize.shareSwatchRing + DiarySpacing.x0_5) * 2

/** 무료 사용자의 광고 안내 시트(Figma "광고 안내 시트") */
@Composable
private fun RewardSheet(watching: Boolean, onCancel: () -> Unit, onWatch: () -> Unit, onRemoveAds: () -> Unit) {
    DiaryBottomSheet(
        onCancel,
        title = stringResource(Res.string.streak_share_reward_title),
        description = stringResource(Res.string.streak_share_reward_body)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
            DiaryButtonPair(
                secondary = stringResource(Res.string.streak_share_reward_cancel),
                onSecondary = onCancel,
                primary = stringResource(Res.string.streak_share_reward_watch),
                onPrimary = onWatch,
                size = DiaryButtonSize.XLarge,
                primaryLoading = watching
            )
            DiarySheetTextButton(
                stringResource(Res.string.streak_share_remove_ads),
                onRemoveAds,
                Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

private fun DiaryShareBackground.label(): StringResource = when (this) {
    DiaryShareBackground.Paper -> Res.string.streak_share_paper
    DiaryShareBackground.Apricot -> Res.string.streak_share_apricot
    DiaryShareBackground.Blossom -> Res.string.streak_share_blossom
    DiaryShareBackground.Sage -> Res.string.streak_share_sage
    DiaryShareBackground.Mist -> Res.string.streak_share_mist
    DiaryShareBackground.Night -> Res.string.streak_share_night
    else -> Res.string.streak_share_lavender
}

private fun ShareRatio.label(): StringResource = when (this) {
    ShareRatio.Story -> Res.string.streak_share_story
    ShareRatio.Square -> Res.string.streak_share_square
}
