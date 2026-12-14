# 음성 저장 선택 동의 (KAN-270)

> **미결 3: 문안 검토 병행 중.** 확정되면 `web/src/legal/voiceConsent.ts`·`app/src/main/java/com/accentury/app/auth/VoiceConsentText.kt`·`ios/AccenturyCore/Sources/AccenturyCore/Auth/VoiceConsentText.swift` 세 파일을 같은 커밋에서 교체한다.

구현 기록 (2026-10-06, 1단계 웹). 서버 KAN-269가 세션 생성 본문의 `voiceConsentVersion`을 받아
**동의한 세션의 음성만** AI 학습용으로 보관한다. 동의를 받는 화면이 없으면 보관되는 음성이 0건이라
웹에 화면을 하나 더했다.

## 웹 흐름

[레벨 테스트 시작](마이크 권한) → **동의 화면** → 출신 지역 → 목소리 점검 → 세션 생성. 지역 화면은
KAN-274가 빌드 스위치를 걷어낸 뒤로 늘 선다. 동의 화면에서 체크했는지와
무관하다. 서버가 동의하지 않은 익명 세션도 음성 없이 점수와 지역을 남기기 때문이다(아래 「동의하지 않은 익명 세션」).

- 별도 화면이다 (`web/src/legal/VoiceConsentScreen.tsx`). 네트워크를 쓰지 않으므로 지역·점검과
  같은 근거로 세션 앞에 둔다 — 어디서 멈추든 고아 세션이 남지 않는다.
- 선택 동의다. 체크 칸이 둘이다 — 동의 칸(기본 체크)과 만 14세 확인 칸(기본 비움). **둘 다 체크돼야 동의다**
  (2026-11-24 이성주 결정, 개인정보 담당 검토 전). [다음]은 체크와 무관하게 늘 눌리고, 두 칸이 다 체크되지 않은 [다음] =
  거부다(나이 칸을 비운 거부에 따로 안내는 없다). 화면을 건드리지 않고 [다음]만 누르면 미동의다. 거부해도 응시·결과에
  제한이 없다. 앱(Android·iOS)은 같은 두 칸이고 [동의하고 계속]이 둘 다 체크돼야 켜진다.
- 결정 변경 이력: 2026-10-06 팀 결정 「기본 미체크(미리 채워 두지 않는다)」 → 2026-11-24 동의 칸 기본 체크(KAN-367,
  PR #89) → 같은 날 만 14세 확인을 기본 비움 칸으로 분리(PR #89 리뷰 G — 기본 체크만으로는 화면을 건드리지 않은 사람이
  동의와 나이 확인을 다 한 것으로 기록된다).
- 웹은 익명이라 세션마다 묻는다. 값은 `App`의 문서 상태(`voiceConsent`)로만 살고, 재응시는
  `goToIntro`가 문서를 다시 로드하므로 매번 같은 초기 상태(동의 체크·나이 비움)로 다시 묻는다. 따로 초기화하는 코드는 없다.
- 두 칸을 다 체크한 세션만 본문에 `voiceConsentVersion`이 실린다. 미동의는 키 자체가 없다(`region`과 같은 규칙).
- 앱 WebView에서는 이 화면이 없다 — 세션을 네이티브가 만든다.

## 상수와 버전 올리는 절차

문안과 버전은 전부 `web/src/legal/voiceConsent.ts` 한 파일이다. 개인정보 담당 검토가 병행 중이라
문장을 바꿀 때 그 파일만 고친다. 빠지면 안 되는 요소는 파일 헤더에 적었다(선택 동의, 거부 시 무제한,
보관 항목·기간, 만 14세 확인, 웹 익명 세션의 삭제 요청 한계).

문안을 바꿔 버전을 올릴 때는 셋을 함께 올린다.

