package moe.misakachan.chapssalddeok.presentation.interview

import java.util.concurrent.ConcurrentHashMap
import moe.misakachan.chapssalddeok.domain.interview.InterviewOptions
import moe.misakachan.chapssalddeok.domain.interview.InterviewRepository

/** 면접방이 서버에 보내지 않는 화면 쪽 설정(연습/실전, 카메라, 면접관 얼굴). 세션 id별로 [InterviewLaunchConfigs]에 둔다. */
data class RoomLaunchConfig(
    val practice: Boolean = true,
    val video: Boolean = false,
    val immersive: Boolean = false,
    val face: String = "기본 면접관",
    val jobRole: String = "",
    /** 전화면접: 질문을 다 들려주면 곧바로 듣기 시작하고, 말이 끝나면 알아서 답변을 마친다. */
    val phoneCall: Boolean = false,
)

/** 설정 화면이 만든 [RoomLaunchConfig]를 면접방으로 넘기는 메모리 보관소. 프로세스가 죽으면 기본값으로 열린다. */
class InterviewLaunchConfigs {
    private val configs = ConcurrentHashMap<String, RoomLaunchConfig>()

    fun put(sessionId: String, config: RoomLaunchConfig) {
        configs[sessionId] = config
    }

    fun get(sessionId: String): RoomLaunchConfig? = configs[sessionId]
}

/** 면접(MOCK)을 만들고 화면 설정을 함께 보관한다. 설정 화면과 "이 질문 다시 연습하기"가 같이 쓴다. */
class InterviewStarter(
    private val interviews: InterviewRepository,
    private val configs: InterviewLaunchConfigs,
) {
    /** 성공하면 세션 id. 실패는 AppError. */
    suspend fun start(options: InterviewOptions, config: RoomLaunchConfig): Result<String> =
        interviews.create(options).map { session ->
            configs.put(session.id, config)
            session.id
        }

    /** 질문 하나만으로 새 면접을 만든다(이력서 불필요, 꼬리질문 없음). */
    suspend fun retryQuestion(text: String): Result<String> =
        start(InterviewOptions(questions = listOf(text.take(MAX_QUESTION_LENGTH)), followUp = false), RoomLaunchConfig())

    private companion object {
        const val MAX_QUESTION_LENGTH = 300
    }
}
