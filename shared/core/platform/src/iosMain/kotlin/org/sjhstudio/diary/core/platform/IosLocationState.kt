package org.sjhstudio.diary.core.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse

class IosLocationState : LocationState {
    override fun granted(): Boolean {
        val status = CLLocationManager().authorizationStatus
        return status == kCLAuthorizationStatusAuthorizedWhenInUse || status == kCLAuthorizationStatusAuthorizedAlways
    }

    // 화면 스레드에서 부르면 화면이 멈출 수 있다고 Apple이 경고함
    override suspend fun servicesOn(): Boolean = withContext(Dispatchers.Default) { CLLocationManager.locationServicesEnabled() }
}
