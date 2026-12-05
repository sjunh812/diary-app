package org.sjhstudio.diary.feature.write

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.data.autofill.AutoFillFailure
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiaryButton
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonKind
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonPair
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonSize
import org.sjhstudio.diary.core.designsystem.component.DiaryChip
import org.sjhstudio.diary.core.designsystem.component.DiaryLoadingDots
import org.sjhstudio.diary.core.designsystem.component.DiaryNoteLine
import org.sjhstudio.diary.core.designsystem.component.DiarySheetTextButton
import org.sjhstudio.diary.core.designsystem.component.DiaryTimeWheel
import org.sjhstudio.diary.core.designsystem.component.rememberCalendarWheelRows
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiaryMotion
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.Checklist
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.Weather
import org.sjhstudio.diary.core.model.currentDate
import org.sjhstudio.diary.core.platform.PlaceLookup
import org.sjhstudio.diary.core.ui.DaySaver
import org.sjhstudio.diary.core.ui.DiaryMonthDays
import org.sjhstudio.diary.core.ui.DiaryMonthPicker
import org.sjhstudio.diary.core.ui.DiaryMoodGrid
import org.sjhstudio.diary.core.ui.DiaryWeatherGrid
import org.sjhstudio.diary.core.ui.MonthSaver
import org.sjhstudio.diary.core.ui.diaryLastMonth
import org.sjhstudio.diary.core.ui.rememberDiaryDateFormat
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.feature.write.resources.Res
import org.sjhstudio.diary.feature.write.resources.write_auto_offline
import org.sjhstudio.diary.feature.write.resources.write_auto_permission_off
import org.sjhstudio.diary.feature.write.resources.write_close
import org.sjhstudio.diary.feature.write.resources.write_discard
import org.sjhstudio.diary.feature.write.resources.write_done
import org.sjhstudio.diary.feature.write.resources.write_mood_body
import org.sjhstudio.diary.feature.write.resources.write_mood_title
import org.sjhstudio.diary.feature.write.resources.write_new_entry
import org.sjhstudio.diary.feature.write.resources.write_none
import org.sjhstudio.diary.feature.write.resources.write_place
import org.sjhstudio.diary.feature.write.resources.write_place_body
import org.sjhstudio.diary.feature.write.resources.write_place_current
import org.sjhstudio.diary.feature.write.resources.write_place_current_short
import org.sjhstudio.diary.feature.write.resources.write_place_denied
import org.sjhstudio.diary.feature.write.resources.write_place_fetching
import org.sjhstudio.diary.feature.write.resources.write_place_finding
import org.sjhstudio.diary.feature.write.resources.write_place_hint
import org.sjhstudio.diary.feature.write.resources.write_place_not_found
import org.sjhstudio.diary.feature.write.resources.write_place_off
import org.sjhstudio.diary.feature.write.resources.write_place_recent
import org.sjhstudio.diary.feature.write.resources.write_place_settings
import org.sjhstudio.diary.feature.write.resources.write_resume_body
import org.sjhstudio.diary.feature.write.resources.write_resume_continue
import org.sjhstudio.diary.feature.write.resources.write_resume_title
import org.sjhstudio.diary.feature.write.resources.write_time
import org.sjhstudio.diary.feature.write.resources.write_weather_body
import org.sjhstudio.diary.feature.write.resources.write_weather_title

/** 같은 칸을 다시 누르면 풀림 */
@Composable
internal fun MoodGrid(selected: Mood?, onSelect: (Mood) -> Unit, modifier: Modifier = Modifier) {
    DiaryMoodGrid({ it == selected }, onSelect, modifier, popOnSelect = true)
}

@Composable
internal fun WeatherGrid(selected: Weather?, onSelect: (Weather) -> Unit, modifier: Modifier = Modifier) {
    DiaryWeatherGrid({ it == selected }, onSelect, modifier)
}

/** 이미 고른 값을 지우는 버튼. 고르기 전에는 할 일이 없어 두지 않음 */
@Composable
private fun ClearButton(onClick: () -> Unit) {
    DiarySheetTextButton(stringResource(Res.string.write_none), onClick, Modifier.fillMaxWidth(), DiaryButtonKind.QuietText)
}

/**
 * 기분 칩에서 여는 시트. 날씨는 날씨 칩에서 따로 고름
 * 하나만 고르는 시트라 누르면 바로 들어가고 닫힘. 완료를 한 번 더 누르게 하지 않음
 */
