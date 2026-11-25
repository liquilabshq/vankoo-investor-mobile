package com.liquilabs.vankoo.investor.notification.application

import com.liquilabs.vankoo.investor.core.result.AppResult
import com.liquilabs.vankoo.investor.notification.domain.repository.DeviceRegistrationRepository
import com.liquilabs.vankoo.investor.notification.domain.repository.PushTokenSource
import com.liquilabs.vankoo.investor.notification.domain.repository.SignedInInvestor
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Keeps notification-service pointed at this device for as long as someone is signed in.
 *
 * Runs for the whole life of the process. Each time an investor signs in — or the app
 * starts with a session already stored — it registers the current token, and then
 * every token FCM issues after it. Signing out cancels that and waits for the next
 * investor; the unregistering itself is done by [UnregisterThisDevice] before the
 * session is gone, because without the token the gateway would refuse it.
 *
 * A failure is logged and not retried: registering is idempotent, so the next sign-in
 * or the next launch repairs it, and a push missed in between is not worth a retry
 * loop that drains the battery while the backend is down.
 */
class KeepDeviceRegistered(
    private val investor: SignedInInvestor,
    private val tokens: PushTokenSource,
    private val devices: DeviceRegistrationRepository,
) {
    suspend operator fun invoke() {
        investor.id().distinctUntilChanged().collectLatest { investorId ->
            if (investorId == null) return@collectLatest
            tokens.current()?.let { register(it) }
            tokens.refreshed.collect { register(it) }
        }
    }

    private suspend fun register(token: String) {
        val result = devices.register(token, tokens.platform)
        if (result is AppResult.Failure) {
            Napier.w("Could not register this device for push: ${result.error}", tag = LOG_TAG)
        }
    }

    private companion object {
        const val LOG_TAG = "push"
    }
}
