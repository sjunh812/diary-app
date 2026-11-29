package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/** 위치 허용을 묻는 시스템 창과 기기 설정 열기 */
@Stable
interface LocationAccess {
    /** 아직 묻지 않았으면 묻고, 끝나면 허용 여부를 알림. 이미 답했으면 창 없이 지금 상태 */
    fun request(onResult: (granted: Boolean) -> Unit)

    /**
     * 허용하지 않았고 시스템 창을 더 띄울 수 없음(iOS 거부, Android 다시 묻지 않음)
     * Android는 묻기 전과 영영 거부를 같은 값으로 줘서 [askedBefore]로 가름
     */
    fun cannotAsk(askedBefore: Boolean): Boolean

    /** [locationOff]면 기기 위치 설정, 아니면 이 앱의 설정 열기 */
    fun openSettings(locationOff: Boolean)
}

@Composable
expect fun rememberLocationAccess(): LocationAccess
