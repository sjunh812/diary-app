package org.sjhstudio.diary.feature.write

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SnapshotMutationPolicy
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohamedrejeb.richeditor.model.RichTextState
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberCameraPickerLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.source
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.io.buffered
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.designsystem.component.DiaryButton
import org.sjhstudio.diary.core.designsystem.component.DiaryButtonKind
import org.sjhstudio.diary.core.designsystem.component.DiaryChip
import org.sjhstudio.diary.core.designsystem.component.DiaryDialog
import org.sjhstudio.diary.core.designsystem.component.DiaryIcon
import org.sjhstudio.diary.core.designsystem.component.DiaryNotice
import org.sjhstudio.diary.core.designsystem.component.DiaryToastHost
import org.sjhstudio.diary.core.designsystem.component.DiaryToastResult
import org.sjhstudio.diary.core.designsystem.component.DiaryToastState
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBarTextButton
import org.sjhstudio.diary.core.designsystem.component.diaryPress
import org.sjhstudio.diary.core.designsystem.icon.DiaryIcons
import org.sjhstudio.diary.core.designsystem.theme.DiaryIconSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryShapes
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.model.Checklist
import org.sjhstudio.diary.core.model.ChecklistEdit
import org.sjhstudio.diary.core.model.ExpectedLeave
import org.sjhstudio.diary.core.model.PickedImage
import org.sjhstudio.diary.core.ui.MoodFace
import org.sjhstudio.diary.core.ui.checkLineAt
import org.sjhstudio.diary.core.ui.checklistActions
import org.sjhstudio.diary.core.ui.checklistMarks
import org.sjhstudio.diary.core.ui.icon
import org.sjhstudio.diary.core.ui.moodName
import org.sjhstudio.diary.core.ui.rememberDiaryDateFormat
import org.sjhstudio.diary.core.ui.rememberLocationAccess
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.core.ui.rememberToday
import org.sjhstudio.diary.core.ui.weatherName
import org.sjhstudio.diary.feature.write.resources.Res
import org.sjhstudio.diary.feature.write.resources.write_add_photo
import org.sjhstudio.diary.feature.write.resources.write_adding_photos
import org.sjhstudio.diary.feature.write.resources.write_camera_off_message
import org.sjhstudio.diary.feature.write.resources.write_camera_off_title
import org.sjhstudio.diary.feature.write.resources.write_close
import org.sjhstudio.diary.feature.write.resources.write_close_failed
import org.sjhstudio.diary.feature.write.resources.write_discard
import org.sjhstudio.diary.feature.write.resources.write_discard_confirm
import org.sjhstudio.diary.feature.write.resources.write_discard_edit
import org.sjhstudio.diary.feature.write.resources.write_discard_edit_title
import org.sjhstudio.diary.feature.write.resources.write_discard_failed
import org.sjhstudio.diary.feature.write.resources.write_discard_message
import org.sjhstudio.diary.feature.write.resources.write_discard_title
import org.sjhstudio.diary.feature.write.resources.write_entry_changed
import org.sjhstudio.diary.feature.write.resources.write_hint
import org.sjhstudio.diary.feature.write.resources.write_mood
import org.sjhstudio.diary.feature.write.resources.write_open_failed
import org.sjhstudio.diary.feature.write.resources.write_photo_add_failed
import org.sjhstudio.diary.feature.write.resources.write_photo_limit
import org.sjhstudio.diary.feature.write.resources.write_photo_move_failed
import org.sjhstudio.diary.feature.write.resources.write_photo_no_space
import org.sjhstudio.diary.feature.write.resources.write_photo_remove_failed
import org.sjhstudio.diary.feature.write.resources.write_photo_removed
import org.sjhstudio.diary.feature.write.resources.write_photo_undo
import org.sjhstudio.diary.feature.write.resources.write_photo_undo_failed
import org.sjhstudio.diary.feature.write.resources.write_photo_unreadable
import org.sjhstudio.diary.feature.write.resources.write_place
import org.sjhstudio.diary.feature.write.resources.write_place_settings
import org.sjhstudio.diary.feature.write.resources.write_save
import org.sjhstudio.diary.feature.write.resources.write_save_failed
import org.sjhstudio.diary.feature.write.resources.write_weather

/** 화면 동작 묶음. 화면은 상태만 받아 그림 */
internal class WriteActions(
    val viewModel: WriteViewModel,
    val rich: RichTextState,
    val colors: () -> EditorColors,
    val mediaPath: (String) -> String,
    val onPlus: () -> Unit = {},
    /** 처음 알리기 팁의 [켜기]. 설정 > 편의 기능으로 감 */
    val onConvenience: () -> Unit = {}
)

private enum class Sheet { Mood, Weather, Place, DateTime }

