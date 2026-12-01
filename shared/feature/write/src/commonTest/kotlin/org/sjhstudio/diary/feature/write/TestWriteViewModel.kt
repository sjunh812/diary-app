package org.sjhstudio.diary.feature.write

import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.data.ContextTips
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.data.autofill.AutoFill
import org.sjhstudio.diary.core.data.autofill.AutoFillPreferences
import org.sjhstudio.diary.core.data.diary.DraftRepository
import org.sjhstudio.diary.core.platform.FontInstaller
import org.sjhstudio.diary.core.platform.LocationState
import org.sjhstudio.diary.core.platform.NoLocationState
import org.sjhstudio.diary.core.platform.NoPlaceFinder
import org.sjhstudio.diary.core.platform.PlaceFinder
import org.sjhstudio.diary.core.testing.FakeFontInstaller
import org.sjhstudio.diary.core.testing.FakePlanRepository
import org.sjhstudio.diary.core.testing.FakeSettingsRepository

/** 시험용. 설정과 요금제는 가짜(무료)로 채움 */
internal fun testWriteViewModel(
    target: WriteTarget,
    drafts: DraftRepository,
    clock: Clock = Clock.System,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
    mediaPath: (String) -> String = { it },
    settings: SettingsRepository = FakeSettingsRepository(),
    fonts: FontInstaller = FakeFontInstaller(),
    plans: PlanRepository = FakePlanRepository(),
    places: PlaceFinder = NoPlaceFinder,
    autoFill: AutoFill? = null,
    autoFillPreferences: AutoFillPreferences? = null,
    location: LocationState = NoLocationState,
    restoredKey: String? = null,
    tips: ContextTips? = null
) = WriteViewModel(
    target,
    drafts,
    clock,
    timeZone,
    mediaPath,
    settings,
    fonts,
    plans,
    places,
    autoFill = autoFill,
    autoFillPreferences = autoFillPreferences,
    location = location,
    restoredKey = restoredKey,
    tips = tips
)
