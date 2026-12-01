package org.sjhstudio.diary.benchmarks

import android.graphics.Rect
import android.os.SystemClock
import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Direction
import androidx.test.uiautomator.Until
import java.util.regex.Pattern
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 앱의 Baseline Profile 생성
 * 잠금이 없고 편지·온보딩을 넘긴 앱에서 돌아 켜면 바로 홈 탭이 뜸
 * 홈 목록 넘기기에 일기가 필요해 1.7.4 견본을 이전한 Android 14 이상 기기에서 돎(release-prep 스킬)
 * Android 13 이하는 컴파일 초기화가 앱을 다시 깔아 일기가 지워짐
 *
 * 시작 프로필(앱을 켤 때 읽는 클래스를 첫 dex에 모음)에는 탭이 뜰 때까지만 넣음
 * 다른 화면까지 넣으면 첫 dex가 커져 오히려 시작이 느려짐(오발있과 같음)
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun startupToTabs() = rule.collect(packageName = PACKAGE_NAME, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        waitForTabs()
    }

    @Test
    fun settingsScreens() = rule.collect(packageName = PACKAGE_NAME) {
        pressHome()
        startActivityAndWait()
        waitForTabs()
        open(SETTINGS_TAB)
        visit(MOOD_THEME_ROW)
        visit(TEXT_SIZE_ROW)
        visit(THEME_ROW)
        open(CALENDAR_TAB)
        open(HOME_TAB)
    }

    /**
     * 처음 보는 일기 줄을 그리는 코드가 해석 실행되지 않게 홈 목록을 끝까지 넘김
     * 이어서 가장 많이 누르는 일기 상세를 열고 닫음
     */
    @Test
    fun homeListAndDetail() = rule.collect(packageName = PACKAGE_NAME) {
        pressHome()
        startActivityAndWait()
        waitForTabs()
        // 태블릿은 오른쪽 상세 칸도 스크롤되어 가장 긴 칸을 목록으로 봄
        val list = checkNotNull(device.wait(Until.findObjects(By.scrollable(true)), TIMEOUT)?.maxByOrNull { it.visibleBounds.height() }) {
            "목록을 찾지 못했다"
        }
        // 가장자리에서 시작하면 시스템 뒤로 가기 몸짓이 됨
        list.setGestureMargin(device.displayWidth / GESTURE_MARGIN_DIVISOR)
        repeat(FLINGS) { list.fling(Direction.DOWN) }
        repeat(FLINGS) { list.fling(Direction.UP) }
        checkNotNull(device.wait(Until.findObject(By.textContains(SAMPLE_ENTRY)), TIMEOUT)) { "견본 일기를 찾지 못했다" }.click()
        check(device.wait(Until.hasObject(By.desc(DETAIL_EDIT)), TIMEOUT)) { "상세가 열리지 않았다" }
        device.waitForIdle()
        // 넓은 화면은 목록 옆 칸에 열려 탭이 남음
        if (!device.hasObject(By.text(CALENDAR_TAB))) {
            device.pressBack()
            waitForTabs()
        }
    }

    /**
     * 가장 자주 여는 화면이라 첫 열기의 편집기 코드 해석 실행을 피하려고 담음
     * 쓰기 화면을 열고 글을 넣고 기분 시트(폰)를 연 뒤 글을 비우고 닫음
     * 글이 남은 채 닫으면 임시 저장본이 회차마다 쌓여 다음 측정(WriteOpenBenchmark)이 쓰던 글 시트에 막힘
     */
    @Test
    fun writeEntry() = rule.collect(packageName = PACKAGE_NAME) {
        pressHome()
        startActivityAndWait()
        waitForTabs()
        checkNotNull(device.wait(Until.findObject(By.desc(WRITE_BUTTON)), TIMEOUT)) { "쓰기 버튼을 찾지 못했다" }.click()
        device.wait(Until.findObject(By.text(NEW_ENTRY)), SHEET_TIMEOUT)?.click()
        val editor = checkNotNull(device.wait(Until.findObject(By.clazz(EDIT_TEXT)), TIMEOUT)) { "편집기를 찾지 못했다" }
        // 누르지 않고 글만 넣어 키보드를 띄우지 않음. 떠 있으면 뒤로 가기가 키보드만 닫아 시트가 남음
        editor.text = SAMPLE_TEXT
        device.waitForIdle()
        // 넓은 화면은 기분이 오른쪽 칸에 늘 보여 시트가 없음
        if (!device.hasObject(By.text(GOOD_MOOD))) {
            open(MOOD_CHIP)
            // 시트가 뜨기 전에 뒤로 가기를 누르면 쓰기 화면이 닫힘
            check(device.wait(Until.hasObject(By.text(GOOD_MOOD)), TIMEOUT)) { "기분 시트가 뜨지 않았다" }
            device.pressBack()
            check(device.wait(Until.gone(By.text(GOOD_MOOD)), TIMEOUT)) { "기분 시트가 닫히지 않았다" }
        }
        checkNotNull(device.wait(Until.findObject(By.clazz(EDIT_TEXT)), TIMEOUT)) { "편집기를 찾지 못했다" }.text = ""
        device.waitForIdle()
        checkNotNull(device.wait(Until.findObject(By.desc(CLOSE)), TIMEOUT)) { "닫기를 찾지 못했다" }.click()
        waitForTabs()
    }

    /** 달을 처음 넘길 때 달력 칸 그리기가 해석 실행되지 않게 좌우로 넘김 */
    @Test
    fun calendarMonths() = rule.collect(packageName = PACKAGE_NAME) {
        pressHome()
        startActivityAndWait()
        waitForTabs()
        open(CALENDAR_TAB)
        // 첫 화면 다음 프레임에 양옆 달을 붙이며 달력 노드가 새로 생겨, 잡은 노드가 사라지면 다시 찾고 자리만 씀
        fun calendarArea(): Rect? = device.findObject(By.scrollable(true))?.let { runCatching { it.visibleBounds }.getOrNull() }
        var found: Rect? = null
        check(waitUntil { calendarArea().also { found = it } != null }) { "달력을 찾지 못했다" }
        val area = checkNotNull(found)
        val margin = area.width() / GESTURE_MARGIN_DIVISOR
        fun swipeMonth(from: Int, to: Int) {
            device.swipe(from, area.centerY(), to, area.centerY(), MONTH_SWIPE_STEPS)
            device.waitForIdle()
        }
        repeat(MONTH_SWIPES) { swipeMonth(area.right - margin, area.left + margin) }
        repeat(MONTH_SWIPES) { swipeMonth(area.left + margin, area.right - margin) }
        open(HOME_TAB)
    }

    /** 검색 화면을 열고 글을 넣어 결과 목록까지 그림 */
    @Test
    fun searchEntries() = rule.collect(packageName = PACKAGE_NAME) {
        pressHome()
        startActivityAndWait()
        waitForTabs()
        checkNotNull(device.wait(Until.findObject(By.desc(SEARCH_BUTTON)), TIMEOUT)) { "검색 버튼을 찾지 못했다" }.click()
        val field = checkNotNull(device.wait(Until.findObject(By.clazz(EDIT_TEXT)), TIMEOUT)) { "검색 칸을 찾지 못했다" }
        field.text = SEARCH_TEXT
        device.waitForIdle()
        // 키보드가 떠 있으면 첫 뒤로 가기는 키보드만 닫음
        repeat(BACK_PRESSES) {
            if (device.hasObject(By.text(CALENDAR_TAB))) return@repeat
            device.pressBack()
            device.waitForIdle()
        }
        waitForTabs()
    }

    private fun MacrobenchmarkScope.waitForTabs() {
        check(device.wait(Until.hasObject(By.text(CALENDAR_TAB)), TIMEOUT)) { "탭이 뜨지 않았다" }
    }

    /**
     * 설정 줄을 눌러 들어갔다가 뒤로 나옴
     * 넓은 화면은 탭이 남아 "글꼴" 줄로 설정 목록인지 판단
     * 화면이 바뀌기 전에 뒤로 가기를 누르면 앱이 닫힘
     */
    private fun MacrobenchmarkScope.visit(row: Pattern) {
        open(row)
        check(waitUntil { opened(row) }) { "$row 화면으로 넘어가지 않았다" }
        device.pressBack()
        check(waitUntil { !opened(row) && device.hasObject(By.text(SETTINGS_LIST_ANCHOR)) }) { "$row 에서 설정으로 돌아오지 않았다" }
    }

    // 폰은 목록이 사라지고, 넓은 화면은 목록 옆 칸에 그 줄 이름이 제목으로 하나 더 뜸
    private fun MacrobenchmarkScope.opened(row: Pattern): Boolean =
        !device.hasObject(By.text(SETTINGS_LIST_ANCHOR)) || device.findObjects(By.text(row)).size > 1

    private fun waitUntil(condition: () -> Boolean): Boolean {
        val end = SystemClock.uptimeMillis() + TIMEOUT
        while (SystemClock.uptimeMillis() < end) {
            if (condition()) return true
            SystemClock.sleep(POLL_MILLIS)
        }
        return condition()
    }

    private fun MacrobenchmarkScope.open(text: Pattern) {
        val node = checkNotNull(device.wait(Until.findObject(By.text(text)), TIMEOUT)) { "$text 를 찾지 못했다" }
        node.click()
        device.waitForIdle()
    }

    private companion object {
        const val PACKAGE_NAME = "org.sjhstudio.diary"
        const val TIMEOUT = 10_000L
        const val POLL_MILLIS = 100L
        const val FLINGS = 10
        const val MONTH_SWIPES = 3
        const val MONTH_SWIPE_STEPS = 20
        const val BACK_PRESSES = 3
        const val SEARCH_TEXT = "한강"
        const val GESTURE_MARGIN_DIVISOR = 5

        // 쓰던 글 시트는 없을 수도 있어 짧게 기다림
        const val SHEET_TIMEOUT = 2_000L
        const val EDIT_TEXT = "android.widget.EditText"
        const val SAMPLE_TEXT = "오늘은 한강까지 걸었다.\n바람이 차가워졌는데 그래서 더 좋았다."

        // 기기 언어가 무엇이든 찾도록 세 언어 이름을 다 둔다(shared/app·feature/settings 문자열 리소스와 같다).
        val HOME_TAB: Pattern = Pattern.compile("홈|Home|ホーム")
        val CALENDAR_TAB: Pattern = Pattern.compile("달력|Calendar|カレンダー")
        val SETTINGS_TAB: Pattern = Pattern.compile("설정|Settings|設定")
        val TEXT_SIZE_ROW: Pattern = Pattern.compile("본문 글자 크기|Diary text size|本文の文字サイズ")

        // 줄 화면들에는 없는 설정 목록 줄
        val SETTINGS_LIST_ANCHOR: Pattern = Pattern.compile("글꼴|Font|フォント")
        val THEME_ROW: Pattern = Pattern.compile("테마|Theme|テーマ")

        // 기분 얼굴을 한꺼번에 그리는 화면
        val MOOD_THEME_ROW: Pattern = Pattern.compile("기분 테마|Mood theme|気分テーマ")

        // shared/app write_new, feature/write write_new_entry·write_mood·write_close와 같음
        val WRITE_BUTTON: Pattern = Pattern.compile("일기 쓰기|New entry|日記を書く")
        val NEW_ENTRY: Pattern = Pattern.compile("새로 쓰기|New entry|新しく書く")
        val MOOD_CHIP: Pattern = Pattern.compile("기분|Mood|気分")
        val GOOD_MOOD: Pattern = Pattern.compile("좋음|Good|良い")
        val CLOSE: Pattern = Pattern.compile("닫기|Close|閉じる")

        // 1.7.4 견본(scripts/legacy/seed.sh) 일기마다 든 글
        const val SAMPLE_ENTRY = "한강까지"

        // feature/home detail_edit와 같음
        val DETAIL_EDIT: Pattern = Pattern.compile("수정하기|Edit|編集")

        // feature/home home_search와 같음
        val SEARCH_BUTTON: Pattern = Pattern.compile("검색|Search|検索")
    }
}
