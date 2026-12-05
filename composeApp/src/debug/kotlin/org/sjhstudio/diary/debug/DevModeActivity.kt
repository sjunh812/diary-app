package org.sjhstudio.diary.debug

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import java.io.File
import kotlin.time.Clock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.get
import org.sjhstudio.diary.core.data.PlanRepository
import org.sjhstudio.diary.core.data.SettingsRepository
import org.sjhstudio.diary.core.database.DiaryDatabase
import org.sjhstudio.diary.core.datastore.AdStore
import org.sjhstudio.diary.core.datastore.SettingsStore
import org.sjhstudio.diary.core.datastore.WelcomeStore
import org.sjhstudio.diary.core.designsystem.component.DiaryBottomSheet
import org.sjhstudio.diary.core.designsystem.component.DiarySettingsHeader
import org.sjhstudio.diary.core.designsystem.component.DiarySettingsRow
import org.sjhstudio.diary.core.designsystem.component.DiarySheetChoiceRow
import org.sjhstudio.diary.core.designsystem.component.DiaryTopBar
import org.sjhstudio.diary.core.designsystem.theme.DiaryTheme
import org.sjhstudio.diary.core.model.AppSettings
import org.sjhstudio.diary.core.model.FeatureIntro
import org.sjhstudio.diary.core.model.Plan
import org.sjhstudio.diary.core.model.ReminderText
import org.sjhstudio.diary.core.model.ThemeChoice
import org.sjhstudio.diary.core.model.ThemeMode
import org.sjhstudio.diary.core.platform.AppFiles
import org.sjhstudio.diary.core.platform.BackupAlertPoster
import org.sjhstudio.diary.core.ui.rememberThemeBrand
import org.sjhstudio.diary.feature.welcome.title
import org.sjhstudio.diary.helper.AlarmReceiver
import org.sjhstudio.diary.helper.StreakReminderReceiver

/**
 * 개발자 모드. 설정 맨 아래 줄로 들어오고 출시 빌드에는 없음
 * 앱과 같은 화면 모드를 따라 기기 설정과 달라도 앱과 같게 보임
 * 개발자만 보는 화면이라 문구를 리소스에 두지 않음
 */
class DevModeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // adb로 --ez crash true를 넘기면 비정상 종료 보고가 콘솔에 닿는지 시험
        if (intent.getBooleanExtra(EXTRA_CRASH, false)) crash()
        // adb로 --es notify reminder|reminder_written|streak|backup을 넘기면 실제 알림을 띄우고 닫음. 알림으로 열 때 화면이 쌓이는지 시험
        intent.getStringExtra(EXTRA_NOTIFY)?.let {
            notify(it)
            finish()
            return
        }
        val plans = get<PlanRepository>() as DevPlanRepository
        val updates = get<DevStoreUpdates>()
        val appSettings = get<SettingsRepository>().settings
        setContent {
            val settings by appSettings.collectAsStateWithLifecycle(AppSettings())
            val plan by plans.plan.collectAsStateWithLifecycle()
            val dark =
                when (settings.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
            DiaryTheme(darkTheme = dark, brand = rememberThemeBrand(settings.theme, customAllowed = plan.customTheme)) {
                Column(Modifier.fillMaxSize().background(DiaryTheme.colors.canvas).systemBarsPadding()) {
                    DiaryTopBar("개발자 모드", onBack = ::finish)
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                        StateSection(plans, updates)
                        ResetSection()
                        ScreenSection()
                        TestSection()
                    }
                }
            }
        }
    }

    /** 앱이 그 상태인 것처럼 보이게. 앱으로 돌아가면 바뀜 */
    @Composable
    private fun StateSection(plans: DevPlanRepository, updates: DevStoreUpdates) {
        val plan by plans.plan.collectAsStateWithLifecycle()
        val update by updates.mode.collectAsStateWithLifecycle()
        DiarySettingsHeader("상태")
        ChoiceRow("요금제", Plan.entries, plan, Plan::label, summary = { null }, onSelect = plans::choose)
        ChoiceRow("새 버전", DevUpdate.entries, update, DevUpdate::label, DevUpdate::summary, updates::choose)
    }

    /** 한 번만 뜨는 것을 다시 띄우거나 처음 상태로 되돌림 */
    @Composable
    private fun ResetSection() {
        val ads = get<AdStore>()
        val settings = get<SettingsStore>()
        DiarySettingsHeader("초기화", gapAbove = true)
        DiarySettingsRow(
            "전면 광고",
            onClick = { runAndTell("전면 광고를 다시 볼 수 있어요.") { ads.interstitialShown("") } },
            description = "오늘 본 기록을 지워서 다시 볼 수 있어요."
        )
        DiarySettingsRow(
            "보상 광고",
            onClick = { runAndTell("광고 없는 시간을 끝냈어요.") { ads.rewardUntil(Clock.System.now()) } },
            description = "광고 없는 24시간을 바로 끝내요."
        )
        DiarySettingsRow(
            "새 기능 안내",
            onClick = { runAndTell("다음에 앱을 열면 새 기능 안내가 떠요.") { get<WelcomeStore>().clearIntrosSeen() } },
            description = "본 기록을 지워서 업데이트 뒤처럼 다시 떠요."
        )
        DiarySettingsRow(
            "테마 색",
            onClick = { runAndTell("라벤더로 되돌렸어요.") { settings.update { it.copy(theme = ThemeChoice()) } } },
            description = "라벤더로 되돌리고 직접 고른 색을 지워요."
        )
    }

    @Composable
    private fun ScreenSection() {
        DiarySettingsHeader("화면", gapAbove = true)
        SCREENS.forEach { (name, screen) -> DiarySettingsRow(name, onClick = { open(screen) }) }
        FeatureIntroRow()
    }

    /** 지금까지 낸 새 기능 안내를 골라 띄움. 안내를 더하면 목록에 저절로 들어옴 */
    @Composable
    private fun FeatureIntroRow() {
        var showing by rememberSaveable { mutableStateOf(false) }
        DiarySettingsRow("새 기능 안내", onClick = { showing = true }, value = "${FeatureIntro.entries.size}개")
        if (showing) {
            DiaryBottomSheet(onDismiss = { showing = false }, title = "새 기능 안내") {
                Column(Modifier.fillMaxWidth()) {
                    FeatureIntro.entries.reversed().forEach { intro ->
                        DiarySheetChoiceRow(intro.title(), selected = false, onClick = {
                            showing = false
                            open(ScreenCatalogActivity.FEATURE_INTRO) { putExtra(ScreenCatalogActivity.EXTRA_INTRO, intro.id) }
                        })
                    }
                }
            }
        }
    }

    @Composable
    private fun TestSection() {
        DiarySettingsHeader("시험", gapAbove = true)
        DiarySettingsRow(
            "일기 1만 편 넣기",
            onClick = {
                // 몇십 초 걸려 시작했다는 것부터 알림
                toast("일기 1만 편을 넣고 있어요.")
                lifecycleScope.launch {
                    val added = withContext(Dispatchers.IO) { writeSample(get<DiaryDatabase>(), File(get<AppFiles>().mediaDirectory)) }
                    toast(if (added) "일기 1만 편을 넣었어요." else "이미 넣어 둔 일기가 있어요.")
                }
            },
            description = "서식 있는 일기와 긴 일기, 사진 5천 장을 섞어 넣어요."
        )
        DiarySettingsRow("비정상 종료", onClick = ::crash, description = "앱을 일부러 꺼서 Crashlytics 보고를 시험해요.")
    }

    private fun runAndTell(done: String, work: suspend () -> Unit) {
        lifecycleScope.launch {
            work()
            toast(done)
        }
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    private fun open(screen: String, extras: Intent.() -> Unit = {}) {
        startActivity(Intent(this, ScreenCatalogActivity::class.java).putExtra(ScreenCatalogActivity.EXTRA_SCREEN, screen).apply(extras))
    }

    private fun notify(kind: String) {
        when (kind) {
            "reminder" -> AlarmReceiver().showReminder(this, written = false)
            "reminder_written" -> AlarmReceiver().showReminder(this, written = true)
            "streak" -> StreakReminderReceiver().show(this, ReminderText("🔥 오늘 쓰면 3일째예요", "작심삼일 고비, 오늘만 넘기면 돼요."))
            "backup" -> BackupAlertPoster(this, "백업").show("백업 알림 시험", "누르면 앱이 열려요")
        }
    }

    private fun crash() {
        window.decorView.post { error("Crashlytics 시험") }
    }

    private companion object {
        const val EXTRA_CRASH = "crash"
        const val EXTRA_NOTIFY = "notify"
        val SCREENS =
            listOf(
                "편지 봉투" to "letter",
                "편지 다시 읽기" to "full_letter",
                "업데이트한 사람의 온보딩" to "onboarding_updated",
                "새로 설치한 사람의 온보딩" to "onboarding_new",
                "기록 이전 결과" to "migration_report"
            )
    }
}

private val Plan.label: String
    get() = when (this) {
        Plan.FREE -> "무료"
        Plan.AD_FREE -> "광고 제거"
        Plan.PLUS -> "Plus"
    }

/** 지금 값과 설명을 한 줄에 두고, 누르면 시트에서 고름 */
@Composable
private fun <T> ChoiceRow(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    summary: (T) -> String?,
    onSelect: (T) -> Unit
) {
    var open by rememberSaveable { mutableStateOf(false) }
    DiarySettingsRow(title, onClick = { open = true }, value = label(selected), description = summary(selected))
    if (open) {
        DiaryBottomSheet(onDismiss = { open = false }, title = title, description = "앱으로 돌아가면 바뀌어요.") {
            Column(Modifier.fillMaxWidth()) {
                options.forEach { option ->
                    DiarySheetChoiceRow(label(option), option == selected, onClick = {
                        onSelect(option)
                        open = false
                    }, description = summary(option))
                }
            }
        }
    }
}
