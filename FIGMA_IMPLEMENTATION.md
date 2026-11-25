> 참고: 이 문서는 백엔드 연동 이전 샘플(데모) 상태에서 확인한 Figma 프레임 검증 기록입니다. 현재 연동 상태는 IMPLEMENTATION_NOTES.md를 보세요. 프레임별 Compose 파일과 레이아웃 내용은 유효하지만 '샘플 진입' 같은 접근 방법은 디버그 화면에만 남아 있습니다.

# Figma 앱 프레임 구현과 검증

## 조사 범위
- 파일: bqKTvT58oZoDhiG8NqrWtW
- 모든 페이지 확인: 0:1 (01 · 팀 공유 · 면접 리허설), 78:4828 (PPT).
- 디자인 페이지에서 실제 앱 화면 30개를 확인했다. 중복 이름도 node-id별로 구분했다.
- PPT의 Slide 1–14는 제안서/설명/시연 이미지로, 별도 앱 화면이 아니다.
- 로고, 마스코트, 색상표 211:4201, Navigation 샘플 및 사이드바 대안은 자산/컴포넌트로 처리했다.
- 이력서의 단계 없는 대안 및 기본형/몰입형 면접도 별도로 재현 가능하다.
- Figma 접근 또는 자산 다운로드가 막힌 프레임은 없었다.

## 접근
앱 시작 → 컴포넌트 갤러리 → **Figma 화면 상태 재현** → 프레임명.
각 상태는 실제 화면 Composable을 사용하며 뒤로가기로 목록에 돌아온다.
카메라 오류/마이크 미감지는 **다시 확인**으로 정상 상태로 복구된다.
로딩과 질문 재생 상태는 디버그에서 멈춘 상태로 확인하고 일반 면접에서는 자동으로 전환된다.
디버그 APK에서는 MainActivity의 sample_frame Intent extra로 같은 프레임에 직접 진입할 수 있다. 릴리스에서는 이 extra를 무시한다.

