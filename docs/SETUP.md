[찹쌀떡 홈](../README.md)　/　[실행 가이드](GUIDE.md)　/　설치와 빌드　/　[개발 보고서](REPORT.md)

# 첫 면접까지 실행하기

이 안내서는 팀 저장소를 처음 받는 Android 개발자를 위한 문서입니다. 마지막 확인 단계는 **내가 방금 진행한 면접의 리포트를 기록에서 다시 여는 것**입니다.

<a id="apk"></a>
## APK로 먼저 실행하기

1. 팀 저장소에 로그인하고 [v3 ZIP](artifacts/Chapssalddeok-v3.zip?raw=true)을 내려받아 압축을 풉니다.
2. Android 10 이상 기기에서 `app-debug.apk`를 엽니다. 이미 같은 패키지의 다른 서명 빌드가 있으면 설치가 거절될 수 있습니다. 이 경우 별도 테스트 기기나 에뮬레이터를 사용합니다.
3. 설치 후 네트워크를 연결하고 5단계의 첫 실행 확인으로 이동합니다. APK로 실행할 때는 별도의 Firebase 설정 파일을 넣을 필요가 없습니다.

| 확인 항목 | 값 |
| --- | --- |
| 종류 | 팀 공유용 v3 디버그 빌드 · 앱 버전 1.0 · 코드 1 |
| 패키지 | `moe.misakachan.chapssalddeok` |
| 파일 확인 | APK Signature Scheme v2 검증 통과 |
| 압축 해제한 APK의 SHA-256 | `a98813648d7131c11962254b10b6cd8ced4a4cd07ed25f54b419159baf664886` |

PowerShell에서 `Get-FileHash .\app-debug.apk -Algorithm SHA256`으로 압축을 푼 파일을 대조할 수 있습니다.

<a id="versions"></a>
## 기능별 브랜치

기본 설치는 `master`에서 진행합니다. 최종 발표 이후 개선한 작업은 아래 브랜치에 있으며, 기능을 확인할 때 해당 브랜치를 함께 받습니다.

