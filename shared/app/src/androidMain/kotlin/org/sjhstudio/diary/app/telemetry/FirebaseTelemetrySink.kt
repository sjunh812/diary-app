package org.sjhstudio.diary.app.telemetry

import android.content.Context
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import org.sjhstudio.diary.core.platform.AnalyticsEvents
import org.sjhstudio.diary.core.platform.NoTelemetrySink
import org.sjhstudio.diary.core.platform.TelemetrySink

/**
 * 고정 표를 지난 이벤트와 키만 받음([org.sjhstudio.diary.core.platform.Telemetry])
 * 일기 내용은 여기까지 오지 않음(헌법 II)
 */
private class FirebaseTelemetrySink(context: Context) : TelemetrySink {
    private val analytics = FirebaseAnalytics.getInstance(context)
    private val crashlytics = FirebaseCrashlytics.getInstance()

    override fun log(event: String, params: Map<String, String>) {
        val bundle = Bundle()
        firebaseParams(event, params).forEach(bundle::putString)
        analytics.logEvent(event, bundle)
    }

    override fun setCustomKey(key: String, value: String) = crashlytics.setCustomKey(key, value)

    // 메시지와 원인은 버리고 예외 종류와 호출 위치만 남김. 메시지에 일기 글이 섞일 수 있음
    override fun recordCaught(error: Throwable) {
        crashlytics.recordException(CaughtException(error.javaClass.name).apply { stackTrace = error.stackTrace })
    }

    override fun recordError(domain: String, code: Long) = crashlytics.recordException(ReportedError(domain, code))
}

/**
 * 받아 넘긴 오류. 종류 이름과 번호만 담음
 * Crashlytics는 스택으로 묶어서 종류마다 다른 위치를 둠(iOS NSError의 domain·code 묶음과 같게)
 */
private class ReportedError(domain: String, code: Long) : Exception("$domain $code") {
    init {
        stackTrace = arrayOf(StackTraceElement("ReportedError", domain, null, code.toInt()))
    }
}

/** 처리된 예외를 보고할 때 쓰는 껍데기. 이름에 원래 예외 종류만 담음 */
private class CaughtException(kind: String) : Exception(kind)

/** 화면 보기는 Firebase 표준 이름으로. 화면 이름과 종류 모두 화면 키(iOS `FirebaseReporter`와 같음) */
internal fun firebaseParams(event: String, params: Map<String, String>): Map<String, String> {
    // AnalyticsEvents 표의 화면 키. 정해진 화면 이름만 지나옴
    val screen = params["screen"]
    if (event != AnalyticsEvents.SCREEN_VIEW || screen == null) return params
    return mapOf(FirebaseAnalytics.Param.SCREEN_NAME to screen, FirebaseAnalytics.Param.SCREEN_CLASS to screen)
}

/** `google-services.json` 없이 만든 빌드는 Firebase가 꺼져 있어 아무것도 보내지 않음 */
fun telemetrySink(context: Context): TelemetrySink =
    if (FirebaseApp.getApps(context).isEmpty()) NoTelemetrySink else FirebaseTelemetrySink(context)