/**
 * 쓰기 화면(Figma "쓰기 (S2)")
 * 위 줄, 첨부 칩, 사진 줄, 본문, 서식 도구 줄 순
 * 폭 840부터는 본문을 가운데 두고 기분·날씨·사진·장소를 옆 칸으로 옮김
 * 사진 고르기는 iOS 때문에 시트가 아닌 이 화면에서 기억함
 * 저장본을 읽기 전에는 내용 칸을 그리지 않음. 빈 안내 문구와 칩이 먼저 보였다가 내용이 튀어나오지 않게
 */
@Composable
internal fun WriteScreen(state: WriteUiState, actions: WriteActions, bodyStyle: TextStyle, modifier: Modifier = Modifier) {
    val vm = actions.viewModel
    val colors = DiaryTheme.colors
    // 화면을 돌리거나 폴더블을 펴도 고르던 시트가 닫히지 않게
    var sheet by rememberSaveable { mutableStateOf<Sheet?>(null) }
    val locationAccess = rememberLocationAccess()
    val cameraAccess = rememberCameraAccess()
    var cameraOff by rememberSaveable { mutableStateOf(false) }
    val openSheet = { target: Sheet -> sheet = target }
    // 재생성된 화면은 쓰던 중이었을 때만 커서와 키보드 돌려줌
    // 키보드를 내렸으면 다른 일로 넘어간 것이라 안 돌려줌
    // retain이라 잠금으로 치워지거나 앱이 종료되면 사라짐
    val memory = retain { WritingMemory() }
    var editorHasFocus by remember { mutableStateOf(false) }
    RememberWriting(memory) { editorHasFocus }
    val softKeyboard = LocalSoftwareKeyboardController.current
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    var askDiscardHere by rememberSaveable { mutableStateOf(false) }
    val editorFocus = remember { FocusRequester() }
    // 새 글은 바로 쓸 수 있게 처음 한 번만 커서를 줌
    // 수정은 먼저 읽어 보는 때가 많아 키보드를 띄우지 않음
    var autoFocused by rememberSaveable { mutableStateOf(false) }
    // 글 아래 빈 곳을 누르면 글 끝에서 이어 씀
    // 글 옆 여백이나 위를 누르면 그 줄에서 가장 가까운 자리에 커서를 둠
    // 어디든 글 끝으로 보내면 줄 앞을 누르려다 맨 아래로 끌려감
    val geometry = remember { EditorGeometry() }
    val tapToWrite =
        Modifier
            .onGloballyPositioned { geometry.viewport = it }
            .pointerInput(actions.rich) {
                detectTapGestures { tap ->
                    actions.rich.selection = TextRange(geometry.offsetAt(tap) ?: actions.rich.annotatedString.length)
                    editorFocus.requestFocus()
                    softKeyboard?.show()
                }
            }
    // 쓰는 동안에는 자리를 차지하지 않게 키보드가 아래 자리를 비웠을 때만 보임
    val discardRow: @Composable () -> Unit = {
        if (state.canDiscard && !imeTakesSpace()) DiscardButton(state.isEdit) { askDiscardHere = true }
    }
    val photoLimit by vm.photoLimit.collectAsStateWithLifecycle()
    // 화면 모델이 띄우는 Plus 권유
    // 닫을 때까지 화면 모델이 가져 화면을 돌려도 닫히지 않음
    val plusPrompt = plusPromptOf(state)
    // 사용자가 연 창이 먼저
    // 권유는 다른 창이 없을 때 한 장씩
    val othersOpen = sheet != null || state.resume != null || askDiscard || askDiscardHere || cameraOff
    when (val prompt = plusPrompt.takeUnless { othersOpen }) {
        is PlusPrompt.PhotoLimit -> PhotoLimitSheet(
            prompt.limit,
            onPlus = {
                vm.photoNoticeShown()
                actions.onPlus()
            },
            onDismiss = vm::photoNoticeShown
        )

        is PlusPrompt.Checklist -> ChecklistPlusSheet(
            onPlus = {
                vm.checklistPickHandled()
                actions.onPlus()
            },
            onDismiss = vm::checklistPickHandled
        )

        null -> Unit
    }
    val pickerLimitsCount = rememberPickerLimitsCount()
    val pick =
        rememberFilePickerLauncher(
            type = FileKitType.Image,
            // 여는 순간의 장수
            // 요금제를 기다렸다 열면 확정된 한도로
            mode = FileKitMode.Multiple(
                maxItems = pickMaxItems((state.photoPick as? PhotoPick.Open)?.limit ?: photoLimit, state.photos.size, pickerLimitsCount)
            ),
            onError = {
                ExpectedLeave.clear()
                vm.photoPickFailed()
            }
        ) { files ->
            ExpectedLeave.clear()
            if (files != null) vm.addPhotos(files.map { it.picked() })
        }
    val camera =
        rememberCameraPickerLauncher(onError = {
            ExpectedLeave.clear()
            vm.photoPickFailed()
        }) { file ->
            ExpectedLeave.clear()
            if (file != null) vm.addPhotos(listOf(file.picked()))
        }
    // 화면 모델이 칸과 요금제를 확인한 뒤 연다고 정하면 한 번 엶
    // 사용자가 연 창과 Plus 권유가 모두 닫힌 뒤에 엶
    val pickToOpen = (state.photoPick as? PhotoPick.Open)?.takeUnless { othersOpen || plusPrompt != null }
    LaunchedEffect(pickToOpen) {
        val open = pickToOpen ?: return@LaunchedEffect
        vm.photoPickOpened()
        when {
            open.source == PhotoSource.CAMERA && cameraAccess.blocked() -> cameraOff = true

            open.source == PhotoSource.CAMERA -> {
                ExpectedLeave.mark()
                camera.launch()
            }

            else -> {
                ExpectedLeave.mark()
                pick.launch()
            }
        }
    }
    val openPicker: () -> Unit = remember(vm) { { vm.requestPhotos(PhotoSource.LIBRARY) } }
    val openCamera: () -> Unit = remember(vm) { { vm.requestPhotos(PhotoSource.CAMERA) } }
    val tools = remember(actions) {
        WriteTools(actions.rich, actions.colors) { text, start, end ->
            vm.requestChecklist(ChecklistTarget(text, start, end))
        }
    }
    LaunchedEffect(state.checklistPick) {
        when (val pick = state.checklistPick) {
            is ChecklistPick.Allowed -> {
                tools.applyChecklist(pick.target)
                vm.checklistPickHandled()
            }

            is ChecklistPick.Waiting, is ChecklistPick.Locked, null -> Unit
        }
    }
    // 새 글은 처음 한 번 커서와 키보드를 줌
    // 시트·대화상자가 뜰 때 키보드는 그 부품이 내림(DismissBehindKeyboard)
    // 이어쓰기 시트·권유·창이 덮고 있으면 닫힌 뒤에 줌
    val covered = othersOpen || plusPrompt != null
    // 돌려줄 커서는 시트·권유·창이 덮으면 버림
    LaunchedEffect(covered) {
        if (covered) memory.drop()
    }
    val wantsFocus = !covered && (memory.waiting || (!autoFocused && !state.isEdit))
    val onAutoFocus = {
        memory.settle()
        autoFocused = true
    }
    // 하드웨어 키보드의 Ctrl/⌘+S로 저장
    val keyboard =
        Modifier.onPreviewKeyEvent { event ->
            val save = event.type == KeyEventType.KeyDown && (event.isCtrlPressed || event.isMetaPressed) && event.key == Key.S
            if (save && state.canSave && !state.saving) vm.save()
            save
        }
    // 사진을 빼면 5초 동안 되돌릴 수 있음(TDS 토스트, 버튼이 있으면 5초)
    val toast = remember { DiaryToastState() }
    val removedMessage = stringResource(Res.string.write_photo_removed)
    val undoLabel = stringResource(Res.string.write_photo_undo)
    LaunchedEffect(vm) {
        vm.photoRemovals.collect { if (toast.show(removedMessage, undoLabel) == DiaryToastResult.ActionPerformed) vm.undoRemovePhoto() }
    }
    val failureMessages = WriteFailure.entries.associateWith { stringResource(it.message) }
    LaunchedEffect(vm) {
        vm.failures.collect { toast.show(failureMessages.getValue(it)) }
    }
    // 키보드 여백은 안쪽에 둠
    // 바깥에 두면 키보드가 움직이는 프레임마다 제약이 바뀌어 화면 전체를 다시 구성
    BoxWithConstraints(modifier.then(keyboard).fillMaxSize().background(colors.canvas).systemBarsPadding()) {
        val wide = maxWidth >= DiaryWriteSize.twoPaneMin
        // 폴더블을 펴거나 태블릿을 돌려 배치가 바뀌어도 읽던 자리 유지
        val bodyScroll = rememberScrollState()
        Box(Modifier.fillMaxSize().imePadding()) {
            Column(Modifier.fillMaxSize()) {
                TopRow(state, onClose = vm::close, onDate = { openSheet(Sheet.DateTime) }, onSave = vm::save)
                // 읽기 전에는 위 줄만 그림
                // 빈 내용이 비치지 않고, 버려질 빈 편집기를 건드릴 길도 없음
                // 읽지 못한 일기는 실패 안내만 둠
                // 빈 일기처럼 보이지 않고, 고른 것이 저장되는 일도 없음
                if (state.openFailed) {
                    FailureNotice(state)
                } else if (!state.loading) {
                    val writeArea = Modifier.fillMaxSize().then(tapToWrite).verticalScroll(bodyScroll)
                    // 폴더블을 펴거나 태블릿을 돌려도 편집기 자리가 같아 커서와 키보드가 남음
                    // 넓은 화면은 옆 칸만 붙임
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        Column(
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = if (wide) Alignment.CenterHorizontally else Alignment.Start
                        ) {
                            // 에디터가 스스로 스크롤하면 체크 칸 자리가 글과 어긋나 바깥에서 스크롤
                            EditorScrollMargin(DiaryWriteSize.editorScrollMargin, Modifier.weight(1f).fillMaxWidth()) {
                                Column(writeArea, horizontalAlignment = Alignment.CenterHorizontally) {
                                    // 태블릿 세로 폭에서도 줄이 너무 길어지지 않게
                                    Column(Modifier.widthIn(max = DiaryWriteSize.bodyMax).fillMaxWidth()) {
                                        if (!wide) NarrowAttachments(state, actions, locationAccess::openSettings, openPicker, openSheet)
                                        Editor(
                                            actions.rich,
                                            tools::plainText,
                                            bodyStyle,
                                            editorFocus,
                                            geometry,
                                            wantsFocus,
                                            onAutoFocus,
                                            Modifier.fillMaxWidth().onFocusChanged { editorHasFocus = it.hasFocus }
                                        )
                                    }
                                }
                            }
                            FailureNotice(state)
                            discardRow()
                            tools.Toolbar(
                                onPhoto = openPicker,
                                onCamera = openCamera,
                                photoWaiting = state.photoPick is PhotoPick.Waiting,
                                checklistWaiting = state.checklistPick is ChecklistPick.Waiting
                            )
                        }
                        if (wide) {
                            Box(Modifier.width(DiarySpacing.hairline).fillMaxHeight().background(colors.line))
                            SidePanel(
                                state,
                                actions,
                                locationAccess::openSettings,
                                onPick = openPicker,
                                onPlace = { openSheet(Sheet.Place) }
                            )
                        }
                    }
                }
            }
            // 서식 도구 줄 위에 띄움
            DiaryToastHost(
                toast,
                Modifier.align(Alignment.BottomCenter).padding(bottom = DiaryWriteSize.toolbar + DiarySpacing.x3),
                reduceMotion = rememberReduceMotion()
            )
        }
    }
    when (sheet) {
        Sheet.Mood ->
            MoodSheet(
                mood = state.mood,
                onMood = vm::selectMood,
                onClear = {
                    state.mood?.let(vm::selectMood)
                    sheet = null
                },
                onDismiss = { sheet = null }
            )

        Sheet.Weather ->
            WeatherSheet(
                weather = state.weather,
                autoLine = {
                    WeatherAutoLine(
                        state.autoWeather,
                        state.weatherAuto,
                        onRetry = vm::retryWeather,
                        onOpenSettings = locationAccess::openSettings
                    )
                },
                onWeather = {
                    vm.selectWeather(it, fromSheet = true)
                    sheet = null
                },
                onClear = {
                    vm.selectWeather(null)
                    sheet = null
                },
                onDismiss = { sheet = null }
            )

        Sheet.Place ->
            PlaceSheet(
                initial = state.placeName,
                recent = state.recentPlaces,
                locating = state.locating,
                auto = state.autoPlace,
                autoName = state.placeName,
                onType = vm::placeTyped,
                onLocate = { locationAccess.request { vm.findPlace() } },
                onOpenSettings = locationAccess::openSettings,
                onDone = {
                    vm.setPlace(it)
                    vm.stopFindingPlace()
                    sheet = null
                },
                onDismiss = {
                    vm.stopFindingPlace()
                    sheet = null
                }
            )

        Sheet.DateTime ->
            DateTimeSheet(state.date, state.time, onDone = { date: LocalDate, time: LocalTime ->
                vm.setDate(date)
                vm.setTime(time)
                sheet = null
            }, onDismiss = { sheet = null })

        null -> Unit
    }
    state.resume?.let { offer ->
        ResumeSheet(offer, vm::continueDraft, vm::startFresh, onDiscard = { askDiscard = true }, onDismiss = vm::leaveOffer)
    }
    if (askDiscardHere) {
        DiaryDialog(
            title = stringResource(if (state.isEdit) Res.string.write_discard_edit_title else Res.string.write_discard_title),
            message = stringResource(Res.string.write_discard_message),
            confirmLabel = stringResource(Res.string.write_discard_confirm),
            destructive = true,
            onConfirm = {
                askDiscardHere = false
                vm.discard()
            },
            onDismiss = { askDiscardHere = false }
        )
    }
    if (cameraOff) {
        DiaryDialog(
            title = stringResource(Res.string.write_camera_off_title),
            message = stringResource(Res.string.write_camera_off_message),
            confirmLabel = stringResource(Res.string.write_place_settings),
            onConfirm = {
                cameraOff = false
                cameraAccess.openSettings()
            },
            onDismiss = { cameraOff = false }
        )
    }
    if (askDiscard) {
        DiaryDialog(
            title = stringResource(Res.string.write_discard_title),
            message = stringResource(Res.string.write_discard_message),
            confirmLabel = stringResource(Res.string.write_discard_confirm),
            destructive = true,
            onConfirm = {
                askDiscard = false
                vm.discardOffered()
            },
            onDismiss = { askDiscard = false }
        )
    }
}

