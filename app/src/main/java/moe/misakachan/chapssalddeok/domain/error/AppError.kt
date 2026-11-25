package moe.misakachan.chapssalddeok.domain.error

/**
 * 저장소가 돌려주는 모든 실패의 단일 형태. 저장소 함수는 `Result<T>`를 반환하고,
 * 실패하면 항상 [AppError]가 들어 있다(그 밖의 예외는 [Kind.UNKNOWN]으로 감싼다).
 * 화면은 [message]를 그대로 보여 주고, 필요하면 [kind]로 동작(로그인 화면 이동 등)을 고른다.
 * [code]는 서버 오류 코드(docs/api.md)나 Firebase 코드이고, 없으면 빈 문자열이다.
 */
class AppError(
    val kind: Kind,
    override val message: String,
    val code: String = "",
    cause: Throwable? = null,
) : Exception(message, cause) {

    enum class Kind { NOT_SIGNED_IN, NETWORK, TIMEOUT, INVALID_INPUT, NOT_FOUND, LIMIT, CONFLICT, UNAVAILABLE, AUTH, CANCELLED, UNKNOWN }

    companion object {
        const val UNKNOWN_MESSAGE = "알 수 없는 오류가 발생했어요. 잠시 후 다시 시도해 주세요."

        fun notSignedIn(cause: Throwable? = null) = AppError(Kind.NOT_SIGNED_IN, "로그인이 필요해요.", "not_signed_in", cause)
        fun network(cause: Throwable? = null) = AppError(Kind.NETWORK, "인터넷 연결을 확인해 주세요.", "network", cause)
        fun timeout(cause: Throwable? = null) = AppError(Kind.TIMEOUT, "응답이 늦어지고 있어요. 잠시 후 다시 시도해 주세요.", "timeout", cause)
        fun unknown(cause: Throwable? = null) = AppError(Kind.UNKNOWN, UNKNOWN_MESSAGE, "", cause)

        /**
         * 서버 오류 코드(REST와 면접 WebSocket 공용)를 한국어 안내로 바꾼다.
         * 모르는 코드는 서버의 영문 메시지 대신 일반 안내를 쓴다.
         */
        fun fromCode(code: String, cause: Throwable? = null): AppError {
            val (kind, message) = serverCodes[code] ?: (Kind.UNKNOWN to UNKNOWN_MESSAGE)
            return AppError(kind, message, code, cause)
        }

        private val serverCodes: Map<String, Pair<Kind, String>> = mapOf(
            // REST
            "unauthorized" to (Kind.NOT_SIGNED_IN to "로그인이 만료되었어요. 다시 로그인해 주세요."),
            "invalid_pdf" to (Kind.INVALID_INPUT to "PDF 파일이 아니거나 손상되어 읽을 수 없어요."),
            "missing_file" to (Kind.INVALID_INPUT to "업로드할 파일을 선택해 주세요."),
            "invalid_mode" to (Kind.INVALID_INPUT to "면접 방식이 올바르지 않아요."),
            "invalid_job_role" to (Kind.INVALID_INPUT to "직무는 100자 이내로 입력해 주세요."),
            "bad_request" to (Kind.INVALID_INPUT to "요청 형식이 올바르지 않아요."),
            "invalid_question_count" to (Kind.INVALID_INPUT to "질문 수는 1개에서 7개 사이로 정해 주세요."),
            "invalid_questions" to (Kind.INVALID_INPUT to "질문은 1~7개, 각 300자 이내로 입력해 주세요."),
            "invalid_profile" to (Kind.INVALID_INPUT to "입력한 정보가 너무 길거나 이메일 형식이 올바르지 않아요."),
            "resume_limit_reached" to (Kind.LIMIT to "이력서는 5개까지 올릴 수 있어요. 기존 이력서를 지우고 다시 시도해 주세요."),
            "payload_too_large" to (Kind.INVALID_INPUT to "PDF는 5MB까지 올릴 수 있어요."),
            "no_text" to (Kind.INVALID_INPUT to "PDF에서 글자를 찾지 못했어요. 스캔한 이미지 파일은 지원하지 않아요."),
            "too_many_pages" to (Kind.INVALID_INPUT to "PDF는 20쪽까지 올릴 수 있어요."),
            "not_found" to (Kind.NOT_FOUND to "요청한 항목을 찾을 수 없어요."),
            "database_unconfigured" to (Kind.UNAVAILABLE to "서버 준비가 아직 끝나지 않았어요. 잠시 후 다시 시도해 주세요."),
            "auth_unconfigured" to (Kind.UNAVAILABLE to "서버 준비가 아직 끝나지 않았어요. 잠시 후 다시 시도해 주세요."),
            "ai_unconfigured" to (Kind.UNAVAILABLE to "AI 기능을 아직 쓸 수 없어요. 잠시 후 다시 시도해 주세요."),
            "ai_unavailable" to (Kind.UNAVAILABLE to "지금은 AI가 혼잡해요. 잠시 후 다시 시도해 주세요."),
            "invalid_schedule_time" to (Kind.INVALID_INPUT to "예약 시각은 지금부터 1분 뒤에서 30일 이내로 정해 주세요."),
            "schedule_limit_reached" to (Kind.LIMIT to "대기 중인 예약은 10개까지 만들 수 있어요."),
            "schedule_not_available" to (Kind.CONFLICT to "이미 시작되었거나 사용할 수 없는 예약이에요."),
            "not_finished" to (Kind.CONFLICT to "아직 끝나지 않은 면접이에요. 면접을 마친 뒤 리포트를 확인해 주세요."),
            "no_answers" to (Kind.CONFLICT to "답변이 없어서 리포트를 만들 수 없어요."),
            "report_not_found" to (Kind.NOT_FOUND to "아직 리포트가 만들어지지 않았어요."),
            "internal_error" to (Kind.UNAVAILABLE to "서버에 문제가 생겼어요. 잠시 후 다시 시도해 주세요."),
            // 면접 WebSocket
            "session_busy" to (Kind.LIMIT to "지금은 진행 중인 면접이 많아요. 잠시 후 다시 시도해 주세요."),
            "no_questions" to (Kind.CONFLICT to "이 면접에는 질문이 없어요. 새로 시작해 주세요."),
            "wrong_question" to (Kind.CONFLICT to "지금 질문과 맞지 않는 응답이에요. 다시 시도해 주세요."),
            "answer_empty" to (Kind.INVALID_INPUT to "답변이 너무 짧아요. 같은 질문에 다시 답해 주세요."),
            "answer_too_long" to (Kind.INVALID_INPUT to "답변은 120초까지 가능해요. 그때까지의 내용만 반영했어요."),
            "stt_unavailable" to (Kind.UNAVAILABLE to "음성을 인식하지 못했어요. 같은 질문에 다시 답해 주세요."),
            "bad_event" to (Kind.UNKNOWN to UNKNOWN_MESSAGE),
        )
    }
}
