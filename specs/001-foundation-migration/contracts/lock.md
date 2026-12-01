# 잠금 계약

구현은 `shared/core/data`(저장소), `shared/core/platform`(키, 인증), `shared/app`(관문), `shared/feature/lock`(화면)에 둔다. 대역은 `shared/core/testing`.

```kotlin
class Pin                                              // ASCII 숫자 정확히 4자리(Pin.of), 글자 배열로 들고 쓰고 나면 clear()

interface LockRepository {
    val settings: Flow<LockSettings>                   // enabled, pinMac, pinSalt, biometricEnabled, relockAfter, failedAttempts, retryAfter
    suspend fun needsNewPin(): Boolean                 // 켜졌는데 확인값이나 기기 키가 없음
    suspend fun setPin(pin: Pin)                       // 새 salt, 확인값 저장, enabled = true, 틀린 횟수 0
    suspend fun verify(pin: Pin, now: Instant): VerifyResult
    suspend fun disable(current: Pin, now: Instant): VerifyResult   // 맞을 때만 끔
    suspend fun turnOffWithoutPin(): Boolean           // 키가 정말 없어졌을 때만 끔(폰에 화면 잠금이 없을 때)
    suspend fun setBiometric(enabled: Boolean)
    suspend fun setRelockAfter(value: RelockAfter)
}

sealed interface VerifyResult {
    data object Ok : VerifyResult
    data class Wrong(val remainingBeforeWait: Int) : VerifyResult
    data class Waiting(val until: Instant) : VerifyResult
    data object KeyMissing : VerifyResult              // 키가 없거나 쓸 수 없어 확인할 수 없음 → 폰 화면 잠금 흐름
    data object NotSaved : VerifyResult                // 맞았지만 잠금을 끈 것을 적지 못함. 잠금은 켜져 있다
}

interface PinKeyStore {                                // Android Keystore HMAC, iOS 키체인
    fun ensureKey(alias: String)
    fun hasKey(alias: String): Boolean                 // 키 저장소를 읽지 못하면 예외. 없다는 말과 구별한다
    fun mac(alias: String, data: ByteArray): ByteArray?   // 키가 없거나 쓸 수 없으면 null
}

interface DeviceAuthenticator {
    suspend fun biometricStatus(): BiometricStatus     // Available, NoneEnrolled, NotAllowed, LockedOut, Unavailable
    suspend fun authenticateBiometric(): AuthResult    // 열기용: 생체만
    suspend fun isDeviceSecure(): Boolean              // 폰에 화면 잠금이 있는가
    suspend fun authenticateDeviceOwner(): AuthResult  // 분실용: 생체 또는 폰 PIN·패턴·암호
}

class LockController(/* LockRepository, 앱 범위, 단조 시계 */) {
    val state: StateFlow<LockState>                    // Starting, Unlocked, Locked, NeedsNewPin
    fun onColdStart(initial: LockSettings)
    fun watchForeground()                              // 프로세스가 끝날 때까지 듣는다. 화면이 사라져도 그만 듣지 않는다
    fun onBackground()
    fun onForeground()
    fun onUnlocked()
    fun onKeyMissing()
    fun onKeepLocked()                                 // 잠금을 끄지 못했다. 열지 않고 잠금 화면으로 돌아간다
    suspend fun <T> withoutRelock(block: suspend () -> T): T   // 폰 잠금 확인으로 앱이 잠시 뒤로 가는 동안
}
```

## 규칙

- 확인값은 `HMAC-SHA256(key, salt ‖ PIN의 ASCII 바이트)`이고 상수 시간으로 비교한다. PIN은 메모리에서도 쓰고 나면 바로 버린다(문자 배열을 0으로).
- 틀리면 `failed_attempts`를 올린다. 5번째에 `retry_after = now + 30초`, 그 사이 `verify`는 `Waiting`. 맞으면 0으로.
  기다림을 시작할 때 횟수를 0으로 돌려, 기다림이 끝나면 다시 다섯 번을 준다. 기기 시각을 뒤로 돌려도 기다림은 30초를 넘지 않는다(2026-11-02).
- 잠금 화면: 4칸 점, 숫자판, 생체 버튼(켜져 있고 쓸 수 있을 때), "비밀번호를 잊어버렸어요". 열 때 생체 인증이 켜져 있으면 바로 띄운다.
  취소·실패·생체 잠김이면 숫자판이 그대로 남는다.