@Composable
private fun DiscardButton(isEdit: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        DiaryButton(
            stringResource(if (isEdit) Res.string.write_discard_edit else Res.string.write_discard),
            onClick,
            kind = DiaryButtonKind.QuietText
        )
    }
}

@Composable
private fun TopRow(state: WriteUiState, onClose: () -> Unit, onDate: () -> Unit, onSave: () -> Unit) {
    val colors = DiaryTheme.colors
    val dateKnown = !state.loading && !state.openFailed
    val dates = rememberDiaryDateFormat()
    val today = rememberToday()
    val interaction = remember { MutableInteractionSource() }
    Layout(
        content = {
            ToolButton(
                DiaryIcons.Close,
                stringResource(Res.string.write_close),
                colors.textPrimary,
                onClick = onClose,
                modifier = Modifier.padding(start = DiarySpacing.x1)
            )
            // 읽기 전이나 읽지 못하면 날짜를 모름
            // 기본값이 비치거나 이름 없는 버튼으로 읽히지 않게 빈 칸만 둠
            if (dateKnown) {
                Row(
                    Modifier
                        .heightIn(min = DiarySpacing.minTouchTarget)
                        .diaryPress(interaction, colors.textPrimary, DiaryShapes.r12)
                        .clip(DiaryShapes.r12)
                        .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onDate)
                        .padding(horizontal = DiarySpacing.x2),
                    horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x1),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 올해가 아니면 연도까지
                    // 요일만 보면 지난해 일기인지 알 수 없음
                    BasicText(
                        if (state.date.year == today.year) dates.dayWithWeekday(state.date) else dates.fullDate(state.date),
                        modifier = Modifier.weight(1f, fill = false),
                        style = DiaryTheme.typography.headline.copy(color = colors.textPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    DiaryIcon(DiaryIcons.ChevronDown, contentDescription = null, tint = colors.textSecondary, size = DiaryIconSize.i16)
                }
            } else {
                Box(Modifier.heightIn(min = DiarySpacing.minTouchTarget))
            }
            // 글자 끝을 상단 바와 같은 화면 여백에 맞춤(글자 버튼 안쪽 12)
            // 저장이 0.3초를 넘기면 [저장] 자리에 점을 띄움(사진을 넣는 중이면 다 들어갈 때까지 기다림)
            // 글자만 회색이 되면 눌렸는지 알기 어려움(스켈레톤과 같은 0.3초 지연)
            var slowSave by remember { mutableStateOf(false) }
            LaunchedEffect(state.saving) {
                slowSave = false
                if (state.saving) {
                    delay(SAVE_PROGRESS_DELAY_MS)
                    slowSave = true
                }
            }
            DiaryTopBarTextButton(
                stringResource(Res.string.write_save),
                onSave,
                Modifier.padding(end = LocalScreenGutter.current - DiarySpacing.x3),
                enabled = state.canSave && !state.saving,
                loading = slowSave
            )
        },
        modifier = Modifier.fillMaxWidth().height(DiarySpacing.x14)
    ) { (close, title, save), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val start = close.measure(loose)
        val end = save.measure(loose)
        // 날짜는 늘 화면 가운데
        // 양옆 중 넓은 쪽만큼 비워 긴 언어나 큰 글자에서도 저장 글자와 겹치지 않고 날짜 글자가 말줄임됨
        val side = maxOf(start.width, end.width)
        val middle = title.measure(loose.copy(maxWidth = (constraints.maxWidth - side * 2).coerceAtLeast(0)))
        val height = constraints.maxHeight
        layout(constraints.maxWidth, height) {
            start.placeRelative(0, (height - start.height) / 2)
            middle.placeRelative((constraints.maxWidth - middle.width) / 2, (height - middle.height) / 2)
            end.placeRelative(constraints.maxWidth - end.width, (height - end.height) / 2)
        }
    }
}

