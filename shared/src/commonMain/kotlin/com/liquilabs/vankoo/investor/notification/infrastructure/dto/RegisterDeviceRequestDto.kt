package com.liquilabs.vankoo.investor.notification.infrastructure.dto

import kotlinx.serialization.Serializable

/** Body of `POST /notification/api/v1/device-registrations`. */
@Serializable
data class RegisterDeviceRequestDto(
    val deviceToken: String,
    /** `ANDROID` or `IOS`. */
    val platform: String,
)
