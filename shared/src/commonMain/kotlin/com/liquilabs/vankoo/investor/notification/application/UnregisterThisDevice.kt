package com.liquilabs.vankoo.investor.notification.application

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.repository.DeviceRegistrationRepository
import com.liquilabs.vankoo.investor.notification.domain.repository.PushTokenSource
import io.github.aakira.napier.Napier

/**
 * Stops the signed-in investor's pushes from reaching this device.
 *
 * Has to run while the session is still valid: the gateway takes the investor from the
 * token, and once it is cleared the request would be a 401. A failure is logged and
 * the caller carries on — signing out must never be blocked by the backend. The worst
 * case is the next person on this phone seeing a push for the previous account until
 * they sign in themselves.
 */
class UnregisterThisDevice(
    private val tokens: PushTokenSource,
    private val devices: DeviceRegistrationRepository,
) {
    suspend operator fun invoke() {
        val token = tokens.current() ?: return
        val result = devices.unregister(token)
        if (result is AppResult.Failure) {
            Napier.w("Could not unregister this device from push: ${result.error}", tag = "push")
        }
    }
}
