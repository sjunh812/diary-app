package org.sjhstudio.diary.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme

/** 시트 최대 높이. 창 높이 대비 비율(`docs/design.md` 바텀 시트) */
private const val MAX_HEIGHT_RATIO = 0.9f

/**
 * 시트 안 두 버튼이 스스로 더 띄우는 위 여백
 * 시트 기본 간격 12에 더해 글과 버튼 사이가 24.
 * 시트마다 버튼을 슬롯으로 넘기지 않게 버튼 쪽에서 판단
 */
internal val LocalSheetButtonGap = staticCompositionLocalOf { 0.dp }

/** [DiaryBottomSheet] 내용이 받는 범위 */
interface DiarySheetScope : ColumnScope {
    /**
     * 시트 안 버튼으로 닫기. 내려가는 움직임 없이 바로 사라짐(밖 누르기·끌어내리기만 내려감)
     * 시트의 onDismiss를 부름
     */
    fun close()
}

private class SheetScope(column: ColumnScope, private val onClose: () -> Unit) :
    DiarySheetScope,
    ColumnScope by column {
    override fun close() = onClose()
}

/**
 * 떠 있는 바텀 시트(`docs/design.md` 바텀 시트, TDS BottomSheet, SEED 최대 폭 480)
 * 좌우·아래 10 띄움 · 모서리 28 · 손잡이 48×4 · 안쪽 24, 아래 32 · 제목 title2 · 폭 최대 480 · 높이 최대 90%.
 * 아래는 내용 사이(12~20)보다 넓어야 내용이 끝난 게 보임
 * 내용이 90%를 넘으면 손잡이는 두고 내용만 스크롤. 낮은 폰과 가로 화면에서 아래 버튼이 잘리지 않음
 * 내용 사이 12, 글과 두 버튼 사이 24.
 * 내용에 지연 목록이나 세로 `weight`를 넣지 않음
 * [art]는 제목 위 그림. 그림과 제목 사이는 24(결제 화면과 같음)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    art: (@Composable () -> Unit)? = null,
    content: @Composable DiarySheetScope.() -> Unit
) {
    val colors = DiaryTheme.colors
    val maxHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } * MAX_HEIGHT_RATIO
    DismissBehindKeyboard()
    var typingInside by remember { mutableStateOf(false) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        scrimColor = colors.scrim,
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        modifier = modifier
    ) {
        // 시트 안 입력칸에 커서가 있을 때만 키보드 위로 올라옴
        // 늘 키보드를 따르면 뒤 화면 키보드가 내려가는 동안 시트가 출렁이며 늦게 떠서,
        // 키보드 내리기와 시트 올리기를 동시에 함
        Box(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .then(if (typingInside) Modifier.imePadding() else Modifier)
                .onFocusChanged { typingInside = it.hasFocus },
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                        .widthIn(max = 480.dp)
                        .fillMaxWidth()
                        .heightIn(max = maxHeight)
                        .clip(DiaryShapes.r28)
                        .background(colors.surface)
                        .padding(top = DiarySpacing.x3)
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 48.dp, height = 4.dp)
                        .clip(DiaryShapes.full)
                        .background(colors.lineStrong)
                )
                CompositionLocalProvider(LocalSheetButtonGap provides DiarySpacing.x3) {
                    Column(
                        modifier =
                            Modifier
                                .weight(1f, fill = false)
                                .verticalScroll(rememberScrollState())
                                .padding(start = DiarySpacing.x6, end = DiarySpacing.x6, top = DiarySpacing.x5, bottom = DiarySpacing.x8),
                        verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)
                    ) {
                        if (art != null) {
                            Box(Modifier.padding(bottom = DiarySpacing.x3)) { art() }
                        }
                        // 제목과 설명은 한 묶음이라 다른 내용보다 가깝게
                        if (title != null) {
                            Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
                                PhraseText(text = title, style = DiaryTheme.typography.title2.copy(color = colors.textPrimary))
                                if (description != null) {
                                    PhraseText(text = description, style = DiaryTheme.typography.body.copy(color = colors.textSecondary))
                                }
                            }
                        }
                        SheetScope(this, onDismiss).content()
                    }
                }
            }
        }
    }
}

/**
 * 시트 안의 동작 줄(`docs/design.md` 누름)
 * 글자는 시트 안쪽 선에 맞추고, 누름 면은 양옆 12 나와 글자에 여백이 보임
 * 면이 줄 폭과 같으면 아이콘이 면 끝에 붙어 보임
 */
@Composable
fun DiarySheetAction(icon: ImageVector, label: String, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val outset = DiarySpacing.x3.roundToPx()
                val width = constraints.maxWidth + outset * 2
                val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
                layout(constraints.maxWidth, placeable.height) { placeable.place(-outset, 0) }
            }
            .diaryPress(interaction, DiaryTheme.colors.textPrimary, DiaryShapes.r12)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .padding(horizontal = DiarySpacing.x3, vertical = DiarySpacing.x3),
        horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DiaryIcon(icon, contentDescription = null, tint = tint)
        BasicText(label, style = DiaryTheme.typography.body.copy(color = tint))
    }
}

/**
 * 시트 맨 아래 글자 버튼(`docs/design.md` 바텀 시트)
 * 누르는 칸 48은 그대로 두고 글자 아래 빈칸만큼 자리를 덜 차지해, 글자 아래 보이는 여백이 시트 아래 32와 같음.
 * 빈칸까지 자리를 차지하면 글자 아래가 44로 벌어져 버튼이 따로 떨어져 보임
 * 다른 길로 가는 버튼은 [DiaryButtonKind.Text], 지우거나 물러서는 버튼은 [DiaryButtonKind.QuietText]
 */
@Composable
fun DiarySheetTextButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: DiaryButtonKind = DiaryButtonKind.Text) {
    val line = DiaryTheme.typography.headline.lineHeight
    DiaryButton(
        text,
        onClick,
        modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            val blank = ((DiarySpacing.minTouchTarget.toPx() - line.toPx()) / 2).toInt().coerceAtLeast(0)
            layout(placeable.width, placeable.height - blank) { placeable.place(0, 0) }
        },
        kind = kind
    )
}

/**
 * 시트 끝 동작 줄 묶음([DiarySheetAction])
 * 마지막 줄의 아래 안쪽 12만큼 자리를 덜 차지해 보이는 아래가 시트 아래 32와 같음
 */
@Composable
fun DiarySheetActions(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.trimBottom(DiarySpacing.x3), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3), content = content)
}

/**
 * 시트 끝 고르기 줄 묶음([DiarySheetChoiceRow]). 줄끼리 붙임
 * 마지막 줄의 아래 안쪽 14만큼 자리를 덜 차지해 보이는 아래가 시트 아래 32에 가까움
 */
@Composable
fun DiarySheetChoices(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().trimBottom(CHOICE_ROW_INSET), content = content)
}

/** 고르기 줄 위아래 안쪽(`DiarySettingsChoiceRow`) */
private val CHOICE_ROW_INSET = 14.dp

/** 아래 [blank]만큼 자리를 덜 차지함. 누르는 칸은 그대로 */
private fun Modifier.trimBottom(blank: Dp): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    layout(placeable.width, (placeable.height - blank.roundToPx()).coerceAtLeast(0)) { placeable.place(0, 0) }
}
