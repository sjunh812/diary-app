package org.sjhstudio.diary.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.time.Clock
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.model.currentDate
import org.sjhstudio.diary.core.model.untilNextDay

/**
 * 오늘 날짜
 * 앱이 돌아올 때, 켜 둔 채 자정을 넘길 때 다시 읽음
 * `remember`로 잡아 두면 어제가 오늘로 남음
 */
@Composable
fun rememberToday(waitForTomorrow: suspend (LocalDate) -> Unit = ::waitUntilNextDay, read: () -> LocalDate = ::currentDate): LocalDate {
    var today by remember { mutableStateOf(read()) }
    val latestRead by rememberUpdatedState(read)
    val latestWait by rememberUpdatedState(waitForTomorrow)
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val shown = latestRead()
                today = shown
                latestWait(shown)
            }
        }
    }
    return today
}

private suspend fun waitUntilNextDay(shown: LocalDate) {
    delay(untilNextDay(shown, Clock.System.now(), TimeZone.currentSystemDefault()))
}
