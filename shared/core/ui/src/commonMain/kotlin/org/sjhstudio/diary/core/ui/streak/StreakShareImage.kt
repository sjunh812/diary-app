package org.sjhstudio.diary.core.ui.streak

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiaryShareBackground
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryStreakSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.core.ui.resources.Res
import org.sjhstudio.diary.core.ui.resources.share_app_icon
import org.sjhstudio.diary.core.ui.resources.share_app_name
import org.sjhstudio.diary.core.ui.resources.share_image_streak
import org.sjhstudio.diary.core.ui.resources.share_image_streak_title
import org.sjhstudio.diary.core.ui.resources.share_image_written
import org.sjhstudio.diary.core.ui.resources.share_image_written_title

/**
 * 공유 이미지(Figma "S1-e · 공유 화면", 스펙 016 FR-007)
 * 그림, 숫자, 제목, 앱 아이콘과 이름만. 일기 내용·사진·장소는 넣지 않음(헌법 II)
 * 글꼴은 앱에서 고른 글꼴. [DiaryStreakSize.shareFrame] 폭 기준으로 배치
 */
@Composable
fun StreakShareImage(
    anniversary: Anniversary,
    art: StreakArt?,
    background: DiaryShareBackground,
    ratio: ShareRatio,
    modifier: Modifier = Modifier
) {
    val type = DiaryTheme.typography
    val (number, title) = shareWords(anniversary)
    val frame = DiaryStreakSize.shareFrame
    val vertical = if (ratio == ShareRatio.Story) DiarySpacing.x6 else DiarySpacing.x4
    Column(
        modifier
            .size(frame, frame * ratio.heightPerWidth)
            .background(background.background)
            .padding(horizontal = DiarySpacing.x4, vertical = vertical),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 그림이 커도 앱 이름이 제목에 붙지 않게 사이를 늘 둠
        Box(Modifier.weight(1f).fillMaxWidth().padding(bottom = DiarySpacing.x6), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (art != null) {
                    // 1:1에서 그림이 크면 줄여 넣음
                    ScaleToFit(Modifier.weight(1f, fill = false)) {
                        StreakArtDrawing(art, StreakArtColors.share(background))
                    }
                    Spacer(Modifier.height(DiarySpacing.x4))
                }
                BasicText(number, style = type.title1.copy(color = background.text, textAlign = TextAlign.Center), maxLines = 1)
                BasicText(
                    title,
                    Modifier.padding(top = DiarySpacing.x1),
                    style = type.body.copy(color = background.textSecondary, textAlign = TextAlign.Center)
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x1_5)) {
            Image(
                painterResource(Res.drawable.share_app_icon),
                contentDescription = null,
                modifier = Modifier.size(DiaryStreakSize.shareIcon).clip(RoundedCornerShape(DiaryStreakSize.shareIconRadius))
            )
            BasicText(stringResource(Res.string.share_app_name), style = type.caption.copy(color = background.textSecondary), maxLines = 1)
        }
    }
}

/**
 * 공유 화면 미리보기. 주어진 폭에 맞춰 [StreakShareImage]를 줄여 보이고
 * 같은 그림을 [layer]에 저장 폭(1080px)으로 담아 둠. 미리보기와 보낼 이미지가 늘 같음
 * 큰 글자 설정과 상관없이 같은 배치
 */
@Composable
fun StreakShareCanvas(
    anniversary: Anniversary,
    art: StreakArt?,
    background: DiaryShareBackground,
    ratio: ShareRatio,
    layer: GraphicsLayer,
    modifier: Modifier = Modifier
) {
    val (number, title) = shareWords(anniversary)
    BoxWithConstraints(
        modifier
            .aspectRatio(1f / ratio.heightPerWidth)
            .clip(DiaryShapes.r20)
            .clearAndSetSemantics { contentDescription = "$number $title" },
        contentAlignment = Alignment.Center
    ) {
        val pixels = DiaryStreakSize.SHARE_PIXELS.toFloat()
        val preview = constraints.maxWidth / pixels
        CompositionLocalProvider(LocalDensity provides Density(pixels / DiaryStreakSize.shareFrame.value, fontScale = 1f)) {
            StreakShareImage(
                anniversary,
                art,
                background,
                ratio,
                Modifier
                    .wrapContentSize(unbounded = true)
                    .graphicsLayer {
                        scaleX = preview
                        scaleY = preview
                    }.drawWithContent {
                        layer.record { this@drawWithContent.drawContent() }
                        drawLayer(layer)
                    }
            )
        }
    }
}

/** 숫자와 제목. "7일째"·"매일 일기를 썼어요", 쓴 날이면 "1,000일"·"지금까지 일기를 썼어요" */
@Composable
private fun shareWords(anniversary: Anniversary): Pair<String, String> = when (anniversary) {
    is Anniversary.StreakDays ->
        pluralStringResource(Res.plurals.share_image_streak, anniversary.days, anniversary.days.grouped()) to
            stringResource(Res.string.share_image_streak_title)

    is Anniversary.WrittenDays ->
        pluralStringResource(Res.plurals.share_image_written, anniversary.days, anniversary.days.grouped()) to
            stringResource(Res.string.share_image_written_title)
}
