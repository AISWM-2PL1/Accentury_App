import java.io.File
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

/*
 * 계측·크래시 플러그인은 google-services.json이 있을 때만 건다 (KAN-33).
 *
 * **없는 것이 정상 상태다.** [kakaoNativeAppKey]·[releaseSigning]과 같은 판단이다 - 콘솔 프로젝트가
 * 생기기 전의 로컬 빌드와 PR CI도 그대로 돌아야 한다. 다만 저 둘과 갈리는 지점이 있다: 카카오 키와
 * 키스토어는 빈 값을 코드가 받아 넘길 수 있지만, 이 두 플러그인은 설정 파일이 없으면 **설정 단계에서
 * 빌드를 죽인다.** 값이 아니라 플러그인 적용 자체를 조건에 거는 이유가 그것이다.
 *
 * 의존성(BoM·analytics·crashlytics)은 조건 없이 넣는다. 설정이 없으면 FirebaseApp이 초기화되지
 * 않을 뿐이고, 그 사실은 EventSink.create가 한 곳에서 판정해 Logcat sink로 내려간다
 * (analytics/FirebaseEventSink.kt). 의존성까지 조건부로 하면 설정 유무에 따라 컴파일되는 소스가
 * 갈려서, 설정이 없는 CI가 검증한 코드와 스토어로 나가는 코드가 달라진다.
 *
 * google-services.json은 커밋 대상이다 - 카카오 키와 갈리는 지점이다. 저 값은 우리 앱 키로 남이
 * 카카오 API를 두드릴 수 있지만, 이 파일의 앱 id·API 키는 패키지명과 서명 지문에 묶여 있어 다른
 * 앱이 가져다 쓸 수 없다. 콘솔에서 받아 app/에 넣고 커밋하면 이 분기가 켜진다.
 */
val firebaseConfig = file("google-services.json")
if (firebaseConfig.exists()) {
    apply(plugin = libs.plugins.google.services.get().pluginId)
    apply(plugin = libs.plugins.firebase.crashlytics.get().pluginId)
}

/**
 * 가짜 마이크 asset 이름. `-PfakeMic=` 프로퍼티가 우선이고, 없으면 local.properties(gitignore 대상)의
 * `fakeMic=`을 본다 - Android Studio의 Run 버튼은 gradle 프로퍼티를 넘길 수 없어서다. 둘 다 없으면 "".
 */
fun fakeMicAsset(): String {
    (project.findProperty("fakeMic") as String?)?.let { return it }
    val local = rootProject.file("local.properties")
    if (!local.exists()) return ""
    val props = Properties()
    local.inputStream().use { props.load(it) }
    return props.getProperty("fakeMic") ?: ""
}

/**
 * 카카오 네이티브 앱 키 (KAN-30). `-PkakaoNativeAppKey=` → 환경변수 `KAKAO_NATIVE_APP_KEY` →
 * local.properties의 `kakaoNativeAppKey=` 순으로 본다. 셋 다 없으면 "".
 *
 * 환경변수 단계가 [fakeMicAsset]에 없고 여기에만 있는 이유: 이 값은 CI가 시크릿 저장소에서
 * 주입하는 값이고, gradle 프로퍼티로 넘기면 CI 로그의 명령줄에 그대로 남는다.
 *
 * **빈 값이 정상 상태다.** 키가 없으면 앱은 카카오 SDK를 초기화하지 않고 공유가 OS 공유 시트로만
 * 간다 (AccenturyApplication, ResultSharer) - 키를 모르는 로컬·CI 빌드도 빌드되고 동작해야 해서다.
 * 키 자체는 APK에 박히는 값이라 비밀은 아니지만, 레포에 넣으면 우리 앱 키로 다른 앱이 카카오 API를
 * 두드릴 수 있어(도메인·해시 등록으로 막는 것은 로그인 쪽이다) 커밋 대상에서 뺀다.
 * 로컬 예시: local.properties에 `kakaoNativeAppKey=0123456789abcdef...` (gitignore 대상).
 */
fun kakaoNativeAppKey(): String {
    (project.findProperty("kakaoNativeAppKey") as String?)?.let { return it }
    System.getenv("KAKAO_NATIVE_APP_KEY")?.let { return it }
    val local = rootProject.file("local.properties")
    if (!local.exists()) return ""
    val props = Properties()
    local.inputStream().use { props.load(it) }
    return props.getProperty("kakaoNativeAppKey") ?: ""
}

