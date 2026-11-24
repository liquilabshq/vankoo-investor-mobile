package com.liquilabs.vankoo.investor.iam.domain.repository

/**
 * Something another context has to finish while the session is still valid.
 *
 * Declared here and implemented elsewhere, the same way round as `AuthTokenSource`:
 * iam does not know who needs the last word before the token is cleared, only that
 * someone might. Today it is notification, taking this device off the investor's push
 * topic — a request the gateway would refuse a moment later, once the token is gone.
 */
fun interface BeforeSignOut {
    suspend operator fun invoke()
}
