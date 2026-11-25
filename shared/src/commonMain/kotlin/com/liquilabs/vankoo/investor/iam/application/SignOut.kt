package com.liquilabs.vankoo.investor.iam.application

import com.liquilabs.vankoo.investor.iam.domain.repository.BeforeSignOut
import com.liquilabs.vankoo.investor.iam.domain.repository.SessionStore
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.time.Duration.Companion.seconds

/**
 * Ends the session, after letting other contexts use it one last time.
 *
 * Each [BeforeSignOut] step gets a few seconds and its failures are swallowed: the
 * person asked to leave, and a slow or broken backend must not keep them signed in.
 */
class SignOut(
    private val sessions: SessionStore,
    private val beforeSignOut: List<BeforeSignOut> = emptyList(),
) {
    suspend operator fun invoke() {
        beforeSignOut.forEach { step -> runBounded(step) }
        sessions.clear()
    }

    private suspend fun runBounded(step: BeforeSignOut) {
        try {
            withTimeoutOrNull(STEP_TIMEOUT) { step() }
                ?: Napier.w("A sign-out step took too long and was skipped", tag = LOG_TAG)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            Napier.w("A sign-out step failed and was skipped", failure, tag = LOG_TAG)
        }
    }

    private companion object {
        val STEP_TIMEOUT = 3.seconds
        const val LOG_TAG = "iam"
    }
}
