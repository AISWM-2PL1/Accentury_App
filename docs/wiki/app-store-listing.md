# App Store Connect 등록과 개인정보 라벨 (KAN-175)

App Store Connect에서 사람이 채워야 하는 값의 **정본**이다. Play 쪽 짝은
[`play-store-listing.md`](play-store-listing.md)(KAN-174)이고 절 구조를 일부러 맞췄다 —
두 스토어의 답이 갈리는 자리를 나란히 놓고 봐야 신고 불일치를 잡는다.

> **근거 문서와 코드가 두 레포에 나뉘어 있다.** 개인정보처리방침·이용 후기 문서와 서버·AI·
> 인프라 코드는 KAN-221 분리로 Accentury_Server에 있다. 이 문서는 그런 자리를 레포 이름을
> 앞에 붙여 가리키고 상대 링크를 걸지 않는다 (`README.md` 「다른 레포와 맞물린 파일」).

> **이 문서의 `play-store-listing.md` 링크는 KAN-174가 머지되기 전까지 죽어 있다.** 그 파일은
> 아직 브랜치 `feature/KAN-174-play-console-listing`에만 있고 Dev에 없다
> (Accentury_Server `docs/wiki/privacy-policy.md` §2가 같은 사정을 적고 있다). 인용한 내용은
> 2026-09-22 시점의 그 브랜치본이다.

콘솔 조작 자체는 자동화하지 않는다. 등록비 결제, 계약 동의, 심사 제출은 계정 소유자가 직접
하는 일이다. 레포가 맡는 몫은 **붙여 넣을 문안과 그 문안이 실제 동작과 맞는지의 근거**다.

Play와 갈리는 가장 큰 자리가 §6이다. Play의 데이터 안전에는 「일시적으로만 처리되며 저장되지
않음」 체크박스가 있지만 App Store 라벨에는 그런 칸이 없다. 애플은 그 사정을 **「수집」의 정의
자체**로 처리한다. 그래서 음성 항목의 답이 두 스토어에서 다르게 나온다.

**2026-10-04 갱신 (KAN-269).** 음성 저장과 AI 모델 학습 활용에 선택 동의한 이용자의 음성은 이제
서버에 보관한다. 그래서 「음성은 수집하지 않는다」였던 답이 뒤집혔다. 바뀐 자리는 §3 설명 문안, §5 마이크
고지 대조, §6 라벨의 오디오 행, §8 심사 노트의 음성 문단이다.

**2026-11-02 갱신 (KAN-304).** 빌드 13이 2026-10-30에 가이드라인 5.1.1(i)·5.1.2(i)로 거절됐다. 사투리
번역기가 입력 문장을 Google LLC의 Gemini API로 보내면서 화면에서 누구에게 보내는지 밝히지 않고 먼저
허락도 받지 않았다는 지적이다. 바뀐 자리는 §6.3 ⑦(번역기 입력 문장), §8 심사 메모의 번역기 문단과
영어 메모의 7문항 교정, §10 선행 조건 행, 새 §11 거절 이력과 Resolution Center 회신문이다. 옛
§11 「관련」은 §12로 밀었다.

## 1. 계정과 일정

