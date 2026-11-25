# 찹쌀떡 Android

이력서(PDF)로 AI 모의면접을 연습하는 Android 앱입니다. Kotlin, Jetpack Compose, Koin, Ktor, Firebase Auth를 사용하는 단일 앱 모듈이며, 서버(REST + 면접 WebSocket)와 연동됩니다.

## 빌드와 실행
- JDK 17 이상(Android Studio 포함 JDK 사용 가능), minSdk 29, compileSdk 37.
- `app/google-services.json`이 필요합니다. Firebase 콘솔에서 받은 파일을 `app/`에 두세요(git에 올리지 않습니다). Google 로그인을 쓰려면 콘솔에서 SHA-1을 등록해 `oauth_client`가 파일에 들어 있어야 합니다(`default_web_client_id`).
- Firebase 콘솔의 Authentication에서 이메일/비밀번호와 Google 제공업체를 켜야 합니다.
- 서버 주소는 `app/build.gradle.kts`의 `buildConfigField("String", "API_BASE_URL", ...)`입니다. 다른 서버를 쓰려면 이 값을 바꿉니다.
- 빌드: `./gradlew.bat assembleDebug` (Windows, Linux/macOS는 `./gradlew`)
- 단위 테스트: `./gradlew.bat testDebugUnitTest`
- 계측 테스트 컴파일: `./gradlew.bat assembleDebugAndroidTest` (실행은 기기/에뮬레이터 필요: `connectedDebugAndroidTest`)

## 사용하는 권한
| 권한 | 용도 |
| --- | --- |
| `INTERNET` | 서버 API, 면접 WebSocket |
| `RECORD_AUDIO` | 면접 답변 녹음(PCM 스트리밍) |
| `CAMERA` | 면접 중 자기 모습 확인(CameraX). 선택 사항이며 `required=false` |
| `POST_NOTIFICATIONS` | 전화면접 예약 알림(Android 13+) |
| `RECEIVE_BOOT_COMPLETED` | 재부팅 뒤 예약 알람 복구 |

## 구조
- `domain`: 화면과 데이터가 공유하는 모델·저장소 인터페이스, `AppError`
- `data`: 저장소 구현(`Remote*Repository`, `FirebaseAuthRepository`), `remote/`의 `ServerApi`·`InterviewSocketClient`, 알람(`phone/`)
- `presentation`: 기능별 ViewModel, UI 상태, Compose 화면. `*Route`가 ViewModel과 화면을 잇고 `*Screen`은 상태만 받는 무상태 Composable입니다.
- `ui`: 공통 컴포넌트와 테마(폰/태블릿)
- `di`: Koin 모듈. `networkModule`(HttpClient, ServerApi, 소켓, 토큰), `repositoryModule`(저장소, PDF 읽기, 알람), `interviewModule`(녹음/TTS/카메라와 면접·리포트·기록 ViewModel), 그 외 화면별 ViewModel 모듈. `Application`에서 시작합니다.

## 오류 처리
저장소는 항상 `Result<T>`를 돌려주고 실패는 `AppError`(`kind`, 한국어 `message`, 서버/Firebase `code`)입니다. `data/error/ErrorMapper`가 네트워크·타임아웃·HTTP 상태·서버 오류 코드·Firebase 예외를 `AppError`로 바꿉니다. ViewModel은 `message`를 UI 상태의 `error`에 담고, 화면은 배너와 '다시 시도'로 보여 줍니다. 목록 화면은 `ON_RESUME`마다 새로 불러오며 실패해도 보던 목록은 유지합니다.

## 디버그 화면
디버그 빌드에서만 연결 확인(`debug/connection`), 컴포넌트 갤러리, Figma 상태 재현이 열립니다. 자세한 내용은 `IMPLEMENTATION_NOTES.md`와 `FIGMA_IMPLEMENTATION.md`를 보세요.