@Composable
internal fun MoodSheet(mood: Mood?, onMood: (Mood) -> Unit, onClear: () -> Unit, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    // 한 번 고르면 시트가 닫히는 중. 그사이 또 눌러 같은 기분이 풀리지 않게 받지 않음
    var closing by remember { mutableStateOf(false) }
    // 고르는 순간 지우기 버튼이 생기면 닫히기 전에 시트가 한 번 커짐. 연 때의 값으로 둠
    val clearable = remember { mood != null }
    DiaryBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.write_mood_title),
        description = stringResource(Res.string.write_mood_body)
    ) {
        MoodGrid(mood, { picked ->
            if (!closing) {
                closing = true
                onMood(picked)
                // 칸이 커지는 순간을 본 뒤 닫음
                scope.launch {
                    delay(DiaryMotion.EXIT_MILLIS.toLong())
                    this@DiaryBottomSheet.close()
                }
            }
        })
        if (clearable) {
            ClearButton {
                onClear()
                close()
            }
        }
    }
}

/** 날씨 칩에서 여는 시트. [autoLine]은 칩 아래 자동 입력 한 줄(가져오는 중·자동으로 넣은 값·못 가져온 까닭) */
@Composable
internal fun WeatherSheet(
    weather: Weather?,
    autoLine: @Composable () -> Unit,
    onWeather: (Weather) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    // 고르는 순간 지우기 버튼이 생기면 닫히며 시트가 한 번 커짐. 연 때의 값으로 둠
    val clearable = remember { weather != null }
    DiaryBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.write_weather_title),
        description = stringResource(Res.string.write_weather_body)
    ) {
        WeatherGrid(weather, { picked ->
            onWeather(picked)
            close()
        })
        autoLine()
        if (clearable) {
            ClearButton {
                onClear()
                close()
            }
        }
    }
}

@Composable
internal fun PlaceSheet(
    initial: String,
    recent: List<String>,
    locating: PlaceLocating,
    /** 자동 입력 장소 칸. 받는 중이면 입력 칸이 "현재 위치를 찾고 있어요"로 바뀜 */
    auto: AutoSlot,
    /** 일기의 지금 장소. 시트를 연 채로 자동 입력이 채우면 손대지 않은 입력 칸에 넣음 */
    autoName: String,
    onType: () -> Unit,
    onLocate: () -> Unit,
    onOpenSettings: (locationOff: Boolean) -> Unit,
    onDone: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf(initial) }
    var typed by rememberSaveable { mutableStateOf(false) }
    // 찾은 이름은 입력 칸에 넣어 고칠 수 있게 둠
    // 완료를 눌러야 일기에 들어감
    val found = ((locating as? PlaceLocating.Done)?.result as? PlaceLookup.Found)?.name
    LaunchedEffect(found) {
        if (found != null) text = found.take(MAX_PLACE)
    }
    // 시트를 연 채로 자동 입력이 장소를 넣으면 손대지 않은 입력 칸에도 보임
    LaunchedEffect(autoName) {
        if (!typed && text.isEmpty() && autoName.isNotEmpty()) text = autoName
    }
    val autoFinding = auto == AutoSlot.Finding && locating == PlaceLocating.Idle
    DiaryBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.write_place),
        description = stringResource(Res.string.write_place_body)
    ) {
        val finish: (String) -> Unit = {
            onDone(it)
            close()
        }
        Column {
            PlaceField(
                text,
                finding = locating == PlaceLocating.Finding || autoFinding,
                findingText = stringResource(if (autoFinding) Res.string.write_place_fetching else Res.string.write_place_finding),
                onChange = {
                    if (!typed) {
                        typed = true
                        onType()
                    }
                    text = it.take(MAX_PLACE)
                },
                onLocate = onLocate
            )
            // 내 위치를 누르면 그 결과가, 아니면 자동 입력의 까닭이 칸 아래에 붙음
            if (locating ==
                PlaceLocating.Idle
            ) {
                AutoPlaceResult(auto, onOpenSettings)
            } else {
                PlaceResult((locating as? PlaceLocating.Done)?.result, onOpenSettings)
            }
        }
        // 전에 쓴 곳은 한 번에 고름
        // 적는 글자에 맞는 곳만 남김
        val typed = text.trim()
        PlaceChips(
            stringResource(Res.string.write_place_recent),
            recent.filter {
                it.contains(typed, ignoreCase = true) && it != text
            },
            finish
        )
        DiaryButton(
            stringResource(Res.string.write_done),
            { finish(text) },
            Modifier.fillMaxWidth().padding(top = DiarySpacing.x3),
            size = DiaryButtonSize.XLarge
        )
        if (initial.isNotEmpty()) ClearButton { finish("") }
    }
}

