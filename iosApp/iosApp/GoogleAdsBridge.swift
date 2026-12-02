import AppTrackingTransparency
import CoreText
import GoogleMobileAds
import UserMessagingPlatform
import Shared
import UIKit

/// 구글 광고(AdMob) 구현. Android AdMobPlayer와 같은 규칙
/// 광고 요청에 일기 내용을 넣지 않음(헌법 II)
final class GoogleAdsBridge: NSObject, IosAdBridge {
    /// 구글 공개 시험 광고 단위. 개발 빌드는 늘 이것만 받음(실제 광고를 눌러 시험하지 않음)
    private enum TestUnit {
        static let native = "ca-app-pub-3940256099942544/3986624511"
        static let interstitial = "ca-app-pub-3940256099942544/4411468910"
        static let rewarded = "ca-app-pub-3940256099942544/1712485313"
    }

    /// 들고 있는 네이티브 광고 수의 끝. 메모리를 많이 써 오래된 것부터 치움
    private static let maxNatives = 5
    private static let nativeLifetime: TimeInterval = 60 * 60
    /// 받은 전면 광고는 1시간이 지나면 띄우지 않음(구글 안내). 조금 앞서 버림
    private static let interstitialFresh: TimeInterval = 55 * 60

    private let nativeUnit: String
    private let interstitialUnit: String
    private let rewardedUnit: String

    private var started = false
    private var interstitial: InterstitialAd?
    private var interstitialAt = Date.distantPast
    private var loadingInterstitial = false
    private var natives: [String: NativeAd] = [:]
    private var nativeOrder: [String] = []
    /// 받은 시각. 구글은 한 시간 넘은 네이티브 광고를 다시 받으라고 함
    private var nativeLoadedAt: [String: Date] = [:]
    /// 치울 때 Kotlin에 알리는 일. 받은 자리마다 하나
    private var nativeDropped: [String: () -> Void] = [:]
    /// 자리마다 마지막으로 그린 뷰. 화면에 붙어 있으면 치우지 않음
    private var nativeViews: [String: WeakView] = [:]
    private var loaders: [String: NativeLoader] = [:]
    private var presenting: FullScreenHandler?
    /// 추적 허용 답을 기다리는 광고 칸. nil이면 묻는 중이 아님
    private var trackingWaiters: [() -> Void]?
    /// 추적 허용 창이 닫히길 기다리는 관찰자
    private var activeObservers: [NSObjectProtocol] = []
    private var activeWaiters: [() -> Void] = []
    /// 광고 동의(UMP). 앱을 켤 때마다 한 번 새로 받음
    private var consentUpdated = false
    private var consentUpdating = false
    private var afterConsentUpdate: [() -> Void] = []
    /// 받아 둔 동의 창. 띄울 때는 Kotlin `ConsentFormGate`가 정함
    private var consentForm: ConsentForm?
    /// 동의 창을 받는 동안 온 요청. nil이면 받는 중이 아님
    private var consentFormWaiters: [(Bool) -> Void]?
    private var consentListener: ((KotlinBoolean, KotlinBoolean) -> Void)?

    override init() {
        #if DEBUG
            nativeUnit = TestUnit.native
            interstitialUnit = TestUnit.interstitial
            rewardedUnit = TestUnit.rewarded
        #else
            // 출시 빌드는 Local.xcconfig의 값. 없으면 광고를 부르지 않음
            let info = Bundle.main.infoDictionary
            nativeUnit = info?["DiaryAdNative"] as? String ?? ""
            interstitialUnit = info?["DiaryAdInterstitial"] as? String ?? ""
            rewardedUnit = info?["DiaryAdRewarded"] as? String ?? ""
        #endif
    }

    /// 광고 단위가 하나라도 있으면 참. 광고마다 받을 때는 자기 단위를 봄
    var available: Bool { !nativeUnit.isEmpty || !interstitialUnit.isEmpty || !rewardedUnit.isEmpty }

    /// 동의 정보를 받고, 광고를 받을 수 있으면 SDK를 한 번 켬. 등급은 첫 요청보다 먼저
    func warmUp() {
        onMain { [self] in
            guard available else { return }
            whenConsentKnown { [self] in
                if ConsentInformation.shared.canRequestAds { start() }
            }
        }
    }

