package com.liquilabs.vankoo.investor.notification.domain.model

import com.liquilabs.vankoo.investor.core.result.BusinessReason

/**
 * The reasons notification-service gives by name for refusing a device.
 *
 * No screen shows these: registering a device happens in the background, so they only
 * reach the log. They are still read by `code`, like every other context, so the log
 * says why rather than just a status.
 */
enum class NotificationFailure(val code: String) : BusinessReason {
    /** Firebase does not know the token: expired, from another project, or made up. */
    DeviceTokenRejected("device-token-rejected"),
    ValidationFailed("validation-failed"),
    Unauthenticated("unauthenticated"),
    ;

    companion object {
        private val BY_CODE = entries.associateBy(NotificationFailure::code)

        fun fromCode(code: String): NotificationFailure? = BY_CODE[code]
    }
}
