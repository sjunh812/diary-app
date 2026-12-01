package org.sjhstudio.diary.feature.home

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

// 사진 크게 보기의 크기와 위치
class PhotoZoomTest {
    private val screen = Size(400f, 800f)
    private val center = Offset(200f, 400f)

    /** 가로로 긴 사진. 화면에 맞추면 폭 400, 높이 200 */
    private fun landscape() = PhotoZoom(Size(2000f, 1000f)).apply { container = screen }

    @Test
    fun a_photo_starts_at_its_own_size() {
        val zoom = landscape()

        assertFalse(zoom.zoomed)
        assertEquals(Offset.Zero, zoom.offset)
    }

    @Test
    fun a_pan_stops_at_the_edge_of_the_photo() {
        val zoom = landscape()
        zoom.transform(2f, Offset.Zero, center)

        zoom.transform(1f, Offset(5000f, 0f), center)

        // 두 배면 폭 800이라 양쪽으로 200씩 움직일 수 있음
        assertEquals(200f, zoom.offset.x)
    }

    @Test
    fun a_photo_shorter_than_the_screen_stays_centered() {
        val zoom = landscape()
        zoom.transform(2f, Offset.Zero, center)

        zoom.transform(1f, Offset(0f, 5000f), center)

        // 두 배여도 높이 400이라 화면보다 작음
        assertEquals(0f, zoom.offset.y)
    }

    @Test
    fun a_photo_of_unknown_size_is_treated_as_filling_the_screen() {
        val zoom = PhotoZoom(null).apply { container = screen }
        zoom.transform(2f, Offset.Zero, center)

        zoom.transform(1f, Offset(5000f, 5000f), center)

        assertEquals(Offset(200f, 400f), zoom.offset)
    }

    @Test
    fun it_never_grows_past_the_limit_or_shrinks_below_its_own_size() {
        val zoom = landscape()

        zoom.transform(100f, Offset.Zero, center)
        assertEquals(MAX_ZOOM, zoom.scale)

        zoom.transform(0.001f, Offset.Zero, center)
        assertEquals(1f, zoom.scale)
        assertEquals(Offset.Zero, zoom.offset)
    }

    /** 손가락 사이 지점이 제자리에 남음 */
    @Test
    fun pinching_keeps_the_point_between_the_fingers_in_place() {
        val zoom = PhotoZoom(null).apply { container = screen }
        val fingers = Offset(300f, 500f)

        zoom.transform(2f, Offset.Zero, fingers)

        // 가운데에서 (100, 100) 떨어진 곳이 두 배로 밀려나지 않게 반대로 옮김
        assertEquals(Offset(-100f, -100f), zoom.offset)
    }

    @Test
    fun double_tap_zooms_in_around_the_tap_and_back_out() {
        val zoom = PhotoZoom(null).apply { container = screen }

        val (scale, offset) = zoom.doubleTapTarget(Offset(300f, 400f))
        zoom.snapTo(scale, offset)
        assertEquals(DOUBLE_TAP_ZOOM, zoom.scale)
        assertTrue(zoom.offset.x < 0f)

        val (back, origin) = zoom.doubleTapTarget(Offset(300f, 400f))
        zoom.snapTo(back, origin)
        assertEquals(1f, zoom.scale)
        assertEquals(Offset.Zero, zoom.offset)
    }

    /** 살짝 커진 채로 남으면 넘기기가 막힘 */
    @Test
    fun letting_go_just_above_its_own_size_settles_back() {
        val zoom = landscape()
        zoom.transform(1.03f, Offset.Zero, center)

        zoom.settle()

        assertFalse(zoom.zoomed)
        assertEquals(Offset.Zero, zoom.offset)
    }

    @Test
    fun letting_go_well_above_its_own_size_stays() {
        val zoom = landscape()
        zoom.transform(1.5f, Offset.Zero, center)

        zoom.settle()

        assertTrue(zoom.zoomed)
    }