/**
 * 장소를 적는 칸
 * 직접 적기와 내 위치 가져오기는 같은 값을 채우는 일이라 한 칸에 둠
 * 위치는 누를 때만 읽음
 */
@Composable
private fun PlaceField(text: String, finding: Boolean, findingText: String, onChange: (String) -> Unit, onLocate: () -> Unit) {
    val colors = DiaryTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = DiarySpacing.minTouchTarget)
            .clip(DiaryShapes.r12)
            .background(colors.sunken)
            .padding(start = DiarySpacing.x4, end = DiarySpacing.x2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2)
    ) {
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (text.isEmpty()) {
                BasicText(
                    if (finding) findingText else stringResource(Res.string.write_place_hint),
                    style = DiaryTheme.typography.body.copy(color = colors.placeholder)
                )
            }
            BasicTextField(
                value = text,
                onValueChange = onChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = DiaryTheme.typography.body.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accentIcon)
            )
        }
        if (finding) {
            Box(
                Modifier.padding(horizontal = DiarySpacing.x3).semantics { contentDescription = findingText },
                contentAlignment = Alignment.Center
            ) {
                DiaryLoadingDots(colors.textSecondary, animated = !rememberReduceMotion())
            }
        } else {
            val description = stringResource(Res.string.write_place_current)
            DiaryButton(
                stringResource(Res.string.write_place_current_short),
                onLocate,
                Modifier.semantics { contentDescription = description },
                size = DiaryButtonSize.Small,
                kind = DiaryButtonKind.Weak,
                leadingIcon = DiaryIcons.Locate
            )
        }
    }
}

/** 찾지 못해도 쓰기는 그대로고 칸 아래 한 줄로 알림 */
@Composable
private fun PlaceResult(result: PlaceLookup?, onOpenSettings: (locationOff: Boolean) -> Unit) {
    when (result) {
        PlaceLookup.Denied -> PlaceNote(stringResource(Res.string.write_place_denied)) { onOpenSettings(false) }
        PlaceLookup.LocationOff -> PlaceNote(stringResource(Res.string.write_place_off)) { onOpenSettings(true) }
        PlaceLookup.NotFound -> PlaceNote(stringResource(Res.string.write_place_not_found), onOpenSettings = null)
        is PlaceLookup.Found -> if (result.name == null) PlaceNote(stringResource(Res.string.write_place_not_found), onOpenSettings = null)
        null -> Unit
    }
}

/** 자동 입력이 장소를 못 가져온 까닭(prototype "못 가져올 때 문구"). 다시 찾기는 [내 위치]가 맡음 */
@Composable
private fun AutoPlaceResult(auto: AutoSlot, onOpenSettings: (locationOff: Boolean) -> Unit) {
    val failed = auto as? AutoSlot.Failed ?: return
    when (failed.reason) {
        AutoFillFailure.OFFLINE -> PlaceNote(stringResource(Res.string.write_auto_offline), onOpenSettings = null)

        AutoFillFailure.LOCATION_OFF -> PlaceNote(stringResource(Res.string.write_place_off)) { onOpenSettings(true) }

        AutoFillFailure.PERMISSION -> PlaceNote(stringResource(Res.string.write_auto_permission_off)) { onOpenSettings(false) }

        AutoFillFailure.NOT_FOUND, AutoFillFailure.FAILED -> PlaceNote(
            stringResource(Res.string.write_place_not_found),
            onOpenSettings = null
        )
    }
}

/** 입력 칸 바로 아래 8, 시작은 제목과 같은 시트 가장자리. 글 뒤에 [설정 열기] */
@Composable
private fun PlaceNote(text: String, onOpenSettings: (() -> Unit)?) {
    DiaryNoteLine(
        text,
        Modifier.fillMaxWidth().padding(top = DiarySpacing.x2),
        action = onOpenSettings?.let { stringResource(Res.string.write_place_settings) },
        onAction = { onOpenSettings?.invoke() }
    )
}

