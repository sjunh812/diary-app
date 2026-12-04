package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import org.jetbrains.compose.resources.Font
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.designsystem.resources.Res
import org.sjhstudio.diary.core.designsystem.resources.changwon_round_regular
import org.sjhstudio.diary.core.designsystem.resources.hakgyoansim_badasseugi_light
import org.sjhstudio.diary.core.designsystem.resources.nanum_cheer_regular
import org.sjhstudio.diary.core.designsystem.resources.rix_watermelon_regular
import org.sjhstudio.diary.core.designsystem.theme.BodyFontSize
import org.sjhstudio.diary.core.designsystem.theme.DiaryFontMetrics
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.designsystem.theme.DiaryTypeface
import org.sjhstudio.diary.core.designsystem.theme.pretendardFamily
import org.sjhstudio.diary.core.designsystem.theme.withTypeface
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.BodyTextSize
import org.sjhstudio.diary.core.model.DiaryFont
import org.sjhstudio.diary.core.platform.FontInstaller

/**
 * 앱에 넣은 본문 글꼴(3.5MB 이하, `docs/design.md` 일기 본문 글꼴 11종)
 * 나머지는 고를 때 받음
 */
val BUNDLED_DIARY_FONTS: Set<DiaryFont> =
    setOf(
        DiaryFont.PRETENDARD,
        DiaryFont.SYSTEM,
        DiaryFont.NANUM_CHEER,
        DiaryFont.CHANGWON_ROUND,
        DiaryFont.HAKGYOANSIM_BADASSEUGI,
        DiaryFont.RIX_WATERMELON
    )

/**
 * 사용자가 고른 글꼴과 그 메트릭
 * 앱에 넣은 글꼴은 리소스에서 읽고, 받는 글꼴은 [installed]의 받은 파일로 만듦
 * 받기 전이거나 읽지 못하면 Pretendard로 보임(글꼴을 받는 동안에도 일기는 읽힘)
 * 고른 글꼴 하나만 읽음
 * 앱 전체 글자에 씀(헌법 V)
 * [installed]는 기본값이 없음. 빠뜨리면 받은 글꼴이 Pretendard로 보임
 */
@Composable
fun diaryBodyTypeface(font: DiaryFont, installed: (DiaryFont) -> FontFamily?): DiaryTypeface = key(font) {
    // iOS의 Font()는 화면 상태 자리를 씀
    // 글꼴마다 자리를 나누지 않으면 글꼴을 바꿀 때 자리가 어긋나 앱이 멈춤
    typefaceOf(font, installed)
}

@Composable
private fun typefaceOf(font: DiaryFont, installed: (DiaryFont) -> FontFamily?): DiaryTypeface = when (font) {
    DiaryFont.SYSTEM -> DiaryTypeface(FontFamily.Default, font.metrics)
    DiaryFont.PRETENDARD -> pretendardTypeface()
    DiaryFont.NANUM_CHEER -> DiaryTypeface(FontFamily(Font(Res.font.nanum_cheer_regular)), font.metrics)
    DiaryFont.CHANGWON_ROUND -> DiaryTypeface(FontFamily(Font(Res.font.changwon_round_regular)), font.metrics)
    DiaryFont.HAKGYOANSIM_BADASSEUGI -> DiaryTypeface(FontFamily(Font(Res.font.hakgyoansim_badasseugi_light)), font.metrics)
    DiaryFont.RIX_WATERMELON -> DiaryTypeface(FontFamily(Font(Res.font.rix_watermelon_regular)), font.metrics)
    else -> installed(font)?.let { DiaryTypeface(it, font.metrics) } ?: pretendardTypeface()
}

@Composable
private fun pretendardTypeface() = DiaryTypeface(pretendardFamily(), DiaryFontMetrics.Pretendard)

/**
 * 글꼴 파일에서 잰 줄 상자와 한글 잉크 범위(글자 크기 1 기준)
 * 줄 상자는 OS/2 USE_TYPO_METRICS가 켜진 글꼴은 typo 값, 그 밖은 hhea 값(Skia가 고르는 값)
 * 잉크는 자주 쓰는 한글 41자 경계의 평균. 글꼴 파일을 바꾸면 다시 잼(`docs/design.md` 일기 본문 글꼴)
 */
