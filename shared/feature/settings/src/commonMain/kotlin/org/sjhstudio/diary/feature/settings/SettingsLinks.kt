package org.sjhstudio.diary.feature.settings

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import org.sjhstudio.diary.feature.settings.resources.Res
import org.sjhstudio.diary.feature.settings.resources.settings_feedback_body
import org.sjhstudio.diary.feature.settings.resources.settings_feedback_no_mail
import org.sjhstudio.diary.feature.settings.resources.settings_feedback_subject

private const val SUPPORT_EMAIL = "sjunh812@naver.com"
private const val PLAY_LISTING = "https://play.google.com/store/apps/details?id=org.sjhstudio.diary"
private const val APP_STORE_REVIEW = "https://apps.apple.com/app/id6835116731?action=write-review"
private const val PLATFORM_ANDROID = "android"
private const val PLATFORM_IOS = "ios"

private const val FEATURE_SURVEY_KO = "https://docs.google.com/forms/d/e/1FAIpQLSdPvleZ5KnV9QbCScs7shJNHFb_LNVaRTUqw8z2h8iUY4IA_Q/viewform"
private const val FEATURE_SURVEY_EN = "https://docs.google.com/forms/d/e/1FAIpQLSfm1C5KtUYLdVzdrriu1BRSPmg8jNflF_xQLXdLAYSe7meyMw/viewform"

/**
 * 원하는 기능 설문(구글 폼). 앱 화면 언어가 한국어면 한국어 폼, 그 밖은 영어 폼
 * 앱도 맞는 언어가 없으면 영어로 보여서 같은 기준을 씀. 폼의 버튼 글자는 구글이 보는 사람 언어로 바꿈
 */
fun featureSurveyUrl(language: String): String = if (language == "ko") FEATURE_SURVEY_KO else FEATURE_SURVEY_EN

/** 의견 메일 주소와, 메일 앱이 없을 때 보일 안내 */
data class FeedbackLink(val url: String, val noMail: String)

/**
 * 스토어의 앱 페이지
 * 인앱 평가 창은 버튼으로 부르면 안 되고 뜨지 않을 수도 있어 버튼은 스토어로 보냄
 * App Store는 Apple이 안내하는 리뷰 쓰기 주소로 바로 보냄
 */
fun storeReviewUrl(platform: String): String? = when (platform) {
    PLATFORM_ANDROID -> PLAY_LISTING
    PLATFORM_IOS -> APP_STORE_REVIEW
    else -> null
}

/**
 * 의견 메일
 * 앱 버전, 운영체제, 기종만 넣고 일기 내용은 넣지 않음(헌법 II)
 * 사용자가 보내기 전에 메일에서 보고 지울 수 있음
 */
@Composable
fun rememberFeedbackLink(version: String, os: String, model: String): FeedbackLink {
    val subject = stringResource(Res.string.settings_feedback_subject)
    val body = stringResource(Res.string.settings_feedback_body, version, os, model)
    return FeedbackLink(
        "mailto:$SUPPORT_EMAIL?subject=${subject.percentEncoded()}&body=${body.percentEncoded()}",
        stringResource(Res.string.settings_feedback_no_mail, SUPPORT_EMAIL)
    )
}

/** 메일 주소 뒤의 값은 UTF-8로 낱낱이 바꿔야 어느 메일 앱에서나 깨지지 않음 */
internal fun String.percentEncoded(): String = encodeToByteArray().joinToString("") { byte ->
    val value = byte.toInt() and BYTE_MASK
    val char = value.toChar()
    if (value < ASCII_END && char.isLetterOrDigit()) char.toString() else "%" + value.toString(HEX).uppercase().padStart(2, '0')
}

private const val BYTE_MASK = 0xFF
private const val ASCII_END = 0x80
private const val HEX = 16
