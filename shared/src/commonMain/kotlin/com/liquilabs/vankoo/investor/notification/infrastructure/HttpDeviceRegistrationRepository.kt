package com.liquilabs.vankoo.investor.notification.infrastructure

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.model.PushPlatform
import com.liquilabs.vankoo.investor.notification.domain.repository.DeviceRegistrationRepository
import com.liquilabs.vankoo.investor.notification.infrastructure.dto.RegisterDeviceRequestDto

/** Device registrations over HTTP. */
class HttpDeviceRegistrationRepository(
    private val api: NotificationApi,
) : DeviceRegistrationRepository {

    override suspend fun register(deviceToken: String, platform: PushPlatform): AppResult<Unit> =
        api.registerDevice(RegisterDeviceRequestDto(deviceToken = deviceToken, platform = platform.name))

    override suspend fun unregister(deviceToken: String): AppResult<Unit> =
        api.unregisterDevice(deviceToken)
}