@Composable
private fun PlaceChips(title: String, places: List<String>, onPick: (String) -> Unit) {
    if (places.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
        BasicText(title, style = DiaryTheme.typography.label.copy(color = DiaryTheme.colors.textSecondary))
        // 칩 줄 높이가 누르는 곳 48이라 줄 사이를 더 띄우지 않음. 보이는 틈은 16
        FlowRow(horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
            for (place in places) DiaryChip(place, selected = false, onClick = { onPick(place) })
        }
    }
}

@Composable
private fun SheetButtons(secondary: String, onSecondary: () -> Unit, primary: String, onPrimary: () -> Unit) {
    DiaryButtonPair(secondary, onSecondary, primary, onPrimary, size = DiaryButtonSize.XLarge)
}

/**
 * "쓰던 일기가 있어요"(Figma "S2 · 쓰던 일기")
 * 버리기는 한 번 더 물음
 */
@Composable
internal fun ResumeSheet(offer: ResumeOffer, onContinue: () -> Unit, onFresh: () -> Unit, onDiscard: () -> Unit, onDismiss: () -> Unit) {
    val colors = DiaryTheme.colors
    val dates = rememberDiaryDateFormat()
    DiaryBottomSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.write_resume_title),
        description = stringResource(Res.string.write_resume_body, dates.fullDate(offer.date), dates.time(offer.time))
    ) {
        // 기분이나 사진만 남긴 글은 미리 보여 줄 글자가 없음
        if (offer.preview.isNotBlank()) {
            BasicText(
                // 목록 앞뒤에 생기는 빈 줄은 미리보기에서 줄여 세 줄 안에 글이 더 보이게 함
                Checklist.forPreview(offer.preview),
                modifier = Modifier.fillMaxWidth().clip(DiaryShapes.r12).background(colors.sunken).padding(DiarySpacing.x4),
                style = DiaryTheme.typography.body.copy(color = colors.textPrimary),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
        SheetButtons(stringResource(Res.string.write_new_entry), onFresh, stringResource(Res.string.write_resume_continue), onContinue)
        DiarySheetTextButton(stringResource(Res.string.write_discard), onDiscard, Modifier.fillMaxWidth(), DiaryButtonKind.QuietText)
    }
}

/** 날짜와 시각 고르기. 과거·미래 어느 날이든 고를 수 있음 */
@Composable
internal fun DateTimeSheet(date: LocalDate, time: LocalTime, onDone: (LocalDate, LocalTime) -> Unit, onDismiss: () -> Unit) {
    val dates = rememberDiaryDateFormat()
    val colors = DiaryTheme.colors
    // 화면을 돌려도 고르던 날짜와 시각이 처음 값으로 돌아가지 않게
    var picked by rememberSaveable(stateSaver = DaySaver) { mutableStateOf(date) }
    var month by rememberSaveable(stateSaver = MonthSaver) { mutableStateOf(YearMonth(date.year, date.month.number)) }
    var minute by rememberSaveable { mutableIntStateOf(time.hour * 60 + time.minute) }
    // 고르는 날짜는 뒤 상단 바와 달력의 동그라미가 이미 보여 시트 제목을 따로 두지 않음
    DiaryBottomSheet(onDismiss = onDismiss) {
        // 10년 뒤보다 먼 날의 일기도 그 달까지 넘김
        DiaryMonthPicker(month, onChange = { month = it }, last = diaryLastMonth(currentDate(), date.yearMonth)) { shown ->
            DiaryMonthDays(shown, isPicked = { it == picked }, onPick = { picked = it })
        }
        BasicText(stringResource(Res.string.write_time), style = DiaryTheme.typography.label.copy(color = colors.textSecondary))
        // 창이 낮은 폰에서는 6주인 달과 바퀴 다섯 칸이 한 시트에 들어가지 않아 세 칸으로 줄임
        // 스크롤이 생기면 달력과 바퀴의 끌기가 시트 스크롤과 엉킴
        DiaryTimeWheel(minuteOfDay = minute, onChange = { minute = it }, is24Hour = dates.is24Hour, rows = rememberCalendarWheelRows())
        SheetButtons(
            stringResource(Res.string.write_close),
            ::close,
            stringResource(Res.string.write_done),
            {
                onDone(picked, LocalTime(minute / 60, minute % 60))
                close()
            }
        )
    }
}
