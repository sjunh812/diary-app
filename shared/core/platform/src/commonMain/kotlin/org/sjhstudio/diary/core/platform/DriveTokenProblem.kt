package org.sjhstudio.diary.core.platform

/**
 * 조용히 받은 드라이브 권한 결과에서 토큰을 쓸 수 없는 까닭(비치명 보고 코드)
 * 동의가 필요한 결과는 토큰이 비어 오므로 토큰보다 먼저 봄. 섞이면 "다시 동의 필요"와 "토큰 없음"을 가를 수 없음
 * 쓸 수 있으면 null
 */
internal fun driveTokenProblem(token: String?, needsConsent: Boolean, hasDriveScope: Boolean): String? = when {
    needsConsent -> DriveTokenProblems.NEEDS_CONSENT
    token == null -> DriveTokenProblems.NO_TOKEN
    !hasDriveScope -> DriveTokenProblems.NO_DRIVE_SCOPE
    else -> null
}

internal object DriveTokenProblems {
    /** 사용자가 권한을 거뒀거나 계정이 바뀌어 동의 창이 필요함. 백그라운드에서는 띄울 수 없음 */
    const val NEEDS_CONSENT = "app.needsConsent"

    /** 동의도 필요 없다는데 토큰이 없음. 원인을 모르는 실패 */
    const val NO_TOKEN = "app.noToken"

    /** 동의 화면에서 드라이브 항목을 빼고 허용함 */
    const val NO_DRIVE_SCOPE = "app.noDriveScope"
}
