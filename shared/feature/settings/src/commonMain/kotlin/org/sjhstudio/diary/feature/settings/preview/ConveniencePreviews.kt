package org.sjhstudio.diary.feature.settings.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.AutoFillSettings
import org.sjhstudio.diary.feature.settings.ConvenienceSettingsScreen
import org.sjhstudio.diary.feature.settings.ConvenienceUiState
import org.sjhstudio.diary.feature.settings.LocationNow

// 편의 기능(G6)과 상태. 값은 Figma "편의 기능 상태"와 같음

private val allowed = LocationNow(granted = true, servicesOn = true)
private val notAllowed = LocationNow(granted = false, servicesOn = true)

@Composable
private fun Convenience(state: ConvenienceUiState, dark: Boolean = false) = DiaryTheme(darkTheme = dark) {
    ConvenienceSettingsScreen(state, onToggle = { _, _ -> }, onOpenSettings = {}, onBack = {})
}

@Preview(name = "G6 편의 기능 · 모두 꺼짐 · 라이트", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun AllOffLight() = Convenience(ConvenienceUiState(location = allowed))

@Preview(name = "G6 편의 기능 · 모두 꺼짐 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun AllOffDark() = Convenience(ConvenienceUiState(location = allowed), dark = true)

@Preview(name = "G6 편의 기능 · 날씨 켜짐", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun WeatherOn() = Convenience(ConvenienceUiState(AutoFillSettings(weather = true), allowed))

@Preview(name = "G6 편의 기능 · 권한을 거부함", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun Denied() = Convenience(ConvenienceUiState(location = notAllowed).blocked(AutoField.WEATHER, deniedNow = true))

@Preview(name = "G6 편의 기능 · 다시 묻지 못함", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun CannotAsk() = Convenience(ConvenienceUiState(location = notAllowed).blocked(AutoField.WEATHER, deniedNow = false))

@Preview(name = "G6 편의 기능 · 위치 권한 꺼짐", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun PermissionOff() = Convenience(ConvenienceUiState(AutoFillSettings(weather = true, place = true), notAllowed))

@Preview(name = "G6 편의 기능 · 위치 권한 꺼짐 · 다크", locale = "ko", widthDp = 390, heightDp = 844)
@Composable
private fun PermissionOffDark() = Convenience(ConvenienceUiState(AutoFillSettings(weather = true, place = true), notAllowed), dark = true)

@Preview(name = "G6 편의 기능 · 태블릿 오른쪽 칸", locale = "ko", widthDp = 664, heightDp = 834)
@Composable
private fun Tablet() = Convenience(ConvenienceUiState(AutoFillSettings(weather = true), allowed))
