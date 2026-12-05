package org.sjhstudio.diary.core.ui.streak

/** 공유 이미지 비율. 세로/가로 */
enum class ShareRatio(val heightPerWidth: Float) {
    /** 9:16, 인스타그램 스토리 1080×1920 */
    Story(STORY_HEIGHT / STORY_WIDTH),

    /** 1:1, 피드 */
    Square(1f)
}

private const val STORY_WIDTH = 9f
private const val STORY_HEIGHT = 16f
