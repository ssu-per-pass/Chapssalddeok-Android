![찹쌀떡 — 면접에 착 붙는 연습. SSU퍼패스 모바일 프로그래밍 팀 프로젝트](docs/slide-01.png)

<p align="center">
  <img src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 10+">
  <img src="https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin 2.4">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Architecture-MVVM%20%2B%20Repository-1C2B45?style=flat-square" alt="MVVM + Repository">
  <img src="https://img.shields.io/badge/Tests-266-2E6B45?style=flat-square" alt="Tests 266">
</p>

<p align="center">
  <a href="docs/artifacts/Chapssalddeok-v3.zip?raw=true"><img src="https://img.shields.io/badge/APK-v3%20%EB%8B%A4%EC%9A%B4%EB%A1%9C%EB%93%9C-E8553D?style=flat-square&logo=android&logoColor=white" alt="APK 다운로드"></a>
  <a href="docs/FINAL_REPORT.pdf"><img src="https://img.shields.io/badge/%EC%B5%9C%EC%A2%85%20%EB%B3%B4%EA%B3%A0%EC%84%9C-PDF-1C2B45?style=flat-square&logo=adobeacrobatreader&logoColor=white" alt="최종 보고서"></a>
  <a href="docs/artifacts/demo.mp4"><img src="https://img.shields.io/badge/%EC%8B%9C%EC%97%B0%20%EC%98%81%EC%83%81-2%EB%B6%84-333333?style=flat-square&logo=youtube&logoColor=white" alt="시연 영상"></a>
</p>

<p align="center">
  <a href="docs/GUIDE.md"><strong>실행 가이드</strong></a>　·　
  <a href="docs/SETUP.md"><strong>설치와 빌드</strong></a>　·　
  <a href="docs/REPORT.md"><strong>개발 보고서</strong></a>　·　
  <a href="docs/FINAL_REPORT.md"><strong>최종 보고서</strong></a>　·　
  <a href="https://github.com/ssu-per-pass/Chapssalddeok-Backend">백엔드</a>
</p>

# 찹쌀떡 · 이력서를 읽는 AI 면접관

서류 합격 연락을 받고 면접 전날까지, **내 이력서에서 나올 질문을 소리 내어 연습**하는 Android 앱입니다. 답변에 따라 꼬리질문이 이어지고, 면접이 끝나면 답변의 내용과 말버릇을 함께 돌아봅니다.

> **면접관**　검색 입력에 300ms 지연을 둔 이유는 무엇인가요?<br>
> **지원자**　잘 모르겠어요.<br>
> **면접관**　괜찮아요. 조금 다르게 여쭤볼게요.