    /// 광고를 볼 사람이 홈에 처음 오면 Kotlin이 부름. 첫 광고를 기다리지 않아 늘 같은 때 뜸(App Store 심사 2.1)
    /// 동의(유럽만)에 아직 답하지 않았으면 묻지 않음. 그때는 광고 자리에서 동의 창 다음에 물음
    func askTracking() {
        onMain { [self] in
            guard available else { return }
            whenConsented { [self] allowed in
                if allowed { askTrackingOnce {} }
            }
        }
    }

    private func start() {
        guard !started else { return }
        started = true
        MobileAds.shared.requestConfiguration.maxAdContentRating = .teen
        MobileAds.shared.start(completionHandler: nil)
    }

    /// 광고를 받을 수 있으면 SDK를 켠 뒤 [then](true)
    /// 동의 창은 여기서 띄우지 않음. 목록 광고 자리가 화면에 있을 때나 보상형을 누를 때 Kotlin이 띄움
    private func whenConsented(_ then: @escaping (Bool) -> Void) {
        whenConsentKnown { [self] in
            let allowed = ConsentInformation.shared.canRequestAds
            if allowed { start() }
            then(allowed)
        }
    }

    /// 앱을 켤 때마다 한 번 동의 정보를 새로 받은 뒤 [then]. 받지 못해도 지난번 답으로 이어 감
    private func whenConsentKnown(_ then: @escaping () -> Void) {
        if consentUpdated { return then() }
        afterConsentUpdate.append(then)
        guard !consentUpdating else { return }
        consentUpdating = true
        ConsentInformation.shared.requestConsentInfoUpdate(with: consentParameters()) { _ in
            DispatchQueue.main.async { [weak self] in
                guard let self else { return }
                consentUpdating = false
                consentUpdated = true
                notifyConsent()
                let works = afterConsentUpdate
                afterConsentUpdate = []
                works.forEach { $0() }
            }
        }
    }

    var consentNeeded: Bool { ConsentInformation.shared.consentStatus == .required }

    func afterConsentKnown(then: @escaping () -> Void) {
        onMain { [self] in whenConsentKnown(then) }
    }

    func prepareConsentForm(onReady: @escaping () -> Void, onFailed: @escaping () -> Void) {
        onMain { [self] in
            // 어느 길로 끝나도 알려 Kotlin 문지기가 받는 중에 머물지 않게
            let done = { (ready: Bool) in ready ? onReady() : onFailed() }
            guard available else { return done(false) }
            if consentForm != nil { return done(true) }
            // 받는 중이면 같은 결과를 함께 받음
            if consentFormWaiters != nil {
                consentFormWaiters?.append(done)
                return
            }
            consentFormWaiters = [done]
            whenConsentKnown { [self] in
                guard consentNeeded, ConsentInformation.shared.formStatus == .available else {
                    return finishConsentForm(nil)
                }
                ConsentForm.load { form, _ in
                    DispatchQueue.main.async { [weak self] in self?.finishConsentForm(form) }
                }
            }
        }
    }

    private func finishConsentForm(_ form: ConsentForm?) {
        consentForm = form
        let waiters = consentFormWaiters ?? []
        consentFormWaiters = nil
        waiters.forEach { $0(form != nil) }
    }

    func presentConsentForm(onClosed: @escaping (KotlinBoolean) -> Void) {
        onMain { [self] in
            guard UIApplication.shared.applicationState == .active, let form = consentForm, let screen = UIApplication.shared.topViewController else {
                return onClosed(false)
            }
            form.present(from: screen) { _ in
                DispatchQueue.main.async { [weak self] in
                    guard let self else { return }
                    consentForm = nil
                    if ConsentInformation.shared.canRequestAds { start() }
                    notifyConsent()
                    onClosed(true)
                }
            }
        }
    }

    /// 광고를 받을 수 있는지와 설정의 "광고 개인정보 설정" 줄이 보이는지 Kotlin에 알림. 등록하면 지금 값부터
    func setConsentListener(listener: @escaping (KotlinBoolean, KotlinBoolean) -> Void) {
        onMain { [self] in
            consentListener = listener
            notifyConsent()
        }
    }

    func showPrivacyChoices() {
        onMain { [self] in
            guard let screen = UIApplication.shared.topViewController else { return }
            ConsentForm.presentPrivacyOptionsForm(from: screen) { _ in
                DispatchQueue.main.async { [weak self] in self?.notifyConsent() }
            }
        }
    }

