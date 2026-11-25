package moe.misakachan.chapssalddeok.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.delete
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import moe.misakachan.chapssalddeok.domain.auth.TokenProvider

/** 서버가 4xx/5xx로 답했을 때. [code]는 docs/api.md의 오류 코드(`resume_limit_reached` 등)다. */
class ApiException(val status: Int, val code: String, message: String) : Exception(message)

/** 로그인되어 있지 않아 토큰을 만들 수 없을 때. */
class NotSignedInException : Exception("로그인이 필요합니다")

internal val apiJson = Json { ignoreUnknownKeys = true; classDiscriminator = "type"; encodeDefaults = true; explicitNulls = false }

/**
 * 서버 REST 호출. 모든 요청에 `Authorization: Bearer <Firebase ID 토큰>`을 붙인다.
 * 화면은 이 클래스를 직접 쓰지 않고 저장소를 거치는 것이 원칙이지만, 연동 확인 단계에서는 바로 쓴다.
 */
class ServerApi(
    private val client: HttpClient,
    private val baseUrl: String,
    private val tokens: TokenProvider,
) {
    private val root = baseUrl.trimEnd('/')

    suspend fun health(): Boolean = client.get("$root/health").status.isSuccess()

    suspend fun me(): UserDto = get("/api/v1/me")

    /** 프로필을 고친다. 보낸(null이 아닌) 필드만 바뀌고 빈 문자열은 값을 지운다. */
    suspend fun updateProfile(request: UpdateProfileRequest): UserDto =
        client.patch("$root/api/v1/me") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(request)
        }.parse()

    suspend fun listResumes(): List<ResumeSummaryDto> = get("/api/v1/resumes")

    suspend fun getResume(id: String): ResumeDetailDto = get("/api/v1/resumes/$id")

    /** PDF를 올린다. [jobRole]은 이 이력서로 지원하는 직무(선택, 100자까지). */
    suspend fun uploadResume(fileName: String, pdf: ByteArray, jobRole: String? = null): ResumeSummaryDto {
        val response = client.submitFormWithBinaryData(
            url = "$root/api/v1/resumes",
            formData = formData {
                append(
                    "file", pdf,
                    Headers.build {
                        append(HttpHeaders.ContentType, "application/pdf")
                        append(HttpHeaders.ContentDisposition, "filename=\"${fileName.replace("\"", "")}\"")
                    },
                )
                if (!jobRole.isNullOrBlank()) append("jobRole", jobRole)
            },
        ) { authorize() }
        return response.parse()
    }

    /** 이력서의 지원 직무를 바꾼다. null이면 지운다(서버에는 빈 값으로 보냄). */
    suspend fun updateResumeJobRole(id: String, jobRole: String?): ResumeSummaryDto =
        client.patch("$root/api/v1/resumes/$id") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(UpdateResumeJobRoleRequest(jobRole.orEmpty()))
        }.parse()

    suspend fun deleteResume(id: String) {
        client.delete("$root/api/v1/resumes/$id") { authorize() }.ensureSuccess()
    }

    suspend fun createInterview(request: CreateInterviewRequest): InterviewSessionDto =
        client.post("$root/api/v1/interviews") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(request)
        }.parse()

    suspend fun getInterview(id: String): InterviewSessionDto = get("/api/v1/interviews/$id")

    suspend fun history(limit: Int = 30): List<HistoryItemDto> = get("/api/v1/interviews") { parameter("limit", limit) }

    /** 끝난 면접의 리포트를 만든다(이미 있으면 그대로 돌려줌). [partial]이면 AI 내용 평가 없이 만든다. */
    suspend fun createReport(sessionId: String, partial: Boolean = false): ReportDto =
        client.post("$root/api/v1/interviews/$sessionId/report") {
            authorize()
            if (partial) parameter("partial", true)
        }.parse()

    suspend fun getReport(sessionId: String): ReportDto = get("/api/v1/interviews/$sessionId/report")

    suspend fun listSchedules(status: String? = null): List<PhoneScheduleDto> =
        get("/api/v1/phone-schedules") { if (status != null) parameter("status", status) }

    suspend fun createSchedule(request: CreatePhoneScheduleRequest): PhoneScheduleDto =
        client.post("$root/api/v1/phone-schedules") {
            authorize()
            contentType(ContentType.Application.Json)
            setBody(request)
        }.parse()

    suspend fun deleteSchedule(id: String) {
        client.delete("$root/api/v1/phone-schedules/$id") { authorize() }.ensureSuccess()
    }

    private suspend inline fun <reified T> get(path: String, crossinline extra: HttpRequestBuilder.() -> Unit = {}): T =
        client.get("$root$path") { authorize(); extra() }.parse()

    private suspend fun HttpRequestBuilder.authorize() {
        val token = tokens.idToken() ?: throw NotSignedInException()
        header(HttpHeaders.Authorization, "Bearer $token")
    }

    private suspend inline fun <reified T> HttpResponse.parse(): T {
        ensureSuccess()
        return body()
    }

    private suspend fun HttpResponse.ensureSuccess() {
        if (status.isSuccess()) return
        val error = runCatching { apiJson.decodeFromString(ApiError.serializer(), body<String>()) }.getOrNull()
        throw ApiException(status.value, error?.code ?: "http_${status.value}", error?.message ?: status.description)
    }
}

/** 앱용 HttpClient 구성(JSON, WebSocket). 엔진(OkHttp, 테스트는 MockEngine)은 만드는 쪽이 정한다. */
fun HttpClient.withAppPlugins(): HttpClient = this.config {
    install(ContentNegotiation) { json(apiJson) }
    // 이력서 추출과 AI 질문·리포트 생성은 서버에서 수십 초 걸릴 수 있어 기본값(10초)보다 넉넉히 둔다.
    install(HttpTimeout) {
        connectTimeoutMillis = 15_000
        requestTimeoutMillis = 120_000
        socketTimeoutMillis = 120_000
    }
    install(WebSockets)
}
