package org.sjhstudio.diary.core.database

import androidx.paging.PagingSource
import androidx.room3.ColumnInfo
import androidx.room3.Dao
import androidx.room3.Embedded
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * 달력과 기분 흐름이 읽는 한 줄
 * 시간순이라 그날 마지막 줄이 그날의 기분
 */
data class DayMoodRow(val date: String, val mood: String?)

/**
 * 목록 한 줄에 쓰는 값
 * 쪽마다 긴 본문을 메모리에 올리지 않게 `body_html`은 읽지 않음
 * [plainText]는 미리보기 재료
 * 찾기가 아니면 앞 [EntryDao.LIST_TEXT_CHARS]자까지만 들어 있음
 */
data class EntryListRow(
    val id: String,
    val date: String,
    val time: String,
    @ColumnInfo(name = "plain_text") val plainText: String,
    val mood: String?,
    val weather: String?,
    @ColumnInfo(name = "place_name") val placeName: String?,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean
)

/** 휴지통 줄. 목록 줄과 같은 값에 지운 시각만 더하고 본문 HTML은 읽지 않음 */
data class TrashedListRow(@Embedded val row: EntryListRow, @ColumnInfo(name = "deleted_at") val deletedAt: Long)

/**
 * 고급 통계에 쓰는 값
 * 본문은 읽지 않음
 */
data class StatsRow(
    val date: String,
    val time: String,
    val mood: String?,
    val weather: String?,
    @ColumnInfo(name = "place_name") val placeName: String?,
    /** 글자 수만 계산 */
    val length: Int,
    val photos: Int
)

/**
 * 기분별 개수
 * 기분 없는 일기는 [mood]가 null
 */
data class MoodCountRow(val mood: String?, val count: Int)

/** 달(`yyyy-MM`)별 일기 수 */
data class MonthCountRow(val month: String, val count: Int)

/** 일기 날짜와 저장 시각. 평소 쓰는 시각을 셀 때 씀 */
data class WrittenAtRow(val date: String, @ColumnInfo(name = "created_at") val createdAt: Long)

@Dao
interface EntryDao {
    /**
     * 목록: 휴지통이 아닌 일기를 최근 날짜부터
     * `index_entry_list` 색인을 씀
     */
    @Query(VISIBLE_ENTRIES)
    fun visibleEntries(): PagingSource<Int, EntryListRow>

    /** 즐겨찾기만 보기 */
    @Query(FAVORITE_ENTRIES)
    fun favoriteEntries(): PagingSource<Int, EntryListRow>

    /**
     * 전체 보기 미리보기의 글
     * 목록 쿼리는 앞 [LIST_TEXT_CHARS]자만 읽어, 쪽마다 한 번에 더 읽음
     */
    @Query("SELECT id, substr(plain_text, 1, :chars) AS text FROM entry WHERE id IN (:ids)")
    suspend fun previewTexts(ids: List<String>, chars: Int): List<EntryTextRow>

    /** Plus 서식 보기 미리보기의 본문 HTML 앞부분 */
    @Query("SELECT id, substr(body_html, 1, :chars) AS text FROM entry WHERE id IN (:ids)")
    suspend fun previewHtmls(ids: List<String>, chars: Int): List<EntryTextRow>

    /**
     * 최근에 쓴 장소
     * 같은 이름은 한 번만, 나중에 쓴 곳부터
     */
    @Query(
        "SELECT place_name FROM entry WHERE deleted_at IS NULL AND place_name IS NOT NULL AND place_name != '' " +
            "GROUP BY place_name ORDER BY MAX(date || ' ' || time) DESC LIMIT :limit"
    )
    suspend fun recentPlaces(limit: Int): List<String>

    /** 일기가 있는 달(`yyyy-MM`) */
    @Query("SELECT DISTINCT substr(date, 1, 7) FROM entry WHERE deleted_at IS NULL")
    fun months(): Flow<List<String>>

    /** 목록과 같은 순서(최근 달부터)의 달별 일기 수 */
    @Query(
        "SELECT substr(date, 1, 7) AS month, COUNT(*) AS count FROM entry " +
            "WHERE deleted_at IS NULL AND (:favoritesOnly = 0 OR is_favorite = 1) " +
            "GROUP BY month ORDER BY month DESC"
    )
    fun monthCounts(favoritesOnly: Boolean): Flow<List<MonthCountRow>>

    /**
     * [date]보다 나중 날짜의 일기 수
     * 그 달 첫 줄의 목록 위치가 됨
     */
    @Query(
        "SELECT COUNT(*) FROM entry WHERE deleted_at IS NULL AND date > :date " +
            "AND (:favoritesOnly = 0 OR is_favorite = 1)"
    )
    suspend fun countAfter(date: String, favoritesOnly: Boolean): Int