> 체크박스 문장 분리(KAN-367 PR #89)는 KAN-366의 버전 상향(2026-11-24)에 함께 실렸다 — 두 문안 변경이 한 버전으로 기록된다.
> PR #89는 체크박스 문장을 바꿨지만 버전(`2026-10-04`)은 올리지 않았고, KAN-366이 서버와 함께 `2026-11-24`로 올렸다. 방침 본문은 바뀌지 않아 `accentury-policy-version`은 그대로다 (2번은 방침 본문이 바뀔 때만).

1. 서버 `AccenturyProperties.VOICE_CONSENT_VERSION` (`Accentury_Server` 레포)
2. `privacy.html`의 `accentury-policy-version`
3. `VOICE_CONSENT_VERSION` (`voiceConsent.ts`)
4. Android `VOICE_CONSENT_VERSION` (`app/src/main/java/com/accentury/app/auth/VoiceConsentText.kt`, 익명 모드 세션용 — 5단계)
5. iOS `voiceConsentVersion` (`ios/AccenturyCore/Sources/AccenturyCore/Auth/VoiceConsentText.swift`, 익명 모드 세션용 — 6단계)

수신처 문장(「녹음은 Accentury가 직접 운영하는 서버(AWS 서울)로 보내 분석해요. 외부 AI 회사에는 보내지 않아요.」)은
플랫폼마다 상수 하나다 — 웹 `VOICE_RECIPIENT_NOTICE`, Android `VOICE_RECIPIENT_NOTICE`, iOS `voiceRecipientNotice`.
동의 시트 LEAD와 녹음 전 고지(웹 `PrivacyNotice`, 네이티브 마이크 게이트)가 같은 값을 쓴다 (KAN-366 PR #90 리뷰).

### 옛 빌드의 계정 동의와 기존 동의 (2026-11-26 팀 결정)

1. 옛 빌드(Android 현행, iOS 17)의 계정 동의 PUT은 서버가 준 `currentVersion`을 그대로 실어 보낸다. 그래서 옛 문안(수신처 문장 없음)을 보고 동의해도 `2026-11-24`로 기록된다. 받아들이고 코드는 바꾸지 않는다. 빌드 18이 보급될 때까지의 한시적 상황이고, 이 차이를 막으려면 옛 빌드를 고쳐야 하는데 이미 배포된 빌드는 고칠 수 없다. 네이티브 상수와 계정 흐름을 대조하는 작업도 하지 않기로 했다.
2. 옛 문안으로 이미 동의한 계정·세션은 재동의 없이 유효하다. 방침이 이미 자체 서버 처리와 제3자 미전송을 고지하고 있어, 수신처 문장은 새 사실이 아니라 시트에 옮겨 적은 것이다.

인트로 고지(`PrivacyNotice`)는 "따로 동의하지 않으면 녹음한 음성은 분석이 끝나면 바로 지워요."로
조건부 문장이 됐다. 앱 WebView에도 그대로 보이는데, 조건을 단 문장이라 플랫폼 공통으로 맞다.

## 400 폴백

서버는 게시 버전과 다른 값을 400 `VALIDATION_FAILED`로 거절한다. 검증은 이전 세션 폐기 트랜잭션보다
먼저라(서버 `SessionService`) 거절된 요청은 아무것도 지우지 않는다.

`startStandaloneTest`가 **동의를 실은 요청이 이 코드로 실패했을 때만** 동의 없이 한 번 더 만든다.
같은 이전 토큰을 그대로 싣고, 두 번째도 실패하면 평소의 시작 실패 문구로 간다. 미동의 요청의 400은
다시 보내도 같은 400이라 재시도하지 않는다. 폴백 세션의 음성은 보관되지 않는다 — 낡은 문안으로 받은
동의로 보관하는 것보다 그쪽이 맞다.

## Android (2단계)

웹과 달리 동의가 **계정**에 묶인다. 서버 `PUT|DELETE /v0/users/me/voice-consent`로 켜고 끄고, 세션 생성은
계정 동의를 쓰므로(본문 `voiceConsentVersion` 무시) 계정 모드는 본문에 버전을 싣지 않는다. 로그인을 끈 빌드는
아래 「익명 모드」.

### 상태 흐름

`AuthGateState.SignedIn(user, voiceConsent)`. `voiceConsent == null`은 "모른다"다. SignedIn에 닿는 세 경로
모두 동의 상태를 싣는다.

| 경로 | 동의 상태를 어디서 |
|---|---|
| 부트스트랩 (갱신 → `me()`) | `me()` 응답 |
| 추가 정보 제출 | `PUT /profile` 응답 |
| 로그인이 곧장 COMPLETE | **`me()`를 한 번 더** 부른다 |

로그인 응답(LoginResponse)에는 `voiceConsent`가 없어서 셋째 경로만 호출이 하나 늘었다. 그 `me()`가 실패하면
`voiceConsent = null`로 들어간다. 동의는 선택 항목이라 로그인을 막지 않는다. 갱신 거절로 저장소가 비면
로그인 화면이 이긴다.

`setVoiceConsent(true)`는 서버가 준 `currentVersion`을 PUT에 싣는다. 앱에 버전 상수를 두지 않으니 서버가 문안
버전을 올려도 앱 배포 없이 맞는 버전으로 나간다. 상태를 모르면 `me()`로 먼저 읽는다. 성공일 때만 상태를
바꾸고, 결과는 화면에 그대로 돌려준다.

### 동의 화면과 로컬 플래그

`shouldPromptVoiceConsent(state, wasPrompted)`가 판정한다. SignedIn이고 `consented == false`이고 이 기기에서
아직 묻지 않았을 때만 띄운다. null이면 띄우지 않는다.

서버에 "건너뜀" 상태가 없어서 표시 기록은 로컬 SharedPreferences `voice_consent_prompt`(키 = 사용자 id)에 둔다.
[동의하고 계속] 성공과 [건너뛰기] 모두 기록을 남긴다. 건너뛴 사용자에게 다시 띄우지 않는다는 팀 결정
(2026-10-06)을 따른 것이다. 재설치하면 한 번 더 뜨는 것은 허용한다. 화면은 설정 화면처럼 TestFlow 위에 덮는다.
설정 토글로 바꾼 것도 성공하면 표시 기록을 남긴다. 다른 기기에서 동의했거나 재설치한 계정이 설정에서 끄자마자
동의 화면이 다시 뜨던 문제(PR #22 리뷰) 때문이다. iOS도 같다.

### 설정 토글

설정 화면 「개인정보」 섹션의 「음성 저장 동의 (선택)」 스위치가 유일하게 켜고 끄는 자리다. 서버 값을 따르고,
누르는 동안만 새 값을 먼저 보여 준다. 실패하면 원래 값으로 돌아가고 한 줄 안내를 남긴다. 동의 상태를 모르면
스위치 대신 「상태를 불러오지 못했어요」와 [다시 시도](`reloadVoiceConsent`)가 보인다. 캡션은 이미 저장된
음성의 처리 요청을 방침 13항의 개인정보 보호책임자에게 안내한다.

### 문구 정본

화면 문안은 `app/src/main/java/com/accentury/app/auth/VoiceConsentText.kt` 한 파일이고 상수 이름은 웹과 같다.
DETAILS 셋째 줄만 다르다. 웹은 익명 세션의 삭제 요청 한계를 말하고, 앱은 "설정에서 언제든 철회"를 말한다.

권한 안내 세 곳(`MainActivity.kt`)도 조건부 문장으로 바꿨다.

- 권한 설명(Rationale): 따로 동의하지 않으면 녹음한 음성은 분석이 끝나면 바로 지워요 (KAN-354에서 웹 `PrivacyNotice` 정본 문장과 같은 말로 통일)
- 권한 거부(Denied): 발음을 들어야 분석할 수 있어요 · 음성은 따로 동의한 경우에만 보관돼요
- 인트로 안심 문구 셋째 줄: 음성은 따로 동의한 경우에만 보관

## 익명 모드 (로그인 끈 빌드, 5·6·7단계)

앱은 로그인 관문이 늘 켜져 있었다. 계정 세션은 서버가 본문 `voiceConsentVersion`을 무시하므로, 로그인을 끈
빌드에서 익명 세션으로는 동의를 실을 길이 없었다. 5단계(Android)에서 플래그를 두고 웹과 같은 방식으로 본문에
버전을 싣는다. 서버 변경은 없다. 6단계(iOS)가 같은 계약을 옮겼다 — 아래 「iOS 대응」.

- **플래그 `LOGIN_ENABLED`**: 기본 `true`(2026-10-22 팀 결정, KAN-274). `-PloginEnabled=false` 또는 `local.properties`
  `loginEnabled=false`로 끄면 익명 모드다. `FAKE_IDP`와 달리 debug·release 모두 이 값을 보고, 스토어 빌드는
  `app-release.yml`이 `true`를 요구한다. 레시피는 `social-login.md` §5.
- **설치당 한 번**: 시작 게이트가 권한 → **동의** → 점검 → 세션 순서로 선다(웹 순서). 선택은
  SharedPreferences `voice_consent_anonymous`(키 `asked`·`consented`, `AnonymousVoiceConsentStore`)에 남고, 이후
  첫 응시·재응시마다 `anonymousVoiceConsentVersion(consented)`로 본문을 정한다. 기본은 미동의다.
- **본문과 폴백**: `SessionClient.create(..., voiceConsentVersion)`. null이면 키째 빠진다. 첫 응시
  (`SessionGateScreen`)와 재응시(`proceedRetest`) 둘 다 `createWithConsentFallback`을 탄다. 동의를 실은 요청이
  400 `VALIDATION_FAILED`면 동의 없이 한 번 더 만든다(위 「400 폴백」과 같은 규칙).
- **세션 클라이언트는 plain `OkHttpClient`**: 예전 로그인 빌드의 토큰이 Keystore에 남아 있어도 Bearer가 실리지
  않게 한다. 실리면 서버가 계정 세션으로 보고 동의를 무시한다. TestFlow에서 계정 클라이언트를 쓰던 곳은 세션
  생성 하나뿐이었다.
- **철회**: 톱니는 그대로이고 `AnonymousSettingsScreen`이 「개인정보」(로컬 스위치 + 방침 링크)만 보인다.
  설정에서 바꾼 것도 "물어봤다"로 친다. 시작 전에 설정에서 켠 사람에게 동의 화면을 또 띄우지 않는다.
- **동의는 세션 생성 시 고정**: 익명 세션은 만들 때 실은 `voiceConsentVersion`으로 끝까지 간다. 응시 중 설정에서
  꺼도 그 세션의 남은 녹음은 저장되므로, 문구도 그 사실대로 「다음 테스트부터」라고 쓴다
  (`VOICE_CONSENT_SETTING_CAPTION_ANONYMOUS`, DETAILS 넷째 줄, PR #22 리뷰). 계정 모드는 서버가 업로드마다 계정
  동의를 다시 보므로 「그 뒤의 녹음부터」가 맞다.
- 문안은 `VOICE_CONSENT_DETAILS_ANONYMOUS`다. 1·2줄은 계정과 같고, 셋째 줄이 웹처럼 세션 만료 뒤 삭제 불가를
  말한다.
- **출신 지역 (7단계)**: 익명 세션은 프로필이 없어 서버 S3 키와 학습 라벨이 `UNKNOWN`으로 남았다. 그래서 동의
  다음 칸에서 설치당 한 번 지역을 묻는다(`needsAnonymousRegion(region)` = 지역 없음). **동의 화면에서 무엇을 골랐든
  모두에게 묻는다 (KAN-274)**. 처음에는 동의한 사용자에게만 물었는데, 서버가 동의하지 않은 익명 세션도 음성 없이
  점수와 지역을 남기게 되면서 바뀌었다. 게이트 순서는 권한 → 동의 → **지역** → 점검 → 세션이다. 값은 같은 prefs의 키 `region`(`saveRegion`)에 `Region.name`으로 남고, 동의를 껐다 켜도
  지우지 않는다. 설정에서 바꾸는 UI는 없다.
- **재응시 직전에도 묻는다 (PR #22 리뷰)**: 시작 게이트의 지역 칸은 세션이 없을 때만 선다. 그런데 재응시는 세션을
  든 채 결과 화면에서 새 세션을 만들어서, 지역 없이 세션을 만든 사람(지역 화면이 생기기 전 빌드에서 넘어온 설치)이
  앱을 다시 시작하지 않고 재응시하면 지역을 묻지 못하고 라벨이 `UNKNOWN`으로 남았다. 그래서 재응시 본체(`proceedRetest`, iOS
  `TestFlowModel.startRetest()`)가 세션 요청과 잠금(`beginRetest()`) 앞에서 같은 판정(`needsAnonymousRegion`)을 보고,
  참이면 `retestRegionPending`을 세워 결과 화면 위에 지역 화면을 덮는다. [다음]을 누르면 지역을 저장하고 멈췄던
  재응시를 이어 간다. 광고는 그 앞에서 이미 끝났으므로 다시 보지 않는다. 웹 결과 화면은 광고 때와 같이 pending으로
  기다린다(시간 기반 해제가 없다). 지역 화면이 떠 있는 동안 톱니는 숨긴다(`nativeCovering`).
- **지역 화면** Android `auth/RegionSelectScreen.kt` (KAN-354 3단계부터, 그 전은 2열 칩 `AnonymousRegionScreen`): 회원의
  프로필 다음 화면과 같은 지도 화면이다(시안 s-13-region-select-maponly). 질문 「어느 지역 말씨가 몸에 배어 있나요?」,
  기본 선택 없음, 건너뛰기 없음, 고른 뒤 [다음] 활성은 웹 `RegionSelectScreen`과 같다. 칩 10개가 라디오 그룹이고 지도 면은
  스크린 리더에서 숨긴다. 경계는 정본 `docs/assets/region-map.svg`의 바이트 동일 사본 `app/src/main/assets/region-map.svg`를
  실행 때 읽어 `data-region`별 path로 나누고(`auth/RegionMap.kt` `parseRegionMap`), `PathParser`로 그린다. 사본이 정본과
  같은지는 `RegionMapTest`가 본다 — 정본을 바꾸면 사본도 `cp`로 다시 둔다.
- **본문 `region`**: 저장된 지역이 있으면 동의와 무관하게 싣는다 (KAN-274, `AnonymousVoiceConsentStore.region()`).
  없으면 키째 빠진다. 첫 응시와 재응시 둘 다. 계정 모드는 보내지 않는다(서버가 프로필 지역을 쓴다). 서버는 코드 10개만 받고
  그 밖은 400이다.
- **폴백에서 region은 유지한다 (KAN-274)**: 400 `VALIDATION_FAILED`로 동의 없이 다시 만들 때 동의 버전만 빼고
  `region`은 그대로 싣는다. 지역은 동의와 무관한 값이고, 동의 없는 익명 세션도 서버가 점수와 지역을 남긴다. 웹과 같다.

| | 계정 모드 (`LOGIN_ENABLED=true`, 기본) | 익명 모드 |
|---|---|---|
| 첫 화면 | 로그인 관문, 스플래시가 Refresh 확인을 기다림 | 곧장 인트로, 앱 시작 확인 없음 |
| 동의 저장 | 서버 계정 (`PUT\|DELETE /v0/users/me/voice-consent`) | 기기 로컬 prefs |
| 묻는 때 | 로그인 뒤 TestFlow 위 오버레이, 계정당 한 번 | 시작 게이트 권한 뒤, 설치당 한 번 |
| 세션 본문 `voiceConsentVersion` | 보내지 않음 (서버가 계정 값 사용) | 동의면 `VOICE_CONSENT_VERSION` |
| 출신 지역 | 추가 정보 프로필 다음 지역 화면(KAN-354, Android), 본문에 안 실음 | 모든 사용자에게 동의 다음 칸에서 설치당 한 번, 본문 `region` |
| 버전 출처 | 서버 `currentVersion` | 앱 상수 (400이면 폴백) |
| 설정 화면 | 계정·개인정보·로그아웃 | 개인정보만 |

계측 전용이라 단위 테스트가 덮지 못하는 곳: 시작 게이트의 동의·지역 단계, `AnonymousFlow`, 익명 설정 화면 결선.

### iOS 대응 (6·7단계)

규칙·문안·키 의미는 위와 같다. 판정과 저장소는 `AccenturyCore`에 두어 `swift test`로 돈다.

| Android | iOS |
|---|---|
| `build.gradle.kts` `loginEnabled()` → `BuildConfig.LOGIN_ENABLED` | xcconfig `LOGIN_ENABLED`(기본 `YES`, `Base.xcconfig`의 Local include 앞) → `Info-Debug.plist`·`Info-Release.plist` 둘 다 → `AppConfig.loginEnabled`(`#if DEBUG` 없음). 끄는 법은 `social-login.md` §5 |
| `AccenturyApplication` `if (LOGIN_ENABLED) authGate.retry()` | `AccenturyApp.init` `if AppConfig.loginEnabled { bootstrap }` — `AuthHub` static let을 깨우지 않아 Keychain 접근도 없다 |
| `MainActivity` `AuthGate` / `AnonymousFlow` 분기 | `ContentView.rootScreen`: `AuthGateView` / `AnonymousFlowView`(`Auth/AuthGateView.swift`) |
| `AnonymousVoiceConsentStore.kt` (prefs `voice_consent_anonymous`, 키 `asked`·`consented`·`region`) | `AccenturyCore/Auth/AnonymousVoiceConsentStore.swift` (UserDefaults `voice_consent_anonymous.asked`·`.consented`·`.region`, `@MainActor ObservableObject`) |
| `anonymousVoiceConsentVersion(consented)` | `anonymousVoiceConsentVersion(consented:)` (같은 파일) |
| `needsAnonymousRegion(region)`·`saveRegion` (7단계, KAN-274에서 동의 조건 제거) | `needsAnonymousRegion(region:)`·`saveRegion(_:)` (같은 파일) |
| `auth/RegionSelectScreen.kt`(KAN-354 지도 화면, 옛 `AnonymousRegionScreen.kt`·`REGION_DISPLAY_ORDER`) | `Accentury/Auth/AnonymousRegionScreen.swift`·`regionDisplayOrder` (`ChoiceButton` 재사용) |
| `VOICE_CONSENT_VERSION`·`VOICE_CONSENT_DETAILS_ANONYMOUS`·`VOICE_CONSENT_SETTING_CAPTION_ANONYMOUS` | `voiceConsentVersion`·`voiceConsentDetailsAnonymous`·`voiceConsentSettingCaptionAnonymous` (`VoiceConsentText.swift`) |
| `SessionClient.create(..., voiceConsentVersion, region)`·`createWithConsentFallback(..., region)`·`CODE_VALIDATION_FAILED` | 프로토콜 요구사항 5인자 `create`(7단계에 `region` 추가), 확장 `createWithConsentFallback`, `codeValidationFailed` (`Session/SessionClient.swift`). 4인자 이하 `create`는 확장 오버로드 |
| TestFlow `anonymousConsent` 인자, when 체인 동의·지역 단계 | `TestFlowModel(anonymousConsent:)`·`needsAnonymousConsent`·`needsAnonymousRegion`, `TestFlowView` overlay 사슬의 권한과 점검 사이(동의 → 지역) |
| plain `OkHttpClient()` | `TestFlowModel.defaultSessionClient()`가 `loginEnabled == false`면 plain `URLSessionSessionClient(baseURL:)` (`-StubSession`은 그대로 우선) |
| `AnonymousSettingsScreen` | `SettingsScreen.swift` `AnonymousSettingsScreen` |

저장소 변화는 `TestFlowModel`이 `objectWillChange`로 다시 알린다. 그래서 `TestFlowView`는 모델만 보고도 고른 즉시
동의 단계를 걷는다. `TestFlowView`의 톱니는 시작 게이트 동안 이미 숨으므로(`nativeCovering`) 동의 단계에서도 안 보인다.

## iOS (3·6단계)

6단계(익명 모드)는 위 「iOS 대응」이다. `VoiceConsentScreen`의 `onConsent`가 `Bool`을 돌려주고 `details`를
받도록, `VoiceConsentSection`이 `consented: Bool?`·`onChange: (Bool) async -> Bool`을 받도록 Android처럼 일반화됐다.

Android와 같은 상태 모양, 메서드 이름, 문안을 옮겼다. 상태 흐름·로컬 플래그·설정 토글의 규칙은 위 Android 절과
같다. 판정과 저장소는 `AccenturyCore`에 두어 `swift test`로 돈다.

| Android | iOS |
|---|---|
| `AuthApi.kt` `VoiceConsent`·`consentToVoice`·`withdrawVoiceConsent` | `AccenturyCore/Auth/AuthApi.swift` 같은 이름 (`consentToVoice(version:)`) |
| `AuthGateState.SignedIn(user, voiceConsent)` | `.signedIn(AuthUser, voiceConsent: VoiceConsent?)` |
| `AuthGateController.kt` `withVoiceConsent`·`setVoiceConsent`·`reloadVoiceConsent` | `AuthGateController.swift` 같은 이름 |
| `VoiceConsentPromptStore.kt` (prefs 파일 `voice_consent_prompt`, 키 = id) | `AccenturyCore/Auth/VoiceConsentPrompt.swift` `UserDefaultsVoiceConsentPromptStore` (키 `voice_consent_prompt.<id>`) |
| `shouldPromptVoiceConsent(state, wasPrompted)` | `shouldPromptVoiceConsent(state:wasPrompted:)` (같은 파일) |
| `VoiceConsentText.kt` `VOICE_CONSENT_*` | `AccenturyCore/Auth/VoiceConsentText.swift` `voiceConsent*` (낙타 표기, 문장은 같다) |
| `VoiceConsentScreen.kt` | `ios/Accentury/Auth/VoiceConsentScreen.swift` |
| `MainActivity.kt` `AuthGate` 오버레이 | `AuthGateView.swift` `SignedInScreen`의 `ZStack` |
| `SettingsScreen.kt` `VoiceConsentSection` | `SettingsScreen.swift` `VoiceConsentSection` |
| `MainActivity.kt` 권한 안내 세 곳 | `Permission/PermissionGateView.swift` 세 곳 (문장 같음) |

UserDefaults 키 이름은 광고 동의(`ad_consent.state`)와 같은 규칙이다. iOS에는 prefs 파일 단위가 없어 파일명과
키를 점으로 이었다.

### 체크 칸

동의 화면의 체크 칸은 `Toggle`이 아니다. 로그인 화면 필수 동의 줄과 같은 그림(`ConsentCheckMark`, 22pt 잉크 1 테두리 칸에
체크하면 크림 4 띠 안쪽 벽돌 칸, KAN-355 시안 `.p1-check`)을 단 `Button`이다. iOS `Toggle`은 스위치로 그려져 "이 문장에 동의한다"는 뜻이 흐려진다. 한 앱에서
동의 칸이 두 모양이 되는 것도 피했다. 접근성은 로그인 `ConsentRow`와 같다. 줄 전체가 한 요소로 읽히고 체크하면
"선택됨"이 붙는다. 설정 화면의 켜고 끄기는 스위치 자리라 `Toggle`(잉크 색)을 그대로 쓴다. Android는 KAN-354부터 Material `Switch` 대신 시안 s-11-settings `.switch`를 그린 `PaperSwitch`(38×24 네모 트랙)이고, 읽기·누름은 행의 `toggleable`(`Role.Switch`)이 맡는다.

### 마이크 권한 설명 (plist)

`Info-Release.plist`·`Info-Debug.plist`의 `NSMicrophoneUsageDescription`을 조건부 문장으로 바꿨다.

```
억양 분석을 위해 녹음한 목소리를 Accentury가 운영하는 서버(AWS 서울)로 보내요. 따로 동의하지 않으면 분석 뒤 바로 삭제돼요.
```

KAN-366 PR #90 리뷰(2026-11-26 팀 결정)로 수신처를 넣었다. 옛 문구는 「억양 분석을 위해 마이크로 목소리를 녹음해요. 따로 동의하지 않으면 녹음은 분석 뒤 바로 삭제돼요.」였다.

심사 가이드라인 5.1.1(ii)의 목적 문자열이라 처분이 사실과 맞아야 한다(`app-store-listing.md` §5).

## 동의하지 않은 익명 세션 (KAN-274)

동의하지 않아도 익명 세션(웹, 로그인을 끈 앱)의 분석 결과는 음성 없이 남는다. 서버가 분석이 끝난 음성 문항마다
라벨 JSON 하나를 별도 접두에 쓴다. 클라이언트가 할 일은 지역을 동의와 무관하게 싣는 것뿐이다.

| | 동의한 익명 세션 | 동의하지 않은 익명 세션 |
|---|---|---|
| S3에 남는 것 | WAV와 라벨 JSON 한 쌍 | 라벨 JSON 하나 (음성 없음) |
| 키 | `<env>/<region>/<testVersion>/<sessionId>/<itemId>/<analysisJobId>.wav`와 `.json` | `<env>/_no-audio/<region>/<testVersion>/<sessionId>/<itemId>/<analysisJobId>.json` |
| JSON의 `audioStored` | `true` | `false` |
| JSON의 동의 버전과 동의 시각 | 있음 | 없음 |
| 식별자 | 원문 그대로 | 원문 그대로 |

음성 트리와 접두를 가른 이유는 음성 트리의 칸이 언제나 WAV와 JSON 한 쌍이라는 규약을 지키기 위해서다. 같은 트리에
JSON만 있는 칸이 섞이면 학습 쪽 코드가 JSON을 보고 없는 WAV를 찾는다. `_no-audio`는 환경 접두 아래라 backend의 쓰기
권한과 버킷 정책이 그대로다. 로그인한 계정 세션은 동의하지 않으면 아무것도 남기지 않는다. 관리자 토큰으로 만드는
합성 트래픽 세션(배포 스모크, `scripts/e2e_smoke.py`)도 라벨을 남기지 않는다. 그래서 `_no-audio` 저장을 실증할
때는 관리자 토큰을 쓰지 않는 웹 E2E로 한다.

## 검증

### 로컬 (2026-10-06)

| 대상 | 결과 |
|---|---|
| 웹 vitest | 76 파일 1184 passed |
| 웹 `tsc --noEmit` · `tsc -p e2e --noEmit` | 오류 0 |
| Android `:app:testDebugUnitTest` | 635 tests, 실패 0 |
| iOS `swift test` (`AccenturyCore`) | XCTest 628 tests, 실패 0 |
| iOS 6단계 `swift test` · 앱 타깃 `AccenturyTests` | 642 tests · 191 tests, 실패 0 |
| e2e 전체 (격리 스택) | 7 passed, 1 skipped(retake) · `E2E_VOICE_CONSENT=true` full-run 2 passed |

e2e는 서버 origin/Dev(KAN-269 포함)를 `git archive`로 풀어 띄운 격리 스택에서 돌렸다. 로컬 서버 체크아웃의 작업
트리를 바꾸지 않으려고 그렇게 했다. DB·Redis는 서버 `backend/docker-compose.yml`을 compose 프로젝트 이름
`kan270e2e`로, AI는 가짜 엔진 uvicorn(8000), 백엔드는 bootRun(CORS 5174, `ai-token` 인자)이다. 새 DB의 활성 정의는
`gn-2026.09.4`(10문항)라 완주 스펙이 7문항 캡션을 못 찾아 깨진다. **`active_test_version`을 `gn-2026.10.1`로 돌려야
통과한다**(운영은 `PUT /admin/v0/active-version`). 로컬 서버에는 training 버킷을 설정하지 않는다. 그래서 동의 판도
실 S3에 아무것도 쓰지 않고, 로컬 판이 보는 것은 동의 본문·201·완주·sessionId 로그까지다. 끝나면
`docker compose -p kan270e2e down -v`.

동의 판과 미동의 판을 한 번씩 돌린 뒤 DB `test_session.voice_consent_version`을 직접 봤다. 동의 판 세션에는
`2026-10-04`가 들어갔고 미동의 판 세션은 비어 있었다. 서버가 체크 여부를 세션에 그대로 남긴다는 뜻이다.

### 배포 환경 저장 확인 (AC 6)

이 절차는 원래 staging을 겨눴다. staging은 2026-12에 없앴고(KAN-372) 배포 환경은 prod 하나다. prod 서버는
음성 버킷 `accentury-voice-668774618333`에 key-prefix `prod`로 저장한다.

prod에서 돌리면 테스트 세션이 실사용 집계(DB, GA4)에 섞이고, 동의 판의 테스트 음성이 서비스 음성 버킷에
남는다. 음성 데이터는 어떤 이유로도 지우지 않는다. 로컬 판은 S3 저장까지 보지 못하므로, 저장 경로(서버
`TrainingSample`, 버킷 설정)를 바꾼 변경을 확인할 때만 아래 순서를 prod에서 돌린다.

S3 키 모양은 다음과 같다. 분석이 종결된 음성 문항마다 WAV와 라벨 JSON이 한 쌍으로 남는다.

```
<prefix>/<region|UNKNOWN>/<testVersion>/<sessionId>/<itemId>/<analysisJobId>.{wav,json}
예) prod/<지역코드 또는 UNKNOWN>/gn-2026.09.4/s_…/v116/a_….json
```

`UNKNOWN`은 세션에 저장된 region이 없거나 코드 10개 밖일 때다. 웹과 앱 익명 모드 모두 지역을 싣고 오므로,
지역 스위치가 남은 옛 웹 번들이나 전송 오류로 값이 빠진 세션만 여기로 모인다(서버 `Region.forStorage`가 접고 `TrainingSample.keyPrefix`가 키 첫 조각으로 쓴다).

세션 id와 작업 id는 원래 값이 `s_`·`a_`로 시작한다. 키 조각은 그 값 그대로다(서버 `TrainingSample.keyPrefix`). 그래서
스펙 로그의 `sessionId=s_…`를 그대로 grep하면 된다.

순서는 이렇다. 웹 주소는 `accentury.app`이다.

1. Release 병합 뒤 웹과 서버의 prod 배포가 성공했는지 확인한다(Actions).
2. 동의 판으로 완주하고, 로그의 `[e2e] sessionId=<id> voiceConsent=true`에서 id를 얻는다.
3. 그 id로 S3를 조회해 음성 문항 수만큼 `.wav`·`.json` 쌍이 있는지 본다. 저장은 분석 종결 뒤 비동기라 첫 `aws s3 ls`가
   비면 30초~1분 뒤 다시 조회한다. 웹은 늘 지역 화면을 지나므로
   `<region>` 자리는 스펙이 고른 지역 코드다.
4. 대조군으로 `E2E_VOICE_CONSENT` 없이 한 번 더 완주한다. 그 sessionId는 S3에 **없어야** 한다.
5. 앱 계정 경로는 수동이다. 릴리스 빌드(Play 테스트 트랙 또는 TestFlight)에서 로그인하고 동의한 뒤
   완주하고, 같은 방식으로 조회한다. 앱 세션 id는 기기 로그나 서버 로그에서 얻는다.

AWS 자격 증명 전제: 새 계정에서 버킷 목록을 조회할 수 있는 프로필이어야 한다(`aws sts get-caller-identity`로 계정
668774618333 확인). 아래 `aws s3 ls`는 목록만 보므로 `s3:ListBucket` 권한이면 되고, 객체 내용 읽기는 버킷 정책이
IAM 사용자 `accentury_admin` 하나로 막는다.

```bash
cd web
E2E_BASE_URL=https://accentury.app E2E_VOICE_CONSENT=true npx playwright test full-run -g "웹 단독 완주"
aws s3 ls s3://accentury-voice-668774618333/prod/ --recursive | grep "/<sessionId>/"

# 대조군: grep 결과가 비어야 한다.
E2E_BASE_URL=https://accentury.app npx playwright test full-run -g "웹 단독 완주"
aws s3 ls s3://accentury-voice-668774618333/prod/ --recursive | grep "/<sessionId>/"
```

