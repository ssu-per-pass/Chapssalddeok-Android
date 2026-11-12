# 찹쌀떡 Android

Compose와 Android ViewModel을 사용하는 단일 앱 모듈입니다. 기능이 커지면 패키지 경계를 Gradle 모듈로 옮길 수 있습니다.

- `domain`: 화면과 데이터 구현이 공유하는 인터페이스와 모델
- `data`: 저장소 구현과 향후 네트워크·로컬 데이터 소스
- `presentation`: 화면별 ViewModel, 상태, Compose 화면
- `ui`: 재사용 UI 컴포넌트와 테마. 디자인 확정 후 이곳에서 공통 스타일을 교체합니다.
- `di`: Koin 구성. `Application`에서 시작하며 구현을 인터페이스에 바인딩합니다.

현재 홈 화면의 문구는 로컬 데이터 구현을 사용하는 구조 예시입니다. 서버 API와 인증은 연결되지 않았습니다. 빌드와 단위 테스트는 `./gradlew :app:assembleDebug :app:testDebugUnitTest`로 실행합니다.
