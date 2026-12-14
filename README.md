![찹쌀떡 — 면접에 착 붙는 연습. SSU퍼패스 모바일 프로그래밍 팀 프로젝트](docs/slide-01.png)

<p align="center">
  <a href="docs/FINAL_REPORT.md"><strong>최종 보고서</strong></a>　·　
  <a href="docs/SETUP.md"><strong>설치하고 실행하기</strong></a>　·　
  <a href="docs/REPORT.md"><strong>개발 보고서</strong></a>　·　
  <a href="docs/DEMO.md">시연 가이드</a>　·　
  <a href="https://github.com/ssu-per-pass/Chapssalddeok-Backend">백엔드</a>
</p>

# 찹쌀떡 · 이력서를 읽는 AI 면접관

서류 합격 연락을 받고 면접 전날까지, **내 이력서에서 나올 질문을 소리 내어 연습**하는 Android 앱입니다. 답변에 따라 꼬리질문이 이어지고, 면접이 끝나면 답변의 내용과 말버릇을 함께 돌아봅니다.

> **면접관**　검색 입력에 300ms 지연을 둔 이유는 무엇인가요?<br>
> **지원자**　잘 모르겠어요.<br>
> **면접관**　괜찮아요. 조금 다르게 여쭤볼게요.

질문에 막히면 한 번 더 쉽게 물어봅니다. 그래도 어렵다면 다음 질문으로 넘어갑니다. 같은 질문을 반복해서 받았던 사용자 경험을 개선한 사례입니다. [대화 처리 방식 읽기 →](docs/REPORT.md#conversation)

### 결과물

[최종 보고서 PDF](docs/FINAL_REPORT.pdf)　·　[APK 다운로드 (v3 ZIP)](docs/artifacts/Chapssalddeok-v3.zip?raw=true)　·　[태블릿 시연 영상 (2분)](docs/artifacts/demo.mp4)

팀 공유용 v3 디버그 빌드입니다. ZIP에서 `app-debug.apk`를 꺼내 설치합니다. [설치 방법 및 서명 확인](docs/SETUP.md#apk)

## 면접 전부터 복습까지

| 01　이력서 등록 | 02　모의면접 |
|:---|:---|
| [![이력서 등록 화면](docs/slide-07.png)](docs/slide-07.png) | [![면접 설정 화면](docs/slide-08.png)](docs/slide-08.png) |
| 지원할 때 쓴 PDF를 올리고 지원 직무와 추출 내용을 확인합니다. | 질문을 듣고 목소리로 답합니다. 답변에 따라 최대 두 단계까지 꼬리질문이 이어집니다. |
| **03　피드백 리포트** | **04　회차별 기록** |
| [![결과 리포트 화면](docs/slide-09.png)](docs/slide-09.png) | [![면접 기록 화면](docs/slide-11.png)](docs/slide-11.png) |
| NCS 직무 역량에 따른 답변 평가와 말 속도·더듬기·중복·비정제 표현을 확인합니다. | 지난 면접의 판정과 점수, 말버릇의 변화를 살펴보고 보완할 질문을 다시 연습합니다. |

## 화면을 보지 않고 전화면접 연습하기

![휴대폰과 태블릿의 전화면접 예약 화면](docs/slide-10.png)

예약 시각에 앱이 전화처럼 울립니다. 전화를 받으면 짧은 구어체 질문이 나오고, 질문이 끝나자마자 앱이 듣기 시작합니다. 말을 시작한 뒤 **2초** 동안 조용하면 답변을 마치고, **15초** 동안 말이 없으면 질문을 다시 들려줍니다.

<details>
<summary><strong>폰과 태블릿의 홈 화면 비교</strong></summary>

![같은 앱의 태블릿 및 모바일 홈](docs/slide-06.png)

</details>

## 개발 환경

| 구성 | 사용 기술 |
| --- | --- |
| Android | Kotlin · Jetpack Compose · Material 3 · Koin · Ktor Client |
| 인증과 데이터 | Firebase Authentication · Ktor Server · PostgreSQL |
| 실시간 면접 | WebSocket · AudioRecord · Whisper · 한국어 TTS |
| 질문과 평가 | Groq · EXAONE · AI 라우터 |
| 배포 | OCI VM · Docker · nginx · systemd · HTTPS |

**처음 실행한다면** Android SDK 37과 JDK 17 이상, 팀 Firebase 설정 파일을 준비하세요. [설치 가이드](docs/SETUP.md)에서 빌드부터 첫 리포트 확인까지 따라갈 수 있습니다.

> **버전 안내**　이 문서는 2026년 12월 9일 최종 발표 기준입니다. 발표에 포함된 기기 내 자세·정면 응시 분석은 현재 확인한 `master`에서 재현되지 않습니다. 전화면접 자동 진행과 모바일 UI는 [기능별 브랜치 안내](docs/SETUP.md#versions)를 확인하세요.

## SSU퍼패스

**안용호 · 김건우 · 배진영**　|　모바일 프로그래밍 팀 프로젝트　|　2026. 12. 9.

[기술 설계와 문제 해결](docs/REPORT.md) · [실행 오류 해결](docs/SETUP.md#troubleshooting) · [Android 구현 메모](IMPLEMENTATION_NOTES.md)
