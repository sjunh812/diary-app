package org.sjhstudio.diary.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.AutoFillSettings
import org.sjhstudio.diary.core.model.BodyTextSize
import org.sjhstudio.diary.core.model.DiaryFont
import org.sjhstudio.diary.core.model.LegacyBackupLink
import org.sjhstudio.diary.core.model.ListPreferences
import org.sjhstudio.diary.core.model.ListStyle
import org.sjhstudio.diary.core.model.MoodLook
import org.sjhstudio.diary.core.model.PreviewLength
import org.sjhstudio.diary.core.model.ThemeChoice
import org.sjhstudio.diary.core.model.ThemeMode

/**
 * 앱 설정 `settings.preferences_pb`
 * 키 이름, 타입, 기본값은 data-model.md 설정 표 그대로
 * 모르는 값은 기본값으로 읽되 그 설정을 바꾸기 전까지 원문을 지우지 않음
 * 이 저장소가 모르는 키는 건드리지 않음
 */
class SettingsStore(private val dataStore: DataStore<Preferences>) {
    val settings: Flow<AppSettings> =
        dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
            .map { it.toAppSettings() }

    suspend fun update(transform: (AppSettings) -> AppSettings) {
        dataStore.edit { preferences ->
            val before = preferences.toAppSettings()
            val old = before.toPreferences()
            val new = transform(before).toPreferences()
            // 바뀐 값과 아직 없는 키만 씀. 모르는 값을 기본값으로 읽은 키는 원문 그대로 둠
            (old.keys + new.keys).forEach { key ->
                val value = new[key]
                if (value != old[key] || (value != null && key !in preferences)) preferences.setRaw(key, value)
            }
        }
    }

    private fun AppSettings.toPreferences(): Map<Preferences.Key<*>, Any> = mutablePreferencesOf().apply {
        write(this@toPreferences)
    }.asMap()

    private fun Preferences.toAppSettings(): AppSettings {
        val account = this[Keys.LEGACY_BACKUP_ACCOUNT]
        return AppSettings(
            font = DiaryFont.fromId(this[Keys.FONT]) ?: DiaryFont.DEFAULT,
            bodyTextSize = BodyTextSize.fromId(this[Keys.BODY_TEXT_SIZE]) ?: BodyTextSize.DEFAULT,
            themeMode = ThemeMode.fromId(this[Keys.THEME_MODE]) ?: ThemeMode.DEFAULT,
            theme = ThemeChoice(colorId = this[Keys.THEME_COLOR], customHex = this[Keys.CUSTOM_THEME_COLOR]),
            moodLook =
                MoodLook(
                    themeId = this[Keys.MOOD_THEME],
                    clayHair = this[Keys.CLAY_HAIR],
                    claySkin = this[Keys.CLAY_SKIN],
                    clayGlasses = this[Keys.CLAY_GLASSES],
                    shapeSticker = this[Keys.SHAPE_STICKER]
                ),
            askLocationAgain = this[Keys.ASK_LOCATION_AGAIN] ?: true,
            reminderEnabled = this[Keys.REMINDER_ENABLED] ?: false,
            streakReminderEnabled = this[Keys.STREAK_REMINDER] ?: true,
            autoFill = toAutoFill(),
            reminderMinuteOfDay =
                this[Keys.REMINDER_MINUTE_OF_DAY]?.takeIf { it in MINUTES_OF_DAY }
                    ?: AppSettings.DEFAULT_REMINDER_MINUTE_OF_DAY,
            fontReplacedFrom = this[Keys.FONT_REPLACED_FROM],
            legacyBackup = account?.let { LegacyBackupLink(account = it, fileId = this[Keys.LEGACY_BACKUP_FILE_ID]) },
            list =
                ListPreferences(
                    listStyle = ListStyle.fromId(this[Keys.LIST_STYLE]),
                    favoritesOnly = this[Keys.FAVORITES_ONLY] ?: false,
                    previewLength = PreviewLength.fromId(this[Keys.PREVIEW_LENGTH]),
                    showFormatting = this[Keys.SHOW_LIST_FORMATTING] ?: false,
                    previewChosen = this[Keys.PREVIEW_CHOSEN] ?: false,
                    legacyChecked = this[Keys.LEGACY_PREVIEW_CHECKED] ?: false
                )
        )
    }

    private fun Preferences.toAutoFill() = AutoFillSettings(
        weather = this[Keys.AUTO_WEATHER] ?: false,
        place = this[Keys.AUTO_PLACE] ?: false,
        everOn = this[Keys.AUTO_FILL_EVER_ON] ?: false,
        locationAsked = this[Keys.LOCATION_ASKED] ?: false,
        permissionTipDay = this[Keys.LOCATION_TIP_DAY]
    )

