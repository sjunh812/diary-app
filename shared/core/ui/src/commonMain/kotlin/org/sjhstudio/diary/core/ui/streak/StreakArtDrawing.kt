package org.sjhstudio.diary.core.ui.streak

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import kotlin.math.ceil
import org.jetbrains.compose.resources.pluralStringResource
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryStreakSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.DayArtKind
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.model.YearMonths
import org.sjhstudio.diary.core.model.YearWritten
import org.sjhstudio.diary.core.ui.MoodFace
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.core.ui.of
import org.sjhstudio.diary.core.ui.resources.Res
import org.sjhstudio.diary.core.ui.resources.streak_art_days

/**
 * 기념일 그림(Figma "연속 기록 · 기념일 카드", 스펙 016 FR-005)
 * [progress]는 차오른 정도(0~1). 칸이 앞에서부터 나타남
 */
@Composable
fun StreakArtDrawing(art: StreakArt, colors: StreakArtColors, modifier: Modifier = Modifier, progress: () -> Float = { 1f }) {
    when (art) {
        is StreakArt.Days ->
            if (art.kind == DayArtKind.Dots) {
                DotArt(art.moods, colors, progress, modifier)
            } else {
                FaceArt(art.moods, art.kind, colors, progress, modifier)
            }

        is StreakArt.Months -> MonthArt(art.years, colors, progress, modifier)

        is StreakArt.Written -> WrittenArt(art.years, colors, progress, modifier)
    }
}

/** 카드 그림 칸 안쪽. 그림마다 Figma 값 */
fun StreakArt.boxPadding(): PaddingValues = when (this) {
    is StreakArt.Days ->
        if (kind == DayArtKind.Faces) {
            PaddingValues(horizontal = DiarySpacing.x6, vertical = DiarySpacing.x8)
        } else {
            PaddingValues(DiaryStreakSize.artPadding)
        }

    is StreakArt.Months -> PaddingValues(horizontal = DiarySpacing.x4, vertical = DiarySpacing.x3)

    is StreakArt.Written -> PaddingValues(horizontal = DiarySpacing.x4, vertical = DiarySpacing.x6)
}

/** [index]번째 칸이 나타난 정도 */
private fun appear(progress: Float, index: Int, count: Int): Float = (progress * count - index).coerceIn(0f, 1f)

@Composable
private fun FaceArt(moods: List<Mood?>, kind: DayArtKind, colors: StreakArtColors, progress: () -> Float, modifier: Modifier = Modifier) {
    val (size, gap, perRow) =
        when (kind) {
            DayArtKind.Faces -> Triple(DiaryStreakSize.artFace, DiaryStreakSize.artFaceGap, FACES_PER_ROW)
            DayArtKind.SmallFaces -> Triple(DiaryStreakSize.artSmallFace, DiaryStreakSize.artSmallGap, FACES_PER_ROW)
            else -> Triple(DiaryStreakSize.artGridFace, DiaryStreakSize.artSmallGap, GRID_PER_ROW)
        }
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // 칸이 좁으면 줄을 넘기지 않고 얼굴을 줄임. 반올림으로 넘치지 않게 픽셀에서 내림
        val density = LocalDensity.current
        val fit = with(density) { ((constraints.maxWidth - gap.roundToPx() * (perRow - 1)) / perRow).toDp() }
        val face = minOf(size, fit)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(gap),
            maxItemsInEachRow = perRow
        ) {
            moods.forEachIndexed { index, mood ->
                val shown = Modifier.graphicsLayer { alpha = appear(progress(), index, moods.size) }
                if (mood != null) {
                    MoodFace(mood, face, shown)
                } else {
                    NoMoodCheck(face, shown, circle = colors.noMood, check = colors.check)
                }
            }
        }
    }
}

@Composable
private fun DotArt(moods: List<Mood?>, colors: StreakArtColors, progress: () -> Float, modifier: Modifier = Modifier) {
    val rows = ceil(moods.size / DOTS_PER_ROW.toFloat()).toInt()
    val palette = DiaryTheme.colors.mood
    val fills = remember(moods, palette, colors.noMood) { moods.map { mood -> mood?.let(palette::of) ?: colors.noMood } }
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // 칸이 좁으면 점과 사이를 같은 비율로 줄여 한 줄 점 수를 지킴
        val natural = DiaryStreakSize.artDot * DOTS_PER_ROW + DiaryStreakSize.artDotGap * (DOTS_PER_ROW - 1)
        val fit = minOf(1f, maxWidth / natural)
        val dot = DiaryStreakSize.artDot * fit
        val gap = DiaryStreakSize.artDotGap * fit
        Canvas(Modifier.size(width = dot * DOTS_PER_ROW + gap * (DOTS_PER_ROW - 1), height = dot * rows + gap * (rows - 1))) {
            val step = (dot + gap).toPx()
            val radius = dot.toPx() / 2
            val shown = progress()
            fills.forEachIndexed { index, color ->
                val alpha = appear(shown, index, fills.size)
                if (alpha > 0f) {
                    val center = Offset(index % DOTS_PER_ROW * step + radius, index / DOTS_PER_ROW * step + radius)
                    drawCircle(color, radius, center, alpha = alpha)
                }
            }
        }
    }
}