@Composable
private fun Chips(state: WriteUiState, autoFilled: Flow<AutoField>, onMood: () -> Unit, onWeather: () -> Unit, onPlace: () -> Unit) {
    FlowRow(
        Modifier.padding(horizontal = LocalScreenGutter.current),
        horizontalArrangement = Arrangement.spacedBy(DiarySpacing.x2)
    ) {
        val mood = state.mood
        DiaryChip(
            text = mood?.let { moodName(it) } ?: stringResource(Res.string.write_mood),
            selected = mood != null,
            onClick = onMood,
            leadingIcon = if (mood == null) DiaryIcons.Smile else null,
            leading = mood?.let { { MoodFace(it, DiaryIconSize.i20) } }
        )
        WeatherChip(state, autoFilled, onWeather)
        PlaceChip(state, autoFilled, onPlace)
    }
}

/** 받는 중이면 글 뒤에 점 세 개, 채우는 순간 톡 */
@Composable
private fun WeatherChip(state: WriteUiState, autoFilled: Flow<AutoField>, onClick: () -> Unit) {
    val weather = state.weather
    val pop = rememberAutoPop(AutoField.WEATHER, autoFilled)
    DiaryChip(
        text = weather?.let { weatherName(it) } ?: stringResource(Res.string.write_weather),
        selected = weather != null,
        onClick = onClick,
        modifier = Modifier.popScale(pop),
        leadingIcon = weather?.icon() ?: DiaryIcons.WeatherSunny,
        trailing = if (state.autoWeather == AutoSlot.Finding) ({ AutoFindingDots() }) else null
    )
}

