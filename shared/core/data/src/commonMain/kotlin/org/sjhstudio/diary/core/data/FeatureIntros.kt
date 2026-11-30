package org.sjhstudio.diary.core.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.sjhstudio.diary.core.datastore.WelcomeStore
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.MoodTheme
import org.sjhstudio.diary.core.model.quietly

/**
 * 업데이트 뒤 한 번 띄우는 새 기능 안내(스펙 014)
 * 본 안내는 시작 흐름 설정에 남음(백업 제외)
 */
class FeatureIntros(
    private val store: WelcomeStore,
    /** 이번 실행에 편지·온보딩을 지남. 그 바로 뒤에는 띄우지 않고 다음 실행에 띄움 */
    private val walkedThrough: () -> Boolean,
    private val settings: Flow<AppSettings>
) {
    /** 띄울 안내. 안 본 것 중 가장 새것 하나 */
    suspend fun due(): FeatureIntro? {
        if (walkedThrough()) return null
        val seen = store.current().introsSeen
        val now = settings.first()
        val (known, unseen) = FeatureIntro.entries.filter { it.id !in seen }.partition { it.isKnown(now) }
        // 이미 쓰는 기능은 그 안내만 본 것으로 적음. 나중에 되돌려도 다시 알리지 않고, 옛 안내는 남김
        if (known.isNotEmpty()) quietly { store.introsSeen(known.map { it.id }.toSet()) }
        return unseen.lastOrNull()
    }

    /** 그 기능을 쓰기 시작할 때까지 기다림. 띄우기 전에 설정에서 먼저 써 봤으면 안내를 거둠 */
    suspend fun awaitKnown(intro: FeatureIntro) {
        settings.map { intro.isKnown(it) }.first { it }
    }

    /** 안내를 본 것으로 적음. 그보다 옛 안내도 함께 */
    suspend fun shown(intro: FeatureIntro) {
        store.introsSeen(FeatureIntro.entries.take(intro.ordinal + 1).map { it.id }.toSet())
    }
}

/** 이미 그 기능을 쓰고 있어 안내가 필요 없으면 참 */
internal fun FeatureIntro.isKnown(settings: AppSettings): Boolean = when (this) {
    FeatureIntro.MOOD_THEMES -> settings.moodLook.theme != MoodTheme.DEFAULT
}
