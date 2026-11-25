package moe.misakachan.chapssalddeok.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import moe.misakachan.chapssalddeok.data.remote.ServerApi
import moe.misakachan.chapssalddeok.data.remote.withAppPlugins

/** 저장소 테스트용 가짜 서버. 받은 요청을 [requests]에 쌓고 [handler]가 응답한다. */
internal class MockServer(private val handler: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) {
    val requests = mutableListOf<HttpRequestData>()
    val api = ServerApi(
        HttpClient(MockEngine { request -> requests += request; handler(request) }).withAppPlugins(),
        "https://example.test/",
        { "tok" },
    )

    suspend fun bodyOf(index: Int = 0): String = requests[index].body.toByteArray().decodeToString()
}

internal val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

internal fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK): HttpResponseData =
    respond(body, status, jsonHeaders)

internal fun MockRequestHandleScope.apiError(status: HttpStatusCode, code: String): HttpResponseData =
    respond("""{"code":"$code","message":"server text"}""", status, jsonHeaders)