| 기능 | 브랜치 · 커밋 |
| --- | --- |
| 서버 연동, 예약 알람, 전화 수신·거절 | [master · 4d8b4c5](https://github.com/ssu-per-pass/Chapssalddeok-Android/commit/4d8b4c5) |
| 전화면접 자동 듣기·말 끝 감지, "모른다" 응답 처리, 등록 취소한 이력서 정리 | [feature/interview-feedback-fixes · 7c86e17](https://github.com/ssu-per-pass/Chapssalddeok-Android/tree/7c86e17) |
| 모바일 온보딩·로그인 화면, 스플래시, 런처 아이콘 | [feature/mobile-ui · 3aaba7f](https://github.com/ssu-per-pass/Chapssalddeok-Android/tree/3aaba7f) |
| 서버의 "모른다" 응답 처리, 전화용 구어체 질문 | [Backend · feature/interview-feedback-fixes · 2c6b81d](https://github.com/ssu-per-pass/Chapssalddeok-Backend/tree/2c6b81d) |

전화면접 자동 진행만 따로 확인하려면 기본 프로젝트와 다른 폴더에 복제합니다. 3단계의 설정 파일도 이 사본에 넣습니다.

```shell
git clone --branch feature/interview-feedback-fixes https://github.com/ssu-per-pass/Chapssalddeok-Android.git Chapssalddeok-Phone
cd Chapssalddeok-Phone
git rev-parse --short HEAD
```

[앱 사용 방법](GUIDE.md) · [시스템 구조](REPORT.md)

## 1. 개발 환경 준비

| 준비물 | 기준 | 확인할 곳 |
| --- | --- | --- |
| Android Studio | Android Gradle Plugin 9.4.1을 지원하는 버전 | [버전 목록](../gradle/libs.versions.toml) |
| Gradle JDK | 17 이상. IDE와 터미널의 JDK를 맞추기 | Settings → Build Tools → Gradle, 터미널의 `java -version` |
| Android SDK | Platform 37, Platform-Tools | Tools → SDK Manager |
| 테스트 기기 | API 29 이상. Google 로그인 시험에는 Google Play 서비스 필요 | Device Manager 또는 USB 디버깅 기기 |
| 서버 및 인증 | 팀 Firebase 설정과 접근 가능한 백엔드 | 팀 관리자, [백엔드 저장소](https://github.com/ssu-per-pass/Chapssalddeok-Backend) |

Gradle은 [Wrapper 9.8.2](../gradle/wrapper/gradle-wrapper.properties)를 사용합니다. 별도로 설치할 필요가 없습니다.

## 2. 프로젝트 열기

기존 작업 폴더가 있다면 그 폴더를 열고 변경사항을 먼저 확인하세요. 처음 받는 경우 아래 명령을 실행합니다.

```shell
git clone --branch master https://github.com/ssu-per-pass/Chapssalddeok-Android.git
cd Chapssalddeok-Android
git status -sb
```

Android Studio에서 **File → Open**으로 `settings.gradle.kts`와 `gradlew.bat`가 함께 있는 폴더를 선택합니다. 비공개 저장소이므로 복제가 실패하면 팀 초대 수락 여부와 Git 로그인 계정을 확인하세요.

## 3. Firebase와 서버 연결

1. 팀 Firebase 프로젝트의 **프로젝트 설정 → 내 앱**에서 패키지명 `moe.misakachan.chapssalddeok`을 확인합니다.
2. 해당 Android 앱의 설정 파일을 내려받아 **`app/google-services.json`** 에 둡니다. 파일명에 `(1)`이 붙지 않아야 합니다. [앱의 Git 제외 설정](../app/.gitignore)을 유지하세요.
3. Authentication에서 이메일/비밀번호와 Google 제공업체의 활성화 여부를 확인합니다. Google 로그인에는 개발 기기의 디버그 서명 SHA-1이 필요합니다. 아래 명령 출력에서 **Variant debug**의 SHA-1을 찾습니다.
4. 관리자가 지문을 등록한 뒤 OAuth 클라이언트 정보가 반영된 설정 파일을 다시 받습니다. 앱은 웹 클라이언트 ID인 `default_web_client_id`를 사용합니다.
5. [app/build.gradle.kts](../app/build.gradle.kts)의 `API_BASE_URL`이 팀 서버를 가리키는지 확인합니다. 별도 서버를 쓸 경우 같은 Firebase 프로젝트의 토큰을 검증하는 HTTPS 주소를 지정하고 다시 빌드합니다. Android 저장소만 복제하면 서버는 실행되지 않습니다.

| Windows PowerShell | macOS / Linux |
| --- | --- |
| `.\gradlew.bat :app:signingReport` | `./gradlew :app:signingReport` |

[Firebase Android 설정](https://firebase.google.com/docs/android/setup) · [Google 로그인 설정](https://firebase.google.com/docs/auth/android/google-signin)

**서버를 직접 실행하려면** [Backend 저장소](https://github.com/ssu-per-pass/Chapssalddeok-Backend)를 받아 아래 환경 변수를 `.env` 또는 시스템 환경 변수로 넣고 실행합니다. 전체 목록은 Backend의 `.env.example`, API 명세는 `docs/api.md`에 있습니다.

| 환경 변수 | 값 |
| --- | --- |
| `FIREBASE_PROJECT_ID` | 앱과 같은 Firebase 프로젝트 ID |
| `DATABASE_URL`, `DATABASE_USER`, `DATABASE_PASSWORD` | PostgreSQL 접속 정보 (예: `jdbc:postgresql://localhost:5432/chapssalddeok`) |
| `GROQ_API_KEY`, `EXAONE_API_KEY` | AI 공급자 키. 둘 중 하나만 있어도 동작 |

| 목적 | macOS / Linux | Windows |
| --- | --- | --- |
| 서버 실행 | `./kotlin run` | `kotlin.bat run` |
| 서버 테스트 (99개) | `./kotlin test` | `kotlin.bat test` |

## 4. 빌드와 설치

**File → Sync Project with Gradle Files**를 실행합니다. 기기를 하나 선택하고 실행 구성 **app**에서 ▶를 누르면 설치와 실행이 이어집니다. 터미널에서도 다음 명령으로 빌드하고 설치할 수 있습니다.

**Windows PowerShell**

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

**macOS / Linux**

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```

빌드 성공 시 `app/build/outputs/apk/debug/app-debug.apk`가 생성됩니다. 터미널로 설치했다면 기기의 앱 목록에서 **찹쌀떡**을 엽니다. 설치할 기기가 없으면 첫 번째 명령만 실행할 수 있습니다.

## 5. 첫 실행 확인

| 순서 | 조작 | 기대 결과 |
| --- | --- | --- |
| 1 | 테스트 계정으로 로그인 | 홈에서 프로필이 보임 |
| 2 | 내 이력서에서 텍스트가 있는 5 MiB 이하의 테스트 PDF 등록 | 추출 결과를 확인하고 목록에서 다시 선택 가능 |
| 3 | 연습 모드 → 이력서 선택 → 환경 점검 → 음성 면접 | 마이크 권한 허용 후 말할 때 입력 표시가 변함 |
| 4 | 질문을 듣고 답변 시작 → 답변 완료 | 답변 전송 후 다음 질문이나 종료 화면으로 이동 |
| 5 | 리포트 확인 → 면접 기록 → 같은 회차 선택 | 질문과 답변이 방금 진행한 회차와 일치 |

테스트 PDF는 가상의 이력으로 준비하세요. PDF와 답변 음성은 서버로 전송됩니다. 영상 면접에서는 카메라 권한과 본인 미리보기를 추가로 확인합니다.

**전화면접은 휴대폰에서 따로 확인합니다.** 앱의 전화면접 준비 안내에서 알림과 잠금 화면 표시, 배터리 설정을 확인하세요. 몇 분 뒤로 예약한 후 화면을 잠그고 수신 화면 또는 알림에서 받기를 누릅니다. 다른 예약은 취소한 뒤 해당 시각에 울리지 않는지 확인합니다.

## 6. 테스트 실행

| 목적 | Windows PowerShell 명령 | 기기 |
| --- | --- | --- |
| 단위 테스트 | `.\gradlew.bat :app:testDebugUnitTest` | 불필요 |
| 계측 테스트 APK 빌드 | `.\gradlew.bat :app:assembleDebugAndroidTest` | 불필요 |
| 계측 테스트 실행 | `.\gradlew.bat :app:connectedDebugAndroidTest` | 필요 |

단위 테스트는 163개(ViewModel·Repository·Mapper·서버 응답 변환), 계측 테스트는 4개(홈 화면)입니다. macOS와 Linux에서는 첫 단어를 `./gradlew`로 바꿉니다. 단위 테스트 결과는 `app/build/reports/tests/testDebugUnitTest/index.html`에서 확인합니다. 서버 통신과 잠금 화면 수신은 5단계에서 별도로 확인합니다.

<a id="troubleshooting"></a>
## 막히는 지점별 해결 방법

| 증상 | 먼저 확인할 것 |
| --- | --- |
| `:app:processDebugGoogleServices` 실패 | Build Output의 첫 오류에서 파일 누락과 패키지 불일치를 구분합니다. 3단계의 경로와 패키지명을 대조하세요. 이 작업을 건너뛰면 인증 검증이 어렵습니다. |
| `SDK location not found` | 프로젝트 루트를 Android Studio에서 열고 SDK Manager의 경로 및 로컬 `local.properties`를 확인합니다. |
| Google 로그인만 실패 | 현재 빌드의 서명 지문과 Google 제공업체, 갱신된 JSON의 OAuth 설정을 확인합니다. |
| 로그인 뒤 홈 조회 실패 | 서버 주소, 네트워크, Firebase 프로젝트 일치 여부를 확인합니다. 서버의 `GET /health`가 성공해도 사용자 인증은 별도입니다. |
| 질문이 들리지 않음 | 기기 미디어 음량과 한국어 TTS 음성 데이터를 확인합니다. 답변 입력 불량은 마이크 권한과 입력 장치를 확인합니다. |
| 예약이 늦거나 전체 화면이 뜨지 않음 | 앱 내 예약 알림 설정, 시스템 알림, 전체 화면 표시 및 절전 제한을 각각 점검합니다. 대체 알람은 지연될 수 있습니다. |
| 빌드 마지막에 Gradle 폐기 예정 경고만 보임 | 위로 올라가 첫 실패 태스크와 `What went wrong`을 확인합니다. 경고 원인은 `--warning-mode all`로 따로 확인합니다. |
