import Shared
import SwiftUI
import UIKit

// 잠금이 켜져 있으면 앱 비활성 때(앱 전환기, 알림 센터, Face ID 창) 화면을 덮어 일기를 가림
// 앱이 띄운 권한 창에 답하는 동안은 덮지 않아 깜빡이지 않음(배경으로 가면 덮음)
// 잠금이 꺼져 있으면 덮지 않음
// 공유 시트처럼 앱 위에 띄운 화면까지 덮도록 맨 위 창으로 덮음
struct PrivacyCover: ViewModifier {
    @Environment(\.scenePhase) private var scenePhase

    func body(content: Content) -> some View {
        content.onChange(of: scenePhase) { _, phase in
            if phase == .active {
                // 완전히 돌아온 뒤에 걷음. 돌아오는 중(비활성)에 걷으면 잠금 화면을 그리기 전 일기가 한 프레임 비침
                CoverWindow.shared.hide()
            } else if IosStartupKt.isPrivacyCoverNeeded(background: phase == .background) {
                CoverWindow.shared.show()
            }
        }
    }
}

/// 앱 창들 위에 뜨는 가림막 창
@MainActor
private final class CoverWindow {
    static let shared = CoverWindow()
    private var window: UIWindow?

    func show() {
        // 장면이 하나뿐인 앱이라 첫 장면을 덮음
        guard window == nil,
              let scene = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene }).first
        else { return }
        let cover = UIWindow(windowScene: scene)
        cover.windowLevel = .alert + 1
        // 따로 띄운 창이라 앱이 고른 화면 모드를 물려받지 못함. 시스템과 다르면 다른 색이 번쩍임
        cover.overrideUserInterfaceStyle = scene.windows.first { $0.windowLevel == .normal }?.overrideUserInterfaceStyle ?? .unspecified
        let screen = UIViewController()
        // 시작 화면과 같은 바탕(라이트·다크)
        screen.view.backgroundColor = UIColor(named: "LaunchBackground")
        cover.rootViewController = screen
        cover.isHidden = false
        window = cover
    }

    func hide() {
        window?.isHidden = true
        window = nil
    }
}

extension View {
    func privacyCover() -> some View { modifier(PrivacyCover()) }
}
