package org.sjhstudio.diary.core.ui.streak

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import kotlinx.datetime.LocalDate
import kotlinx.datetime.yearsUntil
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonPair
import org.sjhstudio.diary.core.designsystem.component.DiaryDialogFrame
import org.sjhstudio.diary.core.designsystem.component.PhraseText
import org.sjhstudio.diary.core.designsystem.theme.DiaryMotion
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryStreakSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.model.streakRange
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.core.ui.rememberDiaryDateFormat
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.core.ui.rememberToday
import org.sjhstudio.diary.core.ui.resources.Res
import org.sjhstudio.diary.core.ui.resources.anniversary_confirm
import org.sjhstudio.diary.core.ui.resources.anniversary_share
import org.sjhstudio.diary.core.ui.resources.anniversary_since_line
import org.sjhstudio.diary.core.ui.resources.anniversary_streak_title
import org.sjhstudio.diary.core.ui.resources.anniversary_week_line
import org.sjhstudio.diary.core.ui.resources.anniversary_written_line
import org.sjhstudio.diary.core.ui.resources.anniversary_written_title
import org.sjhstudio.diary.core.ui.resources.anniversary_years_line

/**
 * 기념일 카드(Figma "연속 기록 · 기념일 카드 (S1-e)", 스펙 016 US3)
 * 홈 위 가운데 대화상자. 그림이 차오르고 제목, 한 줄, [공유하기]·[확인]
 * [art]를 못 읽었으면 그림 칸 없이 글만
 * 바깥을 누르거나 뒤로 가면 [onDismiss]
 */
@Composable
fun AnniversaryCard(anniversary: Anniversary, art: StreakArt?, onShare: () -> Unit, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    DiaryDialogFrame(onDismiss, modifier, width = DiaryStreakSize.card) {
        AnniversaryCardContent(anniversary, art, onShare, onDismiss)
    }
}

/** 카드 안. 시험과 미리보기는 대화상자 없이 이것만 그림 */
@Composable
fun AnniversaryCardContent(
    anniversary: Anniversary,
    art: StreakArt?,
    onShare: () -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DiaryTheme.colors
    val type = DiaryTheme.typography
    val reduceMotion = rememberReduceMotion()
    // 동작 줄이기면 다 찬 그림부터
    val fill = remember(anniversary) { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(anniversary) { fill.animateTo(1f, tween(FILL_MILLIS, easing = DiaryMotion.decelerate)) }
    Column(modifier.fillMaxWidth().padding(DiarySpacing.x6), horizontalAlignment = Alignment.CenterHorizontally) {
        if (art != null) {
            StreakArtDrawing(
                art,
                StreakArtColors.app(),
                Modifier
                    .fillMaxWidth()
                    .clip(DiaryShapes.r20)
                    .background(colors.surfaceCard)
                    .padding(art.boxPadding()),
                progress = { fill.value }
            )
        }
        PhraseText(
            anniversaryTitle(anniversary),
            modifier = Modifier.then(if (art != null) Modifier.padding(top = DiarySpacing.x6) else Modifier).semantics { heading() },
            style = type.title1.copy(color = colors.textPrimary, textAlign = TextAlign.Center)
        )
        PhraseText(
            anniversaryLine(anniversary),
            modifier = Modifier.padding(top = DiarySpacing.x2),
            style = type.body.copy(color = colors.textSecondary, textAlign = TextAlign.Center)
        )
        DiaryButtonPair(
            secondary = stringResource(Res.string.anniversary_share),
            onSecondary = onShare,
            primary = stringResource(Res.string.anniversary_confirm),
            onPrimary = onConfirm,
            modifier = Modifier.padding(top = DiaryStreakSize.artPadding)
        )
    }
}

/** 카드 제목. "7일째 일기를 썼어요", "지금까지 일기를 1,000일 썼어요" */
@Composable
fun anniversaryTitle(anniversary: Anniversary): String = when (anniversary) {
    is Anniversary.StreakDays -> pluralStringResource(Res.plurals.anniversary_streak_title, anniversary.days, anniversary.days.grouped())
    is Anniversary.WrittenDays -> pluralStringResource(Res.plurals.anniversary_written_title, anniversary.days, anniversary.days.grouped())
}

/**
 * 카드 한 줄
 * 7일은 일주일, 1년까지는 첫날(해가 다르면 연도까지), 1년 넘으면 햇수와 첫날
 */
@Composable
fun anniversaryLine(anniversary: Anniversary): String {
    val dates = rememberDiaryDateFormat()
    val today = rememberToday()
    return when (anniversary) {
        is Anniversary.WrittenDays -> stringResource(Res.string.anniversary_written_line)

        is Anniversary.StreakDays -> {
            val start = anniversary.start
            val end = streakRange(start, anniversary.days).end
            val years = start.yearsUntil(end)
            when {
                anniversary.days == WEEK -> stringResource(Res.string.anniversary_week_line)
                years >= 1 -> pluralStringResource(Res.plurals.anniversary_years_line, years, years.grouped(), dates.fullDate(start))
                else -> stringResource(Res.string.anniversary_since_line, firstDay(start, today, dates::monthDay, dates::fullDate))
            }
        }
    }
}

private fun firstDay(start: LocalDate, today: LocalDate, monthDay: (LocalDate) -> String, full: (LocalDate) -> String): String =
    if (start.year == today.year) monthDay(start) else full(start)

private const val WEEK = 7

// 카드가 뜬 뒤 그림이 다 차는 시간
private const val FILL_MILLIS = 900
