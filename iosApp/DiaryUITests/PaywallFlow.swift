import XCTest

/**
 * Plus 결제 화면과 관리 화면을 보는 실기기 시험
 * 사지 않고 보기만 함. 1개월 칸은 고르기만 하고 결제 버튼은 누르지 않음
 */
final class PaywallFlow: DeviceTestCase {
    func testPaywallAndManage() {
        app.launch()
        if element("건너뛰기").waitForExistence(timeout: 8) { element("건너뛰기").tap() }
        tap("설정")
        sleep(1)
        shot("settings")

        if element("Plus 알아보기").waitForExistence(timeout: 3) {
            tap("Plus 알아보기")
            sleep(3)
            shot("paywall")
            if element("1개월").waitForExistence(timeout: 5) {
                tap("1개월")
                sleep(1)
                shot("paywall-monthly")
            }
            app.swipeUp()
            sleep(1)
            shot("paywall-bottom")
            tapIfExists("닫기")
        } else {
            // Plus 사용자는 관리 화면
            tapContains("Plus")
            sleep(3)
            shot("manage")
            tapIfExists("뒤로 가기")
        }
    }
}
