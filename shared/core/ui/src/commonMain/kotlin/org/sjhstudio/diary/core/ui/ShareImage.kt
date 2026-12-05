package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/**
 * 시스템 공유 창으로 그림(PNG) 보내기
 * 사용자가 고른 곳으로만 나감(헌법 II). 공유 창을 열었으면 참
 * 잠시 만든 파일은 다음 공유와 화면을 떠날 때 지움
 */
@Composable
expect fun rememberShareImage(): suspend (ImageBitmap) -> Boolean
