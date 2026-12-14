[찹쌀떡 홈](../README.md)　/　[실행 가이드](GUIDE.md)　/　[설치와 빌드](SETUP.md)　/　개발 보고서

# 찹쌀떡 Android 개발 보고서

**SSU퍼패스 · 안용호, 김건우, 배진영 · 2026년 12월 9일**<br>
모바일 프로그래밍 팀 프로젝트의 최종 발표와 Android·Backend 저장소 코드를 바탕으로 작성했습니다. 기능별 브랜치는 [설치 가이드](SETUP.md#versions)에 정리했습니다.

## 1. 사용자가 해결하려는 문제

이력서에 “검색 성능을 개선했다”라고 적은 지원자는 면접에서 지연 시간을 왜 그렇게 정했는지, 어떤 예외를 만났는지 설명해야 합니다. 답변을 준비할 때 어려운 부분은 자신의 경험에서 나올 질문을 예상하고, 실제로 말해 본 뒤 빠진 근거를 찾는 일입니다.

찹쌀떡은 **이력서에 기반한 질문 → 음성 답변 → 질문별 피드백 → 같은 질문 재연습**을 한 흐름으로 연결했습니다. 사용자는 처음부터 면접 전체를 다시 진행하지 않고도 부족했던 질문에 집중할 수 있습니다.

## 2. 시연으로 본 사용자 경험

![폰과 태블릿에서 보는 면접 결과](slide-09.png)

최종 발표는 **이력서 기반 AI 면접과 언어·비언어 피드백**을 핵심 기능으로, **전화면접과 면접 기록**을 부가 기능으로 소개합니다. 말 속도·간투사·반복·구어체 표현은 발화 습관을, NCS 직무 역량 평가는 답변 내용을 다룹니다. 영상 면접에서는 카메라 미리보기와 자세·정면 응시 지표의 전송 경로를 구현했습니다.

시연 중에는 검색 입력에 적용한 `debounce`와 `flatMapLatest`의 선택 이유가 질문으로 나왔습니다. 면접이 끝나면 전체 평가와 발화 지표를 보고 질문 하나를 열어 답변에서 빠진 설명을 확인할 수 있습니다.

| 사용 맥락 | 설계 결정 | 확인 방법 |
| --- | --- | --- |
| 휴대폰에서 면접 준비 | 조건 선택과 장비 점검을 두 단계로 분리 | [폰 설정 화면](../app/src/main/java/moe/misakachan/chapssalddeok/presentation/interview/InterviewSetupPhoneScreen.kt) |
| 태블릿에서 면접 준비 | 조건과 환경을 한 화면에서 비교 | [태블릿 설정 화면](../app/src/main/java/moe/misakachan/chapssalddeok/presentation/interview/InterviewSetupTabletScreen.kt) |
| 휴대폰에서 결과 확인 | 재연습과 질문 목록을 먼저 제시하고 주요 발화 지표 두 개 뒤에 나머지를 펼침 | [리포트 화면](../app/src/main/java/moe/misakachan/chapssalddeok/presentation/report/ReportExperience.kt) |
| 예약 시간에 앱이 닫혀 있음 | 시스템 알람과 수신 알림을 연결하고 기기 설정을 사전에 안내 | [알람 등록](../app/src/main/java/moe/misakachan/chapssalddeok/data/phone/AndroidScheduleAlarms.kt) · [수신 처리](../app/src/main/java/moe/misakachan/chapssalddeok/data/phone/IncomingCall.kt) |

## 3. Android에서 AI 리포트까지

![Firebase 인증, Android 앱, Ktor 서버, PostgreSQL과 AI 공급자의 연결 구조](slide-13.png)

| 계층 | 책임과 기술 |
| --- | --- |
| Android | Compose와 Material 3로 화면 구성, ViewModel과 StateFlow로 상태 관리, Koin으로 의존성 연결 |
| 인증·전송 | Firebase가 ID 토큰을 발급하고 Ktor 서버가 검증합니다. 사용자와 이력서 정보는 REST, 실시간 면접은 WebSocket을 사용합니다. |
| 면접 처리 | 서버가 PDF에서 텍스트를 추출하고 직무와 연결해 질문을 만듭니다. InterviewFlow가 한 세션에서 최대 두 단계의 꼬리질문을 관리합니다. |
| 음성과 평가 | 한국어 TTS로 질문을 읽고 Groq Whisper로 답변을 전사합니다. SpeechAnalyzer가 발화 지표를 계산하고 AnswerEvaluator와 ReportScoring이 내용 평가와 결과 산출을 담당합니다. |
| 저장·운영 | PostgreSQL에 이력서·면접·리포트를 보관합니다. 발표에서 소개한 운영 환경은 OCI VM, Docker, nginx, systemd와 HTTPS입니다. |

서버의 AI 라우터는 Groq 사용이 어려울 때 EXAONE으로 전환합니다. 같은 이력서·직무의 질문은 재사용하고 동시 면접 수를 제한해 공급자 한도와 서버 부하를 관리합니다. 자동 테스트는 서버 단위 99개, Android 단위 163개와 계측 4개입니다.

**찹쌀떡 판정**　리포트는 답변 내용(0.6), 말하는 방식(0.25), 비언어(0.15)의 가중 평균으로 종합 점수를 냅니다. 값이 없는 항목은 빼고 나머지 가중치로 다시 계산하며, 60점 이상이면 찹쌀떡, 미만이면 미역국으로 판정합니다. 말 속도는 분당 250~400음절을 기준으로, 간투사·반복·구어체 표현은 어절 단위 규칙으로 셉니다. [ReportScoring](https://github.com/ssu-per-pass/Chapssalddeok-Backend/blob/master/src/domain/report/ReportScoring.kt)

### 한 문항의 데이터 흐름

단일 Android 앱 모듈에서 Compose 화면은 상태를 표시하고, ViewModel은 사용자 행동과 서버 이벤트를 처리합니다. 도메인 인터페이스에 실제 저장소와 기기 구현을 연결하는 지점은 [AppModules.kt](../app/src/main/java/moe/misakachan/chapssalddeok/di/AppModules.kt)입니다.

```mermaid
sequenceDiagram
    actor U as 지원자
    participant A as Android 앱
    participant F as Firebase Auth
    participant S as 면접 서버
    U->>A: 로그인
    A->>F: 사용자 인증
    F-->>A: ID 토큰
    A->>S: 사용자 확인 및 이력서 PDF 등록
    S-->>A: 이력서 정보
    A->>S: 면접 조건으로 세션 생성
    S-->>A: 세션 ID
    A->>S: 인증된 WebSocket 연결
    loop 질문별 진행
        S-->>A: 질문 이벤트
        A-->>U: 한국어 TTS로 질문 재생
        U->>A: 답변 시작 및 발화
        A->>S: 시작 이벤트와 PCM 오디오 전송
        A->>S: 답변 종료 이벤트
        S-->>A: 전사 또는 진행 상태
    end
    A->>S: 세션 리포트 요청
    S-->>A: 분석 결과
    A-->>U: 피드백 및 재연습 선택
```

**저장과 실시간 통신을 구분한 이유**　이력서 목록과 지난 리포트는 필요할 때 다시 조회할 수 있습니다. 진행 중인 면접에서는 질문과 녹음 데이터가 양방향으로 오갑니다. 앱은 조회·생성에 REST를 사용하고 면접 중에는 WebSocket을 유지합니다. 제어 이벤트는 JSON 텍스트로, 음성은 16 kHz 모노 16비트 PCM 바이너리로 보냅니다. CameraX 영상은 기기 미리보기에만 사용합니다.

| 앱의 작업 | 주요 요청 경로 |
| --- | --- |
| 사용자 조회와 프로필 수정 | `/api/v1/me` |
| PDF 등록과 이력서 목록 | `/api/v1/resumes` |
| 세션 생성과 기록 조회 | `/api/v1/interviews` |
| 실시간 면접 | `/ws/interviews/{id}` |
| 리포트 생성과 조회 | `/api/v1/interviews/{id}/report` |
| 전화면접 예약 관리 | `/api/v1/phone-schedules` |

요청 형식은 [ServerApi](../app/src/main/java/moe/misakachan/chapssalddeok/data/remote/ServerApi.kt)와 [InterviewSocketClient](../app/src/main/java/moe/misakachan/chapssalddeok/data/remote/InterviewSocketClient.kt)에서 확인할 수 있습니다.

<a id="conversation"></a>
## 4. 테스트에서 달라진 면접 경험

### 같은 질문을 반복하지 않도록

짧은 답변에서 모른다는 뜻이 감지되면 서버가 한 번만 더 쉽게 질문합니다. 지원자가 다시 모른다고 하면 다음 질문으로 이동합니다. 앱은 새 질문을 읽기 전에 짧은 응답을 먼저 재생합니다. 사용자가 앞선 답변을 면접관이 들었다고 느끼게 하는 것이 목적입니다. [앱 변경 내역](https://github.com/ssu-per-pass/Chapssalddeok-Android/commit/14891d1)

### 전화에서는 화면을 보지 않아도 되도록

일반 면접의 긴 질문과 수동 녹음 버튼을 그대로 사용하면 통화 중에도 화면을 봐야 했습니다. 전화 전용 질문을 짧은 구어체로 바꾸고 질문 재생이 끝나는 순간부터 자동으로 듣습니다.

| 감지 상태 | 다음 동작 |
| --- | --- |
| 발화가 시작된 후 2초 동안 조용함 | 현재 답변을 마치고 다음 단계로 이동 |
| 처음부터 15초 동안 발화 없음 | 안내 후 자동으로 다시 듣기 시작 |

음량은 0.25초 단위로 측정하며, 0.5초 이상 말소리가 이어져야 발화가 시작된 것으로 봅니다. 잡음 한 번에 답변이 시작된 것으로 판단하지 않기 위해서입니다.

### 취소한 이력서가 목록에 남지 않도록

지원 직무를 확인할 때는 PDF가 이미 서버에 올라가 있었습니다. 등록을 중간에 취소하면 업로드한 항목을 정리하고, 직무를 입력해야 다음 단계로 진행하게 했습니다. 사용자 피드백에 따라 답변 없이 면접을 종료하면 빈 리포트를 만들지 않고 홈으로 돌아갑니다. [등록 취소 처리](https://github.com/ssu-per-pass/Chapssalddeok-Android/commit/7c86e17)

### 병합 이력

| 단계 | 결과 |
| --- | --- |
| [#1 앱 기반](https://github.com/ssu-per-pass/Chapssalddeok-Android/pull/1) | 화면 공통 요소와 서버 연결 기반을 마련하고 폰과 태블릿 구성을 분리했습니다. |
| [#2 모바일 경험](https://github.com/ssu-per-pass/Chapssalddeok-Android/pull/2) | 면접 전후 동선을 정리하고 마이페이지와 설정을 추가했습니다. |
| [#3 서버 연동](https://github.com/ssu-per-pass/Chapssalddeok-Android/pull/3) | 샘플 흐름을 Firebase 인증, 실제 PDF 업로드, 실시간 면접, 리포트와 예약 저장소에 연결했습니다. |
| [#4 전화면접](https://github.com/ssu-per-pass/Chapssalddeok-Android/pull/4) | 벨소리·진동·잠금 화면 수신을 도입하고 정확한 알람을 등록할 수 없을 때의 처리 방식을 보완했습니다. |

**예약 시 앱이 종료되던 문제**　예약 정보가 서버에 저장돼도 기기에서 알람을 등록하지 못하면 약속한 시각에 면접을 시작하기 어렵습니다. [수정 커밋](https://github.com/ssu-per-pass/Chapssalddeok-Android/commit/8851bfe)은 알람 권한을 선언하고 `setAlarmClock` 호출이 권한 문제로 거부되면 `setAndAllowWhileIdle`로 대체합니다. 이 경우 절전 상태에 따라 전달이 늦어질 수 있습니다.

## 5. 검증과 다음 단계

[단위 테스트](../app/src/test/java/moe/misakachan/chapssalddeok)는 면접 진행, 예약, 이력서 등록, 서버 응답 변환과 예외 처리를 다루고, [홈 계측 테스트](../app/src/androidTest/java/moe/misakachan/chapssalddeok/presentation/HomeScreenTest.kt)는 고정 상태로 Compose 화면을 확인합니다. 최종 발표 전에는 아래 시나리오를 태블릿과 휴대폰에서 처음부터 끝까지 진행했습니다.

| 시나리오 | 확인 기준 |
| --- | --- |
| 로그인 → PDF 등록 → 면접 종료 → 기록 다시 열기 | 같은 회차의 질문과 분석 결과가 유지됨 |
| 서로 다른 직무로 면접 2회 | 회차별 날짜·직무·리포트가 섞이지 않음 |
| 답변 없이 면접 종료 | 리포트 없이 홈으로 이동 |
| 전화면접 예약 → 화면 잠금 → 예약 시각 수신 | 잠금 화면 수신, 벨소리·진동, 버튼 없는 자동 진행 |
| 작은 폰과 태블릿에서 주요 화면 순회 | 버튼과 라벨이 잘리거나 겹치지 않음 |

**다음 단계**　자세·정면 응시 분석 모델 연결, 녹음 다시 듣기, 회원 탈퇴, 앱이 종료된 뒤의 면접 이어하기, 예약 동기화와 음성 조각 전송의 재시도 처리를 다음 개선 과제로 둡니다.

[설치 및 테스트 절차로 이동](SETUP.md)


## 근거 자료

- SSU퍼패스, 《찹쌀떡 발표 PPT》, 2026. 12. 9. — 2~5쪽 기획과 기능, 6~11쪽 화면, 12~16쪽 기술 구성, 17~19쪽 문제 해결.
- Android 저장소 PR #1~#4와 기능 브랜치 변경 이력, [Backend 저장소](https://github.com/ssu-per-pass/Chapssalddeok-Backend) 코드와 API 명세(`docs/api.md`).
- [Android 알람 동작 문서](https://developer.android.com/develop/background-work/services/alarms) · [GitHub Mermaid 표기](https://docs.github.com/en/get-started/writing-on-github/working-with-advanced-formatting/creating-diagrams)
