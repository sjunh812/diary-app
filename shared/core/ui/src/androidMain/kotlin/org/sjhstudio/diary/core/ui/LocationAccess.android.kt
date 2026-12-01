package org.sjhstudio.diary.core.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import org.sjhstudio.diary.core.platform.LOCATION_PERMISSIONS
import org.sjhstudio.diary.core.platform.locationGranted

@Composable
actual fun rememberLocationAccess(): LocationAccess {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<((Boolean) -> Unit)?>(null) }
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { results ->
            // 대략 위치만 허용해도 씀
            pending?.invoke(results.values.any { it } || context.locationGranted())
            pending = null
        }
    return remember(context, launcher) {
        object : LocationAccess {
            override fun request(onResult: (Boolean) -> Unit) {
                pending = onResult
                // 정확한 위치만 물으면 안드로이드 12 일부 버전이 무시해 둘을 함께 물음
                launcher.launch(LOCATION_PERMISSIONS.toTypedArray())
            }

            override fun cannotAsk(askedBefore: Boolean): Boolean {
                val activity = context.findActivity()
                return askedBefore && !context.locationGranted() && activity != null &&
                    LOCATION_PERMISSIONS.none { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }
            }

            override fun openSettings(locationOff: Boolean) {
                if (locationOff) context.openSystemSettings(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) else context.openAppInfo()
            }
        }
    }
}
