package com.liquilabs.vankoo.investor.iam.presentation.navigation

import kotlinx.serialization.Serializable

/**
 * Signing in, optionally with the address already typed.
 *
 * The argument is what carries someone from having just registered into the form
 * they now have to fill again — sign-up answers without a token, so there is no way
 * to skip it.
 */
@Serializable
data class SignInRoute(val prefilledEmail: String? = null)

@Serializable
data object SignUpRoute

@Serializable
data object RecoverPasswordRoute

/** The address is shown back on the screen, so it travels with the route. */
@Serializable
data class RecoverPasswordSentRoute(val email: String)