## 프레임별 결과
| Figma 프레임명 | node-id | 앱에서 접근하는 경로 | 구현 상태 | 에뮬레이터 검증 결과 | Compose 파일 |
|---|---|---|---|---|---|
| A-S01 · 면접 설정 — AI면접관 얼굴 설정 · 연습 모드 | 197:5076 | 모의면접 → 설정 → 얼굴 표시 / 영상·음성 선택 · 디버그 197:5076 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5076.png) · 얼굴 팝업 선택 → 몰입형 면접 표시 확인 | InterviewSetupTabletScreen.kt / SetupEnvironmentPanel.kt |
| A-S01 · 면접 설정 — 카메라 오류 · 연습 모드 | 197:5266 | 디버그 → 해당 오류 상태 → 다시 확인 · 디버그 197:5266 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5266.png) · 오류 → 다시 확인 → 정상 복구 확인 | InterviewSetupTabletScreen.kt / SetupEnvironmentPanel.kt |
| A-S01 · 면접 설정 — 기본 · 연습 모드 | 197:5453 | 모의면접 → 설정 → 얼굴 표시 / 영상·음성 선택 · 디버그 197:5453 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5453.png) · 설정 선택·하단 시작 버튼 접근 확인 | InterviewSetupTabletScreen.kt / SetupEnvironmentPanel.kt |
| I01 · 연습 모드 — 질문 듣기 | 197:5639 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:5639 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5639.png) · 폰 질문 재생 → 준비 자동 전환 확인 | InterviewRoomTabletScreen.kt / InterviewRoomPhoneScreen.kt |
| I01 · 연습 모드 — 질문 듣기 / 몰입형 화상 면접 | 197:5689 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:5689 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5689.png) · 태블릿 몰입형 3문항 진행 확인 | ImmersiveInterviewScreen.kt |
| I01 · 연습 모드 — 눌러서 답변하기 / 몰입형 화상 면접 | 197:5716 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:5716 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5716.png) · 마이크 버튼 → 녹음 상태 확인 | ImmersiveInterviewScreen.kt |
| I02 · 연습 모드 — 답변 준비 | 197:5743 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:5743 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5743.png) · 폰 준비 → 답변 시작 확인 | InterviewRoomTabletScreen.kt / InterviewRoomPhoneScreen.kt |
| I03 · 연습 모드 — 답변 녹음 | 197:5783 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:5783 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5783.png) · 폰 녹음 → 답변 완료 확인 | InterviewRoomTabletScreen.kt / InterviewRoomPhoneScreen.kt |
| I04 · 연습 모드 — 다음 질문 준비 | 197:5835 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:5835 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5835.png) · 완료 → 다음 질문 자동 전환 확인 | InterviewRoomTabletScreen.kt / InterviewRoomPhoneScreen.kt |
| 홈 | 197:5885 | 샘플 진입 → 홈 · 디버그 197:5885 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-5885.png) · 과거 기록 열기 후 홈 최신 Backend 확인 | HomeTabletScreen.kt / HomePhoneScreen.kt |
| B01 · 온보딩 / 로그인 전 | 197:6055 | 앱 시작 · 디버그 197:6055 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6055.png) · 일반 진입·회원가입·갤러리 버튼 확인 | AuthFlowScreen.kt |
| B02 · 로그인 / 홈 진입 | 197:6116 | 온보딩 → 로그인하고 시작하기 · 디버그 197:6116 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6116.png) · 가입 후 로그인 → 입력한 이름의 홈 확인 | AuthFlowScreen.kt |
| B03 · 회원가입 / 가입 후 로그인 | 197:6174 | 온보딩 → 회원가입 · 디버그 197:6174 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6174.png) · 3개 필드·동의 → 가입 완료 → 로그인 확인 | AuthFlowScreen.kt |
| A-R01 · 이력서 — 초기 업로드 | 197:6240 | 내 이력서 → PDF 이력서 올리기 · 디버그 197:6240 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6240.png) · 고정 상태 확인 | ResumeRegistrationScreen.kt |
| A-R01 · 이력서 — 초기 업로드 | 197:6348 | 내 이력서 → PDF 이력서 올리기 · 디버그 197:6348 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6348.png) · 폰 파일 선택 → 추출 → 등록 확인 | ResumeRegistrationScreen.kt |
| A-S02 · 면접 설정 — 음성 면접 선택 · 연습 모드 | 197:6507 | 모의면접 → 설정 → 얼굴 표시 / 영상·음성 선택 · 디버그 197:6507 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6507.png) · 폰 음성 선택 → 3문항 완료 확인 | InterviewSetupTabletScreen.kt / SetupEnvironmentPanel.kt |
| A-S03 · 음성 면접 — 마이크 입력 미감지 · 연습 모드 | 197:6694 | 디버그 → 해당 오류 상태 → 다시 확인 · 디버그 197:6694 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6694.png) · 다시 확인 → 입력 감지됨·준비 완료 복구 확인 | InterviewSetupTabletScreen.kt / SetupEnvironmentPanel.kt |
| A-R01 · 이력서 — 업로드 완료 | 197:6882 | 등록 완료 / 디버그의 단계 없는 대안 · 디버그 197:6882 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6882.png) · 고정 상태 확인 | ResumeRegistrationScreen.kt |
| A-R01 · 이력서 — 업로드 | 197:6964 | 디버그의 단계 없는 업로드 대안 · 디버그 197:6964 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-6964.png) · 고정 상태 확인 | ResumeRegistrationScreen.kt |
| A-R02 · 이력서 — 초기 추출 확인 | 197:7047 | 내 이력서 → 등록 → 파일 선택 → 내용 확인하기 · 디버그 197:7047 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-7047.png) · 폰 추출 확인 → 등록 완료 → 설정 확인 | ResumeRegistrationScreen.kt |
| I02 · 연습 모드 — 답변 녹음 중 / 다시 눌러 정지 | 197:7175 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 197:7175 | 구현 | [태블릿 캡처](build/figma-verification/tablet-197-7175.png) · 태블릿 마이크 시작·완료 확인 | ImmersiveInterviewScreen.kt |
| I01 · 실전 모드 — 질문 듣기 / 몰입형 화상 면접 | 202:4629 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 202:4629 | 구현 | [태블릿 캡처](build/figma-verification/tablet-202-4629.png) · 고정 상태 확인 | ImmersiveInterviewScreen.kt |
| I02 · 실전 모드 — 답변 녹음 중 / 다시 눌러 정지 | 202:4683 | 면접 설정 → 시작 / 디버그의 해당 고정 상태 · 디버그 202:4683 | 구현 | [태블릿 캡처](build/figma-verification/tablet-202-4683.png) · 고정 상태 확인 | ImmersiveInterviewScreen.kt |
| A-F01 · 결과 리포트 — 초기 종합 요약 | 202:3656 | 홈 최신 리포트 / 기록 → 선택 회차 · 디버그 202:3656 | 구현 | [태블릿 캡처](build/figma-verification/tablet-202-3656.png) · 폰·태블릿 요약 / 회차 ID 분리 확인 | ReportExperience.kt |
| A-F02 · 결과 리포트 — 초기 질문 상세 | 202:3810 | 리포트 → 질문 선택 → 자세히 보기 · 디버그 202:3810 | 구현 | [태블릿 캡처](build/figma-verification/tablet-202-3810.png) · 폰 상세 열기·재생/정지·뒤로가기 확인 | ReportExperience.kt |
| A-F00 · 결과 리포트 — 요약 생성 중 | 218:5108 | 면접 종료 → 리포트 보기 / 디버그의 고정 로딩 · 디버그 218:5108 | 구현 | [태블릿 캡처](build/figma-verification/tablet-218-5108.png) · 일반 면접 생성 대기 → 요약 전환 확인 | ReportExperience.kt |
| A-F00 · 결과 리포트 — 요약 생성 중 | 218:5359 | 면접 종료 → 리포트 보기 / 디버그의 고정 로딩 · 디버그 218:5359 | 구현 | [태블릿 캡처](build/figma-verification/tablet-218-5359.png) · 고정 상태 확인 | ReportExperience.kt |
| L05 · 면접 기록 — 기록 없음 | 218:5612 | 디버그 → 기록 없음 · 디버그 218:5612 | 구현 | [태블릿 캡처](build/figma-verification/tablet-218-5612.png) · 고정 상태 확인 | HistoryTabletScreen.kt / HistoryPhoneScreen.kt |
| 면접 기록 — 이전 면접 리스트 | 218:5673 | 사이드바 → 면접 기록 · 디버그 218:5673 | 구현 | [태블릿 캡처](build/figma-verification/tablet-218-5673.png) · 태블릿 직무·시각·소요 시간 / 기록 열기 확인 | HistoryTabletScreen.kt / HistoryPhoneScreen.kt |
| 면접 기록 — 필터 펼침 | 218:5776 | 면접 기록 → 필터 · 디버그 218:5776 | 구현 | [태블릿 캡처](build/figma-verification/tablet-218-5776.png) · 고정 상태 확인 | HistoryTabletScreen.kt / HistoryPhoneScreen.kt |

