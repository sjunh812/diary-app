package org.sjhstudio.diary.feature.welcome

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonPair
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonSize
import org.sjhstudio.diary.core.designsystem.component.PhraseText
import org.sjhstudio.diary.core.designsystem.theme.DiaryArtSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.MoodTheme
import org.sjhstudio.diary.core.ui.LocalMoodLook
import org.sjhstudio.diary.core.ui.MoodFace
import org.sjhstudio.diary.core.ui.ShownMoodLook
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.feature.welcome.resources.Res
import org.sjhstudio.diary.feature.welcome.resources.intro_close
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_body
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_open
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_point_moods
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_point_themes
import org.sjhstudio.diary.feature.welcome.resources.intro_mood_title

/** 안내 하나의 내용. 새 안내는 [content]에 한 줄 더함 */
private class IntroContent(
    val title: StringResource,
    val body: StringResource,
    val points: List<StringResource>,
    val open: StringResource,
    val faces: List<Pair<MoodTheme, Mood>>
)

/** 안내 제목. 개발자 모드가 안내 목록을 그릴 때 씀 */
@Composable
fun FeatureIntro.title(): String = stringResource(content().title)

private fun FeatureIntro.content(): IntroContent = when (this) {
    // 테마 다섯과 좋은 기분 다섯. 색이 겹치지 않게 고름
    FeatureIntro.MOOD_THEMES ->
        IntroContent(
            title = Res.string.intro_mood_title,
            body = Res.string.intro_mood_body,
            points = listOf(Res.string.intro_mood_point_moods, Res.string.intro_mood_point_themes),
            open = Res.string.intro_mood_open,
            faces =
                listOf(
                    MoodTheme.DOODLE to Mood.EXCITED,
                    MoodTheme.SHAPE to Mood.LAUGH,
                    MoodTheme.VEGGIE to Mood.COOL,
                    MoodTheme.GOUACHE to Mood.CALM,
                    MoodTheme.BUBBLE to Mood.GOOD
                )
        )
}

/**
 * 업데이트 뒤 한 번 띄우는 새 기능 안내 시트(Figma "새 기능 안내 (W6)")
 * 광고·가격·결제 버튼 없음. 주 버튼은 그 기능을 여는 것 하나
 */
@Composable
fun FeatureIntroSheet(intro: FeatureIntro, onOpen: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val content = remember(intro) { intro.content() }
    val colors = DiaryTheme.colors
    val type = DiaryTheme.typography
    DiaryBottomSheet(
        onDismiss = onDismiss,
        modifier = modifier,
        title = stringResource(content.title),
        description = stringResource(content.body),
        art = { IntroFaces(content.faces) }
    ) {
        val line = with(LocalDensity.current) { type.body.lineHeight.toDp() }
        // 설명과 점 줄은 다른 묶음이라 기본 간격보다 조금 더 띄움
        Column(Modifier.padding(top = DiarySpacing.x1), verticalArrangement = Arrangement.spacedBy(DiarySpacing.x3)) {
            content.points.forEach { point ->
                Row(horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2_5)) {
                    Box(Modifier.height(line), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(DiaryArtSize.introDot).clip(DiaryShapes.full).background(colors.accentIcon))
                    }
                    PhraseText(text = stringResource(point), style = type.body.copy(color = colors.textPrimary))
                }
            }
        }
        // 버튼 아래가 32라 위도 32. 24면 버튼이 점 줄에 붙어 보임
        DiaryButtonPair(
            secondary = stringResource(Res.string.intro_close),
            onSecondary = onDismiss,
            primary = stringResource(content.open),
            onPrimary = onOpen,
            modifier = Modifier.padding(top = DiarySpacing.x2),
            size = DiaryButtonSize.XLarge
        )
    }
}

/**
 * 테마마다 얼굴 하나씩 왼쪽부터 차례로 튀어 오르듯 나타남. 2초 안에 멈춤
 * 동작 줄이기에서는 처음부터 다 보임
 */
@Composable
private fun IntroFaces(faces: List<Pair<MoodTheme, Mood>>) {
    val reduceMotion = rememberReduceMotion()
    val shown = remember(faces) { faces.map { Animatable(if (reduceMotion) 1f else 0f) } }
    LaunchedEffect(shown) {
        shown.forEachIndexed { index, value ->
            launch {
                delay(FACE_STAGGER_MILLIS * index)
                value.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
            }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .height(DiaryArtSize.introHeight)
            .clip(DiaryShapes.r20)
            .background(DiaryTheme.colors.sunken)
            .padding(horizontal = DiarySpacing.x6),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        faces.forEachIndexed { index, (theme, mood) ->
            CompositionLocalProvider(LocalMoodLook provides ShownMoodLook(theme = theme)) {
                MoodFace(
                    mood,
                    if (theme == MoodTheme.GOUACHE) DiaryArtSize.introFace * GOUACHE_SCALE else DiaryArtSize.introFace,
                    Modifier.graphicsLayer {
                        val progress = shown[index].value
                        alpha = progress.coerceIn(0f, 1f)
                        scaleX = FACE_START_SCALE + (1f - FACE_START_SCALE) * progress
                        scaleY = scaleX
                    }
                )
            }
        }
    }
}

private const val FACE_STAGGER_MILLIS = 80L
private const val FACE_START_SCALE = 0.6f

/** 과슈 붓 그림은 칸 안 여백이 적어 다른 테마보다 커 보임(Figma 그림 칸과 같게 줄임) */
private const val GOUACHE_SCALE = 0.85f
