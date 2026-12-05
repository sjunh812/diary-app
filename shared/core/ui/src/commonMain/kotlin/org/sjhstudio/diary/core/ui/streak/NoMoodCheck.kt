package org.sjhstudio.diary.core.ui.streak

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import org.sjhstudio.diary.core.designsystem.component.DiaryIcon
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme

/**
 * 기분 없이 쓴 날(Figma `mood/none-check`, 스펙 016 FR-005)
 * 앱 안은 옅은 테마 색 원에 테마 글자색 체크, 공유 이미지는 배경을 따른 색
 * 글줄 원은 무표정 얼굴처럼 읽혀 쓰지 않음
 * 체크 선은 얼굴의 눈·입과 같은 굵기. 굵은 작은 체크는 얼굴 사이에서 튐
 */
@Composable
fun NoMoodCheck(
    size: Dp,
    modifier: Modifier = Modifier,
    circle: Color = DiaryTheme.colors.selected,
    check: Color = DiaryTheme.colors.accentText
) {
    Box(modifier.size(size).clip(DiaryShapes.full).background(circle), contentAlignment = Alignment.Center) {
        DiaryIcon(DiaryIcons.CheckSelected, contentDescription = null, tint = check, size = size * CHECK_RATIO)
    }
}

// 원 28 안의 체크 16
private const val CHECK_RATIO = 16f / 28f
