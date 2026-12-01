package org.sjhstudio.diary.app.telemetry

import com.google.firebase.analytics.FirebaseAnalytics
import kotlin.test.Test
import kotlin.test.assertEquals
import org.sjhstudio.diary.core.platform.AnalyticsEvents

class FirebaseParamsTest {
    /** iOS와 같게 화면 이름과 종류를 함께 보냄 */
    @Test
    fun screenViewSendsNameAndClass() {
        assertEquals(
            mapOf(FirebaseAnalytics.Param.SCREEN_NAME to "WriteKey", FirebaseAnalytics.Param.SCREEN_CLASS to "WriteKey"),
            firebaseParams(AnalyticsEvents.SCREEN_VIEW, mapOf("screen" to "WriteKey"))
        )
    }

    @Test
    fun otherEventsKeepTheirParams() {
        val params = mapOf("step" to "copy")
        assertEquals(params, firebaseParams("migration_step", params))
    }
}
