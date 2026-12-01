package org.sjhstudio.diary.core.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse

/** 앱을 쓰는 동안 또는 항상 허용 */
fun CLLocationManager.locationGranted(): Boolean =
    authorizationStatus == kCLAuthorizationStatusAuthorizedWhenInUse || authorizationStatus == kCLAuthorizationStatusAuthorizedAlways

class IosLocationState : LocationState {
    override fun granted(): Boolean = CLLocationManager().locationGranted()

    // 화면 스레드에서 부르면 화면이 멈출 수 있다고 Apple이 경고함
    override suspend fun servicesOn(): Boolean = withContext(Dispatchers.Default) { CLLocationManager.locationServicesEnabled() }
}
