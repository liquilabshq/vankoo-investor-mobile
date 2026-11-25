package com.liquilabs.vankoo.investor.notification.infrastructure

import com.liquilabs.vankoo.investor.core.config.AppConfig
import com.liquilabs.vankoo.investor.core.network.AuthTokenSource
import com.liquilabs.vankoo.investor.core.network.createVankooHttpClient
import com.liquilabs.vankoo.investor.core.result.AppError
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.model.NotificationFailure
import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The two calls as notification-service and the gateway expect them.
 *
 * Built on the app's real client with a mock engine underneath, so the bearer token,
 * the base URL and the JSON are the ones the app really sends.
 */
class NotificationApiTest {

    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun registeringPostsTheTokenAndPlatformWithTheBearer() = runTest {
        val repository = repository { respond("", HttpStatusCode.Created) }

        val result = repository.register("fGx3:APA91b-token", PushPlatform.ANDROID)

        assertEquals(AppResult.Success(Unit), result)
        val request = requests.single()
        assertEquals(HttpMethod.Post, request.method)
        assertEquals(
            "http://gateway.test/notification/api/v1/device-registrations",
            request.url.toString(),
        )
        assertEquals("Bearer jwt-1", request.headers[HttpHeaders.Authorization])
        assertEquals(
            """{"deviceToken":"fGx3:APA91b-token","platform":"ANDROID"}""",
            (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString(),
        )
    }

    @Test
    fun unregisteringDeletesTheTokenFromThePath() = runTest {
        val repository = repository { respond("", HttpStatusCode.NoContent) }

        val result = repository.unregister("fGx3:APA91b-token")

        assertEquals(AppResult.Success(Unit), result)
        val request = requests.single()
        assertEquals(HttpMethod.Delete, request.method)
        assertEquals(
            "/notification/api/v1/device-registrations/fGx3:APA91b-token",
            request.url.encodedPath,
        )
    }

    @Test
    fun aRejectedTokenIsReadByItsCode() = runTest {
        val repository = repository {
            respond(
                content = """{"status":400,"code":"device-token-rejected"}""",
                status = HttpStatusCode.BadRequest,
                headers = headersOf(HttpHeaders.ContentType, "application/problem+json"),
            )
        }

        val result = repository.register("stale-token-from-another-project", PushPlatform.ANDROID)

        assertEquals(
            AppResult.Failure(AppError.Business(NotificationFailure.DeviceTokenRejected)),
            result,
        )
    }

    private fun repository(
        answer: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ): HttpDeviceRegistrationRepository {
        val engine = MockEngine { request ->
            requests += request
            answer(request)
        }
        val client = createVankooHttpClient(
            config = AppConfig(apiBaseUrl = "http://gateway.test"),
            tokens = AuthTokenSource { "jwt-1" },
            engine = engine,
        )
        return HttpDeviceRegistrationRepository(NotificationApi(client))
    }
}