질문에 막히면 한 번 더 쉽게 물어봅니다. 그래도 어렵다면 다음 질문으로 넘어갑니다. 같은 질문을 반복해서 받았던 사용자 경험을 개선한 사례입니다. [대화 처리 방식 읽기 →](docs/REPORT.md#conversation)

<p align="center">
  <img src="docs/demo.gif" width="720" alt="찹쌀떡 시연 — 면접 설정, 이력서 기반 질문, 결과 리포트, 전화면접 예약 (4배속)">
  <br><sub>태블릿 시연 (4배속) · 전체 영상은 <a href="docs/artifacts/demo.mp4">demo.mp4</a> · 결과물: <a href="docs/FINAL_REPORT.pdf">보고서 PDF</a> · <a href="docs/FINAL_REPORT.docx?raw=true">Word</a> · <a href="docs/artifacts/Chapssalddeok-v3.zip?raw=true">APK v3</a></sub>
</p>

## 면접 전부터 복습까지

| 01　이력서 등록 | 02　모의면접 |
|:---|:---|
| [![이력서 등록 화면](docs/slide-07.png)](docs/slide-07.png) | [![면접 설정 화면](docs/slide-08.png)](docs/slide-08.png) |
| 지원할 때 쓴 PDF를 올리고 지원 직무와 추출 내용을 확인합니다. | 질문을 듣고 목소리로 답합니다. 답변에 따라 최대 두 단계까지 꼬리질문이 이어집니다. |
| **03　피드백 리포트** | **04　회차별 기록** |
| [![결과 리포트 화면](docs/slide-09.png)](docs/slide-09.png) | [![면접 기록 화면](docs/slide-11.png)](docs/slide-11.png) |
| NCS 직무 역량에 따른 답변 평가와 말 속도·간투사·반복·구어체 표현을 확인합니다. 종합 60점 이상이면 **찹쌀떡**, 미만이면 **미역국**입니다. | 지난 면접의 판정과 점수, 말버릇의 변화를 살펴보고 보완할 질문을 다시 연습합니다. |

## 화면을 보지 않고 전화면접 연습하기

![휴대폰과 태블릿의 전화면접 예약 화면](docs/slide-10.png)

예약 시각에 앱이 전화처럼 울립니다. 전화를 받으면 짧은 구어체 질문이 나오고, 질문이 끝나자마자 앱이 듣기 시작합니다. 말을 시작한 뒤 **2초** 동안 조용하면 답변을 마치고, **15초** 동안 말이 없으면 안내 후 다시 듣기 시작합니다.

<details>
<summary><strong>폰과 태블릿의 홈 화면 비교</strong></summary>

![같은 앱의 태블릿 및 모바일 홈](docs/slide-06.png)

</details>

## 기술 스택

| 영역 | 기술 |
| :-- | :-- |
| **App** | <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"> <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"> <img src="https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3"> <img src="https://img.shields.io/badge/Koin-F88909?style=for-the-badge" alt="Koin"> <img src="https://img.shields.io/badge/Ktor%20Client-087CFA?style=for-the-badge&logo=ktor&logoColor=white" alt="Ktor Client"> |
| **Server** | <img src="https://img.shields.io/badge/Ktor%20Server-087CFA?style=for-the-badge&logo=ktor&logoColor=white" alt="Ktor Server"> <img src="https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"> <img src="https://img.shields.io/badge/Firebase%20Auth-DD2C00?style=for-the-badge&logo=firebase&logoColor=white" alt="Firebase Auth"> |
| **AI** | <img src="https://img.shields.io/badge/Groq%20LLM%20%C2%B7%20Whisper-F55036?style=for-the-badge" alt="Groq LLM %C2%B7 Whisper"> <img src="https://img.shields.io/badge/LG%20EXAONE-A50034?style=for-the-badge" alt="LG EXAONE"> |
| **Infra** | <img src="https://img.shields.io/badge/Oracle%20Cloud-F80000?style=for-the-badge&logo=oracle&logoColor=white" alt="Oracle Cloud"> <img src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker"> <img src="https://img.shields.io/badge/nginx-009639?style=for-the-badge&logo=nginx&logoColor=white" alt="nginx"> |

- **UI** — Jetpack Compose와 Material 3. 모든 화면을 `XxxPhoneScreen` / `XxxTabletScreen`으로 나눠 폰과 태블릿에 맞춘 배치를 씁니다.
- **아키텍처** — MVVM + Repository. ViewModel 12개가 `StateFlow`로 화면 상태를 관리하고, Repository 인터페이스 7개 뒤에 서버·기기 구현을 Koin으로 주입합니다.
- **통신** — 조회·등록은 Ktor Client REST, 면접 중 질문과 답변 음성(16 kHz PCM)은 WebSocket 하나로 주고받습니다.
- **기기 기능** — AudioRecord(녹음), TextToSpeech(질문 음성), AlarmManager(전화면접 예약), CameraX(영상 면접 미리보기).
- **AI** — 서버의 AI 라우터가 꼬리질문은 Groq 20b → Groq 120b → EXAONE, 질문 생성·평가는 Groq 120b → EXAONE 순서로 호출하고, 음성 인식은 Groq Whisper를 씁니다.

## 아키텍처

<p align="center"><img src="docs/diagram-architecture.png" width="760" alt="Android 앱 3계층, Ktor 서버 3계층, Firebase·PostgreSQL·Groq·EXAONE의 연결"></p>

<details>
<summary><strong>면접 한 회차의 데이터 흐름</strong></summary>
<br>
<p align="center"><img src="docs/diagram-interview-flow.png" width="680" alt="REST로 준비하고 WebSocket으로 진행하고 REST로 리포트를 받는 흐름"></p>
</details>

<details>
<summary><strong>패키지 구조</strong></summary>

```text
moe.misakachan.chapssalddeok
├─ presentation/   화면(Compose) + ViewModel — login · home · resume · interview · report · history · phone · account · settings
├─ domain/         모델 + Repository 인터페이스 (Android 의존 없음)
├─ data/           Repository 구현 — remote(ServerApi · InterviewSocketClient) · auth · *Mappers · ErrorMapper
├─ di/             Koin 모듈 (AppModules.kt)
└─ ui/             테마(색·글꼴·폰/태블릿 구분) · 공통 컴포넌트
```
</details>

## 테스트

| 구분 | 개수 | 실행 |
| :-- | --: | :-- |
| Android 단위 (ViewModel · Repository · Mapper) | 163 | `./gradlew :app:testDebugUnitTest` |
| Android 계측 (Compose 홈 화면) | 4 | `./gradlew :app:connectedDebugAndroidTest` |
| 서버 단위 (라우트 · WebSocket · AI 라우터 · 판정) | 99 | Backend 저장소에서 `./kotlin test` |

**처음 실행한다면** 앱만 써 보려면 [실행 가이드](docs/GUIDE.md)를, 소스에서 빌드하려면 [설치와 빌드](docs/SETUP.md)를 따라가세요. 기능별 작업 브랜치는 [브랜치 안내](docs/SETUP.md#versions)에 정리했습니다.

## 문서

| 문서 | 내용 |
| --- | --- |
| [최종 보고서](docs/FINAL_REPORT.md) | 모바일 프로그래밍 3단계 최종 보고서 요약과 PDF·Word 원본 |
| [실행 가이드](docs/GUIDE.md) | 앱 설치 후 이력서 등록부터 리포트·기록·전화면접까지 사용 방법 |
| [설치와 빌드](docs/SETUP.md) | APK 설치, 소스 빌드, Firebase·서버 연결, 테스트 실행, 문제 해결 |
| [개발 보고서](docs/REPORT.md) | 시스템 구조, 데이터 흐름, 문제 해결 과정 |
| [회의록](회의록/) | 주 2회, 총 8회의 회의 기록 |

## SSU퍼패스

| 팀원 | 역할 |
| --- | --- |
| 안용호 (팀장) | 앱 아키텍처 · 서버 · AI 연동 · 전화면접 |
| 김건우 | 앱 화면 구현 · 통합 · 문서화 |
| 배진영 | UX/UI 디자인 · QA · 발표 |

모바일 프로그래밍 팀 프로젝트　|　최종 발표 2026. 12. 9.　|　[백엔드 저장소](https://github.com/ssu-per-pass/Chapssalddeok-Backend) · [Android 구현 메모](IMPLEMENTATION_NOTES.md)
