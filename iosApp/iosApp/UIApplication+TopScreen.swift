import UIKit

extension UIApplication {
    /// 앞에 나와 있는 창 장면. 배경이거나 비활성이면 nil
    var foregroundScene: UIWindowScene? {
        connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .first { $0.activationState == .foregroundActive }
    }

    /// 앞 장면 키 창의 맨 위 화면. 시트가 떠 있으면 그 위
    var topViewController: UIViewController? {
        var top = foregroundScene?.keyWindow?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }
}