    private func notifyConsent() {
        let allowed = ConsentInformation.shared.canRequestAds
        let required = ConsentInformation.shared.privacyOptionsRequirementStatus == .required
        consentListener?(KotlinBoolean(bool: allowed), KotlinBoolean(bool: required))
    }

    /// 개발 빌드는 실행 인자 `-DiaryUmpEEA YES`면 유럽에 있는 것처럼 시험. 시뮬레이터는 시험 기기로 따로 등록하지 않아도 됨
    private func consentParameters() -> RequestParameters {
        let parameters = RequestParameters()
        #if DEBUG
            if UserDefaults.standard.bool(forKey: "DiaryUmpEEA") {
                ConsentInformation.shared.reset()
                let debug = DebugSettings()
                debug.geography = .EEA
                parameters.debugSettings = debug
            }
        #endif
        return parameters
    }

    func prepareInterstitial() {
        onMain { [self] in
            guard !interstitialUnit.isEmpty, !loadingInterstitial, !interstitialIsFresh else { return }
            interstitial = nil
            loadingInterstitial = true
            whenConsented { [self] allowed in
                guard allowed else {
                    loadingInterstitial = false
                    return
                }
                InterstitialAd.load(with: interstitialUnit, request: Request()) { [weak self] ad, _ in
                    guard let self else { return }
                    loadingInterstitial = false
                    interstitial = ad
                    if ad != nil { interstitialAt = Date() }
                }
            }
        }
    }

    private var interstitialIsFresh: Bool {
        interstitial != nil && Date().timeIntervalSince(interstitialAt) < Self.interstitialFresh
    }

    /// 앱 시작 때 미리 받아 둔 광고라 추적 허용은 띄우기 직전에 물음. 다음 광고부터 답이 반영됨
    /// 광고를 받아 두지 못했어도 첫 전면 광고 차례에 물음. 창이 늘 같은 때 뜸
    func showInterstitial(onImpression: @escaping () -> Void, onDone: @escaping (KotlinBoolean) -> Void) {
        onMain { [self] in
            guard !interstitialUnit.isEmpty else {
                onDone(false)
                return
            }
            askTrackingOnce { [self] in
                guard interstitialIsFresh, let ad = interstitial, let screen = UIApplication.shared.topViewController else {
                    onDone(false)
                    return
                }
                interstitial = nil
                presenting = FullScreenHandler(ad: ad, onImpression: onImpression) { [weak self] shown in
                    self?.presenting = nil
                    onDone(KotlinBoolean(bool: shown))
                }
                ad.present(from: screen)
            }
        }
    }

    /// 받는 중인 보상 광고 요청. 취소하면 바뀌어 늦게 온 광고를 버림
    private var rewardedRequest = 0
    private var rewarded: RewardedAd?

    func loadRewarded(onLoaded: @escaping (KotlinBoolean) -> Void) {
        onMain { [self] in
            guard !rewardedUnit.isEmpty else {
                onLoaded(false)
                return
            }
            rewardedRequest += 1
            let request = rewardedRequest
            // 동의 창은 Kotlin이 먼저 물음
            whenConsented { [self] allowed in
                guard request == rewardedRequest else { return }
                guard allowed else { return onLoaded(false) }
                askTrackingOnce { [self] in
                    guard request == rewardedRequest else { return }
                    loadRewardedAd(request: request, onLoaded: onLoaded)
                }
            }
        }
    }

    private func loadRewardedAd(request: Int, onLoaded: @escaping (KotlinBoolean) -> Void) {
        RewardedAd.load(with: rewardedUnit, request: Request()) { [weak self] ad, _ in
            // 받는 사이 시트를 닫았으면 버림. 다른 화면 위에 뜨지 않게
            guard let self, request == rewardedRequest else { return }
            rewarded = ad
            onLoaded(KotlinBoolean(bool: ad != nil))
        }
    }

    func cancelRewarded() {
        onMain { [self] in
            rewardedRequest += 1
            rewarded = nil
        }
    }

    func showRewarded(onEarned: @escaping () -> Void, onDone: @escaping () -> Void) {
        onMain { [self] in
            guard let ad = rewarded, let screen = UIApplication.shared.topViewController else {
                onDone()
                return
            }
            rewarded = nil
            presenting = FullScreenHandler(ad: ad, onImpression: {}) { [weak self] _ in
                self?.presenting = nil
                onDone()
            }
            ad.present(from: screen) { onEarned() }
        }
    }