    /**
     * [since] 뒤 이 앱에서 새로 쓴 일기 수
     * 옮겨 온 일기는 빼고, 휴지통 일기는 셈. 복원한 일기는 원래 쓴 시각을 지녀 대개 빠짐
     */
    @Query(
        "SELECT COUNT(*) FROM entry WHERE created_at >= :since " +
            "AND legacy_id IS NULL AND legacy_create_date IS NULL"
    )
    fun countWrittenSince(since: Long): Flow<Int>

    @Query("SELECT * FROM entry WHERE id = :id")
    suspend fun get(id: String): EntryEntity?

    /** 상세: 휴지통으로 옮긴 일기는 돌려주지 않음 */
    @Query("SELECT * FROM entry WHERE id = :id AND deleted_at IS NULL")
    fun observeVisible(id: String): Flow<EntryEntity?>

    /** 그날 일기를 위에서부터 최근 시각 순으로 */
    @Query(DAY_ENTRIES)
    fun onDay(date: String): Flow<List<EntryListRow>>

    /** 달력: 시간순으로 읽어 그날 마지막 일기를 뒤에 둠 */
    @Query(
        "SELECT date, mood FROM entry WHERE deleted_at IS NULL AND date BETWEEN :from AND :to " +
            "ORDER BY date, time, created_at"
    )
    fun dayMoods(from: String, to: String): Flow<List<DayMoodRow>>

    /** 연속 기록: [today]까지 일기를 쓴 날. 앞날짜 일기는 그날이 와야 셈 */
    @Query("SELECT DISTINCT date FROM entry WHERE deleted_at IS NULL AND date <= :today ORDER BY date")
    fun writtenDates(today: String): Flow<List<String>>

    /** 최근에 저장한 일기부터 [limit]편 */
    @Query("SELECT date, created_at FROM entry WHERE deleted_at IS NULL ORDER BY created_at DESC LIMIT :limit")
    suspend fun latestWrittenAt(limit: Int): List<WrittenAtRow>

    @Query(
        "SELECT date, time, mood, weather, place_name, LENGTH(plain_text) AS length, " +
            "(SELECT COUNT(*) FROM media WHERE media.entry_id = entry.id) AS photos FROM entry WHERE deleted_at IS NULL " +
            "AND (:from IS NULL OR date >= :from) AND (:to IS NULL OR date <= :to)"
    )
    fun statsRows(from: String?, to: String?): Flow<List<StatsRow>>

    @Query(
        "SELECT mood, COUNT(*) AS count FROM entry WHERE deleted_at IS NULL " +
            "AND (:from IS NULL OR date >= :from) AND (:to IS NULL OR date <= :to) GROUP BY mood"
    )
    fun moodCounts(from: String?, to: String?): Flow<List<MoodCountRow>>

    /**
     * 찾기
     * [like]는 이스케이프한 `%글자%`이고 빈 글자면 조건에서 빠짐
     * 목록 조건은 빈 목록이 `IN ()`이 되지 않게 [anyMood], [anyWeather]로 끔
     * 찾은 글자가 뒤에 있어도 미리보기에 보여야 해서 `plain_text`는 다 읽음
     */
    @Query(
        "SELECT id, date, time, plain_text, mood, weather, place_name, is_favorite FROM entry WHERE deleted_at IS NULL " +
            "AND (:like = '' OR plain_text LIKE :like ESCAPE '\\' OR place_name LIKE :like ESCAPE '\\') " +
            "AND (:anyMood OR mood IN (:moods)) " +
            "AND (:anyWeather OR weather IN (:weathers)) " +
            "AND (:favoritesOnly = 0 OR is_favorite = 1) " +
            "AND (:hasPhoto = 0 OR EXISTS (SELECT 1 FROM media WHERE media.entry_id = entry.id)) " +
            "AND (:from IS NULL OR date >= :from) AND (:to IS NULL OR date <= :to) " +
            "ORDER BY date DESC, time DESC, created_at DESC"
    )
    fun search(
        like: String,
        anyMood: Boolean,
        moods: List<String>,
        anyWeather: Boolean,
        weathers: List<String>,
        favoritesOnly: Boolean,
        hasPhoto: Boolean,
        from: String?,
        to: String?
    ): PagingSource<Int, EntryListRow>

    @Query("UPDATE entry SET is_favorite = :favorite, updated_at = :now WHERE id = :id")
    suspend fun setFavorite(id: String, favorite: Boolean, now: Long)

    /** 저장된 값을 뒤집음. 화면 값을 읽어 반대로 쓰면 빠르게 두 번 누를 때 두 번째가 묻힘 */
    @Query("UPDATE entry SET is_favorite = NOT is_favorite, updated_at = :now WHERE id = :id")
    suspend fun toggleFavorite(id: String, now: Long)

    /**
     * 휴지통 넣기와 꺼내기
     * 합치기 복원이 고친 쪽을 가르도록 `updated_at`도 바꿈
     */
    @Query("UPDATE entry SET deleted_at = :deletedAt, updated_at = :now WHERE id = :id")
    suspend fun setDeletedAt(id: String, deletedAt: Long?, now: Long)