/**
 * 디버그 빌드가 열 웹·API 출처 오버라이드 (실기기 확인용, KAN-30). `-PwebUrl=` → local.properties의
 * `webUrl=` 순. 없으면 에뮬레이터 기본값(10.0.2.2)으로 두 값이 각각 갈린다.
 *
 * 실기기는 10.0.2.2를 모른다. 대신 `cloudflared tunnel --url http://localhost:5173`의 HTTPS 주소를
 * 여기에 주면 WebView가 그 주소를 열고, 네이티브의 세션·업로드 호출도 **같은 출처**로 나간다 -
 * Vite dev 서버가 `/v0`를 8080으로 프록시하므로(web/vite.config.ts) 배포와 같은 단일 출처 구성이다
 * (webview-layer.md §12.7). 예: `./gradlew :app:installDebug -PwebUrl=https://xxx.trycloudflare.com`
 */
fun debugWebUrlOverride(): String? {
    (project.findProperty("webUrl") as String?)?.takeIf { it.isNotBlank() }?.let { return it.trimEnd('/') }
    val local = rootProject.file("local.properties")
    if (!local.exists()) return null
    val props = Properties()
    local.inputStream().use { props.load(it) }
    return props.getProperty("webUrl")?.takeIf { it.isNotBlank() }?.trimEnd('/')
}

/**
 * 릴리스 서명 재료 (KAN-163). 환경변수 → local.properties 순으로 본다.
 *
 *   환경변수  RELEASE_KEYSTORE_PATH / RELEASE_KEYSTORE_PASSWORD / RELEASE_KEY_ALIAS / RELEASE_KEY_PASSWORD
 *   local     releaseKeystorePath  / releaseKeystorePassword  / releaseKeyAlias  / releaseKeyPassword
 *
 * [kakaoNativeAppKey]와 달리 **gradle 프로퍼티(-P) 단계가 없다.** 명령줄로 넘긴 값은 CI 로그의
 * 실행 명령에 그대로 남고 같은 머신의 다른 프로세스도 `ps`로 읽는다. 카카오 키는 어차피 APK에
 * 박히는 값이라 그 위험이 크지 않았지만 키스토어 비밀번호는 유출되면 서명 키 자체를 잃는 값이라
 * 명령줄로 받는 경로를 아예 만들지 않는다. CI는 환경변수로, 사람은 local.properties로만 준다.
 *
 * **없는 것이 정상 상태다.** 경로가 없으면 null을 돌려주고 릴리스 빌드는 서명 없이 나간다
 * (`app-release-unsigned.apk`) - 시크릿을 모르는 로컬 확인과 PR CI의 릴리스 컴파일도 그대로
 * 돌아가야 해서다. [kakaoNativeAppKey]의 "빈 값이 정상"과 같은 판단이다.
 *
 * 다만 **반쯤 설정된 상태는 실패시킨다.** 경로는 줬는데 파일이 없거나 비밀번호·alias가 비었으면
 * 설정 단계에서 죽인다. 이 경우 조용히 미서명 APK를 뱉으면 릴리스 파이프라인이 "빌드 성공"으로
 * 보고한 산출물이 스토어에 올릴 수 없는 파일이 되고, 그 사실은 업로드 단계까지 가서야 드러난다.
 */
data class ReleaseSigning(
    val storeFile: File,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
)

