package org.sjhstudio.diary.feature.write

/**
 * 편집기 흉내. 화면처럼 글자를 칠 때 바뀜만 알리고, 화면 모델이 쓰기 직전에 HTML을 꺼냄
 * HTML을 꺼낸 횟수 계산
 */
internal class FakeEditor(private val vm: WriteViewModel) {
    var text = ""
    var reads = 0

    init {
        vm.attachEditor {
            reads++
            text
        }
    }

    fun type(html: String, hasText: Boolean = true) {
        text = html
        vm.onEditorChanged(hasText)
    }
}