| 항목 | 값 |
|---|---|
| 개발자 계정 | **이성주 개인 계정**. 팀 ID `559P9SYY57` |
| 등록비 | 연 99달러 (Apple Developer Program, 매년 갱신) |
| 번들 ID | `com.accentury.app` (`ios/Accentury/Config/Base.xcconfig`, Android `applicationId`와 같다) |
| 앱 레코드 | KAN-108에서 생성 완료. TestFlight에 1.0 빌드 **7**까지 올라가 있다 (빌드 6은 C2 아이콘, 빌드 7이 확정 도상 D3, 둘 다 2026-09-23 러너에서 업로드) |
| 숫자 Apple ID | **아직 모른다** — `id<숫자>` 자리표시자. 앱 레코드 › 앱 정보 › 일반 정보 › Apple ID에서 확인해 이 표와 §3의 스토어 URL에 적는다 |
| 마케팅 버전 | `1.0` (`MARKETING_VERSION`) |
| 빌드 번호 | `CURRENT_PROJECT_VERSION` = **18**(2026-11-25, KAN-366). 현재 저장소 번호는 19(2026-12-06, KAN-369 Android 전용 업데이트, iOS 미업로드 — 제출·심사 빌드는 18 그대로). 17은 2026-11-20 5.1.1(i)·5.1.2(i)로 거절됐고(§11), 18은 음성 동의 시트·마이크 사전 안내에 녹음 수신처(자체 서버·AWS 서울, 외부 AI 미전송)를 넣은 재제출 빌드다. 빌드 18 제출 당시 Android `versionCode`도 18이었다(지금 저장소 값은 19). 17은 2026-11-18에 올렸다(PR #87). 16은 2026-11-18 심사 제출 때 업로드 검사 ITMS-91064(앱 매니페스트 `NSPrivacyTracking` true·추적 도메인 없음)로 「잘못된 바이너리」 처리돼 번호가 소모됐다(§11). 17은 매니페스트만 고친 빌드다. 16은 2026-11-10 KAN-330에서 올렸다. 15는 2026-11-09에 거절됐고(§11), 16이 그 대응(성별 선택·게스트 둘러보기·ATT 사전 시트 [계속]·마이크 [계속]·개인정보 매니페스트·광고 신고·애플 시스템 버튼)을 담은 재제출 빌드다. 빌드 13(KAN-224 iOS 외관 라이트 고정)은 2026-10-22 제출 빌드로 번호가 소모됐고 2026-10-30에 거절됐다. 14는 2026-10-25 CI(ios-release run 40174171160, Dev dispatch)의 TestFlight 업로드로 소모됐다(KAN-292 R8 대응, 미제출, KAN-304·315 미포함). 15가 KAN-304·KAN-315 리젝 대응(번역기 Gemini 고지·동의 시트, 홈 광고 동의 시트, 설정 「맞춤형 광고 설정」 행·ATT 재허용 경로)을 담은 재제출 빌드다(2026-11-04 결정, §11). Android `versionCode`와 같은 값을 같은 커밋에서 올린다 — `AccenturyCoreTests/ReleaseVersionParityTests`가 대조한다 |

**개인 계정이라 나중에 옮기려면 App Transfer 절차를 밟는다.** 팀·법인 명의로 넘기는 것은
계정 사이의 앱 이전이고, 애플이 요구하는 조건(미해결 계약 없음, 양쪽 계정의 법적 동의 등)을
다 만족해야 통과한다. 지금 단계에서 막지는 않지만, 사업자 등록이 생기는 시점에 한 번은
지나가야 하는 길이라 여기 적어 둔다.

### Play와 다른 점 — 12명 x 14일이 없다

App Store에는 Play의 비공개 테스트 강제 요건에 해당하는 것이 **없다.** 개인 계정이어도
테스터 숫자나 기간이 프로덕션 제출을 막지 않는다. 그래서 KAN-174의 임계 경로였던
「테스터 12명 모으기」가 이 티켓에는 없다.

대신 다른 문이 하나 있다. **TestFlight 외부 테스트(External Testing)를 쓰려면 베타 앱 심사
(Beta App Review)를 통과해야 한다.** 내부 테스트(계정에 등록된 사용자 최대 100명)는 심사
없이 바로 돌지만, 링크나 이메일로 팀 밖 사람에게 뿌리려면 그 빌드가 한 번 심사를 받는다.
지금 TestFlight 확인은 전부 내부 테스트 경로였다(`docs/wiki/ios-port.md` §7).

일정의 변수는 **심사 대기 시간 하나**다. 신규 앱 심사는 보통 하루 안쪽이지만 보장된 값이
아니고, 반려되면 그 사이클이 한 번 더 돈다. §10의 선행 조건이 다 닫힌 날 제출하면 그 다음
주에 게시된다고 보면 큰 틀에서 맞는다.

## 2. 서명과 빌드 경로

**로컬과 CI가 같은 경로를 쓴다.** 무서명 아카이브를 만들고 export 단계에서 재서명한다
(`docs/wiki/ios-port.md` §7 「TestFlight 서명」).

```sh
xcodebuild archive … CODE_SIGNING_ALLOWED=NO
codesign --remove-signature <아카이브>/…/Accentury.app/Frameworks/*.framework   # ← export 전에
codesign --force --sign - --entitlements Accentury/Accentury.entitlements <아카이브>/…/Accentury.app   # ← 그다음
xcodebuild -exportArchive -exportOptionsPlist ios/ExportOptions.plist -allowProvisioningUpdates
```

### 링커 서명 제거 — export 앞의 한 줄

**무서명 아카이브에도 서명이 하나 남는다.** `CODE_SIGNING_ALLOWED=NO`는 우리가 서명하지 말라는
뜻이지 바이너리에 서명이 없다는 뜻이 아니다. SwiftPM이 끌어오는 바이너리 xcframework 넷
(`GoogleMobileAds` · `UserMessagingPlatform` · `GoogleAppMeasurement` · `FirebaseAnalytics`)은
원본이 무서명이라(`code object is not signed at all`) **링커가** `flags=0x20002(adhoc,linker-signed)` ·
`Identifier=arm64-apple` 서명을 붙여 앱 번들에 넣는다.

export 재서명은 CodeDirectory 식별자를 번들 ID로 바꾸지만 **designated requirement는 물려받은
`identifier "arm64-apple"` 그대로**다. 애플 업로드 검증은 DR을 보므로 거절한다:

```
Invalid Signature. Code failed to satisfy specified code requirement(s). The file at path
"Accentury.app/Frameworks/GoogleMobileAds.framework/GoogleMobileAds" is not properly signed.
```

**`codesign --verify --deep --strict`는 이걸 통과시킨다.** 서명 자체는 유효하고 봉인 해시도 맞다 —
틀린 것은 「이 코드가 만족해야 하는 요구사항」이고 그걸 보는 것은 애플 업로드뿐이다. 그래서 4단계의
검증 스텝(Authority·WEB_URL·키)이 전부 통과한 산출물이 업로드에서 떨어졌다.

고침은 **아카이브 뒤·export 앞에** 프레임워크 서명을 통째로 지우는 것이다. 물려받을 서명이 없으면
export가 DR을 번들 식별자에서 새로 만든다. export 뒤에 손대면 이미 서명된 `.ipa`를 다시 뜯는 일이
되고 재서명을 직접 해야 한다.

| 실패한 대안 | 왜 안 되나 |
|---|---|
| 아카이브를 ad-hoc으로 서명해 링커 서명을 덮기 (`CODE_SIGN_IDENTITY=- CODE_SIGNING_REQUIRED=NO`) | `error: Ad Hoc code signing is not allowed with SDK 'iOS 26.5'` — 아카이브 자체가 막힌다 |

**왜 지금까지 안 터졌나.** TestFlight 빌드 5(2026-09-01)까지는 임베디드 바이너리 프레임워크가
아예 없었다 — Firebase가 9/5, AdMob이 9/11에 들어왔고 그 뒤로 업로드까지 가 본 적이 없었다.

### entitlement 싣기 — 그다음 한 줄 (2026-10-07)

**무서명 아카이브는 entitlement도 export에 넘기지 못한다.** export는 아카이브된 앱의 기존 서명에 실린
entitlement를 읽어 배포용으로 고쳐(`application-identifier`·`get-task-allow` 등) 재서명한다. 서명이
없으면 읽을 것이 없어 기본 넷(`application-identifier`·`beta-reports-active`·`team-identifier`·
`get-task-allow`)만 남는다. `Accentury.entitlements`의 Sign in with Apple과 Associated Domains는
조용히 빠지고 빌드는 성공한다.

2026-10-07 Release 실행이 「산출물 검증」의 applesignin 검사에서 멈춰 드러났다. 09-29 성공 빌드의
`.ipa`를 대조하니 프로비저닝 프로파일에는 두 권한이 다 있었다(콘솔 설정은 정상). 서명된 앱에만
없었다. 그러니 이 경로로 만든 릴리스 빌드는 전부 Universal Links 권한 없이 나갔다 (`app-links.md` §6).

고침은 링커 서명을 지운 뒤 앱 바깥 껍데기를 entitlements 파일과 함께 ad-hoc 서명하는 것이다.
`--deep`은 쓰지 않는다 — 지운 프레임워크를 다시 서명하면 위 DR 함정이 돌아온다. 파일에 빌드 설정
변수(`$(...)`)가 없어 그대로 넘긴다.

로컬 실험(Xcode 26.6, 같은 무서명 아카이브 둘): 이 줄을 넣은 export의 `.ipa`는 `Apple Distribution:
Seongju Lee (559P9SYY57)` 서명에 applesignin·associated-domains(두 호스트)·`application-identifier`·
`get-task-allow=false`가 실리고 DR은 앱·프레임워크 넷 모두 자기 `CFBundleIdentifier`였다. 이 줄 없이
export하면 기본 넷만 남았다.

| 버린 대안 | 왜 안 되나 |
|---|---|
| 아카이브에서 Xcode가 ad-hoc 서명 (`AD_HOC_CODE_SIGNING_ALLOWED=YES CODE_SIGN_IDENTITY=- CODE_SIGN_STYLE=Manual`, `CODE_SIGNING_REQUIRED=NO`를 더해도) | `error: "Accentury" requires a provisioning profile` — 프로파일이 필요한 권한이 든 entitlements라 Xcode가 프로파일 없이 서명하지 않는다 |
| 러너에서 자동 서명 archive | 실행마다 "Created via API" 개발 인증서가 팀에 쌓인다 (기기는 2026-10-01에 1대 등록됐지만 이 문제는 남는다) |
| p12·프로파일을 시크릿으로 두는 수동 배포 서명 | 시크릿이 늘고 인증서·프로파일 갱신을 사람이 챙겨야 한다 |

export 설정은 `ios/ExportOptions.plist`가 정본이다 (KAN-175 3단계에 신설). 전체 명령과
아카이브에 같이 줘야 하는 값들(AdMob·카카오)은 `ios/README.md` 「릴리스 아카이브 · TestFlight」에 있다.

이 경로를 고른 이유는 **팀에 등록된 기기가 0대**라서다. 자동 서명 `archive`는 개발용
프로비저닝 프로파일을 만들려다 `Your team has no devices from which to generate a
provisioning profile`로 막힌다. export 단계는 기기 목록을 보지 않고 App ID·Apple
Distribution 인증서·`iOS Team Store Provisioning Profile`을 스스로 만들어 재서명하므로
기기 0대를 그대로 통과한다.

CI가 그 경로를 그대로 쓰려면 App Store Connect API 키가 필요하다. 4단계가 만드는
워크플로는 **아래 세 이름**을 쓴다.

| 시크릿 이름 | 값 |
|---|---|
| `ASC_API_KEY_BASE64` | `.p8` 개인키 파일을 base64로 인코딩한 문자열 |
| `ASC_API_KEY_ID` | 키 ID (10자 영숫자) |
| `ASC_API_ISSUER_ID` | Issuer ID (계정 단위 UUID) |

발급 위치는 App Store Connect › **사용자 및 액세스 › 통합 › App Store Connect API**다.
역할은 **App Manager** 이상이면 된다(Admin까지 줄 이유가 없다). `.p8` 파일은 **생성 직후
한 번만 내려받을 수 있고** 다시 받을 수 없다 — 잃으면 키를 폐기하고 새로 만든다.

보관 위치는 KAN-163의 안드로이드 키스토어와 같은 규칙이다: **레포 밖**, GitHub 시크릿과
계정 소유자 로컬 두 곳. `.p8`을 레포에 넣으면 그것만으로 TestFlight 업로드 권한이 새어 나간다
(`docs/wiki/android-release-signing.md`).

TestFlight 업로드는 워크플로의 `workflow_dispatch` 입력 `upload` 스위치로 켠다. **기본은
꺼짐**이다 — 아카이브가 되는지 보려고 돌린 CI가 TestFlight에 빌드를 밀어 올리면 빌드 번호만
버려진다.

### 릴리스 워크플로 (`.github/workflows/ios-release.yml`)

4단계에서 신설했다. 안드로이드 짝은 `.github/workflows/app-release.yml`이고
(`android-release-signing.md` §3) 러너가 갈려서(ubuntu / macos) 파일을 나눴다 — 한 잡에
두 플랫폼을 넣을 수 없고, 잡을 나눌 바에는 파일을 나누는 편이 `paths` 필터도 concurrency
그룹도 따로 잡힌다.

트리거는 **`Release` 브랜치 푸시**(`ios/**`와 이 워크플로 파일만) + **수동 실행**이다. 겹친
실행은 취소하지 않고 기다린다. 수동 실행에만 입력이 둘 있다 — app-release.yml이 입력을 하나도
두지 않은 것과 갈리는 자리인데, 그쪽은 늘 같은 일을 하고 이쪽은 실행마다 갈리는 결정이 둘이다.

| 입력 | 기본 | 무엇 |
|---|---|---|
| `upload` | **꺼짐** | 켜면 TestFlight까지 올린다. 기본을 끈 이유는 빌드 번호가 소모품이 아니어서다 — 아카이브가 되는지 보려고 돌린 실행이 올라가면 그 번호는 영영 다시 못 쓴다 |
| `allow_test_ads` | **꺼짐** | 켜면 AdMob 빗장을 풀고 `Base.xcconfig`의 Google 테스트 ID로 빌드한다. 광고 시크릿 셋이 없는 동안 「아카이브·서명 경로가 사는가」만 보려는 스위치다. `upload`와 함께 켜면 **첫 스텝에서 실패**한다 (테스트 광고 빌드를 TestFlight에 올리면 AdMob 정책 위반이고 빌드 번호만 버린다) |

13스텝: ① checkout ② 도구 버전 ③ **입력·시크릿 검사**(20분 아카이브를 태우기 전에) ④ 짧은 SHA
⑤ ASC `.p8`을 `$RUNNER_TEMP`에 base64 디코딩(체크아웃 밖 — 레포 안에 두면 아티팩트에 딸려 나갈 수
있다) ⑥ `xcodebuild archive … CODE_SIGNING_ALLOWED=NO` ⑦ **임베디드 프레임워크 링커 서명 제거**
(위 「링커 서명 제거」) ⑧ **앱에 entitlement 싣기**(위 「entitlement 싣기」) ⑨ `-exportArchive`로
재서명·`.ipa` ⑩ **산출물 검증**(entitlement에 applesignin과 entitlements 파일의 `applinks:` 호스트 전부 포함)
⑪ 아티팩트 업로드 ⑫ TestFlight 업로드(`upload`가 켜진 실행만) ⑬ 실행 요약.

**⑥⑦⑧⑨는 `ios/README.md` 「아카이브 → export」와 같은 명령이다.** 로컬과 CI가 갈리면 한쪽에서만
재현되는 서명 문제를 쫓게 된다.

#### 시크릿

| 이름 | 값 | 어디서 얻나 | 누가 |
|---|---|---|---|
| `ASC_API_KEY_BASE64` | `.p8` 개인키를 base64 한 줄로 | App Store Connect › 사용자 및 액세스 › 통합 › App Store Connect API (역할 **App Manager**). `.p8`은 생성 직후 한 번만 받을 수 있다 | 계정 소유자 |
| `ASC_API_KEY_ID` | 키 ID (10자 영숫자) | 같은 화면의 키 목록 | 계정 소유자 |
| `ASC_API_ISSUER_ID` | Issuer ID (계정 단위 UUID) | 같은 화면 상단 | 계정 소유자 |
| `ADMOB_IOS_APP_ID` | AdMob **iOS 앱**의 앱 ID | AdMob 콘솔 › 앱 › 앱 설정 (`ads-admob.md` §7.2) | 계정 소유자 |
| `ADMOB_IOS_INTERSTITIAL_ID` | iOS 전면 광고 단위 ID | AdMob 콘솔 › 광고 단위 | 계정 소유자 |
| `ADMOB_IOS_REWARDED_ID` | iOS 보상형 광고 단위 ID | AdMob 콘솔 › 광고 단위 | 계정 소유자 |
| `KAKAO_NATIVE_APP_KEY` | 카카오 네이티브 앱 키 | **이미 등록돼 있다** (KAN-163에서 안드로이드용으로 등록한 것과 같은 값) | 등록 완료 |
| `GOOGLE_IOS_CLIENT_ID` | 구글 "iOS" OAuth 클라이언트 ID (KAN-224) | Google Cloud Console › 사용자 인증 정보 (`social-login.md` §3) | 계정 소유자 |
| `GOOGLE_SERVER_CLIENT_ID` | 구글 "웹 애플리케이션" 클라이언트 ID | 같은 화면. **안드로이드와 공유하는 시크릿** | 계정 소유자 |
| `GOOGLE_REVERSED_CLIENT_ID` | iOS 클라이언트 ID를 거꾸로 쓴 URL 스킴 | iOS 클라이언트 상세의 "iOS URL 스킴" | 계정 소유자 |
| `NAVER_CLIENT_ID` · `NAVER_CLIENT_SECRET` | 네이버 로그인 앱의 Client ID·Secret | 네이버 개발자 센터 › Application. **안드로이드와 공유하는 시크릿** | 계정 소유자 |
| `NAVER_URL_SCHEME` | 네이버 앱 로그인이 돌아올 스킴 | 네이버 개발자 센터 앱의 iOS 설정 "URL Scheme"과 같은 값 | 계정 소유자 |

**워크플로가 읽는 시크릿은 총 13개**다 — ASC 셋 + AdMob iOS 셋 + 카카오 1 + 로그인 IdP 여섯(KAN-224).
`KAKAO_NATIVE_APP_KEY`는 KAN-163에서 안드로이드용으로 등록해 둔 것을 그대로 쓰고, 로그인 셋 중
`GOOGLE_SERVER_CLIENT_ID`·`NAVER_CLIENT_ID`·`NAVER_CLIENT_SECRET`도 안드로이드 릴리스와 같은 시크릿이다.
로그인 셋은 `upload`·`allow_test_ads`와 무관하게 늘 필요하고, 아카이브가 `REQUIRE_IDP_CONFIG=YES`로 빈 값을 막는다.
카카오 키가 플랫폼별로 갈리지 않는 것은 카카오 콘솔이 앱 하나에 네이티브 앱 키 하나를 주고
iOS 번들 ID·안드로이드 패키지명을 그 아래 등록하기 때문이다. 안드로이드 릴리스 워크플로와
같은 시크릿을 공유한다.

**AdMob 셋에만 `_IOS_` 접두가 붙는 이유.** 저장소 시크릿은 평면 이름공간인데 AdMob 콘솔의 iOS
앱은 안드로이드 앱과 별개 레코드라 ID도 별개다. 안드로이드 쪽이 `ADMOB_APP_ID` 등으로 먼저
자리를 잡았으므로(`ads-admob.md` §3.1), 플랫폼을 이름에 박지 않으면 둘 중 하나가 남의 ID로
빌드된다. 워크플로 안에서는 이 셋을 `ADMOB_APP_ID` 등 xcconfig가 아는 이름으로 바꿔 넘긴다.

**ASC 키 셋은 `upload`를 꺼도 필요하다.** export 단계가 무서명 아카이브를 재서명하며 App ID·
Apple Distribution 인증서·프로비저닝 프로파일을 스스로 만드는데, 그 통신에 자격 증명이 있어야
한다 — 로컬에서는 Xcode에 로그인된 Apple ID가 그 자리를 채우지만 러너에는 계정이 없다.
`xcodebuild`에 넘기는 옵션은 `-authenticationKeyPath` · `-authenticationKeyID` ·
`-authenticationKeyIssuerID` 셋이고, `-allowProvisioningUpdates` 항목이 이 셋을 요구한다고
`xcodebuild -help`가 적고 있다 (Xcode 26.6 / 17F113).

#### AC 대응

| AC | 워크플로가 하는 일 |
|---|---|
| 배포 인증서로 서명됐다 | `.ipa`를 풀어 `codesign -dv --verbose=4`의 Authority가 `Apple Distribution`이고 팀이 `559P9SYY57`인지 본다. `Apple Development`면 실패 — TestFlight가 받지 않는다 |
| 서명이 업로드를 통과한다 | 같은 스텝에서 앱과 임베디드 프레임워크 각각의 **DR 식별자**(`codesign -d -r-`)가 자기 `CFBundleIdentifier`와 같은지 본다. `arm64-apple`이 남아 있으면 링커 ad-hoc 서명이 export를 넘어 살아남은 것이라 애플이 업로드를 거절한다. `--verify --deep --strict`는 이 결함을 통과시키므로 별도 검사다 (위 「링커 서명 제거」) |
| 프로덕션 주소를 본다 | 번들 `Info.plist`의 `WEB_URL`·`API_BASE_URL`이 `https://accentury.app`이 아니면 **실패**한다. 실기기 확인용 cloudflared 터널 URL이 박힌 빌드가 스토어로 나가는 것을 막는 빗장이다 |
| 카카오 키가 들어갔다 | 번들 `Info.plist`의 `KAKAO_NATIVE_APP_KEY`가 비어 있지 않은지 본다. 값은 찍지 않고 길이만 찍는다 |
| 테스트 광고가 아니다 | 번들 `Info.plist`의 `GADApplicationIdentifier`·`ADMOB_INTERSTITIAL_ID`·`ADMOB_REWARDED_ID`가 Google 테스트 퍼블리셔 ID(`ca-app-pub-3940256099942544`)가 아닌지 본다. `project.yml`의 `REQUIRE_ADMOB_IDS=YES` 빗장은 **빌드 입력**을 보므로, 이쪽은 산출물을 보는 두 번째 잠금이다 |
| 로그에 시크릿이 없다 | 값을 `echo`하는 곳이 없다. 존재 검사는 `-z`로 이름만, 광고 ID 검사는 패턴 매칭만, 카카오 키는 글자 수만 |

산출물은 아티팩트 `accentury-ios-release-<sha7>`(`.ipa` + 아카이브의 `dSYMs`, 90일 보관)이고,
실행 요약에 커밋·ref·트리거·버전/빌드 번호·`.ipa` 크기·서명 Authority·`WEB_URL`·광고 ID 종류·
업로드 여부가 표로 뜬다. 버전은 xcconfig가 아니라 **산출물 `Info.plist`에서 읽은 값**이다.

**업로드 방식.** `upload`가 켜지면 레포의 `ExportOptions.plist`를 `$RUNNER_TEMP`로 복사해
`plutil -replace destination -string upload`로 한 줄만 덮고 `-exportArchive`를 한 번 더 부른다.
`xcrun altool --upload-app`을 쓰지 않은 이유는 도구가 하나 더 늘고 인증 규칙이 갈려서다 — altool은
`.p8`이 `~/.private_keys/AuthKey_<키 ID>.p8`(또는 `API_PRIVATE_KEYS_DIR`)에 있어야 찾으므로 키 ID가
박힌 경로를 한 번 더 만들어야 하고 그 경로가 오류 메시지에 실린다. `-exportArchive` 쪽은 export
스텝이 이미 쓰는 같은 도구·같은 plist·같은 인증 옵션이고 `.p8`은 경로로만 넘어간다.
`destination`의 허용값이 `export`/`upload` 둘인 것은 `xcodebuild -help`의
「Available keys for -exportOptionsPlist」에서 확인했다.

#### 수동 대체

워크플로 없이도 같은 결과를 낼 수 있다. `ios/README.md` 「릴리스 아카이브 · TestFlight」의 명령을
그대로 돌려 `.ipa`를 만들고 Transporter나 `xcrun altool --upload-app`으로 올린다. 워크플로가 더
하는 일은 검증 스텝과 아티팩트 보관뿐이다.

#### 러너 실행 기록 (2026-09-23)

ASC 키 셋이 등록된 뒤 러너에서 다섯 번 돌렸다. AdMob iOS 셋은 1차와 2차 사이에 붙어
시크릿이 7개(ASC 셋 + AdMob iOS 셋 + 카카오)가 됐다. 각 실행 4~6분이다.

| # | 실행 | 입력 | 결과 |
|---|---|---|---|
| 1차 | [35833056059](https://github.com/AISWM-2PL1/Accentury_App/actions/runs/35833056059) | `allow_test_ads=true`, `upload=false` | **통과**. AdMob 시크릿 없이 아카이브·서명 경로가 사는지만 봤다 |
| 2차 | [35833732628](https://github.com/AISWM-2PL1/Accentury_App/actions/runs/35833732628) | 실 광고 ID(`REQUIRE_ADMOB_IDS=YES`), `upload=false` | **통과**. 빗장을 켠 채로 검증 스텝까지 전부 |
| 3차 | [35834152345](https://github.com/AISWM-2PL1/Accentury_App/actions/runs/35834152345) | 실 광고 ID, `upload=true` | **업로드에서 거절**. 앞 스텝은 모두 통과하고 TestFlight 업로드만 exit 70 |
| 4차 | [35835642727](https://github.com/AISWM-2PL1/Accentury_App/actions/runs/35835642727) | 실 광고 ID, `upload=true` | **통과**. 링커 서명 제거를 붙인 뒤 첫 업로드 성공 — 버전 `1.0` 빌드 `6`, 서명 `Apple Distribution: Seongju Lee (559P9SYY57)` |
| 5차 | [35838851454](https://github.com/AISWM-2PL1/Accentury_App/actions/runs/35838851454) | 실 광고 ID, `upload=true` | **통과**. 빌드 `7`(아이콘 D3) 업로드 — 브랜치 `chore/KAN-175-build-7` |

3차의 거절 사유가 위 「링커 서명 제거」다 — 프레임워크 넷 전부에 `Invalid Signature … is not
properly signed`가 떴다. 검증 스텝이 못 잡은 것은 그때 DR을 보지 않았기 때문이고, 이번에 DR
검사를 붙였다. 1·2차가 통과한 것은 업로드를 하지 않아 애플 검증을 거치지 않아서다. 4·5차가
그 수정으로 애플 업로드 검증까지 통과한 실행이고, 둘의 업로드 수정과 빌드 7은 PR #3으로
Dev에 들어갔다 (2026-09-28).

**이 기록 뒤에 시크릿 요구가 늘었다.** KAN-224가 `GOOGLE_IOS_CLIENT_ID`·
`GOOGLE_SERVER_CLIENT_ID`·`GOOGLE_REVERSED_CLIENT_ID` 빗장을 붙였고 그 셋은 아직 저장소
시크릿에 없다. 5차까지의 실행은 빗장이 붙기 전이라 통과했고, **지금 다시 돌리면 ③
입력·시크릿 검사에서 멈춘다.** 등록은 KAN-224 몫이다.

그 전 기록: 2026-09-22에 **로컬에서 워크플로의 셸 스텝을 그대로 떼어 돌렸다**. Release
아카이브(무서명) → `ExportOptions.plist`로 export → 검증 스크립트. 결과는 서명
`Apple Distribution: Seongju Lee (559P9SYY57)`, 버전 `1.0` 빌드 `6`, `WEB_URL`·`API_BASE_URL`
모두 `https://accentury.app`, `.ipa` 6.2MB였고, 테스트 광고 ID가 든 번들에
`allow_test_ads=false` 경로를 물리자 검증이 의도대로 실패했다.

## 3. 스토어 등록 정보 문안

콘솔에 그대로 붙여 넣는 값이다. 글자 수는 실제로 센 값이고 전부 제한 안에 든다.

| 필드 | 값 | 제한 |
|---|---|---|
| 앱 이름 | `Accentury - 사투리 억양 테스트` | 30자 (현재 **22자**) |
| 부제 | `목소리로 재는 경남 사투리 억양 등급` | 30자 (현재 **20자**) |
| 프로모션 텍스트 | 아래 블록 | 170자 (현재 **95자**), 선택 |
| 설명 | 아래 블록 | 4000자 (현재 **870자**) |
| 키워드 | `사투리,억양,경남,방언,말투,테스트,퀴즈,부산,경상도,목소리,발음,토박이,동남방언,사투리테스트,억양테스트` | 100자 (현재 **58자**) |
| 기본 카테고리 | 엔터테인먼트 | |
| 보조 카테고리 | **비워 둔다** | 선택 |
| 지원 URL | `https://accentury.app/` | 필수 |
| 마케팅 URL | `https://accentury.app/` | 선택 |
| 개인정보 처리방침 URL | `https://accentury.app/privacy.html` | 필수 — §10, 확장자 `.html` 필수 |
| 저작권 | `2026 Accentury` | (팀 확인) 권리자 표기는 지금 개인 계정 명의다 |
| 연락처 이메일 | `team2pl1@gmail.com` | 방침 13항 문의처와 같은 주소 |

### 앱 이름을 Play와 같게 둔 이유

`Accentury - 사투리 억양 테스트`는 KAN-174가 2026-09-22 Play Console에 실제로 등록한 순서
그대로다(`play-store-listing.md` §3). App Store에는 부제와 키워드 필드가 따로 있어서 검색어를
이름에 욱여넣을 필요가 Play보다 적지만, 그래도 같은 이름을 쓴다.

- 두 스토어에서 이름이 갈리면 같은 앱이 다른 물건으로 보인다. 공유 링크와 홍보 글이 두 벌이 된다
- `accentury`는 검색되지 않는 조어다. 이름에 「사투리」가 남아 있어야 브랜드를 모르는 사람이 닿는다
- 검색 결과에서 이름이 잘릴 때 남는 쪽이 브랜드다 — 브랜드를 앞에 둔 KAN-174의 판단을 그대로 잇는다

런처 아이콘 아래 표시되는 이름은 `CFBundleDisplayName = Accentury`
(`ios/Accentury/Info-Release.plist:14`)로 짧은 쪽을 그대로 둔다. 스토어 이름과 홈 화면
이름은 별개 값이고, 홈 화면에서는 짧은 쪽이 낫다.

### 보조 카테고리를 비우는 이유

교육을 넣고 싶은 유혹이 있는데, 이 앱에는 가르치는 기능이 없다. 사투리를 재 줄 뿐 배우게
하지 않는다. 교육 카테고리로 검색해 들어온 사람이 기대하는 것과 어긋나고, 그 어긋남은
평점으로 돌아온다. 학습 기능이 생기면 그때 넣는다.

### 키워드를 고른 근거

App Store의 키워드 필드는 **이용자에게 보이지 않고 검색에만 쓰인다.** 쉼표로 나누고 공백을
넣지 않는다(공백도 100자에 센다). 앱 이름과 부제에 이미 든 낱말은 검색에 반영되므로 키워드에
다시 적지 않아도 되지만, 애플이 그 규칙을 공표한 적은 없어 핵심어는 겹쳐 둔다.

고른 축은 셋이다 — **무엇을 재는가**(사투리·억양·방언·말투·발음·동남방언), **어디 말인가**
(경남·부산·경상도·토박이), **어떤 물건인가**(테스트·퀴즈·목소리·사투리테스트·억양테스트).
42자가 남지만 관련 없는 낱말로 채우지 않는다. 애플은 무관한 키워드를 메타데이터 거절
사유로 본다.

### 프로모션 텍스트 (170자, 현재 95자)

```
문장 몇 개를 소리 내어 읽으면 경남 사투리 억양 등급을 알려 드려요. 억양 학습과 단어 학습으로 연습하고, 사투리 번역기로 문장을 바꿔 보고, 매일 출석도 쌓아 보세요.
```

프로모션 텍스트는 **심사 없이 아무 때나 바꿀 수 있는 유일한 문안**이다. 설명을 고치려면
새 버전을 제출해야 하지만 이 칸은 즉시 반영된다. 그래서 여기에는 버전을 타지 않는 말만
넣는다 — 이벤트나 한시적 안내를 넣을 자리로 남겨 둔다.

### 설명 (4000자, 현재 888자)

```
내 말투에 사투리가 얼마나 남아 있을까?

문장 몇 개를 소리 내어 읽으면 경남 사투리 억양을 점수로 재 드려요.
단어 문항까지 더해 억양과 어휘 두 축으로 보고, 다섯 등급 중 하나를 매겨요.

■ 이렇게 진행돼요
1. 구글, 카카오, 네이버, 애플 중 한 계정으로 로그인해요
2. 이메일, 이름, 생년월일, 출신 지역을 한 번 입력해요 (성별은 선택)
3. 마이크 권한을 허용하고 시작해요
4. 화면에 뜨는 문장을 소리 내어 읽어요 — 마음에 안 들면 다시 읽어도 돼요
5. 사투리 단어 문항에 답해요
6. 억양 점수, 어휘 점수, 그리고 내 등급을 확인해요

■ 결과는 이렇게 나와요
· 억양 점수와 어휘 점수를 따로 보여 줘요
· 다섯 등급 중 내 자리와 한 줄 총평을 받아요
· 결과 화면을 카카오톡으로 친구에게 보낼 수 있어요

■ 테스트 뒤에도 이어서 연습해요
· 억양 학습: 사투리 문장을 따라 말하면 내 억양 곡선을 견줘 보여 줘요
· 단어 학습: 사투리 단어 카드를 넘겨 보고 퀴즈로 확인해요
· 사투리 번역기: 표준어와 경남 사투리 사이로 문장을 바꿔 봐요
· 출석: 학습한 날이 홈에 쌓여요

■ 로그인 없이도 레벨 테스트와 번역기를 써 볼 수 있어요
로그인 화면의 「로그인 없이 둘러보기」로 레벨 테스트와 사투리 번역기를 쓸 수 있어요. 억양 학습과 단어 학습은
기록을 계정에 남기므로 로그인한 뒤에 쓸 수 있어요. 만 14세부터 이용할 수 있어요.

■ 목소리는 동의하신 경우에만 보관해요
녹음한 음성은 점수를 매기는 데 쓰고 곧바로 지워요. 음성 저장과 AI 모델 학습 활용에
따로 동의하신 경우에만 보관하고, 동의하지 않아도 테스트는 그대로 이용할 수 있어요.
다른 곳에 보내지 않아요.

경남 사투리로 먼저 시작해요. 다른 지역은 차차 넓혀 갈 계획이에요.
```

**KAN-330·KAN-344로 학습·번역기·출석과 게스트 문단을 넣었다 (2026-11-10, 빌드 16).** 앞 판은 레벨 테스트만 말해
번역기·학습 탭을 쓰는 앱과 어긋났고(2.3.1 정확한 메타데이터), 「로그인이 필요해요」 문단은 게스트 경로가 생겨 거짓이 됐다.
성별은 KAN-328로 선택 항목이다. 프로모션 텍스트의 「문장 다섯 개」는 7문항(음성 3) 개편 뒤 틀린 수라 「몇 개」로 바꿨다 — 문항 수는
다시 바뀔 수 있어 적지 않는다. 글자 수(95자·888자)는 Python `len`으로 센 값이다. 보조 카테고리(교육)는 학습 기능이 생겼으니
다시 판단할 거리지만 이번 범위가 아니다.
게스트 문단은 PR #70 리뷰 뒤 팀 결정(2026-11-10)으로 레벨 테스트를 게스트에게 열면서 「레벨 테스트와 번역기」로 고쳤다 —
로그인이 필요한 것은 억양 학습·단어 학습뿐이다. 진행 순서 1번의 로그인은 회원 경로라 그대로 둔다.

**KAN-269로 음성 문단이 바뀌었다 (2026-10-04).** 앞 판의 「목소리는 남기지 않아요」는 선택 동의한
이용자에게는 거짓이 된다. 위 문안은 레포의 원안이고, App Store Connect의 설명 칸은 계정 소유자가 직접
바꿔 넣어야 한다. 제목 줄의 글자 수(597자)는 앞 판 기준이라 붙여 넣을 때 다시 센다.

**KAN-224 로그인 게이트가 들어오면서 Play 문안과 갈렸다.** 2026-09-23까지는 KAN-174 §3과 한
글자도 다르지 않았는데, 「회원가입도 로그인도 없어요」가 거짓이 돼 로그인 단계 둘과 「로그인이
필요해요」 문단을 넣었다. **Play 문안에도 같은 수정이 필요하다** — `play-store-listing.md` §3은
아직 옛 문안이고 그쪽은 KAN-174 몫이다 (§10).

- 카카오톡 공유는 iOS에도 있다. `ios/Accentury/Share/ResultSharer.swift`가 `KakaoSDKShare`·
  `KakaoSDKTemplate`을 쓰고, `ios/project.yml:34-36`이 `KakaoOpenSDK` 2.29.0을 못 박는다
  (KAN-180). **지라 KAN-175의 Related에 적힌 「카카오 SDK 미탑재 상태로 제출」은 낡은 서술이다**
  — KAN-180이 탑재를 끝냈고, 이 문서가 그 정정 기록이다
- 마이크 권한, 로그인 게이트, 음성 처리(선택 동의가 없으면 즉시 삭제, 있으면 보관)는 플랫폼과 무관하게 같다. 로그인 버튼은 iOS에만
  애플이 하나 더 있다 — 가이드라인 4.8이 제3자 로그인을 쓰는 앱에 「이름·이메일만 받고 이메일을
  숨길 수 있는」 로그인을 같은 무게로 요구하고, Sign in with Apple이 그 자리다
  (`ios/Accentury/Accentury.entitlements:31`, `social-login.md` §1 「결정」)

음성 문단은 장식이 아니다. §5의 대조와 §6의 오디오 항목 판단이 전부 이 문단과 같은 말을 해야 한다.

## 4. 그래픽 자산

| 콘솔 항목 | 파일 | 규격 |
|---|---|---|
| 6.7" 디스플레이 스크린샷 | `assets/screenshots/out/appstore-6.7/01-intro.png` · `02-recording.png` · `03-vocab.png` · `04-result.png` | 1290x2796 (실측 확인) |
| 6.1" 디스플레이 스크린샷 | `assets/screenshots/out/appstore-6.1/` 같은 네 장 | 1179x2556 (실측 확인) |
| 앱 아이콘 1024 | **업로드하지 않는다** — 빌드에 들어 있다 | 1024x1024, 알파 없음 |
| App Store 프리뷰 영상 | **없음** | 선택 항목이라 비워 둔다 |

아이콘을 따로 올리지 않는 이유는 애플이 몇 년 전 그 칸을 없앴기 때문이다. 이제 App Store에
표시되는 아이콘은 **빌드의 에셋 카탈로그에서 꺼내 쓴다** —
`ios/Accentury/Assets.xcassets/AppIcon.appiconset/AppIcon-1024.png`(1024x1024, RGB, 알파 없음,
`assets/app-icon/README.md`). `assets/app-icon/store/app-store-icon-1024.png`는 그 사본이고
Play 쪽 512 아이콘과 나란히 두려고 남긴 편의 파일이다.

스크린샷은 6.7"만 올려도 6.1"에 자동으로 축소 적용되지만 **두 규격을 다 올린다.** 프레임
안의 기기 실루엣과 문구 크기가 규격마다 따로 렌더링되므로, 자동 축소보다 원본 렌더가 깨끗하다
(`assets/screenshots/README.md`).

원본 캡처는 시뮬레이터(iPhone 17 Pro)다. 실기기 캡처로 갈아 끼우면 더 낫고, 교체는
`raw/ios/`에 덮고 `assets/screenshots/build.py`를 다시 돌리는 것이 전부다
(`docs/wiki/app-icon-assets.md` §7 이월).

## 5. 마이크·ATT 고지 대조

앱이 띄우는 시스템 권한 프롬프트는 둘이다 — 마이크와 추적(ATT). 각 프롬프트의 문구,
스토어 설명, 방침, 라벨이 같은 말을 해야 한다.

### 마이크

| 자리 | 실제 문자열 |
|---|---|
| iOS 권한 프롬프트 | `억양 분석을 위해 녹음한 목소리를 Accentury가 운영하는 서버(AWS 서울)로 보내요. 따로 동의하지 않으면 분석 뒤 바로 삭제돼요.` (`ios/Accentury/Info-Release.plist:400` `NSMicrophoneUsageDescription`, KAN-270 3단계, 수신처는 KAN-366 PR #90 리뷰 2026-11-26) |
| 앱 내 권한 게이트 | `발음 분석에 마이크가 필요해요` / `녹음은 Accentury가 직접 운영하는 서버(AWS 서울)로 보내 분석해요. 외부 AI 회사에는 보내지 않아요. 따로 동의하지 않으면 녹음한 음성은 분석이 끝나면 바로 지워요` (`ios/Accentury/Permission/PermissionGateView.swift:65-75`, 앞 두 문장은 `voiceRecipientNotice`, KAN-270 3단계·KAN-366) |
| 스토어 설명 | `녹음한 음성은 점수를 매기는 데 쓰고 곧바로 지워요. 음성 저장과 AI 모델 학습 활용에 따로 동의하신 경우에만 보관하고` (§3, KAN-269 갱신) |
| 방침 1항 음성 행 | 선택 동의가 없으면 분석이 끝나면 즉시 삭제, 선택 동의가 있으면 학습 목적 달성 시까지 보관 (Accentury_Server `infra/privacy/privacy.html` 1항 「음성 저장과 AI 모델 학습 활용 (선택 동의)」, 방침 버전 `2026-10-04`) |
| 개인정보 라벨 | 「오디오 데이터」 수집으로 신고 (§6, KAN-269 갱신) |

**KAN-269 뒤로 다섯 자리가 같은 말을 하지 않는다.** 스토어 설명, 방침, 라벨은 「선택 동의가 없으면 즉시 삭제,
있으면 보관」으로 고쳤다. 그런데 위 두 줄의 앱 문자열(iOS 권한 프롬프트와 앱 내 권한 게이트, Android의 같은
자리 `app/src/main/java/com/accentury/app/MainActivity.kt`)은 조건 없이 「즉시 삭제돼요」라고 말했다. 선택
동의를 하지 않은 이용자에게만 참인 문장이다. **Android는 KAN-270 2단계, iOS는 3단계에서 조건부 문장으로
고쳤다** (「따로 동의하지 않으면 음성은 분석 뒤 바로 삭제돼요」 등, `docs/wiki/voice-consent.md` 「Android」·「iOS」 절).
위 표의 iOS 두 줄은 고친 뒤의 문자열이다.

심사 가이드라인 5.1.1(ii)는 목적 문자열이 데이터 사용을 「명확하고 완전하게」 설명할 것을
요구한다. 용도(억양 분석)는 문자열에 그대로 있다. 처분은 이제 선택 동의에 따라 갈려서, 조건 없이 「즉시
삭제」라고 하면 이 기준에 걸릴 수 있었다. 지금 문자열은 그 조건을 단다(KAN-270 3단계).

### 추적 (ATT)

| 자리 | 실제 문자열·답 |
|---|---|
| ATT 프롬프트 | `허용하시면 관심사에 맞는 광고를 보여 드려요. 허용하지 않으셔도 광고는 나오지만 맞춤형이 아닌 일반 광고만 나와요.` (`ios/Accentury/Info-Release.plist:136` `NSUserTrackingUsageDescription`) |
| 앱 내 동의 시트 | 웹 `web/src/ads/adConsentText.ts`의 `AD_CONSENT_EFFECT`(`admob` 키) — 같은 취지 |
| 개인정보 라벨 | 「추적」 = **예**, 「추적에 사용되는 데이터」에 식별자 › 기기 ID (§6) |

**순서와 판정 (빌드 16, KAN-330·KAN-344-1).** iOS 앱의 사전 안내 시트는 설명 + [계속] 하나이고(빌드 15 거절 5.1.1(iv) —
시스템 권한 창 앞에 우리 허용·거부를 세우면 안 된다), [계속] 뒤 ATT가 `notDetermined`면 늘 묻는다. 옛 빌드에서 시트를 거부한
사람도 묻는다. **맞춤형 광고는 ATT를 허용했을 때만이고** 그 밖은 비맞춤(`npa=1`)이다. ATT 상태는 광고 요청마다 읽으므로 iOS
설정에서 추적을 끄면 다음 요청부터 비맞춤이다. 판정 함수는 Core `shouldRequestTracking`(`consent != .unknown && status == .notDetermined`)·
`personalizationAllowed(_:tracking:)`(`granted && authorized`), 근거와 이전 규칙은 `ads-admob.md` §7.5·`webview-bridge.md` §8.7.
로그인 앱은 설정 › 「맞춤형 광고 설정」 행으로 시트를 다시 연다(KAN-315). ATT는 `notDetermined`일 때만 뜨고, 이미 거부했으면
[계속]이 iOS 설정 앱을 연다.

가이드라인 5.1.2는 **추적 허용을 앱 사용의 조건으로 걸지 못하게 한다.** 우리는 거부해도
비맞춤 광고(`npa=1`)로 전 기능이 그대로 돈다. 이 사실을 §8의 심사 노트에 명시한다.

## 6. 앱 개인정보 보호 세부사항 (Privacy Nutrition Label)

**이 절이 KAN-175의 무게중심이다.** Accentury_Server `docs/wiki/privacy-policy.md` §2의 App Store 표는
2026-09-11 시점 스냅샷이고, 지금부터 **이 절이 정본**이다. 코드가 바뀌면 여기부터 고치고
콘솔을 갱신한다 — 신고와 실제 동작이 어긋나는 것이 곧 정책 위반이다.

### 6.1 애플의 정의 — Play와 답이 갈리는 이유

출처: <https://developer.apple.com/app-store/app-privacy-details/> (2026-09-22 확인)

> **Collect** refers to transmitting data off the device in a way that allows you and/or your
> third-party partners to access it for a period longer than what is necessary to service the
> transmitted request in real time.
>
> Examples of data not collected: … Data sent to servers then immediately discarded after
> servicing the request.

> **Tracking** refers to linking data collected from your app about a particular end-user or
> device with Third-Party Data for targeted advertising or advertising measurement purposes,
> or sharing data collected from your app with a data broker.

Play의 데이터 안전에는 「일시적으로만 처리되며 저장되지 않음」 체크박스가 따로 있다.
애플에는 그 칸이 없고, 같은 사정이 **「수집」의 정의 안**에 들어 있다. 그래서 Play에서
「수집 + 일시 처리」로 신고한 음성이 App Store에서는 **신고 대상이 아니게** 된다. 두 표가
다르게 보이는 것은 실제 동작이 달라서가 아니라 두 스토어가 같은 사실을 다른 칸으로 받기
때문이다.

**위 문단은 2026-10-03까지의 사정이다 (KAN-269).** 선택 동의한 이용자의 음성은 요청 처리 뒤에도 서버에
남으므로 애플의 정의로도 「수집」이다. 지금은 두 스토어 모두 음성을 수집으로 신고한다.

### 6.2 확정 답안

| # | 데이터 유형 | 수집 | 사용자와 연결 | 추적에 사용 | 목적 | 근거 |
|---|---|---|---|---|---|---|
| ① | 사용자 콘텐츠 › 오디오 데이터 | **예** (2026-10-04 갱신, KAN-269) | **연결됨** | 아니요 | 앱 기능, 분석(목적 칸은 콘솔 입력 때 확인) | 6.3 ① |
| ② | 사용 데이터 › 제품 상호작용 | 예 | **연결됨** | 아니요 | 분석 · 제3자 광고 · 개발자 광고 · 앱 기능 | 6.3 ② · ⑨ |
| ③ | 진단 › 비정상 종료 데이터 | 예 | 연결되지 않음 | 아니요 | 분석 · 앱 기능 | 6.3 ③ |
| ④ | 진단 › 성능 데이터 | 예 | 연결되지 않음 | 아니요 | 분석 · 제3자 광고 · 개발자 광고 · 앱 기능 | 6.3 ③ |
| ⑤ | 진단 › 기타 진단 데이터 | 예 | 연결되지 않음 | 아니요 | 분석 · 앱 기능 · 제3자 광고 · 개발자 광고 | 6.3 ③ |
| ⑥ | 식별자 › 기기 ID | 예 | **연결됨** | **예** | 제3자 광고 · 개발자 광고 · 분석 | 6.3 ④ |
| ⑦ | 사용 데이터 › 광고 데이터 | 예 | **연결됨** | 아니요 | 제3자 광고 · 개발자 광고 · 분석 | 6.3 ④ |
| ⑧ | 위치 › 대략적 위치 | 예 | **연결됨** | 아니요 | 제3자 광고 · 개발자 광고 · 분석 · 앱 기능 | 6.3 ⑤ |
| ⑨ | 연락처 정보 › 이메일 주소 | 예 | **연결됨** | 아니요 | 앱 기능 | 6.3 ⑥ · ⑨ |
| ⑩ | 사용자 콘텐츠 › 기타 사용자 콘텐츠 | 예 | **연결됨** | 아니요 | 앱 기능 | 6.3 ⑦ |
| ⑪ | 기타 데이터 › 기타 데이터 유형 | 예 | **연결됨** | 아니요 | 앱 기능 · 분석 | 6.3 ⑧ · ⑨ |
| ⑫ | 연락처 정보 › 이름 | 예 | **연결됨** | 아니요 | 앱 기능 | 6.3 ⑨ |
| ⑬ | 식별자 › 사용자 ID | 예 | **연결됨** | 아니요 | 앱 기능 | 6.3 ⑨ |

**「이 앱은 사용자를 추적합니까」 = 예.** ⑥ 하나 때문이고, 그 하나로 ATT 프롬프트가 필요해진다.

**빌드 16 주석 (2026-11-10, KAN-330).** ⑬ 사용자 ID에는 게스트 계정 id도 들어간다(게스트도 서버 계정 행이다). ⑪의 성별은 선택
항목이 됐다 — 입력한 이용자에게만 일어나는 수집이지만, 라벨은 「일어날 수 있는가」를 묻는 것이라 행은 그대로다. 앱 타깃의
`ios/Accentury/PrivacyInfo.xcprivacy`가 우리 코드 몫 ①②⑨⑩⑪⑫⑬을 선언한다(`ios-port.md` §12).

**⑨⑫⑬과 ⑪의 일부가 KAN-224 계정 몫이다.** 2026-09-23판 표는 SDK 매니페스트와 후기 이메일만
담고 있었다. 소셜 로그인이 들어오면서 우리가 **직접** 모으는 개인정보가 처음 생겼고, 그 몫은
매니페스트가 아니라 서버 스키마(`app_user`)가 근거다 (6.3 ⑨).

콘솔 답안의 1차 근거는 **각 SDK가 스스로 선언한 개인정보 매니페스트**(`PrivacyInfo.xcprivacy`)다.
Xcode가 아카이브 때 이것들을 합쳐 개인정보 보고서를 만들고, 애플이 그 보고서와 우리 라벨을
대조한다. 그래서 SDK 몫은 추측하지 않고 매니페스트를 읽어서 옮겼다.

대조 대상은 중간 산출물이 아니라 **최종 아카이브가 담은 앱 번들**이다. 스토어로 실제 올라가는
바이너리가 그것이고, 개인정보 보고서도 그 번들 안에 실린 매니페스트를 합친다. 중간 산출물
`…/ArchiveIntermediates/Accentury/BuildProductsPath/Release-iphoneos/`를 기준으로 삼으면 안
된다 — 거기 실체로 있는 것은 프레임워크 둘뿐이고 나머지 번들은 심볼릭 링크라 `find`가 두 개만
찾는다. SDK 넷을 통째로 놓친다.

```bash
find <아카이브>/Accentury.xcarchive/Products/Applications/Accentury.app \
  -name PrivacyInfo.xcprivacy
```

2026-09-23 아카이브에서 **21개**가 나왔다. 앱 번들 루트의 `*.bundle` 19개와 `Frameworks/` 밑
프레임워크 2개다. 그중 수집 항목을 실제로 선언하는 것은 아래 여섯이다.

| SDK | 앱 번들 안 경로 | 선언하는 라벨 행 |
|---|---|---|
| Google Mobile Ads 13.9.0 | `Frameworks/GoogleMobileAds.framework` | ②③④⑤⑥⑦⑧ |
| UserMessagingPlatform (AdMob 전이 의존) | `Frameworks/UserMessagingPlatform.framework` | ②④⑧ (전부 목적 앱 기능) |
| Firebase Crashlytics | `Firebase_FirebaseCrashlytics.bundle` | ③⑤ |
| Firebase Installations | `Firebase_FirebaseInstallations.bundle` | ⑤ |
| GoogleDataTransport | `GoogleDataTransport_GoogleDataTransport.bundle` | ⑤ |
| Kakao SDK 2.29.0 | `KakaoOpenSDK_KakaoSDKCommon.bundle` | ⑪ |

나머지 15개 — Alamofire · nanopb · Promises 둘 · GoogleUtilities 여덟 · FirebaseCore 계열 셋 —
은 매니페스트에 수집 항목을 하나도 싣지 않는다. 라벨에 보탤 몫이 없다.

읽는 명령은 `plutil -convert json -o - <경로>`다. **제출 전에 Xcode › Product › Archive ›
Generate Privacy Report를 한 번 돌려 위 표와 대조한다** — SDK를 올리면 매니페스트가 조용히
바뀌고, 그때 이 표가 낡는다.

### 6.3 항목별 근거

**목적 열은 링크된 모든 매니페스트의 합집합 + 우리 앱 자체 몫이다.** 애플이 우리 라벨과 대조하는
것은 Xcode 개인정보 보고서(Product › Archive › Generate Privacy Report)이고, 그 보고서는
**링크된** 매니페스트 전부를 기계적으로 합친다. 우리가 그 SDK를 부르는지는 보지 않는다. 그래서
UserMessagingPlatform이 문제가 된다 — AdMob의 전이 의존으로 따라 들어와 링크만 됐을 뿐
우리 코드는 한 줄도 호출하지 않는데, 매니페스트는 `CoarseLocation`·`PerformanceData`·
`ProductInteraction`을 목적 **앱 기능**으로 선언한다. 호출 여부와 무관하게 보고서에 그대로
뜨므로, 그 세 행의 목적에 「앱 기능」이 빠지면 보고서와 라벨이 어긋난다. 선언에 맞춘다.

좁게 신고해서 어긋나는 쪽이 넓게 신고하는 쪽보다 훨씬 나쁘다는 판단은 ②의 연결 여부와 같다.

**① 사용자 콘텐츠 › 오디오 데이터: 수집한다고 신고한다 (2026-10-04 갱신, KAN-269).**

> **사람이 직접 해야 하는 일 (KAN-269, 2026-10-04).** 이 문서는 답안의 정본일 뿐이고 스토어 콘솔의 양식은
> 저절로 바뀌지 않는다. 음성 답안이 바뀌었으므로 계정 소유자가 콘솔에서 해당 양식을 직접 고쳐 다시 제출해야
> 한다. 콘솔을 고치기 전까지는 신고와 실제 동작이 어긋난 상태다.
> App Store Connect의 「앱이 수집하는 개인정보」에서 오디오 데이터 행을 아래 답으로 고친다.

2026-10-03까지의 답은 「수집하지 않음」이었다. 서버가 요청을 처리하는 동안만 음성을 들고 있다가 즉시
버렸기 때문이다(6.1의 정의). KAN-269로 그 전제가 바뀌었다.

| 사실 | 근거 |
|---|---|
| 음성 저장과 AI 모델 학습 활용은 필수 방침 동의와 별개인 **선택 동의**다. 거부해도 테스트 이용에 제한이 없다 | Accentury_Server `infra/privacy/privacy.html` 1항 「음성 저장과 AI 모델 학습 활용 (선택 동의)」, 12항 |
| 선택 동의한 응시는 문항마다의 음성 녹음(WAV)과 라벨 정보를 서버에 보관한다 | 같은 절의 보관 항목 목록 |
| 쓰임은 억양 분석 AI 모델의 학습과 개선이다 | 같은 절, 1항 표 「음성 저장과 학습 활용 (선택 동의)」 행 |
| 앱 계정은 계정 내부 식별자와 음성이 저장된 세션 식별자를 잇는 연결 기록을 둔다. 내부 식별자만 담는다 | 같은 절 |
| 제3자에게 제공하지 않는다 | 방침 1항 「음성 녹음」 산문 |
| 보관 장소는 AWS 서울 리전(ap-northeast-2)이고, 전송 구간은 HTTPS, 저장할 때 암호화한다 | 방침 1항, 11항 |
| 이용자는 선택 동의를 철회할 수 있다. 앱 안에서 철회하면 그 뒤의 녹음은 저장하지 않는다. 이미 저장된 음성은 방침 13항 문의처로 요청하면 운영자가 처리한다 | 방침 1항, 6항 |
| 선택 동의를 하지 않은 응시는 예전과 같다. 분석이 끝나면 `finally`에서 삭제한다 | Accentury_Server `ai/app/tempstore.py` (KAN-27) |

콘솔 답은 이렇다.

| 칸 | 답 | 이유 |
|---|---|---|
| 수집 | 예 | 선택 동의한 이용자의 음성이 요청 처리 뒤에도 서버에 남는다 |
| 사용자와 연결 | **연결됨** | 앱 이용자는 계정 내부 식별자와 세션 식별자의 연결 기록으로 음성이 계정에 이어진다 |
| 추적에 사용 | 아니요 | 제3자 데이터와 결합하지 않고 광고에 쓰지 않으며 제3자에게 제공하지 않는다 |
| 목적 | 앱 기능, 분석 | 채점은 앱 기능이다. 모델 학습과 제품 개선을 애플의 목적 분류 가운데 어디에 넣을지는 콘솔 입력 때 계정 소유자가 확인한다. 여기서는 「분석」으로 적었다 |

애플 라벨에는 「선택 동의한 경우에만」을 적는 칸이 없다. 일부 이용자에게만 일어나는 수집도 수집으로
신고한다.

**② 사용 데이터 › 제품 상호작용 — 수집, 연결됨, 추적 아님.**

두 출처가 겹친다.

- **GA4 계측** (KAN-33). 익명 이벤트다. `setUserID`를 부르는 곳이 없고 광고 식별자를 붙이지
  않는다(`google_analytics_adid_collection_enabled=false`, `docs/wiki/analytics.md` §3).
  계측만 보면 「연결되지 않음」이다
- **AdMob SDK**. 매니페스트가 `ProductInteraction`을 `Linked=true`, 목적 분석·개발자 광고·
  제3자 광고로 선언한다
- **UserMessagingPlatform**. 같은 유형을 `Linked=false`, 목적 **앱 기능**으로 선언한다

라벨은 데이터 유형당 한 답이라 **넓은 쪽을 쓴다** — 「연결됨」. 좁게 신고했다가 SDK 매니페스트와
어긋나는 것이 반대보다 훨씬 나쁘다.

목적은 세 출처의 합집합이라 넷 전부다 — **분석 · 제3자 광고 · 개발자 광고 · 앱 기능**. 마지막
하나가 UMP 몫이고, 우리가 UMP를 부르지 않아도 넣는 이유는 이 절 머리에 적었다.

추적 여부는 AdMob 매니페스트를 따라 **아니요**다. Google은 자기 SDK가 추적에 쓰는 것을
`DeviceID` 하나로만 선언한다(`Tracking=true`가 그것뿐이다). Accentury_Server
`docs/wiki/privacy-policy.md` §2의 2026-09-11 스냅샷은 「AdMob SDK 몫은 추적에 사용됨으로
별도 표기」라고 적어 두었는데, 그때는 매니페스트를 읽기 전이었다. **이 문서가 그 줄을 대체한다.**

**③ 진단 › 비정상 종료 데이터 · 성능 데이터 · 기타 진단 데이터 — 수집, 연결되지 않음, 추적 아님.**

| 출처 | 선언 |
|---|---|
| Firebase Crashlytics | `CrashData`·`OtherDiagnosticData`, 목적 앱 기능 |
| Firebase Installations | `OtherDiagnosticData`, 목적 분석 |
| GoogleDataTransport | `OtherDiagnosticData`, 목적 분석 |
| AdMob | `CrashData` 목적 분석 / `PerformanceData`·`OtherDiagnosticData` 목적 제3자 광고·개발자 광고·분석 |
| UserMessagingPlatform | `PerformanceData`, 목적 앱 기능 |

다섯 출처가 전부 「연결되지 않음」·「추적 아님」이라 그 두 칸은 다툼이 없다. 목적만 합집합으로
고르는데, 그 결과가 6.2 표의 세 행이다.

| 라벨 행 | 목적 합집합 |
|---|---|
| ③ 비정상 종료 데이터 | 앱 기능(Crashlytics) + 분석(AdMob) |
| ④ 성능 데이터 | 제3자 광고·개발자 광고·분석(AdMob) + 앱 기능(UMP) |
| ⑤ 기타 진단 데이터 | 앱 기능(Crashlytics) + 분석(Installations·GoogleDataTransport·AdMob) + 제3자 광고·개발자 광고(AdMob) |

**AdMob이 `CrashData`도 선언한다**는 것이 ③에 「분석」이 붙는 유일한 근거다. Crashlytics만
보면 ③은 「앱 기능」 한 칸이다.

**④ 식별자 › 기기 ID · 사용 데이터 › 광고 데이터 — 수집, 연결됨. 기기 ID만 추적.**

AdMob SDK가 광고 요청에 IDFA를 싣는다(`docs/wiki/ads-admob.md` §7.1 — 광고 SDK가
AdSupport·AppTrackingTransparency를 링크한다). 매니페스트 선언 그대로 옮겼다:
`DeviceID`는 `Linked=true`·`Tracking=true`, `AdvertisingData`는 `Linked=true`·`Tracking=false`.

**동의를 거부해도 이 항목은 남는다.** 비맞춤 광고(`npa=1`)도 식별자를 빈도 제한·집계 보고·
부정 사용 방지에 쓴다(Accentury_Server `docs/wiki/privacy-policy.md` §1 10항 근거 행).
그래서 「선택 수집」이 아니라 「광고가 나가는 한 수집」이고, Play 신고에서 ④를 선택사항으로
두지 않은 것과 같은 판단이다.

ATT를 거부하면 iOS가 IDFA를 주지 않고 요청도 비맞춤(`npa=1`)으로 나간다(빌드 16, `ads-admob.md` §7.5). 그래도 라벨은 「어떤 이용자에게
일어날 수 있는가」를 묻는 것이지 「모든 이용자에게 일어나는가」가 아니다.

**⑤ 위치 › 대략적 위치 — 수집, 연결됨, 추적 아님.**

**앱은 위치 권한을 요구하지 않는다.** `NSLocationWhenInUseUsageDescription` 계열 키가
`Info-Release.plist`에 없고, 위치 API를 부르는 코드도 없다. 그런데도 신고한다.

근거는 셋이다.

- AdMob 매니페스트가 `CoarseLocation`을 `Linked=true`, 목적 제3자 광고·분석·개발자 광고로
  **직접 선언한다**. Xcode 개인정보 보고서에 그대로 들어가므로 라벨에 없으면 보고서와 어긋난다
- UserMessagingPlatform도 같은 유형을 `Linked=false`, 목적 **앱 기능**으로 선언한다. 연결
  여부는 넓은 쪽인 「연결됨」, 목적은 합집합이라 「앱 기능」이 한 칸 더 붙는다
- Google 문서가 그 출처를 밝힌다 — 「IP address, which may be used to estimate the general
  location of a device」 (<https://developers.google.com/admob/ios/privacy/data-disclosure>,
  2026-09-22 확인)

즉 GPS가 아니라 **IP에서 추정한 대략 위치**다. 애플의 「대략적 위치」 정의가
「위도·경도 소수점 셋째 자리보다 낮은 해상도」라 여기 들어맞는다.

Play 데이터 안전에는 위치를 신고하지 않았다(`play-store-listing.md` §5). 구글이 자기
서비스로 받는 IP를 Play 정의상 「서비스 제공업체」 몫으로 처리하기 때문이고, 애플에는 그
구분이 없다. **두 스토어의 답이 정당하게 갈리는 자리**라 양쪽 문서에 서로를 가리키는 줄을
남긴다.

**⑥ 연락처 정보 › 이메일 주소 — 수집, 연결됨, 추적 아님, 앱 기능.**

이용 후기의 회신 이메일이다(KAN-211, Accentury_Server `docs/wiki/feedback.md`). 결과 화면
후기 시트의 **선택 입력**이고, 안 적으면 수집이 없다. 서버 `session_feedback`에 1년 보관 뒤
자동 삭제 (Accentury_Server
`backend/src/main/java/app/accentury/backend/feedback/FeedbackRetention.java`).

- **이 기능은 iOS에도 있다.** 후기 시트는 웹(`web/src/feedback/FeedbackSheet.tsx`)에 있고
  iOS는 그 웹을 WebView로 띄운다. 네이티브 쪽에 별도 코드가 없어서 `ios/` 밑을 grep하면
  안 잡히는데, 화면에는 그대로 뜬다. **iOS 전용이라 빠진다고 읽지 말 것**
- 「연결됨」인 이유는 이메일 자체가 사람을 지목하는 값이어서다. 애플은 개인정보 보호법상
  개인정보에 해당하는 것을 **항상 연결됨으로 본다**(6.1 출처의 Linked 정의)

**선택적 공개 면제를 쓸 수 있는가 — 쓸 수 없다.** 애플은 네 조건을 **전부** 만족할 때만
면제한다. 우리는 셋을 만족하고 하나에서 걸린다.

| 조건 | 우리 |
|---|---|
| 추적에 쓰지 않는다 | 만족 |
| 제3자 광고·개발자 광고·기타 목적에 쓰지 않는다 | 만족 |
| 주요 기능이 아닌, 드문 경우에만 수집하고 이용자에게 선택이다 | 만족 (후기 시트, 선택 입력) |
| 이용자의 **이름 또는 계정이 눈에 띄게 표시된** 화면에서 이용자가 매번 직접 제공한다 | **불만족** — 후기 시트는 웹 화면이고 계정 이름을 띄우지 않는다 |

애플이 예시로 드는 「선택적 피드백 양식」이 우리 후기 시트와 거의 같은 물건인데도 마지막
조건에서 막힌다. 그래서 신고한다.

**KAN-224 계정이 생겨도 이 면제는 여전히 못 쓴다.** 계정 이메일은 가입에 **필수**라 셋째 조건
(「주요 기능이 아닌, 드문 경우에만, 이용자의 선택」)에서 막힌다. 계정이 생겼으니 넷째 조건을
만족할 수 있게 된 것과 상관없이 결론은 같다 — ⑨는 신고한다 (6.3 ⑨).

**⑦ 사용자 콘텐츠 › 기타 사용자 콘텐츠 — 수집, 연결됨, 추적 아님, 앱 기능.**

같은 후기의 별점(선택)과 본문(1~500자, 필수)이다(Accentury_Server `docs/wiki/feedback.md` §3).

「연결됨」인 이유는 **⑥과 같은 행에 저장되기 때문**이다. `session_feedback` 한 행에 이메일과
본문이 같이 들어가므로, 이메일을 적은 이용자의 본문은 그 이메일로 지목된다. 이메일을 안 적은
경우만 떼어 「연결되지 않음」으로 신고할 수도 있지만, 라벨은 유형당 한 답이고 넓은 쪽을 쓴다.

Play에서는 이 항목을 「선택사항」으로 표시했다. App Store 라벨에는 선택사항 칸이 없다 —
선택 여부는 면제 조건(⑥의 표)으로만 다루고, 면제에 못 들면 그냥 수집으로 신고한다.

**사투리 번역기의 입력 문장도 이 유형이다 (2026-11-02 추가, KAN-304).** 이용자가 번역기에 직접 쓴
표준어 문장(100자 이하)은 후기 본문과 같은 「기타 사용자 콘텐츠」다. 서버가 prod에서 입력·결과·결과
종류·시간·모델명을 계정별 대체 식별자와 함께 번역 기록으로 S3(서울)에 남기므로 계정과 묶여
「연결됨」이다(Accentury_Server `infra/privacy/privacy.html` 「사투리 번역기 (앱)」 절). 문장 자체는
Google LLC의 Gemini API로도 넘어간다(같은 방침 2항 제3자 제공·4항 국외 이전). Google에 가는 것은
문장뿐이고 계정 식별자·이메일은 가지 않는다(Accentury_Server `GeminiDialectTranslator`).
애플 라벨에는 「제3자에게 공유」 칸이 없다. 제3자 제공은 라벨이 아니라 화면 고지·사전 동의와 방침이
맡는 몫이고(§8 메모, §11), 거절 사유도 라벨이 아니라 그쪽이었다. Google이 받은 문장을 쓰는 목적은
자사 제품 개선이지 광고가 아니므로 추적(다른 회사 데이터와 결합해 광고·측정에 쓰거나 데이터
브로커에 넘기는 것)에도 들지 않는다. 그래서 §6.2 ⑩ 행의 답은 그대로다 — 수집, 연결됨, 추적 아님,
앱 기능.

**⑧ 기타 데이터 › 기타 데이터 유형 — 수집, 연결됨, 추적 아님, 앱 기능.**

Kakao SDK 2.29.0의 매니페스트가 `OtherDataTypes`를 `Linked=true`·`Tracking=false`·
목적 `AppFunctionality`로 선언한다. 무엇인지 더 좁혀 적지 않은 것은 카카오 쪽 선택이고,
우리가 그 이상을 알 방법이 없다.

결과 카드를 카카오톡으로 보낼 때만 SDK가 도는데, 매니페스트가 조건을 나누지 않으므로
그대로 신고한다. **⑤와 같은 성격의 항목이다** — 우리 코드가 모으는 것이 아니라 링크한 SDK가
선언한 몫이고, 개인정보 보고서에 뜨므로 라벨에 없으면 어긋난다.

**⑨ 계정 데이터 — 수집, 연결됨, 추적 아님. KAN-224·KAN-240.**

여기부터는 SDK 몫이 아니라 **우리가 직접 모으는 것**이다. 근거는 매니페스트가 아니라 서버
스키마와 방침이다 — Accentury_Server `backend/src/main/resources/db/migration/V2__app_user.sql`의
열 목록, 같은 레포 `infra/privacy/privacy.html` 1항 「계정 (앱 소셜 로그인)」 절, 같은 레포
`docs/wiki/privacy-policy.md` §1 「계정 (앱)」 네 행.

앱 첫 화면 앞에 로그인 관문이 있다. 구글·카카오·네이버(iOS는 애플까지) 중 하나로 로그인하고,
추가 정보 네 칸(이메일·이름·생년월일·출신 지역)이 차야 테스트로 들어가고 성별은 선택이다(KAN-330·서버 KAN-328,
`docs/wiki/social-login.md` §1, `ios/AccenturyCore/Sources/AccenturyCore/Auth/ProfileFormState.swift`의 `isComplete`).
로그인한 이용자에게는 건너뛰기가 없으므로 **로그인 이용자 모두에게 일어나는 수집**이다.
「로그인 없이 둘러보기」(KAN-330·서버 KAN-329)의 게스트 계정도 계정 행이다 — 우리 계정 id(⑬)와 방침 동의 시각·버전(⑪)이 남고,
이메일·이름·생년월일·성별·출신 지역은 없다.

| 계정에 두는 값 | 라벨 행 | 목적 | 근거 |
|---|---|---|---|
| 이메일 | ⑨ 연락처 정보 › 이메일 주소 | 앱 기능 (회원 식별·문의 응대·탈퇴 본인 확인) | `app_user.email`, 방침 1항 계정 절 |
| 이름 | ⑫ 연락처 정보 › 이름 | 앱 기능 | `app_user.name` |
| 로그인 제공자가 정한 이용자 식별값 · 우리 계정 id(게스트 계정 id 포함, KAN-330) · 닉네임 | ⑬ 식별자 › 사용자 ID | 앱 기능 (로그인·계정 식별) | `app_user.provider`(게스트는 `GUEST`)·`provider_user_id`·`id`·`nickname`. 애플의 「사용자 ID」 정의가 「screen name, handle, account ID, assigned user ID」다 (6.1 출처) |
| 생년월일 | ⑪ 기타 데이터 | 앱 기능 (만 14세 미만 가입 거절) | `app_user.birth_date`, 방침 7항. 서버 `ProfileRules.age`가 거절하고 400 `AUTH_UNDER_AGE` |
| 성별(**선택**, KAN-330·서버 KAN-328) · 출신 지역 | ⑪ 기타 데이터 | 분석 (응시자 구성 파악·억양 분석 개선) + 앱 기능 | `app_user.gender`(`MALE`/`FEMALE` 제약, 「선택 안 함」이면 null)·`region`. 세션의 출신 지역은 계정 값을 쓴다 (방침 1항) |
| 방침 동의 시각 · 동의한 방침 버전 | ⑪ 기타 데이터 | 앱 기능 (동의 사실의 기록) | 방침 12항, 서버 `AuthService.findOrCreateOnce` |
| 프로필 이미지 주소 | ⑪ 기타 데이터 **(확인 필요)** | 앱 기능 | `app_user.profile_image_url`. 우리가 받는 것은 IdP의 **URL 문자열**이고 사진 파일이 아니다. 「사용자 콘텐츠 › 사진 또는 비디오」로 읽을 여지가 있어 콘솔 입력 전에 한 번 더 본다 |

**왜 「기타 데이터」인가.** 애플의 유형 목록에 생년월일·성별·출신 지역에 해당하는 칸이 없다.
「기타 데이터 유형」의 정의가 「Any other data types not mentioned」이고(6.1 출처), 셋 다 그
자리다. 출신 지역을 「위치」로 읽지 않는 이유는 애플의 위치 유형이 **기기의 위치**를 가리키고
우리 값은 이용자가 고른 고향이기 때문이다 — 지금 사는 곳도 아니다.

**민감 정보에 해당하는가 — 아니라고 본다 (확인 필요).** 애플의 「민감 정보」 정의는
「racial or ethnic data, sexual orientation, pregnancy or childbirth information, disability,
religious or philosophical beliefs, trade union membership, political opinion, genetic
information, or biometric data」(6.1 출처)이고 성별·생년월일·출신 지역은 그 목록에 없다.
`MALE`/`FEMALE` 두 값이라 성적 지향과도 다른 축이다. 다만 「such as」로 열린 정의라 성별을
민감 정보로 읽는 해석이 불가능하지는 않다 — 콘솔 설문에서 애플 설명 문구를 한 번 더 읽고
확정한다. 민감 정보로 신고하면 라벨에 한 행이 더 늘 뿐이고 심사를 막지는 않는다.

**「연결됨」인 이유.** 계정 값은 전부 한 계정 행에 있고 그 행이 사람을 지목한다. 애플은 개인
정보에 해당하는 것을 **항상 연결됨으로 본다** (6.1 출처의 Linked 정의).

**② 제품 상호작용도 계정과 묶인다.** 로그인한 상태로 시작한 테스트 세션에는 계정 식별자가
붙는다(`test_session.user_id`, 방침 1항 계정 절). ②는 AdMob 매니페스트 때문에 이미
「연결됨」이었으니 **답은 바뀌지 않고 근거가 하나 더 붙는 것**이다.

**③④⑤ 진단은 그대로 「연결되지 않음」이다.** SDK 매니페스트가 `Linked=false`로 선언하고, 서버
운영 로그는 어느 세션이 어느 계정 것인지 남기지 않는다 — 세션 생성 로그가 `userId` 대신
`account=true|false`만 찍는다 (KAN-240, Accentury_Server `docs/wiki/privacy-policy.md` §1 계정
네 번째 행). 계정이 생겼다고 진단 데이터가 사람에게 붙는 경로가 생기지는 않았다.

**계정 데이터는 추적에 쓰지 않는다.** 광고 SDK에 넘기는 값이 아니고, Analytics에 `setUserID`를
부르는 곳도 없다 (`docs/wiki/analytics.md` §3). 계정 id는 서버 안에만 있다.

**보유 기간은 탈퇴까지다.** 세션·결과의 24시간 규칙과 다른 유일한 항목이고, 계정에 지난 결과가
쌓이지는 않는다 (방침 1항). 삭제 경로는 앱 안 탈퇴다 — 오른쪽 위 톱니 [설정] → 계정 → [회원 탈퇴] → 확인 창
[탈퇴] (KAN-251, Android `auth/SettingsScreen.kt`·iOS `Auth/SettingsScreen.swift`). 서버는 개인 정보 열을 지우고
세션의 계정 연결을 끊으므로(`docs/wiki/social-login.md` 「회원 탈퇴 (KAN-251)」), 결과는 24시간 규칙대로
익명 세션으로 남았다가 지워진다. 앱 없이 요청하는 경로는 `https://accentury.app/account-deletion.html`(이메일)이다.
심사 노트는 §8, 제출 조건은 §10.

### 6.4 수집하지 않는다고 신고하는 것

| 항목 | 왜 |
|---|---|
| 전화번호 | 계정에도 후기에도 전화번호 칸이 없다. IdP에서도 받지 않는다 |
| 물리적 주소 | 출신 지역은 광역 10개 중 하나이고 주소가 아니다 (⑪, 6.3 ⑨) |
| 정확한 위치 | 위치 권한을 선언하지 않는다. ⑤는 IP 추정 몫이다 |
| 연락처·사진·파일 | 권한 자체를 선언하지 않는다 |
| 결제 정보 | 앱 내 구매가 없다 |
| 건강·피트니스 | 억양 점수는 의학적 판정이 아니고, 생년월일은 나이 확인용이다 |
| 민감 정보 | 애플이 든 목록(인종·성적 지향·임신·장애·종교·노조·정치 성향·유전·생체)에 우리 항목이 없다 — **(확인 필요)**, 6.3 ⑨ |
| 검색 기록·브라우징 기록 | 그런 기능이 없다 |

**「사용자 ID」는 2026-09-23판에서 「수집하지 않음」이었다.** 근거는 Analytics에 `setUserID`를
부르지 않는다는 것이었는데, KAN-224가 계정 id와 IdP 식별값을 만들면서 그 답이 뒤집혔다(⑬).
Analytics에 넘기지 않는다는 사실은 그대로지만 라벨은 **수집 여부**를 묻는다.

서버가 저장하는 것은 **계정 행(`app_user`: 제공자·IdP 식별값·이메일·이름·생년월일·성별·출신
지역·닉네임·프로필 이미지 주소·동의 시각과 방침 버전)**, 로그인 토큰의 **해시**와 계정 id,
세션 행(id, 토큰 해시, 테스트 버전, 플랫폼, 앱 버전, 캠페인 토큰, 만료 시각, 로그인했으면 계정
id), 결과 행(점수 셋과 등급), 단어 답변 행, 후기 행이다. 세션·결과는 24시간 뒤 정리되고, 후기는
1년, **계정은 탈퇴할 때까지** 남는다 (Accentury_Server `docs/wiki/privacy-policy.md` §1).

## 7. 연령 등급

| 설문 영역 | 답 |
|---|---|
| 앱 내 제어 — 보호자 제어 | 없음 |
| 앱 내 제어 — **연령 보증(Age Assurance)** | **있음** — 가입 때 생년월일을 받아 만 14세 미만을 거절한다 (KAN-224·KAN-240) |
| 기능 — 무제한 웹 접근 | 없음. WebView는 allowlist로 묶여 있다 (`docs/wiki/webview-bridge.md`) |
| 기능 — 사용자 생성 콘텐츠 | 없음. 후기는 개발팀에만 가고 다른 이용자에게 보이지 않는다 |
| 기능 — 소셜 미디어 · 메시지·채팅 | 없음. 카카오톡 공유는 본인이 자기 결과를 밖으로 내보내는 행위다 |
| 기능 — **광고** | **있음** |
| 성숙한 주제 (욕설 · 공포 · 술·담배·약물) | 전부 없음 |
| 의료·웰니스 | 없음 |
| 성적 내용·노출 | 없음 |
| 폭력 (만화·사실적·장시간·무기) | 전부 없음 |
| 확률형 (도박·모의 도박·경연·루트 박스) | 전부 없음 |
| **등급** | **13+ — 팀 결정(2026-11-10, KAN-344).** 아래 4+ 예상은 그 전 판단이다. 광고 콘텐츠 상한을 PG로 맞췄다(`ads-admob.md` §6) |

**「연령 보증」을 「있음」으로 답하는 근거.** 애플의 설문 설명이 「개인의 나이가 특정 콘텐츠·
서비스의 연령 요건을 충족하는지 확인하는 수단」이고 예시로 「declared age range API, age
estimation capabilities, age verification via government-issued passport, drivers license,
national ID, or other means of age assurance」를 든다
(<https://developer.apple.com/help/app-store-connect/reference/age-ratings/>, 2026-10-01 확인).
우리 수단은 **이용자가 직접 고른 생년월일**이고, 서버가 만 14세 미만을 400 `AUTH_UNDER_AGE`로
거절한다 (방침 7항, 서버 `ProfileRules.age`). 신분증 대조가 아니라 자기 신고라 예시 가운데
「declared」 쪽에 가깝다 — 그래서 「있음」으로 답하되, 콘솔 설문의 애플 설명을 한 번 더 읽고
확정한다. **연령 보증이 있다고 등급이 올라가지는 않는다.**

만 14세 기준은 한국 개인정보보호법 쪽 요건이고 애플 등급 구간(4+·9+·13+·16+·18+)과는 다른
축이다. 둘이 모순은 아니지만, 14세 미만을 받지 않는 앱에 4+ 등급을 매기는 것이 어색하게 읽힐
수 있다. 등급은 **콘텐츠**만 보고 가입 요건은 보지 않으므로 4+가 맞다
(Accentury_Server `docs/wiki/privacy-policy.md` 「연령 기준 세 가지의 관계」가 같은 사정을 적는다).

**「광고」는 설문 항목이다.** 애플이 2025년에 연령 등급 체계를 고치면서 「기능(Capabilities)」
영역에 광고·사용자 생성 콘텐츠·메시지·무제한 웹 접근을 넣었다
(<https://developer.apple.com/help/app-store-connect/reference/age-ratings/>, 2026-09-22 확인).
등급 구간도 4+·9+·13+·16+·18+ 다섯으로 늘었다. 광고가 있다고 자동으로 등급이 올라가지는
않지만 **체크는 반드시 한다** — 빠뜨린 항목이 나중에 드러나면 등급 재산정과 메타데이터
거절로 돌아온다.

콘텐츠 자체에 걸릴 것이 하나도 없어 **4+**로 떨어질 것으로 본다. 설문을 실제로 넘겨 봐야
확정되므로 그때 이 표를 고친다.

**Play의 「18세 이상만」과 다르다.** Play에서 하한을 18로 올린 것은 콘텐츠 때문이 아니라
가족 정책(Families Policy)에 걸리지 않으려는 선택이었다(`play-store-listing.md` §6).
애플에는 그에 해당하는 강제가 없고, 연령 등급은 「누구를 겨냥했나」가 아니라 「무엇이 들어
있나」만 묻는다. 그래서 같은 앱이 두 스토어에서 다른 숫자를 받는다.

「어린이」 카테고리(Kids Category)에는 **넣지 않는다.** 넣으면 제3자 분석·광고에 훨씬 센
제약이 붙고, 지금 구성으로는 통과하지 못한다.

## 8. 심사 노트 (App Review Information)

### 콘솔 필드

| 필드 | 값 |
|---|---|
| 로그인 필요 | **예** (KAN-224) — 단어 학습·억양 학습만. 레벨 테스트와 번역기는 「로그인 없이 둘러보기」로 계정 없이 쓴다(KAN-330, 빌드 16, 레벨 테스트는 2026-11-10 팀 결정) |
| 데모 계정 | **제공** — 카카오 1·네이버 1 테스트 계정. 팀이 만들어 **콘솔 심사 정보에만** 입력한다. 아이디·비밀번호를 레포·문서·커밋에 적지 않는다 (2026-10-01 팀장 결정) |
| 연락처 이름 | 이성주 |
| 연락처 이메일 | `team2pl1@gmail.com` |
| 연락처 전화 | (계정 소유자가 콘솔에서 직접 입력) |
| 첨부 파일 | 없음 |

### 데모 계정 — 카카오·네이버 테스트 계정을 제공한다 (2026-10-01 팀장 결정)

가이드라인 2.1(a)가 「include demo account info (and turn on your back-end service!) if your app
includes a login」을 요구한다 (<https://developer.apple.com/app-store/review/guidelines/>,
2026-10-01 확인). 로그인이 생겼으니 이 요구가 우리에게 붙는다.

애플 버튼만으로도 심사관은 **자기 Apple ID로** 전 기능을 볼 수 있다
(`ios/Accentury/Accentury.entitlements:31`, `social-login.md` §1) — 추가 정보 다섯 칸은 직접
채운다. 가이드라인 4.8이 요구하는 「동등한 로그인」을 채우는 것과 같은 버튼이다. 그런데
카카오·네이버 버튼은 한국 서비스 계정이 있어야 눌러 볼 수 있다. 넷 중 둘이 막힌 채로 제출하면
2.1(a) 불완전으로 읽힐 위험이 남아 **둘의 테스트 계정을 만들어 준다.**

같이 검토한 대안 둘은 접었다. 데모 계정 없이 애플 경로만 안내하는 쪽은 그 위험을 그대로 안고
가고, 디버그의 가짜 IdP 경로(`social-login.md` §5)를 심사용으로 여는 쪽은 스토어 빌드에 우회로를
두는 일이다.

**자격 증명은 레포에 들어오지 않는다.** 아이디·비밀번호는 App Store Connect의 심사 정보 칸에만
넣는다. 이 문서·커밋 메시지·`.env`에 적지 않는다 — 심사 정보 칸은 애플만 보고, 레포는 그렇지
않다 (§2 「시크릿」의 `.p8` 규칙과 같은 이유다). 계정을 만들 때 각 제공자 약관의 계정 공유
조항을 한 번 확인한다.

2026-11-04 실제 제출: 카카오 테스트 계정은 만들지 못해 네이버 계정 하나만 ASC 로그인 칸에 넣었고, 메모 [Sign-in]은 「로그인 칸의 네이버 테스트 계정」이라고만 적는다. 2.1(a)는 작동하는 데모 계정 하나면 충족되고, 애플 ID로 전 기능을 볼 수 있어 카카오 미제공은 메모에 쓰지 않는다(사용자 결정). 빌드 15 첫 제출(22:59)은 메모가 「카카오·네이버 계정 제공」으로 돼 있어 취소하고 고쳐 재제출했다. 실제 제출본은 §8 블록과 같다(카카오 언급 없음).

데모 계정은 네이버 개발자센터 [멤버 관리]에 등록돼 있어 앱이 「개발 중」이어도 로그인된다(2026-11-04 확인, `social-login.md` 238행). 출시 전 네이버 검수 요청은 별도로 남아 있다.

### 메모 (한국어 원안)

```
이 앱의 핵심 기능은 경남 사투리 억양을 재는 레벨 테스트입니다. 하단 탭에서 억양 학습, 단어 학습,
사투리 번역기를 쓸 수 있고, 홈에서 연속 출석 기록을 볼 수 있습니다.

[계정 없이 쓰기]
로그인 화면의 「로그인 없이 둘러보기」를 누르고 개인정보처리방침 동의와 만 14세 이상 확인을 마치면,
계정 없이 홈의 [레벨 테스트 시작]으로 레벨 테스트를 보고 하단 탭 「사투리 번역기」를 쓸 수 있습니다.
게스트의 레벨 테스트는 처음 한 번 음성 저장 선택 동의와 출신 지역을 묻습니다. 단어 학습과 억양 학습 탭에만
[로그인하기] 안내가 나옵니다.

[로그인]
단어 학습과 억양 학습은 계정별 학습 기록을 남기므로 구글, 카카오, 네이버, 애플 중 하나로 로그인해야 합니다.
심사에는 심사관님의 Apple ID로 Sign in with Apple을 쓰시거나, 로그인 칸에 적어 둔 네이버 테스트 계정으로
로그인해 주세요.
첫 로그인에서 개인정보처리방침 동의를 받고, 이어지는 추가 정보 화면에서 이메일, 이름, 생년월일,
출신 지역을 입력받습니다. 성별은 선택 항목입니다. 저장하면 홈 화면이 열리며 레벨 테스트는 홈의
[레벨 테스트 시작] 버튼으로 시작합니다.
만 14세 미만은 가입할 수 없고, 생년월일 때문에 거절되면 추가 정보 화면의
[다른 계정으로 로그인]으로 돌아갈 수 있습니다.

[마이크]
레벨 테스트와 억양 학습의 핵심이 목소리 분석이라 두 기능에는 마이크 권한이 필요합니다. 조용한 곳에서
화면의 문장을 소리 내어 읽어 주세요. 시뮬레이터나 마이크가 없는 환경에서는 음성 문항을 통과할 수 없습니다.
시스템 권한 창 앞에는 안내 화면이 나오고 버튼은 [계속] 하나입니다.
권한을 거부하면 안내 화면과 [설정 열기] 버튼이 나오고, 설정에서 허용하고 돌아오면 앱을 다시 켜지 않아도
이어서 진행됩니다. 마이크 권한은 [레벨 테스트 시작]을 누를 때와 억양 학습의 녹음 화면을 열 때만 묻고,
단어 학습과 사투리 번역기는 마이크 권한 없이 쓸 수 있습니다.

[진행 경로 — 7문항, 약 3분]
로그인 또는 「로그인 없이 둘러보기」 → 추가 정보(신규 계정만) → 홈 → [레벨 테스트 시작] → 마이크 권한 →
(게스트만, 처음 한 번: 음성 저장 선택 동의·출신 지역) → 목소리 점검 → 음성 3문항·어휘 4문항(섞여 나옴) →
분석 대기 → 결과

[추적 허용(ATT) 프롬프트]
홈이 처음 열릴 때 광고 안내 시트가 뜨고 버튼은 [계속] 하나입니다. 누르면 ATT 프롬프트가 이어집니다.
추적을 허용한 경우에만 맞춤형 광고가 나오고, 허용하지 않아도 앱의 모든 기능이 그대로 동작하며
맞춤형이 아닌 일반 광고가 나옵니다. 추적 허용을 기능의 조건으로 걸지 않습니다.
설정 › 맞춤형 광고 설정에서 시트를 다시 열 수 있고, 추적을 이미 거부했다면 [계속]이 iOS 설정 앱을 엽니다.

[광고]
Google AdMob 전면 광고(분석 대기 화면)와 보상형 광고(재응시 전) 두 자리입니다.
실제 광고 단위 ID로 제출합니다.

[사투리 번역기와 제3자 AI 서비스]
하단 탭 「사투리 번역기」에서 100자 이하 문장을 표준어와 경남 사투리 사이로 바꿀 수 있습니다.
이 앱에서 제3자 AI 서비스를 쓰는 기능은 이것 하나입니다. 입력한 문장은 저희 서버를 거쳐
Google LLC의 Gemini API로 전송되며, 보내는 것은 사용자가 입력한 문장뿐입니다. 계정 정보와
음성은 보내지 않습니다.
입력창 아래에는 문장을 Google Gemini API로 보낸다는 고지와 개인정보처리방침 링크가 늘 떠 있습니다.
첫 번역 전에는 동의 시트가 무엇을(입력한 문장), 누구에게(Google LLC의 Gemini API), 왜(표준어와
사투리 사이를 바꾸려고) 보내는지, 무엇을 보내지 않는지(계정 정보·음성)와 Google이 받은 문장을 자사
제품 개선에 쓸 수 있다는 점을 밝히고 [동의하고 보내기]와 [취소]를 보여 줍니다. 동의하기 전에는
아무것도 전송되지 않고, [취소]를 누르면 문장을 보내지 않습니다. 동의는 기기에 기억되며 앱을 지웠다
다시 설치하면 다시 묻습니다. 번역 결과마다 [부적절한 결과 신고] 버튼이 있습니다.
개인정보처리방침 https://accentury.app/privacy.html 의 「사투리 번역기 (앱)」 절, 2항(제3자 제공),
4항(국외 이전)에 같은 내용을 고지합니다.
레벨테스트와 억양 학습의 음성은 제3자 AI 서비스로 가지 않고 저희 서버(AWS 서울 리전)에서만
분석합니다.
확인 경로: 로그인 화면 → 「로그인 없이 둘러보기」 → 동의 → 하단 탭 「사투리 번역기」 → 문장 입력 →
[바꾸기] → 동의 시트

[음성 데이터]
녹음은 Accentury가 직접 운영하는 서버(AWS 서울 리전)로만 보내 분석하고, 외부 AI 회사에는 보내지 않습니다.
녹음 전 인트로 고지와 음성 저장 동의 시트 두 곳에 이 사실을 적었습니다.
녹음한 음성은 점수를 매기는 데 쓰입니다. 음성 저장과 AI 모델 학습 활용에 따로 동의하지 않은
경우에는 요청이 끝나는 즉시 삭제됩니다. 이 선택 동의를 한 경우에만 음성을 서버(AWS 서울 리전)에
보관해 억양 분석 모델의 학습과 개선에 씁니다. 동의하지 않아도 앱 이용에 제한이 없고, 동의는
철회할 수 있습니다. 음성을 제3자에게 제공하지 않습니다.

[계정 정보와 탈퇴]
계정에 두는 정보는 로그인 제공자가 준 식별값과 이메일, 이름, 생년월일, 성별(입력한 경우), 출신 지역이며
탈퇴하실 때까지 보관합니다. 하단 탭 「설정」 → 계정 → [회원 탈퇴] → 확인 창의 [탈퇴]로 탈퇴할 수
있습니다. 애플 로그인 계정은 이어서 Sign in with Apple 재인증 창이 뜨며, 애플 토큰을 해지(revoke)하는 데
씁니다. 앱 없이도 https://accentury.app/account-deletion.html 의 안내대로 이메일로 삭제를 요청할 수 있습니다.
```

### 메모 (영어 — 콘솔에 넣는 것은 이쪽)

```
The core of this app is a level test that measures how strongly a speaker's accent matches the Gyeongnam dialect of Korean. The bottom tab bar also offers accent lessons, vocabulary lessons and a dialect translator; the home tab shows the attendance streak.

[Use without an account]
On the login screen, tap 로그인 없이 둘러보기 (Browse without signing in). After agreeing to the privacy policy and confirming age 14 or older, the guest can take the level test from 레벨 테스트 시작 (Start level test) on the Home screen and use the 사투리 번역기 (Dialect translator) tab without an account. Only the vocabulary and accent lessons show a 로그인하기 (Sign in) prompt.

[Sign-in]
Sign-in (Google, Kakao, Naver or Apple) is needed only for the vocabulary and accent lessons, which keep per-account learning records. Please use your own Apple ID via Sign in with Apple, or the Naver test account in the login fields. On first sign-in the user agrees to the privacy policy, then enters email, name, date of birth and home region; gender is optional. The Home screen then opens and the test starts from 레벨 테스트 시작 (Start level test). Users under 14 cannot sign up.

[Microphone]
Voice analysis is the core of the level test and the accent lessons, so they need the microphone; they cannot be completed on a simulator. Before the system prompt, an explanation screen with a single 계속 (Continue) button appears. If permission is denied, an "Open Settings" button appears and the flow resumes after returning. The vocabulary lessons and the translator work without the microphone.

[Walkthrough - 7 questions, about 3 minutes]
Sign-in or guest -> additional info (new accounts only) -> home -> 레벨 테스트 시작 -> microphone -> (guests, first time only: optional voice storage consent and home region) -> voice check -> 3 voice and 4 vocabulary questions -> analysis wait -> result

[App Tracking Transparency]
When the Home screen first opens, a sheet explains the ads with a single 계속 (Continue) button, and the ATT prompt follows. Ads are personalized only if tracking is allowed; otherwise non-personalized ads are served and every feature works the same. Settings > 맞춤형 광고 설정 (Personalized ad settings) reopens the sheet; if tracking was denied, 계속 opens iOS Settings.

[Advertising]
Google AdMob interstitial (analysis wait screen) and rewarded (before a retake), with production ad unit IDs.

[Dialect translator and third-party AI service]
The translator converts a sentence of up to 100 characters between standard Korean and the Gyeongnam dialect. It is the only feature that uses a third-party AI service: only the typed sentence is sent, through our server, to the Gemini API of Google LLC; no account information or audio goes to Google.
A notice below the input field names the Google Gemini API, with a privacy policy link. Before the first translation a consent sheet states what is sent, who receives it (Google LLC's Gemini API), why, what is not sent (account information, audio), and that Google may use the sentences to improve its products, with 동의하고 보내기 (Agree and send) and 취소 (Cancel). Nothing is sent before the user agrees. Each result has 부적절한 결과 신고 (Report inappropriate result).
The privacy policy (https://accentury.app/privacy.html) covers this in 사투리 번역기 (앱), section 2 (third parties) and section 4 (overseas transfer).
To check: login screen > 로그인 없이 둘러보기 > agree > 사투리 번역기 tab > type a sentence > 바꾸기 (Convert) > consent sheet.

[Voice data]
Recordings go only to a server Accentury operates itself (AWS Seoul region), never to an outside AI company; the pre-recording notice and the voice storage consent sheet both say so. Audio is used to score and deleted when the request finishes, unless the user separately opts in to voice storage for AI model training; only then is it kept on that server. Audio is never shared with third parties.

[Account data and deletion]
In the app: the 설정 (Settings) tab in the bottom tab bar > 계정 (Account) > 회원 탈퇴 (Delete account) > confirm.
```

**빌드 18판 수신처 문장 (2026-11-24, KAN-366).** 빌드 17 거절(§11, 2026-11-20)에 대응해 두 메모의 [음성 데이터]·[Voice data] 첫머리에 녹음의 수신처(Accentury가 직접 운영하는 AWS 서울 서버, 외부 AI 회사 미전송)와 그 사실을 적은 화면 두 곳(녹음 전 인트로 고지, 음성 저장 동의 시트)을 넣었다. 영어 블록은 **3969자**(3856자 → 3969자, 끝 줄바꿈 제외, Python `len`)다 — 4000자를 맞추려고 [Voice data]의 「gives a separate optional consent to voice storage and AI model training」을 「separately opts in to voice storage for AI model training」으로, 번역기 문단의 「Only the sentence is sent;」 문장을 앞 문장에 합쳤다. 화면 문장 정본은 `web/src/legal/voiceConsent.ts`의 `VOICE_CONSENT_LEAD`와 `web/src/legal/PrivacyNotice.tsx`다.

**빌드 16판 (2026-11-10, KAN-330·KAN-331·KAN-344, 이력).** 위 두 블록은 지금 빌드 18 기준이고(바로 위 문단), 아래는 빌드 16 때 빌드 15 거절(§11) 대응으로 바꾼 것이다:
「로그인 없이 둘러보기」 문단과 확인 경로(심사관이 로그인 없이 번역기 동의 시트에 닿게), 성별 선택 항목, 마이크 사전 안내의 [계속] 하나,
광고 안내 시트의 [계속] 하나와 ATT 결과로 맞춤형 결정(webview-bridge §8.7), 번역기 동의 시트의 「보내지 않는 것(계정 정보·음성)」과
[부적절한 결과 신고], 탈퇴 경로 「오른쪽 위 톱니」 → 하단 「설정」 탭(KAN-252 탭 바 이후 탭 화면에는 톱니가 없다). 영어 블록은
**3856자**(ASC 4000자 제한, 끝 줄바꿈 제외, Python `len`)다 — [If microphone permission is denied]를 [Microphone]에 합치고, 첫 줄의 「After sign-in」,
[Sign-in]의 「(all required)」와 거절 생년월일 문장, 번역기 문단의 「persistent」·「or if the user cancels」·재설치 문장, 방침 절 이름 앞
「the section」을 뺐다. 마이크·ATT 문장은 빌드 16 네이티브(KAN-330 2·3단계)로 참이 됐다 — 마이크 사전 화면 버튼 「계속」(Android `MainActivity.kt` `PermissionGate`, iOS `PermissionGateView.swift`), ATT 판정은 §5. 두 메모는 게스트 시작 버튼 이름 대신 「동의」(agree)라고만 적는다 — 라벨은 KAN-330 5단계부터 두 플랫폼 모두 「둘러보기 시작」이다(social-login.md §1).
PR #70 리뷰 뒤 팀 결정(2026-11-10)으로 게스트에게 레벨 테스트를 열어, 두 메모의 [계정 없이 쓰기]·[로그인]·진행 경로를 「로그인은 단어
학습·억양 학습만」으로 고쳤다(3660자 → 3856자). 게스트 레벨 테스트는 익명 세션이라 음성 저장 동의·출신 지역을 기기에 두고 처음 한 번 묻는다(webview-bridge §15).

ASC 심사 메모 필드는 4000자 제한이라 2026-11-04 빌드 15 제출 때 5513자 판을 이 압축판(3840자)으로 줄였다. 문단 주제는 유지, 아래 문장은 뺐다. 한국어 원안은 압축하지 않았다. 데모 계정 사실은 영어와 맞췄다(PR #65 리뷰).

- [Microphone is required] 「Please read the on-screen sentences aloud in a quiet place.」(조용한 곳 안내)
- [Walkthrough] 「(mixed order)」와 「레벨 테스트 시작」 뒤의 영어 뜻 「(Start level test)」
- [If microphone permission is denied] 「without a restart」, 건너뛰기 경로가 없는 이유
  「because voice analysis is the core of the test」, 「레벨 테스트 시작」 뒤의 「(Start level test)」
- [App Tracking Transparency prompt] ATT 조건의 「first-launch consent sheet」(첫 실행 동의 시트, 압축판은
  로그인 사용자의 홈 광고 동의 시트만 적는다), 「about app functionality」, 설정 경로의 「after sign-in」
- [Dialect translator] 「After sign-in」과 탭 위치 「in the bottom tab bar」, 동의 시트 설명의 괄호 둘
  「(the typed sentence)」「(to convert it into the dialect)」, 재설치 조건의 「deleting and」, 방침 절 이름의
  영어 뜻 「(Dialect translator (app))」, 「provision to」, 문단 끝 「Audio from the level test and accent
  lessons is never sent to a third-party AI service; it is analyzed only on our own server (AWS Seoul
  region).」, 확인 경로의 「bottom」과 「(Dialect translator)」
- [Voice data] 보관 음성의 쓰임 「and used to train and improve the intonation analysis model」,
  「Declining does not restrict use of the app, and the consent can be withdrawn.」
- [Account data and deletion] 보관 항목·기간 「An account holds the provider's user identifier, email, name,
  date of birth, gender and home region, and is kept until the user deletes it.」, 확인 버튼 「탈퇴 (Delete)」,
  애플 재인증 「Accounts created with Sign in with Apple are then asked to re-authenticate with Sign in with
  Apple so that we can revoke the Apple token.」, 「Deletion removes the account's personal data and signs the
  user out on all devices.」, 앱 밖 탈퇴 「Users without the app can request deletion by email as described at
  https://accentury.app/account-deletion.html」

[Sign-in]의 카카오 테스트 계정 두 문장은 압축이 아니라 데모 계정 사실이 바뀌어 네이버 로그인 칸 안내로 교체했다.
관사·「the user's」 같은 단어 수준 줄임은 목록에 넣지 않았다.

> **해결(2026-10-08, KAN-251).** 마지막 문단을 실제 화면 경로로 맞췄다. 톱니는 웹 화면 위 오른쪽
> 위에 네이티브가 얹는 버튼이고(Android `MainActivity.kt` `SettingsGearButton`, iOS `TestFlowView.swift`),
> 화면 라벨이 한국어라 영어 메모는 한국어 라벨과 영어 뜻을 병기했다. 애플 재인증은 Sign in with Apple의
> 'Apple ID 사용 중단'을 부르는 것이 아니라 **우리 탈퇴 API에 실을 코드를 받는 단계**다
> ([social-login.md 「회원 탈퇴 (KAN-251)」](social-login.md)). 설정 화면 라벨이 바뀌면 두 메모와
> `web/public/account-deletion.html`을 같이 고친다(`ads-web-adsense.md` §11.3).

> **해결(2026-11-02, KAN-304).** 두 가지를 고쳤다. 하나는 영어 메모의 진행 경로다. 10문항(음성 5 →
> 어휘 5)으로 남아 있었는데, KAN-260/261 7문항 개편 때 한국어 원안만 고치고 영어는 빠뜨린 것이다. 한국어 원안대로 7문항(음성 3·어휘 4, 섞여 나옴)과 로그인 → 추가
> 정보 → 홈 → [레벨 테스트 시작] 순서로 맞췄다. 다른 하나는 두 메모에 넣은 「사투리 번역기와 제3자 AI 서비스」
> 문단이다. 빌드 13 거절(§11) 때 애플이 요구한 네 가지, 곧 무엇을 보내는지·누구에게 보내는지·
> 보내기 전 허락·방침 고지를 심사관이 메모만 읽고 확인할 수 있게 적었다. 번역기 화면 문구가 바뀌면
> 두 메모와 §11 회신문을 같이 고친다(문구 상수는 `web/src/translator/translatorConsentText.ts`).
> 이튿날 Codex 2단계 검증 지적으로 세 곳을 더 고쳤다(2026-11-03). 메모가 레벨 테스트만 있던 KAN-175 때
> 앱 기준이라, 새로 넣은 번역기 문단과 마이크 거부 문단의 「앱의 기능은 목소리 분석뿐」이라는 문장이 부딪혔다. 첫 줄은 레벨
> 테스트가 핵심이고 로그인 뒤 하단 탭에 억양 학습·단어 학습·사투리 번역기·홈 출석이 있다고 적었고
> (KAN-252/253/255/256/287), 마이크 거부 문단은 「레벨 테스트의 핵심이 목소리 분석」으로 범위를 좁힌 뒤
> 단어 학습·번역기는 마이크 없이 쓴다는 사실을 더했다. 마이크 게이트는 홈 진입이 아니라 [레벨 테스트 시작]
> (Android `MainActivity.kt` `startRequested`, iOS `TestFlowView.swift` `model.startRequested`)과 억양 녹음
> 진입(`intonationMicOk`)에서만 선다. 진행 경로는 로그인 앱의 실제 흐름인 홈 → [레벨 테스트 시작]으로
> 바꿨고(KAN-252, 홈 시작은 인트로를 건너뜀), 광고 동의 시트는 인트로(`web/src/intro/IntroScreen.tsx`)에만
> 있어 이 경로에 나오지 않으므로 뺐다.
> 같은 날 PR #59 리뷰로 그 공백 자체를 메웠다(2026-11-03). 이 경로에서는 광고 동의 시트가 한 번도 안 떠 ATT도 안
> 떴으므로, 홈이 처음 열릴 때 `unknown`이면 인트로와 같은 광고 동의 시트를 띄우게 했고(`web/src/App.tsx`
> `HomeScreen`) ATT 문단의 「첫 실행 동의 시트」에 그 사실을 적었다.

권한 거부 분기는 실제 코드 그대로 적었다 —
`ios/Accentury/Permission/PermissionGateView.swift:85-87`이 `permanentlyDenied` 상태에서
「설정에서 마이크를 허용해 주세요 / 권한 창을 더 띄울 수 없어요 · 설정에서 허용하면 이어서
시작할 수 있어요 / [설정 열기]」를 띄우고, `scenePhase`가 `active`로 돌아올 때마다 실제
권한을 다시 읽어 통과시킨다(같은 파일 94행 `onChange(of: scenePhase)`). **건너뛰기 경로는
없다**(2026-07-27 확정, FR-AD-01, 같은 파일 5행 주석). iOS는 권한 팝업이 설치당 한 번뿐이라 거부는 곧
`permanentlyDenied`로 접힌다(`MicPermission.swift` 머리주석).

심사관이 마이크를 막았다가 막다른 길로 읽을 여지를 없애려고 그 사실을 먼저 적는다.
가이드라인 5.1.1(iii) 데이터 최소화는 「핵심 기능에 필요한 데이터만 요청하라」인데, 마이크는
이 앱의 핵심 기능 그 자체라 이 구성이 그 기준에 맞는다.

## 9. 콘솔 작업 순서

- [x] 앱 레코드 확인 (번들 `com.accentury.app`) — KAN-108에서 생성됨
- [ ] **숫자 Apple ID 확인해 §1 표와 §3 스토어 URL에 기록** — 앱 정보 › 일반 정보 › Apple ID
- [x] 사용자 및 액세스 › 통합에서 App Store Connect API 키 발급 (App Manager), `.p8` 1회 다운로드 → GitHub 시크릿 3개 등록 (§2) — 2026-09-23 완료, AdMob iOS 셋도 같이 등록
- [ ] 앱 정보 — 이름·부제·카테고리·저작권·개인정보 처리방침 URL (§3)
- [ ] 가격 및 사용 가능 여부 — 무료, 대한민국 (그 밖 지역은 팀 결정)
- [ ] 버전별 정보 — 프로모션 텍스트·설명·키워드·지원 URL·마케팅 URL (§3)
- [ ] 스크린샷 6.7"·6.1" 각 4장 업로드 (§4)
- [ ] **앱 개인정보 보호 — §6.2 표 그대로 입력.** 「추적」 = 예
- [ ] 연령 등급 설문 (§7) — 「광고」 체크 잊지 말 것
- [x] 빌드 7 업로드 — 2026-09-23 러너 5차가 TestFlight에 올렸다 (§2 「러너 실행 기록」). **→ 빌드 8로 재업로드 필요** — 빌드 7은 KAN-224 로그인 게이트 이전이라 제출 빌드로 쓸 수 없다 (§10). 버전에 빌드를 고르는 것은 위 「버전별 정보」와 같이 한다
- [ ] 수출 규정 — `ITSAppUsesNonExemptEncryption=false`가 plist에 있어 콘솔에서 다시 묻지 않는다 (`Info-Release.plist:11-12`)
- [ ] 앱 심사 정보 — §8 영어 메모, 연락처, **로그인 필요 = 예**, 카카오·네이버 테스트 계정 2개 입력 (§8, 자격 증명은 콘솔에만)
- [ ] 심사 제출 (§10 선행 조건을 먼저 전부 닫는다)
- [ ] **게시 뒤** 숫자 Apple ID로 App Store URL 확정 → GitHub environment 변수 `APP_STORE_URL` 등록 + `STORE_LISTING_READY=true` (prod·staging **각각**) → 재배포

마지막 항목의 순서는 Play와 같은 이유로 조건부다. 게시 전에 `STORE_LISTING_READY`를 켜면
웹 [앱 다운로드] 버튼이 살아나면서 방문자를 없는 페이지로 보낸다 — 비활성 버튼보다 나쁜
상태다(`web/src/audio/storeLink.ts`의 `storeListingReady` 머리주석).

## 10. 심사 제출을 막는 선행 조건

| 막는 것 | 누가·어디서 | 티켓 | 상태 |
|---|---|---|---|
| prod 스택과 방침 URL | 인프라 · **Accentury_Server** `scripts/publish-privacy.sh prod` | KAN-176 · KAN-209 | **해결** — `https://accentury.app/privacy.html` 200 (2026-09-21 확인). 확장자 `.html` 필수, `/privacy`는 SPA 재작성에 걸린다. **URL은 살았고 본문이 옛 버전이다** — 아래 행 |
| 방침 본문 prod 게시 | 인프라 · **Accentury_Server** `scripts/publish-privacy.sh prod` | KAN-176 · KAN-240 | **레포 기재 완료 · prod 게시 미완** — 레포의 `infra/privacy/privacy.html`은 시행일과 방침 버전이 `2026-10-04`다(KAN-269 개정, 그 앞은 KAN-240의 `2026-09-29`. 자리표시자 없음). 그런데 `https://accentury.app/privacy.html`은 아직 「정식 게시일에 기재합니다 (초안 2026-09-07)」 버전이다. 게시 날짜는 앱 상수 `privacyPolicyVersion`(iOS `ios/AccenturyCore/Sources/AccenturyCore/Auth/LoginScreenState.swift`)·`PRIVACY_POLICY_VERSION`(Android `app/src/main/java/com/accentury/app/auth/LoginScreenState.kt`)과 같은 값이어야 한다 — 서버가 가입 동의 버전을 게시 버전과 대조하므로 어긋나면 로그인이 막힌다 (같은 레포 `docs/wiki/privacy-policy.md` §3 게이트 6행) |
| 방침의 스토어 답안 일치 | 개발 · **Accentury_Server** `docs/wiki/privacy-policy.md` §2 | KAN-175 | **이 문서가 닫는다** — §6이 정본 (같은 파일 §3 게이트 7행) |
| AdMob iOS 실 광고 단위 ID | 계정 소유자 · AdMob 콘솔 → GitHub 시크릿 `ADMOB_IOS_APP_ID`·`ADMOB_IOS_INTERSTITIAL_ID`·`ADMOB_IOS_REWARDED_ID` | KAN-196 | **해결(2026-09-23)** — 시크릿 셋 등록 완료. 러너 2~5차가 `REQUIRE_ADMOB_IDS=YES`로 돌아 산출물 검증이 Google 테스트 퍼블리셔 ID가 아님을 확인했다. TestFlight에 올라간 빌드 6·7은 실 ID 빌드다 (`ads-admob.md` §3·§7.2) |
| 카카오 콘솔 iOS 플랫폼 등록 + `KAKAO_NATIVE_APP_KEY` | 계정 소유자 · 카카오 개발자 콘솔 | KAN-180 | **해결(2026-10-01 확인)** — iOS 플랫폼에 번들 ID가 등록돼 있고 시크릿은 KAN-163의 네이티브 앱 키를 그대로 쓴다. 산출물 검증이 번들 `Info.plist`의 키 길이를 보므로 빈 값으로 나갈 수는 없다 (`ResultSharer.swift:62`) |
| Universal Links AASA 게시 | 인프라 · **Accentury_Server** `infra/well-known/*/.well-known/apple-app-site-association` | KAN-32 | 게시됨. 심사를 막지는 않지만 딥링크가 조용히 죽는다 (`app-links.md`) |
| 빌드 번호 7 이상 | 개발 · `CURRENT_PROJECT_VERSION` | KAN-175 3단계 | **해결(2026-09-23)** — iOS·Android 둘 다 7. 빌드 6이 C2 아이콘으로 소모돼 D3 빌드는 7부터다. 규칙과 검사는 `ios/Accentury/Config/Base.xcconfig` 주석과 `AccenturyCoreTests/ReleaseVersionParityTests` |
| `APP_STORE_URL`·`STORE_LISTING_READY` 주입 | 계정 소유자 · GitHub environment 변수 (prod·staging **각각**) | KAN-175 2단계 | **미해결** — 배선은 끝났다 (`.github/workflows/web-deploy.yml`가 둘 다 빌드로 넘기고 `web/src/audio/storeLink.ts`가 받는다). 남은 것은 값 등록뿐 — `APP_STORE_URL=https://apps.apple.com/app/id<숫자>`, 게시 뒤 `STORE_LISTING_READY=true` (§9 마지막 항목) |
| 제출 빌드가 현재 Dev를 담아야 한다 | 개발 · `CURRENT_PROJECT_VERSION` · `versionCode` → 워크플로 `upload` | KAN-175 | **미해결** — TestFlight의 빌드 7은 2026-09-23 것이고 **KAN-224 소셜 로그인 게이트·KAN-240 가입 동의·KAN-237·KAN-248보다 앞선다** (그 뒤 Dev에 33커밋, iOS를 건드린 것이 11개). 로그인 없는 빌드를 제출하면서 방침과 라벨은 계정 데이터를 말하게 된다. 둘을 8로 올리고 워크플로를 `upload=true`로 돌려 **빌드 8**을 올린다 |
| **앱 내 계정 삭제** | 개발 · 설정 화면 → `POST /v0/users/me/withdrawal` | **KAN-251** (FR-AC-09) · 선행 KAN-247 · 서버 KAN-241 | **해결(2026-10-08, KAN-251, 머지 대기)** — Android(1단계)·iOS(2단계) 설정 화면에 [회원 탈퇴]가 들어갔다(경로는 §8 메모, 판정은 [social-login.md 「회원 탈퇴 (KAN-251)」](social-login.md)). 앱 밖 경로는 `https://accentury.app/account-deletion.html`(3단계). Dev 머지와 제출 빌드(빌드 8)에 실려야 닫힌다. 이하 옛 기록: 가이드라인 5.1.1(v)가 「If your app supports account creation, you must also offer account deletion within the app」을 요구한다 (2026-10-01 확인). 서버 탈퇴 API는 있다(Accentury_Server `backend/.../auth/UserController.java:56`, KAN-241). **앱에는 그 버튼이 없다** — 레포 전체에 「탈퇴」·`withdraw` 문자열이 없다. 순서는 **KAN-247(설정 화면) → KAN-251(회원 탈퇴 UI)**이고, 2026-10-01에 KAN-251을 따로 떼어 열었다. 계정을 만드는 앱이 삭제 경로 없이 제출하면 거절된다 |
| 구글 로그인 시크릿 3개 | 계정 소유자 · GitHub 시크릿 `GOOGLE_IOS_CLIENT_ID`·`GOOGLE_REVERSED_CLIENT_ID`·`GOOGLE_SERVER_CLIENT_ID` | KAN-224 | **미해결(2026-10-01 `gh secret list` 기준)** — 셋 다 없다. 네이버 셋·카카오 1·ASC 셋·AdMob iOS 셋은 등록돼 있다. 워크플로가 `REQUIRE_IDP_CONFIG=YES`로 빈 값을 막으므로 ③ 입력·시크릿 검사에서 멈추고 **빌드 8을 만들 수 없다** (§2 「러너 실행 기록」) |
| 릴리스 워크플로 | 개발 · `.github/workflows/ios-release.yml` | KAN-175 4단계 | **해결(2026-09-23)** — 시크릿 7개 등록 뒤 러너에서 5회 돌아 빌드 6·7이 TestFlight에 올라갔다(§2 「러너 실행 기록」). 업로드 수정과 빌드 7은 PR #3으로 Dev에 반영됐다(2026-09-28). 그 뒤 KAN-224가 구글 시크릿 셋 빗장을 붙였으니 다음 실행 전에 그 셋을 등록한다 |
| **제3자 AI 서비스 고지** (5.1.1(i)·5.1.2(i)) | 개발 · App PR → Dev → Release 승격 → `.github/workflows/web-deploy.yml` prod | **KAN-304** | **미해결(2026-11-02)** — 번역기 웹 변경(입력창 아래 상시 고지·첫 [바꾸기] 전 동의 시트)이 **prod에 배포된 뒤에만** Resolution Center 회신·재제출한다. 번역기는 WebView라 웹 배포로 반영되지만, KAN-315 설정 행이 네이티브라 빌드 15로 재제출한다(2026-11-04 결정). 절차와 회신문은 §11 |

심사를 **직접** 막는 것은 넷이다.

1. **앱 내 계정 삭제** (5.1.1(v)) — **KAN-251로 코드 완료(2026-10-08, 머지 대기).** 코드가 필요한
   차단 항목은 이제 없다. 남은 것은 머지 뒤 빌드 8에 싣는 것(3번)이다
2. **방침 본문의 prod 게시** (`publish-privacy.sh prod`) — 앱 상수와 같은 `2026-10-04`가 떠 있어야
   서버가 가입 동의를 받는다. 로그인 자체가 prod에서 돌지 않는다는 뜻이라 사실상 1순위다
3. **빌드 8 업로드** — 그 전에 구글 로그인 시크릿 3개 등록
4. **Play 문안 동기화** — §3 설명이 로그인을 말하게 됐으니 `play-store-listing.md` §3도 같이
   고친다 (KAN-174). 두 스토어의 설명이 갈리면 그게 곧 신고 불일치다

**이 문서의 §3·§6·§8 재검토는 이 커밋이 닫았다.** §3 설명에 로그인 단계와 「로그인이 필요해요」
문단을 넣고, §6.2에 계정 데이터 세 행(⑨⑫⑬)과 ⑪의 계정 몫을 더하고, §7에 연령 보증을 켜고,
§8을 「로그인 필요 = 예」와 데모 계정 선택지로 고쳤다. 남은 판단 둘은 §6.3 ⑨의
**(확인 필요)** 표시(프로필 이미지 주소의 유형, 성별의 민감 정보 해당 여부)와 §8의
**데모 계정 팀 결정**이다.

나머지 미완은 콘솔 입력(숫자 Apple ID와 그 ID로 만드는
`APP_STORE_URL`·`STORE_LISTING_READY`)이고 그쪽은 게시 뒤에야 값이 생긴다.

### 빌드 16 제출 전 체크 (KAN-330, 2026-11-10)

- [ ] ASC 연령 등급 설문을 다시 답해 **13+**로 맞춘다(§7, 팀 결정 KAN-344)
- [ ] AdMob 콘솔의 앱별 광고 콘텐츠 등급을 **PG**로 맞춘다 — 코드(`maxAdContentRating` PG, `ads-admob.md` §6)와 같은 값
- [ ] Xcode › Product › Archive › **Generate Privacy Report**를 §6.2 표와 대조한다. 앱 매니페스트(`PrivacyInfo.xcprivacy`)가 이번에 처음 들어갔다.
  업로드나 보고서가 `NSPrivacyTracking`·추적 도메인을 경고하면 `ios-port.md` §12의 대안(앱 쪽 Tracking false)을 본다
  → **실제로 걸렸다**: 빌드 16이 2026-11-18 제출 때 ITMS-91064로 막혀 빌드 17에서 false로 고쳤다(PR #87). 이 검사는 TestFlight 업로드가 아니라 심사 제출 때 돈다
- [ ] 스크린샷 갱신 — 로그인 화면(「로그인 없이 둘러보기」·애플 시스템 버튼), 마이크·광고 사전 안내 [계속], 추가 정보의 「선택 안 함」
- [ ] Resolution Center에 빌드 15 거절 회신문(§11)을 낸다
- [ ] 네이버 데모 계정의 **해외 로그인 차단**이 꺼져 있는지 확인한다(심사관은 해외에서 로그인한다, §8 「데모 계정」)
- [ ] §8 영어 메모를 콘솔에 붙인다 — 4000자 이하

## 11. 심사 거절 이력과 회신

| 날짜 | 빌드 | 가이드라인 | 애플 지적 요지 | 원인 | 조치 | 상태 |
|---|---|---|---|---|---|---|
| 2026-10-30 | 1.0 (13) | 5.1.1(i) · 5.1.2(i) | 앱이 개인정보를 제3자 AI 서비스와 공유하는 것으로 보이는데, 보내기 전에 누구에게 보내는지 밝히지 않는다. 무엇을 보내는지·누구에게 보내는지 고지, 보내기 전 허락, 방침의 수집·이용·제3자 보호 고지를 요구 | 사투리 번역기가 입력 문장을 Google LLC의 Gemini API로 보내면서 화면에 고지·동의가 없었다. 2026-10-08에 「방침 고지로 갈음」하기로 한 결정이 원인이다 | **KAN-304**(PR #59) 번역기 상시 고지·사전 동의 시트, 홈 광고 동의 시트 / **KAN-315**(PR #60) 설정 「맞춤형 광고 설정」 행·ATT 재허용 경로 → 빌드 15로 재제출 | 빌드 15로 재제출(2026-11-04 23:51) → **2026-11-09 다시 거절 — 아래 행** |
| 2026-11-09 | 1.0 (15) | 5.1.1(v) | 성별 입력이 필수다 | 서버·앱 모두 성별을 프로필 완료 조건에 넣었다. 성별을 쓰는 기능은 없다 | 서버 **KAN-328**(PR 머지, null 허용) / 앱 **KAN-330** 「선택 안 함」 칩 | 빌드 16은 ITMS-91064로 막힘(2026-11-18) → 빌드 17로 제출 |
| 2026-11-09 | 1.0 (15) | 5.1.1(v) | 계정 기반이 아닌 기능(단어 학습·억양 학습·번역기)까지 로그인을 강제한다 | 앱 진입이 로그인 게이트 뒤에 있고 모든 API가 계정 토큰을 요구했다 | 서버 **KAN-329**(게스트 계정 `POST /v0/auth/guest`, 번역만 허용) / 앱 **KAN-330** 「로그인 없이 둘러보기」, 학습 탭 로그인 안내(webview-bridge §15). 학습은 계정별 기록이라 로그인 유지(팀 결정). 레벨 테스트는 게스트에게 연다 — 익명 세션이라 계정이 필요 없다(PR #70 리뷰 뒤 팀 결정 2026-11-10) | 빌드 16은 ITMS-91064로 막힘(2026-11-18) → 빌드 17로 제출 |
| 2026-11-09 | 1.0 (15) | 5.1.1(i) · 5.1.2(i) | 제3자 AI 서비스 수신자 고지 재지적 | 코드 결함은 없다 — 동의 시트가 전송 전에 Google LLC Gemini API를 밝힌다. 로그인 벽 때문에 심사관이 번역기에 닿지 못했을 가능성이 크고, 새 제출에는 빌드 13 회신 스레드가 없었다 | **KAN-331** 동의 시트에 「계정 정보·음성은 보내지 않아요」, 게스트 확인 경로를 메모 첫머리에 / **KAN-344** 결과 신고 버튼 | 빌드 16은 ITMS-91064로 막힘(2026-11-18) → 빌드 17로 제출 |
| 2026-11-09 | 1.0 (15) | 5.1.1(iv) | 마이크 사전 안내의 「마이크 허용」 버튼이 시스템 권한 창을 대신하는 것처럼 보인다 | 사전 안내 버튼 문구 | 앱 **KAN-330** [계속]으로. 같은 구조인 광고 사전 시트의 두 선택지도 iOS에서 [계속] 하나로(KAN-344, webview-bridge §8.7) | 빌드 16은 ITMS-91064로 막힘(2026-11-18) → 빌드 17로 제출 |
| 2026-11-20 | 1.0 (17) | 5.1.1(i) · 5.1.2(i) | 「The app still does not clearly identify who the data is sent to before sharing the data.」 스크린샷은 iPad Air의 음성 저장 동의 시트 | 음성 저장 동의 시트와 녹음 전 고지가 음성을 어디로 보내는지 밝히지 않았다. 실제로는 자체 AI 서버(AWS 서울 리전, 자체 호스팅 Whisper·MFA)에서만 분석하고 외부 AI 회사로 보내지 않는다 | **KAN-366** 동의 시트 문안과 인트로 고지에 「녹음은 Accentury가 직접 운영하는 서버(AWS 서울)로 보내 분석해요. 외부 AI 회사에는 보내지 않아요.」, 동의 버전 `2026-11-24`(서버·웹·Android·iOS), §8 메모 [Voice data] 갱신 | 빌드 18로 재제출 예정 |

**빌드 13 회신에서 빌드 15 재제출로 바꾼 이유 (2026-11-04).** 11-02 팀장 결정은 같은 빌드 13으로
회신하는 것이었지만, 2026-11-04에 빌드 15 재제출로 바꿨다. 이유는 셋이다.

1. KAN-315(PR #60)가 네이티브 설정 「개인정보」 절에 「맞춤형 광고 설정」 행(Android·iOS)과 iOS ATT 거부 뒤
   재허용 시 설정 앱 이동을 넣었다. 웹만 바뀐 게 아니라 바이너리가 바뀌었다.
2. iOS 빌드 14는 2026-10-25 CI(ios-release run 40174171160, Dev 브랜치 dispatch, TestFlight 업로드 success)로
   이미 TestFlight에 올라가 번호가 소모됐다. 14엔 KAN-304·KAN-315가 들어 있지 않다.
3. 홈 광고 동의 시트 문구(`AD_CONSENT_CHANGE_HINT_APP`)가 「설정 탭의 「맞춤형 광고 설정」」을 안내한다.
   빌드 13엔 그 행이 없어서 웹만 배포하면 심사관이 보는 안내와 실제 앱이 어긋난다.

Android `versionCode`도 15로 같이 올렸다. Play는 업로드된 번호만 막으므로 14를 건너뛰어도 된다.

**제출 이력 (2026-11-04).**

- **22:59 첫 재제출.** 원래 Submission ID `60e236be-0581-4a9e-b26f-0e8d1c7d454e` 안에서 빌드를 15로 바꾸고
  Resolution Center에 아래 회신문을 게시했다. 메모가 「카카오·네이버 테스트 계정 제공」으로 돼 있었는데
  ASC 로그인 칸에는 네이버 계정 하나뿐이라 **제출을 취소**했다(상태 「삭제됨」).
- **23:51 재제출.** 새 Submission ID `b5eef017-1fd1-4d38-8e53-cddcdc52c95c`, 빌드 1.0 (15), 상태 「심사 대기 중」,
  출시 방식 수동. **새 제출에는 메시지 스레드가 없어 Resolution Center 회신문은 취소된 제출에만 남아 있다.**
  심사관이 그 스레드를 못 볼 수 있으므로 메모가 번역기·ATT·확인 순서를 전부 담도록 압축판을 썼다. 애플이
  새 제출에서 메시지를 보내오면 그때 회신문 내용을 다시 붙인다.
- **실제로 들어간 메모.** ASC 남은 글자 160인 판으로, §8 블록 그대로다. [Sign-in]은 「the Naver test account in
  the login fields (the user name and password above belong to a Naver account)」이고 카카오는 언급하지 않는다
  (사용자 결정 — 2.1(a)는 작동하는 계정 하나로 충족). 4000자를 맞추려고 문단 주제는 유지, 아래 문장은
  뺐다(§8 영어 메모 아래 목록과 같다).

  - [Microphone is required] 「Please read the on-screen sentences aloud in a quiet place.」(조용한 곳 안내)
  - [Walkthrough] 「(mixed order)」와 「레벨 테스트 시작」 뒤의 영어 뜻 「(Start level test)」
  - [If microphone permission is denied] 「without a restart」, 건너뛰기 경로가 없는 이유
    「because voice analysis is the core of the test」, 「레벨 테스트 시작」 뒤의 「(Start level test)」
  - [App Tracking Transparency prompt] ATT 조건의 「first-launch consent sheet」(첫 실행 동의 시트, 압축판은
    로그인 사용자의 홈 광고 동의 시트만 적는다), 「about app functionality」, 설정 경로의 「after sign-in」
  - [Dialect translator] 「After sign-in」과 탭 위치 「in the bottom tab bar」, 동의 시트 설명의 괄호 둘
    「(the typed sentence)」「(to convert it into the dialect)」, 재설치 조건의 「deleting and」, 방침 절 이름의
    영어 뜻 「(Dialect translator (app))」, 「provision to」, 문단 끝 「Audio from the level test and accent
    lessons is never sent to a third-party AI service; it is analyzed only on our own server (AWS Seoul
    region).」, 확인 경로의 「bottom」과 「(Dialect translator)」
  - [Voice data] 보관 음성의 쓰임 「and used to train and improve the intonation analysis model」,
    「Declining does not restrict use of the app, and the consent can be withdrawn.」
  - [Account data and deletion] 보관 항목·기간 「An account holds the provider's user identifier, email, name,
    date of birth, gender and home region, and is kept until the user deletes it.」, 확인 버튼 「탈퇴 (Delete)」,
    애플 재인증 「Accounts created with Sign in with Apple are then asked to re-authenticate with Sign in with
    Apple so that we can revoke the Apple token.」, 「Deletion removes the account's personal data and signs the
    user out on all devices.」, 앱 밖 탈퇴 「Users without the app can request deletion by email as described at
    https://accentury.app/account-deletion.html」

  [Sign-in]의 카카오 테스트 계정 두 문장은 압축이 아니라 데모 계정 사실이 바뀌어 네이버 로그인 칸 안내로 교체했다.
  관사·「the user's」 같은 단어 수준 줄임은 목록에 넣지 않았다.

Submission ID는 `60e236be-0581-4a9e-b26f-0e8d1c7d454e`이고 심사 기기는 iPhone 17 Pro Max였다. 애플 원문은
「The app appears to share the user's personal data with a third-party AI service but the app does
not clearly identify who the data is sent to before sharing the data.」다. 방침
(`https://accentury.app/privacy.html`, 버전 2026-10-20)은 이미 「사투리 번역기 (앱)」 절·2항 제3자
제공(Google LLC Gemini API)·4항 국외 이전을 적고 있어 넷째 요건을 채운다. 그래서 방침은 고치지 않고,
빠져 있던 화면 쪽 고지와 동의만 넣었다.

### Resolution Center 회신문 (영어 초안)

```
Hello App Review team,

Thank you for your review of Accentury 1.0 (build 13), Submission ID
60e236be-0581-4a9e-b26f-0e8d1c7d454e, under Guidelines 5.1.1(i) and 5.1.2(i).
We have addressed the issue as follows.

Third-party AI service and recipient
The only feature in the app that uses a third-party AI service is the dialect translator
(the 사투리 번역기 (Dialect translator) tab in the bottom tab bar, available after sign-in).
It converts a standard Korean sentence of up to 100 characters into the Gyeongnam dialect.
The recipient is Google LLC, through its Gemini API. The sentence passes through our server
on its way there.

What data is sent
Only the text the user types into the translator is sent. No account identifier, email
address, name or audio is sent to Google.

Disclosure and permission before sending
We added two things to the translator screen:
1. A persistent notice below the input field stating that the sentence is sent to the
   Google Gemini API, with a link to our privacy policy.
2. A consent sheet shown before the first translation. It states what is sent (the typed
   sentence), who receives it (Google LLC's Gemini API), why (to convert it into the
   dialect), and that Google may use the sentences it receives to improve its products.
   The user chooses 동의하고 보내기 (Agree and send) or 취소 (Cancel).
Nothing is sent before the user agrees, and nothing is sent if the user cancels.

New build 15
We have uploaded build 15, which contains the changes described here. Please review
build 15. The translator screen is web content that the app loads in a WebView from
https://accentury.app, and the ad-consent setting below is part of the native app, so
build 15 is the build that shows all of them together.

Ad consent and App Tracking Transparency
For a signed-in user, an ad-consent sheet appears when the Home screen first opens.
The choice can be changed at any time in Settings > 맞춤형 광고 설정 (Personalized ad
settings). The ATT prompt appears only when the user chooses personalized ads; declining
changes nothing about app functionality and non-personalized ads are served instead.

Privacy policy
Our privacy policy at https://accentury.app/privacy.html identifies what is collected, how
it is used, who receives it and how it is protected, in the section
사투리 번역기 (앱) (Dialect translator (app)), section 2 (provision of personal information
to third parties: Google LLC, Gemini API) and section 4 (overseas transfer).

Voice data
Audio recorded in the level test and accent lessons is not sent to any third-party AI
service. It is analyzed only on our own server (AWS Seoul region).

We have also updated the notes in App Review Information to describe the above.

Steps to verify
1. Sign in with Sign in with Apple, or with the Kakao or Naver test account provided in
   App Review Information.
2. The Home screen opens. On the first visit after sign-in, the ad-consent sheet appears.
   Choosing 맞춤형 광고 받기 (Get personalized ads) shows the ATT prompt; choosing
   일반 광고만 보기 (Show non-personalized ads only) does not.
3. Tap the 사투리 번역기 (Dialect translator) tab in the bottom tab bar.
4. Type a sentence and tap 바꾸기 (Convert).
5. The consent sheet appears before anything is sent.
6. Open Settings and tap 맞춤형 광고 설정 (Personalized ad settings) under 개인정보 (Privacy).
   The ad-consent sheet opens again with the current choice.
Both choices are remembered on the device. If a sheet does not appear because it was
already answered, deleting and reinstalling the app shows it again.

Thank you for your time.
Accentury team
```

한국어 요약. 제3자 AI 서비스는 사투리 번역기 하나이고 받는 곳은 Google LLC의 Gemini API, 보내는
것은 입력 문장뿐이라고 밝힌다. 화면에 상시 고지와 사전 동의 시트를 넣어 동의 전엔 아무것도 보내지
않는다. 새 빌드 15를 올렸으니 15로 심사해 달라고 하고, 로그인 사용자는 홈이 처음 열릴 때 광고 동의
시트가 뜨며 설정 › 맞춤형 광고 설정에서 언제든 바꿀 수 있고 ATT는 맞춤형 광고를 고를 때만 뜬다고
적는다. 방침 해당 절, 음성은 자체 서버에서만 처리한다는 점, 메모 갱신, 홈 동의 시트·번역기·설정 행 순서의
재현 경로를 함께 준다. 첫 문장의 build 13은 거절된 빌드를 가리키므로 그대로 둔다.

### Resolution Center 회신문 — 빌드 15 거절 (영어 초안, 2026-11-10)

빌드 17을 올린 뒤 새 제출의 메시지 스레드(애플이 열어 둔 것)에 낸다. 메모(§8 영어 블록)가 같은 내용을 담으므로 스레드가 없으면
메모만으로 충분하다. 화면 라벨·버튼 이름이 빌드 17과 다르면 이 초안과 §8을 함께 고친다.
빌드 16은 ITMS-91064로 심사 전에 막혀(2026-11-18) 같은 내용을 빌드 17로 낸다.

```
Hello App Review team,

Thank you for reviewing Accentury 1.0 (build 15). We have uploaded build 17 with the
following changes. Please review build 17.

5.1.1(v) - Account sign-in
The login screen now has 로그인 없이 둘러보기 (Browse without signing in). After agreeing
to the privacy policy and confirming age 14 or older, the user can take the level test
and use the dialect translator without an account. Only the accent and vocabulary lessons,
which keep per-account learning records and progress, still ask the user to sign in.

5.1.1(v) - Gender
Gender is now optional. The user can choose 선택 안 함 (Prefer not to say) or skip it.

5.1.1(iv) - Microphone
The explanation screen shown before the system microphone prompt now has a single
계속 (Continue) button. The ad explanation sheet shown before the App Tracking
Transparency prompt also has a single 계속 (Continue) button.

5.1.1(i), 5.1.2(i) - Third-party AI service
The only feature that uses a third-party AI service is the dialect translator. Before
anything is sent, a consent sheet states what is sent (only the typed sentence), who
receives it (Google LLC's Gemini API), what is not sent (account information, audio), and
that Google may use the sentences to improve its products. Nothing is sent until the user
taps 동의하고 보내기 (Agree and send). Each result has a 부적절한 결과 신고 (Report
inappropriate result) button.

Steps to verify the translator without an account
1. On the login screen, tap 로그인 없이 둘러보기 and agree.
2. Open the 사투리 번역기 (Dialect translator) tab.
3. Type a sentence and tap 바꾸기 (Convert). The consent sheet appears first.

Thank you for your time.
Accentury team
```

한국어 요약. 빌드 17로 심사해 달라고 하고, 거절 넷에 하나씩 답한다 — 로그인 없이 레벨 테스트와 번역기를 쓰는 길(억양·단어 학습만 계정 기록이라 로그인, 2026-11-10 팀 결정),
성별 선택, 마이크·광고 사전 안내의 [계속] 하나, 번역기 동의 시트가 보내는 것·받는 곳·안 보내는 것을 전송 전에 밝힌다는 점과 결과 신고.
마지막에 계정 없이 동의 시트까지 가는 세 단계를 준다.

### Resolution Center 회신문 — 빌드 17 거절 (영어 초안, 2026-11-24)

빌드 18을 올린 뒤 새 제출의 메시지 스레드에 낸다. 정본은 아래 코드 블록이다.
화면 문장이 빌드 18과 다르면 이 초안·§8·`web/src/legal/voiceConsent.ts`를 함께 고친다.

```
Hello App Review team,

Thank you for reviewing Accentury 1.0 (build 17). We have uploaded build 18 with the
following changes.

5.1.1(i), 5.1.2(i) - Who receives the voice recordings
The voice storage consent sheet and the notice shown before recording now name the
recipient of the recordings. Both screens say, in Korean:
"녹음은 Accentury가 직접 운영하는 서버(AWS 서울)로 보내 분석해요. 외부 AI 회사에는 보내지 않아요."
("Recordings are sent for analysis to a server that Accentury operates itself (AWS Seoul).
They are not sent to any outside AI company.")

Voice recordings from the level test and accent lessons are processed only on servers that
Accentury operates in the AWS Seoul region, with speech models we host ourselves. They are
not sent to any third-party AI service.

The only feature that uses a third-party AI service is the dialect translator, which sends
the typed sentence to Google LLC's Gemini API. Before anything is sent, a separate consent
sheet names the recipient (Google LLC's Gemini API) and what is and is not sent, and
nothing is sent until the user taps 동의하고 보내기 (Agree and send).

We have also updated the notes in App Review Information to describe the above.

Please review build 18.

Thank you for your time.
Accentury team
```

한국어 요약. 빌드 18로 심사해 달라고 하고, 음성 저장 동의 시트와 녹음 전 고지에 수신처 문장을 넣었다고 한국어 원문과 영어 번역으로 밝힌다.
음성은 Accentury가 운영하는 AWS 서울 서버에서 자체 호스팅 모델로만 처리하고 외부 AI 서비스로 보내지 않는다는 점, 유일한 제3자 AI는
번역기의 Google Gemini이고 입력 전 별도 동의 시트로 수신자를 밝힌다는 점, 메모 갱신을 적는다.

### 회신 절차

1. 빌드 15 번호 올림 PR을 Dev에 머지한다 — **완료(2026-11-04)**
2. Dev→Release 승격 PR을 머지하고 Web Deploy(prod) environment를 승인한 뒤 `https://accentury.app`에
   반영됐는지 확인한다 — **완료(2026-11-04)**
3. `gh workflow run ios-release.yml --ref Release -f upload=true`로 TestFlight에 올리고,
   `gh workflow run app-release.yml --ref Release`로 AAB를 만든다(Play는 수동 업로드) — **완료(2026-11-04)**
4. TestFlight 빌드 15로 확인한다: 홈 첫 진입 광고 동의 시트와 맞춤형 선택 시 ATT, 번역기 첫 [바꾸기]
   시트·입력창 아래 고지, 설정 › 「맞춤형 광고 설정」 행으로 재열기 — **완료(2026-11-04)**
5. App Review Information 메모를 §8 영어 메모 전체로 바꾼다(설정 행 문장 포함) — **완료(2026-11-04)**
6. App Store Connect 1.0 버전의 빌드를 15로 바꾸고 Resolution Center에 위 회신문을 낸 뒤 심사에 제출한다 — **완료(2026-11-04, 회신문은 취소된 제출 `60e236be…`에만 남음 — 위 「제출 이력」 참조)**
7. 결과를 위 표에 행으로 남긴다

7단계는 심사 결과가 오면 위 표에 이어서 적는다.

> **메모 주의 폐기 (2026-11-04).** 빌드 15로 제출하므로 §8 메모에서 설정 행 문장을 빼지 않는다.

**(2026-11-04 철회 — 위 「빌드 13 회신에서 빌드 15 재제출로 바꾼 이유」 참조)** **새 빌드가 아니라 같은 빌드로 회신한다 (2026-11-02 팀장 결정).** 고친 곳이 전부 WebView가 불러오는
웹이라 바이너리는 바뀌지 않았다. 새 빌드를 올리면 심사 큐를 처음부터 다시 서야 하고, 고칠 게 없는
네이티브 코드까지 다시 심사받는다. 대신 회신 전에 prod 배포가 끝나 있어야 한다 — 배포 전에 회신하면
심사관이 같은 빌드에서 옛 화면을 보고 같은 사유로 다시 거절한다(§10 「제3자 AI 서비스 고지」 행).

## 12. 관련

[`play-store-listing.md`](play-store-listing.md) (KAN-174 Play 짝, §5 데이터 안전 답안) ·
Accentury_Server `docs/wiki/privacy-policy.md` (§2 스토어 신고 대조표, §3 게시 게이트) ·
[`ads-admob.md`](ads-admob.md) (KAN-196 광고 ID·ATT 순서·릴리스 빗장) ·
[`analytics.md`](analytics.md) (KAN-33 계측 범위, §8 고지 표) ·
Accentury_Server `docs/wiki/feedback.md` (KAN-211 이메일·후기 수집 근거) ·
[`social-login.md`](social-login.md) (KAN-224 로그인 게이트·IdP 콘솔·시크릿) ·
[`ios-port.md`](ios-port.md) (§7 TestFlight 서명 경로) ·
[`app-icon-assets.md`](app-icon-assets.md) · [`app-links.md`](app-links.md) ·
`assets/screenshots/README.md` · `web/README.md` 「배포 (KAN-127)」

KAN-108 앱 레코드 · KAN-133 방침 URL · KAN-163 안드로이드 서명 · KAN-176 방침 본문 ·
KAN-178 스토어 자산 · KAN-180 카카오 iOS · KAN-39 출시 검증 ·
KAN-224 소셜 로그인 · KAN-240 가입 동의 방침 버전 · KAN-241 회원 탈퇴 · KAN-247 설정·로그아웃