fun releaseSigning(): ReleaseSigning? {
    val local = Properties()
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        localFile.inputStream().use { local.load(it) }
    }
    // 빈 문자열은 "주지 않은 것"으로 본다. CI에서 시크릿이 등록되지 않은 채 워크플로가 돌면
    // 환경변수가 ""로 들어오는데, 그걸 값으로 받으면 아래 파일 존재 검사에서 엉뚱한 메시지가 난다.
    fun value(env: String, localKey: String): String? =
        System.getenv(env)?.takeIf { it.isNotBlank() }
            ?: local.getProperty(localKey)?.takeIf { it.isNotBlank() }

    val path = value("RELEASE_KEYSTORE_PATH", "releaseKeystorePath") ?: return null

    // 절대 경로를 권장한다. CI가 시크릿(base64)을 풀어 놓는 위치는 레포 밖 임시 디렉터리다.
    // 상대 경로를 준 경우에만 레포 루트 기준으로 푼다.
    val storeFile = File(path).let { if (it.isAbsolute) it else rootProject.file(path) }
    if (!storeFile.isFile) {
        error(
            "릴리스 키스토어를 찾을 수 없다 (KAN-163): $storeFile\n" +
                "  RELEASE_KEYSTORE_PATH(또는 local.properties의 releaseKeystorePath)가 가리키는 파일이 없다.\n" +
                "  서명 없이 빌드하려면 그 값을 아예 비워라 - 그러면 app-release-unsigned.apk가 나온다.",
        )
    }

    fun required(env: String, localKey: String): String =
        value(env, localKey) ?: error(
            "릴리스 키스토어 경로는 있는데 $env (또는 local.properties의 $localKey)가 비어 있다 (KAN-163).\n" +
                "  반쯤 설정된 서명은 미서명 APK로 조용히 넘어가지 않고 여기서 실패시킨다.",
        )

    return ReleaseSigning(
        storeFile = storeFile,
        storePassword = required("RELEASE_KEYSTORE_PASSWORD", "releaseKeystorePassword"),
        keyAlias = required("RELEASE_KEY_ALIAS", "releaseKeyAlias"),
        keyPassword = required("RELEASE_KEY_PASSWORD", "releaseKeyPassword"),
    )
}

/**
 * 릴리스 산출물이 빈 카카오 키로 나가는 것을 막는 빗장 (KAN-163). `-PrequireKakaoNativeAppKey=true`.
 *
 * [kakaoNativeAppKey]의 "빈 값이 정상"은 로컬·PR CI 이야기고, 스토어로 나가는 빌드에서는 키가
 * 빠진 것이 곧 공유 기능이 죽은 채 배포되는 것이다. 그래서 평소에는 끄고(기본 false) 릴리스
 * 워크플로만 이 플래그를 켜서 설정 단계에서 잡는다.
 *
 * 이건 명령줄(-P)로 받아도 된다. 비밀이 아니라 스위치라 로그에 남아도 잃을 것이 없다.
 * 값 없이 `-PrequireKakaoNativeAppKey`만 줘도 켜진 것으로 본다 - gradle이 ""를 넘겨서다.
 */
fun requireKakaoNativeAppKey(): Boolean {
    val raw = project.findProperty("requireKakaoNativeAppKey") as String? ?: return false
    return raw.isEmpty() || raw.toBoolean()
}

/**
 * 로그인 IdP 설정 세 개 (KAN-224). 우선순위는 [kakaoNativeAppKey]와 같다 - `-P<키>=` → 환경변수 →
 * local.properties의 `<키>=`. 셋 다 없으면 "".
 *
 *   gradle/-P · local.properties    환경변수
 *   googleServerClientId            GOOGLE_SERVER_CLIENT_ID   구글 "웹 애플리케이션" OAuth 클라이언트 ID (서버가 ID 토큰 aud로 대조)
 *   naverClientId                   NAVER_CLIENT_ID
 *   naverClientSecret               NAVER_CLIENT_SECRET       네이버 SDK가 기기에서 토큰 교환에 쓴다 - APK에 박히는 것이 SDK의 설계다
 *
 * **빈 값이 정상 상태다.** 카카오 키와 같은 판단이다 - 값이 빈 IdP는 로그인 화면에서 버튼을 숨긴다
 * (auth/LoginScreenState.kt). 로컬 개발은 [fakeIdp]로 세 버튼을 SDK 없이 돌린다.
 */
fun idpProperty(key: String, env: String): String {
    (project.findProperty(key) as String?)?.let { return it }
    System.getenv(env)?.let { return it }
    val local = rootProject.file("local.properties")
    if (!local.exists()) return ""
    val props = Properties()
    local.inputStream().use { props.load(it) }
    return props.getProperty(key) ?: ""
}

/**
 * 릴리스 빗장 스위치 (KAN-224) - `-PrequireNaverClient`·`-PrequireGoogleServerClientId`.
 * [requireKakaoNativeAppKey]와 같은 꼴이다: 값 없이 이름만 줘도 켜진다(gradle이 ""를 넘긴다).
 */
fun switchOn(name: String): Boolean {
    val raw = project.findProperty(name) as String? ?: return false
    return raw.isEmpty() || raw.toBoolean()
}

