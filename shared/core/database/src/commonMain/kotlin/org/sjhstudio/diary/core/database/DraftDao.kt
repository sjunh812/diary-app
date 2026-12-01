package org.sjhstudio.diary.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import kotlin.math.abs
import kotlinx.coroutines.flow.Flow
import org.sjhstudio.diary.core.model.MediaStatus

/**
 * 고칠 수 있는 사진 줄
 * 찾을 수 없는 사진은 고칠 수 없어 임시 저장본에 싣지 않음
 */
val MediaEntity.isEditable: Boolean get() = status == MediaStatus.NORMAL.id && fileName != null && sha256 != null

/**
 * 수정 화면을 열어 읽은 줄
 * [resumed]면 전에 남겨 둔 임시 저장본을 이어 연 것
 */
data class EditDraftRows(val draft: DraftEntity, val media: List<DraftMediaEntity>, val resumed: Boolean) {
    override fun toString(): String = "EditDraftRows"
}

@Dao
interface DraftDao {
    @Query("SELECT * FROM draft WHERE `key` = :key")
    fun observe(key: String): Flow<DraftEntity?>

    @Query("SELECT * FROM draft_media WHERE draft_key = :key ORDER BY sort_order")
    fun observeMedia(key: String): Flow<List<DraftMediaEntity>>

    @Query("SELECT * FROM draft WHERE `key` = :key")
    suspend fun get(key: String): DraftEntity?

    @Query("SELECT * FROM draft_media WHERE draft_key = :key ORDER BY sort_order")
    suspend fun media(key: String): List<DraftMediaEntity>

    /**
     * 가장 최근의 새 일기 임시 저장본
     * 일기 ID는 UUID라 `new`로 시작하지 않음
     */
    @Query("SELECT * FROM draft WHERE `key` LIKE 'new%' ORDER BY updated_at DESC LIMIT 1")
    suspend fun latestNew(): DraftEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(draft: DraftEntity): Long

    @Update
    suspend fun update(draft: DraftEntity)

    /**
     * 덮어쓰기(REPLACE)는 줄을 지워 사진 줄까지 함께 지워지므로 넣어 보고 있으면 고침
     * 복원이 남긴 표시는 화면이 모르는 값이라 자동 저장이 지우지 않게 그대로 이음
     */
    @Transaction
    suspend fun upsert(draft: DraftEntity) {
        if (insertIfAbsent(draft) == -1L) update(draft.copy(entryChanged = get(draft.key)?.entryChanged ?: draft.entryChanged))
    }

    /** 복원이 이 일기를 바꿨다고 적음 */
    @Query("UPDATE draft SET entry_changed = 1 WHERE `key` = :entryId")
    suspend fun markEntryChanged(entryId: String)

    /** 복원이 일기를 통째로 바꾸면 고치던 저장본은 모두 옛 일기를 보고 있음 */
    @Query("UPDATE draft SET entry_changed = 1 WHERE `key` NOT LIKE 'new%'")
    suspend fun markAllEntriesChanged()

    /**
     * 수정 화면 열기
     * 임시 저장본이 있으면 그대로 돌려주고, 없으면 일기에서 만듦
     * 일기가 없으면 null
     * 한 트랜잭션이라 사진 줄이 빠진 임시 저장본이 남지 않음
     * 그런 저장본을 저장하면 사진이 사라짐(헌법 I)
     */
    @Transaction
    suspend fun openEdit(entryId: String, now: Long, entries: EntryDao, mediaDao: MediaDao): EditDraftRows? {
        get(entryId)?.let { return EditDraftRows(it, media(entryId), resumed = true) }
        val entry = entries.get(entryId)?.takeIf { it.deletedAt == null } ?: return null
        val draft =
            DraftEntity(
                key = entryId,
                date = entry.date,
                time = entry.time,
                bodyHtml = entry.bodyHtml,
                mood = entry.mood,
                weather = entry.weather,
                placeName = entry.placeName,
                isFavorite = entry.isFavorite,
                weatherAutoFilled = false,
                updatedAt = now
            )
        upsert(draft)
        // 찾을 수 없는 사진은 저장할 때 그대로 둠
        val rows =
            mediaDao.forEntry(entryId).filter { it.isEditable }.mapIndexed { index, row ->
                DraftMediaEntity(entryId, row.fileName!!, row.sha256!!, row.width, row.height, row.byteSize, index)
            }
        if (rows.isNotEmpty()) insertMedia(rows)
        return EditDraftRows(draft, rows, resumed = false)
    }

    @Insert
    suspend fun insertMedia(media: List<DraftMediaEntity>)

    /**
     * 수정하다 둔 저장본에 뒤늦게 도착한 사진을 더함
     * 저장본은 연 순간의 사진만 담아, 더하지 않으면 저장할 때 사용자가 뺀 사진으로 보고 지움
     */
    @Transaction
    suspend fun adoptArrived(sha256: String) {
        for (entryId in editedEntriesWith(sha256)) {
            val held = media(entryId)
            val arrived = arrivedMedia(entryId, sha256).drop(held.count { it.sha256 == sha256 })
            val next = (held.maxOfOrNull { it.sortOrder } ?: -1) + 1
            val rows =
                arrived.mapIndexed { index, row ->
                    DraftMediaEntity(entryId, row.fileName!!, sha256, row.width, row.height, row.byteSize, next + index)
                }
            if (rows.isNotEmpty()) insertMedia(rows)
        }
    }

