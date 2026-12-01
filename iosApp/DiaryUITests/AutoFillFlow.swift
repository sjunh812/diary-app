import XCTest

/**
 * 날씨·장소 자동 입력 화면을 보는 실기기 시험
 * 설정을 바꾸지 않고 보기만 함. 새 일기는 저장하지 않고 닫음
 */
final class AutoFillFlow: DeviceTestCase {
    func testAutoFillScreens() {
        app.launch()
        sleep(2)

        tap("설정")
        sleep(1)
        tap("편의 기능")
        sleep(1)
        shot("convenience")
        tapIfExists("뒤로 가기")
        sleep(1)

        tap("홈")
        sleep(1)
        tap("일기 쓰기")
        // 자동 입력이 켜져 있으면 받을 때까지 기다림
        sleep(5)
        shot("write")
        tapContains("날씨")
        sleep(1)
        shot("weather-sheet")
        app.swipeDown()
        sleep(1)
        tap("닫기")
        tapIfExists("버리기")
        sleep(1)
        shot("home")
    }
}
