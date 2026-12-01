package org.sjhstudio.diary.core.model

/** 앱을 연 뒤 일기 전에 지나는 곳 */
enum class WelcomeStep { LETTER, ONBOARDING_UPDATED, ONBOARDING_NEW, DONE }

/**
 * 처음 만날 때 한 번 보이는 팁. [id]가 저장 값
 * [byEvent]는 조건이 아니라 일이 생겨 열리는 팁(옛 설정 이음, 잘린 일기를 여러 번 엶)
 */
enum class ContextTip(val id: String, val byEvent: Boolean = false) {
    /**
     * 돌아보기에서 칸과 기분 막대를 누르면 일기를 모아 볼 수 있다는 안내
     * 예전 "insight_mood"(기분 막대만 알리던 것)를 대신함
     * 이름을 새로 지어 예전 안내를 닫은 사람에게도 한 번 더 보임
     */
    INSIGHT_OPEN("insight_open"),

    /** 일기 목록을 카드나 사진 격자로도 볼 수 있다는 안내. 설정 안에만 있어 모르는 사람이 많음 */
    HOME_LIST_STYLE("home_list_style"),

    /** 사진을 길게 눌러 끌면 순서를 바꿀 수 있다는 안내. 사진이 둘 이상일 때 */
    PHOTO_REORDER("photo_reorder"),

    /** 날씨·장소를 자동으로 넣을 수 있다는 안내. 둘 다 켠 적 없는 사람이 오늘 새 일기를 열 때 */
    AUTO_FILL("auto_fill"),

    /** 3줄에서 잘린 일기를 상세로 여러 번 연 사람에게 목록 전체 보기를 알림 */
    HOME_FULL_PREVIEW("home_full_preview", byEvent = true),

    /** 1.7.4에서 3줄 보기를 껐던 사람에게 전체 보기를 이었다고 알림 */
    HOME_FULL_PREVIEW_KEPT("home_full_preview_kept", byEvent = true)
}

/**
 * 업데이트 뒤 한 번 띄우는 새 기능 안내. [id]가 저장 값
 * 나온 차례대로 두고, 새 안내는 맨 뒤에 더함
 */
enum class FeatureIntro(val id: String) {
    /** 2.3.0 기분 15종과 기분 테마 */
    MOOD_THEMES("mood_themes")
}