/**
 * 가짜 IdP (KAN-224, 디버그 전용). `-PfakeIdp=true` → local.properties의 `fakeIdp=true` 순 - [fakeMicAsset]과
 * 같은 이유로 local.properties도 본다(Android Studio Run은 -P를 못 넘긴다). 켜면 로그인 버튼 셋이 SDK를
 * 건너뛰고 `fake:dev-<provider>`를 토큰으로 보낸다 - 서버도 `accentury.auth.fake-idp=true`여야 받는다.
 */
fun fakeIdp(): Boolean {
    (project.findProperty("fakeIdp") as String?)?.let { return it.toBoolean() }
    val local = rootProject.file("local.properties")
    if (!local.exists()) return false
    val props = Properties()
    local.inputStream().use { props.load(it) }
    return props.getProperty("fakeIdp")?.toBoolean() ?: false
}

/**
 * 로그인 관문 스위치 (KAN-270 5단계). `-PloginEnabled=false` → local.properties의 `loginEnabled=false` 순 - [fakeIdp]와
 * 같은 꼴이다. **기본 켜짐**(2026-10-22 팀 결정: 첫 스토어 심사부터 로그인 포함, KAN-274)이고, [fakeIdp]와 달리
 * debug·release 모두 이 값을 본다. 릴리스는 app-release.yml이 true를 요구한다. 꺼지면(익명 모드) 로그인 관문·앱 시작 Refresh 확인·계정 설정이 전부 빠지고, 음성 저장 동의는 설치당 한 번 묻고 기기에 둔다.
 */
fun loginEnabled(): Boolean {
    (project.findProperty("loginEnabled") as String?)?.let { return it.toBoolean() }
    val local = rootProject.file("local.properties")
    if (!local.exists()) return true
    val props = Properties()
    local.inputStream().use { props.load(it) }
    return props.getProperty("loginEnabled")?.toBoolean() ?: true
}

/**
 * AdMob 앱 ID·광고 단위 ID 세 개 (KAN-196). 우선순위는 [kakaoNativeAppKey]와 같다 -
 * `-P<키>=` → 환경변수 → local.properties의 `<키>=`. 셋 다 없으면 **Google 테스트 ID**다.
 *
 *   gradle/-P · local.properties    환경변수                 없을 때
 *   admobAppId                      ADMOB_APP_ID             ca-app-pub-3940256099942544~3347511713 (테스트 앱)
 *   admobInterstitialId             ADMOB_INTERSTITIAL_ID    ca-app-pub-3940256099942544/1033173712 (테스트 전면)
 *   admobRewardedId                 ADMOB_REWARDED_ID        ca-app-pub-3940256099942544/5224354917 (테스트 보상형)
 *
 * 카카오 키와 같은 판단이다 - 값이 없는 로컬·PR CI 빌드도 돌아야 하고, ID는 APK에 박히는 값이라
 * 비밀은 아니지만 레포에 두면 우리 계정으로 남이 요청을 낼 수 있어 커밋 대상에서 뺀다.
 * 카카오와 갈리는 지점은 "없을 때"다: 카카오는 빈 값으로 기능을 끄지만 광고는 **테스트 ID로 켜
 * 둔다** - 광고 없는 빌드는 대기 화면·재응시 흐름의 광고 결선을 한 번도 밟지 않아 검증이 안 되고,
 * Google이 테스트 ID를 주는 이유가 정확히 그 검증이다 (developers.google.com/admob/android/test-ads).
 *
 * 다만 그 폴백이 **스토어로 나가면 정책 위반**이다(테스트 광고 단위로 실광고 요청). 그래서
 * [requireAdMobIds]가 릴리스 워크플로에서 빈 값을 잡는다.
 */
fun admobProperty(key: String, env: String, fallback: String): String {
    (project.findProperty(key) as String?)?.takeIf { it.isNotBlank() }?.let { return it }
    System.getenv(env)?.takeIf { it.isNotBlank() }?.let { return it }
    val local = rootProject.file("local.properties")
    if (local.exists()) {
        val props = Properties()
        local.inputStream().use { props.load(it) }
        props.getProperty(key)?.takeIf { it.isNotBlank() }?.let { return it }
    }
    return fallback
}

/** Google 테스트 앱 ID (developers.google.com/admob/android/quick-start). */
val ADMOB_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"