    /** 처음에는 칸 크기로 풂 */
    @Test
    fun a_photo_is_decoded_at_the_size_of_its_box() {
        assertEquals(IntSize(400, 800), landscape().decodeSize)
    }

    @Test
    fun nothing_is_decoded_before_the_box_is_measured() {
        assertEquals(null, PhotoZoom(Size(2000f, 1000f)).decodeSize)
    }

    /** 키우는 동안에는 그대로, 손을 뗀 배율만큼 크게 다시 풂 */
    @Test
    fun letting_go_after_zooming_decodes_at_the_zoomed_size() {
        val zoom = landscape()
        zoom.transform(2f, Offset.Zero, center)
        assertEquals(IntSize(400, 800), zoom.decodeSize)

        zoom.settle()

        assertEquals(IntSize(800, 1600), zoom.decodeSize)
    }

    @Test
    fun letting_go_just_above_its_own_size_decodes_at_the_box_size() {
        val zoom = landscape()
        zoom.transform(2f, Offset.Zero, center)
        zoom.settle()
        zoom.transform(0.515f, Offset.Zero, center)

        zoom.settle()

        assertEquals(IntSize(400, 800), zoom.decodeSize)
    }

    /** 배율을 1·2·4배 단계로 묶어 손을 뗄 때마다 다른 크기로 다시 풀지 않음 */
    @Test
    fun zoom_levels_are_grouped_so_the_same_decode_is_reused() {
        val zoom = landscape()
        zoom.transform(3.2f, Offset.Zero, center)
        zoom.settle()
        val first = zoom.decodeSize
        zoom.transform(3.7f / 3.2f, Offset.Zero, center)
        zoom.settle()

        assertEquals(IntSize(1600, 3200), first)
        assertEquals(first, zoom.decodeSize)
    }

    /** 큰 칸에서 끝까지 키워도 사진의 긴 변은 상한까지만 풂(옮겨 온 큰 원본 사진의 메모리) */
    @Test
    fun the_long_side_of_the_photo_is_capped_when_zoomed_on_a_large_box() {
        val zoom = PhotoZoom(Size(2000f, 1000f)).apply { container = Size(1600f, 2400f) }
        zoom.transform(4f, Offset.Zero, Offset(800f, 1200f))
        zoom.settle()

        // 칸에 맞춘 사진은 6400×3200이라 0.64배로 줄인 상자. Coil이 그 안에 4096×2048로 풂
        assertEquals(IntSize(4096, 6144), zoom.decodeSize)
    }

    /** 세로 폰의 가로 사진은 2배와 4배에서 더 크게 풀어 키운 만큼 선명 */
    @Test
    fun a_landscape_photo_on_a_portrait_phone_gets_sharper_at_each_level() {
        val zoom = PhotoZoom(Size(4000f, 3000f)).apply { container = Size(1080f, 2400f) }
        zoom.transform(2f, Offset.Zero, Offset(540f, 1200f))
        zoom.settle()
        // 상자 안에서 사진은 2160×1620
        assertEquals(IntSize(2160, 4800), zoom.decodeSize)

        zoom.transform(2f, Offset.Zero, Offset(540f, 1200f))
        zoom.settle()
        // 사진 긴 변이 4096이 되게 줄인 상자. 사진은 4096×3072
        assertEquals(IntSize(4096, 9102), zoom.decodeSize)
    }

    /** 예전 앱에서 원본째 옮긴 사진은 회전 전 크기가 적혀 있어도 칸 크기로 풀어 흐리지 않음 */
    @Test
    fun a_photo_with_its_recorded_size_swapped_is_still_decoded_at_the_box_size() {
        val zoom = PhotoZoom(Size(1920f, 1080f)).apply { container = Size(1080f, 2400f) }

        assertEquals(IntSize(1080, 2400), zoom.decodeSize)
    }
}
