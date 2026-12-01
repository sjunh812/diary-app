package org.sjhstudio.diary.feature.write

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.data.autofill.AutoFill
import org.sjhstudio.diary.core.data.autofill.AutoFillFailure
import org.sjhstudio.diary.core.model.AutoFillSettings
import org.sjhstudio.diary.core.model.Draft
import org.sjhstudio.diary.core.model.DraftKey
import org.sjhstudio.diary.core.model.GeoPoint
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.Weather
import org.sjhstudio.diary.core.platform.LocationState
import org.sjhstudio.diary.core.platform.PlaceFinder
import org.sjhstudio.diary.core.platform.PlaceLookup
import org.sjhstudio.diary.core.testing.FakeAutoFillPreferences
import org.sjhstudio.diary.core.testing.FakeDraftRepository
import org.sjhstudio.diary.core.testing.TestClock
import org.sjhstudio.diary.core.weather.WeatherResult
import org.sjhstudio.diary.core.weather.WeatherSource

// 날씨·장소 자동 입력. 사용자 값을 덮지 않는지를 먼저 봄
@OptIn(ExperimentalCoroutinesApi::class)
class WriteAutoFillTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = TestClock(Instant.parse("2026-11-29T03:00:00Z"))
    private val today = LocalDate(2026, 11, 29)
    private val settings = FakeAutoFillPreferences(AutoFillSettings(weather = true, place = true, everOn = true))
    private var granted = true
    private var place = CompletableDeferred<PlaceLookup>()
    private var weather = CompletableDeferred<WeatherResult>()
    private var located = 0

    private val autoFill =
        AutoFill(
            object : PlaceFinder {
                override suspend fun find(withName: Boolean): PlaceLookup {
                    located++
                    return place.await()
                }
            },
            object : WeatherSource {
                override suspend fun current(point: GeoPoint): WeatherResult = weather.await()
            }
        )
    private val location =
        object : LocationState {
            override fun granted(): Boolean = granted

            override suspend fun servicesOn(): Boolean = true
        }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun vm(target: WriteTarget = WriteTarget.New(), repository: FakeDraftRepository = FakeDraftRepository()) = testWriteViewModel(
        target,
        repository,
        clock,
        TimeZone.UTC,
        autoFill = autoFill,
        autoFillPreferences = settings,
        location = location
    )

    private fun found(name: String? = "마포구 망원동") = PlaceLookup.Found(name, GeoPoint(37.55, 126.9))

    @Test
    fun fillsEmptyChipsOnTodayNewEntry() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        val state = viewModel.state.value
        assertEquals("마포구 망원동", state.placeName)
        assertEquals(Weather.SUNNY, state.weather)
        assertTrue(state.weatherAuto)
        assertEquals(AutoSlot.Idle, state.autoWeather)
    }

    @Test
    fun findingShowsOnlyAfterDelayAndStaysForMinimum() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        advanceTimeBy(299)
        assertEquals(AutoSlot.Idle, viewModel.state.value.autoWeather)
        advanceTimeBy(2)
        assertEquals(AutoSlot.Finding, viewModel.state.value.autoWeather)
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.RAIN))
        runCurrent()
        // 보이고 600ms 전에는 바뀌지 않음
        assertEquals(AutoSlot.Finding, viewModel.state.value.autoWeather)
        advanceUntilIdle()
        assertEquals(Weather.RAIN, viewModel.state.value.weather)
    }

    @Test
    fun quickAnswerNeverShowsFinding() = runTest(dispatcher) {
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.CLOUDY))
        val viewModel = vm()
        val seen = mutableListOf<AutoSlot>()
        runCurrent()
        seen += viewModel.state.value.autoWeather
        advanceUntilIdle()
        seen += viewModel.state.value.autoWeather
        assertFalse(AutoSlot.Finding in seen)
        assertEquals(Weather.CLOUDY, viewModel.state.value.weather)
    }

    @Test
    fun userValueWinsOverLateResult() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        viewModel.selectWeather(Weather.SNOW)
        viewModel.placeTyped()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertEquals(Weather.SNOW, viewModel.state.value.weather)
        assertFalse(viewModel.state.value.weatherAuto)
        assertEquals("", viewModel.state.value.placeName)
    }

    @Test
    fun clearingOrPickingRecentPlaceCountsAsTouch() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        viewModel.setPlace("연남동")
        viewModel.selectWeather(null)
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertEquals("연남동", viewModel.state.value.placeName)
        assertNull(viewModel.state.value.weather)
    }

    @Test
    fun sheetKeepsAutoWeatherOnSameTapAndChangesOnOther() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        viewModel.selectWeather(Weather.SUNNY, fromSheet = true)
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
        assertTrue(viewModel.state.value.weatherAuto)
        viewModel.selectWeather(Weather.RAIN, fromSheet = true)
        assertEquals(Weather.RAIN, viewModel.state.value.weather)
        assertFalse(viewModel.state.value.weatherAuto)
    }

    @Test
    fun clearRemovesAutoWeather() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertTrue(viewModel.state.value.weatherAuto)
        // 날씨 시트의 [선택 안 함]. 예전에는 지금 날씨를 넘겨 자동 날씨를 다시 누른 것으로 쳐 지워지지 않았음
        viewModel.selectWeather(null)
        assertNull(viewModel.state.value.weather)
        assertFalse(viewModel.state.value.weatherAuto)
        advanceUntilIdle()
        assertNull(viewModel.state.value.weather)
    }

    @Test
    fun turningPermissionOnInSettingsFillsOnReturn() = runTest(dispatcher) {
        granted = false
        val viewModel = vm()
        advanceUntilIdle()
        assertEquals(0, located)
        // [설정 열기]로 허용하고 돌아옴
        granted = true
        viewModel.onShown()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
        assertEquals("마포구 망원동", viewModel.state.value.placeName)
        assertNull(viewModel.state.value.autoTip)
    }

    @Test
    fun rotationOrAppSwitchRetriesUnansweredFields() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        // 받는 중에 화면이 멈춤(회전·앱 전환). 늦게 온 첫 결과는 넣지 않음
        viewModel.onHidden()
        val late = place
        place = CompletableDeferred()
        late.complete(found("늦은 동네"))
        runCurrent()
        assertEquals("", viewModel.state.value.placeName)
        // 돌아오면 다시 받음
        viewModel.onShown()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.RAIN))
        advanceUntilIdle()
        assertEquals("마포구 망원동", viewModel.state.value.placeName)
        assertEquals(Weather.RAIN, viewModel.state.value.weather)
    }

    @Test
    fun unexpectedFailureDoesNotLeaveFindingChip() = runTest(dispatcher) {
        val viewModel = vm()
        advanceTimeBy(301)
        assertEquals(AutoSlot.Finding, viewModel.state.value.autoPlace)
        place.completeExceptionally(IllegalStateException("boom"))
        advanceUntilIdle()
        assertEquals(AutoSlot.Idle, viewModel.state.value.autoPlace)
        assertEquals(AutoSlot.Idle, viewModel.state.value.autoWeather)
    }

    @Test
    fun noReadForPastDateEditOrResume() = runTest(dispatcher) {
        vm(WriteTarget.New(LocalDate(2026, 11, 20)))
        advanceUntilIdle()
        val repository = FakeDraftRepository()
        repository.save(Draft(DraftKey.New(), today, LocalTime(9, 0), "<p>쓰던 글</p>", Mood.GOOD, null, null, false, false, clock.now()))
        val resumed = vm(repository = repository)
        advanceUntilIdle()
        resumed.continueDraft()
        advanceUntilIdle()
        assertEquals(0, located)
    }

    @Test
    fun changingDateToPastStopsAndDropsLateResult() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        viewModel.setDate(LocalDate(2026, 11, 28))
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertNull(viewModel.state.value.weather)
        assertEquals("", viewModel.state.value.placeName)
    }

    @Test
    fun goingToBackgroundStops() = runTest(dispatcher) {
        val viewModel = vm()
        runCurrent()
        viewModel.onHidden()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertNull(viewModel.state.value.weather)
    }

    @Test
    fun failuresStayQuietOnChipAndRetryWorks() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Offline)
        advanceUntilIdle()
        assertEquals(AutoSlot.Failed(AutoFillFailure.OFFLINE), viewModel.state.value.autoWeather)
        assertNull(viewModel.state.value.weather)
        weather = CompletableDeferred(WeatherResult.Found(Weather.PARTLY_CLOUDY))
        viewModel.retryWeather()
        advanceUntilIdle()
        assertEquals(Weather.PARTLY_CLOUDY, viewModel.state.value.weather)
    }

    @Test
    fun retryingWeatherLeavesTheFailedPlaceAlone() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found(name = null))
        weather.complete(WeatherResult.Offline)
        advanceUntilIdle()
        val placeSlot = viewModel.state.value.autoPlace
        place = CompletableDeferred(found())
        weather = CompletableDeferred(WeatherResult.Found(Weather.SUNNY))
        viewModel.retryWeather()
        advanceUntilIdle()
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
        // 장소는 그대로 비어 있고 칸 상태도 바뀌지 않음
        assertEquals("", viewModel.state.value.placeName)
        assertEquals(placeSlot, viewModel.state.value.autoPlace)
    }

    @Test
    fun returningRetriesOnlyFailuresFixedInSettings() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Offline)
        advanceUntilIdle()
        val reads = located
        viewModel.onHidden()
        viewModel.onShown()
        advanceUntilIdle()
        assertEquals(reads, located)
        assertEquals(AutoSlot.Failed(AutoFillFailure.OFFLINE), viewModel.state.value.autoWeather)
    }

    @Test
    fun sidePanelTapOnAutoWeatherClearsIt() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        viewModel.selectWeather(Weather.SUNNY)
        assertNull(viewModel.state.value.weather)
        assertFalse(viewModel.state.value.weatherAuto)
    }

    @Test
    fun pastDateClearsFailureAndRetryDoesNotFill() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Offline)
        advanceUntilIdle()
        viewModel.setDate(LocalDate(2026, 11, 28))
        assertEquals(AutoSlot.Idle, viewModel.state.value.autoWeather)
        weather = CompletableDeferred(WeatherResult.Found(Weather.SUNNY))
        viewModel.retryWeather()
        advanceUntilIdle()
        assertNull(viewModel.state.value.weather)
    }

    @Test
    fun turningOffSettingClearsFailure() = runTest(dispatcher) {
        val viewModel = vm()
        place.complete(found())
        weather.complete(WeatherResult.Offline)
        advanceUntilIdle()
        settings.update { it.copy(weather = false) }
        advanceUntilIdle()
        assertEquals(AutoSlot.Idle, viewModel.state.value.autoWeather)
    }

    @Test
    fun turningLocationOnInSettingsFillsOnReturn() = runTest(dispatcher) {
        place.complete(PlaceLookup.LocationOff)
        val viewModel = vm()
        advanceUntilIdle()
        assertEquals(AutoSlot.Failed(AutoFillFailure.LOCATION_OFF), viewModel.state.value.autoWeather)
        viewModel.onHidden()
        place = CompletableDeferred(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        viewModel.onShown()
        advanceUntilIdle()
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
        assertEquals("마포구 망원동", viewModel.state.value.placeName)
    }

    @Test
    fun allowingFromThePlaceSheetClearsTheTipAndFillsWeather() = runTest(dispatcher) {
        granted = false
        val viewModel = vm()
        advanceUntilIdle()
        assertEquals(AutoTip.PERMISSION_OFF, viewModel.state.value.autoTip)
        // 장소 시트 [내 위치 가져오기]에서 권한 창이 떠 허용함. 화면 복귀 신호는 오지 않음
        granted = true
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        viewModel.findPlace()
        advanceUntilIdle()
        assertNull(viewModel.state.value.autoTip)
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
    }

    @Test
    fun offOrNoPermissionDoesNotRead() = runTest(dispatcher) {
        granted = false
        val viewModel = vm()
        advanceUntilIdle()
        assertEquals(0, located)
        assertEquals(AutoTip.PERMISSION_OFF, viewModel.state.value.autoTip)
        assertEquals(AutoSlot.Failed(AutoFillFailure.PERMISSION), viewModel.state.value.autoWeather)
        // 하루 한 번: 오늘 띄운 날을 남김
        assertEquals(today.toString(), settings.autoFill.value.permissionTipDay)
        viewModel.closeAutoTip()
        assertNull(viewModel.state.value.autoTip)
        // 같은 날 새로 열면 띄우지 않음
        val again = vm()
        advanceUntilIdle()
        assertNull(again.state.value.autoTip)
    }

    @Test
    fun introTipOnlyForPeopleWhoNeverTurnedItOn() = runTest(dispatcher) {
        settings.update { AutoFillSettings() }
        val viewModel = vm()
        advanceUntilIdle()
        assertEquals(AutoTip.INTRO, viewModel.state.value.autoTip)
        assertEquals(0, located)
        // 편의 기능에서 날씨만 켜고 돌아오면 그 칸부터 받음
        settings.update { it.copy(weather = true, everOn = true) }
        runCurrent()
        assertNull(viewModel.state.value.autoTip)
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
        assertEquals("", viewModel.state.value.placeName)
    }

    // 임시 저장에 실패해 화면에 남으면 멈췄던 칸을 다시 받음
    @Test
    fun aFailedCloseKeepsFilling() = runTest(dispatcher) {
        val repository = FakeDraftRepository()
        val viewModel = vm(repository = repository)
        runCurrent()
        viewModel.selectMood(Mood.entries.first())
        repository.failWrites = true

        viewModel.close()
        advanceUntilIdle()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()

        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
        assertEquals("마포구 망원동", viewModel.state.value.placeName)
    }

    @Test
    fun autoValuesAloneDoNotKeepADraft() = runTest(dispatcher) {
        val repository = FakeDraftRepository()
        val viewModel = vm(repository = repository)
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        viewModel.close()
        advanceUntilIdle()
        // 날씨·장소만 있는 빈 글은 "쓰던 일기가 있어요"로 남지 않음
        assertNull(repository.latestNew())
    }

    @Test
    fun lateCancelOfOldWorkDoesNotDropNewWork() = runTest(dispatcher) {
        // 옛 일은 취소를 늦게 받음(Android 12 이하 주소 변환처럼 블로킹)
        val slowFinder = CompletableDeferred<PlaceLookup>()
        var calls = 0
        val fill =
            AutoFill(
                object : PlaceFinder {
                    override suspend fun find(withName: Boolean): PlaceLookup {
                        calls++
                        return if (calls == 1) {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) { slowFinder.await() }
                        } else {
                            found()
                        }
                    }
                },
                object : WeatherSource {
                    override suspend fun current(point: GeoPoint): WeatherResult = WeatherResult.Found(Weather.SNOW)
                }
            )
        val viewModel =
            testWriteViewModel(
                WriteTarget.New(),
                FakeDraftRepository(),
                clock,
                TimeZone.UTC,
                autoFill = fill,
                autoFillPreferences = settings,
                location = location
            )
        runCurrent()
        viewModel.onHidden()
        viewModel.onShown()
        advanceUntilIdle()
        // 옛 일이 이제야 깨어나 정리해도 새 일이 넣은 값은 남음
        slowFinder.complete(found("늦은 동네"))
        advanceUntilIdle()
        assertEquals("마포구 망원동", viewModel.state.value.placeName)
        assertEquals(Weather.SNOW, viewModel.state.value.weather)
    }

    @Test
    fun turningOnWhileWriteScreenIsCoveredWaitsUntilShown() = runTest(dispatcher) {
        settings.update { AutoFillSettings() }
        val viewModel = vm()
        advanceUntilIdle()
        // 쓰기 위에 편의 기능을 열고 켬. 쓰기 화면은 가려져 있어 아직 받지 않음
        viewModel.onHidden()
        settings.update { it.copy(weather = true, everOn = true) }
        advanceUntilIdle()
        assertEquals(0, located)
        // 돌아와 보이면 받음
        viewModel.onShown()
        place.complete(found())
        weather.complete(WeatherResult.Found(Weather.SUNNY))
        advanceUntilIdle()
        assertEquals(Weather.SUNNY, viewModel.state.value.weather)
    }
}