## 시안 없는 화면
| 화면 | 경로 | 구현 |
|---|---|---|
| 이력서 관리 목록·삭제 확인 | 내 이력서 → 삭제 | 기존 카드·삭제 확인창 재사용 |
| 전화면접 예약·취소 | 전화면접 → 새 예약 만들기 / 취소 | 공통 AppTextField/AppButton, 날짜 범위·최대 개수 검사 |
| 앱 설정 | 사이드바 설정 / 폰 상단 설정 | 프로필, 알림 선호, 연습 피드백 표시 |
| 면접관 얼굴 선택 팝업 | 면접 설정 → AI 면접관 얼굴 표시 → 얼굴 선택 | Figma의 얼굴 표시 스위치를 확장, 공통 선택 카드와 기존 마스코트 |
| 면접 종료 확인 | 진행 화면 → 면접 종료 / 시스템 뒤로가기 | 계속하기 / 종료 |
| 샘플 인증 완료 안내 | 회원가입 → 동의하고 회원가입 | 로그인 화면으로 돌아오며 완료 안내 |

## 자산 및 스타일
- 기존 Pretendard 폰트, 색상 리소스, 아이콘, 로고 및 마스코트 벡터를 재사용한다.
- 소개/홈의 마이크 일러스트는 Figma의 편집 가능한 카드/파형 도형을 Compose로 구성했다. 전체 화면 이미지를 UI로 사용하지 않는다.
- Figma 197:5691 면접관 자리표시와 197:7119 PDF 미리보기는 원본 노드 PNG로 내려받아 drawable-nodpi에 포함했다.
- 폰은 같은 상태/동작을 받으며 카드/등록/리포트를 1열 또는 2열 지표로 배치한다.
- 앱 바와 시스템 바를 포함한 실제 기기 영역이 Figma의 1440×960 및 1440×1121 캔버스와 달라 세로가 긴 화면은 스크롤된다. 픽셀 단위 자동 이미지 일치율 검증은 하지 않는다.

