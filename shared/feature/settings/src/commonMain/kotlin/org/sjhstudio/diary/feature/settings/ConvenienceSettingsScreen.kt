package org.sjhstudio.diary.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.designsystem.component.DiaryNoteLine
import org.sjhstudio.diary.core.designsystem.component.DiarySettingsSwitchRow
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBar
import org.sjhstudio.diary.core.designsystem.theme.DiarySpacing
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryWriteSize
import org.sjhstudio.diary.core.designsystem.theme.LocalScreenGutter
import org.sjhstudio.diary.core.ui.rememberLocationAccess
import org.sjhstudio.diary.feature.settings.resources.Res
import org.sjhstudio.diary.feature.settings.resources.auto_cannot_ask
import org.sjhstudio.diary.feature.settings.resources.auto_denied
import org.sjhstudio.diary.feature.settings.resources.auto_location_off
import org.sjhstudio.diary.feature.settings.resources.auto_open_settings
import org.sjhstudio.diary.feature.settings.resources.auto_permission_off
import org.sjhstudio.diary.feature.settings.resources.auto_place
import org.sjhstudio.diary.feature.settings.resources.auto_place_body
import org.sjhstudio.diary.feature.settings.resources.auto_weather
import org.sjhstudio.diary.feature.settings.resources.auto_weather_body
import org.sjhstudio.diary.feature.settings.resources.settings_convenience

/**
 * 편의 기능(Figma "편의 기능 (G6)", "편의 기능 상태")
 * 설정 > 일기 > 편의 기능. 쓰기를 돕는 설정을 모으는 자리
 * 위치 안내 문구는 두지 않음(켤 때 뜨는 시스템 창과 개인정보처리방침에 둠)
 */
@Composable
fun ConvenienceSettingsScreen(
    state: ConvenienceUiState,
    onToggle: (AutoField, Boolean) -> Unit,
    onOpenSettings: (locationOff: Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = DiaryTheme.colors
    Column(modifier.fillMaxSize().background(colors.canvas).systemBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        DiaryTopBar(title = stringResource(Res.string.settings_convenience), onBack = onBack)
        Column(
            Modifier
                .widthIn(max = DiaryWriteSize.settingsMax)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(top = DiarySpacing.x2)
        ) {
            AutoRow(AutoField.WEATHER, Res.string.auto_weather, Res.string.auto_weather_body, state, onToggle, onOpenSettings)
            AutoRow(AutoField.PLACE, Res.string.auto_place, Res.string.auto_place_body, state, onToggle, onOpenSettings)
        }
    }
}

@Composable
private fun AutoRow(
    field: AutoField,
    title: StringResource,
    body: StringResource,
    state: ConvenienceUiState,
    onToggle: (AutoField, Boolean) -> Unit,
    onOpenSettings: (locationOff: Boolean) -> Unit
) {
    DiarySettingsSwitchRow(
        stringResource(title),
        checked = state.isOn(field),
        onCheckedChange = { onToggle(field, it) },
        description = stringResource(body)
    )
    val notice = state.notice?.takeIf { it.first == field }?.second ?: return
    // 켠 줄 바로 아래, 줄 글과 같은 시작선
    DiaryNoteLine(
        stringResource(notice.text()),
        Modifier.fillMaxWidth().padding(start = LocalScreenGutter.current, end = LocalScreenGutter.current, bottom = DiarySpacing.x2),
        action = stringResource(Res.string.auto_open_settings),
        onAction = { onOpenSettings(notice == AutoNotice.LOCATION_OFF) }
    )
}

private fun AutoNotice.text(): StringResource = when (this) {
    AutoNotice.DENIED -> Res.string.auto_denied
    AutoNotice.CANNOT_ASK -> Res.string.auto_cannot_ask
    AutoNotice.PERMISSION_OFF -> Res.string.auto_permission_off
    AutoNotice.LOCATION_OFF -> Res.string.auto_location_off
}

/**
 * 편의 기능 화면과 위치 권한 묻기를 이음
 * 권한이 없으면 우리 설명 없이 바로 시스템 창. 이미 거부해 창을 못 띄우면 안내만
 */
@Composable
fun ConvenienceSettingsRoute(onBack: () -> Unit) {
    val viewModel = koinViewModel<ConvenienceViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val access = rememberLocationAccess()
    // 시스템 설정에서 허용하고 돌아오면 안내가 사라짐
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshLocation()
        onPauseOrDispose {}
    }
    ConvenienceSettingsScreen(
        state = state,
        onToggle = { field, enabled ->
            when {
                !enabled || state.location?.granted == true -> viewModel.setEnabled(field, enabled)

                access.cannotAsk(state.autoFill.locationAsked) -> viewModel.blocked(field, AutoNotice.CANNOT_ASK)

                else -> {
                    viewModel.askingLocation(field)
                    access.request { viewModel.refreshLocation() }
                }
            }
        },
        onOpenSettings = access::openSettings,
        onBack = onBack
    )
}