/** Google 테스트 광고 단위 - 전면·보상형 (developers.google.com/admob/android/test-ads). */
val ADMOB_TEST_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
val ADMOB_TEST_REWARDED_ID = "ca-app-pub-3940256099942544/5224354917"

fun admobAppId(): String = admobProperty("admobAppId", "ADMOB_APP_ID", ADMOB_TEST_APP_ID)
fun admobInterstitialId(): String =
    admobProperty("admobInterstitialId", "ADMOB_INTERSTITIAL_ID", ADMOB_TEST_INTERSTITIAL_ID)
fun admobRewardedId(): String = admobProperty("admobRewardedId", "ADMOB_REWARDED_ID", ADMOB_TEST_REWARDED_ID)

/**
 * 릴리스 산출물이 테스트 광고 ID로 나가는 것을 막는 빗장 (KAN-196). `-PrequireAdMobIds=true`.
 * [requireKakaoNativeAppKey]와 같은 꼴의 스위치이고 같은 자리(릴리스 워크플로)에서 켠다 -
 * 테스트 ID가 박힌 앱이 스토어에 올라가면 광고 수익이 0인 것을 넘어 AdMob 정책 위반이다.
 */
fun requireAdMobIds(): Boolean {
    val raw = project.findProperty("requireAdMobIds") as String? ?: return false
    return raw.isEmpty() || raw.toBoolean()
}

