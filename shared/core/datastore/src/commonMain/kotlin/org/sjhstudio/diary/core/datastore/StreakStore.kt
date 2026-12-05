package org.sjhstudio.diary.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.ShownMilestones

/**
 * `streak.preferences_pb`. 띄운 기념일과 알림 권한을 물었는지
 * 기기 것이라 백업에 넣지 않음. 연속 숫자는 두지 않고 늘 일기 DB에서 셈
 */
data class StreakPrefs(
    val shown: ShownMilestones = ShownMilestones(),
    val notificationAsked: Boolean = false,
    /** 처음 셀 때 이미 지난 기념일을 본 것으로 적었는지 */
    val baselined: Boolean = false
)

/** 공간이 차 못 적어도 이번 실행에서는 띄운 기념일과 물은 권한을 다시 띄우지 않음 */
class StreakStore(dataStore: DataStore<Preferences>) {
    private val store = OverlaidPreferences(dataStore)

    val prefs: Flow<StreakPrefs> =
        store.data.map {
            StreakPrefs(
                shown =
                    ShownMilestones(
                        streak = it[STREAK_MILESTONE] ?: 0,
                        // 읽지 못하는 날짜는 다른 연속으로 봄
                        streakStart = it[STREAK_START]?.let(LocalDate.Formats.ISO::parseOrNull),
                        daysWritten = it[DAYS_MILESTONE] ?: 0
                    ),
                notificationAsked = it[NOTIFICATION_ASKED] == true,
                baselined = it[BASELINED] == true
            )
        }

    suspend fun current(): StreakPrefs = prefs.first()

    /** 띄운 기념일을 적음. 연속 카드와 함께 넘은 쓴 날 기념일도 본 것으로 */
    suspend fun shown(anniversary: Anniversary) = store.edit { prefs ->
        when (anniversary) {
            is Anniversary.StreakDays -> {
                prefs[STREAK_MILESTONE] = anniversary.days
                prefs[STREAK_START] = anniversary.start.toString()
                anniversary.daysWritten?.let { prefs[DAYS_MILESTONE] = it }
            }

            is Anniversary.WrittenDays -> prefs[DAYS_MILESTONE] = anniversary.days
        }
    }

    /**
     * 업데이트·복원 뒤 처음 셀 때 [before]까지 이미 지난 기념일을 본 것으로 적음
     * 40일째인 사람이 지난 30일 카드를 보지 않음
     */
    suspend fun baseline(before: ShownMilestones) = store.edit { prefs ->
        if (prefs[BASELINED] == true) return@edit
        prefs[BASELINED] = true
        if (before.streak > 0 && before.streakStart != null) {
            prefs[STREAK_MILESTONE] = before.streak
            prefs[STREAK_START] = before.streakStart.toString()
        }
        if (before.daysWritten > 0) prefs[DAYS_MILESTONE] = before.daysWritten
    }

    /** 복원 뒤 다시 센 띄운 기념일. 기준선을 이미 적었어도 덮어씀 */
    suspend fun rebaseline(shown: ShownMilestones) = store.edit { prefs ->
        prefs[BASELINED] = true
        prefs[STREAK_MILESTONE] = shown.streak
        shown.streakStart?.let { prefs[STREAK_START] = it.toString() }
        prefs[DAYS_MILESTONE] = shown.daysWritten
    }

    suspend fun notificationAsked() = store.edit { it[NOTIFICATION_ASKED] = true }

    private companion object {
        val STREAK_MILESTONE = intPreferencesKey("streak_milestone")
        val STREAK_START = stringPreferencesKey("streak_milestone_start")
        val DAYS_MILESTONE = intPreferencesKey("days_written_milestone")
        val NOTIFICATION_ASKED = booleanPreferencesKey("notification_asked")
        val BASELINED = booleanPreferencesKey("milestones_baselined")
    }
}
