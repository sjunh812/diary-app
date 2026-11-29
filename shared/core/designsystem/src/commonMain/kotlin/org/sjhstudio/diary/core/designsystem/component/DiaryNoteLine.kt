package org.sjhstudio.diary.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme

// 누르는 칸 48에서 보이는 면 30(글 18 + 위아래 6)을 뺀 반
private val ACTION_OUTSET = 9.dp

/**
 * 칸 아래 안내 한 줄
 * 아이콘·빨강 없이 `caption` 글 뒤에 점 세 개나 글자 버튼 하나
 * 버튼은 누르는 칸 48, 보이는 면 위아래 6·좌우 8·모서리 10, 글과 4. 누르는 칸이 앞 글을 덮지 않음
 */
@Composable
fun DiaryNoteLine(
    text: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: () -> Unit = {},
    loading: Boolean = false,
    animated: Boolean = true
) {
    val colors = DiaryTheme.colors
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        PhraseText(text, DiaryTheme.typography.caption.copy(color = colors.textSecondary), Modifier.weight(1f, fill = false))
        if (loading) DiaryLoadingDots(colors.textSecondary, Modifier.padding(start = DiarySpacing.x2), animated)
        if (action != null) {
            val press = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .padding(start = DiarySpacing.x1)
                    .diaryTouchOutset(vertical = ACTION_OUTSET)
                    .heightIn(min = DiarySpacing.minTouchTarget)
                    .clickable(interactionSource = press, indication = null, role = Role.Button, onClick = onAction),
                contentAlignment = Alignment.Center
            ) {
                BasicText(
                    action,
                    style = DiaryTheme.typography.captionStrong.copy(color = colors.accentText),
                    maxLines = 1,
                    modifier =
                        Modifier
                            .diaryPress(press, colors.textPrimary, DiaryShapes.r10)
                            .padding(horizontal = DiarySpacing.x2, vertical = DiarySpacing.x1_5)
                )
            }
        }
    }
}