android {
    namespace = "com.accentury.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.accentury.app"
        minSdk = 29
        targetSdk = 36
        // iOS `ios/Accentury/Config/Base.xcconfig`의 CURRENT_PROJECT_VERSION/MARKETING_VERSION과
        // 짝이고, **같은 커밋에서 같이 올린다** (KAN-175 3단계). 한쪽만 올리면
        // `AccenturyCoreTests/ReleaseVersionParityTests`(iOS, `swift test`)가 이 파일을 직접 읽어
        // 대조하다 실패한다 - 안드로이드 쪽 테스트는 이 어긋남을 못 잡으니 검사는 한 곳뿐이다.
        //
        // 15인 이유: 빌드 13은 2026-10-22 제출 빌드로 번호가 소모됐다(2026-10-30 거절). 14는
        // 2026-10-25 TestFlight 업로드(KAN-292 R8 대응, 미제출)로 소모됐다. 15가 KAN-304·KAN-315 리젝
        // 대응(번역기 Gemini 고지·동의 시트, 홈 광고 동의 시트, 설정 「맞춤형 광고 설정」 행)을 담은
        // 재제출 빌드다 - Play는 업로드된 번호만 막으니 14를 건너뛰어도 된다 (xcconfig 주석).
        // 16은 빌드 15의 2026-11-09 2차 거절 대응(KAN-328~331·KAN-344: 성별 선택 항목화, 마이크 안내 「계속」,
        // 로그인 없이 둘러보기, 네이버 탈퇴 연동 해제, 광고 등급 PG, 광고 신고) 재제출 빌드다.
        // 17은 빌드 16이 2026-11-18 iOS 업로드 검사 ITMS-91064(매니페스트 NSPrivacyTracking=true, 추적 도메인 없음)로
        // 막혀 iOS 개인정보 매니페스트만 고친 빌드다. Android 코드 변화는 없고 iOS와 번호를 맞추려고 같이 올린다.
        // 18은 빌드 17이 2026-11-20 App Store 5.1.1(i)·5.1.2(i)로 거절돼(음성 동의 시트에 수신처 없음) 수신처 문장을 넣은 빌드다 (KAN-366).
        // 19는 Play 비공개 테스트 업데이트용 Android 빌드다(KAN-369: 보조·위험 버튼 누름 반응, 카카오·광고·OkHttp SDK 올림).
        // iOS는 빌드 18이 App Store 심사 중이라 번호만 맞추고 업로드하지 않는다 (2026-12-06).
        // iOS·Android는 같은 번호를 쓴다.
        versionCode = 19
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 인트로 웹 원격 로드 주소 (webview-layer.md §3 원격 전용). release가 이 값을 쓴다.
        // prod 도메인이다 - 화면과 API가 같은 출처(CloudFront 단일 출처, KAN-126)라 경로 없이
        // 루트다. 웹 번들은 Release 병합 시 KAN-127 파이프라인이 이 도메인의 버킷에 올린다.
        // staging(staging.accentury.app)을 보는 앱 빌드는 아직 없다 - 필요해지면 빌드 타입이나
        // 플레이버로 추가한다.
        buildConfigField("String", "WEB_URL", "\"https://accentury.app\"")
        // 네이티브(세션·업로드)의 API 출처. 화면과 API가 같은 CloudFront 출처라(KAN-126) WEB_URL과
        // 같은 값이다. debug는 아래에서 에뮬레이터 주소로 덮는다.
        buildConfigField("String", "API_BASE_URL", "\"https://accentury.app\"")

        // 결과 공유의 카카오 경로 스위치 (KAN-30). debug/release가 같은 값을 쓰므로 여기 둔다 -
        // 카카오 앱 키는 빌드 타입이 아니라 "주입됐는가"로 갈리는 값이다 (kakaoNativeAppKey 주석).
        val kakaoKey = kakaoNativeAppKey()
        if (kakaoKey.isBlank() && requireKakaoNativeAppKey()) {
            error(
                "카카오 네이티브 앱 키가 비어 있다 (KAN-163, -PrequireKakaoNativeAppKey=true).\n" +
                    "  릴리스 산출물은 빈 키로 나갈 수 없다 - 이 상태로 배포하면 결과 공유가 OS 공유 시트로만 간다.\n" +
                    "  CI라면 KAKAO_NATIVE_APP_KEY 시크릿이 등록됐는지, 로컬이라면 local.properties의\n" +
                    "  kakaoNativeAppKey= 값이 있는지 확인해라.",
            )
        }
        buildConfigField("String", "KAKAO_NATIVE_APP_KEY", "\"$kakaoKey\"")
        /*
         * 카카오 로그인의 리다이렉트 스킴 (KAN-224). AuthCodeHandlerActivity가 `kakao<앱 키>://oauth`를 받는다.
         * 키가 비면 스킴이 그냥 `kakao`가 돼 남의 앱 리다이렉트를 가로챌 수 있어, 아무도 쓰지 않는 이름으로 막아 둔다
         * - 그 빌드에는 카카오 버튼 자체가 없다.
         */
        manifestPlaceholders["kakaoScheme"] = if (kakaoKey.isBlank()) "accentury-kakao-unset" else "kakao$kakaoKey"

        /*
         * 로그인 IdP 설정 (KAN-224). 빗장 두 개는 카카오 키 빗장과 같은 자리(릴리스 워크플로)에서 켠다 -
         * 빈 값으로 스토어에 나가면 그 IdP 버튼이 사라진 채 배포된다.
         */
        val googleServerClientId = idpProperty("googleServerClientId", "GOOGLE_SERVER_CLIENT_ID")
        val naverClientId = idpProperty("naverClientId", "NAVER_CLIENT_ID")
        val naverClientSecret = idpProperty("naverClientSecret", "NAVER_CLIENT_SECRET")
        if (googleServerClientId.isBlank() && switchOn("requireGoogleServerClientId")) {
            error(
                "구글 서버 클라이언트 ID가 비어 있다 (KAN-224, -PrequireGoogleServerClientId).\n" +
                    "  릴리스 산출물은 빈 값으로 나갈 수 없다 - 이 상태로 배포하면 구글 로그인 버튼이 사라진다.\n" +
                    "  CI라면 GOOGLE_SERVER_CLIENT_ID 시크릿이, 로컬이라면 local.properties의 googleServerClientId= 값이 있는지 확인해라.",
            )
        }
        if ((naverClientId.isBlank() || naverClientSecret.isBlank()) && switchOn("requireNaverClient")) {
            error(
                "네이버 클라이언트 ID 또는 시크릿이 비어 있다 (KAN-224, -PrequireNaverClient).\n" +
                    "  릴리스 산출물은 빈 값으로 나갈 수 없다 - 이 상태로 배포하면 네이버 로그인 버튼이 사라진다.\n" +
                    "  CI라면 NAVER_CLIENT_ID·NAVER_CLIENT_SECRET 시크릿이, 로컬이라면 local.properties의\n" +
                    "  naverClientId=·naverClientSecret= 값이 있는지 확인해라.",
            )
        }
        buildConfigField("String", "GOOGLE_SERVER_CLIENT_ID", "\"$googleServerClientId\"")
        buildConfigField("String", "NAVER_CLIENT_ID", "\"$naverClientId\"")
        buildConfigField("String", "NAVER_CLIENT_SECRET", "\"$naverClientSecret\"")
        // 가짜 IdP는 기본 꺼짐이고 debug만 fakeIdp()를 본다 - release는 이 false를 그대로 쓴다.
        buildConfigField("boolean", "FAKE_IDP", "false")
        // 로그인 관문 (KAN-270 5단계). debug·release 공통, 기본 true(KAN-274). 익명 모드로 끄려면
        // ./gradlew :app:installDebug -PloginEnabled=false (또는 local.properties에 loginEnabled=false).
        buildConfigField("boolean", "LOGIN_ENABLED", "${loginEnabled()}")

        /*
         * AdMob ID 세 개 (KAN-196). 앱 ID는 SDK가 매니페스트 meta-data에서 초기화 시점에 읽으므로
         * placeholder로 매니페스트에 박고, 광고 단위 둘은 코드가 로드 때 쓰므로 BuildConfig다.
         * debug/release가 같은 값을 쓴다 - 카카오 키처럼 "주입됐는가"로 갈리는 값이다.
         */
        val admobApp = admobAppId()
        val admobInterstitial = admobInterstitialId()
        val admobRewarded = admobRewardedId()
        if (requireAdMobIds()) {
            val testIds = listOf(
                "admobAppId" to (admobApp == ADMOB_TEST_APP_ID),
                "admobInterstitialId" to (admobInterstitial == ADMOB_TEST_INTERSTITIAL_ID),
                "admobRewardedId" to (admobRewarded == ADMOB_TEST_REWARDED_ID),
            ).filter { it.second }.map { it.first }
            if (testIds.isNotEmpty()) {
                error(
                    "AdMob ID가 주입되지 않아 Google 테스트 ID로 떨어졌다 (KAN-196, -PrequireAdMobIds=true): $testIds\n" +
                        "  릴리스 산출물은 테스트 광고 단위로 나갈 수 없다 - 스토어에 올라가면 AdMob 정책 위반이다.\n" +
                        "  CI라면 ADMOB_APP_ID·ADMOB_INTERSTITIAL_ID·ADMOB_REWARDED_ID 시크릿이 등록됐는지,\n" +
                        "  로컬이라면 local.properties의 admobAppId=·admobInterstitialId=·admobRewardedId= 값이 있는지 확인해라.",
                )
            }
        }
        manifestPlaceholders["admobAppId"] = admobApp
        buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$admobInterstitial\"")
        buildConfigField("String", "ADMOB_REWARDED_ID", "\"$admobRewarded\"")
    }

    // 릴리스 서명 (KAN-163). 재료가 없으면 signingConfigs에 "release"를 아예 만들지 않고,
    // 아래 release 블록의 signingConfig도 null로 남아 미서명 APK가 나온다.
    val releaseSigningMaterial = releaseSigning()
    signingConfigs {
        if (releaseSigningMaterial != null) {
            create("release") {
                storeFile = releaseSigningMaterial.storeFile
                storePassword = releaseSigningMaterial.storePassword
                keyAlias = releaseSigningMaterial.keyAlias
                keyPassword = releaseSigningMaterial.keyPassword
            }
        }
    }

    buildTypes {
        debug {
            // 에뮬레이터에서 호스트의 Vite dev 서버를 가리킨다 (web/에서 npm run dev).
            // 10.0.2.2 평문 허용은 network_security_config.xml에 이미 있다.
            // 실기기 확인은 debugWebUrlOverride()로 HTTPS 터널 주소를 주면 웹·API가 같은 출처로 간다.
            val override = debugWebUrlOverride()
            buildConfigField("String", "WEB_URL", "\"${override ?: "http://10.0.2.2:5173"}\"")
            buildConfigField("String", "API_BASE_URL", "\"${override ?: "http://10.0.2.2:8080"}\"")
            // 에뮬레이터 마이크가 무음만 주는 환경에서 assets의 WAV를 마이크 대신 끼운다.
            // 예: ./gradlew :app:installDebug -PfakeMic=fake_mic.wav (audio/PcmSources.kt).
            // Android Studio Run은 프로퍼티를 못 받으므로 local.properties의 fakeMic=도 읽는다.
            buildConfigField("String", "FAKE_MIC_ASSET", "\"${fakeMicAsset()}\"")
            // 로그인 버튼이 SDK 대신 `fake:dev-<provider>`를 보낸다 (KAN-224, auth/IdpSignIn.kt).
            // 예: ./gradlew :app:installDebug -PfakeIdp=true (또는 local.properties에 fakeIdp=true).
            buildConfigField("boolean", "FAKE_IDP", "${fakeIdp()}")
        }
        release {
            // 이 키스토어 하나가 앱 정체성의 뿌리다 (KAN-163). 여기서 나오는 인증서 지문이
            // App Links(KAN-32)의 assetlinks.json에 박히는 SHA-256이고, 카카오 콘솔에 등록하는
            // 키 해시(base64(sha1(cert)))도 같은 인증서에서 나온다. 키스토어를 바꾸면 그 두 곳을
            // 함께 갱신하지 않는 한 딥링크 검증과 카카오 공유가 동시에 깨진다.
            // 지문 뽑는 법은 scripts/make-release-keystore.sh가 출력한다.
            signingConfig = signingConfigs.findByName("release")

            // FAKE_MIC_ASSET은 여기에 없다. 이 필드를 읽는 코드가 src/debug에만 있어서다
            // (audio/PcmSources.kt) - 릴리스에는 파일 재생 경로가 상수 ""로 죽어 있는 게
            // 아니라 아예 존재하지 않는다.
            // R8 코드 축소·난독화 + 리소스 축소 (KAN-292). Play Console(2026-10-24)이 DEX 난독화 1%를
            // 지적했다(기한 2027-02). AGP 9.3 새 DSL은 enable 하나로 코드·리소스 최적화를 함께 켜고,
            // 기본 규칙(구 proguard-android-optimize.txt 상당)도 자동으로 붙는다 - 구 DSL의
            // isMinifyEnabled·isShrinkResources·proguardFiles(getDefaultProguardFile(...))가 할 일을 이
            // 블록이 다 한다. 우리 keep 규칙은 proguardFiles가 아니라 src/main/keepRules/*.keep에서 읽는다.
            // https://developer.android.com/topic/performance/app-optimization/enable-app-optimization
            // https://developer.android.com/build/releases/agp-9-3-0-release-notes
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    // 스플래시 화면 (KAN-178). minSdk 29라 플랫폼 SplashScreen(API 31)만으로는 29·30에서
    // 스플래시가 아예 없다 - 이 라이브러리가 그 두 버전에 같은 화면을 만들어 준다.
    implementation(libs.androidx.core.splashscreen)
    // 개인정보처리방침 링크를 Custom Tabs로 연다 (KAN-177). ACTION_VIEW로 시스템 브라우저를
    // 띄우지 않는 이유는 앱을 떠나기 때문이다 - Custom Tabs는 인트로 위에 시트를 덮으므로
    // 닫으면 응시하던 화면이 그대로 남는다.
    implementation(libs.androidx.browser)
    // OS 글자 배율을 웹 루트 px로 문서 시작에 주입한다 (KAN-332). textZoom은 글자만 키우고 rem 간격·칸은 그대로라
    // iOS·E2E와 같은 루트 주입 모델을 쓰려면 이 API가 필요하다.
    implementation(libs.androidx.webkit)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)
    // 결과 공유 (KAN-30)와 카카오 로그인 (KAN-224).
    implementation(libs.kakao.share)
    implementation(libs.kakao.user)
    // 구글·네이버 로그인 (KAN-224). auth/IdpSdks.kt 참조.
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.naver.oauth)
    // 익명 계측·크래시 (KAN-33). 위 조건부 apply와 달리 의존성은 늘 붙는다 - 설정이 없으면
    // FirebaseApp이 초기화되지 않고 sink가 만들어지지 않을 뿐이다 (analytics/FirebaseEventSink.kt).
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    // 광고 (KAN-196). Firebase BoM과 별개 아티팩트라 버전은 카탈로그가 직접 박는다. 조건 없이
    // 넣는 것은 Firebase와 같은 이유다 - 설정 유무에 따라 컴파일되는 소스가 갈리면 안 된다.
    // ID가 없는 빌드는 Google 테스트 ID로 돈다 (위 admobProperty 주석).
    implementation(libs.play.services.ads)
    // 계정 토큰 저장 (KAN-224). auth/KeystoreTokenStore.kt 참조.
    implementation(libs.androidx.datastore.preferences)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.okhttp.mockwebserver)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}