package org.sjhstudio.diary.feature.write

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import org.sjhstudio.diary.core.data.diary.DraftRepository
import org.sjhstudio.diary.core.model.AddPhotosResult
import org.sjhstudio.diary.core.model.ContextTip
import org.sjhstudio.diary.core.model.Draft
import org.sjhstudio.diary.core.model.DraftKey
import org.sjhstudio.diary.core.model.DraftPhoto
import org.sjhstudio.diary.core.model.PickedImage
import org.sjhstudio.diary.core.testing.FakeContextTips
import org.sjhstudio.diary.core.testing.FakeDraftRepository
import org.sjhstudio.diary.core.testing.TestClock

// 저장 공간이 차서 임시 저장본을 쓰지 못해도 앱이 꺼지지 않고 쓴 글이 화면에 남는지(헌법 I)
@OptIn(ExperimentalCoroutinesApi::class)
class WriteStorageFailureTest {
    private val dispatcher = StandardTestDispatcher()
    private val clock = TestClock(Instant.parse("2026-11-01T12:00:00Z"))
    private val repository = FakeDraftRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun vm(target: WriteTarget = WriteTarget.New(), drafts: FakeDraftRepository = repository) =
        testWriteViewModel(target, drafts, clock, TimeZone.UTC)

    private fun TestScope.events(vm: WriteViewModel): MutableList<WriteEvent> {
        val out = mutableListOf<WriteEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(out) }
        return out
    }

    private fun TestScope.failures(vm: WriteViewModel): MutableList<WriteFailure> {
        val out = mutableListOf<WriteFailure>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.failures.toList(out) }
        return out
    }

    private fun photo(name: String) = DraftPhoto("$name.jpg", name, 10, 10, 1)

    private fun draft(key: DraftKey, vararg photos: DraftPhoto) = Draft(
        key,
        LocalDate(2026, 11, 1),
        LocalTime(9, 0),
        "<p>글</p>",
        null,
        null,
        null,
        false,
        false,
        clock.now(),
        photos.toList()
    )

    @Test
    fun an_entry_that_cannot_be_read_is_never_overwritten() = runTest(dispatcher) {
        val drafts = FakeDraftRepository().apply { failReads = true }
        val vm = vm(WriteTarget.Edit("a"), drafts)
        advanceUntilIdle()

        assertTrue(vm.state.value.openFailed)
        val editor = FakeEditor(vm)
        editor.type("<p>빈 화면에 친 글</p>")
        advanceUntilIdle()
        vm.save()
        advanceUntilIdle()

        // 빈 화면에서 친 글로 원래 일기를 덮어쓰지 않음
        assertEquals(false, vm.state.value.canSave)
        assertTrue(drafts.committed.isEmpty())
    }

    @Test
    fun a_new_entry_opens_blank_when_the_old_draft_cannot_be_read() = runTest(dispatcher) {
        val drafts = FakeDraftRepository().apply { failReads = true }
        val vm = vm(WriteTarget.New(), drafts)
        advanceUntilIdle()

        assertEquals(false, vm.state.value.loading)
        assertEquals(false, vm.state.value.openFailed)
        drafts.failReads = false
        val editor = FakeEditor(vm)
        editor.type("<p>바로 쓴다</p>")
        advanceUntilIdle()
        assertEquals(true, vm.state.value.canSave)
    }

    @Test
    fun a_failed_autosave_keeps_the_text_and_says_so() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        repository.failWrites = true

        val editor = FakeEditor(vm)
        editor.type("<p>날아가면 안 되는 글</p>")
        advanceUntilIdle()

        assertTrue(vm.state.value.saveFailed)
        assertEquals("<p>날아가면 안 되는 글</p>", vm.currentBody())
    }

    @Test
    fun a_later_autosave_writes_what_failed_and_clears_the_notice() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        repository.failWrites = true
        val editor = FakeEditor(vm)
        editor.type("<p>글</p>")
        advanceUntilIdle()

        repository.failWrites = false
        editor.type("<p>글 더</p>")
        advanceUntilIdle()

        assertFalse(vm.state.value.saveFailed)
        assertEquals("<p>글 더</p>", repository.saved.single().bodyHtml)
    }

    @Test
    fun going_to_the_background_with_a_full_disk_stays_quiet() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        val editor = FakeEditor(vm)
        editor.type("<p>글</p>")
        repository.failWrites = true

        vm.onStop()
        advanceUntilIdle()

        assertTrue(vm.state.value.saveFailed)
    }

    @Test
    fun closing_stays_on_the_screen_when_the_draft_cannot_be_kept() = runTest(dispatcher) {
        val vm = vm()
        val events = events(vm)
        val failures = failures(vm)
        advanceUntilIdle()
        val editor = FakeEditor(vm)
        editor.type("<p>글</p>")
        repository.failWrites = true

        vm.close()
        advanceUntilIdle()

        assertTrue(events.isEmpty(), "저장본이 없는데 닫으면 글을 잃는다")
        assertEquals(listOf(WriteFailure.CLOSE), failures)
        assertFalse(vm.state.value.saveFailed, "[저장]을 누르지 않았는데 저장 실패라고 하지 않는다")

        repository.failWrites = false
        vm.close()
        advanceUntilIdle()
        assertEquals(listOf<WriteEvent>(WriteEvent.Closed(keptDraft = true)), events)
    }

    @Test
    fun adding_photos_with_a_full_disk_says_there_is_no_room() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        repository.nextAddResult = AddPhotosResult.NoSpace(0)

        vm.addPhotos(listOf(PickedImage { byteArrayOf(1) }))
        advanceUntilIdle()

        assertEquals(PhotoNotice.NoSpace, vm.state.value.photoNotice)
    }

    /** 까닭을 모르는 실패에 공간 부족이라고 하지 않음 */
    @Test
    fun adding_photos_that_fail_for_an_unknown_reason_does_not_blame_storage() = runTest(dispatcher) {
        val drafts = object : DraftRepository by repository {
            override suspend fun addPhotos(key: DraftKey, picked: List<PickedImage>): AddPhotosResult = error("모르는 실패")
        }
        val vm = testWriteViewModel(WriteTarget.New(), drafts, clock, TimeZone.UTC)
        advanceUntilIdle()

        vm.addPhotos(listOf(PickedImage { byteArrayOf(1) }))
        advanceUntilIdle()

        assertEquals(PhotoNotice.Failed, vm.state.value.photoNotice)
        assertFalse(vm.state.value.saveFailed)
    }

    /** 사진을 붙일 임시 저장본을 쓰지 못하면 저장 실패로 알리고 사진도 못 넣었다고 함 */
    @Test
    fun adding_photos_when_the_draft_cannot_be_written_says_both() = runTest(dispatcher) {
        val vm = vm()
        advanceUntilIdle()
        repository.failWrites = true

        vm.addPhotos(listOf(PickedImage { byteArrayOf(1) }))
        advanceUntilIdle()

        assertEquals(PhotoNotice.Failed, vm.state.value.photoNotice)
        assertTrue(vm.state.value.saveFailed)
    }

    @Test
    fun removing_or_moving_a_photo_that_cannot_be_written_keeps_the_photos() = runTest(dispatcher) {
        val drafts = FakeDraftRepository(editable = mapOf("e1" to draft(DraftKey.Edit("e1"), photo("a"), photo("b"))))
        val vm = vm(WriteTarget.Edit("e1"), drafts)
        advanceUntilIdle()
        val failures = failures(vm)
        drafts.failWrites = true

        vm.removePhoto(vm.state.value.photos[0], 0)
        advanceUntilIdle()

        vm.movePhoto(0, 1)
        advanceUntilIdle()

        assertEquals(listOf(WriteFailure.PHOTO_REMOVE, WriteFailure.PHOTO_MOVE), failures)
        assertFalse(vm.state.value.saveFailed, "저장하던 것이 없어 저장 실패라고 하지 않는다")

        assertEquals(listOf("a", "b"), vm.state.value.photos.map { it.sha256 })
    }

    @Test
    fun a_failed_discard_stays_on_the_screen() = runTest(dispatcher) {
        val vm = vm()
        val events = events(vm)
        val failures = failures(vm)
        advanceUntilIdle()
        val editor = FakeEditor(vm)
        editor.type("<p>글</p>")
        advanceTimeBy(2_000)
        repository.failWrites = true

        vm.discard()
        advanceUntilIdle()

        assertTrue(events.isEmpty())
        assertEquals(listOf(WriteFailure.DISCARD), failures)
        assertFalse(vm.state.value.saveFailed)
    }

    @Test
    fun a_failed_discard_of_the_offered_draft_keeps_the_offer() = runTest(dispatcher) {
        val drafts = FakeDraftRepository(listOf(draft(DraftKey.New())))
        val vm = vm(drafts = drafts)
        advanceUntilIdle()
        assertTrue(vm.state.value.resume != null)
        val failures = failures(vm)
        drafts.failWrites = true

        vm.discardOffered()
        advanceUntilIdle()

        assertTrue(vm.state.value.resume != null, "지우지 못했으면 시트가 그대로 남는다")
        assertEquals(listOf(WriteFailure.DISCARD), failures)
    }

    /** 화면은 옮긴 칸 수만 넘김. 끝을 넘겨 끌면 지금 목록의 맨 끝에 놓임 */
    @Test
    fun dragging_a_photo_past_the_end_puts_it_last() = runTest(dispatcher) {
        val drafts = FakeDraftRepository(editable = mapOf("e1" to draft(DraftKey.Edit("e1"), photo("a"), photo("b"), photo("c"))))
        val vm = vm(WriteTarget.Edit("e1"), drafts)
        advanceUntilIdle()

        vm.movePhoto(0, 5)
        advanceUntilIdle()

        assertEquals(listOf("b", "c", "a"), vm.state.value.photos.map { it.sha256 })
    }

    /** 사진 순서 팁이 알리려던 끌어 옮기기를 이미 했으면 팁을 끝냄 */
    @Test
    fun moving_a_photo_ends_the_reorder_tip() = runTest(dispatcher) {
        val drafts = FakeDraftRepository(editable = mapOf("e1" to draft(DraftKey.Edit("e1"), photo("a"), photo("b"))))
        val tips = FakeContextTips()
        val vm = testWriteViewModel(WriteTarget.Edit("e1"), drafts, clock, TimeZone.UTC, tips = tips)
        advanceUntilIdle()

        vm.movePhoto(0, 1)
        advanceUntilIdle()

        assertEquals(listOf(ContextTip.PHOTO_REORDER), tips.done)
    }
}
