package org.sjhstudio.diary.feature.settings

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.sjhstudio.diary.core.data.autofill.AutoField
import org.sjhstudio.diary.core.platform.LocationState
import org.sjhstudio.diary.core.testing.FakeAutoFillPreferences
import org.sjhstudio.diary.core.testing.TestTelemetry

// 편의 기능: 따로 켜고 끄기, 권한 거부·다시 묻지 못함·권한 꺼짐 안내
@OptIn(ExperimentalCoroutinesApi::class)
class ConvenienceViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val settings = FakeAutoFillPreferences()
    private var granted = true
    private var servicesOn = true
    private val location =
        object : LocationState {
            override fun granted(): Boolean = granted

            override suspend fun servicesOn(): Boolean = servicesOn
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = ConvenienceViewModel(settings, location, TestTelemetry)

    @Test
    fun weatherAndPlaceTurnOnSeparatelyAndRememberEverOn() = runTest(dispatcher) {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.setEnabled(AutoField.WEATHER, true)
        advanceUntilIdle()
        assertTrue(vm.state.value.autoFill.weather)
        assertFalse(vm.state.value.autoFill.place)
        vm.setEnabled(AutoField.WEATHER, false)
        advanceUntilIdle()
        assertFalse(vm.state.value.autoFill.weather)
        // 처음 알리기 팁은 한 번이라도 켰으면 다시 뜨지 않음
        assertTrue(vm.state.value.autoFill.everOn)
    }

    @Test
    fun deniedStaysOffWithNoticeUnderThatRow() = runTest(dispatcher) {
        granted = false
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.blocked(AutoField.PLACE, AutoNotice.DENIED)
        advanceUntilIdle()
        assertFalse(vm.state.value.autoFill.place)
        assertEquals(AutoField.PLACE to AutoNotice.DENIED, vm.state.value.notice)
        vm.blocked(AutoField.WEATHER, AutoNotice.CANNOT_ASK)
        advanceUntilIdle()
        assertEquals(AutoField.WEATHER to AutoNotice.CANNOT_ASK, vm.state.value.notice)
    }

    @Test
    fun allowingInSystemSettingsClearsBlockedNotice() = runTest(dispatcher) {
        granted = false
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.blocked(AutoField.WEATHER, AutoNotice.DENIED)
        advanceUntilIdle()
        granted = true
        vm.refreshLocation()
        advanceUntilIdle()
        assertNull(vm.state.value.notice)
    }

    @Test
    fun permissionTakenAwayKeepsSwitchOnAndShowsOneNotice() = runTest(dispatcher) {
        settings.update { it.copy(weather = true, place = true) }
        granted = false
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        // 읽기 전에는 안내를 띄우지 않음
        assertNull(vm.state.value.notice)
        vm.refreshLocation()
        advanceUntilIdle()
        // 켜짐을 몰래 바꾸지 않음, 둘 다 켜도 안내는 첫 줄 아래 하나
        assertTrue(vm.state.value.autoFill.weather)
        assertEquals(AutoField.WEATHER to AutoNotice.PERMISSION_OFF, vm.state.value.notice)
        granted = true
        servicesOn = false
        vm.refreshLocation()
        advanceUntilIdle()
        assertEquals(AutoField.WEATHER to AutoNotice.LOCATION_OFF, vm.state.value.notice)
    }

    @Test
    fun permissionAnswerTurnsOnOrExplainsEvenIfCallbackIsLost() = runTest(dispatcher) {
        granted = false
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        vm.askingLocation(AutoField.PLACE)
        advanceUntilIdle()
        assertTrue(vm.state.value.autoFill.locationAsked)
        // 권한 창에서 허용하고 돌아옴(회전으로 창의 결과가 사라져도 돌아올 때 위치 상태를 다시 읽음)
        granted = true
        vm.refreshLocation()
        advanceUntilIdle()
        assertTrue(vm.state.value.autoFill.place)
        // 거부하면 꺼진 채로 안내
        granted = false
        vm.askingLocation(AutoField.WEATHER)
        vm.refreshLocation()
        advanceUntilIdle()
        assertFalse(vm.state.value.autoFill.weather)
        assertEquals(AutoField.WEATHER to AutoNotice.DENIED, vm.state.value.notice)
    }
}