## 실제 검증 기록
- 태블릿: Pixel_Tablet API 36, 2560×1600 가로. 30개 node-id를 실제 production Composable로 열고 각각 PNG를 저장했다.
- 캡처: build/figma-verification/tablet-{node-id의 콜론을 하이픈으로 바꾼 값}.png. Figma 원본 스크린샷과 주요 구성을 육안 대조했다.
- 폰: 별도 Medium_Phone_API_37.0 AVD, 1080×2400 세로. 온보딩 스크롤 → 샘플 홈 → 이력서 선택 → 추출 확인 → 등록 완료 → 음성 면접 3문항 완료 → 생성 대기 → 리포트까지 직접 진행했다.
- 폰: 질문 상세 열기, 샘플 재생/일시정지, 시스템 뒤로가기의 종합 요약 복귀, 하단 면접 기록 진입을 확인했다.
- 폰에서 긴 질문 제목이 상세 버튼을 밀어내는 문제와 등록/리포트 단계 전환의 스크롤 문제를 수정했다.
- 질문 원문으로 상세와 재연습을 연결하고, 음성 완료 회차는 비언어 지표를 제외한다. 완료 시 매체와 실제 샘플 경과 시간도 기록에 보관한다.
- build/ 아래 PNG는 로컬 검증 산출물이며 Git 추적 대상이 아니다.

- 태블릿: 안드로이드 개발과 Backend를 각각 3문항 완료하고 각 기록을 열었다. 과거 안드로이드 리포트 조회 후 홈 리포트가 Backend 최신 회차를 여는 것을 재확인했다.
- 태블릿: 카메라 오류 복구, 얼굴 팝업 선택/닫힘 및 선택한 마스코트 표시, 꼬리질문 끄기(3문항), 전화 예약 생성/유지/취소, 피드백 끄기와 리포트 변경을 확인했다.
- 디버그 프레임의 이력서 ID는 면접 시작 시 실제 샘플 세션 이력서로 보정한다.

- 태블릿: 일반 온보딩 → 회원가입(Tester/demo@example.com/샘플 비밀번호) → 필수 동의 → 가입 완료 안내 → 로그인 → Tester 홈을 확인했다. 실제 계정 생성/인증 요청은 없다.
- 태블릿: 일반 온보딩 → 컴포넌트 갤러리 → Figma 상태 목록 → 카메라 오류 프레임 → 시스템 뒤로가기 → 목록 → 갤러리 복귀를 확인했다.
- 최종 프로필 이름 전달 보정 후 빌드·설치·16개 테스트를 재실행하고 설정/이력서 추출 확인 프레임을 재캡처했다. 다른 화면은 같은 UI 구현의 앞선 캡처를 사용한다.

## 빌드
Android Studio 포함 JDK로 clean 후 :app:installDebug :app:testDebugUnitTest -x :app:processDebugGoogleServices 성공.
단위 테스트 16개 통과. 회차별 결과 불변성, 종료 중복 방지, ID 조회, 꼬리질문 옵션, 환경 오류 시작 제한, 음성 지표·질문 원문·소요 시간 스냅샷을 포함한다.
최종 APK: app/build/outputs/apk/debug/app-debug.apk, 56,298,044바이트, 2026-11-17 22:36:56 생성(호스트 시간).
브랜치 feature/kgw-login을 유지했고 기존 변경 사항을 보존했다. git diff --check에서 공백 오류가 없었다.

## 샘플의 범위
인증·PDF 추출·질문·전사·결과는 로컬 샘플이다. 실제 촬영·녹음·음성 파일 재생·서버 인증·전화·알림 발송은 하지 않는다.
답변 듣기는 샘플 타임라인 재생/정지를 시연한다.
이력서 입력/추출 수정/직무, 면접 모드/길이/얼굴/꼬리질문, 리포트 질문 선택/상세/재연습, 기록 필터 및 팝업은 동작한다.
면접 종료 시 ID·완료 일시·직무·결과를 불변 스냅샷으로 보관하고 홈은 최신 완료 ID, 기록은 선택 ID를 연다.
프로세스 종료 후의 영구 저장은 이 샘플 범위에 포함하지 않는다.
