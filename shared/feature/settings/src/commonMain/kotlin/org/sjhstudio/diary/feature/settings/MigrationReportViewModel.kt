package org.sjhstudio.diary.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.sjhstudio.diary.core.migration.LegacyMigration
import org.sjhstudio.diary.core.migration.MigrationResult
import org.sjhstudio.diary.core.model.MigrationReport
import org.sjhstudio.diary.core.model.MigrationStep
import org.sjhstudio.diary.core.model.orElseOnFailure
import org.sjhstudio.diary.core.ui.launchSafely

/** 미뤄 둔 이전의 다시 시도 상태 */
enum class MigrationRetry { Idle, Running, Failed }

/**
 * 기록 이전 결과(M5) 화면 상태
 * 결과 파일이 없으면 [report]가 null.
 * [deferred]면 예전 일기를 아직 옮기지 못한 기기라 다시 시도를 보임
 */
data class MigrationReportUiState(
    val report: MigrationReport? = null,
    val migratedOn: LocalDate? = null,
    val deferred: Boolean = false,
    val retry: MigrationRetry = MigrationRetry.Idle
)

/**
 * 설정 > 기록 이전 결과
 * 이전 직후 결과 화면과 같은 숫자를 보임
 * 일부만 옮겨진 기기는 앱 업데이트 뒤 못 읽은 일기를 한 번 더 읽으므로 다시 시도 버튼이 없음
 * 새 일기부터 쓰기로 넘어간 기기만 여기서 다시 시도
 */
class MigrationReportViewModel(
    private val migration: LegacyMigration,
    private val timeZone: TimeZone,
    /**
     * 결과 파일을 읽는 곳
     * 시험에서는 시험 디스패처로 바꿈
     */
    private val background: CoroutineDispatcher = Dispatchers.Default,
    /**
     * 미뤄 둔 이전을 다시 함(`MigrationFollowUp.retryDeferredNow`)
     * 앱 범위에서 돌아 화면을 떠나도 끝까지 감
     */
    private val retryDeferred: suspend () -> MigrationResult = { MigrationResult.NoLegacy },
    /** 앞서 누른 다시 시도가 아직 도는지(`MigrationFollowUp.retryingDeferred`) */
    private val retryingDeferred: () -> Boolean = { false }
) : ViewModel() {
    private val _state = MutableStateFlow(MigrationReportUiState())
    val state: StateFlow<MigrationReportUiState> = _state.asStateFlow()

    init {
        viewModelScope.launchSafely {
            load()
            // 화면을 떠난 뒤에도 도는 다시 시도면 그 결과를 이어서 기다림
            if (retryingDeferred()) retry()
        }
    }

    fun retry() {
        if (_state.value.retry == MigrationRetry.Running) return
        _state.value = _state.value.copy(retry = MigrationRetry.Running)
        viewModelScope.launchSafely {
            // 화면을 떠나 취소된 것은 실패가 아님
            val result =
                orElseOnFailure(null) { withContext(background) { retryDeferred() } }
            // 앱을 열 때의 후속 작업이 먼저 끝냈으면 이미 끝난 결과
            if (result is MigrationResult.Finished || result is MigrationResult.AlreadyFinished) {
                load()
            } else {
                _state.value = _state.value.copy(retry = MigrationRetry.Failed)
            }
        }
    }

    private suspend fun load() {
        val (report, deferred) = withContext(background) { migration.report() to (migration.state().step == MigrationStep.DEFERRED) }
        _state.value = MigrationReportUiState(report, report?.finishedAt?.toLocalDateTime(timeZone)?.date, deferred)
    }
}

/**
 * 설정에 "기록 이전 결과" 줄을 둘지
 * 일부만 옮겨졌거나 옮기기를 미룬 기기에서만 둠
 * 다 옮긴 기기에는 줄이 없음
 */
suspend fun showsMigrationReport(migration: LegacyMigration): Boolean =
    migration.state().step.let { it == MigrationStep.PARTIAL || it == MigrationStep.DEFERRED }
