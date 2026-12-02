package com.liquilabs.vankoo.investor.notification.infrastructure

import com.liquilabs.vankoo.investor.core.network.safeEmptyApiCall
import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.model.NotificationFailure
import com.liquilabs.vankoo.investor.notification.infrastructure.dto.RegisterDeviceRequestDto
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.encodeURLPathPart

/**
 * notification-service, as this app reaches it.
 *
 * Both routes are behind the gateway's JWT filter, which hands the service the caller
 * as `X-User-Id`: the device is subscribed to the push topic of whoever the token says,
 * so there is no user in the body or the path.
 *
 * The 201 of a registration carries the user, the platform and a timestamp, none of
 * which the app needs, so both calls are read as "it worked or it did not".
 */
class NotificationApi(private val client: HttpClient) {

    suspend fun registerDevice(request: RegisterDeviceRequestDto): AppResult<Unit> =
        safeEmptyApiCall(NotificationFailure::fromCode) {
            client.post(DEVICE_REGISTRATIONS_PATH) { setBody(request) }
        }

    /** Answers 204. The token goes in the path, so it is encoded. */
    suspend fun unregisterDevice(deviceToken: String): AppResult<Unit> =
        safeEmptyApiCall(NotificationFailure::fromCode) {
            client.delete("$DEVICE_REGISTRATIONS_PATH/${deviceToken.encodeURLPathPart()}")
        }

    private companion object {
        const val DEVICE_REGISTRATIONS_PATH = "/notification/api/v1/device-registrations"
    }
}
