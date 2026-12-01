package org.sjhstudio.diary.app

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import org.sjhstudio.diary.core.datastore.LockStore
import org.sjhstudio.diary.core.datastore.SettingsStore
import org.sjhstudio.diary.core.model.DiaryFont
import org.sjhstudio.diary.core.model.ThemeMode
import org.sjhstudio.diary.core.testing.InMemoryDataStore

class StartupTest {
    @Test
    fun reads_settings_and_lock_then_becomes_ready() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        settings.update { it.copy(themeMode = ThemeMode.DARK) }
        lock.update { it.copy(enabled = true) }
        var prepared = false
        val startup = Startup({ prepared = true }, settings, lock, this)

        assertFalse(startup.ready)
        startup.open()
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
        assertTrue(prepared)
        // 준비가 끝나도 첫 화면이 그려지기 전까지 시작 화면을 둠
        assertFalse(startup.screenShown)
        startup.screenShown()
        assertTrue(startup.screenShown)
        // 뒤로 가기로 나갔다 다시 켜면 새 화면도 첫 화면을 기다림
        startup.screenGone()
        assertFalse(startup.screenShown)
        val ready = startup.state.value as StartupState.Ready
        assertEquals(ThemeMode.DARK, ready.settings.themeMode)
        assertTrue(ready.lock.enabled)
    }

    /** 알림이나 업데이트로 앱이 깨면 앱과 수신기가 거의 함께 시작을 부름. 옛 설정 잇기와 뒤 일은 한 번만 */
    @Test
    fun starting_twice_runs_each_step_once() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        var prepared = 0
        var after = 0
        val startup = Startup({ prepared++ }, settings, lock, this, afterReady = listOf({ after++ }))

        startup.start()
        startup.start()
        testScheduler.advanceUntilIdle()

        assertEquals(1, prepared)
        assertEquals(1, after)
    }

    /** 옛 잠금을 이은 뒤에 잠금을 읽어야 첫 화면이 잠금 화면 */
    @Test
    fun legacy_lock_is_bootstrapped_before_reading_lock() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val startup =
            Startup({
            }, settings, lock, this, bootstrapLegacyLock = {
                lock.update { it.copy(enabled = true, pinMac = "bWFj", pinSalt = "c2FsdA==") }
            })

        startup.start()
        testScheduler.advanceUntilIdle()

        assertTrue((startup.state.value as StartupState.Ready).lock.hasPin)
    }

    /** 잇기가 실패하면 잠근 채 새 비밀번호를 정하게 함. 앱이 열린 채로 시작하지 않음 */
    @Test
    fun failed_bootstrap_starts_locked_without_pin() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val startup = Startup({}, settings, lock, this, bootstrapLegacyLock = { error("pref.xml을 읽지 못함") })

        startup.start()
        testScheduler.advanceUntilIdle()

        val ready = startup.state.value as StartupState.Ready
        assertTrue(ready.lock.enabled)
        assertFalse(ready.lock.hasPin)
    }

    /** 설정 잇기가 실패해도 잠금을 건드리지 않고 기본 설정으로 열기 */
    @Test
    fun a_failed_storage_step_still_opens_the_app() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val startup = Startup({ error("폴더를 만들지 못함") }, settings, lock, this)

        startup.open()
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
    }

    @Test
    fun failed_settings_bootstrap_keeps_lock_off() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val startup = Startup({}, settings, lock, this, bootstrapLegacySettings = { error("pref2.xml을 읽지 못함") })

        startup.start()
        testScheduler.advanceUntilIdle()

        assertFalse((startup.state.value as StartupState.Ready).lock.enabled)
    }

    /** 고른 글꼴을 미리 읽는 동안에도 시작 화면은 기다리지 않음 */
    @Test
    fun font_warmup_runs_alongside_and_does_not_hold_the_splash() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        settings.update { it.copy(font = DiaryFont.NANUM_CHEER) }
        val warming = CompletableDeferred<Unit>()
        var warmed: DiaryFont? = null
        val startup =
            Startup({}, settings, lock, this, warmFont = {
                warmed = it.font
                warming.await()
            })

        startup.open()
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
        assertEquals(DiaryFont.NANUM_CHEER, warmed)
        warming.complete(Unit)
    }

    /** 미리 읽기가 실패해도 앱은 열림 */
    @Test
    fun a_failed_font_warmup_still_opens_the_app() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val startup = Startup({}, settings, lock, this, warmFont = { error("글꼴을 읽지 못함") })

        startup.open()
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
    }

    /** 화면이 먼저 열리면 결제 준비와 글꼴 확인을 준비 전에 뒤에서 끝냄. 화면 스레드가 디스크를 읽지 않게 */
    @Test
    fun platform_work_and_font_check_finish_before_ready() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val done = mutableListOf<String>()
        val startup =
            Startup({}, settings, lock, this, platformWork = { done += "billing" }, knowFont = { done += "font" })

        startup.open()
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
        assertEquals(listOf("font", "billing"), done)
    }

    @Test
    fun failed_platform_work_still_opens_the_app() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val startup = Startup({}, settings, lock, this, platformWork = { error("결제를 준비하지 못함") })

        startup.open()
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
    }

    /** 알림·부팅으로 화면 없이 깨면 알림 다시 예약만. 결제, 글꼴, 광고 준비 같은 화면 일은 하지 않음 */
    @Test
    fun start_without_screen_skips_screen_work() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val done = mutableListOf<String>()
        val startup =
            Startup(
                {},
                settings,
                lock,
                this,
                afterReady = listOf({ done += "reminder" }),
                platformWork = { done += "billing" },
                knowFont = { done += "font" },
                warmFont = { done += "warm" },
                afterOpen = listOf({ done += "ads" })
            )

        startup.start()
        testScheduler.advanceUntilIdle()

        assertEquals(StartupState.Ready::class, startup.state.value::class)
        assertEquals(listOf("reminder"), done)
    }

    /** 뒤 작업으로 먼저 깬 프로세스에서 화면을 열면 그때 화면 일을 한 번만 함. 시작 화면은 그 준비까지 기다림 */
    @Test
    fun opening_after_background_start_runs_screen_work_once() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val done = mutableListOf<String>()
        val billing = CompletableDeferred<Unit>()
        val startup =
            Startup(
                {},
                settings,
                lock,
                this,
                afterReady = listOf({ done += "reminder" }),
                platformWork = {
                    done += "billing"
                    billing.await()
                },
                afterOpen = listOf({ done += "ads" })
            )
        startup.start()
        testScheduler.advanceUntilIdle()

        startup.open()
        startup.open()
        testScheduler.advanceUntilIdle()
        assertFalse(startup.ready)
        billing.complete(Unit)
        testScheduler.advanceUntilIdle()

        assertTrue(startup.ready)
        assertEquals(listOf("reminder", "billing", "ads"), done)
    }

    /** 뒤 일 하나가 실패해도 나머지(알림 다시 예약 등)는 함 */
    @Test
    fun a_failed_step_does_not_skip_the_rest() = runTest {
        val settings = SettingsStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val lock = LockStore(InMemoryDataStore<Preferences>(emptyPreferences()))
        val done = mutableListOf<String>()
        val startup =
            Startup(
                {},
                settings,
                lock,
                this,
                afterReady = listOf({ error("앞 일이 실패함") }, { done += "reminder" }),
                afterOpen = listOf({ error("광고를 준비하지 못함") }, { done += "prompt" })
            )

        startup.open()
        testScheduler.advanceUntilIdle()

        assertEquals(listOf("reminder", "prompt"), done)
    }
}
