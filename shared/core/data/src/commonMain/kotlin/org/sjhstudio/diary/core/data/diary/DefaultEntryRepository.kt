package org.sjhstudio.diary.core.data.diary

import androidx.paging.InvalidatingPagingSourceFactory
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.room3.withWriteTransaction
import kotlin.time.Clock
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.onDay
import okio.Path
import org.sjhstudio.diary.core.database.DayMoodRow
import org.sjhstudio.diary.core.database.DiaryDatabase
import org.sjhstudio.diary.core.database.EntryListRow
import org.sjhstudio.diary.core.database.asModel
import org.sjhstudio.diary.core.model.Checklist
import org.sjhstudio.diary.core.model.DayMood
import org.sjhstudio.diary.core.model.EntryDetail
import org.sjhstudio.diary.core.model.EntryPhoto
import org.sjhstudio.diary.core.model.EntryRow
import org.sjhstudio.diary.core.model.MediaStatus
import org.sjhstudio.diary.core.model.MonthCount
import org.sjhstudio.diary.core.model.Mood
import org.sjhstudio.diary.core.model.PreviewLength
import org.sjhstudio.diary.core.model.PreviewMode
import org.sjhstudio.diary.core.model.SearchFilter
import org.sjhstudio.diary.core.model.richtext.PreviewText
import org.sjhstudio.diary.core.model.richtext.toPlainText

private const val PAGE = 60

/**
 * 읽은 곳에서 이만큼 벗어나면 사이 쪽을 건너뛰고 그 자리부터 읽음
 * Paging 문서가 권하는 쪽 크기의 몇 배
 * 평소 스크롤은 이 안이라 쪽을 차례로 읽음
 */
private const val JUMP_ROWS = PAGE * 3

