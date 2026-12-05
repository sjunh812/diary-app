package org.sjhstudio.diary.core.data.streak

import kotlin.time.Clock
import kotlin.time.Instant
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.data.Today
import org.sjhstudio.diary.core.data.diary.toDayMoods
import org.sjhstudio.diary.core.database.DiaryDatabase
import org.sjhstudio.diary.core.datastore.StreakStore
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.RecentDay
import org.sjhstudio.diary.core.model.Streak
import org.sjhstudio.diary.core.model.StreakArt
import org.sjhstudio.diary.core.model.USUAL_HOUR_ENTRIES
import org.sjhstudio.diary.core.model.WrittenAt
import org.sjhstudio.diary.core.model.anniversaryToShow
import org.sjhstudio.diary.core.model.orElseOnFailure
import org.sjhstudio.diary.core.model.passedMilestones
import org.sjhstudio.diary.core.model.quietly
import org.sjhstudio.diary.core.model.recentDays
import org.sjhstudio.diary.core.model.recentDaysRange
import org.sjhstudio.diary.core.model.streakArt
import org.sjhstudio.diary.core.model.streakRange
import org.sjhstudio.diary.core.model.streakReminderHour
import org.sjhstudio.diary.core.model.usualHour
import org.sjhstudio.diary.core.model.withPassed
import org.sjhstudio.diary.core.model.writtenArt

/**
 * [StreakRepository] 구현. 숫자는 두지 않고 늘 일기 날짜에서 다시 셈(복원·지우기 뒤에도 맞음)
 * 오늘이 바뀌면([Today]) 새 날로 다시 셈
 * 일기 DB는 처음 셀 때 엶
 */
class DefaultStreakRepository(
    private val db: Lazy<DiaryDatabase>,
    private val store: StreakStore,
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = TimeZone::currentSystemDefault,
    /** 앱이 함께 쓰는 오늘. 자정과 앱이 돌아올 때 새 날 */
    private val today: Today = Today(clock, timeZone),
    private val compute: CoroutineDispatcher = Dispatchers.Default
) : StreakRepository {
    private val entries get() = db.value.entryDao()

    /** 홈 칩과 기록 시트. 읽지 못하면 연속 없음 */
    @OptIn(ExperimentalCoroutinesApi::class)
    override val streak: Flow<Streak> =
        today.date
            .flatMapLatest { day -> entries.writtenDates(day.toString()).map { Streak.of(it.toDates(), day) } }
            .flowOn(compute)
            .catch { if (it is Exception) emit(Streak.NONE) else throw it }
            .distinctUntilChanged()

    /** 기록 시트 최근 7일. 그날 기분은 달력과 같이 마지막으로 고른 기분 */
    @OptIn(ExperimentalCoroutinesApi::class)
    override val recentDays: Flow<List<RecentDay>> =
        today.date
            .flatMapLatest { day ->
                val range = recentDaysRange(day)
                entries.dayMoods(range.start.toString(), range.end.toString()).map { rows ->
                    recentDays(day, toDayMoods(rows).mapValues { it.value.mood })
                }
            }.flowOn(compute)
            .catch { if (it is Exception) emit(emptyList()) else throw it }
            .distinctUntilChanged()

    /**
     * 저장 뒤나 홈을 열 때 띄울 기념일 카드
     * 띄웠으면 [markShown]. 읽지 못하면 띄우지 않음
     */
    override suspend fun anniversary(): Anniversary? = orElseOnFailure(null) {
        withContext(compute) {
            val day = today.read()
            val days = entries.writtenDates(day.toString()).first().toDates()
            if (!store.current().baselined) quietly { store.baseline(passedMilestones(days, day)) }
            anniversaryToShow(Streak.of(days, day), store.current().shown)
        }
    }

    override suspend fun restored() = quietly {
        withContext(compute) {
            val day = today.read()
            val days = entries.writtenDates(day.toString()).first().toDates()
            store.rebaseline(store.current().shown.withPassed(passedMilestones(days, day)))
        }
    }

    /** 못 적어도 이번 실행에서는 다시 띄우지 않음 */
    override suspend fun markShown(anniversary: Anniversary) = quietly { store.shown(anniversary) }

    /**
     * 연속은 그 연속의 날마다 기분, 쓴 날은 오늘까지 해마다 날수
     * 그날 기분은 달력과 같이 마지막으로 고른 기분
     */
    override suspend fun art(anniversary: Anniversary): StreakArt? = orElseOnFailure(null) {
        withContext(compute) {
            when (anniversary) {
                is Anniversary.StreakDays -> {
                    val range = streakRange(anniversary.start, anniversary.days)
                    val rows = entries.dayMoods(range.start.toString(), range.end.toString()).first()
                    streakArt(anniversary.start, anniversary.days, toDayMoods(rows))
                }

                is Anniversary.WrittenDays -> {
                    val day = today.read()
                    writtenArt(toDayMoods(entries.dayMoods(FIRST_DAY, day.toString()).first()))
                }
            }
        }
    }

    /** 연속 알림 시(0~23). 평소 쓰는 시각에서 1시간 뒤, 늦어도 23시 */
    override suspend fun reminderHour(): Int {
        val latest =
            orElseOnFailure(emptyList()) {
                withContext(compute) {
                    entries.latestWrittenAt(USUAL_HOUR_ENTRIES).mapNotNull { row ->
                        row.date.toDate()?.let { WrittenAt(it, Instant.fromEpochMilliseconds(row.createdAt)) }
                    }
                }
            }
        return streakReminderHour(usualHour(latest, timeZone()))
    }

    /** 쓰기 알림을 줄일지 볼 마지막으로 쓴 날 */
    override suspend fun lastWritten(): LocalDate? = orElseOnFailure(null) {
        withContext(compute) {
            val day = today.read()
            entries.writtenDates(day.toString()).first().toDates().lastOrNull()
        }
    }

    /** 알림 권한을 이미 물었는지. 읽지 못하면 물은 것으로 봄 */
    override suspend fun wasNotificationAsked(): Boolean = orElseOnFailure(true) { store.current().notificationAsked }

    override suspend fun markNotificationAsked() = quietly { store.notificationAsked() }
}

// 읽지 못하는 날짜 한 줄 때문에 연속 전체가 사라지지 않게 그 줄만 뺌
private fun List<String>.toDates(): List<LocalDate> = mapNotNull { it.toDate() }

private fun String.toDate(): LocalDate? = LocalDate.Formats.ISO.parseOrNull(this)

// 일기 날짜 첫날. 그 앞은 없음
private const val FIRST_DAY = "0000-01-01"