@Composable
private fun MonthArt(years: List<YearMonths>, colors: StreakArtColors, progress: () -> Float, modifier: Modifier = Modifier) {
    val count = years.size * MONTHS
    val moods = DiaryTheme.colors.mood
    val fills =
        remember(years, moods, colors.noMood) {
            years.map { year -> year.months.map { cell -> cell?.let { it.mood?.let(moods::of) ?: colors.noMood } } }
        }
    // 움직이는 동안 칸마다 새로 만들지 않음
    val clip = remember { Path() }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DiaryStreakSize.artYearRowGap)) {
        years.forEachIndexed { row, year ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                YearLabel(year.year, colors)
                Canvas(Modifier.weight(1f).height(DiaryStreakSize.artMonth)) {
                    val gap = DiaryStreakSize.artMonthGap.toPx()
                    val cell = minOf(DiaryStreakSize.artMonth.toPx(), (size.width - gap * (MONTHS - 1)) / MONTHS)
                    val radius = CornerRadius(DiaryStreakSize.artCellRadius.toPx())
                    val shown = progress()
                    year.months.forEachIndexed { month, value ->
                        val left = month * (cell + gap)
                        drawRoundRect(colors.empty, Offset(left, 0f), Size(cell, cell), radius)
                        val alpha = appear(shown, row * MONTHS + month, count)
                        val fill = fills[row][month]
                        if (value != null && fill != null && alpha > 0f) {
                            clipRound(clip, left, cell, cell, radius) {
                                drawRect(
                                    fill,
                                    Offset(left + value.from * cell, 0f),
                                    Size((value.to - value.from) * cell, cell),
                                    alpha = alpha
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 디자인 시스템 "막대 줄" 꼴. 해 이름, 365일 바탕에 쓴 날만큼 채움, 일수 */
@Composable
private fun WrittenArt(years: List<YearWritten>, colors: StreakArtColors, progress: () -> Float, modifier: Modifier = Modifier) {
    val type = DiaryTheme.typography
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(DiaryStreakSize.artBarRowGap)) {
        years.forEach { year ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    year.year.toString(),
                    Modifier.width(DiaryStreakSize.artYearLabel),
                    style = type.caption.copy(color = colors.count),
                    maxLines = 1,
                    softWrap = false
                )
                Canvas(Modifier.weight(1f).height(DiaryStreakSize.artBar)) {
                    val radius = CornerRadius(size.height / 2)
                    drawRoundRect(colors.track, cornerRadius = radius)
                    val bar = size.width * year.days / year.length * progress()
                    if (bar > 0f) drawRoundRect(colors.bar, size = Size(maxOf(bar, size.height), size.height), cornerRadius = radius)
                }
                BasicText(
                    pluralStringResource(Res.plurals.streak_art_days, year.days, year.days.grouped()),
                    Modifier.width(DiaryStreakSize.artCount),
                    style = type.captionStrong.copy(color = colors.value, textAlign = TextAlign.End),
                    maxLines = 1
                )
            }
        }
    }
}

/** 연도 이름(예: 2026). 지역 형식 없이 숫자 그대로 */
@Composable
private fun YearLabel(year: Int, colors: StreakArtColors) {
    BasicText(
        year.toString(),
        Modifier.width(DiaryStreakSize.artYearLabel),
        style = DiaryTheme.typography.micro.copy(color = colors.label),
        maxLines = 1,
        softWrap = false
    )
}

private inline fun DrawScope.clipRound(
    path: Path,
    left: Float,
    width: Float,
    height: Float,
    radius: CornerRadius,
    block: DrawScope.() -> Unit
) {
    path.reset()
    path.addRoundRect(RoundRect(left, 0f, left + width, height, radius))
    clipPath(path, block = block)
}

/**
 * 자리보다 크면 위 가운데를 기준으로 줄여 넣음
 * 공유 이미지 1:1처럼 높이가 모자랄 때 그림 전체가 보이게
 */
@Composable
fun ScaleToFit(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content, modifier) { measurables, constraints ->
        val width = constraints.maxWidth
        val placeables = measurables.map { it.measure(Constraints(minWidth = width, maxWidth = width)) }
        val natural = placeables.maxOfOrNull { it.height } ?: 0
        val fits = !constraints.hasBoundedHeight || natural <= constraints.maxHeight
        val scale = if (fits || natural == 0) 1f else constraints.maxHeight / natural.toFloat()
        val height = if (fits) natural.coerceAtLeast(constraints.minHeight) else constraints.maxHeight
        layout(width, height) {
            placeables.forEach { placeable ->
                placeable.placeWithLayer(0, 0) {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(CENTER, 0f)
                }
            }
        }
    }
}

private const val FACES_PER_ROW = 7
private const val GRID_PER_ROW = 10
private const val DOTS_PER_ROW = 20
private const val MONTHS = 12
private const val CENTER = 0.5f
