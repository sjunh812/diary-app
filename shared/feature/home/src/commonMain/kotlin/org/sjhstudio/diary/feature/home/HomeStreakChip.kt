package org.sjhstudio.diary.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import org.jetbrains.compose.resources.pluralStringResource
import org.sjhstudio.diary.core.designsystem.component.DiaryStreakChip
import org.sjhstudio.diary.core.ui.grouped
import org.sjhstudio.diary.core.ui.rememberReduceMotion
import org.sjhstudio.diary.feature.home.resources.Res
import org.sjhstudio.diary.feature.home.resources.streak_chip
import org.sjhstudio.diary.feature.home.resources.streak_chip_description
import org.sjhstudio.diary.feature.home.resources.streak_chip_description_not_yet

/**
 * 홈 상단바 왼쪽 위 연속 기록 칩(스펙 016 FR-002)
 * 숫자가 올랐으면 화면이 앞에 있을 때 한 번 움직임. 전면 광고가 덮은 동안은 기다림
 */
@Composable
internal fun HomeStreakChip(chip: StreakChip, onClick: () -> Unit, onShow: (Int) -> Unit) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val resumed = lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    val count = chip.count.grouped()
    DiaryStreakChip(
        text = pluralStringResource(Res.plurals.streak_chip, chip.count, count),
        number = count,
        writtenToday = chip.writtenToday,
        contentDescription =
            pluralStringResource(
                if (chip.writtenToday) Res.plurals.streak_chip_description else Res.plurals.streak_chip_description_not_yet,
                chip.count,
                count
            ),
        onClick = onClick,
        previousNumber = chip.previous?.takeIf { resumed }?.grouped(),
        reduceMotion = rememberReduceMotion(),
        onAnimationEnd = { onShow(chip.count) }
    )
}