- 생체 인증을 켰는데 지금 쓸 수 없으면 생체 설정을 끄지 않고 잠금 설정에 까닭과 할 일을 보인다. 설정 앱에 다녀오면 다시 확인한다(2026-11-16).
  - `NoneEnrolled`(생체 정보나 기기 화면 잠금이 없음): "설정 앱에서 생체 인증을 등록하면 쓸 수 있어요."
  - `NotAllowed`(iOS에서 이 앱의 Face ID를 끔): "설정 앱에서 이 앱의 Face ID 사용을 허용해 주세요."
  - `LockedOut`(여러 번 틀려 잠김): "여러 번 틀려 생체 인증이 잠겼어요. 기기 암호로 잠금을 풀면 다시 쓸 수 있어요."
  - `Unavailable`(센서가 없거나 잠시 못 씀): "지금은 이 기기에서 생체 인증을 쓸 수 없어요."
- 다시 잠그기는 앱 전체가 뒤로 갈 때만 잰다(Android `ProcessLifecycleOwner`, iOS 백그라운드 알림). 화면 돌리기로 화면이 다시 만들어지거나
  생체 인증 창이 뜰 때는 재지 않는다. 폰 잠금 확인처럼 다른 화면을 다녀오는 동안은 `withoutRelock`으로 재지 않는다(2026-11-02).
- 앱이 뒤로 가는 알림은 프로세스와 함께 듣는다. Android 11까지는 맨 앞 화면에서 뒤로 가면 화면이 먼저 사라지고 프로세스는 남아서, 화면이 살아 있는 동안만 들으면 다시 잠기지 않는다(2026-11-07).
- 다시 잠그기: `onBackground`에서 단조 시각을 적고 `onForeground`에서 `relock_after`(`immediately` 0, `one_minute` 60초, `five_minutes` 300초)가 지났으면 잠근다.
  `cold_start`는 `onColdStart`에서만 잠근다. 모든 값에서 프로세스 새로 시작은 잠근다.
- 비밀번호를 잊어버렸어요: `isDeviceSecure()`가 참이면 `authenticateDeviceOwner()` 성공 뒤 새 비밀번호 두 번 입력 → `setPin`. 거짓이면
  "휴대폰에 화면 잠금이 없어요. 화면 잠금이 없으면 비밀번호를 다시 정할 수 없어요"와 백업 안내(스펙 003)를 보인다.
- 키 없음(`KeyMissing`, 레거시 비밀번호가 잘못된 모양): 잠금 화면 대신 바로 폰 화면 잠금 확인 → 새 비밀번호. 폰에 화면 잠금이 없으면 잠금을 끄고 알린다.
  잠금을 끄는 것은 키가 정말 없어졌을 때뿐이다. 키가 있는데 잠깐 못 쓰거나 끈 것을 적지 못하면 앱을 열지 않고 잠금 화면에 남아 안내한다(2026-11-07).
- 새 비밀번호를 저장하지 못하면(기기 키를 못 만듦, 공간 없음) 앱을 열지 않고 안내한 뒤 처음부터 다시 받는다(2026-11-07).
- 공간이 꽉 차 틀린 횟수를 파일에 못 적으면 메모리에 들고 있다가 다음에 함께 적는다. 앱이 떠 있는 동안 횟수 제한은 그대로이고, 맞는 비밀번호로는 앱을 열 수 있다. 공간을 비우려면 앱을 열어야 해서다(2026-11-07).
- 잠금 파일(`lock.preferences_pb`)이 깨졌거나 읽히지 않으면 잠금을 끄지 않고 "키 없음"으로 읽어 위 흐름으로 보낸다. 깨진 파일 때문에 잠금이
  풀리는 일이 없게 한다(헌법 II, 2026-11-01 `LockStore`).
- 비밀번호 정하기 화면은 "휴대폰 잠금을 아는 사람도 이 방법으로 일기를 열 수 있어요"를 보인다(FR-019).
- 잠금을 끄거나 비밀번호를 바꾸려면 지금 비밀번호를 넣는다(잊었으면 위 흐름).
- 최근 앱 가림(FR-018): 잠금이 켜져 있을 때만. Android 13 이상 `setRecentsScreenshotEnabled(false)`, 7~12 `onPause` `FLAG_SECURE` 켬·`onResume` 끔,
  iOS 비활성 때 가림 창(앱이 띄운 권한 창에 답하는 동안의 비활성은 덮지 않고, 배경으로 가면 늘 덮음). 잠금이 꺼져 있으면 아무것도 하지 않는다.
- 사용 통계에는 `lock_enabled`(참·거짓), `relock_after` 값, 잠금 화면 결과(`ok`·`wrong`·`waiting`)만 보낸다. PIN과 횟수 외 값은 없다.
