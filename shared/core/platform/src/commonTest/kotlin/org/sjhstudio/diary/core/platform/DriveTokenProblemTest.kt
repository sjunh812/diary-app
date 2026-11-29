package org.sjhstudio.diary.core.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

// 자동 백업이 토큰을 못 받은 까닭을 섞지 않고 보고하는지
class DriveTokenProblemTest {
    @Test
    fun needsConsentWinsOverEmptyToken() {
        // 동의가 필요한 결과는 토큰이 비어 옴. 예전에는 이것이 "토큰 없음"으로 기록됨
        assertEquals(DriveTokenProblems.NEEDS_CONSENT, driveTokenProblem(token = null, needsConsent = true, hasDriveScope = false))
    }

    @Test
    fun emptyTokenWithoutConsentIsUnknown() {
        assertEquals(DriveTokenProblems.NO_TOKEN, driveTokenProblem(token = null, needsConsent = false, hasDriveScope = true))
    }

    @Test
    fun missingDriveScope() {
        assertEquals(DriveTokenProblems.NO_DRIVE_SCOPE, driveTokenProblem(token = "t", needsConsent = false, hasDriveScope = false))
    }

    @Test
    fun usableToken() {
        assertNull(driveTokenProblem(token = "t", needsConsent = false, hasDriveScope = true))
    }
}
