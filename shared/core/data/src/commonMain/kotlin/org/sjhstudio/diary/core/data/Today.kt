package org.sjhstudio.diary.core.data

import kotlin.time.Clock
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.model.currentDate
import org.sjhstudio.diary.core.model.untilNextDay

/**
 * 기기 시간대의 오늘. 앱 전체가 이 날짜를 따름
 * 켜 둔 채 자정을 넘기면 새 날, 앱이 앞으로 오면([refresh]) 다시 읽음
 * 자정을 기다리는 시계는 기기가 잠든 동안 멈춰 돌아왔을 때 어제가 남을 수 있음
 */
class Today(
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = TimeZone::currentSystemDefault,
    /** 보인 날의 다음 자정까지 기다림. 시험은 바꿔 끼움 */
    private val waitForTomorrow: suspend (LocalDate) -> Unit = { day -> delay(untilNextDay(day, clock.now(), timeZone())) }
) {
    private val resumed = MutableSharedFlow<Unit>(extraBufferCapacity = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** 지금 날짜 */
    fun read(): LocalDate = currentDate(clock, timeZone())

    /** 앱이 앞으로 옴. 시간대가 바뀌었거나 잠든 사이 자정이 지났을 수 있음 */
    fun refresh() {
        resumed.tryEmit(Unit)
    }

    /** 오늘. 같은 날이면 다시 내보내지 않음 */
    @OptIn(ExperimentalCoroutinesApi::class)
    val date: Flow<LocalDate> =
        resumed
            .onStart { emit(Unit) }
            .flatMapLatest {
                flow {
                    while (true) {
                        val day = read()
                        emit(day)
                        waitForTomorrow(day)
                    }
                }
            }.distinctUntilChanged()
}
