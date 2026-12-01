package org.sjhstudio.diary.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class FeatureSurveyUrlTest {
    @Test
    fun korean_opens_the_korean_form_and_others_the_english_form() {
        val korean = featureSurveyUrl("ko")
        val english = featureSurveyUrl("en")
        assertNotEquals(korean, english)
        // 맞는 폼이 없는 언어는 앱처럼 영어
        listOf("ja", "zh-Hant", "es", "pt", "de", "fr").forEach { assertEquals(english, featureSurveyUrl(it)) }
    }
}
