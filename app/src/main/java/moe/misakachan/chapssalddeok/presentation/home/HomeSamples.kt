package moe.misakachan.chapssalddeok.presentation.home

/** 미리보기용 예시 상태. 화면 모양을 확인할 때만 쓴다. */
internal val sampleHomeState = HomeUiState(
    welcomeMessage = "내 이력서로 연습하고, 어제보다 선명하게 답해보세요.",
    userName = "건우",
    resume = HomeResume(
        fileName = "김건우_안드로이드_이력서.pdf",
        meta = "10.24 등록 · PDF",
        tags = listOf("안드로이드 개발", "신입"),
        note = "이 이력서의 프로젝트와 경험으로 질문해요.",
    ),
    practice = HomePractice(
        subtitle = "10.24 모의면접 · 안드로이드 개발 · 5번째 연습",
        metrics = listOf(
            HomeMetric("답변 시간", "1분 24초", caption = "질문당 평균"),
            HomeMetric("간투사", "7", "회", "지난번보다 3회 감소"),
            HomeMetric("정면 유지", "76", "%", "지난번보다 8%p 증가"),
        ),
        tip = "이번에는 '내가 한 역할'을 더 구체적으로",
        tipDetail = "프로젝트 답변에 직접 내린 결정과 결과를 덧붙여보세요.",
    ),
    nextCall = HomeCall("10월", "26", "내일 오후 7:00~7:30", "안드로이드 개발 · 약 10분"),
)

internal val emptyHomeState = HomeUiState(welcomeMessage = "내 이력서로 연습하고, 어제보다 선명하게 답해보세요.", userName = "건우")
