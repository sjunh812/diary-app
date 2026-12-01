package org.sjhstudio.diary.core.platform

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class LocationStateTest {
    /** 권한도 위치 서비스도 꺼져 있으면 권한 안내가 먼저 */
    @Test
    fun permission_is_checked_before_location_services() = runTest {
        assertEquals(PlaceLookup.Denied, FixedLocationState(granted = false, servicesOn = false).unavailable())
        assertEquals(PlaceLookup.LocationOff, FixedLocationState(granted = true, servicesOn = false).unavailable())
        assertNull(FixedLocationState(granted = true, servicesOn = true).unavailable())
    }

    private class FixedLocationState(private val granted: Boolean, private val servicesOn: Boolean) : LocationState {
        override fun granted(): Boolean = granted

        override suspend fun servicesOn(): Boolean = servicesOn
    }
}
