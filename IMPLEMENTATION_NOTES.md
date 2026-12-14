# 구현 현황 (백엔드 연동 후)

모든 화면이 실제 ViewModel과 저장소를 통해 서버·Firebase와 통신합니다. 이전 샘플 세션(SampleSession)은 제거했습니다.

## 화면별 연동
| 화면 | 연동 대상 |
| --- | --- |
| 로그인/가입 | Firebase 이메일·Google 인증 → 서버 `me()`로 사용자 생성. 실패하면 로그아웃 처리 |
| 홈 | 프로필, 이력서 목록, 최근 면접 기록, 대기 중 전화 예약을 모아 표시 |
| 마이페이지/설정 | 프로필 조회·수정(서버), 비밀번호 변경(Firebase, 이메일 계정만), 알림·피드백 선호(로컬 SharedPreferences) |
| 이력서 | 목록·삭제, PDF 선택 후 업로드·추출 확인·등록(최대 5개, 5MB, 20쪽) |
| 면접 설정 | 이력서·직무·질문 수·진행 방식 선택 후 면접 세션 생성, 카메라·마이크 사전 점검 |
| 면접 진행 | 면접 WebSocket. 질문은 TTS로 읽고 답변은 PCM으로 녹음해 전송, 전사 표시, CameraX 자기 화면 |
| 리포트 | 면접 종료 후 평가를 요청해 결과 표시. AI 오류면 평가 건너뛰기 제공 |
| 기록 | 면접 목록(최신순), 항목에서 리포트 열기 |
| 전화 예약 | 예약 생성·취소·목록(서버). AlarmManager 알람과 알림 딥링크로 시각에 면접 시작 |

## 오류·로딩 규칙
- 저장소는 `Result<T>`, 실패는 `AppError`(한국어 메시지). ViewModel UI 상태에 `loading`/`error`를 두고 화면이 배너와 '다시 시도'를 보여 줍니다.
- 목록 화면(홈·이력서·기록·전화 예약)은 `ON_RESUME`에 새로 불러옵니다. ViewModel은 Context·Activity를 저장하지 않습니다(Google 로그인 때만 호출 인자로 받아 쓰고 버립니다). 파일·오디오 입출력은 IO 디스패처에서 합니다.

## 디버그 전용 코드
- `presentation/debug`: `ConnectionCheck`(ServerApi 직접 호출), `ComponentGallery`, `FigmaStates`(Figma 프레임 재현용 정적 상태).
- 각 화면 파일의 `sample*State`는 `@Preview`와 `FigmaStates`에서만 쓰는 예시 데이터이며 운영 경로에서는 참조하지 않습니다.

## 테스트
- 단위 테스트: ViewModel·매퍼·오류 변환 등(`testDebugUnitTest`).
- 계측 테스트: `HomeScreenTest`가 고정한 `HomeUiState`로 무상태 `HomeScreen`을 검증합니다(서버·Firebase 불필요).

## 알려진 한계
- 전화면접은 `setAlarmClock`으로 예약합니다. 권한 문제로 등록이 거부되면 `setAndAllowWhileIdle`로 대체하며, 이 경우 절전 상태에서 늦게 울릴 수 있습니다. [설치와 수신 확인](docs/SETUP.md) · [구현과 검증 범위](docs/REPORT.md)
- 카메라는 본인 미리보기와 자세·정면 응시 지표 전송 경로(`sendMetrics`)까지 구현했고, 분석 모델 연결은 다음 단계입니다. [기능별 브랜치](docs/SETUP.md#versions)를 참고하세요.
- 리포트에서 내 답변 음성을 다시 재생하지 못합니다.
- 계정 삭제 기능이 없습니다.
- Firebase 콘솔에서 이메일/비밀번호 제공업체를 켜야 이메일 가입이 동작하고, Google 로그인은 SHA-1 등록과 `google-services.json`의 `oauth_client`가 필요합니다.
- 설정의 알림 선호는 기기에만 저장되며 서버와 동기화하지 않습니다.
- 서버 주소는 빌드 시점 상수입니다(`API_BASE_URL`). 약관·개인정보 문서는 서비스 출시 때 제공합니다.
- 프로세스가 죽은 뒤의 면접 이어하기와 오프라인 캐시는 없습니다.