    private fun MutablePreferences.write(settings: AppSettings) {
        this[Keys.FONT] = settings.font.id
        this[Keys.LIST_STYLE] = settings.list.listStyle.id
        this[Keys.FAVORITES_ONLY] = settings.list.favoritesOnly
        this[Keys.PREVIEW_LENGTH] = settings.list.previewLength.id
        this[Keys.SHOW_LIST_FORMATTING] = settings.list.showFormatting
        this[Keys.PREVIEW_CHOSEN] = settings.list.previewChosen
        this[Keys.LEGACY_PREVIEW_CHECKED] = settings.list.legacyChecked
        this[Keys.BODY_TEXT_SIZE] = settings.bodyTextSize.id
        this[Keys.THEME_MODE] = settings.themeMode.id
        // 원문 그대로 읽고 써 모르는 색 이름이나 깨진 값을 지우지 않음
        setOrRemove(Keys.THEME_COLOR, settings.theme.colorId)
        setOrRemove(Keys.CUSTOM_THEME_COLOR, settings.theme.customHex)
        setOrRemove(Keys.MOOD_THEME, settings.moodLook.themeId)
        setOrRemove(Keys.CLAY_HAIR, settings.moodLook.clayHair)
        setOrRemove(Keys.CLAY_SKIN, settings.moodLook.claySkin)
        setOrRemove(Keys.CLAY_GLASSES, settings.moodLook.clayGlasses)
        setOrRemove(Keys.SHAPE_STICKER, settings.moodLook.shapeSticker)
        this[Keys.ASK_LOCATION_AGAIN] = settings.askLocationAgain
        this[Keys.REMINDER_ENABLED] = settings.reminderEnabled
        // 연속 알림은 기본값(켬)이면 키를 두지 않음
        setOrRemove(Keys.STREAK_REMINDER, settings.streakReminderEnabled.takeUnless { it })
        // 자동 입력은 기본값(꺼짐)이면 키를 두지 않음. 기분 테마 키와 같음
        setOrRemove(Keys.AUTO_WEATHER, settings.autoFill.weather.takeIf { it })
        setOrRemove(Keys.AUTO_PLACE, settings.autoFill.place.takeIf { it })
        setOrRemove(Keys.AUTO_FILL_EVER_ON, settings.autoFill.everOn.takeIf { it })
        setOrRemove(Keys.LOCATION_ASKED, settings.autoFill.locationAsked.takeIf { it })
        setOrRemove(Keys.LOCATION_TIP_DAY, settings.autoFill.permissionTipDay)
        this[Keys.REMINDER_MINUTE_OF_DAY] = settings.reminderMinuteOfDay
        setOrRemove(Keys.FONT_REPLACED_FROM, settings.fontReplacedFrom)
        setOrRemove(Keys.LEGACY_BACKUP_ACCOUNT, settings.legacyBackup?.account)
        setOrRemove(Keys.LEGACY_BACKUP_FILE_ID, settings.legacyBackup?.fileId)
    }

    private object Keys {
        val FONT = stringPreferencesKey("font")
        val THEME_COLOR = stringPreferencesKey("theme_color")
        val CUSTOM_THEME_COLOR = stringPreferencesKey("custom_theme_color")
        val MOOD_THEME = stringPreferencesKey("mood_theme")
        val CLAY_HAIR = stringPreferencesKey("clay_hair")
        val CLAY_SKIN = stringPreferencesKey("clay_skin")
        val CLAY_GLASSES = booleanPreferencesKey("clay_glasses")
        val SHAPE_STICKER = booleanPreferencesKey("mood_theme_shape_sticker")
        val LIST_STYLE = stringPreferencesKey("list_style")
        val FAVORITES_ONLY = booleanPreferencesKey("favorites_only")
        val PREVIEW_LENGTH = stringPreferencesKey("preview_length")
        val SHOW_LIST_FORMATTING = booleanPreferencesKey("show_list_formatting")
        val PREVIEW_CHOSEN = booleanPreferencesKey("preview_chosen")
        val LEGACY_PREVIEW_CHECKED = booleanPreferencesKey("legacy_preview_checked")
        val BODY_TEXT_SIZE = stringPreferencesKey("body_text_size")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ASK_LOCATION_AGAIN = booleanPreferencesKey("ask_location_again")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val STREAK_REMINDER = booleanPreferencesKey("streak_reminder")
        val AUTO_WEATHER = booleanPreferencesKey("auto_weather")
        val AUTO_PLACE = booleanPreferencesKey("auto_place")
        val AUTO_FILL_EVER_ON = booleanPreferencesKey("auto_fill_ever_on")
        val LOCATION_ASKED = booleanPreferencesKey("location_asked")
        val LOCATION_TIP_DAY = stringPreferencesKey("location_tip_day")
        val REMINDER_MINUTE_OF_DAY = intPreferencesKey("reminder_minute_of_day")
        val FONT_REPLACED_FROM = stringPreferencesKey("font_replaced_from")
        val LEGACY_BACKUP_ACCOUNT = stringPreferencesKey("legacy_backup_account")
        val LEGACY_BACKUP_FILE_ID = stringPreferencesKey("legacy_backup_file_id")
    }

    private companion object {
        val MINUTES_OF_DAY = 0 until 24 * 60
    }
}

internal fun <T> MutablePreferences.setOrRemove(key: Preferences.Key<T>, value: T?) {
    if (value == null) remove(key) else this[key] = value
}

// 같은 키를 쓴 값이라 타입이 맞음
@Suppress("UNCHECKED_CAST")
private fun MutablePreferences.setRaw(key: Preferences.Key<*>, value: Any?) {
    if (value == null) remove(key) else this[key as Preferences.Key<Any>] = value
}
