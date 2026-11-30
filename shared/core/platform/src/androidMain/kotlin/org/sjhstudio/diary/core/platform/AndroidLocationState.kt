package org.sjhstudio.diary.core.platform

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

/** 정확·대략 위치 권한. 하나만 허용돼도 씀 */
val LOCATION_PERMISSIONS = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)

fun Context.locationGranted(): Boolean = LOCATION_PERMISSIONS.any {
    ContextCompat.checkSelfPermission(this, it) ==
        PackageManager.PERMISSION_GRANTED
}

class AndroidLocationState(private val context: Context) : LocationState {
    override fun granted(): Boolean = context.locationGranted()

    override suspend fun servicesOn(): Boolean =
        context.getSystemService(LocationManager::class.java)?.let(LocationManagerCompat::isLocationEnabled) == true
}