private val DiaryFont.metrics: DiaryFontMetrics?
    get() = when (this) {
        DiaryFont.PRETENDARD -> DiaryFontMetrics.Pretendard
        DiaryFont.SYSTEM -> null
        DiaryFont.HAKGYOANSIM_BADASSEUGI -> DiaryFontMetrics(0.820f, 0.200f, 0.720f, -0.111f)
        DiaryFont.CHANGWON_ROUND -> DiaryFontMetrics(0.940f, 0.260f, 0.768f, -0.052f)
        DiaryFont.BUSAN_DANDI_MYEONGJO -> DiaryFontMetrics(1.130f, 0.385f, 0.789f, -0.161f)
        DiaryFont.GOWUN_BATANG -> DiaryFontMetrics(1.160f, 0.288f, 0.843f, -0.028f)
        DiaryFont.OWNGLYPH_WISEELIST -> DiaryFontMetrics(0.800f, 0.200f, 0.664f, -0.060f)
        DiaryFont.KYOBO_2019 -> DiaryFontMetrics(0.900f, 0.350f, 0.651f, -0.084f)
        DiaryFont.NANUM_JEOMGGOL -> DiaryFontMetrics(0.920f, 0.230f, 0.620f, -0.056f)
        DiaryFont.NANUM_CHEER -> DiaryFontMetrics(0.920f, 0.230f, 0.528f, -0.075f)
        DiaryFont.RIX_WATERMELON -> DiaryFontMetrics(0.951f, 0.242f, 0.719f, -0.095f)
        DiaryFont.SEJONG_GEULGGOT -> DiaryFontMetrics(0.910f, 0.230f, 0.715f, -0.083f)
    }

/**
 * 앱에 넣은 글꼴의 리소스 파일 이름(`composeResources/.../font/`)
 * 시작할 때 미리 읽는 쪽이 씀
 * [typefaceOf]의 리소스와 같은 파일이어야 미리 읽은 것이 쓰임
 */
val BUNDLED_FONT_FILES: Map<DiaryFont, String> =
    mapOf(
        DiaryFont.NANUM_CHEER to "nanum_cheer_regular.ttf",
        DiaryFont.CHANGWON_ROUND to "changwon_round_regular.otf",
        DiaryFont.HAKGYOANSIM_BADASSEUGI to "hakgyoansim_badasseugi_light.otf",
        DiaryFont.RIX_WATERMELON to "rix_watermelon_regular.otf"
    )

/**
 * 일기 본문 글자 스타일: 고른 글꼴과 본문 글자 크기 단계
 * 크기는 sp라 기기 글자 크기 위에 곱해짐
 * 글자 크기 단계는 일기 본문에만 걸려서 메뉴와 버튼은 이 스타일을 쓰지 않음
 */
@Composable
fun diaryBodyTextStyle(font: DiaryFont, size: BodyTextSize, installed: (DiaryFont) -> FontFamily?): TextStyle =
    DiaryTheme.typography.reading
        .copy(fontSize = size.fontSizeSp.sp, lineHeight = size.lineHeightSp.sp)
        .withTypeface(diaryBodyTypeface(font, installed))

/**
 * 목록 미리보기
 * 고른 글꼴을 쓰고, 크기는 기본 단계에서 `body`가 되게 같은 비율로 줄임
 * 본문보다 한 단계 작아야 목록이 빽빽하지 않음
 */
@Composable
fun diaryPreviewTextStyle(font: DiaryFont, size: BodyTextSize, installed: (DiaryFont) -> FontFamily?): TextStyle {
    val body = DiaryTheme.typography.body
    val ratio = size.fontSizeSp.toFloat() / BodyTextSize.DEFAULT.fontSizeSp
    return body
        .copy(fontSize = BodyFontSize * ratio, lineHeight = body.lineHeight * ratio)
        .withTypeface(diaryBodyTypeface(font, installed))
}

/**
 * 사용자가 고른 글꼴과 본문 크기
 * 목록 미리보기, 상세, 쓰기가 같이 씀
 */
data class BodyLook(val font: DiaryFont = DiaryFont.DEFAULT, val size: BodyTextSize = BodyTextSize.DEFAULT, val fontPath: String? = null)

/**
 * 설정에서 꺼낸 본문 모양
 * [fontPath]는 글꼴 ID로 받아 둔 파일을 찾음
 */
fun AppSettings.bodyLook(fontPath: (String) -> String?): BodyLook = BodyLook(font, bodyTextSize, fontPath(font.id))

/**
 * 화면 모델이 쓰는 본문 모양
 * 홈, 상세, 달력, 찾기, 쓰기, 설정이 같이 씀
 * 글꼴을 바꾸거나 고른 글꼴을 다 받으면 바로 따라오게 화면 모델이 살아 있는 동안 늘 봄
 */
fun SettingsRepository.bodyLookIn(scope: CoroutineScope, fonts: FontInstaller): StateFlow<BodyLook> =
    combine(settings, fonts.changes) { app, _ -> app.bodyLook(fonts::installedPath) }
        .stateInSafely(scope, SharingStarted.Eagerly, BodyLook())