    func loadNative(key: String, onLoaded: @escaping () -> Void, onDropped: @escaping () -> Void) {
        onMain { [self] in
            guard !nativeUnit.isEmpty, natives[key] == nil, loaders[key] == nil else { return }
            let loader = NativeLoader(unit: nativeUnit, screen: UIApplication.shared.topViewController) { [weak self] ad in
                guard let self else { return }
                loaders[key] = nil
                guard let ad else { return }
                keep(key, ad, onDropped: onDropped)
                onLoaded()
            }
            loaders[key] = loader
            // 잠금·온보딩이 끝나고 광고를 볼 사람에게만 옴. 동의(유럽만)를 받은 뒤 추적 허용
            whenConsented { [self] allowed in
                guard allowed else {
                    loaders[key] = nil
                    return
                }
                askTrackingOnce { loader.load() }
            }
        }
    }

    /// 앱 추적 허용(ATT)을 아직 묻지 않았으면 묻고 답을 받은 뒤 [then]. 거절해도 광고는 광고 ID 없이 받음
    /// 목록 광고, 전면 광고, 보상형 광고 중 먼저 보이는 광고 앞에서 한 번
    /// 앱이 앞에 있어야 창이 뜸. Face ID 창이 막 닫히는 중처럼 잠깐 비활성이면 돌아온 뒤 물음
    /// 배경이면 묻지 않고 넘어가 다음 광고 칸에서 다시 봄
    private func askTrackingOnce(then: @escaping () -> Void) {
        guard ATTrackingManager.trackingAuthorizationStatus == .notDetermined else {
            then()
            return
        }
        if UIApplication.shared.applicationState == .inactive {
            whenActive { [weak self] in self?.askTrackingOnce(then: then) }
            return
        }
        guard UIApplication.shared.applicationState == .active else {
            then()
            return
        }
        // 답을 기다리는 동안 온 광고 칸은 같은 요청에 모음. 창은 한 번만
        if trackingWaiters != nil {
            trackingWaiters?.append(then)
            return
        }
        trackingWaiters = [then]
        IosStartupKt.systemPromptStarted()
        ATTrackingManager.requestTrackingAuthorization { [weak self] _ in
            DispatchQueue.main.async {
                IosStartupKt.systemPromptEnded()
                self?.whenActive { self?.releaseTrackingWaiters() }
            }
        }
    }

    private func releaseTrackingWaiters() {
        let waiters = trackingWaiters ?? []
        trackingWaiters = nil
        waiters.forEach { $0() }
    }

    /// 추적 허용 답은 창이 닫혀 앱이 다시 활성이 되기 전에 옴. 그때 띄운 전면 광고는 실패함
    /// 창이 닫히는 순간만 기다림. 배경으로 가면 바로 넘겨 전면 광고는 띄우지 못하고 끝남
    /// 함께 기다리는 일은 모아 두었다가 한꺼번에 함. 관찰자는 한 벌만
    private func whenActive(_ work: @escaping () -> Void) {
        guard UIApplication.shared.applicationState == .inactive else {
            work()
            return
        }
        activeWaiters.append(work)
        guard activeObservers.isEmpty else { return }
        let names = [UIApplication.didBecomeActiveNotification, UIApplication.didEnterBackgroundNotification]
        activeObservers = names.map { name in
            NotificationCenter.default.addObserver(forName: name, object: nil, queue: .main) { [weak self] _ in
                self?.releaseActiveWaiters()
            }
        }
    }

    private func releaseActiveWaiters() {
        activeObservers.forEach(NotificationCenter.default.removeObserver)
        activeObservers = []
        let works = activeWaiters
        activeWaiters = []
        works.forEach { $0() }
    }

    /// 새 광고를 두고 끝을 넘으면 화면에 없는 것 중 가장 오래된 광고를 치움
    /// 치우면 Kotlin에 알려 그 자리가 다시 보일 때 새로 받음
    private func keep(_ key: String, _ ad: NativeAd, onDropped: @escaping () -> Void) {
        natives[key] = ad
        nativeLoadedAt[key] = Date()
        nativeDropped[key] = onDropped
        nativeOrder.append(key)
        // 끝을 넘으면 오래된 것부터 치우되 보이는 카드는 건너뜀. 치우면 카드가 사라졌다 생겨 목록이 튐
        while nativeOrder.count > Self.maxNatives,
              let oldest = nativeOrder.first(where: { nativeViews[$0]?.view?.window == nil && $0 != key }) {
            drop(oldest)
        }
    }

