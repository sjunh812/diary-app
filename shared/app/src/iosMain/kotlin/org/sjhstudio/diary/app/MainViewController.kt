package org.sjhstudio.diary.app

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import org.koin.mp.KoinPlatform
import org.sjhstudio.diary.app.lock.DismissPresentedOnLock
import platform.UIKit.UIViewController

// iosApp의 ContentView가 이 화면을 띄움
// Swift에서 화면처럼 읽히게 대문자로 시작하는 KMP 관례
@Suppress("ktlint:standard:function-naming")
fun MainViewController(): UIViewController {
    // 결제·글꼴 받기·광고 준비는 화면이 열릴 때만. 백그라운드 작업으로 깬 앱은 하지 않음
    KoinPlatform.getKoin().get<Startup>().open()
    return ComposeUIViewController(
        // 화면이 키보드 높이를 직접 비움
        // 기본값이면 화면 전체가 한 번 더 밀려 글이 상태 표시줄 뒤로 올라가고 도구 줄이 키보드에서 떨어짐
        configure = { onFocusBehavior = OnFocusBehavior.DoNothing }
    ) {
        DismissPresentedOnLock()
        DiaryApp()
    }
}