@Composable
private fun PlaceChip(state: WriteUiState, autoFilled: Flow<AutoField>, onClick: () -> Unit) {
    val pop = rememberAutoPop(AutoField.PLACE, autoFilled)
    DiaryChip(
        text = state.placeName.ifEmpty { stringResource(Res.string.write_place) },
        selected = state.placeName.isNotEmpty(),
        onClick = onClick,
        modifier = Modifier.popScale(pop),
        leadingIcon = DiaryIcons.Pin,
        trailing = if (state.autoPlace == AutoSlot.Finding) ({ AutoFindingDots() }) else null
    )
}

@Composable
private fun Notices(state: WriteUiState, modifier: Modifier = Modifier) {
    val text =
        when (val notice = state.photoNotice) {
            // 더 넣을 수 있는 길이 있으면 시트로 알림(Figma P3)
            is PhotoNotice.Limit -> if (notice.canUpgrade) null else stringResource(Res.string.write_photo_limit, notice.limit)

            PhotoNotice.NoSpace -> stringResource(Res.string.write_photo_no_space)

            PhotoNotice.Unreadable -> stringResource(Res.string.write_photo_unreadable)

            PhotoNotice.Failed -> stringResource(Res.string.write_photo_add_failed)

            null ->
                when {
                    state.addingPhotos -> stringResource(Res.string.write_adding_photos)
                    state.entryChanged -> stringResource(Res.string.write_entry_changed)
                    else -> null
                }
        } ?: return
    DiaryNotice(text, modifier, icon = DiaryIcons.Info)
}

