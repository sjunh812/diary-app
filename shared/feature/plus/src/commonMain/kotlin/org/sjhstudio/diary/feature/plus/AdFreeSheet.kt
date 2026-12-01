package org.sjhstudio.diary.feature.plus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiaryButton
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonKind
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonPair
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonSize
import org.sjhstudio.diary.core.designsystem.component.PhraseText
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.ProductId
import org.sjhstudio.diary.feature.plus.resources.Res
import org.sjhstudio.diary.feature.plus.resources.adfree_body
import org.sjhstudio.diary.feature.plus.resources.adfree_buy
import org.sjhstudio.diary.feature.plus.resources.adfree_close
import org.sjhstudio.diary.feature.plus.resources.adfree_day_off
import org.sjhstudio.diary.feature.plus.resources.adfree_price
import org.sjhstudio.diary.feature.plus.resources.adfree_title
import org.sjhstudio.diary.feature.plus.resources.plus_failed
import org.sjhstudio.diary.feature.plus.resources.plus_no_store
import org.sjhstudio.diary.feature.plus.resources.plus_pending
import org.sjhstudio.diary.feature.plus.resources.plus_retry

/**
 * 광고만 없애는 시트(Figma P2)
 * 광고의 ×를 누르면 열림
 * 온 화면은 그대로
 * [onDayOff]는 영상을 보고 하루만 없애는 길
 * 뷰모델이 오래 살아 처음 오프라인이었어도 열 때마다 가격을 다시 받음
 */
@Composable
fun AdFreeSheet(onDismiss: () -> Unit, onDayOff: (() -> Unit)? = null) {
    val viewModel = koinViewModel<PlusViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) { viewModel.load() }
    val dismiss by rememberUpdatedState(onDismiss)
    LaunchedEffect(viewModel) { viewModel.purchased.collect { if (it == ProductId.AD_FREE) dismiss() } }
    // 열 때와 닫을 때 지난 결과를 지움. 앱 틀의 뷰모델은 오래 살아 지난 실패가 남을 수 있음
    DisposableEffect(viewModel) {
        viewModel.failureShown()
        onDispose(viewModel::failureShown)
    }
    AdFreeSheetContent(
        state = state,
        onDismiss = onDismiss,
        onBuy = { viewModel.buy(ProductId.AD_FREE) },
        onRetry = viewModel::load,
        onDayOff = onDayOff
    )
}

@Composable
internal fun AdFreeSheetContent(
    state: PlusUiState,
    onDismiss: () -> Unit,
    onBuy: () -> Unit,
    onRetry: () -> Unit,
    onDayOff: (() -> Unit)? = null
) {
    val colors = DiaryTheme.colors
    val typography = DiaryTheme.typography
    val price = state.price(ProductId.AD_FREE)?.label()
    // 가격을 못 받으면 결제 버튼 자리가 곧 다시 시도
    val noPrice = price == null && !state.loading
    DiaryBottomSheet(onDismiss, title = stringResource(Res.string.adfree_title), description = stringResource(Res.string.adfree_body)) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)) {
            Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)) {
                if (price != null) {
                    BasicText(stringResource(Res.string.adfree_price, price), style = typography.title2.copy(color = colors.textPrimary))
                } else if (noPrice) {
                    PhraseText(stringResource(Res.string.plus_no_store), style = typography.body.copy(color = colors.textSecondary))
                }
                when (state.adFreeNotice) {
                    PlusMessage.Failed -> PhraseText(
                        stringResource(Res.string.plus_failed),
                        style = typography.body.copy(color = colors.danger)
                    )

                    PlusMessage.Pending -> PhraseText(
                        stringResource(Res.string.plus_pending),
                        style = typography.body.copy(color = colors.textSecondary)
                    )

                    else -> Unit
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
                DiaryButtonPair(
                    secondary = stringResource(Res.string.adfree_close),
                    onSecondary = { this@DiaryBottomSheet.close() },
                    primary = stringResource(if (noPrice) Res.string.plus_retry else Res.string.adfree_buy),
                    onPrimary = if (noPrice) onRetry else onBuy,
                    size = DiaryButtonSize.XLarge,
                    primaryEnabled = (noPrice || price != null) && !state.busy
                )
                if (onDayOff != null) {
                    DiaryButton(
                        stringResource(Res.string.adfree_day_off),
                        onDayOff,
                        Modifier.align(Alignment.CenterHorizontally),
                        kind = DiaryButtonKind.Text
                    )
                }
            }
        }
    }
}
