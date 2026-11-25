package com.liquilabs.vankoo.investor.notification.domain.repository

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform

/**
 * Tells notification-service which devices belong to the signed-in investor.
 *
 * The user is never sent: the gateway takes it from the token. Registering the same
 * device twice is harmless — the service subscribes it to the same FCM topic.
 */
interface DeviceRegistrationRepository {
    suspend fun register(deviceToken: String, platform: PushPlatform): AppResult<Unit>

    /** Stops sending the investor's pushes to this device. */
    suspend fun unregister(deviceToken: String): AppResult<Unit>
}
