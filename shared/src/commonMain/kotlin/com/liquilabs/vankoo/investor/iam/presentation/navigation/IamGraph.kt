package com.liquilabs.vankoo.investor.iam.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.liquilabs.vankoo.investor.iam.presentation.signin.SignInScreen

/**
 * The screens this context owns. Where sign-in leads is the caller's decision,
 * so iam does not need to know that a home screen exists.
 */
fun NavGraphBuilder.iamGraph(onSignedIn: () -> Unit) {
    composable<SignInRoute> {
        SignInScreen(onSignedIn = onSignedIn)
    }
}
