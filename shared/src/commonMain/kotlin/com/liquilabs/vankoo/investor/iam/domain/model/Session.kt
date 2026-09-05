package com.liquilabs.vankoo.investor.iam.domain.model

/**
 * A signed-in identity and the credential that proves it.
 *
 * The token is held here as an opaque string: nothing in the app reads its
 * claims, it is only replayed to the gateway.
 */
data class Session(
    val user: User,
    val token: String,
)