    private func drop(_ key: String) {
        natives[key] = nil
        nativeLoadedAt[key] = nil
        nativeOrder.removeAll { $0 == key }
        nativeViews[key] = nil
        nativeDropped.removeValue(forKey: key)?()
    }

    /// 받기 전이거나 치웠으면 nil
    /// 받은 지 한 시간이 지난 광고는 새로 그릴 때 치움. 보이는 카드는 그대로 두어 목록이 튀지 않게 함
    /// 치운 일은 그리기가 끝난 뒤 알려 Kotlin이 그리는 도중 상태를 바꾸지 않게 함
    func nativeView(key: String, card: Bool, style: IosAdStyle) -> UIView? {
        if let loadedAt = nativeLoadedAt[key], Date().timeIntervalSince(loadedAt) > Self.nativeLifetime {
            DispatchQueue.main.async { [weak self] in self?.drop(key) }
            return nil
        }
        guard let ad = natives[key] else { return nil }
        let view = NativeAdPage(NativeAdFrame(ad: NativeAdCardView(ad: ad, card: card, style: style), style: style), style: style)
        nativeViews[key] = WeakView(view)
        return view
    }

    func prepareFonts(files: [String], done: @escaping () -> Void) {
        onMain { AdFont.prepare(files, done: done) }
    }

    func fittingHeight(view: UIView, width: Double) -> Double {
        let size = view.systemLayoutSizeFitting(
            CGSize(width: width, height: UIView.layoutFittingCompressedSize.height),
            withHorizontalFittingPriority: .required,
            verticalFittingPriority: .fittingSizeLevel
        )
        return Double(ceil(size.height))
    }

    private func onMain(_ work: @escaping () -> Void) {
        if Thread.isMainThread { work() } else { DispatchQueue.main.async(execute: work) }
    }
}

/// 전면·보상형 광고의 열림과 닫힘
/// 닫힐 때까지 광고를 붙잡아 둠. 놓치면 닫힘 알림이 오지 않아 화면이 기다리기만 함
private final class FullScreenHandler: NSObject, FullScreenContentDelegate {
    private let ad: FullScreenPresentingAd
    private let onImpression: () -> Void
    private let onClose: (Bool) -> Void

    init(ad: FullScreenPresentingAd, onImpression: @escaping () -> Void, onClose: @escaping (Bool) -> Void) {
        self.ad = ad
        self.onImpression = onImpression
        self.onClose = onClose
        super.init()
        ad.fullScreenContentDelegate = self
    }

    func adDidRecordImpression(_ ad: FullScreenPresentingAd) { onImpression() }

    func adDidDismissFullScreenContent(_ ad: FullScreenPresentingAd) { onClose(true) }

    func ad(_ ad: FullScreenPresentingAd, didFailToPresentFullScreenContentWithError error: Error) { onClose(false) }
}

/// 네이티브 광고 하나를 받는 동안 붙잡아 둠
private final class NativeLoader: NSObject, NativeAdLoaderDelegate {
    private let loader: AdLoader
    private let done: (NativeAd?) -> Void

    init(unit: String, screen: UIViewController?, done: @escaping (NativeAd?) -> Void) {
        // 영상은 소리 없이 시작(`docs/business.md`)
        let video = VideoOptions()
        video.shouldStartMuted = true
        // 기본 자리는 오른쪽 위라 앱의 ×와 겹침. AdChoices는 가리면 안 되어 오른쪽 아래로
        let choices = NativeAdViewAdOptions()
        choices.preferredAdChoicesPosition = .bottomRightCorner
        loader = AdLoader(adUnitID: unit, rootViewController: screen, adTypes: [.native], options: [video, choices])
        self.done = done
        super.init()
        loader.delegate = self
    }

    func load() { loader.load(Request()) }

    func adLoader(_ adLoader: AdLoader, didReceive nativeAd: NativeAd) { done(nativeAd) }

    func adLoader(_ adLoader: AdLoader, didFailToReceiveAdWithError error: Error) { done(nil) }
}

