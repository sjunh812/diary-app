package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusDenied
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLAuthorizationStatusRestricted
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import platform.darwin.NSObject

@Composable
actual fun rememberLocationAccess(): LocationAccess = remember { IosLocationAccess() }

private class IosLocationAccess : LocationAccess {
    private val manager = CLLocationManager()

    // 관리자는 대리자를 약하게 잡아 여기서 들고 있음
    private var waiter: AuthorizationWaiter? = null

    override fun request(onResult: (Boolean) -> Unit) {
        if (manager.authorizationStatus != kCLAuthorizationStatusNotDetermined) {
            onResult(manager.granted())
            return
        }
        waiter =
            AuthorizationWaiter {
                waiter = null
                manager.delegate = null
                onResult(manager.granted())
            }
        manager.delegate = waiter
        manager.requestWhenInUseAuthorization()
    }

    override fun cannotAsk(askedBefore: Boolean): Boolean =
        manager.authorizationStatus == kCLAuthorizationStatusDenied || manager.authorizationStatus == kCLAuthorizationStatusRestricted

    override fun openSettings(locationOff: Boolean) {
        // iOS는 앱 설정만 바로 열 수 있어 위치 서비스도 그 안내를 따라감
        val url = NSURL.URLWithString(UIApplicationOpenSettingsURLString) ?: return
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>(), completionHandler = null)
    }

    private fun CLLocationManager.granted(): Boolean =
        authorizationStatus == kCLAuthorizationStatusAuthorizedWhenInUse || authorizationStatus == kCLAuthorizationStatusAuthorizedAlways
}

private class AuthorizationWaiter(private val onDecided: () -> Unit) :
    NSObject(),
    CLLocationManagerDelegateProtocol {
    override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
        // 대리자를 달자마자 지금 상태로 한 번 불림
        // 고른 뒤에만 넘어감
        if (manager.authorizationStatus != kCLAuthorizationStatusNotDetermined) onDecided()
    }
}
