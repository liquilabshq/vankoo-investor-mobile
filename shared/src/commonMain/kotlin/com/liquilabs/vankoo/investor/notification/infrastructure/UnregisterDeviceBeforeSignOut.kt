package com.liquilabs.vankoo.investor.notification.infrastructure

import com.liquilabs.vankoo.investor.iam.domain.repository.BeforeSignOut
import com.liquilabs.vankoo.investor.notification.application.UnregisterThisDevice

/**
 * iam's last call before clearing the session, answered by this context.
 *
 * Lives in infrastructure because it is the adapter between the two: iam declares the
 * hook, [UnregisterThisDevice] does the work, and neither knows about the other.
 */
class UnregisterDeviceBeforeSignOut(
    private val unregisterThisDevice: UnregisterThisDevice,
) : BeforeSignOut {
    override suspend fun invoke() = unregisterThisDevice()
}