/// 둥근 면 바깥을 화면 바탕으로 칠함. 그대로 두면 뷰 뒤 시스템 바탕(다크는 검정)이 모서리에 비침
private final class NativeAdPage: UIView {
    init(_ frame: NativeAdFrame, style: IosAdStyle) {
        super.init(frame: .zero)
        backgroundColor = UIColor(argb: style.page)
        frame.translatesAutoresizingMaskIntoConstraints = false
        addSubview(frame)
        NSLayoutConstraint.activate([
            frame.topAnchor.constraint(equalTo: topAnchor),
            frame.leadingAnchor.constraint(equalTo: leadingAnchor),
            frame.trailingAnchor.constraint(equalTo: trailingAnchor),
            frame.bottomAnchor.constraint(equalTo: bottomAnchor)
        ])
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { nil }
}

/// 둥근 면. 광고 뷰를 안쪽 8에 두고 오른쪽은 앱의 × 자리(48)만큼 비움
/// 광고 뷰가 × 밑까지 오면 앱 콘텐츠가 광고를 덮음(AdMob 네이티브 정책)
/// SDK가 광고 뷰 구석에 넣는 AdChoices가 모서리 곡선에 잘리지 않음(AdMob 정책: 잘 보여야 함)
private final class NativeAdFrame: UIView {
    static let inset: CGFloat = 8
    static let closeColumn: CGFloat = 48

    init(ad: NativeAdCardView, style: IosAdStyle) {
        super.init(frame: .zero)
        backgroundColor = UIColor(argb: style.surface)
        layer.cornerRadius = CGFloat(style.corner)
        clipsToBounds = true
        ad.translatesAutoresizingMaskIntoConstraints = false
        addSubview(ad)
        NSLayoutConstraint.activate([
            ad.topAnchor.constraint(equalTo: topAnchor, constant: Self.inset),
            ad.leadingAnchor.constraint(equalTo: leadingAnchor, constant: Self.inset),
            ad.trailingAnchor.constraint(equalTo: trailingAnchor, constant: -Self.closeColumn),
            ad.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -Self.inset)
        ])
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { nil }
}

/// Android NativeAdCard와 같은 꼴: 면 안쪽 16(면 8 + 광고 뷰 8), 오른쪽 여백은 광고 뷰 밖의 × 자리
/// 글자는 앱 글꼴과 글자 단계, 행동 버튼은 앱의 작은 연보라 버튼 모양
private final class NativeAdCardView: NativeAdView {
    private enum Size {
        static let padding: CGFloat = 8
        static let gap: CGFloat = 12
        // 영상 광고는 그림 자리가 가로세로 120 이상이어야 들어옴(AdMob 네이티브 정책)
        static let media: CGFloat = 120
        static let mediaCorner: CGFloat = 12
        // 얇은 줄의 광고 아이콘(1:1). 없는 광고는 글만
        static let icon: CGFloat = 40
        static let iconCorner: CGFloat = 8
        // SDK가 오른쪽 아래에 얹는 AdChoices 자리. 행동 버튼이 그 밑에 깔리지 않음
        static let adChoices: CGFloat = 20
        static let actionHeight: CGFloat = 32
        static let actionPadding: CGFloat = 12
        static let actionCorner: CGFloat = 8
    }