/**
 * 저장 실패는 글이 길어도 보이게 스크롤 밖 도구 줄 위에 둠
 * 불러오기 실패는 쓸 내용이 없어 위 줄 바로 아래에 이것만 그림
 */
@Composable
private fun FailureNotice(state: WriteUiState) {
    val message =
        when {
            state.openFailed -> Res.string.write_open_failed
            state.saveFailed -> Res.string.write_save_failed
            else -> return
        }
    DiaryNotice(
        stringResource(message),
        Modifier.padding(horizontal = LocalScreenGutter.current, vertical = DiarySpacing.x2),
        failure = true
    )
}

/**
 * 본문 초점과 화면 키보드 보임을 [memory]에 기록
 * 키보드 보임을 이 안에서만 읽어 쓰기 화면 전체를 다시 그리지 않음
 * 효과 안에서만 기록해 없어지는 화면이 잃는 초점은 남지 않음
 */
@Composable
private fun RememberWriting(memory: WritingMemory, focused: () -> Boolean) {
    val imeVisible = imeVisible()
    val hasFocus = focused()
    LaunchedEffect(hasFocus, imeVisible) { memory.update(hasFocus, imeVisible) }
}

/** 좁은 화면에서 본문 위에 두는 첨부 칩·사진 줄·안내 */
@Composable
private fun NarrowAttachments(
    state: WriteUiState,
    actions: WriteActions,
    openLocationSettings: (locationOff: Boolean) -> Unit,
    onPick: () -> Unit,
    openSheet: (Sheet) -> Unit
) {
    Column {
        val gutter = Modifier.padding(horizontal = LocalScreenGutter.current, vertical = DiarySpacing.x2)
        Chips(
            state,
            actions.viewModel.autoFilled,
            onMood = { openSheet(Sheet.Mood) },
            onWeather = { openSheet(Sheet.Weather) },
            onPlace = { openSheet(Sheet.Place) }
        )
        // 칩과 팁 사이 12, 팁과 본문 글자 윗면 사이 12(`docs/design.md` 쓰기 칩 줄 아래 맥락 팁)
        // 칩의 누르는 칸이 보이는 칩보다 위아래 8 크고, 본문 줄 높이 위 여백이 6이라 그만큼 뺌
        AutoTip(
            state,
            actions,
            openLocationSettings,
            Modifier.padding(
                start = LocalScreenGutter.current,
                end = LocalScreenGutter.current,
                top = DiarySpacing.x1,
                bottom = DiarySpacing.x1_5
            )
        )
        if (state.photos.isNotEmpty()) PhotoRow(state, actions, onPick = onPick)
        PhotoReorderTip(state, gutter)
        Notices(state, gutter)
    }
}

