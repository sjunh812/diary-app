package org.sjhstudio.diary.app

import kotlinx.coroutines.runBlocking
import org.koin.mp.KoinPlatform
import org.sjhstudio.diary.core.datastore.WelcomeStore
import platform.Foundation.NSUserDefaults

private const val INTRO_ARGUMENT = "diaryShowIntro"

/**
 * 개발 빌드에서만 본 새 기능 안내를 지워 업데이트 뒤처럼 다시 띄움
 * 실행 인자 `-diaryShowIntro YES`. Android 개발자 모드 "초기화 > 새 기능 안내"와 같음
 * 이미 그 기능을 쓰고 있으면(기분 테마가 기본이 아님) 안내는 여전히 뜨지 않음
 */
internal fun applyDebugIntro() {
    if (!NSUserDefaults.standardUserDefaults.boolForKey(INTRO_ARGUMENT)) return
    // 안내를 고르는 시작 단계보다 먼저 지워야 해서 기다림. 개발 빌드만이라 잠깐 막아도 됨
    runBlocking { KoinPlatform.getKoin().get<WelcomeStore>().clearIntrosSeen() }
}
