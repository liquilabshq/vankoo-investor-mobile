package com.liquilabs.vankoo.investor.notification.domain.model

/**
 * The operating system a push token belongs to, by the names notification-service
 * accepts in `POST /api/v1/device-registrations`.
 */
enum class PushPlatform {
    ANDROID,
    IOS,
}