    init(ad: NativeAd, card: Bool, style: IosAdStyle) {
        super.init(frame: .zero)

        // bodyStrong 15/22 SemiBold. AdMob이 제목 앞부분을 자르지 말라고 해 두 줄까지 둠
        let headline = Self.label(AdFont.make(style.semiBoldFont, 15, .semibold), lineHeight: 22, color: UIColor(argb: style.title))
        headline.numberOfLines = 2
        headline.lineBreakMode = .byTruncatingTail
        headline.text = ad.headline
        // caption 13/18. 일기 줄의 시각·날씨처럼 보조 글자
        let mark = Self.label(AdFont.make(style.regularFont, 13, .regular), lineHeight: 18, color: UIColor(argb: style.body))
        mark.text = style.label
        let titles = UIStackView(arrangedSubviews: [headline, mark])
        titles.axis = .vertical
        titles.alignment = .leading

        let action = ad.callToAction.map { Self.actionButton($0, style: style) }

        let content: UIView
        if card {
            let media = MediaView()
            media.contentMode = .scaleAspectFit
            media.mediaContent = ad.mediaContent
            media.backgroundColor = UIColor(argb: style.mediaFill)
            media.layer.cornerRadius = Size.mediaCorner
            media.clipsToBounds = true
            media.translatesAutoresizingMaskIntoConstraints = false
            NSLayoutConstraint.activate([
                media.widthAnchor.constraint(equalToConstant: Size.media),
                media.heightAnchor.constraint(equalToConstant: Size.media)
            ])
            mediaView = media
            // 제목과 "광고"는 위에, 행동 버튼은 그림 아래 끝선에 맞춤
            let column = UIView()
            titles.translatesAutoresizingMaskIntoConstraints = false
            column.addSubview(titles)
            var constraints = [
                titles.topAnchor.constraint(equalTo: column.topAnchor),
                titles.leadingAnchor.constraint(equalTo: column.leadingAnchor),
                titles.trailingAnchor.constraint(lessThanOrEqualTo: column.trailingAnchor),
                column.heightAnchor.constraint(greaterThanOrEqualToConstant: Size.media)
            ]
            if let action {
                action.translatesAutoresizingMaskIntoConstraints = false
                column.addSubview(action)
                constraints += [
                    action.topAnchor.constraint(greaterThanOrEqualTo: titles.bottomAnchor, constant: Size.padding),
                    action.leadingAnchor.constraint(equalTo: column.leadingAnchor),
                    action.bottomAnchor.constraint(equalTo: column.bottomAnchor)
                ]
            } else {
                constraints.append(titles.bottomAnchor.constraint(lessThanOrEqualTo: column.bottomAnchor))
            }
            NSLayoutConstraint.activate(constraints)
            let row = UIStackView(arrangedSubviews: [media, column])
            row.axis = .horizontal
            row.alignment = .top
            row.spacing = Size.gap
            content = row
        } else {
            // 얇은 줄: 아이콘, 제목과 "광고", 행동 버튼을 세로 가운데로
            var items: [UIView] = []
            if let image = ad.icon?.image {
                let icon = UIImageView(image: image)
                icon.contentMode = .scaleAspectFill
                icon.layer.cornerRadius = Size.iconCorner
                icon.clipsToBounds = true
                icon.translatesAutoresizingMaskIntoConstraints = false
                NSLayoutConstraint.activate([
                    icon.widthAnchor.constraint(equalToConstant: Size.icon),
                    icon.heightAnchor.constraint(equalToConstant: Size.icon)
                ])
                iconView = icon
                items.append(icon)
            }
            items.append(titles)
            titles.setContentHuggingPriority(.defaultLow, for: .horizontal)
            titles.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
            if let action { items.append(action) }
            let row = UIStackView(arrangedSubviews: items)
            row.axis = .horizontal
            row.alignment = .center
            row.spacing = Size.gap
            row.isLayoutMarginsRelativeArrangement = true
            row.directionalLayoutMargins = NSDirectionalEdgeInsets(top: 0, leading: 0, bottom: 0, trailing: Size.adChoices)
            content = row
        }
        content.translatesAutoresizingMaskIntoConstraints = false
        addSubview(content)
        NSLayoutConstraint.activate([
            content.topAnchor.constraint(equalTo: topAnchor, constant: Size.padding),
            content.leadingAnchor.constraint(equalTo: leadingAnchor, constant: Size.padding),
            content.trailingAnchor.constraint(equalTo: trailingAnchor),
            content.bottomAnchor.constraint(equalTo: bottomAnchor, constant: -Size.padding)
        ])
        headlineView = headline
        callToActionView = action
        nativeAd = ad
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) { nil }

    /// captionStrong 13/18 Medium, `accentText` 글자에 `selected` 면
    /// 눌림은 AdMob이 세야 해서 버튼 부품이 아니라 모양만 맞춘 뷰(구글 안내: 행동 뷰는 사용자 입력을 받지 않음)
    private static func actionButton(_ text: String, style: IosAdStyle) -> UIView {
        let label = Self.label(AdFont.make(style.mediumFont, 13, .medium), lineHeight: 18, color: UIColor(argb: style.action))
        label.text = text
        let box = UIView()
        box.backgroundColor = UIColor(argb: style.actionFill)
        box.layer.cornerRadius = Size.actionCorner
        box.isUserInteractionEnabled = false
        label.translatesAutoresizingMaskIntoConstraints = false
        box.addSubview(label)
        // 높이 32. 큰 글자로 글이 넘칠 때만 늘어남. 카드에서 남는 높이를 받아 늘어나지 않게 함
        let preferred = box.heightAnchor.constraint(equalToConstant: Size.actionHeight)
        preferred.priority = .defaultHigh
        NSLayoutConstraint.activate([
            label.leadingAnchor.constraint(equalTo: box.leadingAnchor, constant: Size.actionPadding),
            label.trailingAnchor.constraint(equalTo: box.trailingAnchor, constant: -Size.actionPadding),
            label.centerYAnchor.constraint(equalTo: box.centerYAnchor),
            label.topAnchor.constraint(greaterThanOrEqualTo: box.topAnchor),
            box.heightAnchor.constraint(greaterThanOrEqualToConstant: Size.actionHeight),
            preferred
        ])
        box.setContentHuggingPriority(.required, for: .vertical)
        box.setContentHuggingPriority(.required, for: .horizontal)
        box.setContentCompressionResistancePriority(.required, for: .horizontal)
        return box
    }

