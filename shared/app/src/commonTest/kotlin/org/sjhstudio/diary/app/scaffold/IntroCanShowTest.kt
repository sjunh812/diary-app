package org.sjhstudio.diary.app.scaffold

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.sjhstudio.diary.core.model.UpdateNotice

// 새 기능 안내는 홈이 비었을 때만
class IntroCanShowTest {
    @Test
    fun it_shows_on_a_clear_home() {
        assertTrue(introCanShow(homeInFront = true, otherSheet = false, top = HomeTop.Empty))
        assertTrue(introCanShow(homeInFront = true, otherSheet = false, top = HomeTop.Feedback))
        assertTrue(introCanShow(true, false, HomeTop.Update(UpdateNotice.Available(required = false, note = null))))
    }

    @Test
    fun it_waits_when_anything_else_is_in_front() {
        assertFalse(introCanShow(homeInFront = false, otherSheet = false, top = HomeTop.Empty))
        assertFalse(introCanShow(homeInFront = true, otherSheet = true, top = HomeTop.Empty))
        // 맨 위 카드를 읽는 중이거나 다음 카드를 기다리면 꼭 필요한 업데이트인지 모름
        assertFalse(introCanShow(homeInFront = true, otherSheet = false, top = HomeTop.Reading))
        assertFalse(introCanShow(homeInFront = true, otherSheet = false, top = HomeTop.Waiting))
    }

    @Test
    fun a_required_update_comes_first() {
        assertFalse(introCanShow(true, false, HomeTop.Update(UpdateNotice.Available(required = true, note = null))))
        assertFalse(introCanShow(true, false, HomeTop.Update(UpdateNotice.Downloaded(required = true))))
    }
}
