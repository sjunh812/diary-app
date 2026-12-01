package org.sjhstudio.diary.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * `welcome.preferences_pb`
 * 기기 것이라 백업에 넣지 않음
 */
data class WelcomePrefs(
    val letterSeen: Boolean = false,
    val onboardingDone: Boolean = false,
    val tipsSeen: Set<String> = emptySet(),
    /** 일이 생겨 열린 팁 */
    val tipsOpened: Set<String> = emptySet(),
    /** 팁이 마지막으로 보이기 시작한 날(`yyyy-MM-dd`)과 그 팁. 하루에 팁 하나 */
    val lastTipDay: String? = null,
    val lastTip: String? = null,
    /** 3줄에서 잘린 일기를 상세로 연 횟수 */
    val clippedOpens: Int = 0,
    /** 본 새 기능 안내 */
    val introsSeen: Set<String> = emptySet()
)

/**
 * 본 기록은 기기 기록보다 먼저 이 프로세스에 반영함
 * 공간이 차 못 적어도 이번 실행에서는 새 기능 안내·팁이 다시 뜨지 않음
 */
class WelcomeStore(dataStore: DataStore<Preferences>) {
    private val store = OverlaidPreferences(dataStore)

    val prefs: Flow<WelcomePrefs> =
        store.data.map {
            WelcomePrefs(
                letterSeen = it[LETTER_SEEN] ?: false,
                onboardingDone = it[ONBOARDING_DONE] ?: false,
                tipsSeen = it[TIPS_SEEN].orEmpty(),
                tipsOpened = it[TIPS_OPENED].orEmpty(),
                lastTipDay = it[LAST_TIP_DAY],
                lastTip = it[LAST_TIP],
                clippedOpens = it[CLIPPED_OPENS] ?: 0,
                introsSeen = it[INTROS_SEEN].orEmpty()
            )
        }

    suspend fun current(): WelcomePrefs = prefs.first()

    suspend fun letterSeen() = store.edit { it[LETTER_SEEN] = true }

    suspend fun onboardingDone() = store.edit { it[ONBOARDING_DONE] = true }

    suspend fun tipSeen(id: String) = store.edit { it[TIPS_SEEN] = it[TIPS_SEEN].orEmpty() + id }

    suspend fun tipOpened(id: String) = store.edit { it[TIPS_OPENED] = it[TIPS_OPENED].orEmpty() + id }

    suspend fun tipShown(day: String, id: String) = store.edit {
        it[LAST_TIP_DAY] = day
        it[LAST_TIP] = id
    }

    suspend fun clippedOpens(count: Int) = store.edit { it[CLIPPED_OPENS] = count }

    suspend fun introsSeen(ids: Set<String>) = store.edit { it[INTROS_SEEN] = it[INTROS_SEEN].orEmpty() + ids }

    /** 본 안내를 모두 지움. 개발자 모드에서 업데이트 뒤 흐름을 다시 볼 때 씀 */
    suspend fun clearIntrosSeen() = store.edit { it.remove(INTROS_SEEN) }

    private companion object {
        val LETTER_SEEN = booleanPreferencesKey("letter_seen")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val TIPS_SEEN = stringSetPreferencesKey("tips_seen")
        val TIPS_OPENED = stringSetPreferencesKey("tips_opened")
        val LAST_TIP_DAY = stringPreferencesKey("last_tip_day")
        val LAST_TIP = stringPreferencesKey("last_tip")
        val CLIPPED_OPENS = intPreferencesKey("clipped_opens")
        val INTROS_SEEN = stringSetPreferencesKey("intros_seen")
    }
}
