package moe.misakachan.chapssalddeok.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import moe.misakachan.chapssalddeok.domain.auth.TokenProvider

/**
 * 면접 WebSocket(`/ws/interviews/{id}`) 클라이언트.
 *
 * 앱 → 서버: [send]로 JSON 이벤트, [sendAudio]로 16kHz·모노·16bit PCM 조각(약 20~40KB씩).
 * 서버 → 앱: [events]를 수집한다. 같은 면접에 다시 연결하면 서버가 이전 연결을 닫고 이어서 진행한다.
 */
class InterviewSocketClient(
    private val client: HttpClient,
    private val baseUrl: String,
    private val tokens: TokenProvider,
) {
    private val wsRoot = baseUrl.trimEnd('/').replaceFirst("https://", "wss://").replaceFirst("http://", "ws://")

    suspend fun connect(sessionId: String): InterviewConnection {
        val token = tokens.idToken() ?: throw NotSignedInException()
        val session = client.webSocketSession("$wsRoot/ws/interviews/$sessionId") {
            header(HttpHeaders.Authorization, "Bearer $token")
        }
        return InterviewConnection(session)
    }
}

class InterviewConnection internal constructor(private val session: DefaultClientWebSocketSession) {
    /** 서버 이벤트. 연결이 닫히면 흐름이 끝난다. 알 수 없는 메시지는 건너뛴다. */
    val events: Flow<ServerEvent> = flow {
        for (frame in session.incoming) {
            if (frame !is Frame.Text) continue
            val event = runCatching { apiJson.decodeFromString(ServerEvent.serializer(), frame.readText()) }.getOrNull()
            if (event != null) emit(event)
        }
    }

    suspend fun send(event: ClientEvent) {
        session.send(Frame.Text(apiJson.encodeToString(ClientEvent.serializer(), event)))
    }

    suspend fun sendAudio(pcm: ByteArray) {
        session.send(Frame.Binary(true, pcm))
    }

    suspend fun close() {
        session.close()
    }
}