@Composable
private fun Editor(
    state: RichTextState,
    plain: () -> String,
    style: TextStyle,
    focus: FocusRequester,
    geometry: EditorGeometry,
    wantsFocus: Boolean,
    onAutoFocus: () -> Unit,
    modifier: Modifier
) {
    val colors = DiaryTheme.colors
    // 편집기는 화면 배치 단계에 만들어져 바깥에서 초점을 주면 붙기 전일 수 있음
    // 그려진 뒤 여기서 줌
    val keyboard = LocalSoftwareKeyboardController.current
    val currentOnAutoFocus by rememberUpdatedState(onAutoFocus)
    LaunchedEffect(wantsFocus) {
        if (wantsFocus) {
            focus.requestFocus()
            keyboard?.show()
            currentOnAutoFocus()
        }
    }
    // 글자마다 편집기 전체를 다시 그리지 않게 비었는지와 체크리스트 항목이 바뀔 때만 읽음
    val empty by remember(state) { derivedStateOf { state.annotatedString.isEmpty() } }
    val checklistText by remember(state, plain) { derivedStateOf(SameChecklist) { plain() } }
    Box(modifier.padding(horizontal = LocalScreenGutter.current, vertical = DiarySpacing.x3)) {
        if (empty) {
            BasicText(stringResource(Res.string.write_hint), style = style.copy(color = colors.placeholder))
        }
        var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
        val touch = with(LocalDensity.current) { DiarySpacing.minTouchTarget.toPx() }
        LaunchedEffect(state, plain) {
            var before = plain()
            snapshotFlow { plain() }.collect { after ->
                val edit = Checklist.afterEdit(before, after, state.selection.min)
                edit?.let(state::applyEdit)
                before = if (edit == null) after else state.toText()
            }
        }
        // 선택 핸들을 끄는 동안 움직이는 끝을 가장자리에서 띄워 보이게
        // 편집기는 스스로 스크롤하지 않아 핸들을 화면 끝으로 끌면 도구 줄·키보드 밑으로 숨어 더 끌 수 없음
        // 바깥 스크롤이 [EditorScrollMargin]의 여백만큼 따라 올라와 이어서 끌 수 있음
        // 끄는 프레임마다 요청하되 앞 요청을 취소하지 않아 한 애니메이션으로 따라옴
        val reveal = remember { BringIntoViewRequester() }
        LaunchedEffect(state) {
            var before = state.selection
            snapshotFlow { state.selection }.collect { selection ->
                val moving = movingEdge(before, selection)
                before = selection
                val text = layout ?: return@collect
                if (moving == null || moving > text.layoutInput.text.length) return@collect
                val edge = text.getCursorRect(moving)
                launch { reveal.bringIntoView(edge) }
            }
        }
        // 키보드가 올라와 본문 칸이 줄면 커서가 키보드 밑에 남을 수 있음
        // 바깥 스크롤은 초점이 간 본문 칸 전체만 맞추고 그 안의 커서는 보지 않아 커서 자리를 따로 보이게 함
        val ime = WindowInsets.ime
        val density = LocalDensity.current
        var focused by remember { mutableStateOf(false) }
        // 키보드가 올라오는 프레임마다 요청하되 앞 요청을 취소하지 않음
        // 스크롤 칸이 겹친 요청을 한 애니메이션으로 합쳐 한 번에 올라옴
        // 취소하면 매번 다시 시작해 끊겨 올라옴
        LaunchedEffect(state, ime, density) {
            snapshotFlow { ime.getBottom(density) }.collect { bottom ->
                val text = layout
                if (bottom == 0 || !focused || text == null) return@collect
                val caret = text.getCursorRect(state.selection.max.coerceAtMost(text.layoutInput.text.length))
                launch { reveal.bringIntoView(caret) }
            }
        }
        val actions =
            checklistActions(checklistText) { item, _ ->
                state.applyEdit(Checklist.toggle(state.toText(), item.start))
            }
        DiaryRichEditor(
            state = state,
            modifier =
                Modifier
                    // 최소 높이를 두지 않음
                    // 키보드가 화면을 줄일 때 스크롤 칸이 초점 칸 전체를 보이려고 화면을 밀어 올림
                    // 빈 곳 누르기는 바깥 스크롤 칸(tapToWrite)이 받음
                    .fillMaxWidth()
                    .onGloballyPositioned { geometry.field = it }
                    .bringIntoViewRequester(reveal)
                    .onFocusChanged { focused = it.isFocused }
                    .focusRequester(focus)
                    .semantics { customActions = actions }
                    .checklistMarks(plain, { layout })
                    .pointerInput(state) {
                        // 표시를 누르면 커서를 옮기지 않고 체크만 바꿈
                        // 글자를 누르면 평소처럼 커서가 감
                        awaitEachGesture {
                            val down = awaitFirstDown(pass = PointerEventPass.Initial)
                            val start = layout?.checkLineAt(down.position, touch, state.toText(), editing = true) ?: return@awaitEachGesture
                            down.consume()
                            val up = waitForUpOrCancellation(PointerEventPass.Initial) ?: return@awaitEachGesture
                            up.consume()
                            val cursor = state.selection
                            state.applyEdit(Checklist.toggle(state.toText(), start))
                            state.selection = cursor
                        }
                    },
            textStyle = style.copy(color = colors.textPrimary),
            cursorBrush = SolidColor(colors.accentIcon),
            onTextLayout = {
                layout = it
                geometry.layout = it
            }
        )
    }
}