    /// 기기 글자 크기를 따름(Android sp와 같음). 줄 높이도 같은 비율로 늘림
    private static func label(_ font: UIFont, lineHeight: CGFloat, color: UIColor) -> UILabel {
        let label = UILabel()
        let metrics = UIFontMetrics(forTextStyle: .body)
        label.font = metrics.scaledFont(for: font)
        label.adjustsFontForContentSizeCategory = true
        label.textColor = color
        let height = metrics.scaledValue(for: lineHeight)
        label.heightAnchor.constraint(greaterThanOrEqualToConstant: height).isActive = true
        return label
    }
}

/// 앱과 같은 글꼴. 앱에 넣은 글꼴은 번들의 Compose 리소스에서, 받은 글꼴은 그 경로에서 읽음
/// 굵기가 하나뿐인 글꼴은 그 글꼴 그대로. 파일을 읽지 못하면 시스템 글꼴
/// 파일 읽기와 등록은 뒤에서 미리 하고, 카드는 준비된 이름만 씀
private enum AdFont {
    /// 파일별 글꼴 이름. 화면 스레드에서만 다룸
    private static var names: [String: String] = [:]
    private static let queue = DispatchQueue(label: "org.sjhstudio.diary.ad-font", qos: .userInitiated)
    /// 번들 글꼴 목록. 뒤 큐에서만 읽음
    private static let bundled: [String: URL] = {
        guard let root = Bundle.main.resourceURL?.appendingPathComponent("compose-resources"),
              let files = FileManager.default.enumerator(at: root, includingPropertiesForKeys: nil)
        else { return [:] }
        var found: [String: URL] = [:]
        for case let url as URL in files where url.path.contains("/font/") {
            found[url.lastPathComponent] = url
        }
        return found
    }()

    /// 모르는 파일만 뒤에서 읽고 등록한 뒤 화면 스레드에서 [done]
    static func prepare(_ files: [String], done: @escaping () -> Void) {
        let missing = files.filter { names[$0] == nil }
        guard !missing.isEmpty else { return done() }
        queue.async {
            var found: [String: String] = [:]
            for file in missing {
                found[file] = register(file)
            }
            DispatchQueue.main.async {
                names.merge(found) { known, _ in known }
                done()
            }
        }
    }

    static func make(_ file: String?, _ size: CGFloat, _ weight: UIFont.Weight) -> UIFont {
        guard let file, let name = names[file], let font = UIFont(name: name, size: size) else {
            return .systemFont(ofSize: size, weight: weight)
        }
        return font
    }

    private static func register(_ file: String) -> String? {
        let url = file.hasPrefix("/") ? URL(fileURLWithPath: file) : bundled[file]
        guard let url,
              let descriptors = CTFontManagerCreateFontDescriptorsFromURL(url as CFURL) as? [CTFontDescriptor],
              let first = descriptors.first,
              let name = CTFontDescriptorCopyAttribute(first, kCTFontNameAttribute) as? String
        else { return nil }
        // 이미 등록된 파일이면 실패를 돌려주지만 이름으로 쓸 수 있음
        CTFontManagerRegisterFontsForURL(url as CFURL, .process, nil)
        return name
    }
}

private extension UIColor {
    convenience init(argb: Int64) {
        let value = UInt32(truncatingIfNeeded: argb)
        self.init(
            red: CGFloat((value >> 16) & 0xFF) / 255,
            green: CGFloat((value >> 8) & 0xFF) / 255,
            blue: CGFloat(value & 0xFF) / 255,
            alpha: CGFloat((value >> 24) & 0xFF) / 255
        )
    }
}

/// 그린 광고 뷰를 붙잡지 않고 가리킴
private final class WeakView {
    weak var view: UIView?
    init(_ view: UIView) { self.view = view }
}
