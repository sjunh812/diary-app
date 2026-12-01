package org.sjhstudio.diary.core.platform

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.io.IOException
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.sjhstudio.diary.core.model.GeoPoint

/** 위치를 한 번 읽고 기기 지오코더로 동네 이름을 찾음. 대략 위치만 허용돼도 그대로 씀 */
class AndroidPlaceFinder(private val context: Context, private val state: LocationState) : PlaceFinder {
    override suspend fun find(withName: Boolean): PlaceLookup {
        state.unavailable()?.let { return it }
        val location = withTimeoutOrNull(LOCATE_TIMEOUT_MILLIS) { currentLocation() } ?: return PlaceLookup.NotFound
        // 주소를 못 찾아도 날씨는 받을 수 있어 위치는 돌려줌
        val name = if (withName && Geocoder.isPresent()) withTimeoutOrNull(ADDRESS_MILLIS) { address(location) }?.parts()?.label() else null
        return PlaceLookup.Found(name, GeoPoint(location.latitude, location.longitude))
    }

    // 영국은 도시가 locality가 아니라 subAdminArea(Greater London, Edinburgh)로 옴
    private fun Address.parts() = PlaceParts(
        countryCode = countryCode,
        region = adminArea,
        city = locality ?: subAdminArea,
        district = subLocality,
        street = thoroughfare
    )

    @SuppressLint("MissingPermission") // find()가 먼저 확인
    private suspend fun currentLocation(): Location? = suspendCancellableCoroutine { continuation ->
        val cancel = CancellationTokenSource()
        continuation.invokeOnCancellation { cancel.cancel() }
        LocationServices.getFusedLocationProviderClient(context)
            .getCurrentLocation(REQUEST, cancel.token)
            .addOnCompleteListener { task -> continuation.resume(if (task.isSuccessful) task.result else null) }
    }

    private suspend fun address(location: Location): Address? {
        val geocoder = Geocoder(context, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(
                    location.latitude,
                    location.longitude,
                    1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            continuation.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            continuation.resume(null)
                        }
                    }
                )
            }
        }
        return withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(location.latitude, location.longitude, 1)?.firstOrNull()
            } catch (_: IOException) {
                null
            }
        }
    }

    private companion object {
        const val LOCATE_MILLIS = 8_000L
        const val LOCATE_TIMEOUT_MILLIS = 10_000L
        const val ADDRESS_MILLIS = 5_000L
        const val RECENT_MILLIS = 60_000L

        // 누를 때 한 번만 읽고 끝나 정확도 우선. 1분 안에 읽은 값이 있으면 그대로 씀
        val REQUEST: CurrentLocationRequest =
            CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setDurationMillis(LOCATE_MILLIS)
                .setMaxUpdateAgeMillis(RECENT_MILLIS)
                .build()
    }
}