/** 체크리스트 항목이 같으면 같은 글로 침 */
private object SameChecklist : SnapshotMutationPolicy<String> {
    override fun equivalent(a: String, b: String): Boolean = Checklist.items(a) == Checklist.items(b)
}

private val WriteFailure.message: StringResource
    get() =
        when (this) {
            WriteFailure.PHOTO_REMOVE -> Res.string.write_photo_remove_failed
            WriteFailure.PHOTO_UNDO -> Res.string.write_photo_undo_failed
            WriteFailure.PHOTO_MOVE -> Res.string.write_photo_move_failed
            WriteFailure.DISCARD -> Res.string.write_discard_failed
            WriteFailure.CLOSE -> Res.string.write_close_failed
        }

internal fun RichTextState.applyEdit(edit: ChecklistEdit) = when {
    edit.start == edit.end -> addTextAtIndex(edit.start, edit.text)
    edit.text.isEmpty() -> removeTextRange(TextRange(edit.start, edit.end))
    else -> replaceTextRange(TextRange(edit.start, edit.end), edit.text)
}

/** 칩 줄 아래 자동 입력 팁. 처음 알리기와 권한 꺼짐은 함께 뜨지 않음 */
@Composable
private fun AutoTip(
    state: WriteUiState,
    actions: WriteActions,
    openLocationSettings: (locationOff: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    AutoTipRow(
        state.autoTip,
        onTurnOn = actions.onConvenience,
        onOpenSettings = { openLocationSettings(false) },
        onClose = actions.viewModel::closeAutoTip,
        modifier = modifier
    )
}

/** 넓은 화면 옆 칸: 기분, 날씨, 장소, 사진. 폰 칩 줄과 같은 순서(Figma "S2 · 태블릿") */
@Composable
private fun SidePanel(
    state: WriteUiState,
    actions: WriteActions,
    openLocationSettings: (locationOff: Boolean) -> Unit,
    onPick: () -> Unit,
    onPlace: () -> Unit
) {
    val vm = actions.viewModel
    Column(
        Modifier
            .width(DiaryWriteSize.sidePanel)
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(DiarySpacing.x6),
        verticalArrangement = Arrangement.spacedBy(DiarySpacing.x6)
    ) {
        AutoTip(state, actions, openLocationSettings)
        Section(stringResource(Res.string.write_mood)) { MoodGrid(state.mood, vm::selectMood) }
        Section(stringResource(Res.string.write_weather)) {
            WeatherGrid(state.weather, vm::selectWeather)
            WeatherAutoLine(
                state.autoWeather,
                state.weatherAuto,
                onRetry = vm::retryWeather,
                onOpenSettings = openLocationSettings
            )
        }
        Section(stringResource(Res.string.write_place)) { PlaceChip(state, vm.autoFilled, onPlace) }
        Section(stringResource(Res.string.write_add_photo)) {
            PhotoRow(state, actions, onPick, inset = null)
            PhotoReorderTip(state)
        }
        Notices(state)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DiarySpacing.x2)) {
        BasicText(title, style = DiaryTheme.typography.label.copy(color = DiaryTheme.colors.textSecondary))
        content()
    }
}

/** 한 번에 읽는 조각 크기 */
private const val PHOTO_CHUNK = 64 * 1024

// 원본을 통째로 메모리에 올리지 않고 조각으로 넘김
// 수십 MB 사진 여러 장을 고르면 메모리가 모자람
private fun PlatformFile.picked() = PickedImage { write ->
    source().buffered().use { source ->
        val chunk = ByteArray(PHOTO_CHUNK)
        while (true) {
            val read = source.readAtMostTo(chunk)
            if (read < 0) break
            write(chunk, read)
        }
    }
}

/** 화면 모델이 띄우는 Plus 권유. 한 번에 한 장이고 사진 한도가 먼저 */
private sealed interface PlusPrompt {
    data class PhotoLimit(val limit: Int) : PlusPrompt

    data object Checklist : PlusPrompt
}

private fun plusPromptOf(state: WriteUiState): PlusPrompt? {
    val photo = (state.photoNotice as? PhotoNotice.Limit)?.takeIf { it.canUpgrade }
    val pick = state.checklistPick
    return when {
        photo != null -> PlusPrompt.PhotoLimit(photo.limit)
        pick is ChecklistPick.Locked -> PlusPrompt.Checklist
        else -> null
    }
}
