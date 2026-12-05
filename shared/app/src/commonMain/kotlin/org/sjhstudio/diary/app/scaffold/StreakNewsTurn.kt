package org.sjhstudio.diary.app.scaffold

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.sjhstudio.diary.core.data.streak.StreakRepository
import org.sjhstudio.diary.core.model.Anniversary
import org.sjhstudio.diary.core.model.StreakArt

/** 앱 틀이 띄울 연속 기록 소식 */
sealed interface StreakNews {
    /** "🔥 N일째 일기를 썼어요" */
    data class Toast(val days: Int) : StreakNews

    /** 토스트나 카드가 닫힌 뒤 알림 허용을 한 번 물음(스펙 016 FR-008) */
    data object AskNotification : StreakNews
}

/** 띄운 기념일 카드. 그림을 못 읽었으면 [art]가 null */
data class AnniversaryCardState(val anniversary: Anniversary, val art: StreakArt?)

/** 저장 토스트는 2일째부터(스펙 016 FR-004) */
private const val TOAST_FROM = 2

/**
 * 연속 기록 소식 차례(스펙 016 US2·US3)
 * 기념일이면 카드, 이번 저장으로 늘었으면 토스트. 둘 중 하나가 닫힌 뒤 알림 허용을 한 번 물음
 */
internal class StreakNewsTurn(private val streaks: StreakRepository, private val notificationAskDue: suspend () -> Boolean) {
    private val _news = Channel<StreakNews>(Channel.BUFFERED)

    /** 차례로 띄울 토스트와 알림 허용 묻기 */
    val news: Flow<StreakNews> = _news.receiveAsFlow()

    private val _card = MutableStateFlow<AnniversaryCardState?>(null)

    /** 기념일 카드. 닫을 때까지 두어 회전해도 남음 */
    val card: StateFlow<AnniversaryCardState?> = _card.asStateFlow()

    // 저장 뒤와 홈 열기가 함께 읽어도 카드는 한 번
    private val cardLock = Mutex()

    // 토스트로 알린 연속 일수. 지난 일기를 고쳐 저장하면 늘지 않아 다시 띄우지 않음
    private var announced: Int? = null

    /** 연속 일수가 바뀜. 처음 읽은 값과 줄어든 값(지우기·자정)을 기준으로 둠 */
    fun streakChanged(current: Int) {
        announced = announced?.coerceAtMost(current) ?: current
    }

    /** 저장 뒤 카드나 토스트를 띄우고, 닫히면 알림 허용을 물음. 띄웠으면 참 */
    suspend fun afterSave(): Boolean {
        val card = anniversary()
        // 카드를 띄워도 알린 일수는 올림. 뒤에 고쳐 저장할 때 토스트가 뜨지 않게
        if (!toast(allowed = !card) && !card) return false
        askNotification()
        return true
    }

    private suspend fun toast(allowed: Boolean): Boolean {
        val streak = streaks.streak.first()
        val grew = streak.current > (announced ?: 0)
        announced = maxOf(announced ?: 0, streak.current)
        val due = grew && streak.writtenToday && streak.current >= TOAST_FROM
        if (!allowed || !due) return false
        _news.send(StreakNews.Toast(streak.current))
        return true
    }

    /** 띄울 기념일이 있으면 카드를 띄우고 닫힐 때까지 기다림 */
    suspend fun anniversary(): Boolean {
        val shown =
            cardLock.withLock {
                if (_card.value != null) return@withLock false
                val anniversary = streaks.anniversary() ?: return@withLock false
                streaks.markShown(anniversary)
                _card.value = AnniversaryCardState(anniversary, streaks.art(anniversary))
                true
            }
        if (shown) _card.first { it == null }
        return shown
    }

    fun cardClosed() {
        _card.value = null
    }

    // 소식은 차례로 띄우므로 앞 토스트·카드가 닫힌 뒤에 물음
    private suspend fun askNotification() {
        if (notificationAskDue()) _news.send(StreakNews.AskNotification)
    }
}