class DefaultEntryRepository(
    private val db: DiaryDatabase,
    private val mediaDir: Path,
    private val clock: Clock = Clock.System,
    private val photoRefreshEvery: Duration = PHOTO_REFRESH_EVERY,
    /** 미리보기 만들기. 화면 스레드 밖 */
    private val compute: CoroutineDispatcher = Dispatchers.Default
) : EntryRepository {
    private val entries get() = db.entryDao()
    private val media get() = db.mediaDao()
    private val marks get() = db.backupDao()

    internal val pageConfig =
        PagingConfig(
            pageSize = PAGE,
            initialLoadSize = PAGE,
            prefetchDistance = PAGE / 2,
            enablePlaceholders = true,
            // 전체 보기는 본문을 다 읽어서 지나간 쪽을 버림. 다시 오면 DB에서 읽음
            maxSize = PAGE * 4,
            jumpThreshold = JUMP_ROWS
        )

    /**
     * 미리보기 방식이 바뀌면 같은 Pager를 무효화해 보던 자리 근처에서 다시 읽음
     * 새 Pager를 만들면 맨 위로 돌아감
     */
    override fun timeline(favoritesOnly: Boolean, modes: Flow<PreviewMode>): Flow<PagingData<EntryRow>> = channelFlow {
        val mode = MutableStateFlow(modes.first())
        val factory =
            InvalidatingPagingSourceFactory {
                EntryRowPagingSource(if (favoritesOnly) entries.favoriteEntries() else entries.visibleEntries(), compute = compute) {
                    pageRows(it, mode = mode.value)
                }
            }
        launch {
            // 첫 값을 버리지 않고 지금 쓰는 값과 견줌. 첫 값을 읽은 뒤 다시 모으기 전에 바뀐 값도 놓치지 않음
            modes.collect {
                if (it != mode.value) {
                    mode.value = it
                    factory.invalidate()
                }
            }
        }
        pages(factory).collect { send(it) }
    }

    /**
     * 자리 표시를 켜 다른 달로 바로 건너뛸 수 있게 함
     * 일기 표만 살피는 쪽은 받은 사진과 두 판 표시를 모르니, 둘이 바뀌면 보던 쪽을 다시 읽음
     */
    private fun pages(factory: InvalidatingPagingSourceFactory<Int, EntryRow>): Flow<PagingData<EntryRow>> = channelFlow {
        // 사진 상태와 두 판 표시의 기준을 잡은 뒤 목록을 시작. 그 사이의 변화를 놓치지 않음
        awaitAll(
            watchFromBaseline({ media.photoStatusChanges(photoRefreshEvery, it) }) { factory.invalidate() },
            watchFromBaseline({ marks.shownMarks().map { rows -> rows.toHashSet() }.changesSinceFirst(it) }) { factory.invalidate() }
        )
        Pager(pageConfig, pagingSourceFactory = factory::invoke).flow.collect { send(it) }
    }

    /**
     * 쪽 하나를 한 번에 읽음
     * 줄마다 사진을 따로 읽으면 첫 화면이 일기 수만큼 늦어짐
     */
    private suspend fun pageRows(page: List<EntryListRow>, query: String = "", mode: PreviewMode = PreviewMode.DEFAULT): List<EntryRow> {
        val marked = marks.markedIds().toSet()
        val ids = page.map { it.id }
        val photos = media.forRows(ids)
        // 목록 쿼리가 읽지 않은 글은 쪽마다 한 번에 더 읽음. 3줄 서식 없음이면 읽지 않음
        val htmls = if (mode.formatting) {
            entries.previewTextsOf(ids) { chunk ->
                previewHtmls(chunk, previewHtmlChars(mode.length))
            }
        } else {
            emptyMap()
        }
        val texts =
            if (!mode.formatting && mode.length == PreviewLength.FULL) {
                entries.previewTextsOf(ids) { chunk -> previewTexts(chunk, PreviewText.UNLIMITED) }
            } else {
                emptyMap()
            }
        return page.map {
            it.toRow(photos[it.id].orEmpty(), mediaDir, query, mode, text = texts[it.id], html = htmls[it.id]).copy(
                keptBoth =
                    it.id in marked
            )
        }
    }

    override fun entry(id: String): Flow<EntryDetail?> = combine(
        entries.observeVisible(id),
        // 다른 일기의 사진을 받을 때마다 사진 줄을 다시 읽으니 같은 값은 내보내지 않음
        media.observeForEntry(id).distinctUntilChanged(),
        marks.markedPair(id)
    ) { entity, rows, pair ->
        entity?.let {
            EntryDetail(
                entry = it.asModel(),
                photos =
                    rows.map { row ->
                        EntryPhoto(row.id, row.pathIn(mediaDir), row.width, row.height, pending = row.status == MediaStatus.PENDING.id)
                    },
                keptBothWith = pair
            )
        }
    }.rejoiningAfterFirst()

    /** 표시를 닫으면 짝의 표시도 함께 지움. 짝이 이미 다른 일기와 짝이면 그 표시는 둠 */
    override suspend fun clearKeptBoth(id: String) = marks.clearPair(id)

    // 쓰는 곳(홈 쓰기 버튼, 연·월 고르기, 달력 끝 달)에 다시 시도가 없어 처음부터 다시 붙음
    override fun months(): Flow<Set<YearMonth>> = entries.months().rejoining().map { rows -> rows.mapTo(HashSet()) { YearMonth.parse(it) } }

    override fun monthCounts(favoritesOnly: Boolean): Flow<List<MonthCount>> =
        entries.monthCounts(favoritesOnly).rejoining().map { rows -> rows.map { MonthCount(YearMonth.parse(it.month), it.count) } }

    override suspend fun positionOf(month: YearMonth, favoritesOnly: Boolean): Int =
        entries.countAfter(month.onDay(month.numberOfDays).toString(), favoritesOnly)

    override fun day(date: LocalDate): Flow<List<EntryRow>> = combine(
        entries.onDay(date.toString()),
        shownMarks(),
        media.photoStatusChanges(photoRefreshEvery).onStart { emit(Unit) }
    ) { rows, ids, _ ->
        val photos = media.forRows(rows.map { it.id })
        rows.map { it.toRow(photos[it.id].orEmpty(), mediaDir).copy(keptBoth = it.id in ids) }
    }.flowOn(compute).rejoiningAfterFirst()

    /** 보일 두 판 표시. 같은 값은 다시 내지 않아 일기를 저장할 때마다 다시 읽지 않음 */
    private fun shownMarks(): Flow<Set<String>> = marks.shownMarks().map { it.toHashSet() }.distinctUntilChanged()

    override fun month(month: YearMonth): Flow<Map<LocalDate, DayMood>> =
        entries.dayMoods(month.onDay(1).toString(), month.onDay(month.numberOfDays).toString()).rejoiningAfterFirst().map(::toDayMoods)

    override fun search(filter: SearchFilter): Flow<PagingData<EntryRow>> = pages(InvalidatingPagingSourceFactory { searchPages(filter) })

    /**
     * 찾기 결과 쪽
     * 찾은 글자가 미리보기에 보이게 줄마다 글자를 넘김
     */
    internal fun searchPages(filter: SearchFilter): PagingSource<Int, EntryRow> {
        val query = filter.query.trim()
        val source =
            entries.search(
                like = if (query.isEmpty()) "" else "%${escapeLike(query)}%",
                anyMood = filter.moods.isEmpty(),
                moods = filter.moods.map { it.id },
                anyWeather = filter.weathers.isEmpty(),
                weathers = filter.weathers.map { it.id },
                favoritesOnly = filter.favoritesOnly,
                hasPhoto = filter.hasPhoto,
                from = filter.period?.start?.toString(),
                to = filter.period?.end?.toString()
            )
        return EntryRowPagingSource(source, compute = compute) { pageRows(it, query) }
    }

    override suspend fun toggleFavorite(id: String) = entries.toggleFavorite(id, nowMillis())

    // 읽기부터 쓰기까지 한 트랜잭션이라 같은 일기 저장이 끼어 체크가 덮이지 않음
    override suspend fun toggleCheck(id: String, index: Int) {
        db.withWriteTransaction {
            val entry = entries.get(id) ?: return@withWriteTransaction
            val body = Checklist.toggleInHtml(entry.bodyHtml, index) ?: return@withWriteTransaction
            entries.update(entry.copy(bodyHtml = body, plainText = toPlainText(body), updatedAt = nowMillis()))
            // 고치다 남겨 둔 글을 저장해도 지금 누른 체크가 사라지지 않게. 바뀐 때만 표시
            db.draftDao().markEntryChanged(id)
        }
    }

    // 짝 표시는 남김. 짝이 휴지통에 있으면 표시가 숨고, 되돌리면 다시 보임
    override suspend fun moveToTrash(id: String) {
        val now = nowMillis()
        entries.setDeletedAt(id, now, now)
    }

    override suspend fun restore(id: String) = entries.setDeletedAt(id, null, nowMillis())

    private fun nowMillis() = clock.now().toEpochMilliseconds()
}

/** 사용자가 쓴 `%`, `_`, `\`가 글자 그대로 찾아지게 함 */
internal fun escapeLike(text: String): String = buildString(text.length) {
    for (c in text) {
        if (c == '\\' || c == '%' || c == '_') append('\\')
        append(c)
    }
}

/**
 * 시간순 줄을 날짜로 묶음
 * 그날 얼굴은 기분을 고른 마지막 일기. 기분 있는 일기가 없으면 없음
 * 뒤에 겹칠 기분은 그 밖에 기분을 고른 마지막 일기. 기분이 하나뿐이면 없음
 */
internal fun toDayMoods(rows: List<DayMoodRow>): Map<LocalDate, DayMood> = rows.groupBy { it.date }.entries.associate { (date, day) ->
    val parsed = LocalDate.parse(date)
    val moods = day.map { Mood.fromId(it.mood) }
    val front = moods.indexOfLast { it != null }
    val back = moods.indices.lastOrNull { it != front && moods[it] != null }
    parsed to
        DayMood(
            date = parsed,
            mood = moods.getOrNull(front),
            count = day.size,
            previousMood = back?.let { moods[it] },
            moods = moods.filterNotNull()
        )
}
