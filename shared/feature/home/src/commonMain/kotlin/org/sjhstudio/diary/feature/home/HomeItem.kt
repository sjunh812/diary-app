package org.sjhstudio.diary.feature.home

import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.insertSeparators
import androidx.paging.map
import org.sjhstudio.diary.core.model.EntryRow

/**
 * 홈 목록 한 칸
 * 빈 목록은 읽은 거르기를 담은 [Empty] 하나. 거르기를 바꾼 뒤 새 목록이 오기 전 남은 옛 빈 목록도 제 문구를 보임
 */
internal sealed interface HomeItem {
    val key: String

    data class Entry(val row: EntryRow) : HomeItem {
        override val key: String get() = row.id
    }

    data class Empty(val favoritesOnly: Boolean) : HomeItem {
        override val key: String get() = EMPTY_KEY
    }
}

/** [favoritesOnly]로 읽은 일기를 홈 칸으로. 다 읽었는데 비었으면 빈 칸 하나 */
internal fun PagingData<EntryRow>.toHomeItems(favoritesOnly: Boolean): PagingData<HomeItem> {
    val items: PagingData<HomeItem> = map { HomeItem.Entry(it) }
    return items.insertSeparators { before, after -> HomeItem.Empty(favoritesOnly).takeIf { before == null && after == null } }
}

/** 다 읽은 목록이 비었으면 그 빈 칸 */
internal val LazyPagingItems<HomeItem>.empty: HomeItem.Empty?
    get() = if (itemCount == 1) peek(0) as? HomeItem.Empty else null

/** 보이는 일기 수. 빈 칸은 세지 않음 */
internal val LazyPagingItems<HomeItem>.entryCount: Int
    get() = if (empty != null) 0 else itemCount

/** [index] 칸의 일기를 읽어 옴. 아직 읽지 않은 자리면 null */
internal fun LazyPagingItems<HomeItem>.rowAt(index: Int): EntryRow? = (get(index) as? HomeItem.Entry)?.row

/** [index] 칸의 일기. 읽기를 부르지 않음 */
internal fun LazyPagingItems<HomeItem>.peekRow(index: Int): EntryRow? = (peek(index) as? HomeItem.Entry)?.row

private const val EMPTY_KEY = "empty"