    @Query(
        "SELECT DISTINCT m.entry_id FROM media m JOIN draft d ON d.`key` = m.entry_id " +
            "WHERE m.sha256 = :sha256 AND m.status = 'normal' AND m.file_name IS NOT NULL"
    )
    suspend fun editedEntriesWith(sha256: String): List<String>

    @Query(
        "SELECT * FROM media WHERE entry_id = :entryId AND sha256 = :sha256 AND status = 'normal' " +
            "AND file_name IS NOT NULL ORDER BY sort_order"
    )
    suspend fun arrivedMedia(entryId: String, sha256: String): List<MediaEntity>

    @Query("SELECT COALESCE(MAX(sort_order), -1) + 1 FROM draft_media WHERE draft_key = :key")
    suspend fun nextMediaOrder(key: String): Int

    /**
     * 사진 한 장을 끝에 붙임
     * 순번은 읽은 값을 믿지 않고 여기서 다시 계산
     */
    @Transaction
    suspend fun appendMedia(row: DraftMediaEntity) {
        insertMedia(listOf(row.copy(sortOrder = nextMediaOrder(row.draftKey))))
    }

    @Query("DELETE FROM draft_media WHERE draft_key = :key")
    suspend fun clearMedia(key: String)

    @Query("DELETE FROM draft WHERE `key` = :key")
    suspend fun delete(key: String)

    /**
     * 휴지통에서 완전히 지울 일기의 임시 저장본
     * 사진 줄은 함께 지워지고, 파일은 사진 정리가 지움
     * 복원이 일기를 없앤 저장본은 새 일기로 살릴 글이라 여기서 지우지 않음
     */
    @Query("DELETE FROM draft WHERE `key` IN (SELECT id FROM entry WHERE deleted_at IS NOT NULL AND id IN (:ids))")
    suspend fun deleteTrashed(ids: List<String>)

    @Query("DELETE FROM draft WHERE `key` IN (SELECT id FROM entry WHERE deleted_at IS NOT NULL)")
    suspend fun deleteAllTrashed()

    @Query("DELETE FROM draft WHERE `key` IN (SELECT id FROM entry WHERE deleted_at IS NOT NULL AND deleted_at < :before)")
    suspend fun purgeBefore(before: Long)

    @Query("SELECT DISTINCT file_name FROM draft_media")
    suspend fun fileNames(): List<String>

    /**
     * 사진을 빼거나 순서를 바꿈
     * 순서 번호를 다시 매기므로 통째로 바꿈
     */
    @Transaction
    suspend fun replaceMedia(key: String, media: List<DraftMediaEntity>) {
        clearMedia(key)
        insertMedia(media)
    }

    /**
     * [fileName] 사진을 뺌. 자리는 바뀌어도 파일 이름은 그대로라 엉뚱한 사진을 빼지 않음
     * 같은 사진이 두 줄이면 [near] 자리에 가까운 줄. 없으면 그대로 둠
     */
    @Transaction
    suspend fun removeMedia(key: String, fileName: String, near: Int): DraftMediaEntity? {
        val rows = media(key)
        val index = rows.indices.filter { rows[it].fileName == fileName }.minByOrNull { abs(it - near) } ?: return null
        replaceMedia(key, rows.filterIndexed { i, _ -> i != index }.mapIndexed { i, row -> row.copy(sortOrder = i) })
        return rows[index]
    }

    /**
     * 뺀 사진을 원래 자리에 다시 넣음(되돌리기)
     * 그사이 사진이 줄었으면 가능한 가장 가까운 자리에 둠
     */
    @Transaction
    suspend fun insertMediaAt(key: String, row: DraftMediaEntity, index: Int) {
        val rows = media(key).toMutableList()
        rows.add(index.coerceIn(0, rows.size), row.copy(draftKey = key))
        replaceMedia(key, rows.mapIndexed { i, media -> media.copy(sortOrder = i) })
    }

    /** [order]가 지금 사진을 빠짐없이 나열하지 않으면 그사이 사진이 바뀐 것이라 그대로 둠 */
    @Transaction
    suspend fun reorderMedia(key: String, order: List<Int>) {
        val rows = media(key)
        if (order.sorted() != rows.indices.toList()) return
        replaceMedia(key, order.mapIndexed { i, from -> rows[from].copy(sortOrder = i) })
    }

    /**
     * 저장: 일기와 사진을 쓰고 임시 저장본을 지움
     * 한 트랜잭션이라 실패하면 임시 저장본이 그대로 남음
     */
    @Transaction
    suspend fun commit(key: String, entry: EntryEntity, media: List<MediaEntity>, entries: EntryDao, mediaDao: MediaDao) {
        if (entries.update(entry) == 0) entries.insertAll(listOf(entry))
        mediaDao.deleteForEntry(entry.id)
        if (media.isNotEmpty()) mediaDao.insertAll(media)
        delete(key)
    }
}