    /** 휴지통: 지운 날짜순 */
    @Query(TRASHED_ENTRIES)
    fun trashed(): Flow<List<TrashedListRow>>

    /** 휴지통 개수. 개수만 보이는 설정 줄이 일기를 통째로 읽지 않게 */
    @Query("SELECT COUNT(*) FROM entry WHERE deleted_at IS NOT NULL")
    fun trashedCount(): Flow<Int>

    @Query("DELETE FROM entry WHERE deleted_at IS NOT NULL AND id IN (:ids)")
    suspend fun deleteTrashed(ids: List<String>)

    @Query("DELETE FROM entry WHERE deleted_at IS NOT NULL")
    suspend fun deleteAllTrashed()

    /**
     * 30일 지난 휴지통 일기
     * 몇 편을 지웠는지 돌려줌
     */
    @Query("DELETE FROM entry WHERE deleted_at IS NOT NULL AND deleted_at < :before")
    suspend fun purgeBefore(before: Long): Int

    /** 기록 이전 검증과 다시 읽기에 씀 */
    @Query("SELECT * FROM entry WHERE legacy_id = :legacyId")
    suspend fun getByLegacyId(legacyId: Int): EntryEntity?

    /**
     * 옛 기록에서 온 일기를 옛 일기와 견주는 데 쓰는 값
     * 지운 일기까지 읽어 휴지통으로 보낸 일기가 다시 들어오지 않게 함
     */
    @Query(
        "SELECT legacy_id AS legacyId, legacy_create_date AS legacyCreateDate, plain_text AS plainText FROM entry " +
            "WHERE legacy_id IS NOT NULL OR legacy_create_date IS NOT NULL"
    )
    suspend fun legacyRows(): List<LegacyEntryRow>

    /**
     * 옛 번호만 비움
     * 일기 내용과 수정 시각은 그대로
     */
    @Query("UPDATE entry SET legacy_id = NULL WHERE legacy_id IN (:legacyIds)")
    suspend fun clearLegacyIds(legacyIds: List<Int>)

    /**
     * 휴지통까지 포함
     * 개발 빌드의 목록 견본과 업그레이드 시험이 씀
     */
    @Query("SELECT COUNT(*) FROM entry")
    suspend fun countAll(): Int

    /**
     * 한 번에 넣음
     * 같은 ID나 같은 레거시 ID가 있으면 실패
     */
    @Insert
    suspend fun insertAll(entries: List<EntryEntity>)

    @Upsert
    suspend fun upsert(entry: EntryEntity)

    /**
     * 고친 줄 수를 돌려줌
     * 없는 일기면 0
     */
    @Update
    suspend fun update(entry: EntryEntity): Int

    /**
     * 일기를 읽어 고쳐 씀
     * [change]가 null을 주면 쓰지 않음
     * 한 트랜잭션이라 사이에 다른 쓰기가 끼어들어 앞의 고침을 덮지 않음
     */
    @Transaction
    suspend fun edit(id: String, change: (EntryEntity) -> EntryEntity?) {
        val entry = get(id) ?: return
        change(entry)?.let { update(it) }
    }

    /**
     * 휴지통에서 영구 삭제
     * 사진 줄도 함께 지워짐
     */
    @Query("DELETE FROM entry WHERE id = :id")
    suspend fun deletePermanently(id: String)

    companion object {
        /**
         * 목록 미리보기가 다듬기 전에 쓰는 앞부분
         * 미리보기 240자를 채우고 남는 양
         */
        const val LIST_TEXT_CHARS = 520

        private const val LIST_COLUMNS =
            "id, date, time, substr(plain_text, 1, $LIST_TEXT_CHARS) AS plain_text, mood, weather, place_name, is_favorite"

        const val VISIBLE_ENTRIES =
            "SELECT $LIST_COLUMNS FROM entry WHERE deleted_at IS NULL ORDER BY date DESC, time DESC, created_at DESC"
        const val FAVORITE_ENTRIES =
            "SELECT $LIST_COLUMNS FROM entry WHERE deleted_at IS NULL AND is_favorite = 1 " +
                "ORDER BY date DESC, time DESC, created_at DESC"
        const val DAY_ENTRIES =
            "SELECT $LIST_COLUMNS FROM entry WHERE deleted_at IS NULL AND date = :date ORDER BY time DESC, created_at DESC"
        const val TRASHED_ENTRIES =
            "SELECT $LIST_COLUMNS, deleted_at FROM entry WHERE deleted_at IS NOT NULL ORDER BY deleted_at DESC"
    }
}

/** 일기 하나의 글 한 칸. 미리보기를 쪽마다 더 읽을 때 씀 */
data class EntryTextRow(val id: String, val text: String)

/** 옛 일기를 옮겼는지 보는 데 쓰는 값 */
data class LegacyEntryRow(val legacyId: Int?, val legacyCreateDate: String?, val plainText: String)
